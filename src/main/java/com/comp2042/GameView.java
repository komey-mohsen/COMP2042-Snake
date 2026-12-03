package com.comp2042;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;

import javafx.scene.text.Font;

import java.awt.Point;


import java.util.Locale;

/** Draws the board and presents the current round state through JavaFX controls. */
public class GameView {

    /** Surface that draws the board and game pieces. */
    public Canvas gridCanvas;
    /** Drawing context of the board canvas, initialised when the scene is assembled. */
    public GraphicsContext gc;

    /** Result overlay for losses. */
    public Label gameOverLabel;
    /** Result overlay for wins. */
    public Label gameWonLabel;
    /** Live points or campaign coin progress. */
    public Label scoreLabel;
    /** Ready and paused prompts. */
    public Label statusLabel;
    /** Active power-up and obstacle summary. */
    public Label effectLabel;
    /** Combo multiplier and timing. */
    public Label comboLabel;
    /** Best classic score or remaining campaign focus. */
    public Label bestScoreLabel;
    /** Classic save feedback or the campaign medal earned on completion. */
    public Label scoreSaveLabel;
    private int displayedBest;
    private Boolean scoreSaved;
    private SessionControls.State sessionState = SessionControls.State.READY;
    private boolean gameOverVis = false;
    private boolean gameWonVis = false;

    private Game game;
    private final BoardLayout baseLayout;
    private BoardLayout boardLayout;
    private double viewportWidth;
    private double viewportHeight;
    private boolean fullsize = false;


    /**
     * Creates a board canvas for a particular round.
     * @param game Round model
     */
    public GameView(Game game) {
        this.game = game;
        baseLayout = new BoardLayout(game.getWidth(), game.getHeight(), game.getMultiplier());
        boardLayout = baseLayout;
    }

    /**
     * Initialises the status controls and draws the starting board.
     * @param snek Snake to draw
     * @param coin Initial coin
     */
    public void makeScene(Snake snek, Coin coin) {
        gridCanvas = new Canvas(boardLayout.width(), boardLayout.height());
        viewportWidth = boardLayout.width();
        viewportHeight = boardLayout.height();
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coin, snek, null);

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");
        String css = "resources/views/menu.css";
        gameOverLabel.getStylesheets().add(css);
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label(game.getLevel() == null ? "YOU WON!" : "LEVEL COMPLETE!");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStylesheets().add(css);
        gameWonLabel.setVisible(false);

        scoreLabel = new Label("Score: " + game.getScorePoints());
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(css);
        scoreLabel.setFont(new Font("Segoe UI", 20));
        scoreLabel.setVisible(true);

        statusLabel = new Label();
        statusLabel.setWrapText(true);
        statusLabel.getStyleClass().add("session-overlay");
        statusLabel.setMouseTransparent(true);
        showSessionState(SessionControls.State.READY);
        effectLabel = new Label(game.isPowerUp() ? "No temporary power-up" : "Power-ups disabled");
        effectLabel.setWrapText(true);
        effectLabel.getStyleClass().add("game-caption");
        comboLabel = new Label();
        comboLabel.setWrapText(true);
        comboLabel.getStyleClass().add("game-caption");
        bestScoreLabel = new Label();
        bestScoreLabel.getStyleClass().add("game-caption");
        scoreSaveLabel = new Label();
        scoreSaveLabel.setWrapText(true);
        scoreSaveLabel.getStyleClass().add("game-caption");
        if (scoreSaved == null) clearScoreSave();
        else showScoreSave(scoreSaved);
        updateBestScore(displayedBest, false);
        updateScoreLabel();
    }

    /**
     * Updates fullscreen rendering and redraws the board.
     * @param fullScreen Whether fullscreen is enabled
     * @param obstacle Current obstacles
     * @param snek Current snake
     * @param coin Current coin
     */
    public void setFullscreen(boolean fullScreen, Obstacle obstacle, Snake snek, Coin coin) {
        setFullscreen(fullScreen, obstacle, snek, coin, null);
    }

    /**
     * Updates fullscreen rendering with both active coin positions.
     * @param fullScreen whether fullscreen is enabled
     * @param obstacle current obstacles
     * @param snek current snake
     * @param coin first coin, or null
     * @param extraCoin second coin, or null
     */
    void setFullscreen(boolean fullScreen, Obstacle obstacle, Snake snek, Coin coin, Coin extraCoin) {
        fullsize = fullScreen;
        resizeBoard(viewportWidth, viewportHeight, obstacle, snek, coin, extraCoin);
    }

    /**
     * Fits the board to the available viewport and redraws it.
     * @param width Available width in pixels
     * @param height Available height in pixels
     * @param obstacle Current obstacles
     * @param snek Current snake
     * @param coin Current coin
     */
    public void resizeBoard(double width, double height, Obstacle obstacle, Snake snek, Coin coin) {
        resizeBoard(width, height, obstacle, snek, coin, null);
    }

    /**
     * Fits the board to the viewport without dropping an extra coin from the redraw.
     * @param width available width in pixels
     * @param height available height in pixels
     * @param obstacle current obstacles
     * @param snek current snake
     * @param coin first coin, or null
     * @param extraCoin second coin, or null
     */
    void resizeBoard(double width, double height, Obstacle obstacle, Snake snek, Coin coin, Coin extraCoin) {
        if (width <= 0 || height <= 0) return;
        viewportWidth = width;
        viewportHeight = height;
        BoardLayout fitted = baseLayout.fitted(width, height);
        boardLayout = fullsize || fitted.cellSize() < baseLayout.cellSize() ? fitted : baseLayout;
        gridCanvas.setWidth(boardLayout.width());
        gridCanvas.setHeight(boardLayout.height());
        double fullScale = boardLayout.cellSize() / baseLayout.cellSize();
        gameOverLabel.setFont(new Font("Segoe UI", 25 * fullScale));
        gameWonLabel.setFont(new Font("Segoe UI", 25 * fullScale));
        drawGrid(coin, extraCoin, snek, obstacle);
    }

    /**
     * Renders the board, collectibles, obstacles, and snake.
     * @param coin Current coin, or null if absent
     * @param snek Current snake
     * @param obstacle Current obstacles
     */
    public void drawGrid(Coin coin, Snake snek, Obstacle obstacle) {
        drawGrid(coin, null, snek, obstacle);
    }

    /**
     * Draws a board that can contain two collectibles.
     * @param coin first coin, or null
     * @param extraCoin second coin, or null
     * @param snek current snake
     * @param obstacle current obstacles, or null
     */
    void drawGrid(Coin coin, Coin extraCoin, Snake snek, Obstacle obstacle) {
        Level level = game.getLevel();
        gc.setFill(new javafx.scene.paint.LinearGradient(0.1, 0, 0.85, 1, true, javafx.scene.paint.CycleMethod.NO_CYCLE, new javafx.scene.paint.Stop(0, javafx.scene.paint.Color.web(level == null ? "#201b40" : level.background())), new javafx.scene.paint.Stop(0.53, javafx.scene.paint.Color.web(level == null ? "#281631" : level.background())), new javafx.scene.paint.Stop(1, javafx.scene.paint.Color.web(level == null ? "#57192f" : level.endColor()))));
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        // Draw cell boundaries beneath the snake and coins.
        gc.setStroke(javafx.scene.paint.Color.web(level == null ? "#80374f" : level.accent(), level == null ? 0.65 : 0.30));
        gc.setLineWidth(1);
        double cellSize = boardLayout.cellSize();
        for (int x = 0; x <= game.getWidth(); x++) {
            double line = Math.min(gridCanvas.getWidth() - 0.5, x * cellSize + 0.5);
            gc.strokeLine(line, 0, line, gridCanvas.getHeight());
        }
        for (int y = 0; y <= game.getHeight(); y++) {
            double line = Math.min(gridCanvas.getHeight() - 0.5, y * cellSize + 0.5);
            gc.strokeLine(0, line, gridCanvas.getWidth(), line);
        }
        drawCoin(coin);
        drawCoin(extraCoin);

        for (SnakeSprites.Part part : SnakeSprites.layout(snek.getBody(), snek.getHead(),
                snek.getSnakeDir(), snek.getBodyDirections())) {
            drawPart(part);
        }

        if (obstacle != null) {
            gc.setFill(javafx.scene.paint.Color.web(level == null ? "#b05b78" : level.accent()));
            for (Point point : obstacle.getObstacles()) {
                BoardLayout.Cell cell = boardLayout.bounds(point);
                gc.fillRect(cell.x(), cell.y(), cell.size(), cell.size());
            }
        }
    }

    private void drawCoin(Coin coin) {
        if (coin == null) return;
        BoardLayout.Cell cell = boardLayout.bounds(coin.getPos());
        gc.save();
        try {
            gc.translate(cell.x() + cell.size() / 2, cell.y() + cell.size() / 2);
            gc.scale(cell.size(), cell.size());
            BoardArtwork.coin(gc, coin);
        } finally {
            gc.restore();
        }
    }

    private void drawPart(SnakeSprites.Part part) {
        BoardLayout.Cell cell = boardLayout.bounds(new Point(part.x(), part.y()));
        // Rotate the drawing context; no per-segment ImageView or snapshot is allocated.
        gc.save();
        try {
            gc.translate(cell.x() + cell.size() / 2, cell.y() + cell.size() / 2);
            gc.rotate(part.rotation());
            gc.scale(cell.size(), cell.size());
            BoardArtwork.snake(gc, part.kind());
        } finally {
            gc.restore();
        }
    }

    /**
     * Presents the collision outcome.
     * @param snek Snake involved in the collision
     */
    public void gameOver(Snake snek) {
        if (snek.getDead() && !gameOverVis) {
            gameOverVis = true;
            gameOverLabel.setVisible(true);
        } else if (!snek.getDead() && gameOverVis) {
            gameOverLabel.setVisible(false);
            gameOverVis = false;
        }
    }

    /** Presents the round completion outcome. */
    public void gameWon() {
        if (game.gameWon() && !gameWonVis) {
            gameWonVis = true;
            gameWonLabel.setVisible(true);
        } else if (!game.gameWon() && gameWonVis) {
            gameWonVis = false;
            gameWonLabel.setVisible(false);
        }
    }

    /** Refreshes the score or campaign target and current combo. */
    public void updateScoreLabel() {
        scoreLabel.setText(game.getLevel() == null ? "Score: " + game.getScorePoints()
                : "Coins: " + game.getCollected() + " / " + game.getLevel().target());
        if (comboLabel == null) return;
        if (sessionState == SessionControls.State.FINISHED || sessionState == SessionControls.State.CLOSED) {
            comboLabel.setText("Round best combo: ×" + game.getCombo().bestMultiplier());
        } else {
            double seconds = game.getCombo().remaining().toMillis() / 1000.0;
            comboLabel.setText(seconds > 0
                    ? String.format(Locale.ROOT, "Combo ×%d · %.1fs remaining%s", game.getCombo().multiplier(), seconds,
                        sessionState == SessionControls.State.PAUSED ? " (paused)" : "")
                    : "Combo ×1 · collect within 5s to chain up to ×5");
        }
    }

    /**
     * Updates the visible state and refreshes scoring labels.
     * @param state Current round state
     */
    public void showSessionState(SessionControls.State state) {
        sessionState = state;
        if (statusLabel == null) return;
        statusLabel.setText(state == SessionControls.State.PAUSED
                ? "PAUSED\nPress an arrow key to resume" : "Press an arrow key to start");
        statusLabel.setVisible(state == SessionControls.State.PAUSED || state == SessionControls.State.READY);
    }

    /**
     * Updates the best-score or campaign level label.
     * @param best Best points for this mode
     * @param newRecord Whether this round set a record
     */
    public void updateBestScore(int best, boolean newRecord) {
        displayedBest = best;
        if (game.getLevel() != null) return;
        if (bestScoreLabel != null) bestScoreLabel.setText("Best: " + best + (newRecord ? " · new record!" : ""));
    }

    /**
     * Displays the available charge or the number of slowed moves left.
     * @param focus campaign slowdown state
     */
    void showFocus(CampaignFocus focus) {
        if (bestScoreLabel == null) return;
        int remaining = focus.stepsRemaining();
        if (sessionState == SessionControls.State.FINISHED) {
            bestScoreLabel.setText(focus.used() ? "Focus used this attempt" : "Focus unused this attempt");
        } else if (remaining > 0) {
            bestScoreLabel.setText("Focus active | " + remaining + " moves left");
        } else {
            bestScoreLabel.setText(focus.used() ? "Focus spent" : "Focus ready | Press Space while moving");
        }
    }

    /**
     * Reports the latest score persistence outcome.
     * @param saved Whether the score was saved
     */
    public void showScoreSave(boolean saved) {
        scoreSaved = saved;
        showResultStatus(saved ? "Local high scores updated."
                : "Score kept for this session. Open High Scores to retry local saving.");
    }

    /**
     * Shows the earned medal and whether the best result was saved.
     * @param result medal progress for the completed attempt
     */
    void showCampaignMedal(CampaignMedals.Result result) {
        String status = "Medal: " + result.earned() + " | Best: " + result.best();
        showResultStatus(result.saved() ? status : status + " | Save unavailable");
    }

    private void showResultStatus(String text) {
        if (scoreSaveLabel == null) return;
        scoreSaveLabel.setText(text);
        scoreSaveLabel.setManaged(true);
        scoreSaveLabel.setVisible(true);
    }

    /** Clears the displayed score persistence outcome. */
    public void clearScoreSave() {
        scoreSaved = null;
        if (scoreSaveLabel == null) return;
        scoreSaveLabel.setText("");
        scoreSaveLabel.setManaged(false);
        scoreSaveLabel.setVisible(false);
    }

    /**
     * Refreshes the display of the current round effects.
     * @param collected Coin just collected, if any
     * @param obstacle Current obstacles
     */
    public void updateEffects(Coin collected, Obstacle obstacle) {
        if (game.getLevel() != null) {
            effectLabel.setText("Barriers: " + obstacle.count());
            return;
        }
        String effect;
        if (!game.isPowerUp()) effect = "Power-ups disabled";
        else if (collected != null && collected.type() == CoinType.RAINBOW) effect = "Speed boost until the next coin";
        else if (collected != null && collected.type() == CoinType.BLUE) effect = "Edge wrapping until the next coin";
        else effect = "No temporary power-up";
        effectLabel.setText(effect + " | Obstacles: " + obstacle.count());
    }

}
