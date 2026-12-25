package com.example.sync

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.BuildConfig
import com.example.data.local.EncryptedMessageEntity
import com.example.data.local.KinNestDao
import com.example.data.local.MemoryCapsuleEntity
import com.example.data.local.OfflineSyncQueueEntity
import com.example.data.model.FamilyMemberDraft
import com.example.data.model.FamilyMemberId
import com.example.data.model.FamilyMemberProfile
import com.example.data.model.FamilyRole
import com.example.data.model.FamilyUnit
import com.example.data.model.XoxoGameState
import com.example.data.model.XoxoMark
import com.example.data.model.XoxoPlayMode
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.http.ContentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.ByteArrayOutputStream
import java.io.File

@Serializable
data class SupabaseProfileDto(
    val family_id: String = FamilyUnit.LEGACY_FAMILY_ID,
    val member_id: String,
    val display_name: String,
    val role_label: String,
    val avatar_url: String? = null,
    val badge_element: String = "STARLIGHT",
    val halo_color_hex: Long = 0xFF38BDF8,
    val updated_at_ms: Long = 0L
)

@Serializable
data class SupabaseFamilyMessageDto(
    val family_id: String = FamilyUnit.LEGACY_FAMILY_ID,
    val id: String,
    val thread_id: String,
    val sender_id: String,
    val recipient_ids_csv: String = "MITHUN,MAFITHA,ZAYN",
    val body: String = "",
    val message_type: String = "TEXT",
    val media_url: String? = null,
    val reaction_emoji: String? = null,
    val delivery_status: String = "DELIVERED",
    val timestamp_ms: Long
)

@Serializable
data class SupabaseXoxoGameDto(
    val family_id: String = FamilyUnit.LEGACY_FAMILY_ID,
    val id: String = "family_main",
    val board_json: String = "[\"\",\"\",\"\",\"\",\"\",\"\",\"\",\"\",\"\"]",
    val player_x: String = "MITHUN",
    val player_o: String = "ZAYN",
    val current_turn: String = "X",
    val starting_mark: String = "X",
    val winner_mark: String? = null,
    val winning_line_json: String = "[]",
    val is_draw: Boolean = false,
    val x_score: Int = 0,
    val o_score: Int = 0,
    val draw_score: Int = 0,
    val round_number: Int = 1,
    val updated_at_ms: Long = 0L
)

@Serializable
data class SupabasePresenceDto(
    val family_id: String = FamilyUnit.LEGACY_FAMILY_ID,
    val member_id: String,
    val is_online: Boolean = false,
    val availability: String? = null,
    val status_note: String? = null,
    val last_seen_ms: Long = 0L
)

@Serializable
data class SupabaseLiveStateDto(
    val family_id: String = FamilyUnit.LEGACY_FAMILY_ID,
    val room_key: String,
    val sender_id: String,
    val state_json: String,
    val updated_at_ms: Long = 0L
)

@Serializable
data class SupabaseParentLogDto(
    val family_id: String = FamilyUnit.LEGACY_FAMILY_ID,
    val id: String,
    val author_id: String,
    val title: String,
    val subtitle: String = "",
    val cost_estimate: String? = null,
    val target_date_label: String? = "Adults Only",
    val created_at_ms: Long
)

@Serializable
data class SupabaseCallLogDto(
    val family_id: String = FamilyUnit.LEGACY_FAMILY_ID,
    val id: String,
    val caller_id: String,
    val participants_csv: String,
    val room_name: String = "holymoly-family-room",
    val is_three_way: Boolean = true,
    val duration_seconds: Long = 0L,
    val started_at_ms: Long
)

@Serializable
data class SupabaseMessageDto(
    val id: String,
    val thread_id: String,
    val sender_id: String,
    val recipient_ids_csv: String,
    val ciphertext_payload: String,
    val iv_base64: String,
    val message_type: String,
    val timestamp_ms: Long
)

@Serializable
data class SupabaseCapsuleDto(
    val id: String,
    val author_id: String,
    val title: String,
    val caption: String,
    val media_type: String,
    val unlock_at_ms: Long?,
    val created_at_ms: Long
)

@Serializable
data class SupabaseLoginResultDto(
    val member_id: String,
    val username: String,
    val display_name: String
)

@Serializable
data class SupabaseFamilyMemberDto(
    val slot_id: String,
    val role: String,
    val display_name: String,
    val call_sign: String = "",
    val avatar_emoji: String = "",
    val halo_color_hex: Long = 0xFF4A90D9L
)

@Serializable
data class SupabaseFamilyUnitDto(
    val family_id: String,
    val family_name: String,
    val invite_code: String,
    val invite_expires_at_ms: Long? = null,
    val created_at_ms: Long = 0L,
    val members: List<SupabaseFamilyMemberDto> = emptyList(),
    val session_token: String? = null,
    val session_slot: String? = null
)

@Serializable
data class SupabaseAuthResultDto(
    val ok: Boolean = false,
    val session_token: String? = null,
    val family_id: String? = null,
    val slot_id: String? = null,
    val role: String? = null,
    val family_unit: SupabaseFamilyUnitDto? = null
)

data class FamilyUnitWithSession(
    val unit: FamilyUnit,
    val sessionToken: String?
)

data class FamilyAuthSession(
    val ok: Boolean,
    val sessionToken: String?,
    val familyUnit: FamilyUnit?
)

@Serializable
data class SupabaseInviteRotationDto(
    val invite_code: String,
    val invite_expires_at_ms: Long? = null
)

sealed class FamilyUnitRpcResult<out T> {
    data class Success<T>(val data: T) : FamilyUnitRpcResult<T>()
    data object RpcUnavailable : FamilyUnitRpcResult<Nothing>()
    data class Failure(val reason: String) : FamilyUnitRpcResult<Nothing>()
}

sealed class FamilyLoginResult {
    data class Success(val member: FamilyMemberId, val username: String) : FamilyLoginResult()
    data class Failure(val reason: String) : FamilyLoginResult()
}

interface SyncRepository {
    fun isSupabaseConfigured(): Boolean
    fun observeMessages(threadId: String): Flow<List<EncryptedMessageEntity>>
    fun observeCapsules(): Flow<List<MemoryCapsuleEntity>>
    fun observeSyncQueue(): Flow<List<OfflineSyncQueueEntity>>
    suspend fun pushPendingQueueItem(item: OfflineSyncQueueEntity): Result<Unit>
}

/**
 * Full Supabase Backend Repository (Postgrest + Storage) paired with offline-first Room SQLite.
 * Syncs:
 *  - Family profile pictures (Supabase Storage) & profile details (family_profiles)
 *  - Family chat messages, reactions, Walkie-Talkie voice clips, and shared photos/videos (family_messages + Storage)
 *  - Premium XOXO live board & scores (xoxo_games)
 *  - Family online presence & last-seen (family_presence)
 *  - Parent grown-up logs (family_parent_logs)
 *  - Video call logs (family_call_logs)
 */
class KinNestSyncRepository(
    private val dao: KinNestDao
) : SyncRepository {

    private val json = Json { ignoreUnknownKeys = true }

    @Volatile
    private var activeFamilyId: String = FamilyUnit.LEGACY_FAMILY_ID

    @Volatile
    private var activeSessionToken: String? = null

    fun setActiveFamilyId(familyId: String) {
        activeFamilyId = familyId.trim().ifBlank { FamilyUnit.LEGACY_FAMILY_ID }
    }

    fun setActiveSessionToken(token: String?) {
        activeSessionToken = token?.trim()?.ifBlank { null }
    }

    private fun isLegacyFamily(): Boolean = activeFamilyId == FamilyUnit.LEGACY_FAMILY_ID

    private fun xoxoRowId(): String =
        if (isLegacyFamily()) XOXO_MAIN_ID else "${activeFamilyId}:xoxo_main"

    private fun liveKeyPrefix(): String =
        if (isLegacyFamily()) "" else "${activeFamilyId}:"

    private fun scopedLiveKey(key: String): String =
        if (isLegacyFamily()) key else "${activeFamilyId}:$key"

    private fun storagePrefix(): String =
        if (isLegacyFamily()) "" else "families/${activeFamilyId.lowercase().replace(Regex("[^a-z0-9_-]"), "-")}/"

    private fun isRpcUnavailableError(error: Throwable): Boolean {
        val msg = error.message.orEmpty()
        return msg.contains("42883", ignoreCase = true) ||
            msg.contains("PGRST202", ignoreCase = true) ||
            msg.contains("Could not find the function", ignoreCase = true) ||
            msg.contains("does not exist", ignoreCase = true)
    }

    private fun SupabaseFamilyUnitDto.toDomain(): FamilyUnit = FamilyUnit(
        familyId = family_id,
        familyName = family_name,
        inviteCode = invite_code,
        inviteExpiresAtMs = invite_expires_at_ms,
        members = members.mapNotNull { m ->
            val slot = runCatching { FamilyMemberId.valueOf(m.slot_id) }.getOrNull() ?: return@mapNotNull null
            val role = runCatching { FamilyRole.valueOf(m.role) }.getOrNull() ?: slot.role
            FamilyMemberProfile(
                slot = slot,
                role = role,
                displayName = m.display_name,
                callSign = m.call_sign.ifBlank { slot.title },
                avatarEmoji = m.avatar_emoji,
                haloHex = m.halo_color_hex,
                hasPin = true,
                isChild = !role.isParent
            )
        },
        createdAtMs = created_at_ms,
        isCloudSynced = true
    )

    private val supabaseClient: SupabaseClient? by lazy {
        if (!isSupabaseConfigured()) return@lazy null
        runCatching {
            createSupabaseClient(
                supabaseUrl = BuildConfig.SUPABASE_URL.trim(),
                supabaseKey = BuildConfig.SUPABASE_ANON_KEY.trim()
            ) {
                httpEngine = OkHttp.create {
                    config {
                        addInterceptor { chain ->
                            val token = activeSessionToken
                            val req = if (!token.isNullOrBlank()) {
                                chain.request().newBuilder()
                                    .header(HEADER_FAMILY_SESSION, token)
                                    .build()
                            } else {
                                chain.request()
                            }
                            chain.proceed(req)
                        }
                    }
                }
                install(Auth)
                install(Postgrest)
                install(Realtime)
                install(Storage)
            }
        }.getOrNull()
    }

    override fun isSupabaseConfigured(): Boolean {
        val url = BuildConfig.SUPABASE_URL.trim()
        val key = BuildConfig.SUPABASE_ANON_KEY.trim()
        return url.startsWith("https://") &&
            !url.contains("your-project-ref") &&
            key.isNotBlank() &&
            !key.contains("your-supabase-anon-key")
    }

    override fun observeMessages(threadId: String): Flow<List<EncryptedMessageEntity>> =
        dao.observeMessagesByThread(threadId)

    override fun observeCapsules(): Flow<List<MemoryCapsuleEntity>> =
        dao.observeMemoryCapsules()

    override fun observeSyncQueue(): Flow<List<OfflineSyncQueueEntity>> =
        dao.observeSyncQueue()

    override suspend fun pushPendingQueueItem(item: OfflineSyncQueueEntity): Result<Unit> {
        val client = supabaseClient ?: return Result.success(Unit)
        runCatching {
            if (item.entityType == "MESSAGE") {
                val localMsg = dao.getMessageById(item.entityId)
                if (localMsg != null) {
                    upsertFamilyMessage(
                        SupabaseFamilyMessageDto(
                            id = localMsg.id,
                            thread_id = localMsg.threadId,
                            sender_id = localMsg.senderId,
                            recipient_ids_csv = localMsg.recipientIdsCsv,
                            body = localMsg.decryptedPreview,
                            message_type = localMsg.messageType,
                            media_url = localMsg.mediaRemoteUrl,
                            reaction_emoji = localMsg.reactionEmoji,
                            delivery_status = "DELIVERED",
                            timestamp_ms = localMsg.timestampMs
                        )
                    )
                }
                dao.updateMessageStatus(item.entityId, "DELIVERED")
            }
        }
        return Result.success(Unit)
    }

    // --- 0. Secure Username & Password Authentication via Supabase RPC ---

    suspend fun verifyFamilyLogin(
        username: String,
        password: String
    ): FamilyLoginResult = withContext(Dispatchers.IO) {
        val cleanUser = username.trim()
        if (cleanUser.isEmpty() || password.isEmpty()) {
            return@withContext FamilyLoginResult.Failure("Please enter both your username and password.")
        }
        val client = supabaseClient
            ?: return@withContext FamilyLoginResult.Failure("Supabase backend is not configured yet.")

        runCatching {
            val rows = client.postgrest.rpc(
                function = RPC_VERIFY_LOGIN,
                parameters = buildJsonObject {
                    put("p_username", cleanUser)
                    put("p_password", password)
                }
            ).decodeList<SupabaseLoginResultDto>()

            val matched = rows.firstOrNull()
                ?: return@withContext FamilyLoginResult.Failure("Incorrect username or password.")

            val member = runCatching { FamilyMemberId.valueOf(matched.member_id) }.getOrNull()
                ?: return@withContext FamilyLoginResult.Failure("Account profile is not recognized.")

            FamilyLoginResult.Success(member = member, username = matched.username)
        }.getOrElse { error ->
            val msg = error.message.orEmpty()
            val friendly = when {
                msg.contains("verify_family_login", ignoreCase = true) ||
                    msg.contains("42883") ||
                    msg.contains("Could not find the function", ignoreCase = true) ->
                    "Login function not set up in Supabase yet. Run the login SQL in Supabase SQL Editor."
                else ->
                    "Couldn't reach Supabase. Check your internet connection and try again."
            }
            FamilyLoginResult.Failure(friendly)
        }
    }

    // --- 0b. Multi-Tenant Public Family Unit RPCs ---

    suspend fun createFamilyUnit(
        familyName: String,
        drafts: List<FamilyMemberDraft>
    ): FamilyUnitRpcResult<FamilyUnitWithSession> = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext FamilyUnitRpcResult.RpcUnavailable
        val membersJson = buildJsonArray {
            drafts.forEach { d ->
                val slot = d.slot ?: return@forEach
                add(buildJsonObject {
                    put("slot_id", slot.name)
                    put("role", d.role.name)
                    put("display_name", d.displayName.trim())
                    put("call_sign", d.callSign.trim())
                    put("pin", d.pin.trim())
                    put("halo_color_hex", FamilyUnit.defaultHaloHexFor(slot))
                })
            }
        }
        runCatching {
            val raw = client.postgrest.rpc(
                function = RPC_CREATE_FAMILY_UNIT,
                parameters = buildJsonObject {
                    put("p_family_name", familyName.trim())
                    put("p_members_json", membersJson)
                }
            ).data.trim()
            if (raw.isBlank() || raw == "null") {
                return@withContext FamilyUnitRpcResult.Failure("Could not create family.")
            }
            val dto = json.decodeFromString<SupabaseFamilyUnitDto>(raw)
            FamilyUnitRpcResult.Success(
                FamilyUnitWithSession(
                    unit = dto.toDomain(),
                    sessionToken = dto.session_token?.takeIf { it.isNotBlank() }
                )
            )
        }.getOrElse { err ->
            if (isRpcUnavailableError(err)) FamilyUnitRpcResult.RpcUnavailable
            else FamilyUnitRpcResult.Failure(err.message ?: "Could not create family.")
        }
    }

    suspend fun lookupFamilyByInviteCode(
        inviteCode: String
    ): FamilyUnitRpcResult<FamilyUnit?> = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext FamilyUnitRpcResult.RpcUnavailable
        runCatching {
            val raw = client.postgrest.rpc(
                function = RPC_LOOKUP_FAMILY_BY_INVITE,
                parameters = buildJsonObject {
                    put("p_invite_code", inviteCode.trim().uppercase())
                }
            ).data.trim()
            if (raw.isBlank() || raw == "null") {
                return@withContext FamilyUnitRpcResult.Success(null)
            }
            val dto = json.decodeFromString<SupabaseFamilyUnitDto>(raw)
            FamilyUnitRpcResult.Success(dto.toDomain())
        }.getOrElse { err ->
            if (isRpcUnavailableError(err)) FamilyUnitRpcResult.RpcUnavailable
            else FamilyUnitRpcResult.Failure(err.message ?: "Could not check invite code.")
        }
    }

    suspend fun verifyFamilyMemberPin(
        familyId: String,
        slot: FamilyMemberId,
        pin: String
    ): FamilyUnitRpcResult<Boolean> = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext FamilyUnitRpcResult.RpcUnavailable
        runCatching {
            val raw = client.postgrest.rpc(
                function = RPC_VERIFY_FAMILY_MEMBER_PIN,
                parameters = buildJsonObject {
                    put("p_family_id", familyId.trim())
                    put("p_slot_id", slot.name)
                    put("p_pin", pin.trim())
                }
            ).data.trim()
            FamilyUnitRpcResult.Success(raw.equals("true", ignoreCase = true))
        }.getOrElse { err ->
            if (isRpcUnavailableError(err)) FamilyUnitRpcResult.RpcUnavailable
            else FamilyUnitRpcResult.Failure(err.message ?: "Could not verify PIN.")
        }
    }

    suspend fun authenticateFamilyMember(
        familyId: String,
        slot: FamilyMemberId,
        pin: String
    ): FamilyUnitRpcResult<FamilyAuthSession> = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext FamilyUnitRpcResult.RpcUnavailable
        runCatching {
            val raw = client.postgrest.rpc(
                function = RPC_AUTHENTICATE_MEMBER,
                parameters = buildJsonObject {
                    put("p_family_id", familyId.trim())
                    put("p_slot_id", slot.name)
                    put("p_pin", pin.trim())
                }
            ).data.trim()
            val dto = json.decodeFromString<SupabaseAuthResultDto>(raw)
            FamilyUnitRpcResult.Success(
                FamilyAuthSession(
                    ok = dto.ok,
                    sessionToken = dto.session_token?.takeIf { it.isNotBlank() },
                    familyUnit = dto.family_unit?.toDomain()
                )
            )
        }.getOrElse { err ->
            if (isRpcUnavailableError(err)) FamilyUnitRpcResult.RpcUnavailable
            else FamilyUnitRpcResult.Failure(err.message ?: "Could not sign in.")
        }
    }

    suspend fun validateFamilySession(): FamilyUnitRpcResult<FamilyUnit?> = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext FamilyUnitRpcResult.RpcUnavailable
        if (activeSessionToken.isNullOrBlank()) {
            return@withContext FamilyUnitRpcResult.Success(null)
        }
        runCatching {
            val raw = client.postgrest.rpc(function = RPC_VALIDATE_SESSION).data.trim()
            if (raw.isBlank() || raw == "null") {
                return@withContext FamilyUnitRpcResult.Success(null)
            }
            val dto = json.decodeFromString<SupabaseFamilyUnitDto>(raw)
            FamilyUnitRpcResult.Success(dto.toDomain())
        }.getOrElse { err ->
            if (isRpcUnavailableError(err)) FamilyUnitRpcResult.RpcUnavailable
            else FamilyUnitRpcResult.Failure(err.message ?: "Could not validate session.")
        }
    }

    suspend fun revokeFamilySession(): Boolean = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext false
        if (activeSessionToken.isNullOrBlank()) return@withContext false
        runCatching {
            val raw = client.postgrest.rpc(function = RPC_REVOKE_SESSION).data.trim()
            raw.equals("true", ignoreCase = true)
        }.getOrDefault(false)
    }

    suspend fun rotateFamilyInviteCode(
        familyId: String,
        actorSlot: FamilyMemberId? = null,
        actorPin: String? = null
    ): FamilyUnitRpcResult<Pair<String, Long?>> = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext FamilyUnitRpcResult.RpcUnavailable
        runCatching {
            val raw = client.postgrest.rpc(
                function = RPC_ROTATE_INVITE_CODE,
                parameters = buildJsonObject {
                    put("p_family_id", familyId.trim())
                    if (actorSlot != null) put("p_actor_slot", actorSlot.name) else put("p_actor_slot", null as String?)
                    if (actorPin != null) put("p_actor_pin", actorPin.trim()) else put("p_actor_pin", null as String?)
                }
            ).data.trim()
            val dto = json.decodeFromString<SupabaseInviteRotationDto>(raw)
            FamilyUnitRpcResult.Success(dto.invite_code to dto.invite_expires_at_ms)
        }.getOrElse { err ->
            if (isRpcUnavailableError(err)) FamilyUnitRpcResult.RpcUnavailable
            else FamilyUnitRpcResult.Failure(err.message ?: "Could not rotate invite code.")
        }
    }

    suspend fun upsertFamilyUnitMember(
        familyId: String,
        actorSlot: FamilyMemberId?,
        actorPin: String?,
        draft: FamilyMemberDraft,
        inviteCode: String? = null
    ): FamilyUnitRpcResult<FamilyUnitWithSession> = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext FamilyUnitRpcResult.RpcUnavailable
        val slot = draft.slot ?: return@withContext FamilyUnitRpcResult.Failure("Missing member slot.")
        runCatching {
            val raw = client.postgrest.rpc(
                function = RPC_UPSERT_FAMILY_MEMBER,
                parameters = buildJsonObject {
                    put("p_family_id", familyId.trim())
                    if (actorSlot != null) put("p_actor_slot", actorSlot.name) else put("p_actor_slot", null as String?)
                    if (actorPin != null) put("p_actor_pin", actorPin.trim()) else put("p_actor_pin", null as String?)
                    put("p_slot_id", slot.name)
                    put("p_role", draft.role.name)
                    put("p_display_name", draft.displayName.trim())
                    put("p_call_sign", draft.callSign.trim())
                    put("p_pin", draft.pin.trim())
                    put("p_halo_color_hex", FamilyUnit.defaultHaloHexFor(slot))
                    if (inviteCode != null) put("p_invite_code", inviteCode.trim().uppercase()) else put("p_invite_code", null as String?)
                }
            ).data.trim()
            val dto = json.decodeFromString<SupabaseFamilyUnitDto>(raw)
            FamilyUnitRpcResult.Success(
                FamilyUnitWithSession(
                    unit = dto.toDomain(),
                    sessionToken = dto.session_token?.takeIf { it.isNotBlank() }
                )
            )
        }.getOrElse { err ->
            if (isRpcUnavailableError(err)) FamilyUnitRpcResult.RpcUnavailable
            else FamilyUnitRpcResult.Failure(err.message ?: "Could not save member.")
        }
    }

    // --- 1. Supabase Storage Uploads (Profile Pics, Voice Notes, Chat Photos/Videos) ---

    suspend fun uploadAvatarPhoto(
        context: Context,
        member: FamilyMemberId,
        uriString: String
    ): String? = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext null
        if (uriString.startsWith("https://")) return@withContext uriString
        val jpegBytes = compressImageUriToJpeg(context, uriString, maxSidePx = 720, quality = 82)
            ?: return@withContext null
        val storagePath = "${storagePrefix()}avatars/${member.name.lowercase()}.jpg"
        runCatching {
            val bucket = client.storage.from(MEDIA_BUCKET)
            bucket.upload(path = storagePath, data = jpegBytes) {
                upsert = true
                contentType = ContentType.Image.JPEG
            }
            "${bucket.publicUrl(storagePath)}?v=${System.currentTimeMillis()}"
        }.getOrNull()
    }

    suspend fun uploadVoiceClip(
        messageId: String,
        localFilePath: String
    ): String? = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext null
        val file = File(localFilePath)
        if (!file.exists() || file.length() <= 0L || file.length() > MAX_VOICE_BYTES) {
            return@withContext null
        }
        val safeId = sanitizePathSegment(messageId)
        val storagePath = "${storagePrefix()}voice/$safeId.m4a"
        runCatching {
            val bytes = file.readBytes()
            val bucket = client.storage.from(MEDIA_BUCKET)
            bucket.upload(path = storagePath, data = bytes) {
                upsert = true
                contentType = ContentType("audio", "mp4")
            }
            bucket.publicUrl(storagePath)
        }.getOrNull()
    }

    suspend fun uploadChatPhoto(
        context: Context,
        messageId: String,
        uriString: String
    ): String? = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext null
        if (uriString.startsWith("https://")) return@withContext uriString
        val jpegBytes = compressImageUriToJpeg(context, uriString, maxSidePx = 1080, quality = 80)
            ?: return@withContext null
        val safeId = sanitizePathSegment(messageId)
        val storagePath = "${storagePrefix()}chat/$safeId.jpg"
        runCatching {
            val bucket = client.storage.from(MEDIA_BUCKET)
            bucket.upload(path = storagePath, data = jpegBytes) {
                upsert = true
                contentType = ContentType.Image.JPEG
            }
            bucket.publicUrl(storagePath)
        }.getOrNull()
    }

    suspend fun uploadChatVideo(
        context: Context,
        messageId: String,
        uriString: String
    ): String? = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext null
        if (uriString.startsWith("https://")) return@withContext uriString
        val bytes = readUriBytesBounded(context, uriString, MAX_VIDEO_BYTES) ?: return@withContext null
        val safeId = sanitizePathSegment(messageId)
        val storagePath = "${storagePrefix()}chat/$safeId.mp4"
        runCatching {
            val bucket = client.storage.from(MEDIA_BUCKET)
            bucket.upload(path = storagePath, data = bytes) {
                upsert = true
                contentType = ContentType.Video.MP4
            }
            bucket.publicUrl(storagePath)
        }.getOrNull()
    }

    // --- 2. Family Profiles (family_profiles) ---

    suspend fun fetchAllProfiles(): List<SupabaseProfileDto> = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext emptyList()
        runCatching {
            client.from(TABLE_PROFILES).select {
                filter { eq("family_id", activeFamilyId) }
            }.decodeList<SupabaseProfileDto>()
        }.getOrDefault(emptyList())
    }

    suspend fun upsertProfile(dto: SupabaseProfileDto): Boolean = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext false
        runCatching {
            client.from(TABLE_PROFILES).upsert(dto.copy(family_id = activeFamilyId))
            true
        }.getOrDefault(false)
    }

    // --- 3. Family Messages & Reactions (family_messages) ---

    suspend fun fetchRecentMessages(limit: Long = 150L): List<SupabaseFamilyMessageDto> =
        withContext(Dispatchers.IO) {
            val client = supabaseClient ?: return@withContext emptyList()
            runCatching {
                client.from(TABLE_MESSAGES).select {
                    filter {
                        eq("family_id", activeFamilyId)
                        neq("thread_id", LIVE_GAME_STATE_THREAD_ID)
                    }
                    order(column = "timestamp_ms", order = Order.DESCENDING)
                    limit(limit)
                }.decodeList<SupabaseFamilyMessageDto>()
                    .filterNot { it.thread_id == LIVE_GAME_STATE_THREAD_ID }
            }.getOrDefault(emptyList())
        }

    suspend fun upsertFamilyMessage(dto: SupabaseFamilyMessageDto): Boolean =
        withContext(Dispatchers.IO) {
            val client = supabaseClient ?: return@withContext false
            runCatching {
                client.from(TABLE_MESSAGES).upsert(dto.copy(family_id = activeFamilyId))
                true
            }.getOrDefault(false)
        }

    suspend fun updateRemoteMessageReaction(messageId: String, emoji: String?): Boolean =
        withContext(Dispatchers.IO) {
            val client = supabaseClient ?: return@withContext false
            runCatching {
                client.from(TABLE_MESSAGES).update({
                    set("reaction_emoji", emoji)
                }) {
                    filter {
                        eq("id", messageId)
                        eq("family_id", activeFamilyId)
                    }
                }
                true
            }.getOrDefault(false)
        }

    // --- 4. XOXO Game State (xoxo_games) ---

    suspend fun fetchXoxoGame(): XoxoGameState? = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext null
        runCatching {
            val dto = client.from(TABLE_XOXO).select {
                filter {
                    eq("id", xoxoRowId())
                    eq("family_id", activeFamilyId)
                }
                limit(1)
            }.decodeList<SupabaseXoxoGameDto>().firstOrNull() ?: return@runCatching null

            val board = runCatching { json.decodeFromString<List<String>>(dto.board_json) }
                .getOrDefault(List(9) { "" })
                .let { if (it.size == 9) it else List(9) { "" } }
            val winLine = runCatching { json.decodeFromString<List<Int>>(dto.winning_line_json) }
                .getOrDefault(emptyList())
            val px = runCatching { FamilyMemberId.valueOf(dto.player_x) }.getOrDefault(FamilyMemberId.MITHUN)
            val po = runCatching { FamilyMemberId.valueOf(dto.player_o) }.getOrDefault(FamilyMemberId.ZAYN)
            val turn = runCatching { XoxoMark.valueOf(dto.current_turn) }.getOrDefault(XoxoMark.X)
            val startMark = runCatching { XoxoMark.valueOf(dto.starting_mark) }.getOrDefault(XoxoMark.X)
            val winner = dto.winner_mark?.let { runCatching { XoxoMark.valueOf(it) }.getOrNull() }

            XoxoGameState(
                board = board,
                playerX = px,
                playerO = if (po == px) FamilyMemberId.entries.first { it != px } else po,
                currentTurn = turn,
                startingMark = startMark,
                winnerMark = winner,
                winningLine = winLine,
                isDraw = dto.is_draw,
                xScore = dto.x_score,
                oScore = dto.o_score,
                drawScore = dto.draw_score,
                roundNumber = dto.round_number.coerceAtLeast(1),
                playMode = XoxoPlayMode.LIVE_TWO_PHONES,
                lastUpdatedMs = dto.updated_at_ms
            )
        }.getOrNull()
    }

    suspend fun upsertXoxoGame(state: XoxoGameState): Boolean = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext false
        runCatching {
            val dto = SupabaseXoxoGameDto(
                family_id = activeFamilyId,
                id = xoxoRowId(),
                board_json = json.encodeToString(state.board),
                player_x = state.playerX.name,
                player_o = state.playerO.name,
                current_turn = state.currentTurn.name,
                starting_mark = state.startingMark.name,
                winner_mark = state.winnerMark?.name,
                winning_line_json = json.encodeToString(state.winningLine),
                is_draw = state.isDraw,
                x_score = state.xScore,
                o_score = state.oScore,
                draw_score = state.drawScore,
                round_number = state.roundNumber,
                updated_at_ms = state.lastUpdatedMs
            )
            client.from(TABLE_XOXO).upsert(dto)
            true
        }.getOrDefault(false)
    }

    // --- 4b. Unified Live Shared Room & Island Snapshots (Holy Moly Island, Play Hub, Snap Rope, Sky Catch) ---

    suspend fun fetchLiveGameSnapshots(): Map<String, Pair<String, Long>> =
        withContext(Dispatchers.IO) {
            val client = supabaseClient ?: return@withContext emptyMap()
            val merged = mutableMapOf<String, Pair<String, Long>>()
            val prefix = liveKeyPrefix()

            fun acceptKey(rawKey: String, stateJson: String, updatedAtMs: Long) {
                val logicalKey = if (prefix.isEmpty()) {
                    if (rawKey.contains(':')) return else rawKey
                } else {
                    if (!rawKey.startsWith(prefix)) return else rawKey.removePrefix(prefix)
                }
                val existing = merged[logicalKey]
                if (existing == null || updatedAtMs > existing.second) {
                    merged[logicalKey] = stateJson to updatedAtMs
                }
            }

            // 1. Primary dedicated table: public.family_live_states
            runCatching {
                val rows = client.from(TABLE_LIVE_STATES).select {
                    filter { eq("family_id", activeFamilyId) }
                }.decodeList<SupabaseLiveStateDto>()
                rows.forEach { row ->
                    acceptKey(row.room_key, row.state_json, row.updated_at_ms)
                }
            }

            // 2. Backward-compatible fallback: family_messages (__live_game_state__)
            runCatching {
                val rows = client.from(TABLE_MESSAGES).select {
                    filter {
                        eq("family_id", activeFamilyId)
                        eq("thread_id", LIVE_GAME_STATE_THREAD_ID)
                    }
                }.decodeList<SupabaseFamilyMessageDto>()
                rows.forEach { row ->
                    val rawKey = row.id.removePrefix(LIVE_GAME_ID_PREFIX)
                    acceptKey(rawKey, row.body, row.timestamp_ms)
                }
            }

            merged
        }

    suspend fun upsertLiveGameSnapshot(
        key: String,
        sender: FamilyMemberId,
        stateJson: String,
        updatedAtMs: Long
    ): Boolean = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext false
        val scopedKey = scopedLiveKey(key)

        // 1. Try dedicated family_live_states table first
        val primaryOk = runCatching {
            client.from(TABLE_LIVE_STATES).upsert(
                SupabaseLiveStateDto(
                    family_id = activeFamilyId,
                    room_key = scopedKey,
                    sender_id = sender.name,
                    state_json = stateJson,
                    updated_at_ms = updatedAtMs
                )
            )
            true
        }.getOrDefault(false)

        // 2. Keep family_messages fallback synced if primary table hasn't been created yet
        if (primaryOk) return@withContext true

        runCatching {
            val dto = SupabaseFamilyMessageDto(
                family_id = activeFamilyId,
                id = "$LIVE_GAME_ID_PREFIX$scopedKey",
                thread_id = LIVE_GAME_STATE_THREAD_ID,
                sender_id = sender.name,
                recipient_ids_csv = "MITHUN,MAFITHA,ZAYN",
                body = stateJson,
                message_type = "LIVE_GAME_STATE",
                media_url = null,
                reaction_emoji = null,
                delivery_status = "DELIVERED",
                timestamp_ms = updatedAtMs
            )
            client.from(TABLE_MESSAGES).upsert(dto)
            true
        }.getOrDefault(false)
    }

    // --- 5. Live Presence (family_presence) ---

    suspend fun fetchAllPresence(): List<SupabasePresenceDto> = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext emptyList()
        runCatching {
            client.from(TABLE_PRESENCE).select {
                filter { eq("family_id", activeFamilyId) }
            }.decodeList<SupabasePresenceDto>()
        }.getOrDefault(emptyList())
    }

    suspend fun upsertPresence(
        member: FamilyMemberId,
        isOnline: Boolean,
        nowMs: Long,
        availability: String? = null,
        statusNote: String? = null
    ): Boolean =
        withContext(Dispatchers.IO) {
            val client = supabaseClient ?: return@withContext false
            val resolvedAvail = availability ?: if (isOnline) "ONLINE" else "OFFLINE"
            val extendedOk = runCatching {
                client.from(TABLE_PRESENCE).upsert(
                    SupabasePresenceDto(
                        family_id = activeFamilyId,
                        member_id = member.name,
                        is_online = isOnline,
                        availability = resolvedAvail,
                        status_note = statusNote,
                        last_seen_ms = nowMs
                    )
                )
                true
            }.getOrDefault(false)
            if (extendedOk) return@withContext true

            // Fallback for older family_presence schema before availability/status_note columns are added
            runCatching {
                client.from(TABLE_PRESENCE).upsert(
                    buildJsonObject {
                        put("family_id", activeFamilyId)
                        put("member_id", member.name)
                        put("is_online", isOnline)
                        put("last_seen_ms", nowMs)
                    }
                )
                true
            }.getOrDefault(false)
        }

    // --- 6. Parent Grown-Up Logs (family_parent_logs) ---

    suspend fun fetchParentLogs(): List<SupabaseParentLogDto> = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext emptyList()
        runCatching {
            client.from(TABLE_PARENT_LOGS).select {
                filter { eq("family_id", activeFamilyId) }
                order(column = "created_at_ms", order = Order.DESCENDING)
                limit(50)
            }.decodeList<SupabaseParentLogDto>()
        }.getOrDefault(emptyList())
    }

    suspend fun upsertParentLog(dto: SupabaseParentLogDto): Boolean = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext false
        runCatching {
            client.from(TABLE_PARENT_LOGS).upsert(dto.copy(family_id = activeFamilyId))
            true
        }.getOrDefault(false)
    }

    // --- 7. Video Call Logs (family_call_logs) ---

    suspend fun fetchRecentCallLogs(limit: Long = 20L): List<SupabaseCallLogDto> =
        withContext(Dispatchers.IO) {
            val client = supabaseClient ?: return@withContext emptyList()
            runCatching {
                client.from(TABLE_CALL_LOGS).select {
                    filter { eq("family_id", activeFamilyId) }
                    order(column = "started_at_ms", order = Order.DESCENDING)
                    limit(limit)
                }.decodeList<SupabaseCallLogDto>()
            }.getOrDefault(emptyList())
        }

    suspend fun insertCallLog(dto: SupabaseCallLogDto): Boolean = withContext(Dispatchers.IO) {
        val client = supabaseClient ?: return@withContext false
        runCatching {
            client.from(TABLE_CALL_LOGS).upsert(dto.copy(family_id = activeFamilyId))
            true
        }.getOrDefault(false)
    }

    // --- Safe Media Helpers ---

    private fun sanitizePathSegment(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(64).ifBlank { "item" }

    private fun compressImageUriToJpeg(
        context: Context,
        uriString: String,
        maxSidePx: Int,
        quality: Int
    ): ByteArray? = runCatching {
        val uri = Uri.parse(uriString)
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: File(uriString).takeIf { it.exists() }?.readBytes()
            ?: return@runCatching null
        val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
            ?: return@runCatching null
        val maxDim = maxOf(decoded.width, decoded.height).coerceAtLeast(1)
        val scaled = if (maxDim > maxSidePx) {
            val ratio = maxSidePx.toFloat() / maxDim.toFloat()
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * ratio).toInt().coerceAtLeast(1),
                (decoded.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else {
            decoded
        }
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
        if (scaled !== decoded) scaled.recycle()
        decoded.recycle()
        out.toByteArray()
    }.getOrNull()

    private fun readUriBytesBounded(
        context: Context,
        uriString: String,
        maxBytes: Long
    ): ByteArray? = runCatching {
        val uri = Uri.parse(uriString)
        val stream = context.contentResolver.openInputStream(uri) ?: return@runCatching null
        stream.use { input ->
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var total = 0L
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                total += read
                if (total > maxBytes) return@runCatching null
                out.write(buffer, 0, read)
            }
            out.toByteArray()
        }
    }.getOrNull()

    companion object {
        private const val MEDIA_BUCKET = "family-media"
        private const val RPC_VERIFY_LOGIN = "verify_family_login"
        private const val RPC_CREATE_FAMILY_UNIT = "create_family_unit"
        private const val RPC_LOOKUP_FAMILY_BY_INVITE = "lookup_family_by_invite_code"
        private const val RPC_VERIFY_FAMILY_MEMBER_PIN = "verify_family_member_pin"
        private const val RPC_ROTATE_INVITE_CODE = "rotate_family_invite_code"
        private const val RPC_UPSERT_FAMILY_MEMBER = "upsert_family_unit_member"
        private const val RPC_AUTHENTICATE_MEMBER = "authenticate_family_member"
        private const val RPC_VALIDATE_SESSION = "validate_family_session"
        private const val RPC_REVOKE_SESSION = "revoke_family_session"
        const val HEADER_FAMILY_SESSION = "x-family-session"
        private const val TABLE_PROFILES = "family_profiles"
        private const val TABLE_MESSAGES = "family_messages"
        private const val TABLE_XOXO = "xoxo_games"
        private const val TABLE_PRESENCE = "family_presence"
        private const val TABLE_PARENT_LOGS = "family_parent_logs"
        private const val TABLE_CALL_LOGS = "family_call_logs"
        private const val TABLE_LIVE_STATES = "family_live_states"
        private const val XOXO_MAIN_ID = "family_main"
        const val LIVE_GAME_STATE_THREAD_ID = "__live_game_state__"
        private const val LIVE_GAME_ID_PREFIX = "live_game_"
        const val LIVE_KEY_PLAY_HUB = "play_hub"
        const val LIVE_KEY_SNAP_ROPE = "snap_rope"
        const val LIVE_KEY_SKY_CATCH = "sky_catch"
        const val LIVE_KEY_ISLAND = "holy_moly_island"
        const val LIVE_KEY_HOLY_MOLY_MEMORY = "holy_moly_memory"
        const val LIVE_KEY_TREASURE_TRAIL = "treasure_trail"
        const val LIVE_KEY_SHOW_DISCOVER = "show_discover"

        private const val MAX_VOICE_BYTES = 8L * 1024L * 1024L
        private const val MAX_VIDEO_BYTES = 25L * 1024L * 1024L
    }
}
