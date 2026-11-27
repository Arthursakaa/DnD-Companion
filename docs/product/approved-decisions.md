# D&D Campaign Companion — Approved Product Decisions

**Status:** Working decision log  
**Last updated:** 18 November 2026  
**Coverage:** Decisions 1–94 and 96–104, plus scope and UX planning decisions (18 November 2026).

> This document records approved product decisions, not a complete technical specification. Small implementation details should use sensible defaults and be finalized during UX, architecture, or implementation only when needed. Do not reopen an approved decision without a clear reason and user approval.

## Product direction and foundation

- Product: D&D Campaign Companion for offline, in-person tabletop D&D sessions. It complements face-to-face play; it is not a replacement for it and is not intended to be a full online VTT.
- Online connectivity supports collaboration and real-time synchronization between DM and Players. The product is online-first, not full offline-first.
- Rules baseline: D&D 5e 2024.
- Platform: Android first, using Kotlin and Jetpack Compose.
- Backend: Supabase.
- Architecture direction: MVVM + Repository Pattern, ViewModel + StateFlow, Material 3 with a customized design system. Room may be used for local cache/persistence when needed.
- Supabase services may include PostgreSQL, Auth, PostgREST, Realtime, and Storage. Use a Kotlin Supabase client with a Ktor engine that supports WebSockets for Realtime.
- Git/GitHub for version control. Antigravity is the primary AI coding/planning agent; Claude Code may be used as a fallback.
- UX workflow: establish user flows, information architecture, screen inventory, and low-fidelity wireframes first; review them; then explore visual design with Stitch AI. *(Historical workflow note — reconciled 27 Nov 2026: visual design exploration and polished wireframes were executed directly in `docs/design/dnd-companion.figcraft` alongside exported PNGs.)*
- Visual art direction is undecided. Player experience should be character-focused/game-like; DM experience should prioritize information density and efficient control. Idle RPGs are inspiration, not a locked art style. *(Historical note — superseded in part by Product Owner visual approval in [`docs/design/design.md`](../design/design.md) §3.4 & §3.6 `v0.4`: **Warm Obsidian & Burnished Brass** Dark / **Illuminated Vellum & Bronze** Light + semi-realistic high-fantasy painterly art with subtle anime linework; Core MVP scope of basic avatars/simple cosmetics in Decision 19 remains unchanged.)*
- Future ideas, not MVP commitments: deeper modular 2D Character Creator, AI Co-DM, campaign marketplace, Character Hub, cosmetic shop, subscriptions.
- Human review-first workflow: AI may propose changes, but must not make major product/scope changes without approval.

## Approved decisions

### Roles, permissions, and campaign play

1. **DM and Player roles:** Roles are assigned per campaign membership, not globally. The same account can be DM in one campaign and Player in another.

2. **HP and Status Effect permissions:** DM has full control over character HP and Status Effects. Players can view real-time changes but cannot directly edit HP or effects; they communicate requested changes to the DM during the tabletop session. This does not grant the DM authority to edit a Player's global Character Profile.

3. **Monster visibility:** DM controls monster information. DM sees full data (HP, AC, statblock, abilities, weaknesses/resistances). Players see only information explicitly shared by the DM. Prefer per-field visibility rather than one global visible/hidden switch.

4. **Inventory and Equipment:** Hybrid global/campaign inventory. On joining a campaign, the DM determines which items from the character's Global Inventory may be brought in. Allowed items are copied into that campaign's Campaign Inventory. After admission, the Player manages their campaign inventory. Changes in one campaign do not affect another. Campaign inventory must be isolated per campaign, not a live pointer to global inventory. Exact item-use, transfer, consumption, and approval rules can be specified later.

5. **Character Level and XP:** DM manages XP and Level. Players can view but not change them. DM chooses XP-based or Milestone progression. Level-up requires DM approval.

6. **Rest:** DM starts and ends Short Rest and Long Rest. The system calculates recovery according to D&D 2024 rules, with DM able to review/correct it. Players may submit a Request Rest but cannot initiate rest or apply recovery themselves. Resource-specific implementation details can be defined later.

7. **Initiative Tracker:** DM manages combat participants, initiative order, turn advancement, rounds, and corrections. Both DM and Players can roll initiative digitally or enter physical dice results. Player-submitted rolls are immediately recorded and visible/synced without prior DM approval. The system sorts by result; DM retains final authority to correct results and order. Roll is d20 plus the relevant modifier under D&D 2024. Ties can be resolved manually by DM. Players cannot edit a recorded result; only DM can adjust it.

8. **Status Effects and Duration:** DM controls adding/removing effects. System tracks source and duration, supports turn/round/time-based durations, and can remind users near expiration/end. Standard conditions follow D&D 2024; DM may create custom campaign effects. Players can view but not directly modify effects. Distinguish Standard Conditions, Custom Effects (e.g. Burning), and Cosmetic Effects. Do not change HP/stats based solely on an effect name; each effect needs an explicit mechanical definition. Detailed automation can be deferred.

9. **Dice Roller:** Both DM and Players can use the in-app roller. Supports d4, d6, d8, d10, d12, d20; combinations (e.g. 2d6, 1d20 + 5, 4d8); modifiers; Advantage and Disadvantage; and Roll History. DM controls visibility: Public (all campaign members), Private (roller and DM), DM-Only (DM). Dice Roller is distinct from Initiative workflow, though both may share a rolling engine.

10. **Campaign Activity Log:** Automatically record important campaign changes. DM can view all activity. Players can view activity related to their own characters and public activities. Each entry includes timestamp and actor identity. Players cannot edit history. Dice Roll History remains separate.

11. **Campaign and Session Management:** One Campaign contains multiple Sessions. DM can start/end sessions and view each session's history. Character progress persists across sessions.

12. **Session Notes:** Hybrid. DM maintains official Session Notes. Each Player may create private notes for their character; these are visible only to the author, not even the DM. DM controls Player visibility of official notes.

13. **Quest Management:** DM manages main/campaign quests. Players may create personal character quests. DM can approve, reject, or integrate them into the campaign. Statuses: Not Started, In Progress, Completed, Failed. DM controls campaign quest status.

14. **NPC Management:** DM manages official campaign NPCs. Players may privately record encountered NPCs in their own notes and propose NPCs; DM decides whether proposals become official.

15. **Campaign Map:** DM manages the official campaign map and controls which maps/locations Players can see. Players may create private map markers and location notes visible only to themselves. Fog of War/progressive reveal may be future work.

16. **Character Relationship Management:** Players can record personal relationships for their characters. DM manages official relationships and world-level consequences involving campaign NPCs or other elements. Players may propose changes; DM decides which become official facts.

17. **Character Progression and Development:** System validates advancement against D&D 2024. DM may approve exceptions or grant campaign-specific special progression/abilities. Distinguish standard features from DM-granted features.

18. **Character Death and Resurrection:** System assists with D&D 2024 death mechanics such as Death Saving Throws. DM has final authority over narrative consequences, permanence of death, and resurrection decisions. System can track resurrection and sync character status.

19. **Character Customization and Appearance:** MVP starts with basic avatars and simple cosmetic choices. After core features stabilize, expand toward a modular 2D Character Creator with visual parts and equipment affecting appearance. Visual style remains undecided.

20. **Character Equipment and Visual Representation:** In MVP, equipment appears in inventory lists and stats. Later, supported equipped items may visually change the character in the modular 2D Character Creator. Keep mechanical equipment data separate from visual assets, while allowing future integration.

21. **Character Sheet Presentation:** RPG-style character dashboard is the primary view, with access to a complete D&D 2024-compatible traditional character sheet for detailed mechanics. Both views use the same character data source.

22. **Character Sheet Customization:** Limited dashboard customization: choose visible information, configure selected widgets, and reorder widgets using predefined layouts. No unrestricted freeform positioning. Personal display settings do not affect character data or other Players' dashboards.

23. **Character Information Visibility:** Basic information (name, avatar, Species, Class, Level) is visible to campaign members. Selected information (backstory, inventory, spell list, etc.) can be configured as public/private or for selected audiences by the Player. DM has necessary operational access for campaign management and mechanics. Private Player Notes remain private to their author.

24. **Character Creation Workflow:** Guided, step-by-step creation. Player can skip optional sections, save a draft, resume later, and edit through Character Detail. Validate choices against D&D 2024. Fields requiring DM approval follow campaign rules.

25. **Character Library Management:** Each Player has a global Character Library. A character can be used in multiple campaigns. Each campaign has separate Campaign Character State for HP, conditions, XP/progression, inventory, and other campaign-specific state. Changes in one campaign do not automatically affect another. Character Profile stores identity/base data; Campaign Character State stores campaign state.

26. **Character Deletion and Campaign Removal:** Player can remove a character from one campaign without deleting the global character. Global deletion is separate. If linked to active campaign/history, use protective confirmation and archive/retention so records are not broken. Prefer soft delete/archive for characters with campaign history; permanent deletion only when dependencies are absent.

27. **Campaign Membership and Player Replacement:** Players can leave according to campaign settings. DM can remove Players, invite replacements, and manage membership status. Former members' contribution history and campaign character records are retained. Membership status is separate from character ownership.

28. **DM Transfer and Campaign Ownership:** Campaign ownership can be transferred to another member. If current DM is inactive/unavailable, members may request replacement through an approval process according to campaign rules. Preserve campaign/session history, character progress, campaign inventory, quests, NPCs, monsters, and notes. Exact approval flow can be designed later.

29. **Campaign Privacy and Discovery:** MVP campaigns are invite-only, accessed by invite code or direct DM invitation. No public campaign catalog in MVP. Future: hybrid Private/Public campaigns with discovery and DM approval for join requests.

30. **Campaign Invitation System:** MVP uses one permanent invite code per campaign, reusable by multiple Players until DM disables or regenerates it. Possession of a code does not guarantee access; campaign state and membership conditions are checked. Code must be random and hard to guess. Regeneration invalidates the old code. Expiration, usage limits, and multiple codes may be future enhancements.

31. **Campaign Capacity:** System provides a recommended default capacity; DM can adjust within an allowed system range. Example values previously discussed (default 6, range 2–8) are suggestions, not finalized numeric limits.

32. **Campaign Lifecycle Management:** Core statuses are Active and Archived. DM may also mark a campaign Paused or Completed. Completed and Archived campaigns remain accessible for history.

33. **Campaign Deletion:** Hybrid approach. DM can archive at any time. Permanent deletion requires extra confirmation and safeguards for dependencies/important history. Retention rules can be detailed later.

34. **Campaign Session Scheduling:** DM owns the official schedule. Players can submit availability and suggest changes; DM publishes the final schedule.

35. **Session Attendance:** Players can check themselves in. DM can record, correct, or change attendance. Suggested statuses: Present, Late, Absent, Excused.

36. **Session Recap and Summary:** DM can write free-form recap or use a structured template. Players may contribute/suggest additions; DM publishes the official summary.

37. **Session Recap Visibility:** DM can set visibility per recap section. General events may be visible to all; secrets/plot twists can be restricted to DM or selected audiences.

38. **Campaign Notifications:** Each member can configure notification categories. DM can designate essential campaign notifications as mandatory.

39. **In-App Messaging:** MVP includes Campaign Chat for all members and private DM-to-Player communication. Scope is limited; this is not a full messaging platform.

40. **Message Attachments:** MVP chat is text-only, with no image/file attachments. Controlled attachments with type/size limits and DM permissions may be future work.

41. **Message Management:** MVP messages are immutable; authors cannot edit/delete them. Corrections are sent as new messages. Controlled edit/delete may be reconsidered later.

42. **Message Read Receipts:** MVP has no read receipts or indicators showing who read a message.

43. **Message Notifications:** Each member can independently enable/disable notifications for Campaign Chat and private DM-to-Player messages. Advanced per-campaign/conversation mute and exceptions may be future work.

44. **Campaign Member Directory:** MVP directory shows member name, avatar, and campaign role (DM or Player). Customizable directory may be future work.

45. **Campaign Member Profile:** Privacy-controlled member profiles. Members control which profile information other campaign members see. DM has access to information needed for campaign management under defined permissions. This is distinct from Character Profile.

46. **Campaign Announcements:** MVP allows DM to publish official announcements visible to all campaign members; Players can read only. Separate from Campaign Chat.

47. **Announcement Management:** DM can edit, delete, and pin announcements. System retains change history.

48. **Campaign Rules and House Rules:** DM can write free-form rules or use structured templates/categories (Combat, Character Creation, Rest, Homebrew, etc.). Players can view; DM can update. Distinguish standard D&D 2024 rules from House Rules.

49. **House Rules Change Notification:** MVP has no automatic notification when DM changes House Rules; Players check the rules page. Selective notifications may be future work.

50. **Campaign Resource Library:** MVP stores/organizes text references such as lore, world information, history, factions, terminology, and extra rules. Advanced library with images, documents, maps, attachments, categories, and visibility controls is future work.

51. **Resource Library Access and Visibility:** DM manages the library and sets visibility per resource. Players see only authorized resources; general lore may be public and secrets DM-only.

52. **Resource Library Search and Organization:** MVP uses predefined system categories and search by title or text content. Custom categories/tags/subcategories/linked references may be future work.

53. **Resource Library Version History:** MVP stores basic change history per resource, including timestamp and DM editor identity; DM can view previous versions. Diff/restore are future enhancements.

54. **Campaign World Timeline:** MVP is an ordered list of world events with in-world date/period, title, and description. Event relations, eras, hidden events, and advanced visibility are future possibilities.

55. **World Timeline Visibility:** DM sets visibility per event. General history can be public; secret events can be DM-only.

56. **World Timeline Date System:** Hybrid date support: structured year/month/day for defined calendars and free-form text for uncertain or era-based periods. System sorts structured dates chronologically; DM manually orders free-form periods when needed.

57. **Campaign World Calendar Management:** Built-in default calendar plus custom calendars. DM can use the default or create a campaign-specific calendar with month names, days per month, and months per year. Each campaign calendar is independent and works with free-form timeline dates.

58. **In-Game Time Tracking:** No dedicated in-game clock/calendar tracking in MVP. DM manually records dates/periods in World Timeline. Basic manual clock/calendar and automatic progression are future roadmap items.

59. **Campaign Calendar Events:** Festivals, holidays, commemorations, and important events are recorded in World Timeline only in MVP. No separate calendar-event feature.

60. **Campaign Calendar Display:** MVP uses chronological World Timeline list only. No monthly/weekly/yearly calendar display; visual calendar may be future work.

61. **Campaign Lore and Worldbuilding Editor:** MVP uses predefined categories such as History, Location, Faction, Culture, Religion, and Politics. Each entry has title and description. Custom categories, linked entries, images, and richer relationships are future work.

62. **Worldbuilding Visibility:** DM configures each entry as Public (all Players), DM Only, or Selected Players.

63. **Worldbuilding Search and Organization:** MVP uses predefined categories and search by title/description. Advanced tags, subcategories, and custom grouping are future work.

64. **Worldbuilding Version History:** MVP stores basic change history per entry, timestamp, and DM identity; DM can view previous versions. Diff/restore/revision notes are future work.

65. **NPC Detail Management:** MVP NPC fields: name, avatar, short description, and DM Notes. Structured roles/species/location/relationships/status and advanced statblocks/abilities/inventory/relationship graphs/interaction history are future work.

66. **NPC Visibility:** DM configures each NPC as Public, DM Only, or Selected Players.

67. **NPC Search and Organization:** MVP categories are Ally, Enemy, Neutral, Unknown; search by name. Custom tags/filters are future work.

68. **NPC Version History:** MVP stores basic change history per NPC, timestamp, and DM identity; DM can view previous versions. Diff/restore/revision notes are future work.

69. **NPC Relationship Management:** MVP records relationships in NPC description/DM Notes. No dedicated relationship system. Basic links and advanced graph are future work.

70. **NPC Interaction History:** MVP records interactions in NPC description or DM Notes. No dedicated interaction-history feature. Structured log/integrations are future work.

71. **Location Detail Management:** MVP location fields: name, image/illustration, short description, and DM Notes. Structured/advanced location data is future work.

72. **Location Visibility:** DM configures each location as Public, DM Only, or Selected Players.

73. **Location Search and Organization:** MVP categories: City, Village, Dungeon, Forest, Kingdom; search by name. Advanced tags, filters, and hierarchy are future work.

74. **Location Version History:** MVP stores basic change history per location, timestamp, and DM identity; DM can view previous versions. Diff/restore/revision notes are future work.

75. **Location Relationship Management:** MVP records relationships between locations manually in description/DM Notes. No dedicated location-link/geographic relation system.

76. **Location Exploration and Discovery Tracking:** DM can mark each location Discovered or Visited for the whole party; Players see statuses. Individual discovery tracking (who/when) is future work.

77. **Map Marker Management:** DM creates/manages official markers. Players can create private markers visible only to themselves and propose official markers subject to DM approval.

78. **Map Marker Detail and Categories:** MVP marker fields are name, position on map, and short description. Categories, icons, custom icons, images, links to NPC/Quest, and visit notes are future work.

79. **Map Marker Visibility:** Markers inherit parent map visibility by default; DM can override visibility per marker. Visibility values: Public, DM Only, Selected Players.

80. **Map Marker Editing Permissions:** Only DM can edit/delete official markers. Players manage their own private markers and may submit proposals to DM.

81. **Map Marker Discovery Behavior:** DM configures each official marker's pre-discovery behavior: Hidden (fully concealed) or Unrevealed (shown as a mysterious marker without name/details). Works alongside party-wide discovery tracking and marker visibility.

82. **Map Zoom and Navigation:** MVP supports zoom in/out and pan/drag for DM and Players. Advanced map hierarchy (World, Region, City, Dungeon) is future work.

83. **Map Upload and Storage:** MVP supports multiple map images per campaign (e.g. World, Regional, City, Dungeon); DM chooses active map. Each map has its own markers and visibility. Advanced folders/categories, versioning, image quality management, and map links are future work.

84. **Map Image Replacement and Version History:** MVP replaces the previous map image when DM uploads a replacement; no image version history.

85. **Numbering note:** Decision 85's exact title and approved content were not present in the compact decision summary used to compile this document. It is intentionally left unfilled rather than inventing a decision. Reconcile against the original conversation before treating this log as a complete numbered archive.

86. **Map Marker Persistence When Replacing Map Image — Option C:** Preserve existing markers when the map image is replaced. Keep their positions as initial positions and allow DM to adjust them if the new image has different dimensions, aspect ratio, or composition. Marker visibility and discovery settings remain. Prefer normalized/relative marker coordinates rather than pixel-only coordinates.

87. **Map Image Format and Upload Restrictions — Option B:** MVP supports JPG, JPEG, PNG, and WebP. Apply a file-size limit; exact limit is deferred until Supabase Storage configuration. Reject unsupported formats. Automatic validation/compression/advanced optimization and additional formats are future enhancements.

88. **Map Image Resolution and Display Quality — Option B:** Retain the original uploaded map image and optionally provide a lighter optimized version for normal display. Use the original when higher detail is needed. Automatic multi-resolution selection based on zoom is future work.

89. **Map Loading Strategy — Option B:** Load a lighter map image first, then load a higher-quality version when needed. Tile-based loading is a future enhancement.

90. **Map Loading Placeholder and Feedback — Option B:** Show a map-like placeholder while the image loads, then replace it with the actual image when ready. Progressive loading feedback is future work.

91. **Map Loading Error Handling — Option B:** If loading fails, show an error state in the map area, retain the map name/context, and provide Retry. Automatic fallback to a lighter image or local cache is a future enhancement.

92. **Map Cache Strategy — Option B:** Previously viewed map images are stored in temporary device cache. The operating system may clear the cache when storage is needed. This is a performance optimization only, not full offline map support.

93. **Map Cache Invalidation — Option C:** Use version-based cache management. Each map image has a unique version/identifier; cache entries are associated with that version. A replacement uses a new cache entry, and old entries can be cleaned up.

94. **Map Cache Storage Limit — Option B:** Use a fixed application cache limit. When the limit is reached, old cache entries may be cleaned up. Exact size is deferred until testing.

## Workflow adjustment agreed on 18 November 2026

The decision process had become too granular. From this point forward:

- Prioritize high-impact product decisions that affect scope, permissions, user experience, or wireframe structure.
- Do not create a separate product decision for every small technical detail.
- Bundle minor implementation details into sensible defaults or defer them to UX/technical design/implementation.
- Do not continue map-loading/cache micro-decisions unless a real blocker emerges.
- Move toward UX planning: core DM/Player user flows, navigation structure, screen inventory, screen content/actions, then low-fidelity wireframes for review before Stitch AI visual exploration.
- Keep the review-first approach: do not create or modify project files or make major scope changes without explicit approval.

## Scope and UX planning decisions (18 November 2026)

Two high-level planning decisions were approved without renumbering Decisions 1–94:

- **UX Planning — Option 1 (Phased / Modular UX):** Design the overall Information Architecture and navigation to accommodate all approved product modules in the future, while focusing the initial screen inventory, user flows, and detailed low-fidelity wireframes on the core features needed for the first release. Supporting modules will be detailed in later UX phases; this does not reject or remove any previously approved capability.
- **Release Strategy — Option A (Core MVP First):** Deliver only the essential core features needed to support an actual in-person D&D session in the first usable release. Approved supporting modules (such as Quests, NPCs, Campaign Reference Maps & Markers, Worldbuilding, Timeline/Calendar, In-App Messaging, Scheduling/Attendance, Session Recaps, Announcements, House Rules, and Resource Library) remain documented as approved **Post-Release Development** roadmap requirements rather than first-release blockers.

## Final MVP release classification decisions (96–104)

Following the Product Owner review of boundary features, the following release classifications are approved (preserving all long-term product directions in Decisions 1–94):

96. **In-App Dice Roller — Option A:** Complete Dice Roller (full interface, advanced roll combinations, modifiers, Advantage/Disadvantage, visibility controls, and Roll History) is **Post-Release**. Digital Initiative Roll (`d20 + modifier`) remains in **Core MVP** and is integrated with the Initiative Tracker.

97. **Inventory & Equipment — Option A:** **Core MVP** includes a basic character inventory/equipment list where Players can view their campaign inventory and equipment. The full Global Inventory → DM approval → Campaign Inventory copy workflow is **Post-Release**. Preserve an extensible data model for future hybrid inventory functionality.

98. **Character Level & XP / Milestone — Option A:** **Core MVP** stores and displays Character Level, and the DM can manually update Level. Full XP/Milestone tracking, automatic progression validation, and the level-up approval workflow are **Post-Release**.

99. **Short Rest & Long Rest — Option A:** Short Rest and Long Rest workflows (including Request Rest and automatic recovery calculations) are entirely **Post-Release**. In **Core MVP**, the DM updates HP and character status manually.

100. **Death Saving Throws & Resurrection — Option A:** Death Saving Throws are included in **Core MVP**; results are stored and synchronized, and the DM retains final authority over death-related outcomes and narrative consequences. Resurrection tracking and workflows are **Post-Release**.

101. **Multi-Session Tracking & History — Option B:** **Core MVP** includes simple Session Management: the DM can start and end a Session, the DM can view the campaign's Session list, and Campaign and Character State persist across sessions. Detailed Session History, official session notes, recaps, and advanced statistics are **Post-Release**.

102. **Campaign Activity Log — Option A:** A dedicated Campaign Activity Log is **Post-Release**. **Core MVP** relies on Real-Time Sync for current state changes. Keep Dice Roll History separate from Campaign Activity Log.

103. **Character Notes & Official Session Notes — Option A:** **Core MVP** includes simple private Character Notes for each Player; private notes are visible only to their author (not visible to the DM). DM-managed Official Session Notes and visibility controls are **Post-Release**.

104. **Dashboard Customization & Character Privacy — Option A:** **Core MVP** uses a standard RPG-style Character Dashboard with no widget rearrangement or layout selection in the first release. Basic character information is visible to campaign members; additional character information uses simple Public/Private visibility, while the DM retains necessary operational access. Advanced dashboard customization and granular audience controls are **Post-Release**.

## Notes and follow-up

- This is a product decision log, not a detailed database schema, API contract, security specification, or implementation plan.
- The exact numeric campaign capacity, map upload file-size limit, and map cache size remain undecided.
- Decision 85's original content is unavailable in the current repository and conversation records; do not invent it unless reconciled from the original source.
- Decision 95 is absent from the available repository sources (numbered records move from Decision 94 through the unnumbered 18 November 2026 workflow and scope decisions to Decision 96); do not invent or reconstruct it unless reconciled from the original source.
- D&D 5e 2024 rules/monster data source, licensing verification, and exact character creation field specifications remain open follow-up items (proposed baseline: SRD 5.2.1 CC BY 4.0 in `docs/design/design.md` §15.1).
- Phase 3 UX confirmations approved by Product Owner (27 November 2026): (1) under **Decision 100**, Core MVP **Death Saving Throws** input is **DM-only via `MOD-01`** (Players view real-time synced state only while rolling physically at the table); (2) under **Decision 32**, Core MVP exposes **`Active` and `Archived`** campaign statuses only (`Paused` and `Completed` are deferred out of Core MVP).
- Low-priority technical details should not block design review or technical planning.
