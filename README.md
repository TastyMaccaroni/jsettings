# JSettings

A small client mod (Fabric 1.21.1) that sets up JP's Minecraft settings the first time a pack is launched.
Needs Fabric API. Essential, Iris and Cubes Without Borders are optional; their settings only apply when they are installed.

- **Get the jar:** Actions tab > latest **build** run > `jsettings-jar`. Unzip it and put the jar in the pack's `mods` folder.
- **Change a setting:** edit [`src/main/resources/jsettings.txt`](src/main/resources/jsettings.txt) and commit. GitHub builds a new jar.
- **In-game changes stick.** Each setting is applied once per pack. To apply them all again, delete `config/jsettings-applied.txt`.
