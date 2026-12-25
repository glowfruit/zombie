package dev.zerohour;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record GunReloadPayload(int nonce) implements CustomPacketPayload {
    public static final Type<GunReloadPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ZeroHour.MOD_ID, "reload_gun"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GunReloadPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, GunReloadPayload::nonce, GunReloadPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
