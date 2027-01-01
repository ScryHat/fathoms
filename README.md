# Fathoms

A Minecraft mod (26.1 to 26.4, patches included) for **Fabric** and **NeoForge** that adds an ocean dimension. You reach it through broken portals on the sea
floor. The deeper you dive, the more pressure and cold hurt, and diving gear lets you go further. It is built from one codebase
with [Architectury](https://docs.architectury.dev/) (build tooling only: players don't need Architectury API).

Both the server and the players need the mod. On Fabric it needs [Fabric API](https://modrinth.com/mod/fabric-api).

## Getting there
1. Find a broken portal: a ring of prismarine with gaps, on the floor of an Overworld ocean. These are ruins of their own
   among the ocean ruins. `/locate structure #scryhatfathoms:broken_portal` finds one.
2. Fill the gaps with prismarine, prismarine bricks or dark prismarine. The chest beside it has some.
3. Use a Heart of the Sea on the ring. It is used up, and the portal stays open.
4. You arrive in a ruin with air, a campfire and a portal back. It is usually on a mountain, and the first time always. About one
   in five portals leads to a ruin far down, which you can only leave by the portal until you have better gear.

You can also build a ring yourself, in the shape of a Nether portal.

## The ocean
Water fills it up to a ceiling of ice that can't be broken. Mountains reach to 100 blocks below the ice, plains lie 400 to 700
blocks down, and trenches about 1,000. The light runs out on the way down.

| Layer | Blocks below the ice |
|---|---|
| Shallows | 0 to 140 |
| Twilight | 140 to 300 |
| Deep | 300 to 600 |
| Trench | 600 to 1,000 |

Kelp gear reaches the end of the Twilight, and later sets go further. Warm currents are the fast way down and back up.

### Tuning
Operators can change the numbers while playing. `/fathoms diving kelp` and `/fathoms diving water` show them,
`/fathoms diving kelp tank 90` changes one, and `reset` in place of a number or setting brings back what is usual. They are kept in
`config/scryhatfathoms-diving.json`. The text on the items keeps showing the usual numbers.

| Setting | `kelp` | `sharkskin` | `deepglow` | `abyssal` | |
|---|---|---|---|---|---|
| `depth` | 300 | 500 | 800 | 1000 | Blocks down that a full set holds |
| `tank` | 75 | 140 | 185 | 225 | Seconds of air in the suit, besides the 15 that everyone has |
| `air_saved` | 25 | 35 | 45 | 50 | Percent of the air that the mask saves |
| `hunger_saved` | 10 | 20 | 30 | 40 | Percent of the hunger from swimming that the leggings save |
| `swim_speed` | 20 | 30 | 40 | 50 | Percent faster swimming with flippers |
| `warmth` | 5 | 13 | 16 | 19 | Percent of the cold that each piece keeps out |

| Setting | Usual | |
|---|---|---|
| `water blocks_per_hunger` | 50 | Blocks of swimming for half a drumstick |
| `water cold_after` | 120 | Seconds until someone without gear is fully cold, where the cold starts |
| `water current_speed` | 20 | Blocks per second that a warm current carries players |

The metal suits are `copper_suit`, `iron_suit`, `diamond_suit` and `netherite_suit`:

| Setting | Copper | Iron | Diamond | Netherite | |
|---|---|---|---|---|---|
| `lasts` | 5 | 10 | 20 | 40 | Minutes until the suit floods at the bottom, 1,000 down |
| `air` | 10 | 12 | 15 | 20 | Minutes of air |
| `bite` | 10 | 10 | 10 | 10 | Seconds at the bottom that each heart of a bite costs |
| `coal` | 60 | 60 | 60 | 60 | Seconds that a piece of coal burns |
| `sink_speed`, `rise_speed` | 5.5 | 5.5 | 5.5 | 5.5 | Blocks per second |
| `land_speed` | 60 | 60 | 60 | 60 | Percent of the usual walking speed |

On a dedicated server, a changed `swim_speed` or `current_speed` doesn't reach the players, and with a changed `tank` their bubbles are off.

## Creatures
| Creature | Where | |
|---|---|---|
| Reef Shark | Shallows | Small, in groups. Bites only who hurts it. |
| Tiger Shark | Twilight | Circles closer and closer, rushes in for one bite, and comes back. |
| Great White Shark | Deep and Trench, rare | The same, but much bigger and harder to kill. Drops 4 to 6 Shark Skin. |
| Whale Shark | Twilight, rare | Huge, and never attacks. |
| Snatcher | Deep and Trench | A squid that creeps up with its arms trailing, turns around, grabs you, and bites while it drags you down. Hurt it enough and it lets go. |
| Anglerfish | Deep and Trench | Waits behind a light that looks like a far campfire, and snaps at who comes close. It doesn't chase. |
| Giant Eel | Trench | About 10 blocks long. Looks out of a rock wall, darts out to bite, and goes back into the rock. |
| Leviathan | Trench, rare | About 35 blocks long. Cruises without any light. When it notices you, its lights come on from head to tail, and then it charges. Hide where it doesn't fit. A lantern in your hand draws it in. |

Sharks smell wounded players from twice as far, and circle them for half as long.

Operators can change the numbers while playing, for the creatures that are already there too:
- `/fathoms creature tiger_shark` shows the settings of the Tiger Shark.
- `/fathoms creature tiger_shark damage 10` changes one. `reset` in place of the number brings back what is usual.
- `/fathoms creature tiger_shark reset` brings back all of them.

Health and damage are in half hearts, speeds in blocks per second, ranges in blocks, times in seconds, and spawning is from 0
(none) to 100. The Anglerfish has `snap` (how close you get before it bites), the Leviathan has `lantern` (from how far away it
notices a lantern in your hand) and `warning` (how long its lights take before it charges), the Giant Eel has `reach` (how far
it comes out of its wall), and the Snatcher has `grip` (how long it holds on), `release` (how much damage makes it let go) and
`drag` (how fast it pulls you down). They are kept in `config/scryhatfathoms-creatures.json`.

## Diving
- **Pressure** hurts after 5 seconds in water deeper than you can go: 140 blocks, or more in a full set of swimming gear. The
  weakest of the four pieces counts, so with a gap in the set it is 140. It stops while your head is in air.
- **Cold** builds in water below 140 blocks, and faster the deeper you are. Air stops it from building. A fire or something
  else hot within 3 blocks takes it away while you are out of the water. In the Shallows it fades slowly.
- **Warm currents** are bubble columns. They come in pairs below the Shallows, three blocks wide: one over magma carries you
  down, and one over soul sand carries you up, 20 blocks per second each. They let go 4 blocks above the magma. In one, cold
  doesn't build and your breath refills, but pressure still counts. Columns that you build in this ocean do the same.
- **Swimming gear** is worn instead of armor. Everything but the depth and the warmth also works in the Overworld. The table under
  Tuning has the numbers of each set.
  - **Mask**: uses less air.
  - **Suit**: a tank with more air, and the most armor. The bubbles on the screen show tank and lungs together, and both refill in
    air and in bubbles. With the mask of its set that makes 2, 4, 6 or 8 minutes instead of the usual 15 seconds.
  - **Leggings**: swimming costs less hunger.
  - **Flippers**: faster swimming, slower walking.

| Set | Holds to | Made from |
|---|---|---|
| Kelp | 300 | Leather armor and dried kelp, and glass for the mask, at a crafting table |
| Sharkskin | 500 | A Kelp piece and 2 Shark Skin from Tiger or Great White Sharks |
| Deepglow | 800 | A Sharkskin piece, a Snatcher Hide and an Anglerfish Lure |
| Abyssal | 1,000 | A Deepglow piece and 2 Leviathan Scales |

The better three are made at a smithing table, so enchantments stay. Put the piece in the middle and one material on each side of it.
For Deepglow the lure goes first.

- **Metal diving suits** in copper, iron, diamond and netherite go to any depth, and work only as a full set.
  - **The shield**: the four pieces share one durability bar. Below 140 blocks the pressure wears it down, faster the deeper you
    are, and bites hit it instead of you. It creaks at 50%, its window cracks at 25% and it leaks at 10%. An empty one floods:
    it stays on but protects from nothing, so in the deep you die at once. Outside Fathoms' water it is ordinary armor.
  - **Repair**: use its metal (an ingot or a diamond) in your hand while your head is in air. Copper and iron take 16 for a whole suit, diamond 6
    and netherite 3.
  - **Heavy**: you sink, walk along the bottom, and rise while you hold jump. No swimming, no Riptide, and slow on land. Tools work.
  - **Air** for 10 to 20 minutes. It refills in air in 15 seconds.
  - **Cold** builds half as fast. Coal or charcoal in the inventory burns by itself once you are cold, and keeps you from freezing.
  - Crafted like armor from blocks of copper or iron, with Shark Skin in each piece and glass in the helmet. Tiger and Great White Sharks drop
    the skin. A diamond piece is an iron one with 4 diamonds around it. Netherite is upgraded at a smithing table.
- **Hunger**: swimming here costs half a drumstick every 50 blocks. In the Overworld it is 400.
- **Bubble vents** refill your breath.
- **Lights** go in either hand, so also in the offhand in place of a shield (use one to put it there). They never run out, other
  players see their light, and they work in the Overworld too. Below the Shallows the water swallows more and more of it: at the
  bottom a Diving Lantern lights only a few blocks, and a Bullseye Lantern reaches 32.
  - **Diving Lantern**: lights up the area around you. Crafted from prismarine crystals (the chest beside a broken portal has
    some), 2 copper ingots and 2 glass.
  - **Bullseye Lantern**: lights up what you look at, up to 64 blocks away, and lets you see further through the water. Close
    around you it stays dim. Crafted from a Diving Lantern, an amethyst shard and a copper ingot.

## Development
Needs JDK 25. `-Pminecraft=<version>` picks the Minecraft version.

- `python3 scripts/generate.py` writes all data files, in the format of each Minecraft version (`scripts/older.py` converts them).
- Code that differs between versions is in `common/src/mc<version>`.
- `python3 scripts/draw.py` draws the textures (needs Pillow).
- `python3 scripts/creatures.py` writes the shapes and textures of the creatures, and with `preview <folder>` draws them without the
  game. They follow https://blockbench.net/wiki/guides/minecraft-style-guide/.
- `python3 scripts/gear.py` writes the parts of the gear that stand out from the body, and their textures.
- `./gradlew build` builds the jars, `:fabric:runGametest` tests terrain and portals, `:fabric:runClientGametest` plays a
  whole dive and takes screenshots. With the environment variable `FATHOMS_LOOK=suit` it dives in a copper suit, with `current` it checks the swimming sets and rides the currents, with `gear` it takes pictures of the gear. With `1` it only takes pictures of each layer and
  tests the lanterns, and with `FATHOMS_LOOK=lantern` only the lanterns,
  and with `FATHOMS_LOOK=trench` only how bright they are in the Trench. For the creatures, `creatures` takes pictures,
  `creature-hunt-sharks` and `creature-hunt-others` have them hunt a player, and `creature-spawns` counts how many spawn.
- The light of lanterns is only on the clients (`LanternLight.java`): the server and saved worlds never have it, so mobs don't
  notice it and it can't stay behind.
- The depths are in `Depths.java` and `scripts/generate.py`, and have to match. Changing the height of the world harms saved worlds.
- `./gradlew build releaseJars` stages the release jars in `build/release/<MC version>`, and `.github/neoforge_test.sh` checks the mod on a
  NeoForge server.

### Minecraft versions
Each major Minecraft version has a file in `versions/` with the versions of Minecraft, Fabric Loader, Fabric API and
NeoForge to build with. Its jars are built for the first release of that version and also run on its patches.
Add `-Pnewest_patch` to any run command to use the newest patch instead; CI tests both. When a new patch comes out,
update `minecraft_patches` and the `newest_*` versions in the file. Only if a patch breaks the mod does it need jars of its own.

To support another major version, add a file to `versions/`, and the version to the test matrix in
`.github/workflows/release.yml`.

## Releasing
1. Set `mod_version` in `gradle.properties` and add the version to `CHANGELOG.md`.
2. In the same pull request, add or change `release.json`, with a changelog in plain text:

   ```json
   {"version":"1.2.3","channel":"stable","changelog":"Fixes a crash when reopening a world."}
   ```

Once that is on `main` and the tests pass, CI publishes the jars as a release of this repository. The
[download site](https://mcmods.scryhat.com/) picks it up within about six hours. A published version is never replaced: use a new
version for fixes. More about it: [scryhat-mc-mods](https://github.com/ScryHat/scryhat-mc-mods#publishing-a-mod-release).
