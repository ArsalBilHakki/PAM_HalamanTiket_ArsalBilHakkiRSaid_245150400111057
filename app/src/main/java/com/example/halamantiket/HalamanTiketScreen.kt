package com.example.halamantiket

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// warna yang dipakai di halaman
val BiruUtama = Color(0xFF1E5BC6)
val LatarHalaman = Color(0xFFF3F6FA)
val HijauTotal = Color(0xFF1B7A3A)
val AbuKotak = Color(0xFFEAF0F8)

// daftar status pemesanan yang mungkin tampil
const val STATUS_AWAL = "AWAL"
const val STATUS_KOSONG = "KOSONG"
const val STATUS_PROSES = "PROSES"
const val STATUS_BERHASIL = "BERHASIL"

// mengubah angka menjadi format rupiah, contoh 75000 -> Rp75.000
fun formatRupiah(nilai: Long): String {
    val angka = String.format("%,d", nilai).replace(",", ".")
    return "Rp$angka"
}

// composable induk (parent): semua state disimpan di sini (state hoisting)
@Composable
fun HalamanTiketScreen() {
    // 1. harga tiket, 2. jumlah tiket, 3. nama pembeli
    var hargaTiket by rememberSaveable { mutableLongStateOf(25000L) }
    var jumlahTiket by rememberSaveable { mutableIntStateOf(1) }
    var namaPembeli by rememberSaveable { mutableStateOf("") }

    // status pemesanan dan penanda tombol Pesan Tiket ditekan
    var status by rememberSaveable { mutableStateOf(STATUS_AWAL) }
    var nomorPesanan by rememberSaveable { mutableIntStateOf(0) }
    var pesananTerakhir by rememberSaveable { mutableIntStateOf(0) }

    val totalBayar = hargaTiket * jumlahTiket

    // LaunchedEffect 1: berjalan setiap kali tombol Pesan Tiket ditekan
    LaunchedEffect(nomorPesanan) {
        // cegah proses ulang ketika layar diputar
        if (nomorPesanan == pesananTerakhir) return@LaunchedEffect
        pesananTerakhir = nomorPesanan
        status = if (namaPembeli.isBlank()) STATUS_KOSONG else STATUS_PROSES
    }

    // LaunchedEffect 2: ketika status menjadi PROSES, tunggu 5 detik lalu berhasil
    LaunchedEffect(status) {
        if (status == STATUS_PROSES) {
            delay(5000)
            status = STATUS_BERHASIL
        }
    }

    // LaunchedEffect 3: peringatan nama kosong hilang setelah nama diisi
    LaunchedEffect(namaPembeli) {
        if (status == STATUS_KOSONG && namaPembeli.isNotBlank()) {
            status = STATUS_AWAL
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LatarHalaman)
            .verticalScroll(rememberScrollState())
            .imePadding()
    ) {
        HeaderTiket()

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // state dikirim ke bawah, event dikirim ke atas lewat lambda
            NamaPembeliCard(
                nama = namaPembeli,
                onNamaBerubah = { namaPembeli = it },
                aktif = status != STATUS_PROSES
            )
            HargaTiketCard(harga = hargaTiket)
            JumlahTiketCard(
                jumlah = jumlahTiket,
                onKurang = { if (jumlahTiket > 1) jumlahTiket-- },
                onTambah = { jumlahTiket++ },
                aktif = status != STATUS_PROSES
            )
            TotalBayarCard(total = totalBayar)
            PesanButton(
                aktif = status != STATUS_PROSES,
                onPesan = { nomorPesanan++ }
            )
            StatusCard(
                status = status,
                nama = namaPembeli,
                jumlah = jumlahTiket,
                total = totalBayar
            )
        }
    }
}

// bagian atas berwarna biru berisi ikon dan judul
@Composable
fun HeaderTiket() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BiruUtama)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.ConfirmationNumber,
            contentDescription = "Ikon tiket",
            tint = Color.White,
            modifier = Modifier
                .size(36.dp)
                .rotate(-45f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = "Halaman Tiket",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Pesan tiket dengan mudah!",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 14.sp
            )
        }
    }
}

// kartu putih yang dipakai ulang oleh setiap bagian
@Composable
fun KartuPutih(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            content()
        }
    }
}

// composable stateless: menerima nama dan event perubahan nama
@Composable
fun NamaPembeliCard(nama: String, onNamaBerubah: (String) -> Unit, aktif: Boolean) {
    KartuPutih {
        Text(text = "Nama Pembeli", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = nama,
            onValueChange = onNamaBerubah,
            enabled = aktif,
            singleLine = true,
            placeholder = { Text("Masukkan nama Anda") },
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BiruUtama),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun HargaTiketCard(harga: Long) {
    KartuPutih {
        Text(text = "Harga Tiket", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = formatRupiah(harga),
                color = BiruUtama,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "per tiket",
                color = Color.Gray,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
    }
}

// composable stateless: hanya menerima jumlah dan dua event
@Composable
fun JumlahTiketCard(jumlah: Int, onKurang: () -> Unit, onTambah: () -> Unit, aktif: Boolean) {
    KartuPutih {
        Text(text = "Jumlah Tiket", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TombolJumlah(Icons.Filled.Remove, "Kurangi tiket", aktif, onKurang)
            Text(text = "$jumlah", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            TombolJumlah(Icons.Filled.Add, "Tambah tiket", aktif, onTambah)
        }
    }
}

@Composable
fun TombolJumlah(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    deskripsi: String,
    aktif: Boolean,
    onClick: () -> Unit
) {
    FilledTonalIconButton(
        onClick = onClick,
        enabled = aktif,
        modifier = Modifier
            .width(72.dp)
            .height(46.dp),
        shape = RoundedCornerShape(12.dp),
        colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = AbuKotak)
    ) {
        Icon(imageVector = icon, contentDescription = deskripsi, tint = Color.Black)
    }
}

@Composable
fun TotalBayarCard(total: Long) {
    KartuPutih {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Total Bayar", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(
                text = formatRupiah(total),
                color = HijauTotal,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// tombol pesan nonaktif selama pesanan diproses
@Composable
fun PesanButton(aktif: Boolean, onPesan: () -> Unit) {
    Button(
        onClick = onPesan,
        enabled = aktif,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = BiruUtama)
    ) {
        Text(text = "Pesan Tiket", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

// kartu status: warna, ikon, dan pesan mengikuti nilai status
@Composable
fun StatusCard(status: String, nama: String, jumlah: Int, total: Long) {
    val latar: Color
    val warna: Color
    val pesan: String
    when (status) {
        STATUS_KOSONG -> {
            latar = Color(0xFFFDE8EA); warna = Color(0xFFC62828)
            pesan = "Nama masih kosong"
        }
        STATUS_PROSES -> {
            latar = Color(0xFFE3EEFD); warna = BiruUtama
            pesan = "Memproses pesanan........."
        }
        STATUS_BERHASIL -> {
            latar = Color(0xFFE6F4EA); warna = HijauTotal
            pesan = "Tiket telah dipesan"
        }
        else -> {
            latar = Color(0xFFEEF2F7); warna = Color.DarkGray
            pesan = "Silakan pesan tiket"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(latar)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                when (status) {
                    STATUS_PROSES -> CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = warna,
                        strokeWidth = 2.5.dp
                    )
                    STATUS_KOSONG -> Icon(Icons.Filled.Error, null, tint = warna)
                    STATUS_BERHASIL -> Icon(Icons.Filled.CheckCircle, null, tint = warna)
                    else -> Icon(Icons.Filled.Info, null, tint = warna)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color.Black)) {
                            append("Status : ")
                        }
                        withStyle(SpanStyle(color = warna)) { append(pesan) }
                    },
                    fontSize = 15.sp
                )
            }
            // ringkasan pesanan ditampilkan setelah tiket berhasil dipesan
            if (status == STATUS_BERHASIL) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$jumlah tiket atas nama $nama, total ${formatRupiah(total)}",
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun PreviewHalamanTiket() {
    HalamanTiketScreen()
}
