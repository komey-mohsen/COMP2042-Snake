package com.comp2042;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Random;

/** Runs the movement clock, handles player input, and records round results. */
public class GameController {
    private static final int BARRIER_INTERVAL = 3;
    private static final int EXTRA_COIN_INTERVAL = 4;

    private Snake snek;
    private Coin coin;
    private Coin extraCoin;
    private final GameView gameView;
    private final Game game;
    private final Stage stage;
    private final Obstacle obstacle;

    private final SessionControls controls;
    private final HighScoreStore highScores;
    private final CampaignMedals campaignMedals;
    private final GameSounds sounds;
    private final CampaignFocus focus;
    private final Random random = new Random();
    private boolean roundRecorded;
    private int bestAtStart;
    private double coinSpeedBonus;

    /**
     * Creates a controller backed by the default local leaderboard.
     * @param snek current snake
     * @param coin initial collectible
     * @param game round rules and scoring state
     * @param gameView view that draws the round
     * @param obstacle current obstacle layout
     * @param stage stage displaying the round
     */
    public GameController(Snake snek, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage) {
        this(snek, coin, game, gameView, obstacle, stage, HighScoreStore.local());
    }

    /**
     * Creates a controller that shares the supplied leaderboard with the menu.
     * @param snek current snake
     * @param coin initial collectible
     * @param game round rules and scoring state
     * @param gameView view that draws the round
     * @param obstacle current obstacle layout
     * @param stage stage displaying the round
     * @param highScores store used for classic round scores
     */
    public GameController(Snake snek, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage,
            HighScoreStore highScores) {
        this(snek, coin, game, gameView, obstacle, stage, highScores, new CampaignMedals(null), new GameSounds());
    }

    /**
     * Creates a controller with shared scores, medals, and sound settings.
     * @param snek current snake
     * @param coin initial collectible
     * @param game round rules and scoring state
     * @param gameView view that draws the round
     * @param obstacle current obstacle layout
     * @param stage stage displaying the round
     * @param highScores store used for classic round scores
     * @param campaignMedals progress shared with the campaign chooser
     * @param sounds sound settings and playback for this round
     */
    GameController(Snake snek, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage,
            HighScoreStore highScores, CampaignMedals campaignMedals, GameSounds sounds) {
        this.snek = snek;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;

        this.obstacle = obstacle;
        this.highScores = highScores;
        this.campaignMedals = campaignMedals;
        this.sounds = sounds;
        focus = game.getLevel() == null ? null : new CampaignFocus();
        controls = new SessionControls(this::startClock, this::stopClock);
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());
        hud.setCycleCount(Animation.INDEFINITE);
        loadBest();
        if (focus != null) gameView.showFocus(focus);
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
        if (focus == null) {
            gameView.updateBestScore(Math.max(bestAtStart, game.getScorePoints()), game.getScorePoints() > bestAtStart);
        } else {
            gameView.showFocus(focus);
        }
    }

    // A round can finish, then be restarted or closed. Record its result only once.
    private void recordRound() {
        if (roundRecorded) return;
        Level level = game.getLevel();
        if (level != null) {
            if (game.gameWon()) {
                roundRecorded = true;
                gameView.showCampaignMedal(campaignMedals.recordClear(level, game.getCombo().bestMultiplier()));
            }
            return;
        }
        if (game.getScorePoints() == 0) return;
        boolean saved = highScores.record(game.getScoreMode(), game.getScorePoints(), game.getCombo().bestMultiplier());
        roundRecorded = true;
        gameView.showScoreSave(saved);
    }

    private void tick() {
        if (controls.getState() != SessionControls.State.RUNNING) return;
        if (!snek.getDead() && !game.gameWon()) {
            var extraPosition = extraCoin == null ? null : extraCoin.getPos();
            boolean collected = snek.move(controls.getDirection(), coin.getPos(), extraPosition);
            if (focus != null && focus.stepCompleted()) updateMovementRate();
            if (collected) collectCoin(snek.getHead().equals(extraPosition) ? extraCoin : coin);
            controls.tickCompleted();
        }

        if (game.gameWon()) {
            coin = null;
            extraCoin = null;
        }
        if (snek.getDead() || game.gameWon()) {
            controls.finish();
            sounds.play(game.gameWon() ? GameSounds.Cue.CLEAR : GameSounds.Cue.CRASH);
            recordRound();
        }
        if (!snek.getDead() || snek.hitSelf()) {
            gameView.drawGrid(coin, extraCoin, snek, obstacle);
        }
        gameView.gameWon();
        gameView.gameOver(snek);
        refreshHud();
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

        if (focus != null && event.getCode() == KeyCode.SPACE) {
            if (controls.getState() == SessionControls.State.RUNNING && focus.activate()) {
                updateMovementRate();
                refreshHud();
            }
            event.consume();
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
        if (event.getCode().equals(KeyCode.F11)) toggleFullscreen();

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            close();
            Main.getViewManager().getPrimaryStage().show();
            stage.close();
        }
    }

    /** Restores the starting board, score, and timers for another attempt. */
    public void restart() {
        if (controls.getState() == SessionControls.State.CLOSED) return;
        controls.reset();
        recordRound();
        animation.jumpTo(Duration.ZERO);

        obstacle.reset(game.getLevel());
        game.resetScore();
        roundRecorded = false;
        gameView.clearScoreSave();
        loadBest();
        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);
        extraCoin = null;

        coinSpeedBonus = 0;
        if (focus != null) focus.reset();
        updateMovementRate();

        gameView.gameWon();
        gameView.gameOver(snek);
        refreshHud();
        gameView.updateEffects(null, obstacle);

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
            gameView.resizeBoard(width, height, obstacle, snek, coin, extraCoin);
        }
    }

    /**
     * Refreshes rendering for the new fullscreen state.
     * @param fullscreen Whether the stage is now fullscreen
     */
    public void fullscreenChanged(boolean fullscreen) {
        gameView.setFullscreen(fullscreen, obstacle, snek, coin, extraCoin);
    }

    /** Switches between the fullscreen and windowed views of this round. */
    void toggleFullscreen() {
        stage.setFullScreen(!stage.isFullScreen());
    }

    private void collectCoin(Coin collected) {
        powerCoin(collected);
        game.incScore();
        if (!game.gameWon()) {
            refillBoard(collected);
            sounds.play(GameSounds.Cue.PICKUP);
        }
        gameView.updateEffects(collected, obstacle);
    }

    private void refillBoard(Coin collected) {
        if (collected == coin) coin = extraCoin;
        extraCoin = null;

        Level level = game.getLevel();
        if (level != null && game.getCollected() % BARRIER_INTERVAL == 1) {
            obstacle.addCampaignBarriers(snek, coin == null ? null : coin.getPos(), level);
        }
        if (coin == null) newCoin();
        if (level != null && game.getCollected() % EXTRA_COIN_INTERVAL == 1) {
            extraCoin = Coin.spawnExtra(game.getWidth(), game.getHeight(), snek, obstacle, coin.getPos());
        }
    }

    private void powerCoin(Coin collected) {
        CoinType type = collected.type();
        coinSpeedBonus = type == CoinType.RAINBOW ? RainbowCoin.SPEED_BONUS : 0;
        updateMovementRate();
        snek.ignoreBorders(type == CoinType.BLUE);
        if (type == CoinType.SILVER) {
            int variation = Math.max(1, game.getWidth() * game.getHeight() / 20);
            int added = obstacle.newObstacles(snek, collected, random.nextInt(variation) + 3);
            game.decMaxScore(added);
        }
        game.awardCoin(collected.getPoints());
    }

    private void newCoin() {
        CoinType type = CoinType.fromRoll(random.nextInt(12), game.isPowerUp(), obstacle.count() > 0);
        coin = type.spawn(game, snek, obstacle);
    }

    private void updateMovementRate() {
        double factor = focus == null ? 1.0 : focus.rateFactor();
        animation.setRate((game.getSpeed() + coinSpeedBonus) * factor);
    }
}
