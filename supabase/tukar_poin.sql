-- =====================================================================
-- Tambahan fitur Tukar Poin (Anggota 4)
-- Jalankan sekali di Supabase Dashboard > SQL Editor setelah schema.sql.
--
-- Trigger ini berjalan setiap aplikasi INSERT ke tabel penukaran:
--   1. memastikan hadiah ada dan stoknya masih tersedia,
--   2. mengisi poin_dipakai sesuai harga hadiah (tidak bisa diakali dari aplikasi),
--   3. memastikan sisa poin pengguna cukup,
--   4. mengurangi stok hadiah 1.
-- Bila salah satu gagal, INSERT dibatalkan dan pesannya tampil di aplikasi.
-- =====================================================================

create or replace function public.proses_penukaran()
returns trigger
language plpgsql
security definer set search_path = public
as $$
declare
    v_hadiah      public.hadiah%rowtype;
    v_poin_masuk  integer;
    v_poin_keluar integer;
begin
    -- Cegah dua penukaran bersamaan dari pengguna yang sama memakai poin yang sama
    perform pg_advisory_xact_lock(hashtext(new.user_id::text));

    select * into v_hadiah from public.hadiah where id = new.hadiah_id for update;
    if not found then
        raise exception 'Hadiah tidak ditemukan.';
    end if;
    if v_hadiah.stok <= 0 then
        raise exception 'Stok hadiah habis.';
    end if;

    new.poin_dipakai := v_hadiah.poin_dibutuhkan;
    new.status := 'Diproses';

    select coalesce(sum(poin), 0) into v_poin_masuk
        from public.setoran where user_id = new.user_id;
    select coalesce(sum(poin_dipakai), 0) into v_poin_keluar
        from public.penukaran where user_id = new.user_id;

    if v_poin_masuk - v_poin_keluar < new.poin_dipakai then
        raise exception 'Poin tidak cukup untuk menukar hadiah ini.';
    end if;

    update public.hadiah set stok = stok - 1 where id = new.hadiah_id;
    return new;
end;
$$;

drop trigger if exists sebelum_penukaran on public.penukaran;
create trigger sebelum_penukaran
    before insert on public.penukaran
    for each row execute function public.proses_penukaran();
