# 🥊 Alamgir Vs Khorshed: 2D Fighting Game 🥊

Welcome to **Alamgir Vs Khorshed**, a high-performance, action-packed 2D fighting game built natively for Android using **Kotlin** and **Jetpack Compose**. 

Featuring a fully procedural 60 FPS physics loop, real-time synthesized 8-bit sound effects, dual-input map systems (Mobile & PC), and local/AI play modes, this lightweight brawler delivers classic arcade nostalgia with an elegant, modern design scheme.

---

## 📁 Project Architecture & Technical Stack

The code is designed following structured **MVVM / Clear Architecture** and contains 0% heavy third-party gaming dependencies.

```
/com.example/
├── MainActivity.kt               # Set up Edge-To-Edge and Landscape layout triggers
└── game/
    ├── audio/
    │   └── GameAudio.kt          # On-the-fly 8-bit sound wave & soundtrack synthesizer using AudioTrack
    ├── model/
    │   ├── Arena.kt              # Atmospheric arenas, ambient light schemes, and floor coordinates
    │   ├── Fighter.kt            # Physics (gravity, friction, boundaries), health, combos & smart bot AI
    │   └── GameViewModel.kt      # Main game thread, high-precision delta ticking, hitboxes & round state
    └── ui/
        └── GameView.kt           # Canvas renderer, Intro Logo animation, Character Select & controls HUDs
```

### Key Highlights
*   **Procedural Graphics & Particles:** Drawing characters using vector skeletal joints on Jetpack Compose Canvas, avoiding asset latency and optimizing storage.
*   **Procedural Audio Engine:** Soundwaves generated procedurally on a separate coroutine thread via `AudioTrack` API. No loaded `.mp3` or `.wav` latency!
*   **Intelligent Battle AI:** Real-time state machine for single-player battles. The AI blocks incoming strikes, lunges, backs away, and throws special projectiles intelligently based on distance and energy.
*   **Smooth Combat Combos:** Advanced input detection registers consecutive strikes (e.g., `PUNCH-PUNCH-KICK`) to unleash special multiplier damage with overlay popups.

---

## 🎮 Game Modes

1.  **VS SYSTEM AI (1 PLAYER):** Test your skills against a smart procedural bot that mirrors standard fighter mechanics, reaction speeds, and abilities.
2.  **VERSUS LOCAL (2 PLAYERS - SPLIT CONTROLS):** Share your screen or project on a desktop to fight local friends. Keyboard binds map split configurations for both fighters simultaneously!

---

## ⌨️ Controls & Key Bindings

### Mobile Dual-Gamepad HUD
The mobile gamepad overlays a curved, responsive translucent layout on top of the cinematic arena viewport:
*   `◄` / `►` (D-Pad): Run Left & Right
*   `▲` (Jump): Leap into the air
*   `SHIELD`: Toggle guard blocking to absorb 86% of incoming standard damage
*   `P (Punch)` / `K (Kick)`: Strike buttons
*   `SPECIAL`: Cast elemental powers (requires 50% energy)

### PC Desktop Keyboard Maps
For big screens, the keyboard input listens for standard keys globally:

| Action | Fighter 1 (Left Player) | Fighter 2 (Right Player) |
| :--- | :--- | :--- |
| **Walk Left** | `A` | `NumPad 4` |
| **Walk Right** | `D` | `NumPad 6` |
| **Jump Up** | `W` | `NumPad 8` |
| **Block / Guard** | `S` | `NumPad 5` (Hold Key) |
| **Standard Punch** | `J` | `NumPad 1` |
| **Heavy Kick** | `K` | `NumPad 2` |
| **Special Projectile** | `L` | `NumPad 3` |
| **Pause/Menu** | `Escape` | `Escape` |

---

## 💥 Characters Profile

### 1. Alamgir Hossain 🔴
*   **Aesthetic:** Strong, crimson red fighting jacket with black combat gloves.
*   **Combat Style:** Power strike heavyweight. High impact punch lunges.
*   **Special Artifact:** *Fire Fist* - Shoots blazing crimson power spheres across the battlefield.

### 2. Khorshed Alam 🔵
*   **Aesthetic:** Athletic build, cool electric blue combat hoodie, white sneaker tracks.
*   **Combat Style:** Swift footwork and fast kinetic combos. Agile leap speeds.
*   **Special Artifact:** *Electric Star* - Launches dynamic voltage plasma stars from a signature electric sidekick.

---

## 🏟️ Battle Arenas
*   **City Rooftop Night Arena:** Deep indigo twilight skies with a glowing full moon silhouette over the skyline.
*   **Underground Fight Club:** Cinematic dark brick cavern with ambient golden torches and warm radial lighting.
*   **Street Fighting Arena:** Gritty industrial brick wall with bright retro green neon tubes flashing in the background.

---

## 🛠️ Build and Export Guide

### Build Android APK
The project builds natively with standard Gradle.
To generate a release or debug APK, open your terminal and execute:
```bash
gradle assembleDebug
```
The compiled APK will instantly reside at `/app/build/outputs/apk/debug/app-debug.apk`. 

*Enjoy the ultimate show down between Alamgir Hossain and Khorshed Alam!* 🏆
