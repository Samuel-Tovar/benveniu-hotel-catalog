
package com.example.hotelcatalog.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        HabitacionEntity::class,
        ReservaEntity::class,
        UsuarioEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class HotelDatabase : RoomDatabase() {

    abstract fun habitacionDao(): HabitacionDao
    abstract fun reservaDao(): ReservaDao
    abstract fun usuarioDao(): UsuarioDao

    companion object {

        @Volatile
        private var INSTANCE: HotelDatabase? = null

        fun obtenerDatabase(context: Context): HotelDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HotelDatabase::class.java,
                    "benveniu_hotel_db"
                ).addMigrations(object : androidx.room.migration.Migration(1, 2) {
                    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        db.execSQL("ALTER TABLE reservas ADD COLUMN usuarioId TEXT NOT NULL DEFAULT 'huesped1'")
                    }
                }, object : androidx.room.migration.Migration(2, 3) {
                    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        db.execSQL("ALTER TABLE reservas ADD COLUMN remotoId TEXT")
                    }
                }, object : androidx.room.migration.Migration(3, 4) {
                    override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS usuarios (id TEXT NOT NULL PRIMARY KEY, nombre TEXT NOT NULL, apellido TEXT NOT NULL, email TEXT NOT NULL, sal TEXT NOT NULL, hash TEXT NOT NULL)")
                        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_usuarios_email ON usuarios (email)")
                    }
                }).build()

                INSTANCE = instance
                instance
            }
        }
    }
}
