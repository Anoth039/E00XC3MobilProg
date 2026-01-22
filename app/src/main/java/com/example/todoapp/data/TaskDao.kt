package com.example.todoapp.data

import androidx.room.*

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks ORDER BY timestamp DESC")
    fun getAll(): List<TaskEntity>

    @Query("""
    SELECT * FROM tasks 
    WHERE title LIKE '%' || :q || '%' 
       OR description LIKE '%' || :q || '%'
    ORDER BY isFinished ASC, timestamp DESC""")
    fun search(q: String): List<TaskEntity>

    @Insert
    fun insert(task: TaskEntity)

    @Update
    fun update(task: TaskEntity)

    @Delete
    fun delete(task: TaskEntity)
}