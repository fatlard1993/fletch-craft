# Fletch Craft

<a href="https://fatlard1993.github.io/ender-index/mod/github/fatlard1993/fletch-craft"><img src="https://fatlard1993.github.io/ender-index/badge.svg" alt="Get it on ender index"></a>

The fletching table becomes a bench of its own, for arrows, bows, crossbows, flint and obsidian tools and spears, throwing knives and wood processing.

![The fletching table as a bench: three rows of flint, stick and feather make twenty-four arrows](screenshots/arrow-bench.png)

## The bench

Right-click a fletching table to open a 3x3 grid and a result slot, laid out like a crafting table. Every recipe also works flipped left to right, and a fletching recipe picked in the recipe book is laid out in the grid from your inventory: one set with a click, as many sets as you can afford (up to a full stack in each slot) with a shift-click.

Fletching recipes cannot be made at a crafting table; asking for one there says "That is made at a fletching table."

## What the bench makes

- **Arrows**, eight from a column of flint, stick and feather, and spectral arrows.
- **Bows and crossbows**, and the target.
- **Wood and string**: flint from gravel, string from wool, stripped logs with no axe, and sticks.
- **Flint and obsidian tools, spears and throwing knives**, which come only from the fletching table.

## Learn more

- [Recipes](docs/recipes.md): every fletching recipe and its layout in the grid.
- [Flint and obsidian tools](docs/tools.md): the tools beside stone and iron, the spears, and the throwing knives.

## Village Quests

With [Village Quests](https://github.com/fatlard1993/village-quests) installed, a fletcher teaches the table in a run of lessons: twelve flint from gravel, a log stripped on the table with no axe, four string from a block of wool, thirty-two arrows made on the table, and a crossbow made on the table.

## For server owners

### Pandorical

Fletch Craft goes on the server only, with [Fabric API](https://modrinth.com/mod/fabric-api), and **[Pandorical](https://github.com/fatlard1993/pandorical) is required there and on every player's client**: the flint and obsidian tools and knives are new items, and a Java client without Pandorical has no entry for them and is refused at the door. A Bedrock player let in through [Pandorical Geyser](https://github.com/fatlard1993/pandorical-geyser) who right-clicks a fletching table is told "Fletching requires Pandorical." and no bench opens.

### Datapacks

The fletching recipes are datapack recipes under `data/fletch_craft/recipe/`, so a server can add, remove or change them. A fletching recipe is a `width`, a `height` and its `ingredients` read row by row, with `""` for an empty cell.

### Development

Installing is in [DEVELOPMENT.md](DEVELOPMENT.md).

### License

MIT, see [LICENSE](LICENSE).
