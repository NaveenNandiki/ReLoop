package com.reLoop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.reLoop.entity.Item;
import com.reLoop.enums.ItemStatus;

public interface ItemRepository  extends JpaRepository<Item, Long> {
	 List<Item> findByStatus(ItemStatus status);

	    List<Item> findBySellerId(Long sellerId);

	    List<Item> findByTitleContainingIgnoreCaseAndStatus(
	            String title, ItemStatus status);
}
