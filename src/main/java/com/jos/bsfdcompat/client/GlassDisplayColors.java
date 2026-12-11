package com.jos.bsfdcompat.client;

import com.jos.bsfdcompat.BSFDCompat;
import com.jos.bsfdcompat.block.GlassDisplayBlockEntity;
import com.jos.bsfdcompat.registry.GlassDisplayRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;

@Mod.EventBusSubscriber(modid = BSFDCompat.MODID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.MOD)
public final class GlassDisplayColors {
    // RGB colours, keyed by the actual item ID rather than its display name.
    private static final Map<String, Integer> FIXED_COLORS = Map.ofEntries(
            Map.entry("bsfdcompat:berry_brew", 0x8E233E),
            Map.entry("bsfdcompat:brewberry_jam", 0xCD2F50),
            Map.entry("bsfdcompat:crescent_fruit_jam", 0xE3880C),
            Map.entry("bsfdcompat:festive_punch", 0xAD3C46),
            Map.entry("farmersdelight:milk_bottle", 0xFFF7E4),
            Map.entry("farmersdelight:hot_cocoa", 0x8F563B),
            Map.entry("farmersdelight:apple_cider", 0xC68A47),
            Map.entry("farmersdelight:melon_juice", 0xE24334),
            Map.entry("minecraft:honey_bottle", 0xE6A520),
            Map.entry("minecraft:dragon_breath", 0xC76ACD)
    );

    private GlassDisplayColors() {
    }

    @SubscribeEvent
    public static void registerColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> {
            if (level == null || pos == null || tintIndex < 0 || tintIndex >= 4) {
                return -1;
            }
            if (level.getBlockEntity(pos) instanceof GlassDisplayBlockEntity display) {
                ItemStack drink = display.getDrink(tintIndex);
                if (!drink.isEmpty()) {
                    if (drink.getItem() instanceof PotionItem) {
                        return PotionUtils.getColor(drink);
                    }
                    Integer fixedColor = FIXED_COLORS.get(
                            BuiltInRegistries.ITEM.getKey(drink.getItem()).toString());
                    if (fixedColor != null) {
                        return fixedColor;
                    }
                    int itemColor = Minecraft.getInstance().getItemColors().getColor(drink, 0);
                    if (itemColor != -1) {
                        return itemColor;
                    }
                }
            }
            return fallbackColor(pos, tintIndex);
        }, GlassDisplayRegistry.GLASS_DISPLAY.get());
    }

    private static int fallbackColor(BlockPos pos, int cup) {
        long seed = pos.asLong() + 0x9E3779B97F4A7C15L * (cup + 1L);
        seed = (seed ^ (seed >>> 30)) * 0xBF58476D1CE4E5B9L;
        seed = (seed ^ (seed >>> 27)) * 0x94D049BB133111EBL;
        seed ^= seed >>> 31;
        float hue = (seed & 0xFFFFFFL) / 16777216.0F;
        return Mth.hsvToRgb(hue, 0.65F, 0.9F);
    }
}
