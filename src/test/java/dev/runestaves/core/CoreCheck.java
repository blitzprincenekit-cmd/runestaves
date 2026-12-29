package dev.runestaves.core;

import java.util.List;

/** Запуск без Minecraft: см. README. */
public class CoreCheck {
	static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

	public static void main(String[] args) {
		check(SpellStats.of(School.LAPIS, List.of()).cost() == 14, "base cost");
		check(SpellStats.of(School.NETHERITE, List.of(Rune.ECHO, Rune.FROST, Rune.MIGHT)).cost() > Wood.CRIMSON.capacity, "crimson limit");
		check(SpellStats.of(School.LAPIS, List.of(Rune.THRIFT)).cost() < 14, "thrift");
		check(Mana.current(0, 0, Wood.OAK, Wood.OAK, 200) == 10F, "oak regen");
		check(Mana.current(0, 0, Wood.CRIMSON, Wood.DARK_OAK, 200) == 7F, "slower wood wins");
		check(Mana.current(80, 0, Wood.DARK_OAK, Wood.CRIMSON, 0) == 45F, "cap");
		for (School s : School.values()) check(SpellStats.of(s, List.of()).cost() <= Wood.CRIMSON.capacity, "every school usable");
		System.out.println("core: OK");
	}
}
