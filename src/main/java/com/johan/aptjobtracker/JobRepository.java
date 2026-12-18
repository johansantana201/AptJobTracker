package com.johan.aptjobtracker;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> {

	// Spring builds each query from the method name.

	// Newest date first, and for the same date, the most recently logged first.
	List<Job> findAllByOrderByDateDescIdDesc();

	// Jobs that haven't been put on an invoice yet, oldest first (invoice order).
	List<Job> findByInvoiceIsNullOrderByDateAscIdAsc();

	// The jobs on one invoice, oldest first.
	List<Job> findByInvoiceOrderByDateAscIdAsc(Invoice invoice);

	// Every job that is on some invoice (used to total up the invoice list).
	List<Job> findByInvoiceIsNotNull();
}
