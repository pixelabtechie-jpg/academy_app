package com.academymanager.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.academymanager.data.local.dao.BatchDao
import com.academymanager.data.local.dao.FeeInvoiceDao
import com.academymanager.data.local.dao.StudentDao
import com.academymanager.data.local.entity.BatchEntity
import com.academymanager.data.local.entity.FeeInvoiceEntity
import com.academymanager.data.local.entity.StudentEntity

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
