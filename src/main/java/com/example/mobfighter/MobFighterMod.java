package com.example.mobfighter;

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
        LOGGER.info("MobFighter initialized.");
    }
}
