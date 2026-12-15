package com.aizistral.enigmaticlegacy.gui.containers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.packets.server.PacketInkwellField;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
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
    private static final Identifier ANVIL_RESOURCE = EnigmaticLegacy.id("textures/gui/inkwell_gui.png");
    private final Identifier guiTexture;
    private EditBox nameField;

    public LoreInscriberScreen(LoreInscriberContainer container, Inventory inventory, Component title) {
        this(container, inventory, title, ANVIL_RESOURCE);
        this.titleLabelX = 60;
    }

    private LoreInscriberScreen(LoreInscriberContainer container, Inventory inventory, Component title,
                                Identifier guiTexture) {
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
    public void extractRenderState(GuiGraphicsExtractor graphics, int x, int y, float partialTicks) {
        super.extractRenderState(graphics, x, y, partialTicks);
        this.renderNameField(graphics, x, y, partialTicks);
        this.extractTooltip(graphics, x, y);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int x, int y, float partialTicks) {
        super.extractBackground(graphics, x, y, partialTicks);
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, this.guiTexture, i, j, 0.0F, 0.0F,
                this.imageWidth, this.imageHeight, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, this.guiTexture, i + 52, j + 26, 0.0F,
                (float) (this.imageHeight + (this.menu.getSlot(0).hasItem() ? 0 : 16)), 102, 16, 256, 256);
        if (this.menu.getSlot(0).hasItem() && !this.menu.getSlot(1).hasItem()) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.guiTexture, i + 71, j + 49,
                    (float) this.imageWidth, 0.0F, 28, 21, 256, 256);
        }
    }

    @Override
    public void resize(int width, int height) {
        String s = this.nameField.getValue();
        this.init(width, height);
        this.nameField.setValue(s);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == 256 && this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.closeContainer();
        }
        return !this.nameField.keyPressed(event) && !this.nameField.canConsumeInput()
                ? super.keyPressed(event) : true;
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
    protected void extractLabels(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.text(this.font, this.title, 52, 13, 0xFF404040, false);
    }

    public void renderNameField(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        this.nameField.extractRenderState(graphics, mouseX, mouseY, partialTicks);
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
