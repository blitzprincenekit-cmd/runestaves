package dev.runestaves.core;

/** Новая руна = новая константа, рецепт, модель и строка перевода. */
public enum Rune {
	BREADTH(1.35F), DURATION(1.30F), MIGHT(1.40F), DELAY(0.80F),
	REACH(1.15F), THRIFT(0.70F), ECHO(1.60F), FROST(1.50F);

	public final float costMultiplier;

	Rune(float costMultiplier) { this.costMultiplier = costMultiplier; }

	public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
	public static Rune byId(String id) { return valueOf(id.toUpperCase(java.util.Locale.ROOT)); }
}
