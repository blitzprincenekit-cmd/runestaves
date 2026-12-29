package dev.runestaves.registry;

import dev.runestaves.RuneStaves;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.advancement.v1.AdvancementEvents;
import net.fabricmc.fabric.api.advancement.v1.FabricAdvancementBuilder;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.ImpossibleTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public final class ModEvents {
	private ModEvents() { }

	private static final float SHARD_CHANCE = 0.30F;
	private static final Identifier FROSTBITE = Identifier.withDefaultNamespace("frostbite");
	private static final Identifier ENCHANTER = Identifier.withDefaultNamespace("story/enchant_item");
	public static final String SOCKETED = "runestaves:socketed";

	public static void register() {
		// Морозный осколок: «термический удар» — игрок добивает ГОРЯЩЕГО Frostbite
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (!(entity.level() instanceof ServerLevel level)) return;
			if (!FROSTBITE.equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()))) return;
			if (!entity.isOnFire() || !(source.getEntity() instanceof ServerPlayer)) return;
			if (entity.getRandom().nextFloat() >= SHARD_CHANCE) return;
			level.addFreshEntity(new ItemEntity(level, entity.getX(), entity.getY() + 0.5, entity.getZ(),
					new ItemStack(ModContent.FROST_SHARD)));
		});

		// Скрытый АЛЬТЕРНАТИВНЫЙ критерий «Чародея» (OR): ванильный прогресс не усложняется
		AdvancementEvents.MODIFY.register((id, builder, source, registries) -> {
			if (!ENCHANTER.equals(id)) return;
			FabricAdvancementBuilder access = (FabricAdvancementBuilder) (Object) builder;
			List<List<String>> groups = new ArrayList<>(access.getRequirements().requirements());
			if (groups.size() != 1) return; // другой мод уже изменил структуру — не вмешиваемся
			List<String> anyOf = new ArrayList<>(groups.get(0));
			anyOf.add(SOCKETED);
			builder.addCriterion(SOCKETED,
					CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()));
			builder.requirements(new AdvancementRequirements(List.of(anyOf)));
		});
	}

	public static void award(ServerPlayer player, Identifier id, String criterion) {
		var holder = player.level().getServer().getAdvancements().get(id);
		if (holder != null) player.getAdvancements().award(holder, criterion);
	}

	public static void onRuneSocketed(ServerPlayer player, String runeId) {
		award(player, ENCHANTER, SOCKETED);
		award(player, RuneStaves.id("all_runes"), runeId);
	}
}
