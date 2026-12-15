package com.aizistral.enigmaticlegacy.fabric;

import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * 1.21.1 Fabric 统一网络通道工具，承接原版 32 个客户端/服务端网络包。
 */
import com.aizistral.enigmaticlegacy.packets.clients.*;
import com.aizistral.enigmaticlegacy.packets.server.*;

public final class EnigmaticNetwork {
    private static boolean packetsRegistered = false;

    private EnigmaticNetwork() {
    }

    /**
     * 统一注册全部 30 个 S2C/C2S CustomPacketPayload 编解码器与处理器。
     */
    public static void registerPackets() {
        if (packetsRegistered) {
            return;
        }
        packetsRegistered = true;

        registerS2C(PacketRecallParticles.TYPE, PacketRecallParticles.STREAM_CODEC, PacketRecallParticles::handle);
        registerS2C(PacketPlayerMotion.TYPE, PacketPlayerMotion.STREAM_CODEC, PacketPlayerMotion::handle);
        registerS2C(PacketPlayerRotations.TYPE, PacketPlayerRotations.STREAM_CODEC, PacketPlayerRotations::handle);
        registerS2C(PacketPlayerSetlook.TYPE, PacketPlayerSetlook.STREAM_CODEC, PacketPlayerSetlook::handle);
        registerS2C(PacketPortalParticles.TYPE, PacketPortalParticles.STREAM_CODEC, PacketPortalParticles::handle);
        registerS2C(PacketSlotUnlocked.TYPE, PacketSlotUnlocked.STREAM_CODEC, PacketSlotUnlocked::handle);
        registerS2C(PacketHandleItemPickup.TYPE, PacketHandleItemPickup.STREAM_CODEC, PacketHandleItemPickup::handle);
        registerS2C(PacketUpdateNotification.TYPE, PacketUpdateNotification.STREAM_CODEC, PacketUpdateNotification::handle);
        registerS2C(PacketWitherParticles.TYPE, PacketWitherParticles.STREAM_CODEC, PacketWitherParticles::handle);
        registerS2C(PacketFlameParticles.TYPE, PacketFlameParticles.STREAM_CODEC, PacketFlameParticles::handle);
        registerS2C(PacketSetEntryState.TYPE, PacketSetEntryState.STREAM_CODEC, PacketSetEntryState::handle);
        registerS2C(PacketForceArrowRotations.TYPE, PacketForceArrowRotations.STREAM_CODEC, PacketForceArrowRotations::handle);
        registerS2C(PacketSyncTransientData.TYPE, PacketSyncTransientData.STREAM_CODEC, PacketSyncTransientData::handle);
        registerS2C(PacketGenericParticleEffect.TYPE, PacketGenericParticleEffect.STREAM_CODEC, PacketGenericParticleEffect::handle);
        registerS2C(PacketUpdateExperience.TYPE, PacketUpdateExperience.STREAM_CODEC, PacketUpdateExperience::handle);
        registerS2C(PacketPatchouliForce.TYPE, PacketPatchouliForce.STREAM_CODEC, PacketPatchouliForce::handle);
        registerS2C(PacketSyncPlayTime.TYPE, PacketSyncPlayTime.STREAM_CODEC, PacketSyncPlayTime::handle);
        registerS2C(PacketCosmicRevive.TYPE, PacketCosmicRevive.STREAM_CODEC, PacketCosmicRevive::handle);
        registerS2C(PacketUpdateCompass.TYPE, PacketUpdateCompass.STREAM_CODEC, PacketUpdateCompass::handle);
        registerS2C(PacketPlayQuote.TYPE, PacketPlayQuote.STREAM_CODEC, PacketPlayQuote::handle);
        registerS2C(PacketPermadeath.TYPE, PacketPermadeath.STREAM_CODEC, PacketPermadeath::handle);

        registerC2S(PacketEnderRingKey.TYPE, PacketEnderRingKey.STREAM_CODEC, PacketEnderRingKey::handle);
        registerC2S(PacketSpellstoneKey.TYPE, PacketSpellstoneKey.STREAM_CODEC, PacketSpellstoneKey::handle);
        registerC2S(PacketConfirmTeleportation.TYPE, PacketConfirmTeleportation.STREAM_CODEC, PacketConfirmTeleportation::handle);
        registerC2S(PacketXPScrollKey.TYPE, PacketXPScrollKey.STREAM_CODEC, PacketXPScrollKey::handle);
        registerC2S(PacketAnvilField.TYPE, PacketAnvilField.STREAM_CODEC, PacketAnvilField::handle);
        registerC2S(PacketInkwellField.TYPE, PacketInkwellField.STREAM_CODEC, PacketInkwellField::handle);
        registerC2S(PacketToggleMagnetEffects.TYPE, PacketToggleMagnetEffects.STREAM_CODEC, PacketToggleMagnetEffects::handle);
        registerC2S(PacketEnchantingGUI.TYPE, PacketEnchantingGUI.STREAM_CODEC, PacketEnchantingGUI::handle);
        registerC2S(PacketUpdateElytraBoosting.TYPE, PacketUpdateElytraBoosting.STREAM_CODEC, PacketUpdateElytraBoosting::handle);
    }

    /**
     * 注册服务端发往客户端（S2C）的数据包类型与客户端处理器。
     */
    public static <T extends CustomPacketPayload> void registerS2C(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            Consumer<T> clientHandler
    ) {
        PayloadTypeRegistry.clientboundPlay().register(type, codec);
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            ClientRegistrar.registerS2CHandler(type, clientHandler);
        }
    }

    /**
     * 注册客户端发往服务端（C2S）的数据包类型与服务端处理器。
     */
    public static <T extends CustomPacketPayload> void registerC2S(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            BiConsumer<T, ServerPlayer> serverHandler
    ) {
        PayloadTypeRegistry.serverboundPlay().register(type, codec);
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) ->
                context.server().execute(() -> serverHandler.accept(payload, context.player())));
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if (player != null && ServerPlayNetworking.canSend(player, payload.type())) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sendToAll(MinecraftServer server, CustomPacketPayload payload) {
        if (server == null) {
            return;
        }
        for (ServerPlayer player : PlayerLookup.all(server)) {
            sendToPlayer(player, payload);
        }
    }

    public static void sendToTracking(Entity entity, CustomPacketPayload payload) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        for (ServerPlayer player : PlayerLookup.tracking(entity)) {
            sendToPlayer(player, payload);
        }
        if (entity instanceof ServerPlayer self) {
            sendToPlayer(self, payload);
        }
    }

    public static void sendToNear(ServerLevel level, Vec3 pos, double radius, CustomPacketPayload payload) {
        if (level == null) {
            return;
        }
        for (ServerPlayer player : PlayerLookup.around(level, pos, radius)) {
            sendToPlayer(player, payload);
        }
    }

    public static void sendToNear(ServerLevel level, BlockPos pos, double radius, CustomPacketPayload payload) {
        sendToNear(level, Vec3.atCenterOf(pos), radius, payload);
    }

    public static void sendToNear(ServerLevel level, double x, double y, double z, double radius, CustomPacketPayload payload) {
        sendToNear(level, new Vec3(x, y, z), radius, payload);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            ClientRegistrar.sendToServer(payload);
        }
    }

    /**
     * 延迟隔离客户端网络类加载，保证专用服务端不触碰 ClientPlayNetworking。
     */
    private static final class ClientRegistrar {
        private static <T extends CustomPacketPayload> void registerS2CHandler(
                CustomPacketPayload.Type<T> type,
                Consumer<T> handler
        ) {
            ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) ->
                    context.client().execute(() -> handler.accept(payload)));
        }

        private static void sendToServer(CustomPacketPayload payload) {
            if (ClientPlayNetworking.canSend(payload.type())) {
                ClientPlayNetworking.send(payload);
            }
        }
    }
}
