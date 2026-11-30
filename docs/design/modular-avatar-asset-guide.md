# Panduan Aset 2D Modular Paper-Doll (Hybrid 2.5D Three.js Stage)

Dokumen ini menjelaskan cara mengganti placeholder vektor 2D pada **Hero Studio** (`app/src/main/assets/hero_stage/hero_stage.html`) dengan aset gambar 2D final buatanmu (PNG transparan) **tanpa perlu mengubah kode Kotlin atau JavaScript**.

## 1. Spesifikasi Kanvas Seragam
- **Format:** PNG 32-bit dengan background transparan (`RGBA`).
- **Resolusi disarankan:** `1024 × 1024 px` (atau `768 × 768 px` — rasio wajib 1:1).
- **Art Style:** 2D Cel-Shaded Anime-Fantasy dengan bold ink outline gelap (`#191414`), pose berdiri menghadap depan (*front-facing neutral idle*).
- **Titik Anchor Standar (pada proporsi 768×768):**
  - Tengah horizontal (`Center X`): `50%` (`384 px` / `512 px` di 1024)
  - Pusat kepala: `Y = 23.2%`
  - Garis bahu: `Y = 34.4%`
  - Garis pinggang / sabuk: `Y = 53.4%`
  - **Genggaman Tangan Kanan (sisi kiri layar):** `X = 33.1%, Y = 56.5%`
  - **Genggaman Tangan Kiri (sisi kanan layar):** `X = 66.9%, Y = 56.5%`
  - Telapak kaki menapak pedestal: `Y = 89.0%`

> **Tips Penting (Senjata Terlihat Digenggam):** Gambar semua senjata agar gagangnya berada tepat di titik genggaman tangan (`33.1%, 56.5%`). Kemudian buat 1 gambar kecil pada layer `hand/` berisi jari depan tangan saja — engine otomatis menumpuknya **di atas** senjata sehingga pedang/tongkat/kapak terlihat benar-benar digenggam!

## 2. Struktur Folder Drop-In (`app/src/main/assets/avatar_layers/`)
Engine `hero_stage.html` otomatis mengecek file PNG di path berikut berdasarkan Z-order dari belakang ke depan. Jika file belum ada, placeholder cel-shaded bawaan yang akan dipakai.

| Urutan Z | Folder | Pola Nama File | Contoh |
|---|---|---|---|
| 1 (Belakang) | `avatar_layers/back/` | `{outfit}_{hair}.png` | `ranger_hood.png`, `wizard_long.png` |
| 2 | `avatar_layers/body/` | `{species}_{gender}.png` | `elf_female.png`, `elf_male.png`, `tiefling_female.png` |
| 3 | `avatar_layers/outfit/` | `{outfit}_{gender}.png` | `fighter_male.png`, `rogue_female.png`, `wizard_male.png` |
| 4 | `avatar_layers/face/` | `{species}_{gender}_open.png` | `elf_female_open.png` |
| 5 | `avatar_layers/hair/` | `{hairStyle}.png` | `spiky.png`, `swept.png`, `bob.png`, `long.png`, `ponytail.png`, `hood.png` |
| 6 | `avatar_layers/weapon/` | `{weaponId}.png` | `longsword.png`, `greatsword.png`, `dagger.png`, `staff.png`, `bow.png`, `greataxe.png`, `mace.png`, `quarterstaff.png`, `fire_magic.png` |
| 7 (Paling Depan) | `avatar_layers/hand/` | `{species}_front.png` | `elf_front.png`, `human_front.png` |

## 3. Daftar ID Slot Saat Ini
- **Gender:** `male`, `female`
- **Species:** `human`, `elf`, `dwarf`, `dragonborn`, `tiefling`, `orc`, `halfling`, `gnome`, `goliath`
- **Hair Style:** `spiky`, `swept`, `bob`, `long`, `ponytail`, `hood`
- **Outfit (Class Default):** `fighter`, `wizard`, `rogue`, `ranger`, `paladin`, `barbarian`, `cleric`, `bard`, `druid`, `monk`, `sorcerer`, `warlock`
- **Weapon:** `longsword`, `greatsword`, `dagger`, `staff`, `bow`, `greataxe`, `mace`, `quarterstaff`, `fire_magic`, `none`
