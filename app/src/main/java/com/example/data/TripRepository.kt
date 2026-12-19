package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TripRepository(private val dao: TripDao) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val tripAdapter = moshi.adapter(Trip::class.java)
    private val tripListType = Types.newParameterizedType(List::class.java, Trip::class.java)
    private val tripListAdapter = moshi.adapter<List<Trip>>(tripListType)

    companion object {
        private const val KEY_ACTIVE_TRIP_ID = "active_trip_id"
    }

    val tripsFlow: Flow<List<Trip>> = dao.observeTrips().map { entities ->
        entities.mapNotNull { entity ->
            runCatching { tripAdapter.fromJson(entity.json) }.getOrNull()
        }
    }

    val activeTripIdFlow: Flow<String?> = dao.observeMeta(KEY_ACTIVE_TRIP_ID)

    suspend fun ensureSeeded() {
        val existing = dao.getTripsOnce()
        if (existing.isEmpty()) {
            val sample = SampleData.createSampleOsakaTrip()
            upsertTrip(sample, sortOrder = System.currentTimeMillis())
            setActiveTripId(sample.id)
        } else if (dao.getMetaOnce(KEY_ACTIVE_TRIP_ID) == null) {
            dao.setMeta(AppMetaEntity(KEY_ACTIVE_TRIP_ID, existing.first().id))
        }
    }

    suspend fun upsertTrip(trip: Trip, sortOrder: Long? = null) {
        val existingOrder = sortOrder ?: dao.getTripsOnce().firstOrNull { it.id == trip.id }?.sortOrder
            ?: System.currentTimeMillis()
        val normalized = if (trip.inviteCode.isBlank()) {
            trip.copy(inviteCode = FormatUtils.generateInviteCode())
        } else {
            trip
        }
        dao.upsertTrip(
            TripEntity(
                id = normalized.id,
                json = tripAdapter.toJson(normalized),
                sortOrder = existingOrder,
            ),
        )
    }

    suspend fun deleteTrip(tripId: String) {
        dao.deleteTrip(tripId)
    }

    suspend fun setActiveTripId(tripId: String) {
        dao.setMeta(AppMetaEntity(KEY_ACTIVE_TRIP_ID, tripId))
    }

    suspend fun exportAllToJson(): String {
        val current = dao.getTripsOnce().mapNotNull { entity ->
            runCatching { tripAdapter.fromJson(entity.json) }.getOrNull()
        }
        return tripListAdapter.indent("  ").toJson(current)
    }

    suspend fun importAllFromJson(rawJson: String): Result<Int> {
        return runCatching {
            val parsed = tripListAdapter.fromJson(rawJson)
                ?.filter { it.id.isNotBlank() && it.title.isNotBlank() }
                ?.map { trip ->
                    trip.copy(
                        inviteCode = trip.inviteCode.ifBlank { FormatUtils.generateInviteCode() },
                        members = trip.members.ifEmpty { listOf("나") },
                    )
                }
                ?: emptyList()
            require(parsed.isNotEmpty()) { "올바른 백업 파일이 아닙니다." }

            dao.clearTrips()
            val baseTime = System.currentTimeMillis()
            val entities = parsed.mapIndexed { index, trip ->
                TripEntity(
                    id = trip.id,
                    json = tripAdapter.toJson(trip),
                    sortOrder = baseTime - index,
                )
            }
            dao.upsertAll(entities)
            setActiveTripId(parsed.first().id)
            parsed.size
        }
    }
}
