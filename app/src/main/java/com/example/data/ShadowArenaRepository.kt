package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class ShadowArenaRepository(
    private val playerProfileDao: PlayerProfileDao,
    private val battleRecordDao: BattleRecordDao
) {
    val playerProfile: Flow<PlayerProfile?> = playerProfileDao.getPlayerProfile()
    val battleRecords: Flow<List<BattleRecord>> = battleRecordDao.getAllRecords()

    suspend fun initializeDefaultIfNeeded() {
        val current = playerProfileDao.getPlayerProfile().firstOrNull()
        if (current == null) {
            playerProfileDao.insertProfile(PlayerProfile())
        }
    }

    suspend fun updateProfile(profile: PlayerProfile) {
        playerProfileDao.insertProfile(profile)
    }

    suspend fun insertRecord(record: BattleRecord) {
        battleRecordDao.insertRecord(record)
    }

    suspend fun clearAllRecords() {
        battleRecordDao.clearHistory()
    }
}
