package com.aizistral.enigmaticlegacy.gui;

import com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler;
import com.aizistral.enigmaticlegacy.items.MagnetRing;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Tuple;

/**
 * 物品栏磁铁指环吸附开关按钮。
 */
@Environment(EnvType.CLIENT)
public class ToggleMagnetEffectsButton extends PlayerInventoryButton {

    public ToggleMagnetEffectsButton(AbstractContainerScreen<?> gui, int xIn, int yIn, int widthIn, int heightIn,
                                     int xTexStartIn, int yTexStartIn, int yDiffTextIn,
                                     Identifier resourceLocationIn, OnPress onPressIn) {
        super(gui, xIn, yIn, widthIn, heightIn, xTexStartIn, yTexStartIn, yDiffTextIn, resourceLocationIn, onPressIn);
    }

    @Override
    protected boolean beforeRender(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        if (Minecraft.getInstance().player == null) {
            this.active = false;
            return false;
        }
        boolean hasRing = SuperpositionHandler.hasCurio(Minecraft.getInstance().player, EnigmaticItems.MAGNET_RING)
                || SuperpositionHandler.hasCurio(Minecraft.getInstance().player, EnigmaticItems.SUPER_MAGNET_RING);

        if (!hasRing || !MagnetRing.inventoryButtonEnabled.getValue()) {
            this.active = false;
            return false;
        } else {
            TransientPlayerData data = TransientPlayerData.get(Minecraft.getInstance().player);
            this.xTexStart = data.getDisabledMagnetRingEffects() ? 42 : 21;
            return true;
        }
    }

    @Override
    public Tuple<Integer, Integer> getOffsets(boolean creative) {
        int x = creative ? 147 + MagnetRing.buttonOffsetXCreative.getValue() : 127 + MagnetRing.buttonOffsetX.getValue();
        int y = creative ? 5 + MagnetRing.buttonOffsetYCreative.getValue() : 61 + MagnetRing.buttonOffsetY.getValue();
        return new Tuple<>(x, y);
    }
}
