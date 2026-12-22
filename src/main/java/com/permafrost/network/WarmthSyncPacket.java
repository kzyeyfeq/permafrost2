package com.permafrost.network;

import com.permafrost.warmth.ClientWarmthData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class WarmthSyncPacket {
    private final float value;
    private final int stage;
    private final float rate;

    public WarmthSyncPacket(float value, int stage, float rate) {
        this.value = value;
        this.stage = stage;
        this.rate = rate;
    }

    public static void encode(WarmthSyncPacket msg, FriendlyByteBuf buf) {
        buf.writeFloat(msg.value);
        buf.writeByte(msg.stage);
        buf.writeFloat(msg.rate);
    }

    public static WarmthSyncPacket decode(FriendlyByteBuf buf) {
        return new WarmthSyncPacket(buf.readFloat(), buf.readByte(), buf.readFloat());
    }

    public static void handle(WarmthSyncPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ClientWarmthData.value = msg.value;
            ClientWarmthData.stage = msg.stage;
            ClientWarmthData.rate = msg.rate;
        });
        ctx.get().setPacketHandled(true);
    }
}
