package dev.runestaves.core;

/** Древесина задаёт запас маны и скорость восстановления. */
public enum Wood {
	OAK(60, 1.0F), DARK_OAK(90, 0.7F), CRIMSON(45, 1.5F);

	public final int capacity;
	public final float regenPerSecond;

	Wood(int capacity, float regenPerSecond) {
		this.capacity = capacity;
		this.regenPerSecond = regenPerSecond;
	}

	public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
	public static Wood byId(String id) { return valueOf(id.toUpperCase(java.util.Locale.ROOT)); }
}
