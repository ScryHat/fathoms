# Fathoms (working name)

A Minecraft mod for **Fabric** and **NeoForge** that adds an ocean dimension. You reach it through broken portals on the sea
floor. The deeper you dive, the more pressure and cold hurt, and diving gear lets you go further. It is built from one codebase
with [Architectury](https://docs.architectury.dev/) (build tooling only: players don't need Architectury API).

Both the server and the players need the mod. On Fabric it needs [Fabric API](https://modrinth.com/mod/fabric-api).

## Getting there
1. Find a broken portal: a ring of prismarine with gaps, on the floor of an Overworld ocean. These are ruins of their own
   among the ocean ruins. `/locate structure #scryhatfathoms:broken_portal` finds one.
2. Fill the gaps with prismarine, prismarine bricks or dark prismarine. The chest beside it has some.
3. Use a Heart of the Sea on the ring. It is used up, and the portal stays open.
4. You arrive in a ruin with air, a campfire and a portal back.

You can also build a ring yourself, in the shape of a Nether portal.

## Diving
- **Pressure** hurts after 5 seconds in water deeper than you can go: 40 blocks, and 20 more for each piece of Kelp gear.
  It stops while your head is in air.
- **Cold** builds in water below 40 blocks, and faster the deeper you are. Air stops it from building. A fire or something
  else hot within 3 blocks takes it away while you are out of the water. In the Shallows it fades slowly.
- **Kelp gear** is crafted from leather armor and dried kelp (and glass for the mask), and is worn instead of armor. Each
  piece slows cold by 20%. Mask: three times the breath and a clearer view. Suit: the most armor. Leggings: faster mining
  underwater. Flippers: faster swimming, slower walking. All but the depth and the warmth also work in the Overworld.
- **Bubble vents** refill your breath.

## Development
Needs JDK 25. `-Pminecraft=<version>` picks the Minecraft version.

- `python3 scripts/generate.py` writes all data files. `python3 scripts/draw.py` draws the textures (needs Pillow).
- `./gradlew build` builds the jars, `:fabric:runGametest` tests terrain and portals, `:fabric:runClientGametest` plays a
  whole dive and takes screenshots.
- The world is 1,152 blocks tall, for about 1,000 blocks of water later. For now the sea floor is at most about 130 deep.
