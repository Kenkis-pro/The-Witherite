# The Witherite, for CWSM

An unofficial addon for **[Cracker's Wither Storm Mod](https://modrinth.com/mod/crackers-wither-storm-mod)** by **nonamecrackers2**, published with the author's permission.

The Witherite expands the late game of CWSM: new ores and materials, powerful gear, dungeons and ruins, a new dimension, a hidden super-boss, and a much stronger version of the Wither Storm with its own mechanics.

- Modrinth: https://modrinth.com/mod/the-witherite-for-cwsm
- GitHub: https://github.com/Kenkis-pro/The-Witherite
- Issues: https://github.com/Kenkis-pro/The-Witherite/issues

## Features

- **Witherite & Stormite** — new materials, blocks, ore, armor (stronger than netherite), tools and the **Stormbreaker** launcher.
- **Witherite Apple** — permanent buffs and wither immunity that survive death.
- **Enhanced Wither Storm** — summoned by replacing at least one base block with a Witherite Block in the summoning structure: 3 heads, ×3 health, faster evolution, a Witherite shield that needs 3 Formidi-Bombs, and extra bodies at phase 6 (up to 9 heads).
- **Reverse Command Block & The Reverse Storm** — an inverted command block that reverses commands when powered next to a command block, and a hostile storm that hunts other storms, writes the kill command within 100 blocks and pierces the Witherite shield with its beam.
- **Souls** — when the Reverse Storm has devoured every other storm, it folds into a soul. The soul is bound to its owner, has four evolving phases with unique icons, can be placed to summon the storm again, and returns to its owner like a bound weapon.
- **The Storm Star Symbiont** — a disguised super-boss found as a storm debris fragment. It is invulnerable in phase 2; after 100 hearts of damage it retreats, turns invisible and spawns Withered Symbionts. Kill them all to finish it and claim 9–23 Witherite Ingots, 2 Witherite Apples and the Star of Witherite.
- **Witherite Dimension & Portal** — a dark dimension between the storm and the Nether, entered through a portal framed with Witherite/Stormite blocks; tainted wastes, stormite ore and new mobs.
- **Dungeons, ruins and worldgen** — Rubble Dungeons (locked by a Debris Key, with a Storm Forge), Storm Bunkers, Human Ruins and broken portals.
- **Difficulties & commands** — Hard and Impossible modes, the revival ritual, the `/witherite` command, 20 advancements and 5 Command Witherite tools.
- **Original music** — three new ambient and boss tracks composed for the mod.
- **Localization** — English and Russian.

## Requirements

- Minecraft **1.20.1**
- **Forge 47.2.0+** (tested on 47.4.28)
- **[Cracker's Wither Storm Mod](https://modrinth.com/mod/crackers-wither-storm-mod) 4.2.1+** (required)
- CrackersLib 1.20.1-0.3.2.1+ — already bundled in the CWSM 4.2.1 `-all` jar, no separate download needed.

Works in singleplayer and on dedicated servers.

## Installation

1. Install Minecraft Forge 47.4.28 (or another 1.20.1 Forge 47.2.0+ build).
2. Install Cracker's Wither Storm Mod 4.2.1.
3. Put `thewitherite-1.3.0.jar` into your `mods/` folder.

## Building from source

1. Install JDK 17 and Cracker's Wither Storm Mod 4.2.1 (plus CrackersLib).
2. Put the CWSM jars into `libs/`:
   - `libs/witherstormmod-1.20.1-4.2.1-all.jar`
   - `libs/crackerslib-forge-1.20.1-0.4.1.jar`
   (the `libs/` folder is git-ignored and the jars are **not** redistributed in this repository)
3. Run `./gradlew build`. The mod jar will appear in `build/libs/thewitherite-1.3.0.jar`.

## Credits & permission

- **nonamecrackers2** — author of [Cracker's Wither Storm Mod](https://modrinth.com/mod/crackers-wither-storm-mod) and CrackersLib. Thank you for creating CWSM and for the permission to publish this addon: *"This is cool and go ahead"* (December 15, 2026).
- This addon includes modified Wither Storm entity textures from CWSM, used with permission from nonamecrackers2.
- **MrKenkis** — creator and author of The Witherite.
- **Kenkis AI** — co-developer, code and original music.
- Minecraft Forge / Mojang.

This is an unofficial addon: it is not affiliated with Mojang or the Minecraft Forge project, and CWSM/CrackersLib remain the property of nonamecrackers2.

## License

All Rights Reserved — see [LICENSE.txt](LICENSE.txt). Third-party components (Minecraft, Forge, Cracker's Wither Storm Mod, CrackersLib) remain under their own licenses.

---

## По-русски

Неофициальный аддон для **[Cracker's Wither Storm Mod](https://modrinth.com/mod/crackers-wither-storm-mod)** от **nonamecrackers2**, публикуется с разрешения автора.

Добавляет визерит и буревит, новые руды, броню и инструменты, данжи и руины, Визеритовое измерение с порталом, скрытого супер-босса «Симбионт Звёздной Бури», усиленную Визер Шторм (3 головы, щит на 3 формиди-бомбы, дополнительные тела), Обратную бурю, режимы сложности Hard/Impossible, ритуал воскрешения, 20 достижений и команду `/witherite`. Есть английская и русская локализации.

**Требования:** Minecraft 1.20.1, Forge 47.2.0+ (проверено на 47.4.28), Cracker's Wither Storm Mod 4.2.1+. CrackersLib уже встроен в `-all` jar CWSM, отдельно его ставить не нужно.

**Кредиты:** nonamecrackers2 — автор Cracker's Wither Storm Mod и CrackersLib; разрешение на публикацию аддона получено 15.12.2026 («This is cool and go ahead»). Некоторые текстуры сущностей Визер Шторм — изменённые текстуры из CWSM, используются с разрешения автора. Автор аддона — **MrKenkis**, соавтор и композитор — **Kenkis AI**. Лицензия аддона — All Rights Reserved.
