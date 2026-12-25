package com.example.mobfighter.mixin.client;

import com.example.mobfighter.client.ClientMatchState;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public class BipedAttackPoseMixin<T extends LivingEntity> {
    @Shadow @Final public ModelPart rightArm;

    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void mobfighter$attackPose(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
        if (ClientMatchState.inMatch && ("STARTUP".equals(ClientMatchState.selfState) || "ACTIVE".equals(ClientMatchState.selfState))) {
            this.rightArm.pitch = -1.6f;
        }
    }
}
