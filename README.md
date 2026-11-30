# QMKraft

**By SulCraft Team**

*Your controls. Your layout. Your Minecraft.*

QMKraft is an independent, QMK-inspired touchscreen customization addon for [Controlify Enhanced](https://github.com/dx-Arcus/Controlify-Enhanced).

It extends Minecraft's touchscreen experience through customizable widgets, contextual layers, nested pages and shareable inputpacks.

## Features

- Custom touchscreen buttons with tap, hold and toggle behavior.
- Configurable native touchscreen control positions.
- Nested pages and contextual layers.
- Independent action and feature-state providers.
- Dynamic mod configuration directories.
- Adaptive widget sizing and configurable audio.
- Shareable ZIP and directory-based inputpacks.
- Optional integrations with other Minecraft mods.

## Requirements

- Minecraft 26.3
- Fabric Loader 0.19.5 or newer
- Fabric API
- Java 25 or newer
- Controlify Enhanced 3.5.3-3.6+mc26.3 and its required dependencies

QMKraft is client-side and does not require installation on the server.

## Installation

1. Download [Controlify Enhanced](https://github.com/dx-Arcus/Controlify-Enhanced/releases).
2. Install its required dependencies.
3. Download QMKraft from GitHub Releases.
4. Place the JAR in your Minecraft instance's `mods` directory.
5. Optionally install an inputpack in the instance's `inputpacks` directory.
6. Open QMKraft through Minecraft's Controls settings or Mod Menu.

## Inputpacks

Inputpacks define touchscreen layouts, widgets, pages, layers,
actions, appearance and audio settings.

An example inputpack is available in `examples/sulcraft-vanilla-plus/`.

Inputpacks can be distributed as ZIP archives or editable directories.

## Architecture

QMKraft separates its core widget, profile, action, state and layout
systems from Minecraft-specific and dependency-specific compatibility
adapters.

The goal is to keep inputpacks and core functionality independent
of individual game versions, launchers and operating systems
wherever possible.

## Building from source

Use JDK 25 and the included Gradle wrapper.

Create a `libs` directory in the project root and obtain the following
compile-time dependencies from their respective projects:

- [Controlify Enhanced](https://github.com/dx-Arcus/Controlify-Enhanced/releases):
  `Controlify-Enhanced-3.5.3-3.6+mc26.3-universal.jar`
- [Mod Menu](https://modrinth.com/mod/modmenu):
  `modmenu-21.0.0.jar`
- [Effortless Building](https://modrinth.com/mod/effortless-building):
  `effortlessbuilding-fabric-26.3-4.3.jar`

These dependencies are not bundled with the repository.

Linux and macOS:

    ./gradlew build

Windows:

    gradlew.bat build

The compiled JAR will be available in `build/libs/`.

Custom dependency locations can also be supplied through the Gradle
properties `enhanced_jar`, `modmenu_jar` and `effortlessbuilding_jar`.

No particular Minecraft launcher is required.

## Development status

QMKraft is currently experimental.

- The visual layout editor is not yet implemented.
- Advanced customization is available through JSON.
- Compatibility with other Minecraft and Controlify Enhanced versions
  is not guaranteed.
- Windows and macOS have not yet been independently tested.

## Development disclosure

QMKraft is a human-directed, AI-assisted project. Its design,
requirements, architecture, gameplay testing and development decisions
are directed by its maintainer, with substantial AI assistance in code
implementation and debugging.

## Credits

QMKraft builds upon the touchscreen functionality provided by:

- [Controlify Enhanced — dx-Arcus](https://github.com/dx-Arcus/Controlify-Enhanced)
- [Controlify — isXander and contributors](https://github.com/isXander/Controlify)

QMKraft is an independent project and is not officially affiliated
with either project.

## License

QMKraft's original project code is licensed under the GNU Affero
General Public License v3.0 only (`AGPL-3.0-only`).

Third-party projects retain their respective licenses.
