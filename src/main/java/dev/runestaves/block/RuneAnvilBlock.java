package dev.runestaves.block;

import dev.runestaves.core.Rune;
import dev.runestaves.data.StaffData;
import dev.runestaves.magic.Fx;
import dev.runestaves.registry.ModContent;
import dev.runestaves.registry.ModEvents;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Посох в основной руке, во второй: руна — вставить; алмаз/осколок эха — открыть слот;
 * ножницы — вынуть последнюю руну (1 уровень опыта).
 */
public class RuneAnvilBlock extends Block {
	public RuneAnvilBlock(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
			Player player, InteractionHand hand, BlockHitResult hit) {
		StaffData data = stack.get(ModContent.STAFF_DATA);
		if (data == null || hand != InteractionHand.MAIN_HAND) {
			return super.useItemOn(stack, state, level, pos, player, hand, hit);
		}
		if (!(player instanceof ServerPlayer server)) return InteractionResult.SUCCESS;

		ItemStack off = player.getOffhandItem();
		Rune rune = ModContent.RUNES.entrySet().stream()
				.filter(e -> off.is(e.getValue())).map(Map.Entry::getKey).findFirst().orElse(null);

		if (rune != null) {
			if (data.runes().size() >= data.slots()) return say(server, "no_slot");
			if (data.runes().contains(rune)) return say(server, "duplicate");
			consume(player, off);
			stack.set(ModContent.STAFF_DATA, data.withRune(rune));
			ModEvents.onRuneSocketed(server, rune.id());
			Fx.sound(server, "block.enchantment_table.use", 1.0F);
		} else if (off.is(Items.DIAMOND) || off.is(Items.ECHO_SHARD)) {
			if (data.slots() >= StaffData.MAX_SLOTS) return say(server, "max_slots");
			Item needed = data.slots() == 1 ? Items.DIAMOND : Items.ECHO_SHARD;
			int levels = data.slots() == 1 ? 5 : 10;
			if (!off.is(needed)) return say(server, data.slots() == 1 ? "need_diamond" : "need_echo");
			if (!player.hasInfiniteMaterials()) {
				if (player.experienceLevel < levels) return say(server, "need_levels");
				player.giveExperienceLevels(-levels);
			}
			consume(player, off);
			stack.set(ModContent.STAFF_DATA, data.withExtraSlot());
			Fx.sound(server, "block.anvil.use", 1.2F);
		} else if (off.is(Items.SHEARS)) {
			if (data.runes().isEmpty()) return say(server, "no_runes");
			if (!player.hasInfiniteMaterials()) {
				if (player.experienceLevel < 1) return say(server, "need_levels");
				player.giveExperienceLevels(-1);
			}
			Item returned = ModContent.RUNES.get(data.runes().getLast());
			stack.set(ModContent.STAFF_DATA, data.withoutLastRune());
			player.getInventory().placeItemBackInInventory(new ItemStack(returned), Prediction.SERVER_ONLY);
			Fx.sound(server, "item.book.page_turn", 0.8F);
		} else {
			return say(server, "hint");
		}
		return InteractionResult.SUCCESS;
	}

	private static void consume(Player player, ItemStack stack) {
		if (!player.hasInfiniteMaterials()) stack.shrink(1);
	}

	private static InteractionResult say(ServerPlayer player, String key) {
		player.sendOverlayMessage(Component.translatable("message.runestaves." + key));
		return InteractionResult.SUCCESS;
	}
}
