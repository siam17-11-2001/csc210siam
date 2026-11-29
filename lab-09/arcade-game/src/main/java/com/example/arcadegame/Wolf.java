package com.example.arcadegame;

final class Wolf {
    /** Top-left corner, in pixels. */
    int x, y;
    /** Side of the square the wolf is drawn as and collides with. */
    int size = 30;

    /**
     * Places the wolf.
     *
     * @param x left edge in pixels
     * @param y top edge in pixels
     */
    public Wolf(int x, int y) { this.x = x; this.y = y; }
}
