package com.example.mobfighter.client;

import net.minecraft.client.option.Perspective;

import net.minecraft.client.MinecraftClient;

public class SideScrollMovementController {
    private static Perspective previous;

    public static void tick(MinecraftClient client) {
        if (client.player == null) return;
        if (!ClientMatchState.inMatch) {
            if (previous != null) {
                client.options.setPerspective(previous);
                previous = null;
            }
            return;
        }
        if (previous == null) previous = client.options.getPerspective();
        client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        client.player.setYaw(180.0f);
        client.player.setPitch(0.0f);
        client.player.setVelocity(client.player.getVelocity().x, client.player.getVelocity().y, 0.0);
    }
}
