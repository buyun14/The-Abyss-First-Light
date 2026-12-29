package net.yezon.theabyss.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import net.yezon.theabyss.compat.ObscureSkillsCompat.CastResult;
import net.yezon.theabyss.compat.ObscureSkillsCompat.FilterState;
import org.junit.jupiter.api.Test;

class ObscureSkillsCompatTest {
    @Test
    void installFilterMarksFilteredOnlyAfterSuccessAndLogsOnce() {
        FilterState state = new FilterState();
        AtomicInteger warnings = new AtomicInteger();

        assertFalse(ObscureSkillsCompat.installFilter(state, () -> {
            throw new IllegalStateException("api unavailable");
        }, warnings::incrementAndGet));
        assertFalse(state.filtered);
        assertEquals(1, warnings.get());

        // Second failure does not spam warning
        assertFalse(ObscureSkillsCompat.installFilter(state, () -> {
            throw new IllegalStateException("still unavailable");
        }, warnings::incrementAndGet));
        assertFalse(state.filtered);
        assertEquals(1, warnings.get());

        // Subsequent success marks filtered
        assertTrue(ObscureSkillsCompat.installFilter(state, () -> {
        }, warnings::incrementAndGet));
        assertTrue(state.filtered);

        // Once filtered, subsequent calls short-circuit
        AtomicInteger calls = new AtomicInteger();
        assertTrue(ObscureSkillsCompat.installFilter(state, calls::incrementAndGet, warnings::incrementAndGet));
        assertEquals(0, calls.get());
    }

    @Test
    void invokeCastDistinguishesStatesAndRearmsFailureNotificationOnSuccess() {
        assertEquals(CastResult.NOT_SELECTED, ObscureSkillsCompat.invokeCast(-1, () -> {
            throw new AssertionError("must not invoke when unselected");
        }, () -> {
        }, e -> {
            throw new AssertionError("must not fail when unselected");
        }));

        UUID playerId = UUID.randomUUID();
        Set<UUID> warned = new HashSet<>();
        AtomicInteger notices = new AtomicInteger();

        CastResult fail1 = ObscureSkillsCompat.invokeCast(0, () -> {
            throw new RuntimeException("boom");
        }, () -> warned.remove(playerId), e -> {
            if (warned.add(playerId)) {
                notices.incrementAndGet();
            }
        });
        assertEquals(CastResult.CAST_FAILED, fail1);
        assertEquals(1, notices.get());

        CastResult fail2 = ObscureSkillsCompat.invokeCast(0, () -> {
            throw new RuntimeException("boom again");
        }, () -> warned.remove(playerId), e -> {
            if (warned.add(playerId)) {
                notices.incrementAndGet();
            }
        });
        assertEquals(CastResult.CAST_FAILED, fail2);
        assertEquals(1, notices.get());

        CastResult ok = ObscureSkillsCompat.invokeCast(0, () -> {
        }, () -> warned.remove(playerId), e -> {
        });
        assertEquals(CastResult.CAST_SUCCEEDED, ok);

        CastResult fail3 = ObscureSkillsCompat.invokeCast(0, () -> {
            throw new RuntimeException("boom after recovery");
        }, () -> warned.remove(playerId), e -> {
            if (warned.add(playerId)) {
                notices.incrementAndGet();
            }
        });
        assertEquals(CastResult.CAST_FAILED, fail3);
        assertEquals(2, notices.get());
    }
}
