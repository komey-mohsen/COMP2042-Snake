package com.comp2042;

/** Testable mapping of the twelve random outcomes to existing coin types. */
public enum CoinType {
    /** Standard collectible with no temporary effect. */
    NORMAL(5),
    /** Collectible worth three times the standard base value. */
    GOLD(15),
    /** Increases movement speed until the next coin. */
    RAINBOW(5),
    /** Enables edge wrapping until the next coin. */
    BLUE(5),
    /** Adds obstacles that remain until the next restart. */
    SILVER(5);

    private final int points;

    CoinType(int points) {
        this.points = points;
    }

    /**
     * Returns the score value associated with the variant.
     * @return points before any combo multiplier
     */
    int points() {
        return points;
    }

    /**
     * Creates the selected variant in a free cell.
     * @param game round supplying the board dimensions
     * @param snake snake occupying the board
     * @param obstacle current obstacles
     * @return a collectible matching this type
     */
    Coin spawn(Game game, Snake snake, Obstacle obstacle) {
        int width = game.getWidth();
        int height = game.getHeight();
        return switch (this) {
            case NORMAL -> new Coin(width, height, snake, obstacle);
            case GOLD -> new GoldCoin(width, height, snake, obstacle);
            case RAINBOW -> new RainbowCoin(width, height, snake, obstacle);
            case BLUE -> new BlueCoin(width, height, snake, obstacle);
            case SILVER -> new SilverCoin(width, height, snake, obstacle);
        };
    }

    /**
     * Maps a random roll to an available coin variant.
     * @param roll random outcome from zero through eleven
     * @param powerUps whether special coins can spawn
     * @param hasObstacles whether silver is suppressed by existing obstacles
     * @return coin type selected by the roll
     * @throws IllegalArgumentException if the roll is out of range
     */
    public static CoinType fromRoll(int roll, boolean powerUps, boolean hasObstacles) {
        if (roll < 0 || roll >= 12) throw new IllegalArgumentException("Coin roll must be between 0 and 11");
        if (!powerUps) return NORMAL;
        return switch (roll) {
            case 1 -> GOLD;
            case 2 -> RAINBOW;
            case 3 -> BLUE;
            case 4 -> hasObstacles ? NORMAL : SILVER;
            default -> NORMAL;
        };
    }
}
