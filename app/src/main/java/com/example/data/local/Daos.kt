package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonnelDao {
    @Query("SELECT * FROM personnel ORDER BY id ASC")
    fun observeAll(): Flow<List<PersonnelEntity>>

    @Query("SELECT COUNT(*) FROM personnel")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PersonnelEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PersonnelEntity)

    @Update
    suspend fun update(item: PersonnelEntity)

    @Query("UPDATE personnel SET fullName = :newName, updatedAt = :ts WHERE id = :id")
    suspend fun updateName(id: Int, newName: String, ts: Long = System.currentTimeMillis())
}

@Dao
interface DriverDao {
    @Query("SELECT * FROM drivers ORDER BY fullName ASC")
    fun observeAll(): Flow<List<DriverEntity>>

    @Query("SELECT COUNT(*) FROM drivers")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DriverEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: DriverEntity)
}

@Dao
interface FleetTruckDao {
    @Query("SELECT * FROM fleet_trucks ORDER BY unitCode ASC")
    fun observeAll(): Flow<List<FleetTruckEntity>>

    @Query("SELECT COUNT(*) FROM fleet_trucks")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<FleetTruckEntity>)

    @Query("UPDATE fleet_trucks SET status = :status, locationNote = :note, updatedAt = :ts WHERE id = :id")
    suspend fun updateStatus(id: Int, status: String, note: String, ts: Long = System.currentTimeMillis())
}

@Dao
interface DispatchDao {
    @Query("SELECT * FROM dispatch_records ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<DispatchRecordEntity>>

    @Query("SELECT * FROM dispatch_records WHERE syncStatus != 'SYNCED'")
    suspend fun getUnsynced(): List<DispatchRecordEntity>

    @Query("SELECT COUNT(*) FROM dispatch_records")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: DispatchRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<DispatchRecordEntity>)

    @Update
    suspend fun update(item: DispatchRecordEntity)

    @Query("UPDATE dispatch_records SET syncStatus = 'SYNCED' WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<Int>)
}

@Dao
interface MaterialExitDao {
    @Query("SELECT * FROM material_exits ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<MaterialExitEntity>>

    @Query("SELECT * FROM material_exits WHERE syncStatus != 'SYNCED'")
    suspend fun getUnsynced(): List<MaterialExitEntity>

    @Query("SELECT COUNT(*) FROM material_exits")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: MaterialExitEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MaterialExitEntity>)

    @Update
    suspend fun update(item: MaterialExitEntity)

    @Query("UPDATE material_exits SET syncStatus = 'SYNCED' WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<Int>)
}

@Dao
interface SupplyReceiptDao {
    @Query("SELECT * FROM supply_receipts ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SupplyReceiptEntity>>

    @Query("SELECT COUNT(*) FROM supply_receipts")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: SupplyReceiptEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SupplyReceiptEntity>)

    @Query("UPDATE supply_receipts SET reconciliationStatus = :status WHERE id = :id")
    suspend fun updateReconciliation(id: Int, status: String)
}

@Dao
interface HumanHealthDao {
    @Query("SELECT * FROM human_health_records ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<HumanHealthRecordEntity>>

    @Query("SELECT COUNT(*) FROM human_health_records")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: HumanHealthRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<HumanHealthRecordEntity>)

    @Update
    suspend fun update(item: HumanHealthRecordEntity)
}

@Dao
interface CameraNodeDao {
    @Query("SELECT * FROM camera_nodes ORDER BY cameraCode ASC")
    fun observeAll(): Flow<List<CameraNodeEntity>>

    @Query("SELECT COUNT(*) FROM camera_nodes")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CameraNodeEntity>)

    @Update
    suspend fun update(item: CameraNodeEntity)
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM audit_logs ORDER BY id DESC LIMIT 1")
    suspend fun getLastEntry(): AuditLogEntity?

    @Query("SELECT * FROM audit_logs WHERE syncStatus != 'SYNCED' ORDER BY id ASC")
    suspend fun getUnsynced(): List<AuditLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: AuditLogEntity)

    @Query("UPDATE audit_logs SET syncStatus = 'SYNCED' WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<Int>)
}
