package com.jos.bsfdcompat.event;

import com.jos.bsfdcompat.BSFDCompat;
import com.jos.bsfdcompat.block.PreparedMealDisplayBlock;
import com.jos.bsfdcompat.block.PreparedMealDisplayBlockEntity;
import com.jos.bsfdcompat.registry.KitchenRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BSFDCompat.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PreparedMealDisplayEvents {
    private PreparedMealDisplayEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void placeMeal(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        if (!player.isShiftKeyDown() || !PreparedMealDisplayBlockEntity.isPreparedMeal(held)
                || event.getUseBlock() == Event.Result.DENY || event.getUseItem() == Event.Result.DENY) {
            return;
        }
        Level level = event.getLevel();
        BlockPlaceContext context = new BlockPlaceContext(player, event.getHand(), held, event.getHitVec());
        BlockPos pos = context.getClickedPos();
        BlockState previous = level.getBlockState(pos);
        BlockState placed = KitchenRegistry.PREPARED_MEAL_DISPLAY.get().defaultBlockState()
                .setValue(PreparedMealDisplayBlock.FACING, context.getHorizontalDirection().getOpposite())
                .setValue(PreparedMealDisplayBlock.PORTIONS, PreparedMealDisplayBlockEntity.visiblePortions(held));

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
        if (player.isSpectator() || !player.mayBuild() || !level.mayInteract(player, pos)
                || !player.mayUseItemAt(pos, event.getHitVec().getDirection(), held)
                || level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos)
                || !previous.canBeReplaced(context) || !placed.canSurvive(level, pos)
                || !level.isUnobstructed(placed, pos, CollisionContext.of(player))) {
            return;
        }
        if (!level.isClientSide) {
            BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
            if (!level.setBlock(pos, placed, Block.UPDATE_ALL)) {
                return;
            }
            if (ForgeEventFactory.onBlockPlace(player, snapshot, event.getHitVec().getDirection())) {
                snapshot.restore(true, false);
                return;
            }
            if (!(level.getBlockEntity(pos) instanceof PreparedMealDisplayBlockEntity display)) {
                snapshot.restore(true, false);
                return;
            }
            display.setMeal(held);
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            level.playSound(null, pos, placed.getSoundType(level, pos, player).getPlaceSound(),
                    SoundSource.BLOCKS, 0.8F, 1.0F);
            level.gameEvent(player, GameEvent.BLOCK_PLACE, pos);
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void pickUpMeal(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START
                && event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.CLIENT_HOLD) {
            return;
        }
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!(level.getBlockState(pos).getBlock() instanceof PreparedMealDisplayBlock)
                || !player.getMainHandItem().isEmpty() || !player.mayBuild() || player.isSpectator()
                || !player.canReach(pos, 1.5D) || !level.mayInteract(player, pos)) {
            return;
        }
        event.setCanceled(true);
        if (!level.isClientSide && event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START
                && level.getBlockEntity(pos) instanceof PreparedMealDisplayBlockEntity display) {
            ItemStack meal = display.takeMeal();
            if (level.removeBlock(pos, false)) {
                player.setItemInHand(InteractionHand.MAIN_HAND, meal);
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.4F, 1.0F);
            } else {
                display.setMeal(meal);
            }
        }
    }
}
