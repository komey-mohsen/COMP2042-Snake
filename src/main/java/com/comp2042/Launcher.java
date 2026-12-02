package com.comp2042;

/** Plain Java entry point for the shaded JAR; the existing JavaFX application remains Main. */
public final class Launcher {
    private Launcher() { }

    /**
     * Delegates the packaged JAR entry point to the JavaFX application.
     * @param args command-line arguments to forward
     */
    public static void main(String[] args) {
        Main.main(args);
    }
}
