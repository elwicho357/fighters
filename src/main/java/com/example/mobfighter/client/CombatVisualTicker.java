package com.example.mobfighter.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;

public class CombatVisualTicker {
    private static String lastState = "IDLE";

    public static void tick(MinecraftClient client) {
        if (!ClientMatchState.inMatch || client.player == null || client.world == null) return;
        if (!ClientMatchState.selfState.equals(lastState)) {
            if ("HITSTUN".equals(ClientMatchState.selfState)) {
                client.world.addParticle(ParticleTypes.CRIT, client.player.getX(), client.player.getY() + 1.0, client.player.getZ(), 0, 0.1, 0);
            }
            lastState = ClientMatchState.selfState;
        }
    }
}
