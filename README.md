# COMP2042 Snake

[GitHub repository](https://github.com/komey-mohsen/COMP2042-Snake)

This JavaFX project maintains and extends the [coursework starter](https://github.com/kooitt/CW2026).

## Compile, test, and run

Install JDK 25 and set `JAVA_HOME` to its installation directory. The Maven Wrapper downloads Maven and project dependencies on the first build.

1. Clone the repository and open the root folder.
2. On Windows, run `.\mvnw.cmd clean package`. On macOS or Linux, run `./mvnw clean package`.
3. Run `java -jar target/snake-javafx.jar`. On Windows, `Run Game.cmd` also locates Java, builds the JAR, and starts the application.

The wrapper runs the JUnit suite during packaging. The nested `CW2026` checkout is separate from the application built by the root POM.

## Implemented and working properly

- **Classic and campaign play.** Use Play for the configured classic mode or Levels to select one of ten themed boards. Campaign levels increase the movement speed and coin target. Completing a level enables progression to the next one.
- **Controls.** Use the arrow keys to steer and resume. Press P to pause, R or Tab to restart, and Escape to return to the menu. Settings control classic difficulty and optional power-ups.
- **Combo scoring and local leaderboards.** Picking up coins within the combo window increases the multiplier. Pause freezes the window. Classic high scores are stored separately for each difficulty, power-up setting, and board size. Campaign rounds track coins toward the level target.
- **Collision and spawning repairs.** Direction reversal is blocked consistently. Wrapped moves check their destination for collisions. Coins and obstacles use valid free cells, and obstacle placement preserves access to the board.
- **Session and rendering repairs.** Leaving a round closes its timers, and restart restores the round rules. Board coordinates and sprite orientation are calculated separately from drawing, allowing the board to resize without changing game coordinates.

## Implemented but not working properly

No known failing feature was reproduced in the Windows verification runs described below. A storage failure may leave a score pending for a later write. The HUD reports that condition while gameplay continues.

## Features not implemented

The project stores leaderboard results locally and has no online leaderboard service. Levels can be selected directly and there is no persistent unlock system. This keeps play and assessment independent of accounts or a server.

## New Java classes

All classes below are under `src/main/java/com/comp2042/`.

| Class | Purpose |
|---|---|
| `BoardArtwork` | Draws coin and snake artwork on a JavaFX canvas. |
| `BoardCells` | Supplies board-cell calculations used by placement and movement. |
| `BoardLayout` | Converts cell coordinates to pixel bounds for the available viewport. |
| `CoinType` | Identifies coin variants and their score values. |
| `ComboScoring` | Tracks a capped multiplier and a pause-aware collection window. |
| `Direction` | Represents movement vectors and opposite directions. |
| `GameKeys` | Maps JavaFX keys to movement and session actions. |
| `HighScoreEntry` | Represents an individual recorded score and its metadata. |
| `HighScoreStore` | Loads, ranks, and persists local scores with retries. |
| `Launcher` | Provides a plain Java entry point for the packaged application. |
| `Level` | Defines the campaign's targets, timing, and themes. |
| `ScoreMode` | Identifies leaderboard categories. |
| `SessionControls` | Manages ready, running, paused, finished, and closed states. |
| `SnakeSprites` | Computes segment types and rotation from the snake's geometry. |

## Modified Java classes

These classes are in the same package. The comparison uses the original coursework source in the initial history.

| Class | Change and reason |
|---|---|
| `Game` | Separates coins collected from points earned and restores the correct target when restarting. |
| `GameController` | Coordinates ticks, collisions, timed effects, round completion, and score recording. Delegates session state so clocks stop on pause or disposal. |
| `GameView` | Delegates geometry and artwork, renders resized boards, and presents status, targets, combo timing, and save feedback. |
| `Snake` | Uses explicit destination and body checks so wrapped and short-snake moves obey the same rules. |
| `Obstacle` | Places obstacles in valid, reachable layouts to avoid uncollectable coins. |
| `Coin` | Picks reachable free cells and centralises variant creation and score identity. |
| `BlueCoin`, `GoldCoin`, `RainbowCoin`, `SilverCoin` | Supply each power-up variant through the shared coin model. |
| `Main`, `ViewManager` | Share one leaderboard store and manage the JavaFX application and its stages. |
| `MainMenuController` | Launches configured rounds, opens leaderboards and the level chooser, and wires the transitions between stages. |

## Design and unexpected problems

- **Session cleanup.** Previously, leaving a game could leave an active timeline. `SessionControls` owns state transitions and takes start and stop callbacks so it can be tested without a JavaFX window.
- **Placement and collision.** Free cells alone do not guarantee a playable board. Placement also checks reachability, and movement checks the final destination after wrapping.
- **Rendering.** The canvas draws from a single body snapshot per frame. `BoardLayout` handles resizing, `SnakeSprites` handles orientation, and `BoardArtwork` handles drawing. These responsibilities can change independently.
- **Score storage.** The leaderboard separates modes to keep comparisons fair. Pending records are retained on write failure, and round recording is guarded against duplicate saves.
- **Packaged startup.** Running the shaded JAR directly through the JavaFX application class caused startup problems. The plain-Java `Launcher` provides the packaged entry point.

## Verification

The integrated coursework branch built successfully on Windows with JDK 25 using `mvnw.cmd clean package`. All 100 JUnit tests passed with zero failures, errors, or skips. Both desktop smoke checks passed on the packaged build. A second-computer test remains pending.

| Check | Coverage |
|---|---|
| Maven JUnit suite | Input and reversal, wrapped collisions, reachable spawning, board layout and segment rotation, session states, combo timing, score recovery, and campaign targets and restart. |
| `GameUiSmokeCheck` | Desktop menu and campaign flow, HUD, leaderboard filters, gameplay rendering, and session cleanup. |
| `PackagedJarSmokeCheck` | Starts the shaded JAR as a separate process and checks that it stays running through startup. |

Run the headless suite with `.\mvnw.cmd test` or `./mvnw test`. After packaging, run the desktop checks on Windows PowerShell from the project root:

```powershell
$gameClasspath = 'target/test-classes;target/snake-javafx.jar'
java -cp $gameClasspath com.comp2042.GameUiSmokeCheck
java -cp $gameClasspath com.comp2042.PackagedJarSmokeCheck
```
