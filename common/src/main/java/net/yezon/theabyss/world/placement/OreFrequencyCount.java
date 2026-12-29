package net.yezon.theabyss.world.placement;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.levelgen.placement.RepeatingPlacement;
import net.yezon.theabyss.configuration.ConfigConfiguration;

public final class OreFrequencyCount implements RepeatingPlacement {
    public static final MapCodec<OreFrequencyCount> CODEC = IntProviders.codec(0, 256)
        .fieldOf("count")
        .xmap(OreFrequencyCount::new, OreFrequencyCount::baseCount);

    private final IntProvider baseCount;

    public OreFrequencyCount(IntProvider baseCount) {
        this.baseCount = baseCount;
    }

    public IntProvider baseCount() {
        return this.baseCount;
    }

    @Override
    public int count(RandomSource random, BlockPos pos) {
        int base = this.baseCount.sample(random);
        return scaleCount(base, ConfigConfiguration.oreFrequencyScale(), random);
    }

    public static int scaleCount(int baseCount, double scale, RandomSource random) {
        if (baseCount <= 0 || scale <= 0.0) {
            return 0;
        }
        if (scale == 1.0) {
            return baseCount;
        }
        double scaled = baseCount * scale;
        int whole = (int)Math.floor(scaled);
        double frac = scaled - whole;
        if (frac > 0.0 && random.nextDouble() < frac) {
            whole++;
        }
        return whole;
    }

    @Override
    public MapCodec<OreFrequencyCount> codec() {
        return CODEC;
    }
}
