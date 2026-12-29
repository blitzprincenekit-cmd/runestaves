package dev.runestaves.item;

import dev.runestaves.magic.SpellCaster;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class StaffItem extends Item {
	public StaffItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer
				&& !SpellCaster.cast(serverPlayer, player.getItemInHand(hand))) {
			return InteractionResult.FAIL;
		}
		return InteractionResult.SUCCESS; // ванильный взмах рукой
	}
}
