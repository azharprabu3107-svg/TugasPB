package com.lajur.rental

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlin.random.Random

class DetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getIntExtra("id", -1)
        val dao = LajurDb.get(this).dao()
        setContent {
            LajurTheme {
                val kendaraan by dao.kendaraan(id).collectAsState(null)
                kendaraan?.let { v ->
                    Pemesanan(v) { pesanan ->
                        lifecycleScope.launch {
                            val pid = dao.simpanPesanan(pesanan)
                            dao.ubahTersedia(v.id, false)
                            Log.d("Lajur", "Pesanan ${pesanan.kode} dibuat, total ${pesanan.total}")
                            startActivity(Intent(this@DetailActivity, TiketActivity::class.java).putExtra("id", pid))
                            finish()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Pemesanan(k: Kendaraan, onPesan: (Pesanan) -> Unit) {
    var hari by rememberSaveable { mutableIntStateOf(1) }
    var asuransi by rememberSaveable { mutableStateOf(false) }
    var antar by rememberSaveable { mutableStateOf(false) }
    var nama by rememberSaveable { mutableStateOf("") }
    var hp by rememberSaveable { mutableStateOf("") }
    var galat by remember { mutableStateOf<String?>(null) }
    val mobil = k.jenis == "MOBIL"
    val r = Harga.hitung(k.tarif, hari, mobil, asuransi, antar)

    Column(
        Modifier.fillMaxSize().background(Kertas).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(k.nama, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Plat(k.plat)
        Text(k.spesifikasi + " · ambil di " + k.lokasi, color = Color.Gray)
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { if (hari > 1) hari-- }, modifier = Modifier.testTag("kurang")) { Text("−") }
            Text("$hari hari", Modifier.weight(1f).testTag("hari"), textAlign = TextAlign.Center, fontSize = 20.sp)
            OutlinedButton(onClick = { if (hari < 30) hari++ }, modifier = Modifier.testTag("tambah")) { Text("+") }
        }
        Pilihan("Asuransi (${Harga.rupiah(Harga.asuransiPerHari(mobil))} / hari)", asuransi) { asuransi = it }
        Pilihan("Antar ke lokasi (${Harga.rupiah(Harga.BIAYA_ANTAR)})", antar) { antar = it }
        OutlinedTextField(nama, { nama = it }, Modifier.fillMaxWidth(), label = { Text("Nama penyewa") }, singleLine = true)
        OutlinedTextField(hp, { hp = it }, Modifier.fillMaxWidth(), label = { Text("Nomor HP") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
        galat?.let { Text(it, color = Color(0xFFB3261E), modifier = Modifier.testTag("galat")) }
        if (r.diskon > 0) Text("Diskon sewa panjang: -${Harga.rupiah(r.diskon)}", color = Color(0xFF1B7F3B))
        Row {
            Text("Total", Modifier.weight(1f), fontSize = 18.sp)
            Text(Harga.rupiah(r.total), Modifier.testTag("total"), fontSize = 22.sp, fontWeight = FontWeight.Black)
        }
        Button(
            onClick = {
                galat = Harga.cekForm(nama, hp)
                if (galat == null) {
                    onPesan(Pesanan(
                        kode = "LJR-" + Random.nextInt(1000, 9999), kendaraanId = k.id, kendaraan = k.nama,
                        plat = k.plat, penyewa = nama.trim(), hp = hp, hari = hari, asuransi = asuransi,
                        antar = antar, total = r.total, lokasi = k.lokasi, geo = k.geo
                    ))
                }
            },
            enabled = k.tersedia,
            colors = ButtonDefaults.buttonColors(containerColor = Marka, contentColor = Ink),
            modifier = Modifier.fillMaxWidth().testTag("pesan")
        ) { Text(if (k.tersedia) "Buat pesanan" else "Sedang disewa") }
    }
}

@Composable
fun Pilihan(teks: String, aktif: Boolean, ubah: (Boolean) -> Unit) =
    Row(Modifier.fillMaxWidth().clickable { ubah(!aktif) }, verticalAlignment = Alignment.CenterVertically) {
        Checkbox(aktif, null)
        Text(teks)
    }
