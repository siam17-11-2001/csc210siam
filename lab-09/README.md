# CSC 210 · Lab 09

The six selected exploration steps are 2, 4, 6, 8, 9 and 10. Their answers are in Answers.md and their Java programs and image files are in sketches/. The Step 15 refactor is in arcade-game/.

## Play the game

From the extracted lab-09 directory, use Java 17 or newer on a desktop with a display.

    java -jar arcade-game/arcade-game.jar

Use the arrow keys to steer the wolf. Catch rabbits for points and avoid the purple mushroom. Rabbits eat carrots and reproduce. The fungus moves toward the nearest wolf or carrot and consumes it on contact. Losing the wolf ends the game. Close and relaunch to play again. Carrot spawning falls back to local random positions when the network is unavailable.

## Build from source

From arcade-game/ with JDK 17 or newer and Maven installed, run:

    mvn package
    java -jar target/arcade-game.jar

The Maven build runs the collision and spawn-position tests. The sprite sheets are packaged as classpath resources.

## Run the explorations

From sketches/ with a JDK installed:

    javac *.java
    java ContinuousLogisticGrowth
    java SierpinskiTriangle
    java CarrotGenerator
    java WolfMover
    java SpriteLoader
    java SpriteLoader2 resources/sprite.png
    java SpriteLoader2
    java SpriteAnimationPanel

Run one command at a time and close each window before opening the next. The first SpriteLoader2 command reproduces Step 9. The second uses the modified sprite-sheet default for Step 10. Click the WolfMover panel if it needs keyboard focus.
