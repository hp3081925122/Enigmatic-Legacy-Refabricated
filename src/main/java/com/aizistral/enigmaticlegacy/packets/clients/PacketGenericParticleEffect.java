package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.objects.Vector3;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * S2C：通用粒子特效数据包（目前用于远古守卫者诅咒效果）。
 */
public class PacketGenericParticleEffect implements CustomPacketPayload {
    public static final Type<PacketGenericParticleEffect> TYPE = new Type<>(EnigmaticLegacy.id("generic_particle_effect"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketGenericParticleEffect> STREAM_CODEC =
            CustomPacketPayload.codec(PacketGenericParticleEffect::encode, PacketGenericParticleEffect::decode);

    public enum Effect {
        NONE, GUARDIAN_CURSE
    }

    private final Vector3 pos;
    private final int num;
    private final boolean check;
    private final Effect effect;

    public PacketGenericParticleEffect(double x, double y, double z, int number, boolean checkSettings, Effect effect) {
        this.pos = new Vector3(x, y, z);
        this.num = number;
        this.check = checkSettings;
        this.effect = effect;
    }

    public static void encode(PacketGenericParticleEffect msg, RegistryFriendlyByteBuf buf) {
        buf.writeDouble(msg.pos.x);
        buf.writeDouble(msg.pos.y);
        buf.writeDouble(msg.pos.z);
        buf.writeInt(msg.num);
        buf.writeBoolean(msg.check);
        buf.writeUtf(msg.effect.toString(), 512);
    }

    public static PacketGenericParticleEffect decode(RegistryFriendlyByteBuf buf) {
        return new PacketGenericParticleEffect(buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readInt(), buf.readBoolean(), evaluateEffect(buf));
    }

    private static Effect evaluateEffect(RegistryFriendlyByteBuf buf) {
        try {
            return Effect.valueOf(buf.readUtf(512));
        } catch (Exception ex) {
            ex.printStackTrace();
            return Effect.NONE;
        }
    }

    public static void handle(PacketGenericParticleEffect msg) {
        EnigmaticLegacy.PROXY.spawnGenericParticleClient(msg.pos.x, msg.pos.y, msg.pos.z, msg.num, msg.check, msg.effect.ordinal());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
