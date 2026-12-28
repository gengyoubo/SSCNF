package github.com.gengyoubo.sscnf.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import github.com.gengyoubo.sscnf.client.ClientPacketHandlers;


/** Starts the expanding scan ring at a fixed world position. */
public record WorldDepthPulsePacket(ResourceLocation shader, Vec3 origin, int ticks, float range) implements CustomPacketPayload {
    public static final Type<WorldDepthPulsePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("shape_shifter_curse", "world_depth_pulse"));
    @Override public Type<WorldDepthPulsePacket> type() { return TYPE; }

    public static void encode(WorldDepthPulsePacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeResourceLocation(packet.shader);
        buffer.writeDouble(packet.origin.x).writeDouble(packet.origin.y).writeDouble(packet.origin.z);
        buffer.writeVarInt(packet.ticks);
        buffer.writeFloat(packet.range);
    }

    public static WorldDepthPulsePacket decode(RegistryFriendlyByteBuf buffer) {
        return new WorldDepthPulsePacket(buffer.readResourceLocation(),
                new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()), buffer.readVarInt(), buffer.readFloat());
    }

    public static void handle(WorldDepthPulsePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> ClientPacketHandlers.startDepthPulse(packet.shader, packet.origin, packet.ticks, packet.range));
    }
}
