package net.yezon.theabyss.client.fx;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.yezon.theabyss.configuration.ConfigConfiguration;

public final class ParticleBudget {
    private ParticleBudget() {
    }

    public static int scaleTarget(int baseTarget, boolean reduced) {
        if (!reduced) {
            return baseTarget;
        }
        return baseTarget <= 0 ? 0 : Math.max(1, baseTarget / 4);
    }

    public static int scalePerTick(int basePerTick, boolean reduced) {
        if (!reduced) {
            return basePerTick;
        }
        return basePerTick <= 0 ? 0 : Math.max(1, basePerTick / 4);
    }

    public static float scaleFactor(boolean reduced) {
        return reduced ? 0.25F : 1.0F;
    }

    public static boolean shouldKeep(int sequenceIndex, int keepEvery, boolean reduced) {
        if (!reduced || keepEvery <= 1) {
            return true;
        }
        return Math.floorMod(sequenceIndex, keepEvery) == 0;
    }

    public static <T extends ParticleOptions> ParticleProvider<T> throttle(ParticleProvider<T> delegate, int keepEvery) {
        if (keepEvery <= 1) {
            return delegate;
        }
        AtomicInteger counter = new AtomicInteger();
        return (options, level, x, y, z, xd, yd, zd, random) -> {
            if (!shouldKeep(counter.getAndIncrement(), keepEvery, ConfigConfiguration.reducedParticles())) {
                return null;
            }
            return delegate.createParticle(options, level, x, y, z, xd, yd, zd, random);
        };
    }
}
