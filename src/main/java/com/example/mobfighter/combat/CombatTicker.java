package com.example.mobfighter.combat;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;

import com.example.mobfighter.ai.BotFighterManager;
import com.example.mobfighter.data.FighterAttachments;
import com.example.mobfighter.data.FighterData;
import com.example.mobfighter.data.FighterMove;
import com.example.mobfighter.data.FighterMoveRegistry;
import com.example.mobfighter.network.FighterSyncNetworking;
import com.example.mobfighter.state.FighterState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;

public class CombatTicker {
    public static void tickServer(MinecraftServer server) {
        for (MatchManager.ActiveMatch match : new ArrayList<>(MatchManager.getMatches())) {
            LivingEntity f1 = match.resolveEntity(server, match.f1Id);
            LivingEntity f2 = match.resolveEntity(server, match.f2Id);
            if (f1 == null || f2 == null) {
                MatchManager.stopMatchFor(match.f1Id, server);
                continue;
            }

            BotFighterManager.tickBot(f2, f1);
            tickFighter(f1, f2);
            tickFighter(f2, f1);
            if (f2 instanceof MobEntity bot) moveBot(bot);
            MatchManager.tickMatch(server, match);

            if (f1 instanceof ServerPlayerEntity p1) FighterSyncNetworking.sendSync(p1, f1, f2, match);
            if (f2 instanceof ServerPlayerEntity p2) FighterSyncNetworking.sendSync(p2, f2, f1, match);
        }
    }

    private static void moveBot(MobEntity bot) {
        Vec3d v = bot.getVelocity();
        double vy = v.y - 0.08;
        bot.move(MovementType.SELF, new Vec3d(v.x, vy, 0.0));
        bot.setVelocity(v.x * 0.6, bot.isOnGround() ? 0.0 : vy * 0.98, 0.0);
        float yaw = FighterAttachments.get(bot).getFacingDir() > 0 ? -90.0f : 90.0f;
        bot.setYaw(yaw);
        bot.setBodyYaw(yaw);
        bot.setHeadYaw(yaw);
    }

    private static void tickFighter(LivingEntity self, LivingEntity opponent) {
        FighterData data = FighterAttachments.get(self);
        data.incrementStateTicks();

        if (data.getState().isAttacking()) {
            FighterMove move = FighterMoveRegistry.INSTANCE.getOrDefault(data.getSelectedMob()).getMove(data.getActiveMoveId());
            data.incrementMoveElapsedTicks();
            int t = data.getMoveElapsedTicks();

            if (t <= move.startupTicks()) {
                data.setState(FighterState.STARTUP);
            } else if (t <= move.startupTicks() + move.activeTicks()) {
                data.setState(FighterState.ACTIVE);
                if (t == move.startupTicks() + 1) {
                    CombatEffects.swing(self, data, move);
                    // Short lunge so that hits feel connected to the body.
                    double lunge = move.id().equals("light") ? 0.18 : 0.32;
                    self.setVelocity(data.getFacingDir() * lunge, self.getVelocity().y, 0.0);
                    self.velocityModified = true;
                }
                AttackHitbox.tryHit(self, opponent, move);
            } else if (t <= move.totalTicks()) {
                data.setState(FighterState.RECOVERY);
            } else {
                data.setState(FighterState.IDLE);
                data.setActiveMoveId("");
                data.setActiveMoveHit(false);
                data.setMoveElapsedTicks(0);
            }
        } else if (data.getState() == FighterState.HITSTUN && data.getStateTicks() >= 14) {
            data.setState(FighterState.IDLE);
            data.setComboCount(0);
        }
    }

    public static void triggerMove(LivingEntity attacker, String moveId) {
        FighterData data = FighterAttachments.get(attacker);
        if (!data.getState().canAct()) return;
        var match = MatchManager.findMatch(attacker.getUuid());
        if (match.isPresent() && (match.get().introTicks > 0 || match.get().roundOverDelay > 0)) return;
        if ("special".equals(moveId)) {
            if (data.getSoulMeter() < 50.0) return;
            data.setSoulMeter(data.getSoulMeter() - 50.0);
        }
        data.setActiveMoveId(moveId);
        data.setActiveMoveHit(false);
        data.setMoveElapsedTicks(0);
        data.setState(FighterState.STARTUP);
    }
}
