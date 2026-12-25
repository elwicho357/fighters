package com.example.mobfighter.client;

import com.example.mobfighter.network.FighterSyncPayload;

public class ClientMatchState {
    public static boolean inMatch = false;
    public static FighterSyncPayload data;
    /** Ticks each fighter has spent in its current state, for animation timing. */
    public static int selfTicks, oppTicks, bannerTicks;
    public static String banner = "";

    public static void update(FighterSyncPayload p) {
        FighterSyncPayload old = inMatch ? data : null;
        data = p;
        inMatch = p.inMatch();
        if (!inMatch) return;
        if (old == null || !old.selfState().equals(p.selfState())) selfTicks = 0;
        if (old == null || !old.oppState().equals(p.oppState())) oppTicks = 0;
        if (old == null || p.intro() > old.intro()) show("ROUND " + p.roundNumber(), 30);
        else if (old.intro() > 0 && p.intro() == 0) show("FIGHT!", 20);
        else if (old.roundOver() == 0 && p.roundOver() > 0) {
            String text = p.selfHp() <= 0 || p.oppHp() <= 0 ? "K.O.!" : "TIME UP";
            if (p.finished()) text = p.selfRounds() > p.oppRounds() ? "YOU WIN!" : "YOU LOSE";
            show(text, 55);
        }
    }

    private static void show(String text, int ticks) {
        banner = text;
        bannerTicks = ticks;
    }
}
