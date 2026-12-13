package com.jos.bsfdcompat.client;

import com.jos.bsfdcompat.BSFDCompat;
import com.jos.bsfdcompat.registry.VentiumSkilletRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import vectorwing.farmersdelight.client.ClientSetup;
import vectorwing.farmersdelight.common.item.SkilletItem;

import java.util.function.Consumer;

@Mod.EventBusSubscriber(modid = BSFDCompat.MODID,
        bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class VentiumSkilletRenderer extends BlockEntityWithoutLevelRenderer {
    public VentiumSkilletRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
    }

    public static void initialize(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private final VentiumSkilletRenderer renderer = new VentiumSkilletRenderer();

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return renderer;
            }

            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entity,
                                                    InteractionHand hand, ItemStack stack) {
                return stack.getTag() != null && stack.getTag().contains("FlipTimeStamp")
                        ? ClientSetup.SKILLET_FLIP : null;
            }
        });
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(VentiumSkilletRegistry.getSkillet(),
                    new ResourceLocation("minecraft", "cooking"),
                    (stack, level, entity, seed) ->
                            stack.getTagElement("Cooking") != null ? 1.0F : 0.0F);
            MenuScreens.register(VentiumSkilletRegistry.getSkilletMenuType(), VentiumSkilletScreen::new);
        });
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext displayContext,
                             PoseStack poseStack, MultiBufferSource buffers,
                             int packedLight, int packedOverlay) {
        Minecraft minecraft = Minecraft.getInstance();
        ItemRenderer itemRenderer = minecraft.getItemRenderer();
        CompoundTag cookingTag = stack.getTagElement("Cooking");
        ItemStack food = cookingTag == null ? ItemStack.EMPTY : ItemStack.of(cookingTag);
        CompoundTag tag = stack.getTag();
        float flipProgress = 0.0F;

        if (!food.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.5D, 0.0625D, 0.5D);

            if (tag != null && tag.contains("FlipTimeStamp") && minecraft.level != null) {
                flipProgress = Mth.clamp((minecraft.level.getGameTime()
                        - tag.getLong("FlipTimeStamp") + minecraft.getFrameTime())
                        / SkilletItem.FLIP_TIME, 0.0F, 1.0F);
                poseStack.translate(0.0D, 0.4F * Mth.sin(flipProgress * Mth.PI), 0.0D);
                poseStack.mulPose(Axis.XP.rotationDegrees(180.0F
                        * (flipProgress + (tag.getBoolean("Flipped") ? 1.0F : 0.0F))));
            } else {
                poseStack.mulPose(Axis.XP.rotationDegrees(
                        tag != null && tag.getBoolean("Flipped") ? 180.0F : 0.0F));
            }

            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.scale(0.5F, 0.5F, 0.5F);
            if (displayContext != ItemDisplayContext.GUI) {
                itemRenderer.renderStatic(food, ItemDisplayContext.FIXED, packedLight,
                        packedOverlay, poseStack, buffers, minecraft.level, 0);
            }
            poseStack.popPose();
        }

        poseStack.pushPose();
        if (flipProgress != 0.0F && displayContext.firstPerson()) {
            poseStack.translate(0.0D, 0.0D, 1.0D);
            poseStack.mulPose(Axis.XN.rotationDegrees(
                    Mth.sin(flipProgress * Mth.TWO_PI) * 6.0F));
            poseStack.translate(0.0D, 0.0D, -1.0D);
            poseStack.translate(0.0D, 0.0D, -Mth.sin(flipProgress * Mth.PI) * 0.2D);
        }

        // Use the item's original baked model, without resolving the cooking override again.
        // This keeps the renamed local textures while preserving the handheld food animation.
        BakedModel skilletModel = itemRenderer.getItemModelShaper().getItemModel(stack);
        poseStack.translate(0.5D, 0.5D, 0.5D);
        itemRenderer.render(stack, ItemDisplayContext.NONE, false, poseStack, buffers,
                packedLight, packedOverlay, skilletModel);
        poseStack.popPose();
    }
}
