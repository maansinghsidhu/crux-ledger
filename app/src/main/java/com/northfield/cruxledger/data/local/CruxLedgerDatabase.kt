package com.northfield.cruxledger.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import com.northfield.cruxledger.domain.model.BetaMarker
import com.northfield.cruxledger.domain.model.BetaMarkupSheet
import com.northfield.cruxledger.domain.model.ClimbDiscipline
import com.northfield.cruxledger.domain.model.ClimbTick
import com.northfield.cruxledger.domain.model.HangProtocol
import com.northfield.cruxledger.domain.model.HangboardPresets
import com.northfield.cruxledger.domain.model.SendStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json

@Entity(tableName = "climb_ticks")
data class ClimbTickEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val routeName: String,
    val cragOrGym: String,
    val discipline: String,
    val canonicalRank: Int,
    val sendStyle: String,
    val attempts: Int,
    val notes: String,
    val loggedAtEpochMs: Long,
)

@Entity(tableName = "hang_protocols")
data class HangProtocolEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val hangSeconds: Int,
    val restSeconds: Int,
    val repsPerSet: Int,
    val sets: Int,
    val setRestSeconds: Int,
    val prepSeconds: Int,
    val edgeDepthMm: Int,
    val addedWeightKg: Float,
    val isPreset: Boolean,
)

@Entity(tableName = "beta_markups")
data class BetaMarkupEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val photoUri: String,
    val markersJson: String,
    val aiAnalysisSummary: String,
    val updatedAtEpochMs: Long,
)

@Dao
interface ClimbTickDao {
    @Query("SELECT * FROM climb_ticks ORDER BY loggedAtEpochMs DESC")
    fun observeAll(): Flow<List<ClimbTickEntity>>

    @Query("SELECT * FROM climb_ticks ORDER BY loggedAtEpochMs DESC")
    suspend fun getAllSnapshot(): List<ClimbTickEntity>

    @Upsert
    suspend fun upsert(entity: ClimbTickEntity): Long

    @Upsert
    suspend fun upsertAll(entities: List<ClimbTickEntity>)

    @Query("DELETE FROM climb_ticks WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface HangProtocolDao {
    @Query("SELECT * FROM hang_protocols ORDER BY isPreset DESC, id ASC")
    fun observeAll(): Flow<List<HangProtocolEntity>>

    @Query("SELECT COUNT(*) FROM hang_protocols")
    suspend fun count(): Int

    @Upsert
    suspend fun upsert(entity: HangProtocolEntity): Long

    @Upsert
    suspend fun upsertAll(entities: List<HangProtocolEntity>)
}

@Dao
interface BetaMarkupDao {
    @Query("SELECT * FROM beta_markups ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<BetaMarkupEntity>>

    @Query("SELECT * FROM beta_markups ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllSnapshot(): List<BetaMarkupEntity>

    @Upsert
    suspend fun upsert(entity: BetaMarkupEntity): Long

    @Upsert
    suspend fun upsertAll(entities: List<BetaMarkupEntity>)

    @Query("DELETE FROM beta_markups WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Database(
    entities = [
        ClimbTickEntity::class,
        HangProtocolEntity::class,
        BetaMarkupEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class CruxLedgerDatabase : RoomDatabase() {
    abstract fun climbTickDao(): ClimbTickDao
    abstract fun hangProtocolDao(): HangProtocolDao
    abstract fun betaMarkupDao(): BetaMarkupDao

    companion object {
        @Volatile
        private var instance: CruxLedgerDatabase? = null

        fun getInstance(context: Context): CruxLedgerDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CruxLedgerDatabase::class.java,
                    "crux_ledger.db",
                ).build().also { instance = it }
            }

        suspend fun ensurePresetsSeeded(db: CruxLedgerDatabase) {
            val dao = db.hangProtocolDao()
            if (dao.count() == 0) {
                dao.upsertAll(HangboardPresets.defaultProtocols.map { it.toEntity() })
            }
        }
    }
}

private val markerJson = Json { ignoreUnknownKeys = true }

fun ClimbTickEntity.toDomain(): ClimbTick = ClimbTick(
    id = id,
    routeName = routeName,
    cragOrGym = cragOrGym,
    discipline = runCatching { ClimbDiscipline.valueOf(discipline) }
        .getOrDefault(ClimbDiscipline.BOULDER),
    canonicalRank = canonicalRank,
    sendStyle = runCatching { SendStyle.valueOf(sendStyle) }
        .getOrDefault(SendStyle.REDPOINT),
    attempts = attempts,
    notes = notes,
    loggedAtEpochMs = loggedAtEpochMs,
)

fun ClimbTick.toEntity(): ClimbTickEntity = ClimbTickEntity(
    id = id,
    routeName = routeName,
    cragOrGym = cragOrGym,
    discipline = discipline.name,
    canonicalRank = canonicalRank,
    sendStyle = sendStyle.name,
    attempts = attempts,
    notes = notes,
    loggedAtEpochMs = loggedAtEpochMs,
)

fun HangProtocolEntity.toDomain(): HangProtocol = HangProtocol(
    id = id,
    name = name,
    hangSeconds = hangSeconds,
    restSeconds = restSeconds,
    repsPerSet = repsPerSet,
    sets = sets,
    setRestSeconds = setRestSeconds,
    prepSeconds = prepSeconds,
    edgeDepthMm = edgeDepthMm,
    addedWeightKg = addedWeightKg,
    isPreset = isPreset,
)

fun HangProtocol.toEntity(): HangProtocolEntity = HangProtocolEntity(
    id = id,
    name = name,
    hangSeconds = hangSeconds,
    restSeconds = restSeconds,
    repsPerSet = repsPerSet,
    sets = sets,
    setRestSeconds = setRestSeconds,
    prepSeconds = prepSeconds,
    edgeDepthMm = edgeDepthMm,
    addedWeightKg = addedWeightKg,
    isPreset = isPreset,
)

fun BetaMarkupEntity.toDomain(): BetaMarkupSheet {
    val decodedMarkers = runCatching {
        markerJson.decodeFromString<List<BetaMarker>>(markersJson)
    }.getOrDefault(emptyList())
    return BetaMarkupSheet(
        id = id,
        title = title,
        photoUri = photoUri,
        markers = decodedMarkers,
        aiAnalysisSummary = aiAnalysisSummary,
        updatedAtEpochMs = updatedAtEpochMs,
    )
}

fun BetaMarkupSheet.toEntity(): BetaMarkupEntity = BetaMarkupEntity(
    id = id,
    title = title,
    photoUri = photoUri,
    markersJson = markerJson.encodeToString(markers),
    aiAnalysisSummary = aiAnalysisSummary,
    updatedAtEpochMs = updatedAtEpochMs,
)
