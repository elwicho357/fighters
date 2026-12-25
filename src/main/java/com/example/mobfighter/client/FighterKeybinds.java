package com.example.mobfighter.client;

import com.example.mobfighter.network.FighterActionPayload;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class FighterKeybinds {
    public static KeyBinding LIGHT;
    public static KeyBinding HEAVY;
    public static KeyBinding SPECIAL;
    public static KeyBinding BLOCK;
    public static KeyBinding SELECT;
    private static boolean blockingLast = false;

    public static void register() {
        LIGHT = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mobfighter.light", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "category.mobfighter.keys"));
        HEAVY = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mobfighter.heavy", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.mobfighter.keys"));
        SPECIAL = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mobfighter.special", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_L, "category.mobfighter.keys"));
        BLOCK = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mobfighter.block", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_I, "category.mobfighter.keys"));
        SELECT = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.mobfighter.select", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, "category.mobfighter.keys"));
    }

    public static void tick(MinecraftClient client) {
        if (client.player == null) return;
        while (SELECT.wasPressed()) {
            client.setScreen(new MobSelectScreen());
        }
        if (!ClientMatchState.inMatch) return;
        while (LIGHT.wasPressed()) ClientPlayNetworking.send(new FighterActionPayload("light"));
        while (HEAVY.wasPressed()) ClientPlayNetworking.send(new FighterActionPayload("heavy"));
        while (SPECIAL.wasPressed()) ClientPlayNetworking.send(new FighterActionPayload("special"));

        boolean blockingNow = BLOCK.isPressed();
        if (blockingNow != blockingLast) {
            ClientPlayNetworking.send(new FighterActionPayload(blockingNow ? "block_start" : "block_end"));
            blockingLast = blockingNow;
        }
    }
}
