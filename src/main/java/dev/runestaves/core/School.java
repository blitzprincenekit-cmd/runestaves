package dev.runestaves.core;

/** Навершие задаёт школу: базовую цену, радиус, длительность. */
public enum School {
	AMETHYST(18, 4.0F, 60),
	LAPIS(14, 3.0F, 120),
	EMERALD(14, 3.0F, 100),
	NETHERITE(22, 1.5F, 100);

	public final int cost;
	public final float radius;
	public final int duration;

	School(int cost, float radius, int duration) {
		this.cost = cost;
		this.radius = radius;
		this.duration = duration;
	}

	public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
	public static School byId(String id) { return valueOf(id.toUpperCase(java.util.Locale.ROOT)); }
}
