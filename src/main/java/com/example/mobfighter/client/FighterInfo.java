package com.example.mobfighter.client;

import net.minecraft.util.Identifier;

import java.util.List;

/** Display data for the roster. */
public record FighterInfo(Identifier id, String name, String style, String light, String heavy, String special, int speed) {
    public static final List<FighterInfo> ROSTER = List.of(
            of("zombie", "Zombie", "Rushdown", "Claw", "Grave Slam", "Undead Frenzy", 6),
            of("skeleton", "Skeleton", "Zoner", "Bone Jab", "Bow Bash", "Arrow Volley", 7),
            of("creeper", "Creeper", "Burst", "Headbutt", "Body Slam", "Detonation", 5),
            of("enderman", "Enderman", "Long reach", "Long Swipe", "Void Kick", "Warp Strike", 9),
            of("spider", "Spider", "Fast", "Bite", "Pounce", "Venom Rush", 10),
            of("iron_golem", "Iron Golem", "Tank", "Iron Fist", "Hammer Arms", "Earthshaker", 3));

    private static FighterInfo of(String path, String name, String style, String light, String heavy, String special, int speed) {
        return new FighterInfo(Identifier.of("minecraft", path), name, style, light, heavy, special, speed);
    }

    public static String nameOf(Identifier id) {
        return ROSTER.stream().filter(f -> f.id.equals(id)).map(FighterInfo::name).findFirst().orElse(id.getPath());
    }
}
