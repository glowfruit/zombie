package dev.zerohour;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record MotorcycleActionPayload(int action) implements CustomPacketPayload {
    public static final Type<MotorcycleActionPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(ZeroHour.MOD_ID, "motorcycle_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MotorcycleActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    MotorcycleActionPayload::action,
                    MotorcycleActionPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
