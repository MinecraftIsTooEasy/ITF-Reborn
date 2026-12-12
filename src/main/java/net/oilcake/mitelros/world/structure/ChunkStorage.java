package net.oilcake.mitelros.world.structure;

import net.minecraft.AnvilChunkLoader;
import net.minecraft.Chunk;
import net.minecraft.ChunkProviderServer;
import net.minecraft.CompressedStreamTools;
import net.minecraft.IChunkLoader;
import net.minecraft.RegionFileCache;
import net.minecraft.World;

import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;

/** Reads native population status without loading or generating terrain. Server-thread only. */
public class ChunkStorage {

    /** @param world initialized server world
     * @param x chunk X
     * @param z chunk Z
     * @return whether this chunk has completed population in memory or its saved Anvil data
     * @throws IllegalStateException if existing chunk data cannot be read
     */
    public static boolean isTerrainPopulated(World world, int x, int z) {
        ChunkProviderServer provider = world.getAsWorldServer().theChunkProviderServer;
        Chunk loaded = provider.getChunkIfItExists(x, z);
        if (loaded != null) return loaded.isTerrainPopulated;
        IChunkLoader loader = provider.currentChunkLoader;
        if (!(loader instanceof AnvilChunkLoader anvil)) return false;
        File directory = anvil.chunkSaveLocation;
        File region = new File(new File(directory, "region"), "r." + (x >> 5) + "." + (z >> 5) + ".mca");
        if (!region.isFile()) return false;
        try (DataInputStream input = RegionFileCache.getChunkInputStream(directory, x, z)) {
            return input != null && CompressedStreamTools.read(input).getCompoundTag("Level").getBoolean("TerrainPopulated");
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read chunk [" + x + ", " + z + "]", exception);
        }
    }
}
