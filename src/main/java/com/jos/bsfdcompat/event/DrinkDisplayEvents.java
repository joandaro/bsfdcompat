package com.jos.bsfdcompat.event;

import com.jos.bsfdcompat.BSFDCompat;
import com.jos.bsfdcompat.block.GlassDisplayBlock;
import com.jos.bsfdcompat.block.GlassDisplayBlockEntity;
import com.jos.bsfdcompat.registry.GlassDisplayRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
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
public final class DrinkDisplayEvents {
    private DrinkDisplayEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void placeDrink(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        if (!player.isShiftKeyDown() || !canDisplay(held)
                || event.getUseBlock() == Event.Result.DENY || event.getUseItem() == Event.Result.DENY) {
            return;
        }

        Level level = event.getLevel();
        BlockState clicked = level.getBlockState(event.getPos());
        BlockPlaceContext context = new BlockPlaceContext(player, event.getHand(), held, event.getHitVec());
        BlockPos target = clicked.getBlock() instanceof GlassDisplayBlock
                ? event.getPos() : context.getClickedPos();
        BlockState targetState = level.getBlockState(target);

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
        if (player.isSpectator() || !player.mayBuild() || !level.mayInteract(player, target)
                || !player.mayUseItemAt(target, event.getHitVec().getDirection(), held)) {
            return;
        }

        if (targetState.getBlock() instanceof GlassDisplayBlock) {
            if (targetState.getValue(GlassDisplayBlock.CUPS) >= 4) {
                return;
            }
            int nextLids = targetState.getValue(GlassDisplayBlock.LIDS);
            if (GlassDisplayBlockEntity.needsLid(held)) {
                nextLids |= 1 << targetState.getValue(GlassDisplayBlock.CUPS);
            }
            BlockState expanded = targetState.setValue(GlassDisplayBlock.CUPS,
                    targetState.getValue(GlassDisplayBlock.CUPS) + 1)
                    .setValue(GlassDisplayBlock.LIDS, nextLids);
            if (!level.isUnobstructed(expanded, target, CollisionContext.of(player))) {
                return;
            }
            if (!level.isClientSide) {
                if (!(level.getBlockEntity(target) instanceof GlassDisplayBlockEntity display)
                        || !display.addDrink(held)) {
                    return;
                }
                consumeAndPlaySound(player, held, level, target, GameEvent.BLOCK_CHANGE);
            }
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            return;
        }

        BlockState placed = GlassDisplayRegistry.GLASS_DISPLAY.get().defaultBlockState()
                .setValue(GlassDisplayBlock.FACING, context.getHorizontalDirection())
                .setValue(GlassDisplayBlock.LIDS, GlassDisplayBlockEntity.needsLid(held) ? 1 : 0);
        if (level.isOutsideBuildHeight(target) || !level.getWorldBorder().isWithinBounds(target)
                || !targetState.canBeReplaced(context) || !placed.canSurvive(level, target)
                || !level.isUnobstructed(placed, target, CollisionContext.of(player))) {
            return;
        }

        if (!level.isClientSide) {
            BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, target);
            if (!level.setBlock(target, placed, Block.UPDATE_ALL)) {
                return;
            }
            if (ForgeEventFactory.onBlockPlace(player, snapshot, event.getHitVec().getDirection())) {
                snapshot.restore(true, false);
                return;
            }
            if (!(level.getBlockEntity(target) instanceof GlassDisplayBlockEntity display)
                    || !display.addDrink(held)) {
                snapshot.restore(true, false);
                return;
            }
            consumeAndPlaySound(player, held, level, target, GameEvent.BLOCK_PLACE);
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }

    private static boolean canDisplay(ItemStack stack) {
        return !stack.isEmpty() && (stack.getItem() instanceof PotionItem
                || (stack.hasCraftingRemainingItem()
                && stack.getCraftingRemainingItem().is(Items.GLASS_BOTTLE)));
    }

    private static void consumeAndPlaySound(Player player, ItemStack held, Level level,
                                           BlockPos pos, GameEvent gameEvent) {
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        level.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.6F, 1.2F);
        level.gameEvent(player, gameEvent, pos);
    }
}
