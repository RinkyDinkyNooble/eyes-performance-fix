# eYes Performance Fix (Unofficial Patch)

A companion mod for [The eYes Remastered](https://www.curseforge.com/minecraft/mc-mods/the-eyes) (Forge 1.20.1) that makes its mobs and third-stage satellites much cheaper for the server, with the same results. The eYes Remastered itself is still required.

| This patch | For The eYes Remastered file |
|---|---|
| 2.0.0 | The eYes Takeover 1.1.1 (its jar, `the_eyes_are_here-1.1.1`, calls itself version 1.2.0) |
| 1.0.0 | 1.3.0 (`the_eyes_are_back-1.3.0`) |

## Before And After

Measured with 1.0.0 on eYes 1.3.0. A big fight on Cinder, a planet in the ABZA modpack: about 90 eYes before and about 110 after, with a third-stage satellite and tree and one player.

- Without the patch the server ran at **16.4 TPS**, working 51 ms on each tick (the budget is 50).
- With it, a steady **20 TPS**, working 8 ms on each tick. Its slowest ticks (95th percentile) went from 168 ms to 9.5 ms.
- The eYes' own code went from 18.2 s of every 30 s of server time to 2.5 s.

In singleplayer it shows on screen too: **12 FPS** without the patch, about **130 FPS** with it (counter in the top left). The two screenshots aren't from exactly the same spot, since the eYes move around and keep spawning, but they're from the same fight.

Without:

![A big eYes fight without the patch, 12 FPS](https://raw.githubusercontent.com/RinkyDinkyNooble/eyes-performance-fix/main/curseforge/images/Before.png)

With:

![The same fight with the patch, about 130 FPS](https://raw.githubusercontent.com/RinkyDinkyNooble/eyes-performance-fix/main/curseforge/images/After.png)

## Faster

- Every eYe searches for a target on every tick: it checked line of sight (a ray cast) to every entity within 60 blocks, other eYes included. Now it only checks the entities that could change its target, and none when it's already after a player. In the 1.0.0 fight: 8.1 s of every 30 s down to 0.46 s.
- A third-stage satellite gives Speed, Jump Boost and Resistance to every eYe mob within 125 blocks on every tick, and each one went through Forge's effect events and every mod listening to them. Now an effect is only given again when the mob's own copy is close to running out, so it never runs out while the mob is in range, and the mobs aren't sorted by distance first. (A mob that walks out of a satellite's range can lose its boost up to a tenth of a second sooner.)
- The satellite's meteor roll searched every entity within 75 blocks, sorted by distance, to find the players. Now it looks up the players only (same players, same order).
- The satellite and the third-stage tree built their tag keys from strings for every entity they checked. Now once.

What 1.0.0 also did and 2.0.0 no longer needs: Takeover rewrote eYe Soil's spreading (it now looks for nearby trees with cheap class lookups on random ticks), and its third-stage tree no longer gives Eye Sickness.

Mobs target, move and spread exactly as before.

The log has one line for each patched class, saying how many changes applied.

Works on the server, the client or both, and the two don't need to match.

### Credit

This is an unofficial patch, not affiliated with The eYes Remastered. [The eYes Remastered](https://www.curseforge.com/minecraft/mc-mods/the-eyes) is made by Caliy the Calico and FabexSrednica.

## Building

Put `the_eyes_are_here-1.1.1-forge-1.20.1.jar` (The eYes Takeover 1.1.1) in `libs/` (it's gitignored), then run `gradlew build`. `gradlew verifyJar` builds a separate dev-only jar with `/eyesverify` commands that run The eYes' code with the patch off and on, on the same world, and compare the results; it is never shipped.

## License

0BSD, for this mod's own code. The icon is drawn by `curseforge/MakeIcon.java`. The eYes Remastered is not included.
