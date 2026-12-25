package com.example.mobfighter.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;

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
        var d = ClientMatchState.data;
        String state = d.selfState();
        boolean rooted = d.intro() > 0 || d.roundOver() > 0 || state.equals("BLOCKING")
                || state.equals("STARTUP") || state.equals("RECOVERY") || state.equals("KNOCKDOWN");
        var v = client.player.getVelocity();
        client.player.setVelocity(rooted ? 0.0 : v.x, v.y, 0.0);
    }
}
