package net.yezon.theabyss.station;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import net.yezon.theabyss.configuration.ConfigConfiguration;
import org.junit.jupiter.api.Test;

class CrystalResearchAndConfigTest {
    @Test
    void crystalResearchUsesExpectedIdsAndPerCrystalTags() {
        List<String> expectedIds = List.of("crimson", "warped", "frost", "abyss", "hollow", "ender", "caverna", "aurel");
        assertEquals(expectedIds.size(), CrystalResearch.ALL.size());
        assertEquals("theabyss:crystal_ores", CrystalResearch.CRYSTAL_ORES_TAG.location().toString());
        for (int i = 0; i < expectedIds.size(); i++) {
            String id = expectedIds.get(i);
            CrystalResearch.Crystal crystal = CrystalResearch.ALL.get(i);
            assertEquals(id, crystal.id());
            assertEquals("theabyss:crystal_research/" + id, crystal.tag().location().toString());
        }
    }

    @Test
    void crystalCutterConfigDefaultsAndClamping() {
        assertEquals(40, ConfigConfiguration.crystalCutterDuration());
        assertEquals(0.3F, ConfigConfiguration.crystalCutterSuccessChance(), 1.0E-6F);
        assertEquals(0.01F, ConfigConfiguration.crystalCutterSuccessChance(-10), 1.0E-6F);
        assertEquals(0.01F, ConfigConfiguration.crystalCutterSuccessChance(0), 1.0E-6F);
        assertEquals(0.3F, ConfigConfiguration.crystalCutterSuccessChance(30), 1.0E-6F);
        assertEquals(1.0F, ConfigConfiguration.crystalCutterSuccessChance(100), 1.0E-6F);
        assertEquals(1.0F, ConfigConfiguration.crystalCutterSuccessChance(150), 1.0E-6F);
    }
}
