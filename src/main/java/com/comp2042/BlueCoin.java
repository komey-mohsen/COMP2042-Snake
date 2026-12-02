package com.comp2042;

public class BlueCoin extends Coin {

    public BlueCoin(int x, int y, Snake snek, Obstacle obstacle) {
        super(x, y, snek, obstacle);
    }

    @Override
    CoinType type() {
        return CoinType.BLUE;
    }

    protected String imagePath() {
        return "resources/views/res/bluecoin.png";
    }
}
