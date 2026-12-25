package com.example.mobfighter.combat;

import com.example.mobfighter.data.FighterData;
import com.example.mobfighter.data.FighterMove;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public class CombatEffects {
    /** First active frame: show where the attack reaches. */
    public static void swing(LivingEntity attacker, FighterData data, FighterMove move) {
        if (!(attacker.getWorld() instanceof ServerWorld world)) return;
        var box = AttackHitbox.computeBox(attacker, data, move.hitbox()).getCenter();
        if (!move.id().equals("special")) {
            particles(world, ParticleTypes.SWEEP_ATTACK, box.x, box.y, 1, 0.1, attacker.getZ());
            sound(world, attacker, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, move.id().equals("heavy") ? 0.7f : 1.2f);
            return;
        }
        SimpleParticleType type = switch (data.getSelectedMob().getPath()) {
            case "creeper" -> ParticleTypes.EXPLOSION;
            case "enderman" -> ParticleTypes.PORTAL;
            case "skeleton" -> ParticleTypes.CRIT;
            case "iron_golem" -> ParticleTypes.CLOUD;
            default -> ParticleTypes.SOUL;
        };
        double half = move.hitbox().width() / 2;
        for (double dx = -half; dx <= half; dx += 0.6) {
            particles(world, type, box.x + dx, box.y, 4, 0.25, attacker.getZ());
        }
        sound(world, attacker, SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, 0.8f);
    }

    public static void impact(LivingEntity defender, boolean blocked, boolean heavy) {
        if (!(defender.getWorld() instanceof ServerWorld world)) return;
        double y = defender.getY() + defender.getHeight() * 0.6;
        particles(world, blocked ? ParticleTypes.CLOUD : ParticleTypes.CRIT, defender.getX(), y, heavy ? 24 : 10, 0.3, defender.getZ());
        if (!blocked) particles(world, ParticleTypes.DAMAGE_INDICATOR, defender.getX(), y, heavy ? 8 : 3, 0.2, defender.getZ());
        sound(world, defender, blocked ? SoundEvents.BLOCK_ANVIL_LAND : SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, blocked ? 1.6f : heavy ? 0.7f : 1.1f);
    }

    private static void particles(ServerWorld world, SimpleParticleType type, double x, double y, int count, double spread, double z) {
        world.spawnParticles(type, x, y, z + 0.6, count, spread, spread, 0.1, 0.05);
    }

    private static void sound(ServerWorld world, LivingEntity at, SoundEvent sound, float pitch) {
        world.playSound(null, at.getBlockPos(), sound, SoundCategory.PLAYERS, 0.6f, pitch);
    }
}
