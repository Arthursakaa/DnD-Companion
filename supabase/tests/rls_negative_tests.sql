-- ============================================================================
-- D&D Campaign Companion — Mandatory Negative Security & RLS Test Suite
-- Ref: docs/architecture/technical-architecture.md §4.4
-- Safe to run in Supabase SQL Editor (wrapped in BEGIN ... ROLLBACK)
-- ============================================================================

begin;

do $$
declare
    v_dm_id uuid := gen_random_uuid();
    v_player_id uuid := gen_random_uuid();
    v_outsider_id uuid := gen_random_uuid();
    v_campaign_id bigint;
    v_invite_code text;
    v_profile_id bigint;
    v_ccs_id bigint;
    v_enc_id bigint;
    v_em_id bigint;
    v_count integer;
    v_shared record;
    v_failed boolean;
begin
    -- Seed 3 isolated auth users for test transaction
    insert into auth.users (id, email, raw_user_meta_data)
    values
        (v_dm_id, 'dm_test@example.com', '{"display_name":"Test DM"}'::jsonb),
        (v_player_id, 'player_test@example.com', '{"display_name":"Test Player"}'::jsonb),
        (v_outsider_id, 'outsider_test@example.com', '{"display_name":"Test Outsider"}'::jsonb);

    -- Act as DM: create campaign
    perform set_config('request.jwt.claim.sub', v_dm_id::text, true);
    perform set_config('role', 'authenticated', true);

    select c.campaign_id, c.invite_code into v_campaign_id, v_invite_code
    from public.create_campaign_with_dm('RLS Test Room', 5) c;

    -- Act as Player: join campaign, create completed hero, bind state, write private note
    perform set_config('request.jwt.claim.sub', v_player_id::text, true);
    perform public.join_campaign_by_invite_code(v_invite_code);

    insert into public.character_profiles (owner_user_id, name, species, class_name, base_level, is_draft)
    values (v_player_id, 'Lyra Test', 'Elf', 'Ranger', 4, false)
    returning id into v_profile_id;

    insert into public.campaign_character_states (
        campaign_id, character_profile_id, player_user_id,
        current_hp, max_hp, temp_hp, campaign_level
    )
    values (v_campaign_id, v_profile_id, v_player_id, 24, 32, 5, 4)
    returning id into v_ccs_id;

    insert into public.campaign_character_private_notes (campaign_character_state_id, author_user_id, content)
    values (v_ccs_id, v_player_id, 'TOP SECRET PLAYER NOTE - DM MUST NEVER SEE THIS');

    -- Act as DM: create encounter + hidden monster
    perform set_config('request.jwt.claim.sub', v_dm_id::text, true);
    insert into public.encounters (campaign_id, title, status)
    values (v_campaign_id, 'Ambush', 'active')
    returning id into v_enc_id;

    insert into public.encounter_monsters (
        encounter_id, campaign_id, instance_label, current_hp, max_hp, ac, visibility_config
    )
    values (
        v_enc_id, v_campaign_id, 'Secret Vampire 1', 82, 82, 16,
        '{"name":false,"health_tier":false,"exact_hp":false,"ac":false,"abilities":false,"weaknesses":false}'::jsonb
    )
    returning id into v_em_id;

    -- ========================================================================
    -- TEST 1: DM SELECT * FROM campaign_character_private_notes MUST return 0 rows
    -- ========================================================================
    select count(*) into v_count from public.campaign_character_private_notes;
    if v_count <> 0 then
        raise exception 'FAIL TEST 1: DM saw % private note rows!', v_count;
    end if;

    -- ========================================================================
    -- TEST 2: Player SELECT * FROM encounter_monsters MUST return 0 rows,
    --         and encounter_monster_shared_state MUST hide name/HP/AC
    -- ========================================================================
    perform set_config('request.jwt.claim.sub', v_player_id::text, true);
    select count(*) into v_count from public.encounter_monsters;
    if v_count <> 0 then
        raise exception 'FAIL TEST 2a: Player saw % raw encounter_monsters rows!', v_count;
    end if;

    select * into v_shared from public.encounter_monster_shared_state where encounter_monster_id = v_em_id;
    if v_shared.shared_display_name <> 'Unknown Enemy'
       or v_shared.shared_hp_text is not null
       or v_shared.shared_ac is not null then
        raise exception 'FAIL TEST 2b: Hidden monster fields leaked in shared_state!';
    end if;

    -- ========================================================================
    -- TEST 3: Player UPDATE on HP / Campaign Level / Death Saves MUST be rejected
    -- ========================================================================
    v_failed := false;
    begin
        update public.campaign_character_states
        set current_hp = 32, campaign_level = 20, death_save_successes = 3
        where id = v_ccs_id;
    exception when insufficient_privilege then
        v_failed := true;
    end;
    if not v_failed then
        raise exception 'FAIL TEST 3: Player was allowed to mutate HP/Level/Death Saves!';
    end if;

    -- ========================================================================
    -- TEST 4: Player submits Initiative once, then UPDATE MUST be blocked
    -- ========================================================================
    insert into public.initiative_entries (
        encounter_id, campaign_id, participant_type, participant_id,
        initiative_score, is_locked_by_player, submitted_by
    )
    values (v_enc_id, v_campaign_id, 'character', v_ccs_id, 14, true, v_player_id);

    update public.initiative_entries set initiative_score = 25 where encounter_id = v_enc_id;
    select count(*) into v_count
    from public.initiative_entries
    where encounter_id = v_enc_id and initiative_score = 25;
    if v_count <> 0 then
        raise exception 'FAIL TEST 4: Player was able to edit locked initiative score!';
    end if;

    -- ========================================================================
    -- TEST 5: Non-member querying by campaign ID MUST return 0 rows
    -- ========================================================================
    perform set_config('request.jwt.claim.sub', v_outsider_id::text, true);
    select count(*) into v_count from public.campaigns where id = v_campaign_id;
    if v_count <> 0 then
        raise exception 'FAIL TEST 5: Non-member saw campaign row!';
    end if;

    raise notice 'ALL 5 NEGATIVE RLS SECURITY TESTS PASSED!';

    -- DM reactivation returns an archived campaign to prep and preserves its history.
    perform set_config('request.jwt.claim.sub', v_dm_id::text, true);
    insert into public.sessions (campaign_id, session_number, created_by)
    values (v_campaign_id, 1, v_dm_id);
    insert into public.encounters (campaign_id, title, status)
    values (v_campaign_id, 'Prepared encounter', 'prep');
    update public.campaigns set status = 'archived' where id = v_campaign_id;

    perform set_config('request.jwt.claim.sub', v_player_id::text, true);
    if public.reactivate_campaign(v_campaign_id) then
        raise exception 'Player reactivation reported success!';
    end if;
    if not exists (select 1 from public.campaigns where id = v_campaign_id and status = 'archived')
       or not exists (select 1 from public.encounters where id = v_enc_id and status = 'active') then
        raise exception 'Player reactivation changed archived campaign or encounter!';
    end if;

    perform set_config('request.jwt.claim.sub', v_dm_id::text, true);
    if not public.reactivate_campaign(v_campaign_id) then
        raise exception 'DM reactivation reported failure!';
    end if;
    if not public.reactivate_campaign(v_campaign_id) then
        raise exception 'Retrying DM reactivation reported failure!';
    end if;
    if not exists (select 1 from public.campaigns where id = v_campaign_id and status = 'active')
       or not exists (
           select 1 from public.sessions
           where campaign_id = v_campaign_id and session_number = 1 and status = 'ended' and ended_at is not null
       )
       or (select count(*) from public.encounters where campaign_id = v_campaign_id and status = 'ended') <> 2
       or not exists (select 1 from public.initiative_entries where encounter_id = v_enc_id and initiative_score = 14)
       or not exists (select 1 from public.campaign_character_states where id = v_ccs_id and current_hp = 24) then
        raise exception 'DM reactivation failed to close live activity or preserve history!';
    end if;

    raise notice 'CAMPAIGN REACTIVATION REGRESSION PASSED!';
end $$;

rollback;
