package com.aizistral.enigmaticlegacy.handlers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.config.OmniconfigHandler;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.packets.server.PacketEnderRingKey;
import com.aizistral.enigmaticlegacy.packets.server.PacketSpellstoneKey;
import com.aizistral.enigmaticlegacy.packets.server.PacketXPScrollKey;
import com.aizistral.enigmaticlegacy.registries.EnigmaticItems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.lwjgl.glfw.GLFW;

/**
 * 客户端按键绑定与输入处理器：负责末影箱、魂石主动技能、经验卷轴快捷键与天使祝福二段跳触发。
 */
@Environment(EnvType.CLIENT)
public class EnigmaticKeybindHandler {
    public static boolean checkVariable;
    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(EnigmaticLegacy.id("enigmatic_legacy"));

    public KeyMapping enderRingKey;
    public KeyMapping spellstoneAbilityKey;
    public KeyMapping xpScrollKey;

    private boolean spaceDown = false;

    public void registerKeys() {
        this.enderRingKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.enderRing", GLFW.GLFW_KEY_I, CATEGORY));
        this.spellstoneAbilityKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.spellstoneAbility", GLFW.GLFW_KEY_K, CATEGORY));
        this.xpScrollKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.xpScroll", GLFW.GLFW_KEY_J, CATEGORY));
    }

    public void onClientTick(Minecraft mc) {
        if (!mc.isWindowActive() || mc.player == null) {
            return;
        }

        boolean currentSpaceDown = mc.options.keyJump.isDown();
        boolean jumpClicked = false;

        if (this.spaceDown != currentSpaceDown) {
            this.spaceDown = currentSpaceDown;
            if (currentSpaceDown) {
                jumpClicked = true;
            }
        }

        if (mc.player.isFallFlying()) {
            jumpClicked = mc.options.keyJump.isDown();
        }

        if (!OmniconfigHandler.angelBlessingDoubleJump.getValue()) {
            jumpClicked = false;
        }

        if (this.enderRingKey != null && this.enderRingKey.consumeClick()) {
            if (mc.isWindowActive()) {
                EnigmaticNetwork.sendToServer(new PacketEnderRingKey(true));
            }
        }

        if (this.xpScrollKey != null && this.xpScrollKey.consumeClick()) {
            EnigmaticNetwork.sendToServer(new PacketXPScrollKey(true));
        }

        if (this.spellstoneAbilityKey != null && this.spellstoneAbilityKey.isDown()
                && SuperpositionHandler.hasCurio(mc.player, EnigmaticItems.ENIGMATIC_ITEM)) {
            EnigmaticNetwork.sendToServer(new PacketSpellstoneKey(true));
        } else if (this.spellstoneAbilityKey != null && this.spellstoneAbilityKey.consumeClick()
                && SuperpositionHandler.hasSpellstone(mc.player)) {
            EnigmaticNetwork.sendToServer(new PacketSpellstoneKey(true));
        } else if (jumpClicked) {
            LocalPlayer player = mc.player;
            if (!player.isInWater() && !player.onGround() && !player.isCreative() && !player.isSpectator()
                    && SuperpositionHandler.hasCurio(player, EnigmaticItems.ANGEL_BLESSING)) {
                EnigmaticNetwork.sendToServer(new PacketSpellstoneKey(true));
            }
        }
    }
}
