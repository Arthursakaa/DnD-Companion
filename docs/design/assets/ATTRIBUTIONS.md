# Design Asset Inventory & Attributions

This directory holds curated visual assets prepared for the **D&D Campaign Companion** Visual Art Polish & Option A Expansion passes, structured so provenance and open-source licensing remain verifiable across design and Android engineering handoff (`AGENTS.md` §6, §12).

## 1. Open-Source Packs (`open-source/`)

### A. Kenney UI & Tabletop Packs (CC0 1.0 Public Domain)
- **Source:** [kenney.nl](https://kenney.nl/assets/fantasy-ui-borders) via [github.com/shorepine/kenney](https://github.com/shorepine/kenney) (`ui/` and `icons/` subsets)
- **Included Packs:**
  - `Fantasy UI Borders` (`Border/`, `Divider/`, `Divider Fade/`, `Double/`, `Panel/`, `Transparent border/`, `Transparent center/`)
  - `UI Pack` & `UI Pack - Adventure` (brown/grey panel borders and framed progress bar trims)
  - `Board Game Info / Fantasy` (`icons/`)
- **License:** Creative Commons Zero 1.0 Universal (**CC0 1.0** — Public Domain; free for personal and commercial use without mandatory attribution).
- **Derived Tints (`ui-chrome/`):** Burnished Brass (`#D4A853`) and Oxidized Bronze (`#7A5412`) variants generated from Kenney's white CC0 border/divider sprites so borders lock cleanly to Dark & Light design tokens.

### B. Game-Icons.net RPG SVG Library (CC BY 3.0)
- **Source:** [game-icons.net](https://game-icons.net/) / [github.com/game-icons/icons](https://github.com/game-icons/icons)
- **Scope:** **113 curated vector SVGs** (87 baseline + 26 Option A condition/wizard/class/filter icons) extracted from the official repository for tabletop weapons, armor, shields, creatures, all 15 SRD 5.2.1 conditions, spells, DM controls, and privacy indicators.
- **License:** **CC BY 3.0** (unless explicitly marked CC0 by an individual contributor). Requires attribution in the application's About / Attributions section (`SCR-G08` Settings & About alongside SRD 5.2.1 `CC BY 4.0`).
- **Attributed Contributors (for all 113 curated icons):**
  - `Badges` (`anvil`, `cog`, `crown`, `moon`, `shield`, `skull`, `sun`)
  - `DarkZaitzev` (`hooded-figure`)
  - `Delapouite` (`backpack`, `blindfold`, `book-cover`, `bow-arrow`, `dice-twenty-faces-twenty`, `dwarf-face`, `elf-ear`, `eye-target`, `funnel`, `gauntlet`, `goblin-head`, `hand-of-god`, `health-potion`, `heart-beats`, `invisible`, `leather-armor`, `oak-leaf`, `orc-head`, `person`, `perspective-dice-six-faces-five`, `perspective-dice-six-faces-random`, `quiver`, `ring`, `rolling-dices`, `sleeping-bag`, `sound-off`, `sparkles`, `spell-book`, `stone-bust`, `stun-grenade`, `tired-eye`, `torch`, `tower-flag`, `war-axe`)
  - `Faithtoken` (`dragon-head`)
  - `Lorc` (`anvil-impact`, `arrow-cluster`, `arrow-flights`, `bell-shield`, `book-aura`, `boots`, `breastplate`, `broadsword`, `broken-shield`, `campfire`, `candle-flame`, `chained-heart`, `coma`, `compass`, `crossed-axes`, `crossed-sabres`, `crossed-swords`, `crowned-skull`, `crystal-wand`, `dragon-spiral`, `fairy-wand`, `feather`, `fire-ray`, `fist`, `frozen-orb`, `gear-hammer`, `gem-pendant`, `ghost`, `ghost-ally`, `grab`, `hidden`, `horned-skull`, `hourglass`, `imp`, `key`, `knapsack`, `laurel-crown`, `leather-boot`, `lightning-trio`, `magic-shield`, `magic-swirl`, `open-book`, `padlock`, `pentagram-rose`, `plain-dagger`, `poison-bottle`, `poison-gas`, `potion-ball`, `quill-ink`, `robe`, `round-bottom-flask`, `scroll-unfurled`, `sleepy`, `spider-web`, `spiked-armor`, `stoned-skull`, `sword-hilt`, `treasure-map`, `wizard-staff`, `wolf-head`)
  - `Lucasms` (`cloak`)
  - `Sbed` (`death-skull`, `helmet`)
  - `Skoll` (`diamonds`, `hearts`, `knockout`, `skeleton`)
  - `Willdabeast` (`gold-bar`, `round-shield`)

- **Required In-App Attribution Text (`SCR-G08`):**
  > *"RPG UI icons derived from Game-icons.net (Contributors: Lorc, Delapouite, Sbed, Willdabeast, Skoll, Lucasms, Faithtoken, Badges, DarkZaitzev), licensed under CC BY 3.0. Fantasy UI border accents by Kenney (CC0 1.0)."*

## 2. Custom Bespoke RPG Artwork (`generated/` — 44 Assets & `ui-chrome/` — 71 Assets)

Created specifically for the **D&D Campaign Companion** visual direction (**Hand-Painted Semi-Realistic Dark High-Fantasy RPG Sourcebook Illustration + Subtle Ink Linework**, anchored to Warm Obsidian `#12100E` & Burnished Brass `#D4A853` tokens; zero glossy CGI/neon AI slop):

- **SRD 5.2.1 Character Creation Starter Card Family (`generated/` — Complete 21-Card Set, Uniform `896×1200` 3:4 Portraits, QA-verified):**
  - *Consistent 3/4 waist-up camera angle, distinct non-cloned facial structures/ages/complexions, eye-level horizon, generous top headroom, smoky warm-charcoal matte backdrop with upper-left warm key light + burnished-brass rim light, and clean lower shadow vignette for UI title legibility — ready for direct Android starter bundling:*
  - **All 9/9 SRD 5.2.1 Species Cards (`SCR-G06` Step 1):** `species-dragonborn-card.jpg`, `species-dwarf-card.jpg`, `species-elf-card.jpg`, `species-gnome-card.jpg`, `species-goliath-card.jpg`, `species-halfling-card.jpg`, `species-human-card.jpg`, `species-orc-card.jpg`, `species-tiefling-card.jpg`
  - **All 12/12 SRD 5.2.1 Class Cards (`SCR-G06` Step 2, `SCR-G05`, `SCR-C01`):** `class-barbarian-card.jpg`, `class-bard-card.jpg`, `class-cleric-card.jpg`, `class-druid-card.jpg`, `class-fighter-card.jpg`, `class-monk-card.jpg`, `class-paladin-card.jpg`, `class-ranger-card.jpg`, `class-rogue-card.jpg`, `class-sorcerer-card.jpg`, `class-warlock-card.jpg`, `class-wizard-card.jpg`
- **Full-Body & Bust Character Art (`generated/` — 10 Assets):**
  - `hero-lyra-fullbody.jpg`, `hero-bram-fullbody.jpg`, `hero-kaelith-fullbody.jpg` — Full-body showcase art (`SCR-P01`, `SCR-P02`, `SCR-G07`, `SCR-C01`)
  - `avatar-lyra-bust.jpg`, `preset-elf-ranger-auburn.jpg`, `avatar-bram-bust.jpg`, `avatar-seraphina-bust.jpg`, `avatar-kaelen-paladin-bust.jpg`, `avatar-kaelith-tiefling-bust.jpg`, `avatar-elowen-rogue-bust.jpg`
- **Equipment Icons (`generated/` — 8 Assets):**
  - `gear-longbow.jpg`, `gear-leather-armor.jpg`, `gear-dagger.jpg`, `gear-cloak.jpg`, `gear-heater-shield.jpg`, `gear-greatsword.jpg`, `gear-healing-potion.jpg`, `gear-spellbook.jpg` (`SCR-P01`, `SCR-P02`, `SCR-G06`)
- **Monster Tokens (`generated/` — 5 Assets):**
  - `monster-goblin.jpg`, `monster-dire-wolf.jpg`, `monster-vampire-spawn.jpg`, `monster-skeleton-warrior.jpg`, `monster-owlbear.jpg` (`SCR-D03`, `SCR-D02`, `SCR-P03`)
- **UI Chrome, Stage Backdrops, Emblems & Composites (`ui-chrome/` — 71 Assets):**
  - Procedural matte grain tiles (`texture-obsidian-grain.png`, `texture-vellum-grain.png`) and tinted Kenney RPG borders/dividers (`*-brass.png`, `*-bronze.png`).
  - Atmospheric Sanctuary & Campaign Banners (`banner-sanctuary-dark.png`, `banner-sanctuary-vellum.png`, `banner-campaign-strahd.png`, `banner-campaign-vellum.png`, `banner-campaign-stormking-{dark,vellum}.png`, `banner-campaign-icewind-{dark,vellum}.png`, `banner-campaign-phandelver-{dark,vellum}.png`).
  - Hero Stage Backdrops (`stage-backdrop-woodland-{dark,vellum}.png`, `stage-backdrop-arcane-dark.png`, `stage-backdrop-citadel-dark.png`), Tactical & Bestiary Headers (`header-combat-arena-{dark,vellum}.png`, `header-bestiary-{dark,vellum}.png`), and Transparent Heraldic Seals (`seal-d20-{brass,bronze}.png`, `crest-shield-{brass,bronze}.png`, `seal-wax-private-{dark,vellum}.png`).
  - Combined AI + UI Chrome Composites (`banner-combo-strahd-encounter.png`, `banner-combo-goblin-ambush.png`, `banner-combo-bestiary-owlbear.png`, `banner-combo-phandelver-dungeon.png`, `banner-combo-party-sanctuary.png`, `stage-hero-{lyra,bram,kaelith}-{dark,vellum}.png`).

## 3. Rules Dataset Provenance (`docs/data/srd-5.2.1/`)

- **D&D 5e (2024) System Reference Document 5.2.1 (`SRD 5.2.1`)** — 25 structured JSON files sourced from `5e-bits/5e-srd-api` (`packages/5e-database/src/2024/en/`).
- **Content License:** Creative Commons Attribution 4.0 International (`CC BY 4.0`, Wizards of the Coast LLC). Full provenance and record counts live in [`docs/data/srd-5.2.1/README.md`](../../data/srd-5.2.1/README.md).
