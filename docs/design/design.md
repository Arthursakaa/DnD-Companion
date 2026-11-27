# D&D Campaign Companion — Design Foundation (`design.md`)

**Version:** 0.4 (Calibrated Canonical Design Tokens for `SCR-P01` & Shared M3 System — Fantasy Craft 9/10)  
**Status:** Canonical Design Token Baseline (`v0.4`) — Updated per Product Owner Aesthetic & Reference Review  
**Primary Product Source:** [`docs/product/approved-decisions.md`](../product/approved-decisions.md)  
**MVP Requirements Source:** [`docs/product/mvp-requirements.md`](../product/mvp-requirements.md)  
**Product Blueprint:** [`docs/product/product-blueprint.md`](../product/product-blueprint.md)  
**Platform & Stack:** Android-first · Kotlin · Jetpack Compose · Material Design 3  

> **Scope & Status Notice:** The Product Owner has approved the **v0.4 Visual Refinement ("Warm Obsidian & Burnished Brass" Dark Mode + "Illuminated Vellum & Bronze" Light Mode)** at **Fantasy Craft 9/10**, pairing **`Cinzel`** (monumental all-caps hero display) with **`Alegreya Sans`** (unified humanist UI, body, and `tnum, lnum` statistics family) and informed by the curated visual benchmarks in [`reference/`](../../reference/). Canonical core M3 & Player/DM tokens are locked here and applied across all Core MVP boards in [`docs/design/dnd-companion.figcraft`](dnd-companion.figcraft) (`00` Foundations, `00A` User Flow, `01` Component Library, and `SCR-G01`–`D05`), alongside the curated asset inventory in [`docs/design/assets/ATTRIBUTIONS.md`](assets/ATTRIBUTIONS.md). This document is the **single source of truth** for visual design tokens and preserves all approved product decisions in `approved-decisions.md` (Decisions 1–94 and 96–104).

---

## 1. Design Overview

### 1.1 Product Identity
**D&D Campaign Companion** is a native Android companion application built to support **face-to-face, in-person Dungeons & Dragons (5e 2024 ruleset)** tabletop sessions. It is **not** a full online Virtual Tabletop (VTT) and **not** an idle RPG game:
- Players and the DM remain around the same physical table, talking face-to-face and using physical dice as their primary rolling medium.
- The app eliminates scattered paper tracking and tool-switching by providing a real-time synchronized digital companion for character management, campaign rooms, monsters, initiative order, HP, Death Saving Throws, and status effects.

### 1.2 Design Goals
1. **Enhance tabletop immersion without replacing the table:** Keep interactions fast and lightweight so devices assist play rather than monopolizing attention.
2. **Deliver a character-first Player experience:** Make the Player's character feel personal, alive, and engaging through an idle-RPG-inspired Character Showcase while preserving instant readability of D&D mechanics.
3. **Deliver an action-efficient DM workspace:** Give the DM high-clarity party oversight, fast combat controls, and unmistakable authority/visibility boundaries.
4. **Unify both roles under one coherent system:** Support per-campaign DM and Player roles seamlessly from a unified post-login Home / Campaign List, sharing one Material Design 3 design system across distinct role-tailored layouts.
5. **Design for phased growth:** Structure navigation, components, and data presentation so Core MVP ships lean while future Post-Release modules slot in cleanly without architectural rework.

### 1.3 Target Users & Context
- **Unified Account Entry:** Every user signs into one account and can act as **DM** in one campaign and **Player** in another (Decision 1).
- **Players at the Table:** Need one-handed, glanceable access to their character's current HP, AC, Death Saving Throws, active conditions, equipment/inventory, private notes, and real-time turn order without feeling like they are filling out a spreadsheet.
- **Dungeon Masters at the Table:** Need high information density, rapid damage/healing/condition adjustments, encounter & monster management, per-field monster visibility toggles, and final authority over initiative and session state—all under live-session time pressure.

### 1.4 Main Design Challenges
1. **Balancing Expressive Presentation with Tabletop Utility:** Adopting the visual appeal of idle RPG character menus without hiding critical D&D combat stats behind decorative clutter or requiring complex 2D art assets unavailable in Core MVP.
2. **Serving Two Divergent Role Ergonomics in One App:** Players need personal, character-centric focus; DMs need dense, multi-entity combat control—yet both must clearly belong to the same product.
3. **Managing Real-Time Authority & Privacy Boundaries Visually:** Making it obvious *who* can edit *what* (e.g., DM controls HP/Status/Level/Monster visibility; Player views real-time updates, submits Initiative, and owns strictly private Character Notes invisible even to the DM).
4. **Supporting Online-First Sync Honestly:** Communicating live sync status, connection loss, and unsaved/failed mutations clearly so no one at the table mistakes a failed network write for a persisted change.
5. **Planning Modular IA for Phased Delivery:** Accommodating Post-Release modules (Dice Roller, Rest, Hybrid Inventory, Reference Maps, Quests, NPCs, Worldbuilding, Chat) in overall navigation principles while keeping Core MVP screens uncluttered.

---

## 2. Design Principles

1. **Information Clarity:** Critical combat values (Current/Max/Temp HP, AC, Initiative turn, active conditions, Death Saving Throws) must be scannable at a glance under varied tabletop lighting.
2. **Character-Focused Player Experience:** The Player's character is the centerpiece of their campaign screen—evoking an RPG hero showcase rather than a static paper form—while keeping mechanical depth one tap away.
3. **Efficient DM Workflows:** Minimize taps during combat. Frequent DM actions (HP delta, condition toggle, next turn, monster field reveal) must be rapid, forgiving, and clearly confirmed when destructive.
4. **Table-Friendly Usability:** Support quick one-handed checks, low cognitive friction, generous `48dp × 48dp` Android touch targets, and non-intrusive feedback so players stay engaged with the people at the table.
5. **Progressive Disclosure:** Surface essential state upfront; reveal secondary mechanics, traditional sheet breakdowns, draft creation steps, and detailed condition definitions progressively.
6. **System Consistency:** Use one unified Material Design 3 token system, typography scale, icon grammar, and interaction model across Global Home, Character Library, Player View, and DM Control Center.
7. **Accessibility as a Baseline:** Accessibility (contrast, text scaling, TalkBack semantics, reduced motion, color-independent status cues) is treated as a Core MVP release requirement, not optional polish.
8. **Future Modularity (Phased / Modular UX):** Keep navigation destinations, character tabs, and component slots extensible for Post-Release modules without exposing placeholder clutter in Core MVP.

---

## 3. Visual Direction

### 3.1 Research Synthesis
- **Idle RPG Character Menus** excel at making a hero feel valuable by placing the character at the visual center of an atmospheric stage, flanked by key equipment/status cues and paired with categorized panels below. However, they often suffer from gacha/monetization noise, tiny stat badges, and excessive visual effects.
- **D&D Companion Apps** (such as D&D Beyond and Game Master 5e) excel at structured D&D data grouping, rapid combat turn streams, and inline attack/stat access, but often feel either spreadsheet-dense or strictly utilitarian for Players.
- **Material Design 3 & M3 Expressive** provide semantic color roles, adaptive multi-pane scaffolds, accessible state layers, and selective expressive emphasis—ensuring modern Android ergonomics while allowing restrained fantasy personality.

### 3.2 Historical Visual Exploration — Three Candidate Directions

> **Historical Exploration Record:** During visual discovery, three distinct directions were evaluated against product and tabletop requirements. Their comparison is preserved below for traceability; **Section 3.4** records the Product Owner's **approved visual direction**. All hex values listed here originated as exploration proposals subject to accessibility validation (see **Section 6.4**).

---

#### Direction A — Classic Fantasy / Adventurer's Journal ("Tome & Brass")

1. **Design Philosophy & Visual Personality:** Inspired by leather-bound adventurer chronicles, illuminated rulebooks, and tactile tabletop journals. Warm, literary, grounded, and recognizably "D&D" without relying on heavy parchment noise or low-contrast textures.
2. **Color Palette (Exploration Proposal):**
   - *Light Theme (Daylight Chronicle):* Background Warm Ivory `#FAF5EB` · Surface `#FFFDF8` / Surface Container `#F2EAD9` · Primary Text `#1F1A14` · Secondary Text `#5C5144` · Primary Wax-Seal Crimson `#8B2626` (`onPrimary #FFFFFF`) · Secondary Antique Brass `#8A6522` (`onSecondary #FFFFFF`) · Accent Sage Emerald `#2E6F40` (`onAccent #FFFFFF`) · Outline `#D6CBB8`.
   - *Dark Theme (Candlelit Study):* Background Deep Umber-Charcoal `#171310` · Surface `#211B16` / Surface Container `#2B231D` · Primary Text `#F3ECE1` · Secondary Text `#C3B6A3` · Primary Muted Crimson `#E07A70` (`onPrimary #3B0907`) · Secondary Burnished Gold `#DFB45F` (`onSecondary #2A1D03`) · Accent Soft Sage `#6BC486` · Outline `#4A3E33`.
   - *Semantic States (paired with icons/labels):* Success `#2E7D32` (Light) / `#66BB6A` (Dark) · Warning `#B45309` / `#FBBF24` · Error `#B91C1C` / `#F87171` · Info `#1D4ED8` / `#60A5FA`.
3. **Light & Dark Theme Approach:** Dual theme with Light as the classic journal default and Candlelit Study Dark Theme carefully calibrated for dimly lit tables.
4. **Typography (Exploration Proposal):**
   - *Display / Character Name:* `Cinzel` or `Cormorant Garamond` SemiBold (engraved book-title character).
   - *Section Headings:* `Cormorant Garamond` Bold / `Source Serif 4` SemiBold.
   - *Body:* `Inter` or `Roboto` Regular (chosen over all-serif body to preserve small-screen legibility).
   - *Labels:* `Inter` Medium.
   - *Numerical / Statistical Data:* `Inter` SemiBold with `tnum` (tabular numerals) or `JetBrains Mono` for aligned stat columns.
5. **Surface & Component Treatment:** Medium-soft corners (`8–12dp`), clean `1dp` warm hairline borders (`outlineVariant`), minimal drop shadows, structured rulebook-style divider rules inside stat cards, `FilledButton` in crimson/brass, M3 `SecondaryTabRow` with warm underline indicator, framed bottom sheets and dialogs.
6. **Iconography & Illustration Direction:** Fine-line ink/engraving-inspired vector icons (`1.5–2dp` stroke); preset character avatars framed inside crest or medallion borders.
7. **Fantasy Decorative Language:** Subtle brass rule dividers, corner accents reserved strictly for the Player Showcase stage, wax-seal/banner treatment for active session badges.
8. **Accessibility & Contrast Considerations:** Warm ivory `#FAF5EB` + `#1F1A14` yields very high contrast (`>12:1`); care is needed so brass `#8A6522` text/icons always exceed `4.5:1` (text) or `3:1` (graphics) and never rely on parchment textures behind text.
9. **Player vs. DM Application:** Player Showcase feels like an illuminated hero folio page; DM Control Center resembles a tidy campaign ledger with bordered combat rows.
10. **Strengths, Weaknesses & Risks:** *Strengths:* Immediate tabletop fantasy authenticity. *Weaknesses:* Serif headings + warm tones can feel heavy or dated on high-density DM combat lists. *Risks:* Temptation to over-decorate with paper textures that degrade small-text readability and dark-mode comfort.

---

#### Direction B — Modern Arcane / Magical Fantasy ("Obsidian & Astral")

1. **Design Philosophy & Visual Personality:** A refined, modern Android Material 3 companion with restrained arcane and astronomical accents. Prioritizes effortless legibility in dimly lit game rooms, crisp tonal surface hierarchy, and calm high-craft polish.
2. **Color Palette (Exploration Proposal):**
   - *Dark Theme (Primary Dim-Room Tabletop Mode):* Background Deep Midnight Slate `#0F131D` · Surface `#171C2A` / Surface Container `#1E2536` / High `#262E42` · Primary Text `#EEF1F7` · Secondary Text `#A3ADC2` · Primary Astral Indigo `#849BFF` (`onPrimary #0B143D`, `primaryContainer #283566`) · Secondary Arcane Gold `#E5B54F` (`onSecondary #1C1504`) · Accent Mystic Teal `#4FD1C5` (ideal for Temp HP / magic cues) · Outline `#36415C`.
   - *Light Theme (Daylight Mode):* Background Cool Alabaster `#F6F7FB` · Surface `#FFFFFF` / Surface Container `#ECEFF7` · Primary Text `#131826` · Secondary Text `#4E5870` · Primary Deep Astral Indigo `#3B4CCA` (`onPrimary #FFFFFF`) · Secondary Burnished Amber-Gold `#9A6B12` (`onSecondary #FFFFFF`) · Accent Deep Teal `#0F766E` · Outline `#CBD3E6`.
   - *Semantic States (paired with icons/labels):* Success `#16A34A` (Light) / `#4ADE80` (Dark) · Warning `#D97706` / `#FBBF24` · Error `#DC2626` / `#F87171` · Info `#0284C7` / `#38BDF8`.
3. **Light & Dark Theme Approach:** First-class Dark and Light themes designed as tonal pairs; Dark Mode is naturally suited to evening tabletop play while Light Mode stays crisp under bright daylight.
4. **Typography (Exploration Proposal):**
   - *Display / Character Name:* `Cinzel` Medium/SemiBold (selective hero showcase & campaign titles) or `Plus Jakarta Sans` Bold.
   - *Section Headings:* `Plus Jakarta Sans` SemiBold / `Space Grotesk` SemiBold.
   - *Body:* `Inter` or `Roboto` Regular (`16sp` base, `1.5` line-height).
   - *Labels:* `Inter` Medium.
   - *Numerical / Statistical Data:* `JetBrains Mono` Medium / `Inter` with `tnum` for razor-sharp alignment on HP, AC, Initiative, and ability modifiers.
5. **Surface & Component Treatment:** Pure Material 3 tonal surface steps (minimal shadow clutter), `12–16dp` rounded showcase/detail panels, tighter `8dp` radius on DM combat rows, subtle `1dp` `outlineVariant` borders in Dark Mode, M3 `FilledButton` / `FilledTonalButton`, `SecondaryTabRow`, clean `ModalBottomSheet` for rapid combat edits.
6. **Iconography & Illustration Direction:** Crisp geometric vector icons (Material Symbols Rounded/Outlined) paired with clean metallic/arcane ring framing around basic preset avatars; soft radial backdrop behind the Player Character Showcase.
7. **Fantasy Decorative Language:** Restrained celestial/arcane geometry—thin hairline rings, subtle stage glow behind the avatar, and refined gold/teal indicators for Active Turn and Session Live states (zero visual clutter).
8. **Accessibility & Contrast Considerations:** Deep slate `#0F131D` + `#EEF1F7` delivers strong contrast without harsh `#000000`/`#FFFFFF` halation; Mystic Teal vs. Arcane Gold vs. Error Coral stay clearly distinguishable, always paired with icons/labels.
9. **Player vs. DM Application:** Player Showcase feels like a sleek modern RPG character dossier with an atmospheric arcane stage; DM Control Center looks like a calm, ultra-scannable tactical console sharing identical tokens.
10. **Strengths, Weaknesses & Risks:** *Strengths:* Best balance of modern Android M3 ergonomics, DM combat density, and dim-room readability. *Weaknesses:* Less overtly "medieval parchment" on first glance. *Risks:* Can lean slightly technical/fintech if selective `Cinzel` display titles and warm arcane gold accents are omitted.

---

#### Direction C — Immersive RPG / Character Showcase ("Heroic Guildhall")

1. **Design Philosophy & Visual Personality:** Strongly inspired by modern mobile RPG hero menus and Material 3 Expressive—bold heroic framing, rich atmospheric character stage, distinct role/status badges, and tactile press feedback, while intentionally removing idle-game monetization/gacha noise.
2. **Color Palette (Exploration Proposal):**
   - *Dark Theme:* Background Deep Charcoal `#121619` · Surface `#1C2228` / Surface Container `#252D35` · Primary Text `#F5F7FA` · Secondary Text `#AEB8C4` · Primary Heroic Amber-Gold `#F2A93B` (`onPrimary #1F1400`) · Secondary Guild Emerald `#48BB78` (`onSecondary #062816`) · Accent Crimson Ruby `#F56565` (combat focus) · Outline `#3B4652`.
   - *Light Theme:* Background Warm Stone `#F5F4F0` · Surface `#FFFFFF` / Surface Container `#EAE8E1` · Primary Text `#181D22` · Secondary Text `#525C66` · Primary Burnished Bronze `#A65E09` (`onPrimary #FFFFFF`) · Secondary Forest Emerald `#1E7A48` (`onSecondary #FFFFFF`) · Accent Deep Ruby `#B91C1C` · Outline `#CFCBC0`.
   - *Semantic States (paired with icons/labels):* Success `#15803D` (Light) / `#4ADE80` (Dark) · Warning `#D97706` / `#FBBF24` · Error `#DC2626` / `#F87171` · Info `#2563EB` / `#60A5FA`.
3. **Light & Dark Theme Approach:** High-impact Dark Theme for RPG immersion paired with a warm stone Light Theme for bright environments.
4. **Typography (Exploration Proposal):**
   - *Display / Character Name:* `Space Grotesk` Bold or `Cinzel` Bold (strong heroic impact).
   - *Section Headings:* `Plus Jakarta Sans` Bold.
   - *Body:* `Inter` or `Roboto` Regular.
   - *Labels:* `Plus Jakarta Sans` SemiBold.
   - *Numerical / Statistical Data:* `Space Grotesk` SemiBold / `JetBrains Mono` (`tnum`) for bold RPG stat tiles.
5. **Surface & Component Treatment:** Selective M3 Expressive shape contrast (`20–24dp` Player hero stage vs. `12dp` stat tiles), tonal pill/shield badges for HP/AC/Level, tactile scale/state-layer press feedback, bold tab indicator, high-contrast DM primary action controls.
6. **Iconography & Illustration Direction:** Bold duotone/filled RPG-flavored vector icons for stats/equipment/combat; rich vignette backdrop behind the Player's basic avatar; strong ally vs. monster row distinction.
7. **Fantasy Decorative Language:** Guild banner headers, shield-shaped AC badge motifs, sword/crest combat markers, atmospheric gradient backdrop behind the hero stage.
8. **Accessibility & Contrast Considerations:** High-chroma amber/gold and emerald accents must be carefully checked on light backgrounds (`#A65E09` used instead of bright yellow for `>=4.5:1` text contrast); expressive shapes must never shrink `48dp` touch targets or crowd dense lists.
9. **Player vs. DM Application:** Player Showcase feels immediately like a mobile RPG character screen; DM screens adopt the same charcoal/amber palette with toned-down shapes for rapid encounter scanning.
10. **Strengths, Weaknesses & Risks:** *Strengths:* Highest immediate visual excitement for the Player Showcase. *Weaknesses:* Expressive RPG framing adds visual weight to dense Traditional Character Sheets, Creation wizards, and DM Monster statblocks. *Risks:* Risk of setting false user expectations for full 2D character rigging/idle animations when Core MVP uses simple preset avatars.

---

### 3.3 Evaluation Against Product & Tabletop Workflow Requirements

| Evaluation Criterion | Direction A: Classic Fantasy | Direction B: Modern Arcane | Direction C: Immersive RPG |
|---|---|---|---|
| **Player Character Showcase** | Strong atmospheric folio feel; works well with static portraits | Sleek hero stage with crisp vital contrast and zero clutter | Strongest immediate "RPG menu" appeal; risks over-promising 2D rigging |
| **Character Stats & Inventory** | Clean when body uses sans-serif; borders can feel busy | Effortless scanning, crisp tabular alignment | Bold tiles look great, slightly heavier on long inventory lists |
| **Traditional D&D Character Sheet** | Natural rulebook aesthetic; easy mental mapping | Ultra-legible multi-section density, low eye strain | Expressive framing must be dialed back to avoid clutter |
| **DM Control Center** | Readable, though warm journal styling feels less "control console" | **Best fit:** high-clarity hierarchy, fast scanning, calm under pressure | Can feel visually loud unless DM screens tone down expressive chrome |
| **Initiative Tracker** | Clear turn rows, slightly softer contrast in daylight | **Best fit:** unmistakable active-turn highlight + clean tabular scores | Strong ally/enemy color cues; risk of competing highlight accents |
| **HP & Status Effect Management** | Clear badges; warm palette needs care so red/amber errors stand out | **Best fit:** distinct semantic colors (HP, Temp HP teal, Conditions) | Good semantic badges; high-chroma primary gold competes with warnings |
| **Monster Management** | Good statblock feel, dense text needs sans-serif body | **Best fit:** crisp per-field Player visibility toggles vs. DM-only cues | Functional, though heavy card styling slows multi-monster scanning |
| **Campaign & Session Management** | Fitting chronicle mood for campaign cards | Clean unified Home / Campaign List + clear Session Live status | Engaging campaign cards; needs restraint on admin dialogs |
| **Android Material Design 3** | Good M3 adaptation with bordered/tonal balance | **Best fit:** native M3 tonal surfaces, sheets, and adaptive panes | Expressive M3 works well for Player, requires restraint for DM/forms |
| **Accessibility & Readability** | Strong in Light mode; must avoid paper textures & low-contrast brass | **Best fit:** top contrast in both Dark (dim room) and Light modes | Requires careful contrast tuning for amber/gold on light surfaces |

---

### 3.4 Officially Approved Visual Direction & Composition (`v0.4`)

> **Approved Status:** **Active Canonical Direction (`v0.4` — Fantasy Craft 9/10).**  
> **Selected Direction:** **Warm Obsidian & Burnished Brass** (Dark Mode) paired with **Illuminated Vellum & Bronze** (Light Mode), synthesizing authentic RPG craft (9/10 on the utilitarian-to-RPG spectrum) from [`reference/`](../../reference/) with Material Design 3 ergonomics and strict Core MVP restraint.

#### Primary Foundation — Warm Obsidian & Burnished Brass (`v0.4`)
- **Zero Generic Dark-SaaS Defaults:** Replaces cold navy-slate surfaces (`#0D0F18`–`#24293E`), electric periwinkle indigo (`#8E9EFF`), and default Tailwind neon greens/ambers/reds with calibrated **Warm Obsidian** surfaces (`#12100E` → `#2F2922` in Dark Mode, paired with `#F2EAE0` warm parchment ink) and clean **Illuminated Vellum** paper-stone surfaces (`#F3ECE0` → `#E0D3BC` in Light Mode).
- **Focused Color Hierarchy:** **Burnished Brass / Bronze** (`primary`: `#D4A853` Dark / `#7A5412` Light) serves as the single unmistakable tabletop brand anchor for active tabs, brass corner bevels, key CTAs, and heraldic focus. **Verdigris Jade** (`secondary`: `#68A88B` / `#1F6347`) carries Temporary HP, live sync, and magical/spell cues, while **Parchment Ochre-Clay** (`tertiary`: `#D9935B` / `#8F4A18`) highlights Private Notes privacy seals and custom DM effects.
- **9/10 RPG Craft Without Clutter:** Draws atmospheric open-stage presence and bevel brass trim from *Crownfall* and *Baldur's Gate 3*, breathable mobile hero composition from *AFK Arena*, and crisp unboxed tabular data clarity from *Character Companion* and *Fantasian*—while **excluding** heavy skeuomorphic noise, gacha currencies, Combat Power counters, red `!` upgrade badges, and desktop hotbar crowding.

#### Selective Accents Adopted vs. Avoided
- **Adopt (`9/10` RPG Immersion):** Open atmospheric full-bleed Character Stage (removing boxed inner stage borders and scanner-like brackets), subtle concentric astral/crest halo, double-hairline brass framing with diamond corner finials, heraldic Shield AC emblem, bevel-trimmed primary action button, and unboxed RPG ledger rows separated by clean hairline rules rather than repetitive rounded bento cards.
- **Avoid (SaaS Slop & Scope Violations):** Card-in-card borders around every stat, button-styled read-only pills (`DM Synced` rendered as subtle metadata instead), mid-word clipped tab labels, idle-game currencies/stars/upgrade dots, and any assumption of animated 2D character rigging or dynamic sprite layering in Core MVP.

#### Why This Direction Fits Best
1. **Authentic Tabletop Atmosphere in Dim & Bright Rooms:** Warm Obsidian eliminates OLED blue-slate glare during evening sessions, while Illuminated Vellum preserves crisp bookplate legibility in daylight.
2. **Breathable Mobile Ergonomics:** Removing repetitive nested cards and spreading vitals/ledger stats cleanly across `16–20dp` gutters solves mobile cramping while elevating RPG character.
3. **Interactive-Ready Architecture:** Built cleanly on M3 semantic roles (`Surface`, `Primary`, `NavigationBar`/`NavigationRail`, `SecondaryTabRow`) so richer RPG micro-interactions can be layered cleanly during Android implementation without redesigning the IA.

### 3.5 Player vs. DM Visual Treatment Guidelines

Both experiences share one design token system and Material Design 3 foundation, but differ deliberately in visual emphasis:

| Dimension | Player Experience | DM Experience |
|---|---|---|
| **Visual Emphasis** | Immersive 9/10 RPG Character Showcase + breathable unboxed dossier ledger | Restrained, tactical warm-obsidian console tuned for rapid combat legibility |
| **Top Priorities** | Open full-body Character Stage, progression (`Level` medallion), HP/Temp HP/AC/conditions, unboxed stats, inventory/equipment, features/spells, and Private Character Notes | Initiative Tracker, HP & Death Saving Throws management, Status Effect management, Monster management (per-field visibility), Session management, and party overview |
| **Decorative Treatment** | Double-hairline Burnished Brass framing, corner diamond finials, astral stage halo, Heraldic Shield AC emblem, and monumental `Cinzel` hero display | Tones down corner filigree and atmospheric gradients in favor of razor-sharp active-turn highlights, clear visibility badges, and effortless `>=48dp` row actions |
| **Density & Surface Tone** | Generous mobile whitespace (`16–20dp` gutters, unboxed ledger metrics) + open stage | Compact, structured combat rows (`>=48dp` hit targets) with unmistakable active-turn and visibility indicators |

### 3.6 Visual Style Direction & Cross-Direction Guardrails
- **Approved Visual Direction (Product Owner Refinement):** **Semi-realistic high-fantasy RPG digital painting with subtle stylized anime facial aesthetics and crisp expressive ink linework** (adult tabletop proportions, warm obsidian & burnished brass rim lighting — never pure chibi, pixel art, or over-saturated cartoon).
- Assuming a modular 2D character creator, animated idle characters, or equipment-driven sprite swaps in Core MVP remains out of scope (simple static preset avatars/portraits only).
- Avoid heavy skeuomorphic textures or low-contrast backgrounds that fail `4.5:1` text readability.
- Avoid idle-game clutter: floating currency counters, red notification dots on tabs, gacha rarity glows, or promotional banners.
- Avoid generic "fake Material" utility templates: wrapping every list row in flat uniform cards, leaking internal spec IDs (`SCR-*`, `Dec *`) into user-facing UI labels, or using arbitrary Material purple (`#6750A4`).

---

## 4. Player Character Showcase Design

> **Mandatory Design Direction (Approved by Product Owner):** The Player's campaign/character experience is inspired by idle RPG character menus, using a **two-area composition: Character Showcase above + Character Information below**, adapted to Core MVP constraints.

### 4.1 Two-Area Architecture

#### Upper Area — Character Showcase
The character is the emotional and visual anchor of the screen:
- **Central Character Stage:** Displays the character's simple preset avatar/portrait on a subtle, atmospheric backdrop stage (must work without 2D rigging, animated characters, or dynamic equipment rendering).
- **Character Identity & Progression:** Character Name, Species, Class, and **Character Level** (stored and displayed; manually updatable by DM per Decision 98).
- **Persistent Combat Vitals:** Immediate visibility of **Current HP / Max HP** (+ **Temporary HP** when > 0), **Armor Class (AC)**, and **Active Status Conditions / Effects** (distinguishing Standard D&D 2024 Conditions, Custom Effects, and Cosmetic Effects). **Death Saving Throws** appear **contextually when relevant** (e.g., when HP reaches 0 or active death saves exist per Decision 100), rather than permanently occupying showcase space.
- **Optional Equipment Slot Cues:** Quick-view equipment slots around the character are **optional** and **not required on narrow screens** (preserving touch target clarity and reflecting Decision 97's basic inventory list in Core MVP).

#### Lower Area — Character Information
A categorized, touch-friendly detail area directly beneath the showcase, switched via an **M3 Secondary Tab Row above the lower content** (never using a second bottom navigation bar):
- **Overview:** Summary of key combat readiness, initiative modifier, speed, proficiency bonus, saving throws, and quick campaign context (including read-only indicator that DM manages HP/Status/Level).
- **Stats:** Ability scores (STR, DEX, CON, INT, WIS, CHA) with modifiers, skills, passive senses, and proficiencies, plus an easy bridge to the **Traditional D&D 2024 Character Sheet** view (Decision 21) accessible directly from the character information experience.
- **Equipment & Inventory:** Basic character equipment and campaign inventory list (Decision 97—viewable by Player, built on an extensible model ready for Post-Release hybrid DM-approval workflows).
- **Features & Spells:** Class features, species traits, feats, and spellcasting/spell slots where applicable.
- **Notes (Private):** Player's **private Character Notes** (Decision 103—strictly private to the authoring Player, clearly badged as hidden from DM and other Players).

*(Note: Per Decision 104, Core MVP uses a **standard RPG-style Character Dashboard layout** with no user-configurable widget rearrangement or layout selection; additional character sections use simple Public/Private visibility while DM retains operational access except for Private Notes.)*

### 4.2 Approved UX Baseline for UX Planning

> **Status: Baseline Approved for UX Planning** (not final pixel-perfect specifications; interaction details will be refined during wireframing and usability review).

| Element | Approved UX Baseline (Updated w/ v0.4 Refinement) | Design Rationale |
|---|---|---|
| **Upper Showcase Proportions** | **Open atmospheric Full Body Character stage (`~170–200dp` adaptive figure) without an enclosing inner border box** | Eliminates mobile cramping and sci-fi/wireframe boxing while making the hero feel like an authentic RPG centerpiece (`AFK Arena` / `Crownfall`). |
| **Scrolling** | **Single coordinated scroll** | Avoids nested vertical scroll gesture conflicts, Compose jank, and TalkBack focus traps. |
| **Collapsed Showcase** | **Sticky Combat Vitals Bar** | Collapsing the stage on upward scroll pins mini-avatar, Name/Level, HP/Temp HP, AC, and active conditions so vital stats stay visible while reading long lists. |
| **Equipment Slots** | **4 compact bevel-framed flanking emblems (`Weapon`/`Armor` upper, `Off-hand`/`Accessory` lower); horizontal strip fallback `< 360dp`** | Keeps loadout cues secondary (`>=48dp` hit height) beside the open figure without compressing narrow viewports; full gear list remains in `Gear`. |
| **Combat Vitals Hierarchy** | **Sleek HP bar · Heraldic Shield `AC` + `Temp HP` · Active Condition chips + contextual `Death Saving Throws` (`0 HP`)** | Separates static `AC` (shield emblem) from transient `Temp HP` and tappable conditions; Death Saves render only when `HP == 0` or saves are active (`Decision 100`). |
| **Category Navigation** | **M3 Secondary Tab Row (`Overview | Stats | Gear | Spells | Notes 🔒`)** | Concise labels eliminate mid-word clipping (`Notes (Pri`) on mobile while preserving clear separation from campaign-level navigation (`UX-01`). |
| **Lower Content & Breathing Room** | **Unboxed RPG Ledger with hairline brass rules (`Initiative · Speed · Prof.` open metrics; BG3-inspired horizontal ability bars)** | Removes repetitive card-in-card clutter on mobile so text and numerals breathe across `16–20dp` gutters. |
| **Expanded Screens (`>= 840dp`)** | **Persistent Left Open Showcase Pane + Right Information Pane + `NavigationRail`** | Preserves the approved two-pane adaptive layout while elevating craft to Warm Obsidian & Burnished Brass (`BG3` left-figure inspiration). |

### 4.3 Core MVP Constraints on the Showcase
- **Basic Avatar & Simple Cosmetics Only (Decision 19):** The showcase must look complete and purposeful with a static preset avatar or simple portrait frame. It must **not** depend on layered 2D body-part rigging, dynamic weapon/armor sprite overlays, or idle-animation loops.
- **No Unapproved Automation/Gamification:** Do not display idle-RPG "Combat Power" scores, gacha rarity stars, upgrade red-dot badges, or auto-equip prompts.
- **Read-Only Sync Clarity:** HP, Level, and Status Effects shown on the Player showcase reflect DM-controlled backend state; interactive taps on them should inspect details (e.g., condition description/duration), not imply Player edit permission.

---

## 5. DM Interface Design Principles

While sharing the same M3 theme and visual language as the Player experience, the DM interface optimizes for **operational speed, party-wide situational awareness, and clear authority**:

### 5.1 Campaign Workspace & DM Control Center
- **Unified Entry, Role-Aware Workspace:** Entering a campaign where the user is DM opens the **DM Control Center** (rather than a Player character sheet), with clear visual indication of the active campaign name, campaign status (`Active` / `Archived`), and active **Session** state (`Session Live` vs. `No Active Session`, Decision 101).
- **Session Controls:** Lightweight controls to **Start Session**, **End Session**, and inspect the campaign's **Session List** without interrupting combat tracking.
- **Invite Code Management:** Prominent, copyable/shareable permanent invite code with protected actions to **Disable** or **Regenerate** (with clear warning that regenerating invalidates the old code, Decision 30).

### 5.2 Member Directory & Party Overview
- Displays campaign members (name, avatar, campaign role — Decision 44) alongside their active characters (Character Name, Avatar, Species, Class, Level, Current/Temp HP, AC, Death Saves, Active Conditions).
- **Operational Access Boundary:** DM sees operational character data needed to run combat and manually update **Character Level** (Decision 98), but **never** sees Player `Private Character Notes` (Decision 103) and cannot edit global `Character Profile` identity fields (Decision 2).
- Member management actions (removing a Player, retaining historical records per Decision 27) live in a dedicated management area, safely separated from live combat controls.

### 5.3 Combat & Initiative Tracker
- **Turn-Centric Vertical Stream:** Sorted list of all active combatants (Party Characters + Monster Instances) with unambiguous highlighting of the **Active Turn**, current **Round** counter, and a single prominent **Next Turn / Advance** action.
- **Mixed Entry Model (Decision 7 & 96):** Supports DM digital `d20 + modifier` roll, DM manual entry, and real-time display of Player-submitted initiative rolls (recorded immediately without an approval queue). DM retains one-tap override to edit any initiative score, reorder, or resolve ties manually.
- **Duration Reminders:** Turn/round-based status effects tick and surface subtle expiration reminders when near end (Decision 8).

### 5.4 Rapid HP & Status Effect Management
- **Low-Friction HP Adjustments:** Fast +/- delta controls or quick numeric adjustment sheets for Current HP and Temporary HP on both Characters and Monster Instances, plus Death Saving Throw counters when a character is at 0 HP.
- **Distinct Effect Taxonomy (Decision 8):** When adding an effect, the DM clearly chooses among **Standard D&D 2024 Condition** (SRD 5.2.1), **DM Custom Effect**, or **Cosmetic Effect**, specifying source and optional duration—never silently altering stats by name alone.

### 5.5 Monster Management & Per-Field Visibility
- **Source vs. Encounter Instance Separation:** Selecting a monster from the source catalog/library creates an isolated encounter instance so combat HP/condition edits never mutate the template.
- **Per-Field Player Visibility (Decision 3):** Each monster instance gives the DM clear visibility toggles/indicators (e.g., Name/Appearance vs. Current Health Tier/HP vs. AC vs. Abilities/Weaknesses) so the DM always knows at a glance what Players can see vs. what remains DM-only.

### 5.6 Confirmation & Safeguard Patterns
- **Immediate vs. Destructive Separation:** Routine combat adjustments (HP delta, advancing turn, toggling condition) apply immediately with crisp feedback and optional undo/correction; destructive or irreversible actions (ending an active combat/session, regenerating an invite code, removing a member, archiving/deleting a campaign) require explicit M3 confirmation dialogs explaining the consequence.

---

## 6. Color Strategy & Canonical Color Tokens (`v0.4`)

> **Status:** **Locked Canonical Color Tokens for `SCR-P01` & Shared M3 System (`v0.4`).**  
> All values below are mathematically verified against WCAG 2.2 AA (`>= 4.5:1` normal text even on `containerHigh`, `>= 3.0:1` interactive UI boundaries/graphics) in both Dark Mode (**Warm Obsidian & Burnished Brass**) and Light Mode (**Illuminated Vellum & Bronze**), with zero default Tailwind slate/neon hues.

### 6.1 Canonical Color Token Table (Dark & Light)

| Semantic Role (CSS / M3 Token) | Dark Mode (`Warm Obsidian & Burnished Brass`) | Light Mode (`Illuminated Vellum & Bronze`) | Usage in `SCR-P01` & Shared Shell |
|---|---|---|---|
| **Background** (`--color-bg`) | `#12100E` | `#F3ECE0` | App scaffold canvas |
| **Surface** (`--color-surface`) | `#1A1714` | `#FAF6EE` | Base screen surface, TopAppBar, Showcase stage base, lower ledger |
| **Surface Container Low** (`--color-surface-container-low`) | `#201C18` | `#F2EBD9` | NavigationBar / NavigationRail, subtle grouped rows |
| **Surface Container** (`--color-surface-container`) | `#25201B` | `#EBE1CE` | Stat bars, equipment slot interiors, vitals strip container |
| **Surface Container High** (`--color-surface-container-high`) | `#2F2922` | `#E0D3BC` | Sticky Combat Vitals Bar, elevated state banners, active panel callouts |
| **On Surface** (`--color-on-surface`) | `#F2EAE0` | `#1E1812` | Primary text, character name, stat numerals |
| **On Surface Variant** (`--color-on-surface-variant`) | `#BDB2A3` | `#5C5245` | Secondary metadata (`Wood Elf · Ranger · Managed by DM`), slot headers, inactive tabs |
| **Primary — Burnished Brass/Bronze** (`--color-primary`) | `#D4A853` | `#7A5412` | Active tab indicator, brass bevel framing, key CTA (`Open Traditional Sheet`), Level emphasis |
| **On Primary** (`--color-on-primary`) | `#1D1405` | `#FFFFFF` | Text/icons on solid `primary` fills |
| **Primary Container** (`--color-primary-container`) | `#3D2E14` | `#F2DFB8` | Active nav pill, Level medallion fill, selected heraldic tag |
| **On Primary Container** (`--color-on-primary-container`) | `#F7DFA8` | `#332205` | Text/icons inside `primaryContainer` |
| **Secondary — Verdigris Jade** (`--color-secondary`) | `#68A88B` | `#1F6347` | Temporary HP barrier cue, spellcasting highlights, live sync status |
| **On Secondary** (`--color-on-secondary`) | `#072116` | `#FFFFFF` | Text/icons on solid `secondary` |
| **Secondary Container** (`--color-secondary-container`) | `#1B3529` | `#D2E8DC` | Live sync pill, Temp HP badge, Spell/Cosmetic chip container |
| **On Secondary Container** (`--color-on-secondary-container`) | `#C3E8D5` | `#0B3624` | Text/icons inside `secondaryContainer` |
| **Tertiary — Parchment Clay** (`--color-tertiary`) | `#D9935B` | `#8F4A18` | Private Notes lock accent, custom DM effect emphasis |
| **On Tertiary** (`--color-on-tertiary`) | `#241103` | `#FFFFFF` | Text/icons on solid `tertiary` |
| **Tertiary Container** (`--color-tertiary-container`) | `#422612` | `#F5DEC9` | Private Notes lock badge fill, Custom effect chip container |
| **On Tertiary Container** (`--color-on-tertiary-container`) | `#FAD8BC` | `#3D1C04` | Text/icons inside `tertiaryContainer` |
| **Outline** (`--color-outline`) | `#877764` | `#7A6D5D` | Interactive control borders, slot hit boundaries, heraldic shield rim (`>= 3.0:1`) |
| **Outline Variant** (`--color-outline-variant`) | `#3D342A` | `#CEC1AA` | Subtle `1dp` ledger hairlines, showcase bevel inner stroke, dividers |
| **Error / Critical** (`--color-error`) | `#E67777` | `#9E2A2B` | Offline/unsaved alerts, `0 HP` / Death Saving Throws emphasis |
| **Error Container** (`--color-error-container`) | `#591D1D` | `#F7D7D7` | Offline banner, Death Saving Throws card tint |
| **On Error Container** (`--color-on-error-container`) | `#FAD6D6` | `#470909` | Text/icons inside `errorContainer` |

### 6.2 Combat Vitality & Condition Semantics (`SCR-P01`)

Because color must never be the sole carrier of meaning, every semantic token pairs with an **icon, label, or numeric count**:
- **HP Bar Thresholds (Calibrated — Zero Neon Tailwind):**
  - `--color-hp-healthy` (`#5FA876` Dark / `#1D613B` Light): `> 50%` Max HP (normal vitality).
  - `--color-hp-bloodied` (`#D6943A` Dark / `#824906` Light): `1%–50%` Max HP (paired with `[Bloodied]` state indicator).
  - `--color-hp-critical` (`#E67777` Dark / `#9E2A2B` Light): `0 HP` or Dying (paired with `0 / Max` + contextual Death Saving Throws).
- **Temporary HP:** Uses `--color-secondary` / `--color-secondary-container` (`Verdigris Jade`) + shield/barrier icon + `+X Temp` label.
- **Condition & Effect Taxonomy:** Visually distinguish **Standard D&D 2024 Condition** (`[Std]` + warning/condition icon on `containerHigh`), **DM Custom Effect** (`[Custom]` + `tertiaryContainer`), and **Cosmetic Effect** (`[Cosmetic]` + `secondaryContainer`).
- **Info Status Token (`--color-info`):** `#73A2C7` (Dark) / `#2B5B84` (Light) — muted celestial ink blue for informational system banners.
- **Privacy & Authority Cues:** Player `Private Character Notes` uses `tertiaryContainer` lock banner; DM-synced read-only HP/Level states use clean non-pill `onSurfaceVariant` metadata labels (`DM Synced`, `Managed by DM`) so they are never mistaken for interactive buttons.

### 6.3 Light & Dark Theme Pairing
- Both **Dark Mode (`Warm Obsidian & Burnished Brass`)** and **Light Mode (`Illuminated Vellum & Bronze`)** are designed as first-class paired systems—never auto-inverted.
- Dark Mode provides warm-stone OLED comfort in dimly lit game rooms; Light Mode uses clean paper-vellum tones inspired by *Fantasian* and *AFK Arena Bag* for effortless daylight readability.

### 6.4 Accessibility Contrast Verification (`v0.4`)

| Theme & Token Pair | Foreground | Background / Container | Measured Ratio | WCAG 2.2 AA Status |
|---|---|---|---|---|
| **Dark:** `onSurface` on `bg` / `surface` / `container` / `containerHigh` | `#F2EAE0` | `#12100E` / `#1A1714` / `#25201B` / `#2F2922` | `15.93:1` / `14.98:1` / `13.54:1` / `12.06:1` | **Pass (AAA)** |
| **Dark:** `onSurfaceVariant` on `surface` / `container` / `containerHigh` | `#BDB2A3` | `#1A1714` / `#25201B` / `#2F2922` | `8.55:1` / `7.73:1` / `6.89:1` | **Pass (AA/AAA)** |
| **Dark:** `primary` on `surface` / `containerHigh` (`onPrimary` on `primary`) | `#D4A853` (`#1D1405`) | `#1A1714` / `#2F2922` (`#D4A853`) | `8.10:1` / `6.52:1` (`8.25:1`) | **Pass (AA/AAA)** |
| **Dark:** `secondary` on `surface` (`onSecondary` on `secondary`) | `#68A88B` (`#072116`) | `#1A1714` (`#68A88B`) | `6.43:1` (`6.11:1`) | **Pass (AA)** |
| **Dark:** `tertiary` on `surface` (`onTertiary` on `tertiary`) | `#D9935B` (`#241103`) | `#1A1714` (`#D9935B`) | `7.03:1` (`7.16:1`) | **Pass (AAA)** |
| **Dark:** `onPrimaryContainer` / `onSecondaryContainer` / `onTertiaryContainer` / `onErrorContainer` | `#F7DFA8` / `#C3E8D5` / `#FAD8BC` / `#FAD6D6` | `#3D2E14` / `#1B3529` / `#422612` / `#591D1D` | `10.05:1` / `9.97:1` / `10.29:1` / `9.67:1` | **Pass (AAA)** |
| **Dark:** Interactive `outline` on `containerHigh` | `#877764` | `#2F2922` | `3.32:1` | **Pass (>= 3.0:1 UI)** |
| **Dark:** `success` / `warning` / `error` / `info` on `containerHigh` (`#2F2922`) | `#5FA876` / `#D6943A` / `#E67777` / `#73A2C7` | `#2F2922` | `5.03:1` / `5.58:1` / `4.98:1` / `5.28:1` | **Pass (AA)** |
| **Light:** `onSurface` on `bg` / `surface` / `container` / `containerHigh` | `#1E1812` | `#F3ECE0` / `#FAF6EE` / `#EBE1CE` / `#E0D3BC` | `14.97:1` / `16.31:1` / `13.56:1` / `11.90:1` | **Pass (AAA)** |
| **Light:** `onSurfaceVariant` on `surface` / `container` / `containerHigh` | `#5C5245` | `#FAF6EE` / `#EBE1CE` / `#E0D3BC` | `7.09:1` / `5.89:1` / `5.17:1` | **Pass (AA/AAA)** |
| **Light:** `primary` on `surface` / `containerHigh` (`onPrimary` on `primary`) | `#7A5412` (`#FFFFFF`) | `#FAF6EE` / `#E0D3BC` (`#7A5412`) | `6.28:1` / `4.58:1` (`6.76:1`) | **Pass (AA)** |
| **Light:** `secondary` on `surface` (`onSecondary` on `secondary`) | `#1F6347` (`#FFFFFF`) | `#FAF6EE` (`#1F6347`) | `6.64:1` (`7.16:1`) | **Pass (AA/AAA)** |
| **Light:** `tertiary` on `surface` (`onTertiary` on `tertiary`) | `#8F4A18` (`#FFFFFF`) | `#FAF6EE` (`#8F4A18`) | `6.16:1` (`6.64:1`) | **Pass (AA)** |
| **Light:** `onPrimaryContainer` / `onSecondaryContainer` / `onTertiaryContainer` / `onErrorContainer` | `#332205` / `#0B3624` / `#3D1C04` / `#470909` | `#F2DFB8` / `#D2E8DC` / `#F5DEC9` / `#F7D7D7` | `11.68:1` / `10.41:1` / `11.84:1` / `11.94:1` | **Pass (AAA)** |
| **Light:** Interactive `outline` on `containerHigh` | `#7A6D5D` | `#E0D3BC` | `3.41:1` | **Pass (>= 3.0:1 UI)** |
| **Light:** `success` / `warning` / `error` / `info` on `containerHigh` (`#E0D3BC`) | `#1D613B` / `#824906` / `#9E2A2B` / `#2B5B84` | `#E0D3BC` | `5.03:1` / `4.89:1` / `5.04:1` / `4.85:1` | **Pass (AA)** |

---

## 7. Typography & Canonical Type Tokens (`v0.4`)

> **Status:** **Locked Canonical Type Tokens for `SCR-P01` (`v0.4`).** Two intentional OFL font families only: **`Cinzel`** (hero fantasy inscription) + **`Alegreya Sans`** (inspired by *Baldur's Gate 3* / D&D *Scala Sans* typography), eliminating redundant geometric SaaS sans-serif duplication.

### 7.1 Canonical Type Scale Used in `SCR-P01`

| Token | Font Family & Weight | Size / Line-Height | Usage in `SCR-P01` |
|---|---|---|---|
| `--type-display-hero` | `Cinzel` (`600` SemiBold) | `22sp / 28sp` (mobile `20–22sp`, expanded `24sp`, `+0.4px` tracking) | Player Character Name (`Lyra Vance` rendered in natural monumental small-caps/uppercase glyphs) |
| `--type-title-bar` | `Alegreya Sans` (`700` Bold) | `17sp / 22sp` | Campaign title in TopAppBar |
| `--type-section-header` | `Alegreya Sans` (`700` Bold) | `12.5sp / 16sp` (uppercase `+0.6px` tracking) | Category & RPG Ledger headers (`Combat Readiness`, `Ability Scores`) |
| `--type-stat-value` | `Alegreya Sans` (`700` Bold · `tnum, lnum`) | `20sp / 24sp` | Ability modifiers (`+3`), Initiative, AC, HP readout |
| `--type-body` | `Alegreya Sans` (`400` Regular) | `15–16sp / 22sp` (`~1.45` line-height) | Private notes, inventory/feature descriptions, empty/banner text |
| `--type-label` | `Alegreya Sans` (`500` Medium / `700` Bold) | `12–13sp / 16sp` | Tabs, condition chips, secondary metadata, equipment slot labels |

### 7.2 Readability & OpenType Guardrails
- **Strict `Cinzel` Role:** Because `Cinzel` uses monumental uppercase/small-caps glyphs without lowercase forms, reserve it strictly for Hero Character Name and major showcase/page titles—never for stats, dense tables, or combat lists.
- **Enforced Tabular Lining Numerals (`tnum, lnum`):** Apply `fontFeatureSettings = "tnum, lnum"` in Jetpack Compose on all HP (`24 / 32`), Temp HP (`+5`), AC (`16`), modifiers, Initiative, and Level numerals so humanist figures align cleanly at uniform lining height without jitter during real-time updates.
- **Single-Family UI Simplicity:** Using `Alegreya Sans` across Title, Section, Stat, Body, and Label eliminates redundant font weights while keeping a warm tabletop personality across mobile and tablet.
- **Dynamic Font Scaling:** Support Android system font scaling (`sp` units, `LocalConfiguration.fontScale`) without clipping or overlapping text; never lock text rows or chips to rigid heights that clip scaled labels.

---

## 8. Layout, Spacing, Shape, Elevation & Component State Tokens (`v0.4`)

### 8.1 Canonical Spatial, Shape, Elevation & State Tokens (`SCR-P01`)

| Category | Token | Canonical Value | Usage in `SCR-P01` |
|---|---|---|---|
| **Spacing** | `--space-1` / `--space-2` / `--space-3` / `--space-4` / `--space-6` | `4dp` / `8dp` / `12dp` / `16dp` / `24dp` | Tight internal gaps (`4dp`), related chip/slot gaps (`8dp`), card padding (`12dp`), screen gutters (`16dp`), major breaks (`24dp`) |
| **Touch Minimum** | `--touch-min` | `48dp` (`>= 8dp` gap) | All tabs, nav items, buttons, equipment slots, and interactive chips |
| **Radius** | `--radius-xs` / `--radius-sm` / `--radius-md` / `--radius-lg` / `--radius-pill` | `4dp` / `8dp` / `12dp` / `16dp` / `999dp` | Progress track (`4dp`), stat tiles/slots/list rows (`8dp`), vitals/banner cards (`12dp`), Character Stage frame (`16dp`), chips & nav indicator pill (`999dp`) |
| **Borders** | `--border-subtle` / `--border-interactive` | `1dp solid outlineVariant` / `1.5dp solid outline` | Subtle section hairlines vs. interactive hit/input/focus boundaries |
| **Elevation** | Tonal first (`surface` → `container` → `containerHigh`) | No multi-layer shadow clutter | Routine hierarchy uses tonal step differences rather than heavy drop shadows or bordered cards on every row |
| **States** | Hover / Focus / Pressed / Disabled / Focus Ring | `8%` / `10%` / `12%` state tint · `0.38` disabled opacity · `2dp` `--color-secondary` focus ring | Applied consistently across buttons, tabs, slots, and chips |

### 8.2 Role-Based Information Density & Card Restraint
- **Player Showcase & Character Views:** Breathable, balanced density—giving visual room to the hero stage while keeping stat grids and inventory rows clean and tappable without wrapping every single row in competing heavy-bordered cards.
- **DM Control Center & Initiative Tracker:** Higher purposeful density so the DM can view 4–6 party members plus active monsters with minimal scrolling, while preserving `--touch-min: 48dp` row/action hit height and `--space-2: 8dp` spacing.

### 8.3 Scrolling & Orientation
- Avoid nested vertical scroll containers on the same axis.
- Ensure sticky headers/bottom bars reserve proper content insets (`WindowInsets`) so the bottom-most item in a character inventory or initiative list is never obscured.
- Support both portrait (primary one-handed table use) and landscape/tablet orientations without cutting off combat controls.

### 8.4 Adaptive Layout (Window Size Classes)
Design for the **available window** (`WindowSizeClass`) rather than guessing device type:
- **Compact (`< 600dp`):** Single-pane layouts with bottom navigation (for top-level destinations), modal bottom sheets for quick DM edits, and the collapsible Upper/Lower Player Showcase.
- **Medium (`600–839dp`) & Expanded (`>= 840dp`):** Transition bottom navigation to a `NavigationRail` / persistent drawer while preserving exact destination identity; apply canonical M3 **List-Detail** (Character Library -> Character Detail; Monster List -> Statblock) and **Supporting Pane** patterns (DM Initiative List + Quick Edit / Monster Detail side-by-side; Player Showcase left + Character Info right).
- Bound long-form text line lengths (e.g., rules descriptions, notes) on wide windows for comfortable reading.

### 8.5 Safe Areas & Touch Ergonomics
- Full **edge-to-edge** compliance respecting Android status bars, camera cutouts, gesture navigation bars, and IME (on-screen keyboard) insets during note-taking, character creation, or manual HP/initiative entry.
- Place high-frequency actions (e.g., DM "Next Turn", Player category tabs) within natural thumb reach without colliding with Android system back-swipe edges.

---

## 9. Navigation Principles

> **Status:** Aligned with **Phased / Modular UX** and reconciled with [`docs/ux/information-architecture.md`](../ux/information-architecture.md) (`UX-01`–`UX-03`), [`docs/ux/screen-inventory.md`](../ux/screen-inventory.md), and the `00A — User Flow & Navigation` board in [`dnd-companion.figcraft`](dnd-companion.figcraft).

1. **Unified Post-Login Entry (Home / Campaign List):**
   - Upon login, all users land on a unified account-level **Home / Campaign List** showing campaigns they belong to (badged clearly with their role in each: **DM** or **Player**), alongside primary access to **Create Room**, **Join Room**, and their global **Character Library**.
2. **Clear Boundary Between Global & Campaign Contexts:**
   - **Global Context:** Account settings, Campaign List, and **Character Library** (creating/editing reusable `Character Profile` records).
   - **Campaign Context:** Entering a campaign switches into that campaign's role-scoped workspace—either **Player Campaign Experience** or **DM Control Center**. Switching campaigns or exiting back to Home is always unambiguous.
3. **Modular Top-Level Campaign Shell (Phased / Modular UX):**
   - Campaign navigation must be structured around clean top-level hubs (e.g., **Overview / Character / Party**, **Combat & Initiative**, **Campaign Info / Session**, and an extensible **Modules / Tools** entry point) so Post-Release modules (Maps, Quests, NPCs, Chat, Worldbuilding, Dice Roller) can be added cleanly later without redesigning Core MVP navigation.
   - Core MVP screens must **not** display empty "Coming Soon" tabs or dead buttons for Post-Release features; extensibility lives in the IA architecture, not unfinished UI clutter.
4. **Distinguish Navigation from Actions:**
   - Navigation bars/rails/tabs move between destinations; buttons, FABs, and bottom sheets perform actions (e.g., Roll Initiative, Apply HP Change, Add Monster).
5. **Character Dashboard vs. Traditional Sheet Bridge:**
   - Within the Player's campaign/character experience, the **Standard RPG Character Dashboard (Showcase)** is the primary entry, with a clear, one-tap transition to the **Traditional D&D 2024 Character Sheet** view (and back) using the exact same live data source (Decision 21).
6. **Guided Multi-Step Flows & Predictable Back Stack:**
   - Guided **Create Character** supports step navigation, skipping optional steps, saving drafts, and resuming later (Decision 24) with predictable Android system back / predictive back handling and unsaved-change protection.

---

## 10. Component Design Principles

Reusable component categories to be specified with full M3 states (`default`, `pressed`, `focused`, `selected`, `disabled`, `loading`, `error`):

1. **Campaign Cards:** Display campaign title, active/archived status badge, user's role in that campaign (`DM` vs. `Player`), active session indicator, and member count—avoiding multi-button clutter.
2. **Character Showcase Stage:** Container for basic avatar/portrait, stage backdrop, identity/level header, and pinned vital pills (HP, AC, Conditions, Death Saves) with collapsible behavior.
3. **Character Stat Panels:** Structured ability score tiles (score + prominent modifier), skill/saving-throw rows with proficiency indicators, and tabular numeric alignment.
4. **HP Indicators & Quick-Adjust Controls:** Progress bar + exact `Current / Max (+Temp)` numeric readout + Death Saving Throw success/failure pips; DM variant supports quick +/- delta and direct edit.
5. **Condition & Effect Badges:** Distinct visual grammar for **Standard D&D 2024 Conditions**, **DM Custom Effects**, and **Cosmetic Effects**, showing source and remaining turns/duration when tapped.
6. **Equipment Slots & Inventory Item Rows:** Compact, scannable rows (item name, equipped state, category/quantity, basic stats) designed on an extensible schema for future hybrid approval/copy status badges; optional lightweight equipment slot tiles when layout permits.
7. **Initiative Rows:** Combatant row displaying turn order, active-turn highlight, avatar/icon, name, ally/enemy/NPC grouping, initiative score (tabular), HP summary (respecting Player visibility rules), and compact condition badges.
8. **Monster Cards / Instance Rows:** Show monster template vs. encounter instance identifier (e.g., *Goblin 1*), DM quick HP/status controls, and clear **per-field visibility** indicators showing what Players can see.
9. **Dialogs & Confirmation Modals:** Reserved for critical, destructive, or blocking decisions (e.g., regenerate invite code, delete/archive campaign, remove character, confirm death permanence).
10. **Bottom Sheets:** Primary lightweight container on mobile for DM quick-actions (apply damage/heal, add condition + duration, edit initiative, toggle monster field visibility) and Player inspections (condition rules text, item details, digital `d20 + modifier` Initiative Roll prompt).
11. **Empty, Loading, Error, and Offline States:** Purposeful empty states with clear next actions (e.g., no characters yet -> Create Character), skeleton/shimmer placeholders for initial loads, actionable error banners with Retry, and persistent non-blocking **Offline / Sync Failed** indicators.

---

## 11. Interaction and Feedback

### 11.1 Role-Based Interaction Boundaries
- **DM-Controlled Actions:** Direct mutation of HP, Temp HP, Character Level, Status Effects, Monster Instances, Monster per-field visibility, Session Start/End, and Initiative corrections. Only shown/enabled for the campaign's DM and always enforced via Supabase RLS on the backend.
- **Player Interactions:** Manage personal `Character Profile` in global library; select/remove character in campaign; view real-time campaign state; submit `d20 + modifier` digital or physical Initiative result (locked from Player re-editing once recorded, Decision 7); edit personal `Private Character Notes` (visible only to author); toggle simple Public/Private visibility on allowed optional fields.

### 11.2 Confirmation & Undo Ergonomics
- Fast, frequent combat updates (HP change, turn advance) should execute smoothly with immediate visual feedback rather than interrupting combat with confirmation dialogs.
- Destructive or irreversible actions require explicit confirmation dialogs.

### 11.3 Real-Time Synchronization, Failure, and Privacy Feedback
- **Backend as Source of Truth:** Optimistic UI updates must never permanently mask a failed backend write. Distinguish clearly between *pending/saving*, *synced*, and *failed to save* states.
- **Connection Loss & Recovery (`FR-11`):** Display a clear, non-intrusive connectivity banner when Supabase Realtime disconnects, disable or warn on mutations that cannot persist offline, and automatically re-fetch authoritative state upon reconnection.
- **Privacy & Authority Cues:**
  - Player `Private Character Notes` must display a clear lock/visibility notice (*"Private — only visible to you, not the DM"*).
  - DM Monster sheets must clearly indicate which fields are *Shared with Players* vs. *DM Only*.
  - Player HP/Level/Conditions views must clearly indicate read-only synced state rather than broken/disabled buttons.

---

## 12. Accessibility and Usability

Accessibility is a **Core MVP release requirement** governed by WCAG 2.2 AA and Android Material 3 standards:

1. **Touch Target Sizes:** Minimum `48dp × 48dp` interactive hit area for every clickable icon, chip, slot, HP stepper, and row action (expanding padding around smaller visual icons), with at least `8dp` spacing between adjacent touch targets.
2. **Color Contrast:** Minimum `4.5:1` for normal body/label text and `3:1` for large text, meaningful icons, progress bar boundaries, and focus indicators across **both** Light and Dark themes.
3. **Dynamic Font Scaling:** All screens and stat cards must remain legible and operable at elevated Android font scales without clipped text or overlapping buttons.
4. **Screen Reader (TalkBack) Support:**
   - Meaningful `contentDescription` for standalone icons and avatar/status imagery; decorative stage backgrounds/dividers hidden from the accessibility tree.
   - Expose semantic state (`selected`, `expanded`, `disabled`, `checked`) and logical traversal order—especially on active-turn initiative rows and collapsible showcase headers.
   - Announce critical real-time state updates politely without hijacking user focus mid-task.
5. **Color-Independent Status Communication:** Never rely on green/red/purple alone for HP thresholds, Death Saving Throw successes/failures, condition categories, or visibility states—always pair color with icons, labels, or counts.
6. **Motion & Ergonomics:** Respect Android `ANIMATOR_DURATION_SCALE` / reduced-motion preferences; keep animations purposeful (100–300ms transitions for state continuity) and interruptible; support keyboard/pointer alternatives on tablets/foldables and avoid swipe-only actions without visible button alternatives.

---

## 13. Design References

All references below are categorized accurately by source type so unverified visuals are never misrepresented as official product screenshots:

| Reference | Type & Source | Useful Patterns & Adaptations | What NOT to Copy | Relevance |
|---|---|---|---|---|
| **Material Design 3** | Official Design System Spec ([m3.material.io](https://m3.material.io/)) | Semantic color roles, 5-role type scale, adaptive scaffolds, bottom sheets, tonal elevation, state layers, M3 Expressive restraint. | Default purple palette (`#6750A4`) as a mandatory brand color; generic card-wrapping of every row. | **Both** (System Foundation) |
| **Android Mobile Design & Compose M3** | Official Platform Docs ([developer.android.com/design/ui/mobile](https://developer.android.com/design/ui/mobile), [Compose M3](https://developer.android.com/develop/ui/compose/designsystems/material3)) | Edge-to-edge insets, `WindowSizeClass` (`ListDetailPaneScaffold`, `NavigationSuiteScaffold`), `48dp` touch targets, TalkBack semantics. | Desktop-stretched fixed mobile frames; nested vertical scroll containers. | **Both** (Android Native) |
| **D&D Beyond (Mobile App & Encounter Tracker)** | Official Product Website / App Listings ([dndbeyond.com](https://www.dndbeyond.com/)) | Tabbed mobile character sheet organization (`Actions`, `Character`, `Spells`, `Inventory`, `Features`); top summary vitals (`AC`, `HP`, `Speed`); vertical initiative card stream with turn highlight and condition badges. | Spreadsheet-like visual density on the primary Player dashboard; online-VTT map coupling; gated non-SRD content assumptions. | **Player & DM** |
| **Game Master 5th Edition / Fight Club 5e (Lion's Den)** | Official App Store / Play Store Listings & Documented App UX | Rapid table-side DM combat tracker rows (`Name + Instance #`, `Initiative`, `AC`, `HP bar`, `Conditions`); quick damage/heal entry; expandable monster statblock detail. | Dated/cramped legacy XML-style menus, tiny touch targets, and built-in full dice-macro clutter in Core MVP. | **DM** (Combat & Monsters) |
| **Crownfall MMORPG UI Kit** | Curated Design Reference ([`uikit-crownfall-mmorpg-dark-brass.webp`](../../reference/design-system-and-avatar-presets/uikit-crownfall-mmorpg-dark-brass.webp)) | Warm obsidian/charcoal stone (`#12100E`), burnished brass corner filigree, open full-bleed character stage, clean unboxed ledger attributes, bevel CTA buttons. | Fortune/gacha rolls, shop grids, multi-rarity star badges, dense store popups. | **Player & System** (`9/10` RPG Craft) |
| **Baldur's Gate 3 (Character Sheet)** | Curated Game Reference ([`player-showcase-bg3-character-sheet.jpg`](../../reference/player-character-showcase/player-showcase-bg3-character-sheet.jpg)) | Open atmospheric figure flanked by square gear slots, double-hairline brass borders, horizontal Ability bars, intuitive `AC Shield · Heart HP · Speed` icons. | Dense desktop hotbar grid and drag-and-drop inventory tiles on compact phones. | **Player** (`Expanded` & `Stats`) |
| **Fantasy Equipment Stage & Anime Gear Showcase** | Curated RPG Mockups ([`player-showcase-fantasy-equipment-stage.jpg`](../../reference/player-character-showcase/player-showcase-fantasy-equipment-stage.jpg) · [`player-showcase-anime-gear-inventory.webp`](../../reference/player-character-showcase/player-showcase-anime-gear-inventory.webp)) | Standing pedestal hero + flanking bevel gear sockets, top vital bar + quick consumable/spell slot row, and upper semi-realistic anime hero showcase paired with category-filterable lower gear inventory grid. | Post-Release bottom hubs (`Chat`, `Map`, `Quests`, `Money`) inside Core MVP, gacha currencies (`999,999`), Combat Power (`12488`), `+15` enhancement dots. | **Player Showcase** (`SCR-P01` & `Gear` Tab) |
| **D&D 5e Mobile Character Builders & 2D Layered Customizer (33 Benchmarks)** | Curated Mobile D&D Apps ([`reference/character-creation-wizard/`](../../reference/character-creation-wizard/wizard-species-card-elf-dark-gold.jpeg) · [`reference/avatar-2d-customization/`](../../reference/avatar-2d-customization/customizer-2d-gear-layer-grid.jpeg) · [`reference/README.md`](../../reference/README.md)) | Full-bleed Species/Class/Background painterly showcase cards w/ diamond steppers (`SCR-G06`), Premade vs. Custom portrait medallion list (`SCR-G05`/`SCR-C01`), `Suggested Names` quick generator, 27-point-buy Ability stepper w/ primary ★ cues, diamond Ability-to-Skill ledger lines (`SCR-P02`), structured `Second Wind`-style Feature/Condition card (`MOD-03`), and future Post-Release 2D paper-doll sprite layering + HSV tinting. | Full Post-Release `Modular 2D Body/Gear Layering` or paid/monetized asset tier gates inside Core MVP (`Decision 19`), or full `d4–d100` dice roller UI (`Decision 96`). | **Wizard, Player Sheet & Future 2D Creator** |
| **AFK Arena / Fantasian / Octopath CotC** | Curated Mobile RPG References ([`player-showcase-afk-arena-hero-stage.jpg`](../../reference/player-character-showcase/player-showcase-afk-arena-hero-stage.jpg) · [`skills-fantasian-vellum-list.jpg`](../../reference/inventory-and-skills/skills-fantasian-vellum-list.jpg)) | Full-bleed mobile showcase proportions, clean parchment `Bag` & `Fantasian` paper light mode, diamond-ornamented ledger dividers. | Gacha currencies, `!` upgrade dots, Combat Power counters, glowing `Level Up` buttons. | **Player** (Mobile Stage & Light Mode) |
| **Character Companion / Pokémon Masters EX / D&D Beyond Sheet** | Tabletop & Sheet References ([`companion-app-stats-and-party-status.webp`](../../reference/character-sheet-and-stats/companion-app-stats-and-party-status.webp) · [`avatar-preset-pokemon-masters-picker.jpg`](../../reference/design-system-and-avatar-presets/avatar-preset-pokemon-masters-picker.jpg) · [`dndbeyond-traditional-character-sheet.pdf`](../../reference/character-sheet-and-stats/dndbeyond-traditional-character-sheet.pdf)) | Unboxed `Initiative · Speed · Prof.` header metrics, clear `MOD/SAVE` ability layout, 4-page traditional D&D sheet hierarchy, and preset avatar gallery framing. | Electric SaaS blue headers, XP/Rest buttons in Core MVP, 3D zoom sliders, monochrome print density on mobile. | **Player, Wizard & DM** |
| **User-Provided Idle RPG Reference Image** | Product Owner Layout Reference (Chibi hero + flanking slots + inventory grid + bottom icons) | Two-zone spatial hierarchy: **Character Showcase above + categorized details below**. | Exact chibi/pixel-art style, color palette, asset art, or double bottom-bar clutter. | **Player** (Layout Intent Only) |

---

## 14. Design Constraints

The following approved product constraints from [`docs/product/approved-decisions.md`](../product/approved-decisions.md) and [`docs/product/mvp-requirements.md`](../product/mvp-requirements.md) are **non-negotiable** in Core MVP design:

1. **Core MVP First:** Design for the finalized Core MVP First Release (Decisions 1–94 & 96–104). Do **not** include Complete Dice Roller UI, Roll History, full Global→Campaign Hybrid Inventory approval workflows, XP/Milestone & level-up workflows, Short/Long Rest workflows, Resurrection tracking, Campaign Activity Log, Official DM Session Notes, Widget Rearrangement, Granular Audience Pickers, Campaign Reference Maps, Quests, NPCs, Worldbuilding, Timeline/Calendar, or In-App Chat in Core MVP screens.
2. **Phased / Modular UX:** Keep overall navigation/IA extensible for Post-Release modules, while limiting initial screen inventory and detailed wireframes to Core MVP.
3. **Per-Campaign Roles & Unified Entry:** Post-login Home / Campaign List is account-oriented and unified; DM and Player roles apply per campaign membership.
4. **Data Separation:** Keep global `Character Profile` strictly distinct from per-campaign `Campaign Character State`.
5. **DM Authority & Privacy Boundaries:** DM controls HP, Temp HP, Status Effects, manual Level updates, Monster visibility, and final Initiative/Death outcomes. DM cannot edit Player's global `Character Profile` and **must never** see Player's `Private Character Notes`.
6. **Basic Avatars Only in Core MVP:** Showcase must work with simple preset avatars/portraits; full Modular 2D Character Creator is long-term future scope.
7. **Online-First Sync & No Tactical VTT:** No tactical battlemaps, token movement, voice/video, or full offline-first sync claims.
8. **Rules & Licensing Compliance:** Initial baseline is D&D 5e 2024 / **SRD 5.2.1** (CC BY 4.0) with required attribution and strict separation between rules mechanics, DM custom effects, and cosmetic effects.

---

## 15. Open Design & Baseline Reconciliation Items

### 15.1 Proposed Design & Technical Baselines (Pending Formal Confirmation)
The following baselines are proposed for UX Planning and initial technical validation, without silently overriding approved product decisions:

- **Proposed Character Creation Fields (SRD 5.2.1 Baseline):** Guided step-by-step creation with draft saving/resume, organized into: Identity (`name`, `species`, `background`, `class`, `level`), Ability Scores (`STR`, `DEX`, `CON`, `INT`, `WIS`, `CHA`), Proficiencies (`saving throws`, `skills`, `tools`, `equipment proficiencies`), Combat (`HP`, `AC`, `speed`, `initiative`, `hit dice`), Equipment (`weapons`, `armor`, `items`), Features (`class features`, `species traits`, `feats`), and Spellcasting (`spellcasting ability`, `spells`, `spell slots` where applicable). Must not hardcode or bundle non-SRD content without license.
- **Proposed Rules & Monster Data Source:** Official **D&D SRD 5.2.1** (`https://www.dndbeyond.com/srd`) under **Creative Commons Attribution 4.0 International (CC BY 4.0)**, displaying the required attribution notice:
  > *"This work includes material from the System Reference Document 5.2.1 (“SRD 5.2.1”) by Wizards of the Coast LLC, available at https://www.dndbeyond.com/srd. The SRD 5.2.1 is licensed under the Creative Commons Attribution 4.0 International License, available at https://creativecommons.org/licenses/by/4.0/legalcode."*
  *(Limitations: SRD excludes non-SRD PHB/Monster Manual content and proprietary settings; custom content is stored separately; this is a licensing baseline, not legal advice.)*
- **Proposed Standard Conditions & HP Validation Baseline:**
  - 15 SRD 5.2.1 Standard Conditions (`Blinded`, `Charmed`, `Deafened`, `Exhaustion`, `Frightened`, `Grappled`, `Incapacitated`, `Invisible`, `Paralyzed`, `Petrified`, `Poisoned`, `Prone`, `Restrained`, `Stunned`, `Unconscious`), structured with `source`, `duration`, `applicationTime`, `appliedBy`, and `expiration/removalStatus`, kept distinct from DM Custom Effects and Cosmetic Effects.
  - HP validation: `Max HP > 0`; `0 <= Current HP <= Max HP` in normal validation; `Temp HP >= 0`; no arbitrary app-wide HP ceiling; DM retains operational override/correction authority; Death Saving Throws synced in Core MVP. *(Verify exact D&D 2024 Exhaustion/HP edge rules against SRD 5.2.1 before detailed combat mechanics.)*
- **Proposed Configurable Numeric Limits:** Avoid hardcoding limits in multiple client/backend components; configure backend-side (`maxPlayersPerCampaign`, plus Post-Release `maxMapUploadSize` and `maxMapCacheSize`). Initial validation scenario may test **1 DM + 5 Players** as a test fixture, not a permanent product limit.
- **Proposed Engineering & Validation Targets (Non-Binding):**
  - Local UI interaction feedback: `< 100 ms`.
  - Real-time sync latency: `p95 < 1 s` under stable network conditions.
  - Cold app launch: `< 3 s` on a representative mid-range Android device.
  - Load test baseline: at least `1 DM + 5 Players` executing login → join → open character → full combat loop.
  - Suggested MVP success metrics (to be measured via session telemetry & usability testing): onboarding/registration completion rate, campaign create/join success rate, character creation completion rate, real-time sync delivery success rate, end-to-end combat workflow completion, and qualitative tabletop usability scores.

### 15.2 Status of Remaining Unresolved Items

| Topic | Current Status | Notes & Next Step |
|---|---|---|
| **Visual Identity, Assets & Option A Polish (`v0.4`)** | **Approved Direction, Option A Polish & Starter Assets Complete** | **Warm Obsidian & Burnished Brass** Dark Mode + **Illuminated Vellum & Bronze** Light Mode using `Cinzel` + `Alegreya Sans` (`tnum, lnum`), `44` bespoke painterly RPG assets (including the complete `21`-card `896×1200` SRD 5.2.1 `9/9` Species & `12/12` Class starter deck), `71` **Kenney** (`CC0 1.0`) borders/dividers/banners, and `113` **Game-Icons.net** (`CC BY 3.0`) SVGs ([`ATTRIBUTIONS.md`](assets/ATTRIBUTIONS.md)). Option A upgraded `SCR-G06` (RPG Deck Wizard + diamond progress + suggested names + Point Buy), `SCR-G05`/`C01` (Premade SRD Quick-Start Heroes + overlapping portrait medallions), `SCR-P01` (`Gear` filter chips), `SCR-P02` (diamond ability nodes & hex hit-dice/prof crests), `SCR-D01` (Mobile `[LV]` tap affordance), and added Page `05` (`MOD-03`, `MOD-05`, `+ Add Participant`, `+ Custom Monster`, and 6 Empty/Error states). |
| **Player Showcase Layout** | **v0.4 Mobile Breathing Room + Open Stage Reconciled** | Open atmospheric Full Body Character figure (`<360dp` equipment strip fallback), unboxed `Initiative · Speed · Prof.` ledger metrics, Heraldic Shield `AC` emblem, contextual Death Saving Throws (`0 HP`), single coordinated scroll collapsing to Sticky Combat Vitals Bar, clean `SecondaryTabRow` (`Overview | Stats | Gear | Spells | Notes 🔒`, with `All | Equipped | Weapon | Armor | Consumable` filter chips inside `Gear`), and two-pane Expanded layout (`>=840dp`). |
| **SRD 5.2.1 Ruleset Dataset** | **Verified CC BY 4.0 JSON Baseline Acquired** | `25` official 2024 **SRD 5.2.1 (`CC BY 4.0`)** structured JSON datasets downloaded to [`docs/data/srd-5.2.1/`](../data/srd-5.2.1/README.md) (9 species, 12 classes, 4 origin backgrounds `Acolyte`/`Criminal`/`Sage`/`Soldier`, 15 conditions, 341 monsters, 339 spells, 182 equipment). Detailed rules-engine edge cases (Exhaustion, Multiclass, Spellcasting) will be unit-tested during Android/Supabase implementation. |
| **Numeric Limits** | **Configurable / Deferred** | Campaign player capacity must be backend-configurable rather than hardcoded. Map upload size and map cache limits belong to Post-Release map implementation. `1 DM + 5 Players` remains an initial testing scenario, not a permanent product limit. |
| **Decision 85** | **Unresolved — Original Source Missing** | Original content of Decision 85 is unavailable in current repository records. Keep unresolved; do not invent or replace it. |
| **Decision 95** | **Absent from Available Source** | Decision 95 does not exist in `approved-decisions.md` or other repository records (records move from Decision 94 through unnumbered 18 November 2026 decisions to Decision 96). Do not invent or reconstruct it. |
| **Technical Dependencies & Architecture** | **Deferred to Technical Architecture** | Detailed library versions, compatibility matrix, and final technical architecture will be decided in the Technical Architecture phase; do not prematurely lock dependency versions. |
