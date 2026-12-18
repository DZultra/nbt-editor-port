# NBT Editor
This is a mod built for editing items, blocks, and entities in Minecraft.

This repository is a port of [NBT Editor](https://modrinth.com/mod/nbt-editor) by [mega12345mega](https://github.com/mega12345mega/NBT-Editor) to newer Minecraft versions, based on the 1.21.11 port by Nebulajinxed. Please report issues with it [here](https://github.com/DZultra/nbt-editor-port/issues) instead of to the original authors.

List of every feature: [https://github.com/mega12345mega/NBT-Editor/wiki/List-of-Every-Feature](https://github.com/mega12345mega/NBT-Editor/wiki/List-of-Every-Feature)

Discord of the original mod: [https://discord.gg/PzeYTbEZjn](https://discord.gg/PzeYTbEZjn)

## Dependencies
* [Fabric API](https://modrinth.com/mod/fabric-api)
* [Mod Menu](https://modrinth.com/mod/modmenu) (optional, adds a button for the settings)
* [NBT Autocomplete](https://modrinth.com/mod/nbt-autocomplete) (optional, adds suggestions to the editor)

The mod works client-side only. Editing blocks, entities, and opened containers also requires it on the server, and permission level 2.

## Development
* `./gradlew build` builds the mod into `build/libs`
* `./gradlew runClientGameTest` starts the game and tests the editor

### Publishing
1. Set the `version` in `gradle.properties`, and commit and push everything
2. Write a summary of the release into `release-summary.md` (ignored by git)
3. `./gradlew publishGithub` creates the GitHub release, and requires the [GitHub CLI](https://cli.github.com)
4. `./gradlew publishModrinth` uploads the mod to Modrinth, and requires `modrinth_project` in `gradle.properties` and the `MODRINTH_TOKEN` environment variable

`./gradlew generateGithubReleaseNotes` shows the release notes without publishing anything.
