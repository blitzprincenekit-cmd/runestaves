package dev.runestaves.magic;

import dev.runestaves.core.School;
import dev.runestaves.core.SpellStats;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Один обработчик на мир; без активных зон он ничего не делает. */
public final class ZoneManager {
	private ZoneManager() { }

	private static final int PERIOD = 5;
	private static final int ECHO_PAUSE = 20;
	private static final int MAX_PER_PLAYER = 3;
	private static final List<SpellZone> ZONES = new ArrayList<>();

	public static void add(ServerPlayer player, School school, SpellStats stats, List<Vec3> points) {
		ServerLevel level = player.level();
		long start = level.getGameTime() + stats.delay();
		List<SpellZone> own = ZONES.stream().filter(z -> z.owner().equals(player.getUUID())
				&& !z.echo()).toList();
		if (own.size() >= MAX_PER_PLAYER) ZONES.remove(own.getFirst());

		UUID owner = player.getUUID();
		boolean build = player.mayBuild();
		ZONES.add(new SpellZone(level.dimension(), owner, school, stats, points,
				start, start + stats.duration(), build, false));
		if (stats.echo()) {
			long again = start + stats.duration() + ECHO_PAUSE;
			ZONES.add(new SpellZone(level.dimension(), owner, school, stats, points,
					again, again + stats.duration() / 2, build, true));
		}
	}

	public static void register() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (ZONES.isEmpty()) return;
			long now = level.getGameTime();
			ZONES.removeIf(z -> z.dimension() == level.dimension() && now >= z.end());
			if (now % PERIOD != 0) return;
			for (SpellZone zone : ZONES) {
				if (zone.dimension() == level.dimension()) zone.apply(level, now);
			}
		});
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> ZONES.clear());
	}
}
