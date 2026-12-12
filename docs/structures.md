# Lich castle generation

The underground castle is registered through RIC's `MapGen` and `StructureNBT` events. It has no dependency on OMC. When OMC is installed, run this in the underworld:

```text
/locate structure miteitfrb:lich_castle
```

`MapGenUnderworldCastle.INSTANCE` owns placement. Each underground biome retains its base 1/2048 attempt per chunk; the frozen underground biome retains that attempt and its additional 1/4095 attempt. Candidate coordinates and layout seeds come from independent world-seed/chunk/salt streams, allowing OMC to locate unexplored castles without loading or generating terrain. The original surface-height choice, 160-block cap, downward scan to 144, castle layout, block probabilities, chest tables, spawners and Lich remain in use. Castle coordinates and individual random outcomes differ from older versions.

`StructureUnderworldCastleStart` contains one component per successful attempt. `ComponentUnderworldCastle` saves its anchor, height, layout seed and completion flag. On first population it prepares the surrounding terrain, then calls the unchanged original `WorldGenUnderworldCastle.forceGenerate` once. This keeps the complete 51-by-51 layout, block placement order, chest generation and entity initialization together. Chests and spawners save their normal TileEntity data; the Lich saves as a normal entity. Querying starts must not populate components or place terrain.

Before constructing a castle, the component loads terrain covering its footprint and a decoration border. Its height comes from the actual anchor chunk's height map, with the original height cap and downward scan. Construction is guarded against nested population, and the generator traverses a snapshot of registered starts because terrain preparation can register neighbors. The locate query does not prepare or load terrain. Normal exploration can load the castle's surrounding chunks when construction begins.

RIC's early population callback does not construct castles. The underground biome calls `populate` after its decoration; the frozen subclass waits until its additional lava and emerald decoration has finished. Castle construction uses a separate world random source and restores the caller's source afterward. Both biomes retain the old castle-chance draw so removing the old attempt does not shift subsequent decoration in ordinary chunks. This does not reproduce the extra random calls or terrain changes made by a successful old castle attempt, nor does it guarantee identical decoration next to relocated castles. Base terrain noise and biome placement are unchanged.

Building the complete castle after terrain preparation prevents the temporary gaps of segmented construction from admitting water or being covered by neighboring mycelium decoration. Completed castles are never replayed after saving or reloading. Fragments from earlier development builds are left intact rather than rebuilt over inventories or duplicated entities.

The native storage name is `miteitfrb.lich_castle`, avoiding colons in Windows filenames. Native NBT type IDs remain `miteitfrb:lich_castle` and `miteitfrb:lich_castle_piece`. Do not rename those IDs for an existing save. RIC provides serialization through the existing structure-NBT registration event.

Newly generated castles have native structure records for saving, reloading and locating. Already populated chunks are excluded from new predicted starts.

All registration and generation code runs on the game/server lifecycle thread. Public empty constructors on the start and component are used by native NBT loading. Both natural castles and the existing `/generate lichCastle` command use the original full builder.

## Biome identifiers

ITF names its existing biome instances in RIC when `ITFBiomes` initializes: `miteitfrb:savanna`, `miteitfrb:savanna_plateau`, `miteitfrb:windswept_plateau` and `miteitfrb:underworld_in_freeze`. With OMC installed, use `/locate biome miteitfrb:savanna` in the overworld, or the frozen underground ID in the underworld when “地热失效” is enabled. Native names and numeric IDs remain valid.

Registration preserves numeric IDs, construction order and initialization timing. Both `NORMAL` and `COMPAT` keep the same identifiers: `COMPAT` still introduces ITF biomes through its original hill-layer replacements. “地热失效” continues to select the underground biome independently. Naming a biome does not enable its generation or guarantee it exists within the locate radius.
