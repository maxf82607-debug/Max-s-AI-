package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "player_profile")
data class PlayerProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "MAX FIGHTERS",
    val className: String = "Shadow Shinobi",
    val level: Int = 1,
    val gold: Int = 1000,
    val highScore: Int = 0,
    val hpUpgradeLevel: Int = 1,
    val meleeUpgradeLevel: Int = 1,
    val rangedUpgradeLevel: Int = 1,
    val equippedGunId: String = "pistol",
    val purchasedGunIdsCsv: String = "pistol"
) {
    // Computed values based on upgrades
    val maxHp: Float
        get() = 100f + (hpUpgradeLevel - 1) * 15f

    val meleeDamage: Float
        get() = 12f + (meleeUpgradeLevel - 1) * 3f

    val rangedDamage: Float
        get() = 8f + (rangedUpgradeLevel - 1) * 2f
}

@Entity(tableName = "battle_records")
data class BattleRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val enemyName: String,
    val outcome: String, // "VICTORY" or "DEFEAT"
    val goldEarned: Int,
    val playerClass: String,
    val difficulty: String
)

@Dao
interface PlayerProfileDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun getPlayerProfile(): Flow<PlayerProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: PlayerProfile)

    @Update
    suspend fun updateProfile(profile: PlayerProfile)
}

@Dao
interface BattleRecordDao {
    @Query("SELECT * FROM battle_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<BattleRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: BattleRecord)

    @Query("DELETE FROM battle_records")
    suspend fun clearHistory()
}

@Database(entities = [PlayerProfile::class, BattleRecord::class], version = 2, exportSchema = false)
abstract class ShadowArenaDatabase : RoomDatabase() {
    abstract fun playerProfileDao(): PlayerProfileDao
    abstract fun battleRecordDao(): BattleRecordDao
}
