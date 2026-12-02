# COMP2042 demo and Q&A preparation

## Demo recording outline

Record the submitted build and narrate in your own voice. Use these timings to keep the recording under three minutes.

| Time | What to show and explain |
|---|---|
| 0:00–0:20 | Open the game, start classic play, and show the basic controls. |
| 0:20–0:55 | Show pause, resume, and returning to the menu. Explain how the controller delegates session transitions to SessionControls and why stopping the timers matters. |
| 0:55–1:30 | Show combo scoring and the classic leaderboard. Explain how pausing affects the combo window and how each mode gets a separate leaderboard. |
| 1:30–2:15 | Open Levels. Show level themes, increasing targets and speeds, and, using a captured successful attempt, the Next level action. |
| 2:15–2:45 | Highlight two achievements you are proud of. Explain a design choice or bug fix for each and briefly show its test evidence. |

Save the recording as Demo.mp4. Before packaging, play it back and check the narration, duration, and visibility of the game.

## Q&A practice

- Trace an arrow press from GameKeys through SessionControls and GameController to Snake.move. Explain how rapid input and wrapped collisions are handled.
- Explain which state resets on restart and which classic leaderboard data persists.
- Trace a coin pickup through Game and ComboScoring. Explain how campaign completion differs from classic point scoring.
- Describe how ViewManager, GameController, GameView, BoardLayout, and SnakeSprites divide UI, game flow, coordinates, and orientation.
- Pick a JUnit edge case and explain the original failure, the fix, and what the assertion proves.
- Review your own contributions and any AI assistance so you can explain both accurately. Record assistance in the official COMP2042 AI Use Declaration Form.

## Submission checks

Use the final merged version on a second computer and record what you tested. Check GitHub access, including kooitt's collaborator access if the repository is private. The Moodle ZIP should contain the named submission folder with README.md, Design.pdf, Javadoc, Demo.mp4, and the project ZIP named for your full name, IDE, and Java version.
