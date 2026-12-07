# Directional Sensitivity (Fabric 1.21.11)

Customize your **Horizontal (0°)**, **Diagonal (45°)**, and **Vertical (90°)** mouse sensitivity independently in Minecraft 1.21.11 to eliminate underflicks and overflicks.

## Features
- **Independent Axis & Diagonal Multipliers** (`0.10x` to `3.00x`):
  - Example: `Horizontal = 1.00x`, `Diagonal = 0.95x`, `Vertical = 0.85x` so diagonal flicks feel slightly faster than pure vertical adjustments.
- **Smooth $C^1$ Hermite Curve**: Uses smoothstep interpolation between $0^\circ$, $45^\circ$, and $90^\circ$ so there are zero sudden sensitivity jumps when crossing angles.
- **In-Game Menu with Live Curve Preview**:
  - Press **`O`** (rebindable in *Controls -> Key Binds -> Directional Sensitivity*)
  - Run **`/dirsens`** in chat
  - Or click **Configure** in **Mod Menu**
- **Built-in Presets**: Cycle between `Diagonal > Vertical`, `Anti-Overflick`, and `Diagonal Boost`, or reset to `1.00x`.
- **Persistent Config**: Saved automatically to `config/directionalsens.json`.

## Building the `.jar`
1. Open a terminal in this folder (with Java 21 installed).
2. If you don't have the Gradle wrapper yet, run `gradle wrapper` (or use a Gradle 9.x / 8.12+ installation) and then run:
   ```bash
   ./gradlew build
   ```
3. Copy `build/libs/directionalsens-1.0.0.jar` into your `.minecraft/mods/` folder alongside **Fabric API**.
