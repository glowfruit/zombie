package dev.zerohour;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record GunFirePayload(int nonce) implements CustomPacketPayload {
    public static final Type<GunFirePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ZeroHour.MOD_ID, "fire_gun"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GunFirePayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, GunFirePayload::nonce, GunFirePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
