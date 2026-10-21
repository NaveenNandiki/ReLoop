package com.reLoop.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.reLoop.dto.LoginRequest;
import com.reLoop.dto.RegisterRequest;
import com.reLoop.entity.User;
import com.reLoop.enums.Role;
import com.reLoop.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final SecurityContextRepository securityContextRepository;

	public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager, SecurityContextRepository securityContextRepository) {

		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.securityContextRepository = securityContextRepository;
	}

	@PostMapping("/register")
	public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {

		String email = request.getEmail().trim().toLowerCase();

		if (userRepository.existsByEmail(email)) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(Map.of("message", "An account with this email already exists."));
		}

		User user = new User();
		user.setName(request.getName().trim());
		user.setEmail(email);
		user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
		user.setPhone(request.getPhone());

		// Never accept the role from the registration request.
		user.setRole(Role.USER);

		userRepository.save(user);

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(Map.of("message", "Registration successful. Please log in."));
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest,
			HttpServletResponse httpResponse) {

		try {
			String email = request.getEmail().trim().toLowerCase();

			Authentication authentication = authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(email, request.getPassword()));

			// Prevent session fixation after authentication.
			httpRequest.getSession(true);
			httpRequest.changeSessionId();

			SecurityContext context = SecurityContextHolder.createEmptyContext();
			context.setAuthentication(authentication);
			SecurityContextHolder.setContext(context);

			// Persist authentication in the HTTP session.
			securityContextRepository.saveContext(context, httpRequest, httpResponse);

			User user = userRepository.findByEmail(email)
					.orElseThrow(() -> new UsernameNotFoundException("Account not found"));

			return ResponseEntity.ok(Map.of("message", "Login successful.", "id", user.getId(), "name", user.getName(),
					"email", user.getEmail(), "role", user.getRole().name()));

		} catch (org.springframework.security.core.AuthenticationException ex) {
			SecurityContextHolder.clearContext();

			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid email or password."));
		}
	}
	
	@GetMapping("/me")
    public ResponseEntity<?> currentUser(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please log in."));
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .map(user -> ResponseEntity.ok(Map.of(
                        "id", user.getId(),
                        "name", user.getName(),
                        "email", user.getEmail(),
                        "role", user.getRole().name()
                )))
                .orElseGet(() -> ResponseEntity.status(
                        HttpStatus.UNAUTHORIZED).body(
                                Map.of("message", "Account not found.")));
    }
	
	 @PostMapping("/logout")
	    public ResponseEntity<?> logout(
	            HttpServletRequest request,
	            HttpServletResponse response,
	            Authentication authentication) {

	        new SecurityContextLogoutHandler()
	                .logout(request, response, authentication);

	        return ResponseEntity.ok(
	                Map.of("message", "Logged out successfully."));
	    }


}
