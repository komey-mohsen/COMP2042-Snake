package com.comp2042;

/** Represents the silver power-up collectible. */
public class SilverCoin extends Coin {

    public SilverCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    protected String imagePath() {
        return "resources/views/res/silvercoin.png";
    }

    @Override
    CoinType type() {
        return CoinType.SILVER;
    }
}
