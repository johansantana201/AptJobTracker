package com.johan.aptjobtracker;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class Job {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull(message = "Pick the date of the job")
	@Column(nullable = false)
	private LocalDate date;

	@NotBlank(message = "Enter the apartment unit")
	@Column(nullable = false)
	private String unit;

	@NotBlank(message = "Describe what was done")
	@Column(nullable = false)
	private String description;

	@Min(value = 1, message = "Quantity must be at least 1")
	private int quantity = 1;
	
	// Optional: he can set it when he logs the job, or leave it empty and price it later.
	// @Digits matches the column size below, so a bad value gets a friendly message
	// instead of a database error.
	@DecimalMin(value = "0.00", message = "Price can't be negative")
	@Digits(integer = 8, fraction = 2, message = "Use a price like 45 or 45.50")
	@Column(precision = 10, scale = 2)
	private BigDecimal unitPrice;

	// The photo he attached, if any. Only the photo's id is stored here; the image
	// itself lives in the job_photo table, so loading the job list doesn't pull
	// every photo out of the database.
	private Long photoId;

	// The invoice this job was billed on, or null if it hasn't been billed yet.
	// Many jobs belong to one invoice.
	@ManyToOne
	private Invoice invoice;

	// Quantity x unit price, or null if there's no price yet.
	// Not saved in the database (it's calculated), so it can never get out of sync.
	public BigDecimal getTotalPrice() {
		if (unitPrice == null) {
			return null;
		}
		return unitPrice.multiply(BigDecimal.valueOf(quantity));
	}

	
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public String getUnit() {
		return unit;
	}

	public void setUnit(String unit) {
		this.unit = unit;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public BigDecimal getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(BigDecimal unitPrice) {
		this.unitPrice = unitPrice;
	}

	public Long getPhotoId() {
		return photoId;
	}

	public void setPhotoId(Long photoId) {
		this.photoId = photoId;
	}

	public Invoice getInvoice() {
		return invoice;
	}

	public void setInvoice(Invoice invoice) {
		this.invoice = invoice;
	}

	public Job() {}
}
