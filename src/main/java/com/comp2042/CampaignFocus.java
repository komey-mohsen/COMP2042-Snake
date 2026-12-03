package com.comp2042;

/** A one-use campaign slowdown measured in movement steps. */
final class CampaignFocus {
    private static final int STEPS = 8;
    private static final double SLOW_RATE = 0.5;
    private boolean used;
    private int stepsRemaining;

    /** Starts an attempt with a ready charge. */
    CampaignFocus() { }

    /**
     * Starts focus if the charge is still available.
     * @return whether the slowdown just started
     */
    boolean activate() {
        if (used) return false;
        used = true;
        stepsRemaining = STEPS;
        return true;
    }

    /**
     * Consumes one active movement step.
     * @return whether the movement rate should return to normal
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

    /** Replenishes the charge and clears any remaining slowdown. */
    void reset() {
        used = false;
        stepsRemaining = 0;
    }
}
