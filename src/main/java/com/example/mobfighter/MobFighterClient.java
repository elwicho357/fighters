package com.example.mobfighter;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

import com.example.mobfighter.client.CombatVisualTicker;
import com.example.mobfighter.client.FighterHudOverlay;
import com.example.mobfighter.client.FighterKeybinds;
import com.example.mobfighter.client.MobSelectClientOpener;
import com.example.mobfighter.client.SideScrollMovementController;
import com.example.mobfighter.network.FighterSyncNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class MobFighterClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                com.example.mobfighter.client.ClientMatchState.inMatch = false);
        FighterKeybinds.register();
        FighterSyncNetworking.registerClient();
        MobSelectClientOpener.register();
        HudRenderCallback.EVENT.register(new FighterHudOverlay());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            SideScrollMovementController.tick(client);
            FighterKeybinds.tick(client);
            CombatVisualTicker.tick(client);
        });
    }
}
