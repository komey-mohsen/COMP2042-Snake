package com.comp2042;

import java.awt.Point;

/** Cardinal movement directions and the rule preventing an immediate reversal. */
public enum Direction {
    /** Steps toward the top of the board. */
    UP(0, -1, 0),
    /** Steps toward the bottom of the board. */
    DOWN(0, 1, 180),
    /** Steps toward the left edge. */
    LEFT(-1, 0, 270),
    /** Steps toward the right edge. */
    RIGHT(1, 0, 90);

    private final int dx;
    private final int dy;
    private final int rotation;

    Direction(int dx, int dy, int rotation) {
        this.dx = dx;
        this.dy = dy;
        this.rotation = rotation;
    }

    /**
     * Computes the next coordinate before wall or wrap rules are applied.
     * @param origin current cell
     * @return a new point one step from the origin
     */
    Point destinationFrom(Point origin) {
        return new Point(origin.x + dx, origin.y + dy);
    }

    /**
     * Provides the matching sprite orientation.
     * @return clockwise rotation in degrees from up
     */
    int rotation() {
        return rotation;
    }

    /**
     * Converts a legacy movement character to a direction.
     * @param direction uppercase U, D, L, or R
     * @return the corresponding direction
     * @throws IllegalArgumentException if the code is unknown
     */
    static Direction fromCode(char direction) {
        return switch (direction) {
            case 'U' -> UP;
            case 'D' -> DOWN;
            case 'L' -> LEFT;
            case 'R' -> RIGHT;
            default -> throw new IllegalArgumentException("Direction must be U, D, L or R");
        };
    }

    /**
     * Checks whether a requested turn avoids an immediate reversal.
     * @param requested Requested movement direction
     * @return Whether the turn is permitted
     */
    public boolean canTurnTo(Direction requested) {
        return requested != null && (dx != -requested.dx || dy != -requested.dy);
    }
}
