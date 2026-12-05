# Changelog

## 2.0.0 (2026-12-05)

For Minecraft 1.20.1, Forge 47 and The eYes Remastered's current file, The eYes Takeover 1.1.1. For the earlier eYes 1.3.0, keep using 1.0.0.

- Updated for The eYes Takeover 1.1.1. Version 1.0.0 doesn't load with it: Takeover's jar calls itself version 1.2.0.
- Faster: each eYe's target search still only checks line of sight to the entities that could change its target.
- Faster: a third-stage satellite's meteor roll now looks up only the players around it instead of every entity. Its effects still go out again only when a mob's copy is close to running out, without sorting the mobs.
- Faster: the third-stage tree builds its tag keys once.
- Removed: the eYe Soil and Eye Sickness changes. Takeover rewrote both (eYe Soil's spreading only looks for nearby trees now, which is already cheap, and the tree no longer gives Eye Sickness), so there is nothing left to patch there.
- Works on the server, the client or both, and the two don't need to match.

## 1.0.0 (2026-10-16)

First version, for Minecraft 1.20.1, Forge 47 and The eYes Remastered 1.3.0.

- Faster: each eYe's target search only checks line of sight to the entities that could change its target, and skips the search when it's already after a player.
- Faster: third-stage satellites and trees only give their effects again when a mob's copy is close to running out, so Forge's effect events (and every mod listening to them) run about a quarter as often.
- Faster: a satellite searches its surroundings once a tick instead of twice, without sorting.
- Faster: eYe Soil and the other spreading blocks stop at once when no eYe tree is near, and build their block tags once.
- Logs one line per patched class at startup, saying how many changes applied.
- Works on the server, the client or both, and the two don't need to match.
