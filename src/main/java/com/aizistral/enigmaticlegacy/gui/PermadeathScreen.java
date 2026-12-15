package com.aizistral.enigmaticlegacy.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * 魂逝永久封档提示界面（玩家消耗全部灵魂后强制断开存档并返回世界列表）。
 */
@Environment(EnvType.CLIENT)
public class PermadeathScreen extends Screen {
    public static PermadeathScreen active = null;
    private final Component reason;
    private MultiLineLabel message = MultiLineLabel.EMPTY;
    private final Screen parent;
    private int textHeight;

    public PermadeathScreen(Screen parent, Component title, Component reason) {
        super(title);
        this.parent = parent;
        this.reason = reason;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void init() {
        this.clearWidgets();

        this.message = MultiLineLabel.create(this.font,
                ((MutableComponent) this.reason).withStyle(ChatFormatting.WHITE), this.width - 50);
        this.textHeight = this.message.getLineCount() * 9;

        this.addRenderableWidget(Button.builder(Component.translatable("gui.enigmaticlegacy.toWorldList"), b -> {
            active = null;
            if (this.minecraft != null) {
                this.minecraft.setScreen(this.parent);
            }
        }).bounds(this.width / 2 - 100, Math.min(this.height / 2 + this.textHeight / 2 + 9, this.height - 30), 200, 20)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        this.init();

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2,
                this.height / 2 - this.textHeight / 2 - 9 * 2, 0xFFAAAAAA);
        this.message.visitLines(TextAlignment.CENTER, this.width / 2, this.height / 2 - this.textHeight / 2,
                9, graphics.textRenderer());
    }
}
