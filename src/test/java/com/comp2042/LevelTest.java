package com.comp2042;

import java.awt.Point;
import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LevelTest {
    @Test void campaignGetsHarderAndHasTenDistinctThemes() {
        assertEquals(10, Level.ALL.size());
        assertEquals(10, Level.ALL.stream().map(Level::background).distinct().count());
        for (int i = 0; i < Level.ALL.size(); i++) {
            Level level = Level.ALL.get(i);
            assertEquals(i + 1, level.number());
            if (i > 0) {
                assertTrue(level.speed() > Level.ALL.get(i - 1).speed());
                assertTrue(level.target() > Level.ALL.get(i - 1).target());
            }
        }
    }

    @Test void eachLevelWinsAtItsTargetAndRestartRestoresItsRules() {
        for (Level level : Level.ALL) {
            Game game = new Game(level);
            assertEquals(level.wraps(), game.isNoBorder());
            assertFalse(game.isPowerUp());
            for (int i = 0; i < level.target(); i++) {
                assertFalse(game.gameWon());
                game.incScore();
            }
            assertTrue(game.gameWon());
            game.resetScore();
            assertEquals(0, game.getCollected());
            assertEquals(level.speed(), game.getSpeed());
            assertFalse(game.gameWon());
            for (int i = 0; i < level.target(); i++) game.incScore();
            assertTrue(game.gameWon());
        }
    }

    @Test void everyArenaLeavesAConnectedBoardAndSafeDeparture() {
        var layouts = new HashSet<>();
        for (Level level : Level.ALL) {
            Game game = new Game(level);
            Obstacle obstacles = new Obstacle(game.getWidth(), game.getHeight());
            obstacles.reset(level);
            var cells = obstacles.getObstacles();
            Snake snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacles);
            Point departure = Direction.LEFT.destinationFrom(snake.getHead());

            assertTrue(layouts.add(new HashSet<>(cells)), level.toString());
            assertEquals(cells.size(), new HashSet<>(cells).size(), level.toString());
            for (Point cell : cells) {
                assertTrue(cell.x >= 0 && cell.x < game.getWidth() && cell.y >= 0 && cell.y < game.getHeight());
            }
            assertFalse(cells.contains(departure));
            assertFalse(cells.contains(snake.getHead()));
            assertTrue(cells.stream().noneMatch(snake.getBody()::contains));
            assertTrue(BoardCells.allFreeCellsConnected(game.getWidth(), game.getHeight(), cells, snake.getHead()));
            assertTrue(game.getWidth() * game.getHeight() - cells.size() - 2 >= level.target());
            assertFalse(cells.contains(new Coin(game.getWidth(), game.getHeight(), snake, obstacles).getPos()));
        }
    }

    @Test void oceanWrapsAcrossTheEdgeAndReefsStillBlockMovement() {
        Level ocean = Level.ALL.get(1);
        Obstacle reefs = new Obstacle(Level.SIZE, Level.SIZE);
        reefs.reset(ocean);
        Snake wrapping = new Snake(Level.SIZE, Level.SIZE, ocean.wraps(), reefs);
        for (int i = 0; i <= Level.SIZE / 2; i++) wrapping.move(Direction.LEFT, null);
        assertEquals(new Point(Level.SIZE - 1, Level.SIZE / 2), wrapping.getHead());
        assertFalse(wrapping.getDead());

        Snake collision = new Snake(Level.SIZE, Level.SIZE, ocean.wraps(), reefs);
        for (int i = 0; i < 5; i++) collision.move(Direction.UP, null);
        collision.move(Direction.LEFT, null);
        collision.move(Direction.LEFT, null);
        assertTrue(collision.getDead());
        assertEquals(new Point(9, 5), collision.getHead());
    }
}
