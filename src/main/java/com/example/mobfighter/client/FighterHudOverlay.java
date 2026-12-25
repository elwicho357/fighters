package com.example.mobfighter.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class FighterHudOverlay implements HudRenderCallback {
    @Override
    public void onHudRender(DrawContext ctx, RenderTickCounter tickCounter) {
        if (!ClientMatchState.inMatch) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        int w = ctx.getScaledWindowWidth();
        int barW = 140;
        int barH = 12;
        int y = 14;

        // Player HP bar (left)
        double pPct = ClientMatchState.selfMaxHp > 0 ? ClientMatchState.selfHp / ClientMatchState.selfMaxHp : 0;
        ctx.fill(16, y, 16 + barW, y + barH, 0xAA000000);
        ctx.fill(16, y, 16 + (int) (barW * pPct), y + barH, 0xFF33CC33);
        ctx.drawTextWithShadow(mc.textRenderer, "R" + ClientMatchState.selfRounds + " " + ClientMatchState.selfMob.getPath(), 16, y + 15, 0xFFFFFF);

        // Soul meter
        double sPct = ClientMatchState.selfSoul / 100.0;
        ctx.fill(16, y + 28, 16 + 100, y + 34, 0xAA000000);
        ctx.fill(16, y + 28, 16 + (int) (100 * sPct), y + 34, 0xFF33AAFF);

        // Opponent HP bar (right)
        int ox = w - 16 - barW;
        double oPct = ClientMatchState.oppMaxHp > 0 ? ClientMatchState.oppHp / ClientMatchState.oppMaxHp : 0;
        ctx.fill(ox, y, ox + barW, y + barH, 0xAA000000);
        ctx.fill(ox + barW - (int) (barW * oPct), y, ox + barW, y + barH, 0xFFCC3333);
        ctx.drawTextWithShadow(mc.textRenderer, ClientMatchState.oppName + " R" + ClientMatchState.oppRounds, ox, y + 15, 0xFFFFFF);

        // Timer
        String timer = String.valueOf(ClientMatchState.timerSeconds);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, timer, w / 2, y + 2, 0xFFFF55);
    }
}
