package dev.runestaves.core;

/**
 * Мана не тикает: хранится значение и время, остаток считается при обращении.
 * Берётся МЕДЛЕННАЯ из двух древесин (прошлый и текущий посох), чтобы нельзя было
 * колдовать быстрым посохом, а копить на ёмком.
 */
public final class Mana {
	private Mana() { }

	public static float current(float stored, long storedTick, Wood lastWood, Wood held, long now) {
		float rate = Math.min(lastWood.regenPerSecond, held.regenPerSecond) / 20.0F;
		long elapsed = Math.max(0, now - storedTick);
		return Math.min(held.capacity, stored + elapsed * rate);
	}
}
