package com.example.mobfighter.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

public class MobDisguiseManager {
    private static final Map<Identifier, LivingEntity> CACHE = new HashMap<>();

    public static LivingEntity getDisguise(Identifier mobId) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return null;
        return CACHE.computeIfAbsent(mobId, id -> {
            EntityType<?> type = Registries.ENTITY_TYPE.get(id);
            Entity e = type.create(client.world);
            return e instanceof LivingEntity le ? le : null;
        });
    }
}
