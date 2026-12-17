package com.example.dailyzen.domain.repository

import com.example.dailyzen.domain.model.AppPolicy
import kotlinx.coroutines.flow.Flow

interface AppPolicyRepository {
    fun observeAllPolicies(): Flow<List<AppPolicy>>
    fun observePoliciesForTag(tagId: Long): Flow<List<AppPolicy>>
    fun observeGlobalPolicies(): Flow<List<AppPolicy>>
    suspend fun upsertPolicy(policy: AppPolicy): Long
    suspend fun setBlocked(packageName: String, tagId: Long?, blocked: Boolean)
    suspend fun deletePolicy(policyId: Long)
}
