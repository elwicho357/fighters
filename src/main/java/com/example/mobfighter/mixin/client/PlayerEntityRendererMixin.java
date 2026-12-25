package com.example.mobfighter.mixin.client;

import com.example.mobfighter.client.ClientMatchState;
import com.example.mobfighter.client.MobDisguiseManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {
    @Inject(method = "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"), cancellable = true)
    private void mobfighter$renderDisguise(AbstractClientPlayerEntity player, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (!ClientMatchState.inMatch) return;
        if (player == MinecraftClient.getInstance().player) {
            LivingEntity disguise = MobDisguiseManager.getDisguise(ClientMatchState.selfMob);
            if (disguise != null) {
                disguise.setPosition(player.getPos());
                float face = ClientMatchState.selfFacing > 0 ? -90.0f : 90.0f;
                disguise.setYaw(face);
                disguise.bodyYaw = disguise.prevBodyYaw = face;
                disguise.headYaw = disguise.prevHeadYaw = face;
                MinecraftClient.getInstance().getEntityRenderDispatcher().render(disguise, 0, 0, 0, face, tickDelta, matrices, vertexConsumers, light);
                ci.cancel();
            }
        }
    }
}
