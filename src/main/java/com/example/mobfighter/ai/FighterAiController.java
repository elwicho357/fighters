package com.example.mobfighter.ai;

import com.example.mobfighter.combat.CombatTicker;
import com.example.mobfighter.data.FighterAttachments;
import com.example.mobfighter.data.FighterData;
import com.example.mobfighter.state.FighterState;
import net.minecraft.entity.LivingEntity;

import java.util.Random;

public class FighterAiController {
    public enum Difficulty { EASY, MEDIUM, HARD }
    public enum Archetype { RUSHDOWN, ZONER, BALANCED }

    private final Random random = new Random();
    private final Difficulty difficulty;
    private final Archetype archetype;
    private int cooldownTicks = 0;

    public FighterAiController(Difficulty difficulty, Archetype archetype) {
        this.difficulty = difficulty;
        this.archetype = archetype;
    }

    public void tick(LivingEntity bot, LivingEntity opponent) {
        FighterData bd = FighterAttachments.get(bot);
        FighterData od = FighterAttachments.get(opponent);
        if (bd.getState() == FighterState.KNOCKDOWN) return;

        if (cooldownTicks > 0) {
            cooldownTicks--;
            return;
        }

        var match = com.example.mobfighter.combat.MatchManager.findMatch(bot.getUuid());
        if (match.isPresent() && (match.get().introTicks > 0 || match.get().roundOverDelay > 0)) return;
        if (bd.getState().canAct() && random.nextFloat() < 0.04f) {
            double away = -Math.signum(opponent.getX() - bot.getX());
            bot.setVelocity(away * 0.45, 0.3, 0.0);
            cooldownTicks = 8;
            return;
        }

        double dist = Math.abs(opponent.getX() - bot.getX());
        double idealRange = switch (archetype) {
            case RUSHDOWN -> 1.8;
            case ZONER -> 3.6;
            case BALANCED -> 2.4;
        };

        float blockChance = switch (difficulty) {
            case EASY -> 0.12f;
            case MEDIUM -> 0.35f;
            case HARD -> 0.65f;
        };
        int reactionDelay = switch (difficulty) {
            case EASY -> 18;
            case MEDIUM -> 10;
            case HARD -> 4;
        };

        if (od.getState().isAttacking() && dist < 3.5 && random.nextFloat() < blockChance) {
            bd.setState(FighterState.BLOCKING);
            cooldownTicks = reactionDelay;
            return;
        } else if (bd.getState() == FighterState.BLOCKING) {
            bd.setState(FighterState.IDLE);
        }

        if (dist > idealRange + 0.4) {
            double dir = Math.signum(opponent.getX() - bot.getX());
            bot.setVelocity(dir * 0.22, bot.getVelocity().y, 0.0);
            bot.velocityModified = true;
        } else if (dist < idealRange - 0.8 && archetype == Archetype.ZONER) {
            double dir = -Math.signum(opponent.getX() - bot.getX());
            bot.setVelocity(dir * 0.18, bot.getVelocity().y, 0.0);
            bot.velocityModified = true;
        } else if (bd.getState().canAct()) {
            if (bd.getSoulMeter() >= 50.0 && random.nextFloat() < 0.35f) {
                CombatTicker.triggerMove(bot, "special");
            } else if (od.getState() == FighterState.HITSTUN && difficulty == Difficulty.HARD) {
                CombatTicker.triggerMove(bot, "heavy");
            } else {
                CombatTicker.triggerMove(bot, random.nextBoolean() ? "light" : "heavy");
            }
            cooldownTicks = reactionDelay + 4;
        }
    }
}
