# COMP2042 Snake

[GitHub repository](https://github.com/komey-mohsen/COMP2042-Snake)

This JavaFX project maintains and extends the [coursework starter](https://github.com/kooitt/CW2026). See the [class diagram](Design.pdf) for the main relationships and the [Javadoc index](Javadoc/index.html) for class and method contracts.

## Compile, test, and run

Install JDK 25 and set `JAVA_HOME` to its installation directory. The Maven Wrapper downloads Maven and project dependencies on the first build.

1. Clone the repository and open the root folder.
2. On Windows, run `.\mvnw.cmd clean package`. On macOS or Linux, run `./mvnw clean package`.
3. Run `java -jar target/snake-javafx.jar`. On Windows, `Run Game.cmd` also locates Java, builds the JAR, and starts the application.

The wrapper runs the JUnit suite during packaging. The nested `CW2026` checkout is separate from the application built by the root POM.

If you opened this README from the submission folder, extract the project ZIP and open its copy of the README to follow the source and test links.

## Implemented and working properly

- **Classic and campaign play.** Use Play for classic mode or Levels for ten arenas with distinct wall layouts, edge rules, speeds, and coin targets. Start on the open Rose Garden, use wraparound shortcuts at Moonlit Ocean, or steer through a gated courtyard at Crimson Citadel. Clearing an arena opens the next one.
- **Campaign blocks and extra coins.** New blocks appear after the first coin and every three coins after that. An extra coin can appear after the first coin and every four coins thereafter. Either coin advances the target, and the other stays where it was. Restart restores the arena's starting layout.
- **Campaign focus.** Press Space while moving to halve the snake's speed for eight moves. Each attempt starts with one charge. Pause preserves any remaining moves. Focus gives you time to steer, while the combo clock still advances during play.
- **Campaign medals.** Clear an arena for Bronze, reach a ×3 combo during the clear for Silver, or reach ×5 for Gold. The level chooser shows your best local medal for each arena and how many arenas you have cleared.
- **Controls.** Use the arrow keys to steer and resume. Press P to pause, R or Tab to restart, and Escape to return to the menu. Click Fullscreen or press F11 to switch views during a round. Settings control classic difficulty and optional power-ups.
- **Sound effects.** Coin pickups, wins, and crashes have different sounds. The Sound on/off button applies to both game modes for the current session.
- **Combo scoring and local leaderboards.** Picking up coins within the combo window increases the multiplier. Pause freezes the window. Classic high scores are stored separately for each difficulty, power-up setting, and board size. Campaign rounds track coins toward the level target.
- **Collision and spawning repairs.** Direction reversal is blocked consistently. Wrapped moves check their destination for collisions. Coins and obstacles use valid free cells, and obstacle placement preserves access to the board.
- **Session and rendering repairs.** Leaving a round closes its timers, and restart restores the round rules. Board coordinates and sprite orientation are calculated separately from drawing, allowing the board to resize without changing game coordinates.

## Implemented but not working properly

No known failing feature was reproduced in the Windows verification runs described below. If local storage is unavailable, classic scores can remain pending for a retry, and campaign medals remain available for the session. The result display reports a failed save.

## Features not implemented

Leaderboards and campaign medals are local to the user's computer. All ten levels can be selected directly, which allows any arena to be practised or assessed without completing the earlier ones.

## New Java classes

All classes below are under `src/main/java/com/comp2042/`.

| Class | Purpose |
|---|---|
| `BoardArtwork` | Draws coin and snake artwork on a JavaFX canvas. |
| `BoardCells` | Supplies board-cell calculations used by placement and movement. |
| `BoardLayout` | Converts cell coordinates to pixel bounds for the available viewport. |
| `CampaignFocus` | Tracks a single slowdown charge and its remaining movement steps. |
| `CampaignMedals` | Awards replay medals and keeps each arena's best result in local preferences. |
| `CoinType` | Selects and creates coin variants and defines their base scores. |
| `ComboScoring` | Tracks a capped multiplier and a pause-aware collection window. |
| `Direction` | Shares board movement, reversal checks, and sprite rotation. |
| `GameKeys` | Maps JavaFX keys to movement and session actions. |
| `GameSounds` | Plays the round's sound effects and shares the mute setting between levels. |
| `HighScoreEntry` | Represents an individual recorded score and its metadata. |
| `HighScoreStore` | Loads, ranks, and persists local scores with retries. |
| `Launcher` | Provides a plain Java entry point for the packaged application. |
| `Level` | Defines campaign timing, targets, colours, edge rules, and wall segments. |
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
| `Coin` | Places a coin in a free cell and exposes the type and base value used by the round. |
| `BlueCoin`, `GoldCoin`, `RainbowCoin`, `SilverCoin` | Supply each power-up variant through the shared coin model. |
| `Main`, `ViewManager` | Share one leaderboard store and manage the JavaFX application and its stages. |
| `MainMenuController` | Launches configured rounds, opens leaderboards and the level chooser, and wires the transitions between stages. |

## Design and unexpected problems

- **Round lifetime.** Advancing a campaign level reuses the stage. A fullscreen listener on that stage used to retain and update the previous round. [MainMenuController](src/main/java/com/comp2042/MainMenuController.java) now removes the listener when the round closes or is replaced. [SessionControls](src/main/java/com/comp2042/SessionControls.java) owns state transitions and takes clock callbacks, so pause and disposal can be tested without a JavaFX window.
- **Movement and placement.** [Direction](src/main/java/com/comp2042/Direction.java) supplies the same movement vector to [Snake](src/main/java/com/comp2042/Snake.java) and [BoardCells](src/main/java/com/comp2042/BoardCells.java). The snake checks the final wrapped destination. Obstacle membership queries avoid copying the obstacle list during movement, while callers that need coordinates still get a defensive copy.
- **Coin identity and round completion.** [CoinType](src/main/java/com/comp2042/CoinType.java) gives spawning, scoring, effects, and rendering a common identity. [GameController](src/main/java/com/comp2042/GameController.java) applies an effect and awards points before checking completion. Wins and losses share the clock and HUD update path. A win skips spawning a new coin, which also handles the last free cell of a classic board.
- **Campaign replay.** [Level](src/main/java/com/comp2042/Level.java) supplies the same walls at launch and restart. [Obstacle](src/main/java/com/comp2042/Obstacle.java) places new blocks away from the snake's next two moves and keeps free cells connected. [CampaignFocus](src/main/java/com/comp2042/CampaignFocus.java) counts movement steps, so a paused round cannot spend the slowdown. [CampaignMedals](src/main/java/com/comp2042/CampaignMedals.java) keeps awards separate from classic scores and preserves the best medal on every replay.
- **Rendering.** The canvas draws from a single body snapshot per frame. `BoardLayout` handles resizing, `SnakeSprites` handles orientation, and `BoardArtwork` handles drawing. These responsibilities can change independently.
- **Score storage.** The leaderboard separates modes to keep comparisons fair. Pending records are retained on write failure, and round recording is guarded against duplicate saves.
- **Packaged startup.** Running the shaded JAR directly through the JavaFX application class caused startup problems. The plain-Java `Launcher` provides the packaged entry point.

## Verification

The game was verified on Windows with JDK 25 using `mvnw.cmd clean package`. All **110 JUnit tests** passed with zero failures, errors, or skips. Both desktop smoke checks passed. A second-computer test remains pending.

| Scenario | Expected result | Where to verify |
|---|---|---|
| Reach a campaign target and restart | The round wins at the configured coin target. Restart restores the same target with zero progress. | [LevelTest](src/test/java/com/comp2042/LevelTest.java) |
| Load every arena and take the first move | Fixed walls stay in bounds, leave the starting path open, and preserve access to every free cell. | [LevelTest](src/test/java/com/comp2042/LevelTest.java) |
| Spawn blocks and collect either of two coins | New blocks avoid the snake's immediate route and any remaining coin. Both coins are visible, and taking either leaves the other in place. | [SpawningTest](src/test/java/com/comp2042/SpawningTest.java), [GameUiSmokeCheck](src/test/java/com/comp2042/GameUiSmokeCheck.java) |
| Activate focus, pause, and resume | The slowdown lasts eight moves. Pause consumes none, and restart restores the charge. | [GameUiSmokeCheck](src/test/java/com/comp2042/GameUiSmokeCheck.java) |
| Clear an arena with a ×5 combo and replay for a lower medal | The clear earns Gold. The lower result leaves Gold as the saved best. | [GameUiSmokeCheck](src/test/java/com/comp2042/GameUiSmokeCheck.java), [CampaignMedalsTest](src/test/java/com/comp2042/CampaignMedalsTest.java) |
| Wrap at any edge with an obstacle at the destination | The round ends and the snake remains in its previous position. An empty wrapped destination remains playable. | [SnakeMovementTest](src/test/java/com/comp2042/SnakeMovementTest.java) |
| Resolve each coin roll and spawn its variant | Only enabled variants appear. Coins report the expected type and base value and avoid the snake. | [CoinTypeTest](src/test/java/com/comp2042/CoinTypeTest.java) |
| Advance to level 2 and toggle fullscreen | The game stage shows level 2 and only the active view receives the fullscreen change. | [GameUiSmokeCheck](src/test/java/com/comp2042/GameUiSmokeCheck.java) |
| Collect a coin, win, or crash | Each event requests its sound once. Muting suppresses later sounds and stays in effect after advancing. | [ResourceTest](src/test/java/com/comp2042/ResourceTest.java), [GameUiSmokeCheck](src/test/java/com/comp2042/GameUiSmokeCheck.java) |
| Collect the last coin or collide with a wall | The clock stops, the matching result is visible, and restart clears the result. A win spawns no extra coin. | [GameUiSmokeCheck](src/test/java/com/comp2042/GameUiSmokeCheck.java) |
| Open the packaged application | The shaded JAR launches as its own process and stays running through startup. | [PackagedJarSmokeCheck](src/test/java/com/comp2042/PackagedJarSmokeCheck.java) |

Run the headless suite with `.\mvnw.cmd test` or `./mvnw test`. After packaging, run the desktop checks on Windows PowerShell from the project root:

```powershell
$gameClasspath = 'target/test-classes;target/snake-javafx.jar'
java -cp $gameClasspath com.comp2042.GameUiSmokeCheck
java -cp $gameClasspath com.comp2042.PackagedJarSmokeCheck
```
