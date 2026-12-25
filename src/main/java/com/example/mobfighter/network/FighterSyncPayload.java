package com.example.mobfighter.network;

import com.example.mobfighter.MobFighterMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record FighterSyncPayload(
        boolean inMatch,
        int timerSeconds,
        int roundNumber,
        int intro,
        int roundOver,
        boolean finished,
        double selfHp,
        double selfMaxHp,
        double selfSoul,
        int selfRounds,
        String selfState,
        String selfMove,
        Identifier selfMob,
        int selfCombo,
        double oppHp,
        double oppMaxHp,
        double oppSoul,
        int oppRounds,
        String oppState,
        String oppMove,
        Identifier oppMob,
        String oppName,
        int oppId,
        double centerX,
        double baseY,
        double laneZ
) implements CustomPayload {
    public static final Id<FighterSyncPayload> ID = new Id<>(Identifier.of(MobFighterMod.MOD_ID, "sync"));
    public static final PacketCodec<RegistryByteBuf, FighterSyncPayload> CODEC =
            PacketCodec.of(FighterSyncPayload::write, FighterSyncPayload::read);

    private void write(RegistryByteBuf buf) {
        buf.writeBoolean(inMatch);
        buf.writeVarInt(timerSeconds);
        buf.writeVarInt(roundNumber);
        buf.writeVarInt(intro);
        buf.writeVarInt(roundOver);
        buf.writeBoolean(finished);
        buf.writeDouble(selfHp);
        buf.writeDouble(selfMaxHp);
        buf.writeDouble(selfSoul);
        buf.writeVarInt(selfRounds);
        buf.writeString(selfState);
        buf.writeString(selfMove);
        buf.writeIdentifier(selfMob);
        buf.writeVarInt(selfCombo);
        buf.writeDouble(oppHp);
        buf.writeDouble(oppMaxHp);
        buf.writeDouble(oppSoul);
        buf.writeVarInt(oppRounds);
        buf.writeString(oppState);
        buf.writeString(oppMove);
        buf.writeIdentifier(oppMob);
        buf.writeString(oppName);
        buf.writeVarInt(oppId);
        buf.writeDouble(centerX);
        buf.writeDouble(baseY);
        buf.writeDouble(laneZ);
    }

    private static FighterSyncPayload read(RegistryByteBuf buf) {
        return new FighterSyncPayload(
                buf.readBoolean(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readVarInt(),
                buf.readString(),
                buf.readString(),
                buf.readIdentifier(),
                buf.readVarInt(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readVarInt(),
                buf.readString(),
                buf.readString(),
                buf.readIdentifier(),
                buf.readString(),
                buf.readVarInt(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble());
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
