package com.aizistral.enigmaticlegacy.gui.containers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.packets.server.PacketInkwellField;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 建筑师墨水瓶（传说铭刻台）客户端容器界面。
 */
@Environment(EnvType.CLIENT)
public class LoreInscriberScreen extends AbstractContainerScreen<LoreInscriberContainer> implements ContainerListener {
    private static final ResourceLocation ANVIL_RESOURCE = EnigmaticLegacy.id("textures/gui/inkwell_gui.png");
    private final ResourceLocation guiTexture;
    private EditBox nameField;

    public LoreInscriberScreen(LoreInscriberContainer container, Inventory inventory, Component title) {
        this(container, inventory, title, ANVIL_RESOURCE);
        this.titleLabelX = 60;
    }

    private LoreInscriberScreen(LoreInscriberContainer container, Inventory inventory, Component title,
                                ResourceLocation guiTexture) {
        super(container, inventory, title);
        this.guiTexture = guiTexture;
    }

    protected void initFields() {
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        this.nameField = new EditBox(this.font, i + 55, j + 30, 95, 12, Component.translatable("container.repair"));
        this.nameField.setCanLoseFocus(false);
        this.nameField.setTextColor(-1);
        this.nameField.setTextColorUneditable(-1);
        this.nameField.setBordered(false);
        this.nameField.setMaxLength(128);
        this.nameField.setResponder(this::renameResponder);
        this.addWidget(this.nameField);
        this.setInitialFocus(this.nameField);
    }

    @Override
    protected void init() {
        super.init();
        this.initFields();
        this.menu.addSlotListener(this);
    }

    @Override
    public void removed() {
        super.removed();
        this.menu.removeSlotListener(this);
    }

    @Override
    public void render(GuiGraphics graphics, int x, int y, float partialTicks) {
        super.render(graphics, x, y, partialTicks);
        RenderSystem.disableBlend();
        this.renderNameField(graphics, x, y, partialTicks);
        this.renderTooltip(graphics, x, y);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int x, int y) {
        RenderSystem.clearColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, this.guiTexture);
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        graphics.blit(this.guiTexture, i, j, 0, 0, this.imageWidth, this.imageHeight);
        graphics.blit(this.guiTexture, i + 52, j + 26, 0,
                this.imageHeight + (this.menu.getSlot(0).hasItem() ? 0 : 16), 102, 16);
        if (this.menu.getSlot(0).hasItem() && !this.menu.getSlot(1).hasItem()) {
            graphics.blit(this.guiTexture, i + 71, j + 49, this.imageWidth, 0, 28, 21);
        }
    }

    @Override
    public void resize(Minecraft minecraft, int width, int height) {
        String s = this.nameField.getValue();
        this.init(minecraft, width, height);
        this.nameField.setValue(s);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256 && this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.closeContainer();
        }
        return !this.nameField.keyPressed(keyCode, scanCode, modifiers) && !this.nameField.canConsumeInput()
                ? super.keyPressed(keyCode, scanCode, modifiers) : true;
    }

    private void renameResponder(String input) {
        if (!input.isEmpty()) {
            String s = input;
            Slot slot = this.menu.getSlot(0);
            if (slot != null && slot.hasItem() && !slot.getItem().has(DataComponents.CUSTOM_NAME)
                    && input.equals(slot.getItem().getHoverName().getString())) {
                s = "";
            }

            this.menu.updateItemName(s);
            EnigmaticNetwork.sendToServer(new PacketInkwellField(s));
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int x, int y) {
        graphics.drawString(this.font, this.title, 52, 13, 4210752);
        RenderSystem.disableBlend();
    }

    public void renderNameField(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.nameField.render(graphics, mouseX, mouseY, partialTicks);
    }

    @Override
    public void slotChanged(AbstractContainerMenu containerToSend, int slotInd, ItemStack stack) {
        if (slotInd == 0) {
            this.nameField.setValue(stack.isEmpty() ? "" : stack.getHoverName().getString());
            this.nameField.setEditable(!stack.isEmpty());
            this.setFocused(this.nameField);
        }
    }

    @Override
    public void dataChanged(AbstractContainerMenu container, int index, int value) {
        // 空实现
    }
}
