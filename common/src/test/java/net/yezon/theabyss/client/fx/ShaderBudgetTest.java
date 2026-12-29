package net.yezon.theabyss.client.fx;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ShaderBudgetTest {
    @Test
    void disablesAmbientAndDecorativeShadersWhenReducedAndRestoresWhenOff() {
        assertTrue(ShaderBudget.allowAmbientPostShader(false));
        assertFalse(ShaderBudget.allowAmbientPostShader(true));

        assertFalse(ShaderBudget.suppressAmbientShaders(false, false));
        assertTrue(ShaderBudget.suppressAmbientShaders(true, false));
        assertTrue(ShaderBudget.suppressAmbientShaders(false, true));
        assertTrue(ShaderBudget.suppressAmbientShaders(true, true));

        assertFalse(ShaderBudget.allowEffect(false, false));
        assertTrue(ShaderBudget.allowEffect(false, true));
        assertFalse(ShaderBudget.allowEffect(true, true));
        assertFalse(ShaderBudget.allowEffect(true, false));

        for (var decorative : new net.minecraft.resources.Identifier[] {
            ScreenFx.FOG_EFFECT,
            ScreenFx.LIGHT_ENGINE_EFFECT,
            MagicLights.EFFECT,
            ScreenFx.ABYSS_GRADE_EFFECT,
            ScreenFx.RIFT_EFFECT,
            ScreenFx.PRESENCE_EFFECT,
            ScreenFx.RING_FX_EFFECT,
            ScreenFx.IMPACT_EFFECT
        }) {
            assertTrue(ShaderBudget.allowPostEffect(decorative, false), () -> decorative + " should be enabled normally");
            assertFalse(ShaderBudget.allowPostEffect(decorative, true), () -> decorative + " should be disabled when reduced");
        }
    }

    @Test
    void preservesGameplayAndTransitionShadersWhenReduced() {
        for (var critical : new net.minecraft.resources.Identifier[] {
            ScreenFx.TIME_STOP_EFFECT,
            ScreenFx.ASTRAL_EFFECT,
            ScreenFx.DREAMSHIFT_EFFECT,
            ScreenFx.POCKET_FOLD_EFFECT,
            ScreenFx.RIFT_SHIFT_EFFECT,
            ScreenFx.FEAR_EFFECT,
            ScreenFx.WRAITH_EFFECT,
            ScreenFx.ECHO_VISION_EFFECT,
            ScreenFx.OVERGROWTH_EFFECT,
            ScreenFx.AFTERLIFE_EFFECT,
            ScreenFx.STORM_EFFECT
        }) {
            assertTrue(ShaderBudget.allowPostEffect(critical, false));
            assertTrue(ShaderBudget.allowPostEffect(critical, true), () -> critical + " must stay active when reduced");
        }
    }
}
