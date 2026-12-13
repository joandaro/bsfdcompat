package com.jos.bsfdcompat.client;

import com.jos.bsfdcompat.BSFDCompat;
import com.jos.bsfdcompat.block.PreparedMealDisplayBlockEntity;
import com.jos.bsfdcompat.registry.KitchenRegistry;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BSFDCompat.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PreparedMealDisplayColors {
    private PreparedMealDisplayColors() {
    }

    @SubscribeEvent
    public static void registerColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> {
            if (level != null && pos != null && tintIndex >= 1 && tintIndex <= 3
                    && level.getBlockEntity(pos) instanceof PreparedMealDisplayBlockEntity display
                    && !display.getMeal().isEmpty()) {
                return Minecraft.getInstance().getItemColors().getColor(display.getMeal(), tintIndex);
            }
            return -1;
        }, KitchenRegistry.PREPARED_MEAL_DISPLAY.get());
    }
}
