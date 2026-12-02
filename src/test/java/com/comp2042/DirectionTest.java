package com.comp2042;

import java.awt.Point;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DirectionTest {
    @Test
    void movementAndSpriteHeadingUseTheSameDirection() {
        checkStep('U', Direction.UP, 4, 3, 0);
        checkStep('D', Direction.DOWN, 4, 5, 180);
        checkStep('L', Direction.LEFT, 3, 4, 270);
        checkStep('R', Direction.RIGHT, 5, 4, 90);
        assertThrows(IllegalArgumentException.class, () -> Direction.fromCode('X'));
    }

    private static void checkStep(char code, Direction direction, int x, int y, int rotation) {
        Point origin = new Point(4, 4);
        assertSame(direction, Direction.fromCode(code));
        assertEquals(new Point(x, y), direction.destinationFrom(origin));
        assertEquals(new Point(4, 4), origin);
        assertEquals(rotation, direction.rotation());
    }
    @Test
    void rejectsEachOppositeDirection() {
        assertFalse(Direction.UP.canTurnTo(Direction.DOWN));
        assertFalse(Direction.DOWN.canTurnTo(Direction.UP));
        assertFalse(Direction.LEFT.canTurnTo(Direction.RIGHT));
        assertFalse(Direction.RIGHT.canTurnTo(Direction.LEFT));
    }

    @Test
    void acceptsStraightAndPerpendicularMoves() {
        for (Direction direction : Direction.values()) assertTrue(direction.canTurnTo(direction));
        assertTrue(Direction.UP.canTurnTo(Direction.LEFT));
        assertTrue(Direction.UP.canTurnTo(Direction.RIGHT));
        assertTrue(Direction.DOWN.canTurnTo(Direction.LEFT));
        assertTrue(Direction.DOWN.canTurnTo(Direction.RIGHT));
        assertTrue(Direction.LEFT.canTurnTo(Direction.UP));
        assertTrue(Direction.LEFT.canTurnTo(Direction.DOWN));
        assertTrue(Direction.RIGHT.canTurnTo(Direction.UP));
        assertTrue(Direction.RIGHT.canTurnTo(Direction.DOWN));
        assertFalse(Direction.UP.canTurnTo(null));
    }
}
