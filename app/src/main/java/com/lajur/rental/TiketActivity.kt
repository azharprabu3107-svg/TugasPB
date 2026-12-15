package com.lajur.rental

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class TiketActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getLongExtra("id", -1)
        val dao = LajurDb.get(this).dao()
        setContent {
            LajurTheme {
                var data by remember { mutableStateOf<Pesanan?>(null) }
                LaunchedEffect(Unit) { data = dao.pesanan(id) }
                data?.let { p ->
                    Tiket(p, bagikan = { bagikan(p) }, peta = { peta(p) }, ubah = { status ->
                        lifecycleScope.launch {
                            dao.ubahStatus(p.id, status)
                            dao.ubahTersedia(p.kendaraanId, true)
                            Log.d("Lajur", "Pesanan ${p.kode} -> $status")
                            data = dao.pesanan(id)
                        }
                    })
                }
            }
        }
    }

    private fun bagikan(p: Pesanan) {
        val kirim = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(
            Intent.EXTRA_TEXT, "Pesanan ${p.kode}: ${p.kendaraan} (${p.plat}), ${p.hari} hari, ${Harga.rupiah(p.total)}"
        )
        startActivity(Intent.createChooser(kirim, "Bagikan tiket"))
    }

    private fun peta(p: Pesanan) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(p.geo)))
        } catch (e: ActivityNotFoundException) {
            Log.e("Lajur", "Tidak ada aplikasi peta", e)
            Toast.makeText(this, "Pasang aplikasi peta dulu", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun Tiket(p: Pesanan, bagikan: () -> Unit, peta: () -> Unit, ubah: (String) -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Kertas).verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("TIKET SEWA", fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = Color.Gray)
        Text(p.kode, Modifier.testTag("kode"), fontSize = 36.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
        Text(p.kendaraan, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Plat(p.plat)
        Text("Penyewa: ${p.penyewa} (${p.hp})\nLama sewa: ${p.hari} hari\nAmbil di: ${p.lokasi}\nStatus: ${p.status}")
        Text(Harga.rupiah(p.total), fontSize = 28.sp, fontWeight = FontWeight.Black)
        Button(onClick = bagikan, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Marka, contentColor = Ink)) { Text("Bagikan tiket") }
        OutlinedButton(onClick = peta, modifier = Modifier.fillMaxWidth()) { Text("Lihat lokasi") }
        if (p.status == "AKTIF") {
            OutlinedButton(onClick = { ubah("SELESAI") }, modifier = Modifier.fillMaxWidth()) { Text("Selesaikan sewa") }
            OutlinedButton(onClick = { ubah("BATAL") }, modifier = Modifier.fillMaxWidth()) { Text("Batalkan pesanan") }
        }
    }
}
