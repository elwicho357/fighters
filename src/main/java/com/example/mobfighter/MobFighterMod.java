package com.example.mobfighter;

import com.example.mobfighter.combat.MatchManager;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;

import com.example.mobfighter.combat.CombatTicker;
import com.example.mobfighter.command.DuelCommands;
import com.example.mobfighter.command.MobFighterCommands;
import com.example.mobfighter.data.FighterAttachments;
import com.example.mobfighter.data.FighterMoveRegistry;
import com.example.mobfighter.network.FighterNetworking;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resource.ResourceType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MobFighterMod implements ModInitializer {
    public static final String MOD_ID = "mobfighter";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static ActionResult fighting(PlayerEntity player) {
        boolean inFight = player.getWorld().isClient
                ? MatchManager.findMatch(player.getUuid()).isPresent()
                : FighterAttachments.get(player).isInMatch();
        return inFight ? ActionResult.FAIL : ActionResult.PASS;
    }

    @Override
    public void onInitialize() {
        FighterAttachments.register();
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(FighterMoveRegistry.INSTANCE);
        FighterNetworking.registerCommon();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            MobFighterCommands.register(dispatcher);
            DuelCommands.register(dispatcher);
        });
        ServerTickEvents.END_SERVER_TICK.register(CombatTicker::tickServer);
        ServerLifecycleEvents.SERVER_STOPPING.register(MatchManager::stopAll);
        // Vanilla hits and block breaking are off while fighting.
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> fighting(player));
        AttackBlockCallback.EVENT.register((player, world, hand, pos, side) -> fighting(player));
        LOGGER.info("MobFighter initialized.");
    }
}
