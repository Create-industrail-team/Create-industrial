package net.createindustrialteam.createindustrial.network;

import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record WelderFeedback(ResourceLocation dimension, int hand, int slot, int outcome,
                             BlockPos first, BlockPos second) implements CustomPacketPayload {
    public static final int STARTED = 0, ASSEMBLED = 1, INVALID = 2, CLEARED = 3, ALREADY = 4, RELEASED = 5;
    public static final Type<WelderFeedback> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CreateIndustrial.MODID, "welder_feedback"));
    public static final StreamCodec<RegistryFriendlyByteBuf, WelderFeedback> CODEC = new StreamCodec<>() {
        @Override public WelderFeedback decode(RegistryFriendlyByteBuf buffer) {
            return new WelderFeedback(buffer.readResourceLocation(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readBlockPos(), buffer.readBlockPos());
        }
        @Override public void encode(RegistryFriendlyByteBuf buffer, WelderFeedback value) {
            buffer.writeResourceLocation(value.dimension());
            buffer.writeVarInt(value.hand()); buffer.writeVarInt(value.slot());
            buffer.writeVarInt(value.outcome()); buffer.writeBlockPos(value.first());
            buffer.writeBlockPos(value.second());
        }
    };
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
