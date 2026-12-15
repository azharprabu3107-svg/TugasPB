package com.lajur.rental

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "kendaraan")
data class Kendaraan(
    @PrimaryKey val id: Int, val nama: String, val jenis: String, val plat: String,
    val spesifikasi: String, val tarif: Int, val lokasi: String, val geo: String,
    val tersedia: Boolean = true
)

@Entity(tableName = "pesanan")
data class Pesanan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0, val kode: String, val kendaraanId: Int,
    val kendaraan: String, val plat: String, val penyewa: String, val hp: String, val hari: Int,
    val asuransi: Boolean, val antar: Boolean, val total: Int, val lokasi: String, val geo: String,
    val status: String = "AKTIF"
)

@Dao
interface LajurDao {
    @Query("SELECT * FROM kendaraan ORDER BY id") fun armada(): Flow<List<Kendaraan>>
    @Query("SELECT * FROM kendaraan WHERE id = :id") fun kendaraan(id: Int): Flow<Kendaraan?>
    @Query("SELECT * FROM pesanan ORDER BY id DESC") fun riwayat(): Flow<List<Pesanan>>
    @Query("SELECT * FROM pesanan WHERE id = :id") suspend fun pesanan(id: Long): Pesanan?
    @Query("SELECT COUNT(*) FROM kendaraan") suspend fun jumlah(): Int
    @Query("UPDATE pesanan SET status = :s WHERE id = :id") suspend fun ubahStatus(id: Long, s: String)
    @Query("UPDATE kendaraan SET tersedia = :t WHERE id = :id") suspend fun ubahTersedia(id: Int, t: Boolean)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun simpanArmada(data: List<Kendaraan>)
    @Insert suspend fun simpanPesanan(p: Pesanan): Long
}

@Database(entities = [Kendaraan::class, Pesanan::class], version = 1, exportSchema = false)
abstract class LajurDb : RoomDatabase() {
    abstract fun dao(): LajurDao

    companion object {
        @Volatile private var instans: LajurDb? = null
        fun get(c: Context): LajurDb = instans ?: synchronized(this) {
            instans ?: Room.databaseBuilder(c.applicationContext, LajurDb::class.java, "lajur.db")
                .build().also { instans = it }
        }
    }
}

object Seed {
    private const val GAMBIR = "geo:0,0?q=Stasiun+Gambir+Jakarta"
    private const val BLOKM = "geo:0,0?q=Terminal+Blok+M+Jakarta"
    val armada = listOf(
        Kendaraan(1, "Toyota Avanza", "MOBIL", "B 1284 LJR", "7 kursi · Manual · Bensin", 350_000, "Stasiun Gambir", GAMBIR),
        Kendaraan(2, "Honda Brio", "MOBIL", "B 2041 LJR", "5 kursi · Otomatis · Bensin", 300_000, "Terminal Blok M", BLOKM),
        Kendaraan(3, "Toyota Innova", "MOBIL", "B 1977 LJR", "7 kursi · Otomatis · Diesel", 550_000, "Stasiun Gambir", GAMBIR),
        Kendaraan(4, "Honda Vario 160", "MOTOR", "B 3310 LJR", "Matik · 2 helm", 90_000, "Terminal Blok M", BLOKM),
        Kendaraan(5, "Yamaha NMAX", "MOTOR", "B 4725 LJR", "Matik · 2 helm", 130_000, "Stasiun Gambir", GAMBIR),
        Kendaraan(6, "Honda PCX 160", "MOTOR", "B 5102 LJR", "Matik · 2 helm", 140_000, "Terminal Blok M", BLOKM, tersedia = false)
    )
}
