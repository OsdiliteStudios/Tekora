package net.osdilites.tekora.datagen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.osdilites.tekora.block.TekoraBlocks;
import net.osdilites.tekora.block.entities.mechanical.AbstractModularMachine;
import net.osdilites.tekora.data.TekoraComponents;
import net.osdilites.tekora.item.TekoraItems;

import java.util.Set;

public class TekoraLootTableProvider extends BlockLootSubProvider {
    public TekoraLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        //var enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT);

        dropSelf(TekoraBlocks.BASIN.get());
        dropSelf(TekoraBlocks.DEPOT.get());
        dropSelf(TekoraBlocks.STEEL_SHAFT.get());
        dropSelf(TekoraBlocks.HAND_CRANK.get());
        dropSelf(TekoraBlocks.SUPER_CRANK.get());
        dropSelf(TekoraBlocks.KILN_FURNACE.get());
        dropSelf(TekoraBlocks.MECH_TOP.get());

        dropSelf(TekoraBlocks.STEEL_BLOCK.get());
        dropSelf(TekoraBlocks.FIRE_BRICKS.get());

        dropSelf(TekoraBlocks.STOVE_FURNACE.get());

        dropSelf(TekoraBlocks.RUBBER_LOG.get());
        dropSelf(TekoraBlocks.RUBBER_SAPLING.get());
        add(TekoraBlocks.POTTED_RUBBER_SAPLING.get(), createPotFlowerItemTable(TekoraBlocks.RUBBER_SAPLING.get()));
        add(TekoraBlocks.RUBBER_LEAVES.get(), block -> createLeavesDrops(block, TekoraBlocks.RUBBER_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));

        addOre(TekoraBlocks.BAUXITE_ORE.get(), TekoraItems.BAUXITE.get());

        add(TekoraBlocks.COPPER_PIPE.get(), this::dropFluidHolder);
        add(TekoraBlocks.STEEL_PIPE.get(), this::dropFluidHolder);
        add(TekoraBlocks.TEFLON_PIPE.get(), this::dropFluidHolder);

        add(TekoraBlocks.COPPER_DRAIN.get(), this::dropFluidHolder);
        add(TekoraBlocks.STEEL_DRAIN.get(), this::dropFluidHolder);

        add(TekoraBlocks.APPLIER.get(), this::dropMechTopPart);
        add(TekoraBlocks.CRUSHER.get(), this::dropMechTopPart);
        add(TekoraBlocks.MIXER.get(), this::dropMechTopPart);
        add(TekoraBlocks.PRINTER.get(), this::dropMechTopPart);
        add(TekoraBlocks.PRESS.get(), this::dropMechTopPart);
        add(TekoraBlocks.CUTTER.get(), this::dropMechTopPart);

        add(TekoraBlocks.NICKEL_ORE.get(), block -> createOreDrop(block, TekoraItems.RAW_NICKEL.get()));
        add(TekoraBlocks.TIN_ORE.get(), block -> createOreDrop(block, TekoraItems.RAW_TIN.get()));
        add(TekoraBlocks.ZINC_ORE.get(), block -> createOreDrop(block, TekoraItems.RAW_ZINC.get()));
        add(TekoraBlocks.LEAD_ORE.get(), block -> createOreDrop(block, TekoraItems.RAW_LEAD.get()));
        add(TekoraBlocks.SILVER_ORE.get(), block -> createOreDrop(block, TekoraItems.RAW_SILVER.get()));
        add(TekoraBlocks.PLATINUM_ORE.get(), block -> createOreDrop(block, TekoraItems.RAW_PLATINUM.get()));

        add(TekoraBlocks.FIRE_CLAY.get(), b -> createSilkTouchDispatchTable(b, applyExplosionDecay(b, LootItem.lootTableItem(TekoraItems.FIRE_BRICK.get()))));
    }

    private LootTable.Builder dropMechTopPart(Block block) {
        return dropParts(TekoraBlocks.MECH_TOP.get(), block instanceof AbstractModularMachine machine ? machine : TekoraBlocks.MECH_TOP.get());
    }

    private LootTable.Builder dropParts(Block block, AbstractModularMachine modMech) {
        LootPool.Builder builder = LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0f))
                .setRolls(ConstantValue.exactly(1.0F))
                .add(LootItem.lootTableItem(block.asItem()));
        return LootTable.lootTable().withPool(
                modMech.equals(TekoraBlocks.MECH_TOP.get()) ? builder : builder.add(LootItem.lootTableItem(modMech.getAssocItem())));
    }

    private void addOre(Block ore, Item drop) {
        add(ore, createOreDrop(ore, drop));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return TekoraBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }

    private LootTable.Builder dropFluidHolder(Block pipe) {
        LootPool.Builder builder = LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1.0f))
                .add(LootItem.lootTableItem(pipe.asItem()))
                .apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY).include(TekoraComponents.HOLDER_DURABILITY.get()));
        return LootTable.lootTable().withPool(builder);
    }
}
