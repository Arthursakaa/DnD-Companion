# D&D 5e (2024) — SRD 5.2.1 Structured JSON Dataset

This directory stores the verified **D&D 5th Edition (2024 ruleset) System Reference Document 5.2.1 (`SRD 5.2.1`)** structured JSON reference dataset for **D&D Campaign Companion** (`AGENTS.md` §6).

## Provenance & Verification

- **Ruleset Baseline:** Dungeons & Dragons 5th Edition — **2024 Ruleset (`SRD 5.2.1`)** only. No 2014 (`SRD 5.1`) files or copyrighted non-SRD Player's Handbook / Monster Manual entries are mixed into this directory.
- **Upstream Source:** [`5e-bits/5e-srd-api`](https://github.com/5e-bits/5e-srd-api) (`packages/5e-database/src/2024/en/`), community-structured JSON conversion of the official Wizards of the Coast **SRD 5.2.1**.
- **Official Rules Document:** [Wizards of the Coast — SRD 5.2.1](https://www.dndbeyond.com/srd)

## Licensing & Attribution

1. **Game Rules Content (`SRD 5.2.1`) — Creative Commons Attribution 4.0 International (`CC BY 4.0`)**
   > This work includes material from the System Reference Document 5.2.1 ("SRD 5.2.1") by Wizards of the Coast LLC, available at https://www.dndbeyond.com/srd. The SRD 5.2.1 is licensed under the Creative Commons Attribution 4.0 International License, available at https://creativecommons.org/licenses/by/4.0/legalcode.

2. **Database Schema & JSON Conversion Tooling (`5e-bits`) — MIT License**
   - Source repository: `5e-bits/5e-srd-api` (MIT License for repository code/tooling; underlying game content governed strictly by CC BY 4.0 above).

## Included Files (25 JSON Datasets)

| File | Records | Primary App Modules |
|---|---:|---|
| `5e-SRD-Species.json` & `5e-SRD-Subspecies.json` | 9 / 24 | `SCR-G06` Character Wizard (Species & Lineages) |
| `5e-SRD-Classes.json` & `5e-SRD-Subclasses.json` | 12 / 12 | `SCR-G06` Character Wizard, `SCR-P01`/`P02` |
| `5e-SRD-Backgrounds.json` & `5e-SRD-Feats.json` | 4 / 17 | `SCR-G06` Origin Backgrounds (`Acolyte`, `Criminal`, `Sage`, `Soldier`) & Origin Feats |
| `5e-SRD-Conditions.json` | 15 | `MOD-02` Status Effect Manager, `MOD-03` Detail Modal, `SCR-D02`, `SCR-P01` |
| `5e-SRD-Monsters.json` | 341 | `SCR-D03` Monster Library & Bestiary, `SCR-D02` Encounter Tracker |
| `5e-SRD-Equipment.json` & `5e-SRD-Equipment-Categories.json` | 182 / 30 | `SCR-G06` Starting Gear, `SCR-P01`/`P02` Inventory & Gear Filter |
| `5e-SRD-Weapon-Mastery-Properties.json` & `5e-SRD-Weapon-Properties.json` | 8 / 10 | `SCR-P02` Combat Attacks & 2024 Weapon Mastery |
| `5e-SRD-Spells.json` & `5e-SRD-Magic-Schools.json` | 339 / 8 | `SCR-G06` Spells, `SCR-P02` Spellbook, `MOD-03` Detail Modal |
| `5e-SRD-Features.json`, `5e-SRD-Traits.json`, `5e-SRD-Levels.json` | 232 / 67 / 287 | `SCR-P02` Features/Traits, `MOD-03` Feature Detail Card |
| `5e-SRD-Ability-Scores.json`, `5e-SRD-Skills.json`, `5e-SRD-Proficiencies.json` | 6 / 18 / 74 | `SCR-G06` Ability Stepper, `SCR-P02` 18-Skill Matrix |
| `5e-SRD-Alignments.json`, `5e-SRD-Languages.json`, `5e-SRD-Damage-Types.json`, `5e-SRD-Magic-Items.json`, `5e-SRD-Poisons.json` | 10 / 19 / 13 / 262 / 14 | Reference lookups & future Post-Release Resource Library |

## Separation from Application Logic (`AGENTS.md` §6)

- Keep this dataset decoupled from Android application logic and Supabase schema migrations so SRD data can be seeded, audited, updated, or replaced independently of client code.
- Custom DM monsters (`SCR-D03`) and custom/cosmetic effects (`MOD-02`) must always remain tagged separately from `srd-5.2.1` records.
