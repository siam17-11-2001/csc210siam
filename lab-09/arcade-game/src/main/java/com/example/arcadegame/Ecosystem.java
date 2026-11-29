package com.example.arcadegame;

import java.awt.Rectangle;
import java.util.*;
final class Ecosystem {
    static final int WIDTH = 800, HEIGHT = 600;
    final Random rand = new Random();
    Wolf wolf = new Wolf(WIDTH / 2, HEIGHT / 2);
    final Fungus fungus = new Fungus();
    final List<Rabbit> rabbits = new ArrayList<>();
    final List<Carrot> carrots = new ArrayList<>();
    int score;
    int ticks;

    Ecosystem() {
        for (int i = 0; i < 5; i++) {
            rabbits.add(new Rabbit(rand.nextInt(WIDTH - 19), rand.nextInt(HEIGHT - 19), rand));
        }
    }

    void tick(InputHandler input) {
        if (wolf == null) return;
        ticks++;
        int speed = 5;
        if (input.up) wolf.y -= speed;
        if (input.down) wolf.y += speed;
        if (input.left) wolf.x -= speed;
        if (input.right) wolf.x += speed;
        wolf.x = Math.max(0, Math.min(WIDTH - wolf.size, wolf.x));
        wolf.y = Math.max(0, Math.min(HEIGHT - wolf.size, wolf.y));
        for (Rabbit rabbit : rabbits) rabbit.move(WIDTH, HEIGHT);
        fungus.moveTowardFood(wolf, carrots);
        carrots.removeIf(c -> collides(fungus.x, fungus.y, Fungus.SIZE, c.x, c.y, c.size));
        if (collides(fungus.x, fungus.y, Fungus.SIZE, wolf.x, wolf.y, wolf.size)) {
            wolf = null;
            return;
        }
        checkCollisions();
    }

    void addCarrot(int x, int y) {
        if (wolf != null && carrots.size() < 30) carrots.add(new Carrot(x, y));
    }

    private void checkCollisions() {
        // Wolf eats rabbits.
        Iterator<Rabbit> rit = rabbits.iterator();
        while (rit.hasNext()) {
            Rabbit r = rit.next();
            if (collides(wolf.x, wolf.y, wolf.size, r.x, r.y, r.size)) {
                rit.remove();
                score++;
            }
        }

        // Rabbits eat carrots → reproduce.
        // New offspring are collected separately to avoid ConcurrentModificationException
        // (adding to rabbits while iterating over it with an enhanced for-loop would
        // invalidate the iterator and throw CME).
        java.util.List<Rabbit> newRabbits = new ArrayList<>();
        Iterator<Carrot> cit = carrots.iterator();
        while (cit.hasNext()) {
            Carrot c = cit.next();
            for (Rabbit r : rabbits) {
                if (collides(r.x, r.y, r.size, c.x, c.y, c.size)) {
                    newRabbits.add(new Rabbit(Math.min(WIDTH - r.size, r.x + 10),
                            Math.min(HEIGHT - r.size, r.y + 10), rand));
                    cit.remove();
                    break;
                }
            }
        }
        rabbits.addAll(newRabbits);
    }

    /**
     * Axis-aligned square overlap test, used for every collision in the
     * game.  Squares that merely touch along an edge do not count as
     * colliding: {@link Rectangle#intersects} needs a positive overlap.
     *
     * @param x1 left edge of the first square
     * @param y1 top edge of the first square
     * @param s1 side length of the first square
     * @param x2 left edge of the second square
     * @param y2 top edge of the second square
     * @param s2 side length of the second square
     * @return true if the two squares overlap
     */
    static boolean collides(int x1, int y1, int s1, int x2, int y2, int s2) {
        return new Rectangle(x1, y1, s1, s1).intersects(new Rectangle(x2, y2, s2, s2));
    }

    /**
     * Turns one line of random.org output into a carrot position.  The
     * service is asked for four random bytes in hex and answers with them
     * separated by spaces, e.g. {@code "3a 9f 00 c4"}; the first two bytes
     * become x and the last two y, each wrapped into the field with the
     * {@code %} operator so the 10 px carrot stays fully inside it.
     *
     * @param hexLine the line read from random.org (whitespace is ignored)
     * @param width   the field's width in pixels
     * @param height  the field's height in pixels
     * @return {@code {x, y}} with 0 ≤ x &lt; width − 10 and 0 ≤ y &lt; height − 10
     * @throws NullPointerException      if the line is null (nothing was read)
     * @throws NumberFormatException     if it is not hexadecimal
     * @throws IndexOutOfBoundsException if fewer than four bytes came back
     */
    static int[] spawnPosition(String hexLine, int width, int height) {
        String hex = hexLine.replaceAll("\\s+", "");
        int x = Integer.parseInt(hex.substring(0, 4), 16) % (width  - 10);
        int y = Integer.parseInt(hex.substring(4, 8), 16) % (height - 10);
        return new int[] { x, y };
    }

}
