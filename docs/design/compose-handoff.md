# D&D Campaign Companion — Design-to-Code Handoff (`Jetpack Compose / Material 3`)

**Version:** 1.0 (Canonical `Design v0.4` Compose Specification — Core MVP)  
**Status:** Phase 4 Handoff Specification Complete — Ready for Phase 5 Technical Architecture  
**Canonical Visual Tokens:** [`docs/design/design.md`](design.md) (`v0.4`)  
**UX & Flow Baselines:** [`screen-inventory.md`](../ux/screen-inventory.md) · [`user-flows.md`](../ux/user-flows.md) · [`information-architecture.md`](../ux/information-architecture.md)  
**Product & Licensing Authority:** [`approved-decisions.md`](../product/approved-decisions.md) · [`ATTRIBUTIONS.md`](assets/ATTRIBUTIONS.md)  
**FigCraft Visual Source:** [`dnd-companion.figcraft`](dnd-companion.figcraft) (`00`, `00A`, `01`, `SCR-G01`–`D05`)

> **Scope & Implementation Boundary:** This specification covers **Core MVP — First Release** only (`18` screens + `5` contextual modals across `UF-01`–`UF-18`). It assumes Android Target SDK `35+`, Kotlin + Jetpack Compose + Material Design 3 + Navigation 3 + MVVM/Repository + Supabase Realtime. Exact Gradle dependency versions and Supabase SQL/RLS schemas are intentionally deferred to **Phase 5 — Technical Architecture**. Do **not** implement Post-Release modules (`Full Dice Roller`, `Hybrid Inventory approval`, `XP/Level-Up`, `Short/Long Rest`, `Resurrection`, `Detailed Session Notes/Activity Log`, `Widget Customization`, `Reference Maps`, `Quests/NPCs/Lore/Chat`) as live or stubbed Core MVP UI.

---

## 1. Material 3 Theme & Canonical Token Translation (`DndTheme`)

All UI composables **must** read semantic colors, typography, shapes, and dimensions from `DndTheme` / `MaterialTheme` rather than hardcoding raw hex literals inside screen layouts.

### 1.1 Dual-Theme `ColorScheme` Mapping (`v0.4`)

| M3 `ColorScheme` / Extended Slot | Dark (`Warm Obsidian & Burnished Brass`) | Light (`Illuminated Vellum & Bronze`) | Primary Compose Usage |
|---|---|---|---|
| `background` | `#12100E` | `#F3ECE0` | Window scaffold backdrop behind chrome |
| `surface` | `#1A1714` | `#FAF6EE` | Screen root surface, `TopAppBar`, `Showcase` base, ledger rows |
| `surfaceContainerLow` | `#201C18` | `#F2EBD9` | `NavigationBar`, `NavigationRail`, subtle card containers |
| `surfaceContainer` | `#25201B` | `#EBE1CE` | Ability tiles, equipment slots, campaign/monster cards |
| `surfaceContainerHigh` | `#2F2922` | `#E0D3BC` | Sticky Combat Vitals Bar, active-turn row, modal sheet surfaces |
| `onSurface` / `onBackground` | `#F2EAE0` | `#1E1812` | Headings, character names, stat numbers, primary body text |
| `onSurfaceVariant` | `#BDB2A3` | `#5C5245` | Secondary metadata (`Wood Elf · Ranger · Managed by DM`), inactive tabs |
| `primary` | `#D4A853` | `#7A5412` | Primary CTAs, active tab indicator, brass framing, Level badges |
| `onPrimary` | `#1D1405` | `#FFFFFF` | Labels/icons inside filled `primary` buttons |
| `primaryContainer` | `#3D2E14` | `#F2DFB8` | Active nav indicator pill, Level medallion, DM role badge |
| `onPrimaryContainer` | `#F7DFA8` | `#332205` | Text/icons on `primaryContainer` |
| `secondary` | `#68A88B` | `#1F6347` | Temp HP barrier accent, live sync pill dot, spellcasting highlights |
| `onSecondary` | `#072116` | `#FFFFFF` | Text/icons on solid `secondary` |
| `secondaryContainer` | `#1B3529` | `#D2E8DC` | Live sync pill, Temp HP badge, Shared monster visibility chip |
| `onSecondaryContainer` | `#C3E8D5` | `#0B3624` | Text/icons inside `secondaryContainer` |
| `tertiary` | `#D9935B` | `#8F4A18` | Private Notes lock accent, DM Custom Effect & tie/expiry highlights |
| `onTertiary` | `#241103` | `#FFFFFF` | Text/icons on solid `tertiary` |
| `tertiaryContainer` | `#422612` | `#F5DEC9` | Private Notes banner, Custom Effect chip, expiring reminder banner |
| `onTertiaryContainer` | `#FAD8BC` | `#3D1C04` | Text/icons inside `tertiaryContainer` |
| `outline` | `#877764` | `#7A6D5D` | Interactive borders, outlined buttons, shield AC rim (`>= 3.0:1`) |
| `outlineVariant` | `#3D342A` | `#CEC1AA` | `1.dp` hairline dividers, showcase inner stroke, subtle card rims |
| `error` | `#E67777` | `#9E2A2B` | `0 HP` / Critical HP, destructive outlines, validation errors |
| `errorContainer` | `#591D1D` | `#F7D7D7` | Offline/failed-save banner, `0 HP` Dying row & Death Save card fill |
| `onErrorContainer` | `#FAD6D6` | `#470909` | Text/icons inside `errorContainer` |

#### Extended Semantic Colors (`LocalDndExtendedColors`)
Expose non-standard M3 tabletop roles through an `@Immutable data class DndExtendedColors` provided via `CompositionLocalProvider`:
- `hpHealthy`: `#5FA876` (Dark) / `#1D613B` (Light) — `> 50%` Max HP
- `hpBloodied`: `#D6943A` (Dark) / `#824906` (Light) — `1%–50%` Max HP (always paired with `[Bloodied]` text)
- `hpCritical`: `#E67777` (Dark) / `#9E2A2B` (Light) — `0 HP` / Dying
- `info` / `infoContainer`: `#73A2C7` (`#1E2C3A`) Dark / `#2B5B84` (`#DCE8F2`) Light
- `alcoveBackdrop`: `#171411` — recessed portrait/hero frame backdrop beneath full-body/bust art
- `bevelSpecular`: `#FFF3D1` (at `0.35f` alpha) — `1.dp` top edge highlight on primary bevel CTAs
- **State Layer Alphas & Focus:** Hover `0.08f`, Focus `0.10f`, Pressed `0.12f` (`onSurface`), Disabled `0.38f`, Keyboard Focus Ring `2.dp` `secondary` (`Verdigris Jade`).

### 1.2 Typography (`DndTypography`) & Phase 2 Minimum-Size Guardrail

Bundle OFL font families `Cinzel` (`SemiBold` 600) and `Alegreya Sans` (`Regular` 400, `Medium` 500, `Bold` 700) in `res/font/`.

| `DndTypography` Role | Family & Weight | Size / LineHeight | Rules & OpenType Features |
|---|---|---|---|
| `displayHero` | `Cinzel` `SemiBold` | `22.sp / 28.sp` (`+0.4.sp` tracking) | Character Name (`SCR-P01`, `SCR-P02`, `SCR-G07`), top auth/screen display headers only. **Never** use `Cinzel` for stats or dense combat lists. |
| `titleBar` | `Alegreya Sans` `Bold` | `17.sp / 22.sp` | Campaign title in `TopAppBar`, modal sheet headers. |
| `sectionHeader` | `Alegreya Sans` `Bold` | `12.5.sp / 16.sp` (`+0.6.sp` tracking) | Uppercase RPG ledger section headers (`COMBAT READINESS`, `ABILITY SCORES`). |
| `statValue` | `Alegreya Sans` `Bold` | `20.sp / 24.sp` | `fontFeatureSettings = "tnum, lnum"` mandatory on HP, Temp HP, AC, Initiative, Modifiers, Level, Spell DC. |
| `body` | `Alegreya Sans` `Regular` | `15.sp / 22.sp` | Notes, backstory, rules descriptions, empty/error banners (`maxWidth <= 640.dp` on Expanded). |
| `label` | `Alegreya Sans` `Medium` / `Bold` | `12.sp / 16.sp` (min floor `11.sp`) | **Phase 2 Guardrail:** Wireframe `9.5–10.5pt` micro-labels (skill ability tags, sense labels, uppercase field hints) **must clamp up to `>= 11–12.sp`** in Compose. Never set `maxLines = 1` without `overflow` handling or `height` locks that clip under system `fontScale`. |

### 1.3 Spatial, Shape & Elevation System (`DndDimens`, `DndShapes`)
- **Spacing Scale:** `xs = 4.dp`, `sm = 8.dp`, `md = 12.dp`, `lg = 16.dp`, `xl = 24.dp` (`20.dp` horizontal screen gutters on Expanded).
- **Shapes (`DndShapes`):** `extraSmall = 4.dp` (HP track), `small = 8.dp` (ability tiles, gear slots, chips/list corners), `medium = 12.dp` (vital/campaign/monster cards), `large = 16.dp` (Showcase stage frame, modal sheet top corners), `pill = CircleShape` (nav indicator, role pills, condition chips).
- **Touch Floor:** Enforce `Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)` or expanded touch padding on every button, tab, equipment slot, chip, tie arrow, and row action, separated by `>= 8.dp`.

---

## 2. Adaptive Shell, Navigation 3 & Edge-to-Edge Contract

### 2.1 Edge-to-Edge & System Bar Legibility (`targetSdk >= 35`)
1. Call `enableEdgeToEdge()` before `setContent` in `MainActivity.onCreate` and configure `android:windowSoftInputMode="adjustResize"` in `AndroidManifest.xml`.
2. Set `window.isNavigationBarContrastEnforced = false` (API 29+) so `NavigationBar` extends seamlessly behind gesture bars without an artificial scrim.
3. Update `WindowInsetsControllerCompat(window, view)` `isAppearanceLightStatusBars` and `isAppearanceLightNavigationBars` to `!isDarkTheme` whenever theme preference changes (`System`, `Dark`, `Light` in `SCR-G08`).
4. **Adaptive Scaffold Inset Rule:** `NavigationSuiteScaffold` handles insets for its own `NavigationBar`/`NavigationRail` chrome, but **does not propagate `PaddingValues` down to screens**. **Do not** apply `.safeDrawingPadding()` directly on `NavigationSuiteScaffold`. Instead, each screen wraps its content in an inner `Scaffold` (passing `innerPadding` to `LazyColumn(contentPadding = innerPadding, modifier = Modifier.consumeWindowInsets(innerPadding))`) or uses `Modifier.fitInside(WindowInsetsRulers.SafeDrawing.current)`.
5. **IME Protection:** On screens with text fields (`SCR-G01`, `SCR-G03`, `SCR-G04`, `SCR-G06`, `SCR-P01` Notes, `SCR-D03` Custom Monster, `MOD-01`, `MOD-02`, `MOD-04`), apply **either** `Modifier.fitInside(WindowInsetsRulers.Ime.current)` **or** a single `Modifier.imePadding()` placed before `.verticalScroll(...)` (never stack `contentWindowInsets = WindowInsets.safeDrawing` together with `.imePadding()`, which doubles keyboard padding).

### 2.2 `NavigationSuiteScaffold` & Multi-Pane Adaptive Rules

Use `currentWindowAdaptiveInfo().windowSizeClass` (`Compact < 600dp`, `Medium 600–839dp`, `Expanded >= 840dp`):

| Context | Compact (`< 600dp`) | Medium / Expanded (`>= 600dp` / `>= 840dp`) | Multi-Pane Pattern (`Navigation 3 SceneStrategy`) |
|---|---|---|---|
| **Global Shell** (`SCR-G02`, `G05`) | Bottom `NavigationBar`: `Campaigns`, `Characters` + TopAppBar `Settings` icon (`SCR-G08`) | `NavigationRail`: `Campaigns`, `Characters` + footer `Settings` | `ListDetailSceneStrategy` on `SCR-G05` -> `SCR-G07` & `SCR-C01` Picker; side-by-side Create/Join on `>=840dp` (`SCR-G03`/`G04`) |
| **Player Shell** (`SCR-P01`–`P04`, `UX-01`) | Bottom `NavigationBar`: `Character`, `Combat`, `Campaign` | `NavigationRail`: `Character`, `Combat`, `Campaign` | `SupportingPaneSceneStrategy` on `SCR-P01` (Sticky Showcase left + Tabbed Info right), `SCR-P03` (Turn Tracker left + Vitals & Initiative Input right), `SCR-P04` (Campaign left + Members right); 3-column Codex on `SCR-P02` |
| **DM Shell** (`SCR-D01`–`D05`) | Bottom `NavigationBar`: `Control`, `Combat`, `Monsters`, `Campaign` | `NavigationRail`: `Control`, `Combat`, `Monsters`, `Campaign` | `SupportingPaneSceneStrategy` on `SCR-D01` (Session/Invite/Encounter left + Party Roster right) & `SCR-D02` (Initiative Stream left + Selected Inspector/HP/Visibility right); `ListDetailSceneStrategy` on `SCR-D03` (List left + Full Statblock & Toggles right) & `SCR-D04` (Settings left + Members right) |

- Preserve UI/scroll state across foldables and rotations via `rememberSaveable`, `rememberLazyListState()`, and `rememberScrollState()`. **Never** use `android:configChanges` or `android:screenOrientation` in `AndroidManifest.xml`.
- Full-screen modal dialogs (`MOD-*` when full width) must set `DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)`.

---

## 3. Shared Component Contracts (`01 — Component Library`)

Key component contracts aligned to [`components-v0.4-figcraft.png`](system/components-v0.4-figcraft.png):

| Composable | Key State Inputs | Required Behavior & States |
|---|---|---|
| `CampaignCard` | `campaign`, `roleBadge`, `status`, `sessionLive`, `needsCharacter` | Shows `DM`/`Player` badge, `Active`/`Archived` pill, `Session Live` green jade badge, member count. `Archived` renders muted read-only state (`UX-03`). |
| `CharacterShowcaseStage` | `heroArtRes`, `equipmentSlots[4]`, `vitals`, `deathSaves?`, `conditions` | Single coordinated scroll parent. Renders open full-body hero (`~170–200.dp`) flanked by `Weapon`/`Armor`/`Off-hand`/`Accessory` bevel tiles; below `360.dp` width automatically switches slots to a 4-item horizontal strip (`>=48.dp` target height). `DeathSavesBlock` renders **only** when `hp == 0 || hasActiveDeathSaves`. |
| `StickyCombatVitalsBar` | `portraitRes`, `name`, `level`, `hpText`, `tempHp`, `ac`, `conditionCount`, `visible: () -> Boolean` | Appears smoothly when Showcase stage scrolls out of viewport (`graphicsLayer` alpha/translation), pinning mini-bust + HP + AC + FX summary. |
| `DndSecondaryTabRow` | `tabs = [Overview, Stats, Gear, Spells, Notes🔒]`, `selectedIndex`, `onSelect` | M3 `SecondaryTabRow`, `>=48.dp` height, `3.dp` brass active indicator. Never nests a second bottom bar. |
| `HpBarAndReadout` | `currentHp`, `maxHp`, `tempHp`, `isDmEditable` | Tabular numerals (`24 / 32 HP`), color + non-color label (`[Bloodied]`, `0 HP · Dying`), optional `+X Temp HP` Jade badge. Read-only `DM Synced` metadata caption for Players; triggers `MOD-01` for DM. |
| `ConditionChip` | `name`, `category (Standard|Custom|Cosmetic)`, `remainingDuration`, `onClick` | Distinct container + icon per Decision 8 (`containerHigh` + condition icon, `tertiaryContainer` + spark/custom, `secondaryContainer` + cosmetic). Tapping opens `MOD-03`. |
| `InitiativeRow` | `combatant`, `isActiveTurn`, `isTieConflict`, `isDm`, `onMoveUp/Down`, `onClick` | Displays Initiative score (`tnum`), portrait/monster token, name, HP/tier (RLS-filtered for Players), and active-turn border highlight. DM ties show `>=48.dp` `Up`/`Down` buttons alongside drag handle. |
| `MonsterCard` | `instance`, `visibilityMap`, `isSelected`, `onAdjustHp`, `onInspect` | Distinguishes isolated encounter instance (`Goblin 1`) from base template; displays compact per-field `Shared` vs `DM Only` chips. |
| `StatusFeedbackBanner` | `severity (Success|Info|OfflineWarning|Error|Empty)`, `message`, `actionLabel?` | Non-blocking inline banner with `Retry` / CTA button (`>=48.dp`); never masks failed writes or fakes synced state (`FR-11.5`). |
| `BevelPrimaryButton` | `text`, `enabled`, `loading`, `onClick` | Filled `primary` CTA with `1.dp` top specular `bevelSpecular` highlight, `>=48.dp` height, deterministic `CircularProgressIndicator` during async submit. |

---

## 4. Screen & Modal Implementation Specifications

### 4.1 All `18` Core MVP Screens (`SCR-*`)

| Screen | Primary `UiState` & Actions | Adaptive Expanded Behavior (`>=840dp`) | Required Empty / Loading / Error / Offline States |
|---|---|---|---|
| **`SCR-G01` Auth** | `mode (SignIn|Register)`, `displayName`, `email`, `password`, `fieldErrors`, `isSubmitting` | Split pane: Sanctuary D20 art left + auth card right | Inline field errors + multi-error summary focus; password autofill/paste enabled; network error banner with `Retry` |
| **`SCR-G02` Unified Home** | `filter (All|Active|Archived)`, `campaigns`, `syncBanner` | 2-column grid of `CampaignCard`s + Rail | Empty (`No campaigns yet` -> `Create` / `Join`); Skeleton loading cards; Offline banner preserving cached read view |
| **`SCR-G03` Create Room** | `name`, `playerCapacity` (configurable backend bounds), `isSubmitting` | Side-by-side w/ `SCR-G04` (`Create` left, `Join` right) | Empty/invalid name inline error; capacity bounds error; network failure keeps draft & shows `Retry` |
| **`SCR-G04` Join Room** | `inviteCode`, `validationError`, `isSubmitting` | Paired right card beside `SCR-G03` | Invalid/disabled code, Room Full, Already-Member shortcut link, Network error (`Retry`) |
| **`SCR-G05` Character Library** | `searchQuery`, `profiles (Completed & Drafts)`, `selectedProfileId` | `ListDetailSceneStrategy` (list left, `SCR-G07` right) | Empty (`No characters yet` -> `Create Character`); Search empty state; Offline warning |
| **`SCR-G06` Guided Wizard** | `step (1..5)`, `draftProfile`, `presetAvatarId`, `crestTrim`, `fieldErrors`, `hasUnsavedChanges` | Horizontal 5-step bar + live portrait preview right | Incomplete required field highlight (preserves form values); Back/Close with unsaved draft confirmation (`Save Draft & Exit` / `Discard`); Save failed `Retry` |
| **`SCR-G07` Global Detail** | `profile`, `linkedCampaigns`, `showDeleteConfirm` | Detail pane inside `SCR-G05` List-Detail | Linked active campaign safeguard disables permanent delete -> offers `Archive Character`; Loading/Error |
| **`SCR-G08` Settings** | `accountInfo`, `themeMode (System|Dark|Light)`, `attributions` | Account/Theme left + SRD 5.2.1 & Asset Attributions right | Confirm sign-out dialog if unsaved note/wizard state exists; exact CC BY 4.0 + CC BY 3.0 + CC0 1.0 notices |
| **`SCR-C01` Char Picker** | `campaignTitle`, `completedProfiles`, `draftProfiles (disabled)`, `selectedId` | `ListDetailSceneStrategy` (library list left, isolated-state preview right) | Empty (`0 completed heroes` -> `Create Character`); Draft items disabled with helper hint; Submit network error `Retry` |
| **`SCR-P01` Player Showcase** | `profile`, `campaignState`, `activeTab (0..4)`, `privateNotesDraft`, `notesSaveState`, `extraFieldVisibility`, `isArchived` | Persistent Left Open Showcase + Right Tabbed Info (`SupportingPane`) | Contextual `0 HP` Death Saves card; Archived read-only banner (`UX-03`, Notes still editable/readable); Empty Spells/Inventory; Offline cached banner + Notes `Retry Save` |
| **`SCR-P02` Traditional Sheet** | Reads **exact same** live Repository `Flow` as `SCR-P01`; `activeTab` (`Core`, `Combat`, `Gear & Feat`, `Spells`, `Bio & Notes`) | 3-Column Codex layout (Abilities/18 Skills \| Combat/Attacks \| HP/Saves/Spells/Bio) | Reactive real-time updates while open; Offline banner; `Bio & Backstory Visibility` simple `Public`/`Private` toggle |
| **`SCR-P03` Player Combat** | `round`, `activeCombatantId`, `turnOrder` (RLS-masked monsters), `playerInitiativeState (Pending|Locked)` | Turn list left + Own Vitals, Initiative entry card & selected shared monster summary right | **Empty/Idle State:** *"Waiting for DM to start encounter"* when no active encounter; Awaiting Init prompt (`MOD-04`); Locked post-submit notice; Offline banner |
| **`SCR-P04` Player Campaign** | `campaign`, `sessionStatus`, `members`, `assignedChar`, `isArchived`, `showRemoveDialog`, `showLeaveDialog` | Session/Char/Leave left + Member Directory right | Archived campaign (`UX-03`): replace `Switch`/`Remove` buttons with single non-interactive lock strip (`Campaign Archived — Hero Switching Frozen`); Offline banner |
| **`SCR-D01` DM Control Center** | `sessionState (Live|None)`, `inviteCode`, `encounterSummary`, `partyRoster` | Left Cockpit (Session/Invite/Encounter/Boundaries) + Right Party Roster (`[LV]`, `[Edit HP]`, `[Effects]`) | **Mobile `[LV]` Entry Point (Phase 3 Fix):** Render tappable `[LV x]` pill/action on Mobile party rows alongside `[HP]`/`[FX]` to trigger `MOD-05`; **Empty Party State:** Waiting for Players + prominent Invite Code copy card |
| **`SCR-D02` DM Combat** | `round`, `turnOrder`, `expiringEffects`, `selectedCombatantId` | Initiative stream left + Selected Inspector (HP deltas, Visibility toggles or Death Saves) right | **Empty Encounter State:** *"No active encounter — Add Participants or Monsters to begin"* (available in Prep Mode per `UX-02`); Tie conflict ▲/▼ controls; `+ Add Participant` picker sheet |
| **`SCR-D03` Monsters** | `subTab (Instances|Compendium)`, `searchQuery`, `catalogFilter (All|SRD|Custom)`, `selectedMonster` | `ListDetailSceneStrategy` (list left + statblock & 5 visibility toggles right) | Catalog empty search; No active instances empty state; `+ Custom Monster` creation bottom sheet (Name, Size/Type, CR, AC, Max HP, Abilities, Actions — stored per campaign) |
| **`SCR-D04` DM Settings** | `campaign`, `capacity`, `inviteCode`, `members`, `dialogs (Regen|Remove|Archive|Delete)` | Settings/Invite/Lifecycle left + Member Directory right | Capacity lower-than-member-count block; `Archived` read-only view; multi-step Delete/Regenerate/Remove confirmation dialogs |
| **`SCR-D05` DM Sessions** | `sessions`, `hasLiveSession` | Top `Start/End Session` header + wide chronological session cards | **Empty State:** *"No sessions recorded yet"* + `Start First Session`; Confirmation if ending active session mid-encounter |

### 4.2 Detailed Modal & Sub-Sheet Contracts (`MOD-01`–`MOD-05` + Sub-Sheets)

1. **`MOD-01` — DM HP & Death Saving Throws (`ModalBottomSheet`)**
   - **Inputs/Controls:** Current HP / Max HP banner (`tnum`), Temp HP stepper/input (`>= 0`), quick delta pills (`-10`, `-5`, `-1`, `+1`, `+5`, `+10`), plus custom amount field + **Death Saving Throws** section (`Success 0..3`, `Failure 0..3` tappable checkboxes/pips + `Stabilize / Reset`, surfaced when `hp == 0` or saves > 0).
   - **Owner Decision 1 Lock (`1. Opsi 1`):** **DM-only write**; Players cannot open or mutate `MOD-01`.
2. **`MOD-02` — DM Status Effect Manager (`ModalBottomSheet`)**
   - **Controls:** Segmented selector (`Std 2024` | `DM Custom` | `Cosmetic`), searchable 15 SRD 5.2.1 condition chips (or custom label/notes), `Source` text field, `Duration` numeric + unit (`Turns` / `Rounds` / `Minutes` / `Indefinite`) + expiry reminder toggle. Enforces Decision 8 guard label (*"Custom/cosmetic effects never silently modify numeric stats"*).
3. **`MOD-03` — Condition / Effect & Item Detail Sheet (`ModalBottomSheet` — Phase 3 Spec Completion)**
   - **Trigger:** Tapping any `ConditionChip` or `Equipment/Inventory` row on `SCR-P01`, `SCR-P02`, `SCR-P03`, or DM sheets.
   - **Layout:** Drag handle, Header icon + Name + Category badge (`Standard Condition` / `DM Custom Effect` / `Cosmetic Effect` / `Equipped Gear` / `Campaign Item`), `Source` & `Remaining Duration` metadata strip (or `Item Weight / Qty / Damage / AC`), and clean scrollable description body (`<= 640.dp` readable width). Strictly **read-only**.
4. **`MOD-04` — Initiative Entry Sheet (`ModalBottomSheet`)**
   - **Controls:** Mode switch (`Digital d20 + Mod` | `Physical Die`). Digital shows animated (or reduced-motion instant) `d20 [X] + mod = Total` + `Roll` button; Physical shows numeric input (`1..20` validated inline) + auto-applied DEX modifier.
   - **Rules:** Player submission locks immediately after backend confirmation with lock notice (*"Locks after submit — ask DM to edit"*); DM variant retains direct override editing.
5. **`MOD-05` — DM Manual Level Update (`AlertDialog` / Compact Sheet — Phase 3 Spec Completion)**
   - **Trigger:** Expanded `[LV x]` button OR Mobile clickable `[LV x]` pill/row action on `SCR-D01` party cards.
   - **Layout:** Title *"Update Campaign Level"*, subtitle (`Character Name · Class`), numeric `- / +` stepper (`48.dp` targets) + direct integer field clamped to `1..20` with inline error, helper caption (*"Updates campaign level only; Player's global profile stays untouched"*), `Cancel` & primary `Save Level` buttons.
6. **`SCR-D02` `+ Add Participant` & `SCR-D03` `+ Custom Monster` Sub-Sheets**
   - **`+ Add Participant` (`ModalBottomSheet`):** Two sections: (a) Party Characters not yet in encounter (`[Checkboxes]`), (b) Quick jump or inline pick from campaign/SRD Monsters (auto-assigns instance # e.g. `Goblin 2`).
   - **`+ Custom Monster` (`ModalBottomSheet`):** Minimal required fields (`Name`, `CR/Type`, `AC > 0`, `Max HP > 0`), optional `Speed`, 6 Ability scores, `Traits/Actions` text, IME-safe `fitInside(WindowInsetsRulers.Ime.current)`, stores per-campaign custom template isolated from SRD 5.2.1 catalog.

---

## 5. Compose Performance, Accessibility & Asset Integration

### 5.1 Recomposition & Scroll Performance (`jetpack-compose-performance`)
1. **Coordinated Collapse on `SCR-P01`:** Derive `showStickyVitals` using `remember { derivedStateOf { scrollState.firstVisibleItemIndex > 0 || scrollState.firstVisibleItemScrollOffset > collapseThresholdPx } }` (or `computedStateOf` on Compose 1.13+). Pass alpha/translation into `StickyCombatVitalsBar` via `Modifier.graphicsLayer { alpha = ...; translationY = ... }` so scrolling evaluates in Draw/Layout phases without recomposing showcase slots.
2. **Lazy Container Keys & `contentType`:** Every `LazyColumn` / `LazyVerticalGrid` (`SCR-G02`, `G05`, `C01`, `P02` gear/spells, `P03`, `D01`–`D05`) **must** define primitive `key = { it.id }` and `contentType = { it.itemKind }` and use `itemsIndexed` instead of `list.indexOf(item)`. Keep small bounded groups (6 Ability tiles, 4 Equipment slots, 3+3 Death Save pips, 3–4 nav tabs) in regular `Row`/`Column` loops rather than lazy grids.
3. **Collection Stability:** Under Compose **Strong Skipping Mode**, pass standard immutable Kotlin `List<T>` snapshots from `StateFlow` without adding `@Immutable`/`ImmutableList` wrappers to large lazy item models (preserving `O(1)` reference equality checks). Collect flows at screen root via `collectAsStateWithLifecycle()`.
4. **Graphics Caching:** Draw brass corner flourishes, double-hairline borders, and grain overlays inside `Modifier.drawWithCache` (caching `Path` and `ShaderBrush`/`ImageBitmap`), avoiding nested decorative `Canvas` or wrapper `Box` nodes.

### 5.2 TalkBack & WCAG 2.2 AA Verification Checklist
- [ ] **Touch Targets:** Every interactive control (`BevelPrimaryButton`, tabs, equipment slots, `HP`/`FX`/`LV` buttons, tie arrows, checkboxes, condition chips) is `>= 48.dp × 48.dp` with `>= 8.dp` spacing.
- [ ] **Non-Color Semantics:** HP thresholds pair color with `Bloodied` / `0 HP · Dying`; Death Saves pair green/red pips with `Success X/3 · Failure Y/3` + check/X glyphs; Condition chips pair container color with distinct icon + `[Std]`/`[Custom]`/`[Cosmetic]` semantics; Offline banner shows icon + text + `Retry`.
- [ ] **Decorative Hygiene:** Kenney corner filigree, obsidian/vellum grain textures, divider ornaments, and stage halos use `contentDescription = null` and `Modifier.clearAndSetSemantics {}` / `hideFromAccessibility`.
- [ ] **Polite Live Sync Updates:** Realtime HP, Death Save, Level, and Turn Advance updates update UI state cleanly and use `LiveRegionMode.Polite` on critical status banners (e.g., *Active Turn* / *Offline*) without hijacking TalkBack focus mid-scroll.
- [ ] **Reduced Motion:** Read `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` (or helper `LocalReducedMotion`) to snap stage collapse, sheet transitions, and `d20` initiative rolls instead of playing decorative motion.

### 5.3 Visual Assets & Licensing Packaging Map ([`ATTRIBUTIONS.md`](assets/ATTRIBUTIONS.md))

| Repository Source | Android Resource Target & Loader | Attribution / Legal Rule |
|---|---|---|
| `docs/design/assets/generated/*.jpg` (`44` assets: complete `21` uniform `896×1200` SRD 5.2.1 Species [`9/9`] & Class [`12/12`] starter cards + `10` bust/full-body heroes + `8` gear icons + `5` monster tokens) | Convert to WebP (`res/drawable-nodpi/`) or keep bundled assets; render via Coil `AsyncImage` / `painterResource` with `ContentScale.Crop` inside circular/arched/card frames | Project bespoke artwork (`HeroShowcase`, `SCR-G05`–`G07`, `SCR-C01`, `SCR-D01`–`D04`, `SCR-P01`–`P04`) |
| `docs/design/assets/ui-chrome/*.png` (`71` Kenney brass/bronze corners & dividers, grain tiles, banners, stage backdrops, seals) | `res/drawable-nodpi/` (borders/dividers as resizable vectors/9-patches where stretched; banners/grain via `drawWithCache` / `AsyncImage`) | Kenney **CC0 1.0** (tinted to `#D4A853` Dark / `#7A5412` Light) |
| `docs/design/assets/open-source/game-icons/*.svg` (`113` SVGs covering weapons, gear, monsters, all 15 SRD 5.2.1 conditions, wizard/class & filter icons) | Import as Android **Vector Drawable XML** (`res/drawable/ic_gi_*.xml`), removing hardcoded fills so `Icon(tint = ...)` applies theme tokens | **CC BY 3.0** — attribution required in `SCR-G08` Settings & About |
| `docs/data/srd-5.2.1/*.json` (`25` structured SRD 5.2.1 JSON datasets: 9 species, 12 classes, 4 origin backgrounds, 15 conditions, 341 monsters, 339 spells, 182 equipment) | Seed Supabase rules reference tables or bundle read-only JSON in Android `assets/srd/` decoupled from domain logic (`AGENTS.md` §6) | **CC BY 4.0** — Wizards of the Coast notice required in `SCR-G08` (`5e-bits` MIT tooling) |

---

**End of Phase 4 Design-to-Code Handoff Specification v1.0** — Ready for **Phase 5 — Technical Architecture & Android Preparation**.
