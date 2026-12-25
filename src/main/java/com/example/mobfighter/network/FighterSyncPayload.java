package com.example.mobfighter.network;

import com.example.mobfighter.MobFighterMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record FighterSyncPayload(
        boolean inMatch,
        int timerSeconds,
        int roundNumber,
        double selfHp,
        double selfMaxHp,
        double selfSoul,
        int selfRounds,
        String selfState,
        Identifier selfMob,
        double oppHp,
        double oppMaxHp,
        int oppRounds,
        String oppName,
        Identifier oppMob,
        int selfFacing
) implements CustomPayload {
    public static final Id<FighterSyncPayload> ID = new Id<>(Identifier.of(MobFighterMod.MOD_ID, "sync"));
    public static final PacketCodec<RegistryByteBuf, FighterSyncPayload> CODEC =
            PacketCodec.of(FighterSyncPayload::write, FighterSyncPayload::read);

    private void write(RegistryByteBuf buf) {
        buf.writeBoolean(inMatch);
        buf.writeVarInt(timerSeconds);
        buf.writeVarInt(roundNumber);
        buf.writeDouble(selfHp);
        buf.writeDouble(selfMaxHp);
        buf.writeDouble(selfSoul);
        buf.writeVarInt(selfRounds);
        buf.writeString(selfState);
        buf.writeIdentifier(selfMob);
        buf.writeDouble(oppHp);
        buf.writeDouble(oppMaxHp);
        buf.writeVarInt(oppRounds);
        buf.writeString(oppName);
        buf.writeIdentifier(oppMob);
        buf.writeVarInt(selfFacing);
    }

    private static FighterSyncPayload read(RegistryByteBuf buf) {
        return new FighterSyncPayload(buf.readBoolean(), buf.readVarInt(), buf.readVarInt(),
                buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readVarInt(),
                buf.readString(), buf.readIdentifier(), buf.readDouble(), buf.readDouble(),
                buf.readVarInt(), buf.readString(), buf.readIdentifier(), buf.readVarInt());
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
