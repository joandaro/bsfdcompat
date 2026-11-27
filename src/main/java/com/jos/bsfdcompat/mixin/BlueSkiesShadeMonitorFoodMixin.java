package com.jos.bsfdcompat.mixin;

import com.legacy.blue_skies.entities.passive.ShadeMonitorEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShadeMonitorEntity.class)
public abstract class BlueSkiesShadeMonitorFoodMixin {
    @Unique
    private static final TagKey<Item> bsfdcompat$RAW_FISHES =
            TagKey.create(Registries.ITEM, new ResourceLocation("forge", "raw_fishes"));
    @Unique
    private static final TagKey<Item> bsfdcompat$COOKED_FISHES =
            TagKey.create(Registries.ITEM, new ResourceLocation("forge", "cooked_fishes"));

    // isFood overrides a Minecraft method, so retain normal method remapping.
    // The separate TemptGoal continues to use only minecraft:fishes.
    @Inject(method = "isFood(Lnet/minecraft/world/item/ItemStack;)Z",
            at = @At("RETURN"), cancellable = true)
    private void bsfdcompat$acceptFishForBreeding(ItemStack stack,
                                                CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()
                && (stack.is(bsfdcompat$RAW_FISHES) || stack.is(bsfdcompat$COOKED_FISHES))) {
            cir.setReturnValue(true);
        }
    }
}
