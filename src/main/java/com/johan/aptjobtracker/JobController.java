package com.johan.aptjobtracker;

import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;

@Controller
public class JobController {

	private final JobRepository jobRepository;
	private final JobPhotoRepository photoRepository;
	private final ZoneId timezone;

	// Spring passes in the repositories and the app.timezone setting automatically
	// (constructor injection).
	public JobController(JobRepository jobRepository, JobPhotoRepository photoRepository,
			@Value("${app.timezone}") String timezone) {
		this.jobRepository = jobRepository;
		this.photoRepository = photoRepository;
		this.timezone = ZoneId.of(timezone);
	}

	@InitBinder("job")
	public void initBinder(WebDataBinder binder) {
		// Trims extra spaces from every text field, and turns empty text into null.
		binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
		// Only these fields can be filled in from the form. Without this, someone could
		// add "invoice.id=..." or "photoId=..." to the request and change things the
		// form doesn't offer. The controller sets those itself.
		binder.setAllowedFields("date", "unit", "description", "quantity", "unitPrice");
	}

	// Opening the site goes straight to the job list.
	@GetMapping("/")
	public String home() {
		return "redirect:/jobs";
	}

	// All logged jobs, newest first. Optional filters:
	//   ?unit=3B  only that apartment (from the Buildings tab)
	//   ?q=faucet search the unit and description
	// Filtering happens in Java rather than SQL: one building logs a few hundred
	// jobs a year, so this stays fast and the code stays simple.
	@GetMapping("/jobs")
	public String listJobs(@RequestParam(required = false) String unit,
			@RequestParam(required = false) String q, Model model) {
		String unitKey = Units.key(unit);
		String search = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);

		List<Job> jobs = jobRepository.findAllByOrderByDateDescIdDesc().stream()
			.filter(job -> unitKey.isEmpty() || Units.key(job.getUnit()).equals(unitKey))
			.filter(job -> search.isEmpty()
				|| job.getDescription().toLowerCase(Locale.ROOT).contains(search)
				|| job.getUnit().toLowerCase(Locale.ROOT).contains(search))
			.toList();

		model.addAttribute("jobs", jobs);
		model.addAttribute("unit", unitKey.isEmpty() ? null : unitKey);
		model.addAttribute("q", search.isEmpty() ? null : q.trim());
		model.addAttribute("tab", "jobs");
		return "jobs";
	}

	// Empty "Log a job" form, with today's date already filled in.
	// ?unit=3B pre-fills the unit (the Buildings tab links here).
	@GetMapping("/jobs/new")
	public String newJobForm(@RequestParam(required = false) String unit, Model model) {
		Job job = new Job();
		// "Today" in his timezone, not the server's (Render runs on UTC).
		job.setDate(LocalDate.now(timezone));
		job.setUnit(unit);
		model.addAttribute("job", job);
		return showForm(model);
	}

	// Saves a new job. If something is missing, shows the form again with errors.
	@PostMapping("/jobs")
	@Transactional
	public String createJob(@Valid @ModelAttribute("job") Job job, BindingResult result,
			@RequestParam(required = false) MultipartFile photo, Model model) {
		String photoError = checkPhoto(photo);
		if (result.hasErrors() || photoError != null) {
			model.addAttribute("photoError", photoMessage(photo, photoError));
			return showForm(model);
		}
		job.setPhotoId(savePhoto(photo));
		jobRepository.save(job);
		// Redirect so that refreshing the page doesn't submit the same job twice.
		return "redirect:/jobs";
	}

	// One job, opened for viewing and editing (this is how he prices a job later).
	@GetMapping("/jobs/{id}")
	public String editJobForm(@PathVariable Long id, Model model) {
		model.addAttribute("job", findJob(id));
		return showForm(model);
	}

	// Saves changes to an existing job.
	@PostMapping("/jobs/{id}")
	@Transactional
	public String updateJob(@PathVariable Long id,
			@Valid @ModelAttribute("job") Job form, BindingResult result,
			@RequestParam(required = false) MultipartFile photo,
			@RequestParam(defaultValue = "false") boolean removePhoto,
			Model model) {
		Job job = findJob(id);
		String photoError = checkPhoto(photo);
		if (result.hasErrors() || photoError != null) {
			// The form only sends the editable fields; put back the rest
			// so the page can still show the photo and invoice.
			form.setId(job.getId());
			form.setPhotoId(job.getPhotoId());
			form.setInvoice(job.getInvoice());
			model.addAttribute("photoError", photoMessage(photo, photoError));
			return showForm(model);
		}

		// Copy over only the fields the form is allowed to change.
		job.setDate(form.getDate());
		job.setUnit(form.getUnit());
		job.setDescription(form.getDescription());
		job.setQuantity(form.getQuantity());
		job.setUnitPrice(form.getUnitPrice());

		// A new photo replaces the old one; "Remove photo" deletes it.
		boolean newPhoto = photo != null && !photo.isEmpty();
		if ((newPhoto || removePhoto) && job.getPhotoId() != null) {
			photoRepository.deleteById(job.getPhotoId());
			job.setPhotoId(null);
		}
		if (newPhoto) {
			job.setPhotoId(savePhoto(photo));
		}

		jobRepository.save(job);
		return "redirect:/jobs";
	}

	// Deletes a job (and its photo). The page asks "Are you sure?" first.
	@PostMapping("/jobs/{id}/delete")
	@Transactional
	public String deleteJob(@PathVariable Long id) {
		Job job = findJob(id);
		if (job.getPhotoId() != null) {
			photoRepository.deleteById(job.getPhotoId());
		}
		jobRepository.delete(job);
		return "redirect:/jobs";
	}

	private String showForm(Model model) {
		// Suggestions for the unit box ("1A" ... "5L"), so he can tap instead of type.
		model.addAttribute("apartments", Units.allApartments());
		model.addAttribute("tab", "jobs");
		return "job-form";
	}

	private Job findJob(Long id) {
		// An unknown id shows the "Page not found" error page.
		return jobRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	// Returns an error message if the uploaded file isn't usable, or null if it's fine
	// (no photo at all is fine too: the photo is optional).
	private String checkPhoto(MultipartFile photo) {
		if (photo == null || photo.isEmpty()) {
			return null;
		}
		String type = photo.getContentType();
		if (type == null || !type.startsWith("image/")) {
			return "That file isn't a photo. Pick a picture instead.";
		}
		if (photo.getSize() > JobPhoto.MAX_BYTES) {
			return "That photo is too big (the limit is 10 MB).";
		}
		return null;
	}

	// What to say under the photo field when the form is shown again with errors.
	// Browsers never keep a chosen file after a page reload, so if he had picked
	// a photo, tell him to pick it again.
	private String photoMessage(MultipartFile photo, String photoError) {
		if (photoError != null) {
			return photoError;
		}
		if (photo != null && !photo.isEmpty()) {
			return "Fix the fields above, then pick the photo again.";
		}
		return null;
	}

	// Saves the photo and returns its id, or null if there was no photo.
	private Long savePhoto(MultipartFile photo) {
		if (photo == null || photo.isEmpty()) {
			return null;
		}
		try {
			return photoRepository.save(new JobPhoto(photo.getContentType(), photo.getBytes())).getId();
		} catch (IOException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Couldn't read the photo", e);
		}
	}
}
