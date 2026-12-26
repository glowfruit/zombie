package dev.zerohour;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server-authoritative motorcycle dashboard data. */
public record MotorcycleStatePayload(int fuel, int maxFuel, boolean lights)
        implements CustomPacketPayload {
    public static final Type<MotorcycleStatePayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ZeroHour.MOD_ID, "motorcycle_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MotorcycleStatePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, MotorcycleStatePayload::fuel,
                    ByteBufCodecs.VAR_INT, MotorcycleStatePayload::maxFuel,
                    ByteBufCodecs.BOOL, MotorcycleStatePayload::lights,
                    MotorcycleStatePayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
