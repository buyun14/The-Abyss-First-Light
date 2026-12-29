package net.yezon.theabyss.possession.client;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PossessionClientTest {
    @Test
    void restoresOnlyTrackedNonPlayerCameraAfterPossessionEnds() {
        assertTrue(PossessionClient.shouldRestoreCamera(42, 42, false, false));
    }

    @Test
    void doesNotHijackExternalThirdPartyCameras() {
        assertFalse(PossessionClient.shouldRestoreCamera(-1, 99, false, false));
        assertFalse(PossessionClient.shouldRestoreCamera(42, 99, false, false));
    }

    @Test
    void doesNotRestoreWhilePossessingOrWhenAlreadyOnPlayer() {
        assertFalse(PossessionClient.shouldRestoreCamera(42, 42, true, false));
        assertFalse(PossessionClient.shouldRestoreCamera(42, 42, false, true));
    }
}
