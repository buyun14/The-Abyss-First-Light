package net.yezon.theabyss.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.TeamColor;
import org.junit.jupiter.api.Test;

class SetMiniBossEventsTest {
    @Test
    void ensureTeamCreatesDarkAquaTeamWithoutOverwritingExistingColor() {
        Scoreboard scoreboard = new Scoreboard();
        PlayerTeam created = SetMiniBossEvents.ensureTeam(scoreboard);
        assertEquals(SetMiniBossEvents.TEAM_NAME, created.getName());
        assertEquals(Optional.of(TeamColor.DARK_AQUA), created.getColor());

        created.setColor(Optional.of(TeamColor.GOLD));
        PlayerTeam existing = SetMiniBossEvents.ensureTeam(scoreboard);
        assertSame(created, existing);
        assertEquals(Optional.of(TeamColor.GOLD), existing.getColor());
    }

    @Test
    void joinIfUnassignedAssignsOnlyUnassignedEntryAndPreservesExistingTeams() {
        Scoreboard scoreboard = new Scoreboard();
        PlayerTeam miniBossTeam = SetMiniBossEvents.ensureTeam(scoreboard);
        PlayerTeam customTeam = scoreboard.addPlayerTeam("CustomBossTeam");
        String elderEntry = "00000000-0000-0000-0000-000000000001";
        String assignedEntry = "00000000-0000-0000-0000-000000000002";
        String unrelatedEntry = "00000000-0000-0000-0000-000000000003";
        scoreboard.addPlayerToTeam(assignedEntry, customTeam);

        assertTrue(SetMiniBossEvents.joinIfUnassigned(scoreboard, miniBossTeam, elderEntry));
        assertSame(miniBossTeam, scoreboard.getPlayersTeam(elderEntry));

        assertFalse(SetMiniBossEvents.joinIfUnassigned(scoreboard, miniBossTeam, assignedEntry));
        assertSame(customTeam, scoreboard.getPlayersTeam(assignedEntry));

        assertNull(scoreboard.getPlayersTeam(unrelatedEntry));
    }
}
