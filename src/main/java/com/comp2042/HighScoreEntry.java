package com.comp2042;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Stores the result of a recorded round.
 * @param id Unique record identifier
 * @param mode Leaderboard category
 * @param points Final point total
 * @param bestCombo Best combo multiplier
 * @param recordedAt Time the round was recorded
 */
public record HighScoreEntry(UUID id, ScoreMode mode, int points, int bestCombo, Instant recordedAt) {
    /**
     * Validates the data for a completed round.
     * @param id unique record identifier
     * @param mode category of the round
     * @param points positive score
     * @param bestCombo highest multiplier reached
     * @param recordedAt time of recording
     * @throws IllegalArgumentException if points or the multiplier is out of range
     */
    public HighScoreEntry {
        Objects.requireNonNull(id);
        Objects.requireNonNull(mode);
        Objects.requireNonNull(recordedAt);
        if (points <= 0 || bestCombo < 1 || bestCombo > ComboScoring.MAX_MULTIPLIER) {
            throw new IllegalArgumentException("Invalid high score or combo");
        }
    }
}
