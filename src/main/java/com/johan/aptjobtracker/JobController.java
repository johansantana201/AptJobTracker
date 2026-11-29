package com.johan.aptjobtracker;

import java.time.LocalDate;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.validation.Valid;

@Controller
public class JobController {

	private final JobRepository jobRepository;

	// Spring passes in the repository automatically (constructor injection).
	public JobController(JobRepository jobRepository) {
		this.jobRepository = jobRepository;
	}

	// Trims extra spaces from every text field, and turns empty text into null.
	// This keeps descriptions consistent ("Replace faucet " == "Replace faucet"),
	// which matters later for the repeat-job and last-price features.
	@InitBinder
	public void initBinder(WebDataBinder binder) {
		binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
	}

	// Opening the site goes straight to the job list.
	@GetMapping("/")
	public String home() {
		return "redirect:/jobs";
	}

	// List of all logged jobs, newest first.
	@GetMapping("/jobs")
	public String listJobs(Model model) {
		model.addAttribute("jobs", jobRepository.findAllByOrderByDateDescIdDesc());
		return "jobs";
	}

	// Empty "Log a job" form, with today's date already filled in.
	@GetMapping("/jobs/new")
	public String newJobForm(Model model) {
		Job job = new Job();
		job.setDate(LocalDate.now());
		model.addAttribute("job", job);
		return "job-form";
	}

	// Saves the submitted form. If something is missing, shows the form again with errors.
	@PostMapping("/jobs")
	public String saveJob(@Valid @ModelAttribute("job") Job job, BindingResult result) {
		if (result.hasErrors()) {
			return "job-form";
		}
		jobRepository.save(job);
		// Redirect so that refreshing the page doesn't submit the same job twice.
		return "redirect:/jobs";
	}
}
