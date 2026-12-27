package com.akashic.neostates.visual;

import java.util.HashMap;
import java.util.Map;

/**
 * The water colours of 1.21.1 ({@code data/minecraft/worldgen/biome/*.json}) and the arithmetic on them. Pure: no
 * Minecraft classes.
 */
public final class WaterPalette {

    /** 50 of the 64 biomes of 1.21.1. */
    public static final int WATER = 0x3F76E4;
    public static final int FOG = 0x050533;

    /** cold_ocean, deep_cold_ocean, snowy_beach, snowy_taiga. */
    public static final int WATER_COLD = 0x3D57D6;
    /** frozen_ocean, deep_frozen_ocean, frozen_river. */
    public static final int WATER_FROZEN = 0x3938C9;
    public static final int WATER_SWAMP = 0x617B64;
    public static final int FOG_SWAMP = 0x232317;

    /** What 1.7.10 biomes multiply the (blue) texture by when they change nothing. */
    public static final int LEGACY_NEUTRAL = 0xFFFFFF;

    private static final Map<String, int[]> NEW_BIOMES = new HashMap<>();

    static {
        // From 26.4.1: water, fog
        put("cherry_grove", 0x5DB7EF, 0x5DB7EF);
        put("meadow", 0x0E4ECF, FOG);
        put("pale_garden", 0x76889D, 0x556980);
        put("mangrove_swamp", 0x3A7A6A, 0x4D7A60);
        put("dappled_forest", 0x375154, 0x375154);
        put("warm_ocean", 0x43D5EE, 0x041F33);
        put("lukewarm_ocean", 0x45ADF2, 0x041633);
        put("deep_lukewarm_ocean", 0x45ADF2, 0x041633);
        put("cold_ocean", WATER_COLD, FOG);
        put("deep_cold_ocean", WATER_COLD, FOG);
        put("deep_frozen_ocean", WATER_FROZEN, FOG);
    }

    private WaterPalette() {}

    private static void put(String biome, int water, int fog) {
        NEW_BIOMES.put(biome, new int[] { water, fog });
    }

    /** The water of a biome that 1.7.10 lacks, by its modern name. */
    public static int waterOfNewBiome(String name) {
        int[] colors = NEW_BIOMES.get(name);
        return colors == null ? WATER : colors[0];
    }

    /** The water fog of a biome that 1.7.10 lacks, by its modern name. */
    public static int fogOfNewBiome(String name) {
        int[] colors = NEW_BIOMES.get(name);
        return colors == null ? FOG : colors[1];
    }

    /** Mangrove swamps, like swamps, end the fog closer. */
    public static boolean hasCloserFog(String name) {
        return "mangrove_swamp".equals(name);
    }

    /** Channel-wise {@code a * b / 255}: a legacy multiplier applied to a modern colour. */
    public static int multiply(int a, int b) {
        int r = (a >> 16 & 255) * (b >> 16 & 255) / 255;
        int g = (a >> 8 & 255) * (b >> 8 & 255) / 255;
        int bl = (a & 255) * (b & 255) / 255;
        return r << 16 | g << 8 | bl;
    }

    /** The modern colour of a biome 1.21.1 has no entry for: the default, under the biome's own legacy multiplier. */
    public static int fromLegacyMultiplier(int legacyMultiplier) {
        int m = legacyMultiplier & 0xFFFFFF;
        return m == LEGACY_NEUTRAL ? WATER : multiply(WATER, m);
    }
}
