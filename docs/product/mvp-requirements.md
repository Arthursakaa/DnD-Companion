# D&D Campaign Companion
## MVP Requirements

**Version:** 1.0  
**Status:** Approved planning baseline; reconciled with `approved-decisions.md`  
**Primary Decision Source:** [`docs/product/approved-decisions.md`](approved-decisions.md)  
**Related Documents:** [`docs/product/product-blueprint.md`](product-blueprint.md) · [`docs/design/design.md`](../design/design.md)  
**Ruleset Baseline:** D&D 5th Edition (2024 Rules)

---

## 1. Purpose

Dokumen ini menjelaskan kebutuhan fitur, klasifikasi rilis, dan perilaku sistem untuk D&D Campaign Companion berdasarkan keputusan produk pada [`docs/product/approved-decisions.md`](approved-decisions.md).

Sesuai dua keputusan perencanaan terbaru:

- **Release Strategy — Core MVP First:** Rilis pertama yang dapat digunakan (*First Release*) hanya berisi fitur inti yang esensial untuk mendukung sesi D&D tatap muka secara langsung. Modul pendukung yang sudah disetujui arah produknya tetap dipertahankan dalam dokumentasi sebagai pengembangan pasca-rilis (**Post-Release Development**).
- **UX Planning — Phased / Modular UX:** *Information Architecture* dan struktur navigasi dirancang agar mampu menampung seluruh modul produk yang telah disetujui di masa depan, sementara *user flows*, *screen inventory*, dan *low-fidelity wireframes* tahap awal berfokus pada fitur **Core MVP — First Release**.

MVP tidak bertujuan menyediakan seluruh fitur D&D atau menggantikan pengalaman tabletop.

## 2. Release Classification and Scope

### 2.1 Core MVP — First Release (Included Features)

Fitur inti yang wajib tersedia pada rilis pertama (selaras dengan Decisions 1–94 dan 96–104):

1. **Account and Authentication (`FR-01`):** Registrasi, login, logout, dan tampilan awal terpadu (*unified Home / Campaign List*).
2. **Create Room & Simple Session Management (`FR-02`):** Pembuatan campaign *invite-only*, satu kode undangan permanen yang dapat digunakan ulang (disable/regenerate), kapasitas campaign, siklus hidup inti (*Active* / *Archived*), serta manajemen sesi sederhana (DM dapat memulai/mengakhiri Session dan melihat daftar Session campaign; status campaign dan karakter persisten lintas sesi).
3. **Join Room (`FR-03`):** Bergabung ke campaign dengan kode undangan, validasi status/kapasitas, dan pencegahan keanggotaan ganda.
4. **Character Library (`FR-04`):** *Character Library* global per pengguna, penggunaan ulang lintas-campaign, pemisahan *Character Profile* vs. *Campaign Character State*, pelepasan karakter dari campaign, dan penghapusan aman.
5. **Create Character & Character Presentation (`FR-05`):** Pembuatan karakter terpandu (*step-by-step*, simpan draft, lanjutkan/edit), avatar dasar dan kosmetik sederhana, tampilan utama **standard RPG-style character dashboard** (tata letak standar tanpa pengaturan ulang widget) dengan akses ke *traditional character sheet* D&D 2024 dari sumber data yang sama, penyimpanan dan tampilan **Character Level** (dapat diperbarui manual oleh DM), **daftar inventory/equipment dasar** (model data *extensible* untuk fitur hybrid inventory masa depan), **catatan karakter privat** (*private Character Notes*) per Player yang hanya terlihat oleh pembuatnya (tidak terlihat oleh DM), serta visibilitas informasi dasar ke anggota campaign dan visibilitas *Public/Private* sederhana untuk informasi tambahan (dengan DM tetap memiliki akses operasional).
6. **DM Control Center (`FR-06`):** Ruang kerja khusus DM dalam campaign, *Member Directory* dasar (nama, avatar, role), manajemen anggota keluar/dikeluarkan, ringkasan party, manajemen mulai/akhir Session & daftar Session, pembaruan manual Character Level, dan akses cepat kontrol combat.
7. **HP Management & Death Saving Throws (`FR-07`):** Kontrol penuh DM atas *current HP* dan *temporary HP* pada *Campaign Character State* (pembaruan manual tanpa fitur Rest); **Death Saving Throws** tersimpan dan tersinkronisasi dengan otoritas akhir DM atas hasil dan konsekuensi naratif kematian; Player melihat pembaruan secara real-time tanpa mengedit HP langsung.
8. **Monster Management (`FR-08`):** Daftar monster, penambahan instance ke encounter tanpa mengubah data sumber, tampilan penuh untuk DM, dan visibilitas *per-field* bagi Player yang dikendalikan DM.
9. **Initiative Tracker (`FR-09`):** Pengelolaan peserta dan urutan giliran; baik DM maupun Player dapat melakukan *digital Initiative Roll* (`d20 + modifier` yang terintegrasi langsung dengan Initiative Tracker) atau memasukkan hasil dadu fisik (input Player langsung tercatat dan tersinkronisasi); pengurutan otomatis dengan otoritas akhir DM untuk koreksi dan *tie handling*.
10. **Status Effect Management (`FR-10`):** Penambahan/penghapusan efek oleh DM, pelacakan sumber dan durasi (*turn/round/time-based* + pengingat kedaluwarsa), serta pemisahan tegas antara **Standard D&D 2024 Conditions**, **Custom Effects**, dan **Cosmetic Effects**.
11. **Real-Time Synchronization (`FR-11`):** Pendekatan *online-first* berbasis Supabase (PostgreSQL + Realtime + RLS), indikator kegagalan koneksi, dan pengambilan ulang data saat koneksi pulih.

### 2.2 Finalized Boundary Classifications (Decisions 96–104)

Seluruh item batas yang sebelumnya bersifat terbuka telah ditetapkan klasifikasi rilisnya oleh Product Owner melalui **Decisions 96–104**:

| Fitur & Referensi | Masuk Core MVP (First Release) | Ditunda ke Post-Release Development |
|---|---|---|
| **Dice Roller** (Dec 9, **96**) | *Digital Initiative Roll* (`d20 + modifier`) terintegrasi di Initiative Tracker. | Antarmuka Dice Roller lengkap, kombinasi dadu lanjutan, *Advantage/Disadvantage*, mode visibilitas, dan *Roll History* penuh. |
| **Inventory & Equipment** (Dec 4, 20, **97**) | Daftar *inventory/equipment* dasar karakter (Player dapat melihat campaign inventory/equipment; model data *extensible*). | Alur penuh *Global Inventory → DM approval → Campaign Inventory* beserta aturan transfer/konsumsi. |
| **Character Level & XP** (Dec 5, 17, **98**) | Menyimpan & menampilkan *Character Level*; DM dapat memperbarui *Level* secara manual. | Pelacakan XP/Milestone penuh, validasi progresi otomatis, dan alur persetujuan *level-up*. |
| **Short Rest & Long Rest** (Dec 6, **99**) | Tidak ada fitur Rest; DM memperbarui HP dan status karakter secara manual. | Seluruh alur *Short Rest* dan *Long Rest*, *Request Rest*, serta kalkulasi pemulihan D&D 2024 otomatis. |
| **Death & Resurrection** (Dec 18, **100**) | *Death Saving Throws* tersimpan & tersinkronisasi; DM memegang otoritas akhir hasil & konsekuensi naratif. | Pelacakan dan alur kerja *Resurrection*. |
| **Session Management** (Dec 11, **101**) | Manajemen Session sederhana (DM mulai/akhiri Session, melihat daftar Session campaign; status campaign & karakter persisten lintas sesi). | Riwayat Session terperinci, *official session notes*, *recaps*, penjadwalan, absensi, dan statistik lanjutan. |
| **Campaign Activity Log** (Dec 10, **102**) | Tidak ada Activity Log khusus; mengandalkan *Real-Time Sync* untuk perubahan status terkini. | *Campaign Activity Log* khusus (tetap terpisah dari *Dice Roll History*). |
| **Notes** (Dec 12, **103**) | *Private Character Notes* sederhana per Player (hanya terlihat oleh pembuatnya, termasuk tidak terlihat oleh DM). | *Official Session Notes* yang dikelola DM beserta kontrol visibilitasnya. |
| **Dashboard & Privacy** (Dec 22, 23, **104**) | *Standard RPG-style Character Dashboard* (tanpa ubah tata letak/widget); info dasar terlihat anggota campaign; info tambahan memakai visibilitas *Public/Private* sederhana; DM memiliki akses operasional. | Kustomisasi widget/tata letak dashboard lanjutan dan kontrol audiens granular. |

### 2.3 Approved Post-Release Development (Supporting Modules)

Fitur berikut **telah disetujui arah produk dan perilakunya** di [`docs/product/approved-decisions.md`](approved-decisions.md), dan dijadwalkan sebagai pengembangan pasca-rilis (**Post-Release Development**):

- **Complete Dice Roller & Roll History** (Decisions 9, 96): Antarmuka pengocok dadu penuh (`d4`–`d20`, kombinasi, modifier, *Advantage/Disadvantage*), kontrol visibilitas (Public, Private, DM-Only), dan *Roll History*.
- **Full Hybrid Inventory Workflow** (Decisions 4, 20, 97): Alur *Global Inventory → persetujuan DM → Campaign Inventory* terisolasi serta aturan penggunaan/transfer item.
- **XP/Milestone Progression & Rest Workflows** (Decisions 5, 6, 17, 98, 99): Pelacakan XP/Milestone, validasi level-up & persetujuan DM, serta *Short Rest / Long Rest* (*Request Rest* + kalkulasi pemulihan D&D 2024).
- **Resurrection Tracking & Campaign Activity Log** (Decisions 10, 18, 100, 102): Pelacakan/alur *Resurrection* serta *Campaign Activity Log* khusus (terpisah dari *Dice Roll History*).
- **Detailed Session History, Official Session Notes, & Session Recaps** (Decisions 11, 12, 36–37, 101, 103): Riwayat sesi terperinci, statistik lanjutan, *Official Session Notes* oleh DM, dan *Session Recap* dengan visibilitas per bagian.
- **Advanced Dashboard Customization & Granular Character Privacy** (Decisions 22, 23, 104): Pengaturan ulang widget/layout dashboard dan kontrol privasi audiens granular.
- **Campaign / World Reference Maps & Markers** (Decisions 15, 77–94): Unggah gambar peta referensi (World, Regional, City, Dungeon), *zoom/pan*, penanda (*markers*) resmi dan privat, kontrol visibilitas & penemuan (*Hidden/Unrevealed*), serta strategi pemuatan dan *cache* sementara. *(Ini bukan tactical battlemap VTT.)*
- **Quest Management** (Decision 13): Quest utama campaign oleh DM, quest pribadi karakter oleh Player dengan persetujuan/integrasi DM, dan status quest.
- **NPC Management** (Decisions 14, 65–70): Katalog NPC resmi oleh DM, proposal NPC dari Player, kategori (Ally/Enemy/Neutral/Unknown), visibilitas per NPC, dan riwayat versi dasar.
- **Location Management & Discovery Tracking** (Decisions 71–76): Katalog lokasi (City, Village, Dungeon, Forest, Kingdom), visibilitas, riwayat versi, dan status *Discovered/Visited* untuk party.
- **Character Relationship Management** (Decision 16): Catatan hubungan pribadi dan hubungan resmi dunia campaign.
- **Campaign Resource Library, Rules/House Rules, Lore & Worldbuilding** (Decisions 48–53, 61–64): Referensi lore, faksi, aturan *house rules*, kategori bawaan, visibilitas, pencarian, dan riwayat versi dasar.
- **World Timeline & Custom World Calendar** (Decisions 54–60): Linimasa kronologis dengan tanggal terstruktur atau teks bebas serta kalender kustom per campaign.
- **Campaign Communication & Announcements** (Decisions 38–43, 46–47): *Campaign Chat* berbasis teks, pesan privat DM-Player, preferensi notifikasi, dan pengumuman resmi tersemat (*pinned announcements*).
- **Session Scheduling, Attendance, Extended Member Profiles, & DM Transfer** (Decisions 28, 34–35, 45): Penjadwalan sesi & ketersediaan, absensi sesi, profil anggota dengan kontrol privasi, dan transfer kepemilikan DM.

### 2.4 Out of Scope (Long-Term Future Opportunities)

Fitur berikut berada di luar ruang lingkup **Core MVP** maupun **Post-Release Development** saat ini:

- Modular 2D Character Creator penuh dan integrasi visual *equipment* pada avatar 2D (Decisions 19–20, arah jangka panjang).
- AI Co-DM, AI storytelling, dan generator AI.
- Marketplace campaign dan berbagi konten komunitas publik lintas-campaign.
- Cosmetic Shop dan sistem subscription.
- Full *offline-first synchronization* (termasuk *offline write queue* dan *conflict resolution*).
- Full tactical Virtual Tabletop (VTT) dengan *tactical battlemap*, *grid/token movement*, dan *voice/video*.

## 3. User Roles

Sesuai **Decision 1**, role **DM** dan **Player** ditetapkan **per keanggotaan campaign** (*per-campaign membership*), bukan secara global pada akun. Satu akun yang sama dapat menjadi DM pada satu campaign dan menjadi Player pada campaign lainnya.

### 3.1 DM

DM adalah pemilik dan pengelola campaign room pada campaign tempat ia berperan sebagai DM.

Hak akses inti:
- Membuat campaign dan mengelola informasi/siklus hidup campaign (*Active*, *Archived*, dll.).
- Memulai dan mengakhiri *Session* serta melihat daftar *Session* campaign.
- Mengelola kode undangan (menonaktifkan/regenerate) dan keanggotaan campaign.
- Melihat anggota campaign (*Member Directory*) dan karakter yang digunakan dalam campaign (sesuai kebutuhan operasional).
- Memperbarui *Character Level* secara manual pada campaign.
- Mengelola monster dan encounter, termasuk mengatur visibilitas field monster untuk Player.
- Mengelola *initiative tracker* (termasuk koreksi hasil dan *tie handling*).
- Memegang kontrol penuh untuk mengubah HP, *temporary HP*, *status effect*, dan otoritas akhir atas hasil/konsekuensi *Death Saving Throws* karakter dalam campaign.
- DM tidak berhak mengubah *Character Profile* global milik Player dan tidak dapat melihat *private Character Notes* milik Player.

### 3.2 Player

Player adalah anggota campaign yang menggunakan karakter miliknya pada campaign tersebut.

Hak akses inti:
- Membuat dan mengelola karakter pribadi di *Character Library* global.
- Bergabung ke campaign menggunakan kode undangan yang valid.
- Memilih (atau melepas) karakter untuk digunakan pada campaign.
- Melihat informasi karakter, *campaign inventory/equipment* dasar, *Campaign Character State*, dan pembaruan real-time dari DM (tanpa mengedit HP, Level, atau *status effect* secara langsung).
- Mengelola *private Character Notes* pribadi (hanya terlihat oleh pembuatnya, tidak terlihat oleh DM maupun Player lain) serta mengatur visibilitas *Public/Private* sederhana untuk informasi tambahan karakter.
- Melakukan *digital Initiative Roll* (`d20 + modifier`) atau memasukkan hasil dadu fisik pada *initiative tracker* (tanpa dapat mengedit ulang hasil yang sudah tercatat).

Player tidak boleh mengubah data campaign, mengubah data karakter milik anggota lain, atau memodifikasi HP, Level, maupun *status effect* secara sepihak.

## 4. Functional Requirements

### FR-01 — Account and Authentication

**Description:** Sistem menyediakan autentikasi agar pengguna dapat mengakses data berdasarkan akun dan hak aksesnya.

Requirements:
- FR-01.1: Pengguna dapat membuat akun.
- FR-01.2: Pengguna dapat login.
- FR-01.3: Pengguna dapat logout.
- FR-01.4: Sistem dapat mengidentifikasi pengguna yang sedang login.
- FR-01.5: Data pengguna hanya dapat diakses sesuai hak aksesnya.

Acceptance Criteria:
- Pengguna dapat melakukan registrasi dan login dengan alur yang valid.
- Pengguna yang belum login tidak dapat mengakses halaman yang memerlukan autentikasi.
- Data campaign tidak dapat diakses hanya dengan mengetahui ID campaign.

### FR-02 — Create Room and Simple Session Management

**Description:** Pengguna dapat membuat campaign room (*invite-only*), bertindak sebagai DM pada campaign tersebut, dan mengelola siklus sesi permainan secara sederhana.

Requirements:
- FR-02.1: Pengguna dapat membuat campaign baru dan otomatis ditetapkan sebagai DM pemilik campaign tersebut.
- FR-02.2: DM dapat memasukkan nama campaign (dan pengaturan kapasitas sesuai rentang sistem).
- FR-02.3: Sistem menyimpan identitas DM sebagai pemilik campaign pada keanggotaan campaign tersebut.
- FR-02.4: Sistem menyediakan satu kode undangan permanen yang acak, sulit ditebak, dan dapat digunakan ulang oleh banyak Player hingga DM menonaktifkan atau melakukan *regenerate* kode.
- FR-02.5: DM dapat melihat dan mengelola informasi serta status dasar campaign (*Active*, *Archived*, serta perlindungan penghapusan permanen jika memiliki riwayat).
- FR-02.5a: DM dapat mengaktifkan kembali campaign Archived ke Active dalam Prep Mode. Sesi dan encounter yang masih terbuka diakhiri dalam transaksi yang sama. Riwayat serta data karakter tetap tersimpan, dan Player menerima status terbaru melalui Realtime.
- FR-02.6: DM dapat memulai dan mengakhiri sebuah *Session*, serta melihat daftar *Session* pada campaign tersebut; status campaign dan karakter tetap persisten lintas sesi (Decision 101).

Acceptance Criteria:
- Campaign baru tersimpan pada backend dengan identitas unik.
- Kode undangan dapat digunakan untuk proses Join Room; melakukan *regenerate* membatalkan kode lama.
- DM dapat memulai/mengakhiri Session dan melihat daftar Session tanpa menghilangkan progres campaign maupun karakter.
- Pengguna selain DM campaign tidak mendapatkan hak pengelolaan campaign atau sesi tersebut.

### FR-03 — Join Room

**Description:** Pengguna dapat bergabung ke campaign sebagai Player menggunakan kode undangan (*invite-only* pada Core MVP).

Requirements:
- FR-03.1: Player dapat memasukkan kode undangan.
- FR-03.2: Sistem memvalidasi kode undangan, status campaign, dan batas kapasitas campaign.
- FR-03.3: Sistem menambahkan pengguna sebagai Player pada keanggotaan campaign jika valid.
- FR-03.4: Sistem menolak kode yang tidak valid, nonaktif, atau jika campaign tidak memenuhi syarat bergabung.
- FR-03.5: Sistem mencegah keanggotaan ganda pada campaign yang sama.
- FR-03.6: Pengguna dapat melihat daftar campaign yang diikuti beserta perannya di masing-masing campaign.

Acceptance Criteria:
- Kode valid membawa Player ke campaign yang benar.
- Kode tidak valid atau kapasitas penuh menampilkan pesan kesalahan yang jelas.
- Pengguna tidak terdaftar dua kali pada campaign yang sama.
- Pengguna yang tidak memiliki izin tidak dapat bergabung melalui manipulasi request.

### FR-04 — Character Library

**Description:** Pengguna dapat menyimpan dan mengelola kumpulan karakter pribadi secara global dan menggunakannya pada satu atau lebih campaign.

Requirements:
- FR-04.1: Pengguna dapat melihat daftar karakter miliknya di *Character Library* global.
- FR-04.2: Pengguna dapat membuka detail karakter menggunakan **standard RPG-style character dashboard** sebagai tampilan utama (tata letak standar tanpa pengaturan ulang widget pada rilis pertama) serta akses ke *traditional character sheet* D&D 2024 dari sumber data yang sama (Decisions 21, 104).
- FR-04.3: Pengguna dapat membuat karakter baru.
- FR-04.4: Pengguna hanya dapat mengelola karakter yang menjadi miliknya.
- FR-04.5: Karakter yang telah dibuat dapat dipilih untuk digunakan dalam campaign dan dilepas dari suatu campaign tanpa menghapus karakter globalnya.
- FR-04.6: Penghapusan karakter global menerapkan konfirmasi pelindung serta *soft delete/archive* apabila karakter terkait riwayat campaign aktif.
- FR-04.7: Pengguna dapat melihat daftar *inventory/equipment* dasar karakternya pada campaign dengan model data yang *extensible* untuk pengembangan *hybrid inventory* pasca-rilis (Decision 97), serta mengelola *private Character Notes* yang hanya terlihat oleh pembuatnya dan tidak terlihat oleh DM (Decision 103).
- FR-04.8: Informasi dasar karakter (nama, avatar, species, class, level) terlihat oleh anggota campaign; informasi tambahan menggunakan kontrol visibilitas *Public/Private* sederhana sementara DM mempertahankan akses operasional yang dibutuhkan (Decision 104).

Acceptance Criteria:
- Daftar karakter menampilkan karakter milik pengguna.
- Karakter dapat dibuka untuk melihat informasi detail pada dashboard standar maupun sheet tradisional.
- Player dapat melihat *campaign inventory/equipment* dasar dan *private Character Notes* miliknya; DM dan anggota lain tidak dapat membaca *private Character Notes* milik Player.
- Data karakter tetap tersedia setelah pengguna keluar dan login kembali.
- Karakter dapat digunakan di beberapa campaign dengan *Campaign Character State* terpisah tanpa membuat salinan identitas yang tidak diperlukan.

### FR-05 — Create Character

**Description:** Pengguna dapat membuat karakter secara terpandu berdasarkan baseline D&D 5e 2024.

Requirements:
- FR-05.1: Pengguna dapat mengikuti alur pembuatan karakter terpandu (*step-by-step*), melewati bagian opsional, menyimpan *draft*, melanjutkan pengisian di lain waktu, dan mengedit melalui detail karakter.
- FR-05.2: Pengguna dapat mengisi nama karakter, memilih species, memilih class, menyimpan/menampilkan *Character Level*, mengisi daftar *inventory/equipment* dasar, serta memilih avatar dasar dan opsi kosmetik sederhana.
- FR-05.3: Sistem menyediakan pengisian data karakter yang diperlukan sesuai aturan D&D 2024.
- FR-05.4: Sistem memvalidasi input wajib dan pilihan terhadap baseline D&D 2024 (field yang memerlukan persetujuan DM mengikuti aturan campaign).
- FR-05.5: Sistem menyimpan karakter ke *Character Library* global.
- FR-05.6: Sistem memisahkan data dasar karakter (*Character Profile*) dari kondisi karakter dalam campaign (*Campaign Character State*).

Acceptance Criteria:
- Pengguna dapat menyelesaikan pembuatan karakter atau menyimpan *draft* dengan alur yang valid.
- Input wajib yang belum lengkap ditandai dengan jelas.
- Karakter yang selesai dibuat muncul pada *Character Library*.
- Data dasar karakter tidak berubah hanya karena current HP atau status dalam campaign berubah.

Catatan scope:
- Rincian lengkap seluruh field *character creation* dan aturan validasi detail D&D 2024 masih menjadi tugas desain lanjutan (*open design item*) dan tidak boleh dikarang sebelum disepakati.
- *Modular 2D Character Creator* lanjutan (Decision 19) dan kustomisasi widget dashboard lanjutan (Decision 104) berada di luar ruang lingkup Core MVP.

### FR-06 — DM Control Center

**Description:** DM memiliki pusat kontrol dalam campaign untuk melihat dan mengelola party, anggota, sesi, serta aktivitas combat selama sesi permainan.

Requirements:
- FR-06.1: DM dapat melihat daftar anggota campaign (*Member Directory*: nama, avatar, role) dan dapat mengelola anggota yang keluar atau dikeluarkan dengan tetap menjaga jejak riwayat campaign.
- FR-06.2: DM dapat melihat karakter yang digunakan oleh anggota campaign (termasuk informasi operasional yang dibutuhkan untuk manajemen campaign dan combat, tanpa mengakses *private Character Notes* milik Player).
- FR-06.3: DM dapat memulai/mengakhiri *Session* dan melihat daftar *Session* campaign (Decision 101).
- FR-06.4: DM dapat memperbarui *Character Level* secara manual pada campaign (Decision 98).
- FR-06.5: DM dapat mengakses pengelolaan monster, *initiative tracker*, HP, *Death Saving Throws*, dan *status effect*.
- FR-06.6: Informasi penting campaign disajikan dalam struktur dengan kepadatan informasi yang efisien untuk penggunaan DM saat combat.

Acceptance Criteria:
- Hanya DM pada campaign terkait yang memiliki akses ke kontrol khusus DM.
- DM dapat mengelola sesi, memperbarui Level secara manual, dan mengakses fitur combat dari area yang terorganisasi.
- DM tidak dapat membaca *private Character Notes* milik Player.
- Perubahan yang dilakukan DM tersimpan dan dapat dilihat oleh pengguna yang berwenang.

### FR-07 — HP Management and Death Saving Throws

**Description:** DM memegang kontrol penuh untuk memperbarui kondisi HP karakter secara manual (tanpa fitur Rest), serta sistem mendukung pelacakan *Death Saving Throws* selama combat.

Requirements:
- FR-07.1: DM dapat melihat current HP karakter.
- FR-07.2: DM dapat menambah atau mengurangi HP secara manual (Short Rest dan Long Rest serta kalkulasi pemulihan otomatis ditunda ke Post-Release; Decision 99).
- FR-07.3: DM dapat memperbarui temporary HP pada model *Campaign Character State*.
- FR-07.4: Sistem menyimpan dan menyinkronkan *Death Saving Throws* pada *Campaign Character State*, dengan DM memegang otoritas akhir atas hasil kematian dan konsekuensi naratifnya (Decision 100).
- FR-07.5: Sistem memvalidasi perubahan HP dan *Death Saving Throws* serta menyimpannya pada *Campaign Character State* tanpa mengubah *Character Profile* global.
- FR-07.6: Player dapat melihat kondisi HP dan *Death Saving Throws* terbaru secara real-time, namun tidak dapat mengubah HP secara langsung.

Acceptance Criteria:
- Perubahan HP dan *Death Saving Throws* tersimpan pada campaign yang benar dan tersinkronisasi real-time.
- Perubahan HP/status di satu campaign tidak memengaruhi kondisi karakter pada campaign lain.
- Permintaan perubahan HP dari akun non-DM pada campaign tersebut ditolak oleh backend.
- Sistem menangani input yang tidak valid tanpa merusak data.

Catatan:
Aturan detail seperti batas minimum/maksimum HP dan interaksi mekanik tambahan dengan aturan D&D 2024 akan dirinci dalam spesifikasi combat/game rules. Pelacakan *Resurrection* ditunda ke Post-Release (Decision 100).

### FR-08 — Monster Management

**Description:** DM dapat mengelola monster yang digunakan dalam campaign atau combat serta mengontrol visibilitas informasinya bagi Player.

Requirements:
- FR-08.1: DM dapat melihat daftar monster yang tersedia dan melihat seluruh detailnya (HP, AC, statblock, abilities, weaknesses/resistances).
- FR-08.2: DM dapat memilih monster dan menambahkannya ke encounter sebagai instance encounter.
- FR-08.3: Sistem menyimpan data instance monster yang diperlukan untuk pengelolaan combat secara terpisah dari data sumber monster.
- FR-08.4: DM dapat mengatur visibilitas informasi monster kepada Player secara *per-field* (bukan sekadar satu *switch* global).
- FR-08.5: Player hanya melihat informasi monster yang secara eksplisit dibagikan oleh DM.

Acceptance Criteria:
- DM dapat menambahkan monster ke encounter dan mengelolanya sebagai instance terpisah.
- Perubahan pada instance monster tidak mengubah data sumber monster.
- Player tidak menerima field monster yang disembunyikan oleh DM.
- Data monster berasal dari sumber yang sesuai dengan ruleset D&D 2024 dan ketentuan lisensinya.

### FR-09 — Initiative Tracker

**Description:** DM mengatur peserta dan urutan giliran combat, sedangkan baik DM maupun Player dapat melakukan *digital Initiative Roll* atau memasukkan hasil dadu fisik.

Requirements:
- FR-09.1: DM dapat menambahkan karakter dan monster ke *initiative tracker*.
- FR-09.2: Baik DM maupun Player dapat melakukan *digital Initiative Roll* (`d20 + modifier` sesuai D&D 2024, terintegrasi dengan Initiative Tracker) atau memasukkan hasil lemparan dadu fisik. Antarmuka Dice Roller penuh, kombinasi dadu lanjutan, dan *Roll History* lengkap ditunda ke Post-Release (Decision 96).
- FR-09.3: Input *initiative* dari Player langsung tercatat dan tersinkronisasi tanpa menunggu persetujuan DM, namun Player tidak dapat mengedit hasil yang sudah tercatat.
- FR-09.4: Sistem mengurutkan peserta berdasarkan nilai *initiative*; DM memegang otoritas akhir untuk mengoreksi nilai/urutan serta menyelesaikan hasil seri (*ties*) secara manual.
- FR-09.5: DM dapat berpindah ke peserta berikutnya, melacak giliran/ronde, dan mengelola peserta selama encounter berlangsung.
- FR-09.6: Sistem menampilkan peserta yang sedang mendapat giliran kepada anggota campaign yang berwenang.

Acceptance Criteria:
- Peserta combat tampil dalam urutan initiative yang benar.
- Input *initiative* Player langsung muncul dan terkunci dari pengeditan ulang oleh Player.
- DM dapat mengubah urutan, nilai, dan giliran aktif, lalu perubahan tersinkronisasi ke perangkat anggota.

### FR-10 — Status Effect Management

**Description:** DM memberikan dan mengelola *status effect* pada karakter atau monster dengan pembedaan kategori dan pelacakan durasi.

Requirements:
- FR-10.1: DM dapat menambahkan, memperbarui, dan menghapus *status effect* (Player dapat melihat tetapi tidak dapat mengubah secara langsung).
- FR-10.2: Sistem membedakan dengan jelas **Standard Conditions** (D&D 2024), **Custom Effects** buatan DM, dan **Cosmetic Effects**.
- FR-10.3: Sistem menyimpan sumber dan durasi efek (*turn-based*, *round-based*, atau *time-based*) serta dapat memberikan pengingat saat mendekati akhir/kedaluwarsa.
- FR-10.4: Efek tidak boleh otomatis mengubah HP atau statistik hanya berdasarkan nama efek; setiap efek mekanik harus memiliki definisi mekanik yang eksplisit.
- FR-10.5: Player dapat melihat *status effect* yang aktif pada karakternya secara real-time.

Acceptance Criteria:
- Status effect tersimpan pada entitas dan campaign yang benar serta terlihat oleh pengguna yang berwenang.
- Status effect dapat diperbarui atau dihapus hanya oleh DM campaign tersebut.
- Custom effect dan cosmetic effect tidak mengubah statistik atau mekanik karakter secara diam-diam.

### FR-11 — Real-Time Synchronization

**Description:** Sistem menyinkronkan perubahan data campaign antara DM dan Player secara real-time.

Requirements:
- FR-11.1: Perubahan data disimpan pada backend.
- FR-11.2: Sistem mengirimkan pembaruan kepada anggota campaign yang berwenang.
- FR-11.3: Aplikasi memperbarui tampilan berdasarkan data terbaru.
- FR-11.4: Sistem membatasi akses sinkronisasi berdasarkan keanggotaan dan role.
- FR-11.5: Aplikasi memberikan indikator ketika koneksi terputus atau proses sinkronisasi gagal.
- FR-11.6: Aplikasi dapat mengambil ulang data terbaru setelah koneksi pulih.

Acceptance Criteria:
- Perubahan HP atau status effect dari DM dapat terlihat pada perangkat Player.
- Pengguna di luar campaign tidak dapat menerima data privat campaign tersebut.
- Kegagalan koneksi tidak boleh ditampilkan seolah-olah perubahan berhasil tersimpan.
- Setelah koneksi pulih, aplikasi dapat mengambil data terbaru dari backend.

Catatan:
MVP menggunakan pendekatan online-first. Jaminan penyimpanan perubahan offline dan conflict resolution untuk perubahan offline belum termasuk persyaratan MVP.

## 5. Data Separation Requirements

Sistem harus memisahkan data identitas karakter dari kondisi karakter dalam campaign.

### 5.1 Character Profile

Menyimpan identitas dan data dasar karakter yang dapat digunakan kembali.

### 5.2 Campaign Character State

Menyimpan kondisi karakter pada campaign tertentu, misalnya:
- Current HP dan Temporary HP.
- Death Saving Throws.
- Campaign Level (atau pembaruan Level manual dalam campaign).
- Conditions / active status effects.
- Resource usage.
- Campaign inventory/equipment dasar (model *extensible* untuk *hybrid inventory*).
- Private Character Notes (hanya terlihat oleh Player pembuatnya; tidak terlihat oleh DM).

Acceptance Criteria:
- Satu Character Profile dapat dihubungkan dengan campaign yang berbeda sesuai aturan penggunaan karakter.
- Setiap campaign memiliki kondisi karakter yang terpisah.
- Perubahan kondisi dalam satu campaign tidak mengubah kondisi campaign lain.
- *Private Character Notes* tidak dapat diakses oleh DM maupun anggota campaign lainnya.

## 6. Non-Functional Requirements

### NFR-01 — Security

- Sistem harus menggunakan autentikasi untuk akses data privat.
- Hak akses harus divalidasi pada backend, bukan hanya disembunyikan pada UI.
- Database harus menggunakan kebijakan Row Level Security (RLS) yang sesuai.
- Secret key dengan hak istimewa tinggi tidak boleh disimpan di aplikasi Android.
- DM dan Player hanya dapat melakukan operasi sesuai role dan keanggotaannya.

### NFR-02 — Data Integrity

- Perubahan data penting harus disimpan secara konsisten.
- Operasi yang gagal harus memberikan hasil yang jelas.
- Perubahan satu campaign tidak boleh merusak data campaign lainnya.
- Sistem harus menghindari duplikasi keanggotaan dan data encounter yang tidak disengaja.

### NFR-03 — Performance

- Navigasi dan interaksi dasar harus terasa responsif.
- Perubahan data campaign harus disinkronkan tanpa pengguna perlu melakukan refresh manual secara terus-menerus.
- Detail target waktu respons dan batas beban pengguna akan ditentukan setelah pengujian awal.

### NFR-04 — Usability

- Player dan DM harus dapat membedakan area dan fungsi berdasarkan role.
- Informasi penting selama combat harus mudah dibaca.
- Kesalahan input harus disertai pesan yang dapat dipahami.
- Antarmuka harus tetap usable pada ukuran layar Android yang didukung.

### NFR-05 — Maintainability

- Kode harus mengikuti arsitektur dan coding guideline proyek.
- Logika bisnis tidak boleh seluruhnya ditempatkan di UI.
- Repository Pattern digunakan sebagai batas akses data.
- Fitur harus dapat diuji secara terpisah sejauh memungkinkan.
- Perubahan besar harus melalui review.

## 7. Proposed Core MVP User Flows

Karena role DM dan Player diberikan **per keanggotaan campaign** (Decision 1), alur setelah login bersifat **terpadu untuk akun pengguna**, lalu bercabang ke pengalaman DM atau Player sesuai campaign yang dipilih.

### Unified Post-Login Flow
1. Pengguna melakukan Register atau Login.
2. Masuk ke **Home / Campaign List** terpadu (menampilkan daftar campaign yang diikuti beserta peran akun di masing-masing campaign: DM atau Player, serta akses ke *Character Library*, *Create Room*, dan *Join Room*).

### Player Campaign Flow
1. Dari *Home / Campaign List*, membuka *Character Library* untuk membuat karakter baru (*guided creation* / *draft*) atau meninjau karakter yang ada.
2. Memilih **Join Room** dan memasukkan kode undangan campaign.
3. Memilih karakter dari *Character Library* untuk digunakan pada campaign tersebut.
4. Masuk ke **Player Campaign View** (dengan *standard RPG-style character dashboard* sebagai tampilan utama, akses ke *traditional character sheet*, daftar *campaign inventory/equipment* dasar, serta *private Character Notes*).
5. Mengikuti sesi combat: melakukan *digital Initiative Roll* (`d20 + modifier`) atau memasukkan hasil dadu fisik jika diminta, memantau giliran, serta melihat pembaruan HP, *Death Saving Throws*, *status effect*, Level, dan informasi monster yang dibagikan DM secara real-time.

### DM Campaign Flow
1. Dari *Home / Campaign List*, memilih **Create Room** dan memasukkan informasi campaign.
2. Membagikan kode undangan permanen kepada Player (dan mengelola/me-regenerate kode bila perlu).
3. Masuk ke **DM Control Center** pada campaign tersebut untuk memantau anggota (*Member Directory*), karakter party, dan daftar *Session*.
4. Memulai *Session* permainan (dan dapat memperbarui *Character Level* secara manual bila diperlukan).
5. Menyiapkan monster/encounter dan mengatur visibilitas field monster untuk Player.
6. Mengelola *Initiative Tracker*, memantau/mengoreksi nilai *initiative*, dan memajukan giliran/ronde.
7. Memperbarui HP, *temporary HP*, *Death Saving Throws*, dan *status effect* (beserta durasinya) secara manual selama combat berlangsung.
8. Mengakhiri *Session* sementara kondisi campaign dan karakter tetap tersimpan persisten lintas sesi.

## 8. MVP Testing Requirements

Pengujian MVP minimal harus mencakup:

### Authentication
- Registrasi berhasil dan gagal.
- Login berhasil dan gagal.
- Akses tanpa autentikasi.

### Room and Session
- Membuat campaign dan menghasilkan kode undangan.
- Join menggunakan kode valid dan kode tidak valid.
- Mencegah keanggotaan ganda.
- DM memulai dan mengakhiri Session, melihat daftar Session, serta memastikan state persisten antar-sesi.

### Character and Privacy
- Membuat karakter (termasuk *draft* dan edit) serta menampilkan *RPG dashboard* standar dan *traditional sheet*.
- Validasi field wajib.
- Menampilkan Character Library dan daftar *inventory/equipment* dasar.
- Menggunakan karakter pada beberapa campaign dan memastikan kondisi antar-campaign terpisah.
- Memverifikasi *private Character Notes* hanya dapat dibaca oleh Player pembuatnya (ditolak untuk DM dan Player lain).

### Combat
- Menambahkan monster dan mengatur visibilitas *per-field*.
- Mengatur initiative (digital `d20 + modifier` dan input dadu fisik Player/DM) serta mengubah urutan giliran dengan koreksi DM.
- Memperbarui HP, *temporary HP*, dan *Death Saving Throws*.
- Menambahkan dan menghapus status effect (Standard, Custom, Cosmetic).

### Synchronization and Security
- Perubahan DM muncul pada perangkat Player.
- Perubahan dari pengguna yang tidak berwenang ditolak.
- Koneksi terputus dan pulih.
- Pengguna dari campaign lain tidak dapat mengakses data privat.

## 9. Definition of MVP Completion

MVP dapat dianggap siap untuk uji coba awal apabila:

1. Fitur inti yang disepakati telah diimplementasikan.
2. Player dapat membuat karakter dan bergabung ke campaign.
3. DM dapat membuat campaign dan mengelola combat dasar.
4. Perubahan HP dan status effect tersinkronisasi dengan benar.
5. Hak akses DM dan Player telah diuji.
6. Tidak terdapat bug kritis yang menghalangi alur utama.
7. Tim telah melakukan pengujian menggunakan skenario sesi D&D secara langsung.
8. Hasil pengujian dan evaluasi telah didokumentasikan.

## 10. Open Decisions

Hal-hal berikut membedakan secara tegas antara **Keputusan Produk Disetujui** (`approved-decisions.md`), **Proposed Design Baselines** & **Proposed Technical Targets** (dirinci pada [`docs/design/design.md`](../design/design.md)), serta **Still Unresolved Items** yang belum dikunci:

### Proposed Design Baselines (Menunggu Konfirmasi Formal)
1. **Sumber Data Aturan & Monster:** Menggunakan **Official D&D SRD 5.2.1** (`https://www.dndbeyond.com/srd`) di bawah lisensi **CC BY 4.0** dengan atribusi wajib dan pemisahan tegas dari konten non-SRD maupun konten kustom DM (bukan jaminan hukum).
2. **Struktur Field Character Creation:** Menggunakan baseline SRD 5.2.1 (Identity, Ability Scores, Proficiencies, Combat, Equipment, Features, Spellcasting) dengan alur terpandu dan simpan draft.
3. **Katalog Kondisi & Aturan Validasi HP:** Menggunakan 15 kondisi standar SRD 5.2.1 (*Blinded* s/d *Unconscious*) dengan metadata terstruktur (`source`, `duration`, `applicationTime`, `appliedBy`, `expiration/removalStatus`) terpisah dari Custom/Cosmetic Effects; `Max HP > 0`, `0 <= Current HP <= Max HP` (validasi normal), `Temp HP >= 0`, dan DM mempertahankan otoritas koreksi serta *Death Saving Throws*.
4. **Arah Gaya Visual (`v0.4`):** **Warm Obsidian & Burnished Brass** (Dark Mode) dan **Illuminated Vellum & Bronze** (Light Mode) pada [`docs/design/design.md`](../design/design.md) (§3.4 & §6–7) *(menggantikan proposal awal v0.3 "Modern Arcane / Obsidian & Astral")*, memadukan tipografi `Cinzel` + `Alegreya Sans` (`tnum, lnum`), dua area pada layar Player (*Character Showcase* di atas + *Character Information* di bawah, kompatibel dengan avatar preset dasar Core MVP), serta inventaris aset di [`docs/design/assets/ATTRIBUTIONS.md`](../design/assets/ATTRIBUTIONS.md).
5. **Pendekatan Batas Numerik:** Menggunakan batas yang dapat dikonfigurasi di backend (`maxPlayersPerCampaign`, serta `maxMapUploadSize` dan `maxMapCacheSize` untuk Post-Release) tanpa *hardcoding* di klien.

### Proposed Technical Targets (Target Validasi Awal, Tidak Mengikat)
- **Target Performa & Skala Awal:** Respon UI lokal `< 100 ms`, sinkronisasi realtime `p95 < 1 s` (jaringan stabil), *cold launch* `< 3 s` pada perangkat Android kelas menengah, serta skenario uji beban awal minimal `1 DM + 5 Players` (bukan batas produk permanen).
- **Usulan Metrik Keberhasilan MVP:** Tingkat penyelesaian registrasi/*onboarding*, tingkat keberhasilan buat/gabung campaign, tingkat penyelesaian *character creation*, keandalan sinkronisasi real-time, penyelesaian alur combat inti, dan umpan balik kegunaan saat sesi tatap muka.

### Status Item Terbuka & Tindak Lanjut
1. **Identitas Visual (Arah, Warna, Tipografi):** **Canonical `v0.4` Aligned (Phase 2 & 3 Complete)** — Arah warna, tipografi (`Cinzel` + `Alegreya Sans`), dan gaya ilustrasi *semi-realistic high-fantasy + subtle anime linework* telah diselaraskan pada [`docs/design/design.md`](../design/design.md) (§3.4, §3.6, §6–7, §15.2) serta seluruh wireframe FigCraft Core MVP (`Phase 2–3` tervalidasi; input *Death Saving Throws* dikunci DM-only via `MOD-01` dan status campaign Core MVP dikunci `Active` & `Archived` saja).
2. **Tata Letak Player Character Showcase:** **Baseline Approved for UX Planning** — Baseline dua area (stage adaptif ~35%, single coordinated scroll, sticky Combat Vitals Bar, Death Saving Throws kontekstual, equipment slots opsional, M3 Secondary Tab Row, dan dua panel pada layar lebar) telah disetujui untuk UX Planning pada [`docs/design/design.md`](../design/design.md) Bagian 4.2.
3. **Verifikasi Mekanik SRD 5.2.1:** **Deferred to Rules/Data Modeling Validation** — SRD 5.2.1 (`CC BY 4.0`) tetap menjadi baseline usulan; verifikasi detail *Exhaustion*, *Multiclass*, *Spellcasting*, dan *Death Saving Throws* dilakukan sebelum implementasi *rules engine* dan tidak memblokir UX Planning.
4. **Batas Numerik:** **Configurable / Deferred** — Kapasitas campaign harus dapat dikonfigurasi di backend (`1 DM + 5 Players` hanya skenario uji awal); batas upload dan *cache* peta termasuk implementasi Post-Release.
5. **Rekonsiliasi Decision 85:** **Unresolved — Original Source Missing** — Isi asli Decision 85 belum tersedia dalam catatan repository saat ini dan tetap dibiarkan terbuka tanpa dikarang.
6. **Dependency & Arsitektur Teknis:** **Deferred to Technical Architecture** — Versi library, matriks kompatibilitas, dan detail arsitektur teknis diputuskan pada fase Technical Architecture.

---

**End of MVP Requirements v1.0 — Planning Baseline**
