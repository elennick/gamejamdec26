# Game Jam 26

Web-first libGDX survivorlike prototype. Hold the arrow keys to walk, or touch and
hold in the direction you want to go. The knight stays centered while the ground
scrolls, and the canvas follows the browser or embed size.

## Browser preview and itch.io

```sh
./gradlew :html:distZip
python3 -m http.server 8080 --bind 127.0.0.1 --directory html/build/dist
```

Open [localhost:8080](http://localhost:8080). After making changes, run
`./gradlew :html:dist` and reload the page.

Upload `html/build/gamejam-web.zip` as a playable HTML game on itch.io.
The ZIP contains `index.html` at its root. Set the embed dimensions on itch.io
to choose the initial play area.

## Levels

Edit `assets/levels.json` to configure levels. The game starts with the first
entry in the `levels` array. The level timer controls how long new enemies spawn.
The ground uses lighter and darker shades of `groundColor` (a hex RGB color).

Each enemy type can specify `spawnIntervalSeconds`, a `maxAlive` cap, and
`initialPositions` as fractions of the starting viewport's half-width and
half-height. Positive Y is up. `spawnDistanceMultiplier` scales initial and
recurring spawn distances. Terrain entries use world coordinates in pixels.
Use `startingWeapons` to list equipped weapon types and `weaponPickups` to
place weapon types at world coordinates. The current weapon types are
`slashing_sword` and `spin_knife`.

## IntelliJ IDEA

Open this directory as a Gradle project. Use the included Gradle wrapper.
Select JDK 26 under **File → Project Structure → Project SDK** and under
**Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JVM**.
If needed, add a local JDK 26 or download one from the SDK picker.

After Gradle sync, select the **Run Game** configuration. The Gradle task
includes the JVM flags required for LWJGL3 on macOS.

## Desktop development

Set `JAVA_HOME` to your JDK 26 installation, then run:

- `./gradlew build` to compile and assemble the project.
- `./gradlew :lwjgl3:run` to start the game.
- `./gradlew :lwjgl3:installDist` to assemble a desktop distribution with launch scripts.

Game code starts in `core/src/main/java/gamejam/Main.java`. Put game assets
in `assets/`. The desktop launcher lives in `lwjgl3/src/main/java/gamejam/lwjgl3/`.
