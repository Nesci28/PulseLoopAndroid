package com.pulseloop.ring

import java.time.Duration
import java.time.Instant
import java.time.ZoneId

/** B11 step history. A completed slot carries its own local half-hour, independent of receipt time. */
internal object CrpStoredSteps {
    fun decode(data: ByteArray, now: Instant, zone: ZoneId): List<RingDecodedEvent.ActivityBucket> {
        if (data.size != 97) return emptyList()
        val daysAgo = data[0].toInt() and 255
        if (daysAgo !in 0..1) return emptyList()
        val midnight = now.atZone(zone).toLocalDate().minusDays(daysAgo.toLong()).atStartOfDay()
        return (0 until 48).mapNotNull { slot ->
            val offset = 1 + 2 * slot
            val count = (data[offset].toInt() and 255) or ((data[offset + 1].toInt() and 255) shl 8)
            if (count !in 1..12_000) return@mapNotNull null
            val from = midnight.plusMinutes(30L * slot)
            val until = from.plusMinutes(30)
            // A device-local clock cannot distinguish the two copies of a repeated hour.
            val start = from.toInstant(zone.rules.getValidOffsets(from).singleOrNull() ?: return@mapNotNull null)
            val end = until.toInstant(zone.rules.getValidOffsets(until).singleOrNull() ?: return@mapNotNull null)
            if (end > now || Duration.between(start, end).toMinutes() != 30L) return@mapNotNull null
            RingDecodedEvent.ActivityBucket(start, count, 0, storedHalfHour = true)
        }
    }
}
