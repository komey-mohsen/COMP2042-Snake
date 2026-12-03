package com.comp2042;

import javafx.scene.paint.Color;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Maintains the snake geometry and resolves movement, growth, and collisions. */
public class Snake {
    private Color headColor = Color.web("2eb872");
    private Color bodyColor = Color.web("a3de83");
    private boolean dead = false;
    private final Point head = new Point();
    private final ArrayList<Point> body = new ArrayList<>();
    private final ArrayList<Integer> bodyDirections = new ArrayList<>();
    private final int gx;
    private final int gy;
    private boolean ignoreBorders = false;
    private final boolean noBorder;
    private final Obstacle obstacle;
    private int snakeDir = Direction.LEFT.rotation();

    /**
     * Initialises the snake within the selected board.
     * @param x Board columns
     * @param y Board rows
     * @param noBorder Whether edges wrap
     * @param obstacle Obstacle layout
     */
    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        BoardCells.validateGameSize(x, y);
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(x / 2, y / 2);
        this.body.add(new Point(x / 2 + 1, y / 2));
        this.bodyDirections.add(snakeDir);
        this.gx = x;
        this.gy = y;
    }

    /**
     * Advances one tick, checking the final wrapped destination before changing the body.
     * @param dir U, D, L or R
     * @param food position of the current coin, or null when no coin is present
     * @return true only when this move safely collects the coin and grows the snake
     */
    public boolean move(char dir, Point food) {
        return !dead && move(Direction.fromCode(dir), food);
    }

    /**
     * Resolves a move and checks the final destination before mutating the body.
     * @param direction direction to move
     * @param food coin position, or null if absent
     * @return whether a safe move collected the food
     */
    boolean move(Direction direction, Point food) {
        return move(direction, food, null);
    }

    /**
     * Moves toward either coin, using the same growth and collision rules for both.
     * @param direction direction to move
     * @param food first coin position, or null
     * @param extraFood second coin position, or null
     * @return whether a safe move collected a coin
     */
    boolean move(Direction direction, Point food, Point extraFood) {
        if (dead) return false;
        Point destination = direction.destinationFrom(head);
        if (ignoreBorders || noBorder) {
            destination.setLocation(Math.floorMod(destination.x, gx), Math.floorMod(destination.y, gy));
        } else if (destination.x < 0 || destination.y < 0 || destination.x >= gx || destination.y >= gy) {
            dead = true;
            return false;
        }
        // Wrapping along a one-cell axis does not advance into another cell.
        if (destination.equals(head)) return false;

        boolean grows = destination.equals(food) || destination.equals(extraFood);
        // A tail cell is free only if it moves away on this non-growing tick.
        int firstOccupied = grows ? 0 : 1;
        boolean hitsBody = body.subList(firstOccupied, body.size()).contains(destination);
        if (obstacle.occupies(destination) || hitsBody) {
            dead = true;
            return false;
        }
        if (!grows) {
            body.remove(0);
            bodyDirections.remove(0);
        }
        body.add(new Point(head));
        bodyDirections.add(direction.rotation());
        head.setLocation(destination);
        snakeDir = direction.rotation();
        return grows;
    }

    /**
     * Checks whether the head overlaps a body cell.
     * @return Whether the snake overlaps itself
     */
    public boolean hitSelf() {
        return body.contains(head);
    }

    /**
     * Copies the current body geometry for rendering or placement.
     * @return A snapshot of the body coordinates
     */
    public ArrayList<Point> getBody() {
        ArrayList<Point> snapshot = new ArrayList<>(body.size());
        for (Point point : body) snapshot.add(new Point(point));
        return snapshot;
    }

    /**
     * Copies the current head position.
     * @return The head cell
     */
    public Point getHead() {
        return new Point(head);
    }

    /**
     * Preserves the actual link directions when a wrapped route is ambiguous.
     * @return immutable, tail-first link rotations toward the head
     */
    public List<Integer> getBodyDirections() {
        return List.copyOf(bodyDirections);
    }

    /**
     * Returns the configured head colour.
     * @return colour value for the head
     */
    public Color getHeadColor() {
        return headColor;
    }

    /**
     * Returns the configured body colour.
     * @return colour value for the body
     */
    public Color getBodyColor() {
        return bodyColor;
    }

    /**
     * Reports whether a collision ended movement.
     * @return Whether the snake has died
     */
    public boolean getDead() {
        return dead;
    }

    /**
     * Changes the active edge behaviour.
     * @param ign Whether to wrap through the edges
     */
    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    /**
     * Returns the current heading used by sprite layout.
     * @return Direction encoded in degrees
     */
    public int getSnakeDir() {
        return snakeDir;
    }

}
