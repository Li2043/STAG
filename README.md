# STAG Game Server

STAG Game Server is a Java 17 implementation of a socket-based text adventure game engine. It loads a game world from DOT files, loads custom actions from XML files, and processes player commands through a server-client command protocol.

## Features

- Loads locations, paths, artefacts, furniture, and non-player characters from Graphviz DOT configuration files.
- Loads custom game actions from XML, including triggers, subjects, consumed entities, produced entities, and narration.
- Supports built-in commands: `look`, `get`, `drop`, `goto`, `inv` / `inventory`, and `health`.
- Supports multiple players, player inventories, player health, entity availability checks, and action ambiguity handling.
- Includes JUnit tests for entity loading, command parsing, built-in commands, custom actions, multiplayer behaviour, and health mechanics.

## Tech Stack

- Java 17
- Maven
- JUnit 5
- Graphviz DOT parser via the local `libs/` Maven repository

## Project Structure

```text
stag/
├── config/                  # Game world and action configuration files
│   ├── basic-actions.xml
│   ├── basic-entities.dot
│   ├── extended-actions.xml
│   └── extended-entities.dot
├── libs/                    # Local Maven dependency repository
├── src/main/java/edu/uob/   # Main game server, world, entities, parsers, and action logic
├── src/test/java/edu/uob/   # Unit and integration tests
├── pom.xml                  # Maven project configuration
├── mvnw                     # Maven wrapper for Unix-like systems
└── mvnw.cmd                 # Maven wrapper for Windows
```

## Requirements

- JDK 17 or later
- Maven, or the included Maven Wrapper

The first Maven Wrapper run may require internet access to download Maven itself. The project also uses a local dependency repository under `libs/` for `com.alexmerz.graphviz:dot-parser:1.0`.

## Build and Test

From the project root:

```bash
./mvnw test
```

On Windows:

```cmd
mvnw.cmd test
```

If Maven is installed globally, this also works:

```bash
mvn test
```

## Run the Server

The default server entry point uses `config/extended-entities.dot` and `config/extended-actions.xml`, then listens on port `8888`.

```bash
./mvnw exec:java@server
```

On Windows:

```cmd
mvnw.cmd exec:java@server
```

## Run the Client

Start the server first, then run the client in another terminal:

```bash
./mvnw exec:java@client
```

## Command Format

Commands use the following format:

```text
<player-name>: <command>
```

Example commands:

```text
simon: look
simon: get axe
simon: goto forest
simon: get key
simon: unlock trapdoor with key
simon: inventory
simon: health
```

## Configuration

The game can be changed without modifying Java source code by editing the files in `config/`:

- Entity files use DOT format to define locations, paths, artefacts, furniture, and characters.
- Action files use XML to define triggers, subjects, consumed entities, produced entities, and narration.

The default runtime configuration is selected in `GameServer.main()`.

## Notes for GitHub

Generated build output, IDE settings, and operating-system metadata should not be committed. This repository includes a `.gitignore` file for common Java, Maven, IntelliJ IDEA, macOS, and temporary files.

## License

No license has been specified yet. Add a `LICENSE` file before publishing if you want others to reuse, modify, or distribute the project under defined terms.
