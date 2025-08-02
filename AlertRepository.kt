package com.securebase.data.repository

import com.securebase.data.local.dao.AlertDao
import com.securebase.data.local.entities.Alert
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

interface AlertRepository {
    suspend fun insertAlert(alert: Alert): Long
    suspend fun getRecentGlobalAlerts(limit: Int): List<Alert>
}

@Singleton
class AlertRepositoryImpl @Inject constructor(
    private val alertDao: AlertDao
) : AlertRepository {

    override suspend fun insertAlert(alert: Alert): Long {
        return withContext(Dispatchers.IO) {
            alertDao.insertAlert(alert)
        }
    }

    override suspend fun getRecentGlobalAlerts(limit: Int): List<Alert> {
        return withContext(Dispatchers.IO) {
            // Mock implementation
            emptyList()
        }
    }
}
