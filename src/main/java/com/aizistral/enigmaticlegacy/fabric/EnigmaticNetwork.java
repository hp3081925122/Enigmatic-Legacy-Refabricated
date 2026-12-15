package com.aizistral.enigmaticlegacy.fabric;

import com.aizistral.enigmaticlegacy.packets.clients.*;
import com.aizistral.enigmaticlegacy.packets.server.*;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * 1.20.1 Fabric 统一网络通道工具，承接原版全部客户端/服务端网络包。
 */
public final class EnigmaticNetwork {
    private static boolean packetsRegistered = false;

    /**
     * 1.20.1 统一网络包接口，由全部 S2C/C2S 包实现。
     */
    public interface EnigmaticPacket {
        ResourceLocation getPacketId();

        void encode(FriendlyByteBuf buf);
    }

    private EnigmaticNetwork() {
    }

    /**
     * 统一注册全部 30 个 S2C/C2S 网络包编解码器与处理器。
     */
    public static void registerPackets() {
        if (packetsRegistered) {
            return;
        }
        packetsRegistered = true;

        registerS2C(PacketRecallParticles.ID, PacketRecallParticles::decode, PacketRecallParticles::handle);
        registerS2C(PacketPlayerMotion.ID, PacketPlayerMotion::decode, PacketPlayerMotion::handle);
        registerS2C(PacketPlayerRotations.ID, PacketPlayerRotations::decode, PacketPlayerRotations::handle);
        registerS2C(PacketPlayerSetlook.ID, PacketPlayerSetlook::decode, PacketPlayerSetlook::handle);
        registerS2C(PacketPortalParticles.ID, PacketPortalParticles::decode, PacketPortalParticles::handle);
        registerS2C(PacketSlotUnlocked.ID, PacketSlotUnlocked::decode, PacketSlotUnlocked::handle);
        registerS2C(PacketHandleItemPickup.ID, PacketHandleItemPickup::decode, PacketHandleItemPickup::handle);
        registerS2C(PacketUpdateNotification.ID, PacketUpdateNotification::decode, PacketUpdateNotification::handle);
        registerS2C(PacketWitherParticles.ID, PacketWitherParticles::decode, PacketWitherParticles::handle);
        registerS2C(PacketFlameParticles.ID, PacketFlameParticles::decode, PacketFlameParticles::handle);
        registerS2C(PacketSetEntryState.ID, PacketSetEntryState::decode, PacketSetEntryState::handle);
        registerS2C(PacketForceArrowRotations.ID, PacketForceArrowRotations::decode, PacketForceArrowRotations::handle);
        registerS2C(PacketSyncTransientData.ID, PacketSyncTransientData::decode, PacketSyncTransientData::handle);
        registerS2C(PacketGenericParticleEffect.ID, PacketGenericParticleEffect::decode, PacketGenericParticleEffect::handle);
        registerS2C(PacketUpdateExperience.ID, PacketUpdateExperience::decode, PacketUpdateExperience::handle);
        registerS2C(PacketPatchouliForce.ID, PacketPatchouliForce::decode, PacketPatchouliForce::handle);
        registerS2C(PacketSyncPlayTime.ID, PacketSyncPlayTime::decode, PacketSyncPlayTime::handle);
        registerS2C(PacketCosmicRevive.ID, PacketCosmicRevive::decode, PacketCosmicRevive::handle);
        registerS2C(PacketUpdateCompass.ID, PacketUpdateCompass::decode, PacketUpdateCompass::handle);
        registerS2C(PacketPlayQuote.ID, PacketPlayQuote::decode, PacketPlayQuote::handle);
        registerS2C(PacketPermadeath.ID, PacketPermadeath::decode, PacketPermadeath::handle);

        registerC2S(PacketEnderRingKey.ID, PacketEnderRingKey::decode, PacketEnderRingKey::handle);
        registerC2S(PacketSpellstoneKey.ID, PacketSpellstoneKey::decode, PacketSpellstoneKey::handle);
        registerC2S(PacketConfirmTeleportation.ID, PacketConfirmTeleportation::decode, PacketConfirmTeleportation::handle);
        registerC2S(PacketXPScrollKey.ID, PacketXPScrollKey::decode, PacketXPScrollKey::handle);
        registerC2S(PacketAnvilField.ID, PacketAnvilField::decode, PacketAnvilField::handle);
        registerC2S(PacketInkwellField.ID, PacketInkwellField::decode, PacketInkwellField::handle);
        registerC2S(PacketToggleMagnetEffects.ID, PacketToggleMagnetEffects::decode, PacketToggleMagnetEffects::handle);
        registerC2S(PacketEnchantingGUI.ID, PacketEnchantingGUI::decode, PacketEnchantingGUI::handle);
        registerC2S(PacketUpdateElytraBoosting.ID, PacketUpdateElytraBoosting::decode, PacketUpdateElytraBoosting::handle);
    }

    /**
     * 注册服务端发往客户端（S2C）的数据包通道与客户端处理器。
     */
    public static <T extends EnigmaticPacket> void registerS2C(
            ResourceLocation id,
            Function<FriendlyByteBuf, T> decoder,
            Consumer<T> clientHandler
    ) {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            ClientRegistrar.registerS2CHandler(id, decoder, clientHandler);
        }
    }

    /**
     * 注册客户端发往服务端（C2S）的数据包通道与服务端处理器。
     */
    public static <T extends EnigmaticPacket> void registerC2S(
            ResourceLocation id,
            Function<FriendlyByteBuf, T> decoder,
            BiConsumer<T, ServerPlayer> serverHandler
    ) {
        ServerPlayNetworking.registerGlobalReceiver(id, (server, player, handler, buf, responseSender) -> {
            T msg = decoder.apply(buf);
            server.execute(() -> serverHandler.accept(msg, player));
        });
    }

    private static FriendlyByteBuf encodePacket(EnigmaticPacket packet) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        packet.encode(buf);
        return buf;
    }

    public static void sendToPlayer(ServerPlayer player, EnigmaticPacket packet) {
        if (player != null && packet != null && ServerPlayNetworking.canSend(player, packet.getPacketId())) {
            ServerPlayNetworking.send(player, packet.getPacketId(), encodePacket(packet));
        }
    }

    public static void sendToAll(MinecraftServer server, EnigmaticPacket packet) {
        if (server == null || packet == null) {
            return;
        }
        for (ServerPlayer player : PlayerLookup.all(server)) {
            sendToPlayer(player, packet);
        }
    }

    public static void sendToTracking(Entity entity, EnigmaticPacket packet) {
        if (entity == null || packet == null || entity.level().isClientSide()) {
            return;
        }
        for (ServerPlayer player : PlayerLookup.tracking(entity)) {
            sendToPlayer(player, packet);
        }
        if (entity instanceof ServerPlayer self) {
            sendToPlayer(self, packet);
        }
    }

    public static void sendToNear(ServerLevel level, Vec3 pos, double radius, EnigmaticPacket packet) {
        if (level == null || packet == null) {
            return;
        }
        for (ServerPlayer player : PlayerLookup.around(level, pos, radius)) {
            sendToPlayer(player, packet);
        }
    }

    public static void sendToNear(ServerLevel level, BlockPos pos, double radius, EnigmaticPacket packet) {
        sendToNear(level, Vec3.atCenterOf(pos), radius, packet);
    }

    public static void sendToNear(ServerLevel level, double x, double y, double z, double radius, EnigmaticPacket packet) {
        sendToNear(level, new Vec3(x, y, z), radius, packet);
    }

    public static void sendToServer(EnigmaticPacket packet) {
        if (packet != null && FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            ClientRegistrar.sendToServer(packet);
        }
    }

    /**
     * 延迟隔离客户端网络类加载，保证专用服务端不触碰 ClientPlayNetworking。
     */
    private static final class ClientRegistrar {
        private static <T extends EnigmaticPacket> void registerS2CHandler(
                ResourceLocation id,
                Function<FriendlyByteBuf, T> decoder,
                Consumer<T> handler
        ) {
            ClientPlayNetworking.registerGlobalReceiver(id, (client, networkHandler, buf, responseSender) -> {
                T msg = decoder.apply(buf);
                client.execute(() -> handler.accept(msg));
            });
        }

        private static void sendToServer(EnigmaticPacket packet) {
            if (ClientPlayNetworking.canSend(packet.getPacketId())) {
                ClientPlayNetworking.send(packet.getPacketId(), encodePacket(packet));
            }
        }
    }
}
