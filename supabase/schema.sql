-- =============================================================================
-- Holy Moly ! — Complete Supabase Backend Schema, Realtime & Storage Setup
-- Run this entire script ONCE (or re-run safely anytime — 100% idempotent!)
-- in Supabase Dashboard -> SQL Editor -> New Query
--
-- Covers every active feature:
--   1. family_profiles     (Profile pics, badges, display names, halo colors)
--   2. family_messages     (Chat text, voice notes, photos/videos, reactions, fallback snapshots)
--   3. xoxo_games          (Live 2-of-3 XOXO board state, turn, scores, round)
--   4. family_presence     (Live Online / Away / Busy / Offline, status_note, last_seen_ms)
--   5. family_parent_logs  (Mithun & Mafitha PIN-protected grown-up logs)
--   6. family_call_logs    (Group & 1-on-1 live video/voice call history)
--   7. family_live_states  (Dedicated live state for Holy Moly Island, Snap Rope!, Sky Catch, Play Hub)
--   8. Storage Bucket      ('family-media' for avatars/, island/, chat/, voice/)
--   9. family_accounts     (Salted bcrypt PIN auth via verify_family_login RPC)
--  10. Realtime Publication (Postgres changes enabled for live multi-device sync)
-- =============================================================================

-- 1. Family Profiles (Profile pictures, daily badges, roles)
CREATE TABLE IF NOT EXISTS public.family_profiles (
    member_id TEXT PRIMARY KEY CHECK (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN')),
    display_name TEXT NOT NULL,
    role_label TEXT NOT NULL,
    avatar_url TEXT,
    badge_element TEXT NOT NULL DEFAULT 'STARLIGHT',
    halo_color_hex BIGINT NOT NULL DEFAULT 4281908984,
    updated_at_ms BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

INSERT INTO public.family_profiles (member_id, display_name, role_label, badge_element, halo_color_hex)
VALUES
    ('MITHUN', 'Mithun', 'Vapi', 'COMPASS', 4281908984),
    ('MAFITHA', 'Mafitha', 'Ummi', 'STARLIGHT', 4294668677),
    ('ZAYN', 'Zayn Adam', 'Explorer', 'ROCKET', 4294688548)
ON CONFLICT (member_id) DO NOTHING;

-- 2. Family Chat Messages & Voice Clips
CREATE TABLE IF NOT EXISTS public.family_messages (
    id TEXT PRIMARY KEY,
    thread_id TEXT NOT NULL DEFAULT 'family_group',
    sender_id TEXT NOT NULL CHECK (sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN')),
    recipient_ids_csv TEXT NOT NULL DEFAULT 'MITHUN,MAFITHA,ZAYN',
    body TEXT NOT NULL DEFAULT '',
    message_type TEXT NOT NULL DEFAULT 'TEXT',
    media_url TEXT,
    reaction_emoji TEXT,
    delivery_status TEXT NOT NULL DEFAULT 'DELIVERED',
    timestamp_ms BIGINT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_family_messages_thread_ts
    ON public.family_messages (thread_id, timestamp_ms DESC);

-- 3. Premium XOXO Game State & Scoreboard (2 of 3 family members)
CREATE TABLE IF NOT EXISTS public.xoxo_games (
    id TEXT PRIMARY KEY DEFAULT 'family_main',
    board_json TEXT NOT NULL DEFAULT '["","","","","","","","",""]',
    player_x TEXT NOT NULL DEFAULT 'MITHUN' CHECK (player_x IN ('MITHUN', 'MAFITHA', 'ZAYN')),
    player_o TEXT NOT NULL DEFAULT 'ZAYN' CHECK (player_o IN ('MITHUN', 'MAFITHA', 'ZAYN')),
    current_turn TEXT NOT NULL DEFAULT 'X' CHECK (current_turn IN ('X', 'O')),
    starting_mark TEXT NOT NULL DEFAULT 'X' CHECK (starting_mark IN ('X', 'O')),
    winner_mark TEXT CHECK (winner_mark IS NULL OR winner_mark IN ('X', 'O')),
    winning_line_json TEXT NOT NULL DEFAULT '[]',
    is_draw BOOLEAN NOT NULL DEFAULT FALSE,
    x_score INT NOT NULL DEFAULT 0,
    o_score INT NOT NULL DEFAULT 0,
    draw_score INT NOT NULL DEFAULT 0,
    round_number INT NOT NULL DEFAULT 1,
    updated_at_ms BIGINT NOT NULL DEFAULT 0,
    CHECK (player_x <> player_o)
);

INSERT INTO public.xoxo_games (id, player_x, player_o)
VALUES ('family_main', 'MITHUN', 'ZAYN')
ON CONFLICT (id) DO NOTHING;

-- 4. Live Family Presence (Online / Away / Busy / Offline + Status Note)
CREATE TABLE IF NOT EXISTS public.family_presence (
    member_id TEXT PRIMARY KEY CHECK (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN')),
    is_online BOOLEAN NOT NULL DEFAULT FALSE,
    availability TEXT NOT NULL DEFAULT 'OFFLINE' CHECK (availability IN ('ONLINE', 'AWAY', 'BUSY', 'OFFLINE')),
    status_note TEXT,
    last_seen_ms BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

-- Safe migration for existing installations that created family_presence earlier
ALTER TABLE public.family_presence
    ADD COLUMN IF NOT EXISTS availability TEXT NOT NULL DEFAULT 'OFFLINE';
ALTER TABLE public.family_presence
    ADD COLUMN IF NOT EXISTS status_note TEXT;

INSERT INTO public.family_presence (member_id, is_online, availability)
VALUES
    ('MITHUN', FALSE, 'OFFLINE'),
    ('MAFITHA', FALSE, 'OFFLINE'),
    ('ZAYN', FALSE, 'OFFLINE')
ON CONFLICT (member_id) DO NOTHING;

-- 5. Parent Settings — Mithun & Mafitha's Grown-Up Log
CREATE TABLE IF NOT EXISTS public.family_parent_logs (
    id TEXT PRIMARY KEY,
    author_id TEXT NOT NULL CHECK (author_id IN ('MITHUN', 'MAFITHA', 'ZAYN')),
    title TEXT NOT NULL,
    subtitle TEXT NOT NULL DEFAULT '',
    cost_estimate TEXT,
    target_date_label TEXT DEFAULT 'Adults Only',
    created_at_ms BIGINT NOT NULL
);

-- 6. Video Call Session Logs (Group & 1-on-1 LiveKit Calls)
CREATE TABLE IF NOT EXISTS public.family_call_logs (
    id TEXT PRIMARY KEY,
    caller_id TEXT NOT NULL CHECK (caller_id IN ('MITHUN', 'MAFITHA', 'ZAYN')),
    participants_csv TEXT NOT NULL,
    room_name TEXT NOT NULL DEFAULT 'holymoly-family-room',
    is_three_way BOOLEAN NOT NULL DEFAULT TRUE,
    duration_seconds BIGINT NOT NULL DEFAULT 0,
    started_at_ms BIGINT NOT NULL
);

-- 7. Dedicated Live Shared Room & World States:
--    - 'holy_moly_island' : Shared Family Stars, unlocked island toys, parachute drops & missions
--    - 'play_hub'         : Active shared game tab across all phones
--    - 'snap_rope'        : Live Snap Rope! Infinity Stones board, turns, rope radius, scores
--    - 'sky_catch'        : Live Sky Catch co-op match state & family scores
--    - 'holy_moly_memory' : Shared Holy Moly 4th-member memories, voice choice & chat history
CREATE TABLE IF NOT EXISTS public.family_live_states (
    room_key TEXT PRIMARY KEY CHECK (room_key IN ('holy_moly_island', 'play_hub', 'snap_rope', 'sky_catch', 'holy_moly_memory')),
    sender_id TEXT NOT NULL CHECK (sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN')),
    state_json TEXT NOT NULL,
    updated_at_ms BIGINT NOT NULL DEFAULT 0
);

-- Safe migration for existing installations so 'holy_moly_memory' is allowed
ALTER TABLE public.family_live_states
    DROP CONSTRAINT IF EXISTS family_live_states_room_key_check;
ALTER TABLE public.family_live_states
    ADD CONSTRAINT family_live_states_room_key_check
    CHECK (room_key IN ('holy_moly_island', 'play_hub', 'snap_rope', 'sky_catch', 'holy_moly_memory'));

CREATE INDEX IF NOT EXISTS idx_family_live_states_updated
    ON public.family_live_states (updated_at_ms DESC);

INSERT INTO public.family_live_states (room_key, sender_id, state_json, updated_at_ms)
VALUES (
    'holy_moly_island',
    'MITHUN',
    '{"familyStars":60,"unlockedToys":[],"drops":[],"totalMissionsCompleted":0,"totalFireworksLaunched":0,"lastPlaneFlyoverId":0,"lastToyTriggerId":0,"statusBanner":"Tap the sky for live fireworks or drop a mystery parachute!","lastUpdatedMs":1}',
    1
)
ON CONFLICT (room_key) DO NOTHING;

-- =============================================================================
-- Row Level Security (RLS) Policies for Equipment-Assigned 3-Person Family App
-- =============================================================================
ALTER TABLE public.family_profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.family_messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.xoxo_games ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.family_presence ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.family_parent_logs ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.family_call_logs ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.family_live_states ENABLE ROW LEVEL SECURITY;

-- Profiles policies
DROP POLICY IF EXISTS "family_profiles_select" ON public.family_profiles;
CREATE POLICY "family_profiles_select" ON public.family_profiles
    FOR SELECT USING (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN'));

DROP POLICY IF EXISTS "family_profiles_insert" ON public.family_profiles;
CREATE POLICY "family_profiles_insert" ON public.family_profiles
    FOR INSERT WITH CHECK (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN'));

DROP POLICY IF EXISTS "family_profiles_update" ON public.family_profiles;
CREATE POLICY "family_profiles_update" ON public.family_profiles
    FOR UPDATE USING (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN'))
    WITH CHECK (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN'));

-- Messages policies
DROP POLICY IF EXISTS "family_messages_select" ON public.family_messages;
CREATE POLICY "family_messages_select" ON public.family_messages
    FOR SELECT USING (sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN'));

DROP POLICY IF EXISTS "family_messages_insert" ON public.family_messages;
CREATE POLICY "family_messages_insert" ON public.family_messages
    FOR INSERT WITH CHECK (sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN'));

DROP POLICY IF EXISTS "family_messages_update" ON public.family_messages;
CREATE POLICY "family_messages_update" ON public.family_messages
    FOR UPDATE USING (sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN'))
    WITH CHECK (sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN'));

-- XOXO game policies
DROP POLICY IF EXISTS "xoxo_games_select" ON public.xoxo_games;
CREATE POLICY "xoxo_games_select" ON public.xoxo_games
    FOR SELECT USING (id = 'family_main');

DROP POLICY IF EXISTS "xoxo_games_insert" ON public.xoxo_games;
CREATE POLICY "xoxo_games_insert" ON public.xoxo_games
    FOR INSERT WITH CHECK (id = 'family_main' AND player_x <> player_o);

DROP POLICY IF EXISTS "xoxo_games_update" ON public.xoxo_games;
CREATE POLICY "xoxo_games_update" ON public.xoxo_games
    FOR UPDATE USING (id = 'family_main')
    WITH CHECK (id = 'family_main' AND player_x <> player_o);

-- Presence policies
DROP POLICY IF EXISTS "family_presence_select" ON public.family_presence;
CREATE POLICY "family_presence_select" ON public.family_presence
    FOR SELECT USING (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN'));

DROP POLICY IF EXISTS "family_presence_insert" ON public.family_presence;
CREATE POLICY "family_presence_insert" ON public.family_presence
    FOR INSERT WITH CHECK (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN'));

DROP POLICY IF EXISTS "family_presence_update" ON public.family_presence;
CREATE POLICY "family_presence_update" ON public.family_presence
    FOR UPDATE USING (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN'))
    WITH CHECK (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN'));

-- Parent logs policies
DROP POLICY IF EXISTS "family_parent_logs_select" ON public.family_parent_logs;
CREATE POLICY "family_parent_logs_select" ON public.family_parent_logs
    FOR SELECT USING (author_id IN ('MITHUN', 'MAFITHA', 'ZAYN'));

DROP POLICY IF EXISTS "family_parent_logs_insert" ON public.family_parent_logs;
CREATE POLICY "family_parent_logs_insert" ON public.family_parent_logs
    FOR INSERT WITH CHECK (author_id IN ('MITHUN', 'MAFITHA', 'ZAYN'));

DROP POLICY IF EXISTS "family_parent_logs_update" ON public.family_parent_logs;
CREATE POLICY "family_parent_logs_update" ON public.family_parent_logs
    FOR UPDATE USING (author_id IN ('MITHUN', 'MAFITHA', 'ZAYN'))
    WITH CHECK (author_id IN ('MITHUN', 'MAFITHA', 'ZAYN'));

-- Call logs policies
DROP POLICY IF EXISTS "family_call_logs_select" ON public.family_call_logs;
CREATE POLICY "family_call_logs_select" ON public.family_call_logs
    FOR SELECT USING (caller_id IN ('MITHUN', 'MAFITHA', 'ZAYN'));

DROP POLICY IF EXISTS "family_call_logs_insert" ON public.family_call_logs;
CREATE POLICY "family_call_logs_insert" ON public.family_call_logs
    FOR INSERT WITH CHECK (caller_id IN ('MITHUN', 'MAFITHA', 'ZAYN'));

-- Live states policies (Holy Moly Island + Snap Rope! + Sky Catch + Play Hub + Holy Moly Memory)
DROP POLICY IF EXISTS "family_live_states_select" ON public.family_live_states;
CREATE POLICY "family_live_states_select" ON public.family_live_states
    FOR SELECT USING (room_key IN ('holy_moly_island', 'play_hub', 'snap_rope', 'sky_catch', 'holy_moly_memory'));

DROP POLICY IF EXISTS "family_live_states_insert" ON public.family_live_states;
CREATE POLICY "family_live_states_insert" ON public.family_live_states
    FOR INSERT WITH CHECK (
        room_key IN ('holy_moly_island', 'play_hub', 'snap_rope', 'sky_catch', 'holy_moly_memory')
        AND sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN')
    );

DROP POLICY IF EXISTS "family_live_states_update" ON public.family_live_states;
CREATE POLICY "family_live_states_update" ON public.family_live_states
    FOR UPDATE USING (room_key IN ('holy_moly_island', 'play_hub', 'snap_rope', 'sky_catch', 'holy_moly_memory'))
    WITH CHECK (
        room_key IN ('holy_moly_island', 'play_hub', 'snap_rope', 'sky_catch', 'holy_moly_memory')
        AND sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN')
    );

-- =============================================================================
-- 8. Supabase Storage Bucket ('family-media') for Avatars, Island Photo Peeks, Voice & Chat
--    Paths: avatars/*, island/*, chat/*, voice/*
-- =============================================================================
INSERT INTO storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
VALUES (
    'family-media',
    'family-media',
    TRUE,
    26214400, -- 25 MB max per file
    ARRAY['image/jpeg', 'image/png', 'image/webp', 'audio/mp4', 'audio/m4a', 'audio/aac', 'audio/x-m4a', 'video/mp4']
)
ON CONFLICT (id) DO UPDATE SET
    public = EXCLUDED.public,
    file_size_limit = EXCLUDED.file_size_limit,
    allowed_mime_types = EXCLUDED.allowed_mime_types;

DROP POLICY IF EXISTS "family_media_public_read" ON storage.objects;
CREATE POLICY "family_media_public_read" ON storage.objects
    FOR SELECT USING (bucket_id = 'family-media');

DROP POLICY IF EXISTS "family_media_upload" ON storage.objects;
CREATE POLICY "family_media_upload" ON storage.objects
    FOR INSERT WITH CHECK (bucket_id = 'family-media');

DROP POLICY IF EXISTS "family_media_update" ON storage.objects;
CREATE POLICY "family_media_update" ON storage.objects
    FOR UPDATE USING (bucket_id = 'family-media')
    WITH CHECK (bucket_id = 'family-media');

-- =============================================================================
-- 9. Secure Username & PIN Authentication (family_accounts + verify_family_login RPC)
--    PINs are stored ONLY as salted bcrypt hashes via pgcrypto.
--    Direct client SELECT/INSERT/UPDATE/DELETE is blocked by RLS & REVOKE.
-- =============================================================================
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE IF NOT EXISTS public.family_accounts (
    member_id TEXT PRIMARY KEY CHECK (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN')),
    username TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    display_name TEXT NOT NULL,
    updated_at_ms BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

INSERT INTO public.family_accounts (member_id, username, password_hash, display_name)
VALUES
    ('ZAYN',    'zayn',    crypt('0204', gen_salt('bf')), 'Zayn Adam'),
    ('MAFITHA', 'mafitha', crypt('4249', gen_salt('bf')), 'Mafitha'),
    ('MITHUN',  'mithun',  crypt('8509', gen_salt('bf')), 'Mithun')
ON CONFLICT (member_id) DO UPDATE SET
    username      = EXCLUDED.username,
    password_hash = EXCLUDED.password_hash,
    display_name  = EXCLUDED.display_name,
    updated_at_ms = (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT;

ALTER TABLE public.family_accounts ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON public.family_accounts FROM anon, authenticated;

CREATE OR REPLACE FUNCTION public.verify_family_login(
    p_username TEXT,
    p_password TEXT
)
RETURNS TABLE (
    member_id TEXT,
    username TEXT,
    display_name TEXT
)
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
BEGIN
    IF p_username IS NULL OR p_password IS NULL
       OR LENGTH(TRIM(p_username)) = 0
       OR LENGTH(p_password) = 0 THEN
        RETURN;
    END IF;

    RETURN QUERY
    SELECT a.member_id, a.username, a.display_name
    FROM public.family_accounts AS a
    WHERE LOWER(a.username) = LOWER(TRIM(p_username))
      AND a.password_hash = crypt(p_password, a.password_hash)
    LIMIT 1;
END;
$$;

REVOKE ALL ON FUNCTION public.verify_family_login(TEXT, TEXT) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION public.verify_family_login(TEXT, TEXT) TO anon, authenticated;

-- =============================================================================
-- 10. Enable Supabase Realtime Publication for All Live Family Tables
-- =============================================================================
DO $$
DECLARE
    tbl TEXT;
BEGIN
    FOREACH tbl IN ARRAY ARRAY[
        'family_profiles',
        'family_presence',
        'family_messages',
        'xoxo_games',
        'family_live_states'
    ]
    LOOP
        IF NOT EXISTS (
            SELECT 1
            FROM pg_publication_tables
            WHERE pubname = 'supabase_realtime'
              AND schemaname = 'public'
              AND tablename = tbl
        ) THEN
            EXECUTE format('ALTER PUBLICATION supabase_realtime ADD TABLE public.%I', tbl);
        END IF;
    END LOOP;
END $$;
