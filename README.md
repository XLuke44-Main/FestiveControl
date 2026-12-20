# Festive Control

Festive Control manages Minecraft's seasonal features, allowing Halloween, Christmas and New Year effects to be enabled or disabled individually.

The mod also provides a public, read-only API for other mods to check festive settings and respect the configured preferences.

## Features

### Halloween

- Toggle pumpkin and jack-o'-lantern headwear on zombies.
- Toggle pumpkin and jack-o'-lantern headwear on skeletons.
- Toggle Halloween-specific bat spawning behaviour.
- Toggle Halloween main menu splash text.

### Christmas

- Toggle Christmas present textures on normal and trapped chests.
- Toggle Christmas main menu splash text.

### New Year

- Toggle New Year main menu splash text.

## Configuration

All settings are available through the in-game configuration screen:

**Main Menu → Mods → Festive Control → Config**

Settings are organised into four categories:

| Category      | Description                      |
| ------------- | -------------------------------- |
| **General**   | Master toggles                   |
| **Halloween** | Halloween event-specific toggles |
| **Christmas** | Christmas event-specific toggles |
| **New Year**  | New Year-specific toggles        |

## Mod Compatibility API

Festive Control provides a public, read-only API that allows other mods to check the player's festive preferences and adjust their own seasonal features accordingly.

### Holiday settings

These methods check whether the main toggle for each holiday is enabled.

| Method | Description |
|---|---|
| `isHalloweenEnabled()` | Checks whether Halloween is enabled. |
| `isChristmasEnabled()` | Checks whether Christmas is enabled. |
| `isNewYearEnabled()` | Checks whether New Year is enabled. |

### Individual feature settings

These methods check whether a specific feature is enabled, taking the corresponding holiday's master toggle into account.

| Method | Description |
|---|---|
| `isZombiePumpkinsEnabled()` | Checks Halloween pumpkin headwear for zombies. |
| `isSkeletonPumpkinsEnabled()` | Checks Halloween pumpkin headwear for skeletons. |
| `areBatSpawnChangesEnabled()` | Checks Halloween-specific bat spawning behaviour. |
| `areChestPresentTexturesEnabled()` | Checks Christmas chest textures. |
| `isHalloweenSplashTextEnabled()` | Checks Halloween main menu messages. |
| `isChristmasSplashTextEnabled()` | Checks Christmas main menu messages. |
| `isNewYearSplashTextEnabled()` | Checks New Year main menu messages. |

### Configuration status

| Method | Description |
|---|---|
| `isConfigurationLoaded()` | Checks whether Festive Control has successfully loaded its configuration. |

### API access and usage

The API is available through:

`xluke44.festivecontrol.api.FestiveControlAPI`

Example:

```java
import xluke44.festivecontrol.api.FestiveControlAPI;

if (!FestiveControlAPI.isHalloweenEnabled()) {
    // Skip this mod's Halloween event.
}
```

The API is read-only. Other mods can retrieve settings but cannot modify them.

Feature-specific methods return the effective setting. Both the holiday's master toggle and the individual feature toggle must be enabled for the method to return `true`.

The API reports configured preferences, **not whether the current date falls within minecraft's seasonal period.**

For optional integrations, other mods can check whether Festive Control is installed before accessing its API. For required integrations, the `required-after:festivecontrol` dependency ensures that Festive Control is loaded before the dependent mod.

## Compatibility

Festive Control handles features on both the server and client.

**Server-side features:**

- Halloween pumpkin headwear on mobs.
- Halloween-specific bat spawning behaviour.

**Client-side features:**

- Christmas present textures on normal and trapped chests.
- Halloween, Christmas and New Year main menu splash text.

For all features to work, the mod should be installed on both the server and client.

Client installation is optional for joining a server. Players without the client mod can still join servers running Festive Control.

In singleplayer, one installation controls both gameplay and visual features.
