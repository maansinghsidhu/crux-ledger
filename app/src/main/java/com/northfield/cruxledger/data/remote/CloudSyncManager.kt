package com.northfield.cruxledger.data.remote

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.cruxledger.BuildConfig
import com.northfield.cruxledger.data.local.BetaMarkupEntity
import com.northfield.cruxledger.data.local.ClimbTickEntity
import com.northfield.cruxledger.data.local.CruxLedgerDatabase
import com.northfield.cruxledger.data.local.SettingsStore
import com.northfield.cruxledger.data.local.toDomain
import com.northfield.cruxledger.domain.model.CloudSyncState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class CloudSyncManager(
    private val context: Context,
    private val database: CruxLedgerDatabase,
    private val settingsStore: SettingsStore,
) {
    private val mutableState = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = mutableState.asStateFlow()

    fun refreshConfiguration() {
        val hasApp = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (!hasApp) {
            mutableState.value = CloudSyncState(
                isFirebaseConfigured = false,
                statusMessage = null,
            )
            return
        }
        val auth = configuredAuth()
        val user = auth?.currentUser
        mutableState.value = mutableState.value.copy(
            isFirebaseConfigured = auth != null,
            signedInEmail = user?.email,
            signedInUid = user?.uid,
        )
    }

    @SuppressLint("DiscouragedApi")
    suspend fun signInWithGoogle(activity: Activity): Boolean {
        val auth = configuredAuth() ?: run {
            mutableState.value = mutableState.value.copy(
                isFirebaseConfigured = false,
                statusMessage = "Cloud sync is disabled in this offline build.",
            )
            return false
        }
        val webClientResId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        val webClientId = if (webClientResId != 0) context.getString(webClientResId) else ""
        if (webClientId.isBlank()) {
            mutableState.value = mutableState.value.copy(
                statusMessage = "Google sign-in requires Play Firebase configuration.",
            )
            return false
        }
        return runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val user = authResult.user
            mutableState.value = mutableState.value.copy(
                isFirebaseConfigured = true,
                signedInEmail = user?.email,
                signedInUid = user?.uid,
                statusMessage = "Signed in as ${user?.email ?: "climber"}",
            )
            true
        }.getOrElse { err ->
            mutableState.value = mutableState.value.copy(
                statusMessage = err.localizedMessage ?: "Google sign-in unavailable",
            )
            false
        }
    }

    fun signOut() {
        configuredAuth()?.signOut()
        mutableState.value = mutableState.value.copy(
            signedInEmail = null,
            signedInUid = null,
            statusMessage = "Signed out of cloud sync",
        )
    }

    suspend fun syncNow(): Boolean {
        val auth = configuredAuth()
        val user = auth?.currentUser
        if (auth == null || user == null) {
            mutableState.value = mutableState.value.copy(
                statusMessage = "Sign in first to sync across devices.",
            )
            return false
        }
        mutableState.value = mutableState.value.copy(isSyncing = true, statusMessage = null)
        return runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
            val uid = user.uid
            val ticks = database.climbTickDao().getAllSnapshot()
            ticks.forEach { entity ->
                db.collection("users").document(uid)
                    .collection("records").document("climb_ticks")
                    .collection("items").document(entity.id.toString())
                    .set(tickToMap(entity))
                    .await()
            }
            val markups = database.betaMarkupDao().getAllSnapshot()
            markups.forEach { entity ->
                db.collection("users").document(uid)
                    .collection("records").document("beta_markups")
                    .collection("items").document(entity.id.toString())
                    .set(markupToMap(entity))
                    .await()
            }
            val now = System.currentTimeMillis()
            settingsStore.setLastSyncEpochMs(now)
            mutableState.value = mutableState.value.copy(
                isSyncing = false,
                lastSyncEpochMs = now,
                statusMessage = "Synced ${ticks.size} sends & ${markups.size} beta sheets",
            )
            true
        }.getOrElse { err ->
            mutableState.value = mutableState.value.copy(
                isSyncing = false,
                statusMessage = err.localizedMessage ?: "Sync paused offline",
            )
            false
        }
    }

    private fun configuredAuth(): FirebaseAuth? = runCatching {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }.getOrNull()

    private fun tickToMap(entity: ClimbTickEntity): Map<String, Any> = mapOf(
        "id" to entity.id,
        "routeName" to entity.routeName,
        "cragOrGym" to entity.cragOrGym,
        "discipline" to entity.discipline,
        "canonicalRank" to entity.canonicalRank,
        "sendStyle" to entity.sendStyle,
        "attempts" to entity.attempts,
        "notes" to entity.notes,
        "loggedAtEpochMs" to entity.loggedAtEpochMs,
    )

    private fun markupToMap(entity: BetaMarkupEntity): Map<String, Any> {
        val domain = entity.toDomain()
        return mapOf(
            "id" to entity.id,
            "title" to entity.title,
            "markerCount" to domain.markers.size,
            "markersJson" to entity.markersJson,
            "aiAnalysisSummary" to entity.aiAnalysisSummary,
            "updatedAtEpochMs" to entity.updatedAtEpochMs,
        )
    }
}
