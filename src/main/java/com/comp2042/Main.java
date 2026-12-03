package com.comp2042;

import javafx.application.Application;
import javafx.stage.Stage;

/** Starts JavaFX and shares the application view manager. */
public class Main extends Application {

    private static ViewManager viewManager;
    private final HighScoreStore highScores;
    private final CampaignMedals campaignMedals;

    /** Creates the application with its default local score file. */
    public Main() { this(HighScoreStore.local(), CampaignMedals.local()); }

    /**
     * Creates the application with a supplied score store.
     * @param highScores leaderboard shared across menus and rounds
     * @param campaignMedals campaign progress shared across rounds
     */
    Main(HighScoreStore highScores, CampaignMedals campaignMedals) {
        this.highScores = highScores;
        this.campaignMedals = campaignMedals;
    }

    @Override
    public void start(Stage primaryStage) {
        viewManager = new ViewManager(highScores, campaignMedals);
        viewManager.initalizeMainMenu();
    }

    /**
     * Starts the JavaFX application.
     * @param args arguments passed to JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Accesses the application view manager.
     * @return the view manager, or null before JavaFX startup
     */
    public static ViewManager getViewManager() {
        return viewManager;
    }
}
