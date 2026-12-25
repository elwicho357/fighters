package com.example.mobfighter.network;

import com.example.mobfighter.MobFighterMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SelectMobPayload(Identifier mobId) implements CustomPayload {
    public static final Id<SelectMobPayload> ID = new Id<>(Identifier.of(MobFighterMod.MOD_ID, "select_mob"));
    public static final PacketCodec<RegistryByteBuf, SelectMobPayload> CODEC = PacketCodec.tuple(
            Identifier.PACKET_CODEC, SelectMobPayload::mobId,
            SelectMobPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
