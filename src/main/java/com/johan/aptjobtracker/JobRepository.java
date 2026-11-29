package com.johan.aptjobtracker;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, Long> {

	// Spring builds the query from the method name:
	// newest date first, and for the same date, the most recently logged first.
	List<Job> findAllByOrderByDateDescIdDesc();
}
