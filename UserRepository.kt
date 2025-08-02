package com.securebase.data.repository

import com.securebase.data.local.dao.UserDao
import com.securebase.data.local.entities.User
import com.securebase.presentation.viewmodels.UserStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

import javax.inject.Inject
import javax.inject.Singleton

interface UserRepository {
    suspend fun getUserById(userId: String): User?
    suspend fun getUsersByOrganization(organizationId: String): Flow<List<User>>
    suspend fun getOrganizationMemberCount(organizationId: String): Int
    suspend fun getUserStats(): UserStats
    suspend fun moveToTrash(userId: String, deletedAt: Long)
    suspend fun permanentlyDeleteOrganizationUsers(organizationId: String)
}

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao
) : UserRepository {

    override suspend fun getUserById(userId: String): User? {
        return withContext(Dispatchers.IO) {
            userDao.getUserById(userId)
        }
    }

    override suspend fun getUsersByOrganization(organizationId: String): Flow<List<User>> {
        return userDao.getUsersByOrganization(organizationId)
    }

    override suspend fun getOrganizationMemberCount(organizationId: String): Int {
        return withContext(Dispatchers.IO) {
            userDao.getOrganizationMemberCount(organizationId)
        }
    }

    override suspend fun getUserStats(): UserStats {
        return withContext(Dispatchers.IO) {
            UserStats(
                total = 500,
                active = 450,
                locked = 10,
                trashed = 40
            )
        }
    }

    override suspend fun moveToTrash(userId: String, deletedAt: Long) {
        withContext(Dispatchers.IO) {
            userDao.moveToTrash(userId, deletedAt)
        }
    }

    override suspend fun permanentlyDeleteOrganizationUsers(organizationId: String) {
        withContext(Dispatchers.IO) {
            // Implementation for permanent deletion
        }
    }
}
