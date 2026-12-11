begin;

-- The campaign UPDATE is authorized by campaigns_update_dm. The trigger closes
-- dependent rows while the campaign is still archived, in the same transaction.
create or replace function private.prepare_reactivated_campaign()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
    update public.sessions
    set status = 'ended', ended_at = coalesce(ended_at, now())
    where campaign_id = old.id and status = 'active';

    update public.encounters
    set status = 'ended', updated_at = now()
    where campaign_id = old.id and status in ('prep', 'active');

    new.updated_at := now();
    return new;
end;
$$;

revoke all on function private.prepare_reactivated_campaign() from public, anon, authenticated;

drop trigger if exists trg_prepare_reactivated_campaign on public.campaigns;
create trigger trg_prepare_reactivated_campaign
    before update of status on public.campaigns
    for each row
    when (old.status = 'archived' and new.status = 'active')
    execute function private.prepare_reactivated_campaign();

create or replace function public.reactivate_campaign(p_campaign_id bigint)
returns boolean
language plpgsql
security invoker
set search_path = ''
as $$
begin
    if not private.is_active_dm(p_campaign_id) then
        return false;
    end if;

    update public.campaigns set status = 'active'
    where id = p_campaign_id and status = 'archived';

    return exists (
        select 1 from public.campaigns where id = p_campaign_id and status = 'active'
    );
end;
$$;

revoke all on function public.reactivate_campaign(bigint) from public, anon;
grant execute on function public.reactivate_campaign(bigint) to authenticated;

do $$
begin
    if not exists (
        select 1 from pg_catalog.pg_publication_tables
        where pubname = 'supabase_realtime' and schemaname = 'public' and tablename = 'campaigns'
    ) then
        alter publication supabase_realtime add table public.campaigns;
    end if;
end;
$$;

commit;

