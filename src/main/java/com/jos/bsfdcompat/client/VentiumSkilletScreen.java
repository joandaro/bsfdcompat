package com.jos.bsfdcompat.client;

import com.jos.bsfdcompat.BSFDCompat;
import com.jos.bsfdcompat.block.VentiumSkilletMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public final class VentiumSkilletScreen extends AbstractContainerScreen<VentiumSkilletMenu> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(
            BSFDCompat.MODID, "textures/gui/ventium_skillet.png");
    private static final int ARROW_X = 83;
    private static final int ARROW_Y = 38;
    private static final int ARROW_WIDTH = 10;
    // Each inset matches one row of the small downward arrow already in the GUI texture.
    private static final int[] ARROW_INSETS = {3, 3, 3, 3, 0, 0, 1, 2, 3, 4};

    public VentiumSkilletScreen(VentiumSkilletMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 166;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);

        int progress = menu.getCookProgressScaled(ARROW_INSETS.length);
        for (int row = 0; row < progress; row++) {
            int inset = ARROW_INSETS[row];
            graphics.fill(leftPos + ARROW_X + inset, topPos + ARROW_Y + row,
                    leftPos + ARROW_X + ARROW_WIDTH - inset, topPos + ARROW_Y + row + 1,
                    0xFFFFFFFF);
        }
    }
}
