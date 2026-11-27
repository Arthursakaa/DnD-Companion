# D&D Campaign Companion — Information Architecture

**Version:** 0.3 (Phase 3 UX Completeness Validated; 27 Nov 2026)  
**Status:** Core MVP IA Verified (`UX-01`–`UX-03`) & Aligned with FigCraft `v0.4` — Ready for Phase 4 Design-to-Code Handoff  
**Primary Sources:** [`docs/product/approved-decisions.md`](../product/approved-decisions.md) · [`docs/product/mvp-requirements.md`](../product/mvp-requirements.md) · [`docs/design/design.md`](../design/design.md)  
**Related UX Docs:** [`docs/ux/user-flows.md`](user-flows.md) · [`docs/ux/screen-inventory.md`](screen-inventory.md)  

> **Review Gate Notice:** This Information Architecture precedes low-fidelity wireframes. It follows **Core MVP First** (only Core MVP destinations appear as active MVP navigation) and **Phased / Modular UX** (the overall hierarchy accommodates all approved Post-Release modules without structural rework). **UX-01, UX-02, and UX-03** below resolve the initial IA questions without modifying approved product decisions (Decisions 1–94 and 96–104).

---

## Approved UX Decisions (`UX-01` – `UX-03`)

- **UX-01 — Player Combat Navigation:** `Combat` is a top-level destination in the Player Campaign Shell (`Character`, `Combat`, `Campaign`).
- **UX-02 — DM Encounter Preparation:** The DM can prepare and manage monsters and encounters even when no Session is active (`No Active Session` state).
- **UX-03 — Archived Campaign Access:** Players can open `Archived` campaigns in read-only mode. Players retain access to their own `Private Character Notes`; these notes remain strictly inaccessible to the DM.

---

## 1. IA Goals and Principles

1. **Unified Account Entry, Per-Campaign Role Branching (Decision 1):** Every user authenticates into one account and lands on a unified **Home / Campaign List**. There are no separate global DM or Player account types or split post-login home screens; role-specific workspaces activate only after entering a campaign.
2. **Core MVP First Without Dead UI:** Active MVP navigation contains strictly Core MVP destinations. Approved Post-Release modules (Maps, Quests, NPCs, Chat, Worldbuilding, Full Dice Roller, Rest, etc.) are structurally mapped in the architecture so they slot in cleanly later, **without** showing empty tabs, locked placeholders, or "Coming Soon" clutter in Core MVP.
3. **Strict Data & Context Separation:**
   - **Global Context** owns reusable `Character Profile` records (`Character Library` / `Create Character`) and account settings.
   - **Campaign Context** owns isolated `Campaign Character State`, `Session` state, encounters, monsters, and combat synchronization.
4. **Role-Tailored Mental Models:**
   - **Player Mental Model:** *"My character at the table"* → Character Showcase Dashboard first, backed by Combat/Initiative and Campaign/Session context.
   - **DM Mental Model:** *"My party, active session, and combat controls"* → DM Control Center first, backed by Combat & Initiative, Monsters, and Campaign Administration.
5. **Three-Tap Reachability:** Every core tabletop task (checking HP/AC, entering initiative, advancing a turn, updating monster visibility, checking Private Notes) must be reachable within 1–3 taps from the user's active hub.
6. **Material Design 3 Structural Discipline:** Top-level destinations (`3–4` items) live in an adaptive `NavigationBar` (Compact) / `NavigationRail` (Medium/Expanded); intra-screen peer categories (such as Player Character Information) use an `M3 SecondaryTabRow` rather than a second bottom bar.

---

## 2. Global vs. Campaign-Level Navigation

The application is partitioned into two explicit structural tiers with an unambiguous context switch between them:

### Tier 1 — Global / Account Level (Role-Agnostic)
Accessible immediately after authentication (`SCR-G01`):
- **Home / Campaign List (`SCR-G02`):** Primary landing destination. Lists all campaigns the user owns (`DM` badge) or joined (`Player` badge), showing campaign status (`Active` / `Archived`), active session badge (`Session Live`), and quick entry points to **Create Campaign (`SCR-G03`)** and **Join Campaign (`SCR-G04`)**.
- **Character Library (`SCR-G05`):** Global collection of the user's reusable `Character Profile` records (including unfinished drafts), leading to **Create / Edit Character (`SCR-G06`)** and **Global Character Detail (`SCR-G07`)**.
- **Account Settings (`SCR-G08`):** Utility destination reached from the Top App Bar profile/settings action on Global Home (theme preference, SRD 5.2.1 attribution, sign-out).

### Tier 2 — Campaign Level (Role-Scoped Context)
Selecting a campaign from `SCR-G02` (or completing `Create Campaign` / `Join Campaign`) enters a **Campaign Shell** scoped strictly by the user's membership role in that campaign:
- **Context Exit:** A clear back/switch-campaign affordance in the Top App Bar returns the user cleanly from Campaign Context to Global Home (`SCR-G02`), preventing confusion when a user is DM in Campaign A and Player in Campaign B.
- **Branch A — Player Campaign Shell (`SCR-P01`–`SCR-P04`):** Emphasizes the Player's Showcase Dashboard, live combat/initiative participation, and campaign membership context.
- **Branch B — DM Campaign Shell (`SCR-D01`–`SCR-D05`):** Emphasizes party oversight, session control, initiative & combat execution, monster visibility management, and campaign governance.

---

## 3. Player and DM Navigation Hierarchy

### 3.1 Global Navigation (Compact vs. Medium/Expanded)
- **Compact (`< 600dp`):** 2-destination Bottom Navigation Bar (`Campaigns`, `Characters`) + Top App Bar utility icon for `Account Settings`, with contextual FAB/primary actions for `Create / Join Campaign` and `Create Character`.
- **Medium / Expanded (`>= 600dp`):** Transitions cleanly to a `NavigationRail` preserving identical destination order (`Campaigns`, `Characters`, plus `Settings` in rail footer).

### 3.2 Campaign Navigation — Player Role (Core MVP: 3 Top-Level Destinations — UX-01)
1. **`Character` (`SCR-P01` — Primary Landing):**
   - Upper Character Showcase (adaptive open full-body figure ~170–200dp per `design.md` `v0.4` §4.2, collapsing to Sticky Combat Vitals Bar).
   - Lower Information Area via `M3 SecondaryTabRow`: `Overview` · `Stats` · `Equipment & Inventory` · `Features & Spells` · `Notes (Private)`.
   - Direct bridge from `Overview` / `Stats` to **Traditional D&D 2024 Character Sheet (`SCR-P02`)**.
   - *(Edge case: If a Player joins a campaign without yet assigning a character, `SCR-P01` guides directly to `SCR-C01 Select Campaign Character`.)*
2. **`Combat` (`SCR-P03` — Top-Level Destination per UX-01):**
   - Live Initiative Tracker (current round, active turn highlight, allies + DM-shared monster fields), Player digital `d20 + modifier` or physical dice Initiative input (`MOD-04`), and synced vital/condition status.
3. **`Campaign` (`SCR-P04`):**
   - Campaign overview, `Session Live` / `No Active Session` / `Archived (Read-Only)` status indicator, basic Member Directory (name, avatar, role), switch/remove character (`SCR-C01`), and Leave Campaign.
   - *Modular Expansion Hub:* In Post-Release phases, `Campaign` (or a dedicated 4th top-level `Explore` / `Party` destination) hosts Maps, Quests, NPCs, Worldbuilding, Chat, Scheduling, Recaps, and Activity Log.

### 3.3 Campaign Navigation — DM Role (Core MVP: 4 Top-Level Destinations)
1. **`Control` (`SCR-D01` — Primary Landing: DM Control Center):**
   - Active Session banner (`Start Session` / `End Session` + link to `SCR-D05 Session List`), permanent Invite Code card (Copy, Disable, Regenerate), and Party Overview cards with fast triggers to adjust HP/Death Saves (`MOD-01`), Status Effects (`MOD-02`), and Manual Level (`MOD-05`).
2. **`Combat` (`SCR-D02` — Initiative Tracker & Active Encounter):**
   - Vertical turn stream, Round counter, `Next Turn`, add/remove participants, real-time Player initiative submissions + DM override/tie-resolution (`MOD-04`), and rapid HP/Death Saves/Status Effect sheets (`MOD-01`, `MOD-02`). Available both during an active Session and for pre-session prep (`UX-02`).
3. **`Monsters` (`SCR-D03` — Monster Management):**
   - SRD 5.2.1 & custom monster catalog, full DM statblock inspection, adding isolated Monster Instances to encounter, and **per-field Player visibility controls**. Available even when no Session is active (`UX-02`).
4. **`Campaign` (`SCR-D04` — Campaign Settings, Members & Lifecycle):**
   - Member Directory & Remove Member (preserving history), campaign name & configurable capacity, `Active` / `Archived` lifecycle & delete protection, and link to `SCR-D05 Session List`.
   - *Modular Expansion Hub:* In Post-Release phases, a 5th top-level destination (`World` / `Tools`) or structured sub-sections inside `Campaign` host Reference Maps, Quests, NPCs, Worldbuilding, Timeline/Calendar, Official Session Notes, House Rules, Announcements, and Activity Log.

---

## 4. Sitemap and Hierarchy Diagram

```mermaid
flowchart TD
    Auth["SCR-G01 Authentication (Register / Login)"] --> Home["SCR-G02 Unified Home / Campaign List"]

    subgraph Global["Tier 1: Global / Account Context (Role-Agnostic)"]
        Home --> CreateCamp["SCR-G03 Create Campaign"]
        Home --> JoinCamp["SCR-G04 Join Campaign (Invite Code)"]
        Home --> CharLib["SCR-G05 Character Library"]
        Home --> Settings["SCR-G08 Account Settings"]
        CharLib --> CreateChar["SCR-G06 Create / Edit Character (Guided)"]
        CharLib --> GlobalChar["SCR-G07 Global Character Detail"]
        GlobalChar --> CreateChar
        JoinCamp --> PickChar["SCR-C01 Select Campaign Character"]
        PickChar -.-> CreateChar
    end

    CreateCamp -->|Role = DM| DMControl
    Home -->|Selected Campaign: Role = DM| DMControl
    PickChar -->|Role = Player| PlayerDash
    Home -->|Selected Campaign: Role = Player| PlayerDash

    subgraph DM["Tier 2A: DM Campaign Shell (Per-Campaign Role = DM)"]
        DMControl["SCR-D01 DM Control Center"]
        DMCombat["SCR-D02 DM Combat & Initiative Tracker"]
        DMMonsters["SCR-D03 DM Monster Management"]
        DMCampaign["SCR-D04 DM Campaign Settings & Members"]
        DMSessions["SCR-D05 DM Session List"]
        DMControl --> DMSessions
        DMCampaign --> DMSessions
        DMControl <--> DMCombat
        DMCombat <--> DMMonsters
        DMControl <--> DMCampaign
    end

    subgraph Player["Tier 2B: Player Campaign Shell (Per-Campaign Role = Player)"]
        PlayerDash["SCR-P01 Player Character Dashboard (Showcase)"]
        PlayerSheet["SCR-P02 Traditional D&D 2024 Sheet"]
        PlayerCombat["SCR-P03 Player Combat & Initiative View"]
        PlayerCamp["SCR-P04 Player Campaign Info & Session"]
        PlayerDash --> PlayerSheet
        PlayerCamp --> PickChar
        PlayerDash <--> PlayerCombat
        PlayerCombat <--> PlayerCamp
    end

    subgraph PostRelease["Reserved Post-Release Hubs (Not Active in Core MVP)"]
        PRModules["Post-Release Modules (Maps, Quests, NPCs, Lore, Timeline, Chat, Full Dice Roller, Rest, Hybrid Inventory, Activity Log, Official Notes, Recaps, Scheduling)"]
    end

    DMCampaign -.->|Future Expansion| PRModules
    PlayerCamp -.->|Future Expansion| PRModules
```

---

## 5. Role and Permission Boundaries

All structural separation reflects backend Row Level Security (RLS) rules—navigation hides unauthorized controls, while Supabase RLS enforces authority on every read/write:

| Domain / Surface | Global Owner (User) | Campaign Player | Campaign DM |
|---|---|---|---|
| **Global `Character Profile` (`SCR-G05`–`G07`)** | Full CRUD (soft-delete/archive if tied to active history) | Read / edit own profile only (isolated from campaign HP) | **No edit access** to Player's global `Character Profile` |
| **Private Character Notes (`SCR-P01` Notes Tab)** | Author-only within campaign character state | Full CRUD on own notes | **Strictly invisible & inaccessible** (never shown to DM) |
| **HP, Temp HP, Status Effects, Manual Level** | N/A outside campaign | Read-only real-time view | Full operational control in campaign |
| **Death Saving Throws** | N/A outside campaign | View real-time synced state only (rolls physical d20 at table; no Player direct write) | **DM-only input via `MOD-01`** & final authority over death outcomes (Owner-confirmed under Decision 100) |
| **Initiative Tracker (`SCR-P03` / `SCR-D02`)** | N/A | Submit digital `d20 + mod` or physical result once (cannot re-edit) | Full management, overrides, tie-breaking, round/turn advance |
| **Monster Catalog & Instances (`SCR-D03`)** | N/A | Sees **only** DM-shared fields on encounter instances | Full statblock view + per-field Player visibility controls |
| **Sessions & Invite Code (`SCR-D01`, `D04`, `D05`)** | View own campaign list | View active Session status & Member Directory | Start/End Session, view Session list, disable/regenerate invite code, manage members/lifecycle |
| **Campaign Lifecycle & Archived Access (`SCR-G02`, `P01`–`P04`, `D04`)** | View own campaign list (Active & Archived) | Read-only access to `Archived` campaigns; retains access to own `Private Character Notes` (`UX-03`) | Manage `Active`/`Archived` status & view archived campaign history (`UX-03`) |

---

## 6. Core MVP Navigation Patterns

| Navigation Type | Component / Mechanism | Where Used | Behavior |
|---|---|---|---|
| **Primary Global Nav** | M3 `NavigationBar` (Compact) / `NavigationRail` (Medium+) | `SCR-G02`, `SCR-G05` | Switches cleanly between `Campaigns` and `Characters`. |
| **Primary Campaign Nav** | M3 `NavigationBar` / `NavigationRail` (`NavigationSuiteScaffold`) | Player Shell (`3` tabs) / DM Shell (`4` tabs) | Role-scoped top-level destinations inside a selected campaign. |
| **Secondary Intra-Screen Nav** | M3 `SecondaryTabRow` (scrollable if needed) | `SCR-P01` Lower Info Area (`Overview`, `Stats`, `Equipment & Inventory`, `Features & Spells`, `Notes (Private)`) | Switches lower character panel content without creating a second bottom bar. |
| **Utility Nav** | Top App Bar icons / overflow menu | Global Home (`Settings`), Campaign Shell (`Switch/Exit Campaign`, `Sync Indicator`) | Keeps account/exit actions consistent and separated from primary CTAs. |
| **Contextual Actions & Edits** | Modal `BottomSheet` & `AlertDialog` | `MOD-01`–`MOD-05` (HP, Status, Detail Inspection, Initiative Input, Manual Level) | Avoids unnecessary full-screen page pushes during fast tabletop combat. |
| **Guided Multi-Step Flow** | Top-progress stepper + `Back` / `Save Draft` | `SCR-G06` Create / Edit Character | Protects against accidental loss with draft save and confirmation on exit. |

---

## 7. Post-Release Expansion Points (Phased / Modular UX)

To preserve **Core MVP First** while keeping the IA future-proof, all approved Post-Release modules map cleanly to designated expansion anchors without altering Core MVP's top-level hierarchy:

| Approved Post-Release Module | Decision Ref | Future IA Attachment Point | Core MVP Status |
|---|---|---|---|
| **Complete Dice Roller & Roll History** | Dec 9, **96** | Top App Bar quick-dice utility sheet (Global/Campaign) + Roll History sub-view | **Deferred** (only digital `d20 + mod` inside Initiative Tracker) |
| **Full Hybrid Inventory Approval/Copy** | Dec 4, 20, **97** | `SCR-C01` admission step + `SCR-P01` Equipment tab + `SCR-D01` DM item approval queue | **Deferred** (Core MVP shows basic extensible inventory list) |
| **XP / Milestone & Level-Up Approval** | Dec 5, 17, **98** | `SCR-D01` Party progression + `SCR-P01` Level-up request flow | **Deferred** (Core MVP has manual DM Level update) |
| **Short Rest & Long Rest Workflows** | Dec 6, **99** | `SCR-P01` `Request Rest` action + `SCR-D01` Rest recovery review sheet | **Deferred** (DM updates HP/status manually) |
| **Resurrection Tracking** | Dec 18, **100** | `SCR-D01` / `SCR-P01` character history & status sub-flow | **Deferred** (Death Saving Throws are in Core MVP) |
| **Detailed Session History, Official Notes & Recaps** | Dec 11, 12, 36–37, **101**, **103** | Expands `SCR-D05` Session List into detailed session records + `Campaign` hub Notes/Recaps | **Deferred** (Core MVP has Start/End Session, Session List & Private Player Notes) |
| **Campaign Activity Log** | Dec 10, **102** | `Campaign` hub → Activity Log feed (separate from Dice Roll History) | **Deferred** |
| **Advanced Dashboard & Granular Privacy** | Dec 22, 23, **104** | `SCR-P01` Top App Bar "Customize Layout" & granular audience settings | **Deferred** (Core MVP uses fixed dashboard + Public/Private) |
| **Campaign Reference Maps & Markers** | Dec 15, 77–94 | `Campaign` hub (or 4th/5th `Explore / World` top-level tab when Post-Release ships) — *not tactical VTT* | **Deferred** |
| **Quests, NPCs, Locations, Relationships** | Dec 13, 14, 16, 65–76 | `Explore / World` hub inside Campaign Shell | **Deferred** |
| **Worldbuilding, Resource Library, House Rules, Timeline & Calendar** | Dec 48–64 | `Explore / World` → `Lore & Rules` directory inside Campaign Shell | **Deferred** |
| **Campaign Chat, Notifications, Announcements, Scheduling, Attendance, Member Profile, DM Transfer** | Dec 28, 34–35, 38–47 | `Campaign` hub (`Chat`, `Announcements`, `Schedule`, `Settings/Transfer`) + Global notification preferences | **Deferred** |

*Long-Term Future Opportunities (outside Post-Release baseline): Modular 2D Character Creator, AI Co-DM/Generators, Campaign Marketplace, Cosmetic Shop, Subscriptions, Public Campaign Catalog, Full Offline-First Sync, and Tactical VTT remain unattached to MVP/Post-Release navigation.*

---

## 8. Navigation Rationale

1. **Why 3 Player Tabs and 4 DM Tabs Instead of a Single Mixed Nav:** A DM at the table never plays a personal hero showcase in that campaign, and a Player never edits monster statblocks. Role-scoped campaign shells eliminate dead/disabled tabs and maximize thumb efficiency.
2. **Why `Combat` Is Top-Level in Both Campaign Shells (`UX-01`):** Combat transitions happen frequently mid-session. Making `Combat` a single tap from either `Character` (Player) or `Control` (DM) prevents deep navigation digging while physical dice are rolling.
3. **Why `SCR-P02 Traditional Sheet` Is a Drill-Down from `SCR-P01` Rather Than a Top-Level Tab:** Keeping `SCR-P01 Character Showcase` as the sole Character tab honors Decision 21 (RPG dashboard is primary; traditional sheet uses the same data source and stays one tap away without inflating bottom nav count).
4. **Why Edits Use Bottom Sheets (`MOD-01`–`MOD-04`):** Updating HP by `-7` or adding `Poisoned (3 rounds)` during combat must not destroy the DM's scroll position in the Initiative Tracker.

---

## 9. Accessibility and Mobile Navigation Considerations

- **Consistent Destination Order:** Across Compact `NavigationBar` and Medium/Expanded `NavigationRail`, destination order and labels remain identical (`navigation-consistency`).
- **48dp Targets & Text Labels:** All bottom bar, rail, and `SecondaryTabRow` items include both icons and concise labels (`1–2` words) with `>= 48dp` touch targets.
- **No Double Bottom Navigation:** Character sub-categories (`Overview`, `Stats`, etc.) strictly sit above lower showcase content (`SecondaryTabRow`), never as a second bottom bar.
- **Predictive Back & State Preservation:** Navigating between `Character`, `Combat`, and `Campaign` preserves scroll/tab state; exiting `SCR-G06` Create Character mid-edit prompts a draft-save confirmation; exiting Campaign Context returns predictably to `SCR-G02` Unified Home.
- **TalkBack Focus Order:** On route changes and bottom sheet open/close, accessibility focus moves cleanly to the active sheet/header and restores to the triggering row upon dismissal.

---

## 10. Open Questions & Resolution Status

All initial IA questions have been resolved via **UX-01, UX-02, and UX-03**:
1. **Player `Combat` Tab Placement → Resolved (`UX-01`):** Confirmed as a top-level destination in the Player Campaign Shell (`Character`, `Combat`, `Campaign`).
2. **DM `Session` Start Gate → Resolved (`UX-02`):** DM can prepare and manage monsters and encounters even when no Session is active.
3. **Campaign Archive Access for Players → Resolved (`UX-03`):** Players can open `Archived` campaigns in read-only mode and retain access to their own `Private Character Notes` (still inaccessible to the DM).

Initial IA decisions `UX-01`–`UX-03` remain active. All Core MVP screens (`SCR-G01`–`G08`, `SCR-C01`, `SCR-P01`–`P04`, `SCR-D01`–`D05`) and modal sheets (`MOD-01`–`MOD-05`) have completed Phase 2 visual alignment in [`dnd-companion.figcraft`](../design/dnd-companion.figcraft) (`v0.4`) and Phase 3 UX completeness validation with Product Owner confirmation on both open UX items: **Death Saving Throws** input is **DM-only via `MOD-01`** (Decision 100) and Core MVP campaign statuses include **`Active` and `Archived` only** (Decision 32). Ready for Phase 4 Design-to-Code Handoff.
