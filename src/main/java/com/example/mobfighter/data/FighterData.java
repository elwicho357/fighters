package com.example.mobfighter.data;

import com.example.mobfighter.state.FighterState;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Identifier;

public class FighterData {
    public static final Codec<FighterData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("selected_mob").forGetter(FighterData::getSelectedMob),
            Codec.DOUBLE.fieldOf("max_hp").forGetter(FighterData::getMaxHp),
            Codec.DOUBLE.fieldOf("hp").forGetter(FighterData::getHp),
            Codec.DOUBLE.fieldOf("soul_meter").forGetter(FighterData::getSoulMeter),
            Codec.INT.fieldOf("rounds_won").forGetter(FighterData::getRoundsWon)
    ).apply(instance, (mob, maxHp, hp, soul, rounds) -> {
        FighterData d = new FighterData();
        d.selectedMob = mob;
        d.maxHp = maxHp;
        d.hp = hp;
        d.soulMeter = soul;
        d.roundsWon = rounds;
        return d;
    }));

    private Identifier selectedMob = Identifier.of("minecraft", "zombie");
    private FighterState state = FighterState.IDLE;
    private double maxHp = 120.0;
    private double hp = 120.0;
    private double soulMeter = 0.0;
    private int comboCount = 0;
    private int roundsWon = 0;
    private boolean inMatch = false;
    private int stateTicks = 0;
    private int moveElapsedTicks = 0;
    private String activeMoveId = "";
    private boolean activeMoveHit = false;
    private int facingDir = 1;

    public Identifier getSelectedMob() { return selectedMob; }
    public void setSelectedMob(Identifier selectedMob) { this.selectedMob = selectedMob; }

    public FighterState getState() { return state; }
    public void setState(FighterState state) {
        this.state = state;
        this.stateTicks = 0;
    }

    public double getMaxHp() { return maxHp; }
    public void setMaxHp(double maxHp) { this.maxHp = maxHp; }

    public double getHp() { return hp; }
    public void setHp(double hp) { this.hp = Math.max(0.0, Math.min(maxHp, hp)); }

    public double getSoulMeter() { return soulMeter; }
    public void setSoulMeter(double soulMeter) { this.soulMeter = Math.max(0.0, Math.min(100.0, soulMeter)); }
    public void addSoul(double amount) { setSoulMeter(this.soulMeter + amount); }

    public int getComboCount() { return comboCount; }
    public void setComboCount(int comboCount) { this.comboCount = Math.max(0, comboCount); }

    public int getRoundsWon() { return roundsWon; }
    public void setRoundsWon(int roundsWon) { this.roundsWon = roundsWon; }

    public boolean isInMatch() { return inMatch; }
    public void setInMatch(boolean inMatch) { this.inMatch = inMatch; }

    public int getStateTicks() { return stateTicks; }
    public void setStateTicks(int stateTicks) { this.stateTicks = stateTicks; }
    public void incrementStateTicks() { this.stateTicks++; }

    public int getMoveElapsedTicks() { return moveElapsedTicks; }
    public void setMoveElapsedTicks(int moveElapsedTicks) { this.moveElapsedTicks = moveElapsedTicks; }
    public void incrementMoveElapsedTicks() { this.moveElapsedTicks++; }

    public String getActiveMoveId() { return activeMoveId; }
    public void setActiveMoveId(String activeMoveId) { this.activeMoveId = activeMoveId; }

    public boolean hasActiveMoveHit() { return activeMoveHit; }
    public void setActiveMoveHit(boolean activeMoveHit) { this.activeMoveHit = activeMoveHit; }

    public int getFacingDir() { return facingDir; }
    public void setFacingDir(int facingDir) { this.facingDir = facingDir >= 0 ? 1 : -1; }

    public void resetForRound() {
        FighterMoveset ms = FighterMoveRegistry.INSTANCE.getOrDefault(selectedMob);
        this.maxHp = ms.maxHp();
        this.hp = ms.maxHp();
        this.state = FighterState.IDLE;
        this.comboCount = 0;
        this.stateTicks = 0;
        this.moveElapsedTicks = 0;
        this.activeMoveId = "";
        this.activeMoveHit = false;
    }

    public void resetForMatch() {
        this.roundsWon = 0;
        this.soulMeter = 0.0;
        resetForRound();
    }
}
