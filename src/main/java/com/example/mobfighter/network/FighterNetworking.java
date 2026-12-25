package com.example.mobfighter.network;

import com.example.mobfighter.combat.CombatTicker;
import com.example.mobfighter.data.FighterAttachments;
import com.example.mobfighter.data.FighterData;
import com.example.mobfighter.state.FighterState;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.text.Text;

public class FighterNetworking {
    public static void registerCommon() {
        PayloadTypeRegistry.playC2S().register(FighterActionPayload.ID, FighterActionPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SelectMobPayload.ID, SelectMobPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(FighterSyncPayload.ID, FighterSyncPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(FighterActionPayload.ID, (payload, context) -> {
            context.player().getServer().execute(() -> {
                var player = context.player();
                FighterData data = FighterAttachments.get(player);
                if (!data.isInMatch()) return;

                switch (payload.action()) {
                    case "light", "heavy", "special" -> CombatTicker.triggerMove(player, payload.action());
                    case "block_start" -> {
                        if (data.getState().canAct()) data.setState(FighterState.BLOCKING);
                    }
                    case "block_end" -> {
                        if (data.getState() == FighterState.BLOCKING) data.setState(FighterState.IDLE);
                    }
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(SelectMobPayload.ID, (payload, context) -> {
            context.player().getServer().execute(() -> {
                FighterData data = FighterAttachments.get(context.player());
                data.setSelectedMob(payload.mobId());
                context.player().sendMessage(Text.literal("[MobFighter] Selected fighter: " + payload.mobId()), false);
            });
        });
    }
}
