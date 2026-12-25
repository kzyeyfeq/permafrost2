package com.permafrost.world;

import com.permafrost.Permafrost;
import com.permafrost.config.PermafrostConfig;
import com.permafrost.entity.CarcassEntity;
import com.permafrost.entity.FrostElemental;
import com.permafrost.entity.FrostOrbEntity;
import com.permafrost.entity.FrostSpider;
import com.permafrost.entity.FrostZombie;
import com.permafrost.registry.ModEntities;
import com.permafrost.registry.ModItems;
import com.permafrost.warmth.WarmthProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Туши вместо дропа, дроп ледяных мобов, холод от атак, враждебные волки и медведи, тёплая еда. */
@Mod.EventBusSubscriber(modid = Permafrost.MODID)
public class MobHandlers {

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        LivingEntity mob = event.getEntity();
        Level level = mob.level;
        if (level.isClientSide) return;

        if (mob instanceof FrostElemental) {
            add(event, ModItems.ICE_SHARD.get(), 1 + level.random.nextInt(3));
            add(event, ModItems.FROST_ESSENCE.get(), 1);
            return;
        }
        if (mob instanceof FrostSpider) {
            add(event, Items.STRING, 1 + level.random.nextInt(2));
            add(event, ModItems.ICE_SHARD.get(), level.random.nextInt(2));
            return;
        }
        if (mob instanceof FrostZombie) {
            add(event, Items.ROTTEN_FLESH, level.random.nextInt(3));
            add(event, ModItems.ICE_SHARD.get(), level.random.nextInt(3));
            return;
        }
        if (!WorldUtil.isPermafrostBiome(level, mob.blockPosition())) return;

        if (mob instanceof Sheep || mob instanceof Rabbit || mob instanceof Wolf || mob instanceof PolarBear) {
            if (mob.isBaby()) return;
            int variant = 0;
            if (mob instanceof Sheep sheep) variant = sheep.getColor().getId();
            if (mob instanceof Rabbit rabbit) variant = rabbit.getRabbitType();
            CarcassEntity carcass = new CarcassEntity(ModEntities.CARCASS.get(), level);
            carcass.setPos(mob.getX(), mob.getY(), mob.getZ());
            carcass.setYRot(mob.getYRot());
            carcass.setup(EntityType.getKey(mob.getType()).toString(), variant);
            level.addFreshEntity(carcass);
            event.setCanceled(true); // вместо обычного дропа остаётся туша
            return;
        }

        if (mob instanceof Stray) {
            add(event, ModItems.ICE_SHARD.get(), level.random.nextInt(3));
        }
    }

    private static void add(LivingDropsEvent event, Item item, int count) {
        if (count <= 0) return;
        LivingEntity mob = event.getEntity();
        event.getDrops().add(new ItemEntity(mob.level, mob.getX(), mob.getY(), mob.getZ(), new ItemStack(item, count)));
    }

    /** Атаки ледяных существ отнимают тепло. */
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || sp.isCreative()) return;
        Entity attacker = event.getSource().getEntity();
        float cold = 0.0F;
        if (attacker instanceof FrostElemental) {
            cold = event.getSource().getDirectEntity() instanceof FrostOrbEntity
                    ? PermafrostConfig.ELEMENTAL_ORB_COLD.get().floatValue()
                    : PermafrostConfig.ELEMENTAL_RAM_COLD.get().floatValue();
        } else if (attacker instanceof Stray) {
            cold = PermafrostConfig.STRAY_HIT_COLD.get().floatValue();
        } else if (attacker instanceof Zombie) {
            cold = PermafrostConfig.ZOMBIE_HIT_COLD.get().floatValue();
        }
        if (cold <= 0.0F) return;
        float loss = cold;
        sp.getCapability(WarmthProvider.WARMTH).ifPresent(w -> w.addLoss(loss));
    }

    /** Жареная баранина и крольчатина (ванильные) тоже согревают. */
    @SubscribeEvent
    public static void onFinishEating(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ItemStack food = event.getItem();
        if (food.is(Items.COOKED_MUTTON) || food.is(Items.COOKED_RABBIT)) {
            float gain = PermafrostConfig.COOKED_MEAT_WARMTH.get().floatValue();
            sp.getCapability(WarmthProvider.WARMTH).ifPresent(w -> w.add(gain));
        }
    }

    /** Волки и белые медведи в мире мода нападают сами. Биом проверяется уже во время поиска цели. */
    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        Entity entity = event.getEntity();
        if (entity instanceof Wolf wolf) {
            wolf.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(wolf, Player.class, 10, true, false,
                    target -> !wolf.isTame() && WorldUtil.isPermafrostBiome(wolf.level, wolf.blockPosition())));
        } else if (entity instanceof PolarBear bear) {
            Mob mob = bear;
            mob.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(mob, Player.class, 10, true, false,
                    target -> !bear.isBaby() && WorldUtil.isPermafrostBiome(bear.level, bear.blockPosition())));
        }
    }
}
