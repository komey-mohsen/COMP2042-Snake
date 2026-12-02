package com.comp2042;

/**
 * Identifies a leaderboard category by its round settings.
 * @param difficulty Difficulty code
 * @param powerUps Whether power-ups are enabled
 * @param width Board columns
 * @param height Board rows
 */
public record ScoreMode(char difficulty, boolean powerUps, int width, int height) {
    /**
     * Validates the category before it is used as a leaderboard key.
     * @param difficulty uppercase E, N, or H
     * @param powerUps whether power-ups are enabled
     * @param width board columns
     * @param height board rows
     * @throws IllegalArgumentException if the board or difficulty is invalid
     */
    public ScoreMode {
        BoardCells.validateGameSize(width, height);
        if (difficulty != 'E' && difficulty != 'N' && difficulty != 'H') {
            throw new IllegalArgumentException("Difficulty must be E, N or H");
        }
    }
}
