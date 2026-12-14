-- VideoCall app ke liye Supabase schema
-- Supabase Dashboard > SQL Editor me ye poora script run karo (ek baar).
-- Demo policies hain (anon sab kuch kar sakta hai) taaki bina login ke demo chale.
-- Production me inhe auth.uid() based policies se badalna.

-- Profiles (contacts)
create table if not exists public.profiles (
  id uuid primary key,
  name text not null,
  avatar_url text default '',
  phone text default '',
  is_online boolean default false,
  last_seen text default '',
  created_at timestamptz default now()
);

-- Chat messages
create table if not exists public.messages (
  id uuid primary key default gen_random_uuid(),
  sender_id uuid not null references public.profiles(id) on delete cascade,
  receiver_id uuid not null references public.profiles(id) on delete cascade,
  text text default '',
  image_url text,
  video_url text,
  created_at timestamptz default now()
);

-- Call history
create table if not exists public.call_logs (
  id uuid primary key default gen_random_uuid(),
  caller_id uuid references public.profiles(id) on delete cascade,
  receiver_id uuid references public.profiles(id) on delete cascade,
  is_video boolean default false,
  direction text default 'Outgoing',
  duration_sec int default 0,
  created_at timestamptz default now()
);

-- Demo RLS policies (anon full access — sirf demo ke liye)
alter table public.profiles enable row level security;
alter table public.messages enable row level security;
alter table public.call_logs enable row level security;

create policy "anon all profiles" on public.profiles for all using (true) with check (true);
create policy "anon all messages" on public.messages for all using (true) with check (true);
create policy "anon all call_logs" on public.call_logs for all using (true) with check (true);

-- Seed demo users (fixed UUIDs — app inhi IDs ko demo identity ke roop me use karta hai)
insert into public.profiles (id, name, avatar_url, phone, is_online, last_seen) values
  ('11111111-1111-1111-1111-111111111111', 'Alex Johnson', 'https://ui-avatars.com/api/?name=Alex+Johnson&background=128C7E&color=fff', '+91 98111 22334', true, 'online'),
  ('22222222-2222-2222-2222-222222222222', 'Priya Sharma', 'https://ui-avatars.com/api/?name=Priya+Sharma&background=E91E63&color=fff', '+91 99887 77665', true, 'online'),
  ('33333333-3333-3333-3333-333333333333', 'Rahul Verma', 'https://ui-avatars.com/api/?name=Rahul+Verma&background=F97316&color=fff', '+91 98765 43210', false, 'last seen today at 9:41 AM'),
  ('44444444-4444-4444-4444-444444444444', 'Sneha Patel', 'https://ui-avatars.com/api/?name=Sneha+Patel&background=7C3AED&color=fff', '+91 97654 32109', true, 'online'),
  ('55555555-5555-5555-5555-555555555555', 'Amit Kumar', 'https://ui-avatars.com/api/?name=Amit+Kumar&background=2196F3&color=fff', '+91 96543 21098', false, 'last seen yesterday'),
  ('66666666-6666-6666-6666-666666666666', 'Mom', 'https://ui-avatars.com/api/?name=Mom&background=128C7E&color=fff', '+91 95432 10987', true, 'online')
on conflict (id) do nothing;

-- Storage bucket: chat photos/videos (public read)
insert into storage.buckets (id, name, public)
values ('chat-media', 'chat-media', true)
on conflict (id) do nothing;

create policy "Public read chat-media" on storage.objects for select using (bucket_id = 'chat-media');
create policy "Anon upload chat-media" on storage.objects for insert with check (bucket_id = 'chat-media');
create policy "Anon update chat-media" on storage.objects for update using (bucket_id = 'chat-media');
create policy "Anon delete chat-media" on storage.objects for delete using (bucket_id = 'chat-media');

-- Realtime on rakho (messages + call_logs par postgres changes)
alter publication supabase_realtime add table public.messages;
alter publication supabase_realtime add table public.call_logs;
