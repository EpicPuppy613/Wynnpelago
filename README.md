# Wynnpelago

An [Archipelago](https://archipelago.gg) client for [Wynncraft](https://wynncraft.com), allowing you to play Wynncraft as part of an Archipelago multiworld.

Wynncraft is a MMORPG featuring a completely custom abilities and combat system, and a large world with lots of content for the player to explore.

> Archipelago is a cross-game modification system which randomizes different games, then uses the result to build a single unified multi-player game.
> Items from one game may be present in another, and you will need your fellow players to find items you need in their games to help you complete your own.
>
> \- *The archipelago.gg homepage*

## Setup

A full setup guide can be found on the [GitHub](https://github.com/EpicPuppy613/Wynnpelago/wiki/Setup).

## Feature Highlights

This list uses the following definitions of items and checks:
- A location (or check) is where a single, random item is rewarded.
- An item is a single additional feature or thing that is unlocked in Wynncraft.

**Region Lock**
- The vast majority of the Wynncraft world starts locked
- To enter a region, it must first be unlocked by getting an item
- __Entering a region before it is unlocked may kill the player, depending on the game settings__

**Level Limit**
- Max combat level starts at 1
- The limit increases with items
- Note: This is done using Wynncraft's guild experience feature. You will need to be in a Wynncraft guild for this feature to function properly.

**Gear Lock**
- The types of gear you can use are limited
- This is done though a "gear level cap" that can be increased with items
- There are potentially multiple different caps, each increased independently, depending on your options

**Questsanity**
- Completion of a quest gives a check
- Completion of a mini-quest gives a check

**Cavesanity**
- Completion of a cave for the first time gives a check
- You must meet the minimum level requirement of the cave

**Dungeonsanity**
- Completion of a dungeon for the first time gives a check

A more complete list of features is WIP.

## Commands

Wynnpelago provides the following commands to manage the mod and Archipelago connection:

- `/wynnpelago version`: prints the version of Wynnpelago installed
- `/wynnpelago territory borders`: show/hide in-world locked territory borders
- `/archipelago connect <host> <port> <slot> [password]`: connect to a running Archipelago server
- `/archipelago disconnect`: disconnect from the currently connected Archipelago server
- `/ap <message>`: send a message or command through Archipelago

## Wynntils Integration

Wynnpelago uses Wynntils to provide a few convenience features while playing Archipelago.
- **World Map**: Holding control overlays regions on the map (M).
Regions in red are not accessible to the player.
- **Territory Map**: The guild map (J) will show all regions and what regions they connect to.
  - The randomizer will ensure the entire game is beatable by staying within territories connected to Ragni.
- **Levels Overlay**: An overlay on your screen showing your current max levels with the items you have.
