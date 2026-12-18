package com.johan.aptjobtracker;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

// Everything a page needs to show about one invoice, worked out from its jobs:
// how many jobs, which dates they cover, the total, and how many still have no price.
public record InvoiceSummary(Invoice invoice, List<Job> jobs, LocalDate from, LocalDate to,
		BigDecimal total, int unpricedCount) {

	public static InvoiceSummary of(Invoice invoice, List<Job> jobs) {
		LocalDate from = jobs.stream().map(Job::getDate).min(Comparator.naturalOrder()).orElse(null);
		LocalDate to = jobs.stream().map(Job::getDate).max(Comparator.naturalOrder()).orElse(null);
		BigDecimal total = jobs.stream()
			.map(Job::getTotalPrice)
			.filter(Objects::nonNull)
			.reduce(BigDecimal.ZERO, BigDecimal::add);
		int unpriced = (int) jobs.stream().filter(job -> job.getUnitPrice() == null).count();
		return new InvoiceSummary(invoice, jobs, from, to, total, unpriced);
	}

	public int jobCount() {
		return jobs.size();
	}
}
