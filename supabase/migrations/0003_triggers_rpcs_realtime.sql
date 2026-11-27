-- ============================================================================
-- D&D Campaign Companion — Triggers, Atomic RPCs & Realtime (Migration 0003)
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1. Auto-create user_profiles row on auth.users signup
-- ----------------------------------------------------------------------------
create or replace function private.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_display_name text;
begin
    v_display_name := coalesce(
        nullif(trim(new.raw_user_meta_data ->> 'display_name'), ''),
        split_part(coalesce(new.email, 'Adventurer'), '@', 1)
    );

    insert into public.user_profiles (id, display_name)
    values (new.id, left(v_display_name, 80))
    on conflict (id) do nothing;

    return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
    after insert on auth.users
    for each row execute function private.handle_new_user();

-- ----------------------------------------------------------------------------
-- 2. Guard Trigger: Non-DM Players CANNOT mutate DM-only combat fields on CCS
--    (Enforces Owner Lock 1. Opsi 1: HP, Temp HP, Level & Death Saves = DM-only)
-- ----------------------------------------------------------------------------
create or replace function private.guard_ccs_player_update()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
    -- Service/admin SQL migrations or active DM may update all operational fields
    if (select auth.uid()) is null or private.is_active_dm(old.campaign_id) then
        new.updated_at := now();
        return new;
    end if;

    if new.current_hp is distinct from old.current_hp
       or new.max_hp is distinct from old.max_hp
       or new.temp_hp is distinct from old.temp_hp
       or new.campaign_level is distinct from old.campaign_level
       or new.death_save_successes is distinct from old.death_save_successes
       or new.death_save_failures is distinct from old.death_save_failures
       or new.campaign_id is distinct from old.campaign_id
       or new.character_profile_id is distinct from old.character_profile_id
       or new.player_user_id is distinct from old.player_user_id then
        raise exception 'Players cannot modify DM-controlled combat fields (HP, Temp HP, Campaign Level, or Death Saving Throws).'
            using errcode = '42501';
    end if;

    new.updated_at := now();
    return new;
end;
$$;

drop trigger if exists trg_guard_ccs_player_update on public.campaign_character_states;
create trigger trg_guard_ccs_player_update
    before update on public.campaign_character_states
    for each row execute function private.guard_ccs_player_update();

-- ----------------------------------------------------------------------------
-- 3. Trigger Projection: encounter_monsters -> encounter_monster_shared_state
--    (Zero hidden monster fields ever enter Player API or Realtime payloads)
-- ----------------------------------------------------------------------------
create or replace function private.sync_encounter_monster_shared_state()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_vis jsonb := coalesce(new.visibility_config, '{}'::jsonb);
    v_show_name boolean := coalesce((v_vis ->> 'name')::boolean, false);
    v_show_tier boolean := coalesce((v_vis ->> 'health_tier')::boolean, false);
    v_show_exact_hp boolean := coalesce((v_vis ->> 'exact_hp')::boolean, false);
    v_show_ac boolean := coalesce((v_vis ->> 'ac')::boolean, false);
    v_show_abilities boolean := coalesce((v_vis ->> 'abilities')::boolean, false);
    v_show_weaknesses boolean := coalesce((v_vis ->> 'weaknesses')::boolean, false);
    v_tier text;
begin
    if new.current_hp <= 0 then
        v_tier := 'Defeated';
    elsif new.current_hp * 2 <= new.max_hp then
        v_tier := 'Bloodied';
    else
        v_tier := 'Healthy';
    end if;

    insert into public.encounter_monster_shared_state (
        encounter_monster_id,
        encounter_id,
        campaign_id,
        shared_display_name,
        shared_health_tier,
        shared_hp_text,
        shared_ac,
        shared_abilities,
        shared_weaknesses,
        updated_at
    )
    values (
        new.id,
        new.encounter_id,
        new.campaign_id,
        case when v_show_name then new.instance_label else 'Unknown Enemy' end,
        case when v_show_tier then v_tier else null end,
        case when v_show_exact_hp then format('%s / %s HP', new.current_hp, new.max_hp) else null end,
        case when v_show_ac then new.ac else null end,
        case when v_show_abilities then new.full_statblock -> 'abilities' else null end,
        case when v_show_weaknesses then new.full_statblock -> 'weaknesses' else null end,
        now()
    )
    on conflict (encounter_monster_id) do update
    set
        shared_display_name = excluded.shared_display_name,
        shared_health_tier = excluded.shared_health_tier,
        shared_hp_text = excluded.shared_hp_text,
        shared_ac = excluded.shared_ac,
        shared_abilities = excluded.shared_abilities,
        shared_weaknesses = excluded.shared_weaknesses,
        updated_at = now();

    return new;
end;
$$;

drop trigger if exists trg_sync_encounter_monster_shared_state on public.encounter_monsters;
create trigger trg_sync_encounter_monster_shared_state
    after insert or update on public.encounter_monsters
    for each row execute function private.sync_encounter_monster_shared_state();

-- ----------------------------------------------------------------------------
-- 4. Atomic RPC: create_campaign_with_dm (FR-02, Decision 30 & 31)
-- ----------------------------------------------------------------------------
create or replace function public.create_campaign_with_dm(
    p_name text,
    p_max_players integer default 6
)
returns table (
    campaign_id bigint,
    invite_code text
)
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_uid uuid := (select auth.uid());
    v_code text;
    v_campaign_id bigint;
    v_raw text;
begin
    if v_uid is null then
        raise exception 'Authentication required' using errcode = '42501';
    end if;

    if p_name is null or char_length(trim(p_name)) = 0 then
        raise exception 'Campaign name is required' using errcode = '22023';
    end if;

    if p_max_players < 1 or p_max_players > 20 then
        raise exception 'Player capacity must be between 1 and 20' using errcode = '22023';
    end if;

    -- Generate cryptographically random reusable invite code (e.g., DND-A7K9M2)
    v_raw := upper(encode(extensions.gen_random_bytes(5), 'hex'));
    v_code := 'DND-' || substr(v_raw, 1, 6);

    insert into public.campaigns (name, status, max_players, invite_code, invite_enabled, created_by)
    values (trim(p_name), 'active', p_max_players, v_code, true, v_uid)
    returning id into v_campaign_id;

    insert into public.campaign_members (campaign_id, user_id, role, membership_status)
    values (v_campaign_id, v_uid, 'dm', 'active');

    return query select v_campaign_id, v_code;
end;
$$;

-- ----------------------------------------------------------------------------
-- 5. Atomic RPC: join_campaign_by_invite_code (FR-03, Anti-Spoof Player Role)
-- ----------------------------------------------------------------------------
create or replace function public.join_campaign_by_invite_code(p_code text)
returns table (
    campaign_id bigint,
    already_member boolean
)
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_uid uuid := (select auth.uid());
    v_camp record;
    v_existing record;
    v_active_players integer;
begin
    if v_uid is null then
        raise exception 'Authentication required' using errcode = '42501';
    end if;

    select c.id, c.status, c.max_players, c.invite_enabled
    into v_camp
    from public.campaigns c
    where lower(c.invite_code) = lower(trim(coalesce(p_code, '')))
    limit 1
    for update;

    if v_camp.id is null or v_camp.invite_enabled = false then
        raise exception 'Invite code is invalid or disabled' using errcode = 'P0002';
    end if;

    if v_camp.status <> 'active' then
        raise exception 'This campaign is archived and cannot accept new members' using errcode = 'P0001';
    end if;

    select cm.id, cm.membership_status
    into v_existing
    from public.campaign_members cm
    where cm.campaign_id = v_camp.id
      and cm.user_id = v_uid
    limit 1;

    if v_existing.id is not null and v_existing.membership_status = 'active' then
        return query select v_camp.id, true;
        return;
    end if;

    select count(*)
    into v_active_players
    from public.campaign_members cm
    where cm.campaign_id = v_camp.id
      and cm.role = 'player'
      and cm.membership_status = 'active';

    if v_active_players >= v_camp.max_players then
        raise exception 'Campaign has reached maximum player capacity' using errcode = 'P0001';
    end if;

    if v_existing.id is not null then
        update public.campaign_members
        set membership_status = 'active', role = 'player', updated_at = now()
        where id = v_existing.id;
    else
        insert into public.campaign_members (campaign_id, user_id, role, membership_status)
        values (v_camp.id, v_uid, 'player', 'active');
    end if;

    return query select v_camp.id, false;
end;
$$;

-- ----------------------------------------------------------------------------
-- 6. Atomic RPC: advance_encounter_turn (DM-Only Turn Progression & Effect Tick)
-- ----------------------------------------------------------------------------
create or replace function public.advance_encounter_turn(p_encounter_id bigint)
returns table (
    round_number integer,
    active_turn_index integer
)
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_enc record;
    v_count integer;
    v_next_index integer;
    v_next_round integer;
begin
    select e.id, e.campaign_id, e.round_number, e.active_turn_index, e.status
    into v_enc
    from public.encounters e
    where e.id = p_encounter_id;

    if v_enc.id is null then
        raise exception 'Encounter not found' using errcode = 'P0002';
    end if;

    if not private.is_active_dm(v_enc.campaign_id) then
        raise exception 'Only the campaign DM may advance combat turns' using errcode = '42501';
    end if;

    if not private.campaign_is_active(v_enc.campaign_id) then
        raise exception 'Cannot advance turns in an archived campaign' using errcode = 'P0001';
    end if;

    select count(*) into v_count
    from public.initiative_entries ie
    where ie.encounter_id = p_encounter_id;

    if v_count = 0 then
        raise exception 'Cannot advance turn with zero participants' using errcode = 'P0001';
    end if;

    v_next_index := v_enc.active_turn_index + 1;
    v_next_round := v_enc.round_number;

    if v_next_index >= v_count then
        v_next_index := 0;
        v_next_round := v_enc.round_number + 1;

        -- Tick round-based status effects when a full round completes
        update public.status_effects
        set duration_value = greatest(0, duration_value - 1),
            is_expired = (duration_value - 1 <= 0)
        where campaign_id = v_enc.campaign_id
          and is_expired = false
          and duration_unit = 'rounds'
          and duration_value is not null;
    end if;

    update public.encounters
    set round_number = v_next_round,
        active_turn_index = v_next_index,
        status = 'active',
        updated_at = now()
    where id = p_encounter_id;

    return query select v_next_round, v_next_index;
end;
$$;

revoke execute on function public.create_campaign_with_dm(text, integer) from public, anon;
revoke execute on function public.join_campaign_by_invite_code(text) from public, anon;
revoke execute on function public.advance_encounter_turn(bigint) from public, anon;

grant execute on function public.create_campaign_with_dm(text, integer) to authenticated;
grant execute on function public.join_campaign_by_invite_code(text) to authenticated;
grant execute on function public.advance_encounter_turn(bigint) to authenticated;

-- ----------------------------------------------------------------------------
-- 7. Supabase Realtime Publication (Never includes campaign_character_private_notes)
-- ----------------------------------------------------------------------------
do $$
declare
    v_tbl text;
begin
    foreach v_tbl in array array[
        'sessions',
        'campaign_character_states',
        'encounters',
        'initiative_entries',
        'status_effects',
        'encounter_monsters',
        'encounter_monster_shared_state'
    ]
    loop
        if not exists (
            select 1
            from pg_publication_tables
            where pubname = 'supabase_realtime'
              and schemaname = 'public'
              and tablename = v_tbl
        ) then
            execute format('alter publication supabase_realtime add table public.%I', v_tbl);
        end if;
    end loop;
end $$;
