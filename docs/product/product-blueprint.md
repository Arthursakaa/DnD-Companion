# D&D Campaign Companion
## Product Blueprint

**Version:** 1.0 (Reconciled Note 27 Nov 2026)  
**Status:** Approved planning baseline; reconciled with `approved-decisions.md` (visual tokens refined in `docs/design/design.md` `v0.4`)  
**Primary Decision Source:** [`docs/product/approved-decisions.md`](approved-decisions.md)  
**Product Type:** Mobile Application  
**Initial Platform:** Android  
**Ruleset Baseline:** Dungeons & Dragons 5th Edition (2024 Rules)

---

## 1. Product Overview

D&D Campaign Companion adalah aplikasi pendamping untuk membantu Dungeon Master (DM) dan Player mengelola aktivitas selama sesi permainan Dungeons & Dragons secara langsung atau *offline tabletop session*.

Aplikasi ini dirancang untuk mendukung permainan D&D yang tetap berlangsung secara tatap muka. Pemain masih berinteraksi secara langsung, menggunakan dadu fisik, berdiskusi, dan menjalankan cerita bersama. Aplikasi berperan sebagai alat bantu digital untuk mengelola karakter, campaign, monster, combat, serta perubahan data selama sesi berlangsung.

Aplikasi menggunakan koneksi internet untuk memungkinkan sinkronisasi data secara real-time antara DM dan Player. Dengan demikian, perubahan yang dilakukan DM—seperti HP, status effect, atau informasi campaign—dapat diperbarui pada perangkat pemain.

## 2. Problem Statement

Pengelolaan sesi D&D dapat melibatkan banyak informasi yang harus dipantau secara bersamaan, seperti:

- Character sheet dan perkembangan karakter.
- HP, resource, dan status effect.
- Data monster dan encounter.
- Initiative order selama combat.
- Informasi campaign dan anggota party.
- Perubahan kondisi karakter yang dilakukan oleh DM.

Jika semua informasi tersebut dikelola secara manual atau melalui berbagai aplikasi terpisah, DM dan Player perlu berpindah-pindah media untuk memperbarui dan memeriksa data.

Aplikasi ini bertujuan menyediakan satu tempat terintegrasi untuk membantu pengelolaan informasi tersebut tanpa menghilangkan pengalaman bermain D&D secara langsung.

## 3. Product Vision

Membangun aplikasi companion D&D yang membuat pengelolaan karakter dan campaign terasa lebih interaktif, terorganisasi, dan mudah digunakan, sekaligus mempertahankan pengalaman bermain tabletop secara langsung.

Aplikasi tidak ditujukan untuk menggantikan DM, interaksi antarpemain, maupun permainan tabletop itu sendiri.

## 4. Product Goals

1. Mempermudah DM mengelola campaign dan sesi permainan.
2. Mempermudah Player mengelola karakter dan melihat kondisi karakter.
3. Menyediakan sinkronisasi perubahan data antara DM dan Player secara real-time.
4. Mengurangi kebutuhan pencatatan manual selama combat.
5. Memberikan pengalaman pengelolaan karakter yang lebih interaktif dibandingkan character sheet statis.
6. Menyediakan fondasi teknis yang memungkinkan pengembangan fitur lanjutan.

## 5. Target Users

Role **DM** dan **Player** diberikan **per keanggotaan campaign** (*per-campaign membership*), bukan secara global pada akun pengguna. Satu akun yang sama dapat berperan sebagai DM di satu campaign dan sebagai Player di campaign lainnya.

### 5.1 Dungeon Master

DM bertanggung jawab mengelola campaign dan mengarahkan jalannya permainan.

Kebutuhan utama:
- Membuat dan mengelola campaign room.
- Mengundang Player untuk bergabung.
- Melihat karakter anggota party.
- Mengelola monster dan encounter.
- Mengatur initiative tracker.
- Memperbarui HP dan status effect.
- Mengelola informasi combat secara efisien.

### 5.2 Player

Player berperan sebagai pemilik dan pengendali karakter dalam campaign.

Kebutuhan utama:
- Membuat dan menyimpan karakter.
- Mengelola character library.
- Bergabung ke campaign menggunakan kode undangan.
- Memilih karakter untuk campaign.
- Melihat informasi karakter dan kondisi terkini.
- Mengetahui perubahan yang dilakukan DM.
- Mengakses informasi karakter dengan cepat selama sesi.

## 6. Core Product Experience

Setelah login, pengguna masuk ke tampilan utama akun yang terpadu (*unified Home / Campaign List*). Dari sana, pengguna dapat mengakses *Character Library*, membuat atau bergabung ke campaign, serta masuk ke pengalaman **Player** atau **DM** sesuai perannya pada campaign yang dipilih.

### 6.1 Player Experience

Pengalaman Player berfokus pada karakter dan personalisasi.

Konsep antarmuka:
- Karakter menjadi elemen utama dalam pengalaman pengguna, dengan tampilan utama berupa **standard RPG-style character dashboard** (tata letak standar pada rilis pertama) dan akses ke *traditional character sheet* D&D 2024 dari sumber data yang sama.
- Informasi dasar karakter terlihat oleh anggota campaign, informasi tambahan memakai visibilitas *Public/Private* sederhana (dengan DM tetap memiliki akses operasional), serta tersedia *private Character Notes* yang hanya terlihat oleh pembuatnya (tidak terlihat oleh DM).
- Player dapat melihat *campaign inventory/equipment* dasar dan kondisi karakternya secara terstruktur.
- Perubahan kondisi karakter dari DM (HP, *Death Saving Throws*, *Level*, dan *status effect*) dapat terlihat oleh Player secara real-time.

### 6.2 DM Experience

Pengalaman DM berfokus pada informasi, kontrol, dan efisiensi.

Konsep antarmuka:
- Informasi party dan campaign mudah dipantau.
- Aksi penting selama combat dapat dilakukan dengan cepat.
- Monster, initiative, HP, dan status effect dikelola dari area yang terorganisasi.
- Antarmuka mengutamakan keterbacaan dan kemudahan pengoperasian.

Kedua pengalaman tersebut tidak harus memiliki tampilan yang identik. Namun, keduanya harus mengikuti sistem desain dan pola interaksi yang konsisten.

## 7. Character Management Concept

Pengelolaan karakter merupakan salah satu pembeda utama produk.

Aplikasi diarahkan untuk memberikan pengalaman karakter yang lebih hidup melalui representasi visual dan pengelolaan data yang interaktif.

Konsep yang ingin dikembangkan:
- Character creation.
- Character library.
- Character profile.
- Visual character customization.
- Equipment dan appearance.
- Character statistics dan resources.
- Kondisi karakter selama campaign.

### 7.1 Character Profile

Character Profile menyimpan identitas dan data dasar karakter yang dapat digunakan kembali.

Contoh data:
- Nama karakter.
- Species.
- Class.
- Level.
- Ability scores.
- Proficiency dan informasi karakter lainnya.

### 7.2 Campaign Character State

Campaign Character State menyimpan kondisi karakter dalam campaign tertentu.

Contoh data:
- Current HP dan Temporary HP.
- Death Saving Throws.
- Campaign Level (dapat diperbarui manual oleh DM pada Core MVP).
- Conditions / status effects.
- Resource usage.
- Campaign inventory/equipment dasar (model *extensible* untuk *hybrid inventory*).
- Private Character Notes (hanya terlihat oleh Player pembuatnya; tidak terlihat oleh DM).

Satu karakter dapat memiliki kondisi berbeda pada campaign yang berbeda.

Contoh: karakter yang sama dapat memiliki 20 HP di Campaign A dan 35 HP di Campaign B.

Pemisahan ini bertujuan mencegah perubahan kondisi di satu campaign memengaruhi data karakter pada campaign lainnya.

### 7.3 Visual Customization

Pada rilis awal (**Core MVP**), aplikasi dimulai dengan avatar dasar dan pilihan kosmetik sederhana.

Sebagai pengembangan lanjutan setelah fitur inti stabil, aplikasi memiliki arah pengembangan menuju sistem *visual customization* 2D berbasis komponen (*modular 2D Character Creator*), di mana *equipment* berpotensi memengaruhi tampilan karakter dan efek visual dapat merepresentasikan kondisi tertentu. Data mekanik *equipment* tetap dipisahkan dari aset visualnya agar integrasi bertahap dapat dilakukan tanpa merusak struktur data inti.

Arah gaya visual (*art direction*) akhir saat penyusunan baseline v1.0 belum dikunci *(catatan rekonsiliasi: kemudian diperbarui dan disetujui Product Owner menjadi tema `v0.4` **Warm Obsidian & Burnished Brass / Illuminated Vellum & Bronze** dengan ilustrasi semi-realistic dark high-fantasy + subtle anime linework pada [`docs/design/design.md`](../design/design.md), tetap mempertahankan batas Core MVP avatar preset sederhana).*

## 8. Campaign and Session Management

Campaign menjadi ruang kerja bersama antara DM dan Player.

Konsep utama:
- DM membuat campaign room (*invite-only* pada MVP).
- Sistem menyediakan satu kode undangan permanen yang dapat digunakan ulang hingga dinonaktifkan atau di-regenerate oleh DM.
- Player bergabung menggunakan kode tersebut (tunduk pada status campaign dan aturan kapasitas).
- DM dapat melihat anggota dan karakter yang digunakan.
- Status siklus hidup campaign mencakup **Active** dan **Archived** (serta dukungan status **Paused** dan **Completed** sesuai keputusan produk).
- Data campaign disimpan dan dapat diakses kembali.
- Perubahan yang relevan disinkronkan ke perangkat anggota campaign.

Campaign dan sesi permainan harus dibedakan. Satu campaign dapat memiliki banyak sesi permainan, sedangkan kondisi karakter dapat berkembang sepanjang campaign. Pada **Core MVP**, sistem menyertakan manajemen *Session* sederhana (DM dapat memulai dan mengakhiri Session serta melihat daftar Session campaign, dengan status campaign dan karakter tetap persisten lintas sesi). Riwayat Session terperinci, *official session notes*, penjadwalan, absensi, *session recap*, *campaign chat*, dan manajemen dunia telah disetujui untuk **Post-Release Development**.

## 9. Combat Management

Aplikasi menyediakan alat bantu untuk mengelola combat D&D.

Fitur inti:
- **Monster management:** DM melihat data penuh, sedangkan Player hanya melihat field informasi monster yang dibagikan DM (*per-field visibility*).
- **Encounter preparation dan management:** Penambahan instance monster ke encounter tanpa mengubah data sumber monster.
- **Initiative tracker:** DM dan Player dapat melakukan *digital Initiative Roll* (`d20 + modifier` yang terintegrasi di Initiative Tracker) atau memasukkan hasil dadu fisik; hasil Player langsung tercatat dan tersinkronisasi, dengan DM memegang otoritas akhir untuk koreksi dan penyelesaian *tie*. *(Antarmuka Dice Roller penuh dan Roll History ditunda ke Post-Release.)*
- **HP management & Death Saving Throws:** DM memiliki kontrol penuh untuk memperbarui *current HP* dan *temporary HP* secara manual (alur *Short/Long Rest* ditunda ke Post-Release), serta sistem menyimpan dan menyinkronkan *Death Saving Throws* dengan otoritas akhir DM atas hasil dan konsekuensi kematian.
- **Status effect management:** DM mengelola kondisi standar D&D 2024, *custom effect* campaign, dan *cosmetic effect* secara terpisah dengan pelacakan sumber dan durasi.

DM tetap menjadi pihak yang mengendalikan jalannya combat. Aplikasi membantu pencatatan dan pengelolaan informasi, bukan mengambil alih keputusan permainan.

## 10. Real-Time Synchronization

Sinkronisasi real-time merupakan bagian penting dari pengalaman kolaboratif.

Prinsip:
1. DM atau pengguna yang memiliki izin melakukan perubahan.
2. Perubahan disimpan pada backend.
3. Sistem mengirimkan pembaruan kepada anggota campaign yang berwenang.
4. Aplikasi Player memperbarui tampilan berdasarkan data terbaru.

Backend menjadi sumber data utama (*source of truth*).

MVP menggunakan pendekatan online-first. Koneksi internet dibutuhkan untuk sinkronisasi real-time. Dukungan offline penuh dan sinkronisasi perubahan setelah kembali online belum menjadi persyaratan MVP.

## 11. Ruleset and Game Data

Baseline aturan permainan adalah D&D 5th Edition dengan ruleset 2024.

Implementasi data dan mekanik harus memperhatikan:
- Konsistensi dengan ruleset yang dipilih.
- Sumber data dan lisensi konten.
- Pemisahan aturan bawaan dengan custom rules dari DM.
- Kemungkinan perubahan atau perluasan sumber data di masa depan.

Aplikasi tidak boleh menganggap seluruh materi D&D resmi bebas digunakan hanya karena tersedia melalui API publik.

## 12. Technology Direction

Arah teknologi awal yang dipilih:

| Area | Technology |
|---|---|
| Initial platform | Android |
| Programming language | Kotlin |
| UI framework | Jetpack Compose |
| UI design foundation | Material 3, customized |
| Architecture | MVVM + Repository Pattern |
| State management | ViewModel + StateFlow |
| Backend | Supabase |
| Database | Supabase PostgreSQL |
| Authentication | Supabase Auth |
| Real-time | Supabase Realtime |
| Local persistence | Room, jika dibutuhkan |
| Version control | Git + GitHub |

Detail versi dependency, struktur modul, konfigurasi Supabase, dan implementasi keamanan akan ditentukan dalam dokumen technical architecture.

## 13. AI Integration — Future Direction

AI bukan bagian dari fitur inti MVP.

Setelah fitur utama stabil, AI dapat dikembangkan untuk membantu DM mempersiapkan campaign dan encounter.

Prioritas awal yang direncanakan:
1. Monster Generator.
2. Encounter Builder.
3. Automatic Stat Suggestions.
4. Initiative Preparation.

Pengembangan berikutnya dapat mencakup:
- NPC Generator.
- Quest Generator.
- Storytelling Assistance.
- Co-DM Assistance.

AI harus berperan sebagai asisten. Hasil AI berupa draft atau rekomendasi yang harus ditinjau, diedit, atau disetujui DM. AI tidak boleh mengubah data campaign secara diam-diam.

## 14. Post-Release Roadmap and Future Product Opportunities

### 14.1 Approved Post-Release Development (Supporting Modules)

Berdasarkan prinsip **Core MVP First**, modul pendukung berikut **telah disetujui arah produknya** di [`docs/product/approved-decisions.md`](approved-decisions.md), namun dijadwalkan untuk pengembangan **pasca-rilis awal (Post-Release Development)** agar rilis pertama tetap fokus pada kebutuhan inti sesi tatap muka:

- **Combat & Progression Lanjutan:** *Complete In-App Dice Roller* & *Roll History*, alur penuh *Hybrid Inventory* (*Global Inventory → DM approval → Campaign Inventory*), pelacakan XP/Milestone & *level-up approval*, *Short Rest & Long Rest* otomatis, serta pelacakan *Resurrection*.
- **Dashboard & Privasi Lanjutan:** kustomisasi tata letak/widget dashboard karakter dan kontrol privasi audiens granular.
- **Campaign / World Reference Map & Markers:** unggah gambar peta (World, Regional, City, Dungeon), *zoom/pan*, penanda (*markers*) resmi dan privat, visibilitas, serta pelacakan eksplorasi/penemuan. *(Catatan: fitur ini adalah peta referensi campaign, **bukan** tactical battlemap VTT dengan token movement.)*
- **Quest, NPC, Location, & Relationship Management:** pelacakan quest utama/pribadi, katalog NPC, katalog lokasi beserta status *Discovered/Visited*, serta hubungan karakter/NPC.
- **Worldbuilding, Lore, Resource Library, World Timeline & Custom Calendar:** dokumentasi dunia, aturan *house rules*, referensi lore, dan linimasa kronologis dengan kalender kustom.
- **Campaign Communication & Session Administration:** *Campaign Chat* & pesan privat DM-Player, notifikasi terkonfigurasi, pengumuman resmi tersemat (*pinned announcements*), profil anggota, penjadwalan sesi, absensi, *official session notes*, *detailed session history*, *session recap*, transfer kepemilikan DM, serta *Campaign Activity Log* (lihat rincian klasifikasi di [`docs/product/mvp-requirements.md`](mvp-requirements.md)).

### 14.2 Long-Term Future Product Opportunities

Fitur berikut merupakan arah pengembangan jangka panjang di luar cakupan MVP dan *post-release baseline* saat ini:

- Modular 2D Character Creator penuh dan *equipment* yang memengaruhi tampilan visual 2D (*Character Hub*).
- AI Co-DM dan generator konten AI.
- Marketplace untuk campaign buatan DM.
- Cosmetic Shop.
- Sistem subscription.
- Fitur komunitas dan berbagi konten lintas-campaign secara publik.
- Full *offline-first synchronization* dan fitur VTT taktis (*tactical battlemap*, *token movement*, *voice/video*).

Peluang monetisasi dan implementasinya akan dievaluasi setelah produk inti memiliki validasi pengguna.

## 15. Development Approach

Pengembangan menggunakan pendekatan Agile Scrum dengan dua prinsip perencanaan yang telah disetujui:

- **Release Strategy — Core MVP First:** rilis pertama yang dapat digunakan berfokus hanya pada fitur inti untuk menjalankan sesi D&D tatap muka secara langsung. Modul pendukung yang sudah disetujui tetap didokumentasikan untuk pengembangan pasca-rilis.
- **UX Planning — Phased / Modular UX:** *Information Architecture* dan struktur navigasi dirancang agar dapat menampung seluruh modul produk yang telah disetujui di masa depan, sementara *user flows*, *screen inventory*, dan *low-fidelity wireframes* tahap awal difokuskan pada fitur **Core MVP — First Release**.

Prinsip kerja:
- Pekerjaan dibagi menjadi sprint berdasarkan modul atau kelompok fitur.
- Setiap sprint memiliki tujuan dan kriteria penyelesaian.
- Hasil sprint diuji dan dievaluasi.
- Perubahan scope dilakukan berdasarkan prioritas dan hasil evaluasi.
- Setiap task mengikuti proses review sebelum dilanjutkan ke task berikutnya.

AI coding agent dapat membantu analisis, dokumentasi, implementasi, dan pengujian. Namun, keputusan produk dan persetujuan perubahan tetap berada pada tim pengembang.

## 16. Product Success

Keberhasilan produk perlu dinilai berdasarkan apakah aplikasi benar-benar membantu sesi D&D secara langsung.

Indikator evaluasi yang dapat digunakan:
- DM dapat membuat dan mengelola campaign.
- Player dapat membuat karakter dan bergabung ke campaign.
- Perubahan data karakter dapat tersinkronisasi dengan benar.
- DM dapat mengelola combat tanpa bergantung pada banyak alat terpisah.
- Player dapat memahami kondisi karakter dengan mudah.
- Pengguna dapat menjalankan sesi percobaan tanpa hambatan kritis.

Target kuantitatif dan metrik keberhasilan akhir masih perlu dikonfirmasi oleh tim.

## 17. Open Decisions

Hal-hal berikut masih belum ditetapkan sebagai keputusan final (seluruh keputusan batas ruang lingkup rilis awal kini telah disepakati pada [`docs/product/approved-decisions.md`](approved-decisions.md) melalui Decisions 1–94 dan 96–104):

1. **Visual direction:** gaya visual, ilustrasi, warna, dan pendekatan *art direction* *(baseline v0.4 telah ditetapkan pada [`docs/design/design.md`](../design/design.md), menunggu peninjauan akhir pada Fase 2).*
2. **Exact character creation fields:** rincian field dan validasi pembuatan karakter berbasis D&D 2024.
3. **Numeric limits:** batas angka pasti untuk kapasitas Player per campaign, ukuran maksimal file upload peta, dan batas ukuran *cache* peta.
4. **Rules data source & license:** sumber data aturan/monster yang sesuai dengan D&D 2024 dan verifikasi lisensinya (lisensi software API tidak otomatis melisensikan konten D&D).
5. **Status effect catalog & automation:** daftar kondisi standar yang didukung serta aturan detail otomasi mekanik combat.
6. **Decision 85 reconciliation:** isi asli Decision 85 belum tersedia pada catatan repository saat ini dan tidak boleh dikarang.
7. **Success metrics:** target kuantitatif untuk evaluasi MVP.

Keputusan tersebut akan dibahas ketika diperlukan oleh proses desain dan implementasi, bukan dipaksakan seluruhnya pada tahap awal.

---

**End of Product Blueprint v1.0 — Planning Baseline**
