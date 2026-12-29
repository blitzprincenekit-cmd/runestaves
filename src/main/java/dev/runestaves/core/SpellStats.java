package dev.runestaves.core;

import java.util.List;

public record SpellStats(int cost, float radius, int duration, int power, int delay,
		int range, boolean echo, boolean frost) {

	public static SpellStats of(School school, List<Rune> runes) {
		float cost = school.cost;
		float radius = school.radius;
		float duration = school.duration;
		int power = 1, delay = 0, range = 12;
		boolean echo = false, frost = false;

		for (Rune rune : runes) {
			cost *= rune.costMultiplier;
			switch (rune) {
				case BREADTH -> radius += 1.5F;
				case DURATION -> duration *= 1.5F;
				case MIGHT -> power++;
				case DELAY -> delay += 30;
				case REACH -> range += 8;
				case THRIFT -> duration *= 0.6F;
				case ECHO -> echo = true;
				case FROST -> frost = true;
			}
		}
		return new SpellStats((int) Math.ceil(cost - 0.001F), radius, Math.round(duration),
				power, delay, range, echo, frost);
	}
}
