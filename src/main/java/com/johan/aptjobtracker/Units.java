package com.johan.aptjobtracker;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// The two buildings he looks after, and how a typed unit is matched to an apartment.
public final class Units {

	// Building 307 has apartments A-F on every floor, and 309 has G-L.
	// Since no letter is shared, "3B" alone tells you it's building 307, floor 3.
	public record Building(String number, String letters) {}

	public static final List<Building> BUILDINGS = List.of(
		new Building("307", "ABCDEF"),
		new Building("309", "GHIJKL"));

	public static final int FLOORS = 5;

	private Units() {}

	// Turns whatever he typed into a key for matching: "apt 3b", "#3B" and "3B"
	// all become "3B". The unit is still saved exactly as he typed it.
	public static String key(String unit) {
		if (unit == null) {
			return "";
		}
		String key = unit.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "");
		if (key.startsWith("APT")) {
			key = key.substring(3);
		}
		return key;
	}

	// Every apartment, like "1A" ... "5L". Used for the unit suggestions on the form.
	public static List<String> allApartments() {
		List<String> units = new ArrayList<>();
		for (Building building : BUILDINGS) {
			for (int floor = 1; floor <= FLOORS; floor++) {
				for (char letter : building.letters().toCharArray()) {
					units.add(floor + "" + letter);
				}
			}
		}
		return units;
	}
}
