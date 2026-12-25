package com.example.mobfighter.state;

public enum FighterState {
    IDLE,
    MOVING,
    STARTUP,
    ACTIVE,
    RECOVERY,
    HITSTUN,
    BLOCKING,
    KNOCKDOWN;

    public boolean canAct() {
        return this == IDLE || this == MOVING || this == BLOCKING;
    }

    public boolean isAttacking() {
        return this == STARTUP || this == ACTIVE || this == RECOVERY;
    }
}
