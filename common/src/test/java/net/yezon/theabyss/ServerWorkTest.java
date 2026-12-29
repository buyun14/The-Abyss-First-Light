package net.yezon.theabyss;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import net.yezon.theabyss.platform.event.AbyssEventBus;
import net.yezon.theabyss.platform.event.server.ServerStoppedEvent;
import net.yezon.theabyss.platform.event.server.ServerStoppingEvent;
import net.yezon.theabyss.platform.event.tick.ServerTickEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ServerWorkTest {
    private final List<Integer> ran = new ArrayList<>();

    @BeforeAll
    static void register() {
        AbyssEventBus.register(TheabyssMod.class);
    }

    @BeforeEach
    void start() {
        // The queue only compares server identity. No game world is required.
        TheabyssMod.startServerWork(null);
    }

    @AfterEach
    void stop() {
        AbyssEventBus.post(new ServerStoppedEvent());
    }

    private void tick() {
        AbyssEventBus.post(new ServerTickEvent.Post(null));
    }

    @Test
    void preservesTimingAndDefersNestedWork() {
        TheabyssMod.queueServerWork(0, () -> {
            ran.add(0);
            TheabyssMod.queueServerWork(1, () -> ran.add(3));
        });
        TheabyssMod.queueServerWork(1, () -> ran.add(1));
        TheabyssMod.queueServerWork(2, () -> ran.add(2));
        tick();
        assertEquals(List.of(0, 1), ran);
        tick();
        tick();
        assertEquals(List.of(0, 1, 2, 3), ran);
    }

    @Test
    void dropsPendingAndLateWorkAcrossRestart() {
        TheabyssMod.queueServerWork(2, () -> ran.add(1));
        tick();
        AbyssEventBus.post(new ServerStoppingEvent(null));
        TheabyssMod.queueServerWork(1, () -> ran.add(2));
        tick();
        stop();
        TheabyssMod.queueServerWork(1, () -> ran.add(3));
        start();
        TheabyssMod.queueServerWork(1, () -> ran.add(4));
        tick();
        assertEquals(List.of(4), ran);
    }

    @Test
    void stoppedEventAloneClosesQueue() {
        TheabyssMod.queueServerWork(1, () -> ran.add(1));
        stop();
        tick();
        assertEquals(List.of(), ran);
    }

    @Test
    void failedActionDoesNotSkipNextAction() {
        TheabyssMod.queueServerWork(1, () -> {
            throw new IllegalStateException("Expected test failure");
        });
        TheabyssMod.queueServerWork(1, () -> ran.add(1));
        tick();
        assertEquals(List.of(1), ran);
    }

    @Test
    void stoppingDuringDispatchCancelsRemainingActions() {
        TheabyssMod.queueServerWork(1, () -> AbyssEventBus.post(new ServerStoppingEvent(null)));
        TheabyssMod.queueServerWork(1, () -> ran.add(1));
        tick();
        assertEquals(List.of(), ran);
    }
}
