package com.johan.aptjobtracker;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// A photo attached to a job, stored in the database.
// Why the database and not a folder? Render's free plan wipes the disk every time
// the app restarts or redeploys, so files saved there would disappear. Neon keeps them.
// The phone shrinks photos before uploading (see js/app.js), so each is a few hundred KB.
@Entity
public class JobPhoto {
	public static final int MAX_BYTES = 10 * 1024 * 1024;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// For example "image/jpeg". Sent back to the browser so it knows how to show it.
	@Column(nullable = false)
	private String contentType;

	// The image itself. The length makes Hibernate pick a column type big enough.
	@Column(nullable = false, length = MAX_BYTES)
	private byte[] data;

	public JobPhoto() {}

	public JobPhoto(String contentType, byte[] data) {
		this.contentType = contentType;
		this.data = data;
	}

	public Long getId() {
		return id;
	}

	public String getContentType() {
		return contentType;
	}

	public byte[] getData() {
		return data;
	}
}
