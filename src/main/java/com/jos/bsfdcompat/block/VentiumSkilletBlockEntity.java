package com.jos.bsfdcompat.block;

import com.jos.bsfdcompat.registry.VentiumSkilletRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import vectorwing.farmersdelight.common.block.SkilletBlock;
import vectorwing.farmersdelight.common.block.entity.HeatableBlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class VentiumSkilletBlockEntity extends BlockEntity implements MenuProvider, HeatableBlockEntity {
    // A standard campfire recipe takes 600 ticks; the skillet applies its own speed multiplier.
    private static final int BASE_COOKING_TIME = 600;
    public static final int DATA_COUNT = 2;

    private ItemStack skilletStack = ItemStack.EMPTY;
    private int cookingTime;
    private int cookingTimeTotal = SkilletBlock.getSkilletCookingTime(BASE_COOKING_TIME, 0);
    private boolean inputsChanged = true;
    private boolean canCook;
    private Map<Item, Item> ingredientReferences = Map.of();
    private boolean ingredientReferencesReady;

    private final ItemStackHandler inventory = new ItemStackHandler(VentiumSkilletCooking.MAX_INGREDIENTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return VentiumSkilletCooking.isValidIngredient(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            onInputsChanged();
        }
    };

    private final SimpleContainer result = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            VentiumSkilletBlockEntity.this.setChanged();
        }
    };

    private final ContainerData cookingData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> cookingTime;
                case 1 -> cookingTimeTotal;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> cookingTime = value;
                case 1 -> cookingTimeTotal = value;
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public VentiumSkilletBlockEntity(BlockPos pos, BlockState state) {
        super(VentiumSkilletRegistry.getSkilletBlockEntityType(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state,
                                  VentiumSkilletBlockEntity skillet) {
        if (level.isClientSide) {
            return;
        }
        if (skillet.inputsChanged) {
            skillet.canCook = skillet.hasValidIngredients();
            if (skillet.canCook && !skillet.ingredientReferencesReady) {
                skillet.refreshIngredientReferences();
            }
            skillet.inputsChanged = false;
        }

        if (!skillet.result.isEmpty() || !skillet.canCook) {
            if (skillet.cookingTime != 0) {
                skillet.cookingTime = 0;
                skillet.setChanged();
            }
            return;
        }

        if (skillet.isHeated(level, pos)) {
            skillet.cookingTime++;
            if (skillet.cookingTime >= skillet.cookingTimeTotal) {
                // Revalidate the inputs and build the finished item only at completion.
                ItemStack meal = skillet.buildMeal();
                if (!meal.isEmpty()) {
                    skillet.finishCooking(level, pos, meal);
                }
                skillet.cookingTime = 0;
                skillet.inputsChanged = true;
            }
            skillet.setChanged();
        } else if (skillet.cookingTime > 0) {
            // Match the original skillet's cooling behavior when heat is removed.
            skillet.cookingTime = Math.max(0, skillet.cookingTime - 2);
            skillet.setChanged();
        }
    }

    private boolean hasValidIngredients() {
        int flowerSlots = 0;
        int potionSlots = 0;
        for (int i = 0; i < VentiumSkilletCooking.MAX_INGREDIENTS; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!VentiumSkilletCooking.isValidIngredient(stack)) {
                return false;
            }
            // One unit is used from each occupied slot, regardless of the stack's size.
            // Berry Brew and drinkable potions share the same single modifier allowance.
            if ((VentiumSkilletCooking.isStewFlower(stack) && ++flowerSlots > 1)
                    || (VentiumSkilletCooking.isPotionIngredient(stack) && ++potionSlots > 1)) {
                return false;
            }
        }
        return true;
    }

    private ItemStack buildMeal() {
        if (!hasValidIngredients()) {
            return ItemStack.EMPTY;
        }
        List<ItemStack> ingredients = new ArrayList<>();
        for (int i = 0; i < VentiumSkilletCooking.MAX_INGREDIENTS; i++) {
            ingredients.add(VentiumSkilletCooking.prepareIngredient(
                    inventory.getStackInSlot(i), level, ingredientReferences));
        }
        return VentiumSkilletCooking.createMeal(ingredients);
    }

    private void refreshIngredientReferences() {
        ingredientReferences = VentiumSkilletCooking.buildIngredientReferences(level);
        ingredientReferencesReady = true;
        inputsChanged = true;
    }

    private void finishCooking(Level level, BlockPos pos, ItemStack meal) {
        for (int i = 0; i < VentiumSkilletCooking.MAX_INGREDIENTS; i++) {
            ItemStack consumed = inventory.extractItem(i, 1, false);
            ItemStack remainder = ItemStack.EMPTY;
            if (consumed.hasCraftingRemainingItem()) {
                remainder = consumed.getCraftingRemainingItem();
            } else if (VentiumSkilletCooking.isDrinkablePotion(consumed)) {
                remainder = new ItemStack(Items.GLASS_BOTTLE);
            }
            if (!remainder.isEmpty()) {
                Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D,
                        pos.getZ() + 0.5D, remainder);
            }
        }
        result.setItem(0, meal);
    }

    public void onInputsChanged() {
        inputsChanged = true;
        cookingTime = 0;
        setChanged();
    }

    public void setSkilletItem(ItemStack stack) {
        skilletStack = stack.copy();
        skilletStack.setCount(1);
        updateCookingTime();
        onInputsChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private void updateCookingTime() {
        int fireAspect = EnchantmentHelper.getTagEnchantmentLevel(Enchantments.FIRE_ASPECT, skilletStack);
        cookingTimeTotal = SkilletBlock.getSkilletCookingTime(BASE_COOKING_TIME, fireAspect);
    }

    public ItemStack getSkilletItem() {
        return skilletStack.isEmpty()
                ? new ItemStack(VentiumSkilletRegistry.getSkillet()) : skilletStack.copy();
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public SimpleContainer getResultContainer() {
        return result;
    }

    public ContainerData getCookingData() {
        return cookingData;
    }

    @Override
    public Component getDisplayName() {
        return getSkilletItem().getHoverName();
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        refreshIngredientReferences();
        return new VentiumSkilletMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Skillet", skilletStack.save(new CompoundTag()));
        tag.put("Inventory", inventory.serializeNBT());
        tag.put("Result", result.getItem(0).save(new CompoundTag()));
        tag.putInt("CookTime", cookingTime);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        skilletStack = ItemStack.of(tag.getCompound("Skillet"));
        inventory.deserializeNBT(tag.getCompound("Inventory"));
        result.setItem(0, ItemStack.of(tag.getCompound("Result")));
        updateCookingTime();
        cookingTime = Math.max(0, Math.min(tag.getInt("CookTime"), cookingTimeTotal));
        inputsChanged = true;
        canCook = false;
        ingredientReferences = Map.of();
        ingredientReferencesReady = false;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
