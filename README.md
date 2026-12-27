# Game Jam 26

Desktop-only Java starter based on the official libGDX Gdx-Liftoff template.
The game starts with a window that draws the bundled libGDX logo.

## IntelliJ IDEA

Open this directory as a Gradle project. Use the included Gradle wrapper.
Select JDK 26 under **File → Project Structure → Project SDK** and under
**Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JVM**.
If needed, add a local JDK 26 or download one from the SDK picker.

After Gradle sync, select the **Run Game** configuration. The Gradle task
includes the JVM flags required for LWJGL3 on macOS.

## Terminal

Set `JAVA_HOME` to your JDK 26 installation, then run:

- `./gradlew build` to compile and assemble the project.
- `./gradlew :lwjgl3:run` to start the game.
- `./gradlew :lwjgl3:installDist` to assemble a desktop distribution with launch scripts.

Game code starts in `core/src/main/java/gamejam/Main.java`. Put game assets
in `assets/`. The desktop launcher lives in `lwjgl3/src/main/java/gamejam/lwjgl3/`.
