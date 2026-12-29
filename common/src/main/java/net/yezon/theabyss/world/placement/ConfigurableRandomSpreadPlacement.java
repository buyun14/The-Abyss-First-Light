package net.yezon.theabyss.world.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.yezon.theabyss.configuration.ConfigConfiguration;

public final class ConfigurableRandomSpreadPlacement extends RandomSpreadStructurePlacement {
    public static final MapCodec<RandomSpreadStructurePlacement> CODEC = RecordCodecBuilder.<ConfigurableRandomSpreadPlacement>mapCodec(
        instance -> placementCodec(instance).and(
            instance.group(
                Codec.intRange(0, 4096).fieldOf("spacing").forGetter(ConfigurableRandomSpreadPlacement::baseSpacing),
                Codec.intRange(0, 4096).fieldOf("separation").forGetter(ConfigurableRandomSpreadPlacement::baseSeparation),
                RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR).forGetter(RandomSpreadStructurePlacement::spreadType)
            )
        ).apply(instance, ConfigurableRandomSpreadPlacement::new)
    ).validate(ConfigurableRandomSpreadPlacement::validate)
        .xmap(p -> p, p -> (ConfigurableRandomSpreadPlacement)p);

    private final int baseSpacing;
    private final int baseSeparation;
    private final float baseFrequency;

    public record ScaledParams(int spacing, int separation, float frequency) {
    }

    public ConfigurableRandomSpreadPlacement(
        Vec3i locateOffset,
        FrequencyReductionMethod frequencyReductionMethod,
        float baseFrequency,
        int salt,
        Optional<ExclusionZone> exclusionZone,
        int baseSpacing,
        int baseSeparation,
        RandomSpreadType spreadType
    ) {
        this(
            locateOffset,
            frequencyReductionMethod,
            baseFrequency,
            salt,
            exclusionZone,
            baseSpacing,
            baseSeparation,
            spreadType,
            scale(baseSpacing, baseSeparation, baseFrequency, ConfigConfiguration.structureFrequencyScale())
        );
    }

    private ConfigurableRandomSpreadPlacement(
        Vec3i locateOffset,
        FrequencyReductionMethod frequencyReductionMethod,
        float baseFrequency,
        int salt,
        Optional<ExclusionZone> exclusionZone,
        int baseSpacing,
        int baseSeparation,
        RandomSpreadType spreadType,
        ScaledParams scaled
    ) {
        super(locateOffset, frequencyReductionMethod, scaled.frequency(), salt, exclusionZone, scaled.spacing(), scaled.separation(), spreadType);
        this.baseSpacing = baseSpacing;
        this.baseSeparation = baseSeparation;
        this.baseFrequency = baseFrequency;
    }

    private static DataResult<ConfigurableRandomSpreadPlacement> validate(ConfigurableRandomSpreadPlacement placement) {
        if (placement.baseSpacing <= placement.baseSeparation) {
            return DataResult.error(() -> "Spacing has to be larger than separation");
        }
        return DataResult.success(placement);
    }

    public static ScaledParams scale(int baseSpacing, int baseSeparation, float baseFrequency, double scale) {
        if (scale == 1.0) {
            return new ScaledParams(baseSpacing, baseSeparation, baseFrequency);
        }
        double linearFactor = 1.0 / Math.sqrt(Math.max(0.01, scale));
        int effSpacing = Math.max(1, (int)Math.round(baseSpacing * linearFactor));
        int effSeparation = (baseSpacing <= 1 || effSpacing <= 1)
            ? 0
            : Mth.clamp((int)Math.round(baseSeparation * (effSpacing / (double)baseSpacing)), 0, effSpacing - 1);
        double spacingDensityRatio = (baseSpacing * (double)baseSpacing) / (effSpacing * (double)effSpacing);
        float effFrequency = scale < spacingDensityRatio
            ? Mth.clamp((float)(baseFrequency * (scale / spacingDensityRatio)), 0.01F, 1.0F)
            : baseFrequency;
        return new ScaledParams(effSpacing, effSeparation, effFrequency);
    }

    public int baseSpacing() {
        return this.baseSpacing;
    }

    public int baseSeparation() {
        return this.baseSeparation;
    }

    @Override
    protected float frequency() {
        return this.baseFrequency;
    }

    @Override
    public MapCodec<RandomSpreadStructurePlacement> codec() {
        return CODEC;
    }
}
