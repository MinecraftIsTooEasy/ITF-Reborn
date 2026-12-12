package net.oilcake.mitelros.world.structure;

import net.minecraft.BiomeGenBase;
import net.minecraft.BiomeGenUnderworld;
import net.minecraft.BlockFalling;
import net.minecraft.MapGenStructure;
import net.minecraft.IChunkProvider;
import net.minecraft.StructureBoundingBox;
import net.minecraft.StructureStart;
import net.minecraft.World;
import net.oilcake.mitelros.world.biome.BiomeUnderworldInFreeze;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;

/** Native persistent castle generator with independent placement and post-decoration construction.
 * Use the shared instance on the server thread; RIC prepares starts during terrain generation,
 * and the underground biome calls {@link #populate(World, int, int)} after its decoration.
 */
public class MapGenUnderworldCastle extends MapGenStructure {

    private World savedWorld;

    /** Native storage name; dots keep the filename portable on Windows. */
    public static final String ID = "miteitfrb.lich_castle";

    /** Shared server-thread generator used by both RIC registration and biome population. */
    public static final MapGenUnderworldCastle INSTANCE = new MapGenUnderworldCastle();

    private MapGenUnderworldCastle() {
    }

    private void useWorld(World world) {
        if (savedWorld != world) {
            structureMap.clear();
            field_143029_e = null;
            savedWorld = world;
        }
        worldObj = world;
    }

    @Override
    public void generate(IChunkProvider provider, World world, int x, int z, byte[] blocks) {
        useWorld(world);
        super.generate(provider, world, x, z, blocks);
    }

    @Override
    public boolean generateStructuresInChunk(World world, Random random, int x, int z) {
        // RIC calls this before dungeons and biome decoration; build at the biome's tail instead.
        return false;
    }

    /** Builds registered castles after native underground biome decoration.
     * Preserves the caller's world random source and falling-block flag, including nested chunk
     * population while preparing the structure footprint. Completed castles are not rebuilt.
     * @param world initialized underground server world, used only on its server thread
     * @param x population chunk X
     * @param z population chunk Z
     */
    public void populate(World world, int x, int z) {
        if (!world.isUnderworld()) return;
        useWorld(world);
        func_143027_a(world);
        int minX = x * 16, minZ = z * 16;
        boolean falling = BlockFalling.fallInstantly;
        Random previousRandom = world.rand;
        Random random = new Random(world.getSeed() ^ (long) x * 341873128712L
                ^ (long) z * 132897987541L ^ 0x504f50554c415445L);
        world.rand = random;
        try {
            StructureBoundingBox window = new StructureBoundingBox(minX, minZ, minX + 15, minZ + 15);
            int startCount;
            do {
                startCount = structureMap.size();
                Collection<?> registered = structureMap.values();
                // Preparing a castle can register neighboring starts; never iterate the live map.
                for (Object value : new ArrayList<>(registered)) {
                    StructureStart start = (StructureStart) value;
                    if (start.isSizeableStructure() && start.getBoundingBox().intersectsWith(minX, minZ, minX + 15, minZ + 15)) {
                        start.generateStructure(world, random, window);
                        func_143026_a(start.func_143019_e(), start.func_143018_f(), start);
                    }
                }
            } while (structureMap.size() != startCount);
        } finally {
            world.rand = previousRandom;
            BlockFalling.fallInstantly = falling;
        }
    }

    @Override
    public String func_143025_a() {
        return ID;
    }

    @Override
    protected boolean canSpawnStructureAtCoords(int x, int z) {
        return !getCastles(worldObj, x, z).isEmpty() && !ChunkStorage.isTerrainPopulated(worldObj, x, z);
    }

    @Override
    protected StructureStart getStructureStart(int x, int z) {
        return new StructureUnderworldCastleStart(x, z, getCastles(worldObj, x, z));
    }

    static List<ComponentUnderworldCastle> getCastles(World world, int chunkX, int chunkZ) {
        List<ComponentUnderworldCastle> pieces = new ArrayList<>();
        if (!world.isUnderworld()) return pieces;
        BiomeGenBase biome = world.getWorldChunkManager().getBiomeGenAt(chunkX * 16 + 16, chunkZ * 16 + 16);
        if (!(biome instanceof BiomeGenUnderworld)) return pieces;
        addCandidate(pieces, world.getSeed(), chunkX, chunkZ, 2048, 0x495446434153544cL);
        // The frozen biome inherits the base attempt and adds its own 1/4095 attempt.
        if (biome instanceof BiomeUnderworldInFreeze) {
            addCandidate(pieces, world.getSeed(), chunkX, chunkZ, 4095, 0x46524f5a454e4954L);
        }
        return pieces;
    }

    private static void addCandidate(List<ComponentUnderworldCastle> pieces, long seed, int x, int z, int chance, long salt) {
        Random random = new Random(seed ^ (long) x * 341873128712L ^ (long) z * 132897987541L ^ salt);
        if (random.nextInt(chance) != 0) return;
        pieces.add(new ComponentUnderworldCastle(x * 16 + random.nextInt(16) + 8,
                z * 16 + random.nextInt(16) + 8, random.nextLong()));
    }
}
