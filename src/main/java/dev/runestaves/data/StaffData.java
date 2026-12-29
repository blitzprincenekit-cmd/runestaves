package dev.runestaves.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.runestaves.core.Rune;
import dev.runestaves.core.School;
import dev.runestaves.core.SpellStats;
import dev.runestaves.core.Wood;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

public record StaffData(Wood wood, School school, int slots, List<Rune> runes) implements TooltipProvider {
	public static final int MAX_SLOTS = 3;

	public static final Codec<StaffData> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.STRING.xmap(Wood::byId, Wood::id).fieldOf("wood").forGetter(StaffData::wood),
			Codec.STRING.xmap(School::byId, School::id).fieldOf("school").forGetter(StaffData::school),
			Codec.intRange(1, MAX_SLOTS).optionalFieldOf("slots", 1).forGetter(StaffData::slots),
			Codec.STRING.xmap(Rune::byId, Rune::id).listOf().optionalFieldOf("runes", List.of()).forGetter(StaffData::runes)
	).apply(i, StaffData::new));

	public StaffData {
		runes = List.copyOf(runes);
	}

	public SpellStats stats() { return SpellStats.of(school, runes); }

	public StaffData withRune(Rune rune) {
		List<Rune> next = new ArrayList<>(runes);
		next.add(rune);
		return new StaffData(wood, school, slots, next);
	}

	public StaffData withoutLastRune() {
		return new StaffData(wood, school, slots, runes.subList(0, runes.size() - 1));
	}

	public StaffData withExtraSlot() {
		return new StaffData(wood, school, slots + 1, runes);
	}

	@Override
	public void addToTooltip(Item.TooltipContext context, Consumer<Component> out, TooltipFlag flag, DataComponentGetter components) {
		out.accept(Component.translatable("school.runestaves." + school.id()).withStyle(ChatFormatting.GRAY));
		out.accept(Component.translatable("wood.runestaves." + wood.id()).withStyle(ChatFormatting.GRAY));
		out.accept(Component.translatable("tooltip.runestaves.slots", runes.size(), slots, stats().cost()).withStyle(ChatFormatting.DARK_AQUA));
		for (Rune rune : runes) {
			out.accept(Component.translatable("item.runestaves.rune_" + rune.id()).withStyle(ChatFormatting.DARK_PURPLE));
		}
	}
}
