package com.example.mobfighter.client;

import com.example.mobfighter.network.FighterSyncPayload;
import net.minecraft.util.Identifier;

public class ClientMatchState {
    public static boolean inMatch = false;
    public static int timerSeconds = 60;
    public static int roundNumber = 1;
    public static double selfHp = 100.0, selfMaxHp = 100.0, selfSoul = 0.0;
    public static int selfRounds = 0;
    public static String selfState = "IDLE";
    public static Identifier selfMob = Identifier.of("minecraft", "zombie");
    public static double oppHp = 100.0, oppMaxHp = 100.0;
    public static int oppRounds = 0;
    public static String oppName = "Opponent";
    public static Identifier oppMob = Identifier.of("minecraft", "skeleton");

    public static int selfFacing = 1;

    public static void update(FighterSyncPayload p) {
        inMatch = p.inMatch();
        timerSeconds = p.timerSeconds();
        roundNumber = p.roundNumber();
        selfHp = p.selfHp();
        selfMaxHp = p.selfMaxHp();
        selfSoul = p.selfSoul();
        selfRounds = p.selfRounds();
        selfState = p.selfState();
        selfMob = p.selfMob();
        oppHp = p.oppHp();
        oppMaxHp = p.oppMaxHp();
        oppRounds = p.oppRounds();
        oppName = p.oppName();
        oppMob = p.oppMob();
        selfFacing = p.selfFacing();
    }
}
