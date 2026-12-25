package com.example.mobfighter.combat;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

/** Builds a temporary themed stage in empty sky and removes it afterwards. */
public class ArenaBuilder {
    private static final int HALF = 14;

    /** Returns the floor centre, or null if there is no empty space above. */
    public static BlockPos findSpace(ServerWorld world, BlockPos around) {
        int top = world.getTopY() - 12;
        for (int y = Math.min(around.getY() + 50, top); y <= top; y += 12) {
            BlockPos c = new BlockPos(around.getX(), y, around.getZ());
            if (BlockPos.stream(c.add(-HALF, -1, -4), c.add(HALF, 7, 3)).allMatch(world::isAir)) return c;
        }
        return null;
    }

    public static List<BlockPos> build(ServerWorld world, BlockPos c, String theme) {
        Block floor, trim, pillar, wall;
        switch (theme) {
            case "zombie" -> { floor = Blocks.MOSSY_COBBLESTONE; trim = Blocks.COARSE_DIRT; pillar = Blocks.MOSSY_STONE_BRICKS; wall = Blocks.DARK_OAK_PLANKS; }
            case "skeleton" -> { floor = Blocks.POLISHED_DEEPSLATE; trim = Blocks.DEEPSLATE_TILES; pillar = Blocks.BONE_BLOCK; wall = Blocks.DEEPSLATE_BRICKS; }
            case "creeper" -> { floor = Blocks.MOSS_BLOCK; trim = Blocks.GREEN_CONCRETE; pillar = Blocks.OAK_LOG; wall = Blocks.GREEN_TERRACOTTA; }
            case "enderman" -> { floor = Blocks.END_STONE_BRICKS; trim = Blocks.OBSIDIAN; pillar = Blocks.PURPUR_PILLAR; wall = Blocks.BLACK_CONCRETE; }
            case "spider" -> { floor = Blocks.DARK_OAK_PLANKS; trim = Blocks.STRIPPED_DARK_OAK_LOG; pillar = Blocks.DARK_OAK_LOG; wall = Blocks.GRAY_CONCRETE; }
            default -> { floor = Blocks.SMOOTH_STONE; trim = Blocks.STONE_BRICKS; pillar = Blocks.IRON_BLOCK; wall = Blocks.BRICKS; }
        }
        List<BlockPos> placed = new ArrayList<>();
        for (int x = -HALF; x <= HALF; x++) {
            for (int z = -3; z <= 2; z++) {
                Block b = z == 2 || Math.abs(x) == HALF || x == 0 ? trim : floor;
                set(world, placed, c.add(x, -1, z), b.getDefaultState());
            }
            // Low back wall; the front stays open for the camera.
            for (int y = 0; y <= 1; y++) set(world, placed, c.add(x, y, -4), wall.getDefaultState());
            if (x % 7 == 0) {
                for (int y = 0; y <= 5; y++) set(world, placed, c.add(x, y, -3), pillar.getDefaultState());
                set(world, placed, c.add(x, 6, -3), Blocks.SEA_LANTERN.getDefaultState());
            } else if (Math.abs(x) % 7 == 3) {
                set(world, placed, c.add(x, 2, -4), Blocks.GLOWSTONE.getDefaultState());
            }
        }
        return placed;
    }

    public static void remove(ServerWorld world, List<BlockPos> placed) {
        placed.forEach(p -> world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS));
    }

    private static void set(ServerWorld world, List<BlockPos> placed, BlockPos pos, BlockState state) {
        world.setBlockState(pos, state, Block.NOTIFY_LISTENERS);
        placed.add(pos);
    }
}
