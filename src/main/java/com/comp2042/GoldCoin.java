package com.comp2042;

/** Represents the gold power-up collectible. */
public class GoldCoin extends Coin {

    public GoldCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    protected String imagePath() {
        return "resources/views/res/goldcoin.png";
    }

    @Override
    CoinType type() {
        return CoinType.GOLD;
    }
}
