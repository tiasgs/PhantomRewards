# PhantomReward

**A lightweight Paper plugin that lets players disable phantoms after earning the vanilla "Two Birds, One Arrow" advancement.**

PhantomReward is a small, standalone plugin. It has no dependency on TBase, PlaceholderAPI, Vault, or any other plugin.

## Features

- Unlock `/phantoms` after completing `minecraft:adventure/two_birds_one_arrow`.
- Toggle phantom protection individually.
- Prevent protected players from being targeted or damaged by phantoms.
- Cancel phantom spawns when every nearby player is protected.
- Remove nearby phantoms already targeting a player when protection is enabled.
- Persist each player's setting across restarts.
- Configurable messages in Portuguese, English, Spanish, and German.
- Simple configuration and reload command.

## Requirements

- Paper 1.21 or newer.
- Java 21 or newer.

No other plugins are required.

## Installation

1. Download the latest `PhantomReward` JAR from the Releases page.
2. Put it in the server's `plugins` folder.
3. Start or restart the server.
4. Configure `plugins/PhantomReward/config.yml` if desired.

## Commands

| Command | Description | Permission |
|---|---|---|
| `/phantoms` | Toggle your phantom protection after unlocking it. | `phantomreward.use` |
| `/phantoms reload` | Reload the configuration. | `phantomreward.admin` |
| `/phantoms lang <pt\|en\|es\|de>` | Change the server's default language. | `phantomreward.admin` |

## Configuration

```yaml
settings:
  language: "en"
  clear-radius: 64
  spawn-check-radius: 96
```

Available languages: `pt`, `en`, `es`, `de`.

All player-facing messages can be edited in the `messages` section of `config.yml`.

Player preferences are stored in `plugins/PhantomReward/data.yml`.

## Building from source

Requires JDK 21 and Maven.

```bash
mvn clean package
```

The compiled JAR will be available in `target/`.

## Contributing

Bug reports and pull requests are welcome. When reporting a bug, include the Paper version, Java version, relevant server log, and steps to reproduce it.

## License

PhantomReward is distributed under the MIT License. See [LICENSE](LICENSE).
