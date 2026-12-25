package com.example.mobfighter.mixin.client;

import com.example.mobfighter.client.ClientMatchState;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class HideHudMixin {
    @Inject(method = {"renderHotbar", "renderStatusBars", "renderCrosshair", "renderExperienceBar", "renderExperienceLevel"},
            at = @At("HEAD"), cancellable = true, require = 0)
    private void mobfighter$hide(CallbackInfo ci) {
        if (ClientMatchState.inMatch) ci.cancel();
    }
}
