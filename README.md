# OrangeMC Ember Lord

Legendary, unbreakable Netherite armor with the Redstone + Spire vanilla trim. Built for Paper 1.21.5+ (Java 21).

## Build

Run `mvn package`. The plugin JAR is created at `target/EmberLord-1.0.0.jar`.

A GitHub Actions workflow is included. Create a GitHub repository, upload this project (including `.github/workflows/build.yml`), then download `EmberLord-1.0.0.jar` from the successful Actions run's artifact.

## Install

1. Put the JAR in the server's `plugins` folder.
2. Restart the Paper server.
3. Give yourself the set: `/emberlord give <your-player-name>`.

Admin permission: `emberlord.admin` (default OP).

## SKCrates integration

This plugin deliberately integrates through a console reward command, so it does not depend on a private SKCrates API or require SKCrates as a compile dependency.

In the top crate's reward/rewards-command section, add this as a **console command** (not a player command):

```text
emberlord give %player% set
```

If your SKCrates version uses a different player placeholder, replace `%player%` with its documented player-name placeholder. Configure the reward chance in SKCrates itself. Test the command from console first with a real online player name:

```text
emberlord give PlayerName set
```

## Abilities

- Helmet: Health Boost II while worn.
- Chestplate: 30% less incoming damage.
- Leggings: Speed II while worn.
- Boots: Jump Boost II and 75% less fall damage.
- Full set: Fire Resistance, Strength I and Resistance I.
- Infernal Protection: 10% chance when damaged to trigger Resistance III for 4 seconds and Absorption II for 5 seconds; 25-second cooldown. Includes flame/lava particles and a totem sound.
- Every piece is unbreakable and marked with a private persistent item tag. Ordinary Netherite armor does not receive these abilities.

## Notes

The trim is the vanilla Redstone material with the Spire pattern; the visual color is determined by Minecraft's trim rendering and may look red/orange depending on lighting. No resource pack is required. This is a crate reward, not a craftable recipe.
