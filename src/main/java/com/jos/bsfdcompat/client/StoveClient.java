package com.jos.bsfdcompat.client;

import com.jos.bsfdcompat.BSFDCompat;
import com.jos.bsfdcompat.registry.StoveRegistry;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import vectorwing.farmersdelight.client.renderer.DefaultStoveRenderer;

@Mod.EventBusSubscriber(modid = BSFDCompat.MODID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.MOD)
public final class StoveClient {
    private static final ResourceLocation VARIANT =
            new ResourceLocation(BSFDCompat.MODID, "stove_variant");

    private StoveClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(StoveRegistry.STOVE_ITEM.get(), VARIANT,
                (stack, level, entity, seed) -> StoveRegistry.isEverdawn(stack) ? 1.0F : 0.0F));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(StoveRegistry.STOVE_ENTITY.get(), DefaultStoveRenderer::new);
    }
}
