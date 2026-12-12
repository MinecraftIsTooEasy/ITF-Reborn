package net.oilcake.mitelros.world;

import moddedmite.rustedironcore.api.RicRegistry;
import net.minecraft.BiomeGenBase;
import net.oilcake.mitelros.ITFStart;
import net.oilcake.mitelros.world.biome.BiomeSavanna;
import net.oilcake.mitelros.world.biome.BiomeSavannaPlateau;
import net.oilcake.mitelros.world.biome.BiomeUnderworldInFreeze;
import net.oilcake.mitelros.world.biome.BiomeWindsweptPlateau;
import net.xiaoyu233.fml.reload.utils.IdUtil;

public class ITFBiomes {

    private static int getNextBiomeID() {
        return IdUtil.getNextBiomeId();
    }

    public static final BiomeGenBase BIOME_WINDSWEPT_PLEATU = new BiomeWindsweptPlateau(getNextBiomeID());

    public static final BiomeGenBase BIOME_UNDERWORLD_IN_FREEZE = new BiomeUnderworldInFreeze(getNextBiomeID());

    public static final BiomeGenBase BIOME_SAVANNA = new BiomeSavanna(getNextBiomeID());

    public static final BiomeGenBase BIOME_SAVANNA_PLEATU = new BiomeSavannaPlateau(getNextBiomeID());

    static {
        // Name existing instances without changing their IDs or biome-mode generation rules.
        RicRegistry registry = RicRegistry.getInstance();
        registry.registerBiome(BIOME_WINDSWEPT_PLEATU, ITFStart.identifier("windswept_plateau"));
        registry.registerBiome(BIOME_UNDERWORLD_IN_FREEZE, ITFStart.identifier("underworld_in_freeze"));
        registry.registerBiome(BIOME_SAVANNA, ITFStart.identifier("savanna"));
        registry.registerBiome(BIOME_SAVANNA_PLEATU, ITFStart.identifier("savanna_plateau"));
    }
}
