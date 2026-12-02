package com.comp2042;

import java.time.Duration;
import java.util.Objects;
import java.util.function.LongSupplier;

/** Scores consecutive coins against a monotonic clock that advances only during active play. */
public final class ComboScoring {
    /** Upper bound on the coin award multiplier. */
    public static final int MAX_MULTIPLIER = 5;
    /** Maximum active play time between coins in the same combo. */
    public static final Duration WINDOW = Duration.ofSeconds(5);
    private final LongSupplier clock;
    private long accumulated;
    private long resumedAt;
    private long lastCoinAt;
    private boolean running;
    private boolean collected;
    private int multiplier = 1;
    private int bestMultiplier = 1;

    /** Creates a combo tracker using a monotonic clock. */
    public ComboScoring() { this(System::nanoTime); }

    /**
     * Creates a tracker with an injectable time source.
     * @param clock monotonic time source in nanoseconds
     */
    ComboScoring(LongSupplier clock) { this.clock = Objects.requireNonNull(clock); }

    /** Resumes elapsed play time from the current clock reading. */
    public void resume() {
        if (!running) { resumedAt = clock.getAsLong(); running = true; }
    }

    /** Freezes elapsed play time while the session is paused. */
    public void pause() {
        if (running) { accumulated = activeTime(); running = false; }
    }

    private long activeTime() { return accumulated + (running ? clock.getAsLong() - resumedAt : 0); }

    /**
     * Updates the multiplier and starts a new collection window.
     * @param basePoints Base coin points before multiplying
     * @return Points earned for this coin
     */
    public int collect(int basePoints) {
        if (basePoints <= 0) throw new IllegalArgumentException("Coin points must be positive");
        long now = activeTime();
        int next = collected && now - lastCoinAt < WINDOW.toNanos()
                ? Math.min(MAX_MULTIPLIER, multiplier + 1) : 1;
        int points = Math.multiplyExact(basePoints, next);
        multiplier = next;
        bestMultiplier = Math.max(bestMultiplier, multiplier);
        lastCoinAt = now;
        collected = true;
        return points;
    }

    /**
     * Measures how long the current streak remains active.
     * @return Remaining duration, or zero if inactive
     */
    public Duration remaining() {
        return Duration.ofNanos(collected ? Math.max(0, WINDOW.toNanos() - (activeTime() - lastCoinAt)) : 0);
    }

    /**
     * Returns the multiplier now available to the player.
     * @return Current multiplier, or one after expiry
     */
    public int multiplier() { return remaining().isZero() ? 1 : multiplier; }
    /**
     * Returns the best multiplier reached in the current round.
     * @return Highest multiplier reached
     */
    public int bestMultiplier() { return bestMultiplier; }

    /** Clears the combo window, multiplier, and round best. */
    public void reset() {
        accumulated = resumedAt = lastCoinAt = 0;
        running = collected = false;
        multiplier = bestMultiplier = 1;
    }
}
