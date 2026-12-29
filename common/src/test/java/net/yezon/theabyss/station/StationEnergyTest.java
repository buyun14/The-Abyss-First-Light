package net.yezon.theabyss.station;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class StationEnergyTest {
    @Test
    void stackLimitsDistinguishDamageableAndStackableEnergy() {
        assertEquals(1, StationEnergy.maxStackSize(true, 1));
        assertEquals(1, StationEnergy.maxStackSize(true, 64));
        assertEquals(64, StationEnergy.maxStackSize(false, 64));
        assertEquals(16, StationEnergy.maxStackSize(false, 16));
    }

    @Test
    void canInsertBlocksStackingDamageableAndAllowsStackingIdenticalNonDamageable() {
        // Rejected when unaccepted or incoming empty
        assertFalse(StationEnergy.canInsert(true, false, 0, 64, false, false, false, false));
        assertFalse(StationEnergy.canInsert(true, false, 0, 64, true, false, false, true));
        // Accepted into empty slot
        assertTrue(StationEnergy.canInsert(true, false, 0, 1, false, true, false, true));
        assertTrue(StationEnergy.canInsert(true, false, 0, 64, false, false, false, true));
        // Reject second damageable item
        assertFalse(StationEnergy.canInsert(false, true, 1, 1, false, true, true, true));
        // Allow stacking identical non-damageable items up to max
        assertTrue(StationEnergy.canInsert(false, false, 1, 64, false, false, true, true));
        assertFalse(StationEnergy.canInsert(false, false, 64, 64, false, false, true, true));
        // Reject mismatched non-damageable items
        assertFalse(StationEnergy.canInsert(false, false, 1, 64, false, false, false, true));
    }

    @Test
    void isAvailableChecksMatchesCountAndDurability() {
        assertFalse(StationEnergy.isAvailable(false, false, 4, 0, 0));
        assertTrue(StationEnergy.isAvailable(true, false, 1, 0, 0));
        assertTrue(StationEnergy.isAvailable(true, false, 64, 0, 0));
        assertFalse(StationEnergy.isAvailable(true, false, 0, 0, 0));

        assertTrue(StationEnergy.isAvailable(true, true, 1, 0, 100));
        assertTrue(StationEnergy.isAvailable(true, true, 1, 99, 100));
        assertFalse(StationEnergy.isAvailable(true, true, 2, 0, 100));
        assertFalse(StationEnergy.isAvailable(true, true, 1, 100, 100));
        assertFalse(StationEnergy.isAvailable(true, true, 1, 0, 0));
    }

    @Test
    void planConsumptionShrinksAndHandlesRemainders() {
        assertEquals(new StationEnergy.ConsumptionPlan(0, false, false), StationEnergy.planConsumption(0, true));
        assertEquals(new StationEnergy.ConsumptionPlan(0, false, false), StationEnergy.planConsumption(1, false));
        assertEquals(new StationEnergy.ConsumptionPlan(0, true, false), StationEnergy.planConsumption(1, true));
        assertEquals(new StationEnergy.ConsumptionPlan(2, false, false), StationEnergy.planConsumption(3, false));
        assertEquals(new StationEnergy.ConsumptionPlan(2, false, true), StationEnergy.planConsumption(3, true));
    }

    @Test
    void leftAndUsesLeftReportDurabilityOrCount() {
        assertEquals(0.0F, StationEnergy.leftFraction(false, false, true, 10, 100, 1, 1));
        assertEquals(0, StationEnergy.usesLeftCount(false, false, true, 10, 100, 1));
        assertEquals(0.0F, StationEnergy.leftFraction(true, true, false, 0, 0, 0, 64));
        assertEquals(0, StationEnergy.usesLeftCount(true, true, false, 0, 0, 0));

        assertEquals(0.75F, StationEnergy.leftFraction(true, false, true, 25, 100, 1, 1), 1.0E-5F);
        assertEquals(75, StationEnergy.usesLeftCount(true, false, true, 25, 100, 1));
        assertEquals(0.25F, StationEnergy.leftFraction(true, false, false, 0, 0, 16, 64), 1.0E-5F);
        assertEquals(16, StationEnergy.usesLeftCount(true, false, false, 0, 0, 16));
    }

    @Test
    void pickRecipePrefersEnergyMatchAndFallsBackToInputMatch() {
        record FakeRecipe(String input, String energy, String out) {
        }
        List<FakeRecipe> recipes = List.of(
            new FakeRecipe("ore", "loran_energy", "normal"),
            new FakeRecipe("ore", "alt_energy", "alt"),
            new FakeRecipe("other", "loran_energy", "other")
        );

        assertEquals("alt", StationRecipes.pickRecipe(recipes, r -> r.input.equals("ore"), r -> r.energy.equals("alt_energy"), true).out);
        assertEquals("normal", StationRecipes.pickRecipe(recipes, r -> r.input.equals("ore"), r -> r.energy.equals("missing"), true).out);
        assertEquals("normal", StationRecipes.pickRecipe(recipes, r -> r.input.equals("ore"), r -> r.energy.equals("alt_energy"), false).out);
        assertNull(StationRecipes.pickRecipe(recipes, r -> r.input.equals("none"), r -> true, true));
    }
}
