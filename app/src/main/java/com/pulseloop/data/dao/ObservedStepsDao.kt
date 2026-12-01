package com.pulseloop.data.dao

import androidx.room.*

/** Keeps schema 30 compatible with the earlier live-counter prototype; the history reader ignores this table. */
@Entity(tableName = "observed_steps")
data class ObservedSteps(
    @PrimaryKey val start: Long, val end: Long, val count: Int, val frozen: Boolean = false,
)
