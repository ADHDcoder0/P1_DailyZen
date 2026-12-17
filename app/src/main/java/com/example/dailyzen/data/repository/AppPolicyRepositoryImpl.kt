package com.example.dailyzen.data.repository

import com.example.dailyzen.core.database.dao.AppPolicyDao
import com.example.dailyzen.data.mapper.toDomain
import com.example.dailyzen.data.mapper.toEntity
import com.example.dailyzen.domain.model.AppPolicy
import com.example.dailyzen.domain.repository.AppPolicyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppPolicyRepositoryImpl @Inject constructor(
    private val appPolicyDao: AppPolicyDao
) : AppPolicyRepository {

    override fun observeAllPolicies(): Flow<List<AppPolicy>> =
        appPolicyDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observePoliciesForTag(tagId: Long): Flow<List<AppPolicy>> =
        appPolicyDao.observeForTag(tagId).map { list -> list.map { it.toDomain() } }

    override fun observeGlobalPolicies(): Flow<List<AppPolicy>> =
        appPolicyDao.observeGlobal().map { list -> list.map { it.toDomain() } }

    override suspend fun upsertPolicy(policy: AppPolicy): Long {
        val now = System.currentTimeMillis()
        if (policy.id == 0L) {
            val existing = appPolicyDao.findPolicy(policy.packageName, policy.tagId)
            if (existing != null) {
                appPolicyDao.update(
                    policy.copy(
                        id = existing.id,
                        createdAtMillis = existing.createdAtMillis,
                        updatedAtMillis = if (policy.updatedAtMillis == 0L) now else policy.updatedAtMillis
                    ).toEntity()
                )
                return existing.id
            }
            return appPolicyDao.insert(
                policy.copy(
                    createdAtMillis = if (policy.createdAtMillis == 0L) now else policy.createdAtMillis,
                    updatedAtMillis = if (policy.updatedAtMillis == 0L) now else policy.updatedAtMillis
                ).toEntity()
            )
        }
        appPolicyDao.update(
            policy.copy(
                updatedAtMillis = if (policy.updatedAtMillis == 0L) now else policy.updatedAtMillis
            ).toEntity()
        )
        return policy.id
    }

    override suspend fun setBlocked(packageName: String, tagId: Long?, blocked: Boolean) {
        appPolicyDao.setBlocked(
            packageName = packageName,
            tagId = tagId,
            blocked = blocked,
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    override suspend fun deletePolicy(policyId: Long) {
        appPolicyDao.deleteById(policyId)
    }
}
