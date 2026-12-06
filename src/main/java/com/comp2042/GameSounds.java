package com.comp2042;

import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.scene.media.AudioClip;
import javafx.scene.media.MediaException;

import java.net.URL;
import java.util.EnumMap;
import java.util.function.Consumer;

/** Plays short game sounds and shares the mute setting across rounds. */
final class GameSounds {
    /** The events that have their own sound. */
    enum Cue {
        /** A coin was collected. */
        PICKUP("coinSound.wav"),
        /** The round was won. */
        CLEAR("roundClear.wav"),
        /** The snake hit a wall, block, or its own body. */
        CRASH("roundCrash.wav");

        private final String file;

        Cue(String file) { this.file = file; }

        /** {@return the packaged audio resource} */
        URL resource() { return GameSounds.class.getResource("/resources/views/res/" + file); }
    }

    private final ReadOnlyBooleanWrapper enabled = new ReadOnlyBooleanWrapper(true);
    private final EnumMap<Cue, AudioClip> clips = new EnumMap<>(Cue.class);
    private final Consumer<Cue> player;

    /** Uses JavaFX to play the packaged sounds. */
    GameSounds() { player = this::playClip; }

    /**
     * Uses a supplied player so cue timing can be checked without a sound device.
     * @param player sound player
     */
    GameSounds(Consumer<Cue> player) { this.player = player; }

    /** {@return whether sound is enabled} */
    ReadOnlyBooleanProperty enabledProperty() { return enabled.getReadOnlyProperty(); }

    /** Toggles sound and stops any clip still playing when muted. */
    void toggle() {
        enabled.set(!enabled.get());
        if (!enabled.get()) clips.values().forEach(AudioClip::stop);
    }

    /**
     * Plays the cue if sound is enabled.
     * @param cue sound to play
     */
    void play(Cue cue) {
        if (!enabled.get()) return;
        try {
            player.accept(cue);
        } catch (MediaException | IllegalArgumentException | LinkageError unavailable) {
            // Keep the game playable if the audio backend cannot start.
            enabled.set(false);
        }
    }

    private void playClip(Cue cue) {
        URL resource = cue.resource();
        if (resource != null) {
            clips.computeIfAbsent(cue, key -> new AudioClip(resource.toExternalForm())).play(0.35);
        }
    }
}
