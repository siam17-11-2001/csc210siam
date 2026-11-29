package com.example.arcadegame;

import java.awt.event.*;

final class InputHandler extends KeyAdapter {
    boolean up, down, left, right;
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:    up    = true; break;
            case KeyEvent.VK_DOWN:  down  = true; break;
            case KeyEvent.VK_LEFT:  left  = true; break;
            case KeyEvent.VK_RIGHT: right = true; break;
        }
    }

    /**
     * Records an arrow key being released.
     *
     * @param e the key event
     */
    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:    up    = false; break;
            case KeyEvent.VK_DOWN:  down  = false; break;
            case KeyEvent.VK_LEFT:  left  = false; break;
            case KeyEvent.VK_RIGHT: right = false; break;
        }
    }

}
