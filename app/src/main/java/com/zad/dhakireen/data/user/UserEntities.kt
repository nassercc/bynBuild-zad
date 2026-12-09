package com.zad.dhakireen.data.user

import androidx.room.Entity
import androidx.room.PrimaryKey

/** عدّاد مستقل لكل ذكر، مفتاحه معرّف الذكر الأصلي (وليس موضعه). غياب الصف = لم يبدأ (remaining = target). */
@Entity(tableName = "counter_state")
data class CounterState(
    @PrimaryKey val itemId: String,
    val remaining: Int,
    val target: Int,
    val updatedAt: Long,
)

@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey val itemId: String,
    val addedAt: Long,
)

/** صف وحيد (id = 0) لآخر قراءة. */
@Entity(tableName = "last_read")
data class LastRead(
    @PrimaryKey val id: Int = 0,
    val file: String,
    val itemId: String?,
    val updatedAt: Long,
)

@Entity(tableName = "tasbeeh_sessions")
data class TasbeehSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceItemId: String?,   // الذكر المختار من المحتوى إن وُجد
    val count: Int,
    val goal: Int?,              // null = بلا هدف
    val startedAt: Long,
    val updatedAt: Long,
)
