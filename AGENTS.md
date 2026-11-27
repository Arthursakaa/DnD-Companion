# Instructions for AI Coding Agents

## 1. Project Context

This repository contains **D&D Campaign Companion**, an Android companion application for in-person Dungeons & Dragons sessions.

Before starting work, read:

1. `README.md`
2. `docs/product/approved-decisions.md` (primary official source of truth for approved product decisions)
3. `docs/product/product-blueprint.md`
4. `docs/product/mvp-requirements.md`
5. Any task-specific documentation referenced by the user or task

The product is intended to support face-to-face tabletop play, not replace it or become a full virtual tabletop.

## 2. Source of Truth and Decision Authority

- Approved project documentation and explicit decisions from the human team are the source of truth.
- The human team owns product decisions and approves scope changes.
- Do not treat suggestions, assumptions, generated plans, or unapproved drafts as final decisions.
- If documentation conflicts, do not choose one silently. Report the conflict and identify the affected files.
- When a decision is missing and materially affects implementation, present concise options, trade-offs, and a recommendation. Wait for approval before committing to a direction.

## 3. Review-First Workflow

For each task:

1. Inspect the repository state and relevant files.
2. Summarize your understanding of the task.
3. Identify dependencies, risks, and files likely to be affected.
4. Propose a small implementation plan and validation steps.
5. Wait for approval before making substantial changes when requested or when the task introduces a product, architecture, data, security, or scope decision.
6. Implement only the approved task. Do not bundle unrelated improvements.
7. Run relevant tests, builds, linters, or static checks that are available.
8. Report:
   - What changed
   - Files created, modified, or deleted
   - Commands/checks run and their results
   - Known limitations or unresolved issues
   - Any decisions requiring human review

Do not claim a check passed if it was not run.

## 4. Scope Control

The project follows **Core MVP First** for release planning and **Phased / Modular UX** for UX design:

- **Core MVP — First Release** includes only the essential capabilities needed to run an actual in-person D&D session (per Decisions 1–94 and 96–104 in `docs/product/approved-decisions.md`):
  - Account registration, login, and logout (with unified post-login Home / Campaign List)
  - Create Room, Join Room (per-campaign DM/Player role assignment, reusable invite code), and Simple Session Management (DM start/end Session, Session list, persistent campaign & character state across sessions)
  - Character Library (global reusable characters separated from per-campaign state)
  - Create Character & Character Presentation (guided creation, basic avatar/cosmetics, standard RPG dashboard without widget rearrangement + traditional sheet, Character Level display with manual DM update, basic character inventory/equipment list with an extensible data model, Public/Private visibility with DM operational access, and private Player Character Notes visible only to the author—not even the DM)
  - DM Control Center
  - HP Management & Death Saving Throws (DM manual HP/Temp HP updates without Rest workflows; Death Saving Throws stored and synced with DM final authority)
  - Monster Management (with DM-controlled per-field Player visibility)
  - Initiative Tracker (integrated digital `d20 + modifier` Initiative Roll or physical dice entry, DM final authority)
  - Status Effect Management (D&D 2024 conditions, DM custom effects, cosmetic effects)
  - Real-Time Synchronization (online-first Supabase Realtime)
- **Post-Release Development** includes approved supporting modules documented in `docs/product/approved-decisions.md` and `docs/product/mvp-requirements.md` (such as Complete Dice Roller & Roll History, Full Hybrid Inventory approval/copy workflow, XP/Milestone & Level-Up workflows, Short/Long Rest workflows, Resurrection tracking, Campaign Activity Log, Official Session Notes & Detailed Session History, Advanced Dashboard Customization & Granular Privacy, Quests, NPCs, Campaign Reference Maps & Markers, Worldbuilding, Timeline/Calendar, In-App Messaging, Scheduling/Attendance, Session Recaps, Announcements, House Rules, Resource Library, and DM Transfer). **Do not implement any Post-Release feature as part of the first release without explicit Product Owner approval.**
- **Long-Term Future Ideas** (such as deeper modular 2D Character Creator, AI Co-DM/generators, marketplace, subscriptions, cosmetic shop, tactical VTT battlemaps with token movement, and full offline-first synchronization) must not be added to the MVP or post-release baseline unless the human team explicitly approves a scope change.

Keep future ideas and post-release modules documented appropriately rather than implementing them prematurely.

## 5. Product and Domain Rules

### In-person tabletop first
The application supports an in-person D&D session. Do not assume the product needs tactical VTT battlemaps, token movement, voice chat, video chat, or a full online tabletop. (Note: **Campaign/World Reference Maps**—uploaded map images, zoom/pan, markers, visibility, and discovery—are an approved **Post-Release** capability and must not be conflated with excluded tactical VTT battlemaps.)

### Player and DM experiences
- DM and Player roles are assigned per campaign membership, not globally per account. The post-login landing experience is unified (account-oriented Home / Campaign List), while DM and Player experiences apply inside the selected campaign.
- Player experience should emphasize the Player's character, character information, and current campaign state.
- DM experience should emphasize party information, campaign control, and efficient combat management.
- The two experiences may differ in layout, but should use a coherent design system.

### Character data separation
Keep these concepts separate:

- **Character Profile:** reusable character identity and base information.
- **Campaign Character State:** state belonging to a specific character within a specific campaign.

A character may have different HP, conditions, and resource usage in different campaigns. Never let a campaign-specific update unintentionally overwrite another campaign's state.

### Effects and mechanics
Distinguish:
- Cosmetic/visual effects
- Rules-driven D&D mechanics
- Custom effects defined by a DM

A custom or cosmetic effect must not silently change game statistics or mechanics.

### DM authority
The DM manages campaign and combat data within their permissions. Player access must be limited to authorized actions and information. However, the DM cannot edit a Player's global Character Profile and must never have access to a Player's private Character Notes.

### AI behavior in future features
AI-generated content must be treated as a draft or recommendation. The DM must review, edit, approve, or reject it. AI must not silently mutate campaign data.

## 6. Ruleset and Content

The current rules baseline is **D&D 5th Edition (2024 ruleset)**.

- Do not mix 2014 and 2024 rules without clearly identifying the difference and receiving approval.
- Verify the version, provenance, and license of any rules or monster data source before integrating it.
- Do not assume that an API's software license also licenses the underlying game content.
- Do not reproduce or bundle copyrighted material without confirming that the intended use is permitted.
- Keep rules data separate from application logic where practical, so sources and rules can be reviewed or replaced.

## 7. Technology Direction

Current direction:

- Android first
- Kotlin
- Jetpack Compose
- Material 3 with a customized design system
- MVVM + Repository Pattern
- ViewModel + StateFlow
- Supabase for backend services, PostgreSQL, authentication, and real-time updates
- Room only where a defined local-persistence need exists
- Git and GitHub for version control

These choices do not authorize arbitrary dependency selection. Verify current compatibility, maintenance status, licenses, and version requirements before adding libraries. Record proposed dependencies and wait for approval when they materially affect the architecture.

## 8. Backend and Security Requirements

- Backend authorization is mandatory; hiding UI controls is not security.
- Design Supabase Row Level Security (RLS) policies for campaign membership and roles.
- Never put Supabase service-role keys or other privileged secrets in the Android client.
- Validate that a user is a campaign member and has the required role before allowing access or mutation.
- Treat the backend as the source of truth for shared campaign data.
- Realtime events are notifications/updates, not a substitute for authorization or persisted data.
- Do not claim offline changes will synchronize automatically unless an approved offline-sync design is implemented and tested.
- Handle connection failures and distinguish unsaved changes from successfully persisted changes.

## 9. UX and Visual Design

**Design `v0.4`** in [`docs/design/design.md`](docs/design/design.md) is the canonical visual foundation for this project (refer there for visual direction, themes, typography, color roles, assets, and layout baselines rather than duplicating the design system here).

- Align UI specifications, wireframes, and Compose implementation with [`docs/design/design.md`](docs/design/design.md) (`v0.4`), and do not introduce an alternate color palette, typography, or visual identity without approval.
- Create overall Information Architecture and navigation to accommodate all approved modules (**Phased / Modular UX**), while keeping first-release delivery focused on the **Core MVP — First Release**.
- Prioritize readability and efficient DM interactions during combat.

## 10. Documentation Standards

- Keep documentation in the repository so work can move between AI agents and team members.
- Use clear Markdown headings, concise explanations, and consistent terminology.
- Label decisions as `Agreed`, `Proposed`, or `Open Decision` when their status matters.
- Include rationale for important architectural and product decisions.
- Update affected documentation when an approved decision or implementation changes.
- Do not create duplicate documents with overlapping responsibilities without explaining why.
- Do not generate large sets of speculative documents merely to fill the directory structure.

## 11. Code and Repository Safety

- Inspect existing conventions before editing.
- Preserve existing files and user work.
- Do not reinitialize Git or rewrite repository history.
- Do not delete, rename, or overwrite files unless the task explicitly authorizes it.
- Do not commit, push, publish, deploy, or change remote configuration unless explicitly requested.
- Do not add credentials, tokens, private keys, or `.env` secrets to version control.
- Keep changes focused and reviewable.
- Avoid unnecessary abstractions and dependencies.

## 12. Skills and External Tools

Before installing or using a skill, library, agent tool, or external repository:

1. Verify that the repository exists and inspect its contents.
2. Check its license, maintenance status, compatibility, and installation instructions.
3. Identify whether it is an agent skill, developer tool, or runtime dependency.
4. Explain any API key, Docker, hosting, or paid-service requirements.
5. Avoid duplicate or overlapping skills.
6. Request approval before changing the repository or installing tools when the change is substantial.

Specific candidates previously requested for evaluation:

- `tt-a1i/archify` — architecture and diagram assistance
- `usestrix/strix` — security testing; only test systems the team owns or is explicitly authorized to assess
- `mem0ai/mem0` — AI memory; evaluating an agent skill does not mean integrating Mem0 into the MVP

Do not assume these candidates are approved or installed merely because they are listed here.

## 13. Definition of Done for a Task

A task is not complete merely because code was generated. Before reporting completion:

- The approved scope is implemented.
- Relevant validation has been run.
- No known critical regression is left unreported.
- Documentation is updated when needed.
- Changed files and test results are listed.
- Open questions and limitations are disclosed.
- The human team can review the result before the next task begins.
