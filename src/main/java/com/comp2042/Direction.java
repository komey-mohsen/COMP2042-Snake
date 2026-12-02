package com.comp2042;

import java.awt.Point;

/** Cardinal movement directions and the rule preventing an immediate reversal. */
public enum Direction {
    UP(0, -1, 0),
    DOWN(0, 1, 180),
    LEFT(-1, 0, 270),
    RIGHT(1, 0, 90);

    private final int dx;
    private final int dy;
    private final int rotation;

    Direction(int dx, int dy, int rotation) {
        this.dx = dx;
        this.dy = dy;
        this.rotation = rotation;
    }

    Point destinationFrom(Point origin) {
        return new Point(origin.x + dx, origin.y + dy);
    }

    int rotation() {
        return rotation;
    }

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
