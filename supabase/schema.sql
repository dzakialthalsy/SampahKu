-- =====================================================================
-- Skema database SampahKu (Supabase)
-- Cara pakai: buka Supabase Dashboard > SQL Editor > New query,
-- tempel seluruh isi berkas ini, lalu klik Run. Cukup dijalankan sekali.
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. PROFIL PENGGUNA (fitur kelompok: register, login, edit profil)
-- Baris profil dibuat otomatis oleh trigger saat pengguna register.
-- ---------------------------------------------------------------------
create table if not exists public.profiles (
    id          uuid primary key references auth.users (id) on delete cascade,
    nama        text not null default '',
    foto_url    text,
    created_at  timestamptz not null default now()
);

create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer set search_path = public
as $$
begin
    insert into public.profiles (id, nama)
    values (new.id, coalesce(new.raw_user_meta_data ->> 'nama', ''));
    return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
    after insert on auth.users
    for each row execute function public.handle_new_user();

-- ---------------------------------------------------------------------
-- 2. FITUR ANGGOTA 1: SETOR SAMPAH
-- ---------------------------------------------------------------------
create table if not exists public.setoran (
    id            bigint generated always as identity primary key,
    user_id       uuid not null default auth.uid() references auth.users (id) on delete cascade,
    jenis_sampah  text not null,
    berat_kg      numeric(6, 2) not null check (berat_kg > 0),
    poin          integer not null default 0,
    catatan       text,
    created_at    timestamptz not null default now()
);

-- ---------------------------------------------------------------------
-- 3. FITUR ANGGOTA 2: LAPOR SAMPAH LIAR (pakai foto di Storage)
-- ---------------------------------------------------------------------
create table if not exists public.laporan (
    id          bigint generated always as identity primary key,
    user_id     uuid not null default auth.uid() references auth.users (id) on delete cascade,
    judul       text not null,
    lokasi      text not null,
    deskripsi   text,
    foto_url    text,
    status      text not null default 'Baru',
    created_at  timestamptz not null default now()
);

-- ---------------------------------------------------------------------
-- 4. FITUR ANGGOTA 3: JEMPUT SAMPAH (booking jadwal)
-- ---------------------------------------------------------------------
create table if not exists public.penjemputan (
    id            bigint generated always as identity primary key,
    user_id       uuid not null default auth.uid() references auth.users (id) on delete cascade,
    tanggal       date not null,
    alamat        text not null,
    jenis_sampah  text not null,
    catatan       text,
    status        text not null default 'Menunggu',
    created_at    timestamptz not null default now()
);

-- ---------------------------------------------------------------------
-- 5. FITUR ANGGOTA 4: TUKAR POIN
-- Tabel hadiah diisi lewat dashboard (data katalog).
-- Tabel penukaran diisi dari aplikasi (Create + Read).
-- ---------------------------------------------------------------------
create table if not exists public.hadiah (
    id               bigint generated always as identity primary key,
    nama             text not null,
    deskripsi        text,
    poin_dibutuhkan  integer not null check (poin_dibutuhkan > 0),
    gambar_url       text,
    stok             integer not null default 0,
    created_at       timestamptz not null default now()
);

create table if not exists public.penukaran (
    id           bigint generated always as identity primary key,
    user_id      uuid not null default auth.uid() references auth.users (id) on delete cascade,
    hadiah_id    bigint not null references public.hadiah (id),
    poin_dipakai integer not null check (poin_dipakai > 0),
    status       text not null default 'Diproses',
    created_at   timestamptz not null default now()
);

-- Contoh isi katalog hadiah (boleh diubah anggota 4)
insert into public.hadiah (nama, deskripsi, poin_dibutuhkan, stok)
select * from (values
    ('Tumbler Bambu',        'Tumbler ramah lingkungan 500 ml', 150, 20),
    ('Tas Belanja Kain',     'Tas belanja pengganti kantong plastik', 80, 30),
    ('Pulsa Rp10.000',       'Pulsa semua operator', 100, 50),
    ('Bibit Tanaman',        'Bibit tanaman hias dalam polybag', 50, 40),
    ('Sedotan Stainless',    'Set sedotan stainless dan sikat', 60, 25),
    ('Voucher Sembako',      'Voucher belanja sembako Rp25.000', 250, 15)
) as v (nama, deskripsi, poin_dibutuhkan, stok)
where not exists (select 1 from public.hadiah);

-- ---------------------------------------------------------------------
-- 6. ROW LEVEL SECURITY
-- Pengguna hanya bisa membaca dan mengubah datanya sendiri,
-- kecuali laporan dan hadiah yang boleh dibaca semua pengguna login.
-- ---------------------------------------------------------------------
alter table public.profiles    enable row level security;
alter table public.setoran     enable row level security;
alter table public.laporan     enable row level security;
alter table public.penjemputan enable row level security;
alter table public.hadiah      enable row level security;
alter table public.penukaran   enable row level security;

-- profiles
drop policy if exists "profil dibaca pengguna login" on public.profiles;
create policy "profil dibaca pengguna login" on public.profiles
    for select to authenticated using (true);
drop policy if exists "profil diubah pemiliknya" on public.profiles;
create policy "profil diubah pemiliknya" on public.profiles
    for update to authenticated using (id = auth.uid()) with check (id = auth.uid());

-- setoran, penjemputan, penukaran: hanya milik sendiri (CRUD)
do $$
declare t text;
begin
    foreach t in array array['setoran', 'penjemputan', 'penukaran'] loop
        execute format('drop policy if exists "%1$s milik sendiri" on public.%1$I', t);
        execute format(
            'create policy "%1$s milik sendiri" on public.%1$I for all to authenticated '
            'using (user_id = auth.uid()) with check (user_id = auth.uid())', t);
    end loop;
end $$;

-- laporan: semua pengguna login boleh membaca, hanya pemilik yang menulis
drop policy if exists "laporan dibaca pengguna login" on public.laporan;
create policy "laporan dibaca pengguna login" on public.laporan
    for select to authenticated using (true);
drop policy if exists "laporan ditulis pemiliknya" on public.laporan;
create policy "laporan ditulis pemiliknya" on public.laporan
    for insert to authenticated with check (user_id = auth.uid());
drop policy if exists "laporan diubah pemiliknya" on public.laporan;
create policy "laporan diubah pemiliknya" on public.laporan
    for update to authenticated using (user_id = auth.uid()) with check (user_id = auth.uid());
drop policy if exists "laporan dihapus pemiliknya" on public.laporan;
create policy "laporan dihapus pemiliknya" on public.laporan
    for delete to authenticated using (user_id = auth.uid());

-- hadiah: hanya dibaca dari aplikasi
drop policy if exists "hadiah dibaca pengguna login" on public.hadiah;
create policy "hadiah dibaca pengguna login" on public.hadiah
    for select to authenticated using (true);

-- ---------------------------------------------------------------------
-- 7. HAK AKSES TABEL
-- Proyek Supabase baru tidak otomatis memberi akses tabel ke pengguna login.
-- Tanpa bagian ini muncul error 42501 (permission denied).
-- ---------------------------------------------------------------------
grant usage on schema public to authenticated;
grant select, update on public.profiles to authenticated;
grant select, insert, update, delete
    on public.setoran, public.laporan, public.penjemputan, public.penukaran
    to authenticated;
grant select on public.hadiah to authenticated;
grant usage, select on all sequences in schema public to authenticated;

-- ---------------------------------------------------------------------
-- 8. STORAGE (Cloud Storage untuk gambar)
-- Bucket publik: gambar bisa ditampilkan lewat URL publik.
-- Pengguna hanya boleh mengunggah ke folder bernama id-nya sendiri,
-- contoh: foto-profil/<user_id>/1733000000000.jpg
-- ---------------------------------------------------------------------
insert into storage.buckets (id, name, public)
values ('foto-profil', 'foto-profil', true),
       ('foto-laporan', 'foto-laporan', true)
on conflict (id) do nothing;

drop policy if exists "unggah ke folder sendiri" on storage.objects;
create policy "unggah ke folder sendiri" on storage.objects
    for insert to authenticated
    with check (
        bucket_id in ('foto-profil', 'foto-laporan')
        and (storage.foldername(name))[1] = auth.uid()::text
    );

drop policy if exists "hapus file sendiri" on storage.objects;
create policy "hapus file sendiri" on storage.objects
    for delete to authenticated
    using (
        bucket_id in ('foto-profil', 'foto-laporan')
        and (storage.foldername(name))[1] = auth.uid()::text
    );
