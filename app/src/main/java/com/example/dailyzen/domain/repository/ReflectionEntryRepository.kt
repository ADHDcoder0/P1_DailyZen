package com.example.dailyzen.domain.repository

import com.example.dailyzen.domain.model.ReflectionEntry
import com.example.dailyzen.domain.model.ReflectionType
import kotlinx.coroutines.flow.Flow

interface ReflectionEntryRepository {
    fun observeAllReflections(): Flow<List<ReflectionEntry>>
    fun observeReflectionsForDate(date: String): Flow<List<ReflectionEntry>>
    fun observeReflectionsInRange(startDate: String, endDate: String): Flow<List<ReflectionEntry>>
    fun observeReflection(date: String, type: ReflectionType): Flow<ReflectionEntry?>
    suspend fun upsertReflection(entry: ReflectionEntry): Long
    suspend fun deleteReflection(reflectionId: Long)
}
