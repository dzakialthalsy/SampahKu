package com.example.sampahku.feature.jemput

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Tema visual fitur kemput sampah
 */

internal data class WarnaJemput(
    val gelap: Boolean,
    val latar: Color,
    val kartu: Color,
    val garis: Color,
    val teks: Color,
    val teksSekunder: Color,
    val aksenLatar: Color,
    val aksenIkon: Color,
    val tombol: Color,
    val onTombol: Color
)

internal val JemputTerang = WarnaJemput(
    gelap = false,
    latar = Color(0xFFF5F7F0),
    kartu = Color(0xFFFFFFFF),
    garis = Color(0xFFDFE7DB),
    teks = Color(0xFF172D23),
    teksSekunder = Color(0xFF52655A),
    aksenLatar = Color(0xFFE1F0F3),
    aksenIkon = Color(0xFF235C6D),
    tombol = Color(0xFF10392B),
    onTombol = Color(0xFFF5FFF7)
)

internal val JemputGelap = WarnaJemput(
    gelap = true,
    latar = Color(0xFF121D18),
    kartu = Color(0xFF1C2B23),
    garis = Color(0xFF38493E),
    teks = Color(0xFFEEF5ED),
    teksSekunder = Color(0xFFB8C8BE),
    aksenLatar = Color(0xFF1F3A42),
    aksenIkon = Color(0xFFA6D6E3),
    tombol = Color(0xFFCAE7CF),
    onTombol = Color(0xFF10392B)
)

internal val HijauHutanJemput = Color(0xFF10392B)
internal val HijauHeroJemput = Color(0xFF1C543D)
internal val TeksHeroJemput = Color(0xFFF5FFF7)
internal val MintHeroJemput = Color(0xFFCAE7CF)

internal val LebarKontenJemput = 640.dp

internal val BentukKartuJemput = RoundedCornerShape(19.dp)
internal val BentukHeroJemput = RoundedCornerShape(26.dp)
internal val BentukTombolJemput = RoundedCornerShape(16.dp)

@Composable
internal fun warnaJemput(): WarnaJemput =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) JemputGelap else JemputTerang

internal data class WarnaStatusJemput(val latar: Color, val teks: Color)

internal fun warnaStatusJemput(status: String, gelap: Boolean): WarnaStatusJemput = when (status) {
    "Menunggu" -> if (gelap) WarnaStatusJemput(Color(0xFF45331F), Color(0xFFF3C99B))
    else WarnaStatusJemput(Color(0xFFF9EBD8), Color(0xFF8A4B27))

    "Dijadwalkan" -> if (gelap) WarnaStatusJemput(Color(0xFF1F3A42), Color(0xFFA6D6E3))
    else WarnaStatusJemput(Color(0xFFE1F0F3), Color(0xFF235C6D))

    "Selesai" -> if (gelap) WarnaStatusJemput(Color(0xFF213D2B), Color(0xFFA9DBB2))
    else WarnaStatusJemput(Color(0xFFDDF0DE), Color(0xFF205B3B))

    "Dibatalkan" -> if (gelap) WarnaStatusJemput(Color(0xFF472521), Color(0xFFF2B8AF))
    else WarnaStatusJemput(Color(0xFFF8E1DD), Color(0xFF9A3A2E))

    else -> if (gelap) WarnaStatusJemput(Color(0xFF2B3830), Color(0xFFB8C8BE))
    else WarnaStatusJemput(Color(0xFFECEFE9), Color(0xFF52655A))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TopBarJemput(judul: String, onKembali: () -> Unit, warna: WarnaJemput) {
    TopAppBar(
        title = {
            Text(text = judul, fontWeight = FontWeight.Bold)
        },
        navigationIcon = {
            IconButton(onClick = onKembali) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = warna.latar,
            scrolledContainerColor = warna.latar,
            titleContentColor = warna.teks,
            navigationIconContentColor = warna.teks,
            actionIconContentColor = warna.teks
        )
    )
}

@Composable
internal fun TileIkonJemput(
    ikon: ImageVector,
    latar: Color,
    warnaIkon: Color,
    modifier: Modifier = Modifier,
    ukuran: Dp = 42.dp
) {
    Box(
        modifier = modifier
            .size(ukuran)
            .background(latar, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(ikon, contentDescription = null, tint = warnaIkon, modifier = Modifier.size(ukuran / 2 + 1.dp))
    }
}

@Composable
internal fun JudulBagianJemput(
    teks: String,
    warna: WarnaJemput,
    modifier: Modifier = Modifier,
    jumlah: Int? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = teks,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = warna.teks,
            modifier = Modifier.semantics { heading() }
        )
        if (jumlah != null) {
            Box(
                modifier = Modifier
                    .background(warna.aksenLatar, CircleShape)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = jumlah.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = warna.aksenIkon
                )
            }
        }
    }
}

@Composable
internal fun KartuBagianJemput(
    judul: String,
    ikon: ImageVector,
    warna: WarnaJemput,
    modifier: Modifier = Modifier,
    keterangan: String? = null,
    labelKanan: String? = null,
    isi: @Composable ColumnScope.() -> Unit
) {
    OutlinedCard(
        shape = BentukKartuJemput,
        border = BorderStroke(1.dp, warna.garis),
        colors = CardDefaults.outlinedCardColors(containerColor = warna.kartu, contentColor = warna.teks),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TileIkonJemput(ikon, warna.aksenLatar, warna.aksenIkon, ukuran = 38.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = judul,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = warna.teks,
                        modifier = Modifier.semantics { heading() }
                    )
                    if (keterangan != null) {
                        Text(
                            text = keterangan,
                            style = MaterialTheme.typography.bodySmall,
                            color = warna.teksSekunder,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
                if (labelKanan != null) {
                    Text(
                        text = labelKanan,
                        style = MaterialTheme.typography.labelMedium,
                        color = warna.teksSekunder
                    )
                }
            }
            Column(modifier = Modifier.padding(top = 14.dp), content = isi)
        }
    }
}