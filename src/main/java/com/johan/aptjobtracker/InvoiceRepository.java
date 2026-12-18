package com.johan.aptjobtracker;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

	// Newest invoice first.
	List<Invoice> findAllByOrderByIdDesc();
}
