package com.jos.bsfdcompat.block;

import com.jos.bsfdcompat.registry.CuttingBoardRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** The NBT stores the plank's item ID; the corresponding stick supplies its tint. */
public final class CuttingBoardWood {
    public static final String TAG = "Wood";
    public static final ResourceLocation DEFAULT = new ResourceLocation("blue_skies", "bluebright_planks");
    public static final Map<ResourceLocation, ResourceLocation> WOODS = createWoods();

    private CuttingBoardWood() {
    }

    private static Map<ResourceLocation, ResourceLocation> createWoods() {
        Map<ResourceLocation, ResourceLocation> woods = new LinkedHashMap<>();
        for (String wood : new String[]{"bluebright", "starlit", "frostbright", "lunar", "dusk", "maple", "comet"}) {
            woods.put(new ResourceLocation("blue_skies", wood + "_planks"),
                    new ResourceLocation("blue_skies", wood + "_stick"));
        }
        return Collections.unmodifiableMap(woods);
    }

    public static ResourceLocation read(CompoundTag tag) {
        ResourceLocation wood = ResourceLocation.tryParse(tag.getString(TAG));
        return WOODS.containsKey(wood) ? wood : DEFAULT;
    }

    public static ResourceLocation read(ItemStack stack) {
        return stack.hasTag() ? read(stack.getTag()) : DEFAULT;
    }

    public static ItemStack stack(ResourceLocation wood) {
        ItemStack stack = new ItemStack(CuttingBoardRegistry.CUTTING_BOARD_ITEM.get());
        stack.getOrCreateTag().putString(TAG, wood.toString());
        return stack;
    }

    /** Called after the shaped recipe has checked slot positions. */
    public static ResourceLocation matchingWood(CraftingContainer grid) {
        ResourceLocation planks = null;
        ResourceLocation stick = null;
        int plankSlots = 0;
        int stickSlots = 0;
        for (int slot = 0; slot < grid.getContainerSize(); slot++) {
            ItemStack stack = grid.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            ResourceLocation item = ForgeRegistries.ITEMS.getKey(stack.getItem());
            if (WOODS.containsKey(item)) {
                if (planks != null && !planks.equals(item)) {
                    return null;
                }
                planks = item;
                plankSlots++;
            } else {
                if (stick != null && !stick.equals(item)) {
                    return null;
                }
                stick = item;
                stickSlots++;
            }
        }
        return plankSlots == 4 && stickSlots == 2 && WOODS.get(planks).equals(stick) ? planks : null;
    }
}
