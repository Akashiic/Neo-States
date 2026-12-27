package com.akashic.neostates.client;

import java.lang.reflect.Method;

import net.minecraft.world.biome.BiomeGenBase;

import com.akashic.neostates.NeoStatesMod;

/** Asks Et Futurum Chrono, which is optional, for the biomes it adds. By reflection, so that it is no dependency. */
final class ChronoBiomes {

    private static final Method IS_NEW;
    private static final Method GET_NAME;

    static {
        Method isNew = null;
        Method getName = null;
        try {
            Class<?> api = Class.forName("ganymedes01.etfuturum.api.OverworldAPI");
            isNew = api.getMethod("isNew", BiomeGenBase.class);
            getName = api.getMethod("getName", BiomeGenBase.class);
        } catch (ClassNotFoundException e) {
            // Not installed, or a version without the biomes
        } catch (ReflectiveOperationException | LinkageError e) {
            NeoStatesMod.LOG.warn("The biomes of Et Futurum Chrono get the default water colour", e);
        }
        IS_NEW = getName == null ? null : isNew;
        GET_NAME = getName;
    }

    private ChronoBiomes() {}

    /** @return the modern name of a biome that Chrono adds, or null for any other biome */
    static String nameOfNew(BiomeGenBase biome) {
        if (IS_NEW == null) {
            return null;
        }
        try {
            return (Boolean) IS_NEW.invoke(null, biome) ? (String) GET_NAME.invoke(null, biome) : null;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
