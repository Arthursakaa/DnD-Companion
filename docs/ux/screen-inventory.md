# D&D Campaign Companion — Core MVP Screen Inventory

**Version:** 0.3 (Phase 2 Visual Alignment & Phase 3 UX Completeness Verified)  
**Status:** Core MVP Screen Catalog Verified (`18` Screens + `5` Contextual Modals · Ready for Phase 4 Design-to-Code Handoff)  
**Primary Sources:** [`docs/product/approved-decisions.md`](../product/approved-decisions.md) · [`docs/product/mvp-requirements.md`](../product/mvp-requirements.md) · [`docs/design/design.md`](../design/design.md) · [`docs/design/compose-handoff.md`](../design/compose-handoff.md)  
**Related UX Docs:** [`docs/ux/information-architecture.md`](information-architecture.md) · [`docs/ux/user-flows.md`](user-flows.md)  

> **Scope Notice:** This inventory covers **Core MVP — First Release** only (`18` screens + `5` shared contextual bottom sheets/dialogs). Approved Post-Release screens are reserved in Section 5 and must **not** be implemented or exposed as empty MVP placeholders without Product Owner approval.

---

## 1. Screen Summary Index

| Group | Screen IDs | Count | Scope | Design / Wireframe Status |
|---|---|---|---|---|
| **Global / Account & Shared** | `SCR-G01` – `SCR-G08`, `SCR-C01` | 9 | Core MVP | Wireframed & Option A polished in FigCraft `v0.4` ([`docs/design/global/`](../design/global/)) · Verified |
| **Campaign — Player Experience** | `SCR-P01` – `SCR-P04` | 4 | Core MVP | Wireframed & Option A polished in FigCraft `v0.4` ([`docs/design/player/`](../design/player/)) · Verified |
| **Campaign — DM Experience** | `SCR-D01` – `SCR-D05` | 5 | Core MVP | Wireframed & Option A polished in FigCraft `v0.4` ([`docs/design/dm/`](../design/dm/)) · Verified |
| **Shared Contextual Sheets / Dialogs & Empty States** | `MOD-01` – `MOD-05` + 6 Empty/Error States | 5 + 6 | Core MVP | Wireframed in FigCraft `v0.4` ([`modals-phase3-overlays.png`](../design/system/modals-phase3-overlays.png), [`empty-error-states.png`](../design/system/empty-error-states.png)) · Verified |

---

## 2. Global / Account & Shared Screens (`SCR-G*`, `SCR-C*`)

### `SCR-G01` — Authentication (Login / Register)
- **User Role:** Unauthenticated User (role-agnostic account).
- **Navigation Entry Point:** App cold launch when no valid session exists, or after sign-out from `SCR-G08`.
- **Purpose:** Authenticate users via Supabase Auth before granting access to personal characters or campaign data (`FR-01`).
- **Main Content:** App identity header, Login / Register mode toggle, email & password fields (plus display name in Register mode), inline validation messages, password-visibility toggle.
- **Primary Actions:** `Sign In` or `Create Account`.
- **Secondary Actions:** Switch between Login and Register modes.
- **Important States:** Default, Loading/Submitting (button disabled + spinner), Inline Validation Error (with error summary focus on multi-error submit), Auth Failure, Offline/Timeout with `Retry`.
- **Data Dependencies:** `auth.users`, `user_profiles` (display name / basic account identity).
- **Related User Flows:** `UF-01`.
- **Classification:** **Core MVP — First Release**.

### `SCR-G02` — Unified Home / Campaign List
- **User Role:** Authenticated Account (unified landing; displays per-campaign `DM` or `Player` role badges).
- **Navigation Entry Point:** Post-login default destination, Global Bottom Nav / Rail (`Campaigns`), or exiting a Campaign Shell.
- **Purpose:** Provide one unified account landing hub to view/enter campaigns according to per-campaign role, create or join rooms, and reach the global Character Library (Decision 1).
- **Main Content:** Campaign Cards (campaign name, `DM` / `Player` role badge, `Active` / `Archived` status, `Session Live` indicator when active, member count), quick-access bar/actions for `Create Campaign` and `Join Campaign`.
- **Primary Actions:** Open selected campaign (routes to `SCR-D01` if DM, `SCR-P01` if Player, or `SCR-C01` if Player has no assigned character yet); `Create Campaign` (`SCR-G03`); `Join Campaign` (`SCR-G04`).
- **Secondary Actions:** Switch global tab to `Character Library` (`SCR-G05`); open `Account Settings` (`SCR-G08`); filter/toggle Archived campaigns.
- **Important States:** Empty (no campaigns yet + clear Create/Join CTAs), Loading (skeleton cards), Populated (`Active` + optional `Archived`), Offline/Sync Banner with `Retry`.
- **Data Dependencies:** `campaigns`, `campaign_members` (current user's memberships & roles), `sessions` (active session flag).
- **Related User Flows:** `UF-01`, `UF-02`, `UF-03`, `UF-06`, `UF-10`.
- **Classification:** **Core MVP — First Release**.

### `SCR-G03` — Create Campaign
- **User Role:** Authenticated User (becomes `DM` owner of created campaign).
- **Navigation Entry Point:** `Create Campaign` action from `SCR-G02`.
- **Purpose:** Allow a user to create a new invite-only campaign room and receive a permanent reusable invite code (`FR-02`).
- **Main Content:** Campaign Name field, optional configurable Player Capacity selector (bounded by backend system range, Decision 31).
- **Primary Actions:** `Create Campaign` (persists room, assigns creator `role = DM`, generates invite code, routes to `SCR-D01`).
- **Secondary Actions:** `Cancel` / Back to `SCR-G02`.
- **Important States:** Default, Validation Error (missing name / out-of-range capacity), Submitting, Network Error with `Retry` (never fakes creation).
- **Data Dependencies:** `campaigns`, `campaign_members`, system capacity config.
- **Related User Flows:** `UF-02`.
- **Classification:** **Core MVP — First Release**.

### `SCR-G04` — Join Campaign
- **User Role:** Authenticated User (joins as `Player` in that campaign).
- **Navigation Entry Point:** `Join Campaign` action from `SCR-G02`.
- **Purpose:** Validate an invite code and add the user as a Player member of the campaign (`FR-03`).
- **Main Content:** Invite Code input field, brief explanatory helper text (*"Enter the invite code shared by your DM"*).
- **Primary Actions:** `Join Campaign` (validates code, status, capacity, anti-duplication → routes to `SCR-C01`).
- **Secondary Actions:** `Cancel` / Back to `SCR-G02`.
- **Important States:** Default, Invalid/Disabled Code Error, Campaign Full Error, Already Member Notice (with direct link to open campaign), Submitting, Offline/Network Error.
- **Data Dependencies:** Invite code validation RPC/query, `campaigns`, `campaign_members`.
- **Related User Flows:** `UF-03`, `UF-05`.
- **Classification:** **Core MVP — First Release**.

### `SCR-G05` — Character Library (Global)
- **User Role:** Authenticated User (owns personal `Character Profile`s).
- **Navigation Entry Point:** Global Bottom Nav / Rail (`Characters`) from `SCR-G02`.
- **Purpose:** Store, browse, and manage all reusable `Character Profile` records separately from any campaign state (`FR-04`, Decision 25).
- **Main Content:** List/grid of user's characters (basic avatar, name, species, class, base level, `Draft` badge if unfinished, subtle badge of active campaigns linked).
- **Primary Actions:** Open character (`SCR-G07` or resume draft in `SCR-G06`); `Create Character` (`SCR-G06`).
- **Secondary Actions:** Filter/search own characters, archive/delete character (with protective confirmation if linked to active campaign history, Decision 26).
- **Important States:** Empty (`No characters yet` + Create CTA), Loading (skeleton), Populated (Complete + Drafts), Offline/Read-Only Warning if disconnected.
- **Data Dependencies:** `character_profiles` (owned by current user), `campaign_characters` (campaign usage summary).
- **Related User Flows:** `UF-04`, `UF-05`.
- **Classification:** **Core MVP — First Release**.

### `SCR-G06` — Create / Edit Character (Guided Wizard)
- **User Role:** Character Owner (never editable by DM).
- **Navigation Entry Point:** `Create Character` from `SCR-G05` or `SCR-C01`, or `Edit Profile` / `Resume Draft` from `SCR-G07`.
- **Purpose:** Guided step-by-step character creation & profile editing based on D&D 5e 2024 / SRD 5.2.1 baseline (`FR-05`, Decision 24).
- **Main Content:** Step indicator across guided sections: (1) Identity (`name`, `species`, `background`, `class`, `level` + basic preset avatar & simple cosmetics), (2) Ability Scores & Combat basics (`STR–CHA`, `HP`, `AC`, `speed`, `initiative`, `hit dice`), (3) Proficiencies & Features/Spells (where applicable), (4) Basic Starting Equipment/Inventory list, (5) Review & Save. Optional sections may be skipped.
- **Primary Actions:** `Next Step`, `Complete & Save Character`.
- **Secondary Actions:** `Previous Step`, `Skip Optional`, `Save Draft & Exit`, `Cancel` (prompts unsaved confirmation).
- **Important States:** Editing Draft, Step Validation Error (missing required fields flagged clearly), Saving, Save Failed with local preservation + `Retry`.
- **Data Dependencies:** `character_profiles`, SRD 5.2.1 reference data (species, classes, backgrounds, equipment).
- **Related User Flows:** `UF-04`.
- **Classification:** **Core MVP — First Release**.

### `SCR-G07` — Global Character Detail (Profile View)
- **User Role:** Character Owner.
- **Navigation Entry Point:** Selecting a completed character in `SCR-G05`.
- **Purpose:** View a reusable `Character Profile` outside any campaign context, manage base identity/profile edits, and see which campaigns currently use it (with isolated states).
- **Main Content:** Basic avatar, Identity/Level, base stats/proficiencies/equipment/features summary, list of linked campaigns (tap to jump to campaign if active).
- **Primary Actions:** `Edit Character Profile` (`SCR-G06`).
- **Secondary Actions:** `Archive / Delete Character` (soft-delete/archive safeguard when linked to campaign history, Decision 26).
- **Important States:** Populated, Linked-to-Campaigns Warning on Delete, Loading, Error.
- **Data Dependencies:** `character_profiles`, `campaign_characters` (read-only list of campaigns).
- **Related User Flows:** `UF-04`, `UF-05`.
- **Classification:** **Core MVP — First Release**.

### `SCR-G08` — Account Settings
- **User Role:** Authenticated User.
- **Navigation Entry Point:** Top App Bar settings/profile action on `SCR-G02` (or rail footer on Medium/Expanded).
- **Purpose:** Manage account session, app theme preference, and required legal/rules attribution (`FR-01`).
- **Main Content:** User display name/email, Theme mode selector (`System`, `Dark`, `Light`), D&D SRD 5.2.1 (`CC BY 4.0`), Game-Icons.net (`CC BY 3.0`), and Kenney (`CC0 1.0`) asset attribution & notices (per [`docs/design/assets/ATTRIBUTIONS.md`](../design/assets/ATTRIBUTIONS.md)).
- **Primary Actions:** `Sign Out` (with clear confirmation if unsaved changes exist).
- **Secondary Actions:** Change theme preference.
- **Important States:** Default, Signing Out, Error.
- **Data Dependencies:** `auth.users`, `user_profiles`, local theme preference.
- **Related User Flows:** `UF-01`.
- **Classification:** **Core MVP — First Release**.

### `SCR-C01` — Select Campaign Character (Shared Picker)
- **User Role:** Campaign Player.
- **Navigation Entry Point:** Automatically after `SCR-G04 Join Campaign`, tapping a Player campaign without an assigned character in `SCR-G02`, or `Switch Character` in `SCR-P04`.
- **Purpose:** Bind an existing completed `Character Profile` to a campaign and initialize an isolated `Campaign Character State` (`FR-04`, Decision 25).
- **Main Content:** List of user's completed global characters (unfinished `Draft` items marked ineligible until completed), plus `Create New Character` shortcut (`SCR-G06`).
- **Primary Actions:** `Use Selected Character` (creates/activates `Campaign Character State` and enters `SCR-P01`).
- **Secondary Actions:** `Create New Character` (`SCR-G06`), `Cancel / Decide Later`.
- **Important States:** Empty (0 completed characters → Create CTA), Draft-Only Disabled Hint, Switching Warning (notes existing campaign state behavior), Submitting, Error.
- **Data Dependencies:** `character_profiles`, `campaign_characters`, `campaign_character_states`.
- **Related User Flows:** `UF-03`, `UF-05`.
- **Classification:** **Core MVP — First Release**.

---

## 3. Campaign Level — Player Experience (`SCR-P*`)

### `SCR-P01` — Player Character Dashboard (Showcase)
- **User Role:** Campaign Player (enters when selected campaign membership role = `Player`).
- **Navigation Entry Point:** Primary landing screen of Player Campaign Shell (`Character` bottom nav / rail tab).
- **Purpose:** Present the approved two-area RPG-inspired Character Showcase above and categorized character information below, synced in real time (`FR-04`, `FR-07`, `FR-10`, `FR-11`, Decisions 19, 21, 97, 98, 100, 103, 104).
- **Main Content:**
  - *Upper Showcase (adaptive open full-body stage ~170–200dp figure per `design.md` `v0.4` §4.2, single coordinated scroll collapsing into Sticky Combat Vitals Bar):* Basic preset avatar on stage, Character Name (`Cinzel` selective display), Species, Class, Level (synced, DM-updatable), Current/Max HP (+ Temp HP when > 0), AC, Active Conditions (Standard/Custom/Cosmetic), contextual Death Saving Throws (visible when HP = 0 / active), optional compact equipment slot cues on capable screens (not required on narrow phones).
  - *Lower Information Area (`M3 SecondaryTabRow` — no second bottom bar):* `Overview`, `Stats` (with `Open Traditional Sheet` action), `Equipment & Inventory` (basic campaign inventory list), `Features & Spells`, `Notes (Private)` (author-only, badged *"Private — not visible to DM"*). On Medium/Expanded screens: Showcase left pane, Information right pane.
- **Primary Actions:** Switch lower category tabs; tap `Open Traditional Sheet` (`SCR-P02`); edit `Private Character Notes`; toggle simple `Public/Private` visibility on allowed extra fields (Decision 104).
- **Secondary Actions:** Tap condition/effect or equipment row to inspect details (`MOD-03`); jump to `Combat` (`SCR-P03`); exit back to `SCR-G02`.
- **Important States:** Live Synced (with subtle sync/session badge), Contextual 0-HP / Death Saves Active, Archived Campaign (`UX-03`: read-only campaign banner; Player retains access to own `Private Character Notes`, still hidden from DM), Empty Inventory/Spells/Notes, Offline / Reconnecting Banner, Failed Note Save with `Retry`.
- **Data Dependencies:** `character_profiles`, `campaign_character_states` (HP, Temp HP, Death Saves, Campaign Level, active conditions, basic inventory, private notes, visibility flags), `sessions` (active status).
- **Related User Flows:** `UF-05`, `UF-06`, `UF-07`, `UF-13`, `UF-16`.
- **Phase 1 Low-Fi Wireframes:** [`character-dashboard.md`](wireframes/phase-1-player/character-dashboard.md) · [`character-dashboard-mobile.html`](wireframes/phase-1-player/character-dashboard-mobile.html) · [`character-dashboard-expanded.html`](wireframes/phase-1-player/character-dashboard-expanded.html)
- **Classification:** **Core MVP — First Release** *(Widget rearrangement & granular audience pickers deferred to Post-Release per Decision 104)*.

### `SCR-P02` — Traditional D&D 2024 Character Sheet
- **User Role:** Campaign Player.
- **Navigation Entry Point:** `Open Traditional Sheet` action from `SCR-P01` (`Overview` or `Stats` tab).
- **Purpose:** Provide complete D&D 2024 mechanical sheet access reading from the exact same live data source as `SCR-P01` (Decision 21).
- **Main Content:** Structured traditional sheet sections: Identity & Vitals header, Ability Scores & Modifiers (`tnum`), Saving Throws, Skills & Passive Senses, Combat & Attacks, Proficiencies & Languages, Equipment, Features & Traits, and Spellcasting (where applicable).
- **Primary Actions:** Scan detailed character mechanics; return to `SCR-P01 Showcase`.
- **Secondary Actions:** Inspect condition/item detail (`MOD-03`).
- **Important States:** Live Synced (reactive updates while open), Offline Banner, Read-Only indicator on DM-controlled fields.
- **Data Dependencies:** Shared live repository state from `character_profiles` + `campaign_character_states`.
- **Related User Flows:** `UF-08`, `UF-16`.
- **Classification:** **Core MVP — First Release**.

### `SCR-P03` — Player Combat & Initiative View
- **User Role:** Campaign Player.
- **Navigation entry point:** Player Campaign Nav (`Combat` top-level tab per `UX-01`).
- **Purpose:** Let Players follow live turn order, see shared monster status, and submit their digital or physical Initiative result (`FR-09`, `FR-11`, Decisions 3, 7, 96, 100).
- **Main Content:** Current Round & Active Turn banner, sorted vertical Initiative list (party characters + encounter monsters showing **only** DM-shared fields per Decision 3), Player's own synced HP/AC/Conditions/Death Saves summary.
- **Primary Actions:** `Enter / Roll Initiative` (`MOD-04` — digital `d20 + modifier` or physical dice entry, recorded immediately and locked from Player re-edit).
- **Secondary Actions:** Tap active condition badge on own character or shared monster field for read-only detail (`MOD-03`).
- **Important States:** No Active Encounter (calm waiting state), Awaiting Player Initiative Prompt, Initiative Submitted (locked from Player edit), Active Turn Highlight (*"Your Turn"*), Offline / Reconnecting Banner.
- **Data Dependencies:** `encounters`, `initiative_entries`, `encounter_monsters` (RLS-filtered to DM-shared fields only), `campaign_character_states`.
- **Related User Flows:** `UF-09`, `UF-13`, `UF-16`.
- **Classification:** **Core MVP — First Release**.

### `SCR-P04` — Player Campaign Info & Session Context
- **User Role:** Campaign Player.
- **Navigation Entry Point:** Player Campaign Nav (`Campaign` tab).
- **Purpose:** Display campaign overview, active Session indicator, basic Member Directory, and character/membership management actions (`FR-03`, `FR-04`, Decisions 26, 27, 44, 101).
- **Main Content:** Campaign title & status (`Active`/`Archived`), current `Session Live` / `No Active Session` status, basic Member Directory (member name, avatar, `DM`/`Player` role), currently assigned character card.
- **Primary Actions:** `Switch / Change Character` (`SCR-C01`), `Remove Character from Campaign` (keeps global character intact).
- **Secondary Actions:** `Leave Campaign` (confirmation dialog), `Exit to Campaign List` (`SCR-G02`).
- **Important States:** Session Live vs. Idle, Archived Read-Only, Confirmation Dialogs, Offline Banner.
- **Data Dependencies:** `campaigns`, `campaign_members`, `sessions`, `campaign_characters`.
- **Related User Flows:** `UF-05`, `UF-10`, `UF-16`.
- **Classification:** **Core MVP — First Release** *(Serves as future anchor for Post-Release Campaign modules)*.

---

## 4. Campaign Level — DM Experience (`SCR-D*`)

### `SCR-D01` — DM Control Center
- **User Role:** Campaign DM (enters when selected campaign membership role = `DM`).
- **Navigation Entry Point:** Primary landing screen of DM Campaign Shell (`Control` bottom nav / rail tab).
- **Purpose:** Provide the DM an efficient operational cockpit for active Session state, invite code sharing, party HP/status/level oversight, and rapid combat jumps (`FR-06`, `FR-07`, `FR-10`, Decisions 2, 30, 98, 100, 101).
- **Main Content:** Active Session card (`Start Session` / `End Session` + `View Session List` → `SCR-D05`), compact Invite Code banner (`Copy`, `Disable/Regenerate`), Party Overview list (each Player's character: Avatar, Name, Level, HP/Temp HP bar, AC, contextual Death Saves, Condition chips).
- **Primary Actions:** `Start / End Session`; tap party character HP (`MOD-01`), Status Effects (`MOD-02`), or Manual Level (`MOD-05`); jump to `Combat` (`SCR-D02`).
- **Secondary Actions:** Copy/Share Invite Code; open `SCR-D05 Session List`; inspect character operational details (without Private Character Notes); exit to `SCR-G02`.
- **Important States:** No Active Session vs. Session Live, Empty Party (waiting for Players to join + prominent Invite Code), Character at 0 HP (Death Saves surfaced), Save Failed / Offline Banner.
- **Data Dependencies:** `campaigns`, `sessions`, `campaign_members`, `campaign_character_states` (operational fields only—never `private_notes`).
- **Related User Flows:** `UF-02`, `UF-10`, `UF-12`, `UF-13`, `UF-15`.
- **Classification:** **Core MVP — First Release**.

### `SCR-D02` — DM Combat & Initiative Tracker
- **User Role:** Campaign DM.
- **Navigation Entry Point:** DM Campaign Nav (`Combat` tab) or quick jump from `SCR-D01`.
- **Purpose:** Manage active encounter participants, turn/round progression, DM/Player initiative entries, overrides, ties, HP/Death Saves, and duration-tracked status effects (`FR-07`, `FR-09`, `FR-10`, Decisions 7, 8, 96, 100).
- **Main Content:** Encounter header (Round counter, Active Combatant summary, `Next Turn` primary CTA), vertical sorted Initiative list containing Party Characters + Monster Instances (showing DM's full HP/AC/conditions + Player-visibility indicator on monsters).
- **Primary Actions:** `Next Turn / Advance`, `Add Participants` (Party Characters or Monsters via `SCR-D03`), tap participant to adjust HP/Death Saves (`MOD-01`), Status Effects (`MOD-02`), or edit Initiative/resolve ties (`MOD-04`).
- **Secondary Actions:** Reorder tied participants (drag + accessible up/down buttons), remove participant, clear/end encounter (with confirmation), prompt/review duration expiration reminders.
- **Important States:** No Active Encounter (`Start Encounter` / `Add Participants` CTA; available even when `No Active Session` for pre-session prep per `UX-02`), Active Combat, Tie Conflict Highlight, Effect Expiring Reminder Banner, Sync/Network Error Banner with `Retry`.
- **Data Dependencies:** `encounters`, `initiative_entries`, `encounter_monsters`, `campaign_character_states`, `status_effects`.
- **Related User Flows:** `UF-09`, `UF-11`, `UF-12`, `UF-13`, `UF-15`.
- **Classification:** **Core MVP — First Release**.

### `SCR-D03` — DM Monster Management & Statblock
- **User Role:** Campaign DM.
- **Navigation Entry Point:** DM Campaign Nav (`Monsters` tab) or `Add Monster` from `SCR-D02`.
- **Purpose:** Browse SRD 5.2.1 / custom monster catalog, inspect full DM statblocks, spawn isolated encounter instances, and control **per-field Player visibility** (`FR-08`, Decision 3).
- **Main Content:** Searchable Monster Catalog list + active Encounter Monster Instances list. Selecting a monster shows full DM statblock (HP, AC, ability scores, attacks/actions, traits, weaknesses/resistances) and **per-field Player visibility toggles** on encounter instances.
- **Primary Actions:** `Add Instance(s) to Encounter` (auto-numbered e.g., *Goblin 1, Goblin 2*), toggle per-field visibility for Players (`Name`, `HP`, `AC`, `Abilities`, `Weaknesses/Resistances`).
- **Secondary Actions:** Quick HP/Status edit on an active monster instance (`MOD-01`, `MOD-02`), create basic DM custom monster entry (keeping SRD source untouched).
- **Important States:** Empty Search/Catalog, Catalog vs. Active Instances View, Per-Field Shared vs. DM-Only Indicators, Loading, Error.
- **Data Dependencies:** `monsters` (SRD 5.2.1 catalog + DM custom templates), `encounter_monsters` (isolated instances + `visibility_config`).
- **Related User Flows:** `UF-14`.
- **Classification:** **Core MVP — First Release**.

### `SCR-D04` — DM Campaign Settings, Members & Lifecycle
- **User Role:** Campaign DM.
- **Navigation Entry Point:** DM Campaign Nav (`Campaign` tab).
- **Purpose:** Manage campaign configuration, invite code lifecycle, member directory/removals, and campaign `Active`/`Archived` lifecycle (`FR-02`, `FR-06`, Decisions 27, 30, 31, 32, 33, 44).
- **Main Content:** Campaign Name & Capacity settings, Invite Code controls (`Copy`, `Disable`, `Regenerate`), Member Directory (name, avatar, role, assigned character + `Remove Member`), Campaign Lifecycle controls (`Active`, `Archived`, plus guarded permanent delete when dependencies allow), link to `SCR-D05 Session List`.
- **Primary Actions:** Update campaign settings, `Disable / Regenerate Invite Code` (confirmation dialog), `Remove Member` (confirmation noting history retention).
- **Secondary Actions:** `Archive Campaign` / `Delete Campaign` (multi-step protective confirmation), open `SCR-D05 Session List`, `Exit to Campaign List` (`SCR-G02`).
- **Important States:** Active vs. Archived, Destructive Confirmation Dialogs, Capacity Warning if lowering below current count, Error/Retry.
- **Data Dependencies:** `campaigns`, `campaign_members`, `sessions`.
- **Related User Flows:** `UF-02`, `UF-10`.
- **Classification:** **Core MVP — First Release** *(Serves as future anchor for Post-Release Campaign & Governance modules)*.

### `SCR-D05` — DM Session List
- **User Role:** Campaign DM.
- **Navigation Entry Point:** `View Session List` from `SCR-D01` or `SCR-D04`.
- **Purpose:** Provide simple Session Management so the DM can view the campaign's list of active and past Sessions while Campaign & Character State persist across sessions (Decision 101).
- **Main Content:** Chronological list of Sessions (`Session #`, optional label, `Active` / `Ended` status, start/end timestamps) + active session control.
- **Primary Actions:** `Start New Session` (if none active) or `End Active Session`.
- **Secondary Actions:** Return to `SCR-D01` / `SCR-D04`.
- **Important States:** Empty (`No sessions recorded yet` + `Start First Session` CTA), Active Session Pinned at Top, Ended List, Loading/Error.
- **Data Dependencies:** `sessions`, `campaigns`.
- **Related User Flows:** `UF-10`.
- **Classification:** **Core MVP — First Release** *(Detailed Session History, Official Session Notes, and Recaps remain Post-Release per Decisions 101 & 103)*.

---

## 5. Shared Contextual Bottom Sheets & Dialogs (`MOD-01` – `MOD-05`)

These lightweight overlays prevent unnecessary screen transitions during live tabletop play:

| ID | Name | Role | Entry Point | Purpose & MVP Scope |
|---|---|---|---|---|
| `MOD-01` | **DM HP & Death Saving Throws Sheet** | DM | Tap HP/Death Saves in `SCR-D01`, `D02`, `D03` | Rapid +/- HP delta, Temp HP update, manual overrides (no Rest workflows per Dec 99), and Death Save success/failure pips + final outcome authority (Dec 100). |
| `MOD-02` | **DM Status Effect Sheet** | DM | Tap Status Effects in `SCR-D01`, `D02`, `D03` | Add/remove **Standard D&D 2024 Condition** (15 SRD 5.2.1 items), **DM Custom Effect**, or **Cosmetic Effect** with source & turn/round/time duration (Dec 8). |
| `MOD-03` | **Condition / Effect & Item Detail Sheet** | Player & DM | Tap any condition badge or inventory item in `SCR-P01`–`P03` | Read-only inspection of condition description, category, source, remaining duration, or equipment/inventory item stats. *(Detailed layout specified in Phase 4 handoff.)* |
| `MOD-04` | **Initiative Entry Sheet** | Player & DM | `Enter Initiative` in `SCR-P03` / `SCR-D02` | Digital `d20 + modifier` roll (integrated with Initiative Tracker per Dec 96) or physical dice input. Player submits once (locked); DM can edit any entry and resolve ties (Dec 7). |
| `MOD-05` | **DM Manual Level Update Dialog** | DM | Tap character `LV` control (`SCR-D01` Expanded button / Mobile party-row action) | Manual update of Character Level in campaign (Dec 98; full XP/Milestone & level-up approval deferred to Post-Release). *(Detailed layout specified in Phase 4 handoff; add explicit Mobile `LV` trigger.)* |

---

## 6. Reserved Post-Release Modules (Not Implemented in Core MVP)

Per **Core MVP First** and **Phased / Modular UX**, the following approved capabilities are **excluded from the Core MVP Screen Inventory** and reserved for Post-Release UX phases:

- **Combat & Progression Extensions:** Complete Dice Roller & Roll History (Dec 9, 96); Full Hybrid Global→Campaign Inventory Approval Screens (Dec 4, 20, 97); XP/Milestone & Level-Up Approval Flows (Dec 5, 17, 98); Short/Long Rest Request & Recovery Review (Dec 6, 99); Resurrection Workflow (Dec 18, 100).
- **Dashboard & Privacy Extensions:** Character Dashboard Widget Layout Customizer & Granular Audience Pickers (Dec 22, 23, 104).
- **Session, Admin & Communication Extensions:** Detailed Session History & Statistics (Dec 11, 101); DM Official Session Notes & Visibility (Dec 12, 103); Campaign Activity Log (Dec 10, 102); Session Scheduling & Attendance (Dec 34–35); Session Recaps (Dec 36–37); Campaign Chat, Private DM Messages & Notification Settings (Dec 38–43); Pinned Announcements (Dec 46–47); Extended Member Profile (Dec 45); DM Ownership Transfer (Dec 28).
- **Exploration & Worldbuilding Extensions:** Campaign / World Reference Maps & Markers (Dec 15, 77–94 — *distinct from excluded Tactical VTT*); Quests (Dec 13); NPCs (Dec 14, 65–70); Locations & Discovery (Dec 71–76); Character Relationships (Dec 16); House Rules, Resource Library, World Timeline, Custom Calendar & Lore Editor (Dec 48–64).
