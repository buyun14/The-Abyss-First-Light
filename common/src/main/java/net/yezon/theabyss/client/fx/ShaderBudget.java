package net.yezon.theabyss.client.fx;

import java.util.Set;
import net.minecraft.resources.Identifier;

public final class ShaderBudget {
    private static final Set<Identifier> DECORATIVE_EFFECTS = Set.of(
        ScreenFx.FOG_EFFECT,
        ScreenFx.LIGHT_ENGINE_EFFECT,
        MagicLights.EFFECT,
        ScreenFx.ABYSS_GRADE_EFFECT,
        ScreenFx.RIFT_EFFECT,
        ScreenFx.PRESENCE_EFFECT,
        ScreenFx.RING_FX_EFFECT,
        ScreenFx.IMPACT_EFFECT
    );

    private ShaderBudget() {
    }

    public static boolean allowAmbientPostShader(boolean reducedShaders) {
        return !reducedShaders;
    }

    public static boolean suppressAmbientShaders(boolean reducedShaders, boolean externalCamera) {
        return reducedShaders || externalCamera;
    }

    public static boolean allowEffect(boolean reducedShaders, boolean configured) {
        return !reducedShaders && configured;
    }

    public static boolean allowPostEffect(Identifier effect, boolean reducedShaders) {
        if (!reducedShaders) {
            return true;
        }
        return !DECORATIVE_EFFECTS.contains(effect);
    }
}
