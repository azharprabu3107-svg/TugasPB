package com.lajur.rental

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PemesananUiTest {
    @get:Rule val rule = createComposeRule()

    private fun tampil() = rule.setContent { LajurTheme { Pemesanan(Seed.armada[0]) {} } }

    @Test fun tambahHariMengubahTotal() {
        tampil()
        rule.onNodeWithTag("tambah").performClick()
        rule.onNodeWithTag("hari").assertTextEquals("2 hari")
        rule.onNodeWithTag("total").assertTextEquals("Rp 700.000")
    }

    @Test fun formKosongMenampilkanGalat() {
        tampil()
        rule.onNodeWithTag("pesan").performScrollTo().performClick()
        rule.onNodeWithTag("galat").assertTextEquals("Nama minimal 3 huruf")
    }

    @Test fun kendaraanDisewaTidakBisaDipesan() {
        rule.setContent { LajurTheme { Pemesanan(Seed.armada[5]) {} } }
        rule.onNodeWithTag("pesan").assertIsNotEnabled()
    }
}
