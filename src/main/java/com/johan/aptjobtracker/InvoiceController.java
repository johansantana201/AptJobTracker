package com.johan.aptjobtracker;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class InvoiceController {

	private final InvoiceRepository invoiceRepository;
	private final JobRepository jobRepository;
	private final ZoneId timezone;

	public InvoiceController(InvoiceRepository invoiceRepository, JobRepository jobRepository,
			@Value("${app.timezone}") String timezone) {
		this.invoiceRepository = invoiceRepository;
		this.jobRepository = jobRepository;
		this.timezone = ZoneId.of(timezone);
	}

	// The Invoices tab: every invoice, newest first, plus how many jobs aren't billed yet.
	@GetMapping("/invoices")
	public String listInvoices(Model model) {
		// Load all billed jobs once and group them by invoice, instead of
		// running one query per invoice.
		Map<Long, List<Job>> jobsByInvoice = jobRepository.findByInvoiceIsNotNull().stream()
			.collect(Collectors.groupingBy(job -> job.getInvoice().getId()));

		List<InvoiceSummary> invoices = invoiceRepository.findAllByOrderByIdDesc().stream()
			.map(invoice -> InvoiceSummary.of(invoice,
				jobsByInvoice.getOrDefault(invoice.getId(), List.of())))
			.toList();

		model.addAttribute("invoices", invoices);
		model.addAttribute("unbilledCount", jobRepository.findByInvoiceIsNullOrderByDateAscIdAsc().size());
		model.addAttribute("tab", "invoices");
		return "invoices";
	}

	// Pick which unbilled jobs go on a new invoice. All of them start ticked,
	// because usually he bills everything since the last invoice.
	@GetMapping("/invoices/new")
	public String newInvoiceForm(Model model) {
		model.addAttribute("jobs", jobRepository.findByInvoiceIsNullOrderByDateAscIdAsc());
		model.addAttribute("tab", "invoices");
		return "invoice-new";
	}

	// Creates the invoice from the ticked jobs.
	// @Transactional: either the invoice and every job link are saved, or none are.
	@PostMapping("/invoices")
	@Transactional
	public String createInvoice(@RequestParam(required = false) List<Long> jobIds, Model model) {
		// Only jobs that still aren't on an invoice, so a job is never billed twice
		// (for example if the form was submitted twice).
		List<Job> jobs = jobIds == null ? List.of() : jobRepository.findAllById(jobIds).stream()
			.filter(job -> job.getInvoice() == null)
			.toList();

		if (jobs.isEmpty()) {
			model.addAttribute("error", "Tick at least one job to put on the invoice.");
			return newInvoiceForm(model);
		}

		Invoice invoice = invoiceRepository.save(new Invoice(LocalDate.now(timezone)));
		jobs.forEach(job -> job.setInvoice(invoice));
		jobRepository.saveAll(jobs);
		return "redirect:/invoices/" + invoice.getId();
	}

	// One invoice, laid out like the one he sends the owner:
	// Apartment Unit / Description / Quantity / Unit Price / Total Price.
	@GetMapping("/invoices/{id}")
	public String showInvoice(@PathVariable Long id, Model model) {
		Invoice invoice = findInvoice(id);
		model.addAttribute("summary", InvoiceSummary.of(invoice,
			jobRepository.findByInvoiceOrderByDateAscIdAsc(invoice)));
		model.addAttribute("tab", "invoices");
		return "invoice";
	}

	// Takes one job off an invoice (it goes back to "not billed").
	@PostMapping("/invoices/{id}/jobs/{jobId}/remove")
	@Transactional
	public String removeJob(@PathVariable Long id, @PathVariable Long jobId) {
		Invoice invoice = findInvoice(id);
		jobRepository.findById(jobId)
			.filter(job -> job.getInvoice() != null && job.getInvoice().getId().equals(invoice.getId()))
			.ifPresent(job -> job.setInvoice(null));
		return "redirect:/invoices/" + id;
	}

	// Deletes the invoice. Its jobs are kept and go back to "not billed".
	@PostMapping("/invoices/{id}/delete")
	@Transactional
	public String deleteInvoice(@PathVariable Long id) {
		Invoice invoice = findInvoice(id);
		jobRepository.findByInvoiceOrderByDateAscIdAsc(invoice).forEach(job -> job.setInvoice(null));
		invoiceRepository.delete(invoice);
		return "redirect:/invoices";
	}

	private Invoice findInvoice(Long id) {
		return invoiceRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}
}
