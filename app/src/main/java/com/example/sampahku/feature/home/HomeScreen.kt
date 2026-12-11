package com.example.sampahku.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sampahku.feature.jemput.JemputRoute
import com.example.sampahku.feature.laporan.LaporanRoute
import com.example.sampahku.feature.profil.FotoProfil
import com.example.sampahku.feature.profil.Profil
import com.example.sampahku.feature.setoran.SetoranRoute
import com.example.sampahku.feature.tukarpoin.TukarPoinRoute
import com.example.sampahku.ui.theme.SampahKuTheme

private data class WarnaHome(
    val latar: Color,
    val kartu: Color,
    val garis: Color,
    val teks: Color,
    val teksSekunder: Color
)

private val HomeTerang = WarnaHome(
    latar = Color(0xFFF5F7F0),
    kartu = Color(0xFFFFFFFF),
    garis = Color(0xFFDFE7DB),
    teks = Color(0xFF172D23),
    teksSekunder = Color(0xFF52655A)
)

private val HomeGelap = WarnaHome(
    latar = Color(0xFF121D18),
    kartu = Color(0xFF1C2B23),
    garis = Color(0xFF38493E),
    teks = Color(0xFFEEF5ED),
    teksSekunder = Color(0xFFB8C8BE)
)

private val HijauHutan = Color(0xFF10392B)
private val HijauHero = Color(0xFF1C543D)
private val TeksHero = Color(0xFFF5FFF7)
private val MintHero = Color(0xFFCAE7CF)
private val LebarKonten = 640.dp

private data class AksenMenu(val latar: Color, val ikon: Color)

private data class MenuFitur(
    val judul: String,
    val deskripsi: String,
    val ikon: ImageVector,
    val route: Any,
    val aksen: AksenMenu
)

private val daftarMenu = listOf(
    MenuFitur(
        "Setor Sampah", "Catat setoran dan kumpulkan poin",
        Icons.Filled.Delete, SetoranRoute, AksenMenu(Color(0xFFDDF0DE), Color(0xFF205B3B))
    ),
    MenuFitur(
        "Lapor Sampah Liar", "Kirim foto tumpukan sampah",
        Icons.Filled.Place, LaporanRoute, AksenMenu(Color(0xFFF9EBD8), Color(0xFF8A4B27))
    ),
    MenuFitur(
        "Jemput Sampah", "Pesan jadwal penjemputan",
        Icons.Filled.DateRange, JemputRoute, AksenMenu(Color(0xFFE1F0F3), Color(0xFF235C6D))
    ),
    MenuFitur(
        "Tukar Poin", "Tukar poin dengan hadiah",
        Icons.Filled.ShoppingCart, TukarPoinRoute, AksenMenu(Color(0xFFF2E9D0), Color(0xFF70551C))
    )
)

@Composable
fun HomeScreen(
    onBukaFitur: (route: Any) -> Unit,
    onBukaProfil: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.muatProfil() }

    HomeContent(
        uiState = uiState,
        onBukaFitur = onBukaFitur,
        onBukaProfil = onBukaProfil
    )
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onBukaFitur: (route: Any) -> Unit,
    onBukaProfil: () -> Unit,
    warna: WarnaHome = if (isSystemInDarkTheme()) HomeGelap else HomeTerang
) {
    Scaffold(
        containerColor = warna.latar,
        topBar = { HeaderHome(uiState.profil, warna, onBukaProfil) }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val fontScale = LocalDensity.current.fontScale
            val satuKolom = maxWidth < 350.dp || fontScale >= 1.3f
            val ringkas = maxWidth < 380.dp

            Column(
                modifier = Modifier
                    .widthIn(max = LebarKonten)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp)
            ) {
                val nama = uiState.profil?.nama?.trim()?.takeIf { it.isNotEmpty() }
                    ?: "Sahabat Lingkungan"
                SapaanHome(nama, ringkas, tampilkanIlustrasi = fontScale < 1.5f)

                Spacer(Modifier.height(26.dp))
                Text(
                    text = "Layanan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = warna.teks,
                    modifier = Modifier.semantics { heading() }
                )
                Spacer(Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (satuKolom) {
                        daftarMenu.forEach { menu ->
                            KartuMenu(menu, warna, { onBukaFitur(menu.route) }, mendatar = true)
                        }
                    } else {
                        daftarMenu.chunked(2).forEach { baris ->
                            Row(
                                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                baris.forEach { menu ->
                                    KartuMenu(
                                        menu, warna, { onBukaFitur(menu.route) },
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                        ringkas = ringkas
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderHome(
    profil: Profil?,
    warna: WarnaHome,
    onBukaProfil: () -> Unit
) {
    Surface(color = warna.latar) {
        Box(
            modifier = Modifier.fillMaxWidth().statusBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.widthIn(max = LebarKonten).fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(38.dp).background(HijauHutan, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    IkonDaunHome(Modifier.size(22.dp))
                }
                Text(
                    text = "SampahKu",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                    color = warna.teks,
                    modifier = Modifier.padding(start = 10.dp).weight(1f)
                )
                IconButton(
                    onClick = onBukaProfil,
                    modifier = Modifier.size(48.dp).semantics { contentDescription = "Buka profil" }
                ) {
                    Box(
                        modifier = Modifier.size(42.dp).background(HijauHutan, CircleShape)
                            .clearAndSetSemantics {},
                        contentAlignment = Alignment.Center
                    ) {
                        MaterialTheme(
                            colorScheme = MaterialTheme.colorScheme.copy(
                                primaryContainer = MintHero,
                                onPrimaryContainer = HijauHutan
                            )
                        ) {
                            FotoProfil(
                                url = profil?.fotoUrl,
                                sedangMengunggah = false,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SapaanHome(nama: String, ringkas: Boolean, tampilkanIlustrasi: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 196.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(HijauHutan, HijauHero)))
            .padding(start = 22.dp, top = 22.dp, bottom = 22.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Halo,",
                style = MaterialTheme.typography.titleSmall,
                color = MintHero
            )
            Text(
                text = nama,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.65).sp,
                color = TeksHero,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Yuk, pilah dan tabung sampahmu hari ini.",
                style = MaterialTheme.typography.bodyMedium,
                color = MintHero,
                modifier = Modifier.widthIn(max = 260.dp).padding(top = 10.dp)
            )
        }
        if (tampilkanIlustrasi) {
            Spacer(Modifier.width(6.dp))
            IlustrasiDaunHome(Modifier.size(if (ringkas) 88.dp else 120.dp))
        }
    }
}

@Composable
private fun KartuMenu(
    menu: MenuFitur,
    warna: WarnaHome,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    mendatar: Boolean = false,
    ringkas: Boolean = false
) {
    OutlinedCard(
        onClick = onClick,
        shape = RoundedCornerShape(19.dp),
        border = BorderStroke(1.dp, warna.garis),
        colors = CardDefaults.outlinedCardColors(containerColor = warna.kartu),
        modifier = modifier.fillMaxWidth()
    ) {
        if (mendatar) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IkonMenu(menu)
                TeksMenu(menu, warna, Modifier.weight(1f))
                PanahMenu(warna)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(min = 151.dp).padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IkonMenu(menu)
                    PanahMenu(warna)
                }
                Spacer(Modifier.height(11.dp))
                TeksMenu(menu, warna, ringkas = ringkas)
            }
        }
    }
}

@Composable
private fun IkonMenu(menu: MenuFitur) {
    Box(
        modifier = Modifier.size(42.dp).background(menu.aksen.latar, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(menu.ikon, contentDescription = null, tint = menu.aksen.ikon, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun PanahMenu(warna: WarnaHome) {
    Icon(
        Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = warna.teksSekunder,
        modifier = Modifier.size(17.dp)
    )
}

@Composable
private fun TeksMenu(
    menu: MenuFitur,
    warna: WarnaHome,
    modifier: Modifier = Modifier,
    ringkas: Boolean = false
) {
    Column(modifier) {
        Text(
            text = menu.judul,
            style = if (ringkas) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = warna.teks
        )
        Text(
            text = menu.deskripsi,
            style = MaterialTheme.typography.bodySmall,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = warna.teksSekunder,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 840)
@Composable
private fun HomeContentPreview() {
    SampahKuTheme {
        HomeContent(
            uiState = HomeUiState(profil = Profil(id = "preview", nama = "Chawki Majid")),
            onBukaFitur = {},
            onBukaProfil = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 320, heightDp = 720)
@Composable
private fun HomeContentGelapPreview() {
    SampahKuTheme(darkTheme = true) {
        HomeContent(HomeUiState(), {}, {}, warna = HomeGelap)
    }
}
