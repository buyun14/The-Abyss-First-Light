package net.yezon.theabyss.world.placement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.RandomSource;
import net.yezon.theabyss.configuration.ConfigConfiguration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class WorldgenConfigScalingTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
    @Test
    void scalesOreFrequencyWithClampingAndExactDefault() {
        assertEquals(0.1, ConfigConfiguration.oreFrequencyScale(-5.0), 1.0E-9);
        assertEquals(0.1, ConfigConfiguration.oreFrequencyScale(0.0), 1.0E-9);
        assertEquals(1.0, ConfigConfiguration.oreFrequencyScale(10.0), 0.0);
        assertEquals(3.0, ConfigConfiguration.oreFrequencyScale(30.0), 1.0E-9);
        assertEquals(3.0, ConfigConfiguration.oreFrequencyScale(99.0), 1.0E-9);
    }

    @Test
    void oreFrequencyCountDoesNotConsumeRandomAtDefaultScale() {
        RandomSource throwing = new RandomSource() {
            private AssertionError fail() {
                return new AssertionError("RandomSource must not be consumed at default scale 1.0");
            }

            @Override
            public RandomSource fork() { throw fail(); }
            @Override
            public net.minecraft.world.level.levelgen.PositionalRandomFactory forkPositional() { throw fail(); }
            @Override
            public void setSeed(long seed) { throw fail(); }
            @Override
            public int nextInt() { throw fail(); }
            @Override
            public int nextInt(int bound) { throw fail(); }
            @Override
            public long nextLong() { throw fail(); }
            @Override
            public boolean nextBoolean() { throw fail(); }
            @Override
            public float nextFloat() { throw fail(); }
            @Override
            public double nextDouble() { throw fail(); }
            @Override
            public double nextGaussian() { throw fail(); }
        };
        assertEquals(4, OreFrequencyCount.scaleCount(4, 1.0, throwing));
        assertEquals(0, OreFrequencyCount.scaleCount(0, 0.5, throwing));
        assertEquals(12, OreFrequencyCount.scaleCount(4, 3.0, throwing));
    }

    @Test
    void oreFrequencyCountAveragesNearScaledTarget() {
        RandomSource random = RandomSource.create(12345L);
        int sum = 0;
        int samples = 2000;
        for (int i = 0; i < samples; i++) {
            sum += OreFrequencyCount.scaleCount(3, 0.1, random);
        }
        double mean = sum / (double)samples;
        assertTrue(mean > 0.22 && mean < 0.38, "Expected mean near 0.3, got " + mean);
    }

    @Test
    void scalesStructureFrequencyWithClampingAndExactDefault() {
        assertEquals(0.2, ConfigConfiguration.structureFrequencyScale(-10.0), 1.0E-9);
        assertEquals(0.2, ConfigConfiguration.structureFrequencyScale(0.0), 1.0E-9);
        assertEquals(1.0, ConfigConfiguration.structureFrequencyScale(15.0), 0.0);
        assertEquals(2.0, ConfigConfiguration.structureFrequencyScale(30.0), 1.0E-9);
        assertEquals(2.0, ConfigConfiguration.structureFrequencyScale(100.0), 1.0E-9);
    }

    @Test
    void structureFrequencyFilterThresholdMatchesVanillaAtDefault() {
        assertEquals(1.0F / 50, StructureFrequencyFilter.threshold(50, 1.0), 0.0F);
        assertEquals(0.2F / 50, StructureFrequencyFilter.threshold(50, 0.2), 1.0E-7F);
        assertEquals(1.0F, StructureFrequencyFilter.threshold(2, 2.0), 0.0F);
        assertEquals(0.0F, StructureFrequencyFilter.threshold(0, 1.0), 0.0F);
    }

    @Test
    void configurableRandomSpreadPreservesInvariantsAndMonotonicDensity() {
        int[][] pairs = {
            {1, 0}, {2, 0}, {2, 1}, {3, 1}, {3, 2},
            {12, 2}, {13, 2}, {22, 8}, {32, 16}, {34, 8}
        };
        double[] settings = {0.0, 5.0, 10.0, 15.0, 22.5, 30.0};

        for (int[] pair : pairs) {
            int baseSpacing = pair[0];
            int baseSeparation = pair[1];
            ConfigurableRandomSpreadPlacement.ScaledParams exact =
                ConfigurableRandomSpreadPlacement.scale(baseSpacing, baseSeparation, 1.0F, 1.0);
            assertEquals(baseSpacing, exact.spacing());
            assertEquals(baseSeparation, exact.separation());
            assertEquals(1.0F, exact.frequency());

            double prevDensity = 0.0;
            for (double setting : settings) {
                double scale = ConfigConfiguration.structureFrequencyScale(setting);
                ConfigurableRandomSpreadPlacement.ScaledParams scaled =
                    ConfigurableRandomSpreadPlacement.scale(baseSpacing, baseSeparation, 1.0F, scale);
                assertTrue(scaled.spacing() >= 1, () -> "spacing < 1 for " + baseSpacing + "/" + baseSeparation + " @" + setting);
                assertTrue(scaled.separation() >= 0 && scaled.separation() < scaled.spacing(),
                    () -> "invalid separation " + scaled.separation() + " for spacing " + scaled.spacing() + " @" + setting);
                assertTrue(scaled.frequency() >= 0.01F && scaled.frequency() <= 1.0F,
                    () -> "invalid frequency " + scaled.frequency() + " @" + setting);

                double previous = prevDensity;
                double density = scaled.frequency() / (double)(scaled.spacing() * scaled.spacing());
                assertTrue(density + 1.0E-9 >= previous,
                    () -> "density dropped for " + baseSpacing + "/" + baseSeparation + " @" + setting + ": " + density + " < " + previous);
                prevDensity = density;
            }
        }
    }
}
