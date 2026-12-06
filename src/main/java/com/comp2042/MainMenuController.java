package com.comp2042;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ChangeListener;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import javafx.fxml.FXML;
import javafx.application.Platform;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import java.util.Random;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** Handles menu actions and assembles the components for each round. */
public class MainMenuController {

    private static final int X_VALUE = 20;
    private static final int Y_VALUE = 20;
    @FXML private Pane particles;
    @FXML private VBox mainContent;
    @FXML private VBox settingsContent;
    @FXML private ComboBox<String> difficultyChoice;
    @FXML private CheckBox powerUpsChoice;
    @FXML private VBox scoresContent;
    @FXML private ComboBox<String> scoreDifficultyChoice;
    @FXML private CheckBox scorePowerUpsChoice;
    @FXML private TableView<HighScoreEntry> highScoresTable;
    @FXML private Label scoresStatus;

    @FXML
    private void initialize() {
        difficultyChoice.getItems().setAll("Easy", "Normal", "Hard");
        difficultyChoice.setValue("Normal");
        configureHighScores();
        Random random = new Random(42);
        for (int i = 0; i < 45; i++) {
            Circle speck = new Circle(random.nextDouble() * 760, random.nextDouble() * 480,
                    0.5 + random.nextDouble() * 0.7, Color.web("#ff9b84", 0.08 + random.nextDouble() * 0.12));
            particles.getChildren().add(speck);
        }
    }

    /** Opens the classic difficulty and power-up settings. */
    public void handleSettings() {
        mainContent.setVisible(false);
        settingsContent.setManaged(true);
        settingsContent.setVisible(true);
        difficultyChoice.requestFocus();
    }

    /** Returns from a secondary panel to the main menu. */
    public void handleBack() {
        settingsContent.setVisible(false);
        settingsContent.setManaged(false);
        scoresContent.setVisible(false);
        scoresContent.setManaged(false);
        mainContent.setVisible(true);
    }

    /** Exits the application. */
    public void handleQuit() {
        viewManager.getHighScores().flush();
        Platform.exit();
    }

    private void configureHighScores() {
        TableColumn<HighScoreEntry, Number> rank = new TableColumn<>("Rank");
        rank.setCellValueFactory(cell -> new ReadOnlyIntegerWrapper(highScoresTable.getItems().indexOf(cell.getValue()) + 1));
        rank.setPrefWidth(60);
        TableColumn<HighScoreEntry, Number> points = new TableColumn<>("Score");
        points.setCellValueFactory(cell -> new ReadOnlyIntegerWrapper(cell.getValue().points()));
        points.setPrefWidth(110);
        TableColumn<HighScoreEntry, String> combo = new TableColumn<>("Best combo");
        combo.setCellValueFactory(cell -> new ReadOnlyStringWrapper("×" + cell.getValue().bestCombo()));
        combo.setPrefWidth(110);
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd MMM uuuu HH:mm").withZone(ZoneId.systemDefault());
        TableColumn<HighScoreEntry, String> date = new TableColumn<>("Date");
        date.setCellValueFactory(cell -> new ReadOnlyStringWrapper(format.format(cell.getValue().recordedAt())));
        date.setPrefWidth(290);
        for (TableColumn<?, ?> column : new TableColumn<?, ?>[] {rank, points, combo, date}) column.setSortable(false);
        highScoresTable.getColumns().setAll(java.util.List.of(rank, points, combo, date));
        highScoresTable.setPlaceholder(new Label("No scores yet. Play a round to set a record."));
        scoreDifficultyChoice.getItems().setAll("Easy", "Normal", "Hard");
        scoreDifficultyChoice.setValue("Normal");
    }

    /** Opens the local leaderboard and refreshes the visible entries. */
    public void handleHighScores() {
        mainContent.setVisible(false);
        settingsContent.setVisible(false);
        settingsContent.setManaged(false);
        scoresContent.setManaged(true);
        scoresContent.setVisible(true);
        scoreDifficultyChoice.setValue(difficultyChoice.getValue());
        scorePowerUpsChoice.setSelected(powerUpsChoice.isSelected());
        viewManager.getHighScores().flush();
        refreshHighScores();
    }

    /** Loads leaderboard entries for the currently selected mode. */
    public void refreshHighScores() {
        if (scoreDifficultyChoice.getValue() == null) return;
        ScoreMode mode = new ScoreMode(scoreDifficultyChoice.getValue().charAt(0), scorePowerUpsChoice.isSelected(), X_VALUE, Y_VALUE);
        var snapshot = viewManager.getHighScores().snapshot(mode);
        highScoresTable.getItems().setAll(snapshot.entries());
        scoresStatus.setText(!snapshot.storageAvailable() || snapshot.pending()
                ? "Local saving is unavailable. Session scores are retained; reopen this page to retry."
                : "Top 10 · Classic 20×20 · Saved only on this computer");
    }

    private ViewManager viewManager = Main.getViewManager();

    /** Opens the campaign level chooser and starts the selected round. */
    @FXML
    public void handleLevels() {
        var choices = new LinkedHashMap<String, Level>();
        int cleared = 0;
        for (Level level : Level.ALL) {
            CampaignMedals.Medal medal = viewManager.getCampaignMedals().bestFor(level);
            if (medal != CampaignMedals.Medal.NONE) cleared++;
            choices.put(level + "  |  " + medal, level);
        }
        var chooser = new javafx.scene.control.ChoiceDialog<>(choices.firstEntry().getKey(), choices.keySet());
        chooser.initOwner(viewManager.getPrimaryStage());
        chooser.setTitle("Levels");
        chooser.setHeaderText("Cleared " + cleared + " of " + Level.ALL.size() + " arenas");
        chooser.setContentText("Choose a level:");
        chooser.getDialogPane().getStylesheets().add(Main.class.getResource("/resources/views/menu.css").toExternalForm());
        chooser.getDialogPane().getStyleClass().add("level-dialog");
        chooser.showAndWait().ifPresent(choice -> startGame(choices.get(choice)));
    }

    /** Starts a classic round using the selected settings. */
    public void handleStart() { startGame(null); }

    private void startGame(Level level) {
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        gameStage.setScene(createRoundScene(gameStage, level));
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

    private Scene createRoundScene(Stage gameStage, Level level) {
        char difficulty = difficultyChoice.getValue().charAt(0);
        Game game = level == null ? new Game(X_VALUE, Y_VALUE, powerUpsChoice.isSelected(), difficulty) : new Game(level);
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        obstacle.reset(level);
        Snake snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        GameView gameView = new GameView(game);
        gameView.makeScene(snek, coin);
        gameView.updateEffects(null, obstacle);
        GameSounds sounds = viewManager.getGameSounds();
        GameController controller = new GameController(snek, coin, game, gameView, obstacle, gameStage,
                viewManager.getHighScores(), viewManager.getCampaignMedals(), sounds);
        StackPane gamePane = new StackPane();
        BorderPane root = new BorderPane(gamePane);
        root.setId("gameRoot");
        root.getStylesheets().add(Main.class.getResource("/resources/views/menu.css").toExternalForm());
        Scene gameScene = new Scene(root, game.getWidth() * game.getMultiplier(), game.getHeight() * game.getMultiplier() + 300);

        if (level != null) {
            gameStage.setTitle("Snake - " + level);
            root.setStyle("-fx-background-color: linear-gradient(to bottom right, " + level.background() + ", " + level.endColor() + ");");
        }
        gameScene.setOnKeyPressed(controller::handle);

        gamePane.setMinSize(0, 0);
        gamePane.widthProperty().addListener((observable, before, after) ->
                controller.resizeBoard(gamePane.getWidth(), gamePane.getHeight()));
        gamePane.heightProperty().addListener((observable, before, after) ->
                controller.resizeBoard(gamePane.getWidth(), gamePane.getHeight()));
        ChangeListener<Boolean> fullscreenListener = (observable, before, after) -> controller.fullscreenChanged(after);
        gameStage.fullScreenProperty().addListener(fullscreenListener);
        controller.fullscreenChanged(gameStage.isFullScreen());
        Runnable closeRound = () -> {
            gameStage.fullScreenProperty().removeListener(fullscreenListener);
            controller.close();
        };
        gameStage.setOnHidden(event -> closeRound.run());
        gameStage.setOnCloseRequest(event -> {
            closeRound.run();
            viewManager.getPrimaryStage().show();
        });
        gamePane.getChildren().addAll(gameView.gridCanvas, gameView.gameOverLabel, gameView.gameWonLabel, gameView.statusLabel);
        gamePane.setAlignment(gameView.gameOverLabel, Pos.TOP_CENTER);
        gamePane.setAlignment(gameView.gameWonLabel, Pos.TOP_CENTER);
        Button restartButton = new Button("Restart");
        restartButton.getStyleClass().add("game-button"); restartButton.setFocusTraversable(false);
        restartButton.setTooltip(new Tooltip("Restart (R or Tab). Press an arrow key to begin again."));
        restartButton.setOnAction(event -> controller.restart());
        Button pauseButton = new Button("Pause (P)");
        pauseButton.getStyleClass().add("game-button"); pauseButton.setFocusTraversable(false);
        pauseButton.setOnAction(event -> controller.pause());
        Button soundButton = new Button();
        soundButton.setId("soundButton");
        soundButton.getStyleClass().add("game-button");
        soundButton.setFocusTraversable(false);
        soundButton.textProperty().bind(Bindings.when(sounds.enabledProperty()).then("Sound on").otherwise("Sound off"));
        soundButton.setOnAction(event -> sounds.toggle());
        Button fullscreenButton = new Button();
        fullscreenButton.setId("fullscreenButton");
        fullscreenButton.getStyleClass().add("game-button");
        fullscreenButton.setFocusTraversable(false);
        fullscreenButton.setTooltip(new Tooltip("Toggle fullscreen (F11)"));
        fullscreenButton.textProperty().bind(Bindings.when(gameStage.fullScreenProperty())
                .then("Exit fullscreen").otherwise("Fullscreen"));
        fullscreenButton.setOnAction(event -> controller.toggleFullscreen());
        FlowPane buttons = new FlowPane(8, 6, restartButton, pauseButton, fullscreenButton, soundButton);
        buttons.setAlignment(Pos.CENTER);
        Label controlsHelp = new Label("Arrows: move / resume | P: pause | R / Tab: restart\n"
                + "Esc: menu | F11 or + / -: fullscreen"
                + (level == null ? "" : "\nSpace: half speed for 8 moves, once per attempt"));
        controlsHelp.setWrapText(true);
        Label coinHelp = new Label(level != null
                ? "New barriers appear after the first coin, then every three coins.\n"
                    + "An extra coin sometimes appears. Collect either one.\n"
                    + "Clear the coin target for Bronze. Reach a ×3 combo for Silver or ×5 for Gold."
                : game.isPowerUp()
                ? "Red: +5 | Gold: +15 | Other coins: +5\n"
                    + "Rainbow: faster movement | Blue: edge wrapping\n"
                    + "Rainbow and blue last until the next coin.\n"
                    + "Silver: adds obstacles that remain until restart."
                : "Power-ups are disabled. Red coins give +5 points.");
        coinHelp.setWrapText(true);
        Label comboHelp = new Label("Coin values are base points. Collect within 5s of active play\n"
                + "to increase ×1 → ×5. A timeout resets the combo; pause freezes it.");
        comboHelp.setWrapText(true);
        VBox helpContent = new VBox(5, controlsHelp, coinHelp, comboHelp);
        helpContent.setStyle("-fx-font-size: 12px;");
        TitledPane help = new TitledPane("Controls & coin rules", helpContent);
        help.setFocusTraversable(false);
        help.setExpanded(true);
        VBox footer = new VBox(6, gameView.scoreLabel, buttons, gameView.bestScoreLabel, gameView.comboLabel,
                gameView.effectLabel, gameView.scoreSaveLabel, help);
        footer.getStyleClass().add("game-footer"); footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(8));
        if (level != null) {
            String edges = level.wraps() ? "Edges wrap" : "Solid edges";
            Label mission = new Label(level + "\n" + level.arena() + " | " + edges);
            mission.setWrapText(true);
            mission.setStyle("-fx-font-size: 14px; -fx-text-fill: " + level.accent() + "; -fx-padding: 12px;");
            root.setTop(mission);
            boolean lastLevel = level.number() == Level.ALL.size();
            Button next = new Button(lastLevel ? "Back to menu" : "Next level");
            next.getStyleClass().add("game-button");
            next.setFocusTraversable(false);
            next.visibleProperty().bind(gameView.gameWonLabel.visibleProperty());
            next.managedProperty().bind(next.visibleProperty());
            next.setOnAction(event -> {
                closeRound.run();
                if (lastLevel) {
                    viewManager.getPrimaryStage().show();
                    gameStage.close();
                } else {
                    gameStage.setScene(createRoundScene(gameStage, Level.ALL.get(level.number())));
                }
            });
            footer.getChildren().add(0, next);
        }
        if (level != null) footer.setStyle("-fx-background-color: " + level.background() + "; -fx-border-color: " + level.accent() + ";");
        root.setBottom(footer);
        return gameScene;
    }

    /**
     * Returns the stage manager used by this controller.
     * @return The application view manager
     */
    public ViewManager getViewManager() {
        return viewManager;
    }

    /**
     * Returns the default classic board width.
     * @return Number of columns
     */
    public static int getxValue() {
        return X_VALUE;
    }

    /**
     * Returns the default classic board height.
     * @return Number of rows
     */
    public static int getyValue() {
        return Y_VALUE;
    }
}
