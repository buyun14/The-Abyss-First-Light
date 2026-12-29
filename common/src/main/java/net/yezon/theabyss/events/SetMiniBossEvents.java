package net.yezon.theabyss.events;

import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.TeamColor;
import org.jspecify.annotations.Nullable;

public class SetMiniBossEvents {
    public static final String TEAM_NAME = "AbyssMiniBosses";

    public static void execute(LevelAccessor world, double x, double y, double z) {
        execute(world, null);
    }

    public static void execute(LevelAccessor world, @Nullable Entity entity) {
        ServerLevel level = world instanceof ServerLevel sl
            ? sl
            : world instanceof ServerLevelAccessor sla ? sla.getLevel() : null;
        if (level == null) {
            return;
        }
        Scoreboard scoreboard = level.getScoreboard();
        PlayerTeam team = ensureTeam(scoreboard);
        if (entity != null) {
            joinIfUnassigned(scoreboard, team, entity.getScoreboardName());
        }
    }

    static PlayerTeam ensureTeam(Scoreboard scoreboard) {
        PlayerTeam team = scoreboard.getPlayerTeam(TEAM_NAME);
        if (team == null) {
            team = scoreboard.addPlayerTeam(TEAM_NAME);
            team.setColor(Optional.of(TeamColor.DARK_AQUA));
        }
        return team;
    }

    static boolean joinIfUnassigned(Scoreboard scoreboard, PlayerTeam team, String entry) {
        if (scoreboard.getPlayersTeam(entry) != null) {
            return false;
        }
        scoreboard.addPlayerToTeam(entry, team);
        return true;
    }
}
