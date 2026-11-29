# CSC 210 · Lab 09 exploration answers

## Step 2 — Continuous logistic growth

**a.** The factor $1-x/K$ slows growth as the population approaches carrying capacity. The differential equation is $dx/dt=rx(1-x/K)$. At capacity the growth rate is zero.

**b.** With $r=1$, $K=1$ and a time step of $0.05$, I compared initial populations of $0.1$ and $0.4$. Both increased smoothly toward $1$. The second curve started closer to capacity. The last recorded samples were approximately $0.999999987$ and $0.999999998$, respectively. Neither run showed chaos.

**c.** With positive growth rate and capacity, every positive starting population in the continuous model approaches $K$. It increases from below capacity and decreases from above. A population starting at zero stays there.

**d.** A positive population does not collapse to zero under those assumptions. The sketch approximates the equation with Euler steps. Oversized time steps can give unrealistic values.

**e.** Growth stays bounded in the continuous model. Above capacity, the growth term becomes negative and pushes the population back toward capacity.

## Step 4 — Sierpinski triangle

**a.** Each call to drawSierpinski makes three calls with half the side length and one less level of depth. It places one copy at the top and one at each bottom corner, leaving the middle empty. At depth zero it draws a solid triangle.

**b.** fillTriangle calculates the three vertices of a single equilateral triangle using the apex, side length and height. The separate fillPolygon call colors those coordinates.

**c.** drawSierpinski determines the whole pattern by choosing the sizes and positions of the three smaller copies. At the default depth of five it draws $3^5=243$ solid triangles.

**d.** Both reuse the same rule on the previous result. The triangle rule branches into three smaller geometric problems. The discrete logistic map feeds one population value into the next iteration.

## Step 6 — CarrotGenerator

**a.** The values are pseudorandom. java.util.Random computes a sequence from an internal seed.

**b.** Two draws select the top-left pixel of the new carrot. On the 800-by-600 panel the possible x coordinates are 0 through 789 and the y coordinates are 0 through 589. Each carrot is a 10-by-10 square.

**c.** The Swing timer requests one event every 2,000 milliseconds, or two seconds.

**d.** The timer calls actionPerformed. It generates x and y, adds a new Carrot to the list, then requests a repaint. The paint method draws the carrots in orange.

**e.** The field carrots is a List<Carrot> backed by an ArrayList. It retains earlier carrots when a new one appears.

## Step 8 — WolfMover

**a.** The constructor creates a Swing timer with new javax.swing.Timer(30, this). Its nominal update interval is 30 milliseconds, or about 33 updates per second.

**b.** addKeyListener(this) registers the listener, setFocusable(true) allows the panel to receive focus, and requestFocusInWindow() asks for keyboard focus. The panel needs focus to receive arrow-key events.

**c.** The timer calls actionPerformed(ActionEvent e). It checks the held-key flags, updates the wolf's coordinates, clamps the wolf to the panel and requests a repaint.

**d.** The modified wolf is purple, 48 pixels across, and moves 12 pixels per tick. Left increases x, right decreases x, up increases y, and down decreases y. For example, pressing Left at the starting x coordinate of 400 moves the wolf to 412 on its next tick.

## Step 9 — Sprite loading

**a.** SpriteLoader stores the decoded PNG in a BufferedImage named sprite.

**b.** The original image is sketches/resources/sprite.png. It depicts a small character wearing a blue shirt and brown pants and carrying a sword. SpriteLoader prints a success message when decoding succeeds.

**c.** In SpriteLoader2, sprite is still a BufferedImage. The object added to the frame is a SpritePanel, a JPanel subclass. Swing passes its paintComponent method a Graphics object, which draws the image.

## Step 10 — Sprite sheets and animation

**a.** Loading resources/spriteSheet.png into SpriteLoader2 displays the entire strip at once. Four yellow-headed stick figures appear side by side with different arm positions. The panel takes the dimensions of the full image, 256 by 64 pixels.

**b.** SpriteAnimationPanel advances currentFrame every 100 milliseconds and requests a repaint. It selects one 64-by-64 source rectangle at a time, starting at horizontal offsets 0, 64, 128 and 192. It draws each rectangle at the same screen position. After frame four it wraps to frame one, producing a repeating arm movement.
