package com.example.mobfighter.command;

import com.example.mobfighter.combat.MatchManager;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DuelCommands {
    private static final Map<UUID, UUID> PENDING = new HashMap<>(); // target -> challenger

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("mobfighter")
                .then(CommandManager.literal("duel")
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                                .executes(ctx -> {
                                    ServerPlayerEntity challenger = ctx.getSource().getPlayerOrThrow();
                                    ServerPlayerEntity target = EntityArgumentType.getPlayer(ctx, "player");
                                    PENDING.put(target.getUuid(), challenger.getUuid());
                                    target.sendMessage(Text.literal("[MobFighter] " + challenger.getName().getString() + " challenged you! Use /mobfighter accept or /mobfighter decline"), false);
                                    challenger.sendMessage(Text.literal("[MobFighter] Duel request sent to " + target.getName().getString()), false);
                                    return 1;
                                })))
                .then(CommandManager.literal("accept").executes(ctx -> {
                    ServerPlayerEntity target = ctx.getSource().getPlayerOrThrow();
                    UUID challengerId = PENDING.remove(target.getUuid());
                    if (challengerId == null) {
                        target.sendMessage(Text.literal("[MobFighter] No pending duel request."), false);
                        return 0;
                    }
                    ServerPlayerEntity challenger = ctx.getSource().getServer().getPlayerManager().getPlayer(challengerId);
                    if (challenger != null) {
                        MatchManager.startMatch(target.getServerWorld(), challenger, target, true);
                    }
                    return 1;
                }))
                .then(CommandManager.literal("decline").executes(ctx -> {
                    ServerPlayerEntity target = ctx.getSource().getPlayerOrThrow();
                    PENDING.remove(target.getUuid());
                    target.sendMessage(Text.literal("[MobFighter] Duel declined."), false);
                    return 1;
                }))
        );
    }
}
