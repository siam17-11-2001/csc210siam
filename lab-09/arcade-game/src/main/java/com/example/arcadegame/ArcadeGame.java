package com.example.arcadegame;

import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.*;

public class ArcadeGame extends JPanel {
    final Ecosystem game = new Ecosystem();
    private final InputHandler input = new InputHandler();
    private final BufferedImage wolves = loadSheet("wolf");
    private final BufferedImage rabbits = loadSheet("rabbit");
    private final CarrotSpawner spawner = new CarrotSpawner();
    private final Timer timer;

    public ArcadeGame() {
        setPreferredSize(new Dimension(Ecosystem.WIDTH, Ecosystem.HEIGHT));
        setBackground(new Color(52, 118, 72));
        setFocusable(true);
        addKeyListener(input);
        timer = new Timer(30, e -> {
            game.tick(input);
            if (game.wolf == null) stopSpawner();
            repaint();
        });
        timer.start();
        spawner.start();
    }

    public void stopSpawner() {
        timer.stop();
        spawner.stopRunning();
    }

    private BufferedImage loadSheet(String name) {
        try (InputStream stream = ArcadeGame.class.getResourceAsStream("/" + name + ".png")) {
            if (stream == null) throw new IOException("Missing sprite sheet");
            return ImageIO.read(stream);
        } catch (IOException e) {
            throw new IllegalStateException("Could not load " + name, e);
        }
    }

    private void drawAnimal(Graphics g, BufferedImage sheet, int x, int y, int size) {
        int frameSize = sheet.getHeight();
        int frame = (game.ticks / 4) % (sheet.getWidth() / frameSize);
        int left = frame * frameSize;
        g.drawImage(sheet, x, y, x + size, y + size, left, 0, left + frameSize, frameSize, this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (Carrot c : game.carrots) {
            g.setColor(Color.ORANGE);
            g.fillRect(c.x, c.y, c.size, c.size);
        }
        for (Rabbit r : game.rabbits) drawAnimal(g, rabbits, r.x, r.y, r.size);
        Wolf wolf = game.wolf;
        if (wolf != null) drawAnimal(g, wolves, wolf.x, wolf.y, wolf.size);
        Fungus f = game.fungus;
        g.setColor(new Color(248, 219, 176));
        g.fillRect(f.x + 8, f.y + 9, 8, 15);
        g.setColor(new Color(125, 36, 144));
        g.fillArc(f.x, f.y, Fungus.SIZE, 25, 0, 180);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.drawString("Score: " + game.score + "     Rabbits: " + game.rabbits.size()
                + "     Carrots: " + game.carrots.size(), 10, 22);
        if (wolf == null) g.drawString("Game over — the fungus ate the wolf.", 260, 300);
    }

    class CarrotSpawner extends Thread {
        private volatile boolean running = true;

        /** Creates the spawner; nothing happens until {@link #start()} is called. */
        CarrotSpawner() {}

        /** Asks the thread to stop: clears the flag and interrupts its sleep. */
        public void stopRunning() {
            running = false;
            interrupt();
        }

        /** The spawn loop; runs until {@link #stopRunning()} is called. */
        @Override
        public void run() {
            while (running) {
                int spawnX, spawnY;
                try {
                    URL url = URI.create("https://www.random.org/cgi-bin/randbyte?nbytes=4&format=h").toURL();
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(3000);
                    conn.setReadTimeout(3000);

                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(conn.getInputStream()));
                    String hex = in.readLine();
                    in.close();
                    conn.disconnect();

                    int[] pos = Ecosystem.spawnPosition(hex, Ecosystem.WIDTH, Ecosystem.HEIGHT);
                    spawnX = pos[0];
                    spawnY = pos[1];
                } catch (Exception e) {
                    // Network unavailable — use local random as fallback.
                    spawnX = game.rand.nextInt(Ecosystem.WIDTH  - 10);
                    spawnY = game.rand.nextInt(Ecosystem.HEIGHT - 10);
                }

                final int fx = spawnX, fy = spawnY;
                SwingUtilities.invokeLater(() -> {
                    if (running) game.addCarrot(fx, fy);
                });

                try { Thread.sleep(2000); } catch (InterruptedException ex) { break; }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Wolf vs. Rabbits");
            ArcadeGame panel = new ArcadeGame();
            frame.add(panel);
            frame.pack();
            frame.setResizable(false);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) { panel.stopSpawner(); }
            });
            frame.setVisible(true);
            panel.requestFocusInWindow();
        });
    }
}
