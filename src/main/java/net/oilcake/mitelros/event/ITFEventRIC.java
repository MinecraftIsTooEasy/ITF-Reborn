package net.oilcake.mitelros.event;

import moddedmite.rustedironcore.api.event.Handlers;
import moddedmite.rustedironcore.api.event.handler.GravelDropHandler;
import moddedmite.rustedironcore.api.event.listener.IArrowRegisterListener;
import moddedmite.rustedironcore.api.item.ArrowRegistry;
import net.oilcake.mitelros.ITFStart;
import net.oilcake.mitelros.mixin.interfaces.ITFWorld;
import net.oilcake.mitelros.event.listener.*;
import net.oilcake.mitelros.material.Materials;
import net.oilcake.mitelros.registry.item.Items;
import static moddedmite.rustedironcore.api.world.Dimension.UNDERWORLD;
import net.oilcake.mitelros.world.structure.MapGenUnderworldCastle;
import net.oilcake.mitelros.world.structure.StructureUnderworldCastleStart;
import net.oilcake.mitelros.world.structure.ComponentUnderworldCastle;

public class ITFEventRIC extends Handlers {
    public static void register() {
        MapGen.register(event -> event.registerStructure(UNDERWORLD, MapGenUnderworldCastle.INSTANCE));
        StructureNBT.register(event -> {
            event.registerStructureStart(StructureUnderworldCastleStart.class, "miteitfrb:lich_castle");
            event.registerStructureComponent(ComponentUnderworldCastle.class, "miteitfrb:lich_castle_piece");
        });

        // Same position as the previous crop/stem mixins: before neighboring-soil additions.
        Plant.registerBaseGrowthModifier((plant, world, x, y, z, growth) ->
                growth * ITFWorld.getSeasonGrowFactor(world));

        FurnaceUpdate.register(new FurnaceListener());

        Enchanting.register(new EnchantingListener());

        BiomeGenerate.register(new BiomeGenerateListener());

        GravelDrop.registerGravelLootEntry(new GravelDropHandler.GravelLootEntry(GravelDropHandler.ObsidianEntry.weight(), info -> Items.nickelNugget.itemID));
        GravelDrop.registerGravelLootEntry(new GravelDropHandler.GravelLootEntry(GravelDropHandler.MithrilEntry.weight() * 3 / 4, info -> Items.tungstenNugget.itemID));

        BeaconUpdate.register(new BeaconListener());

        SpawnCondition.register(new SpawnConditionsRegistry());

        EntityMobMixin.register(new EntityMobListener());

        PlayerEvent.register(new PlayerListener());

        ArrowRegister.register(new IArrowRegisterListener() {
            @Override
            public void onRegister(ArrowRegistry registry) {
                registry.register(Materials.nickel, ITFStart.ResourceDomain);
                registry.register(Materials.tungsten, ITFStart.ResourceDomain);
                registry.register(Materials.magical, ITFStart.ResourceDomain);
            }
        });

        PropertiesRegistry.register(new PropertyRegistry());

        Smelting.register(new SmeltingRegistry());

        Crafting.register(new CraftingRegistry());

        Trading.register(new TradingListener());

        Combat.register(new CombatListener());

        LootTable.register(new LootTableRegistry());

        EntityTracker.register(new EntityTrackerRegistry());

        PlayerAttribute.register(new PlayerAttributeListener());

        Achievement.register(new AchievementListener());

        Barbecue.register(new BarbecueListener());

        OreGeneration.register(new OreGenerationRegistry());

        ArmorModel.register(new ArmorModelListener());

        BiomeDecoration.register(new BiomeDecorationRegistry());

        PotionRegistry.register(net.oilcake.mitelros.registry.potion.PotionRegistry::register);

        Connection.register(new ConnectionListener());
    }

}
