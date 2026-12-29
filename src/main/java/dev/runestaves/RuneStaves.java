package dev.runestaves;

import dev.runestaves.magic.ZoneManager;
import dev.runestaves.net.ManaQueryPayload;
import dev.runestaves.registry.ModContent;
import dev.runestaves.registry.ModEvents;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class RuneStaves implements ModInitializer {
	public static final String MOD_ID = "runestaves";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModContent.init();
		ManaQueryPayload.register();
		ModEvents.register();
		ZoneManager.register();
	}
}
