package com.comp2042;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/**
 * Defines one campaign level's target, timing, and board colours.
 * @param number Position in the campaign
 * @param name Level display name
 * @param speed Movement ticks per second
 * @param target Number of coins needed to win
 * @param background Starting gradient colour
 * @param endColor Ending gradient colour
 * @param accent Accent colour for the grid and text
 * @param arena Short description of the board layout
 * @param wraps Whether movement wraps across the board edges
 * @param walls Fixed barrier segments
 */
public record Level(int number, String name, double speed, int target,
                    String background, String endColor, String accent,
                    String arena, boolean wraps, List<Wall> walls) {
    static final int SIZE = 20;

    /** Playable campaign levels in progression order. */
    public static final List<Level> ALL = List.of(
        new Level(1, "Rose Garden", 6, 5, "#24182e", "#54233e", "#dc779b"),
        new Level(2, "Moonlit Ocean", 7, 7, "#101f36", "#163f59", "#67c9e0",
                "Twin reefs", true, List.of(horizontal(5, 5, 4), horizontal(11, 14, 4))),
        new Level(3, "Emerald Forest", 8, 9, "#122b24", "#28513c", "#83d6ad",
                "Staggered groves", false, List.of(horizontal(3, 6, 5), horizontal(12, 12, 5), vertical(6, 13, 4))),
        new Level(4, "Golden Dunes", 9, 11, "#302317", "#614523", "#e9be67",
                "Dune slalom", false, List.of(vertical(5, 2, 9), vertical(14, 9, 9), vertical(9, 13, 5))),
        new Level(5, "Violet Nebula", 10, 13, "#211637", "#502969", "#c99aef",
                "Drifting islands", true, List.of(horizontal(3, 5, 5), vertical(3, 6, 4),
                        horizontal(12, 14, 5), vertical(16, 10, 4))),
        new Level(6, "Frozen Aurora", 11, 15, "#102b35", "#24565c", "#99e5e2",
                "Ice channels", false, List.of(horizontal(2, 6, 13), horizontal(5, 13, 13))),
        new Level(7, "Crimson Citadel", 12, 17, "#301521", "#632638", "#f28a9c",
                "Gated courtyard", false, List.of(vertical(5, 4, 5), vertical(5, 11, 5),
                        vertical(14, 4, 5), vertical(14, 11, 5), horizontal(6, 4, 3),
                        horizontal(11, 4, 3), horizontal(6, 15, 3), horizontal(11, 15, 3))),
        new Level(8, "Neon City", 13, 19, "#161a37", "#3c205a", "#ec80df",
                "Split city blocks", true, List.of(horizontal(2, 4, 6), horizontal(12, 4, 6),
                        vertical(4, 5, 4), vertical(15, 11, 4), horizontal(2, 15, 6), horizontal(12, 15, 6))),
        new Level(9, "Volcanic Forge", 14, 21, "#301c1b", "#672d20", "#ffa878",
                "Lava vents", false, List.of(vertical(4, 2, 13), vertical(8, 7, 11),
                        vertical(12, 2, 6), vertical(12, 12, 6), vertical(16, 5, 10))),
        new Level(10, "Midnight Crown", 15, 25, "#131525", "#34304d", "#e4ce8c",
                "Crown labyrinth", false, List.of(horizontal(2, 5, 6), horizontal(12, 5, 6),
                        horizontal(2, 14, 6), horizontal(12, 14, 6), vertical(6, 6, 7),
                        vertical(13, 6, 7), vertical(9, 1, 6), vertical(10, 13, 6)))
    );

    /**
     * Creates a level using an open arena with solid edges.
     * @param number campaign position
     * @param name level name
     * @param speed movement ticks per second
     * @param target number of coins to win
     * @param background starting gradient colour
     * @param endColor ending gradient colour
     * @param accent accent colour
     */
    public Level(int number, String name, double speed, int target,
                 String background, String endColor, String accent) {
        this(number, name, speed, target, background, endColor, accent, "Open arena", false, List.of());
    }

    /**
     * Creates an immutable campaign specification.
     * @param number campaign position
     * @param name level name
     * @param speed movement ticks per second
     * @param target number of coins to win
     * @param background starting gradient colour
     * @param endColor ending gradient colour
     * @param accent accent colour
     * @param arena short layout description
     * @param wraps whether edges wrap
     * @param walls barrier segments
     */
    public Level {
        walls = List.copyOf(walls);
    }

    /** {@return fresh coordinates for a round's obstacle layout} */
    List<Point> wallCells() {
        var cells = new ArrayList<Point>();
        for (Wall wall : walls) {
            for (int i = 0; i < wall.length(); i++) {
                int x = wall.x() + (wall.vertical() ? 0 : i);
                int y = wall.y() + (wall.vertical() ? i : 0);
                cells.add(new Point(x, y));
            }
        }
        return cells;
    }

    /**
     * A straight, positive-length barrier starting at a board cell.
     * @param x starting column
     * @param y starting row
     * @param length number of cells
     * @param vertical whether the barrier extends down instead of right
     */
    public record Wall(int x, int y, int length, boolean vertical) { }

    private static Wall horizontal(int x, int y, int length) {
        return new Wall(x, y, length, false);
    }

    private static Wall vertical(int x, int y, int length) {
        return new Wall(x, y, length, true);
    }

    @Override public String toString() { return "Level " + number + " - " + name; }
}
