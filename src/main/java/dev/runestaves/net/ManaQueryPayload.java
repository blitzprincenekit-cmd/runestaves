package dev.runestaves.net;

import dev.runestaves.RuneStaves;
import dev.runestaves.magic.SpellCaster;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Клиент только спрашивает; значение считает сервер и пишет над хотбаром. */
public record ManaQueryPayload() implements CustomPacketPayload {
	public static final ManaQueryPayload INSTANCE = new ManaQueryPayload();
	public static final Type<ManaQueryPayload> TYPE = new Type<>(RuneStaves.id("mana_query"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ManaQueryPayload> CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public Type<ManaQueryPayload> type() { return TYPE; }

	public static void register() {
		PayloadTypeRegistry.serverboundPlay().register(TYPE, CODEC);
		ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) -> SpellCaster.showMana(context.player()));
	}
}
