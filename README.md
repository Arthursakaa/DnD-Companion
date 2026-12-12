<div align="center">
  <img src="docs/assets/branding/logo-crest.png" alt="D&D Campaign Companion Crest" width="136" />

  <h1>D&amp;D CAMPAIGN COMPANION</h1>

  <p>
    <strong>An Android companion for face-to-face Dungeons &amp; Dragons 5e (2024) sessions.</strong><br />
    Built for the real table — keeps books, dice, and storytelling in the room while syncing HP, initiative, coins, and monsters live across phones and tablets.
  </p>

  <p>
    <img src="https://img.shields.io/badge/Platform-Android-12100E?style=flat-square&labelColor=1E2536&color=D4A853" alt="Platform: Android" />
    <img src="https://img.shields.io/badge/Language-Kotlin-12100E?style=flat-square&labelColor=1E2536&color=38C6B4" alt="Language: Kotlin" />
    <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-12100E?style=flat-square&labelColor=1E2536&color=D4A853" alt="UI: Jetpack Compose" />
    <img src="https://img.shields.io/badge/3D%20Engine-Three.js-12100E?style=flat-square&labelColor=1E2536&color=38C6B4" alt="3D Engine: Three.js" />
    <img src="https://img.shields.io/badge/Backend-Supabase%20Realtime-12100E?style=flat-square&labelColor=1E2536&color=D4A853" alt="Backend: Supabase Realtime" />
    <img src="https://img.shields.io/badge/Rules-D%26D%205e%20(2024)-12100E?style=flat-square&labelColor=1E2536&color=8C6D32" alt="Rules: D&D 5e (2024)" />
    <img src="https://img.shields.io/badge/License-Proprietary-12100E?style=flat-square&labelColor=1E2536&color=B8A98A" alt="License: Proprietary" />
  </p>

  <p>
    <a href="#in-action">Screenshots</a> &nbsp;&middot;&nbsp;
    <a href="#table-capabilities">Capabilities</a> &nbsp;&middot;&nbsp;
    <a href="#interactive-architecture">Architecture</a> &nbsp;&middot;&nbsp;
    <a href="#security-boundaries">Security Model</a> &nbsp;&middot;&nbsp;
    <a href="#project-documentation">Documentation</a>
  </p>
</div>

---

Paper character sheets slow down once HP swings, temp HP buffers, status conditions, coin splits, and hidden monster statblocks pile up mid-fight. This app removes the bookkeeping without turning an in-person game into a virtual tabletop. No grid battlemaps, no voice rooms, and no token dragging — just a synchronized table ledger designed around a phone for each Player and a two-pane tablet War Table for the Dungeon Master.

---

<a id="in-action"></a>
## In Action (Obsidian Theme)

### Smartphone &middot; Player &amp; Character Views

<table>
  <tr>
    <td align="center" width="25%">
      <img src="docs/assets/screenshots/mobile-guild-hall.webp" alt="Guild Hall Home Screen" width="205" />
      <br />
      <sub><strong>Guild Hall</strong><br />Unified campaign &amp; hero hub</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/assets/screenshots/mobile-hero-creator.webp" alt="Hero Sanctuary Character Creation" width="205" />
      <br />
      <sub><strong>Hero Sanctuary</strong><br />V4 modular 2D species &amp; gear</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/assets/screenshots/mobile-battle-board.webp" alt="Battle Board Round 2 Combat Tracker" width="205" />
      <br />
      <sub><strong>Battle Board</strong><br />Turn track, HP &amp; hidden enemy info</sub>
    </td>
    <td align="center" width="25%">
      <img src="docs/assets/screenshots/mobile-dice-tray.webp" alt="3D Polyhedral Dice Tray" width="205" />
      <br />
      <sub><strong>3D Dice Tray</strong><br />d4&ndash;d100 with Advantage &amp; modifiers</sub>
    </td>
  </tr>
</table>

### Tablet &middot; Landscape Two-Pane DM Experience

<table>
  <tr>
    <td align="center" width="50%">
      <img src="docs/assets/screenshots/tablet-guild-hall.webp" alt="Tablet Guild Hall" width="460" />
      <br />
      <sub><strong>Tablet Guild Hall</strong><br />Rail navigation, hero switcher &amp; campaign grid</sub>
    </td>
    <td align="center" width="50%">
      <img src="docs/assets/screenshots/tablet-dm-war-table.webp" alt="Tablet DM War Table" width="460" />
      <br />
      <sub><strong>DM War Table</strong><br />Live scene sync, Treasury approvals &amp; 3D Merchant Bazaar</sub>
    </td>
  </tr>
</table>

---

<a id="table-capabilities"></a>
## Table Capabilities

One account holds all of a user's heroes and campaign memberships. Roles are scoped **per campaign room**, so the same user can run a table as DM in one campaign and bring a Level 3 Paladin to another.

| Role | What Happens at the Table | Key Screens |
|---|---|---|
| **Player** | Create reusable characters across **9 species**, **12 classes**, and **D&D 2024 backgrounds**; customize **V4 Hybrid layered sprites** (skin, hair, eye color, cloaks, gear); inspect weapons &amp; spells in **Three.js 3D viewers**; join tables with an invite code (<kbd>DND-XXXXXX</kbd>); roll `d20 + modifier` initiative or enter physical dice results; manage coins, bazaar purchases, and **private notes**. | Guild Hall, Hero Sanctuary, Character Showcase, Player Combat |
| **Dungeon Master** | Host invite-only campaign rooms; switch **live atmospheric scenes** across all connected Player phones; control **Session Start/End**; approve or deny Player **Treasury coin requests**; summon a **3D Merchant Bazaar** popup to Player devices; run **Battle Board** turns, quick HP/Temp HP updates, conditions, custom/cosmetic effects, and per-field **Monster Visibility**. | DM War Table, Battle Board, Monster Catalog, Campaign Ledger |

---

<a id="interactive-architecture"></a>
## Interactive Architecture &amp; Deep Dives

<details open>
<summary><strong>System Architecture &amp; Real-Time Sync Flow</strong> (click to collapse)</summary>
<br />

```mermaid
flowchart LR
    subgraph Client["Android App (Kotlin · Jetpack Compose · Material 3)"]
        UI["Adaptive Screens (Phone & Tablet 2-Pane)"]
        V4["V4 Hybrid Sprite Engine (Layered 2D + Cel Recolor)"]
        GL["Three.js Offline Stage (3D Dice, Spell Orb, Gear, Bazaar)"]
        VM["MVVM ViewModels & StateFlow"]
        REPO["Repositories & SRD 5.2.1 JSON Rules Engine"]
    end

    subgraph Backend["Supabase Cloud"]
        AUTH["Supabase Auth"]
        PG["PostgreSQL + Row Level Security (RLS)"]
        RT["Supabase Realtime Subscriptions"]
        RPC["SECURITY DEFINER RPCs & Projections"]
    end

    UI --> V4
    UI --> GL
    UI <--> VM
    VM <--> REPO
    REPO <--> AUTH
    REPO <--> PG
    REPO <--> RPC
    RT -.->|"Live table updates"| REPO
```

</details>

<details id="security-boundaries">
<summary><strong>Data Separation &amp; Backend Security Boundaries</strong> (click to expand)</summary>
<br />

| Rule | Why It Matters |
|---|---|
| **Character Profile vs. Campaign State** | Base hero identity, level, appearance, and inventory live in global reusable profiles; HP, Temp HP, Death Saves, active conditions, and coin balances are isolated per campaign. Damage in one campaign never leaks into another. |
| **DM-Blocked Private Notes** | Player character notes are protected by `author_user_id = auth.uid()` RLS policies — even the campaign DM cannot query them from the database. |
| **DM-Only Monster Statblocks** | Full monster stats remain restricted to the active DM; Players read from a trigger-maintained projection (`encounter_monster_shared_state`) exposing only the fields the DM marks visible. |
| **Cosmetic vs. Rules Effects** | D&amp;D 2024 conditions, DM custom effects, and visual/cosmetic effects are stored and surfaced separately so cosmetic flair never alters combat math. |

</details>

<details>
<summary><strong>Technology Stack &amp; Internal Build Notice</strong> (click to expand)</summary>
<br />

| Layer | Implementation |
|---|---|
| **Mobile Client** | Android (Kotlin), Jetpack Compose, adaptive Material 3 (`Obsidian` dark &amp; `Vellum` light themes), MVVM + StateFlow |
| **2D / 3D Visuals** | Custom `V4HybridCompositor` &amp; cel-shading colorizer + bundled `Three.js` WebView scenes (`hero_stage`, `d20_roller`, `spell_viewer`, `kit_viewer`, `merchant_shop`, `round_burst`) |
| **Rules Dataset** | Bundled D&amp;D 5e (2024) SRD 5.2.1 JSON catalog separated from UI logic |
| **Backend &amp; Sync** | Supabase Auth, PostgreSQL with `private` RLS helpers, `SECURITY DEFINER` RPCs, and Realtime channels |

> **Internal Repository Notice:** Full environment setup, Supabase project keys, signing keystores, and release credentials are restricted to the internal product team and excluded from version control. Team members should request the internal `.properties` / environment bundle through the private team channel before building via Android Studio / Gradle.

</details>

<details id="project-documentation">
<summary><strong>Internal Product, Design &amp; Architecture Docs</strong> (click to expand)</summary>
<br />

- [`docs/product/approved-decisions.md`](docs/product/approved-decisions.md) &mdash; Authoritative product decision log and MVP vs. Post-Release scope
- [`docs/product/mvp-requirements.md`](docs/product/mvp-requirements.md) &mdash; Core release requirements and acceptance boundaries
- [`docs/design/design.md`](docs/design/design.md) &mdash; Visual foundation (`v0.4`: *Warm Obsidian &amp; Burnished Brass* / *Illuminated Vellum &amp; Bronze*)
- [`docs/architecture/technical-architecture.md`](docs/architecture/technical-architecture.md) &mdash; Android packages, schema, RLS policy matrix, and Realtime design
- [`docs/data/srd-5.2.1/README.md`](docs/data/srd-5.2.1/README.md) &mdash; D&amp;D 5e (2024) SRD 5.2.1 data attribution and catalog structure

</details>

---

## Licensing &amp; Rights

- **Application Source Code &amp; Brand Assets:** **Proprietary &mdash; All Rights Reserved.** This repository is maintained for internal commercial development; unauthorized copying, redistribution, or commercial reuse is prohibited without written permission.
- **Game Rules Reference Data:** D&amp;D 5th Edition (2024) rules baseline uses material from the **System Reference Document 5.2.1 (SRD 5.2.1)** by Wizards of the Coast LLC, licensed under **CC BY 4.0**. Third-party icon and UI chrome attributions are tracked in [`docs/design/assets/ATTRIBUTIONS.md`](docs/design/assets/ATTRIBUTIONS.md).
