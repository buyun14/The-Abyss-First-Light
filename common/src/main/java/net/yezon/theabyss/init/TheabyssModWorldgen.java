package net.yezon.theabyss.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.yezon.theabyss.TheabyssMod;
import net.yezon.theabyss.platform.registries.DeferredHolder;
import net.yezon.theabyss.platform.registries.DeferredRegister;
import net.yezon.theabyss.world.placement.ConfigurableRandomSpreadPlacement;
import net.yezon.theabyss.world.placement.OreFrequencyCount;
import net.yezon.theabyss.world.placement.StructureFrequencyFilter;

public final class TheabyssModWorldgen {
    public static final DeferredRegister<MapCodec<? extends PlacementModifier>> PLACEMENT_MODIFIERS =
        DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, TheabyssMod.MODID);
    public static final DeferredHolder<MapCodec<? extends PlacementModifier>, MapCodec<OreFrequencyCount>> ORE_FREQUENCY_COUNT =
        PLACEMENT_MODIFIERS.register("ore_frequency_count", () -> OreFrequencyCount.CODEC);
    public static final DeferredHolder<MapCodec<? extends PlacementModifier>, MapCodec<StructureFrequencyFilter>> STRUCTURE_FREQUENCY_FILTER =
        PLACEMENT_MODIFIERS.register("structure_frequency_filter", () -> StructureFrequencyFilter.CODEC);

    public static final DeferredRegister<MapCodec<? extends StructurePlacement>> STRUCTURE_PLACEMENTS =
        DeferredRegister.create(Registries.STRUCTURE_PLACEMENT, TheabyssMod.MODID);
    public static final DeferredHolder<MapCodec<? extends StructurePlacement>, MapCodec<RandomSpreadStructurePlacement>> CONFIGURABLE_RANDOM_SPREAD =
        STRUCTURE_PLACEMENTS.register("configurable_random_spread", () -> ConfigurableRandomSpreadPlacement.CODEC);

    private TheabyssModWorldgen() {
    }
}
