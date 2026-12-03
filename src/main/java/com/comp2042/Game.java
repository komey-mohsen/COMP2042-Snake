package com.comp2042;

import javafx.scene.paint.Color;

/** Stores round rules, coin progress, and points for classic or campaign play. */
public class Game {
    private Color color = Color.web("feffe4");
    private int width;
    private int height;
    private int score;
    private int maxScore;
    private double multiplier;
    private int scorePoints;
    private double speed;
    private boolean powerUp;
    private boolean noBorder;
    private final char difficulty;
    private final ComboScoring combo;
    private Level level;

    /**
     * Creates a campaign round using the given level rules.
     * @param level Campaign level to play
     */
    public Game(Level level) {
        this(Level.SIZE, Level.SIZE, false, 'N');
        this.level = java.util.Objects.requireNonNull(level);
        speed = level.speed();
        maxScore = level.target();
        noBorder = level.wraps();
    }

    /**
     * Returns the campaign level for this round.
     * @return The selected level, or null for classic play
     */
    public Level getLevel() { return level; }
    /**
     * Returns progress measured in coins.
     * @return Number of collected coins
     */
    public int getCollected() { return score; }

    /**
     * Creates a classic round with the requested board and options.
     * @param x Board columns
     * @param y Board rows
     * @param powerUp Whether power-ups are enabled
     * @param difficulty Difficulty code
     */
    public Game(int x, int y, boolean powerUp, char difficulty) {
        this(x, y, powerUp, difficulty, new ComboScoring());
    }

    /**
     * Creates a classic round with a supplied combo tracker.
     * @param x board columns
     * @param y board rows
     * @param powerUp whether to enable power-ups
     * @param difficulty uppercase E, N, or H
     * @param combo clock and scoring state used for awards
     */
    Game(int x, int y, boolean powerUp, char difficulty, ComboScoring combo) {
        int cells = BoardCells.validateGameSize(x, y);
        this.difficulty = difficulty;
        this.combo = java.util.Objects.requireNonNull(combo);
        if (difficulty == 'E') {
            speed = 8.5;
            noBorder = true;
        } else if (difficulty == 'N') {
            speed = 8.5;
            noBorder = false;
        } else if (difficulty == 'H') {
            speed = 13;
            noBorder = false;
        } else {
            throw new IllegalArgumentException("Difficulty must be E, N or H");
        }
        this.powerUp = powerUp;
        width = x;
        height = y;
        maxScore = cells - 2;
        if (height > 50) {
            multiplier = 10;
        } else {
            multiplier = 20;
        }
    }

    /**
     * Checks whether the round has reached its current coin target.
     * @return Whether the round target has been met
     */
    public boolean gameWon() {
        return score >= maxScore;
    }

    /** Increments the collected coin count. */
    public void incScore() {
        score++;
    }

    /**
     * Adjusts the target after adding obstacles.
     * @param num Number of cells occupied by the added obstacles
     */
    public void decMaxScore(int num) {
        if (num < 0) throw new IllegalArgumentException("Obstacle count cannot be negative");
        this.maxScore = Math.max(0, maxScore - num);
    }

    /**
     * Returns the logical board width.
     * @return Number of columns
     */
    public int getWidth() {
        return width;
    }

    /**
     * Returns the logical board height.
     * @return Number of rows
     */
    public int getHeight() {
        return height;
    }

    /** Clears progress and points and restores the initial target and combo state. */
    public void resetScore() {
        score = 0;
        scorePoints = 0;
        maxScore = level == null ? width * height - 2 : level.target();
        combo.reset();
    }

    /**
     * Returns the configured game colour.
     * @return The JavaFX colour
     */
    public Color getColor() {
        return color;
    }

    /**
     * Returns the default display scale.
     * @return Pixels per cell
     */
    public double getMultiplier() {
        return multiplier;
    }

    /**
     * Adds points to the round total.
     * @param n Points to add
     */
    public void addPoints(int n) {
        scorePoints += n;
    }

    /**
     * Returns the total awarded points for this round.
     * @return Current points
     */
    public int getScorePoints() {
        return scorePoints;
    }

    /**
     * Adds a coin award after applying the current combo.
     * @param basePoints Base coin value
     * @return Points awarded after multiplying
     */
    public int awardCoin(int basePoints) {
        int earned = combo.collect(basePoints);
        scorePoints = Math.addExact(scorePoints, earned);
        return earned;
    }

    /**
     * Provides access to the round combo state.
     * @return The round scoring tracker
     */
    public ComboScoring getCombo() { return combo; }
    /**
     * Builds a category key from the current classic round settings.
     * @return Leaderboard category
     */
    public ScoreMode getScoreMode() { return new ScoreMode(difficulty, powerUp, width, height); }

    /**
     * Checks whether power-up coins are enabled.
     * @return Whether power-ups may spawn
     */
    public boolean isPowerUp() {
        return powerUp;
    }

    /**
     * Returns the configured movement speed.
     * @return Base movement ticks per second
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Checks whether the round starts with wrapped movement.
     * @return Whether the board edges wrap
     */
    public boolean isNoBorder() {
        return noBorder;
    }
}
