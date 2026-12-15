package com.aizistral.enigmaticlegacy.packets.clients;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.objects.Vector3;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * S2C：通用粒子特效数据包（目前用于远古守卫者诅咒效果）。
 */
public class PacketGenericParticleEffect implements EnigmaticNetwork.EnigmaticPacket {
    public static final ResourceLocation ID = EnigmaticLegacy.id("generic_particle_effect");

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

    public static void encode(PacketGenericParticleEffect msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.pos.x);
        buf.writeDouble(msg.pos.y);
        buf.writeDouble(msg.pos.z);
        buf.writeInt(msg.num);
        buf.writeBoolean(msg.check);
        buf.writeUtf(msg.effect.toString(), 512);
    }

    public static PacketGenericParticleEffect decode(FriendlyByteBuf buf) {
        return new PacketGenericParticleEffect(buf.readDouble(), buf.readDouble(), buf.readDouble(),
                buf.readInt(), buf.readBoolean(), evaluateEffect(buf));
    }

    private static Effect evaluateEffect(FriendlyByteBuf buf) {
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
    public ResourceLocation getPacketId() {
        return ID;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        encode(this, buf);
    }
}
