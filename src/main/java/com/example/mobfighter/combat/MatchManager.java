package com.example.mobfighter.combat;

import com.example.mobfighter.network.FighterSyncNetworking;

import com.example.mobfighter.data.FighterAttachments;
import com.example.mobfighter.data.FighterData;
import com.example.mobfighter.state.FighterState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

import java.util.*;

public class MatchManager {
    public static final int ROUND_TIME_TICKS = 60 * 20;
    public static final int ROUNDS_TO_WIN = 2;

    private static final List<ActiveMatch> MATCHES = new ArrayList<>();

    public static List<ActiveMatch> getMatches() {
        return MATCHES;
    }

    public static Optional<ActiveMatch> findMatch(UUID entityId) {
        return MATCHES.stream().filter(m -> m.f1Id.equals(entityId) || m.f2Id.equals(entityId)).findFirst();
    }

    public static void startMatch(ServerWorld world, LivingEntity f1, LivingEntity f2, boolean ringOutKo) {
        stopMatchFor(f1.getUuid(), world.getServer());
        stopMatchFor(f2.getUuid(), world.getServer());

        double cx = (f1.getX() + f2.getX()) * 0.5;
        double cy = Math.max(f1.getY(), f2.getY());
        double cz = f1.getZ();

        FighterData d1 = FighterAttachments.get(f1);
        FighterData d2 = FighterAttachments.get(f2);
        d1.setInMatch(true);
        d2.setInMatch(true);
        d1.resetForMatch();
        d2.resetForMatch();

        var stage = ArenaBuilder.findSpace(world, f1.getBlockPos());
        var home1 = f1.getPos();
        var home2 = f2.getPos();
        if (stage != null) {
            cx = stage.getX() + 0.5;
            cy = stage.getY();
            cz = stage.getZ() + 0.5;
        }
        ActiveMatch match = new ActiveMatch(world.getRegistryKey().getValue().toString(), f1.getUuid(), f2.getUuid(), cx, cy, cz, ringOutKo);
        match.world = world;
        match.home1 = home1;
        match.home2 = home2;
        if (stage != null) match.blocks = ArenaBuilder.build(world, stage, d2.getSelectedMob().getPath());
        MATCHES.add(match);
        resetPositions(match, f1, f2);
        broadcast(world.getServer(), match, "Round 1 — FIGHT!");
    }

    public static void rematch(MinecraftServer server, UUID entityId) {
        findMatch(entityId).ifPresent(match -> {
            LivingEntity f1 = match.resolveEntity(server, match.f1Id);
            LivingEntity f2 = match.resolveEntity(server, match.f2Id);
            if (f1 != null && f2 != null) {
                FighterAttachments.get(f1).resetForMatch();
                FighterAttachments.get(f2).resetForMatch();
                match.roundNumber = 1;
                match.timerTicks = ROUND_TIME_TICKS;
                match.roundOverDelay = 0;
                match.introTicks = 40;
                match.finished = false;
                resetPositions(match, f1, f2);
                broadcast(server, match, "Rematch! Round 1 — FIGHT!");
            }
        });
    }

    public static void stopAll(MinecraftServer server) {
        new ArrayList<>(MATCHES).forEach(m -> stopMatchFor(m.f1Id, server));
        MATCHES.clear();
    }

    public static void stopMatchFor(UUID entityId, MinecraftServer server) {
        Iterator<ActiveMatch> it = MATCHES.iterator();
        while (it.hasNext()) {
            ActiveMatch m = it.next();
            if (m.f1Id.equals(entityId) || m.f2Id.equals(entityId)) {
                LivingEntity f1 = m.resolveEntity(server, m.f1Id);
                LivingEntity f2 = m.resolveEntity(server, m.f2Id);
                if (f1 != null) {
                    FighterAttachments.get(f1).setInMatch(false);
                    FighterAttachments.get(f1).setState(FighterState.IDLE);
                }
                if (f2 != null) {
                    FighterAttachments.get(f2).setInMatch(false);
                    FighterAttachments.get(f2).setState(FighterState.IDLE);
                    if (f2 instanceof MobEntity mob && mob.getCommandTags().contains("mobfighter_bot")) {
                        mob.discard();
                    }
                }
                if (f1 instanceof ServerPlayerEntity p1 && f2 != null) FighterSyncNetworking.sendSync(p1, f1, f2, m);
                if (f2 instanceof ServerPlayerEntity p2 && f1 != null) FighterSyncNetworking.sendSync(p2, f2, f1, m);
                if (!m.blocks.isEmpty()) {
                    if (f1 != null) f1.requestTeleport(m.home1.x, m.home1.y, m.home1.z);
                    if (f2 instanceof ServerPlayerEntity) f2.requestTeleport(m.home2.x, m.home2.y, m.home2.z);
                    ArenaBuilder.remove(m.world, m.blocks);
                }
                it.remove();
            }
        }
    }

    public static void tickMatch(MinecraftServer server, ActiveMatch match) {
        LivingEntity f1 = match.resolveEntity(server, match.f1Id);
        LivingEntity f2 = match.resolveEntity(server, match.f2Id);
        if (f1 == null || f2 == null || f1.isRemoved() || f2.isRemoved()) {
            stopMatchFor(match.f1Id, server);
            return;
        }

        StageBoundaryManager.enforce(f1, match.centerX, match.baseY, match.laneZ, match.ringOutKo);
        StageBoundaryManager.enforce(f2, match.centerX, match.baseY, match.laneZ, match.ringOutKo);

        FighterData d1 = FighterAttachments.get(f1);
        FighterData d2 = FighterAttachments.get(f2);
        d1.setFacingDir(f2.getX() >= f1.getX() ? 1 : -1);
        d2.setFacingDir(f1.getX() >= f2.getX() ? 1 : -1);

        if (match.roundOverDelay > 0) {
            match.roundOverDelay--;
            if (match.roundOverDelay == 0) {
                if (match.finished) {
                    stopMatchFor(match.f1Id, server);
                } else {
                    match.roundNumber++;
                    match.introTicks = 40;
                    match.timerTicks = ROUND_TIME_TICKS;
                    d1.resetForRound();
                    d2.resetForRound();
                    resetPositions(match, f1, f2);
                    broadcast(server, match, "Round " + match.roundNumber + " — FIGHT!");
                }
            }
            return;
        }

        if (match.introTicks > 0) {
            match.introTicks--;
            return;
        }

        if (match.timerTicks > 0) match.timerTicks--;

        boolean f1Dead = d1.getHp() <= 0.0;
        boolean f2Dead = d2.getHp() <= 0.0;
        boolean timeout = match.timerTicks <= 0;

        if (f1Dead || f2Dead || timeout) {
            if (f2Dead && !f1Dead) {
                d1.setRoundsWon(d1.getRoundsWon() + 1);
                d2.setState(FighterState.KNOCKDOWN);
                broadcast(server, match, "K.O.! " + f1.getName().getString() + " wins Round " + match.roundNumber);
            } else if (f1Dead && !f2Dead) {
                d2.setRoundsWon(d2.getRoundsWon() + 1);
                d1.setState(FighterState.KNOCKDOWN);
                broadcast(server, match, "K.O.! " + f2.getName().getString() + " wins Round " + match.roundNumber);
            } else if (timeout) {
                if (d1.getHp() >= d2.getHp()) {
                    d1.setRoundsWon(d1.getRoundsWon() + 1);
                    broadcast(server, match, "TIME OUT! " + f1.getName().getString() + " wins Round " + match.roundNumber);
                } else {
                    d2.setRoundsWon(d2.getRoundsWon() + 1);
                    broadcast(server, match, "TIME OUT! " + f2.getName().getString() + " wins Round " + match.roundNumber);
                }
            }

            if (d1.getRoundsWon() >= ROUNDS_TO_WIN || d2.getRoundsWon() >= ROUNDS_TO_WIN) {
                match.finished = true;
                String winner = d1.getRoundsWon() >= ROUNDS_TO_WIN ? f1.getName().getString() : f2.getName().getString();
                broadcast(server, match, winner + " WINS THE MATCH!");
            }
            match.roundOverDelay = 60;
        }
    }

    private static void resetPositions(ActiveMatch match, LivingEntity f1, LivingEntity f2) {
        f1.requestTeleport(match.centerX - 4.0, match.baseY, match.laneZ);
        f2.requestTeleport(match.centerX + 4.0, match.baseY, match.laneZ);
        f1.setVelocity(0, 0, 0);
        f2.setVelocity(0, 0, 0);
        f1.velocityModified = true;
        f2.velocityModified = true;
    }

    private static void broadcast(MinecraftServer server, ActiveMatch match, String msg) {
        Text text = Text.literal("[MobFighter] " + msg);
        if (match.resolveEntity(server, match.f1Id) instanceof ServerPlayerEntity p1) p1.sendMessage(text, false);
        if (match.resolveEntity(server, match.f2Id) instanceof ServerPlayerEntity p2) p2.sendMessage(text, false);
    }

    public static class ActiveMatch {
        public final String worldId;
        public final UUID f1Id;
        public final UUID f2Id;
        public final double centerX, baseY, laneZ;
        public final boolean ringOutKo;
        public int roundNumber = 1;
        public int timerTicks = ROUND_TIME_TICKS;
        public int roundOverDelay = 0;
        public int introTicks = 40;
        public ServerWorld world;
        public net.minecraft.util.math.Vec3d home1, home2;
        public List<net.minecraft.util.math.BlockPos> blocks = new ArrayList<>();
        public boolean finished = false;

        public ActiveMatch(String worldId, UUID f1Id, UUID f2Id, double centerX, double baseY, double laneZ, boolean ringOutKo) {
            this.worldId = worldId;
            this.f1Id = f1Id;
            this.f2Id = f2Id;
            this.centerX = centerX;
            this.baseY = baseY;
            this.laneZ = laneZ;
            this.ringOutKo = ringOutKo;
        }

        public LivingEntity resolveEntity(MinecraftServer server, UUID id) {
            for (ServerWorld w : server.getWorlds()) {
                var e = w.getEntity(id);
                if (e instanceof LivingEntity le) return le;
            }
            return null;
        }
    }
}
