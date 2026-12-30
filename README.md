# PacMan in the Multiverse

A Java 21 maze game built with JGameGrid for SWEN30006 at the University of Melbourne. Collect every pill and gold piece before a monster catches you. Use the arrow keys to move.

The same game engine runs a fixed maze and a configurable multiverse mode. In the latter, gold is worth five points but makes monsters furious for five ticks. Ice freezes them for three ticks. A frozen Wizard can still move on alternating ticks.

## My contributions

I worked on the core [maze logic](app/src/main/java/pacman/maze) and designed [enemy behaviours](app/src/main/java/pacman/monsters).

This repository is a personal copy of a team project by **Ruiyun Hu**, **Zhicheng Wang** and **Ruipu Gao**. It preserves the original commit history from the course repository's `main` branch.

## Run the game

Install **JDK 21** and open a terminal in the project root. The repository includes the Gradle wrapper and JGameGrid. The first build needs internet access to download Gradle and resolve dependencies.

| Mode | Windows PowerShell | macOS or Linux |
| --- | --- | --- |
| Multiverse | `.\gradlew.bat :app:run --args="properties/game2.properties"` | `./gradlew :app:run --args="properties/game2.properties"` |
| Classic | `.\gradlew.bat :app:run` | `./gradlew :app:run` |
| Tests | `.\gradlew.bat :app:test` | `./gradlew :app:test` |

The game and tests open desktop windows. On Linux without a display, run `xvfb-run -a ./gradlew :app:test` with Xvfb installed. On Windows, if Gradle reports `ClassNotFoundException: PacManTest`, try a checkout under an ASCII-only path such as `C:\Projects\pacman-multiverse`.

## How the maze and enemies work

The [classic configuration](app/src/main/resources/properties/game1.properties) uses a built-in maze. The [multiverse configuration](app/src/main/resources/properties/game2.properties) enables three independent features.

| Setting | Behaviour |
| --- | --- |
| `feature1.active` | Adds Orion and Wizard to the available enemy types. |
| `feature2.active` | Enables fury and freeze effects. Ice overrides fury, and collecting gold cannot cancel an active freeze. |
| `feature3.active` | Loads the maze and spawn positions from `Map.layout`. |

[PropertyMapLoader](app/src/main/java/pacman/maze/PropertyMapLoader.java) reads a rectangular grid with 10–50 rows and 10–50 columns. Each row ends with a semicolon except the last. The map uses `x` for walls, `.` for pills, `g` for gold and `i` for ice. The player starts at `P`.

| Enemy | Map symbol | Movement |
| --- | --- | --- |
| [Troll](app/src/main/java/pacman/monsters/Troll.java) | `T` | Chooses a random available direction. |
| [Orion](app/src/main/java/pacman/monsters/Orion.java) | `O` | Uses breadth-first search to patrol gold locations, even after the player collects the gold. |
| [Wizard](app/src/main/java/pacman/monsters/Wizard.java) | `W` | Can cross a single wall when the cell beyond it is open. |

## Tests and design

Five [JUnit 4 scenarios](app/src/test/java/PacManTest.java) use [scripted moves](app/src/test/resources/properties) and check the event log. They cover classic gameplay, enemy movement, item effects, custom maps and all three features together.

[Domain class diagram](documentation/DomainClassDiagram.pdf) · [Design class diagram](documentation/DesignClassDiagram.pdf)
