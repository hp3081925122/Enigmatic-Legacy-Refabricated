package com.aizistral.enigmaticlegacy.mixin;

import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.network.DisconnectionDetails;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 开放断线界面的连接断开详情访问器。
 */
@Mixin(DisconnectedScreen.class)
public interface AccessorDisconnectedScreen {

    @Accessor
    DisconnectionDetails getDetails();
}
