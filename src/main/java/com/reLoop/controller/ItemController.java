package com.reLoop.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.reLoop.dto.CreateItemRequest;
import com.reLoop.entity.Category;
import com.reLoop.entity.Item;
import com.reLoop.entity.User;
import com.reLoop.enums.ItemStatus;
import com.reLoop.enums.ListingType;
import com.reLoop.repository.CategoryRepository;
import com.reLoop.repository.ItemRepository;
import com.reLoop.repository.UserRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/items")
public class ItemController {

	private final ItemRepository itemRepository;
	private final CategoryRepository categoryRepository;
	private final UserRepository userRepository;

	public ItemController(ItemRepository itemRepository, CategoryRepository categoryRepository,
			UserRepository userRepository) {
		this.itemRepository = itemRepository;
		this.categoryRepository = categoryRepository;
		this.userRepository = userRepository;
	}

	@PostMapping
	public ResponseEntity<?> craeteItem(@Valid @RequestBody CreateItemRequest request, Authentication authentication) {

        // 1. Get the currently logged-in user
		String email = authentication.getName();

        // 2. Find the existing category
		User seller = userRepository.findByEmail(email)
				.orElseThrow(() -> new IllegalArgumentException("Logged-in user not found"));
		Category category = categoryRepository.findById(request.getCategoryId())
				.orElseThrow(() -> new IllegalArgumentException("Category not found"));
		
        // 3. Validate the listing type
		ListingType listingType = request.getListingType();
		
		// 4. Create the item
        Item item = new Item();
        item.setSeller(seller);
        item.setCategory(category);
        item.setTitle(request.getTitle());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setListingType(listingType);
        item.setLocation(request.getLocation());
        item.setCheckoutDate(request.getCheckoutDate());
        item.setStatus(ItemStatus.AVAILABLE);
		
        // 5. Save the item in MySQL
		Item savedItem = itemRepository.save(item);
		
        // 6. Return the response
		return   ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","Item created successfully",
																	"itemId",savedItem.getId(),
																	"title", savedItem.getTitle(),
																	"listingType",savedItem.getListingType(),
																	"status", savedItem.getStatus().name()
																));
		

	}
	
	@GetMapping
	public ResponseEntity<List<Item>> getAvalibaleItems(){
		List<Item> items =itemRepository.findByStatus(ItemStatus.AVAILABLE);
		return ResponseEntity.ok(items);
		
	}
	
	@GetMapping("/search")
	public ResponseEntity<List<Item>> searchItems(@RequestParam String title){
		
		List<Item> items= itemRepository.findByTitleContainingIgnoreCaseAndStatus(title, ItemStatus.AVAILABLE);
		return ResponseEntity.ok(items);
	}

}
