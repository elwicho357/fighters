package com.example.mobfighter.command;

import com.example.mobfighter.ai.BotFighterManager;
import com.example.mobfighter.ai.FighterAiController;
import com.example.mobfighter.combat.MatchManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.command.argument.IdentifierArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class MobFighterCommands {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("mobfighter")
                .then(CommandManager.literal("bot")
                        .then(CommandManager.argument("mob", IdentifierArgumentType.identifier())
                                .executes(ctx -> {
                                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                                    Identifier mobId = IdentifierArgumentType.getIdentifier(ctx, "mob");
                                    BotFighterManager.spawnBotMatch(p, mobId, FighterAiController.Difficulty.MEDIUM);
                                    return 1;
                                })
                                .then(CommandManager.argument("difficulty", StringArgumentType.word())
                                        .executes(ctx -> {
                                            ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                                            Identifier mobId = IdentifierArgumentType.getIdentifier(ctx, "mob");
                                            String diffStr = StringArgumentType.getString(ctx, "difficulty").toUpperCase();
                                            FighterAiController.Difficulty diff = switch (diffStr) {
                                                case "EASY" -> FighterAiController.Difficulty.EASY;
                                                case "HARD" -> FighterAiController.Difficulty.HARD;
                                                default -> FighterAiController.Difficulty.MEDIUM;
                                            };
                                            BotFighterManager.spawnBotMatch(p, mobId, diff);
                                            return 1;
                                        }))))
                .then(CommandManager.literal("rematch").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    MatchManager.rematch(ctx.getSource().getServer(), p.getUuid());
                    return 1;
                }))
                .then(CommandManager.literal("stop").executes(ctx -> {
                    ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
                    MatchManager.stopMatchFor(p.getUuid(), ctx.getSource().getServer());
                    ctx.getSource().sendFeedback(() -> Text.literal("[MobFighter] Match stopped."), false);
                    return 1;
                }))
        );
    }
}
