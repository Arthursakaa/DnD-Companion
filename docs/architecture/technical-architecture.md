# D&D Campaign Companion — Technical Architecture & Android Preparation

**Version:** 1.0 (Phase 5 Pre-Implementation Architecture Blueprint — Core MVP)  
**Status:** Proposed Technical Architecture & Preparation Baseline (Pending Team Dependency/Trade-Off Approval Before Scaffolding)  
**Product & Requirements Sources:** [`approved-decisions.md`](../product/approved-decisions.md) · [`mvp-requirements.md`](../product/mvp-requirements.md) (`FR-01`–`FR-11`, `NFR-01`–`NFR-05`)  
**UX & Design Handoff Sources:** [`compose-handoff.md`](../design/compose-handoff.md) · [`design.md`](../design/design.md) (`v0.4`) · [`information-architecture.md`](../ux/information-architecture.md) · [`user-flows.md`](../ux/user-flows.md)

> **Pre-Implementation Notice:** Per `AGENTS.md` §3 and §7, this document prepares the Android Kotlin/Compose + Supabase PostgreSQL/RLS architecture **before** creating the Android project or running SQL migrations. Exact dependency choices and open architectural trade-offs in **Section 2.2** require human team review/approval before bootstrapping Gradle modules.

---

## 1. System Architecture & Android App Structure

### 1.1 High-Level Stack & Layering
- **Pattern:** **MVVM + Repository Pattern** with unidirectional data flow (`UI Event` → `ViewModel` → `Repository` → `Supabase Backend` → `StateFlow<UiState>` → `Jetpack Compose`).
- **Source of Truth:** Supabase PostgreSQL is the authoritative shared source of truth (`FR-11`). Realtime Postgres Changes act as invalidation/stream triggers paired with authoritative queries upon subscription and reconnection (`AGENTS.md` §8).
- **Online-First Behavior:** No silent offline write queue or offline conflict resolution is claimed (`mvp-requirements.md` §4 `FR-11`). All mutations distinguish `Idle / Synced`, `Saving`, `OfflineCached` (read-only view), and `FailedToSave` (`Retry`).

### 1.2 Recommended Package / Module Structure
Start with a **clean single Android `:app` module partitioned by strict feature & core packages** (easy to split into multi-module Gradle libraries if build times grow in Post-Release):

```text
com.dndcompanion/
├── app/                          # MainActivity (enableEdgeToEdge), AppNavRoot, DndAppContainer
├── core/
│   ├── designsystem/             # DndTheme (Warm Obsidian & Illuminated Vellum), DndTypography, DndShapes, shared RPG primitives
│   ├── model/                    # Domain models strictly separating CharacterProfile vs. CampaignCharacterState, Monster, Encounter, Session
│   ├── data/
│   │   ├── repository/           # AuthRepository, CampaignRepository, CharacterRepository, CombatRepository, MonsterRepository, SessionRepository
│   │   ├── remote/               # Supabase client wrapper, Postgrest/RPC DTOs, Realtime channel manager
│   │   ├── rules/                # Read-only D&D 5e 2024 / SRD 5.2.1 (CC BY 4.0) static catalog loader & pure rules helpers
│   │   └── preferences/          # Theme preference (System/Dark/Light) & lightweight wizard draft resilience
│   └── ui/                       # SyncBanner, Empty/Error states, 48dp touch/a11y helpers
└── feature/
    ├── auth/                     # SCR-G01
    ├── home/                     # SCR-G02, SCR-G03, SCR-G04, SCR-G08, SCR-C01
    ├── character/                # SCR-G05, SCR-G06, SCR-G07
    ├── player/                   # SCR-P01, SCR-P02, SCR-P03, SCR-P04, MOD-03, MOD-04
    └── dm/                       # SCR-D01, SCR-D02, SCR-D03, SCR-D04, SCR-D05, MOD-01, MOD-02, MOD-05
```

### 1.3 Navigation 3 & Runtime Role Routing
- **Root Stack (`NavDisplay`):** `AuthRoute` (`SCR-G01`) → `GlobalHomeShellRoute` (`SCR-G02`, `SCR-G05`, `SCR-G08`) → `CreateRoomRoute` / `JoinRoomRoute` / `CharacterPickerRoute` / `CharacterWizardRoute` / `GlobalCharacterDetailRoute`.
- **Role-Branched Campaign Shell:** Entering a campaign passes `campaignId`; the ViewModel resolves authoritative membership role (`dm` vs. `player`) from `campaign_members` (backed by backend RLS) and launches either `PlayerCampaignShell` (`SCR-P01`–`P04`) or `DmCampaignShell` (`SCR-D01`–`D05`), using `adaptive-navigation3` (`ListDetailSceneStrategy` / `SupportingPaneSceneStrategy`) on Medium/Expanded windows.
- **Draft & Back-Stack Protection:** Exiting `SCR-G06` with unsaved edits triggers `Save Draft & Exit` / `Discard`; exiting a Campaign Shell returns cleanly to `SCR-G02` without cross-campaign state leakage.

---

## 2. Dependency Review Matrix & Decisions Requiring Approval

### 2.1 Candidate Android Dependencies (Verified Compatibility & Licenses)

| Library / Coordinate | Verified Version Baseline | License | Purpose & Compatibility Notes |
|---|---|---|---|
| **Jetpack Compose BOM** (`androidx.compose:compose-bom`) | `2026.11.01` (`Compose 1.13.0`, `M3 1.5`) | Apache 2.0 | UI toolkit; requires **Kotlin `>= 2.2`** and **`compileSdk >= 37.1`** (`targetSdk >= 35` for edge-to-edge). |
| **Navigation 3** (`androidx.navigation3:navigation3-runtime`, `navigation3-ui`) | `1.2.2` | Apache 2.0 | Type-safe back stack, `NavDisplay`, adaptive scene handling. |
| **Material 3 Adaptive Navigation 3** (`androidx.compose.material3.adaptive:adaptive-navigation3`) | `1.3.0` | Apache 2.0 | `ListDetailSceneStrategy` & `SupportingPaneSceneStrategy` (`>= 840dp`). |
| **Supabase Kotlin SDK** (`io.github.jan-tennert.supabase:bom`, `auth-kt`, `postgrest-kt`, `realtime-kt`) | `3.9.0` (BOM `3.5.0+` / `3.x`) | MIT | Official KMP client for Supabase Auth, Postgrest/RPC, and Realtime Postgres Changes. Requires **Ktor `3.x` (`>= 3.0.0`)** and **`minSdk >= 26`** (unless Core Library Desugaring is enabled). |
| **Ktor Client OkHttp Engine** (`io.ktor:ktor-client-okhttp`, `ktor-client-content-negotiation`, `ktor-serialization-kotlinx-json`) | `3.0.3` (matching Ktor `3.x`) | Apache 2.0 | Android HTTP + native **WebSocket** transport required by `realtime-kt`. |
| **Kotlinx Serialization JSON** (`org.jetbrains.kotlinx:kotlinx-serialization-json`) | `1.7.x` (Kotlin `2.2` compatible) | Apache 2.0 | JSON DTO mapping and SRD 5.2.1 bundled catalog parsing. |
| **Coil 3 Compose** (`io.coil-kt.coil3:coil-compose`) | `3.6.3` | Apache 2.0 | Efficient async image decoding/caching (`generated/` & `ui-chrome/`). |

### 2.2 Technical Decisions Requiring Team Approval (`AGENTS.md` §2 & §7)

Before running `gradle init` or creating Android project files, confirm these **3 architectural choices**:

1. **Dependency Injection Strategy:**
   - *Option A (Recommended for Lean Core MVP):* **Lightweight Manual `AppContainer` (`ViewModelProvider.Factory`)** — zero annotation-processing build overhead, transparent wiring, trivial to migrate to Hilt/Metro later.
   - *Option B:* **Dagger Hilt** (`hilt-android`, Apache 2.0) — standard enterprise DI with `@HiltViewModel`, adds KSP plugin complexity.
2. **Minimum Android SDK (`minSdk`):**
   - *Option A (Recommended):* **`minSdk = 26` (Android 8.0)** — matches `supabase-kt 3.x` natively without Core Library Desugaring overhead and covers modern devices cleanly.
   - *Option B:* **`minSdk = 24` + Core Library Desugaring** — wider legacy support at slightly larger APK size.
3. **Local Persistence (`Room` vs. `DataStore` Only):**
   - *Option A (Recommended per `AGENTS.md` §7 & Core MVP Online-First):* **`Preferences DataStore` only** (theme preference `System/Dark/Light` + lightweight local wizard draft resilience for `SCR-G06` / offline unsaved-note recovery). Defer `Room` until Post-Release map image caching or offline reference browsing requires relational local caching.
   - *Option B:* Add **Room** from day 1 for cached read-only campaign snapshots.

---

## 3. PostgreSQL & Supabase Schema Blueprint (`Core MVP`)

Designed per **`supabase-postgres-best-practices`**:
- **Primary Keys:** `uuid` referencing `auth.users(id)` for user accounts; `bigint generated always as identity` (or `uuid` where exposed IDs are convenient—using `bigint generated always as identity` avoids UUIDv4 B-tree index fragmentation) on core relational tables.
- **Data Types & Constraints:** Lowercase snake_case identifiers; `text` + explicit `CHECK` constraints instead of `varchar(n)`; `timestamptz` for all timestamps; explicit FK indexes on **every** referencing column; idempotent `DO $$ ... END $$;` constraint blocks in migrations.

### 3.1 Core MVP Table Overview

| Table | Key Columns & Types | Isolation / Design Rationale |
|---|---|---|
| `public.user_profiles` | `id uuid PK references auth.users(id)`, `display_name text`, `created_at timestamptz` | Role-agnostic unified user identity (Decision 1). |
| `public.campaigns` | `id bigint identity PK`, `name text`, `status text CHECK (status IN ('active','archived'))`, `max_players int CHECK (max_players > 0)`, `invite_code text UNIQUE`, `invite_enabled boolean`, `created_by uuid`, `created_at timestamptz` | Core MVP statuses locked to **`active` / `archived` only** (Owner Decision `2. Opsi 1`, Decision 32). Configurable capacity (Decision 31). |
| `public.campaign_members` | `id bigint identity PK`, `campaign_id bigint FK`, `user_id uuid FK`, `role text CHECK (role IN ('dm','player'))`, `membership_status text CHECK (membership_status IN ('active','removed','left'))`, `joined_at timestamptz` | `UNIQUE (campaign_id, user_id)` prevents duplicate memberships (`FR-03.5`); `removed`/`left` retains history (Decision 27). |
| `public.sessions` | `id bigint identity PK`, `campaign_id bigint FK`, `session_number int`, `title text`, `status text CHECK (status IN ('active','ended'))`, `started_at timestamptz`, `ended_at timestamptz` | Simple Session Management (Decision 101); partial unique index ensures at most **1 `active` session per campaign**. |
| `public.character_profiles` | `id bigint identity PK`, `owner_user_id uuid FK`, `name text`, `species text`, `background text`, `class_name text`, `base_level int CHECK (1..20)`, `ability_scores jsonb`, `proficiencies jsonb`, `base_combat jsonb`, `base_equipment jsonb`, `features_spells jsonb`, `avatar_preset_id text`, `crest_trim text`, `is_draft boolean`, `is_archived boolean`, `updated_at timestamptz` | Reusable global `Character Profile` (`FR-04`, `FR-05`). Never mutated by campaign HP/combat updates or DM actions (Decision 2). |
| `public.campaign_character_states` | `id bigint identity PK`, `campaign_id bigint FK`, `character_profile_id bigint FK`, `player_user_id uuid FK`, `is_active_in_campaign boolean`, `current_hp int`, `max_hp int CHECK (max_hp > 0)`, `temp_hp int CHECK (temp_hp >= 0)`, `campaign_level int CHECK (1..20)`, `death_save_successes int CHECK (0..3)`, `death_save_failures int CHECK (0..3)`, `basic_inventory jsonb`, `extra_visibility text CHECK (extra_visibility IN ('public','private'))`, `updated_at timestamptz` | Strict separation from `character_profiles`. `basic_inventory` `jsonb` / child items model stays extensible for Post-Release Hybrid Inventory (Decision 97). Partial unique index enforces one active hero per player per campaign. |
| `public.campaign_character_private_notes` | `id bigint identity PK`, `campaign_character_state_id bigint UNIQUE FK`, `author_user_id uuid FK`, `content text`, `updated_at timestamptz` | **Dedicated isolated table** (`Decision 103`): Postgres RLS is row-level, not column-level—separating notes prevents DM `SELECT *` or Realtime CDC from ever reading `private_notes`. |
| `public.status_effects` | `id bigint identity PK`, `campaign_id bigint FK`, `target_type text CHECK (target_type IN ('character','monster_instance'))`, `target_id bigint`, `category text CHECK (category IN ('standard','custom','cosmetic'))`, `name text`, `source text`, `description text`, `duration_value int`, `duration_unit text CHECK (duration_unit IN ('turns','rounds','minutes','indefinite'))`, `applied_by uuid`, `applied_at timestamptz`, `is_expired boolean` | Distinct taxonomy (`Decision 8`, `FR-10`); custom/cosmetic effects never mutate numeric HP/AC columns automatically. |
| `public.monsters` | `id bigint identity PK`, `campaign_id bigint nullable FK`, `source_type text CHECK (source_type IN ('srd_5_2_1','dm_custom'))`, `name text`, `cr text`, `creature_type text`, `base_stats jsonb`, `created_by uuid` | SRD 5.2.1 read-only templates vs. per-campaign DM custom monsters (`FR-08`). |
| `public.encounters` | `id bigint identity PK`, `campaign_id bigint FK`, `session_id bigint nullable FK`, `round_number int CHECK (round_number >= 1)`, `active_turn_index int`, `status text CHECK (status IN ('prep','active','ended'))`, `created_at timestamptz` | Supports pre-session encounter prep (`UX-02`). |
| `public.encounter_monsters` | `id bigint identity PK`, `encounter_id bigint FK`, `campaign_id bigint FK`, `source_monster_id bigint FK`, `instance_label text`, `current_hp int`, `max_hp int CHECK (max_hp > 0)`, `ac int`, `full_statblock jsonb`, `visibility_config jsonb` | **DM-only RLS** (`FR-08.1`–`08.4`). Edits never mutate `public.monsters`. |
| `public.encounter_monster_shared_state` | `encounter_monster_id bigint PK FK`, `encounter_id bigint FK`, `campaign_id bigint FK`, `shared_display_name text`, `shared_health_tier text nullable`, `shared_hp_text text nullable`, `shared_ac int nullable`, `shared_abilities jsonb nullable`, `shared_weaknesses jsonb nullable` | **Trigger-maintained Player projection** (Decision 3, `FR-08.5`): Players read & subscribe via Realtime **only** to this table, guaranteeing hidden DM monster fields are never present in Player API/Realtime payloads. |
| `public.initiative_entries` | `id bigint identity PK`, `encounter_id bigint FK`, `campaign_id bigint FK`, `participant_type text CHECK (participant_type IN ('character','monster_instance'))`, `participant_id bigint`, `initiative_score int`, `sort_order int`, `is_locked_by_player boolean DEFAULT false`, `submitted_by uuid` | `UNIQUE (encounter_id, participant_type, participant_id)` prevents duplicate turn entries (`NFR-02`). |

### 3.2 Mandatory Indexes (`query-missing-indexes` & `schema-foreign-key-indexes`)
Create explicit B-tree indexes on:
- **Every foreign key column** (`campaign_members(campaign_id, user_id)`, `sessions(campaign_id)`, `character_profiles(owner_user_id)`, `campaign_character_states(campaign_id, player_user_id, character_profile_id)`, `status_effects(campaign_id, target_type, target_id)`, `encounters(campaign_id)`, `encounter_monsters(encounter_id, campaign_id)`, `encounter_monster_shared_state(encounter_id, campaign_id)`, `initiative_entries(encounter_id, campaign_id)`).
- **Partial unique index** on `sessions(campaign_id) WHERE status = 'active'`.
- **Composite RLS membership lookup index** on `campaign_members(campaign_id, user_id, role, membership_status) WHERE membership_status = 'active'`.

---

## 4. Security, Row Level Security (RLS) & Realtime Design (`NFR-01`)

### 4.1 Private Security Helpers (`security-rls-performance`)
Place role helpers in a **non-exposed `private` schema** (never exposed via PostgREST API), marked `SECURITY DEFINER SET search_path = ''`, wrapping `auth.uid()` in `(select auth.uid())` so PostgreSQL evaluates identity once per query:
- `private.is_active_member(p_campaign_id bigint) returns boolean` — checks `campaign_members` where `campaign_id = p_campaign_id AND user_id = (select auth.uid()) AND membership_status = 'active'`.
- `private.is_active_dm(p_campaign_id bigint) returns boolean` — same + `role = 'dm'`.
- `private.campaign_is_active(p_campaign_id bigint) returns boolean` — checks `campaigns.status = 'active'` (blocking mutating writes on `archived` campaigns per `UX-03`).

### 4.2 Authoritative RLS Policy Matrix

| Table | `SELECT` | `INSERT` | `UPDATE` / `DELETE` |
|---|---|---|---|
| `campaigns` | Active members (`private.is_active_member(id)`) — **never** public non-member read | Authenticated user (`created_by = (select auth.uid())`) | DM only (`private.is_active_dm(id)`); delete guarded if history exists |
| `campaign_members` | Active members of that campaign | Via `join_campaign_by_invite_code()` RPC / creator DM row | DM only (`remove` transitions `membership_status = 'removed'`) or Player self-leave (`'left'`) |
| `character_profiles` | Owner only (`owner_user_id = (select auth.uid())`) — or minimal read-only summary view for party members (`name`, `species`, `class`, `avatar_preset_id`) | Owner only | Owner only (**DM has zero `INSERT/UPDATE/DELETE` access**, Decision 2) |
| `campaign_character_states` | Active members (`extra_visibility = 'public'` or owner/DM) | Player binding own character in active campaign | **DM only** for HP, Temp HP, Campaign Level, **Death Saving Throws (`1. Opsi 1`)**; **Player** allowed only to toggle own `extra_visibility` or deactivate (`is_active_in_campaign = false`) in non-archived room |
| `campaign_character_private_notes` | **Author Player ONLY** (`(select auth.uid()) = author_user_id`) — **DM blocked** (`Decision 103`) | Author Player only (including while campaign `archived`, `UX-03`) | Author Player only (note stays readable when `archived` via `SELECT`; edits allowed per `UX-03` or read-only history rules) |
| `encounter_monsters` | **DM only** (`private.is_active_dm(campaign_id)`) | DM only | DM only |
| `encounter_monster_shared_state` | Active members (`private.is_active_member(campaign_id)`) | Trigger-only (no direct client write) | Trigger-only (keeps Player payloads stripped of hidden DM fields) |
| `initiative_entries` | Active members (`private.is_active_member(campaign_id)`) | DM (`active`) OR Player **once** for own active character while no row exists (`is_locked_by_player = true` on insert) | **DM only** (Player cannot re-edit or reorder after insert, `FR-09.3`) |
| `status_effects` & `sessions` | Active members (`private.is_active_member(campaign_id)`) | DM only (`campaign_is_active`) | DM only (`campaign_is_active`) |

### 4.3 `SECURITY DEFINER` RPCs (Atomic Validation & Anti-Spoof)
1. **`join_campaign_by_invite_code(p_code text)`:** Case-insensitive lookup inside `campaigns`; verifies authenticated `(select auth.uid())`, `invite_enabled = true`, `status = 'active'`, active player count `< max_players`, non-duplicate membership; inserts `campaign_members(role = 'player')`; returns `campaign_id` (prevents enumeration or role spoofing via raw `INSERT`, `FR-03`).
2. **`create_campaign_with_dm(p_name text, p_max_players int)`:** Atomically creates `campaigns` row with cryptographic random invite code (`STR-XXXX`-style or 8+ char base32) + inserts creator `campaign_members(role = 'dm')`.
3. **`advance_encounter_turn(p_encounter_id bigint)`:** DM-checked atomic round/turn progression + duration tick on `status_effects`, flagging expiring reminders.

### 4.4 Mandatory Negative Security Test Suite (Pre-Release Gate)
Before MVP release, run automated SQL/API negative assertions verifying:
1. DM `SELECT * FROM campaign_character_private_notes` returns **0 rows** for Player notes (even when DM owns the campaign).
2. Player `SELECT * FROM encounter_monsters` returns **0 rows** / denied; `encounter_monster_shared_state` returns `"Unknown Enemy"` + `NULL` for hidden HP/AC/abilities.
3. Player `UPDATE` on `campaign_character_states` changing `current_hp`, `campaign_level`, or `death_save_successes` is **rejected**.
4. Player `UPDATE` on `initiative_entries` after submission is **rejected**.
5. Non-member querying campaign/session/encounter by guessed ID returns **0 rows**; forged `join` request attempting `role = 'dm'` is **rejected**.

### 4.5 Realtime Channel Strategy (`FR-11`)
- Subscribe per active campaign (`campaign:{id}`) to:
  - `sessions` (`campaign_id=eq.{id}`)
  - `campaign_character_states` (`campaign_id=eq.{id}`)
  - `encounters` & `initiative_entries` (`campaign_id=eq.{id}`)
  - `status_effects` (`campaign_id=eq.{id}`)
  - **Role-conditional monster stream:** DM subscribes to `encounter_monsters`; Player subscribes **strictly** to `encounter_monster_shared_state`.
- **Never** subscribe DM channels to `campaign_character_private_notes`.
- Track `RealtimeChannel.Status` in a shared `ConnectivityRepository`: on `DISCONNECTED`/`CHANNEL_ERROR`, surface `OfflineBanner` immediately, block unsafe optimistic claims, and trigger a full authoritative repository re-fetch on `SUBSCRIBED` recovery (`FR-11.6`).

---

## 5. SRD 5.2.1 (`CC BY 4.0`) & Android Preparation Checklist

- **Rules/Content Isolation (`AGENTS.md` §6):** Bundle static read-only `srd_5_2_1/` JSON assets (15 Standard Conditions, core SRD species/classes/backgrounds, starter SRD monsters + mandatory **CC BY 4.0** attribution notice in `SCR-G08`). Never embed proprietary non-SRD PHB/MM content.
- **Secret Hygiene (`AGENTS.md` §8 & §11):**
  - Store `SUPABASE_URL` and `SUPABASE_PUBLISHABLE_KEY` only in untracked `local.properties` / CI env vars injected into `BuildConfig`.
  - **Never** store `SUPABASE_SERVICE_ROLE_KEY`, keystore passwords, or `.env` files in Git or Android APK resources.
- **Next Gate (Android Bootstrap):** Once Section 2.2 choices (DI, `minSdk`, `DataStore` vs `Room`) are approved, Phase 6/Implementation begins with:
  1. Initializing Android Gradle + `libs.versions.toml` + `.gitignore` + `BuildConfig` setup.
  2. Importing `23` generated art + `71` `ui-chrome` + `87` `game-icons` vector drawables + `Cinzel` / `Alegreya Sans` fonts into `res/`.
  3. Applying Supabase SQL migrations + `private` RLS policies + negative RLS test suite.
