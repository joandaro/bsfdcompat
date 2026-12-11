package com.jos.bsfdcompat.block;

import com.jos.bsfdcompat.registry.GlassDisplayRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.block.entity.SyncedBlockEntity;

import java.util.ArrayList;
import java.util.List;

public final class GlassDisplayBlockEntity extends SyncedBlockEntity {
    private final List<ItemStack> drinks = new ArrayList<>(4);

    public GlassDisplayBlockEntity(BlockPos pos, BlockState state) {
        super(GlassDisplayRegistry.GLASS_DISPLAY_ENTITY.get(), pos, state);
    }

    public int getDrinkCount() {
        return drinks.size();
    }

    public ItemStack getDrink(int index) {
        return index >= 0 && index < drinks.size() ? drinks.get(index) : ItemStack.EMPTY;
    }

    public boolean addDrink(ItemStack stack) {
        if (level == null || level.isClientSide || stack.isEmpty() || drinks.size() >= 4) {
            return false;
        }
        drinks.add(stack.copyWithCount(1));
        contentsChanged();
        return true;
    }

    public ItemStack takeLastDrink() {
        if (level == null || level.isClientSide || drinks.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack drink = drinks.remove(drinks.size() - 1);
        contentsChanged();
        return drink;
    }

    public void dropDrinks() {
        if (level != null && !level.isClientSide) {
            for (ItemStack drink : drinks) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5D,
                        worldPosition.getY() + 0.25D, worldPosition.getZ() + 0.5D, drink);
            }
            drinks.clear();
        }
    }

    private void contentsChanged() {
        setChanged();
        if (level == null) {
            return;
        }
        if (drinks.isEmpty()) {
            level.removeBlock(worldPosition, false);
            return;
        }
        int lids = 0;
        for (int i = 0; i < drinks.size(); i++) {
            if (needsLid(drinks.get(i))) {
                lids |= 1 << i;
            }
        }
        BlockState state = getBlockState();
        BlockState updated = state.setValue(GlassDisplayBlock.CUPS, drinks.size())
                .setValue(GlassDisplayBlock.LIDS, lids);
        if (updated != state) {
            level.setBlock(worldPosition, updated, Block.UPDATE_ALL);
        } else {
            inventoryChanged();
        }
        sendDisplayUpdate();
    }

    private void sendDisplayUpdate() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        // Keep the render state and its tint data in one client-thread operation.
        ClientboundBundlePacket packet = new ClientboundBundlePacket(List.of(
                new ClientboundBlockUpdatePacket(serverLevel, worldPosition),
                getUpdatePacket()));
        serverLevel.getChunkSource().chunkMap.getPlayers(new ChunkPos(worldPosition), false)
                .forEach(player -> player.connection.send(packet));
    }

    public static boolean needsLid(ItemStack stack) {
        if (!(stack.getItem() instanceof PotionItem)) {
            return stack.getUseAnimation() != UseAnim.DRINK;
        }
        if (stack.getItem() instanceof ThrowablePotionItem) {
            return true;
        }
        return PotionUtils.getMobEffects(stack).stream()
                .anyMatch(effect -> effect.getEffect().getCategory() == MobEffectCategory.HARMFUL);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag savedDrinks = new ListTag();
        for (ItemStack drink : drinks) {
            savedDrinks.add(drink.save(new CompoundTag()));
        }
        tag.put("Drinks", savedDrinks);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        drinks.clear();
        ListTag savedDrinks = tag.getList("Drinks", Tag.TAG_COMPOUND);
        for (int i = 0; i < Math.min(4, savedDrinks.size()); i++) {
            ItemStack drink = ItemStack.of(savedDrinks.getCompound(i));
            if (!drink.isEmpty()) {
                drinks.add(drink.copyWithCount(1));
            }
        }
        if (level != null && level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }
}
