package com.comp2042;

/** Gives the player eight moves at half speed, once per campaign attempt. */
final class CampaignFocus {
    private static final int STEPS = 8;
    private static final double SLOW_RATE = 0.5;
    private boolean used;
    private int stepsRemaining;

    /** Starts with one Focus charge. */
    CampaignFocus() { }

    /**
     * Uses the charge to start the slowdown.
     * @return true if the charge was available
     */
    boolean activate() {
        if (used) return false;
        used = true;
        stepsRemaining = STEPS;
        return true;
    }

    /**
     * Counts one move while Focus is active.
     * @return true when the last slowed move is complete
     */
    boolean stepCompleted() {
        if (stepsRemaining == 0) return false;
        stepsRemaining--;
        return stepsRemaining == 0;
    }

    /** {@return movement rate multiplier for the current state} */
    double rateFactor() { return stepsRemaining > 0 ? SLOW_RATE : 1.0; }

    /** {@return remaining slowed steps} */
    int stepsRemaining() { return stepsRemaining; }

    /** {@return whether the charge has already been used this attempt} */
    boolean used() { return used; }

    /** Restores the charge for the next attempt. */
    void reset() {
        used = false;
        stepsRemaining = 0;
    }
}
