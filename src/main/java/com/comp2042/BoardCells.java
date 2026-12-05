package com.comp2042;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.ArrayDeque;

/** Finds free cells for spawning and checks whether blocks cut off part of the board. */
final class BoardCells {
    private BoardCells() { }

    /**
     * Checks that the board has room for the two-cell snake and its first coin.
     * @param width number of columns
     * @param height number of rows
     * @return total number of cells
     * @throws IllegalArgumentException if the board is too small or the cell count overflows
     */
    static int validateGameSize(int width, int height) {
        if (width < 3 || height < 1) throw new IllegalArgumentException("Game boards need at least 3 columns and 1 row");
        try {
            return Math.multiplyExact(width, height);
        } catch (ArithmeticException overflow) {
            throw new IllegalArgumentException("Board cell count is too large", overflow);
        }
    }

    /**
     * Lists unoccupied cells in row-major order.
     * @param width number of columns
     * @param height number of rows
     * @param occupied coordinates to exclude
     * @return a mutable list of free cells
     */
    static List<Point> freeCells(int width, int height, Collection<Point> occupied) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Board dimensions must be positive");
        Set<Point> blocked = new HashSet<>(occupied);
        List<Point> free = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Point point = new Point(x, y);
                if (!blocked.contains(point)) free.add(point);
            }
        }
        return free;
    }

    /**
     * Tests whether every open cell can be reached from the start without crossing a board edge.
     * @param width number of columns
     * @param height number of rows
     * @param obstacles blocked cells within the board
     * @param start cell from which to search
     * @return whether the start can reach every unblocked cell
     */
    static boolean allFreeCellsConnected(int width, int height, Collection<Point> obstacles, Point start) {
        Set<Point> blocked = new HashSet<>(obstacles);
        if (start.x < 0 || start.y < 0 || start.x >= width || start.y >= height || blocked.contains(start)) return false;
        Set<Point> visited = new HashSet<>();
        ArrayDeque<Point> queue = new ArrayDeque<>();
        queue.add(new Point(start));
        visited.add(start);
        Direction[] directions = Direction.values();
        while (!queue.isEmpty()) {
            Point point = queue.remove();
            for (Direction direction : directions) {
                Point next = direction.destinationFrom(point);
                if (next.x >= 0 && next.y >= 0 && next.x < width && next.y < height
                        && !blocked.contains(next) && visited.add(next)) queue.add(next);
            }
        }
        return visited.size() == width * height - blocked.size();
    }
}
