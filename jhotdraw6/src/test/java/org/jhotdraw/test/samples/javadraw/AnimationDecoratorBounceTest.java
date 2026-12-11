package org.jhotdraw.test.samples.javadraw;

import static org.junit.Assert.assertEquals;

import java.awt.Point;
import java.awt.Rectangle;

import org.jhotdraw.figures.RectangleFigure;
import org.jhotdraw.samples.javadraw.AnimationDecorator;
import org.junit.Test;

/**
 * Tests that secure the bounce behaviour of AnimationDecorator.animationStep().
 * They were written BEFORE the refactoring and must pass both before and after it.
 *
 * The animation area runs from 0 to 300 on both axes.
 * Every figure in these tests is a 20 x 20 rectangle.
 */
public class AnimationDecoratorBounceTest {

    /** Wraps a 20 x 20 rectangle at (x, y) in an AnimationDecorator with the given speed. */
    private AnimationDecorator createDecorator(int x, int y, int xSpeed, int ySpeed) {
        RectangleFigure rectangle = new RectangleFigure(new Point(x, y), new Point(x + 20, y + 20));
        AnimationDecorator decorator = new AnimationDecorator(rectangle);
        decorator.velocity(xSpeed, ySpeed);
        return decorator;
    }

    @Test
    public void movesByItsVelocityInsideTheArea() {
        AnimationDecorator decorator = createDecorator(100, 100, 4, 4);

        decorator.animationStep();

        assertEquals(new Point(4, 4), decorator.velocity());
        assertEquals(new Rectangle(104, 104, 20, 20), decorator.displayBox());
    }

    @Test
    public void reversesHorizontalSpeedAtTheRightEdge() {
        AnimationDecorator decorator = createDecorator(290, 100, 4, 4);

        decorator.animationStep();

        assertEquals(new Point(-4, 4), decorator.velocity());
        assertEquals(new Rectangle(286, 104, 20, 20), decorator.displayBox());
    }

    @Test
    public void reversesVerticalSpeedAtTheBottomEdge() {
        AnimationDecorator decorator = createDecorator(100, 290, 4, 4);

        decorator.animationStep();

        assertEquals(new Point(4, -4), decorator.velocity());
    }

    @Test
    public void reversesHorizontalSpeedAtTheLeftEdge() {
        AnimationDecorator decorator = createDecorator(-5, 100, -4, 4);

        decorator.animationStep();

        assertEquals(new Point(4, 4), decorator.velocity());
    }

    @Test
    public void reversesVerticalSpeedAtTheTopEdge() {
        AnimationDecorator decorator = createDecorator(100, -5, 4, -4);

        decorator.animationStep();

        assertEquals(new Point(4, 4), decorator.velocity());
    }

    @Test
    public void reversesBothSpeedsInTheBottomRightCorner() {
        AnimationDecorator decorator = createDecorator(290, 290, 4, 4);

        decorator.animationStep();

        assertEquals(new Point(-4, -4), decorator.velocity());
    }

    @Test
    public void keepsDirectionWhenAlreadyMovingAwayFromTheEdge() {
        AnimationDecorator decorator = createDecorator(290, 100, -4, 4);

        decorator.animationStep();

        assertEquals(new Point(-4, 4), decorator.velocity());
    }

    @Test
    public void figureWiderThanTheAreaKeepsItsDirection() {
        // Edge case: the figure sticks out on BOTH sides (x < 0 and x + width > 300).
        // The original code reverses the speed twice, so the direction stays the same.
        // This test makes sure the refactoring does not change that behaviour.
        RectangleFigure wide = new RectangleFigure(new Point(-10, 100), new Point(320, 120));
        AnimationDecorator decorator = new AnimationDecorator(wide);
        decorator.velocity(4, 4);

        decorator.animationStep();

        assertEquals(new Point(4, 4), decorator.velocity());
    }
}
