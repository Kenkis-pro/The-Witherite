# Changelog

## 1.3.1 Fix — new project icon and credits cleanup

- Added a new 256×256 project icon (`src/main/resources/logo.png`, 93,812 bytes): a square crop of the supplied in-game screenshot centered on the Witherite block, and restored `logoFile="logo.png"` in `mods.toml`.
- Removed the old project icon from the current tree and rebuilt jars; the old icon remains only in git history.
- **MrKenkis** is now listed as the sole author/creator across `mods.toml`, `gradle.properties`, `LICENSE.txt`, `CREDITS.txt`, `README.md`, `TESTING.md` and `discord/README.md`.
- `README.md` and `CREDITS.txt` now accurately document AI-assisted development of parts of the code, text/localization and deterministic asset/music generator scripts; textures are procedurally produced by code, not image-generation models. Modrinth disclosures verified: `ai_content` (code, assets, text) and `ai_functionality`.

## 1.3.1 Fix — Command Witherite tools can damage CWSM Command Block

- All 5 command variants (`command_witherite_sword`, `_pickaxe`, `_axe`, `_shovel`, `_hoe`) now implement Forge `canPerformAction` for CWSM's `WitherStormModToolActions.COMMAND_BLOCK_DAMAGE` (`command_block_damage`).
- Registered all 5 tools in CWSM's `witherstormmod:command_block_tools` item tag (`data/witherstormmod/tags/items/command_block_tools.json`), matching CWSM's own command-block tool check.
- Stats, crafting, models, and textures are unchanged.
- Build verified: `gradlew build` successful; new classes and tag confirmed in `thewitherite-1.3.1.jar`.

## 1.3.1 Fix — final Story skins, portal-device removal, GLaDOS visuals and music update, Witherite equipment texture redesign

### Witherite equipment texture redesign
- **All 5 tools** (sword, pickaxe, axe, shovel, hoe) redesigned with new pixel-art silhouettes matching user-supplied references, recolored from cyan/teal to **purple** with wood/gold handles and deep purple outlines.
- **Command variants** (command_witherite_*) receive subtle cyan accent pixels for an "enchanted" appearance.
- **Armor item icons** (helmet, chestplate, leggings, boots) recolored from diamond teal to matching purple ramp.
- **Armor layer textures** (`witherite_layer_1.png`, `witherite_layer_2.png`, 64×32) remapped from vanilla diamond armor palette to custom purple palette.
- Build verified: `gradlew build` successful, jar size 8.19 MB.

## 1.3.1 Fix — final Story skins, portal-device removal, GLaDOS visuals and music update

### Final Story Mode skins (updated)
- All four selectable Story Mode player skins (`chell`, `glados`, `caroline`, `cave_johnson`) now use the final supplied 64×64 RGBA textures, replacing the provisional 64×32/pixel-art placeholders.
- Verified as 64×64 PNGs inside `thewitherite-1.3.1.jar`.

### Handheld Portal Device removed
- Removed the Handheld Portal Device, its portal block, block entity, manager, network channel, chrono/time-slow HUD overlay, creative-tab entry, recipe, models, textures, blockstate, config options, permissions and Story Mode trial stage.
- Story Mode now goes straight from the opening cutscene to the arsenal stage and unlocks **Shower Curtains**; the Study Mode Test Chamber 02 exhibit now gives 8 Witherite, 8 Witherite Speed Gel and 8 Witherite Sticky Repulsion Gel instead.
- Removed the two related archive entries and their subtitles/messages; the network protocol version is now `3`.
- Save data version is now `3`: older saves are migrated from both the original 10-stage story format and the version-2 format, including story stage, radio stage and archive unlock mask. Removed archive bits are dropped.
- The Witherite Dimension portal is unchanged.

### Settings and localization cleanup
- Removed all portal-device, chrono-field and gel-modifier options from the config and config screen.
- Added the 26 missing English/Russian option names and tooltips; both language files now have **442 keys** with full parity.
- Rewrote the opening cutscene's final slide so it no longer refers to a missing weapon, and renamed the Study Mode Test Chamber 02 objective.

### Additional fixes
- Restored the six missing blockstates for the Aperture panels, glass, GLaDOS ring, cable and monitor.
- Archive unlock notifications now go only to the story owner instead of being broadcast to every player, and duplicate subtitles are merged/capped.
- Story HUD box now fits narrower screens and caps visible lines; the Study Mode objective text was updated to match.
- Fixed the duplicate wheat-field placement check in Story Mode.

### GLaDOS Core visual states (new)
- **Sleeping** — the GLaDOS core now lies flat on the dais in the ruined Vought lab: cracked eye, dark lens, cables pooled on the floor, body pressed against the blackstone base.
- **Awake** — once the Reverse Wither Storm has been released (or `anyReverseStorm()` is true), the core lifts and tilts, suspended on chains and thick cables from the broken ceiling, with a glowing yellow eye — matching the Aperture ruin reference art.
- The block uses a new Boolean property `awake`; both states have full facing variants. No resource pack required — all models and textures are in the mod.

### Music (updated)
- All three Story Mode tracks (`witherite_story`, `witherite_story_menu`, `witherite_you_are_free`) replaced with final versions:
  - `witherite_story` (84 s) — expanded electronic arrangement, denser, 120 BPM.
  - `witherite_story_menu` (72 s) — tighter lab-jingle feel, 120 BPM.
  - `witherite_you_are_free` (80 s) — instrumental version (minus), no SAPI vocal, same arrangement.

### Story logic fix
- Fixed the core saying "GLaDOS is still asleep" even after many Reverse Wither Storms were released.
- The trigger `SUMMON_REVERSE → ACTIVATE_GLADOS` now fires **immediately** when any live Reverse Wither Storm exists in any dimension (via `EnhancedStorms.onReverseStormReleased()`), not only on the owner's 10-tick tick.
- The GLaDOS core block's visual state (`awake=true/false`) is now synced to the story stage automatically on join, respawn, dimension change, stage advance, restart and when a Reverse Storm appears.

## 1.3.1 — Story Mode, four gels, Christmas mode and three new original tracks

### Story Mode

- **Playable story campaign** — a new **Story Mode** button on the title screen opens a small hub with *New Story World* (fresh save) and *Load World in Story Mode* (adds the story to an existing save). Backing out returns to the title screen. The story starts when you enter the world.
- **Opening** — you wake up as **Chell** in a ruined Aperture Science chamber: the serum backstory, the survivors' escape through the emergency Witherite gate, the cascade resonance in the Witherite Dimension and the cracked GLaDOS core are told in a 6-slide intro. The opening is non-interactive and advances on its own (5 seconds per slide, or Space / Enter / →); you only regain control when Chell decides to return. Your inventory is cleared and you wake up with full health and food.
- **Setpieces** — the mod builds three places around your starting point the first time the story starts: the Aperture chamber at the origin (supply chest with 8 of each gel, crafting table, furnace, journal with four pages, portal in the west wall), a 23-block test corridor lined with gel runs, the ruined Vought laboratory 38 blocks east (broken ceiling and east breach, gel course, GLaDOS core, signs) and the broken wheat field 36 blocks west with a farmhouse, fences and a dirt path leading back to the chamber's west doorway. Wheat grows on irrigated farmland and survives block updates.
- **Progression** — the server tracks the story in the world save: `CUTSCENE → ARSENAL (save GLaDOS with the four gels + forge the full Witherite arsenal) → ENTER_DIMENSION → DEFEAT_SYMBIONT → CRAFT_REVERSE → SUMMON_REVERSE → ACTIVATE_GLADOS → FAREWELL → COMPLETED`. The HUD shows the current objective in the top-left corner while the story is active.
- **Cascade resonance** — entering the Witherite Dimension on the `ENTER_DIMENSION` stage plays the 5-slide cascade cutscene. When it finishes, 8–10 withered CWSM mobs, 2 Storm Star debris, 1–2 Withered Symbionts and a vanilla Wither spawn around you in the wastes, followed by the story-tagged **Storm Star Symbiont** 11 blocks ahead.
- **Endgame** — killing the story Storm Star Symbiont advances to `CRAFT_REVERSE` (the Star is guaranteed to be available); holding the **Reverse Command Block** advances to `SUMMON_REVERSE`; any released **Reverse Wither Storm** advances to `ACTIVATE_GLADOS`. Using the stabilized GLaDOS core in the Vought lab then switches her on, teleports you to the broken wheat field and plays the 6-slide farewell cutscene; finishing it completes the story with happy-villager particles and a bell toll. Afterwards the core answers with GLaDOS's *"You are free."*
- **Portal in the story chamber** — the Witherite portal built into the chamber's west wall is a one-way emergency gate: entering it from the Overworld lands at `SURFACE_Y + 1` in the Witherite Dimension, and entering any Witherite portal there returns you beside the chamber portal while the story is active (otherwise to the Overworld surface above the same coordinates). Players only (not vehicles or other entities); 100-tick flint-and-steel cooldown.
- **Story commands** — `/witherite story [status]`, `/witherite story start`, `/witherite story advance`, `/witherite story restart` (`start`, `advance`, `restart` need permission level 2). The story owner is protected: other players cannot advance it or use GLaDOS, and the story owner is frozen and invulnerable to non-creative damage while a cutscene is playing.

### Four gels and the GLaDOS core

- **Speed Gel** (orange) — on the pad you get Speed II and slide along your facing direction (speed cap 0.42), with no stickiness.
- **Repulsion Gel** (blue) — a springy launch pad: bounces you up (0.62) and outward (0.26 push).
- **Witherite Speed Gel** — much faster: Speed IV, slide speed cap 0.58, and **adhesion** that keeps you glued to the pad (no launch or knock-up while standing on it).
- **Witherite Sticky Repulsion Gel** — bounces you harder (0.72 up, 0.36 push), then a tether yanks you back to the pad after a 5-tick flight delay (26-tick lifetime; sneak to let go).
- All four are thin 3/16-block pads with slime sounds; they light up (light 3 / 9), cushion falls, drop themselves, and are craftable: `4× gel = slime ball + sugar + dye` (orange / light blue), `4× witherite gel = 2× matching gel + witherite + glowstone dust`. They are also in the main creative tab and in the Aperture supply chest.
- **GLaDOS Core** — new horizontal-facing block (`witherite:glados_core`): obsidian-like hardness 45 / resistance 1200, metal sound, light level 10. Crafted from obsidian, Witherite Ingots, redstone blocks and an Ender Eye (`OWO / RER / OWO`). Right-clicking the core is the story interaction below.
- **Saving GLaDOS** — right-click the cracked core while holding **all four gels** (Speed, Repulsion, Witherite Speed and Witherite Sticky Repulsion). Survival consumes one of each; creative does not. The core plays `BEACON_POWER_SELECT` with END_ROD and ELECTRIC_SPARK particles and is marked stabilized. Missing any gel shows the "needs gels" message and consumes nothing. Using a stabilized core before the Reverse Wither Storm has been released shows that GLaDOS is still asleep; at `ACTIVATE_GLADOS` it triggers the farewell, and once the story is `COMPLETED` it answers with "GLaDOS is awake. 'You are free.'" Using the core outside Story Mode says it is dormant.

### Christmas mode

- **Modes and command** — `/witherite christmas [on|off|auto|status]` persists per world: `auto` is active from **December 1 to January 6** (real-world date), `on` is always active, `off` is never active. Bare `/witherite christmas` toggles (permission level 2); `on`/`off`/`auto` also need permission 2; `status` is available to everyone.
- **Festive texture swap** — while active, 3 blocks and their items (**Witherite Block, Stormite Block, Witherite Ore**) and 16 items (**Witherite, Stormite, Witherite Ingot, Debris Key, Witherite Sword, Pickaxe, Axe, Shovel, Hoe, Helmet, Chestplate, Leggings, Boots, Stormbreaker, Witherite Apple, Star of Witherite**) use original Christmas textures. The swap happens live at render time, so changing the mode does not need a re-log; 22 Christmas textures and 25 models in total.
- **Ambience** — gentle client-side snowfall around the player and occasional distant bell sounds (every 380–800 ticks) while active.
- **Seasonal drops** — while active, hostile monsters have a 12% chance to drop a **Holiday Gift** and a 28% chance to drop 1–2 **Candy Canes** (1.3.1 adds both items).
- **Holiday Gift** — foil item with two tooltips; right-click opens it (consumed in survival, kept in creative) with a chest sound, particles and an action-bar message. Loot: candy cane ×1–4 (26%), cookies ×2–6 (20%), sweet berries ×2–5 (14%), pumpkin pie ×1–2 (8%), gold ingot ×1–2 (8%), iron ingot ×1–3 (8%), emerald (5%), diamond (4%), witherite ×1–2 (3%), stormite (2%), name tag (2%).

### Music

- **Three new original tracks, six in total** — all composed for The Witherite and streamed on the MUSIC channel:
  - **`witherite_story_menu`** (72 s) — the Story Mode hub theme and the cascade cutscene, in the mood of an upbeat "Science is Fun"-style lab jingle;
  - **`witherite_story`** (84 s) — the active Story Mode theme (opening and chapters);
  - **`witherite_you_are_free`** (80 s) — the farewell: blends the farewell moods into an original song with **original English lyrics** and synthesized vocals (Windows SAPI, Microsoft Zira voice). It plays during the farewell cutscene, the `FAREWELL` stage and after `COMPLETED`.
- **Priority** — Story Mode hub (`story_menu`) → active story (cascade = `story_menu`, farewell = `you_are_free`, otherwise `story`) → awakened Storm Star Symbiont → Witherite/Reverse Wither Storm → Witherite Dimension, matching the existing three-action priority. `sounds.json` and subtitles updated for all six tracks.
- **No copyrighted audio** — no Portal 2 / "Science is Fun" / "Want You Gone" audio is copied, remixed or redistributed, and none of the "Want You Gone" lyrics are reproduced. The new tracks and lyrics are original works in a similar emotional register.

### Fixes and technical

- Story state, the `GladosSaved` flag and Christmas mode are persisted in `WitheriteWorldData` and synced to clients on join, respawn, dimension change and every change.
- Network protocol adds story state (id 2), Christmas state (id 3) and story actions (id 4).
- `/witherite christmas` is no longer usable by non-operators to toggle the mode; explicit `status` is public.
- 442 language keys in both `en_us.json` and `ru_ru.json` (full parity).
- Verified on a Forge 47.4.28 dedicated server with a temporary test harness: 75/75 story/GLaDOS/portal checks, block/loot/drop/command smoke tests (0 errors) and moving-mob tests for all four gels including the sticky tether delay. Resource, audio and jar checks pass (0 errors, 0 warnings). Client-only visuals are listed in the manual checklist in `TESTING.md`.
- **Follow-up build (final skins and portal-device removal):** `gradlew build --offline` succeeds and produces `thewitherite-1.3.1.jar`; static jar checks confirm the removed classes/assets/translation keys are absent, the four skins are 64×64 RGBA and all 18 registered blocks have blockstates. In-game runtime verification of this follow-up is still listed in `TESTING.md`.

## 1.3.0 — souls, reverse commands and the storm star rework

### Highlights

- **Author and credits** — the mod is credited to **MrKenkis**, with **nonamecrackers2** for Cracker's Wither Storm Mod.
- **New item icons** — four evolving Reverse Storm soul icons.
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
