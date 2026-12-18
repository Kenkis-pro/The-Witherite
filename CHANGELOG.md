# Changelog

## 1.3.0 — souls, reverse commands and the storm star rework

### Highlights

- **Author and credits** — the mod is now credited to **MrKenkis**, with **Kenkis AI** as co-developer and **nonamecrackers2** for Cracker's Wither Storm Mod.
- **New item icons and logo** — a refreshed project logo and four evolving Reverse Storm soul icons.
- **Reverse Command Block** — now looks like an inverted command block and actually reverses commands when powered next to a command block: `summon` ↔ `kill`, `time set day` ↔ `time set night`, `give` ↔ `clear`, `weather clear` ↔ `weather thunder`, and more.
- **Reverse Wither Storm** — a dedicated `witherite:witherite_wither_storm` entity. Within 100 blocks of another storm it writes and runs the `kill @e[type=#witherite:reverse_storm_targets,tag=!witherite_reverse,limit=1,sort=nearest,distance=..100]` command (a type tag covering both storm types), then folds itself into a soul when every storm is dead.
- **Souls tab** — four soul phases with unique icons. A soul is bound to its owner, can be placed to summon a Reverse Storm, evolves as it devours storms, and returns to its owner like a bound weapon.
- **Stormbreaker fix** — no more random self-detonation while standing on the ground; the recoil explosion now only happens when firing point-blank into a wall. Added a cooldown and a more reliable beam.
- **Storm Star Symbiont rework** — invulnerable in phase 2; after 100 hearts of damage it retreats, becomes invisible and spawns Withered Symbionts. Kill them all to finish it. It now drops 9–23 Witherite Ingots, 2 Witherite Apples and a Star of Witherite.
- **Original music** — three new ambient/boss tracks composed for the mod (no copyrighted music is redistributed).

## 1.2.1 — first public release

The first public Modrinth release of **The Witherite, for CWSM**, published with permission from nonamecrackers2.

### Highlights

- **Witherite & Stormite** — new ore, blocks, ingots, Witherite armor (stronger than netherite), tools, the Witherite Apple, and the Stormbreaker launcher.
- **Enhanced Wither Storm** — 3 heads, ×3 health, faster evolution, a Witherite shield requiring 3 Formidi-Bombs, and extra bodies at phase 6 (up to 9 heads).
- **Reverse Command Block & The Reverse Storm** — a storm that hunts other storms and pierces the Witherite shield.
- **Storm Star Symbiont** — a disguised super-boss that drops the Star of Witherite.
- **Witherite Dimension & Portal** — a new dark dimension with tainted wastes, stormite ore, custom mobs and a Witherite portal frame.
- **Worldgen** — Rubble Dungeons, Storm Bunkers, Human Ruins and broken portals.
- **Hard / Impossible difficulties**, the revival ritual, `/witherite` commands, 20 advancements and 5 Command Witherite tools.
- **English and Russian localization**.

### Requirements

- Minecraft 1.20.1, Forge 47.2.0+ (tested on 47.4.28).
- Cracker's Wither Storm Mod 4.2.1+ (CrackersLib is bundled in the CWSM `-all` jar).
- Works in singleplayer and on dedicated servers.

### Credits

Thanks to **nonamecrackers2** for Cracker's Wither Storm Mod and CrackersLib, and for the permission to publish this addon.
