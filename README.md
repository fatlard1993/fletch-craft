# Fletch Craft

<a href="https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/fletch-craft"><img src="https://fatlard1993.github.io/ender-index/badge.svg" alt="Get it on ender index"></a>

The fletching table becomes a bench of its own, for arrows, bows, crossbows, flint and obsidian tools and spears, throwing knives and wood processing.

![The fletching table as a bench: three columns of flint, stick and feather make twenty-four arrows](screenshots/arrow-bench.png)

## The bench

Right-click a fletching table to open a 3x3 grid and a result slot, laid out like a crafting table. Every recipe also works flipped left to right, and a fletching recipe picked in the recipe book is laid out in the grid from your inventory: one set with a click, as many sets as you can afford (up to a full stack in each slot) with a shift-click.

Fletching recipes cannot be made at a crafting table; asking for one there says "That is made at a fletching table."

## Recipes

Layouts are rows from top to bottom, `_` an empty cell. Anything that fits in a smaller box can go anywhere in the grid.

| Makes | Layout |
|---|---|
| 8 Arrows | flint / stick / feather, in one column |
| 24 Arrows | three of that column side by side |
| 3 Spectral Arrows | glowstone dust x3 / arrow x3 |
| Bow | stick string / stick string / stick string |
| Crossbow | stick, iron nugget, stick / string, stick, string |
| Target | redstone / hay bale |
| 3 Flint | 4 gravel in a 2x2 square |
| 9 String | 1 wool, any colour |
| Stripped log | 1 log or stem of any wood, or a bamboo block |
| 16 Sticks | 1 stripped log or stem |
| 3 Sticks | 1 plank, any wood |
| 2 Sticks | 1 bamboo |
| Flint / Obsidian Axe | head head / head stick / _ stick |
| Flint / Obsidian Shovel | head / stick / stick |
| Flint / Obsidian Hoe | head head / _ stick / _ stick |
| Flint / Obsidian Spear | _ _ head / _ stick _ / stick _ _ |
| 2 Flint / Obsidian Throwing Knives | head / stick |

"head" is flint for the flint version and obsidian for the obsidian one.

## Flint and obsidian tools

The tools, spears and knives come only from the fletching table.

| | Mines like | Durability | Speed | Enchantability | Repaired with |
|---|---|---|---|---|---|
| Flint | stone | 96 | 5 | 10 | flint |
| Obsidian | iron | 200 | 7 | 22 (as gold) | obsidian |

For comparison, stone tools have 131 durability and speed 4, iron 250 and 6.

A flint spear charges and stabs like a stone spear, an obsidian one like an iron spear.

Right-click a throwing knife to throw it. A flint knife hits for 4 damage, obsidian for 6. A knife drops where it lands, but one in five that hits a mob shatters.

## Village Quests

With [Village Quests](https://github.com/fatlard1993/village-quests) installed, a fletcher teaches the table in a run of lessons: twelve flint from gravel, a log stripped on the table with no axe, nine string from wool, thirty-two arrows made on the table, and a crossbow made on the table.

## For server owners

### Pandorical

Fletch Craft goes on the server only, with [Fabric API](https://modrinth.com/mod/fabric-api), and **[Pandorical](https://github.com/fatlard1993/pandorical) is required there and on every player's client**: the flint and obsidian tools and knives are new items, and a Java client without Pandorical has no entry for them and is refused at the door. A Bedrock player let in through [Pandorical Geyser](https://github.com/fatlard1993/pandorical-geyser) who right-clicks a fletching table is told "Fletching requires Pandorical." and no bench opens.

### Datapacks

The fletching recipes are datapack recipes under `data/fletch_craft/recipe/`, so a server can add, remove or change them. A fletching recipe is a `width`, a `height` and its `ingredients` read row by row, with `""` for an empty cell.

### Development

Installing is in [DEVELOPMENT.md](DEVELOPMENT.md).

### License

MIT, see [LICENSE](LICENSE).
