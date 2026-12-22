package com.permafrost.item;

import com.permafrost.config.PermafrostConfig;
import com.permafrost.warmth.WarmthProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Фляга (3 глотка) и термос (держит тепло дольше). Горячая вода согревает, холодная немного выстуживает. */
public class FlaskItem extends Item {
    public static final int MAX_DOSES = 3;

    private final boolean thermos;

    public FlaskItem(Properties properties, boolean thermos) {
        super(properties);
        this.thermos = thermos;
    }

    public static int getDoses(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : tag.getInt("Doses");
    }

    public static boolean isHot(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getInt("Doses") > 0 && tag.getBoolean("Hot");
    }

    /** 0 пусто, 1 холодная вода, 2 горячая вода, 3 холодный чай, 4 горячий чай (для внешнего вида предмета). */
    public static int contentIndex(ItemStack stack) {
        if (getDoses(stack) <= 0) return 0;
        boolean hot = isHot(stack);
        if (isTea(stack)) return hot ? 4 : 3;
        return hot ? 2 : 1;
    }

    private int hotSeconds() {
        return thermos ? PermafrostConfig.THERMOS_HOT_SECONDS.get() : PermafrostConfig.FLASK_HOT_SECONDS.get();
    }

    public static boolean isTea(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean("Tea");
    }

    public void fill(ItemStack stack, boolean hot, Level level, boolean tea) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt("Doses", MAX_DOSES);
        tag.putBoolean("Hot", hot);
        tag.putBoolean("Tea", tea);
        if (hot) tag.putLong("HotUntil", level.getGameTime() + hotSeconds() * 20L);
    }

    public void heat(ItemStack stack, Level level) {
        if (getDoses(stack) <= 0) return;
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean("Hot", true);
        tag.putLong("HotUntil", level.getGameTime() + hotSeconds() * 20L);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || level.getGameTime() % 20L != 0L) return;
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.getBoolean("Hot") && level.getGameTime() > tag.getLong("HotUntil")) {
            tag.putBoolean("Hot", false);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() == HitResult.Type.BLOCK
                && level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)
                && getDoses(stack) < MAX_DOSES) {
            if (!level.isClientSide) {
                fill(stack, false, level, false);
                level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (getDoses(stack) > 0) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof ServerPlayer sp && getDoses(stack) > 0) {
            boolean hot = isHot(stack);
            float hotGain = isTea(stack) ? PermafrostConfig.TEA_WARMTH.get().floatValue()
                    : PermafrostConfig.HOT_DRINK_WARMTH.get().floatValue();
            float delta = hot ? hotGain : -PermafrostConfig.COLD_DRINK_PENALTY.get().floatValue();
            sp.getCapability(WarmthProvider.WARMTH).ifPresent(w -> w.add(delta));

            CompoundTag tag = stack.getOrCreateTag();
            int left = Math.max(0, tag.getInt("Doses") - 1);
            tag.putInt("Doses", left);
            if (left == 0) tag.putBoolean("Hot", false);
            level.playSound(null, sp.blockPosition(), SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 0.8F, 1.0F);
        }
        return stack;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getDoses(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getDoses(stack) / MAX_DOSES);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return isHot(stack) ? 0xFF8A3D : 0x4FA3FF;
    }
}
