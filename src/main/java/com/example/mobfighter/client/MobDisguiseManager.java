package com.example.mobfighter.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

public class MobDisguiseManager {
    private static final Map<String, LivingEntity> CACHE = new HashMap<>();
    private static ClientWorld cachedWorld;

    /** slot keeps separate copies for self, opponent and menu previews. */
    public static LivingEntity get(String slot, Identifier mobId) {
        ClientWorld world = MinecraftClient.getInstance().world;
        if (world == null) return null;
        if (world != cachedWorld) {
            CACHE.clear();
            cachedWorld = world;
        }
        return CACHE.computeIfAbsent(slot + mobId, key -> {
            EntityType<?> type = Registries.ENTITY_TYPE.get(mobId);
            Entity e = type.create(world);
            return e instanceof LivingEntity le ? le : null;
        });
    }
}
