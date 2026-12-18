# G-key cutscene: frame-by-frame breakdown

Source: `copy_0A917E1B...mov`, H.264, 1280x720, about 53 fps (variable), 24.19 s, stereo AAC 44.1 kHz.
Method: sampled at 4 fps (every 0.25 s, 97 frames), plus full-resolution crops of the bottom caption. Timecodes are accurate to about +/-0.125 s. I will re-sample at 12-25 fps around the hard cuts (marked CUT) when I build the keyframes.

Audio: the track is music and sound effects only. No spoken voice was detected. The dialogue is text only, so sync means matching the on-screen caption timing to the audio clock. Loudness: loud 0-5 s, dip at 5.5, build 6.5-11.5, falls to near silence 15-18 s (-27 to -40 dB), swells from 18.5 and peaks at 19.5, held through the finish.

---

## 1. UI in the reference

Removed (all of it):
- Roblox menu icons, "Server US 1 Illinois", ping/FPS icons, top-left
- Match timer (top centre, "02:42")
- Virtual joystick circle (top right)
- Chat log (left, from about 0.0 s, with a different chat box 13-17 s)
- "GOAL" and score text at the end (23.25-24.19 s)
- Scoreboard and avatar HUD (top left, 23 s+)

Kept and rebuilt: the bottom caption panel, described in section 3.

## 2. Shot list

| # | Time | Camera | Subject / action | VFX | Minecraft implementation |
|---|---|---|---|---|---|
| S01 | 0.00-0.25 | Extreme close-up, tilted, handheld | Avatar mid-kick, ball in left foreground | motion blur | Camera inside stage, roll about -12 deg, FOV about 85 |
| S02 | 0.25-0.50 | Same | Cyan/teal slash burst fills frame on ball impact | additive cyan streaks | Billboard slash quads plus particles |
| S03 | 0.50-1.25 | Ball sweeps right and fills the right half | Avatar behind, left; green ring shockwave at 0.50-0.75 | expanding ring decal | Ring quad scaling 0->1 over 0.4 s |
| S04 | 1.25-2.25 **CUT** | Wide static, stadium, goal at left | Ball falls and shrinks away from camera | none | Static camera, ball parabola |
| S05 | 2.25-3.50 **CUT** | Close, fills frame | Giant avatar limb block crosses frame with black ink slash lines, tumbles to bottom-left; pink/white/orange petals 2.5-3.25 | ink-line overlay, debris | Textured block with ink-line texture; particle spray |
| S06 | 3.50-3.75 **CUT** | Dark night, mid shot | Avatar stands, front view | heavy vignette | Dark stage, spotlight |
| S07 | 3.75-5.25 | Static, slow vignette pulse | Ball with blue lightning arcs enters from left, spins, drifts to centre and shrinks; avatar at right | lightning arc sprites, white-blue core glow | Ball model plus animated arc billboards; additive glow |
| S08 | 5.25-5.50 **CUT** | Front mid-shot | Avatar faces camera, green sparks at feet | sparks | |
| S09 | 5.50-5.75 | Fills frame | Particle burst (orange/pink/white confetti) | burst | 150-200 particles, outward velocity |
| S10 | 5.75-6.00 **CUT** | Low angle | Goal post and LED boards; blue marker | none | |
| S11 | 6.00-7.50 | Low angle, pushes in on avatar | Avatar (white/blue outfit, black ink streaks) leans left, kicks; ball lower right; lens-flare star at left grows from 6.25 | star flare, motion streaks | FOV 70->55; flare billboard |
| S12 | 7.75-8.00 **CUT** | Full frame | Blue radial speed-line burst, diagonal light beam | radial lines | Fullscreen quad, scrolling radial texture |
| S13 | 8.00-9.25 **CUT** | Dark star-field, slow push-in (about 1.0->1.1 scale) | Avatar wrapped in blue flame aura, ball dark below; jagged blue lightning in corners | flame sprites, lightning | Aura billboards pulsing at about 4 Hz; star particles |
| S14 | 9.50-10.25 | Fast push-in, then Dutch tilt | Closeup of avatar arm then face (9.75-10.0), blue splash shapes; 10.25 tilted ground shot | splash decals | Camera spline; roll to about 30 deg at 10.25 |
| S15 | 10.50-11.25 **CUT** | Inverted high-key stadium | Avatar block with black ink slashes, sparkle star at 10.75, black spinning ring at 11.0, grey negative at 11.25 | colour-invert post effect, ink swoosh | Post-process invert (custom shader), decals |
| S16 | 11.50 | Flash frame | Bright cyan, blue limb blocks tumbling | flash | Fullscreen additive cyan |
| S17 | 11.75-12.25 **CUT** | Wide, pulls back | Blue shatter/explosion with circular target emblem on the ground | shatter particles, ground rune | Emblem decal, 80+ shard particles |
| S18 | 12.50-13.75 **CUT** | Pan right | Giant ball foreground left with blue fragments; stands with hex signs; small avatar at right (13.50) | fragments | Ball scale about 3x near camera |
| S19 | 14.00-14.50 **CUT** | Dark interior, slow slide | Window-shaped light patch on floor/wall | none | Textured light quad, parallax slide |
| S20 | 14.75-15.25 **CUT** | Tilts up and closer | Avatar crouched/lying against purple-red curtain with ball; blue flames on ball | blue flame | Curtain backdrop |
| S21 | 15.50-16.50 | Very close, static, shallow focus | Top of a limb block, curtain blurred behind | depth-of-field blur | Blurred backdrop texture |
| S22 | 16.75-18.50 | Face close-up, slow drift | Face with glowing blue eyes looking at camera, ball at chest; limb block on left rotates slowly (about -35 deg to -25 deg) | eye glow, vignette | Skin head with emissive eye overlay |
| S23 | 18.75-19.50 **CUT** | Wide low angle at goalpost looking up | Stands full of lights; 19.25 dark blue blur, 19.50-19.75 refocus | blur | Radial blur shader |
| S24 | 20.00-20.50 | Ground-level skim toward LED boards | Fast forward move, slight roll | speed blur | Camera dolly |
| S25 | 20.75-21.25 **CUT** | Block fills frame | Brown skin block close, tan debris spray at 21.0-21.25 | debris | Particles |
| S26 | 21.50 | Dark | Avatar leaps upward (brown/white outfit) | none | Jump pose |
| S27 | 21.75-22.75 | Static, slight push-in | Blue-purple energy sphere around avatar, pink/blue lightning bolts, light rays, sparkle stars; sphere expands with prismatic ring | additive sphere, bolts | Expanding translucent sphere, bolt billboards |
| S28 | 23.00 | Full frame | White flash | flash | Fullscreen white, ease-out |
| S29 | 23.25-24.19 **CUT** | Wide stadium, grass | Fade down (GOAL/score text removed) | fade | Fade to normal view |

## 3. Bottom caption panel

Layout at 1280x720: centred horizontally, portrait centre about y=614 (diameter about 32 px), name line about y=637, caption text about y=654.

- Portrait: circular crop of the avatar head. Rebuilt from the player's skin face plus hat layer.
- Name: bold blue (about #1F3FD0), centred. Replaced by the Minecraft username (reference: "Mondo1565").
- Caption: white, bold, soft dark outline, centred, typewriter reveal. Lines 1, 4 and 5 are in mixed case, lines 2 and 3 in capitals. Trailing dots animate on lines 4 and 5.
- Transition: panel fades in over about 0.25 s before the first character and fades out over about 0.4-0.5 s after the last line.

### Dialogue timeline (exactly as displayed)

| Line | Text | Typing starts | Fully typed | Replaced / hidden |
|---|---|---|---|---|
| 1 | `My impossible challenge,` | 3.60 | 5.75 | 6.30 |
| 2 | `SO LET'S DO THIS!` | 6.50 | 7.75 | 8.10 |
| 3 | `YOU PIECE OF` + red word + `!` | 8.25 | 10.75 | panel fades 11.50-12.00 |
| (panel hidden) | | | | 12.00-15.75 |
| 4 | `loved...` | 16.00 | 16.75 | 17.20 |
| 5 | `I want to be loved...` | 17.25 | 18.75 | text fades 21.75-22.25, panel gone about 22.40 |

Typing speed is about 11-14 characters per second.

Not certain: the red word in line 3. It is about five letters plus "!", and the video resolution is too low to read it with confidence. Please tell me what it says.

Caption name `Mondo1565` is the Roblox username shown in the reference. It will be replaced by the player's Minecraft username (which Minecraft guarantees is 3-16 characters).

## 4. Audio sync design

- Extract: `kaiser_anim.ogg`, Vorbis, 24.2 s, already produced.
- Register a `SoundEvent` plus `sounds.json` entry; play non-positionally with `PositionedSoundInstance.master(...)` in the MASTER category.
- Timeline clock: driven by render-frame real time (not 20 Hz ticks), started the same frame the sound starts, so dialogue and camera keyframes stay frame-accurate regardless of tick jitter.
- Calibrated `AUDIO_LATENCY_MS` constant (default about 60 ms) to compensate for the sound engine's start delay.
- Pause handling: if the game pauses (single-player), the timeline freezes with the audio.
- Abort (ESC held or a skip key): stops the sound, restores camera/FOV/HUD in one cleanup path.

## 5. What Minecraft cannot do exactly (and the plan)

- **Stadium**: the reference is a Roblox map. I will build a client-side stage (pitch, goals, stands with emissive LED boards, floodlights) rendered only for the animation, so nothing is placed in the real world and gameplay is untouched.
- **Roblox avatar/limb distortions** (giant block limbs, ink textures): reproduced as textured cubes on the Minecraft player model. These look slightly different because the avatar is a Minecraft skin, as intended.
- **Colour inversion, radial blur, depth of field**: need custom post-processing. I will write these as post-effect shaders rather than approximating with overlays.
- **Ball texture and VFX sprites**: generated procedurally. I will not extract Roblox game assets.
- **Audio**: the track comes from your reference video. Fine for personal use; if you redistribute the mod, check the rights to that audio.

## 6. Open items before coding

1. Your existing Fabric project (not available in this workspace).
2. The red word in dialogue line 3.
3. Whether the "stage" approach (client-side only) is acceptable.

---

## 7. Implemented shot boundaries (final, from `Timeline.java`)

Boundaries were nudged to the nearest cut while building: S11 runs 6.00-7.75, S12 7.75-8.00, S14 9.25-10.50, S15 10.50-11.50,
S17 11.75-12.50, S18 12.50-14.00, S19 14.00-14.75, S20 14.75-15.50, S21 15.50-16.75, S22 16.75-18.75, S23 18.75-20.00,
S24 20.00-20.75, S25 20.75-21.50, S26 21.50-21.75, S27 21.75-23.00, S28 23.00-23.25, S29 23.25-24.19.
Dialogue line 3 is `YOU PIECE OF TRASH!` (confirmed by the user). Final 0.24 s of S29 ramps to white before control returns to the game.
