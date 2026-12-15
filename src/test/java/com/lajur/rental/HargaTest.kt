package com.lajur.rental

import org.junit.Assert.*
import org.junit.Test

class HargaTest {
    @Test fun tanpaDiskon() = assertEquals(2_100_000, Harga.hitung(350_000, 6, true, false, false).total)
    @Test fun diskonSepuluhPersenMulaiTujuhHari() = assertEquals(2_205_000, Harga.hitung(350_000, 7, true, false, false).total)
    @Test fun diskonLimaBelasPersenMulaiEmpatBelasHari() = assertEquals(4_165_000, Harga.hitung(350_000, 14, true, false, false).total)
    @Test fun asuransiMobilDihitungPerHari() = assertEquals(780_000, Harga.hitung(350_000, 2, true, true, false).total)
    @Test fun biayaAntarSekali() = assertEquals(140_000, Harga.hitung(90_000, 1, false, false, true).total)
    @Test fun validasiForm() {
        assertNotNull(Harga.cekForm("Bu", "081234567890"))
        assertNotNull(Harga.cekForm("Budi", "12345"))
        assertNull(Harga.cekForm("Budi", "081234567890"))
    }
}
