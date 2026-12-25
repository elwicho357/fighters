package com.example.mobfighter.combat;

import com.example.mobfighter.data.FighterAttachments;
import net.minecraft.entity.LivingEntity;

public class StageBoundaryManager {
    public static final double HALF_WIDTH = 12.0; // 24-block total X arena
    public static final double RING_OUT_DROP = 6.0;

    public static void enforce(LivingEntity entity, double centerX, double baseY, double laneZ, boolean ringOutKo) {
        double x = entity.getX();
        double clampedX = Math.max(centerX - HALF_WIDTH, Math.min(centerX + HALF_WIDTH, x));
        double y = entity.getY();

        if (x != clampedX || Math.abs(entity.getZ() - laneZ) > 0.05) {
            entity.requestTeleport(clampedX, y, laneZ);
            if (!(entity instanceof net.minecraft.server.network.ServerPlayerEntity)) entity.setVelocity(entity.getVelocity().x, entity.getVelocity().y, 0.0);
        }

        if (ringOutKo && y < baseY - RING_OUT_DROP) {
            FighterAttachments.get(entity).setHp(0.0);
        }
    }
}
