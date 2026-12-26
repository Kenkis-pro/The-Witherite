# The Witherite, for CWSM

An unofficial addon for **[Cracker's Wither Storm Mod](https://modrinth.com/mod/crackers-wither-storm-mod)** by **nonamecrackers2**, published with the author's permission.

The Witherite expands the late game of CWSM: new ores and materials, powerful gear, dungeons and ruins, a new dimension, a hidden super-boss, and a much stronger version of the Wither Storm with its own mechanics.

- Modrinth: https://modrinth.com/mod/the-witherite-for-cwsm
- GitHub: https://github.com/Kenkis-pro/The-Witherite
- Issues: https://github.com/Kenkis-pro/The-Witherite/issues

## Features

- **Witherite equipment redesigned (1.3.1)** — all tools (sword, pickaxe, axe, shovel, hoe), armor icons, and armor layer textures now use new purple pixel-art silhouettes matching user-supplied references, with wood/gold handles and deep purple outlines. Command variants get cyan accents.
- **Witherite & Stormite** — new materials, blocks, ore, armor (stronger than netherite), tools and the **Stormbreaker** launcher.
- **Witherite Apple** — permanent buffs and wither immunity that survive death.
- **Enhanced Wither Storm** — summoned by replacing at least one base block with a Witherite Block in the summoning structure: 3 heads, ×3 health, faster evolution, a Witherite shield that needs 3 Formidi-Bombs, and extra bodies at phase 6 (up to 9 heads).
- **Reverse Command Block & The Reverse Storm** — an inverted command block that reverses commands when powered next to a command block, and a hostile storm that hunts other storms, writes the kill command within 100 blocks and pierces the Witherite shield with its beam.
- **Souls** — when the Reverse Storm has devoured every other storm, it folds into a soul. The soul is bound to its owner, has four evolving phases with unique icons, can be placed to summon the storm again, and returns to its owner like a bound weapon.
- **The Storm Star Symbiont** — a disguised super-boss found as a storm debris fragment. It is invulnerable in phase 2; after 100 hearts of damage it retreats, turns invisible and spawns Withered Symbionts. Kill them all to finish it and claim 9–23 Witherite Ingots, 2 Witherite Apples and the Star of Witherite.
- **Witherite Dimension & Portal** — a dark dimension between the storm and the Nether, entered through a portal framed with Witherite/Stormite blocks; tainted wastes, stormite ore and new mobs.
- **Dungeons, ruins and worldgen** — Rubble Dungeons (locked by a Debris Key, with a Storm Forge), Storm Bunkers, Human Ruins and broken portals.
- **Difficulties & commands** — Hard and Impossible modes, the revival ritual, the `/witherite` command, 20 advancements and 5 Command Witherite tools.
- **Story Mode** — a story campaign from a new **Story Mode** button on the title screen. You wake up as **Chell** in a ruined Aperture Science chamber, follow the opening cutscene, then save **GLaDOS** in the ruined Vought laboratory with the four gels, forge the full Witherite arsenal, enter the Witherite Dimension, survive the cascade resonance, defeat the Storm Star Symbiont, craft the Reverse Command Block, release the Reverse Wither Storm, switch GLaDOS on and watch the farewell at the broken wheat field. Progress is stored in the world save; `/witherite story [status|start|advance|restart]` is available to operators. The four selectable Story Mode player skins (**Chell**, **GLaDOS**, **Cave Johnson**, **Caroline**) use the final 64×64 textures. The earlier Handheld Portal Device and its portal-test stage were removed: the opening leads straight to the arsenal stage, and Study Mode's Test Chamber 02 exhibit now gives Witherite and gels instead. **1.3.1 Fix**: the GLaDOS core has two distinct visual states — sleeping (lying on the dais, dark eye) and awake (suspended on cables from the ceiling, yellow eye glowing) — and switches automatically when the Reverse Wither Storm is released.
- **Four gels and the GLaDOS Core** — **Speed Gel** (orange, accelerates without sticking), **Repulsion Gel** (blue, bounces you away), **Witherite Speed Gel** (accelerates and glues you to the pad) and **Witherite Sticky Repulsion Gel** (pushes you away, then pulls you back). They are thin pads crafted from slime, sugar and dye (Witherite versions add Witherite and glowstone dust). Right-click the GLaDOS Core while holding all four gels to stabilize it.
- **Christmas mode** — `/witherite christmas [on|off|auto|status]`. On `auto` it activates from **December 1 to January 6**. While active, Witherite blocks and items use original Christmas textures, gentle snowfall and distant bells play on the client, and hostile monsters can drop **Holiday Gifts** and **Candy Canes**. Holiday Gifts open on right-click into a random festive treat.
- **Original music** — six tracks composed for the mod: the dimension, storm and boss themes, plus `witherite_story` (84 s), `witherite_story_menu` (72 s) and `witherite_you_are_free` (80 s). **1.3.1** updates all three Story Mode tracks to final versions (expanded electronic arrangements; `witherite_you_are_free` is now instrumental). The farewell song has original English lyrics in 1.3.0; 1.3.1 ships the minus. No Portal 2 music or lyrics are copied, remixed or redistributed.
- **Localization** — English and Russian (442 keys in each language, full parity).

## Requirements

- Minecraft **1.20.1**
- **Forge 47.2.0+** (tested on 47.4.28)
- **[Cracker's Wither Storm Mod](https://modrinth.com/mod/crackers-wither-storm-mod) 4.2.1+** (required)
- CrackersLib 1.20.1-0.3.2.1+ — already bundled in the CWSM 4.2.1 `-all` jar, no separate download needed.

Works in singleplayer and on dedicated servers.

## Installation

1. Install Minecraft Forge 47.4.28 (or another 1.20.1 Forge 47.2.0+ build).
2. Install Cracker's Wither Storm Mod 4.2.1.
3. Put `thewitherite-1.3.1.jar` into your `mods/` folder.

## Building from source

1. Install JDK 17 and Cracker's Wither Storm Mod 4.2.1 (plus CrackersLib).
2. Put the CWSM jars into `libs/`:
   - `libs/witherstormmod-1.20.1-4.2.1-all.jar`
   - `libs/crackerslib-forge-1.20.1-0.4.1.jar`
   (the `libs/` folder is git-ignored and the jars are **not** redistributed in this repository)
3. Run `./gradlew build`. The mod jar will appear in `build/libs/thewitherite-1.3.1.jar`.

## Credits & permission

- **nonamecrackers2** — author of [Cracker's Wither Storm Mod](https://modrinth.com/mod/crackers-wither-storm-mod) and CrackersLib. Thank you for creating CWSM and for the permission to publish this addon: *"This is cool and go ahead"* (December 15, 2026).
- This addon includes modified Wither Storm entity textures from CWSM, used with permission from nonamecrackers2.
- **MrKenkis** — creator and author of The Witherite.
- **AI-assisted development** — parts of the code, text/localization, and the deterministic scripts that procedurally generate pixel-art textures and synthesized music were developed with AI assistance; the mod's concept, direction, selection, editing, testing and assembly are by MrKenkis. Textures are produced deterministically by code, not by image-generation models. AI assistance is disclosed on Modrinth (AI content: code, assets, text; AI functionality).
- Minecraft Forge / Mojang.

This is an unofficial addon: it is not affiliated with Mojang or the Minecraft Forge project, and CWSM/CrackersLib remain the property of nonamecrackers2.

## License

All Rights Reserved — see [LICENSE.txt](LICENSE.txt). Third-party components (Minecraft, Forge, Cracker's Wither Storm Mod, CrackersLib) remain under their own licenses.

---

## По-русски

Неофициальный аддон для **[Cracker's Wither Storm Mod](https://modrinth.com/mod/crackers-wither-storm-mod)** от **nonamecrackers2**, публикуется с разрешения автора.

Добавляет визерит и буревит, новые руды, броню и инструменты, данжи и руины, Визеритовое измерение с порталом, скрытого супер-босса «Симбионт Звёздной Бури», усиленную Визер Шторм (3 головы, щит на 3 формиди-бомбы, дополнительные тела), Обратную бурю, режимы сложности Hard/Impossible, ритуал воскрешения, 20 достижений и команду `/witherite`. Есть английская и русская локализации.

**Режим истории (Story Mode)** — новая кнопка на титульном экране. Вы просыпаетесь как **Челл** в разрушенной лаборатории Aperture, смотрите вступительную катсцену, затем спасаете **GLaDOS** в заброшенной лаборатории Vought с помощью четырёх гелей, собираете полный визеритовый арсенал, входите в Визеритовое измерение, переживаете каскадный резонанс, побеждаете Симбионта Звёздной Бури, создаёте Обратный командный блок, выпускаете Обратную Визер Шторм, включаете GLaDOS и смотрите прощание на сломанном пшеничном поле. Прогресс хранится в сохранении мира; операторам доступна `/witherite story [status|start|advance|restart]`. Четыре выбираемых скина героя (**Челл**, **GLaDOS**, **Кейв Джонсон**, **Кэролайн**) используют финальные текстуры 64×64. Прежнее портальное устройство и его этап испытания удалены: после вступления история сразу переходит к сбору арсенала, а экспонат испытательной камеры 02 в Study Mode теперь выдаёт визерит и гели. **1.3.1 Fix**: ядро GLaDOS имеет два визуальных состояния — спит (лежит на постаменте, глаз тёмный) и проснулась (висит на кабелях под потолком, жёлтый глаз светится) — и переключается автоматически при появлении Обратной Визер Шторм.

**Четыре геля и ядро GLaDOS** — оранжевый гель скорости (ускоряет, не прилипает), синий гель отталкивания (отбрасывает), визеритовый гель скорости (ускоряет и удерживает на поверхности) и визеритовый липкий гель отталкивания (отбрасывает, затем притягивает обратно). Гели крафтятся из слизи, сахара и красителя (визеритовые версии — с визеритом и светопылью). ПКМ по ядру GLaDOS с четырьмя гелями стабилизирует его.

**Рождественский режим** — `/witherite christmas [on|off|auto|status]`; в режиме `auto` активен с **1 декабря по 6 января**. Меняет текстуры трёх блоков и 16 предметов на оригинальные рождественские, добавляет снегопад и колокольчики, а враждебные мобы могут ронять **подарки** и **леденцы**. Подарок открывается ПКМ и даёт случайное угощение.

**Музыка** — шесть оригинальных треков: темы измерения, бури и босса, а также темы Story Mode `witherite_story`, `witherite_story_menu` и `witherite_you_are_free` (в 1.3.1 все три заменены финальными аранжировками; `witherite_you_are_free` — инструментальная минусовка без вокала). Музыка Portal 2 не копируется, не ремикшируется и не распространяется.

**Требования:** Minecraft 1.20.1, Forge 47.2.0+ (проверено на 47.4.28), Cracker's Wither Storm Mod 4.2.1+. CrackersLib уже встроен в `-all` jar CWSM, отдельно его ставить не нужно. Файл мода — `thewitherite-1.3.1.jar`.

**Кредиты:** nonamecrackers2 — автор Cracker's Wither Storm Mod и CrackersLib; разрешение на публикацию аддона получено 15.12.2026 («This is cool and go ahead»). Некоторые текстуры сущностей Визер Шторм — изменённые текстуры из CWSM, используются с разрешения автора. Автор аддона — **MrKenkis**. Лицензия аддона — All Rights Reserved. **ИИ-ассистирование:** часть кода, текстов/локализации и детерминированных скриптов, процедурно генерирующих пиксель-арт и синтезированную музыку, разработана с помощью ИИ-ассистента; идея, направление, отбор, правки, тестирование и сборка — MrKenkis. Текстуры отрисовываются детерминированным кодом, а не картинными ИИ-моделями. Раскрытие указано на Modrinth (AI content: code, assets, text; AI functionality).
