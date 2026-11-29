package com.example.arcadegame;

final class Carrot {
    /** Top-left corner, in pixels. */
    int x, y;
    /** Side of the square the carrot is drawn as and collides with. */
    int size = 10;

    /**
     * Places a carrot.
     *
     * @param x left edge in pixels
     * @param y top edge in pixels
     */
    public Carrot(int x, int y) { this.x = x; this.y = y; }
}
