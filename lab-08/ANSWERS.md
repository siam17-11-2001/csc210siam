# Lab 08 — Processing Data
## Step 1 — CircleSizeSlider

**a. What function runs to change the size of the circle?**

The slider has a `ChangeListener`. When its value changes, `stateChanged()` calls `circlePanel.setCircleDiameter(slider.getValue())`. This updates the circle's diameter. The listener then calls `circlePanel.repaint()`.

**b. When and how often is the circle redrawn?**

A redraw is requested each time the slider changes. Swing calls the panel's `paintComponent()` when it processes a paint request. It also paints the circle when the window first appears or needs refreshing (for example, after resizing). Multiple quick `repaint()` requests can be combined by Swing, so there is not necessarily one actual paint operation per slider movement.

**Code modification:** In `sketches/CircleSizeSlider.java`, the circle color changes from blue to orange and the window title identifies this lab. The test changes the slider to 130 and confirms that the stored diameter becomes 130. See `evidence/step1_slider.png` and `evidence/gui_interaction_check.txt`.

## Step 2 — Random Programs

**a. Where are these programs getting their random data from?**

Both `RandomHexPrinter.java` and `RawRandomHexStreamer.java` issue HTTP GET requests to the RANDOM.ORG endpoint `https://www.random.org/cgi-bin/randbyte?nbytes=16&format=h`. The former prints one response; the latter repeatedly requests data, strips whitespace from the returned hexadecimal characters, and prints the result once per request.

**b. Is the data truly random or pseudo-random?**

The intended RANDOM.ORG source is **true random**, not a locally generated pseudo-random sequence. RANDOM.ORG states that it generates data using **atmospheric noise** rather than a deterministic Java pseudo-random generator. Source: https://www.random.org/randomness/ . This describes the intended remote service; it is not a claim that our offline test proves the physical randomness of the output.

**Code modification and testing:** We added optional URL arguments, connection/read timeouts, and an optional bounded test mode for the streamer. With no arguments, the programs still use RANDOM.ORG and the streamer still repeats until Ctrl+C. The local test confirmed that the printer fetches hexadecimal text and the streamer combines hex characters without whitespace. The mock endpoint returned fixed, artificial test bytes — **not** true RANDOM.ORG data. See `evidence/step2_mock_http_test.txt`.

## Step 3 — LogisticMapGenerator

The logistic map computes the next normalized population using

\[
x_{n+1} = r x_n (1-x_n).
\]

I generated multiple CSV files with valid initial values, including `r=0.5`, `1.0`, `2.5`, `2.9`, `3.2`, `3.5`, and `3.9`. The files in `data/` include the initial condition as iteration 0 and additional iteration rows.

**a. What growth values lead to extinction?**

For an initial population strictly between 0 and 1, growth rates **0 ≤ r ≤ 1** lead the population toward zero in the long run. For example, `data/extinct_r0p5_x0p5.csv` decays toward zero. At `r=1`, convergence to zero is slower, as shown in `data/critical_r1p0_x0p5.csv`. For `r=0`, extinction occurs after one update.

**b. What values lead to convergence to a constant population?**

For **1 < r < 3**, the long-run population converges to the positive fixed point `x* = 1 - 1/r` for ordinary initial values between 0 and 1. For `r=2.5`, the output settles at **0.600000**. For `r=2.9`, it approaches **0.655172**. The boundary `r=3` converges more slowly and marks the onset of instability for larger r.

**c. What values lead to oscillating or chaotic populations?**

For **3 < r ≤ 4**, the logistic map can exhibit stable periodic oscillations or chaos, depending on the specific growth rate. For `r=3.2`, the data alternates approximately between **0.5130445** and **0.7994555** (period two). At `r=3.5`, it shows a repeating period-four cycle. At `r=3.9`, the trajectory is irregular and is in a chaotic regime. Increasing r does not mean every single r value becomes chaotic: periodic windows also occur at higher r.

## Step 4 — Visualizing with Static Graphs

**a. What small changes were made and how do the graph programs work?**

Both programs read CSV rows and translate iterations into horizontal coordinates and population values into vertical coordinates. `CSVtoPNG.java` renders a static PNG file; its data line has been changed from blue to dark green and made thicker. `GraphFromCSV.java` opens a Swing graph window; its line is now maroon with a thicker stroke, and it explicitly paints a white background. Both graph routines also guard against division by zero when the input data has a constant range.

I ran the PNG exporter using every generated CSV file; see the seven images in `graphs/`. I also opened `GraphFromCSV.java` with the `r=3.2` data; see `evidence/step4_static.png`. The static plots display extinction, convergence, periodic oscillation, and irregular trajectories consistently with the answers in Step 3.

## Step 5 — Animated Visualization

**a. What changes were made, and how is animation driven compared with static graphs?**

In `GraphAnimationFromCSV.java`, the timer interval was changed from **100 ms to 75 ms** and the graph line changed from blue to purple with a thicker stroke. The Swing `Timer` triggers `actionPerformed()` repeatedly; each tick increases `currentIndex` and calls `repaint()`. Therefore, the animation displays progressively more points until it reaches the final one and the timer stops. In contrast, the static graph paints all its available data points in one operation, without a repeating timer. The program opened with the `r=3.5` period-four dataset; see `evidence/step5_animation.png`.

## Step 6 — GUI Interface

**a. What modifications did you make?**

I changed the initial growth rate in `RabbitPopulationGraph.java` from **3.5** to **3.2**, so the graph initially demonstrates period-two oscillation. I changed the window title, changed the plot line from blue to reddish brown in `PopulationPanel.java`, and improved input validation to reject non-finite values such as `NaN` and infinity. The app opened in a virtual display; see `evidence/step6_rabbit.png`.

**b. What events trigger the graph to redraw?**

The app recalculates and requests a repaint when the user clicks **Draw** with valid growth-rate/initial-population entries, or releases the **Iterations** slider after changing its value. It also renders its initial graph when the window first appears. Swing can repaint during window resizing/exposure. The test confirmed that changing r from 3.2 to 3.5 with Draw changes the generated data, and setting the iteration slider to 350 changes the plotted array length to 350 (`evidence/gui_interaction_check.txt`).

**c. Did you need to adjust any conclusions after using the GUI?**

The overall conclusions remain the same: low growth tends toward extinction, moderate growth settles at a fixed level, and higher growth can lead to cycles or chaos. The GUI makes it clearer that the starting population mainly affects the transient path in stable regimes, whereas in chaotic regimes the trajectory can be sensitive to its initial value. A more precise description of the higher-growth range is necessary: it contains periodic windows as well as chaotic regions.

## Verification and limitations

- **PASS** — All Step 1–5 sketch sources and Step 6 GUI source compile under OpenJDK 21.
- **PASS** — All seven CSV files were written by `LogisticMapGenerator`; every computed population for the selected valid inputs remains between 0 and 1.
- **PASS** — All seven static graph PNG files were generated by `CSVtoPNG`.
- **PASS** — Step 1, Step 4, Step 5, and Step 6 Swing windows opened in a virtual display; screenshots are included.
- **PASS** — GUI interaction test changed the circle size, triggered Draw, and triggered the iterations slider.
- **PASS** — Both Step 2 clients passed local HTTP mock tests.
- **NOT VERIFIED** — Live RANDOM.ORG requests, due to lack of external DNS/network access in the testing environment. Run both programs on an internet-connected computer to check this requirement directly.

**Note:** `LogisticMapGenerator` writes `iterations + 1` CSV rows (including iteration 0), while the provided `RabbitPopulationGraph` orbit API returns exactly `iterations` plotted values (including generation 0). These are separate program conventions, not a problem with the generated data.
