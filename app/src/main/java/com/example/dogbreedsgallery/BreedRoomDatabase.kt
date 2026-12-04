package com.example.dogbreedsgallery

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [BreedEntity::class], version = 1, exportSchema = false)
abstract class BreedRoomDatabase : RoomDatabase() {
    abstract fun breedDao(): BreedDao
}