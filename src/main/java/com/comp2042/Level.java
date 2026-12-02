package com.comp2042;

/**
 * Defines one campaign level's target, timing, and board colours.
 * @param number Position in the campaign
 * @param name Level display name
 * @param speed Movement ticks per second
 * @param target Number of coins needed to win
 * @param background Starting gradient colour
 * @param endColor Ending gradient colour
 * @param accent Accent colour for the grid and text
 */
public record Level(int number, String name, double speed, int target,
                    String background, String endColor, String accent) {
    public static final java.util.List<Level> ALL = java.util.List.of(
        new Level(1, "Rose Garden", 6, 5, "#24182e", "#54233e", "#dc779b"),
        new Level(2, "Moonlit Ocean", 7, 7, "#101f36", "#163f59", "#67c9e0"),
        new Level(3, "Emerald Forest", 8, 9, "#122b24", "#28513c", "#83d6ad"),
        new Level(4, "Golden Dunes", 9, 11, "#302317", "#614523", "#e9be67"),
        new Level(5, "Violet Nebula", 10, 13, "#211637", "#502969", "#c99aef"),
        new Level(6, "Frozen Aurora", 11, 15, "#102b35", "#24565c", "#99e5e2"),
        new Level(7, "Crimson Citadel", 12, 17, "#301521", "#632638", "#f28a9c"),
        new Level(8, "Neon City", 13, 19, "#161a37", "#3c205a", "#ec80df"),
        new Level(9, "Volcanic Forge", 14, 21, "#301c1b", "#672d20", "#ffa878"),
        new Level(10, "Midnight Crown", 15, 25, "#131525", "#34304d", "#e4ce8c")
    );

    @Override public String toString() { return "Level " + number + " - " + name; }
}
