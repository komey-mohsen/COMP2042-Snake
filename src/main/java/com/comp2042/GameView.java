package com.comp2042;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;

import javafx.scene.text.Font;

import java.awt.Point;


import java.util.Locale;

/** Draws the board and presents the current round state through JavaFX controls. */
public class GameView {

    public Canvas gridCanvas;
    public GraphicsContext gc;

    public Label gameOverLabel;
    public Label gameWonLabel;
    public Label scoreLabel;
    public Label statusLabel;
    public Label effectLabel;
    public Label comboLabel;
    public Label bestScoreLabel;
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


    public GameView(Game game) {
        this.game = game;
        baseLayout = new BoardLayout(game.getWidth(), game.getHeight(), game.getMultiplier());
        boardLayout = baseLayout;
    }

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

        gameWonLabel = new Label(game.getLevel() == null ? "YOU WON!" : game.getLevel().number() == 10 ? "ALL 10 LEVELS COMPLETE!" : "LEVEL COMPLETE!");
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

    public void setFullscreen(boolean fullScreen, Obstacle obstacle, Snake snek, Coin coin) {
        fullsize = fullScreen;
        resizeBoard(viewportWidth, viewportHeight, obstacle, snek, coin);
    }

    /** Recalculates from the original layout rather than repeatedly multiplying canvas dimensions. */
    public void resizeBoard(double width, double height, Obstacle obstacle, Snake snek, Coin coin) {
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
        drawGrid(coin, snek, obstacle);
    }

    public void drawGrid(Coin coin, Snake snek, Obstacle obstacle) {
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
        if (coin != null) {
            BoardLayout.Cell cell = boardLayout.bounds(coin.getPos());
            gc.save();
            try {
                gc.translate(cell.x() + cell.size() / 2, cell.y() + cell.size() / 2);
                gc.scale(cell.size(), cell.size());
                BoardArtwork.coin(gc, coin);
            } finally { gc.restore(); }
        }

        for (SnakeSprites.Part part : SnakeSprites.layout(snek.getBody(), snek.getHead(),
                snek.getSnakeDir(), snek.getBodyDirections())) {
            drawPart(part);
        }

        if (obstacle != null) {
            gc.setFill(javafx.scene.paint.Color.web("#b05b78"));
            for (Point point : obstacle.getObstacles()) {
                BoardLayout.Cell cell = boardLayout.bounds(point);
                gc.fillRect(cell.x(), cell.y(), cell.size(), cell.size());
            }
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

    public void gameOver(Snake snek) {
        if (snek.getDead() && !gameOverVis) {
            gameOverVis = true;
            gameOverLabel.setVisible(true);
        } else if (!snek.getDead() && gameOverVis) {
            gameOverLabel.setVisible(false);
            gameOverVis = false;
        }
    }

    public void gameWon() {
        if (game.gameWon() && !gameWonVis) {
            gameWonVis = true;
            gameWonLabel.setVisible(true);
        } else if (!game.gameWon() && gameWonVis) {
            gameWonVis = false;
            gameWonLabel.setVisible(false);
        }
    }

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

    /** Displays the pause/ready state without covering a completed game's result. */
    public void showSessionState(SessionControls.State state) {
        sessionState = state;
        if (statusLabel == null) return;
        statusLabel.setText(state == SessionControls.State.PAUSED
                ? "PAUSED\nPress an arrow key to resume" : "Press an arrow key to start");
        statusLabel.setVisible(state == SessionControls.State.PAUSED || state == SessionControls.State.READY);
    }

    public void updateBestScore(int best, boolean newRecord) {
        displayedBest = best;
        if (bestScoreLabel != null && game.getLevel() != null) { bestScoreLabel.setText(game.getLevel().toString()); return; }
        if (bestScoreLabel != null) bestScoreLabel.setText("Best: " + best + (newRecord ? " · new record!" : ""));
    }

    public void showScoreSave(boolean saved) {
        scoreSaved = saved;
        if (scoreSaveLabel == null) return;
        scoreSaveLabel.setText(saved ? "Local high scores updated."
                : "Score kept for this session. Open High Scores to retry local saving.");
        scoreSaveLabel.setManaged(true);
        scoreSaveLabel.setVisible(true);
    }

    public void clearScoreSave() {
        scoreSaved = null;
        if (scoreSaveLabel == null) return;
        scoreSaveLabel.setText("");
        scoreSaveLabel.setManaged(false);
        scoreSaveLabel.setVisible(false);
    }

    /** Keeps temporary-effect lifetime and persistent obstacles visible during play. */
    public void updateEffects(Coin collected, Obstacle obstacle) {
        String effect;
        if (!game.isPowerUp()) effect = "Power-ups disabled";
        else if (collected instanceof RainbowCoin) effect = "Speed boost until the next coin";
        else if (collected instanceof BlueCoin) effect = "Edge wrapping until the next coin";
        else effect = "No temporary power-up";
        effectLabel.setText(effect + " | Obstacles: " + obstacle.getObstacles().size());
    }

}
