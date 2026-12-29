package dev.runestaves.magic;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/** Только ванильные звуки, по строковому id. */
public final class Fx {
	private Fx() { }

	public static void sound(ServerPlayer player, String id, float pitch) {
		SoundEvent event = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.withDefaultNamespace(id));
		if (event != null) {
			player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
					event, SoundSource.PLAYERS, 0.8F, pitch);
		}
	}
}
