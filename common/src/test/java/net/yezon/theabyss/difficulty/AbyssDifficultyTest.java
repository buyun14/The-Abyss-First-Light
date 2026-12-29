package net.yezon.theabyss.difficulty;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.yezon.theabyss.configuration.ConfigConfiguration;
import net.yezon.theabyss.configuration.ConfigConfiguration.DifficultyScope;
import org.junit.jupiter.api.Test;

class AbyssDifficultyTest {
    @Test
    void defaultsAndImmuneTagMatchExpectedIdentifiers() {
        assertEquals(DifficultyScope.ALL_ABYSS, ConfigConfiguration.difficultyScope());
        assertEquals("theabyss:difficulty_immune", AbyssDifficulty.DIFFICULTY_IMMUNE.location().toString());
    }

    @Test
    void immuneTagAlwaysExcludesEntityAcrossAllScopes() {
        for (DifficultyScope scope : DifficultyScope.values()) {
            assertFalse(AbyssDifficulty.matchesScope(true, true, true, scope));
            assertFalse(AbyssDifficulty.matchesScope(true, false, true, scope));
            assertFalse(AbyssDifficulty.matchesScope(false, true, true, scope));
            assertFalse(AbyssDifficulty.matchesScope(false, false, true, scope));
        }
    }

    @Test
    void matchesScopeRespectsAllFourModes() {
        assertTrue(AbyssDifficulty.matchesScope(true, false, false, DifficultyScope.ALL_ABYSS));
        assertTrue(AbyssDifficulty.matchesScope(false, true, false, DifficultyScope.ALL_ABYSS));
        assertFalse(AbyssDifficulty.matchesScope(false, false, false, DifficultyScope.ALL_ABYSS));

        assertTrue(AbyssDifficulty.matchesScope(true, true, false, DifficultyScope.ABYSS_MOBS_ONLY));
        assertTrue(AbyssDifficulty.matchesScope(true, false, false, DifficultyScope.ABYSS_MOBS_ONLY));
        assertFalse(AbyssDifficulty.matchesScope(false, true, false, DifficultyScope.ABYSS_MOBS_ONLY));

        assertTrue(AbyssDifficulty.matchesScope(true, true, false, DifficultyScope.ABYSS_DIMENSIONS_ONLY));
        assertTrue(AbyssDifficulty.matchesScope(false, true, false, DifficultyScope.ABYSS_DIMENSIONS_ONLY));
        assertFalse(AbyssDifficulty.matchesScope(true, false, false, DifficultyScope.ABYSS_DIMENSIONS_ONLY));

        assertTrue(AbyssDifficulty.matchesScope(true, true, false, DifficultyScope.ABYSS_MOBS_IN_ABYSS_DIMENSIONS));
        assertFalse(AbyssDifficulty.matchesScope(true, false, false, DifficultyScope.ABYSS_MOBS_IN_ABYSS_DIMENSIONS));
        assertFalse(AbyssDifficulty.matchesScope(false, true, false, DifficultyScope.ABYSS_MOBS_IN_ABYSS_DIMENSIONS));
    }
}
