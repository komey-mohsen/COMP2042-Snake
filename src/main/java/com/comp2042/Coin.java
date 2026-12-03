package com.comp2042;

import javafx.scene.image.Image;

import java.awt.*;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;

/** Represents a collectible and supplies the shared coin creation and placement logic. */
public class Coin {
    private Point pos;
    private Image image;

    /**
     * Places a basic coin on a free board cell.
     * @param x Board columns
     * @param y Board rows
     * @param snek Snake occupying board cells
     * @param obstacle Current obstacle layout
     */
    public Coin(int x, int y, Snake snek, Obstacle obstacle) {
        this(freePosition(x, y, snek, obstacle, null));
    }

    private Coin(Point position) {
        if (position == null) throw new IllegalStateException("Cannot spawn a coin on a full board");
        pos = position;
    }

    /**
     * Spawns an extra campaign coin without displacing the one already on the board.
     * @param x board columns
     * @param y board rows
     * @param snake snake occupying the board
     * @param obstacle current blocks
     * @param firstCoin location of the existing coin
     * @return extra coin, or null if every other cell is occupied
     */
    static Coin spawnExtra(int x, int y, Snake snake, Obstacle obstacle, Point firstCoin) {
        Point position = freePosition(x, y, snake, obstacle, firstCoin);
        return position == null ? null : new Coin(position);
    }

    private static Point freePosition(int x, int y, Snake snake, Obstacle obstacle, Point firstCoin) {
        List<Point> occupied = new ArrayList<>(snake.getBody());
        occupied.add(snake.getHead());
        occupied.addAll(obstacle.getObstacles());
        if (firstCoin != null) occupied.add(firstCoin);
        List<Point> free = BoardCells.freeCells(x, y, occupied);
        return free.isEmpty() ? null : free.get(new Random().nextInt(free.size()));
    }

    /**
     * Returns the board position of the coin.
     * @return Coin position
     */
    public Point getPos() {
        return new Point(pos);
    }

    /**
     * Returns the base points awarded for collecting this coin.
     * @return Coin value before combo scoring
     */
    public int getPoints() {
        return type().points();
    }

    /**
     * Identifies the variant used by the factory, scoring, and view.
     * @return the type of this coin
     */
    CoinType type() {
        return CoinType.NORMAL;
    }

    /**
     * Loads the image associated with this coin on demand.
     * @return Coin image
     */
    public Image getImage() {
        if (image == null) image = transparentSprite(new Image(imagePath()));
        return image;
    }

    /** Removes only the white background connected to the sprite edges, preserving highlights. */
    private static Image transparentSprite(Image source) {
        int width = (int) source.getWidth();
        int height = (int) source.getHeight();
        var pixels = source.getPixelReader();
        var result = new javafx.scene.image.WritableImage(pixels, width, height);
        boolean[] visited = new boolean[width * height];
        var pending = new java.util.ArrayDeque<Integer>();
        for (int x = 0; x < width; x++) {
            pending.add(x);
            pending.add((height - 1) * width + x);
        }
        for (int y = 0; y < height; y++) {
            pending.add(y * width);
            pending.add(y * width + width - 1);
        }
        while (!pending.isEmpty()) {
            int index = pending.removeFirst();
            if (visited[index]) continue;
            visited[index] = true;
            int x = index % width;
            int y = index / width;
            int argb = pixels.getArgb(x, y);
            boolean background = (argb >>> 24) == 0
                    || (((argb >> 16) & 255) >= 240 && ((argb >> 8) & 255) >= 240 && (argb & 255) >= 240);
            if (!background) continue;
            result.getPixelWriter().setArgb(x, y, 0);
            if (x > 0) pending.add(index - 1);
            if (x + 1 < width) pending.add(index + 1);
            if (y > 0) pending.add(index - width);
            if (y + 1 < height) pending.add(index + width);
        }
        return result;
    }
    /**
     * Selects the image resource for this coin variant.
     * @return Classpath resource path
     */
    protected String imagePath() {
        return "resources/views/res/redcoin.png";
    }
}
