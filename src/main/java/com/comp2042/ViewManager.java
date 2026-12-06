package com.comp2042;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

/** Creates the main menu and owns the active game stage. */
public class ViewManager {

    private Stage primaryStage = new Stage();
    private AnchorPane root;

    private Stage gameStage;
    private final HighScoreStore highScores;
    private final CampaignMedals campaignMedals;
    private final GameSounds gameSounds = new GameSounds();

    private Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    /** Creates the stage manager using the default local leaderboard. */
    public ViewManager() {
        this(HighScoreStore.local(), CampaignMedals.local());
    }

    /**
     * Creates the stage manager with a shared leaderboard.
     * @param highScores score store for the menu and rounds
     * @param campaignMedals campaign progress for the menu and rounds
     */
    ViewManager(HighScoreStore highScores, CampaignMedals campaignMedals) {
        this.highScores = java.util.Objects.requireNonNull(highScores);
        this.campaignMedals = java.util.Objects.requireNonNull(campaignMedals);
    }

    /** Loads the main menu from FXML and shows its stage. */
    public void initalizeMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(Main.class.getResource("/resources/views/MainMenu.fxml"));
            root = loader.load();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load the Snake main menu", exception);
        }

        Scene mainScene = new Scene(root);

        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
        primaryStage.getIcons().add(snakeLogo);
        primaryStage.setTitle("Snake Game");
        primaryStage.show();
    }

    /**
     * Accesses the main menu stage.
     * @return stage that hosts the menu
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /** Creates a fresh game stage ready for a round scene. */
    public void initGameStage() {
        gameStage = new Stage();
        gameStage.setTitle("Snake Game");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
        gameStage.setFullScreenExitHint("Press F11 to return to windowed mode");
    }

    /**
     * Accesses the current game stage.
     * @return current game stage, or null before a round opens
     */
    public Stage getGameStage() {
        return gameStage;
    }

    /**
     * Accesses the shared leaderboard.
     * @return score store used by menus and rounds
     */
    public HighScoreStore getHighScores() { return highScores; }

    /** {@return campaign progress shared across menus and rounds} */
    CampaignMedals getCampaignMedals() { return campaignMedals; }

    /** {@return game audio shared by classic and campaign rounds} */
    GameSounds getGameSounds() { return gameSounds; }
}
