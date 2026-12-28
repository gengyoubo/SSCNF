package github.com.gengyoubo.sscnf.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import github.com.gengyoubo.sscnf.client.ClientPacketHandlers;

import java.util.UUID;

/** Marks one entity for the receiving player; bit n of the mask stands for marker slot n + 1. */
public record EntityMarkerPacket(UUID target, int slotMask, int ticks) implements CustomPacketPayload {
    public static final Type<EntityMarkerPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("shape_shifter_curse", "entity_marker"));
    @Override public Type<EntityMarkerPacket> type() { return TYPE; }

    public static void encode(EntityMarkerPacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeUUID(packet.target);
        buffer.writeShort(packet.slotMask);
        buffer.writeVarInt(packet.ticks);
    }

    public static EntityMarkerPacket decode(RegistryFriendlyByteBuf buffer) {
        return new EntityMarkerPacket(buffer.readUUID(), buffer.readUnsignedShort(), buffer.readVarInt());
    }

    public static void handle(EntityMarkerPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> ClientPacketHandlers.markEntity(packet.target, packet.slotMask, packet.ticks));
    }
}
