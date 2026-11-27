# D&D Campaign Companion — Core MVP User Flows

**Version:** 0.3 (Phase 3 UX Completeness & End-to-End Route Validation Complete)  
**Status:** Core MVP Flows Complete (`UF-01`–`UF-18` Covering All `18` Screens & `5` Modals · Ready for Phase 4 Handoff)  
**Primary Sources:** [`docs/product/approved-decisions.md`](../product/approved-decisions.md) · [`docs/product/mvp-requirements.md`](../product/mvp-requirements.md) · [`docs/design/design.md`](../design/design.md)  
**Related UX Docs:** [`docs/ux/information-architecture.md`](information-architecture.md) · [`docs/ux/screen-inventory.md`](screen-inventory.md)  

> **Scope Notice:** These flows cover **Core MVP — First Release** only (Decisions 1–94 and 96–104). Post-Release workflows (Complete Dice Roller, Hybrid Inventory approval/copy, XP/Level-Up approval, Short/Long Rest, Resurrection, Activity Log, Official DM Session Notes, Reference Maps, Quests, NPCs, Chat) are excluded from active Core MVP flows.

---

## High-Level Core Flow Overview

```mermaid
flowchart LR
    G01["SCR-G01 Auth"] --> G02["SCR-G02 Unified Home"]
    G02 --> G08["SCR-G08 Account Settings"]
    G08 -->|Sign Out| G01
    G02 --> G03["SCR-G03 Create Campaign"]
    G02 --> G04["SCR-G04 Join Campaign"]
    G02 --> G05["SCR-G05 Character Library"]
    G05 --> G07["SCR-G07 Global Detail"]
    G05 --> G06["SCR-G06 Create / Edit Wizard"]
    G07 --> G06
    G04 --> C01["SCR-C01 Select Character"]
    C01 -.-> G06
    G03 -->|Role = DM| D01["SCR-D01 DM Control Center"]
    G02 -->|Role = DM| D01
    C01 -->|Role = Player| P01["SCR-P01 Player Showcase"]
    G02 -->|Role = Player| P01
    D01 <--> D02["SCR-D02 DM Combat & Init"]
    D02 <--> D03["SCR-D03 Monster Management"]
    D01 <--> D04["SCR-D04 DM Campaign Settings"]
    D01 --> D05["SCR-D05 DM Session List"]
    D04 --> D05
    P01 --> P02["SCR-P02 Traditional Sheet"]
    P01 <--> P03["SCR-P03 Player Combat & Init"]
    P01 <--> P04["SCR-P04 Player Campaign Info"]
    P04 -->|Switch Hero| C01
```

> **Diagram Note (Phase 3 Complete — 27 Nov 2026):** All `18` Core MVP screens (`SCR-G01`–`G08`, `SCR-C01`, `SCR-P01`–`P04`, `SCR-D01`–`D05`) are mapped end-to-end above and detailed across `UF-01`–`UF-18` (with contextual sheets `MOD-01`–`MOD-05`), matching the FigCraft [`00A — User Flow & Navigation`](../design/system/user-flow-v0.4-figcraft.png) board.

---

## Global & Onboarding Flows

### UF-01 — Register / Login (`FR-01`)
- **Starting Point:** Unauthenticated app launch (`SCR-G01 Authentication`).
- **User Action:** User chooses Register (email, password, display name) or Login (credentials), or signs out from `SCR-G08 Account Settings`.
- **System Response:** Supabase Auth validates credentials/input, issues session token, creates/loads unified user profile, and routes to `SCR-G02 Unified Home / Campaign List`.
- **Success State:** User is authenticated and sees their unified Campaign List (displaying per-campaign `DM` or `Player` badges) and Character Library access.
- **Error / Edge Cases:**
  - Invalid email format, weak password, or wrong credentials → inline field errors + focus on first invalid field or error summary; password managers/paste permitted (`accessible-authentication`).
  - Network failure / timeout → clear non-blocking banner with `Retry`; never grant access to cached private campaign data without valid session.
  - Session expiry mid-use → prompt re-authentication while preserving unsaved local draft warning where applicable.
- **Role & Permission Constraints:** Accounts are role-agnostic; no global DM/Player selection exists at signup/login (Decision 1).

### UF-02 — Create Campaign (`FR-02`)
- **Starting Point:** `SCR-G02 Unified Home / Campaign List`.
- **User Action:** User taps `Create Campaign`, enters campaign name (and optional player capacity within system range) on `SCR-G03`, and submits.
- **System Response:** Backend creates campaign record (`Active` status), creates `campaign_members` row assigning the creator `role = DM`, generates a unique, random, hard-to-guess permanent reusable invite code, and enters `SCR-D01 DM Control Center`.
- **Success State:** Campaign is persisted; DM sees the new campaign, active status, and copyable invite code.
- **Error / Edge Cases:**
  - Empty/invalid campaign name or out-of-range capacity → inline validation error before submit.
  - Network failure → clear save-failed error with `Retry`; do not show campaign as created until backend confirms.
  - Regenerating/disabling code later (`SCR-D01`/`SCR-D04`) → confirmation dialog warning that the previous invite code is immediately invalidated (Decision 30).
- **Role & Permission Constraints:** Any authenticated user can create a campaign; only the creating DM (via backend RLS) receives DM management permissions on that campaign.

### UF-03 — Join Campaign (`FR-03`)
- **Starting Point:** `SCR-G02 Unified Home / Campaign List`.
- **User Action:** User taps `Join Campaign`, enters the invite code on `SCR-G04`, and submits.
- **System Response:** Backend validates invite code existence, checks that code is active, campaign is `Active` (not `Archived`/closed), capacity is not full, and user is not already a member. On pass, inserts `campaign_members` row (`role = Player`) and routes to `SCR-C01 Select Campaign Character`.
- **Success State:** User is added as a Player member of the campaign and proceeds to choose a character.
- **Error / Edge Cases:**
  - Invalid, disabled, or regenerated/expired code → clear error message without leaking private campaign details.
  - Campaign at max capacity → informative capacity-full message.
  - Already a member (as DM or Player) → prevents duplicate membership and offers direct navigation to the existing campaign.
  - Request manipulation with campaign ID alone → rejected by Supabase RLS (`FR-03` acceptance criteria).
- **Role & Permission Constraints:** Join via invite code assigns `Player` role only; user cannot elevate themselves to `DM`.

### UF-04 — Create Character (`FR-04`, `FR-05`, Decisions 19, 24, 97, 98)
- **Starting Point:** `SCR-G05 Character Library` (or triggered from `SCR-C01` when user has no characters).
- **User Action:** User taps `Create Character` (`SCR-G06`), progresses through guided step-by-step sections (Identity: name, species, class, level; Ability Scores/Combat basics; basic Equipment/Inventory list; simple preset Avatar & cosmetics), optionally skips non-required steps or taps `Save Draft`, and submits on completion.
- **System Response:** Validates required SRD 5.2.1 baseline fields; saves reusable `Character Profile` (with `draft` or `complete` status) to backend; returns to `SCR-G05` or `SCR-G07 Global Character Detail`.
- **Success State:** Character appears in the user's global `Character Library` and is reusable across multiple campaigns without duplication.
- **Error / Edge Cases:**
  - Missing required fields on final submit → highlights incomplete steps/fields clearly without wiping entered data.
  - Back navigation mid-wizard → prompts `Save Draft` / `Discard` confirmation so progress is not lost.
  - Network failure on save → retains local form state, shows explicit `Unsaved / Save Failed` indicator with `Retry`.
- **Role & Permission Constraints:** Only the character owner can create, edit, or delete their global `Character Profile`; DMs can never modify a Player's global `Character Profile` (Decision 2).

### UF-05 — Select Character for Campaign (`FR-04`, `FR-05`, Decisions 25, 26)
- **Starting Point:** `SCR-C01 Select Campaign Character` (reached after `UF-03 Join Campaign` or via `Switch Character` in `SCR-P04`).
- **User Action:** Player selects an eligible completed character from their global `Character Library` (or creates one via `UF-04`), and confirms assignment to the campaign.
- **System Response:** Backend links the `Character Profile` to the campaign and initializes an isolated `Campaign Character State` record (HP, Temp HP, Death Saving Throws, Campaign Level, Conditions, basic campaign inventory/equipment copy/view, Private Character Notes). Routes to `SCR-P01 Player Character Dashboard`.
- **Success State:** Character is active in the campaign; state changes in Campaign A never affect Campaign B or the base `Character Profile`.
- **Error / Edge Cases:**
  - User tries to select an incomplete `Draft` character → clearly indicates required fields must be completed first.
  - User has 0 characters → purposeful empty state with primary CTA `Create Character`.
  - Removing character from campaign (`SCR-P04`) → protective confirmation explaining campaign state isolation; global character remains intact in `SCR-G05` (Decision 26).
- **Role & Permission Constraints:** Player may only assign characters they own; DM cannot assign or overwrite a Player's global character ownership.

---

## Player Campaign Flows

### UF-06 — View Player Character Dashboard (`SCR-P01`, Decisions 19, 21, 100, 104)
- **Starting Point:** Selecting a Player-role campaign from `SCR-G02` or completing `UF-05`.
- **User Action:** Player views `SCR-P01` and scrolls vertically through character information.
- **System Response:** Renders Upper Showcase (~35% adaptive height) with basic preset avatar, Name/Species/Class/Level, Current/Max HP, Temp HP (when > 0), AC, active Condition badges, and contextual Death Saving Throws (only when HP = 0 or active death saves exist). As the Player scrolls upward, the single coordinated scroll smoothly collapses the stage into a **Sticky Combat Vitals Bar** (mini-avatar, Name/Level, HP, AC, active conditions). On Medium/Expanded screens, Showcase stays pinned on the left pane and info on the right pane.
- **Success State:** Player sees character identity and critical combat vitals at all times without spreadsheet clutter or layout customization noise.
- **Error / Edge Cases:**
  - Player has not selected a character yet → prompts `SCR-C01 Select Campaign Character`.
  - Campaign is `Archived` (`UX-03`) → renders a clear read-only campaign banner across Player views while preserving read-only access to historical character state and Player's own `Private Character Notes` (still inaccessible to DM).
  - Sync disconnect → displays non-blocking offline/reconnecting indicator without hiding already loaded state.
- **Role & Permission Constraints:** HP, Temp HP, Level, and Status Effects display as read-only synced values controlled by DM; tapping a condition opens read-only detail (`MOD-03`).

### UF-07 — Navigate Character Information (`SCR-P01`, Decisions 97, 103, 104)
- **Starting Point:** Lower Information Area of `SCR-P01`.
- **User Action:** Player taps categories in the `M3 SecondaryTabRow` (`Overview`, `Stats`, `Equipment & Inventory`, `Features & Spells`, `Notes (Private)`), inspects items/conditions (`MOD-03`), writes/edits `Private Character Notes`, or toggles simple `Public/Private` visibility on permitted additional info.
- **System Response:** Switches lower panel content smoothly without resetting scroll or introducing a second bottom navigation bar. Persists `Private Character Notes` and allowed visibility preferences to backend.
- **Success State:** Player easily finds stats, basic campaign inventory/equipment, features/spells, and private notes.
- **Error / Edge Cases:**
  - Empty spells (e.g., non-caster Fighter) or empty inventory → clean contextual empty state rather than broken UI.
  - Failed note save → keeps unsaved text in editor, shows `Failed to save` with `Retry` (never fakes saved state).
- **Role & Permission Constraints:** `Private Character Notes` are encrypted/protected via RLS so **only the authoring Player** can read or write them—**never visible to the DM or other Players** (Decision 103). Optional Public/Private visibility toggles hide non-basic sections from other Players while preserving DM operational access (Decision 104).

### UF-08 — View Traditional Character Sheet (`SCR-P02`, Decision 21)
- **Starting Point:** `SCR-P01` (`Overview` or `Stats` tab action: `Open Traditional Sheet`).
- **User Action:** Player taps `Traditional Sheet` to view the full D&D 2024 structured sheet, then navigates back when done.
- **System Response:** Opens `SCR-P02` bound to the **exact same live `Character Profile` + `Campaign Character State` data source** (read-only synced for DM-controlled fields).
- **Success State:** Player inspects complete traditional mechanics (full ability/skill matrix, saving throws, proficiencies, attacks, spells, equipment) with zero data drift from `SCR-P01`.
- **Error / Edge Cases:**
  - Live DM HP/condition update arrives while viewing `SCR-P02` → updates reactively via `StateFlow` + Supabase Realtime.
- **Role & Permission Constraints:** Same campaign read/write rules as `SCR-P01`; no DM-only fields exposed.

### UF-09 — Player Initiative Input (`SCR-P03`, `MOD-04`, Decisions 7, 96)
- **Starting Point:** `SCR-P03 Player Combat & Initiative View` during an encounter where the character is added or prompted for initiative.
- **User Action:** Player opens `Enter Initiative` (`MOD-04`) and chooses either **Roll Digital (`d20 + modifier`)** (integrated with Initiative Tracker) or **Enter Physical Dice Result**, then confirms.
- **System Response:** Immediately records and persists the Player's initiative value to backend without waiting for DM approval, updates the sorted `Initiative Tracker` in real time, and locks the Player's entry from further Player edits.
- **Success State:** Player's initiative appears in the sorted turn list on both Player and DM devices immediately.
- **Error / Edge Cases:**
  - Non-numeric or out-of-bounds physical dice input → inline validation error.
  - Player realizes they mis-typed physical dice → UI clearly informs *"Submitted — ask your DM to adjust if needed"* (enforced by RLS so Player cannot re-edit).
  - Network failure on submit → shows error with `Retry`; does not lock input until backend confirms persistence.
- **Role & Permission Constraints:** Player can submit once per initiative prompt for their own active character; only DM can edit recorded scores or resolve ties.

---

## DM Campaign Flows

### UF-10 — DM Start / End Session (`FR-02`, `FR-06`, Decision 101)
- **Starting Point:** `SCR-D01 DM Control Center` (or `SCR-D05 DM Session List`).
- **User Action:** DM taps `Start Session` (optional session title/label) when starting tabletop play, and taps `End Session` when wrapping up; DM may also open `SCR-D05` to view the campaign's Session list.
- **System Response:** Backend creates/updates Session record (`Active` / `Ended` with timestamps), broadcasts session status change via Realtime (`Session Live` / `No Active Session`), and preserves all Campaign and Character State across sessions.
- **Success State:** Session lifecycle is recorded; campaign & character state persist seamlessly across sessions.
- **Error / Edge Cases:**
  - Trying to start a second simultaneous active session → prevented cleanly or prompts to end current active session first.
  - Ending a session while an encounter is mid-turn → confirmation dialog noting encounter/HP state remains saved.
- **Role & Permission Constraints:** Strictly DM-only (backend RLS rejects Player requests); detailed Session History, recaps, and official DM notes remain Post-Release.

### UF-11 — DM Combat Management (`SCR-D02`, Decisions 7, 96)
- **Starting Point:** `SCR-D02 DM Combat & Initiative Tracker`.
- **User Action:** DM adds party characters and monster instances (`SCR-D03`) to the encounter, triggers/enters initiative (`MOD-04`) for monsters/NPCs or missing players, overrides scores or resolves ties manually if needed, and taps `Next Turn` to step through turns and rounds.
- **System Response:** Backend persists encounter participants, sorted order, active turn index, round count, and ticks turn/round-based status effect durations (surfacing expiration reminders near end). Syncs turn order in real time to all authorized campaign members.
- **Success State:** Turn order advances cleanly, active combatant is unmistakably highlighted on DM and Player screens, and duration reminders fire on schedule.
- **Error / Edge Cases:**
  - Tie between combatants → DM drags/uses reorder buttons (with accessible up/down button alternatives!) to break tie manually.
  - Adding a late participant mid-combat → inserts cleanly into sorted initiative without resetting current round/HP.
  - Network disconnect → DM sees clear unsaved/sync error and retry before assuming Players see the new turn.
- **Role & Permission Constraints:** DM-only for encounter setup, turn advance, score overrides, and tie resolution. Encounter preparation and combat setup remain available even when `No Active Session` is active (`UX-02`).

### UF-12 — DM Update HP (`FR-07`, `MOD-01`, Decisions 2, 99)
- **Starting Point:** `SCR-D01` Party Overview or `SCR-D02` Initiative Tracker.
- **User Action:** DM taps a character or monster instance's HP control to open `MOD-01 DM HP & Death Saving Throws Sheet`, enters damage (`-X`), healing (`+X`), or Temp HP adjustment (since Rest workflows are Post-Release), and confirms.
- **System Response:** Validates HP (`Max HP > 0`, `0 <= Current HP <= Max HP` in normal validation unless DM intentionally overrides, `Temp HP >= 0`), updates isolated `Campaign Character State` (or Monster Instance), and broadcasts real-time update to authorized devices.
- **Success State:** Updated HP / Temp HP renders immediately on DM and Player devices without touching global `Character Profile` or other campaigns.
- **Error / Edge Cases:**
  - Damage exceeds Temp HP + Current HP → Temp HP absorbs first (per D&D rules) or follows explicit manual adjustment, clamping Current HP at `0` and prompting contextual Death Saving Throws for Player characters.
  - Invalid negative Max HP or malformed input → rejected with clear inline message.
- **Role & Permission Constraints:** Strictly DM-only; Players can only view real-time HP changes.

### UF-13 — Death Saving Throws (`FR-07`, `MOD-01`, Decision 100)
- **Starting Point:** Triggered contextually when a character reaches `0 HP` (or active Death Saving Throws exist) in `SCR-D01`/`SCR-D02`/`SCR-P01`.
- **User Action:** DM records/updates Death Save successes (`0–3`) and failures (`0–3`) via `MOD-01` (or confirms death/stabilization outcome); Player views synced progress contextually in `SCR-P01` Showcase & `SCR-P03`.
- **System Response:** Stores and synchronizes Death Saving Throw counts on `Campaign Character State`; highlights `Stabilized` (3 successes) or `0 HP / Critical` / `Dead` outcome subject to DM final authority over death-related narrative consequences.
- **Success State:** Death Saving Throw state is accurately tracked and synced during combat, and automatically clears/hides from the Showcase spotlight once HP rises above `0` and saves reset.
- **Error / Edge Cases:**
  - Character receives healing while making Death Saves → Current HP becomes `> 0`, Death Save counters reset cleanly and contextual Death Save block hides from Showcase.
  - Accidental tap → DM can adjust/reset Death Save pips directly.
- **Role & Permission Constraints:** **DM-only input via `MOD-01`** (Owner-confirmed under Decision 100): Players roll physical dice at the table and view real-time synced Death Saving Throws without direct write access; DM holds operational control and final authority over death outcomes, while Resurrection tracking/workflows remain Post-Release.

### UF-14 — DM Manage Monsters (`FR-08`, `MOD-01`, `MOD-02`, Decision 3)
- **Starting Point:** `SCR-D03 DM Monster Management & Statblock`.
- **User Action:** DM searches/browses SRD 5.2.1 (or DM custom) monster list, opens a monster statblock, adds one or more **Monster Instances** (e.g., *Goblin 1*, *Goblin 2*) to the active encounter, and toggles **per-field Player visibility** (`Name/Appearance`, `HP/Health`, `AC`, `Abilities`, `Weaknesses/Resistances`).
- **System Response:** Creates isolated `encounter_monster` instance rows (never mutating the source monster catalog), persists per-field visibility flags, and pushes only authorized visible fields to Player devices via Realtime.
- **Success State:** DM manages full monster HP, AC, and actions during combat while Players only see fields the DM explicitly revealed.
- **Error / Edge Cases:**
  - DM hides Monster Name/HP before reveal → Player `SCR-P03` shows masked label (e.g., *"Unknown Enemy"*) without leaking HP/AC/abilities in payload.
  - Modifying instance HP/conditions → source monster template remains untouched.
- **Role & Permission Constraints:** Only DM can view full unshared monster statblocks, add/remove instances, and toggle per-field visibility; backend RLS strips hidden fields from Player queries. Monster management and encounter preparation remain available outside an active Session (`UX-02`).

### UF-15 — DM Manage Status Effects (`FR-10`, `MOD-02`, Decision 8)
- **Starting Point:** `SCR-D01`, `SCR-D02`, or `SCR-D03` → tap entity's Status Effects → opens `MOD-02 DM Status Effect Sheet`.
- **User Action:** DM selects effect category (**Standard D&D 2024 Condition** from SRD 5.2.1 list, **DM Custom Effect**, or **Cosmetic Effect**), sets source, optional duration (`turns`, `rounds`, or `time-based`), and applies (or removes an active effect).
- **System Response:** Stores structured effect metadata (`category`, `source`, `duration`, `applicationTime`, `appliedBy`, `expirationStatus`) on the target's `Campaign Character State` or Monster Instance—**without** silently mutating HP/stats from name alone—and syncs to authorized devices.
- **Success State:** Effect badge renders distinctly by category on DM and Player screens; duration ticks during combat turns and surfaces expiration reminders when near end.
- **Error / Edge Cases:**
  - Custom effect created by DM (e.g., *"Burning"*) → tagged clearly as `Custom Effect` with explicit DM notes/rules, never altering numeric stats automatically.
  - Expired duration → prompts DM reminder to confirm removal or extend rather than silently vanishing if DM needs manual override.
- **Role & Permission Constraints:** DM-only for adding, editing, and removing effects; Players can inspect effect descriptions/durations (`MOD-03`).

### UF-16 — Player View Real-Time Updates (`FR-11`)
- **Starting Point:** Player has `SCR-P01`, `SCR-P02`, or `SCR-P03` open during a live tabletop session.
- **User Action:** Passive observation during play (plus manual pull/tap `Reconnect / Refresh` if network dropped).
- **System Response:** Supabase Realtime pushes authorized changes (HP, Temp HP, Death Saving Throws, Status Effects, Manual Level update, Initiative turn advance, Monster visibility updates, Session Live state) → Repository updates `StateFlow` → Compose UI updates reactively without manual refresh.
- **Success State:** Player's device stays synchronized (`p95 < 1s` target under stable network) with DM changes.
- **Error / Edge Cases:**
  - Network drop / WebSocket disconnect → displays persistent, non-blocking `Offline / Reconnecting` status banner; marks stale data timestamp.
  - Network recovers → automatically re-fetches authoritative backend state (`FR-11.6`) and clears banner once synced.
  - Unauthorized campaign channel subscription attempt → blocked by Supabase Realtime RLS authorization.
- **Role & Permission Constraints:** Online-first only (no offline write queue or silent conflict resolution claimed); Players only receive updates belonging to campaigns they are active members of, excluding DM-only monster fields and other Players' Private Character Notes.

### UF-17 — DM Campaign Governance, Invite Code & Lifecycle (`FR-02`, `FR-06`, Decisions 27, 30, 31, 32, 33, `SCR-D04`, `SCR-P04`)
- **Starting Point:** `SCR-D04 DM Campaign Settings, Members & Lifecycle` (or Player membership actions on `SCR-P04`).
- **User Action:**
  - **DM:** Copies, disables, or confirms regenerating the permanent Invite Code; adjusts Campaign Name or configurable seat capacity (cannot lower below current member count); removes a Player member (confirming campaign history retention per Decision 27); or archives / guards deletion of the campaign (`Active` / `Archived`).
  - **Player (`SCR-P04`):** Inspects Session & Member Directory, switches/removes active character (`SCR-C01`), or confirms leaving the campaign (retaining global `Character Profile`).
- **System Response:** Persists membership/lifecycle/invite updates to backend and notifies affected members cleanly (`Archived` switches Player views to read-only while preserving Private Notes per `UX-03`).
- **Error / Edge Cases:**
  - Lowering capacity below active member count → blocked inline before submit.
  - Regenerating invite code / removing member / archiving / deleting room → requires explicit confirmation dialog explaining irreversible or immediate effects.
- **Role & Permission Constraints:** DM-only for settings, code lifecycle, member removal, and archiving/deleting; DM cannot edit a Player's global `Character Profile` or remove themselves without governance safeguards (DM ownership transfer remains Post-Release per Decision 28).

### UF-18 — DM Manual Character Level Update (`FR-06.4`, Decision 98, `MOD-05`)
- **Starting Point:** `SCR-D01 DM Control Center` (Expanded `[LV]` button or Mobile party-row Level trigger → opens `MOD-05 DM Manual Level Update Dialog`).
- **User Action:** DM adjusts a Player character's Campaign Level (`1–20` D&D range) manually and confirms.
- **System Response:** Updates `Campaign Character State` Level in backend without overwriting the Player's global `Character Profile` base Level (Decision 2 & 98), and broadcasts the updated Level to `SCR-P01`, `SCR-P02`, and `SCR-P03` via Realtime.
- **Error / Edge Cases:**
  - Out-of-bounds value (`< 1` or `> 20`) → inline validation message.
  - Network failure → clear error state with `Retry`; Level does not appear synced until persisted.
- **Role & Permission Constraints:** Strictly DM-only (`FR-06.4`); full XP/Milestone tracking and automated level-up approval workflows remain Post-Release (Decision 98).

---

## Phase 3 UX Completeness & Edge-State Verification Summary

- **End-to-End Traceability (`FR-01`–`FR-11` → `SCR-*` & `UF-*`):** All `11` functional requirement groups map cleanly across all `18` screens (`SCR-G01`–`G08`, `SCR-C01`, `SCR-P01`–`P04`, `SCR-D01`–`D05`) and `5` contextual overlays (`MOD-01`–`MOD-05`) across `UF-01`–`UF-18`.
- **Phase 4 / UI State Gaps Queued for Compose Handoff Specs:**
  1. Add an explicit tappable **Level** entry point on **`SCR-D01` Mobile** party rows (matching `[LV]` on Expanded) plus full visual/dialog specs for **`MOD-03`** and **`MOD-05`**, **`SCR-D03` `+ Custom Monster`** form sheet, and **`SCR-D02` `+ Add Participant`** picker sheet.
  2. Specify empty/error UI states for screens currently represented by populated/happy states in FigCraft (`SCR-G01` auth error summary, `SCR-G02` empty campaigns, `SCR-C01` 0-character state, `SCR-D01` empty party waiting room, `SCR-D02`/`P03` no-active-encounter state, `SCR-D05` empty session list).
- **Owner-Confirmed Phase 3 UX Decisions (27 Nov 2026):**
  1. **Death Saving Throws Ownership (Decision 100 / `UF-13`):** Confirmed **DM-only input via `MOD-01`** (Players view synced state in real time).
  2. **Campaign Statuses in Core MVP (Decision 32 / `SCR-G02`, `P04`, `D04`):** Confirmed **Core MVP `Active` & `Archived` only** (`Paused` and `Completed` deferred out of Core MVP).
