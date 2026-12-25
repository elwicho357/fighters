package com.example.mobfighter.mixin.client;

import com.example.mobfighter.client.FighterAnimator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingAnimationMixin {
    private static final String RENDER = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";

    @Inject(method = RENDER, at = @At("HEAD"))
    private void mobfighter$push(LivingEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                                 VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.push();
        FighterAnimator.pose(entity, matrices, tickDelta);
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void mobfighter$pop(LivingEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                                VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
