package com.example.mobfighter.client;

import com.example.mobfighter.network.SelectMobPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

public class MobSelectScreen extends Screen {
    private static final List<Identifier> MOBS = List.of(
            Identifier.of("minecraft", "zombie"),
            Identifier.of("minecraft", "skeleton"),
            Identifier.of("minecraft", "creeper"),
            Identifier.of("minecraft", "enderman"),
            Identifier.of("minecraft", "iron_golem")
    );

    public MobSelectScreen() {
        super(Text.translatable("screen.mobfighter.select"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 60;
        for (Identifier mob : MOBS) {
            this.addDrawableChild(ButtonWidget.builder(Text.literal(mob.getPath().toUpperCase()), btn -> {
                ClientPlayNetworking.send(new SelectMobPayload(mob));
                this.close();
            }).dimensions(cx - 80, y, 160, 20).build());
            y += 26;
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 84, 0xFFFFFF);
    }
}
