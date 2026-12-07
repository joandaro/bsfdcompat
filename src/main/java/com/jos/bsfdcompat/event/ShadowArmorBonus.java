package com.jos.bsfdcompat.event;

import com.jos.bsfdcompat.BSFDCompat;
import com.legacy.blue_skies.capability.SkiesPlayer;
import com.legacy.blue_skies.registries.SkiesItems;
import com.legacy.blue_skies.util.StringUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BSFDCompat.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ShadowArmorBonus {
    private ShadowArmorBonus() {
    }

    public static boolean hasFullSet(Player player) {
        return player != null
                && player.getItemBySlot(EquipmentSlot.HEAD).is(SkiesItems.shadow_helmet)
                && player.getItemBySlot(EquipmentSlot.CHEST).is(SkiesItems.shadow_chestplate)
                && player.getItemBySlot(EquipmentSlot.LEGS).is(SkiesItems.shadow_leggings)
                && player.getItemBySlot(EquipmentSlot.FEET).is(SkiesItems.shadow_boots);
    }

    private static boolean isShadowArmor(ItemStack stack) {
        return stack.is(SkiesItems.shadow_helmet) || stack.is(SkiesItems.shadow_chestplate)
                || stack.is(SkiesItems.shadow_leggings) || stack.is(SkiesItems.shadow_boots);
    }

    @SubscribeEvent
    public static void equipmentChanged(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof Player player
                && !player.level().isClientSide
                && event.getSlot().getType() == EquipmentSlot.Type.ARMOR
                && event.getFrom().getItem() != event.getTo().getItem()
                && (isShadowArmor(event.getFrom()) || isShadowArmor(event.getTo()))) {
            // Attribute-based arcs, such as Ethereal Arc, need their native refresh on armor changes.
            SkiesPlayer.ifPresent(player, data -> data.getArcInventory().refreshArcs(player));
        }
    }

    @SubscribeEvent
    public static void addTooltip(ItemTooltipEvent event) {
        if (isShadowArmor(event.getItemStack())) {
            event.getToolTip().remove(StringUtil.UNFINISHED);
//            event.getToolTip().add(Component.translatable("tooltip.bsfdcompat.shadow_armor_set_bonus").withStyle(ChatFormatting.GRAY));
        }
    }
}
