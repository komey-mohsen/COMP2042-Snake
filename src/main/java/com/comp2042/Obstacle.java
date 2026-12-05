package com.comp2042;

import javafx.scene.paint.Color;

import java.awt.*;
import java.util.ArrayList;
import java.util.Random;
import java.util.Collections;
import java.util.List;

/** Places blocks without cutting off any part of the board. */
public class Obstacle {
    private Color color = Color.BLACK;
    private final ArrayList<Point> obstacles = new ArrayList<>();
    private final int x;
    private final int y;
    private final Random random;

    /**
     * Starts with an empty layout and a randomly seeded placement source.
     * @param x board columns
     * @param y board rows
     */
    public Obstacle(int x, int y) {
       this(x, y, new Random());
    }

    /**
     * Starts with an empty layout using the supplied random source.
     * @param x board columns
     * @param y board rows
     * @param random source for shuffling candidate cells
     */
    Obstacle(int x, int y, Random random) {
       this.x = x;
       this.y = y;
       this.random = random;
    }

    /**
     * Adds blocks for a silver coin while keeping the open cells connected.
     * @param snek Snake to avoid
     * @param coin Coin to keep accessible
     * @param amount Number of obstacles requested
     * @return Number of obstacles actually placed
     */
    public int newObstacles(Snake snek, Coin coin, int amount) {
        if (amount < 0) throw new IllegalArgumentException("Obstacle amount cannot be negative");
        if (amount == 0 || obstacles.size() >= 50) return 0;
        return place(snek, List.of(coin.getPos()), Math.min(amount, 50 - obstacles.size()));
    }

    /**
     * Adds up to two blocks outside the cells the snake can reach in its next two moves.
     * @param snake snake to protect
     * @param remainingCoin a coin still on the field, or null if absent
     * @param level campaign rules, including the target and edge behaviour
     * @return number of new blocks that fit safely
     */
    int addCampaignBarriers(Snake snake, Point remainingCoin, Level level) {
        int capacity = x * y - obstacles.size() - 2 - level.target();
        if (capacity <= 0) return 0;

        Point head = snake.getHead();
        List<Point> protectedCells = new ArrayList<>();
        if (remainingCoin != null) protectedCells.add(remainingCoin);
        for (int dx = -2; dx <= 2; dx++) {
            int reach = 2 - Math.abs(dx);
            for (int dy = -reach; dy <= reach; dy++) {
                int column = head.x + dx;
                int row = head.y + dy;
                protectedCells.add(level.wraps()
                        ? new Point(Math.floorMod(column, x), Math.floorMod(row, y))
                        : new Point(column, row));
            }
        }
        return place(snake, protectedCells, Math.min(2, capacity));
    }

    private int place(Snake snake, List<Point> protectedCells, int amount) {
        Point head = snake.getHead();
        List<Point> occupied = snake.getBody();
        occupied.add(head);
        occupied.addAll(protectedCells);
        occupied.addAll(obstacles);
        List<Point> free = BoardCells.freeCells(x, y, occupied);
        Collections.shuffle(free, random);
        int added = 0;
        for (Point candidate : free) {
            if (added >= amount) break;
            obstacles.add(candidate);
            if (BoardCells.allFreeCellsConnected(x, y, obstacles, head)) added++;
            else obstacles.remove(obstacles.size() - 1);
        }
        return added;
    }

    /**
     * Returns the obstacle drawing colour.
     * @return Obstacle colour
     */
    public Color getColor() {
        return color;
    }

    /**
     * Returns a copy of the current obstacle positions.
     * @return Snapshot of occupied obstacle cells
     */
    public ArrayList<Point> getObstacles() {
        ArrayList<Point> copy = new ArrayList<>();
        for (Point point : obstacles) copy.add(new Point(point));
        return copy;
    }

    /**
     * Checks whether a cell contains a block without copying the whole layout.
     * @param position cell to check
     * @return whether an obstacle occupies the cell
     */
    boolean occupies(Point position) {
        return obstacles.contains(position);
    }

    /**
     * Counts current obstacles.
     * @return number of blocked cells
     */
    int count() {
        return obstacles.size();
    }

    /** Clears all obstacles from the board. */
    public void reset() {
        obstacles.clear();
    }

    /**
     * Restores a round's starting obstacle layout.
     * @param level campaign layout, or null for an empty classic board
     */
    void reset(Level level) {
        reset();
        if (level != null) obstacles.addAll(level.wallCells());
    }
}
