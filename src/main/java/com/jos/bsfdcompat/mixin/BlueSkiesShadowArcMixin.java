package com.jos.bsfdcompat.mixin;

import com.jos.bsfdcompat.event.ShadowArmorBonus;
import com.legacy.blue_skies.capability.SkiesPlayer;
import com.legacy.blue_skies.items.arcs.ArcItem;
import com.legacy.blue_skies.items.arcs.IArcItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ArcItem.class, remap = false)
public abstract class BlueSkiesShadowArcMixin implements IArcItem {
    @Inject(
            method = "getFunctionalLevel(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;)I",
            at = @At("RETURN"), cancellable = true, remap = false, require = 1)
    private void bsfdcompat$shadowRunicBonus(ItemStack stack, Player player,
                                          CallbackInfoReturnable<Integer> cir) {
        if (!ShadowArmorBonus.hasFullSet(player)) {
            return;
        }

        int baseLevel = getLevel(stack);
        // The original Runic Arc has already added its bonus when the result exceeds the base.
        if (baseLevel >= getMaxLevel() || cir.getReturnValueI() != baseLevel) {
            return;
        }

        boolean equipped = SkiesPlayer.getIfPresent(player,
                data -> data.getArcInventory().getStacks().contains(stack), () -> false);
        if (equipped) {
            cir.setReturnValue(baseLevel + 1);
        }
    }
}
