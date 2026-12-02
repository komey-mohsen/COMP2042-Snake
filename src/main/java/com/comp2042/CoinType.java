package com.comp2042;

/** Testable mapping of the twelve random outcomes to existing coin types. */
public enum CoinType {
    NORMAL(5), GOLD(15), RAINBOW(5), BLUE(5), SILVER(5);

    private final int points;

    CoinType(int points) {
        this.points = points;
    }

    int points() {
        return points;
    }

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

    /** Selects a coin, suppressing silver when obstacles already exist. */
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
