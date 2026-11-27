# Panduan & Prompt Pembuatan Aset ChatGPT (`D&D Campaign Companion`)

Dokumen ini berisi **Master Style Prompt** dan daftar lengkap **prompt siap salin-tempel (copy-paste)** untuk ChatGPT (GPT Image) guna melengkapi seluruh aset visual **Core MVP (`SRD 5.2.1`, 2024 ruleset)** agar konsisten dengan kanon **`Design v0.4`** (*Warm Obsidian & Burnished Brass*).

> [!IMPORTANT]
> **Cara Pakai di ChatGPT agar Hasil Konsisten & Tidak "AI Slop":**
> 1. Buka satu thread chat baru khusus per kategori (mis. satu chat untuk *Species/Class*, satu chat untuk *Gear Icons*, satu chat untuk *Monsters*).
> 2. **Selalu upload 1–2 aset kanon yang sudah disetujui** sebagai gambar referensi ke ChatGPT di pesan pertama, misalnya:
>    - Untuk potret kartu 3:4: [`species-elf-card.jpg`](generated/species-elf-card.jpg) atau [`class-fighter-card.jpg`](generated/class-fighter-card.jpg)
>    - Untuk full-body showcase: [`hero-lyra-fullbody.jpg`](generated/hero-lyra-fullbody.jpg)
>    - Untuk ikon equipment: [`gear-longbow.jpg`](generated/gear-longbow.jpg)
>    - Untuk token monster: [`monster-owlbear.jpg`](generated/monster-owlbear.jpg)
> 3. Paste **Master Style Lock** di pesan pertama, lalu kirim **1–2 prompt per giliran** (jangan 10 gambar sekaligus dalam 1 prompt agar kualitas detail & konsistensi rasio terjaga).
> 4. Simpan hasil dengan nama file yang persis tercantum di bawah ke [`docs/design/assets/generated/`](generated/), lalu periksa ukurannya (dan catat di [`ATTRIBUTIONS.md`](ATTRIBUTIONS.md)).

---

## 0. Master Style Lock (Kirim di Awal Chat ChatGPT)

Salin blok ini terlebih dahulu saat memulai sesi ChatGPT baru (sambil melampirkan 1 gambar referensi dari folder `generated/`):

```text
You are generating production starter game art for an Android D&D 5e (2024) Tabletop Companion app.
Match the exact visual style of the attached reference image(s).

MASTER ART DIRECTION LOCKS:
- Style: Hand-painted semi-realistic dark high-fantasy RPG sourcebook digital illustration with crisp, subtle ink contour linework and refined painterly gouache/oil brushwork + subtle fine canvas texture.
- Palette: Strictly anchored to Warm Obsidian (#12100E), Smoked Espresso (#151210), Dark Walnut Leather, Muted Verdigris (#3A6B57), Aged Steel, and subtle Burnished Brass (#D4A853) metallic accents.
- Lighting: Single warm directional key light from upper-left with subtle burnished-brass rim light separating the subject cleanly from a plain, dark smoky warm-charcoal (#151210) matte background.
- Strictly AVOID: Glossy 3D CGI renders, plastic airbrushed skin, neon cyberpunk glows, blinding lens flares, floating magic particle spam, busy scenery backgrounds, chibi proportions, UI borders/frames, text, letters, numbers, signatures, or watermarks.

Confirm you understand these style locks and wait for my first asset prompt.
```

---

## 1. Melengkapi Kartu Species `SRD 5.2.1` (3:4 Portrait · `SCR-G06` Step 1)

**Sudah tersedia (`6/9`):** `human`, `elf`, `dwarf`, `tiefling`, `dragonborn`, `orc`.  
**Sisa yang dibutuhkan (`3/9`):**

### 1.1 Gnome → simpan sebagai `species-gnome-card.jpg`
```text
Generate ONE bespoke tabletop RPG character card illustration matching the Master Art Direction Locks and attached reference image.
Aspect Ratio: Portrait 3:4.

SUBJECT: A clever, warm-eyed Rock Gnome tinkerer/scholar (distinct pointed gnome ears, tousled chestnut-auburn hair, expressive bright curious eyes, small brass magnifying monocle tucked on collar—not over face) wearing an olive-brown leather apron vest over a dark charcoal wool tunic, brass tool buckles, and small stitched leather belt pouches.
VIEW & FRAMING: Three-quarter waist-up portrait, torso angled 30 degrees to the viewer's right, head turned gently toward camera, eye-level camera, centered horizontally with generous headroom (15% empty dark space at top) and clean fade into shadow along the bottom 20% for UI text placement.
LIGHTING & BG: Plain dark smoky warm-charcoal (#151210) matte background, upper-left warm key light, subtle burnished-brass rim light on shoulders.
EXCLUDE: ZERO text, ZERO letters, ZERO UI frames, ZERO glowing particles, ZERO busy workshop scenery.
```

### 1.2 Goliath → simpan sebagai `species-goliath-card.jpg`
```text
Generate ONE bespoke tabletop RPG character card illustration matching the Master Art Direction Locks and attached reference image.
Aspect Ratio: Portrait 3:4.

SUBJECT: A towering, stoic Stone Goliath warden (tall muscular broad-shouldered build, smooth slate-gray stone-toned skin with subtle pale geometric tribal markings across brow and neck, bald head or short cropped dark braid, calm resolute amber eyes) wearing heavy fur-trimmed dark charcoal pelt cloak pinned with a hammered bronze clasp over darkened iron-and-leather shoulder armor.
VIEW & FRAMING: Three-quarter waist-up portrait, torso angled 30 degrees to the viewer's right, head turned gently toward camera, eye-level camera, centered horizontally with generous headroom (15% empty dark space at top) and clean fade into shadow along the bottom 20% for UI text placement.
LIGHTING & BG: Plain dark smoky warm-charcoal (#151210) matte background, upper-left warm key light, subtle burnished-brass rim light tracing the broad fur shoulder and jawline.
EXCLUDE: ZERO text, ZERO letters, ZERO UI frames, ZERO glowing runes, ZERO snowy mountain background.
```

### 1.3 Halfling → simpan sebagai `species-halfling-card.jpg`
```text
Generate ONE bespoke tabletop RPG character card illustration matching the Master Art Direction Locks and attached reference image.
Aspect Ratio: Portrait 3:4.

SUBJECT: An agile, cheerful yet alert Halfling traveler (youthful adult proportions, warm sunlit olive complexion, wavy dark-honey hair, sharp observant hazel eyes, faint smirk) wearing a layered moss-green wool hooded travel cloak, dark oiled leather jerkin with brass buttons, and a weathered satchel strap across the chest.
VIEW & FRAMING: Three-quarter waist-up portrait, torso angled 30 degrees to the viewer's right, head turned gently toward camera, eye-level camera, centered horizontally with generous headroom (15% empty dark space at top) and clean fade into shadow along the bottom 20% for UI text placement.
LIGHTING & BG: Plain dark smoky warm-charcoal (#151210) matte background, upper-left warm key light, subtle burnished-brass rim light separating the hood from the backdrop.
EXCLUDE: ZERO text, ZERO letters, ZERO UI frames, ZERO childlike caricature, ZERO glowing sparkles, ZERO busy tavern/shire background.
```

---

## 2. Melengkapi Kartu Class `SRD 5.2.1` (3:4 Portrait · `SCR-G06` Step 2 & `SCR-G05`)

**Sudah tersedia (`4/12`):** `fighter`, `rogue`, `wizard`, `cleric`.  
**Sisa yang dibutuhkan (`8/12`):**

### 2.1 Barbarian → simpan sebagai `class-barbarian-card.jpg`
```text
Generate ONE bespoke tabletop RPG Class card illustration matching the Master Art Direction Locks and attached reference image.
Aspect Ratio: Portrait 3:4.

SUBJECT: A fierce Human/Northlander Barbarian warrior (rugged weathered features, braided dark-iron beard/hair, intense focused gaze, faint battle scar) wearing thick dark wolf-pelt mantle draped over hardened boiled leather shoulder harness with hammered bronze studs, gripping the wrapped iron shaft of a heavy double-bit greataxe resting against the right shoulder.
VIEW & FRAMING: Three-quarter waist-up portrait, torso angled 30 degrees right, head toward camera, 15% empty dark headroom at top, clean shadow vignette fade at bottom 20%.
LIGHTING & BG: Plain dark smoky warm-charcoal (#151210) matte background, warm upper-left key light, burnished-brass rim light on axe edge and fur.
EXCLUDE: ZERO text, ZERO UI frames, ZERO red rage lightning/fire effects, ZERO gore, ZERO busy background.
```

### 2.2 Bard → simpan sebagai `class-bard-card.jpg`
```text
Generate ONE bespoke tabletop RPG Class card illustration matching the Master Art Direction Locks and attached reference image.
Aspect Ratio: Portrait 3:4.

SUBJECT: A charismatic Half-Elf Bard storyteller (warm expressive eyes, slight confident smile, layered chestnut hair) wearing an understated tailored dark burgundy-ochre and charcoal velvet doublet with subtle burnished-brass embroidery along the lapel, cradling the carved wooden neck of an antique acoustic lute across the torso.
VIEW & FRAMING: Three-quarter waist-up portrait, torso angled 30 degrees right, head toward camera, 15% empty dark headroom at top, clean shadow vignette fade at bottom 20%.
LIGHTING & BG: Plain dark smoky warm-charcoal (#151210) matte background, warm upper-left key light, subtle brass rim light tracing lute curves and collar.
EXCLUDE: ZERO text, ZERO floating musical notes, ZERO glowing neon magic, ZERO garish bright jester colors, ZERO UI borders.
```

### 2.3 Druid → simpan sebagai `class-druid-card.jpg`
```text
Generate ONE bespoke tabletop RPG Class card illustration matching the Master Art Direction Locks and attached reference image.
Aspect Ratio: Portrait 3:4.

SUBJECT: A serene Elf/Human Druid keeper of the wild (braided hair woven with dried oak leaves and leather cord, calm wise moss-green eyes) wearing layered moss-verdigris woven linen, dark bark-toned leather armor panels, and a gnarled seasoned oak quarterstaff topped with a carved brass crescent and small mistletoe sprig held upright.
VIEW & FRAMING: Three-quarter waist-up portrait, torso angled 30 degrees right, head toward camera, 15% empty dark headroom at top, clean shadow vignette fade at bottom 20%.
LIGHTING & BG: Plain dark smoky warm-charcoal (#151210) matte background, warm upper-left key light, subtle brass rim light on staff and cloak folds.
EXCLUDE: ZERO text, ZERO neon green glowing vines, ZERO fairy sparkles, ZERO forest background, ZERO UI frames.
```

### 2.4 Monk → simpan sebagai `class-monk-card.jpg`
```text
Generate ONE bespoke tabletop RPG Class card illustration matching the Master Art Direction Locks and attached reference image.
Aspect Ratio: Portrait 3:4.

SUBJECT: A disciplined Monk martial artist (serene focused expression, neatly tied topknot or short dark hair, lean athletic build) wearing layered dark slate-charcoal and muted saffron-ochre wrapped monastic robes tied with a braided hemp-and-brass sash, forearm wrapped in weathered linen hand-wraps with one calm raised guard fist near chest.
VIEW & FRAMING: Three-quarter waist-up portrait, torso angled 30 degrees right, head toward camera, 15% empty dark headroom at top, clean shadow vignette fade at bottom 20%.
LIGHTING & BG: Plain dark smoky warm-charcoal (#151210) matte background, warm upper-left key light, subtle burnished-brass rim light on shoulder sash and wrapped knuckles.
EXCLUDE: ZERO text, ZERO glowing ki fire/aura blasts, ZERO temple background, ZERO plastic skin, ZERO UI borders.
```

### 2.5 Paladin → simpan sebagai `class-paladin-card.jpg`
```text
Generate ONE bespoke tabletop RPG Class card illustration matching the Master Art Direction Locks and attached reference image.
Aspect Ratio: Portrait 3:4.

SUBJECT: A noble Paladin knight (composed resolute expression, dark swept hair, faint cheekbone scar) wearing fluted dark gunmetal plate gorget and pauldrons trimmed with geometric burnished brass filigree over a dark charcoal surcoat bearing an understated brass shield-and-star clasp, hand resting on the crossguard of an upright longsword.
VIEW & FRAMING: Three-quarter waist-up portrait, torso angled 30 degrees right, head toward camera, 15% empty dark headroom at top, clean shadow vignette fade at bottom 20%.
LIGHTING & BG: Plain dark smoky warm-charcoal (#151210) matte background, warm upper-left key light, crisp brass rim light on plate armor bevels.
EXCLUDE: ZERO text, ZERO blinding white halos or god-beams, ZERO glossy chrome CGI reflections, ZERO cathedral background, ZERO UI frames.
```

### 2.6 Ranger → simpan sebagai `class-ranger-card.jpg`
```text
Generate ONE bespoke tabletop RPG Class card illustration matching the Master Art Direction Locks and attached reference image.
Aspect Ratio: Portrait 3:4.

SUBJECT: A sharp-eyed Wood Elf Ranger scout (braided dark hair, alert amber eyes, poised stance) wearing oiled dark brown leather brigandine under a weathered moss-verdigris hooded cloak pinned with brass clasps, leather quiver strap across chest, and the curved upper limb of a yew longbow held cleanly at the shoulder.
VIEW & FRAMING: Three-quarter waist-up portrait, torso angled 30 degrees right, head toward camera, 15% empty dark headroom at top, clean shadow vignette fade at bottom 20%.
LIGHTING & BG: Plain dark smoky warm-charcoal (#151210) matte background, warm upper-left key light, subtle burnished-brass rim light on cloak hood and bow.
EXCLUDE: ZERO text, ZERO forest foliage background, ZERO glowing arrow tips, ZERO UI frames.
```

### 2.7 Sorcerer → simpan sebagai `class-sorcerer-card.jpg`
```text
Generate ONE bespoke tabletop RPG Class card illustration matching the Master Art Direction Locks and attached reference image.
Aspect Ratio: Portrait 3:4.

SUBJECT: An enigmatic Dragonborn or Human Sorcerer (composed intense gaze, subtle faint burnished-gold geometric scale-like sheen near temple/collarbone) wearing a sweeping high-collared midnight-crimson and obsidian coat trimmed with burnished brass filigree, one hand slightly raised holding a restrained ember-amber arcane spark (warm candlelight intensity, NOT blinding).
VIEW & FRAMING: Three-quarter waist-up portrait, torso angled 30 degrees right, head toward camera, 15% empty dark headroom at top, clean shadow vignette fade at bottom 20%.
LIGHTING & BG: Plain dark smoky warm-charcoal (#151210) matte background, upper-left key light plus subtle warm amber underlight on fingertips.
EXCLUDE: ZERO text, ZERO neon magenta/cyan plasma explosions, ZERO lens flares, ZERO UI frames.
```

### 2.8 Warlock → simpan sebagai `class-warlock-card.jpg`
```text
Generate ONE bespoke tabletop RPG Class card illustration matching the Master Art Direction Locks and attached reference image.
Aspect Ratio: Portrait 3:4.

SUBJECT: A mysterious Tiefling or Human Warlock (piercing calm golden eyes, dark raven hair, composed expression) wearing layered dark obsidian-plum and charcoal traveler vestments fastened with a tarnished brass crescent talisman, cradling a weathered leather-bound tome clasped in tarnished iron chains against one arm.
VIEW & FRAMING: Three-quarter waist-up portrait, torso angled 30 degrees right, head toward camera, 15% empty dark headroom at top, clean shadow vignette fade at bottom 20%.
LIGHTING & BG: Plain dark smoky warm-charcoal (#151210) matte background, warm directional key light from upper-left with subtle verdigris-brass rim reflection.
EXCLUDE: ZERO text, ZERO demonic neon flames, ZERO skulls/gore spam, ZERO readable occult text, ZERO UI borders.
```

---

## 3. Full-Body Hero Showcase Starter Art (9:16 atau 2:3 · `SCR-P01` Hero Stage)

Saat ini sudah ada `3` full-body showcase (`hero-lyra-fullbody.jpg` Ranger, `hero-bram-fullbody.jpg` Fighter, `hero-kaelith-fullbody.jpg` Arcanist). Gunakan prompt template di bawah agar semua hero berdiri penuh dari kepala hingga sepatu bot di tengah bingkai lengkung *Hero Showcase* `SCR-P01`:

**Daftar target yang disarankan (`6` prioritas):**
- `hero-cleric-fullbody.jpg` — Human Cleric (scale mail + parchment-ochre tabard + flanged steel-brass mace & round shield)
- `hero-rogue-fullbody.jpg` — Half-Elf Rogue (charcoal leather jerkin + draped slate hood/scarf + dual parrying daggers)
- `hero-paladin-fullbody.jpg` — Human/Dragonborn Paladin (darkened plate + brass-trimmed surcoat + greatsword grounded point-down)
- `hero-barbarian-fullbody.jpg` — Goliath Barbarian (wolf-pelt mantle + leather harness + two-handed greataxe held ready)
- `hero-wizard-fullbody.jpg` — Elf/Human Wizard (brass-embroidered midnight scholar coat + open grimoire + brass-ringed oak staff)
- `hero-bard-fullbody.jpg` — Half-Elf Bard (burgundy-ochre & charcoal travel doublet + slung lute + rapier at hip)

**Template Prompt Full-Body (ganti `[CHARACTER_DESCRIPTION]` dengan salah satu di atas):**
```text
Generate ONE full-body standing RPG character showcase illustration matching the Master Art Direction Locks and the attached full-body hero reference.
Aspect Ratio: Vertical 2:3 (or 9:16).

SUBJECT: [CHARACTER_DESCRIPTION]
POSE & FRAMING: Full-body standing head-to-toe (boots clearly visible, NOT cut off at knees), heroic idle RPG stance turned 30 degrees to the viewer's right, balanced grounded posture on a subtle dark stone shadow under the boots. Generous empty dark space above head (12%) and below boots (10%) so the figure sits centered cleanly inside a mobile arched alcove frame.
ART DIRECTION & BG: Hand-painted semi-realistic dark high-fantasy RPG illustration with subtle ink contour lines. Plain, clean dark warm-obsidian matte background (#14110F) with a soft dark vignette and zero distracting scenery.
EXCLUDE: ZERO text, ZERO UI pedestals/circles/health bars, ZERO floating magic particles, ZERO cropped head or feet.
```

---

## 4. SRD 5.2.1 Origin Background Header Vignettes (16:9 Landscape · `SCR-G06`)

Memberi nuansa buku aturan D&D 2024 saat pemain memilih salah satu dari **4 Origin Backgrounds** resmi SRD 5.2.1 (`Acolyte`, `Criminal`, `Sage`, `Soldier`):

- **`bg-acolyte.jpg` (Acolyte):**
  `16:9 atmospheric dark fantasy still-life vignette of an ancient stone temple altar bathed in warm beeswax candlelight: a weathered brass incense censer, bound leather prayer codex, and carved sun emblem resting on dark obsidian slate. Hand-painted gouache & ink, no characters, no text.`
- **`bg-criminal.jpg` (Criminal):**
  `16:9 atmospheric dark fantasy still-life vignette on a worn dark oak tavern corner table: rolled parchment street map, brass-handled lockpicks in a leather roll, hooded lantern casting warm amber glow, and a dark steel dagger. Hand-painted gouache & ink, no characters, no text.`
- **`bg-sage.jpg` (Sage):**
  `16:9 atmospheric dark fantasy still-life vignette of an arched scholar's desk in warm candlelight: stacked leather-bound tomes, brass armillary sphere, inkwell with quill, and unrolled celestial scroll. Hand-painted gouache & ink, no characters, no text, no readable writing.`
- **`bg-soldier.jpg` (Soldier):**
  `16:9 atmospheric dark fantasy still-life vignette of a war-camp field table bathed in warm campfire light: dented steel helm, rolled leather campaign dispatch, weathered sword hilt, and brass insignia pin on dark wool. Hand-painted gouache & ink, no characters, no text.`

---

## 5. Equipment & Gear Icons (1:1 Square · `SCR-P01` & `SCR-P02` Gear Tab)

**Sudah tersedia (`8`):** `cloak`, `dagger`, `greatsword`, `healing-potion`, `heater-shield`, `leather-armor`, `longbow`, `spellbook`.  
**Template Prompt Gear (gunakan template ini + tabel item di bawah, sambil melampirkan `gear-longbow.jpg` sebagai referensi):**

```text
Generate ONE square RPG inventory item icon matching the Master Art Direction Locks and attached gear icon reference.
Aspect Ratio: 1:1 Square.

SUBJECT: [ITEM_DESCRIPTION], centered cleanly at a 45-degree diagonal or front-three-quarter presentation with 15% dark margin around all edges so it never clips inside a rounded square slot.
LIGHTING & BG: Hand-painted semi-realistic RPG inventory icon with crisp ink contour lines, warm upper-left directional highlight, subtle burnished-brass edge glint, set on a plain dark warm-obsidian matte background (#1A1714) with a soft dark vignette.
EXCLUDE: ZERO UI slot frames, ZERO borders, ZERO rarity stars/glows, ZERO text, ZERO numbers, ZERO hands holding the item.
```

**Daftar `[ITEM_DESCRIPTION]` (12 item starter SRD 5.2.1):**
1. `gear-quarterstaff.jpg` → *A seasoned dark-oak quarterstaff wrapped at the grip with stitched brown leather and capped at both ends with simple hammered brass ferrules.*
2. `gear-mace.jpg` → *A flanged dark steel ceremonial combat mace with subtle burnished brass collar rings and a leather-wrapped grip.*
3. `gear-greataxe.jpg` → *A heavy bearded forged-steel greataxe with subtle geometric brass inlays along the iron head and a scarred ash-wood shaft.*
4. `gear-rapier.jpg` → *An elegant slender steel rapier with a swept burnished-brass basket hilt and dark leather wire-wrapped grip.*
5. `gear-plate-armor.jpg` → *A darkened hammered steel breastplate and pauldrons chest armor piece with burnished brass trim and dark leather buckle straps.*
6. `gear-scale-mail.jpg` → *A layered overlapping dark iron scale-mail hauberk with weathered walnut leather shoulder straps and brass buckles.*
7. `gear-quiver-arrows.jpg` → *An embossed dark brown leather hip quiver filled with wooden-shafted fletched arrows with steel bodkin tips and brass quiver trim.*
8. `gear-explorer-pack.jpg` → *A rugged weathered brown leather adventurer's backpack with brass buckles, rolled charcoal bedroll strapped on top, and a small brass lantern clipped to the side.*
9. `gear-thieves-tools.jpg` → *An unrolled dark suede pocket tool wrap holding tarnished steel lockpicks, a small brass file, tension wrenches, and miniature folding calipers.*
10. `gear-lute.jpg` → *A finely crafted medieval wooden lute with warm amber-mahogany ribs, carved brass soundhole rosette, and tuned pegs.*
11. `gear-amulet-focus.jpg` → *A tarnished burnished-brass arcane focus pendant inlaid with a muted verdigris-jade cabochon gemstone suspended from a dark leather cord.*
12. `gear-ring.jpg` → *A thick carved burnished-brass signet protection ring set with a dark faceted obsidian and amber stone, gleaming softly.*

---

## 6. Token Monster `SRD 5.2.1` Terverifikasi (1:1 Square · `SCR-D03` & `SCR-D02`)

Seluruh monster di bawah **terverifikasi 100% ada di `5e-SRD-Monsters.json` (SRD 5.2.1, CC BY 4.0)** — bukan monster berhak cipta non-SRD.  
**Sudah tersedia (`5`):** `goblin`, `dire-wolf`, `vampire-spawn`, `skeleton-warrior`, `owlbear`.

**Template Prompt Monster Token (lampirkan `monster-owlbear.jpg` sebagai referensi gaya):**
```text
Generate ONE square tabletop RPG monster token bust portrait matching the Master Art Direction Locks and attached monster token reference.
Aspect Ratio: 1:1 Square.

SUBJECT: [MONSTER_DESCRIPTION]
COMPOSITION: Tight head-and-shoulders monster bust portrait angled three-quarters toward camera, centered cleanly with enough margin around horns/ears/wings so it crops neatly into both a circular combat token and a square bestiary thumbnail without clipping.
LIGHTING & BG: Hand-painted semi-realistic dark fantasy bestiary illustration with crisp ink contour lines, ominous upper-left key light, subtle burnished-brass rim light against a plain dark smoky warm-charcoal (#151210) matte background.
EXCLUDE: ZERO circular token ring borders, ZERO UI frames, ZERO text, ZERO blood splatters, ZERO neon CGI effects.
```

**Daftar `[MONSTER_DESCRIPTION]` (14 Monster SRD 5.2.1 Terverifikasi):**
1. `monster-bandit.jpg` → *A gritty human Bandit outlaw wearing a weathered dark leather hood, torn charcoal scarf over lower jaw, scarred brow, and notched steel shortsword edge near shoulder.*
2. `monster-cultist.jpg` → *A sinister hooded Cultist fanatic in tattered deep oxblood-crimson and obsidian robes, shadowed upper face, tarnished brass ritual amulet at the collar.*
3. `monster-zombie.jpg` → *A shambling Undead Zombie with sunken pale ash-gray skin, tattered moldering burial tunic, hollow pale eyes, weathered dark fantasy horror tone (no excessive gore).*
4. `monster-ghoul.jpg` → *A gaunt hunched Ghoul with pale corpse-gray skin, elongated sharp jaws, jagged claws raised near chest, and feral glowing amber eyes in shadow.*
5. `monster-wight.jpg` → *An ancient armored Undead Wight captain in corroded dark iron mail, glowing cold verdigris eyes beneath a rusted nasal helm, tattered dark cloak.*
6. `monster-giant-spider.jpg` → *A menacing Giant Cave Spider rising from darkness, dark obsidian-brown chitinous carapace, cluster of glistening amber-black eyes, and sharp glossy mandibles.*
7. `monster-ogre.jpg` → *A hulking, heavy-browed Ogre brute with weathered dun-ochre hide, thick scarred jaw, coarse leather shoulder strapping, and spiked iron club edge.*
8. `monster-troll.jpg` → *A lanky, sharp-nosed Swamp Troll with mottled dark moss-green warted skin, tangled dark hair, wicked yellow eyes, and long taloned fingers.*
9. `monster-gargoyle.jpg` → *A horned winged Stone Gargoyle beast carved from cracked obsidian-granite, fiercely crouched shoulders, chipped stone wings tucked behind, subtle amber eye glint.*
10. `monster-mimic.jpg` → *A Mimic treasure chest snapping partially open in ambush: dark oak chest bound in burnished brass revealing rows of uneven ivory teeth and a curled pale tongue.*
11. `monster-gelatinous-cube.jpg` → *A translucent dark-verdigris Gelatinous Cube ooze block floating in dim dungeon shadow, faint acidic shimmer with a suspended corroded iron sword and skull inside.*
12. `monster-manticore.jpg` → *A fierce Manticore beast with a grim bearded leonine-humanoid scowl, three rows of sharp teeth, dark crimson-brown hide, and leathery bat-like wings tucked at shoulders.*
13. `monster-lich.jpg` → *An ancient skeletal Archmage Lich wearing decaying midnight-charcoal and burnished-brass royal vestments, ornate tarnished crown, faint cold verdigris pinpoint sparks in deep eye sockets.*
14. `monster-young-red-dragon.jpg` → *A formidable Young Red Dragon bust with swept-back obsidian horns, deep crimson-oxblood armored scales, smoke curling subtly from nostrils, fierce golden slit eyes.*

---

## 7. Banner Kampanye Opsional (16:9 Landscape · `SCR-G02` Campaign Cards)

Gunakan hanya jika ingin menambah variasi banner kampanye di `SCR-G02` (selain 4 banner Strahd/Storm King/Icewind/Phandelver yang sudah ada di `ui-chrome/`):

- **`banner-campaign-tavern.jpg`:** `16:9 wide moody dark fantasy illustration of a warm candlelit oak adventurer tavern hall seen at an angle, hearth fire on left, dark empty vignette area on left-center so white/cream UI campaign title text reads cleanly over it. Hand-painted gouache & ink, no characters, no text.`
- **`banner-campaign-crypt.jpg`:** `16:9 wide moody dark fantasy illustration of an ancient moss-draped stone dungeon crypt corridor with distant flickering torchlight, dark shadow area on left-center for UI text legibility. Hand-painted gouache & ink, no characters, no text.`
- **`banner-campaign-arcane-citadel.jpg`:** `16:9 wide moody dark fantasy illustration of a twilight obsidian library observatory with arched brass astrolabe windows and warm candlelight, dark vignette on left-center for UI text. Hand-painted gouache & ink, no characters, no text.`
- **`banner-campaign-coastal-port.jpg`:** `16:9 wide moody dark fantasy illustration of a misty medieval lantern-lit harbor pier and wooden galleon silhouettes at dusk, dark calm shadow gradient on left-center for UI text. Hand-painted gouache & ink, no characters, no text.`

---

> [!TIP]
> **Setelah Anda selesai generate di ChatGPT:**
> Simpan gambarnya ke `docs/design/assets/generated/` lalu beri tahu saya — saya bisa langsung menjalankan script QA (`asset_report.py` + `build_preview_sheet.py`), memperbarui [`ATTRIBUTIONS.md`](ATTRIBUTIONS.md), dan mengintegrasikannya ke FigCraft maupun persiapan `res/drawable-nodpi/` Android!
