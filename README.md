# Fight Friends

Fight Friends is an object-oriented Java game where players explore biomes, collect animal companions, and battle trainers. Merchants sell supplies, potions heal and boost friends, and battles award experience and gold. The terminal lets you choose actions and combat strategies while a Swing map shows the world and your party. The game also supports an automatic command provider.

## Run the game

Use JDK 21 or newer. Open this directory as a Gradle project in your IDE, open [TerminalGame.java](src/main/java/fightfriends/TerminalGame.java), and run **`TerminalGame.main()`** using the Run button next to its `main` method. Play by typing into the IDE Run console. A Swing world-map window opens alongside it after you enter your name.

Alternatively, start the same entry point from a terminal (use `gradlew.bat` on Windows):

```sh
./gradlew run --console=plain -q
```

Enter your name, then choose the numbers shown in the menu. Options depend on your current area and inventory, so their numbers can change. If there are multiple targets, a second menu lets you choose one.

- **INVENTORY:** show player health, gold, friends, and backpack contents.
- **MOVE:** travel to a neighboring area and record the visit.
- **TAKE:** pick up gold, supplies, or a wild friend, subject to inventory capacity.
- **BUY:** purchase a specific item from a local merchant.
- **HEAL:** consume a potion to restore a friend's health and boost its attack for the next battle.
- **FIGHT:** battle a trainer using each side's first healthy friend. Choose Normal, Aggressive, Defensive, or Run each turn; the opponent chooses randomly. Battle observers display strategies, damage, and results.
- **REST:** end the turn without moving; this does not restore health.

The player starts in the center village with no friends. Explore and TAKE a wild friend before challenging a trainer. Movement and rest end a turn; the other commands allow more actions within that turn. Close terminal input with Ctrl+D on macOS/Linux or Ctrl+Z then Enter on Windows to quit.

## World map window

The map uses Swing, like the Polymorphia homework viewers. Each tile displays the **same area name used in the terminal**, its biome, coordinates, and visit status. Generated wild areas receive biome-specific names from `AreaFactory`, such as Mosswood, Copper Dunes, or Frostfang Reach. Explicit names such as Home Village are preserved; random names can repeat.

- Forest, desert, tundra, and village tiles have different colors. A blue border and **YOU** mark your location.
- Click a tile to show its name, biome, coordinates, characters, and collectibles in **Selected area**. Clicking inspects an area; use MOVE in the terminal to travel.
- **Your friends** stays visible below the area details. It lists names, species, levels, current/max HP, attack, speed, XP, and pending potion boosts, and marks knocked-out friends. An empty party shows a reminder to explore and TAKE a friend.
- The map is scrollable, and the sidebar divider can be dragged to give area details or friends more room. The whole world is visible; there is no fog of war.

Continue choosing actions in the terminal. `FightFriends` implements `Subject` and notifies observers when the game starts, after each command, and when it ends. `WorldMapObserver` reads the world on the game thread and sends display snapshots to Swing's event thread, so it does not store a second player position. The map refreshes after a battle finishes, rather than after each battle turn.

Closing the map leaves terminal play running. Closing terminal input closes the map too. Environments without a graphical display continue with terminal-only play.

## Presentation requirements and code walkthrough

### Four demonstrated design patterns

| Pattern | Code to show | How it is used and demonstrated |
| --- | --- | --- |
| Command | [ICommand](src/main/java/fightfriends/commands/ICommand.java), [Command](src/main/java/fightfriends/commands/Command.java), [FightFriends](src/main/java/fightfriends/FightFriends.java) | Move, take, buy, heal, fight, rest, and inventory are command objects. The game loop asks a `CommandProvider` for an `ICommand` and executes it without needing to know the concrete action. Demonstrate different actions through the same loop. |
| Strategy | [BattleStrategy](src/main/java/fightfriends/strategy/BattleStrategy.java), [Battle](src/main/java/fightfriends/battle/Battle.java) | Normal, Aggressive, Defensive, and Run provide interchangeable damage and escape behavior. `Battle.playTurn()` uses the selected strategies through their interface. Demonstrate choosing different strategies without changing either animal class. |
| Observer | [Subject](src/main/java/fightfriends/observers/Subject.java), [Observer](src/main/java/fightfriends/observers/Observer.java), [Battle](src/main/java/fightfriends/battle/Battle.java), [ConsoleObserver](src/main/java/fightfriends/observers/ConsoleObserver.java), [WorldMapObserver](src/main/java/fightfriends/ui/WorldMapObserver.java) | Both `Battle` and `FightFriends` implement `Subject`. Battle events update the console observer; game events update the map and party panel after commands. Demonstrate moving, collecting a friend, and completing a battle, then show the observer tests attaching, detaching, and recording events. |
| Builder | [World.Builder](src/main/java/fightfriends/World.java), [FightFriends.buildWorld](src/main/java/fightfriends/FightFriends.java) | The builder assembles a grid, village, player, characters, and collectibles in steps before returning the world. Show the random 10-by-10 game world and the small explicit world used in tests. |

Additional patterns available to discuss:

- **Factory:** [CommandFactory](src/main/java/fightfriends/commands/CommandFactory.java) constructs concrete commands and returns `ICommand`. `CharacterFactory`, `FriendFactory`, `AreaFactory`, and `ArtifactFactory` centralize domain-object construction and defaults. These are simple factories, rather than a claim that every factory implements the GoF Factory Method pattern.
- **Template Method:** `Command.executeCommand()` is final and defines the common execute-and-report sequence. Concrete commands implement `execute()`, while the base class handles success/failure logging. This is the implemented template; animal subclasses do not currently implement a combat template.

### Dependency injection and polymorphism

[TerminalGame](src/main/java/fightfriends/TerminalGame.java) wires the application together. `FightFriends` receives a `World`, a `CommandProvider`, and a turn limit through its constructor. The same game loop can use `TerminalCommandProvider` for a person or `AutomaticCommandProvider` for automatic play.

`CommandFactory` receives two `ChoiceProvider` implementations and passes them into battles. Terminal play supplies terminal choices for the player and random choices for the opponent; tests supply fixed choices. `TerminalCommandProvider` also receives its `Scanner` and `PrintStream`, allowing tests to provide scripted input and capture menus without waiting for keyboard input. `Leash` receives a `Die`, so capture tests can control rolls. `WorldMapObserver` receives the same `World` used by the game and is attached in `TerminalGame`; the game depends on `Observer`, not Swing. `AreaFactory` accepts a `Random` so name selection can be controlled in tests.

These dependencies are passed into constructors instead of being selected inside the game loop or battle. Polymorphism appears when the loop executes different `ICommand` objects and when `Battle` calls different `BattleStrategy` implementations through the same interface.

### Tests and method coverage

The assignment requires **at least 50% method coverage of core model code**, excluding UI code. The Gradle configuration retains the project's stricter **100% method coverage per included class** rule. The coverage check excludes the Swing `fightfriends.ui` package, `TerminalGame`, `TerminalCommandProvider`, and `TerminalChoiceProvider`; terminal behavior still has automated tests. `ConsoleObserver` remains included. Verified on November 30, 2026: **213 tests pass**, and **360 of 360 methods (100%)** in the included classes are covered. Re-run the build to refresh these numbers after further changes.

```sh
./gradlew clean build
```

This compiles the project, runs JUnit and Cucumber tests, checks method coverage, and generates reports:

- [JaCoCo coverage report](build/reports/jacoco/test/html/index.html): open this during the presentation and show the **Methods** column. The report includes UI classes even though the enforcement rule excludes the UI classes above.
- [JUnit results](build/reports/tests/test/index.html).
- [Cucumber results](build/reports/cucumber/report.html).

Meaningful tests cover inventory capacity and immutable input lists, item filtering and formatting, failed purchases returning stock without charging, world pickup and movement, battle strategy behavior, observer notifications after world changes, read-only grid snapshots, biome-specific name generation, potion boosts, and terminal command selection. The Cucumber scenarios cover starting in the world, moving to a neighboring area, and blocking movement outside the map.

## Demo walkthrough

1. Run **`TerminalGame.main()`** in your IDE (or `./gradlew run --console=plain -q` in a terminal), enter your name, and show the map beside the terminal. Point out the named biome tiles, player marker, and empty **Your friends** panel. Click a tile to inspect it, then show INVENTORY in the terminal.
2. Show BUY in the village. Choose an affordable item and show the changed balance/inventory.
3. MOVE through neighboring areas and point out the updated player marker and visited tiles. TAKE available gold and a wild friend; show the friend appearing in **Your friends** and INVENTORY.
4. Find a trainer and FIGHT. Choose combat strategies and point out the console observer output. After the battle ends, show the updated HP and XP in **Your friends**. Escape can end a battle as a draw; victory is not guaranteed.
5. With a potion and a friend, demonstrate HEAL, the consumed item, and the updated HP and pending attack boost in **Your friends**. Close terminal input to exit and close the map.

The live world is randomized, so finding a friend, potion, or suitable opponent may take exploration. For a short, repeatable demonstration, run the scripted game-loop test:

```sh
./gradlew test --tests 'fightfriends.commands.TerminalCommandProviderTest.presentationDemoRunsThroughTheGameLoop' --rerun-tasks --console=plain
```

It uses the real game loop, commands, terminal input parsing, and battle observer with a small fixed world and scripted choices: inventory, buy bread, take gold, heal, fight, inventory, and move. Assertions verify the final location, gold, consumed potion, defeated opponent, and health. It does not wait for keyboard input or open the Swing map; use `TerminalGame.main()` to demonstrate the graphical view. Run the full build again afterward to restore the full-suite coverage report.

## Current scope

The game is playable but has no victory objective yet; terminal play continues until player death or input closes. Battles use the first healthy friend on each side rather than a party-selection menu. Wild friends are currently acquired through TAKE; the tested leash-capture calculation is not wired into that command. Food can be collected and bought but has no consume command yet. These are future features, not capabilities to claim during the demo.

`World` owns character positions and derives the single player's current area. Each `Area` owns its ground collectibles. `Player` owns its backpack, gold, friends, and visited-area history. Backpack construction copies the supplied list so adding or removing items does not depend on whether the caller used `List.of(...)`.

## Directory structure

```text
Fight-Friends/
├── build.gradle / settings.gradle
├── gradlew / gradlew.bat / gradle/wrapper/
└── src/
    ├── main/
    │   ├── java/fightfriends/
    │   │   ├── TerminalGame.java      # Terminal entry point and dependency wiring
    │   │   ├── FightFriends.java      # Game loop and random world setup
    │   │   ├── World.java             # Positions, areas, pickup, and Builder
    │   │   ├── Backpack.java
    │   │   ├── Collectible.java / Gold.java / Die.java / RandomDie.java
    │   │   ├── areas/                 # Biomes, AreaContent, and AreaFactory
    │   │   ├── artifacts/             # Food, FriendPotion, Leash, and ArtifactFactory
    │   │   ├── battle/                # Battle and choice providers
    │   │   ├── characters/            # Player, Trainer, Merchant, and CharacterFactory
    │   │   ├── commands/              # Commands, factory, terminal/automatic providers
    │   │   ├── friends/               # Animals, stats, experience, and FriendFactory
    │   │   ├── move/                  # Movement providers
    │   │   ├── observers/             # Subject, Observer, ConsoleObserver
    │   │   ├── purchase/              # Purchase providers
    │   │   ├── strategy/              # Combat strategies
    │   │   └── ui/                    # Swing world-map observer
    │   └── resources/logback.xml
    └── test/
        ├── java/fightfriends/         # Model tests and fixed test helpers
        │   ├── areas/ / artifacts/ / battle/ / characters/
        │   ├── commands/ / friends/ / move/ / strategy/
        │   └── stepdefs/              # Cucumber world steps
        └── resources/
            ├── cucumber.properties
            └── features/gamePlay.feature
```
