package com.comp2042;

/** Represents the rainbow collectible with a movement speed bonus. */
public class RainbowCoin extends Coin {
    /** Additional movement ticks per second. */
    static final double SPEED_BONUS = 5;

    /**
     * Places a rainbow coin on an unoccupied cell.
     * @param x board columns
     * @param y board rows
     * @param snek snake occupying the board
     * @param obstacle current obstacle layout
     */
    public RainbowCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    @Override
    CoinType type() {
        return CoinType.RAINBOW;
    }

    /**
     * Returns the boost applied until another coin is collected.
     * @return additional movement ticks per second
     */
    public double getSpeedBonus() {
        return SPEED_BONUS;
    }

    protected String imagePath() {
        return "resources/views/res/rainbowcoin.png";
    }
}
