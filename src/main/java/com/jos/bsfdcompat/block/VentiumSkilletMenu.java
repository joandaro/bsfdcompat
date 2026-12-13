package com.jos.bsfdcompat.block;

import com.jos.bsfdcompat.registry.VentiumSkilletRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

public final class VentiumSkilletMenu extends AbstractContainerMenu {
    public static final int INPUT_SLOTS = VentiumSkilletCooking.MAX_INGREDIENTS;
    public static final int OUTPUT_SLOT = INPUT_SLOTS;
    public static final int SLOT_COUNT = INPUT_SLOTS + 1;
    public static final int INPUT_X = 44;
    public static final int INPUT_Y = 18;
    public static final int OUTPUT_X = 80;
    public static final int OUTPUT_Y = 52;

    private final Level level;
    private final ContainerLevelAccess access;
    private final ContainerData cookingData;

    public VentiumSkilletMenu(int containerId, Inventory inventory, FriendlyByteBuf data) {
        this(containerId, inventory, data.readBlockPos(), new ItemStackHandler(INPUT_SLOTS),
                new SimpleContainer(1), new SimpleContainerData(VentiumSkilletBlockEntity.DATA_COUNT), () -> {});
    }

    public VentiumSkilletMenu(int containerId, Inventory inventory,
                              VentiumSkilletBlockEntity skillet) {
        this(containerId, inventory, skillet.getBlockPos(), skillet.getInventory(),
                skillet.getResultContainer(), skillet.getCookingData(), skillet::onInputsChanged);
    }

    private VentiumSkilletMenu(int containerId, Inventory playerInventory, BlockPos pos,
                               IItemHandler inventory, Container result, ContainerData cookingData,
                               Runnable inventoryChanged) {
        super(VentiumSkilletRegistry.getSkilletMenuType(), containerId);
        level = playerInventory.player.level();
        access = ContainerLevelAccess.create(level, pos);
        this.cookingData = cookingData;
        checkContainerDataCount(cookingData, VentiumSkilletBlockEntity.DATA_COUNT);

        for (int i = 0; i < INPUT_SLOTS; i++) {
            addSlot(new SlotItemHandler(inventory, i, INPUT_X + i * 18, INPUT_Y) {
                @Override
                public void setChanged() {
                    super.setChanged();
                    inventoryChanged.run();
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return VentiumSkilletCooking.isValidIngredient(stack);
                }
            });
        }

        addSlot(new Slot(result, 0, OUTPUT_X, OUTPUT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                if (!level.isClientSide) {
                    stack.onCraftedBy(level, player, stack.getCount());
                }
                super.onTake(player, stack);
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(playerInventory, 9 + row * 9 + column,
                        8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, 142));
        }
        addDataSlots(cookingData);
    }

    public int getCookProgressScaled(int width) {
        int total = cookingData.get(1);
        return total <= 0 ? 0 : Math.min(width, Math.max(0, cookingData.get(0) * width / total));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, VentiumSkilletRegistry.getSkilletBlock());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < SLOT_COUNT) {
            if (!moveItemStackTo(stack, SLOT_COUNT, SLOT_COUNT + 36, true)) {
                return ItemStack.EMPTY;
            }
        } else if (VentiumSkilletCooking.isValidIngredient(stack)) {
            if (!moveItemStackTo(stack, 0, INPUT_SLOTS, false)) {
                return ItemStack.EMPTY;
            }
        } else if (index < SLOT_COUNT + 27) {
            if (!moveItemStackTo(stack, SLOT_COUNT + 27, SLOT_COUNT + 36, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, SLOT_COUNT, SLOT_COUNT + 27, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, index == OUTPUT_SLOT ? original : stack);
        return original;
    }
}
