# CSC 210 | Lab 11

Use JDK 21. Open a terminal inside lab-11. On Windows Command Prompt or Bash run

    javac -d out src/ecosystem/*.java src/ecosystemgui/*.java
    java -cp out ecosystemgui.EcosystemGUI

Click a tile to inspect it. B, F and M identify birds, fish and mammals. A plus indicates multiple occupants. Step advances one turn. Play runs until paused. Changing Crossover starts a new run. Save best genome overwrites best.csv. Load genome starts a half-seeded population. Each new GUI run replaces live.csv and leaves the experiment logs intact.

The Lab 07 grid and Lab 05 tile model are adapted here. Plants and small prey are renewable tile resources. Animals wrap across edges. The optional dna field in data/initial-ecosystem.txt must contain six digits. Coordinates start at zero. With count above one, additional individuals start on random tiles.

To regenerate the four CSVs and best.csv, run

    java -cp out ecosystem.Main

To regenerate sidebar.png and live.csv, run

    java -cp out ecosystemgui.EcosystemGUI --capture

The batch runs use seeds 21011 for animals and 711 for food. Each file includes turn zero and 600 completed turns. Averages use decoded traits. Empty populations have zero averages. crosses counts cumulative paired births. championLine counts descendants of the seeded half, including the founders.

Before submission, enter your own time in OBSERVATIONS.md and run the course check.sh from this directory using the path in your course repository.
