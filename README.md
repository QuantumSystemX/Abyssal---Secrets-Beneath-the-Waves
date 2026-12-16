# ABYSSAL — Secrets Beneath the Waves

An ocean-expedition and deep-sea survival content mod for Minecraft Java Edition.

## Target platform
- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.4+
- Fabric API 0.141.1+1.21.11
- Java 21

## Included gameplay
- New resources: Abyssal Shards, Abyssal Pearls, Biolume Gel and Pressure Crystals.
- New blocks: Abyssal Stone, Abyssal Crystal Ore, Luminous Prismarine and Pressure Vents.
- Abyssal Crystal Ore, Abyssal Stone, Luminous Prismarine and Pressure Vents are added to deep-ocean underground generation.
- Deepwater Tonic grants Water Breathing for 90 seconds, plus short Conduit Power and Dolphin's Grace effects.
- Deep-water pressure strain below Y=-40 applies Mining Fatigue and Slowness unless the full Deep Diver set is worn.
- A craftable Deep Diver armor set. Wearing the complete set underwater refreshes Water Breathing, Conduit Power and Dolphin's Grace.
- The Echo Compass scans for the nearest Forgotten Sanctuary within a 16-chunk search radius and reports its coordinates.
- The Forgotten Sanctuary jigsaw structure is configured for deep oceans, with a named Abyssal Watcher elder-guardian boss and drowned encounters.
- A sanctuary treasure loot table, crafting recipes, repair tag and exploration/gear advancements.
- English and Russian translations, item definitions, block/item assets and an automated GitHub Actions build.

## Build
Use JDK 21 and Gradle 9.2.1, then run `gradle build`. The mod JAR is written to `build/libs/`.

## Install
Install Fabric Loader for Minecraft 1.21.11, then place the ABYSSAL JAR and matching Fabric API JAR in the game's `mods` folder.

## Testing status
A successful CI compile does not prove that world generation, structure placement, loot or equipment rendering work in a live world. Test in a new world and inspect the GitHub Actions build before distributing the JAR. The current structure uses a single NBT template; it is a compact first ruin rather than a multi-room dungeon.

Created by **QuantumSystemX**.
