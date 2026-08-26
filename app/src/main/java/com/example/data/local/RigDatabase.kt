package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.RigEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [RigEntity::class], version = 1, exportSchema = false)
abstract class RigDatabase : RoomDatabase() {
    abstract fun rigDao(): RigDao

    companion object {
        @Volatile
        private var INSTANCE: RigDatabase? = null

        fun getDatabase(context: Context): RigDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RigDatabase::class.java,
                    "xmrig_miner_database.db"
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Seed default demo rig
                        CoroutineScope(Dispatchers.IO).launch {
                            getDatabase(context).rigDao().insertRig(
                                RigEntity(
                                    name = "Ryzen 9 7950X Rig (Demo)",
                                    host = "demo",
                                    port = 38080,
                                    bearerToken = "",
                                    isDemo = true,
                                    isDefault = true
                                )
                            )
                        }
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
