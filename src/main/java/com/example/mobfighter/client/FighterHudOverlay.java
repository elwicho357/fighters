package com.example.mobfighter.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class FighterHudOverlay implements HudRenderCallback {
    private double selfGhost = 1, oppGhost = 1;

    @Override
    public void onHudRender(DrawContext ctx, RenderTickCounter counter) {
        if (!ClientMatchState.inMatch) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        var d = ClientMatchState.data;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        int barW = Math.max(90, w / 2 - 44);
        double self = d.selfHp() / Math.max(1, d.selfMaxHp()), opp = d.oppHp() / Math.max(1, d.oppMaxHp());
        // The white "ghost" bar drains slowly to show the damage just taken.
        double fade = counter.getLastFrameDuration() * 0.012;
        selfGhost = Math.max(self, selfGhost - fade);
        oppGhost = Math.max(opp, oppGhost - fade);

        bar(ctx, 8, 10, barW, self, selfGhost, false);
        bar(ctx, w - 8 - barW, 10, barW, opp, oppGhost, true);
        ctx.drawTextWithShadow(mc.textRenderer, FighterInfo.nameOf(d.selfMob()), 9, 27, 0xFFFFFF);
        String rival = FighterInfo.nameOf(d.oppMob());
        ctx.drawTextWithShadow(mc.textRenderer, rival, w - 9 - mc.textRenderer.getWidth(rival), 27, 0xFFFFFF);
        for (int i = 0; i < 2; i++) {
            pip(ctx, 9 + barW - 10 - i * 11, 28, i < d.selfRounds());
            pip(ctx, w - 9 - barW + 2 + i * 11, 28, i < d.oppRounds());
        }

        ctx.fill(w / 2 - 18, 6, w / 2 + 18, 30, 0xE0101018);
        ctx.drawBorder(w / 2 - 18, 6, 36, 24, 0xFFE0B040);
        big(ctx, String.valueOf(d.timerSeconds()), w / 2, 11, 1.8f, d.timerSeconds() <= 10 ? 0xFF5555 : 0xFFFFFF);

        soul(ctx, 8, h - 20, d.selfSoul(), false);
        soul(ctx, w - 128, h - 20, d.oppSoul(), true);
        if (d.selfCombo() > 1) big(ctx, d.selfCombo() + " HITS!", 52, 48, 1.6f, 0xFFB020);
        if (ClientMatchState.bannerTicks > 0) big(ctx, ClientMatchState.banner, w / 2, h / 3, 4.0f, 0xFFD840);
    }

    private void bar(DrawContext ctx, int x, int y, int w, double value, double ghost, boolean mirror) {
        ctx.fill(x - 2, y - 2, x + w + 2, y + 15, 0xFFE0B040);
        ctx.fill(x, y, x + w, y + 13, 0xFF26080A);
        segment(ctx, x, y, w, ghost, mirror, 0xFFF4F4F4, 0xFFB0B0B0);
        boolean low = value < 0.25;
        segment(ctx, x, y, w, value, mirror, low ? 0xFFFF6040 : 0xFF70F070, low ? 0xFFA01810 : 0xFF108830);
    }

    private void segment(DrawContext ctx, int x, int y, int w, double value, boolean mirror, int top, int bottom) {
        int len = (int) (w * Math.max(0, Math.min(1, value)));
        int start = mirror ? x + w - len : x;
        ctx.fillGradient(start, y, start + len, y + 13, top, bottom);
    }

    private void pip(DrawContext ctx, int x, int y, boolean won) {
        ctx.fill(x, y, x + 8, y + 8, 0xFF000000);
        ctx.fill(x + 1, y + 1, x + 7, y + 7, won ? 0xFFFFD030 : 0xFF404048);
    }

    private void soul(DrawContext ctx, int x, int y, double soul, boolean mirror) {
        boolean ready = soul >= 50;
        ctx.fill(x - 1, y - 1, x + 121, y + 9, ready ? 0xFF80E0FF : 0xFF505060);
        ctx.fill(x, y, x + 120, y + 8, 0xFF0A1020);
        int len = (int) (120 * soul / 100.0);
        int start = mirror ? x + 120 - len : x;
        ctx.fillGradient(start, y, start + len, y + 8, 0xFF60D0FF, 0xFF2050C0);
        ctx.fill(x + 60, y, x + 61, y + 8, 0xFFFFFFFF);
        MinecraftClient mc = MinecraftClient.getInstance();
        ctx.drawTextWithShadow(mc.textRenderer, ready ? "SPECIAL READY" : "SOUL", x, y - 11, ready ? 0x80E0FF : 0xA0A0B0);
    }

    private void big(DrawContext ctx, String text, int cx, int y, float scale, int color) {
        var tr = MinecraftClient.getInstance().textRenderer;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(cx, y, 0);
        ctx.getMatrices().scale(scale, scale, 1);
        ctx.drawCenteredTextWithShadow(tr, text, 0, 0, color);
        ctx.getMatrices().pop();
    }
}
