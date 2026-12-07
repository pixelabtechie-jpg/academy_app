package com.academymanager.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.academymanager.app.data.local.dao.BatchDao
import com.academymanager.app.data.local.dao.FeeInvoiceDao
import com.academymanager.app.data.local.dao.StudentDao
import com.academymanager.app.data.local.entity.BatchEntity
import com.academymanager.app.data.local.entity.FeeInvoiceEntity
import com.academymanager.app.data.local.entity.StudentEntity

@Database(
    entities = [StudentEntity::class, BatchEntity::class, FeeInvoiceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AcademyDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    abstract fun batchDao(): BatchDao
    abstract fun feeInvoiceDao(): FeeInvoiceDao

    companion object {
        const val DATABASE_NAME = "academy_database"
    }
}
