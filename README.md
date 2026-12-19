# Immersive Wilderness Compatibility

IWCompat is a NeoForge companion for Minecraft 1.21.1. It adds hot iron blooms, ceramic retorts and the corresponding YTech machine rules. It also supplies seven missing spawn placement registrations when Alex’s Mobs Unofficial Port 1.22.17 is installed. It keeps the port's biome and spawn predicates. No separate Alex’s Mobs installation is needed for metallurgy.

## Install

Use Java 21, NeoForge 21.1.268 and YTech 1.21.1-0.10.13 on both sides. The exact YTech dependency protects injections into the furnace tick, bronze anvil and alloy smelter. JEI is optional. The Immersive Wilderness pack also uses Create 6.0.10 and supplies its own recipes, item tags and progression data.

Back up worlds before installing. Upgrade IWCore to the matching split build and install IWCompat at the same time. Remove the older combined IWCore jar. Loading both implementations would register the same content twice. Never save a world with missing registry entries. The old immersivewilderness namespace is intentional for saved items, block entities, heat deadlines and recipes.

## Data contract

A retorting charge needs one matching retort recipe, one correctly mounted retort beside the smelter and permission for the recipe's output. YTech owns fuel consumption and temperature. A successful increase of the expected output wears the installed retort. Standard alloys do not use this check.

IWCompat clears the vanilla command storage table `workshop:allowed` at server startup before normal startup listeners publish grants. Values are booleans keyed by the namespaced result item. Missing keys deny retorting. A standalone datapack can write the table after startup, for example with a scheduled function using `data modify storage workshop:allowed "create:zinc_ingot" set value 1b`. Never schedule such an override in the Immersive Wilderness pack.

The pack uses `data/workshop/tags/item/export.json` as its managed installation marker. Both companion mods must be present in that configuration. IWCore publishes decisions for those outputs at startup, on phase changes and on data reload. Both mods compile independently and use no shared companion Java classes.

## Build and verification

In the pack workspace run `./modgradle iwcompat build` from the repository root. In a separate checkout use the included Gradle wrapper with JDK 21. The build targets NeoForge 21.1.236 for compilation. The fixture checks the target port's registration gaps and both retort atlas layers, including animation timing. Recheck all three YTech injection targets and the seven spawn placements on any dependency upgrade. The client must be tested with the actual pack resources.

## License

GNU GPL version 3 only. See [LICENSE](LICENSE) and [NOTICE](NOTICE). When distributing binaries, make the matching complete source, resources, build scripts and wrapper available under the GPL. Other projects and their assets retain their own licenses.

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.
