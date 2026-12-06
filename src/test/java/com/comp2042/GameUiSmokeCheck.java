package com.comp2042;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.awt.Point;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.animation.Animation;
import javafx.animation.Timeline;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.Window;

/** Optional desktop integration check; excluded from normal headless JUnit execution. */
public class GameUiSmokeCheck {
    static class CountingSnake extends Snake {
        int snapshots;
        CountingSnake(Obstacle obstacles) { super(20, 20, false, obstacles); }
        @Override public ArrayList<Point> getBody() { snapshots++; return super.getBody(); }
    }

    static void checkRendering(GameView view) throws Exception {
        Obstacle obstacles = new Obstacle(20, 20);
        CountingSnake snake = new CountingSnake(obstacles);
        for (int i = 0; i < 9; i++) {
            Point next = snake.getHead(); next.translate(-1, 0); snake.move('L', next);
        }
        Point turn = snake.getHead(); turn.translate(0, 1); snake.move('D', turn);
        view.drawGrid(null, snake, obstacles);
        check(snake.snapshots == 1, "Rendering must obtain exactly one body snapshot per frame");
        for (int i = 0; i < 20; i++) view.drawGrid(null, snake, obstacles);
        check(snake.snapshots == 21, "Body copying must remain once per frame as the snake grows");

        check(view.gc.getTransform().getMxx() == 1 && view.gc.getTransform().getMyy() == 1
                && view.gc.getTransform().getTx() == 0 && view.gc.getTransform().getTy() == 0,
                "Sprite rotations must not leak into the next drawing operation");
    }
    static void check(boolean value, String message) { if (!value) throw new AssertionError(message); }
    static Object field(Object object, String name) throws Exception {
        Field field = object.getClass().getDeclaredField(name); field.setAccessible(true); return field.get(object);
    }
    static GameController controller(Stage gameStage) throws Exception {
        return (GameController) captured(gameStage.getScene().getOnKeyPressed(), GameController.class);
    }

    private static Object captured(Object callback, Class<?> type) throws Exception {
        for (Field field : callback.getClass().getDeclaredFields()) {
            if (field.getType() == type) {
                field.setAccessible(true);
                return field.get(callback);
            }
        }
        throw new AssertionError("Handler does not capture " + type.getSimpleName());
    }
    static void key(Scene scene, KeyCode code) {
        scene.getOnKeyPressed().handle(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false));
    }

    static void setCoin(GameController controller, Coin coin, Point position) throws Exception {
        setCoinLocation(coin, position);
        Field current = GameController.class.getDeclaredField("coin"); current.setAccessible(true); current.set(controller, coin);
    }

    private static void setCoinLocation(Coin coin, Point position) throws Exception {
        Field location = Coin.class.getDeclaredField("pos");
        location.setAccessible(true);
        location.set(coin, position);
    }

    static void tick(GameController controller) throws Exception {
        var tick = GameController.class.getDeclaredMethod("tick"); tick.setAccessible(true); tick.invoke(controller);
    }

    static GameController round(Game game) throws Exception {
        return round(game, new HighScoreStore(java.nio.file.Files.createTempDirectory("snake-ui-scores-").resolve("scores.properties")));
    }

    static GameController round(Game game, HighScoreStore scores) throws Exception {
        return round(game, scores, new GameSounds(cue -> { }));
    }

    static GameController round(Game game, HighScoreStore scores, GameSounds sounds) throws Exception {
        Obstacle obstacles = new Obstacle(game.getWidth(), game.getHeight());
        obstacles.reset(game.getLevel());
        Snake snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacles);
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snake, obstacles);
        GameView view = new GameView(game);
        view.makeScene(snake, coin);
        return new GameController(snake, coin, game, view, obstacles, new Stage(), scores, new CampaignMedals(null), sounds);
    }

    static void checkComboAndScoreLifecycle() throws Exception {
        AtomicLong time = new AtomicLong();
        Game game = new Game(5, 2, true, 'N', new ComboScoring(time::get));
        var file = java.nio.file.Files.createTempDirectory("snake-ui-persistence-").resolve("scores.properties");
        HighScoreStore scores = new HighScoreStore(file);
        List<GameSounds.Cue> played = new ArrayList<>();
        GameSounds sounds = new GameSounds(played::add);
        GameController controller = round(game, scores, sounds);
        GameView view = (GameView) field(controller, "gameView");
        Scene scene = new Scene(new StackPane(view.gridCanvas)); scene.setOnKeyPressed(controller::handle);
        try {
            Snake snake = (Snake) field(controller, "snek"); Obstacle obstacles = (Obstacle) field(controller, "obstacle");
            setCoin(controller, new Coin(5, 2, snake, obstacles), new Point(1, 1));
            key(scene, KeyCode.LEFT); tick(controller);
            check(played.equals(List.of(GameSounds.Cue.PICKUP)), "Coin collection did not play its sound");
            sounds.toggle();
            time.addAndGet(java.time.Duration.ofSeconds(2).toNanos());
            setCoin(controller, new GoldCoin(5, 2, snake, obstacles), new Point(0, 1)); tick(controller);
            check(played.size() == 1, "A muted coin still played a sound");
            check(game.getScorePoints() == 35 && view.comboLabel.getText().contains("×2"), "Combo award/HUD is incorrect");
            controller.pause();
            time.addAndGet(java.time.Duration.ofMinutes(1).toNanos());
            check(game.getCombo().remaining().equals(java.time.Duration.ofSeconds(5)), "Pause consumed combo time");
            check(((Timeline) field(controller, "hud")).getStatus() == Animation.Status.STOPPED, "Paused HUD clock kept running");
            key(scene, KeyCode.UP); time.addAndGet(java.time.Duration.ofSeconds(1).toNanos());
            setCoin(controller, new Coin(5, 2, snake, obstacles), new Point(0, 0)); tick(controller);
            check(game.getScorePoints() == 50, "Resumed combo did not award x3");
            time.addAndGet(java.time.Duration.ofSeconds(5).toNanos());
            var refresh = GameController.class.getDeclaredMethod("refreshHud"); refresh.setAccessible(true); refresh.invoke(controller);
            check(view.comboLabel.getText().contains("×1"), "Combo HUD did not expire");
            controller.restart(); controller.close(); controller.close();
            var saved = new HighScoreStore(file).snapshot(game.getScoreMode()).entries();
            check(saved.size() == 1 && saved.get(0).points() == 50 && saved.get(0).bestCombo() == 3,
                    "Restart/close lost or duplicated the completed round");
        } finally { controller.close(); }
    }

    static void checkHighScoreMenu(ViewManager views) {
        var root = views.getPrimaryStage().getScene().getRoot();
        root.applyCss(); root.layout();
        for (var node : root.lookup("#mainContent").lookupAll(".button")) {
            check(node.localToScene(node.getBoundsInLocal()).getMaxY() <= views.getPrimaryStage().getScene().getHeight(),
                    "Main menu button is clipped after adding High Scores");
        }
        ((Button) root.lookupAll(".button").stream().filter(n -> n instanceof Button b && b.getText().equals("High Scores"))
                .findFirst().orElseThrow()).fire();
        var scoresPane = (javafx.scene.layout.VBox) root.lookup("#scoresContent");
        var table = (javafx.scene.control.TableView<?>) root.lookup("#highScoresTable");
        check(scoresPane.isVisible() && table.getItems().size() == 1, "High Scores page did not open with the current mode");
        check(((HighScoreEntry) table.getItems().get(0)).points() == 100, "Wrong leaderboard mode");
        @SuppressWarnings("unchecked") var difficulty = (javafx.scene.control.ComboBox<String>) root.lookup("#scoreDifficultyChoice");
        difficulty.setValue("Easy");
        ((javafx.scene.control.CheckBox) root.lookup("#scorePowerUpsChoice")).fire();
        check(table.getItems().size() == 1 && ((HighScoreEntry) table.getItems().get(0)).points() == 200, "Leaderboard filters did not refresh");
        difficulty.setValue("Hard");
        check(table.getItems().isEmpty(), "An empty leaderboard retained another difficulty's scores");
        ((Button) scoresPane.lookupAll(".button").stream().filter(n -> n instanceof Button b && b.getText().equals("Back"))
                .findFirst().orElseThrow()).fire();
        check(root.lookup("#mainContent").isVisible(), "High Scores back did not return to the menu");
    }

    static void checkRoundCompletion() throws Exception {
        Game game = new Game(3, 1, false, 'N');
        var file = java.nio.file.Files.createTempDirectory("snake-ui-audio-").resolve("scores.properties");
        List<GameSounds.Cue> played = new ArrayList<>();
        GameController controller = round(game, new HighScoreStore(file), new GameSounds(played::add));
        GameView view = (GameView) field(controller, "gameView");
        Scene scene = new Scene(new StackPane(view.gridCanvas)); scene.setOnKeyPressed(controller::handle);
        try {
            key(scene, KeyCode.LEFT); tick(controller);
            Timeline clock = (Timeline) field(controller, "animation");
            check(game.gameWon() && game.getScorePoints() == 5, "Final collection must win and score immediately");
            check(view.gameWonLabel.isVisible(), "Win label is missing");
            check(field(controller, "coin") == null, "Won board must not spawn another coin");
            check(clock.getStatus() == Animation.Status.STOPPED, "Winning must stop the clock");
            check(played.equals(List.of(GameSounds.Cue.CLEAR)), "Winning did not play the clear sound once");
            key(scene, KeyCode.KP_UP);
            check(clock.getStatus() == Animation.Status.STOPPED, "Won game resumed from input");
            controller.restart();
            check(!game.gameWon() && game.getScorePoints() == 0 && !view.gameWonLabel.isVisible(), "Won game did not restart cleanly");
            key(scene, KeyCode.UP);
            tick(controller);
            check(view.gameOverLabel.isVisible() && !view.gameWonLabel.isVisible(), "Collision did not show the loss outcome");
            check(clock.getStatus() == Animation.Status.STOPPED, "Collision did not stop the movement clock");
            tick(controller);
            check(played.equals(List.of(GameSounds.Cue.CLEAR, GameSounds.Cue.CRASH)),
                    "The crash sound was missing or repeated");
            check(!view.statusLabel.isVisible(), "The ready/pause overlay covered a completed round");
            controller.restart();
            check(!view.gameOverLabel.isVisible() && view.statusLabel.isVisible(), "Restart did not clear the loss outcome");
        } finally { controller.close(); }
    }

    static void checkPowerUpExpiryAndSmallBoardSilver() throws Exception {
        Game game = new Game(5, 2, true, 'N');
        GameController controller = round(game);
        Scene scene = new Scene(new StackPane(((GameView) field(controller, "gameView")).gridCanvas));
        scene.setOnKeyPressed(controller::handle);
        try {
            Snake snake = (Snake) field(controller, "snek"); Obstacle obstacles = (Obstacle) field(controller, "obstacle");
            setCoin(controller, new BlueCoin(5, 2, snake, obstacles), new Point(1, 1));
            key(scene, KeyCode.LEFT); tick(controller);
            setCoin(controller, new Coin(5, 2, snake, obstacles), new Point(0, 1)); tick(controller); tick(controller);
            check(snake.getDead(), "Blue wrapping did not expire on the next ordinary coin");
            controller.restart();
            snake = (Snake) field(controller, "snek");
            setCoin(controller, new RainbowCoin(5, 2, snake, obstacles), new Point(1, 1));
            key(scene, KeyCode.LEFT); tick(controller);
            Timeline clock = (Timeline) field(controller, "animation");
            check(clock.getRate() == game.getSpeed() + 5, "Rainbow did not increase speed");
            setCoin(controller, new Coin(5, 2, snake, obstacles), new Point(0, 1)); tick(controller);
            check(clock.getRate() == game.getSpeed(), "Rainbow speed did not expire on the next coin");
            controller.restart();
            snake = (Snake) field(controller, "snek");
            setCoin(controller, new SilverCoin(5, 2, snake, obstacles), new Point(1, 1));
            key(scene, KeyCode.LEFT); tick(controller);
            check(game.getScorePoints() == 5 && !obstacles.getObstacles().isEmpty(), "Silver failed on a small supported board");
            check(BoardCells.allFreeCellsConnected(5, 2, obstacles.getObstacles(), snake.getHead()), "Silver disconnected the board");
            controller.restart();
            check(obstacles.getObstacles().isEmpty() && clock.getRate() == game.getSpeed(), "Restart retained power-up state");
        } finally { controller.close(); }
    }
    static void play(ViewManager views) {
        Button play = (Button) views.getPrimaryStage().getScene().getRoot().lookupAll(".button").stream()
            .filter(n -> n instanceof Button b && b.getText().equals("Play")).findFirst().orElseThrow();
        play.fire();
    }

    static void checkCampaignTransition(ViewManager views) throws Exception {
        Button levels = button(views.getPrimaryStage().getScene(), "Levels");
        Platform.runLater(() -> {
            for (Window window : Window.getWindows()) {
                if (window.getScene().getRoot() instanceof DialogPane dialog) {
                    ((Button) dialog.lookupButton(ButtonType.OK)).fire();
                    return;
                }
            }
        });
        levels.fire();

        Stage stage = views.getGameStage();
        Scene firstScene = stage.getScene();
        GameController first = controller(stage);
        GameView firstView = (GameView) field(first, "gameView");
        Game firstGame = (Game) field(first, "game");
        Button sound = (Button) firstScene.lookup("#soundButton");
        check(sound.getText().equals("Sound on"), "Sound should start enabled");
        sound.fire();
        check(sound.getText().equals("Sound off"), "Sound button did not mute the game");
        checkCampaignFocus(firstScene, first);
        key(firstScene, KeyCode.LEFT);
        collectAdjacentCampaignCoin(firstScene, first, (Coin) field(first, "coin"));
        check(firstView.effectLabel.getText().equals("Barriers: 2"), "The first coin did not spawn barriers");
        Coin original = (Coin) field(first, "coin");
        Coin extra = (Coin) field(first, "extraCoin");
        check(extra != null && !original.getPos().equals(extra.getPos()), "Two distinct coins did not spawn");
        checkExtraCoinDrawing(first, firstView, original, extra);
        Point originalPosition = original.getPos();
        collectAdjacentCampaignCoin(firstScene, first, extra);
        check(firstGame.getCollected() == 2, "The extra coin did not count toward the target");
        check(field(first, "coin") == original && original.getPos().equals(originalPosition),
                "Collecting the extra coin moved the original coin");
        for (int collected = 2; collected < firstGame.getLevel().target(); collected++) {
            collectAdjacentCampaignCoin(firstScene, first, (Coin) field(first, "coin"));
        }
        check(field(first, "coin") == null && field(first, "extraCoin") == null, "A won level retained coins");
        check(firstView.scoreSaveLabel.getText().contains("Medal: Gold"), "A winning five-coin chain did not show Gold");
        check(views.getCampaignMedals().bestFor(firstGame.getLevel()) == CampaignMedals.Medal.GOLD,
                "The level chooser store did not receive the earned medal");
        check(button(firstScene, "Next level").isVisible(), "Winning did not expose level progression");
        button(firstScene, "Next level").fire();

        GameController second = controller(stage);
        Game secondGame = (Game) field(second, "game");
        check(secondGame.getLevel().number() == 2, "Next level did not open level 2");
        Obstacle reefs = (Obstacle) field(second, "obstacle");
        check(reefs.getObstacles().equals(secondGame.getLevel().wallCells()), "Level 2 reefs were not loaded");
        Scene secondScene = stage.getScene();
        check(((Button) secondScene.lookup("#soundButton")).getText().equals("Sound off"),
                "The next level lost the mute setting");
        key(secondScene, KeyCode.LEFT);
        collectAdjacentCampaignCoin(secondScene, second, (Coin) field(second, "coin"));
        Coin survivingExtra = (Coin) field(second, "extraCoin");
        check(survivingExtra != null, "Level 2 did not receive an extra coin");
        Point extraPosition = survivingExtra.getPos();
        collectAdjacentCampaignCoin(secondScene, second, (Coin) field(second, "coin"));
        check(field(second, "coin") == survivingExtra && survivingExtra.getPos().equals(extraPosition),
                "Collecting the original coin moved the extra coin");
        second.restart();
        check(field(second, "extraCoin") == null, "Restart retained an extra coin");
        check(reefs.getObstacles().equals(secondGame.getLevel().wallCells()), "Restart changed the authored layout");
        check(((SessionControls) field(first, "controls")).getState() == SessionControls.State.CLOSED,
                "The previous level was not closed");
        boolean oldFullscreen = (boolean) field(firstView, "fullsize");
        Button fullscreen = (Button) secondScene.lookup("#fullscreenButton");
        check(fullscreen.getText().equals("Fullscreen"), "Fullscreen button was not ready");
        fullscreen.fire();
        check(stage.isFullScreen() != oldFullscreen, "Stage did not change fullscreen state");
        check(fullscreen.getText().equals("Exit fullscreen"), "Fullscreen button did not show the exit action");
        check((boolean) field(firstView, "fullsize") == oldFullscreen, "A closed level still received fullscreen events");
        check((boolean) field(field(second, "gameView"), "fullsize") == stage.isFullScreen(),
                "The active level missed the fullscreen change");
        key(secondScene, KeyCode.F11);
        check(!stage.isFullScreen() && fullscreen.getText().equals("Fullscreen"), "F11 did not restore windowed mode");
        key(stage.getScene(), KeyCode.ESCAPE);
    }

    private static void checkExtraCoinDrawing(GameController controller, GameView view, Coin first, Coin extra)
            throws Exception {
        Snake snake = (Snake) field(controller, "snek");
        Obstacle obstacles = (Obstacle) field(controller, "obstacle");
        BoardLayout layout = (BoardLayout) field(view, "boardLayout");
        BoardLayout.Cell cell = layout.bounds(extra.getPos());
        int x = (int) (cell.x() + cell.size() / 2);
        int y = (int) (cell.y() + cell.size() / 2);
        int withExtra = view.gridCanvas.snapshot(null, null).getPixelReader().getArgb(x, y);
        view.drawGrid(first, snake, obstacles);
        int withoutExtra = view.gridCanvas.snapshot(null, null).getPixelReader().getArgb(x, y);
        check(withExtra != withoutExtra, "The extra coin was not drawn");
        controller.resizeBoard(view.gridCanvas.getWidth(), view.gridCanvas.getHeight());
        int resized = view.gridCanvas.snapshot(null, null).getPixelReader().getArgb(x, y);
        check(resized == withExtra, "Resizing dropped the extra coin");
    }

    private static void collectAdjacentCampaignCoin(Scene scene, GameController controller, Coin target) throws Exception {
        Snake snake = (Snake) field(controller, "snek");
        Obstacle obstacles = (Obstacle) field(controller, "obstacle");
        SessionControls controls = (SessionControls) field(controller, "controls");
        Coin first = (Coin) field(controller, "coin");
        Coin other = target == first ? (Coin) field(controller, "extraCoin") : first;
        int before = ((Game) field(controller, "game")).getCollected();
        for (Direction direction : Direction.values()) {
            if (!controls.getDirection().canTurnTo(direction)) continue;
            Point next = direction.destinationFrom(snake.getHead());
            if (next.x < 0 || next.x >= Level.SIZE || next.y < 0 || next.y >= Level.SIZE) continue;
            if (obstacles.occupies(next) || snake.getBody().contains(next)
                    || (other != null && next.equals(other.getPos()))) continue;
            key(scene, KeyCode.valueOf(direction.name()));
            setCoinLocation(target, next);
            tick(controller);
            check(((Game) field(controller, "game")).getCollected() == before + 1, "The adjacent coin was not collected");
            return;
        }
        throw new AssertionError("No safe move in the campaign smoke check");
    }

    static void checkCampaignFocus(Scene scene, GameController controller) throws Exception {
        Game game = (Game) field(controller, "game");
        GameView view = (GameView) field(controller, "gameView");
        Timeline clock = (Timeline) field(controller, "animation");
        setCoin(controller, (Coin) field(controller, "coin"), new Point(19, 19));
        key(scene, KeyCode.SPACE);
        check(view.bestScoreLabel.getText().contains("Focus ready"), "Space spent focus before the round started");
        key(scene, KeyCode.LEFT);
        key(scene, KeyCode.SPACE);
        check(clock.getRate() == game.getSpeed() / 2, "Focus did not halve the game speed");
        check(view.bestScoreLabel.getText().contains("8 moves"), "Focus counter did not start at eight");
        key(scene, KeyCode.P);
        tick(controller);
        check(view.bestScoreLabel.getText().contains("8 moves"), "Pause consumed a focus step");
        key(scene, KeyCode.LEFT);
        for (int step = 0; step < 7; step++) tick(controller);
        check(clock.getRate() == game.getSpeed() / 2, "Focus expired early");
        tick(controller);
        check(clock.getRate() == game.getSpeed(), "Focus did not expire after eight moves");
        key(scene, KeyCode.SPACE);
        check(clock.getRate() == game.getSpeed(), "Focus was reusable before restart");
        controller.restart();
        check(view.bestScoreLabel.getText().contains("Focus ready"), "Restart did not replenish focus");
    }

    private static Button button(Scene scene, String caption) {
        return scene.getRoot().lookupAll(".button").stream()
                .filter(node -> node instanceof Button button && button.getText().equals(caption))
                .map(Button.class::cast).findFirst().orElseThrow();
    }
    static void runChecks() throws Exception {
        for (Level level : Level.ALL) {
            Game game = new Game(level);
            var file = java.nio.file.Files.createTempDirectory("snake-level-check-").resolve("scores.properties");
            HighScoreStore scores = new HighScoreStore(file);
            GameController campaign = round(game, scores);
            try {
                GameView view = (GameView) field(campaign, "gameView");
                Snake snake = (Snake) field(campaign, "snek");
                Obstacle obstacles = (Obstacle) field(campaign, "obstacle");
                for (int i = 1; i < level.target(); i++) game.incScore();
                Point next = snake.getHead(); next.translate(-1, 0);
                setCoin(campaign, new Coin(20, 20, snake, obstacles), next);
                Scene levelScene = new Scene(new StackPane(view.gridCanvas));
                levelScene.setOnKeyPressed(campaign::handle);
                key(levelScene, KeyCode.LEFT); tick(campaign);
                check(game.gameWon() && view.gameWonLabel.isVisible(), "Level did not complete at its coin target");
                check(view.scoreLabel.getText().contains(level.target() + " / " + level.target()), "Level progress HUD is incorrect");
                campaign.restart();
                check(!game.gameWon() && game.getCollected() == 0, "Level restart retained progress");
                check(scores.snapshot(game.getScoreMode()).entries().isEmpty(), "Level score leaked into Classic leaderboard");
            } finally { campaign.close(); }
        }
        checkRoundCompletion();
        checkPowerUpExpiryAndSmallBoardSilver();
        checkComboAndScoreLifecycle();
        HighScoreStore menuScores = new HighScoreStore(java.nio.file.Files.createTempDirectory("snake-menu-scores-").resolve("scores.properties"));
        menuScores.record(new ScoreMode('N', true, 20, 20), 100, 2);
        menuScores.record(new ScoreMode('E', false, 20, 20), 200, 4);
        new Main(menuScores, new CampaignMedals(null)).start(new Stage());
        ViewManager views = Main.getViewManager();
        checkHighScoreMenu(views);
        checkCampaignTransition(views);
        play(views);
        Stage gameStage = views.getGameStage();
        Scene scene = gameStage.getScene();
        scene.getRoot().applyCss(); scene.getRoot().layout();
        GameController controller = controller(gameStage);
        GameView view = (GameView) field(controller, "gameView");
        Timeline clock = (Timeline) field(controller, "animation");
        check(view.statusLabel.isVisible(), "Start prompt is missing");
        BorderPane root = (BorderPane) scene.getRoot();
        StackPane area = (StackPane) root.getCenter();
        check(view.gridCanvas.getWidth() <= area.getWidth(), "Board is clipped horizontally");
        check(view.gridCanvas.getHeight() <= area.getHeight(), "Board overlaps help footer");
        checkRendering(view);
        key(scene, KeyCode.KP_UP);
        check(clock.getStatus() == Animation.Status.RUNNING, "Arrow did not start clock");
        key(scene, KeyCode.P);
        check(clock.getStatus() == Animation.Status.STOPPED, "Pause did not stop clock");
        check(view.statusLabel.isVisible() && view.statusLabel.getText().contains("PAUSED"), "Pause prompt missing");
        key(scene, KeyCode.UP);
        check(!view.statusLabel.isVisible(), "Pause overlay did not clear on resume");
        controller.fullscreenChanged(true);
        controller.resizeBoard(800, 700);
        check(view.gridCanvas.getWidth() == 700 && view.gridCanvas.getHeight() == 700, "Fullscreen board doesn't fit viewport");
        controller.fullscreenChanged(false);
        check(view.gridCanvas.getWidth() == 400 && view.gridCanvas.getHeight() == 400, "Windowed board didn't restore");
        key(scene, KeyCode.ESCAPE);
        check(clock.getStatus() == Animation.Status.STOPPED, "Menu return left timeline active");
        check(!gameStage.isShowing() && views.getPrimaryStage().isShowing(), "Menu return didn't swap windows");
        key(scene, KeyCode.DOWN);
        check(clock.getStatus() == Animation.Status.STOPPED, "Closed session resumed from late input");
        play(views);
        Stage secondStage = views.getGameStage();
        GameController second = controller(secondStage);
        SessionControls controls = (SessionControls) field(second, "controls");
        check(controls.getDirection() == Direction.LEFT && controls.getState() == SessionControls.State.READY, "New game inherited old session state");
        key(secondStage.getScene(), KeyCode.DOWN);
        Timeline secondClock = (Timeline) field(second, "animation");
        secondStage.close();
        check(secondClock.getStatus() == Animation.Status.STOPPED, "Closing window left timeline active");
        check(((Timeline) field(second, "hud")).getStatus() == Animation.Status.STOPPED, "Closed HUD clock kept running");
        System.out.println("PASS: campaign progression, classic gameplay, audio cues, mute and fullscreen");
    }
    public static void main(String[] args) throws Exception {
        Platform.startup(() -> Platform.setImplicitExit(false));
        CountDownLatch done = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Platform.runLater(() -> { try { runChecks(); } catch (Throwable t) { failure.set(t); }
            finally { for (Window window : new ArrayList<>(Window.getWindows())) window.hide(); done.countDown(); Platform.exit(); } });
        if (!done.await(30, TimeUnit.SECONDS)) throw new AssertionError("Integration probe timed out");
        if (failure.get() != null) throw new AssertionError("Integration probe failed", failure.get());
    }
}
