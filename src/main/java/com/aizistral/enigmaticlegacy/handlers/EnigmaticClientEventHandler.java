package com.aizistral.enigmaticlegacy.handlers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.client.QuoteHandler;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.gui.EnderChestInventoryButton;
import com.aizistral.enigmaticlegacy.gui.PermadeathScreen;
import com.aizistral.enigmaticlegacy.gui.ToggleMagnetEffectsButton;
import com.aizistral.enigmaticlegacy.objects.QuarkHelper;
import com.aizistral.enigmaticlegacy.packets.server.PacketAnvilField;
import com.aizistral.enigmaticlegacy.packets.server.PacketEnchantingGUI;
import com.aizistral.enigmaticlegacy.packets.server.PacketEnderRingKey;
import com.aizistral.enigmaticlegacy.packets.server.PacketToggleMagnetEffects;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.player.Player;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * 客户端事件处理器：挂载 Tooltip 诅咒文本模糊化、物品栏快捷按钮、旁白绘制、客户端 tick 队列及配置恢复。
 */
@Environment(EnvType.CLIENT)
public class EnigmaticClientEventHandler {
    public static final List<Toast> SCHEDULED_TOASTS = new ArrayList<>();
    private static long clientWorldTicks = 0L;

    public static void init(EnigmaticKeybindHandler keybindHandler) {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) ->
                EnigmaticEventHandler.obscureCursedTooltip(Minecraft.getInstance().player, stack, lines));

        HudElementRegistry.addLast(EnigmaticLegacy.id("quote_subtitles"), (graphics, deltaTracker) ->
                QuoteHandler.INSTANCE.onOverlayRender(graphics));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            onScreenInit(screen);
            ScreenEvents.afterExtract(screen).register((renderedScreen, graphics, mouseX, mouseY, tickDelta) ->
                    QuoteHandler.INSTANCE.onScreenRender(graphics));
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> onClientTick(mc, keybindHandler));
    }

    private static void onScreenInit(Screen screen) {
        if (PermadeathScreen.active != null && screen != PermadeathScreen.active) {
            Minecraft.getInstance().setScreen(PermadeathScreen.active);
            return;
        }

        if (screen instanceof AnvilScreen) {
            EnigmaticNetwork.sendToServer(new PacketAnvilField(""));
            try {
                for (Field f : screen.getClass().getDeclaredFields()) {
                    f.setAccessible(true);
                    if (f.get(screen) instanceof EditBox widget) {
                        widget.setMaxLength(64);
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        if (screen instanceof EnchantmentScreen || (QuarkHelper.getMatrixEnchanterClass() != null
                && QuarkHelper.getMatrixEnchanterClass().isInstance(screen))) {
            EnigmaticNetwork.sendToServer(new PacketEnchantingGUI());
        }

        if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) {
            AbstractContainerScreen<?> gui = (AbstractContainerScreen<?>) screen;
            boolean isCreative = screen instanceof CreativeModeInventoryScreen;

            EnderChestInventoryButton enderButton = new EnderChestInventoryButton(
                    gui, 0, 0, 20, 18, 0, 0, 19,
                    EnigmaticLegacy.id("textures/gui/ender_chest_button.png"),
                    button -> EnigmaticNetwork.sendToServer(new PacketEnderRingKey(true))
            );
            Tuple<Integer, Integer> enderOffsets = enderButton.getOffsets(isCreative);
            enderButton.setX(gui.leftPos + enderOffsets.getA());
            enderButton.setY(gui.topPos + enderOffsets.getB());
            Screens.getWidgets(screen).add(enderButton);

            ToggleMagnetEffectsButton magnetButton = new ToggleMagnetEffectsButton(
                    gui, 0, 0, 20, 18, 21, 0, 19,
                    EnigmaticLegacy.id("textures/gui/ender_chest_button.png"),
                    button -> EnigmaticNetwork.sendToServer(new PacketToggleMagnetEffects())
            );
            Tuple<Integer, Integer> magnetOffsets = magnetButton.getOffsets(isCreative);
            magnetButton.setX(gui.leftPos + magnetOffsets.getA());
            magnetButton.setY(gui.topPos + magnetOffsets.getB());
            Screens.getWidgets(screen).add(magnetButton);

            if (QuarkHelper.getMiniButtonClass() != null) {
                for (AbstractWidget widget : Screens.getWidgets(screen)) {
                    if (QuarkHelper.getMiniButtonClass().isInstance(widget)) {
                        widget.setY(widget.getY() - 22);
                    }
                }
            }
        }
    }

    private static void onClientTick(Minecraft mc, EnigmaticKeybindHandler keybindHandler) {
        keybindHandler.onClientTick(mc);

        try {
            Player player = mc.player;

            if (player != null) {
                if (clientWorldTicks != player.level().getGameTime()) {
                    clientWorldTicks = player.level().getGameTime();
                    EnigmaticLegacy.PROXY.updateInfinitumCounters();
                }
            }

            if (player == null) {
                if (OmniconfigWrapper.onRemoteServer) {
                    for (OmniconfigWrapper wrapper : OmniconfigWrapper.wrapperRegistry.values()) {
                        EnigmaticLegacy.LOGGER.info("Dismissing values of "
                                + wrapper.config.getConfigFile().getName() + " in favor of local config...");

                        for (Omniconfig.GenericParameter param : wrapper.retrieveInvocationList()) {
                            if (param.isSynchronized()) {
                                String oldValue = param.valueToString();
                                param.invoke(wrapper.config);
                                EnigmaticLegacy.LOGGER.info("Value of '" + param.getId() + "' was restored to '"
                                        + param.valueToString() + "'; former server-forced value: " + oldValue);
                            }
                        }
                    }
                    OmniconfigWrapper.onRemoteServer = false;
                }
            }

            EnigmaticEventHandler.DEFERRED_TOASTS.tick(player);

            if (EnigmaticEventHandler.DEFERRED_TOASTS.getCooldown(player) == 1 && !SCHEDULED_TOASTS.isEmpty()) {
                mc.getToastManager().addToast(SCHEDULED_TOASTS.get(0));
                SCHEDULED_TOASTS.remove(0);

                if (!SCHEDULED_TOASTS.isEmpty()) {
                    EnigmaticEventHandler.DEFERRED_TOASTS.put(player, 5);
                }
            }
        } catch (Exception ex) {
            // 忽略退档或切换维度瞬间空指针
        }
    }
}
