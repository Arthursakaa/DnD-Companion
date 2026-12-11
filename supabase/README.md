# Supabase Migrations & Security Tests (`D&D Campaign Companion`)

Direktori ini berisi skema PostgreSQL Core MVP, kebijakan **Row Level Security (RLS)**, trigger proyeksi keamanan monster, fungsi RPC atomik, seed **SRD 5.2.1 (`CC BY 4.0`)**, dan pengujian keamanan negatif (`AGENTS.md` §8).

## Urutan Eksekusi di Supabase Dashboard (SQL Editor)

1. `migrations/0001_core_mvp_schema.sql` — Membuat 13 tabel inti + seluruh indeks FK & partial unique index.
2. `migrations/0002_rls_and_security_helpers.sql` — Membuat schema `private` (helper RLS) + kebijakan RLS ketat pada semua tabel + least-privilege `GRANT`.
3. `migrations/0003_triggers_rpcs_realtime.sql` — Trigger auto-profile signup, guard trigger Player-vs-DM, trigger proyeksi `encounter_monster_shared_state`, RPC `create_campaign_with_dm` / `join_campaign_by_invite_code` / `advance_encounter_turn`, serta konfigurasi publikasi `supabase_realtime`.
4. `migrations/0004_seed_srd_5_2_1_monsters.sql` — Memasukkan 341 monster resmi **D&D 5e (2024) SRD 5.2.1 (`CC BY 4.0`)** dengan `source_type = 'srd_5_2_1'` (idempoten, aman dijalankan ulang).
   - *Jika dijalankan lewat web Supabase SQL Editor (batas ukuran query ~250–500 KB):* jalankan 5 pecahan di `migrations/sql_editor_chunks/0004_part1_of_5.sql` s.d. `0004_part5_of_5.sql` secara berurutan (atau cukup tempel bergantian di satu tab `04 - Seed SRD 5.2.1 Monsters`).
5. `migrations/0005_campaign_reactivation.sql` — Menutup sesi dan encounter terbuka secara atomik saat DM mengaktifkan kembali campaign serta memublikasikan perubahan status campaign ke Realtime.
6. `tests/rls_negative_tests.sql` — Menjalankan pengujian RLS dan regresi reaktivasi dalam transaksi `BEGIN ... ROLLBACK`.

> [!IMPORTANT]
> Pastikan output `tests/rls_negative_tests.sql` menampilkan `ALL 5 NEGATIVE RLS SECURITY TESTS PASSED!` sebelum menghubungkan aplikasi ke data produksi.
