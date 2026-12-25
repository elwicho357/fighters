package com.example.mobfighter.network;

import com.example.mobfighter.MobFighterMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record FighterActionPayload(String action) implements CustomPayload {
    public static final Id<FighterActionPayload> ID = new Id<>(Identifier.of(MobFighterMod.MOD_ID, "action"));
    public static final PacketCodec<RegistryByteBuf, FighterActionPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, FighterActionPayload::action,
            FighterActionPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
