package com.jos.bsfdcompat.block;

import com.jos.bsfdcompat.registry.KitchenRegistry;
import com.legacy.blue_skies.items.util.FoodPrepUtils;
import com.legacy.blue_skies.items.util.PreparedFood;
import com.legacy.blue_skies.registries.SkiesItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import vectorwing.farmersdelight.common.block.entity.SyncedBlockEntity;

import java.util.List;

public final class PreparedMealDisplayBlockEntity extends SyncedBlockEntity {
    private ItemStack meal = ItemStack.EMPTY;

    public PreparedMealDisplayBlockEntity(BlockPos pos, BlockState state) {
        super(KitchenRegistry.PREPARED_MEAL_DISPLAY_ENTITY.get(), pos, state);
    }

    public static boolean isPreparedMeal(ItemStack stack) {
        return stack.is(SkiesItems.prepared_food)
                && FoodPrepUtils.deserialize(stack.getTag()).getUses() > 0;
    }

    public static int visiblePortions(ItemStack stack) {
        PreparedFood food = FoodPrepUtils.deserialize(stack.getTag());
        return Mth.clamp((int) Math.ceil(8.0D * food.getUses() / Math.max(1, food.getMaxUses())), 1, 8);
    }

    public ItemStack getMeal() {
        return meal;
    }

    public void setMeal(ItemStack stack) {
        meal = stack.copyWithCount(1);
        contentsChanged();
    }

    // The caller removes the block; clearing first prevents onRemove from dropping it twice.
    public ItemStack takeMeal() {
        ItemStack taken = meal;
        meal = ItemStack.EMPTY;
        setChanged();
        return taken;
    }

    public boolean canEat(Player player) {
        return isPreparedMeal(meal) && player.canEat(
                FoodPrepUtils.deserialize(meal.getTag()).getHungerPerBite() <= 2);
    }

    public void eat(Player player) {
        if (level == null || level.isClientSide || !canEat(player)) {
            return;
        }
        // Keep Blue Skies' nutrition, effects, instability, statistics, and bite consumption.
        meal = meal.finishUsingItem(level, player);
        level.gameEvent(player, GameEvent.EAT, worldPosition);
        contentsChanged();
    }

    public void dropMeal() {
        if (level != null && !level.isClientSide && !meal.isEmpty()) {
            Containers.dropItemStack(level, worldPosition.getX() + 0.5D,
                    worldPosition.getY() + 0.25D, worldPosition.getZ() + 0.5D, takeMeal());
        }
    }

    private void contentsChanged() {
        setChanged();
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (meal.isEmpty()) {
            level.removeBlock(worldPosition, false);
            return;
        }
        BlockState state = getBlockState();
        BlockState updated = state.setValue(PreparedMealDisplayBlock.PORTIONS, visiblePortions(meal));
        if (updated != state) {
            level.setBlock(worldPosition, updated, Block.UPDATE_ALL);
        }
        // Update the model and its NBT tint source together, as with the glass displays.
        ClientboundBundlePacket packet = new ClientboundBundlePacket(List.of(
                new ClientboundBlockUpdatePacket(serverLevel, worldPosition), getUpdatePacket()));
        serverLevel.getChunkSource().chunkMap.getPlayers(new ChunkPos(worldPosition), false)
                .forEach(player -> player.connection.send(packet));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Meal", meal.save(new CompoundTag()));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        meal = ItemStack.of(tag.getCompound("Meal"));
        if (level != null && level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }
}
