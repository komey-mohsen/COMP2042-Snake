package com.comp2042;

/** Represents the rainbow collectible with a movement speed bonus. */
public class RainbowCoin extends Coin {
    static final double SPEED_BONUS = 5;

    public RainbowCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    @Override
    CoinType type() {
        return CoinType.RAINBOW;
    }

    public double getSpeedBonus() {
        return SPEED_BONUS;
    }

    protected String imagePath() {
        return "resources/views/res/rainbowcoin.png";
    }
}
