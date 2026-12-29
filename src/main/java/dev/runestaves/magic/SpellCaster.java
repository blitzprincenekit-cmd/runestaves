package dev.runestaves.magic;

import dev.runestaves.core.Mana;
import dev.runestaves.core.School;
import dev.runestaves.core.SpellStats;
import dev.runestaves.core.Wood;
import dev.runestaves.data.ManaState;
import dev.runestaves.data.StaffData;
import dev.runestaves.registry.ModContent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class SpellCaster {
	private SpellCaster() { }

	private static final int ANVIL_WARD = 6;

	private static float mana(ServerPlayer player, Wood held, long now) {
		ManaState state = player.getAttached(ModContent.MANA);
		return state == null ? held.capacity
				: Mana.current(state.mana(), state.tick(), state.wood(), held, now);
	}

	public static boolean cast(ServerPlayer player, ItemStack stack) {
		StaffData data = stack.get(ModContent.STAFF_DATA);
		if (data == null) return false;

		// Рунная наковальня гасит чары вокруг: POI-запрос вместо перебора блоков
		long wards = player.level().getPoiManager().getCountInRange(
				type -> type.is(ModContent.RUNE_ANVIL_POI),
				player.blockPosition(), ANVIL_WARD, PoiManager.Occupancy.ANY);
		if (wards > 0) return fail(player, Component.translatable("message.runestaves.warded"));

		SpellStats stats = data.stats();
		long now = player.level().getServer().overworld().getGameTime();
		float mana = mana(player, data.wood(), now);
		if (stats.cost() > data.wood().capacity) {
			return fail(player, Component.translatable("message.runestaves.too_costly"));
		}
		if (mana < stats.cost()) {
			return fail(player, Component.translatable("message.runestaves.no_mana", (int) mana, stats.cost()));
		}

		List<Vec3> points = shape(player, data.school(), stats);
		ZoneManager.add(player, data.school(), stats, points);

		float left = mana - stats.cost();
		player.setAttached(ModContent.MANA, new ManaState(left, now, data.wood()));
		player.getCooldowns().addCooldown(stack, 20 + stats.cost());
		player.sendOverlayMessage(Component.translatable("message.runestaves.mana", (int) left, data.wood().capacity));
		Fx.sound(player, switch (data.school()) {
			case AMETHYST -> "block.amethyst_block.chime";
			case LAPIS -> "block.glass.break";
			case EMERALD -> "item.trident.throw";
			case NETHERITE -> "entity.blaze.shoot";
		}, 1.0F);
		return true;
	}

	/** Огонь — дорожка от игрока к цели, остальные школы — круг в точке взгляда. */
	private static List<Vec3> shape(ServerPlayer player, School school, SpellStats stats) {
		Vec3 target = player.pick(stats.range(), 1.0F, false).getLocation();
		if (school != School.NETHERITE) return List.of(target);

		List<Vec3> trail = new ArrayList<>();
		Vec3 start = player.position();
		Vec3 flat = new Vec3(target.x - start.x, 0, target.z - start.z);
		Vec3 dir = flat.normalize();
		for (double d = 2.0; d <= flat.length(); d += 1.5) {
			trail.add(start.add(dir.scale(d)));
		}
		if (trail.isEmpty()) trail.add(target);
		return trail;
	}

	public static void showMana(ServerPlayer player) {
		StaffData data = player.getMainHandItem().get(ModContent.STAFF_DATA);
		if (data == null) return;
		long now = player.level().getServer().overworld().getGameTime();
		player.sendOverlayMessage(Component.translatable("message.runestaves.mana",
				(int) mana(player, data.wood(), now), data.wood().capacity));
	}

	private static boolean fail(ServerPlayer player, Component reason) {
		player.sendOverlayMessage(reason);
		Fx.sound(player, "block.fire.extinguish", 1.6F);
		return false;
	}
}
