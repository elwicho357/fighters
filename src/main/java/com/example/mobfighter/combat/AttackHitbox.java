package com.example.mobfighter.combat;

import com.example.mobfighter.data.FighterAttachments;
import com.example.mobfighter.data.FighterData;
import com.example.mobfighter.data.FighterMove;
import com.example.mobfighter.data.HitboxSpec;
import com.example.mobfighter.state.FighterState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class AttackHitbox {
    public static Box computeBox(LivingEntity attacker, FighterData attackerData, HitboxSpec spec) {
        int dir = attackerData.getFacingDir();
        double cx = attacker.getX() + (spec.forwardOffset() * dir);
        double cy = attacker.getY() + (spec.height() * 0.5);
        double cz = attacker.getZ();
        double hw = spec.width() * 0.5;
        double hh = spec.height() * 0.5;
        double hd = spec.depth() * 0.5;
        return new Box(cx - hw, cy - hh, cz - hd, cx + hw, cy + hh, cz + hd);
    }

    public static boolean tryHit(LivingEntity attacker, LivingEntity defender, FighterMove move) {
        FighterData attData = FighterAttachments.get(attacker);
        FighterData defData = FighterAttachments.get(defender);
        if (attData.hasActiveMoveHit() || defData.getState() == FighterState.KNOCKDOWN) {
            return false;
        }
        Box hitBox = computeBox(attacker, attData, move.hitbox());
        if (!hitBox.intersects(defender.getBoundingBox())) {
            return false;
        }
        attData.setActiveMoveHit(true);

        boolean blocking = defData.getState() == FighterState.BLOCKING;
        double damage = blocking ? move.damage() * 0.25 : move.damage();
        int stun = blocking ? Math.max(4, move.hitstunTicks() / 3) : move.hitstunTicks();
        double kbScale = blocking ? 0.35 : 1.0;

        defData.setHp(defData.getHp() - damage);
        defData.setState(blocking ? FighterState.BLOCKING : FighterState.HITSTUN);
        defData.setStateTicks(14 - stun);
        defData.setComboCount(blocking ? 0 : defData.getComboCount() + 1);
        defData.setActiveMoveId("");

        if (!blocking) {
            attData.addSoul(move.soulGain());
            defData.addSoul(move.soulGain() * 0.5);
        }

        CombatEffects.impact(defender, blocking, !move.id().equals("light"));
        int dir = attData.getFacingDir();
        Vec3d vel = new Vec3d(move.knockbackX() * dir * kbScale, move.knockbackY() * kbScale, 0.0);
        defender.setVelocity(vel);
        defender.velocityModified = true;
        return true;
    }
}
