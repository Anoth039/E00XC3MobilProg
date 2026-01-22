package com.example.todoapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [TaskEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        fun get(ctx: Context) =
            Room.databaseBuilder(ctx, AppDatabase::class.java, "todo.db")
                .allowMainThreadQueries()
                .build()
    }
}