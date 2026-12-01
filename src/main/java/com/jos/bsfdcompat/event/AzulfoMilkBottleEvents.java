package com.jos.bsfdcompat.event;

import com.jos.bsfdcompat.BSFDCompat;
import com.legacy.blue_skies.entities.passive.AzulfoEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import vectorwing.farmersdelight.common.registry.ModItems;

/** Bottles Azulfo milk using Delight's existing milk item and a translated name. */
@Mod.EventBusSubscriber(modid = BSFDCompat.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AzulfoMilkBottleEvents {
    private AzulfoMilkBottleEvents() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof AzulfoEntity azulfo)
                || azulfo.isBaby() || !azulfo.isAlive()) {
            return;
        }

        ItemStack bottles = event.getItemStack();
        if (!bottles.is(Items.GLASS_BOTTLE)) {
            return;
        }

        Player player = event.getEntity();
        Level level = player.level();
        if (!level.isClientSide) {
            ItemStack milk = new ItemStack(ModItems.MILK_BOTTLE.get());
            milk.setHoverName(Component.translatable("item.bsfdcompat.buffalo_milk")
                    .withStyle(style -> style.withItalic(false)));

            player.setItemInHand(event.getHand(),
                    ItemUtils.createFilledResult(bottles, player, milk));
            player.awardStat(Stats.ITEM_USED.get(Items.GLASS_BOTTLE));
            level.playSound(null, azulfo.blockPosition(), SoundEvents.COW_MILK,
                    SoundSource.NEUTRAL, 1.0F, 1.0F);
        }

        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        event.setCanceled(true);
    }
}
