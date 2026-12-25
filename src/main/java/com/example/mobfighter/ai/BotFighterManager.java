package com.example.mobfighter.ai;

import com.example.mobfighter.combat.MatchManager;
import com.example.mobfighter.data.FighterAttachments;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BotFighterManager {
    private static final Map<UUID, FighterAiController> CONTROLLERS = new HashMap<>();

    public static void spawnBotMatch(ServerPlayerEntity player, Identifier mobId, FighterAiController.Difficulty difficulty) {
        ServerWorld world = player.getServerWorld();
        EntityType<?> type = Registries.ENTITY_TYPE.get(mobId);
        var entity = type.create(world);
        if (!(entity instanceof MobEntity mob)) return;

        mob.setPosition(player.getX() + 6.0, player.getY(), player.getZ());
        mob.setAiDisabled(true);
        mob.setPersistent();
        mob.setInvulnerable(true);
        mob.addCommandTag("mobfighter_bot");
        world.spawnEntity(mob);

        FighterAttachments.get(mob).setSelectedMob(mobId);
        FighterAiController.Archetype arch = switch (mobId.getPath()) {
            case "skeleton" -> FighterAiController.Archetype.ZONER;
            case "zombie" -> FighterAiController.Archetype.RUSHDOWN;
            default -> FighterAiController.Archetype.BALANCED;
        };
        CONTROLLERS.put(mob.getUuid(), new FighterAiController(difficulty, arch));
        MatchManager.startMatch(world, player, mob, true);
    }

    public static void tickBot(LivingEntity bot, LivingEntity opponent) {
        FighterAiController ai = CONTROLLERS.get(bot.getUuid());
        if (ai != null) ai.tick(bot, opponent);
    }
}
