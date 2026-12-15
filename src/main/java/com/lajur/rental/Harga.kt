package com.lajur.rental

import java.util.Locale

data class Rincian(val dasar: Int, val diskon: Int, val asuransi: Int, val antar: Int) {
    val total get() = dasar - diskon + asuransi + antar
}

object Harga {
    const val BIAYA_ANTAR = 50_000
    fun asuransiPerHari(mobil: Boolean) = if (mobil) 40_000 else 15_000

    fun hitung(tarif: Int, hari: Int, mobil: Boolean, asuransi: Boolean, antar: Boolean): Rincian {
        val dasar = tarif * hari
        val persen = when { hari >= 14 -> 15; hari >= 7 -> 10; else -> 0 }
        return Rincian(
            dasar, dasar * persen / 100,
            if (asuransi) asuransiPerHari(mobil) * hari else 0,
            if (antar) BIAYA_ANTAR else 0
        )
    }

    fun rupiah(v: Int) = "Rp " + String.format(Locale.US, "%,d", v).replace(',', '.')

    fun cekForm(nama: String, hp: String): String? = when {
        nama.trim().length < 3 -> "Nama minimal 3 huruf"
        !hp.matches(Regex("08\\d{8,11}")) -> "Nomor HP diawali 08, 10-13 angka"
        else -> null
    }
}
