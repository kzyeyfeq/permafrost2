package com.permafrost.warmth;

import com.permafrost.Permafrost;
import com.permafrost.config.PermafrostConfig;
import com.permafrost.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Permafrost.MODID)
public class WarmthEvents {

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            WarmthProvider provider = new WarmthProvider();
            event.addCapability(WarmthProvider.ID, provider);
            event.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) return; // после смерти температура снова 100
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(WarmthProvider.WARMTH).ifPresent(old ->
                event.getEntity().getCapability(WarmthProvider.WARMTH).ifPresent(fresh -> fresh.copyFrom(old)));
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) return;
        if (!(event.player instanceof ServerPlayer sp)) return;
        if (sp.tickCount % 20 != 0) return;
        sp.getCapability(WarmthProvider.WARMTH).ifPresent(w -> {
            WarmthLogic.tickSecond(sp, w);
            ModNetwork.syncTo(sp, w);
        });
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        syncIfServer(event.getEntity());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        syncIfServer(event.getEntity());
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        syncIfServer(event.getEntity());
    }

    private static void syncIfServer(Player player) {
        if (player instanceof ServerPlayer sp) {
            sp.getCapability(WarmthProvider.WARMTH).ifPresent(w -> ModNetwork.syncTo(sp, w));
        }
    }

    /** Холод замедляет добычу; копание снега стоит тепла (на сервере). */
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();

        float mult = switch (WarmthLogic.stageFor(player)) {
            case COLD -> PermafrostConfig.MINING_MULT_COLD.get().floatValue();
            case HYPOTHERMIA -> PermafrostConfig.MINING_MULT_HYPOTHERMIA.get().floatValue();
            case FROSTBITE -> PermafrostConfig.MINING_MULT_FROSTBITE.get().floatValue();
            default -> 1.0F;
        };
        if (mult != 1.0F) {
            event.setNewSpeed(event.getNewSpeed() * mult);
        }

        if (!player.level.isClientSide && !player.isCreative()) {
            BlockState state = event.getState();
            if (state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.SNOW)) {
                double perSecond = player.getMainHandItem().getItem() instanceof ShovelItem
                        ? PermafrostConfig.TOOL_DIG_COST.get()
                        : PermafrostConfig.HAND_DIG_COST.get();
                float perTick = (float) (perSecond / 20.0D);
                player.getCapability(WarmthProvider.WARMTH).ifPresent(w -> w.addLoss(perTick));
            }
        }
    }

    /** Обморожение: входящий урон больше. */
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp
                && event.getSource() != DamageSource.FREEZE
                && WarmthLogic.stageFor(sp) == Stage.FROSTBITE) {
            event.setAmount((float) (event.getAmount() * PermafrostConfig.FROSTBITE_INCOMING_MULT.get()));
        }
    }
}
