# CSC 210 Lab 10 — Mouse Input Handling and Multimedia Processing

## 1. Plotting circles with the mouse

a. `CirclePlotter` contains `public static void main(String[] args)`. It opens the frame on Swing’s event-dispatch thread.

b. The circles are drawn on the `CirclePanel` added to the frame.

c. `CirclePanel` is a subclass of `JPanel`.

d. It implements `MouseListener` and registers itself with `addMouseListener(this)`.

e. Line 42 calls `g.drawOval(x, y, 2 * radius, 2 * radius)`. Equal width and height produce a circle.

f. Line 27 sets `private final int radius = 20;`, giving every circle a diameter of 40 pixels.

g. `circleCenters` stores the click locations as a list of `Point` objects. The panel uses the same radius for every center.

h. Swing calls the overridden `paintComponent(Graphics g)`. It loops over the stored centers and calls `drawOval` for each one.

i. The five required methods are `mouseClicked`, `mousePressed`, `mouseReleased`, `mouseEntered`, and `mouseExited`.

j. `mouseClicked(MouseEvent e)` adds the click location to the list and calls `repaint()`.

Compilation produces `CirclePlotter.class` and `CirclePanel.class`.

## 2. Moving squares with the mouse

a. Both programs store shapes in a list and redraw the list in a panel. CirclePlotter centers a circle on each click. SquarePlotter uses an empty-space click as the top-left corner of a 40-pixel square. Pressing inside a square selects it for dragging. When squares overlap, the last one drawn is selected first.

b. `SquarePanel` implements `MouseListener` and `MouseMotionListener`.

c. Four interface methods contain behavior: `mouseClicked` creates a square, `mousePressed` selects it and records the grab offset, `mouseDragged` updates its position, and `mouseReleased` clears the selection.

d. `mouseDragged` moves the square. Subtracting the original grab offset keeps the same point on the square under the pointer.

e. `mouseReleased` sets `selectedSquare` to `null`, ending the drag. A later drag that begins on empty space cannot move the previous selection.

f. `insideExisting` is checked when a click event occurs. It becomes true if the click falls inside a square or on its boundary, so no new square is added. It stays false if the click falls outside every square, and the program creates a square there. Dragging is handled separately.

g. `mouseDragged` and `mouseMoved` belong to `MouseMotionListener`. Only `mouseDragged` has a nonempty body here.

Compilation produces `SquarePlotter.class`, `SquarePanel.class`, and `Square.class`.

## 3. Rotating and resizing with the mouse

a. Drag the blue square at the bottom-right corner to resize. Drag the red circle beyond the top edge to rotate about the square’s center. The advanced sketch also supports right-click deletion.

b. In `SquarePlotterAdvanced.java`, lines 163–175 select rotation or resize mode when the pointer hits a handle. In the `RESIZE` branch (lines 206–218), the program converts the pointer position to the square’s local coordinates. Twice the larger absolute coordinate gives the new side length, with a minimum of 20 pixels. In the `ROTATE` branch (lines 220–225), it adds the change in pointer angle to the square’s starting angle. The drawing code applies that angle with `g2d.rotate(angle)` on line 81.

The new print statements report the updated side length and angle. In a test with a square centered at (100, 100), dragging the blue handle from (140, 140) to (160, 160), then dragging the red handle from (100, 20) to (180, 100), produced:

```text
Resize: side = 120.0 pixels
Rotate: angle = 90.0 degrees
```

c. The same two interfaces and the same seven mouse methods are present as in Step 2. The advanced panel changes the bodies of `mousePressed`, `mouseDragged`, and `mouseReleased` to track the active operation. Creating a square now happens on a left press, and `mouseClicked` is empty.

## 4. Introducing JavaFX

a. The window displays the label `Hello, JavaFX!`. The title bar reads `My First JavaFX App`.

b. The label stays centered horizontally and vertically as the window changes size. Its font size stays the same.

c. The imports are:

| Package | Imported class | Use in this sketch |
| --- | --- | --- |
| javafx.application | Application | Supplies the application lifecycle and launch method. |
| javafx.scene | Scene | Holds the root node and sets the initial scene size to 300 by 200. |
| javafx.scene.control | Label | Displays the greeting. |
| javafx.scene.layout | StackPane | Centers the label within the available space. |
| javafx.stage | Stage | Represents the top-level window. |

d. The superclass is `javafx.application.Application`.

e. The overridden method is `public void start(Stage primaryStage)`.

f. Line 10 sets the greeting with `Label label = new Label("Hello, JavaFX!");`.

g. Line 14 sets the window title with `primaryStage.setTitle("My First JavaFX App");`. The program has no menu bar.

h. Commenting out line 16, `primaryStage.show();`, allows the stage and scene to be configured but leaves the window invisible.

## 5. Playing videos with JavaFX

a. Yes. `VideoPlayer` extends JavaFX’s `Application` and uses JavaFX for the window, file picker, and playback.

b. The imported packages and classes are:

| Package | Imported classes |
| --- | --- |
| javafx.application | Application |
| javafx.scene | Scene |
| javafx.scene.layout | BorderPane |
| javafx.scene.media | Media, MediaPlayer, MediaView |
| javafx.stage | FileChooser, Stage |
| java.io | File |

c. Only `java.io` is outside JavaFX. Its `File` object represents the selected file and supplies the URI passed to `Media`.

d. The `FileChooser` object named `fileChooser` opens the picker through `showOpenDialog(primaryStage)`.

e. The `MediaPlayer` object named `mediaPlayer` plays the selected media when `mediaPlayer.play()` runs. `Media` identifies the source and `MediaView` displays the video frames.

f. In the explicit Java entry path, `main(String[] args)` calls the inherited `launch(args)`. JavaFX initializes its runtime and invokes the overridden `start(Stage)` on the JavaFX Application Thread. That method opens the picker, builds the scene for a selected file, and starts playback. Canceling the picker takes the exit branch. The JavaFX launcher can also start an Application subclass directly.
