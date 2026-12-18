package com.johan.aptjobtracker;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BuildingController {

	// One apartment square on the Buildings tab.
	public record Apartment(String unit, int jobCount, int unbilledCount, LocalDate lastJob) {}

	// One row of apartments. Floors are listed top (5) to bottom (1), like the real building.
	public record Floor(int number, List<Apartment> apartments) {}

	public record BuildingView(String number, String firstLetter, String lastLetter, List<Floor> floors) {}

	// Jobs whose unit isn't an apartment (e.g. "Boiler room", "Lobby").
	public record OtherPlace(String unit, int jobCount) {}

	// Running totals for one unit while going through the jobs.
	private static final class Tally {
		String label;
		int jobs;
		int unbilled;
		LocalDate last;
	}

	private final JobRepository jobRepository;

	public BuildingController(JobRepository jobRepository) {
		this.jobRepository = jobRepository;
	}

	@GetMapping("/buildings")
	public String buildings(Model model) {
		// Count the jobs for every unit, matching "apt 3b" and "3B" as the same unit.
		Map<String, Tally> tallies = new LinkedHashMap<>();
		for (Job job : jobRepository.findAllByOrderByDateDescIdDesc()) {
			Tally tally = tallies.computeIfAbsent(Units.key(job.getUnit()), key -> new Tally());
			if (tally.label == null) {
				tally.label = job.getUnit();
			}
			tally.jobs++;
			if (job.getInvoice() == null) {
				tally.unbilled++;
			}
			if (tally.last == null || job.getDate().isAfter(tally.last)) {
				tally.last = job.getDate();
			}
		}

		List<BuildingView> buildings = new ArrayList<>();
		for (Units.Building building : Units.BUILDINGS) {
			List<Floor> floors = new ArrayList<>();
			for (int floor = Units.FLOORS; floor >= 1; floor--) {
				List<Apartment> apartments = new ArrayList<>();
				for (char letter : building.letters().toCharArray()) {
					String unit = floor + "" + letter;
					// remove() so whatever is left over afterwards is "other places".
					Tally tally = tallies.remove(unit);
					apartments.add(tally == null
						? new Apartment(unit, 0, 0, null)
						: new Apartment(unit, tally.jobs, tally.unbilled, tally.last));
				}
				floors.add(new Floor(floor, apartments));
			}
			String letters = building.letters();
			buildings.add(new BuildingView(building.number(),
				letters.substring(0, 1), letters.substring(letters.length() - 1), floors));
		}

		List<OtherPlace> others = tallies.values().stream()
			.map(tally -> new OtherPlace(tally.label, tally.jobs))
			.toList();

		model.addAttribute("buildings", buildings);
		model.addAttribute("others", others);
		model.addAttribute("tab", "buildings");
		return "buildings";
	}
}
