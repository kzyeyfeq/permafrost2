package com.permafrost.network;

import com.permafrost.warmth.ClientWarmthData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class WarmthSyncPacket {
    private final float value;
    private final int stage;

    public WarmthSyncPacket(float value, int stage) {
        this.value = value;
        this.stage = stage;
    }

    public static void encode(WarmthSyncPacket msg, FriendlyByteBuf buf) {
        buf.writeFloat(msg.value);
        buf.writeByte(msg.stage);
    }

    public static WarmthSyncPacket decode(FriendlyByteBuf buf) {
        return new WarmthSyncPacket(buf.readFloat(), buf.readByte());
    }

    public static void handle(WarmthSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ClientWarmthData.value = msg.value;
            ClientWarmthData.stage = msg.stage;
        });
        ctx.get().setPacketHandled(true);
    }
}
