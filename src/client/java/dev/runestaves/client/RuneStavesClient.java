package dev.runestaves.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.runestaves.RuneStaves;
import dev.runestaves.net.ManaQueryPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;

public class RuneStavesClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(RuneStaves.id("main"));
		KeyMapping showMana = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.runestaves.mana", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, category),
				KeyMappingContext.IN_GAME);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (showMana.consumeClick()) {
				if (ClientPlayNetworking.canSend(ManaQueryPayload.TYPE)) {
					ClientPlayNetworking.send(ManaQueryPayload.INSTANCE);
				}
			}
		});
	}
}
