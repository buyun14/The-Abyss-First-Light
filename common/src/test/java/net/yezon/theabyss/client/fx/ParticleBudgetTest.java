package net.yezon.theabyss.client.fx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ParticleBudgetTest {
    @Test
    void leavesTargetsAndRatesUnchangedWhenDisabled() {
        assertEquals(400, ParticleBudget.scaleTarget(400, false));
        assertEquals(10, ParticleBudget.scalePerTick(10, false));
        assertEquals(1.0F, ParticleBudget.scaleFactor(false));
        for (int i = 0; i < 20; i++) {
            assertTrue(ParticleBudget.shouldKeep(i, 4, false));
            assertTrue(ParticleBudget.shouldKeep(i, 3, false));
        }
    }

    @Test
    void reducesTargetsAndRatesWhenEnabled() {
        assertEquals(100, ParticleBudget.scaleTarget(400, true));
        assertEquals(1, ParticleBudget.scaleTarget(2, true));
        assertEquals(0, ParticleBudget.scaleTarget(0, true));
        assertEquals(2, ParticleBudget.scalePerTick(10, true));
        assertEquals(1, ParticleBudget.scalePerTick(1, true));
        assertEquals(0.25F, ParticleBudget.scaleFactor(true));
    }

    @Test
    void keepsExpectedStrideRatioWhenEnabled() {
        int kept4 = 0;
        int kept3 = 0;
        for (int i = 0; i < 120; i++) {
            if (ParticleBudget.shouldKeep(i, 4, true)) {
                kept4++;
            }
            if (ParticleBudget.shouldKeep(i, 3, true)) {
                kept3++;
            }
        }
        assertEquals(30, kept4);
        assertEquals(40, kept3);
        assertTrue(ParticleBudget.shouldKeep(5, 1, true));
    }
}
