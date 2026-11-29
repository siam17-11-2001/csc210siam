package com.example.arcadegame;

import java.util.List;

final class Fungus {
    static final int SIZE = 24;
    int x = 60, y = 80;

    // Approach the nearest meal one pixel per axis per tick.
    void moveTowardFood(Wolf wolf, List<Carrot> carrots) {
        int targetX = wolf.x, targetY = wolf.y;
        double nearest = Math.hypot(x - targetX, y - targetY);
        for (Carrot carrot : carrots) {
            double distance = Math.hypot(x - carrot.x, y - carrot.y);
            if (distance < nearest) {
                nearest = distance;
                targetX = carrot.x;
                targetY = carrot.y;
            }
        }
        x = Math.min(Ecosystem.WIDTH - SIZE, x + Integer.compare(targetX, x));
        y = Math.min(Ecosystem.HEIGHT - SIZE, y + Integer.compare(targetY, y));
    }
}
