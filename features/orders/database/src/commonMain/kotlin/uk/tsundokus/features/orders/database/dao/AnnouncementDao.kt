package uk.tsundokus.features.orders.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import uk.tsundokus.features.orders.database.entities.AnnouncedVolumeEntity
import uk.tsundokus.features.orders.database.entities.AnnouncementCheckEntity

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announced_volumes")
    fun observeAll(): Flow<List<AnnouncedVolumeEntity>>

    @Query("SELECT * FROM announced_volumes WHERE seriesKey = :seriesKey")
    suspend fun volumesOf(seriesKey: String): List<AnnouncedVolumeEntity>

    @Query("SELECT COUNT(*) > 0 FROM announcement_checks WHERE seriesKey = :seriesKey")
    suspend fun wasChecked(seriesKey: String): Boolean

    @Query("DELETE FROM announced_volumes WHERE seriesKey = :seriesKey")
    suspend fun deleteVolumesOf(seriesKey: String)

    @Upsert
    suspend fun upsertVolumes(volumes: List<AnnouncedVolumeEntity>)

    @Upsert
    suspend fun upsertCheck(check: AnnouncementCheckEntity)

    @Transaction
    suspend fun replaceSeries(
        check: AnnouncementCheckEntity,
        volumes: List<AnnouncedVolumeEntity>,
    ) {
        deleteVolumesOf(check.seriesKey)
        upsertVolumes(volumes)
        upsertCheck(check)
    }

    @Query("DELETE FROM announced_volumes")
    suspend fun clearVolumes()

    @Query("DELETE FROM announcement_checks")
    suspend fun clearChecks()

    @Transaction
    suspend fun clear() {
        clearVolumes()
        clearChecks()
    }
}
