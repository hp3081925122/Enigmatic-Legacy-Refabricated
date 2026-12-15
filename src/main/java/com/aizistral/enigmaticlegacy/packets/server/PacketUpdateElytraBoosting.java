package com.aizistral.enigmaticlegacy.packets.server;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.objects.TransientPlayerData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * C2S：同步玩家诡异鞘翅加速飞行状态。
 */
public class PacketUpdateElytraBoosting implements CustomPacketPayload {
    public static final Type<PacketUpdateElytraBoosting> TYPE = new Type<>(EnigmaticLegacy.id("update_elytra_boosting"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketUpdateElytraBoosting> STREAM_CODEC =
            CustomPacketPayload.codec(PacketUpdateElytraBoosting::encode, PacketUpdateElytraBoosting::decode);

    private final boolean boosting;

    public PacketUpdateElytraBoosting(boolean boosting) {
        this.boosting = boosting;
    }

    public static void encode(PacketUpdateElytraBoosting msg, RegistryFriendlyByteBuf buf) {
        buf.writeBoolean(msg.boosting);
    }

    public static PacketUpdateElytraBoosting decode(RegistryFriendlyByteBuf buf) {
        return new PacketUpdateElytraBoosting(buf.readBoolean());
    }

    public static void handle(PacketUpdateElytraBoosting msg, ServerPlayer player) {
        if (msg.boosting) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENDER_EYE_LAUNCH, SoundSource.AMBIENT, 3.0F, 1.0F);
        }

        TransientPlayerData data = TransientPlayerData.get(player);
        boolean wasBoosting = data.isElytraBoosting();
        data.setElytraBoosting(msg.boosting);

        if (wasBoosting != msg.boosting) {
            data.syncToAllClients();
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
