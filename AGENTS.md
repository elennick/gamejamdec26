# Project guidance

- Prefer accuracy over speed. Cross-check technical claims against multiple sources when possible. Keep responses concise and ask when a decision is unclear.
- Build the game in Java with libGDX. The browser build on itch.io is the sole release target. Start with GWT and keep shared gameplay in `core`.
- Target desktop-sized browser layouts while keeping the game functional on mobile browsers. Test sizing and input on both, and revisit touch controls as the game design takes shape.
- Prefer browser-only iteration. The starter currently includes an LWJGL3 launcher. Use it as a development aid if browser iteration becomes a bottleneck.
- Gamepads, multiplayer, and saves are open design decisions. If we add any of them, verify the relevant APIs and dependencies in the browser and test the feature in the itch.io embed.

## Code organization

- Encapsulate gameplay state and behavior in the objects that own them. `Player` owns its world position, facing, sprite, size, and movement speed, along with movement and rendering.
- Keep terrain generation and drawing in `World`. Each object disposes the resources it creates. Keep `Main` focused on lifecycle, viewport management, and coordinating updates and draws.
- Keep entities in their gameplay collections and draw from those collections. Store positions in world coordinates and use the same view origin for terrain and actors so they scroll together.
- Draw in named passes. Start with ground and actors, then add projectiles, effects, and HUD passes as needed. Draw actors with higher feet Y first so those closer to the bottom appear in front.

## Web build and itch.io

- Use `./gradlew :html:dist` to build the browser version and serve `html/build/dist/` over HTTP for local testing. Check GWT compatibility when adding dependencies or using Java runtime APIs.
- Use `./gradlew :html:distZip` to package the web build with `index.html` at the archive root. Keep asset paths relative and case-correct. Upload the ZIP as a playable HTML game on itch.io.
- Before building out gameplay, verify the release path on a draft itch.io page with a small build that loads an asset, accepts input, and plays audio after a click. Check canvas sizing, fullscreen, and input focus in the embed.
