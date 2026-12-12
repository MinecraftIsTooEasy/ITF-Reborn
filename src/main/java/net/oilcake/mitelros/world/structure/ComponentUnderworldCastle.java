package net.oilcake.mitelros.world.structure;

import net.minecraft.Chunk;
import net.minecraft.ChunkProviderServer;
import net.minecraft.NBTTagCompound;
import net.minecraft.StructureBoundingBox;
import net.minecraft.StructureComponent;
import net.minecraft.World;
import net.oilcake.mitelros.world.WorldGenUnderworldCastle;

import java.util.Random;

/** Builds the original complete castle once, after its surrounding terrain is populated. */
public class ComponentUnderworldCastle extends StructureComponent {

    private int x;
    private int z;
    private int y = -1;
    private long seed;
    private boolean built;
    private boolean building;

    /** Required by native structure deserialization. */
    public ComponentUnderworldCastle() {
    }

    /** @param x castle anchor X in blocks
     * @param z castle anchor Z in blocks
     * @param seed deterministic layout and loot random seed
     */
    public ComponentUnderworldCastle(int x, int z, long seed) {
        super(0);
        this.x = x;
        this.z = z;
        this.seed = seed;
        boundingBox = new StructureBoundingBox(x - 25, 0, z - 25, x + 25, 255, z + 25);
    }

    @Override
    protected void func_143012_a(NBTTagCompound tag) {
        tag.setInteger("AnchorX", x);
        tag.setInteger("AnchorZ", z);
        tag.setInteger("BaseY", y);
        tag.setLong("Seed", seed);
        tag.setBoolean("Built", built);
    }

    @Override
    protected void func_143011_b(NBTTagCompound tag) {
        x = tag.getInteger("AnchorX");
        z = tag.getInteger("AnchorZ");
        y = tag.hasKey("BaseY") ? tag.getInteger("BaseY") : -1;
        seed = tag.getLong("Seed");
        // Do not rebuild already placed development-version fragments or duplicate their entities.
        built = tag.getBoolean("Built") || tag.getIntArray("Generated").length != 0;
    }

    @Override
    public boolean addComponentParts(World world, Random random, StructureBoundingBox window) {
        if (built || building) return true;
        building = true;
        try {
            ChunkProviderServer provider = world.getAsWorldServer().theChunkProviderServer;
            // Decoration can write eight blocks beyond its chunk. Prepare a full border first,
            // plus the southeast terrain needed by native population, before placing the castle.
            int minX = ((x - 25) >> 4) - 1, maxX = ((x + 25) >> 4) + 2;
            int minZ = ((z - 25) >> 4) - 1, maxZ = ((z + 25) >> 4) + 2;
            for (int cx = minX; cx <= maxX; cx++) {
                for (int cz = minZ; cz <= maxZ; cz++) provider.loadChunk(cx, cz);
            }
            prepareHeight(world);
            new WorldGenUnderworldCastle().forceGenerate(world, new Random(seed), x, y, z);
            built = true;
        } finally {
            building = false;
        }
        return true;
    }

    private void prepareHeight(World world) {
        if (y >= 0) return;
        Chunk anchor = world.getAsWorldServer().theChunkProviderServer.loadChunk(x >> 4, z >> 4);
        y = Math.min(160, anchor.getHeightValue(x & 15, z & 15) + 1);
        while (y > 144 && world.isAirBlock(x, y, z)) y--;
    }
}
