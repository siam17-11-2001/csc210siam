Hours spent: ___

# The evolving ecosystem

## 1. Which traits settled?

I used the first turn after which a mean stayed within 0.15 of its minimum of 1 through turn 600. This describes the recorded run only. Mean speed fell from 2.4583 to 1.0609 hops and stayed in that band from turn 167. Metabolism fell from 2.1944 to 1.0127 and stayed there from turn 92.

| Turn | Animals | Speed | Diet | Threshold | Metabolism | Digestion |
|---:|---:|---:|---:|---:|---:|---:|
| 0 | 72 | 2.4583 | 4.3750 | 50.1944 | 2.1944 | 4.3056 |
| 100 | 329 | 1.2796 | 4.5562 | 43.2584 | 1.1064 | 2.0760 |
| 300 | 372 | 1.0376 | 4.4758 | 60.2473 | 1.0376 | 2.5457 |
| 600 | 394 | 1.0609 | 3.8655 | 59.8604 | 1.0127 | 2.8756 |

Threshold hovered near 60 in the later samples. Digestion approached 3. The diet mean mixes two preferences, so it cannot establish that one preference took over.

## 2. Why did low speed and metabolism persist?

An animal pays for its maximum speed even when it starts on food. Extra hops cost another energy unit each. With frequent regrowth, a one-hop animal can save energy for reproduction. Higher metabolism pays back its extra cost only on turns with a meal. Digestion digit 3 adds one energy per meal before the upkeep surcharge begins at 4.

## 3. Scarcer food

I lowered plant regrowth probability from 0.20 to 0.08. Prey probability remained 35% of that setting. Both runs started with identical animals and random seeds. At turn 600, population dropped from 394 to 116, mean speed rose to 1.2500 and mean breeding threshold rose to 77.7759. The highest-energy animal changed from 248113 (68 energy, threshold 81) to 269113 (77 energy, threshold 91). Waiting longer to split energy may help an animal survive gaps between meals. Fitness depends on the food supply. One paired run cannot separate the effect of selection from chance completely.

## 4. Inspecting a tile

At turn 100 the mammal on tile (0, 3) carried 056713. Its first digit allowed one hop, and its diet digit 5 selected prey first. The screenshot was captured directly from the Swing panel offscreen.

![Selected mammal and live graph](sidebar.png)

## Extra experiments

With crossover enabled, there were 68 two-parent births. Speed and metabolism entered the same band at turns 176 and 110, compared with 167 and 92 for mutation alone. The final mean threshold was 53.5179. Convergence was a little slower in this trial.

I reloaded 248113 into 36 of 72 animals with crossover off. The remaining animals received random DNA. At turn 233 every survivor descended from a seeded animal. At turn 600 all 418 belonged to that line, although the highest-energy descendant carried 049113. The lineage took over while mutation continued to change the sequence.
