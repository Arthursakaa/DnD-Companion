# Phase 1 Design Prototype — Player Character Dashboard (`SCR-P01`)

**Screen ID:** `SCR-P01`  
**Phase:** UX Planning — Historical Phase 1 HTML/CSS Prototype (`v0.3` Obsidian & Astral / Moonlit Vellum)  
**Status:** Historical Prototype Baseline (Layout hierarchy retained; **visual tokens/theme superseded by Design `v0.4` — Warm Obsidian & Burnished Brass / Illuminated Vellum & Bronze** in [`docs/design/design.md`](../../../design/design.md) and [`docs/design/player/scr-p01-mobile-dark.png`](../../../design/player/scr-p01-mobile-dark.png))  
**Artifacts in This Folder:**
- [`character-dashboard.md`](character-dashboard.md) — Design rationale, revision notes, component hierarchy, interaction annotations, and accessibility validation.
- [`character-dashboard-mobile.html`](character-dashboard-mobile.html) — Static semantic HTML/CSS mobile prototype (`Compact < 600dp`), rendered in both **Dark Mode (`Obsidian & Astral`)** and **Light Mode (`Moonlit Vellum`)** using canonical `v0.3` tokens from `docs/design/design.md`, validating `375dp`, `360dp`, `<360dp` horizontal-strip fallback, large font scale, sticky collapsed bar, contextual Death Saving Throws, and all 5 categories.
- [`character-dashboard-expanded.html`](character-dashboard-expanded.html) — Static semantic HTML/CSS expanded-screen prototype (`Expanded >= 840dp`) in both **Dark Mode** and **Light Mode**, showing `NavigationRail` + two-pane Full Body Showcase-left / Information-right layout.

**Authoritative References:** [`docs/design/design.md`](../../../design/design.md) · [`docs/ux/information-architecture.md`](../../information-architecture.md) · [`docs/ux/user-flows.md`](../../user-flows.md) · [`docs/ux/screen-inventory.md`](../../screen-inventory.md) · [`docs/product/approved-decisions.md`](../../../product/approved-decisions.md)

---

## Revision Notes — Full Body Character Showcase

### Revision 1 — Full Body Character Showcase Baseline
- Replaced the small `96×108px` portrait/bust thumbnail with a centered Full Body Character Showcase, 4 informational equipment slots (`Weapon`, `Off-hand`, `Armor`, `Accessory`), Combat Vitals below the stage, and `< 360dp` horizontal-strip fallback while preserving single coordinated scroll collapse into the Sticky Combat Vitals Bar.

### Revision 2 — Character Showcase Proportion Refinement
- **Why Revision 1 needed proportion refinement:** In Revision 1, the full-body character figure still appeared relatively small (`~118px`) inside extra stage padding/labels while flanking equipment slots (`72–86px` wide, tall dashed cards) and a single cramped vitals row competed visually with the character.
- **Visual priority order applied:**
  1. **Full Body Character Illustration** — Unmistakable focal point targeting `~160–190dp` adaptive character height on sufficiently wide mobile viewports (`360–412dp`), showing the complete head-to-feet silhouette with minimal wasted internal stage padding.
  2. **Character Identity** — Compact header (`Name`, `Species`, `Class`, `Level`) that frames the hero without consuming excess vertical budget.
  3. **Combat Vitals** — Clean 3-row hierarchy directly below the stage: **Row 1:** `HP / Max HP` + progress bar; **Row 2:** `Temp HP` and `AC`; **Row 3:** `Active Conditions` when present (plus contextual `Death Saving Throws` when `HP = 0`).
  4. **Equipment Slots (`Weapon`, `Armor`, `Off-hand`, `Accessory`)** — Kept strictly informational (`tap → MOD-03`) and visually secondary: narrowed columns (`~56–60dp` mobile, `~68dp` expanded), compact icon + short label, reduced visual weight, arranged with `Weapon` & `Armor` near the upper left/right of the character and `Off-hand` & `Accessory` near the lower left/right. On `< 360dp` viewports, slots reflow into a 4-item horizontal strip beneath the stage so the full-body figure never shrinks into a bust/thumbnail.

### Visual Redesign (`v0.3` Canonical Tokens — Antigravity → Figma Handoff Ready)
- **Token Alignment:** Upgraded both prototypes from grayscale wireframes to the locked `v0.3` canonical tokens in [`docs/design/design.md`](../../../design/design.md) for **Dark Mode (`Obsidian & Astral`)** and **Light Mode (`Moonlit Vellum`)**.
- **Restrained Fantasy Craft (No AI Slop):** Replaced generic cold-slate card borders with true M3 tonal surface stepping, subtle obsidian/vellum showcase atmosphere, restrained **Arcane Gold** trim on Level/identity accents (avoiding heavy glows or gaudy gradients), and consistent inline vector RPG iconography + one clean temporary full-body Elven Ranger SVG illustration (no broken external images or text-bracket stubs).
- **HP & Tab Clarity:** Calibrated HP bar semantics (`Healthy > 50%` vs `Bloodied <= 50%` vs `0 HP / Dying`) so `24 / 32 HP` (75%) reads cleanly as healthy/stable rather than a false error state, and preserved the visible horizontal peek cue for `Notes (Private)` in `M3 SecondaryTabRow`.
- **HTML-to-Figma Structure:** Converted interactive affordances and layout regions to semantic HTML (`<header>`, `<main>`, `<section>`, `<nav>`, `<button type="button">`, `role="tablist"`, `role="tab"`) backed by CSS custom property token classes (`theme-dark`, `theme-light`) and zero `<script>` tags.

---

## 1. Design Rationale & Product Alignment

`SCR-P01` is the primary landing screen when a user enters a campaign where their membership role is **Player** (`Decision 1`). It translates the approved **Modern Arcane ("Obsidian & Astral") + Idle RPG Character Showcase** direction into a practical D&D 5e 2024 tabletop companion:

1. **Two-Area Composition (Revision 2 — Character-Dominant Full Body Showcase):**
   - **Upper Area — Full Body Character Showcase (Visual Priority: Character Illustration → Identity → Combat Vitals → Equipment Slots):** Centers a dominant full-body preset character silhouette (~160–190dp adaptive height on sufficiently wide mobile screens) framed compactly by 4 secondary informational equipment slots (`Upper Left: Weapon`, `Upper Right: Armor`, `Lower Left: Off-hand`, `Lower Right: Accessory`), compact Character Identity (`Name`, `Species`, `Class`, `Level`) at top, and a 3-row Combat Vitals block (`Row 1: HP / Max HP bar`, `Row 2: Temp HP & AC`, `Row 3: Active Conditions`, plus contextual `Death Saving Throws` at `0 HP`) below the stage.
   - **Lower Area — Character Information:** Uses an **M3 `SecondaryTabRow`** (`Overview`, `Stats`, `Equipment & Inventory`, `Features & Spells`, `Notes (Private)`) so the Player can switch between D&D details rapidly without turning the screen into a spreadsheet or introducing a second bottom navigation bar.
2. **Tabletop Companion, Not an Idle Game:**
   - Strictly excludes gacha rarity glows, Combat Power scores, idle currencies/stamina, auto-equip buttons, upgrade red-dot badges, and heavy parchment textures.
   - Respects Core MVP constraints: works cleanly with a static preset avatar placeholder (no 2D rigging, animations, or dynamic equipment sprite rendering).
3. **Clear Authority & Privacy Boundaries:**
   - HP, Temp HP, Level, Death Saving Throws, and Status Effects are **read-only synced** from DM updates (`Decisions 2, 98, 100`).
   - `Notes (Private)` is owned exclusively by the Player and **strictly invisible to the DM** (`Decision 103`), even inside `Archived` campaigns (`UX-03`).

---

## 2. Component Hierarchy

### 2.1 Compact Mobile Portrait (`< 600dp`)
```text
PlayerCampaignScaffold
├── TopAppBar
│   ├── NavigationIcon: Back/Switch Campaign → SCR-G02 (48dp)
│   ├── Title: Campaign Name + Session Badge ("Session Live" / "Prep" / "Archived")
│   └── Actions: Online-First Sync Status Indicator (icon + semantic label)
├── Optional Persistent Status Banner (shown only when Offline / Reconnecting / Archived Read-Only)
├── Coordinated Scroll Body (single vertical NestedScroll container)
│   ├── Upper Area — Full Body Character Showcase (Character-dominant adaptive height)
│   │   ├── Identity Header (Priority 2): Character Name (Cinzel selective), Species · Class · Level
│   │   ├── Central Character Stage (Priority 1) + Secondary Flanking Equipment Slots (Priority 4)
│   │   │   ├── Left Column (~56–60dp): [Weapon] (upper left) · [Off-hand] (lower left)
│   │   │   ├── Center Focal Stage: Full Body Preset Character Silhouette (~160–190dp adaptive target, head-to-feet)
│   │   │   └── Right Column (~56–60dp): [Armor] (upper right) · [Accessory] (lower right)
│   │   │   └── (< 360dp Fallback: 4-slot horizontal equipment strip beneath stage)
│   │   ├── Combat Vitals Below Stage (Priority 3)
│   │   │   ├── Row 1: HP / Max HP + progress bar (full width, compact height)
│   │   │   ├── Row 2: Temp HP + AC
│   │   │   └── Row 3: Active Conditions (compact chips, rendered when present)
│   │   └── Contextual Death Saving Throws Card (rendered ONLY when HP = 0 or saves active)
│   ├── Pinned Sticky Header (appears as Showcase collapses on scroll)
│   │   ├── Sticky Combat Vitals Bar (Mini-Avatar, Name · Lv, HP/Temp, AC, Condition count/chips)
│   │   └── M3 SecondaryTabRow (Overview | Stats | Equipment & Inventory | Features & Spells | Notes (Private))
│   └── Lower Area — Active Category Panel (changes per SecondaryTabRow selection)
│       ├── Tab 1: Overview (Combat readiness, Initiative mod, Speed, Prof Bonus, Saving Throws, Traditional Sheet CTA)
│       ├── Tab 2: Stats (Ability Score tiles STR–CHA, Skills list, "Open Traditional D&D 2024 Sheet" CTA → SCR-P02)
│       ├── Tab 3: Equipment & Inventory (Equipped loadout + basic Campaign Inventory list; tap → MOD-03)
│       ├── Tab 4: Features & Spells (Class Features, Species Traits, Feats, Spell Slots & Spells if caster)
│       └── Tab 5: Notes (Private) ("Private — only visible to you, not DM" badge + editable note area + Save/Sync state)
└── M3 NavigationBar (3 Top-Level Campaign Destinations per UX-01)
    ├── Character (SCR-P01 — Active)
    ├── Combat (SCR-P03)
    └── Campaign (SCR-P04)
```

### 2.2 Expanded Window (`>= 840dp`, Tablet / Landscape / Desktop-Class)
```text
PlayerCampaignScaffold (Two-Pane Adaptive Layout)
├── M3 NavigationRail (Left edge: Exit to Home, Character [Active], Combat, Campaign)
└── Main Content Area
    ├── TopAppBar + Optional Offline / Archived Banner
    └── Two-Pane Split (Supporting-Pane / Showcase-Left Pattern)
        ├── Left Pane (~38–42% width, non-collapsing persistent stage)
        │   ├── Identity Header (Priority 2): Character Name, Species, Class, Level
        │   ├── Dominant Full Body Character Stage (Priority 1) + Secondary Flanking Slots (Priority 4)
        │   │   └── Upper Left/Right: Weapon · Armor | Lower Left/Right: Off-hand · Accessory
        │   ├── Combat Vitals Below Stage (Priority 3: Row 1 HP bar · Row 2 Temp HP & AC · Row 3 Conditions)
        │   └── Contextual Death Saving Throws (when HP = 0)
        └── Right Pane (~58–62% width, independent vertical scroll)
            ├── M3 SecondaryTabRow (Overview | Stats | Equipment & Inventory | Features & Spells | Notes (Private))
            └── Selected Category Content + Public/Private visibility toggle (allowed extra fields)
```

---

## 3. Navigation Context & Role Separation

- **No Double Bottom Bar:** Top-level campaign destinations (`Character`, `Combat`, `Campaign` per `UX-01`) occupy the single `NavigationBar` (Compact) or `NavigationRail` (Expanded). The 5 character detail categories strictly use `M3 SecondaryTabRow` anchored directly above the lower content area.
- **Unmistakable Context Exit:** The Top App Bar's navigation icon returns the user to `SCR-G02 Unified Home / Campaign List`, ensuring a user who is a Player in Campaign A and DM in Campaign B always knows which campaign and role context is active.
- **No Unassigned Character Dead-End:** If a Player opens a campaign before selecting a character, `SCR-P01` redirects/prompts cleanly to `SCR-C01 Select Campaign Character`.

---

## 4. Interaction Annotations

### 4.1 Scrolling & Showcase Collapse
- Uses a **single coordinated vertical scroll** (`NestedScroll` behavior on Compact).
- Scrolling down through any Lower Area category smoothly collapses the Upper Character Showcase stage while keeping vital combat stats visible.
- Expanding back occurs naturally when scrolling to the top of the Lower Area. No nested vertical scroll containers are used on the same axis.

### 4.2 Sticky Combat Vitals Bar
- Once the Upper Showcase collapses past threshold, a compact **Sticky Combat Vitals Bar** locks beneath the Top App Bar (directly above the `M3 SecondaryTabRow`).
- Retains: **Mini-Avatar**, **Character Name & Level**, **HP / Max HP** (+ Temp HP if `> 0`), **AC**, and **Active Conditions** (compact chips/overflow badge).
- Tapping a condition chip in either the expanded Showcase or sticky bar opens `MOD-03 Condition / Effect Detail Sheet` (read-only description, category, source, remaining duration).

### 4.3 Switching Character Categories (`M3 SecondaryTabRow`)
- Categories: `Overview` (default), `Stats`, `Equipment & Inventory`, `Features & Spells`, `Notes (Private)`.
- On narrow screens (`360–412dp`), `SecondaryTabRow` scrolls horizontally with clear partial-tab peek affordance so labels never truncate or squeeze below `48dp` touch height.
- Switching tabs updates only the Lower Information panel; the Showcase/Sticky Bar and active bottom nav tab stay stable.

### 4.4 Opening Traditional Character Sheet (`SCR-P02`)
- Accessible directly from a prominent `Open Traditional Sheet` action in `Stats` (and a secondary quick link in `Overview`), reading from the exact same live `Character Profile` + `Campaign Character State` source (`Decision 21`).
- Pressing Back from `SCR-P02` returns to the exact previously selected tab and scroll position in `SCR-P01`.

### 4.5 Accessing Equipment & Inventory
- Displays equipped items and the character's basic campaign inventory list (`Decision 97`) in scannable list rows (item name, equipped badge, category/quantity, brief property summary).
- Tapping an item opens `MOD-03` for full description/stats.
- **Core MVP Boundary:** No DM item-approval queue, global-to-campaign copy modal, or gacha/auto-equip button is shown; the underlying list structure remains extensible for Post-Release hybrid inventory.
- **Informational Flanking Equipment Slots (`Weapon`, `Armor`, `Off-hand`, `Accessory`):** Positioned cleanly beside the dominant centered full-body character (`Weapon` & `Armor` upper left/right; `Off-hand` & `Accessory` lower left/right) when width is `>= 360dp`. Slots remain visually secondary (compact icons, short labels, minimal padding, `tap → MOD-03`) so they never crowd or shrink the character silhouette, while detailed inventory management stays in `Equipment & Inventory`. On `< 360dp` viewports or elevated font scaling where side columns would compress the stage, slots reflow into a compact 4-item horizontal strip directly beneath the full-body stage.

### 4.6 Accessing Private Notes (`Notes (Private)`)
- Always accessible in both Active and Archived (`UX-03`) campaigns.
- Displays an explicit privacy lock banner: *"Private — Only visible to you. Not visible to the DM or other Players."* (`Decision 103`).
- Supports creating/editing/saving plain-text or structured personal notes. Displays explicit saving/saved/unsaved states; if save fails offline, preserves unsaved local text and offers `Retry`.

### 4.7 Navigating to Combat (`SCR-P03`) and Campaign (`SCR-P04`)
- Single tap on `Combat` in the `NavigationBar` / `NavigationRail` (`UX-01`) switches to `SCR-P03` (Initiative Tracker, active turn, digital `d20 + modifier` or physical roll input).
- Single tap on `Campaign` switches to `SCR-P04` (Campaign info, Session status, Member Directory, Switch/Remove character, Leave Campaign).
- Navigating between the 3 tabs preserves each tab's state.

### 4.8 Death Saving Throws Contextual Visibility (`Decision 100`)
- **Normal (`HP > 0` and no active death saves):** Death Saving Throws UI is hidden from the Showcase so it never wastes vertical space.
- **Contextual (`HP == 0` or active saves/failures):** A dedicated high-clarity **Death Saving Throws** strip appears inside the Upper Showcase (and compact indicator inside the Sticky Bar), displaying Success (`0–3`) and Failure (`0–3`) indicators plus stabilized/critical label, synced from DM updates (`DM retains final authority`).
- When healed above `0 HP` and reset, the contextual block collapses away automatically.

### 4.9 Empty, Loading, and Archived States
- **Loading:** Preserves Top App Bar and Bottom Nav chrome; renders neutral skeleton blocks for Showcase vitals and lower list rows instead of blocking the whole screen.
- **Empty Category States:**
  - *Equipment & Inventory empty:* Clear message (*"No items recorded in this campaign yet"*) explaining basic inventory status.
  - *Features & Spells (non-caster):* Shows Class Features & Species Traits clearly; omits or displays a clean non-error note for Spellcasting (*"No spellcasting features for this class/level"*).
  - *Notes (Private) empty:* Prompt (*"Keep private session reminders here — only you can read them"*) + `Add Note` CTA.
- **Archived Campaign (`UX-03`):** Displays a clear non-blocking top banner (*"Archived Campaign — Read-Only"*). Campaign stats/HP are frozen read-only, while the Player retains access to their character state and their own `Private Character Notes`.

### 4.10 Network Failure & Recovery (`FR-11`)
- **Online-First Transparency:** When Supabase Realtime disconnects or a save fails (e.g., saving Private Notes or toggling Public/Private visibility on allowed extra fields), display a persistent, non-blocking **Offline / Reconnecting** banner with last-synced timestamp and `Retry` action.
- Never display failed mutations as saved; upon reconnection, automatically re-fetch authoritative `Campaign Character State` and clear the banner.

---

## 5. Responsive Adaptation (`Compact` vs. `Medium` / `Expanded`)

| Window Class | Width | Showcase Placement & Target | Category Navigation | Equipment Slots | Top-Level Campaign Nav |
|---|---|---|---|---|---|
| **Compact (Standard Mobile)** | `360–599dp` (ref `375dp`, `360dp`) | Top adaptive Showcase (~45–49% height); full-body silhouette targets `~160–190dp` adaptive; collapses to Sticky Combat Vitals Bar on scroll | Horizontally scrollable `M3 SecondaryTabRow` | Secondary flanking (`Weapon`/`Armor` upper, `Off-hand`/`Accessory` lower) | Bottom `NavigationBar` (`Character`, `Combat`, `Campaign`) |
| **Compact (Ultra-Narrow Fallback)** | `< 360dp` (or extreme font scale) | Same dominant full-body stage (~160dp+), never reduced to bust/thumbnail | Horizontally scrollable `M3 SecondaryTabRow` | Reflows to compact 4-slot horizontal strip directly below character stage | Bottom `NavigationBar` (`Character`, `Combat`, `Campaign`) |
| **Medium** | `600–839dp` | Portrait: collapsible top stage (~170–200dp figure); Landscape: optional split | `M3 SecondaryTabRow` | Secondary flanking (`Weapon`/`Armor` upper, `Off-hand`/`Accessory` lower) | `NavigationRail` (recommended in landscape) or `NavigationBar` |
| **Expanded** | `>= 840dp` | Fixed Left Pane (~40% width, non-collapsing); full-body figure visually dominant (~240–270dp) | `M3 SecondaryTabRow` at top of Right Pane | Compact secondary flanking (`Weapon`/`Armor` upper, `Off-hand`/`Accessory` lower) | Persistent `NavigationRail` on far left |

---

## 6. Accessibility Validation Checklist

- **Touch Targets:** Every tab, condition chip, item row, button (`Open Traditional Sheet`, `Add/Save Note`), and Top/Bottom bar item meets `>= 48dp × 48dp` interactive hit bounds with `>= 8dp` spacing between adjacent targets.
- **Typography & Tabular Numerals:** All HP (`24/32`), Temp HP (`+5`), AC (`16`), Initiative (`+3`), Ability Modifiers, and Level numbers use `tnum` (tabular lining numerals) so live updates never cause layout jitter. `Cinzel` is restricted strictly to the Character Name display title.
- **Non-Color Status Cues:**
  - HP bar combines fill ratio + exact `Current / Max` numerals + state icon/label when `Bloodied` or `0 HP`.
  - Temporary HP uses a distinct shield/barrier icon + `+X Temp` label alongside Mystic Teal accent.
  - Status badges distinguish **Standard Condition**, **Custom Effect**, and **Cosmetic Effect** via distinct icons/tag prefixes, not color alone.
  - Death Saving Throws use filled vs. hollow pips + explicit `S: 2/3 · F: 1/3` text counts.
- **Dynamic Font Scaling:** Containers use flexible height/wrapping (`wrapContentHeight`) so `1.3x–2.0x` system font scaling never clips stats, tabs, or vitals.
- **TalkBack Semantics:**
  - Decorative stage frame marked `importantForAccessibility = no` / hidden from semantics.
  - Vital pills announce full context (e.g., *"Hit Points: 24 of 32, plus 5 temporary HP, read-only synced from DM"*).
  - Logical traversal order: Top App Bar → Showcase Identity & Vitals → Category Tabs → Active Category Content → Bottom Navigation / Rail.
