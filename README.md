# ABYSSAL — Secrets Beneath the Waves

A Fabric mod for Minecraft Java 1.21.11.

## Development
- Minecraft: 1.21.11
- Fabric Loader: 0.18.4+
- Java: 21

## Content
- Abyssal Crystal Ore, Abyssal Stone, Luminous Prismarine and Pressure Vent generate in deep ocean biomes.
- Deep Diver armor provides underwater utility and protection from deep-water penalties.
- Deepwater Tonic and Echo Compass support underwater exploration.
- Forgotten Sanctuary is a discoverable structure.
- The mod includes the custom dimension `abyssal:the_abyss` (initial dimension scaffold, currently uses vanilla Overworld terrain and biomes).

## Finding content and entering the dimension
- Find the sanctuary from the Overworld with: `/locate structure abyssal:forgotten_sanctuary`
- Enter the dimension (operator/cheats required): `/execute in abyssal:the_abyss run tp @s 0 100 0`
- From inside the dimension, search for the sanctuary with: `/locate structure abyssal:forgotten_sanctuary`

There is not yet a survival portal or custom biome for the dimension. The dimension is currently accessible through commands.

## Build
Run `./gradlew build` (Windows: `gradlew.bat build`). The output JAR is in `build/libs/`.
