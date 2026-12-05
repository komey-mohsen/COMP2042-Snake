package com.comp2042;

import java.util.HashMap;
import java.util.Map;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/** Keeps the best medal for each campaign level. */
final class CampaignMedals {
    /** Medals in ascending rank. */
    enum Medal {
        /** The level has yet to be cleared. */
        NONE("Uncleared"),
        /** Awarded for clearing the level. */
        BRONZE("Bronze"),
        /** Awarded for a clear with at least a three-coin combo. */
        SILVER("Silver"),
        /** Awarded for a clear with a five-coin combo. */
        GOLD("Gold");

        private final String label;

        Medal(String label) { this.label = label; }

        @Override public String toString() { return label; }
    }

    /**
     * The medal earned on this attempt and the best one earned on the level.
     * @param earned medal for this clear
     * @param best highest medal recorded
     * @param saved whether the best medal was saved
     */
    record Result(Medal earned, Medal best, boolean saved) { }

    private final Preferences preferences;
    private final Map<Integer, Medal> sessionBests = new HashMap<>();

    /**
     * Uses the supplied preferences to read and save medals.
     * @param preferences local storage, or null for session-only tracking
     */
    CampaignMedals(Preferences preferences) {
        this.preferences = preferences;
    }

    /** {@return the campaign progress store for the current user} */
    static CampaignMedals local() {
        try {
            return new CampaignMedals(Preferences.userNodeForPackage(CampaignMedals.class).node("campaign"));
        } catch (SecurityException unavailable) {
            return new CampaignMedals(null);
        }
    }

    /**
     * Checks the medals earned this session and the ones saved on this computer.
     * @param level campaign arena to look up
     * @return best medal for the arena
     */
    Medal bestFor(Level level) {
        Medal best = sessionBests.getOrDefault(level.number(), Medal.NONE);
        if (preferences == null) return best;
        try {
            for (Medal medal : Medal.values()) {
                if (medal.compareTo(best) > 0 && preferences.getBoolean(key(level, medal), false)) best = medal;
            }
        } catch (SecurityException | IllegalStateException unavailable) {
            // Keep showing medals earned this session if loading fails.
        }
        return best;
    }

    /**
     * Awards a medal for clearing the level and tries to save the best result.
     * @param level completed arena
     * @param bestCombo highest combo multiplier reached during the attempt
     * @return earned medal, best medal, and save status
     */
    Result recordClear(Level level, int bestCombo) {
        Medal earned = bestCombo >= 5 ? Medal.GOLD : bestCombo >= 3 ? Medal.SILVER : Medal.BRONZE;
        Medal previous = bestFor(level);
        Medal best = earned.compareTo(previous) > 0 ? earned : previous;
        sessionBests.put(level.number(), best);
        return new Result(earned, best, save(level, best));
    }

    private boolean save(Level level, Medal medal) {
        if (preferences == null) return false;
        try {
            // Give each rank its own key so a lower medal can't overwrite a higher one.
            preferences.putBoolean(key(level, medal), true);
            preferences.flush();
            return true;
        } catch (BackingStoreException | SecurityException | IllegalStateException unavailable) {
            return false;
        }
    }

    private static String key(Level level, Medal medal) {
        return "level-" + level.number() + "-" + medal.name();
    }
}
