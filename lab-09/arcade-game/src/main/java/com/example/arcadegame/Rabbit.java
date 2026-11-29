package com.example.arcadegame;

import java.util.Random;

final class Rabbit {
    /** Top-left corner, in pixels. */
    int x, y;
    /** Side of the square the rabbit is drawn as and collides with. */
    int size = 20;
    /** Velocity in pixels per tick; a component flips sign at the edge it hits. */
    int dx, dy;

    /**
     * Places a rabbit and gives it a random velocity that is never
     * (0, 0), so every rabbit moves.
     *
     * @param x left edge in pixels
     * @param y top edge in pixels
     */
    public Rabbit(int x, int y, Random rand) {
        this.x = x; this.y = y;
        // Ensure non-zero velocity so the rabbit always moves.
        do {
            dx = rand.nextInt(5) - 2;
            dy = rand.nextInt(5) - 2;
        } while (dx == 0 && dy == 0);
    }

    /**
     * One tick of motion: add the velocity, then reverse whichever
     * component carried the rabbit past an edge of the field.
     *
     * @param width  the field's width in pixels
     * @param height the field's height in pixels
     */
    public void move(int width, int height) {
        x += dx; y += dy;
        if (x < 0 || x > width  - size) dx = -dx;
        if (y < 0 || y > height - size) dy = -dy;
        x = Math.max(0, Math.min(width - size, x));
        y = Math.max(0, Math.min(height - size, y));
    }
}
