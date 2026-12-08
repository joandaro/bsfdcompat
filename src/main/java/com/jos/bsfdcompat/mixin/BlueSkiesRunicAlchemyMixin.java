package com.jos.bsfdcompat.mixin;

import com.legacy.blue_skies.client.gui.menu.AlchemyTableMenu;
import com.legacy.blue_skies.items.arcs.ArcItem;
import com.legacy.blue_skies.registries.SkiesItems;
import java.util.List;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.legacy.blue_skies.client.gui.menu.AlchemyTableMenu$2", remap = false)
public abstract class BlueSkiesRunicAlchemyMixin {
    @Unique
    private AlchemyTableMenu bsfdcompat$menu;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false, require = 1)
    private void bsfdcompat$captureMenu(AlchemyTableMenu menu, Container inventory,
                                      int slot, int x, int y, ContainerLevelAccess worldPos,
                                      CallbackInfo ci) {
        this.bsfdcompat$menu = menu;
    }

    @Redirect(
            method = "reduceStack",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;hasCraftingRemainingItem()Z",
                    remap = false),
            remap = false, require = 1)
    private boolean bsfdcompat$consumeConvertedArc(ItemStack stack) {
        if (stack.getItem() instanceof ArcItem && !stack.is(SkiesItems.runic_arc)
                && this.bsfdcompat$menu.getSlot(1).getItem().isEmpty()) {
            int selected = this.bsfdcompat$menu.getSelectedItem();
            List<Item> outputs = this.bsfdcompat$menu.getOutputItems();
            if (selected >= 0 && selected < outputs.size()
                    && outputs.get(selected) == SkiesItems.runic_arc) {
                // Native arcs normally remain as catalysts; this conversion consumes its input.
                return false;
            }
        }
        return stack.hasCraftingRemainingItem();
    }
}
