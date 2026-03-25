-- Enable GiST for range overlaps
create extension if not exists btree_gist;

-- Ensure groomer_id has a btree operator and we have a range on time
-- Exclude overlapping (&&) time ranges per groomer
alter table grooming_appointments
    add column if not exists overlap_range tstzrange
    generated always as (
    tstzrange(
    scheduled_at,
    scheduled_at + (desired_minutes || ' minutes')::interval,
    '[)'
    )
    ) stored;

-- One appointment at a time per groomer: ranges must NOT overlap
do $$
begin
  if not exists (
    select 1
    from pg_constraint
    where conname = 'ga_no_overlap_per_groomer'
  ) then
alter table grooming_appointments
    add constraint ga_no_overlap_per_groomer
    exclude using gist (
        groomer_id with =,
        overlap_range with &&
      );
end if;
end $$;
