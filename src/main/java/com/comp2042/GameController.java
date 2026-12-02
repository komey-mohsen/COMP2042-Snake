package com.comp2042;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Random;

/** Coordinates input, timed movement, round completion, and leaderboard recording. */
public class GameController {
    private Snake snek;
    private Coin coin;
    private GameView gameView;
    private Game game;
    private Stage stage;
    private Obstacle obstacle;

    private final SessionControls controls;
    private final HighScoreStore highScores;
    private boolean roundRecorded;
    private int bestAtStart;

    public GameController(Snake snek, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage) {
        this(snek, coin, game, gameView, obstacle, stage, HighScoreStore.local());
    }

    public GameController(Snake snek, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage,
            HighScoreStore highScores) {
        this.snek = snek;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;

        this.obstacle = obstacle;
        this.highScores = highScores;
        controls = new SessionControls(this::startClock, this::stopClock);
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());
        hud.setCycleCount(Animation.INDEFINITE);
        loadBest();
    }

    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));
    private final Timeline hud = new Timeline(new KeyFrame(Duration.millis(100), event -> refreshHud()));

    private void startClock() {
        game.getCombo().resume();
        animation.play();
        hud.play();
    }

    private void stopClock() {
        animation.stop();
        hud.stop();
        game.getCombo().pause();
    }

    private void loadBest() {
        if (game.getLevel() != null) return;
        var snapshot = highScores.snapshot(game.getScoreMode());
        bestAtStart = snapshot.entries().isEmpty() ? 0 : snapshot.entries().get(0).points();
        gameView.updateBestScore(bestAtStart, false);
        if (snapshot.pending() || !snapshot.storageAvailable()) gameView.showScoreSave(false);
    }

    private void refreshHud() {
        gameView.showSessionState(controls.getState());
        gameView.updateScoreLabel();
        gameView.updateBestScore(Math.max(bestAtStart, game.getScorePoints()), game.getScorePoints() > bestAtStart);
    }

    /** Saves once per round; storage failures stay pending in the shared store and never end gameplay. */
    private void recordRound() {
        if (game.getLevel() != null) return;
        if (roundRecorded || game.getScorePoints() == 0) return;
        boolean saved = highScores.record(game.getScoreMode(), game.getScorePoints(), game.getCombo().bestMultiplier());
        roundRecorded = true;
        gameView.showScoreSave(saved);
    }

    private void tick() {
        if (controls.getState() != SessionControls.State.RUNNING) return;
        if (snek.getDead() || game.gameWon()) {
            controls.finish();
            recordRound();
            return;
        } else {

            boolean collected = snek.move(controls.getDirection().name().charAt(0), coin.getPos());
            if (collected) {
                powerCoin();
                game.incScore();
                if (game.gameWon()) {
                    controls.finish();
                    recordRound();
                    gameView.showSessionState(controls.getState());
                    coin = null;
                    gameView.gameWon();
                    refreshHud();
                    gameView.drawGrid(coin, snek, obstacle);
                    return;
                }
                newCoin();
            }

            controls.tickCompleted();
            if (snek.getDead()) { controls.finish(); recordRound(); }
            gameView.showSessionState(controls.getState());

            if (!snek.getDead() || snek.hitSelf()) {
                gameView.drawGrid(coin, snek, obstacle);
            }

            gameView.gameWon();
            gameView.gameOver(snek);
            refreshHud();
        }
    }

    /**
     * Routes a key press to movement or a round action.
     * @param event JavaFX key event to process
     */
    public void handle(KeyEvent event) {
        if (controls.getState() == SessionControls.State.CLOSED) return;
        boolean finished = snek.getDead() || game.gameWon();
        Direction requested = GameKeys.directionFor(event.getCode());
        if (!finished && requested != null) {
            controls.requestDirection(requested);
            refreshHud();
        }

        if (event.getCode().equals(KeyCode.P)) {
            pause();
        }

        if (event.getCode().equals(KeyCode.TAB) || event.getCode().equals(KeyCode.R)) {
            restart();
            event.consume();
        }

        if (event.getCode().equals(KeyCode.PLUS) || event.getCode().equals(KeyCode.ADD)
                || (event.getCode().equals(KeyCode.EQUALS) && event.isShiftDown())) {
            stage.setFullScreen(true);
        }

        if (event.getCode().equals(KeyCode.MINUS) || event.getCode().equals(KeyCode.SUBTRACT)) {
            stage.setFullScreen(false);
        }
        if (event.getCode().equals(KeyCode.F11)) stage.setFullScreen(!stage.isFullScreen());

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            close();
            Main.getViewManager().getPrimaryStage().show();
            stage.close();
        }
    }

    /** Resets entities, scoring, timers, and effects for another attempt. */
    public void restart() {
        if (controls.getState() == SessionControls.State.CLOSED) return;
        controls.reset();
        recordRound();
        animation.jumpTo(Duration.ZERO);

        obstacle.reset();
        game.resetScore();
        roundRecorded = false;
        gameView.clearScoreSave();
        loadBest();
        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        animation.setRate(game.getSpeed());

        gameView.gameWon();
        gameView.gameOver(snek);
        refreshHud();
        gameView.updateEffects(null, obstacle);
        gameView.showSessionState(controls.getState());

        gameView.drawGrid(coin, snek, obstacle);
    }

    /** Pauses only this window's round. */
    public void pause() {
        controls.pause();
        refreshHud();
    }

    /** Stops a session when its window is closed or hidden. */
    public void close() {
        controls.close();
        recordRound();
    }

    /**
     * Updates board rendering for the available viewport.
     * @param width Available width in pixels
     * @param height Available height in pixels
     */
    public void resizeBoard(double width, double height) {
        if (controls.getState() != SessionControls.State.CLOSED) {
            gameView.resizeBoard(width, height, obstacle, snek, coin);
        }
    }

    /**
     * Refreshes rendering for the new fullscreen state.
     * @param fullscreen Whether the stage is now fullscreen
     */
    public void fullscreenChanged(boolean fullscreen) {
        gameView.setFullscreen(fullscreen, obstacle, snek, coin);
    }

    private void powerCoin() {
        animation.setRate(game.getSpeed());
        snek.ignoreBorders(false);
        if (coin.getClass().equals(RainbowCoin.class)) {
            RainbowCoin tempCoin = (RainbowCoin) coin;
            animation.setRate(game.getSpeed() + tempCoin.getSpeedBonus());
        } else if (coin.getClass().equals(SilverCoin.class)){
            Random rnd = new Random();
            int variation = Math.max(1, game.getWidth() * game.getHeight() / 20);
            int added = obstacle.newObstacles(snek, coin, rnd.nextInt(variation) + 3);
            game.decMaxScore(added);
        } else if (coin.getClass().equals(BlueCoin.class)) {
            snek.ignoreBorders(true);
        }
        game.awardCoin(coin.getPoints());
        gameView.updateEffects(coin, obstacle);
    }

    private void newCoin() {
        CoinType type = CoinType.fromRoll(new Random().nextInt(12), game.isPowerUp(), !obstacle.getObstacles().isEmpty());
        coin = switch (type) {
            case GOLD -> new GoldCoin(game.getWidth(), game.getHeight(), snek, obstacle);
            case RAINBOW -> new RainbowCoin(game.getWidth(), game.getHeight(), snek, obstacle);
            case BLUE -> new BlueCoin(game.getWidth(), game.getHeight(), snek, obstacle);
            case SILVER -> new SilverCoin(game.getWidth(), game.getHeight(), snek, obstacle);
            case NORMAL -> new Coin(game.getWidth(), game.getHeight(), snek, obstacle);
        };
    }
}
