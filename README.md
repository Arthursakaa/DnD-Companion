# D&D Campaign Companion

A mobile companion application for in-person Dungeons & Dragons sessions. The app helps Dungeon Masters (DMs) and Players manage campaigns, characters, and combat information while preserving the tabletop experience.

> **Project status:** Product definition, Core MVP UX baseline, Design System (`v0.4`), FigCraft wireframes (`SCR-G01`–`G08`, `SCR-C01`, `SCR-P01`–`P04`, `SCR-D01`–`D05`), and visual assets complete — pending documentation/design sign-off before Android & Supabase implementation  
> **Initial platform:** Android  
> **Primary language:** Kotlin  
> **UI framework:** Jetpack Compose  
> **Backend direction:** Supabase  
> **Rules baseline:** D&D 5th Edition (2024 ruleset)

## 1. Product Purpose

D&D Campaign Companion is designed to support face-to-face tabletop D&D sessions. It is not intended to replace the DM, physical dice, player interaction, or the tabletop experience.

The application provides a shared digital space for campaign and character information. Internet connectivity is used to synchronize relevant changes between the DM and Players in real time.

## 2. Target Users

Roles are assigned **per campaign membership**, not globally per account. The same user account can act as a DM in one campaign and as a Player in another, starting from a unified post-login home/campaign list.

### Dungeon Master
The DM creates and manages campaign rooms, invites Players, oversees party information, and manages combat activities such as monsters, initiative, HP, and status effects.

### Player
Players create and manage reusable characters, join campaigns, select a character for a campaign, and view their character's current campaign state and updates from the DM.

## 3. MVP Scope and Release Strategy

The project follows two approved planning principles:

- **Release Strategy — Core MVP First:** The first usable release contains only the core capabilities required to support an actual in-person D&D session. Approved supporting modules (such as the Complete Dice Roller, Full Hybrid Inventory workflow, XP/Milestone & Level-Up workflows, Short/Long Rest, Resurrection, Campaign Activity Log, Official Session Notes & Detailed Session History, Advanced Dashboard Customization, Quests, NPCs, Campaign Reference Maps & Markers, Worldbuilding, Timeline/Calendar, In-App Messaging, Scheduling/Attendance, Session Recaps, Announcements, House Rules, and Resource Library) are deferred to **Post-Release Development**.
- **UX Planning — Phased / Modular UX:** Overall Information Architecture and navigation are designed to accommodate all approved modules over time, while initial user flows, screen inventory, and low-fidelity wireframes focus on the Core MVP first release.

Planned Core MVP capabilities (First Release):

- Account registration, login, and logout (with unified post-login Home / Campaign List)
- Create Room and Join Room (invite-only with reusable campaign invite code, plus simple Session Management: DM start/end Session, Session list, persistent state across sessions)
- Character Library (global reusable characters separated from per-campaign state)
- Create Character & Character Presentation (guided creation, basic avatar/cosmetics, standard RPG dashboard without widget rearrangement + traditional sheet, Character Level display with manual DM update, basic character inventory/equipment list, Public/Private visibility with DM operational access, and private Player Character Notes invisible to the DM)
- DM Control Center (per-campaign DM workspace, party overview, Session controls, manual Level updates)
- HP Management & Death Saving Throws (DM manual HP/Temp HP updates without Rest workflows; Death Saving Throws synced with DM final authority)
- Monster Management (with DM-controlled per-field Player visibility)
- Initiative Tracker (integrated digital `d20 + modifier` Initiative Roll or physical dice entry, DM final authority)
- Status Effect Management (D&D 2024 conditions, DM custom effects, cosmetic effects)
- Real-Time Synchronization

Long-term future opportunities—such as a deeper modular 2D Character Creator, AI Co-DM/generators, campaign marketplace, subscriptions, cosmetic shop, full tactical VTT (battlemaps with token movement and voice/video), and full offline-first synchronization—remain outside the current MVP and post-release baseline unless explicitly approved. (Note: **Campaign/World Reference Maps** with uploaded images, zoom/pan, and markers are an approved **Post-Release** capability and are distinct from excluded tactical VTT battlemaps.)

Refer to [`docs/product/approved-decisions.md`](docs/product/approved-decisions.md) for the authoritative product decision log and [`docs/product/mvp-requirements.md`](docs/product/mvp-requirements.md) for detailed release classification, requirements, and acceptance criteria.

## 4. Product Differentiator

The product aims to make character management more interactive and character-focused than a conventional static character sheet. The longer-term direction includes modular 2D character customization and equipment that may affect character appearance.

Core MVP uses basic static preset avatars and simple cosmetics (Decision 19); the approved visual direction in [`docs/design/design.md`](docs/design/design.md) (`v0.4`) is **Warm Obsidian & Burnished Brass** (Dark) paired with **Illuminated Vellum & Bronze** (Light) using semi-realistic high-fantasy painterly art with subtle anime linework. Detailed Jetpack Compose implementation tokens and Android resources will be finalized during Design-to-Code Handoff and Technical Architecture.

## 5. Current Technology Direction

| Area | Current direction |
|---|---|
| Initial platform | Android |
| Programming language | Kotlin |
| UI framework | Jetpack Compose |
| UI foundation | Material 3, customized |
| Architecture | MVVM + Repository Pattern |
| UI state | ViewModel + StateFlow |
| Backend | Supabase |
| Database | Supabase PostgreSQL |
| Authentication | Supabase Auth |
| Real-time updates | Supabase Realtime |
| Local persistence | Room, if required by an approved use case |
| Version control | Git + GitHub |
| AI-assisted development | Antigravity as the primary agent; other agents may be used if needed |

These are technology directions, not a finalized dependency/version lock. Exact library versions, SDK configuration, and implementation details must be verified during technical planning.

## 6. Important Domain Concepts

### Character Profile
Reusable character identity and base information, such as name, species, class, level, and other character details.

### Campaign Character State
Campaign-specific state for a character, such as current HP, temporary HP, Death Saving Throws, campaign Level, conditions, resource usage, basic campaign inventory/equipment (extensible for hybrid inventory), and private Character Notes (visible only to the authoring Player, not even the DM).

A character may have different campaign states in different campaigns. Updating a character's state in one campaign must not unintentionally modify its state in another campaign.

### Campaign and Session
A campaign is the shared space managed by a DM and joined by Players. Core MVP includes simple Session Management (DM starts and ends a Session, views the Session list, and Campaign/Character state persists across sessions). Detailed Session History, official session notes, scheduling, attendance, and recap tools are approved for Post-Release Development (see [`docs/product/approved-decisions.md`](docs/product/approved-decisions.md)).

## 7. Core Product Principles

1. Preserve the in-person tabletop experience.
2. Keep Player and DM experiences suited to their different responsibilities.
3. Treat the backend as the source of truth for shared campaign data.
4. Enforce authorization on the backend, not only in the UI.
5. Keep reusable character data separate from campaign-specific state.
6. Distinguish rules-based mechanics, cosmetic effects, and DM-defined custom effects.
7. AI-generated content must be reviewed and approved by the DM before it changes campaign data.
8. Keep future features out of the MVP unless the team explicitly approves a scope change.

## 8. Development Workflow

The project uses an incremental, review-first workflow:

1. Define the task and its acceptance criteria.
2. Inspect relevant project documentation and existing implementation.
3. Propose a plan before making substantial changes.
4. Wait for human approval when the task requires a decision or changes project scope.
5. Implement only the approved task.
6. Run appropriate checks and tests.
7. Report changed files, decisions, test results, and known limitations.
8. Update documentation when approved decisions or implementation details change.

The team uses an Agile/Scrum-inspired process with sprint-level testing and evaluation. The exact sprint schedule and backlog will be maintained in later development-planning documents.

## 9. Documentation

- [`docs/product/approved-decisions.md`](docs/product/approved-decisions.md) — **primary official source of truth** for approved product decisions (Decisions 1–94 and 96–104, plus Core MVP First and Phased / Modular UX).
- [`docs/product/product-blueprint.md`](docs/product/product-blueprint.md) — product vision, users, concepts, technology direction, and future opportunities.
- [`docs/product/mvp-requirements.md`](docs/product/mvp-requirements.md) — Core MVP vs. Post-Release classification, functional requirements, non-functional requirements, and acceptance criteria.
- [`docs/design/design.md`](docs/design/design.md) — canonical visual foundation (`v0.4`: *Warm Obsidian & Burnished Brass* Dark + *Illuminated Vellum & Bronze* Light), Player Character Showcase layout baseline, Material 3 principles, accessibility contrast validation, and proposed design/technical baselines.
- [`docs/design/compose-handoff.md`](docs/design/compose-handoff.md) — Phase 4 Jetpack Compose & Material 3 Design-to-Code Handoff specification (`DndTheme`, adaptive `NavigationSuiteScaffold`, edge-to-edge/IME rules, screen/modal state contracts, performance, TalkBack, and asset mapping).
- [`docs/architecture/technical-architecture.md`](docs/architecture/technical-architecture.md) — Phase 5 technical architecture blueprint: Android MVVM + Navigation 3 packages, verified dependency matrix, PostgreSQL schema, Supabase RLS & `private` security helpers, Realtime recovery, and pre-implementation approval gates.
- [`docs/design/dnd-companion.figcraft`](docs/design/dnd-companion.figcraft) — FigCraft visual workspace containing `00 Design Foundations`, `00A User Flow & Navigation`, `01 Component Library`, all Core MVP screens (`SCR-G01`–`G08`, `SCR-C01`, `SCR-P01`–`P04`, `SCR-D01`–`D05`), and `05 Modals, Overlays & States` (`MOD-03`, `MOD-05`, `+ Add Participant`, `+ Custom Monster`, and 6 Empty/Error states), with PNG exports under `docs/design/{system,global,player,dm}/`.
- [`docs/design/assets/ATTRIBUTIONS.md`](docs/design/assets/ATTRIBUTIONS.md) — curated visual asset inventory and licensing ledger (`44` bespoke generated art assets including the complete `21`-card SRD 5.2.1 `9/9` Species & `12/12` Class starter deck, `71` Kenney `CC0 1.0` chrome/banners, and `113` Game-Icons.net `CC BY 3.0` SVGs).
- [`docs/data/srd-5.2.1/README.md`](docs/data/srd-5.2.1/README.md) — verified D&D 5e (2024) **SRD 5.2.1 (`CC BY 4.0`)** structured JSON dataset (`25` files: 9 species, 12 classes, 4 origin backgrounds, 15 conditions, 341 monsters, 339 spells, 182 equipment) kept strictly separated from application logic.
- [`docs/ux/information-architecture.md`](docs/ux/information-architecture.md) — global and role-scoped Information Architecture, navigation hierarchy (`UX-01`–`UX-03`), and Post-Release modular expansion points.
- [`docs/ux/user-flows.md`](docs/ux/user-flows.md) — Core MVP user flows (`UF-01`–`UF-18`) with states, edge cases, and permission boundaries.
- [`docs/ux/screen-inventory.md`](docs/ux/screen-inventory.md) — Core MVP screen inventory (`18` screens + `5` shared sheets/dialogs) and data dependencies (Phase 2/3 verified, ready for Compose handoff).
- [`docs/ux/wireframes/phase-1-player/character-dashboard.md`](docs/ux/wireframes/phase-1-player/character-dashboard.md) — historical Phase 1 `SCR-P01` HTML/CSS prototype baseline (visually superseded by `design.md` `v0.4`).
- [`AGENTS.md`](AGENTS.md) — repository-wide instructions for AI coding agents.

Additional SQL migrations, rules validation tests, and Android implementation sprint documents will be added once the Phase 5 technical architecture choices are reviewed and approved.

## 10. Open Decisions

All Core MVP vs. Post-Release boundary classifications have been finalized in Decisions 96–104. The **Player Character Showcase** layout baseline (`SCR-P01`) and **Design System `v0.4`** (**Warm Obsidian & Burnished Brass** Dark + **Illuminated Vellum & Bronze** Light) are documented as canonical baselines in [`docs/design/design.md`](docs/design/design.md). Remaining open items are grouped by impact area below:

- **Visual Design:**
  - Phase 2 visual alignment and Phase 4 Jetpack Compose handoff specification ([`docs/design/compose-handoff.md`](docs/design/compose-handoff.md)) are complete against [`docs/design/design.md`](docs/design/design.md) (`v0.4`).
- **UX Behavior:**
  - Phase 3 UX validation complete across all `18` Core MVP screens (`SCR-G01`–`D05`), `5` modals (`MOD-01`–`MOD-05`), and `18` flows (`UF-01`–`UF-18`): **Death Saving Throws** input confirmed **DM-only (`MOD-01`)** under Decision 100, and Core MVP campaign statuses confirmed **`Active` & `Archived` only** under Decision 32 (`Paused`/`Completed` deferred).
  - Exact SRD 5.2.1 field-level validation rules for `SCR-G06` are tracked under Database/Rules validation below.
- **Database Architecture:**
  - **SRD 5.2.1 rules & monster catalog schema:** Formal field/rules verification (`CC BY 4.0`) before rules/data modeling.
  - **Configurable campaign capacity (Decision 31) & extensible boundaries:** Backend-configurable player cap (`1 DM + 5 Players` is a test baseline only), extensible Campaign Inventory schema (Decision 97), and DM custom effects schema (Decision 8).
  - **Technical stack & dependencies:** Phase 5 dependency matrix and architectural trade-offs (`AppContainer` vs. Hilt, `minSdk 26` vs. `24`, `DataStore` vs. `Room`) documented in [`docs/architecture/technical-architecture.md`](docs/architecture/technical-architecture.md) §2.2 — pending human team approval before Android project scaffolding.
  - **Missing source records:** **Decision 85** (*original content missing*) and **Decision 95** (*absent from available repository sources*) remain unresolved in [`docs/product/approved-decisions.md`](docs/product/approved-decisions.md).
- **Security:**
  - **Supabase RLS & authorization implementation:** Policy matrix, `private` schema helpers, `SECURITY DEFINER` RPCs, and 5-case negative test plan documented in [`docs/architecture/technical-architecture.md`](docs/architecture/technical-architecture.md) §4 — pending live SQL migration execution and verification tests.
- **Deferred to Post-Release:**
  - Approved Post-Release modules finalized out of Core MVP (Decisions 96–104 and related feature decisions: Full Dice Roller & Roll History, Full Hybrid Inventory approval/copy workflow, XP/Milestone & Level-Up workflows, Short/Long Rest workflows, Resurrection tracking, Detailed Session History / Official DM Notes / Recaps, Campaign Activity Log, Dashboard Widget Rearrangement & Granular Privacy, Campaign Reference Maps & Markers including upload/cache limits, Quests / NPCs / Worldbuilding / Resource Library / House Rules / Timeline, and In-App Messaging / Announcements / Scheduling / DM Transfer).

Do not silently resolve these decisions in code. Record options and request approval when a decision becomes necessary.

## 11. Project Status

This repository currently contains product definition, UX planning (Phase 3 complete), canonical design foundations (`v0.4`), aligned FigCraft wireframes/renders (Phase 2 complete), visual asset libraries, the Jetpack Compose Design-to-Code Handoff specification (Phase 4 complete), and the Technical Architecture & Supabase RLS blueprint (Phase 5 complete). **Application implementation (Android Gradle project scaffolding and Supabase PostgreSQL/RLS execution) has not started yet** and awaits human review of the proposed Phase 5 dependency and architecture choices in [`docs/architecture/technical-architecture.md`](docs/architecture/technical-architecture.md).
