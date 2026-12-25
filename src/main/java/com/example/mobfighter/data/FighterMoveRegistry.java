package com.example.mobfighter.data;

import com.example.mobfighter.MobFighterMod;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SynchronousResourceReloader;
import net.minecraft.util.Identifier;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class FighterMoveRegistry implements IdentifiableResourceReloadListener, SynchronousResourceReloader {
    public static final FighterMoveRegistry INSTANCE = new FighterMoveRegistry();
    private static final Identifier ID = Identifier.of(MobFighterMod.MOD_ID, "movesets");
    private final Map<Identifier, FighterMoveset> movesets = new HashMap<>();

    private FighterMoveRegistry() {
        registerDefaults();
    }

    @Override
    public Identifier getFabricId() {
        return ID;
    }

    @Override
    public void reload(ResourceManager manager) {
        movesets.clear();
        registerDefaults();
        Map<Identifier, Resource> resources = manager.findResources("movesets", path -> path.getPath().endsWith(".json"));
        for (Map.Entry<Identifier, Resource> entry : resources.entrySet()) {
            try (InputStreamReader reader = new InputStreamReader(entry.getValue().getInputStream(), StandardCharsets.UTF_8)) {
                JsonElement json = JsonParser.parseReader(reader);
                FighterMoveset.CODEC.parse(JsonOps.INSTANCE, json)
                        .resultOrPartial(err -> MobFighterMod.LOGGER.error("Failed to parse moveset {}: {}", entry.getKey(), err))
                        .ifPresent(ms -> movesets.put(ms.entityId(), ms));
            } catch (Exception e) {
                MobFighterMod.LOGGER.error("Error loading moveset {}", entry.getKey(), e);
            }
        }
    }

    private void registerDefaults() {
        movesets.put(Identifier.of("minecraft", "zombie"), new FighterMoveset(
                Identifier.of("minecraft", "zombie"), 120.0,
                new FighterMove("light", 5, 4, 7, 8.0, 12, 0.35, 0.12, 10.0, new HitboxSpec(1.2, 1.5, 1.8, 1.2)),
                new FighterMove("heavy", 11, 5, 13, 16.0, 18, 0.65, 0.26, 16.0, new HitboxSpec(1.5, 1.8, 2.0, 1.4)),
                new FighterMove("special", 12, 7, 15, 22.0, 24, 0.90, 0.36, 0.0, new HitboxSpec(1.8, 2.4, 2.2, 1.6))
        ));
        movesets.put(Identifier.of("minecraft", "skeleton"), new FighterMoveset(
                Identifier.of("minecraft", "skeleton"), 100.0,
                new FighterMove("light", 4, 4, 6, 6.5, 10, 0.28, 0.10, 12.0, new HitboxSpec(1.6, 1.8, 1.6, 1.1)),
                new FighterMove("heavy", 9, 5, 12, 13.0, 16, 0.55, 0.22, 18.0, new HitboxSpec(2.8, 2.6, 1.6, 1.2)),
                new FighterMove("special", 10, 6, 14, 20.0, 22, 0.85, 0.28, 0.0, new HitboxSpec(4.5, 5.2, 1.8, 1.4))
        ));
        movesets.put(Identifier.of("minecraft", "creeper"), new FighterMoveset(
                Identifier.of("minecraft", "creeper"), 110.0,
                new FighterMove("light", 5, 4, 8, 7.0, 12, 0.32, 0.14, 10.0, new HitboxSpec(1.1, 1.4, 1.6, 1.2)),
                new FighterMove("heavy", 10, 6, 14, 15.0, 20, 0.65, 0.30, 18.0, new HitboxSpec(1.4, 1.9, 2.0, 1.5)),
                new FighterMove("special", 16, 8, 18, 26.0, 28, 1.15, 0.48, 0.0, new HitboxSpec(0.0, 3.8, 2.6, 2.4))
        ));
        movesets.put(Identifier.of("minecraft", "enderman"), new FighterMoveset(
                Identifier.of("minecraft", "enderman"), 105.0,
                new FighterMove("light", 5, 4, 8, 7.5, 12, 0.30, 0.12, 10.0, new HitboxSpec(1.7, 2.0, 2.6, 1.2)),
                new FighterMove("heavy", 12, 5, 14, 15.0, 18, 0.70, 0.30, 16.0, new HitboxSpec(2.2, 2.4, 2.6, 1.4)),
                new FighterMove("special", 14, 7, 16, 23.0, 24, 0.90, 0.40, 0.0, new HitboxSpec(2.8, 4.2, 2.8, 1.6))
        ));
        movesets.put(Identifier.of("minecraft", "spider"), new FighterMoveset(
                Identifier.of("minecraft", "spider"), 95.0,
                new FighterMove("light", 3, 3, 5, 5.5, 9, 0.22, 0.08, 9.0, new HitboxSpec(1.2, 1.6, 1.0, 1.4)),
                new FighterMove("heavy", 8, 5, 10, 12.0, 16, 0.55, 0.30, 15.0, new HitboxSpec(1.6, 2.2, 1.2, 1.4)),
                new FighterMove("special", 9, 8, 14, 19.0, 22, 0.90, 0.30, 0.0, new HitboxSpec(1.8, 3.0, 1.4, 1.6))
        ));
        movesets.put(Identifier.of("minecraft", "iron_golem"), new FighterMoveset(
                Identifier.of("minecraft", "iron_golem"), 150.0,
                new FighterMove("light", 8, 4, 10, 9.0, 13, 0.45, 0.16, 11.0, new HitboxSpec(1.6, 2.0, 2.4, 1.4)),
                new FighterMove("heavy", 15, 6, 18, 20.0, 22, 0.80, 0.55, 18.0, new HitboxSpec(1.9, 2.4, 2.8, 1.6)),
                new FighterMove("special", 18, 8, 22, 28.0, 28, 1.20, 0.55, 0.0, new HitboxSpec(0.0, 6.0, 1.6, 2.4))
        ));
    }

    public FighterMoveset getOrDefault(Identifier entityId) {
        return movesets.getOrDefault(entityId, new FighterMoveset(
                entityId, 110.0,
                new FighterMove("light", 5, 4, 7, 7.0, 12, 0.30, 0.12, 10.0, new HitboxSpec(1.2, 1.5, 1.8, 1.2)),
                new FighterMove("heavy", 10, 5, 12, 14.0, 18, 0.60, 0.24, 16.0, new HitboxSpec(1.5, 1.8, 2.0, 1.4)),
                new FighterMove("special", 12, 6, 15, 21.0, 24, 0.90, 0.34, 0.0, new HitboxSpec(1.8, 2.4, 2.2, 1.6))
        ));
    }
}
