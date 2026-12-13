package com.jos.bsfdcompat.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.items.ItemStackHandler;
import vectorwing.farmersdelight.client.gui.CookingPotTooltip;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.item.CookingPotItem;

import java.util.Optional;

public class BlueCookingPotItem extends CookingPotItem {
    public BlueCookingPotItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.of(new CookingPotTooltip.CookingPotTooltipComponent(getStoredMeal(stack)));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !getStoredMeal(stack).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.min(1 + 12 * getStoredMeal(stack).getCount() / 64, 13);
    }

    private static ItemStack getStoredMeal(ItemStack stack) {
        // The original reader only accepts Farmer's Delight's own cooking pot item.
        CompoundTag blockEntityTag = stack.getTagElement("BlockEntityTag");
        if (blockEntityTag == null) {
            return ItemStack.EMPTY;
        }

        CompoundTag inventoryTag = blockEntityTag.getCompound("Inventory");
        if (!inventoryTag.contains("Items", Tag.TAG_LIST)) {
            return ItemStack.EMPTY;
        }

        ItemStackHandler inventory = new ItemStackHandler(CookingPotBlockEntity.INVENTORY_SIZE);
        inventory.deserializeNBT(inventoryTag);
        return inventory.getStackInSlot(CookingPotBlockEntity.MEAL_DISPLAY_SLOT);
    }
}
