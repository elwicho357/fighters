package com.example.mobfighter.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Whole body poses, so that every mob shape animates, not only humanoids. */
public class FighterAnimator {
    public static void tick(MinecraftClient client) {
        if (ClientMatchState.bannerTicks > 0) ClientMatchState.bannerTicks--;
        if (!ClientMatchState.inMatch || client.player == null || client.world == null) return;
        ClientMatchState.selfTicks++;
        ClientMatchState.oppTicks++;
        animate(MobDisguiseManager.get("self", ClientMatchState.data.selfMob()), client.player,
                ClientMatchState.data.selfState(), ClientMatchState.selfTicks);
        Entity opp = client.world.getEntityById(ClientMatchState.data.oppId());
        if (opp instanceof LivingEntity living) {
            LivingEntity model = opp.isPlayer()
                    ? MobDisguiseManager.get("opp", ClientMatchState.data.oppMob()) : living;
            animate(model, living, ClientMatchState.data.oppState(), ClientMatchState.oppTicks);
        }
    }

    private static void animate(LivingEntity model, LivingEntity source, String state, int ticks) {
        if (model == null) return;
        if (model != source) {
            model.age++;
            float speed = (float) Math.min(1.0, Math.abs(source.getX() - source.prevX) * 4.0);
            model.limbAnimator.updateLimb(speed, 0.4f);
        }
        float swing = state.equals("ACTIVE") ? Math.min(1.0f, ticks / 4.0f)
                : state.equals("RECOVERY") ? Math.max(0.0f, 1.0f - ticks / 10.0f) : 0.0f;
        model.lastHandSwingProgress = model.handSwingProgress;
        model.handSwingProgress = swing;
    }

    /** Applies the pose if this entity is one of the two fighters on screen. */
    public static void pose(LivingEntity entity, MatrixStack matrices, float tickDelta) {
        if (!ClientMatchState.inMatch) return;
        var d = ClientMatchState.data;
        if (entity == MobDisguiseManager.get("self", d.selfMob())) {
            apply(matrices, d.selfState(), d.selfMove(), ClientMatchState.selfTicks + tickDelta, d.selfFacing());
        } else if (entity.getId() == d.oppId() || entity == MobDisguiseManager.get("opp", d.oppMob())) {
            apply(matrices, d.oppState(), d.oppMove(), ClientMatchState.oppTicks + tickDelta, -d.selfFacing());
        }
    }

    private static void apply(MatrixStack m, String state, String move, float t, int dir) {
        float power = move.equals("special") ? 1.8f : move.equals("heavy") ? 1.35f : 1.0f;
        float lean = 0, shift = 0, lift = 0, sx = 1, sy = 1, spin = 0;
        switch (state) {
            case "STARTUP" -> {
                float k = Math.min(1.0f, t / 5.0f);
                lean = -18 * k * power;
                shift = -0.25f * k * power;
                sy = 1 - 0.10f * k;
                sx = 1 + 0.08f * k;
            }
            case "ACTIVE" -> {
                float k = Math.min(1.0f, t / 3.0f);
                lean = 28 * k * power;
                shift = 0.6f * k * power;
                sy = 1 + 0.06f * k;
                if (move.equals("special")) {
                    spin = t * 60;
                    lift = 0.3f * k;
                }
            }
            case "RECOVERY" -> {
                float k = Math.max(0.0f, 1.0f - t / 10.0f);
                lean = 20 * k;
                shift = 0.4f * k;
            }
            case "HITSTUN" -> {
                lean = -22 * Math.max(0.2f, 1.0f - t / 14.0f);
                shift = MathHelper.sin(t * 2.5f) * 0.12f;
            }
            case "BLOCKING" -> {
                lean = -8;
                sy = 0.82f;
                sx = 1.08f;
            }
            case "KNOCKDOWN" -> {
                lean = -90 * Math.min(1.0f, t / 8.0f);
                lift = 0.2f;
            }
            default -> sy = 1 + MathHelper.sin(t * 0.2f) * 0.02f;
        }
        // Fighters move along X, so "forward" is dir and leaning turns around Z.
        m.translate(shift * dir, lift, 0);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-lean * dir));
        if (spin != 0) m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(spin));
        m.scale(sx, sy, sx);
    }
}
