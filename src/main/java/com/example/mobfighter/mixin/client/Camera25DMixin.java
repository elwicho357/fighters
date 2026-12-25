package com.example.mobfighter.mixin.client;

import com.example.mobfighter.client.ClientMatchState;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class Camera25DMixin {
    @Shadow protected abstract void setPos(double x, double y, double z);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void mobfighter$sideCamera(BlockView area, Entity focused, boolean thirdPerson, boolean inverse, float tickDelta, CallbackInfo ci) {
        if (!ClientMatchState.inMatch || focused == null) return;
        var d = ClientMatchState.data;
        double x = focused.getLerpedPos(tickDelta).x;
        Entity opp = focused.getWorld() instanceof net.minecraft.client.world.ClientWorld w ? w.getEntityById(d.oppId()) : null;
        double other = opp != null ? opp.getLerpedPos(tickDelta).x : x;
        double distance = Math.max(7.5, Math.min(14.0, 6.0 + Math.abs(other - x) * 0.45));
        setPos((x + other) * 0.5, d.baseY() + 2.6, d.laneZ() + distance);
        setRotation(180.0f, 7.0f);
    }
}
