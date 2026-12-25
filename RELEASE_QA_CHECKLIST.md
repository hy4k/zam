# Holy Moly ! v29 — Device QA & Play Console Release Checklist

- **Package / applicationId**: `com.aistudio.kinnest.mzafam`
- **Version**: `versionCode = 29`, `versionName = "29.0"`
- **Supabase Project**: `oaicmpwcqzrvzilrqwep` (`https://oaicmpwcqzrvzilrqwep.supabase.co`)

---

## 1. Apply Section 12 in Supabase SQL Editor
Run the updated [supabase/schema.sql](supabase/schema.sql) once in:
`https://supabase.com/dashboard/project/oaicmpwcqzrvzilrqwep/sql/new`

Verify these ran cleanly:
- `public.family_profiles` and `public.family_presence` now use composite primary keys `(family_id, member_id)`.
- `public.family_sessions` exists with RLS enabled and direct `anon`/`authenticated` access revoked.
- New RPCs exist: `authenticate_family_member`, `validate_family_session`, `revoke_family_session`.
- `create_family_unit`, `rotate_family_invite_code`, and `upsert_family_unit_member` issue/honor `x-family-session` tokens.

---

## 2. Build v29 (AI Studio or Local Machine)
Ensure these untracked files/secrets are configured (never commit them):
- `.env` (or AI Studio Secrets): `SUPABASE_URL`, `SUPABASE_ANON_KEY`, plus optional `WEBRTC_SIGNALING_URL`, `WEBRTC_SIGNALING_SECRET`, `WEBRTC_TURN_*`
- `app/google-services.json` (Firebase AI Logic + App Check)
- `debug.keystore` (debug builds) / `my-upload-key.jks` + `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD` (release `.aab`)

### Option C — GitHub Actions (Recommended One-Click Cloud Build)
Use [.github/workflows/android-release.yml](.github/workflows/android-release.yml) to run unit tests and build a signed `app-release.aab` (for Play Console) and/or `app-release.apk` (for direct 2-phone QA).

1. Add these **6 required secrets** under **GitHub repo → Settings → Secrets and variables → Actions**:
   - `SUPABASE_URL`: `https://oaicmpwcqzrvzilrqwep.supabase.co`
   - `SUPABASE_ANON_KEY`: your Supabase anon/public key
   - `GOOGLE_SERVICES_JSON`: full contents of `app/google-services.json` (raw JSON or base64-encoded)
   - `RELEASE_KEYSTORE_BASE64`: single-line base64 of `my-upload-key.jks` (must use key alias `upload`, matching `app/build.gradle.kts`)
   - `STORE_PASSWORD`: keystore store password
   - `KEY_PASSWORD`: `upload` key password
   - *(Optional for automated Play upload)* `PLAY_SERVICE_ACCOUNT_JSON`: JSON key for `play-release-bot@vertex-gemini-clouid-assist.iam.gserviceaccount.com` (invite that email in **Play Console → Users and permissions**)
   - *(Optional)* `WEBRTC_SIGNALING_URL`, `WEBRTC_SIGNALING_SECRET`, `WEBRTC_TURN_ENDPOINT`, `WEBRTC_TURN_URL`, `WEBRTC_TURN_USERNAME`, `WEBRTC_TURN_CREDENTIAL`

2. Encode `my-upload-key.jks` to base64 (run locally, never commit the keystore):
   - **macOS**: `base64 -i my-upload-key.jks | tr -d '\n' | pbcopy`
   - **Linux**: `base64 -w 0 my-upload-key.jks`
   - **Windows (PowerShell)**: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks")) | Set-Clipboard`

3. Trigger a build: open **Actions → Android Release Build → Run workflow**, pick `both` / `aab` / `apk` / `debug_apk`, and download the artifact from the completed run.
   - `debug_apk` only needs the first **3 secrets** (`SUPABASE_URL`, `SUPABASE_ANON_KEY`, `GOOGLE_SERVICES_JSON`) and builds a sideloadable v29 `app-debug.apk` for fast 2-phone QA (no upload keystore needed).
   - Set `play_track` (`internal` / `alpha` / `beta` / `production`, default `none`) and `play_release_status` (`completed` / `draft`) to upload signed `.aab` builds straight to Google Play Console (requires `artifact_type=aab` or `both`).

> **Lost upload key?** Because Play App Signing is enabled, generate a new `my-upload-key.jks` (alias `upload`) and export `upload_certificate.pem`, then submit **Play Console → Setup → App integrity → App signing → Request upload key reset**.

> **Security note**: `hy4k/zam` is a public repository. Workflow artifacts are only retained for 14 days — delete them right after downloading (or switch the repository to private) if you prefer not to leave signed builds downloadable on GitHub.

---

## 3. Two-Phone QA Smoke Test
1. **Create a new public family** (`+ New Family` on the login screen):
   - Add 1–2 parents (max 1 Father, 1 Mother) + up to 3 kids (max 5 total + Holy Moly).
   - Confirm Holy Moly greets with the **new** family's names (zero legacy names).
   - Confirm avatar upload, profile badge, and `Family Stars` save cleanly.
2. **Join on Phone #2 via 6-char invite code** (`Join Code`):
   - Test signing into an existing slot with its 4-digit PIN.
   - Test claiming an open slot (e.g., Kid 2) and confirming both phones see the updated roster.
3. **Rotate invite code** (Settings → Parental Unlock → `Family Unit & Invite Code`):
   - Confirm old code stops working and the new 6-char code works.
4. **Cross-family isolation check**:
   - Confirm Family B does **not** see Family A's profiles, presence, messages, XOXO board, Snap Rope/Sky Catch snapshots, Island stars, or parent logs.
   - Confirm a Kid session cannot read/write `family_parent_logs` for a public family.
   - Confirm signing out revokes the session token (`revoke_family_session`).
5. **Connected 3-tab flow & calls**:
   - `World`: tap sky fireworks, unlock/trigger toy, confirm `HolyMolyCompanionRibbon` updates.
   - `Video`: 1-tap voice & video call, verify up to 5-member WebRTC room scoping.
   - `Play`: Sky Catch, XOXO, Snap Rope, and redesigned Word Match all sync and log activity to Holy Moly.
6. **Legacy MZA Family compatibility**:
   - Verify an existing **v28** phone continues working on `mzafam_default`.
   - Verify a **v29** phone signing into `MZA Family` receives a real `x-family-session` token via `authenticate_family_member`.

---

## 4. Optional Signaling Server Redeploy
If running the standalone Node.js signaling server (`signaling-server/`), redeploy it so `MAX_ROOM_PARTICIPANTS = 5` and `KID_2`/`KID_3` defaults are active (`npm test` passes 5/5).

---

## 5. Post-Rollout Strict Cutover (After All 3 MZA Family Phones Update to v29+)
Once all 3 MZA Family devices are running v29 and signed in with session tokens, run this SQL in Supabase to disable headerless legacy access completely:

```sql
CREATE OR REPLACE FUNCTION public.can_access_family_row(p_family_id TEXT)
RETURNS BOOLEAN
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public, extensions
AS $$
    SELECT p_family_id IS NOT NULL
       AND p_family_id = public.current_session_family_id();
$$;

CREATE OR REPLACE FUNCTION public.can_access_parent_log(p_family_id TEXT)
RETURNS BOOLEAN
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public, extensions
AS $$
    SELECT p_family_id IS NOT NULL
       AND p_family_id = public.current_session_family_id()
       AND public.current_session_is_parent();
$$;
```

---

## 6. Play Console Release Upload
- Confirm `versionCode = 29`, `versionName = "29.0"`, `applicationId = "com.aistudio.kinnest.mzafam"`.
- Build signed bundle: `./gradlew :app:bundleRelease` (with release keystore env vars set).
- Upload `.aab` to **Internal testing** first, verify App Check + Gemini Live + Supabase sync on physical devices, then promote to Production.
