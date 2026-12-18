package com.johan.aptjobtracker;

import java.time.Duration;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PhotoController {

	private final JobPhotoRepository photoRepository;

	public PhotoController(JobPhotoRepository photoRepository) {
		this.photoRepository = photoRepository;
	}

	// Sends a job's photo to the browser, e.g. <img src="/photos/12">.
	// Like every page except the login, this needs a login (see SecurityConfig).
	@GetMapping("/photos/{id}")
	public ResponseEntity<byte[]> photo(@PathVariable Long id) {
		JobPhoto photo = photoRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		return ResponseEntity.ok()
			.contentType(MediaType.parseMediaType(photo.getContentType()))
			// A photo never changes (a new photo gets a new id), so his phone can
			// keep a copy for a month instead of downloading it every time.
			// "private" means only his browser may cache it, not shared caches.
			.cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePrivate())
			.body(photo.getData());
	}
}
