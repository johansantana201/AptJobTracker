package com.johan.aptjobtracker;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// A group of jobs billed to the owner together (usually every two weeks).
// The jobs point to their invoice (Job.invoice), so the invoice itself only
// needs its number and the day it was made. Totals are always calculated from
// the jobs, so editing a job's price updates the invoice too.
@Entity
public class Invoice {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private LocalDate createdOn;

	public Invoice() {}

	public Invoice(LocalDate createdOn) {
		this.createdOn = createdOn;
	}

	public Long getId() {
		return id;
	}

	public LocalDate getCreatedOn() {
		return createdOn;
	}
}
