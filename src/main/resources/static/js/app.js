// Small bits of behavior for the pages. Everything still works without this file;
// it only makes things nicer (show password, photo preview and shrinking, tick-all).

// ---- "Show" button next to the password ----
document.querySelectorAll('[data-toggle-password]').forEach(function (button) {
	var input = document.getElementById(button.dataset.togglePassword);
	button.addEventListener('click', function () {
		var showing = input.type === 'text';
		input.type = showing ? 'password' : 'text';
		button.textContent = showing ? 'Show' : 'Hide';
		button.setAttribute('aria-pressed', String(!showing));
		input.focus();
	});
});

// ---- Photo: preview it, and shrink it before uploading ----
// An iPhone photo is 3-5 MB. Shrinking it to 1600px wide makes it about 300 KB:
// still sharp enough to see what was fixed, much faster to upload on cell data,
// and it keeps the free database from filling up.
var MAX_SIDE = 1600;

document.querySelectorAll('[data-photo-input]').forEach(function (input) {
	var form = input.form;
	var preview = form.querySelector('[data-photo-preview]');
	var label = form.querySelector('[data-photo-label]');
	var submit = form.querySelector('[data-submit]');

	input.addEventListener('change', function () {
		var file = input.files[0];
		if (!file) {
			preview.hidden = true;
			return;
		}
		label.textContent = 'Getting photo ready…';
		submit.disabled = true; // don't send until the smaller version is ready

		shrink(file)
			.then(function (smaller) {
				// Swap the chosen file for the smaller one. If the browser can't, the
				// original is uploaded instead (the server accepts up to 10 MB).
				try {
					var list = new DataTransfer();
					list.items.add(smaller);
					input.files = list.files;
				} catch (e) { /* keep the original */ }
			})
			.catch(function () { /* couldn't shrink it: keep the original */ })
			.then(function () {
				preview.src = URL.createObjectURL(input.files[0]);
				preview.hidden = false;
				label.textContent = 'Change photo';
				submit.disabled = false;
			});
	});
});

function shrink(file) {
	return createImageBitmap(file).then(function (image) {
		var scale = Math.min(1, MAX_SIDE / Math.max(image.width, image.height));
		var canvas = document.createElement('canvas');
		canvas.width = Math.round(image.width * scale);
		canvas.height = Math.round(image.height * scale);
		canvas.getContext('2d').drawImage(image, 0, 0, canvas.width, canvas.height);
		return new Promise(function (resolve, reject) {
			canvas.toBlob(function (blob) {
				if (!blob) { reject(); return; }
				var name = file.name.replace(/\.[^.]*$/, '') + '.jpg';
				resolve(new File([blob], name, { type: 'image/jpeg' }));
			}, 'image/jpeg', 0.8);
		});
	});
}

// ---- New invoice: "tick all" box and a live count on the button ----
document.querySelectorAll('[data-invoice-form]').forEach(function (form) {
	var all = form.querySelector('[data-check-all]');
	var boxes = form.querySelectorAll('input[name="jobIds"]');
	var button = form.querySelector('[data-invoice-submit]');

	function update() {
		var ticked = Array.prototype.filter.call(boxes, function (b) { return b.checked; }).length;
		button.textContent = 'Create invoice (' + ticked + (ticked === 1 ? ' job)' : ' jobs)');
		button.disabled = ticked === 0;
		all.checked = ticked === boxes.length;
		all.indeterminate = ticked > 0 && ticked < boxes.length;
	}

	all.addEventListener('change', function () {
		boxes.forEach(function (b) { b.checked = all.checked; });
		update();
	});
	boxes.forEach(function (b) { b.addEventListener('change', update); });
	update();
});
