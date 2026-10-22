package com.reLoop.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.reLoop.enums.ListingType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateItemRequest {
	@NotBlank
	@Size(max = 150)
	private String title;

	@Size(max = 2000)
	private String description;

	@NotNull
	@DecimalMin("0.00")
	private BigDecimal price;

	@NotNull
	private ListingType listingType;

	@NotNull
	private Long categoryId;

	@NotBlank
	@Size(max = 255)
	private String location;

	private LocalDate checkoutDate;

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public ListingType getListingType() {
		return listingType;
	}

	public void setListingType(ListingType listingType) {
		this.listingType = listingType;
	}

	public Long getCategoryId() {
		return categoryId;
	}

	public void setCategoryId(Long categoryId) {
		this.categoryId = categoryId;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public LocalDate getCheckoutDate() {
		return checkoutDate;
	}

	public void setCheckoutDate(LocalDate checkoutDate) {
		this.checkoutDate = checkoutDate;
	}
	
	
}
