package com.aizistral.enigmaticlegacy.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;

import javax.annotation.Nonnull;

/**
 * 物品栏界面快捷功能按钮基类（自适应生存/创造/配方书展开位移）。
 */
@Environment(EnvType.CLIENT)
public abstract class PlayerInventoryButton extends ImageButton {
    protected final AbstractContainerScreen<?> parentGui;
    protected final ResourceLocation resourceLocation;
    protected int xTexStart = 0;
    protected int yTexStart = 0;
    protected int textureWidth = 0;
    protected int textureHeight = 0;
    protected int yDiffTex = 0;
    protected boolean isRecipeBookVisible = false;

    public PlayerInventoryButton(AbstractContainerScreen<?> gui, int xIn, int yIn, int widthIn, int heightIn,
                                 int xTexStartIn, int yTexStartIn, int yDiffTextIn,
                                 ResourceLocation resourceLocationIn, Button.OnPress onPressIn) {
        super(xIn, yIn, widthIn, heightIn, new WidgetSprites(resourceLocationIn, resourceLocationIn), onPressIn);
        this.parentGui = gui;
        this.resourceLocation = resourceLocationIn;
        this.xTexStart = xTexStartIn;
        this.yTexStart = yTexStartIn;
        this.textureWidth = 256;
        this.textureHeight = 256;
        this.yDiffTex = yDiffTextIn;
    }

    @Override
    public void renderWidget(@Nonnull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.active = true;

        if (this.parentGui instanceof InventoryScreen inventoryScreen) {
            boolean lastVisible = this.isRecipeBookVisible;
            this.isRecipeBookVisible = inventoryScreen.getRecipeBookComponent().isVisible();

            if (lastVisible != this.isRecipeBookVisible) {
                Tuple<Integer, Integer> offsets = this.getOffsets(false);
                this.setPosition(this.parentGui.leftPos + offsets.getA(), this.parentGui.topPos + offsets.getB());
            }
        } else if (this.parentGui instanceof CreativeModeInventoryScreen creativeScreen) {
            if (!creativeScreen.isInventoryOpen()) {
                this.active = false;
                return;
            }
        }

        if (this.beforeRender(graphics, mouseX, mouseY, partialTicks)) {
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, this.resourceLocation);
            int v = this.yTexStart;
            if (this.isHoveredOrFocused()) {
                v += this.yDiffTex;
            }

            RenderSystem.enableDepthTest();
            graphics.blit(this.resourceLocation, this.getX(), this.getY(), this.xTexStart, v,
                    this.width, this.height, this.textureWidth, this.textureHeight);
        }
    }

    protected abstract boolean beforeRender(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks);

    public abstract Tuple<Integer, Integer> getOffsets(boolean creative);
}
