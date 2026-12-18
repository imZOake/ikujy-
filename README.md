# Blue Anim Cutscene (Fabric 1.21.1, client-side)

Press **G** in game to play a 24.2 s cinematic built from your reference video, starring **your own Minecraft skin**,
with the video's audio and a bottom caption panel (portrait + your username + typewriter dialogue) synced to it.
Press **ESC** to skip. The key can be rebound under Controls > Blue Anim.

## What it does
- Skin: taken live from the pressing player (`player.getSkinTextures()`), including the outer layer, and slim/wide arms.
- Panel: portrait = your skin's face + hat layer cropped to a circle; name = your Minecraft username; text = the reference dialogue
  ("My impossible challenge," / "SO LET'S DO THIS!" / "YOU PIECE OF TRASH!" / "loved..." / "I want to be loved...").
- Audio: `assets/blueanim/sounds/cutscene.ogg` (extracted from your video). The cutscene clock starts with the sound
  (`CutsceneScreen.AUDIO_LATENCY`, default 0.06 s) and runs on real time, not game ticks, so dialogue stays in sync at any FPS.
- No interference with gameplay: the cutscene is a full-screen `Screen` that draws its own 3D scene with its own projection.
  The real camera, FOV, HUD and inputs are untouched; closing the screen returns you exactly where you were.
  It also ends if you take damage, die, or disconnect. Nothing is placed in your world; it is client-only (safe on any server).

## Standalone project
This folder is a complete, self-contained Fabric mod. You do not need to add it to any other project.
Unzip it anywhere and build it directly. It includes the Gradle wrapper (Gradle 9.1.0, which runs on Java 25).

## Build and install
```
cd blueanim-mod
./gradlew build          # Windows: gradlew.bat build   ->  jar in build/libs/blueanim-1.0.0.jar
./gradlew runClient      # optional: test in a dev client
```
Copy `build/libs/blueanim-1.0.0.jar` (not the `-sources` jar) into your `mods` folder together with Fabric API.
Requires Minecraft 1.21.1, Fabric Loader 0.16+, Fabric API, Java 21 or newer (Java 25 is fine).

`gradle.properties` holds Minecraft 1.21.1 / Yarn 1.21.1+build.3 / Loader 0.16.14 / Fabric API 0.115.0+1.21.1.
If Gradle reports one of these versions as not found, change that line to a version that exists for 1.21.1.

## Build on GitHub (no Java needed on your PC)
1. Create a new empty repository on github.com (for example `blueanim`).
2. Upload everything in this folder to it (drag the files into the web page, or `git init && git add . && git commit -m "init" && git push`).
   Make sure the `.github` folder and `gradle/wrapper/gradle-wrapper.jar` are included.
3. Open the repository's **Actions** tab. The "Build mod" workflow starts by itself on every push (or press **Run workflow**).
4. When it turns green, open the run and download **blueanim-jar** under *Artifacts*. Unzip it and put `blueanim-1.0.0.jar` in your `mods` folder.
5. For a permanent download link: create a tag such as `v1.0.0` (Releases > Draft a new release). The jar is attached to the release automatically.

If the run turns red, open it and copy the error text; that is the compile output I need to fix anything.

## Verification status (please read)
The network in my workspace could not reach Fabric's Maven or Mojang, so **I could not compile against Minecraft or launch the game.**
What I did verify:
- `com.blueanim.core` (timeline, 29 shots, camera, avatar rig, ball, stadium, effects, dialogue, portrait) has no Minecraft
  dependency; it compiles with plain `javac`, and a sweep of all 1,220 frames (25 fps, wide + slim skin) produced no errors or NaNs.
- `tools/preview/Preview.java` renders those exact frames with a software rasteriser; see `docs/previews/`.
- The client layer (`CutsceneScreen`, `GlRenderer`, `BlueAnimClient`) type-checks against stubs of the Minecraft/Fabric API
  signatures I used. That catches my own mistakes, not a wrong signature, so run `./gradlew build` once and send me any compile errors.
  Likeliest spots: `RenderSystem.applyModelViewMatrix()` / `getModelViewStack()` and `DrawContext.drawText` overloads.

## Limitations vs. the reference
- Roblox-specific art (the stadium, Kaiser's outfit, ink textures, UI icons) is rebuilt procedurally; nothing is extracted from Roblox.
  The character is your skin by design, so limb-block shots use your skin's textures.
- Post effects: colour inversion is exact (blend-mode trick). Depth of field and radial/motion blur are approximated with
  vignette, speed lines and soft glows, because vanilla 1.21.1 has no ready post-effect hook for a Screen.
- Timings are accurate to about +/-0.125 s (4 fps analysis); camera paths and poses are authored by eye from sampled frames.
- The track comes from your video; check the rights before distributing the mod.
- Last 0.24 s ramps to white so control returns smoothly (the reference ends on a hard cut).
