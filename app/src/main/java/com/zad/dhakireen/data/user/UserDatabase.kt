package com.zad.dhakireen.data.user

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** بيانات المستخدم المتغيرة فقط. المحتوى الثابت يبقى في assets ولا يُخزَّن هنا. */
@Database(
    entities = [CounterState::class, Favorite::class, LastRead::class, TasbeehSession::class],
    version = 1,
    exportSchema = false,
)
abstract class UserDatabase : RoomDatabase() {
    abstract fun counters(): CounterDao
    abstract fun favorites(): FavoriteDao
    abstract fun lastRead(): LastReadDao
    abstract fun tasbeeh(): TasbeehDao

    companion object {
        fun build(context: Context): UserDatabase =
            Room.databaseBuilder(context, UserDatabase::class.java, "user_data.db").build()
    }
}
