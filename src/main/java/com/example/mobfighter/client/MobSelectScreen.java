package com.example.mobfighter.client;

import com.example.mobfighter.data.FighterMoveRegistry;
import com.example.mobfighter.data.FighterMoveset;
import com.example.mobfighter.network.SelectMobPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class MobSelectScreen extends Screen {
    private static final String[] LEVELS = {"easy", "medium", "hard"};
    private static int chosen = 0, rival = 1, level = 1;

    public MobSelectScreen() {
        super(Text.translatable("screen.mobfighter.select"));
    }

    @Override
    protected void init() {
        int y = 30;
        for (int i = 0; i < FighterInfo.ROSTER.size(); i++) {
            int index = i;
            addDrawableChild(ButtonWidget.builder(Text.literal(FighterInfo.ROSTER.get(i).name()), b -> chosen = index)
                    .dimensions(8, y, 80, 20).build());
            y += 23;
        }
        int bw = Math.min(100, (width - 32) / 3);
        int x = width / 2 - (bw * 3 + 8) / 2;
        addDrawableChild(ButtonWidget.builder(rivalText(), b -> {
            rival = (rival + 1) % FighterInfo.ROSTER.size();
            b.setMessage(rivalText());
        }).dimensions(x, height - 28, bw, 20).build());
        addDrawableChild(ButtonWidget.builder(levelText(), b -> {
            level = (level + 1) % LEVELS.length;
            b.setMessage(levelText());
        }).dimensions(x + bw + 4, height - 28, bw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("FIGHT!"), b -> {
            select();
            client.player.networkHandler.sendChatCommand(
                    "mobfighter bot " + FighterInfo.ROSTER.get(rival).id() + " " + LEVELS[level]);
            close();
        }).dimensions(x + (bw + 4) * 2, height - 28, bw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Select only"), b -> {
            select();
            close();
        }).dimensions(8, height - 52, 80, 20).build());
    }

    private Text rivalText() {
        return Text.literal("vs " + FighterInfo.ROSTER.get(rival).name());
    }

    private Text levelText() {
        return Text.literal("CPU: " + LEVELS[level]);
    }

    private void select() {
        ClientPlayNetworking.send(new SelectMobPayload(FighterInfo.ROSTER.get(chosen).id()));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xF0181430, 0xF0401018);
        ctx.fill(94, 24, width - 134, height - 34, 0x80000000);
        ctx.drawBorder(94, 24, width - 228, height - 58, 0xFFE0B040);
        ctx.fill(width - 130, 24, width - 6, height - 34, 0xB0000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        FighterInfo info = FighterInfo.ROSTER.get(chosen);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 9, 0xFFD840);
        int cx = (94 + width - 134) / 2;
        ctx.drawCenteredTextWithShadow(textRenderer, info.name().toUpperCase(), cx, 30, 0xFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, info.style(), cx, 41, 0x80E0FF);

        LivingEntity mob = MobDisguiseManager.get("menu", info.id());
        if (mob != null) {
            float size = (height - 110) / Math.max(2.2f, Math.max(mob.getHeight(), mob.getWidth() * 1.6f));
            mob.bodyYaw = mob.prevBodyYaw = 180;
            mob.headYaw = mob.prevHeadYaw = 180;
            mob.setYaw(180);
            float spin = (Util.getMeasuringTimeMs() % 6000) / 6000.0f * (float) (Math.PI * 2);
            Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).rotateY(spin);
            InventoryScreen.drawEntity(ctx, cx, (height + 20) / 2.0f, size,
                    new Vector3f(0, mob.getHeight() / 2, 0), rotation, null, mob);
        }

        FighterMoveset m = FighterMoveRegistry.INSTANCE.getOrDefault(info.id());
        int x = width - 124;
        int y = 32;
        y = stat(ctx, x, y, "Health", m.maxHp() / 160.0);
        y = stat(ctx, x, y, "Power", (m.light().damage() + m.heavy().damage() + m.special().damage()) / 70.0);
        y = stat(ctx, x, y, "Speed", info.speed() / 10.0);
        y = stat(ctx, x, y, "Reach", (m.heavy().hitbox().forwardOffset() + m.heavy().hitbox().width() / 2) / 4.0);
        String[] moves = {"[J] " + info.light() + " " + (int) m.light().damage(),
                "[K] " + info.heavy() + " " + (int) m.heavy().damage(),
                "[L] " + info.special() + " " + (int) m.special().damage()};
        for (String move : moves) {
            ctx.drawTextWithShadow(textRenderer, move, x, y + 4, 0xFFE0A0);
            y += 11;
        }
    }

    private int stat(DrawContext ctx, int x, int y, String label, double value) {
        ctx.drawTextWithShadow(textRenderer, label, x, y, 0xC0C0D0);
        ctx.fill(x, y + 10, x + 112, y + 15, 0xFF303040);
        ctx.fillGradient(x, y + 10, x + (int) (112 * Math.min(1, value)), y + 15, 0xFFFFD040, 0xFFE06020);
        return y + 20;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
