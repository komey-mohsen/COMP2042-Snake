package com.comp2042;

import java.util.UUID;
import java.util.prefs.Preferences;
import org.junit.jupiter.api.Test;

import static com.comp2042.CampaignMedals.Medal.*;
import static org.junit.jupiter.api.Assertions.*;

class CampaignMedalsTest {
    @Test
    void awardsMedalsAtTheComboThresholdsAndKeepsTheBest() {
        var medals = new CampaignMedals(null);
        Level level = Level.ALL.get(0);
        assertEquals(NONE, medals.bestFor(level));
        assertEquals(BRONZE, medals.recordClear(level, 2).earned());
        assertEquals(SILVER, medals.recordClear(level, 3).earned());
        assertEquals(SILVER, medals.recordClear(level, 4).earned());
        assertEquals(GOLD, medals.recordClear(level, 5).earned());
        var replay = medals.recordClear(level, 1);
        assertEquals(BRONZE, replay.earned());
        assertEquals(GOLD, replay.best());
        assertFalse(replay.saved());
        assertEquals(NONE, medals.bestFor(Level.ALL.get(1)));
    }

    @Test
    void savedProgressCanBeReadByANewStoreAndALowerReplayDoesNotReplaceIt() throws Exception {
        Preferences parent = Preferences.userRoot();
        Preferences temporary = parent.node("comp2042-medal-test-" + UUID.randomUUID());
        try {
            Level garden = Level.ALL.get(0);
            Level ocean = Level.ALL.get(1);
            var medals = new CampaignMedals(temporary);
            assertTrue(medals.recordClear(garden, 5).saved());
            assertTrue(medals.recordClear(ocean, 3).saved());
            temporary.sync();
            var reopened = new CampaignMedals(temporary);
            assertEquals(GOLD, reopened.bestFor(garden));
            assertEquals(SILVER, reopened.bestFor(ocean));
            assertEquals(GOLD, reopened.recordClear(garden, 1).best());
        } finally {
            temporary.removeNode();
            parent.flush();
        }
    }
}
