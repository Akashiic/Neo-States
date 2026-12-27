package com.akashic.neostates.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WaterPaletteTest {

    @Test
    void neutralMultiplierIsTheDefaultColour() {
        assertEquals(WaterPalette.WATER, WaterPalette.fromLegacyMultiplier(0xFFFFFF));
        assertEquals(WaterPalette.WATER, WaterPalette.fromLegacyMultiplier(0xFFFFFFFF));
    }

    @Test
    void aLegacyMultiplierTintsTheDefault() {
        // 1.7.10's swamp multiplier, as a mod biome would carry it
        assertEquals(0x37769B, WaterPalette.fromLegacyMultiplier(0xE0FFAE));
        assertEquals(0, WaterPalette.multiply(WaterPalette.WATER, 0));
    }

    @Test
    void newBiomesHaveTheirOwnColours() {
        assertEquals(0x5DB7EF, WaterPalette.waterOfNewBiome("cherry_grove"));
        assertEquals(0x5DB7EF, WaterPalette.fogOfNewBiome("cherry_grove"));
        // A swamp in the dictionary, but not in the colour of swamps
        assertEquals(0x3A7A6A, WaterPalette.waterOfNewBiome("mangrove_swamp"));
        assertTrue(WaterPalette.hasCloserFog("mangrove_swamp"));
        assertFalse(WaterPalette.hasCloserFog("pale_garden"));
    }

    @Test
    void newBiomesWithoutAColourHaveTheDefault() {
        assertEquals(WaterPalette.WATER, WaterPalette.waterOfNewBiome("bamboo_jungle"));
        assertEquals(WaterPalette.FOG, WaterPalette.fogOfNewBiome("bamboo_jungle"));
    }
}
