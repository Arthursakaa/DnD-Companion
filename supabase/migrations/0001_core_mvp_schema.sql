-- ============================================================================
-- D&D Campaign Companion — Core MVP Schema (Migration 0001)
-- Ruleset Baseline: D&D 5e (2024) / SRD 5.2.1 (CC BY 4.0)
-- Architecture Ref: docs/architecture/technical-architecture.md
-- ============================================================================

create extension if not exists pgcrypto;

-- ----------------------------------------------------------------------------
-- 1. Unified Role-Agnostic User Profiles (Decision 1)
-- ----------------------------------------------------------------------------
create table if not exists public.user_profiles (
    id uuid primary key references auth.users (id) on delete cascade,
    display_name text not null check (char_length(trim(display_name)) between 1 and 80),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

-- ----------------------------------------------------------------------------
-- 2. Campaigns (Core MVP statuses locked to active / archived — Decision 32)
-- ----------------------------------------------------------------------------
create table if not exists public.campaigns (
    id bigint generated always as identity primary key,
    name text not null check (char_length(trim(name)) between 1 and 120),
    status text not null default 'active' check (status in ('active', 'archived')),
    max_players integer not null default 6 check (max_players between 1 and 20),
    invite_code text not null unique check (char_length(trim(invite_code)) between 6 and 24),
    invite_enabled boolean not null default true,
    created_by uuid not null references auth.users (id) on delete restrict,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index if not exists idx_campaigns_created_by on public.campaigns (created_by);
create index if not exists idx_campaigns_invite_code_lower on public.campaigns (lower(invite_code));

-- ----------------------------------------------------------------------------
-- 3. Campaign Members (Per-Campaign DM / Player Role — Decision 1, 27, 44)
-- ----------------------------------------------------------------------------
create table if not exists public.campaign_members (
    id bigint generated always as identity primary key,
    campaign_id bigint not null references public.campaigns (id) on delete cascade,
    user_id uuid not null references auth.users (id) on delete cascade,
    role text not null check (role in ('dm', 'player')),
    membership_status text not null default 'active' check (membership_status in ('active', 'removed', 'left')),
    joined_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (campaign_id, user_id)
);

create index if not exists idx_campaign_members_user_id on public.campaign_members (user_id);
create index if not exists idx_campaign_members_campaign_id on public.campaign_members (campaign_id);
create index if not exists idx_campaign_members_active_lookup
    on public.campaign_members (campaign_id, user_id, role, membership_status)
    where membership_status = 'active';

-- ----------------------------------------------------------------------------
-- 4. Simple Session Management (Decision 101)
-- ----------------------------------------------------------------------------
create table if not exists public.sessions (
    id bigint generated always as identity primary key,
    campaign_id bigint not null references public.campaigns (id) on delete cascade,
    session_number integer not null check (session_number >= 1),
    title text,
    status text not null default 'active' check (status in ('active', 'ended')),
    started_at timestamptz not null default now(),
    ended_at timestamptz,
    created_by uuid not null references auth.users (id) on delete restrict,
    unique (campaign_id, session_number)
);

create index if not exists idx_sessions_campaign_id on public.sessions (campaign_id);
create unique index if not exists idx_sessions_one_active_per_campaign
    on public.sessions (campaign_id)
    where status = 'active';

-- ----------------------------------------------------------------------------
-- 5. Global Character Profiles (Owner-Only, Reusable Across Campaigns — Dec 2, 25)
-- ----------------------------------------------------------------------------
create table if not exists public.character_profiles (
    id bigint generated always as identity primary key,
    owner_user_id uuid not null references auth.users (id) on delete cascade,
    name text not null default '' check (char_length(name) <= 100),
    species text not null default '',
    subspecies text,
    background text not null default '',
    class_name text not null default '',
    base_level integer not null default 1 check (base_level between 1 and 20),
    ability_scores jsonb not null default '{"str":10,"dex":10,"con":10,"int":10,"wis":10,"cha":10}'::jsonb,
    proficiencies jsonb not null default '{}'::jsonb,
    base_combat jsonb not null default '{"maxHp":10,"ac":10,"speedFt":30,"hitDice":"1d8"}'::jsonb,
    base_equipment jsonb not null default '[]'::jsonb,
    features_spells jsonb not null default '{}'::jsonb,
    bio jsonb not null default '{}'::jsonb,
    avatar_preset_id text not null default 'species_human_card',
    crest_trim text not null default 'brass' check (crest_trim in ('brass', 'verdigris', 'ochre')),
    is_draft boolean not null default true,
    is_archived boolean not null default false,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index if not exists idx_character_profiles_owner_user_id on public.character_profiles (owner_user_id);

-- ----------------------------------------------------------------------------
-- 6. Campaign Character State (Strictly Isolated per Campaign — Dec 25, 97, 98, 100)
-- ----------------------------------------------------------------------------
create table if not exists public.campaign_character_states (
    id bigint generated always as identity primary key,
    campaign_id bigint not null references public.campaigns (id) on delete cascade,
    character_profile_id bigint not null references public.character_profiles (id) on delete restrict,
    player_user_id uuid not null references auth.users (id) on delete cascade,
    is_active_in_campaign boolean not null default true,
    current_hp integer not null check (current_hp >= 0),
    max_hp integer not null check (max_hp > 0),
    temp_hp integer not null default 0 check (temp_hp >= 0),
    campaign_level integer not null default 1 check (campaign_level between 1 and 20),
    death_save_successes integer not null default 0 check (death_save_successes between 0 and 3),
    death_save_failures integer not null default 0 check (death_save_failures between 0 and 3),
    basic_inventory jsonb not null default '[]'::jsonb,
    extra_visibility text not null default 'public' check (extra_visibility in ('public', 'private')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index if not exists idx_ccs_campaign_id on public.campaign_character_states (campaign_id);
create index if not exists idx_ccs_player_user_id on public.campaign_character_states (player_user_id);
create index if not exists idx_ccs_character_profile_id on public.campaign_character_states (character_profile_id);
create unique index if not exists idx_ccs_one_active_hero_per_player_campaign
    on public.campaign_character_states (campaign_id, player_user_id)
    where is_active_in_campaign = true;

-- ----------------------------------------------------------------------------
-- 7. Private Character Notes (Isolated Table — NEVER Readable by DM — Dec 103)
-- ----------------------------------------------------------------------------
create table if not exists public.campaign_character_private_notes (
    id bigint generated always as identity primary key,
    campaign_character_state_id bigint not null unique references public.campaign_character_states (id) on delete cascade,
    author_user_id uuid not null references auth.users (id) on delete cascade,
    content text not null default '',
    updated_at timestamptz not null default now()
);

create index if not exists idx_private_notes_author_user_id on public.campaign_character_private_notes (author_user_id);

-- ----------------------------------------------------------------------------
-- 8. Status Effects (Standard 2024 / DM Custom / Cosmetic — Decision 8)
-- ----------------------------------------------------------------------------
create table if not exists public.status_effects (
    id bigint generated always as identity primary key,
    campaign_id bigint not null references public.campaigns (id) on delete cascade,
    target_type text not null check (target_type in ('character', 'monster_instance')),
    target_id bigint not null,
    category text not null check (category in ('standard', 'custom', 'cosmetic')),
    name text not null check (char_length(trim(name)) between 1 and 80),
    source text not null default '',
    description text not null default '',
    duration_value integer check (duration_value is null or duration_value >= 0),
    duration_unit text not null default 'indefinite' check (duration_unit in ('turns', 'rounds', 'minutes', 'indefinite')),
    applied_by uuid not null references auth.users (id) on delete restrict,
    applied_at timestamptz not null default now(),
    is_expired boolean not null default false
);

create index if not exists idx_status_effects_campaign_target
    on public.status_effects (campaign_id, target_type, target_id)
    where is_expired = false;

-- ----------------------------------------------------------------------------
-- 9. Monster Templates (SRD 5.2.1 Global Read-Only vs. Per-Campaign DM Custom)
-- ----------------------------------------------------------------------------
create table if not exists public.monsters (
    id bigint generated always as identity primary key,
    campaign_id bigint references public.campaigns (id) on delete cascade,
    source_type text not null check (source_type in ('srd_5_2_1', 'dm_custom')),
    srd_index text unique,
    name text not null check (char_length(trim(name)) between 1 and 120),
    cr text not null default '0',
    creature_type text not null default '',
    size text not null default 'Medium',
    max_hp integer not null check (max_hp > 0),
    ac integer not null check (ac > 0),
    initiative_mod integer not null default 0,
    base_stats jsonb not null default '{}'::jsonb,
    created_by uuid references auth.users (id) on delete set null,
    created_at timestamptz not null default now(),
    check (
        (source_type = 'srd_5_2_1' and campaign_id is null)
        or (source_type = 'dm_custom' and campaign_id is not null)
    )
);

create index if not exists idx_monsters_campaign_id on public.monsters (campaign_id);
create index if not exists idx_monsters_source_type on public.monsters (source_type);

-- ----------------------------------------------------------------------------
-- 10. Encounters (Supports Pre-Session Prep Mode — UX-02)
-- ----------------------------------------------------------------------------
create table if not exists public.encounters (
    id bigint generated always as identity primary key,
    campaign_id bigint not null references public.campaigns (id) on delete cascade,
    session_id bigint references public.sessions (id) on delete set null,
    title text not null default 'Combat Encounter',
    round_number integer not null default 1 check (round_number >= 1),
    active_turn_index integer not null default 0 check (active_turn_index >= 0),
    status text not null default 'prep' check (status in ('prep', 'active', 'ended')),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index if not exists idx_encounters_campaign_id on public.encounters (campaign_id);
create index if not exists idx_encounters_session_id on public.encounters (session_id);

-- ----------------------------------------------------------------------------
-- 11. Encounter Monsters (DM-Only Full State — FR-08.1–08.4)
-- ----------------------------------------------------------------------------
create table if not exists public.encounter_monsters (
    id bigint generated always as identity primary key,
    encounter_id bigint not null references public.encounters (id) on delete cascade,
    campaign_id bigint not null references public.campaigns (id) on delete cascade,
    source_monster_id bigint references public.monsters (id) on delete set null,
    instance_label text not null check (char_length(trim(instance_label)) between 1 and 120),
    current_hp integer not null check (current_hp >= 0),
    max_hp integer not null check (max_hp > 0),
    ac integer not null check (ac > 0),
    full_statblock jsonb not null default '{}'::jsonb,
    visibility_config jsonb not null default '{"name":true,"health_tier":true,"exact_hp":false,"ac":false,"abilities":false,"weaknesses":false}'::jsonb,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index if not exists idx_encounter_monsters_encounter_id on public.encounter_monsters (encounter_id);
create index if not exists idx_encounter_monsters_campaign_id on public.encounter_monsters (campaign_id);
create index if not exists idx_encounter_monsters_source_id on public.encounter_monsters (source_monster_id);

-- ----------------------------------------------------------------------------
-- 12. Trigger-Maintained Player Monster Projection (Zero Hidden Field Leaks)
-- ----------------------------------------------------------------------------
create table if not exists public.encounter_monster_shared_state (
    encounter_monster_id bigint primary key references public.encounter_monsters (id) on delete cascade,
    encounter_id bigint not null references public.encounters (id) on delete cascade,
    campaign_id bigint not null references public.campaigns (id) on delete cascade,
    shared_display_name text not null default 'Unknown Enemy',
    shared_health_tier text,
    shared_hp_text text,
    shared_ac integer,
    shared_abilities jsonb,
    shared_weaknesses jsonb,
    updated_at timestamptz not null default now()
);

create index if not exists idx_emss_encounter_id on public.encounter_monster_shared_state (encounter_id);
create index if not exists idx_emss_campaign_id on public.encounter_monster_shared_state (campaign_id);

-- ----------------------------------------------------------------------------
-- 13. Initiative Entries (Player Submits Once & Locks; DM Overrides — Dec 7, 96)
-- ----------------------------------------------------------------------------
create table if not exists public.initiative_entries (
    id bigint generated always as identity primary key,
    encounter_id bigint not null references public.encounters (id) on delete cascade,
    campaign_id bigint not null references public.campaigns (id) on delete cascade,
    participant_type text not null check (participant_type in ('character', 'monster_instance')),
    participant_id bigint not null,
    initiative_score integer not null,
    sort_order integer not null default 0,
    is_locked_by_player boolean not null default false,
    submitted_by uuid not null references auth.users (id) on delete restrict,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (encounter_id, participant_type, participant_id)
);

create index if not exists idx_initiative_encounter_id on public.initiative_entries (encounter_id);
create index if not exists idx_initiative_campaign_id on public.initiative_entries (campaign_id);
