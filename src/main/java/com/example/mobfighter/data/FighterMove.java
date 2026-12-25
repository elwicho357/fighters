package com.example.mobfighter.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record FighterMove(
        String id,
        int startupTicks,
        int activeTicks,
        int recoveryTicks,
        double damage,
        int hitstunTicks,
        double knockbackX,
        double knockbackY,
        double soulGain,
        HitboxSpec hitbox
) {
    public static final Codec<FighterMove> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("id").forGetter(FighterMove::id),
            Codec.INT.fieldOf("startup_ticks").forGetter(FighterMove::startupTicks),
            Codec.INT.fieldOf("active_ticks").forGetter(FighterMove::activeTicks),
            Codec.INT.fieldOf("recovery_ticks").forGetter(FighterMove::recoveryTicks),
            Codec.DOUBLE.fieldOf("damage").forGetter(FighterMove::damage),
            Codec.INT.fieldOf("hitstun_ticks").forGetter(FighterMove::hitstunTicks),
            Codec.DOUBLE.fieldOf("knockback_x").forGetter(FighterMove::knockbackX),
            Codec.DOUBLE.fieldOf("knockback_y").forGetter(FighterMove::knockbackY),
            Codec.DOUBLE.fieldOf("soul_gain").forGetter(FighterMove::soulGain),
            HitboxSpec.CODEC.fieldOf("hitbox").forGetter(FighterMove::hitbox)
    ).apply(instance, FighterMove::new));

    public int totalTicks() {
        return startupTicks + activeTicks + recoveryTicks;
    }
}
