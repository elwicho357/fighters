package com.example.mobfighter.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Identifier;

public record FighterMoveset(
        Identifier entityId,
        double maxHp,
        FighterMove light,
        FighterMove heavy,
        FighterMove special
) {
    public static final Codec<FighterMoveset> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("entity_id").forGetter(FighterMoveset::entityId),
            Codec.DOUBLE.fieldOf("max_hp").forGetter(FighterMoveset::maxHp),
            FighterMove.CODEC.fieldOf("light").forGetter(FighterMoveset::light),
            FighterMove.CODEC.fieldOf("heavy").forGetter(FighterMoveset::heavy),
            FighterMove.CODEC.fieldOf("special").forGetter(FighterMoveset::special)
    ).apply(instance, FighterMoveset::new));

    public FighterMove getMove(String id) {
        return switch (id) {
            case "heavy" -> heavy;
            case "special" -> special;
            default -> light;
        };
    }
}
