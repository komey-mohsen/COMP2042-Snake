package com.comp2042;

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
            assertFalse(game.isNoBorder());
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
}
