package net.oilcake.mitelros.world.structure;

import net.minecraft.StructureStart;

import java.util.List;

/** Native start record, containing the base attempt and any additional frozen-biome castle. */
public class StructureUnderworldCastleStart extends StructureStart {

    /** Required by native structure deserialization. */
    public StructureUnderworldCastleStart() {
    }

    /** @param x start chunk X
     * @param z start chunk Z
     * @param pieces actual castle pieces, with their persisted random seeds
     */
    public StructureUnderworldCastleStart(int x, int z, List<ComponentUnderworldCastle> pieces) {
        super(x, z);
        components.addAll(pieces);
        updateBoundingBox();
    }
}
