package com.jos.bsfdcompat.item;

import com.jos.bsfdcompat.registry.ModEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import vectorwing.farmersdelight.common.item.ConsumableItem;
import com.jos.bsfdcompat.registry.FoodItems;
import com.legacy.blue_skies.registries.SkiesEffects;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** The adaptation effect allows only this mod's food to be eaten at full hunger. */
public final class AdaptationFoodItem extends ConsumableItem {
    public AdaptationFoodItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEdible() && ModEffects.hasAdaptation(player)) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level,
                                     LivingEntity consumer) {
        if (!level.isClientSide
                && stack.is(FoodItems.BLACK_BREWBERRY_GUMMIES.get())) {
            consumer.removeEffect(MobEffects.POISON);
            consumer.removeEffect(MobEffects.WITHER);
            consumer.removeEffect(SkiesEffects.DEADLY_VENOM);
        }

        return super.finishUsingItem(stack, level, consumer);
    }

}
