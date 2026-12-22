package com.permafrost.network;

import com.permafrost.Permafrost;
import com.permafrost.warmth.PlayerWarmth;
import com.permafrost.warmth.WarmthLogic;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Permafrost.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, WarmthSyncPacket.class,
                WarmthSyncPacket::encode, WarmthSyncPacket::decode, WarmthSyncPacket::handle);
    }

    public static void syncTo(ServerPlayer player, PlayerWarmth warmth) {
        float v = warmth.get();
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new WarmthSyncPacket(v, WarmthLogic.stageOf(v).id, warmth.getRate()));
    }

    private ModNetwork() {}
}
