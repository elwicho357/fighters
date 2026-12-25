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
    private void mobfighter$sideCamera(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        if (ClientMatchState.inMatch && focusedEntity != null) {
            setPos(focusedEntity.getX(), focusedEntity.getY() + 2.2, focusedEntity.getZ() + 9.0);
            setRotation(180.0f, 8.0f);
        }
    }
}
