package com.example.mobfighter.network;

import com.example.mobfighter.client.ClientMatchState;
import com.example.mobfighter.combat.MatchManager;
import com.example.mobfighter.data.FighterAttachments;
import com.example.mobfighter.data.FighterData;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;

public class FighterSyncNetworking {
    public static void sendSync(ServerPlayerEntity target, LivingEntity self, LivingEntity opp, MatchManager.ActiveMatch match) {
        FighterData sd = FighterAttachments.get(self);
        FighterData od = FighterAttachments.get(opp);
        ServerPlayNetworking.send(target, new FighterSyncPayload(
                sd.isInMatch(),
                Math.max(0, match.timerTicks / 20),
                match.roundNumber,
                match.introTicks,
                match.roundOverDelay,
                match.finished,
                sd.getHp(),
                sd.getMaxHp(),
                sd.getSoulMeter(),
                sd.getRoundsWon(),
                sd.getState().name(),
                sd.getActiveMoveId(),
                sd.getSelectedMob(),
                od.getComboCount(),
                od.getHp(),
                od.getMaxHp(),
                od.getSoulMeter(),
                od.getRoundsWon(),
                od.getState().name(),
                od.getActiveMoveId(),
                od.getSelectedMob(),
                opp.getName().getString(),
                opp.getId(),
                match.centerX,
                match.baseY,
                match.laneZ));
    }

    public static void registerClient() {
        ClientPlayNetworking.registerGlobalReceiver(FighterSyncPayload.ID, (payload, context) -> {
            context.client().execute(() -> ClientMatchState.update(payload));
        });
    }
}
