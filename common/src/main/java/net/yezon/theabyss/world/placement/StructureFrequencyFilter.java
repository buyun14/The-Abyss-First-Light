package net.yezon.theabyss.world.placement;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.yezon.theabyss.configuration.ConfigConfiguration;

public final class StructureFrequencyFilter implements PlacementFilter {
    public static final MapCodec<StructureFrequencyFilter> CODEC = ExtraCodecs.POSITIVE_INT
        .fieldOf("chance")
        .xmap(StructureFrequencyFilter::new, StructureFrequencyFilter::chance);

    private final int chance;

    public StructureFrequencyFilter(int chance) {
        this.chance = chance;
    }

    public int chance() {
        return this.chance;
    }

    @Override
    public boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        return random.nextFloat() < threshold(this.chance, ConfigConfiguration.structureFrequencyScale());
    }

    public static float threshold(int chance, double scale) {
        if (chance <= 0 || scale <= 0.0) {
            return 0.0F;
        }
        if (scale == 1.0) {
            return 1.0F / chance;
        }
        return (float)Math.min(1.0, scale / chance);
    }

    @Override
    public MapCodec<StructureFrequencyFilter> codec() {
        return CODEC;
    }
}
