package dev.runestaves.registry;

import com.google.common.collect.ImmutableSet;
import dev.runestaves.RuneStaves;
import dev.runestaves.block.RuneAnvilBlock;
import dev.runestaves.core.Rune;
import dev.runestaves.core.School;
import dev.runestaves.core.Wood;
import dev.runestaves.data.ManaState;
import dev.runestaves.data.StaffData;
import dev.runestaves.item.StaffItem;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.nbt.NbtOps;

public final class ModContent {
	private ModContent() { }

	public static final DataComponentType<StaffData> STAFF_DATA = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE, RuneStaves.id("staff"),
			DataComponentType.<StaffData>builder()
					.persistent(StaffData.CODEC)
					.n.networkSynchronized(ByteBufCodecs.fromCodec(NbtOps.INSTANCE, StaffData.CODEC))
					.build());

	public static final AttachmentType<ManaState> MANA = AttachmentRegistry.create(
			RuneStaves.id("mana"), b -> b.persistent(ManaState.CODEC).copyOnDeath());

	public static final Item STAFF = item("staff", StaffItem::new, new Item.Properties().stacksTo(1));
	public static final Item FROST_SHARD = item("frost_shard", Item::new, new Item.Properties());
	public static final Map<Rune, Item> RUNES = new EnumMap<>(Rune.class);

	public static final Block RUNE_ANVIL = block("rune_anvil", RuneAnvilBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.LODESTONE).noOcclusion());

	public static final ResourceKey<PoiType> RUNE_ANVIL_POI =
			ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, RuneStaves.id("rune_anvil"));

	private static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, RuneStaves.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
	}

	private static Block block(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, RuneStaves.id(name));
		Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(props.setId(key)));
		item(name, p -> new BlockItem(block, p), new Item.Properties().useBlockDescriptionPrefix());
		return block;
	}

	public static ItemStack staffStack(Wood wood, School school) {
		ItemStack stack = new ItemStack(STAFF);
		stack.set(STAFF_DATA, new StaffData(wood, school, 1, List.of()));
		stack.set(DataComponents.CUSTOM_MODEL_DATA,
				new CustomModelData(List.of(), List.of(), List.of(wood.id(), school.id()), List.of()));
		return stack;
	}

	public static void init() {
		for (Rune rune : Rune.values()) {
			RUNES.put(rune, item("rune_" + rune.id(), Item::new, new Item.Properties().stacksTo(16)));
		}

		PoiTypes.register(RUNE_ANVIL_POI,
				ImmutableSet.copyOf(RUNE_ANVIL.getStateDefinition().getPossibleStates()), 0, 1);

		ItemComponentTooltipProviderRegistry.addLast(STAFF_DATA);

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, RuneStaves.id("main"), FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.runestaves"))
				.icon(() -> staffStack(Wood.OAK, School.AMETHYST))
				.displayItems((params, out) -> {
					for (Wood wood : Wood.values()) {
						for (School school : School.values()) {
							out.accept(staffStack(wood, school));
						}
					}
					RUNES.values().forEach(out::accept);
					out.accept(FROST_SHARD);
					out.accept(RUNE_ANVIL);
				})
				.build());
	}
}
