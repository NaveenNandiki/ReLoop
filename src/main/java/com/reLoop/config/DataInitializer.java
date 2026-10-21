package com.reLoop.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.reLoop.entity.Category;
import com.reLoop.repository.CategoryRepository;

@Configuration
public class DataInitializer {
	
	@Bean
	CommandLineRunner initializaeCategories(CategoryRepository categoryRepository) {
		return args->{
			List<String> categories =List.of("Furniture",
                    "Electronics",
                    "Books",
                    "Kitchen Items",
                    "Clothing",
                    "Appliances",
                    "Other");
			
			for(String name:categories) {
				 if (!categoryRepository.existsByNameIgnoreCase(name)) {
	                    Category category = new Category();
	                    category.setName(name);
	                    categoryRepository.save(category);
	                }
			}
            System.out.println("ReLoop categories initialized.");

		};
	}

}
