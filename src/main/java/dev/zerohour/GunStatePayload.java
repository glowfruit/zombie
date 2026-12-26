package dev.zerohour;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server-authoritative magazine, reserve-ammo and hit feedback for the weapon HUD. */
public record GunStatePayload(
        String gunId,
        int magazine,
        int capacity,
        int reserve,
        int reloadTicks,
        boolean hit
) implements CustomPacketPayload {
    public static final Type<GunStatePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ZeroHour.MOD_ID, "gun_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GunStatePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, GunStatePayload::gunId,
                    ByteBufCodecs.VAR_INT, GunStatePayload::magazine,
                    ByteBufCodecs.VAR_INT, GunStatePayload::capacity,
                    ByteBufCodecs.VAR_INT, GunStatePayload::reserve,
                    ByteBufCodecs.VAR_INT, GunStatePayload::reloadTicks,
                    ByteBufCodecs.BOOL, GunStatePayload::hit,
                    GunStatePayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
