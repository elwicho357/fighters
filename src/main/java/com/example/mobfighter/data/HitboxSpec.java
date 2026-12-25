package com.example.mobfighter.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record HitboxSpec(
        double forwardOffset,
        double width,
        double height,
        double depth
) {
    public static final Codec<HitboxSpec> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.DOUBLE.fieldOf("forward_offset").forGetter(HitboxSpec::forwardOffset),
            Codec.DOUBLE.fieldOf("width").forGetter(HitboxSpec::width),
            Codec.DOUBLE.fieldOf("height").forGetter(HitboxSpec::height),
            Codec.DOUBLE.fieldOf("depth").forGetter(HitboxSpec::depth)
    ).apply(instance, HitboxSpec::new));
}
