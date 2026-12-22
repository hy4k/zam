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

-- =============================================================================
-- 11. Multi-Tenant Public Family Units (Max 5 Humans: <=2 Parents + <=3 Kids)
--     + Holy Moly = 6 Total per Family Unit
--     Legacy family ('mzafam_default') keeps unprefixed keys for compatibility.
--     New public families prefix row keys with '<family_id>:'.
-- =============================================================================
CREATE TABLE IF NOT EXISTS public.families (
    family_id TEXT PRIMARY KEY,
    family_name TEXT NOT NULL CHECK (char_length(trim(family_name)) BETWEEN 2 AND 32),
    invite_code TEXT NOT NULL UNIQUE,
    invite_expires_at_ms BIGINT,
    created_at_ms BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

INSERT INTO public.families (family_id, family_name, invite_code, invite_expires_at_ms, created_at_ms)
VALUES ('mzafam_default', 'MZA Family', 'MZAFAM', NULL, 0)
ON CONFLICT (family_id) DO NOTHING;

CREATE TABLE IF NOT EXISTS public.family_members (
    family_id TEXT NOT NULL REFERENCES public.families(family_id) ON DELETE CASCADE,
    slot_id TEXT NOT NULL CHECK (slot_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')),
    role TEXT NOT NULL CHECK (role IN ('FATHER', 'MOTHER', 'KID')),
    display_name TEXT NOT NULL CHECK (char_length(trim(display_name)) BETWEEN 1 AND 24),
    call_sign TEXT NOT NULL DEFAULT '',
    avatar_emoji TEXT NOT NULL DEFAULT '',
    halo_color_hex BIGINT NOT NULL DEFAULT 4281908984,
    pin_hash TEXT NOT NULL,
    updated_at_ms BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT,
    PRIMARY KEY (family_id, slot_id)
);

INSERT INTO public.family_members (family_id, slot_id, role, display_name, call_sign, halo_color_hex, pin_hash)
VALUES
    ('mzafam_default', 'MITHUN',  'FATHER', 'Mithun',    'Vapi',     4281908984, crypt('8509', gen_salt('bf'))),
    ('mzafam_default', 'MAFITHA', 'MOTHER', 'Mafitha',   'Ummi',     4294668677, crypt('4249', gen_salt('bf'))),
    ('mzafam_default', 'ZAYN',    'KID',    'Zayn Adam', 'Explorer', 4294688548, crypt('0204', gen_salt('bf')))
ON CONFLICT (family_id, slot_id) DO NOTHING;

ALTER TABLE public.families ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON public.families FROM anon, authenticated;

ALTER TABLE public.family_members ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON public.family_members FROM anon, authenticated;

-- Enforce max 5 humans, max 2 parents (1 FATHER + 1 MOTHER), max 3 kids per family
CREATE OR REPLACE FUNCTION public.enforce_family_unit_limits()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_total INT;
    v_parents INT;
    v_same_parent_role INT;
    v_kids INT;
BEGIN
    SELECT
        COUNT(*) FILTER (WHERE slot_id <> NEW.slot_id),
        COUNT(*) FILTER (WHERE slot_id <> NEW.slot_id AND role IN ('FATHER', 'MOTHER')),
        COUNT(*) FILTER (WHERE slot_id <> NEW.slot_id AND role = NEW.role),
        COUNT(*) FILTER (WHERE slot_id <> NEW.slot_id AND role = 'KID')
    INTO v_total, v_parents, v_same_parent_role, v_kids
    FROM public.family_members
    WHERE family_id = NEW.family_id;

    IF v_total >= 5 THEN
        RAISE EXCEPTION 'Family unit limit exceeded (maximum 5 human members)';
    END IF;

    IF NEW.role IN ('FATHER', 'MOTHER') THEN
        IF v_parents >= 2 THEN
            RAISE EXCEPTION 'Family unit limit exceeded (maximum 2 parents)';
        END IF;
        IF v_same_parent_role >= 1 THEN
            RAISE EXCEPTION 'Family unit already has a %', NEW.role;
        END IF;
    ELSIF NEW.role = 'KID' AND v_kids >= 3 THEN
        RAISE EXCEPTION 'Family unit limit exceeded (maximum 3 kids)';
    END IF;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_enforce_family_unit_limits ON public.family_members;
CREATE TRIGGER trg_enforce_family_unit_limits
    BEFORE INSERT OR UPDATE ON public.family_members
    FOR EACH ROW EXECUTE FUNCTION public.enforce_family_unit_limits();

-- Idempotently add family_id column and widen slot/room_key/xoxo CHECK constraints
ALTER TABLE public.family_profiles ADD COLUMN IF NOT EXISTS family_id TEXT NOT NULL DEFAULT 'mzafam_default';
ALTER TABLE public.family_messages ADD COLUMN IF NOT EXISTS family_id TEXT NOT NULL DEFAULT 'mzafam_default';
ALTER TABLE public.xoxo_games ADD COLUMN IF NOT EXISTS family_id TEXT NOT NULL DEFAULT 'mzafam_default';
ALTER TABLE public.family_presence ADD COLUMN IF NOT EXISTS family_id TEXT NOT NULL DEFAULT 'mzafam_default';
ALTER TABLE public.family_parent_logs ADD COLUMN IF NOT EXISTS family_id TEXT NOT NULL DEFAULT 'mzafam_default';
ALTER TABLE public.family_call_logs ADD COLUMN IF NOT EXISTS family_id TEXT NOT NULL DEFAULT 'mzafam_default';
ALTER TABLE public.family_live_states ADD COLUMN IF NOT EXISTS family_id TEXT NOT NULL DEFAULT 'mzafam_default';

ALTER TABLE public.family_profiles DROP CONSTRAINT IF EXISTS family_profiles_member_id_check;
ALTER TABLE public.family_profiles ADD CONSTRAINT family_profiles_member_id_check
    CHECK (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));

ALTER TABLE public.family_messages DROP CONSTRAINT IF EXISTS family_messages_sender_id_check;
ALTER TABLE public.family_messages ADD CONSTRAINT family_messages_sender_id_check
    CHECK (sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));

ALTER TABLE public.xoxo_games DROP CONSTRAINT IF EXISTS xoxo_games_player_x_check;
ALTER TABLE public.xoxo_games ADD CONSTRAINT xoxo_games_player_x_check
    CHECK (player_x IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));

ALTER TABLE public.xoxo_games DROP CONSTRAINT IF EXISTS xoxo_games_player_o_check;
ALTER TABLE public.xoxo_games ADD CONSTRAINT xoxo_games_player_o_check
    CHECK (player_o IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));

ALTER TABLE public.family_presence DROP CONSTRAINT IF EXISTS family_presence_member_id_check;
ALTER TABLE public.family_presence ADD CONSTRAINT family_presence_member_id_check
    CHECK (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));

ALTER TABLE public.family_parent_logs DROP CONSTRAINT IF EXISTS family_parent_logs_author_id_check;
ALTER TABLE public.family_parent_logs ADD CONSTRAINT family_parent_logs_author_id_check
    CHECK (author_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));

ALTER TABLE public.family_call_logs DROP CONSTRAINT IF EXISTS family_call_logs_caller_id_check;
ALTER TABLE public.family_call_logs ADD CONSTRAINT family_call_logs_caller_id_check
    CHECK (caller_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));

ALTER TABLE public.family_live_states DROP CONSTRAINT IF EXISTS family_live_states_room_key_check;
ALTER TABLE public.family_live_states ADD CONSTRAINT family_live_states_room_key_check
    CHECK (room_key ~ '^([a-zA-Z0-9_-]+:)?(holy_moly_island|play_hub|snap_rope|sky_catch|holy_moly_memory)$');

ALTER TABLE public.family_live_states DROP CONSTRAINT IF EXISTS family_live_states_sender_id_check;
ALTER TABLE public.family_live_states ADD CONSTRAINT family_live_states_sender_id_check
    CHECK (sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));

-- Update RLS policies for 5-slot multi-tenant keys
DROP POLICY IF EXISTS "family_profiles_select" ON public.family_profiles;
CREATE POLICY "family_profiles_select" ON public.family_profiles
    FOR SELECT USING (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));
DROP POLICY IF EXISTS "family_profiles_insert" ON public.family_profiles;
CREATE POLICY "family_profiles_insert" ON public.family_profiles
    FOR INSERT WITH CHECK (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));
DROP POLICY IF EXISTS "family_profiles_update" ON public.family_profiles;
CREATE POLICY "family_profiles_update" ON public.family_profiles
    FOR UPDATE USING (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'))
    WITH CHECK (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));

DROP POLICY IF EXISTS "family_messages_select" ON public.family_messages;
CREATE POLICY "family_messages_select" ON public.family_messages
    FOR SELECT USING (sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));
DROP POLICY IF EXISTS "family_messages_insert" ON public.family_messages;
CREATE POLICY "family_messages_insert" ON public.family_messages
    FOR INSERT WITH CHECK (sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));
DROP POLICY IF EXISTS "family_messages_update" ON public.family_messages;
CREATE POLICY "family_messages_update" ON public.family_messages
    FOR UPDATE USING (sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'))
    WITH CHECK (sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));

DROP POLICY IF EXISTS "xoxo_games_select" ON public.xoxo_games;
CREATE POLICY "xoxo_games_select" ON public.xoxo_games
    FOR SELECT USING (id = 'family_main' OR id ~ '^[a-zA-Z0-9_-]+:xoxo_main$');
DROP POLICY IF EXISTS "xoxo_games_insert" ON public.xoxo_games;
CREATE POLICY "xoxo_games_insert" ON public.xoxo_games
    FOR INSERT WITH CHECK ((id = 'family_main' OR id ~ '^[a-zA-Z0-9_-]+:xoxo_main$') AND player_x <> player_o);
DROP POLICY IF EXISTS "xoxo_games_update" ON public.xoxo_games;
CREATE POLICY "xoxo_games_update" ON public.xoxo_games
    FOR UPDATE USING (id = 'family_main' OR id ~ '^[a-zA-Z0-9_-]+:xoxo_main$')
    WITH CHECK ((id = 'family_main' OR id ~ '^[a-zA-Z0-9_-]+:xoxo_main$') AND player_x <> player_o);

DROP POLICY IF EXISTS "family_presence_select" ON public.family_presence;
CREATE POLICY "family_presence_select" ON public.family_presence
    FOR SELECT USING (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));
DROP POLICY IF EXISTS "family_presence_insert" ON public.family_presence;
CREATE POLICY "family_presence_insert" ON public.family_presence
    FOR INSERT WITH CHECK (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));
DROP POLICY IF EXISTS "family_presence_update" ON public.family_presence;
CREATE POLICY "family_presence_update" ON public.family_presence
    FOR UPDATE USING (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'))
    WITH CHECK (member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));

DROP POLICY IF EXISTS "family_parent_logs_select" ON public.family_parent_logs;
CREATE POLICY "family_parent_logs_select" ON public.family_parent_logs
    FOR SELECT USING (author_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));
DROP POLICY IF EXISTS "family_parent_logs_insert" ON public.family_parent_logs;
CREATE POLICY "family_parent_logs_insert" ON public.family_parent_logs
    FOR INSERT WITH CHECK (author_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));
DROP POLICY IF EXISTS "family_parent_logs_update" ON public.family_parent_logs;
CREATE POLICY "family_parent_logs_update" ON public.family_parent_logs
    FOR UPDATE USING (author_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'))
    WITH CHECK (author_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));

DROP POLICY IF EXISTS "family_call_logs_select" ON public.family_call_logs;
CREATE POLICY "family_call_logs_select" ON public.family_call_logs
    FOR SELECT USING (caller_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));
DROP POLICY IF EXISTS "family_call_logs_insert" ON public.family_call_logs;
CREATE POLICY "family_call_logs_insert" ON public.family_call_logs
    FOR INSERT WITH CHECK (caller_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3'));

DROP POLICY IF EXISTS "family_live_states_select" ON public.family_live_states;
CREATE POLICY "family_live_states_select" ON public.family_live_states
    FOR SELECT USING (room_key ~ '^([a-zA-Z0-9_-]+:)?(holy_moly_island|play_hub|snap_rope|sky_catch|holy_moly_memory)$');
DROP POLICY IF EXISTS "family_live_states_insert" ON public.family_live_states;
CREATE POLICY "family_live_states_insert" ON public.family_live_states
    FOR INSERT WITH CHECK (
        room_key ~ '^([a-zA-Z0-9_-]+:)?(holy_moly_island|play_hub|snap_rope|sky_catch|holy_moly_memory)$'
        AND sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );
DROP POLICY IF EXISTS "family_live_states_update" ON public.family_live_states;
CREATE POLICY "family_live_states_update" ON public.family_live_states
    FOR UPDATE USING (room_key ~ '^([a-zA-Z0-9_-]+:)?(holy_moly_island|play_hub|snap_rope|sky_catch|holy_moly_memory)$')
    WITH CHECK (
        room_key ~ '^([a-zA-Z0-9_-]+:)?(holy_moly_island|play_hub|snap_rope|sky_catch|holy_moly_memory)$'
        AND sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );

-- Helper to generate 6-char unambiguous invite code
CREATE OR REPLACE FUNCTION public.generate_family_invite_code()
RETURNS TEXT
LANGUAGE plpgsql
AS $$
DECLARE
    v_alphabet CONSTANT TEXT := 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
    v_code TEXT;
    v_idx INT;
    v_attempt INT := 0;
BEGIN
    LOOP
        v_attempt := v_attempt + 1;
        v_code := '';
        FOR i IN 1..6 LOOP
            v_idx := 1 + FLOOR(RANDOM() * LENGTH(v_alphabet))::INT;
            v_code := v_code || SUBSTRING(v_alphabet FROM v_idx FOR 1);
        END LOOP;
        EXIT WHEN NOT EXISTS (SELECT 1 FROM public.families WHERE invite_code = v_code);
        IF v_attempt > 40 THEN
            RAISE EXCEPTION 'Could not generate unique invite code';
        END IF;
    END LOOP;
    RETURN v_code;
END;
$$;

-- Helper to serialize a family unit WITHOUT pin_hash
CREATE OR REPLACE FUNCTION public.family_unit_json(p_family_id TEXT)
RETURNS JSONB
LANGUAGE sql
SECURITY DEFINER
SET search_path = public
AS $$
    SELECT jsonb_build_object(
        'family_id', f.family_id,
        'family_name', f.family_name,
        'invite_code', f.invite_code,
        'invite_expires_at_ms', f.invite_expires_at_ms,
        'created_at_ms', f.created_at_ms,
        'members', COALESCE((
            SELECT jsonb_agg(
                jsonb_build_object(
                    'slot_id', m.slot_id,
                    'role', m.role,
                    'display_name', m.display_name,
                    'call_sign', m.call_sign,
                    'avatar_emoji', m.avatar_emoji,
                    'halo_color_hex', m.halo_color_hex
                ) ORDER BY CASE m.slot_id
                    WHEN 'MITHUN' THEN 1
                    WHEN 'MAFITHA' THEN 2
                    WHEN 'ZAYN' THEN 3
                    WHEN 'KID_2' THEN 4
                    ELSE 5 END
            )
            FROM public.family_members m
            WHERE m.family_id = f.family_id
        ), '[]'::jsonb)
    )
    FROM public.families f
    WHERE f.family_id = p_family_id;
$$;

-- RPC 1: Create a new public family unit atomically
CREATE OR REPLACE FUNCTION public.create_family_unit(
    p_family_name TEXT,
    p_members_json JSONB
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_clean_name TEXT := TRIM(COALESCE(p_family_name, ''));
    v_family_id TEXT := 'fam_' || LOWER(REPLACE(gen_random_uuid()::TEXT, '-', ''));
    v_invite_code TEXT;
    v_now_ms BIGINT := (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT;
    v_expires_ms BIGINT := v_now_ms + (7 * 24 * 60 * 60 * 1000);
    v_item JSONB;
    v_count INT;
    v_parents INT := 0;
    v_fathers INT := 0;
    v_mothers INT := 0;
    v_kids INT := 0;
    v_slot TEXT;
    v_role TEXT;
    v_display_name TEXT;
    v_call_sign TEXT;
    v_pin TEXT;
    v_halo BIGINT;
BEGIN
    IF CHAR_LENGTH(v_clean_name) < 2 OR CHAR_LENGTH(v_clean_name) > 32 THEN
        RAISE EXCEPTION 'Family name must be 2 to 32 characters';
    END IF;
    IF p_members_json IS NULL OR jsonb_typeof(p_members_json) <> 'array' THEN
        RAISE EXCEPTION 'Members array is required';
    END IF;
    v_count := jsonb_array_length(p_members_json);
    IF v_count < 1 OR v_count > 5 THEN
        RAISE EXCEPTION 'Family unit must contain 1 to 5 human members';
    END IF;

    v_invite_code := public.generate_family_invite_code();
    INSERT INTO public.families (family_id, family_name, invite_code, invite_expires_at_ms, created_at_ms)
    VALUES (v_family_id, v_clean_name, v_invite_code, v_expires_ms, v_now_ms);

    FOR v_item IN SELECT * FROM jsonb_array_elements(p_members_json)
    LOOP
        v_slot := UPPER(TRIM(COALESCE(v_item->>'slot_id', '')));
        v_role := UPPER(TRIM(COALESCE(v_item->>'role', '')));
        v_display_name := TRIM(COALESCE(v_item->>'display_name', ''));
        v_call_sign := TRIM(COALESCE(v_item->>'call_sign', ''));
        v_pin := TRIM(COALESCE(v_item->>'pin', ''));
        v_halo := COALESCE((v_item->>'halo_color_hex')::BIGINT, 4281908984);

        IF v_slot NOT IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3') THEN
            RAISE EXCEPTION 'Invalid slot_id: %', v_slot;
        END IF;
        IF v_role NOT IN ('FATHER', 'MOTHER', 'KID') THEN
            RAISE EXCEPTION 'Invalid role: %', v_role;
        END IF;
        IF CHAR_LENGTH(v_display_name) < 1 OR CHAR_LENGTH(v_display_name) > 24 THEN
            RAISE EXCEPTION 'Invalid display name';
        END IF;
        IF v_pin !~ '^\d{4,6}$' THEN
            RAISE EXCEPTION 'PIN must be 4 to 6 digits';
        END IF;

        IF v_role IN ('FATHER', 'MOTHER') THEN
            v_parents := v_parents + 1;
            IF v_role = 'FATHER' THEN v_fathers := v_fathers + 1; END IF;
            IF v_role = 'MOTHER' THEN v_mothers := v_mothers + 1; END IF;
        ELSE
            v_kids := v_kids + 1;
        END IF;

        INSERT INTO public.family_members (
            family_id, slot_id, role, display_name, call_sign, halo_color_hex, pin_hash, updated_at_ms
        ) VALUES (
            v_family_id, v_slot, v_role, v_display_name, v_call_sign, v_halo, crypt(v_pin, gen_salt('bf')), v_now_ms
        );
    END LOOP;

    IF v_parents < 1 OR v_parents > 2 OR v_fathers > 1 OR v_mothers > 1 OR v_kids > 3 THEN
        RAISE EXCEPTION 'Invalid family composition (require >=1 parent, <=2 parents, <=1 Father, <=1 Mother, <=3 kids)';
    END IF;

    RETURN public.family_unit_json(v_family_id);
END;
$$;

-- RPC 2: Lookup family roster by expiring 6-char invite code (returns NULL if invalid/expired)
CREATE OR REPLACE FUNCTION public.lookup_family_by_invite_code(
    p_invite_code TEXT
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
    v_code TEXT := UPPER(TRIM(COALESCE(p_invite_code, '')));
    v_family_id TEXT;
    v_expires_ms BIGINT;
    v_now_ms BIGINT := (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT;
BEGIN
    IF CHAR_LENGTH(v_code) < 4 THEN
        RETURN NULL;
    END IF;
    SELECT family_id, invite_expires_at_ms
    INTO v_family_id, v_expires_ms
    FROM public.families
    WHERE UPPER(invite_code) = v_code
    LIMIT 1;

    IF v_family_id IS NULL THEN
        RETURN NULL;
    END IF;
    IF v_expires_ms IS NOT NULL AND v_expires_ms < v_now_ms THEN
        RETURN NULL;
    END IF;

    RETURN public.family_unit_json(v_family_id);
END;
$$;

-- RPC 3: Verify a member's PIN within a family unit
CREATE OR REPLACE FUNCTION public.verify_family_member_pin(
    p_family_id TEXT,
    p_slot_id TEXT,
    p_pin TEXT
)
RETURNS BOOLEAN
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_hash TEXT;
BEGIN
    IF p_family_id IS NULL OR p_slot_id IS NULL OR p_pin IS NULL THEN
        RETURN FALSE;
    END IF;
    SELECT pin_hash INTO v_hash
    FROM public.family_members
    WHERE family_id = TRIM(p_family_id)
      AND slot_id = UPPER(TRIM(p_slot_id))
    LIMIT 1;

    IF v_hash IS NULL THEN
        RETURN FALSE;
    END IF;
    RETURN v_hash = crypt(TRIM(p_pin), v_hash);
END;
$$;

-- RPC 4: Rotate a family's invite code (requires valid parent PIN)
CREATE OR REPLACE FUNCTION public.rotate_family_invite_code(
    p_family_id TEXT,
    p_actor_slot TEXT,
    p_actor_pin TEXT
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_is_parent BOOLEAN := FALSE;
    v_code TEXT;
    v_expires_ms BIGINT := (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT + (7 * 24 * 60 * 60 * 1000);
BEGIN
    SELECT EXISTS (
        SELECT 1 FROM public.family_members
        WHERE family_id = TRIM(p_family_id)
          AND slot_id = UPPER(TRIM(p_actor_slot))
          AND role IN ('FATHER', 'MOTHER')
          AND pin_hash = crypt(TRIM(p_actor_pin), pin_hash)
    ) INTO v_is_parent;

    IF NOT v_is_parent THEN
        RAISE EXCEPTION 'Parent verification required';
    END IF;

    v_code := public.generate_family_invite_code();
    UPDATE public.families
    SET invite_code = v_code,
        invite_expires_at_ms = v_expires_ms
    WHERE family_id = TRIM(p_family_id);

    RETURN jsonb_build_object(
        'invite_code', v_code,
        'invite_expires_at_ms', v_expires_ms
    );
END;
$$;

-- RPC 5: Add or update a family member (authorized by parent PIN or valid invite code for new slot)
CREATE OR REPLACE FUNCTION public.upsert_family_unit_member(
    p_family_id TEXT,
    p_actor_slot TEXT,
    p_actor_pin TEXT,
    p_slot_id TEXT,
    p_role TEXT,
    p_display_name TEXT,
    p_call_sign TEXT,
    p_pin TEXT,
    p_halo_color_hex BIGINT DEFAULT NULL,
    p_invite_code TEXT DEFAULT NULL
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_family_id TEXT := TRIM(COALESCE(p_family_id, ''));
    v_slot TEXT := UPPER(TRIM(COALESCE(p_slot_id, '')));
    v_role TEXT := UPPER(TRIM(COALESCE(p_role, '')));
    v_display_name TEXT := TRIM(COALESCE(p_display_name, ''));
    v_call_sign TEXT := TRIM(COALESCE(p_call_sign, ''));
    v_pin TEXT := TRIM(COALESCE(p_pin, ''));
    v_now_ms BIGINT := (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT;
    v_parent_ok BOOLEAN := FALSE;
    v_invite_ok BOOLEAN := FALSE;
    v_exists BOOLEAN := FALSE;
BEGIN
    IF v_slot NOT IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3') THEN
        RAISE EXCEPTION 'Invalid slot_id';
    END IF;
    IF v_role NOT IN ('FATHER', 'MOTHER', 'KID') THEN
        RAISE EXCEPTION 'Invalid role';
    END IF;
    IF CHAR_LENGTH(v_display_name) < 1 OR CHAR_LENGTH(v_display_name) > 24 THEN
        RAISE EXCEPTION 'Invalid display name';
    END IF;
    IF v_pin !~ '^\d{4,6}$' THEN
        RAISE EXCEPTION 'PIN must be 4 to 6 digits';
    END IF;

    SELECT EXISTS (
        SELECT 1 FROM public.family_members
        WHERE family_id = v_family_id AND slot_id = v_slot
    ) INTO v_exists;

    IF p_actor_slot IS NOT NULL AND p_actor_pin IS NOT NULL THEN
        SELECT EXISTS (
            SELECT 1 FROM public.family_members
            WHERE family_id = v_family_id
              AND slot_id = UPPER(TRIM(p_actor_slot))
              AND role IN ('FATHER', 'MOTHER')
              AND pin_hash = crypt(TRIM(p_actor_pin), pin_hash)
        ) INTO v_parent_ok;
    END IF;

    IF NOT v_exists AND p_invite_code IS NOT NULL THEN
        SELECT EXISTS (
            SELECT 1 FROM public.families
            WHERE family_id = v_family_id
              AND UPPER(invite_code) = UPPER(TRIM(p_invite_code))
              AND (invite_expires_at_ms IS NULL OR invite_expires_at_ms >= v_now_ms)
        ) INTO v_invite_ok;
    END IF;

    IF NOT v_parent_ok AND NOT v_invite_ok THEN
        RAISE EXCEPTION 'Authorization required to edit or add member';
    END IF;

    INSERT INTO public.family_members (
        family_id, slot_id, role, display_name, call_sign, halo_color_hex, pin_hash, updated_at_ms
    ) VALUES (
        v_family_id, v_slot, v_role, v_display_name, v_call_sign,
        COALESCE(p_halo_color_hex, 4281908984), crypt(v_pin, gen_salt('bf')), v_now_ms
    )
    ON CONFLICT (family_id, slot_id) DO UPDATE SET
        role = EXCLUDED.role,
        display_name = EXCLUDED.display_name,
        call_sign = EXCLUDED.call_sign,
        halo_color_hex = COALESCE(p_halo_color_hex, public.family_members.halo_color_hex),
        pin_hash = EXCLUDED.pin_hash,
        updated_at_ms = v_now_ms;

    RETURN public.family_unit_json(v_family_id);
END;
$$;

REVOKE ALL ON FUNCTION public.generate_family_invite_code() FROM PUBLIC;
REVOKE ALL ON FUNCTION public.family_unit_json(TEXT) FROM PUBLIC;
REVOKE ALL ON FUNCTION public.create_family_unit(TEXT, JSONB) FROM PUBLIC;
REVOKE ALL ON FUNCTION public.lookup_family_by_invite_code(TEXT) FROM PUBLIC;
REVOKE ALL ON FUNCTION public.verify_family_member_pin(TEXT, TEXT, TEXT) FROM PUBLIC;
REVOKE ALL ON FUNCTION public.rotate_family_invite_code(TEXT, TEXT, TEXT) FROM PUBLIC;
REVOKE ALL ON FUNCTION public.upsert_family_unit_member(TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, BIGINT, TEXT) FROM PUBLIC;

GRANT EXECUTE ON FUNCTION public.create_family_unit(TEXT, JSONB) TO anon, authenticated;
GRANT EXECUTE ON FUNCTION public.lookup_family_by_invite_code(TEXT) TO anon, authenticated;
GRANT EXECUTE ON FUNCTION public.verify_family_member_pin(TEXT, TEXT, TEXT) TO anon, authenticated;
GRANT EXECUTE ON FUNCTION public.rotate_family_invite_code(TEXT, TEXT, TEXT) TO anon, authenticated;
GRANT EXECUTE ON FUNCTION public.upsert_family_unit_member(TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, BIGINT, TEXT) TO anon, authenticated;

-- =============================================================================
-- 12. Multi-Tenant Composite Keys, Session-Token Auth & Strict Tenant RLS
--     - Migrates family_profiles and family_presence PKs to (family_id, member_id)
--     - Issues SHA-256-hashed 30-day session tokens via x-family-session header
--     - Strictly isolates ALL new public families immediately
--     - Keeps legacy v28 MZA Family phones working until all 3 update to v29+
--       (see strict cutover snippet below once v29 rollout finishes)
-- =============================================================================

-- 12a. Idempotent composite primary keys so two families can share slot IDs
DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conrelid = 'public.family_profiles'::regclass
          AND contype = 'p'
          AND pg_get_constraintdef(oid) = 'PRIMARY KEY (member_id)'
    ) THEN
        ALTER TABLE public.family_profiles DROP CONSTRAINT family_profiles_pkey;
        ALTER TABLE public.family_profiles ADD CONSTRAINT family_profiles_pkey PRIMARY KEY (family_id, member_id);
    END IF;

    IF EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conrelid = 'public.family_presence'::regclass
          AND contype = 'p'
          AND pg_get_constraintdef(oid) = 'PRIMARY KEY (member_id)'
    ) THEN
        ALTER TABLE public.family_presence DROP CONSTRAINT family_presence_pkey;
        ALTER TABLE public.family_presence ADD CONSTRAINT family_presence_pkey PRIMARY KEY (family_id, member_id);
    END IF;
END $$;

CREATE INDEX IF NOT EXISTS idx_family_messages_family_ts
    ON public.family_messages (family_id, timestamp_ms DESC);
CREATE INDEX IF NOT EXISTS idx_family_parent_logs_family_ts
    ON public.family_parent_logs (family_id, created_at_ms DESC);
CREATE INDEX IF NOT EXISTS idx_family_call_logs_family_ts
    ON public.family_call_logs (family_id, started_at_ms DESC);
CREATE INDEX IF NOT EXISTS idx_family_live_states_family
    ON public.family_live_states (family_id, updated_at_ms DESC);
CREATE INDEX IF NOT EXISTS idx_xoxo_games_family
    ON public.xoxo_games (family_id);

-- 12b. Family session tokens table (only SHA-256 hashes stored)
CREATE TABLE IF NOT EXISTS public.family_sessions (
    token_hash TEXT PRIMARY KEY,
    family_id TEXT NOT NULL REFERENCES public.families(family_id) ON DELETE CASCADE,
    slot_id TEXT NOT NULL CHECK (slot_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')),
    role TEXT NOT NULL CHECK (role IN ('FATHER', 'MOTHER', 'KID')),
    expires_at_ms BIGINT NOT NULL,
    created_at_ms BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

CREATE INDEX IF NOT EXISTS idx_family_sessions_family_exp
    ON public.family_sessions (family_id, expires_at_ms);

ALTER TABLE public.family_sessions ENABLE ROW LEVEL SECURITY;
REVOKE ALL ON public.family_sessions FROM anon, authenticated;

-- Internal helper: mint a 30-day random hex token and persist only its SHA-256 hash
CREATE OR REPLACE FUNCTION public.issue_family_session_internal(
    p_family_id TEXT,
    p_slot_id TEXT,
    p_role TEXT
)
RETURNS TEXT
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_now_ms BIGINT := (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT;
    v_expires_ms BIGINT := v_now_ms + (30::BIGINT * 24 * 60 * 60 * 1000);
    v_token TEXT := encode(gen_random_bytes(32), 'hex');
    v_hash TEXT := encode(digest(v_token, 'sha256'), 'hex');
BEGIN
    DELETE FROM public.family_sessions
    WHERE family_id = p_family_id AND expires_at_ms < v_now_ms;

    INSERT INTO public.family_sessions (
        token_hash, family_id, slot_id, role, expires_at_ms, created_at_ms
    ) VALUES (
        v_hash, p_family_id, p_slot_id, p_role, v_expires_ms, v_now_ms
    );

    RETURN v_token;
END;
$$;

REVOKE ALL ON FUNCTION public.issue_family_session_internal(TEXT, TEXT, TEXT) FROM PUBLIC, anon, authenticated;

-- Read the x-family-session header supplied by PostgREST / Storage HTTP requests
CREATE OR REPLACE FUNCTION public.current_family_session_token()
RETURNS TEXT
LANGUAGE sql
STABLE
AS $$
    SELECT NULLIF(
        TRIM(
            COALESCE(
                NULLIF(current_setting('request.headers', true), '')::jsonb ->> 'x-family-session',
                ''
            )
        ),
        ''
    );
$$;

CREATE OR REPLACE FUNCTION public.current_session_family_id()
RETURNS TEXT
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public, extensions
AS $$
    SELECT s.family_id
    FROM public.family_sessions s
    WHERE public.current_family_session_token() IS NOT NULL
      AND s.token_hash = encode(digest(public.current_family_session_token(), 'sha256'), 'hex')
      AND s.expires_at_ms >= (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
    LIMIT 1;
$$;

CREATE OR REPLACE FUNCTION public.current_session_is_parent()
RETURNS BOOLEAN
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public, extensions
AS $$
    SELECT COALESCE(
        EXISTS (
            SELECT 1
            FROM public.family_sessions s
            WHERE public.current_family_session_token() IS NOT NULL
              AND s.token_hash = encode(digest(public.current_family_session_token(), 'sha256'), 'hex')
              AND s.expires_at_ms >= (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
              AND s.role IN ('FATHER', 'MOTHER')
        ),
        FALSE
    );
$$;

-- Tenant access check:
-- - All non-legacy public families strictly require a valid session token matching family_id.
-- - Legacy 'mzafam_default' allows headerless requests solely for un-updated v28 phones.
--
-- POST-ROLLOUT STRICT CUTOVER (run once all 3 MZA Family phones are on v29+):
--   CREATE OR REPLACE FUNCTION public.can_access_family_row(p_family_id TEXT)
--   RETURNS BOOLEAN LANGUAGE sql STABLE SECURITY DEFINER SET search_path = public, extensions AS $$
--       SELECT p_family_id IS NOT NULL AND p_family_id = public.current_session_family_id();
--   $$;
--   CREATE OR REPLACE FUNCTION public.can_access_parent_log(p_family_id TEXT)
--   RETURNS BOOLEAN LANGUAGE sql STABLE SECURITY DEFINER SET search_path = public, extensions AS $$
--       SELECT p_family_id IS NOT NULL
--          AND p_family_id = public.current_session_family_id()
--          AND public.current_session_is_parent();
--   $$;
CREATE OR REPLACE FUNCTION public.can_access_family_row(p_family_id TEXT)
RETURNS BOOLEAN
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public, extensions
AS $$
    SELECT (p_family_id IS NOT NULL AND p_family_id = public.current_session_family_id())
        OR (p_family_id = 'mzafam_default' AND public.current_family_session_token() IS NULL);
$$;

CREATE OR REPLACE FUNCTION public.can_access_parent_log(p_family_id TEXT)
RETURNS BOOLEAN
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public, extensions
AS $$
    SELECT (p_family_id IS NOT NULL
            AND p_family_id = public.current_session_family_id()
            AND public.current_session_is_parent())
        OR (p_family_id = 'mzafam_default' AND public.current_family_session_token() IS NULL);
$$;

-- 12c. Update create_family_unit to issue initial parent session token
CREATE OR REPLACE FUNCTION public.create_family_unit(
    p_family_name TEXT,
    p_members_json JSONB
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_clean_name TEXT := TRIM(COALESCE(p_family_name, ''));
    v_family_id TEXT := 'fam_' || LOWER(REPLACE(gen_random_uuid()::TEXT, '-', ''));
    v_invite_code TEXT;
    v_now_ms BIGINT := (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT;
    v_expires_ms BIGINT := v_now_ms + (7 * 24 * 60 * 60 * 1000);
    v_item JSONB;
    v_count INT;
    v_parents INT := 0;
    v_fathers INT := 0;
    v_mothers INT := 0;
    v_kids INT := 0;
    v_slot TEXT;
    v_role TEXT;
    v_display_name TEXT;
    v_call_sign TEXT;
    v_pin TEXT;
    v_halo BIGINT;
    v_first_parent_slot TEXT;
    v_first_parent_role TEXT;
    v_session_token TEXT;
BEGIN
    IF CHAR_LENGTH(v_clean_name) < 2 OR CHAR_LENGTH(v_clean_name) > 32 THEN
        RAISE EXCEPTION 'Family name must be 2 to 32 characters';
    END IF;
    IF p_members_json IS NULL OR jsonb_typeof(p_members_json) <> 'array' THEN
        RAISE EXCEPTION 'Members array is required';
    END IF;
    v_count := jsonb_array_length(p_members_json);
    IF v_count < 1 OR v_count > 5 THEN
        RAISE EXCEPTION 'Family unit must contain 1 to 5 human members';
    END IF;

    v_invite_code := public.generate_family_invite_code();
    INSERT INTO public.families (family_id, family_name, invite_code, invite_expires_at_ms, created_at_ms)
    VALUES (v_family_id, v_clean_name, v_invite_code, v_expires_ms, v_now_ms);

    FOR v_item IN SELECT * FROM jsonb_array_elements(p_members_json)
    LOOP
        v_slot := UPPER(TRIM(COALESCE(v_item->>'slot_id', '')));
        v_role := UPPER(TRIM(COALESCE(v_item->>'role', '')));
        v_display_name := TRIM(COALESCE(v_item->>'display_name', ''));
        v_call_sign := TRIM(COALESCE(v_item->>'call_sign', ''));
        v_pin := TRIM(COALESCE(v_item->>'pin', ''));
        v_halo := COALESCE((v_item->>'halo_color_hex')::BIGINT, 4281908984);

        IF v_slot NOT IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3') THEN
            RAISE EXCEPTION 'Invalid slot_id: %', v_slot;
        END IF;
        IF v_role NOT IN ('FATHER', 'MOTHER', 'KID') THEN
            RAISE EXCEPTION 'Invalid role: %', v_role;
        END IF;
        IF CHAR_LENGTH(v_display_name) < 1 OR CHAR_LENGTH(v_display_name) > 24 THEN
            RAISE EXCEPTION 'Invalid display name';
        END IF;
        IF v_pin !~ '^\d{4,6}$' THEN
            RAISE EXCEPTION 'PIN must be 4 to 6 digits';
        END IF;

        IF v_role IN ('FATHER', 'MOTHER') THEN
            v_parents := v_parents + 1;
            IF v_role = 'FATHER' THEN v_fathers := v_fathers + 1; END IF;
            IF v_role = 'MOTHER' THEN v_mothers := v_mothers + 1; END IF;
        ELSE
            v_kids := v_kids + 1;
        END IF;

        INSERT INTO public.family_members (
            family_id, slot_id, role, display_name, call_sign, halo_color_hex, pin_hash, updated_at_ms
        ) VALUES (
            v_family_id, v_slot, v_role, v_display_name, v_call_sign, v_halo, crypt(v_pin, gen_salt('bf')), v_now_ms
        );
    END LOOP;

    IF v_parents < 1 OR v_parents > 2 OR v_fathers > 1 OR v_mothers > 1 OR v_kids > 3 THEN
        RAISE EXCEPTION 'Invalid family composition (require >=1 parent, <=2 parents, <=1 Father, <=1 Mother, <=3 kids)';
    END IF;

    SELECT m.slot_id, m.role
    INTO v_first_parent_slot, v_first_parent_role
    FROM public.family_members m
    WHERE m.family_id = v_family_id
    ORDER BY CASE m.role WHEN 'FATHER' THEN 1 WHEN 'MOTHER' THEN 2 ELSE 3 END
    LIMIT 1;

    v_session_token := public.issue_family_session_internal(v_family_id, v_first_parent_slot, v_first_parent_role);

    RETURN public.family_unit_json(v_family_id)
        || jsonb_build_object(
            'session_token', v_session_token,
            'session_slot', v_first_parent_slot
        );
END;
$$;

-- 12d. Authenticate a family member and issue a 30-day session token
CREATE OR REPLACE FUNCTION public.authenticate_family_member(
    p_family_id TEXT,
    p_slot_id TEXT,
    p_pin TEXT
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_family_id TEXT := TRIM(COALESCE(p_family_id, ''));
    v_slot TEXT := UPPER(TRIM(COALESCE(p_slot_id, '')));
    v_pin TEXT := TRIM(COALESCE(p_pin, ''));
    v_hash TEXT;
    v_role TEXT;
    v_ok BOOLEAN := FALSE;
    v_token TEXT;
BEGIN
    IF v_family_id = '' OR v_slot = '' OR v_pin = '' THEN
        RETURN jsonb_build_object('ok', false);
    END IF;

    SELECT m.pin_hash, m.role
    INTO v_hash, v_role
    FROM public.family_members m
    WHERE m.family_id = v_family_id AND m.slot_id = v_slot
    LIMIT 1;

    IF v_hash IS NOT NULL AND v_hash = crypt(v_pin, v_hash) THEN
        v_ok := TRUE;
    ELSIF v_family_id = 'mzafam_default' THEN
        -- Legacy fallback if PIN was updated in family_accounts
        SELECT a.password_hash INTO v_hash
        FROM public.family_accounts a
        WHERE a.member_id = v_slot
        LIMIT 1;
        IF v_hash IS NOT NULL AND v_hash = crypt(v_pin, v_hash) THEN
            v_ok := TRUE;
            v_role := COALESCE(v_role, CASE v_slot
                WHEN 'MITHUN' THEN 'FATHER'
                WHEN 'MAFITHA' THEN 'MOTHER'
                ELSE 'KID' END);
        END IF;
    END IF;

    IF NOT v_ok THEN
        RETURN jsonb_build_object('ok', false);
    END IF;

    v_token := public.issue_family_session_internal(v_family_id, v_slot, v_role);

    RETURN jsonb_build_object(
        'ok', true,
        'session_token', v_token,
        'family_id', v_family_id,
        'slot_id', v_slot,
        'role', v_role,
        'family_unit', public.family_unit_json(v_family_id)
    );
END;
$$;

-- 12e. Update invite rotation & member upsert to accept parent session header
CREATE OR REPLACE FUNCTION public.rotate_family_invite_code(
    p_family_id TEXT,
    p_actor_slot TEXT DEFAULT NULL,
    p_actor_pin TEXT DEFAULT NULL
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_family_id TEXT := TRIM(COALESCE(p_family_id, ''));
    v_authorized BOOLEAN := FALSE;
    v_code TEXT;
    v_expires_ms BIGINT := (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT + (7 * 24 * 60 * 60 * 1000);
BEGIN
    IF public.current_session_family_id() = v_family_id AND public.current_session_is_parent() THEN
        v_authorized := TRUE;
    ELSIF p_actor_slot IS NOT NULL AND p_actor_pin IS NOT NULL THEN
        SELECT EXISTS (
            SELECT 1 FROM public.family_members
            WHERE family_id = v_family_id
              AND slot_id = UPPER(TRIM(p_actor_slot))
              AND role IN ('FATHER', 'MOTHER')
              AND pin_hash = crypt(TRIM(p_actor_pin), pin_hash)
        ) INTO v_authorized;
    END IF;

    IF NOT v_authorized THEN
        RAISE EXCEPTION 'Parent verification required';
    END IF;

    v_code := public.generate_family_invite_code();
    UPDATE public.families
    SET invite_code = v_code,
        invite_expires_at_ms = v_expires_ms
    WHERE family_id = v_family_id;

    RETURN jsonb_build_object(
        'invite_code', v_code,
        'invite_expires_at_ms', v_expires_ms
    );
END;
$$;

CREATE OR REPLACE FUNCTION public.upsert_family_unit_member(
    p_family_id TEXT,
    p_actor_slot TEXT,
    p_actor_pin TEXT,
    p_slot_id TEXT,
    p_role TEXT,
    p_display_name TEXT,
    p_call_sign TEXT,
    p_pin TEXT,
    p_halo_color_hex BIGINT DEFAULT NULL,
    p_invite_code TEXT DEFAULT NULL
)
RETURNS JSONB
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_family_id TEXT := TRIM(COALESCE(p_family_id, ''));
    v_slot TEXT := UPPER(TRIM(COALESCE(p_slot_id, '')));
    v_role TEXT := UPPER(TRIM(COALESCE(p_role, '')));
    v_display_name TEXT := TRIM(COALESCE(p_display_name, ''));
    v_call_sign TEXT := TRIM(COALESCE(p_call_sign, ''));
    v_pin TEXT := TRIM(COALESCE(p_pin, ''));
    v_now_ms BIGINT := (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT;
    v_parent_ok BOOLEAN := FALSE;
    v_invite_ok BOOLEAN := FALSE;
    v_exists BOOLEAN := FALSE;
    v_session_token TEXT;
    v_result JSONB;
BEGIN
    IF v_slot NOT IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3') THEN
        RAISE EXCEPTION 'Invalid slot_id';
    END IF;
    IF v_role NOT IN ('FATHER', 'MOTHER', 'KID') THEN
        RAISE EXCEPTION 'Invalid role';
    END IF;
    IF CHAR_LENGTH(v_display_name) < 1 OR CHAR_LENGTH(v_display_name) > 24 THEN
        RAISE EXCEPTION 'Invalid display name';
    END IF;
    IF v_pin !~ '^\d{4,6}$' THEN
        RAISE EXCEPTION 'PIN must be 4 to 6 digits';
    END IF;

    SELECT EXISTS (
        SELECT 1 FROM public.family_members
        WHERE family_id = v_family_id AND slot_id = v_slot
    ) INTO v_exists;

    IF public.current_session_family_id() = v_family_id AND public.current_session_is_parent() THEN
        v_parent_ok := TRUE;
    ELSIF p_actor_slot IS NOT NULL AND p_actor_pin IS NOT NULL THEN
        SELECT EXISTS (
            SELECT 1 FROM public.family_members
            WHERE family_id = v_family_id
              AND slot_id = UPPER(TRIM(p_actor_slot))
              AND role IN ('FATHER', 'MOTHER')
              AND pin_hash = crypt(TRIM(p_actor_pin), pin_hash)
        ) INTO v_parent_ok;
    END IF;

    IF NOT v_exists AND p_invite_code IS NOT NULL THEN
        SELECT EXISTS (
            SELECT 1 FROM public.families
            WHERE family_id = v_family_id
              AND UPPER(invite_code) = UPPER(TRIM(p_invite_code))
              AND (invite_expires_at_ms IS NULL OR invite_expires_at_ms >= v_now_ms)
        ) INTO v_invite_ok;
    END IF;

    IF NOT v_parent_ok AND NOT v_invite_ok THEN
        RAISE EXCEPTION 'Authorization required to edit or add member';
    END IF;

    INSERT INTO public.family_members (
        family_id, slot_id, role, display_name, call_sign, halo_color_hex, pin_hash, updated_at_ms
    ) VALUES (
        v_family_id, v_slot, v_role, v_display_name, v_call_sign,
        COALESCE(p_halo_color_hex, 4281908984), crypt(v_pin, gen_salt('bf')), v_now_ms
    )
    ON CONFLICT (family_id, slot_id) DO UPDATE SET
        role = EXCLUDED.role,
        display_name = EXCLUDED.display_name,
        call_sign = EXCLUDED.call_sign,
        halo_color_hex = COALESCE(p_halo_color_hex, public.family_members.halo_color_hex),
        pin_hash = EXCLUDED.pin_hash,
        updated_at_ms = v_now_ms;

    v_result := public.family_unit_json(v_family_id);

    IF v_invite_ok AND NOT v_parent_ok THEN
        v_session_token := public.issue_family_session_internal(v_family_id, v_slot, v_role);
        v_result := v_result || jsonb_build_object(
            'session_token', v_session_token,
            'session_slot', v_slot
        );
    END IF;

    RETURN v_result;
END;
$$;

-- 12f. Validate and revoke session RPCs
CREATE OR REPLACE FUNCTION public.validate_family_session()
RETURNS JSONB
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public, extensions
AS $$
    SELECT CASE
        WHEN public.current_session_family_id() IS NULL THEN NULL
        ELSE public.family_unit_json(public.current_session_family_id())
    END;
$$;

CREATE OR REPLACE FUNCTION public.revoke_family_session()
RETURNS BOOLEAN
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public, extensions
AS $$
DECLARE
    v_token TEXT := public.current_family_session_token();
BEGIN
    IF v_token IS NULL THEN
        RETURN FALSE;
    END IF;
    DELETE FROM public.family_sessions
    WHERE token_hash = encode(digest(v_token, 'sha256'), 'hex');
    RETURN FOUND;
END;
$$;

REVOKE ALL ON FUNCTION public.authenticate_family_member(TEXT, TEXT, TEXT) FROM PUBLIC;
REVOKE ALL ON FUNCTION public.validate_family_session() FROM PUBLIC;
REVOKE ALL ON FUNCTION public.revoke_family_session() FROM PUBLIC;
REVOKE ALL ON FUNCTION public.rotate_family_invite_code(TEXT, TEXT, TEXT) FROM PUBLIC;
REVOKE ALL ON FUNCTION public.upsert_family_unit_member(TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, BIGINT, TEXT) FROM PUBLIC;

GRANT EXECUTE ON FUNCTION public.authenticate_family_member(TEXT, TEXT, TEXT) TO anon, authenticated;
GRANT EXECUTE ON FUNCTION public.validate_family_session() TO anon, authenticated;
GRANT EXECUTE ON FUNCTION public.revoke_family_session() TO anon, authenticated;
GRANT EXECUTE ON FUNCTION public.rotate_family_invite_code(TEXT, TEXT, TEXT) TO anon, authenticated;
GRANT EXECUTE ON FUNCTION public.upsert_family_unit_member(TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, BIGINT, TEXT) TO anon, authenticated;

-- 12g. Strict tenant-scoped RLS policies across all 7 tables and Storage
DROP POLICY IF EXISTS "family_profiles_select" ON public.family_profiles;
CREATE POLICY "family_profiles_select" ON public.family_profiles
    FOR SELECT USING (
        public.can_access_family_row(family_id)
        AND member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );
DROP POLICY IF EXISTS "family_profiles_insert" ON public.family_profiles;
CREATE POLICY "family_profiles_insert" ON public.family_profiles
    FOR INSERT WITH CHECK (
        public.can_access_family_row(family_id)
        AND member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );
DROP POLICY IF EXISTS "family_profiles_update" ON public.family_profiles;
CREATE POLICY "family_profiles_update" ON public.family_profiles
    FOR UPDATE USING (
        public.can_access_family_row(family_id)
        AND member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    )
    WITH CHECK (
        public.can_access_family_row(family_id)
        AND member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );

DROP POLICY IF EXISTS "family_messages_select" ON public.family_messages;
CREATE POLICY "family_messages_select" ON public.family_messages
    FOR SELECT USING (
        public.can_access_family_row(family_id)
        AND sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );
DROP POLICY IF EXISTS "family_messages_insert" ON public.family_messages;
CREATE POLICY "family_messages_insert" ON public.family_messages
    FOR INSERT WITH CHECK (
        public.can_access_family_row(family_id)
        AND sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );
DROP POLICY IF EXISTS "family_messages_update" ON public.family_messages;
CREATE POLICY "family_messages_update" ON public.family_messages
    FOR UPDATE USING (
        public.can_access_family_row(family_id)
        AND sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    )
    WITH CHECK (
        public.can_access_family_row(family_id)
        AND sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );

DROP POLICY IF EXISTS "xoxo_games_select" ON public.xoxo_games;
CREATE POLICY "xoxo_games_select" ON public.xoxo_games
    FOR SELECT USING (
        public.can_access_family_row(family_id)
        AND ((family_id = 'mzafam_default' AND id = 'family_main') OR id = family_id || ':xoxo_main')
    );
DROP POLICY IF EXISTS "xoxo_games_insert" ON public.xoxo_games;
CREATE POLICY "xoxo_games_insert" ON public.xoxo_games
    FOR INSERT WITH CHECK (
        public.can_access_family_row(family_id)
        AND ((family_id = 'mzafam_default' AND id = 'family_main') OR id = family_id || ':xoxo_main')
        AND player_x <> player_o
    );
DROP POLICY IF EXISTS "xoxo_games_update" ON public.xoxo_games;
CREATE POLICY "xoxo_games_update" ON public.xoxo_games
    FOR UPDATE USING (
        public.can_access_family_row(family_id)
        AND ((family_id = 'mzafam_default' AND id = 'family_main') OR id = family_id || ':xoxo_main')
    )
    WITH CHECK (
        public.can_access_family_row(family_id)
        AND ((family_id = 'mzafam_default' AND id = 'family_main') OR id = family_id || ':xoxo_main')
        AND player_x <> player_o
    );

DROP POLICY IF EXISTS "family_presence_select" ON public.family_presence;
CREATE POLICY "family_presence_select" ON public.family_presence
    FOR SELECT USING (
        public.can_access_family_row(family_id)
        AND member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );
DROP POLICY IF EXISTS "family_presence_insert" ON public.family_presence;
CREATE POLICY "family_presence_insert" ON public.family_presence
    FOR INSERT WITH CHECK (
        public.can_access_family_row(family_id)
        AND member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );
DROP POLICY IF EXISTS "family_presence_update" ON public.family_presence;
CREATE POLICY "family_presence_update" ON public.family_presence
    FOR UPDATE USING (
        public.can_access_family_row(family_id)
        AND member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    )
    WITH CHECK (
        public.can_access_family_row(family_id)
        AND member_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );

DROP POLICY IF EXISTS "family_parent_logs_select" ON public.family_parent_logs;
CREATE POLICY "family_parent_logs_select" ON public.family_parent_logs
    FOR SELECT USING (
        public.can_access_parent_log(family_id)
        AND author_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );
DROP POLICY IF EXISTS "family_parent_logs_insert" ON public.family_parent_logs;
CREATE POLICY "family_parent_logs_insert" ON public.family_parent_logs
    FOR INSERT WITH CHECK (
        public.can_access_parent_log(family_id)
        AND author_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );
DROP POLICY IF EXISTS "family_parent_logs_update" ON public.family_parent_logs;
CREATE POLICY "family_parent_logs_update" ON public.family_parent_logs
    FOR UPDATE USING (
        public.can_access_parent_log(family_id)
        AND author_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    )
    WITH CHECK (
        public.can_access_parent_log(family_id)
        AND author_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );

DROP POLICY IF EXISTS "family_call_logs_select" ON public.family_call_logs;
CREATE POLICY "family_call_logs_select" ON public.family_call_logs
    FOR SELECT USING (
        public.can_access_family_row(family_id)
        AND caller_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );
DROP POLICY IF EXISTS "family_call_logs_insert" ON public.family_call_logs;
CREATE POLICY "family_call_logs_insert" ON public.family_call_logs
    FOR INSERT WITH CHECK (
        public.can_access_family_row(family_id)
        AND caller_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );

DROP POLICY IF EXISTS "family_live_states_select" ON public.family_live_states;
CREATE POLICY "family_live_states_select" ON public.family_live_states
    FOR SELECT USING (
        public.can_access_family_row(family_id)
        AND (
            (family_id = 'mzafam_default' AND room_key IN ('holy_moly_island', 'play_hub', 'snap_rope', 'sky_catch', 'holy_moly_memory'))
            OR LEFT(room_key, LENGTH(family_id) + 1) = family_id || ':'
        )
    );
DROP POLICY IF EXISTS "family_live_states_insert" ON public.family_live_states;
CREATE POLICY "family_live_states_insert" ON public.family_live_states
    FOR INSERT WITH CHECK (
        public.can_access_family_row(family_id)
        AND (
            (family_id = 'mzafam_default' AND room_key IN ('holy_moly_island', 'play_hub', 'snap_rope', 'sky_catch', 'holy_moly_memory'))
            OR LEFT(room_key, LENGTH(family_id) + 1) = family_id || ':'
        )
        AND sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );
DROP POLICY IF EXISTS "family_live_states_update" ON public.family_live_states;
CREATE POLICY "family_live_states_update" ON public.family_live_states
    FOR UPDATE USING (
        public.can_access_family_row(family_id)
        AND (
            (family_id = 'mzafam_default' AND room_key IN ('holy_moly_island', 'play_hub', 'snap_rope', 'sky_catch', 'holy_moly_memory'))
            OR LEFT(room_key, LENGTH(family_id) + 1) = family_id || ':'
        )
    )
    WITH CHECK (
        public.can_access_family_row(family_id)
        AND (
            (family_id = 'mzafam_default' AND room_key IN ('holy_moly_island', 'play_hub', 'snap_rope', 'sky_catch', 'holy_moly_memory'))
            OR LEFT(room_key, LENGTH(family_id) + 1) = family_id || ':'
        )
        AND sender_id IN ('MITHUN', 'MAFITHA', 'ZAYN', 'KID_2', 'KID_3')
    );

-- Scope Storage uploads/updates to matching family folder (read remains public for avatar/media URLs)
DROP POLICY IF EXISTS "family_media_upload" ON storage.objects;
CREATE POLICY "family_media_upload" ON storage.objects
    FOR INSERT WITH CHECK (
        bucket_id = 'family-media'
        AND (
            (
                (storage.foldername(name))[1] = 'families'
                AND public.current_session_family_id() IS NOT NULL
                AND (storage.foldername(name))[2] = LOWER(REGEXP_REPLACE(public.current_session_family_id(), '[^a-zA-Z0-9_-]', '-', 'g'))
            )
            OR (
                COALESCE((storage.foldername(name))[1], '') <> 'families'
                AND public.can_access_family_row('mzafam_default')
            )
        )
    );

DROP POLICY IF EXISTS "family_media_update" ON storage.objects;
CREATE POLICY "family_media_update" ON storage.objects
    FOR UPDATE USING (
        bucket_id = 'family-media'
        AND (
            (
                (storage.foldername(name))[1] = 'families'
                AND public.current_session_family_id() IS NOT NULL
                AND (storage.foldername(name))[2] = LOWER(REGEXP_REPLACE(public.current_session_family_id(), '[^a-zA-Z0-9_-]', '-', 'g'))
            )
            OR (
                COALESCE((storage.foldername(name))[1], '') <> 'families'
                AND public.can_access_family_row('mzafam_default')
            )
        )
    )
    WITH CHECK (
        bucket_id = 'family-media'
        AND (
            (
                (storage.foldername(name))[1] = 'families'
                AND public.current_session_family_id() IS NOT NULL
                AND (storage.foldername(name))[2] = LOWER(REGEXP_REPLACE(public.current_session_family_id(), '[^a-zA-Z0-9_-]', '-', 'g'))
            )
            OR (
                COALESCE((storage.foldername(name))[1], '') <> 'families'
                AND public.can_access_family_row('mzafam_default')
            )
        )
    );
