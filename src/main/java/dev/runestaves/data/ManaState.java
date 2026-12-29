package dev.runestaves.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.runestaves.core.Wood;

public record ManaState(float mana, long tick, Wood wood) {
	public static final Codec<ManaState> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.FLOAT.fieldOf("mana").forGetter(ManaState::mana),
			Codec.LONG.fieldOf("tick").forGetter(ManaState::tick),
			Codec.STRING.xmap(Wood::byId, Wood::id).fieldOf("wood").forGetter(ManaState::wood)
	).apply(i, ManaState::new));
}
