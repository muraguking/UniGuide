package com.jeff.eduguide.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.jeff.eduguide.data.programme.ProgrammeDao
import com.jeff.eduguide.data.programme.ProgrammeEntity

@Database(
    entities = [ProgrammeEntity::class],
    version = 1,
    exportSchema = false
)
abstract class UniGuideDatabase : RoomDatabase() {
    abstract fun programmeDao(): ProgrammeDao

    companion object {
        const val DATABASE_NAME = "uniguide_db"
    }
}
