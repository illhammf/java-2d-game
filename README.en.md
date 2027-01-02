# Java 2D Game

[Bahasa Indonesia](README.md) | **English**

A top-down 2D game built with **Java Swing**, with no game engine and no external libraries.
This repository is teaching material for an **Object-Oriented Programming (OOP)** course, and shows that plain Java is enough to make a game.

The game is built in stages. Each stage applies one course topic and has its own write-up.

> The in-game text, code comments, and stage write-ups are in Indonesian. Class, method, and variable names are in English.

[![Java 2D Game website](screenshots/tahap-16_web.png)](https://illhammf.github.io/java-2d-game/)

**[Visit the website](https://illhammf.github.io/java-2d-game/)** (in Indonesian) | **[See the latest release](https://github.com/illhammf/java-2d-game/releases/latest)**

## Download and play
No JDK and no compiling needed.

| Computer | Download | How to open |
|---|---|---|
| Windows | [java-2d-game-windows.zip](https://github.com/illhammf/java-2d-game/releases/latest/download/java-2d-game-windows.zip) | extract the ZIP, then open `Java 2D Game.exe` |
| macOS, Linux, or any computer with Java 17 or newer | [java-2d-game-jar.zip](https://github.com/illhammf/java-2d-game/releases/latest/download/java-2d-game-jar.zip) | extract the ZIP, then run `java -jar java-2d-game.jar` from its folder |

If Windows shows a SmartScreen warning, click **More info**, then **Run anyway**. The warning appears because the app is not signed with a paid certificate.

To start, type your name in **Nama**, pick a map (**Peta**) and a difficulty (**Level**), then click **Mulai**. The game then asks two questions: whether this is a graded run or free play, and whether you want a time limit.

## Screenshots
| Menu | Gameplay |
|---|---|
| ![Menu](screenshots/tahap-14_menu.png) | ![Gameplay](screenshots/tahap-14_ingame.png) |
| **Mode question** | **Time is up** |
| ![Mode question](screenshots/tahap-14_konfirmasi.png) | ![Time is up](screenshots/tahap-15_waktuhabis.png) |

### From an empty window to a game
| Stage 01 | Stage 05 | Stage 08 | Stage 14 |
|---|---|---|---|
| ![Stage 01](screenshots/tahap-01.png) | ![Stage 05](screenshots/tahap-05.png) | ![Stage 08](screenshots/tahap-08.png) | ![Stage 14](screenshots/tahap-14_ingame.png) |
| window and player | map and coins | enemies | camera, time limit, and minimap |

## Running from source
To read and change the code, you need **JDK 25** and **Git**. Installation steps are in the [setup guide](docs/persiapan.md) (in Indonesian). The commands below are for Windows PowerShell.
```powershell
git clone https://github.com/illhammf/java-2d-game.git
cd java-2d-game
javac -d out src/game/*.java
java -cp out game.Main
```
Run it from the repository root, because the game loads its maps from the `maps` folder.

## How to play
Collect every coin to score 100. Coins are placed at random each time a game starts.
A yellow arrow points to the nearest coin, and the minimap in the corner shows the whole map.

| Mode | Result |
|---|---|
| Graded (*Pengambilan Nilai*) | saved to the scoreboard, even if you quit partway through |
| Free play (*Main Biasa*) | not saved |

After choosing a mode, set the time limit: type 10 to 600 seconds and click **Pakai Waktu**, or choose **Tanpa Waktu** for no limit. When time runs out, the coins you already have still count.

The scoreboard is stored in `hasil/papan-nilai.csv`, inside the game folder, and opens in Excel. Keep the file closed while playing, because Excel locks it.

| Key | Action |
|---|---|
| WASD or arrow keys | move |
| SPACE | swing the sword |
| F or 1 | Heart Potion (*Ramuan Hati*): restores one and a half hearts |
| G or 2 | Speed Potion (*Ramuan Kilat*): run faster for 6 seconds |
| H or 3 | Shield Potion (*Ramuan Tameng*): take no damage for 6 seconds |
| P or ESC | pause and resume |
| M | turn sound on or off |

| Enemy | Behavior | Hits to defeat |
|---|---|---|
| Guard (*Penjaga*) | walks back and forth | 2 |
| Chaser (*Pengejar*) | chases you when you are close, and can walk around trees | 3 |
| Slime | jumps in random directions | 1 |
| Bat (*Kelelawar*) | flies diagonally and bounces off obstacles | 1 |
| Ghost (*Hantu*) | harmless while faded, but cannot be hit either | 2 |

Defeated enemies come back at their starting point after 15 seconds.

| Difficulty | Extra chasers | Hearts lost per touch | Extra trees |
|---|---|---|---|
| Easy (*Mudah*) | 0 | 0.5 | 0% |
| Medium (*Sedang*) | 3 | 0.5 | 7% |
| Hard (*Sulit*) | 6 | 1 | 14% |
| Very Hard (*Sangat Sulit*) | 12 | 1.5 | 22% |

| Map | Size (tiles) | Coins | Enemies on Easy |
|---|---|---|---|
| 1. Grassland (*Padang Rumput*) | 24 x 18 | 10 | guards, chaser |
| 2. Twin Lakes (*Danau Kembar*) | 28 x 21 | 20 | guards, slimes |
| 3. Ghost Forest (*Hutan Hantu*) | 32 x 24 | 20 | all types |
| 4. Slime Swamp (*Rawa Slime*) | 32 x 24 | 20 | guards, chasers, slimes, bats |
| 5. Monster Nest (*Sarang Monster*) | 36 x 27 | 25 | all types |

## Course topics
Start with Stage 01 and work through them in order. The linked write-ups are in Indonesian.

| Stage | Class session | Topic | Added to the game |
|---|---|---|---|
| [01](docs/tahap-01.md) | 01 | Classes and Objects | window and player |
| [02](docs/tahap-02.md) | 02 | Data Types, Variables, Methods, Expressions | player position and info |
| [03](docs/tahap-03.md) | 03 | Control Statements | game loop, keyboard input, map |
| [04](docs/tahap-04.md) | 04 | Functions and Parameters | collision with trees |
| [05](docs/tahap-05.md) | 05-06 | Encapsulation | coins and score |
| [06](docs/tahap-06.md) | 07 | Memory Management | releasing collected coins from memory |
| [07](docs/tahap-07.md) | 08-09 | Inheritance | `Entity` and the first enemy |
| [08](docs/tahap-08.md) | 10 | Polymorphism | the chaser enemy |
| [09](docs/tahap-09.md) | 11 | Exception Handling | maps loaded from files, with a fallback map |
| [10](docs/tahap-10.md) | 12 | Java Collections Framework | inventory, potions, pathfinding |
| [11](docs/tahap-11.md) | 13 | Java GUI | menu, pause, hearts, win and lose screens |
| [12](docs/tahap-12.md) | - | Extension: topics combined | five maps, new enemies, animation |
| [13](docs/tahap-13.md) | - | Extension: topics combined | difficulty levels, camera, sword, score |
| [14](docs/tahap-14.md) | - | Extension: topics combined | scoreboard, time limit, sound, minimap |
| [15](docs/tahap-15.md) | - | Extension: topics combined | time limit choice, potion keys, returning enemies |
| [16](docs/tahap-16.md) | - | Extension: release | downloads, automated releases, website |

## Repository layout
| Folder | Contents |
|---|---|
| [src/game](src/game) | game code, with a short list of classes in [src/README](src/README) |
| [src/demo](src/demo) | small terminal programs that demonstrate single concepts |
| [maps](maps) | map files, including some that are broken on purpose |
| [docs](docs) | write-up and exercises for each stage |
| [screenshots](screenshots) | images from each stage |
| [site](site) | the website |
| [release](release) | builds the ZIP files for download |
| [.github/workflows](.github/workflows) | publishes releases and the website automatically |

## Viewing the code at each stage
Every stage has a Git tag.
```powershell
git checkout tahap-01   # code as of Stage 01
git checkout main       # back to the latest version
```
Tags that start with `v`, such as `v1.0.0`, mark versions you can download.
