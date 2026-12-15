package com.lajur.rental

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = LajurDb.get(this).dao()
        lifecycleScope.launch { if (dao.jumlah() == 0) dao.simpanArmada(Seed.armada) }
        setContent {
            LajurTheme {
                Beranda(
                    dao,
                    buka = { id ->
                        Log.d("Lajur", "Buka detail kendaraan $id")
                        startActivity(Intent(this, DetailActivity::class.java).putExtra("id", id))
                    },
                    tiket = { id -> startActivity(Intent(this, TiketActivity::class.java).putExtra("id", id)) }
                )
            }
        }
    }
}

@Composable
fun Beranda(dao: LajurDao, buka: (Int) -> Unit, tiket: (Long) -> Unit) {
    val armada by dao.armada().collectAsState(emptyList())
    val riwayat by dao.riwayat().collectAsState(emptyList())
    var tab by remember { mutableIntStateOf(0) }
    var cari by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Kertas,
        bottomBar = {
            NavigationBar {
                listOf("Armada", "Pesanan").forEachIndexed { i, t ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = {}, label = { Text(t) },
                        modifier = Modifier.testTag("tab$i"))
                }
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad)) {
            Judul()
            if (tab == 0) {
                OutlinedTextField(cari, { cari = it }, Modifier.fillMaxWidth().padding(16.dp, 16.dp, 16.dp, 0.dp),
                    placeholder = { Text("Cari nama atau pelat") }, singleLine = true)
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("" to "Semua", "MOBIL" to "Mobil", "MOTOR" to "Motor").forEach { (k, n) ->
                        FilterChip(selected = jenis == k, onClick = { jenis = k }, label = { Text(n) },
                            modifier = Modifier.testTag("filter$n"))
                    }
                }
                val tampil = armada.filter {
                    (jenis == "" || it.jenis == jenis) && (it.nama.contains(cari, true) || it.plat.contains(cari, true))
                }
                if (tampil.isEmpty()) Text("Tidak ada kendaraan yang cocok.", Modifier.padding(16.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    items(tampil, key = { it.id }) { k -> KartuKendaraan(k) { buka(k.id) } }
                }
            } else {
                if (riwayat.isEmpty()) Text("Belum ada pesanan. Pilih kendaraan di tab Armada.", Modifier.padding(16.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    items(riwayat, key = { it.id }) { p ->
                        Column(Modifier.fillMaxWidth().background(Color.White).clickable { tiket(p.id) }.padding(16.dp)) {
                            Text("${p.kendaraan} · ${p.hari} hari", fontWeight = FontWeight.Bold)
                            Text("${p.kode} · ${p.status}", color = Color.Gray)
                            Text(Harga.rupiah(p.total))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KartuKendaraan(k: Kendaraan, klik: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White).clickable(onClick = klik).padding(16.dp)) {
        Text(k.nama, fontSize = 22.sp, fontWeight = FontWeight.Black)
        Text(k.spesifikasi, color = Color.Gray)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Plat(k.plat)
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text(Harga.rupiah(k.tarif) + " / hari", fontWeight = FontWeight.Bold)
                Text(if (k.tersedia) "Tersedia" else "Sedang disewa",
                    color = if (k.tersedia) Color(0xFF1B7F3B) else Color(0xFFB3261E))
            }
        }
    }
}
