-- ============================================================================
-- D&D Campaign Companion — Private Security Helpers & RLS Policies (Migration 0002)
-- Follows: supabase-postgres-best-practices (security-rls-performance)
-- ============================================================================

create schema if not exists private;
revoke all on schema private from public, anon, authenticated;

-- Helper 1: Is current user an active member of campaign?
create or replace function private.is_active_member(p_campaign_id bigint)
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
    select exists (
        select 1
        from public.campaign_members cm
        where cm.campaign_id = p_campaign_id
          and cm.user_id = (select auth.uid())
          and cm.membership_status = 'active'
    );
$$;

-- Helper 2: Is current user the active DM of campaign?
create or replace function private.is_active_dm(p_campaign_id bigint)
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
    select exists (
        select 1
        from public.campaign_members cm
        where cm.campaign_id = p_campaign_id
          and cm.user_id = (select auth.uid())
          and cm.role = 'dm'
          and cm.membership_status = 'active'
    );
$$;

-- Helper 3: Is campaign currently active (not archived)?
create or replace function private.campaign_is_active(p_campaign_id bigint)
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
    select exists (
        select 1
        from public.campaigns c
        where c.id = p_campaign_id
          and c.status = 'active'
    );
$$;

-- Helper 4: Does current user own a completed (non-draft) character profile?
-- SECURITY DEFINER prevents RLS recursion between character_profiles and campaign_character_states.
create or replace function private.owns_completed_character_profile(p_profile_id bigint)
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
    select exists (
        select 1
        from public.character_profiles cp
        where cp.id = p_profile_id
          and cp.owner_user_id = (select auth.uid())
          and cp.is_draft = false
    );
$$;

-- Helper 5: Is a character profile linked to any campaign where current user is an active member?
-- SECURITY DEFINER prevents RLS recursion when campaign members read party character profiles.
create or replace function private.is_profile_shared_in_user_campaign(p_profile_id bigint)
returns boolean
language sql
stable
security definer
set search_path = ''
as $$
    select exists (
        select 1
        from public.campaign_character_states ccs
        join public.campaign_members cm
          on cm.campaign_id = ccs.campaign_id
        where ccs.character_profile_id = p_profile_id
          and cm.user_id = (select auth.uid())
          and cm.membership_status = 'active'
    );
$$;

grant usage on schema private to authenticated;
grant execute on function private.is_active_member(bigint) to authenticated;
grant execute on function private.is_active_dm(bigint) to authenticated;
grant execute on function private.campaign_is_active(bigint) to authenticated;
grant execute on function private.owns_completed_character_profile(bigint) to authenticated;
grant execute on function private.is_profile_shared_in_user_campaign(bigint) to authenticated;

-- ----------------------------------------------------------------------------
-- Explicit Least-Privilege Table Grants (revoke anon, grant authenticated)
-- ----------------------------------------------------------------------------
revoke all on all tables in schema public from anon;
revoke all on all sequences in schema public from anon;

grant select, insert, update on public.user_profiles to authenticated;
grant select, update, delete on public.campaigns to authenticated;
grant select, update on public.campaign_members to authenticated;
grant select, insert, update on public.sessions to authenticated;
grant select, insert, update, delete on public.character_profiles to authenticated;
grant select, insert, update on public.campaign_character_states to authenticated;
grant select, insert, update, delete on public.campaign_character_private_notes to authenticated;
grant select, insert, update, delete on public.status_effects to authenticated;
grant select, insert, update, delete on public.monsters to authenticated;
grant select, insert, update, delete on public.encounters to authenticated;
grant select, insert, update, delete on public.encounter_monsters to authenticated;
grant select on public.encounter_monster_shared_state to authenticated;
grant select, insert, update, delete on public.initiative_entries to authenticated;
grant usage, select on all sequences in schema public to authenticated;

-- ----------------------------------------------------------------------------
-- Enable RLS on ALL Core MVP Tables
-- ----------------------------------------------------------------------------
alter table public.user_profiles enable row level security;
alter table public.campaigns enable row level security;
alter table public.campaign_members enable row level security;
alter table public.sessions enable row level security;
alter table public.character_profiles enable row level security;
alter table public.campaign_character_states enable row level security;
alter table public.campaign_character_private_notes enable row level security;
alter table public.status_effects enable row level security;
alter table public.monsters enable row level security;
alter table public.encounters enable row level security;
alter table public.encounter_monsters enable row level security;
alter table public.encounter_monster_shared_state enable row level security;
alter table public.initiative_entries enable row level security;

-- ----------------------------------------------------------------------------
-- 1. user_profiles
-- ----------------------------------------------------------------------------
drop policy if exists user_profiles_select_self_or_party on public.user_profiles;
create policy user_profiles_select_self_or_party on public.user_profiles
for select to authenticated
using (
    id = (select auth.uid())
    or exists (
        select 1
        from public.campaign_members cm_self
        join public.campaign_members cm_other
          on cm_self.campaign_id = cm_other.campaign_id
        where cm_self.user_id = (select auth.uid())
          and cm_self.membership_status = 'active'
          and cm_other.user_id = public.user_profiles.id
    )
);

drop policy if exists user_profiles_insert_self on public.user_profiles;
create policy user_profiles_insert_self on public.user_profiles
for insert to authenticated
with check (id = (select auth.uid()));

drop policy if exists user_profiles_update_self on public.user_profiles;
create policy user_profiles_update_self on public.user_profiles
for update to authenticated
using (id = (select auth.uid()))
with check (id = (select auth.uid()));

-- ----------------------------------------------------------------------------
-- 2. campaigns (Created via create_campaign_with_dm RPC)
-- ----------------------------------------------------------------------------
drop policy if exists campaigns_select_member on public.campaigns;
create policy campaigns_select_member on public.campaigns
for select to authenticated
using (private.is_active_member(id));

drop policy if exists campaigns_update_dm on public.campaigns;
create policy campaigns_update_dm on public.campaigns
for update to authenticated
using (private.is_active_dm(id))
with check (private.is_active_dm(id));

drop policy if exists campaigns_delete_dm on public.campaigns;
create policy campaigns_delete_dm on public.campaigns
for delete to authenticated
using (private.is_active_dm(id));

-- ----------------------------------------------------------------------------
-- 3. campaign_members (Inserted via RPC only to block role spoofing)
-- ----------------------------------------------------------------------------
drop policy if exists campaign_members_select_member on public.campaign_members;
create policy campaign_members_select_member on public.campaign_members
for select to authenticated
using (private.is_active_member(campaign_id));

drop policy if exists campaign_members_update_dm_or_self_leave on public.campaign_members;
create policy campaign_members_update_dm_or_self_leave on public.campaign_members
for update to authenticated
using (
    private.is_active_dm(campaign_id)
    or (user_id = (select auth.uid()) and role = 'player')
)
with check (
    (private.is_active_dm(campaign_id) and role in ('dm', 'player'))
    or (
        user_id = (select auth.uid())
        and role = 'player'
        and membership_status = 'left'
    )
);

-- ----------------------------------------------------------------------------
-- 4. sessions
-- ----------------------------------------------------------------------------
drop policy if exists sessions_select_member on public.sessions;
create policy sessions_select_member on public.sessions
for select to authenticated
using (private.is_active_member(campaign_id));

drop policy if exists sessions_insert_dm on public.sessions;
create policy sessions_insert_dm on public.sessions
for insert to authenticated
with check (
    private.is_active_dm(campaign_id)
    and private.campaign_is_active(campaign_id)
    and created_by = (select auth.uid())
);

drop policy if exists sessions_update_dm on public.sessions;
create policy sessions_update_dm on public.sessions
for update to authenticated
using (private.is_active_dm(campaign_id) and private.campaign_is_active(campaign_id))
with check (private.is_active_dm(campaign_id) and private.campaign_is_active(campaign_id));

-- ----------------------------------------------------------------------------
-- 5. character_profiles (DM NEVER writes global character profiles — Dec 2)
-- ----------------------------------------------------------------------------
drop policy if exists character_profiles_select_owner_or_campaign_member on public.character_profiles;
create policy character_profiles_select_owner_or_campaign_member on public.character_profiles
for select to authenticated
using (
    owner_user_id = (select auth.uid())
    or private.is_profile_shared_in_user_campaign(id)
);

drop policy if exists character_profiles_insert_owner on public.character_profiles;
create policy character_profiles_insert_owner on public.character_profiles
for insert to authenticated
with check (owner_user_id = (select auth.uid()));

drop policy if exists character_profiles_update_owner on public.character_profiles;
create policy character_profiles_update_owner on public.character_profiles
for update to authenticated
using (owner_user_id = (select auth.uid()))
with check (owner_user_id = (select auth.uid()));

drop policy if exists character_profiles_delete_owner on public.character_profiles;
create policy character_profiles_delete_owner on public.character_profiles
for delete to authenticated
using (owner_user_id = (select auth.uid()));

-- ----------------------------------------------------------------------------
-- 6. campaign_character_states
--    DM updates HP, Temp HP, Campaign Level, Death Saves (Owner Lock 1. Opsi 1).
--    Player may only bind own completed hero or toggle extra_visibility / deactivate.
-- ----------------------------------------------------------------------------
drop policy if exists ccs_select_member on public.campaign_character_states;
create policy ccs_select_member on public.campaign_character_states
for select to authenticated
using (
    player_user_id = (select auth.uid())
    or private.is_active_dm(campaign_id)
    or (private.is_active_member(campaign_id) and extra_visibility = 'public')
);

drop policy if exists ccs_insert_player_own_hero on public.campaign_character_states;
create policy ccs_insert_player_own_hero on public.campaign_character_states
for insert to authenticated
with check (
    player_user_id = (select auth.uid())
    and private.is_active_member(campaign_id)
    and private.campaign_is_active(campaign_id)
    and private.owns_completed_character_profile(character_profile_id)
);

drop policy if exists ccs_update_dm_full on public.campaign_character_states;
create policy ccs_update_dm_full on public.campaign_character_states
for update to authenticated
using (private.is_active_dm(campaign_id) and private.campaign_is_active(campaign_id))
with check (private.is_active_dm(campaign_id) and private.campaign_is_active(campaign_id));

drop policy if exists ccs_update_player_visibility_only on public.campaign_character_states;
create policy ccs_update_player_visibility_only on public.campaign_character_states
for update to authenticated
using (
    player_user_id = (select auth.uid())
    and private.is_active_member(campaign_id)
    and private.campaign_is_active(campaign_id)
)
with check (
    player_user_id = (select auth.uid())
    and private.is_active_member(campaign_id)
    and private.campaign_is_active(campaign_id)
);
-- Note: A BEFORE UPDATE trigger in 0003 enforces that non-DM Players cannot alter
-- current_hp, max_hp, temp_hp, campaign_level, death_save_successes, or death_save_failures.

-- ----------------------------------------------------------------------------
-- 7. campaign_character_private_notes (STRICT AUTHOR ONLY — DM BLOCKED — Dec 103)
-- ----------------------------------------------------------------------------
drop policy if exists private_notes_select_author_only on public.campaign_character_private_notes;
create policy private_notes_select_author_only on public.campaign_character_private_notes
for select to authenticated
using (author_user_id = (select auth.uid()));

drop policy if exists private_notes_insert_author_only on public.campaign_character_private_notes;
create policy private_notes_insert_author_only on public.campaign_character_private_notes
for insert to authenticated
with check (
    author_user_id = (select auth.uid())
    and exists (
        select 1
        from public.campaign_character_states ccs
        where ccs.id = campaign_character_state_id
          and ccs.player_user_id = (select auth.uid())
    )
);

drop policy if exists private_notes_update_author_only on public.campaign_character_private_notes;
create policy private_notes_update_author_only on public.campaign_character_private_notes
for update to authenticated
using (author_user_id = (select auth.uid()))
with check (author_user_id = (select auth.uid()));

drop policy if exists private_notes_delete_author_only on public.campaign_character_private_notes;
create policy private_notes_delete_author_only on public.campaign_character_private_notes
for delete to authenticated
using (author_user_id = (select auth.uid()));

-- ----------------------------------------------------------------------------
-- 8. status_effects (DM writes; Active members read)
-- ----------------------------------------------------------------------------
drop policy if exists status_effects_select_member on public.status_effects;
create policy status_effects_select_member on public.status_effects
for select to authenticated
using (private.is_active_member(campaign_id));

drop policy if exists status_effects_dm_write on public.status_effects;
create policy status_effects_dm_write on public.status_effects
for all to authenticated
using (private.is_active_dm(campaign_id) and private.campaign_is_active(campaign_id))
with check (private.is_active_dm(campaign_id) and private.campaign_is_active(campaign_id));

-- ----------------------------------------------------------------------------
-- 9. monsters (SRD 5.2.1 readable by all authenticated; DM custom per campaign)
-- ----------------------------------------------------------------------------
drop policy if exists monsters_select_srd_or_dm on public.monsters;
create policy monsters_select_srd_or_dm on public.monsters
for select to authenticated
using (
    source_type = 'srd_5_2_1'
    or (campaign_id is not null and private.is_active_dm(campaign_id))
);

drop policy if exists monsters_dm_custom_write on public.monsters;
create policy monsters_dm_custom_write on public.monsters
for all to authenticated
using (
    source_type = 'dm_custom'
    and campaign_id is not null
    and private.is_active_dm(campaign_id)
    and private.campaign_is_active(campaign_id)
)
with check (
    source_type = 'dm_custom'
    and campaign_id is not null
    and private.is_active_dm(campaign_id)
    and private.campaign_is_active(campaign_id)
);

-- ----------------------------------------------------------------------------
-- 10. encounters (Active members read; DM writes)
-- ----------------------------------------------------------------------------
drop policy if exists encounters_select_member on public.encounters;
create policy encounters_select_member on public.encounters
for select to authenticated
using (private.is_active_member(campaign_id));

drop policy if exists encounters_dm_write on public.encounters;
create policy encounters_dm_write on public.encounters
for all to authenticated
using (private.is_active_dm(campaign_id) and private.campaign_is_active(campaign_id))
with check (private.is_active_dm(campaign_id) and private.campaign_is_active(campaign_id));

-- ----------------------------------------------------------------------------
-- 11. encounter_monsters (STRICT DM-ONLY — Players NEVER read raw statblocks)
-- ----------------------------------------------------------------------------
drop policy if exists encounter_monsters_dm_only on public.encounter_monsters;
create policy encounter_monsters_dm_only on public.encounter_monsters
for all to authenticated
using (private.is_active_dm(campaign_id))
with check (private.is_active_dm(campaign_id) and private.campaign_is_active(campaign_id));

-- ----------------------------------------------------------------------------
-- 12. encounter_monster_shared_state (Trigger-Maintained Read-Only Projection)
-- ----------------------------------------------------------------------------
drop policy if exists emss_select_member on public.encounter_monster_shared_state;
create policy emss_select_member on public.encounter_monster_shared_state
for select to authenticated
using (private.is_active_member(campaign_id));

-- ----------------------------------------------------------------------------
-- 13. initiative_entries (Player submits once & locks; DM has full override)
-- ----------------------------------------------------------------------------
drop policy if exists initiative_select_member on public.initiative_entries;
create policy initiative_select_member on public.initiative_entries
for select to authenticated
using (private.is_active_member(campaign_id));

drop policy if exists initiative_insert_dm_or_player_once on public.initiative_entries;
create policy initiative_insert_dm_or_player_once on public.initiative_entries
for insert to authenticated
with check (
    private.campaign_is_active(campaign_id)
    and (
        private.is_active_dm(campaign_id)
        or (
            private.is_active_member(campaign_id)
            and participant_type = 'character'
            and is_locked_by_player = true
            and submitted_by = (select auth.uid())
            and exists (
                select 1
                from public.campaign_character_states ccs
                where ccs.id = participant_id
                  and ccs.campaign_id = public.initiative_entries.campaign_id
                  and ccs.player_user_id = (select auth.uid())
                  and ccs.is_active_in_campaign = true
            )
        )
    )
);

drop policy if exists initiative_update_dm_only on public.initiative_entries;
create policy initiative_update_dm_only on public.initiative_entries
for update to authenticated
using (private.is_active_dm(campaign_id) and private.campaign_is_active(campaign_id))
with check (private.is_active_dm(campaign_id) and private.campaign_is_active(campaign_id));

drop policy if exists initiative_delete_dm_only on public.initiative_entries;
create policy initiative_delete_dm_only on public.initiative_entries
for delete to authenticated
using (private.is_active_dm(campaign_id) and private.campaign_is_active(campaign_id));
