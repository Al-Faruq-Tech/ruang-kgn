package com.ujereading.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ujereading.app.R
import com.ujereading.app.ui.theme.*

@Composable
fun AboutKgnScreen(navController: NavController) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    Scaffold(
        containerColor = BackgroundHomeLight,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                GlassSurfaceLight,
                                BackgroundHomeLight
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back button
                Card(
                    modifier = Modifier
                        .size(44.dp)
                        .clickable { navController.popBackStack() },
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = GlassSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimaryCoffee)
                    }
                }

                Text(
                    "Tentang KGN",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryCoffee
                    )
                )
                
                // Placeholder for balance
                Spacer(modifier = Modifier.size(44.dp))
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo or Header Image if available, effectively using a placeholder or app icon for now
            // Considering "Komunitas Guru Ngopi", maybe a coffee icon or book icon?
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(PrimaryOrange.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                 Icon(
                    painter = painterResource(id = R.drawable.ic_coffee_bean), // Assuming this exists as seen in ProfileScreen
                    contentDescription = null,
                    tint = PrimaryOrange,
                    modifier = Modifier.size(50.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "Komunitas Guru Ngopi",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryCoffee),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                "Ngopi, Berdiskusi, Menyemai Literasi",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Content
            Text(
                "Komunitas Guru Ngopi (KGN) awalnya terbentuk dari kebiasaan para anggotanya \"ngopi\" di kantin Madrasah Aliyah Negeri (MAN) 1 Pekanbaru. Kegiatan ini bukan sekedar ngumpul-ngumpul biasa apalagi hura-hura, namun membicarakan juga hal-hal yang berkaitan dengan pendidikan.",
                style = MaterialTheme.typography.bodyLarge.copy(color = TextMain, lineHeight = 24.sp),
                textAlign = TextAlign.Justify
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                "Obrolan ini berlanjut dengan sebuah ide untuk menuliskan pemikiran masing-masing. Hasil tulisan kemudian dikumpulkan dalam sebuah naskah yang akhirnya dikirim ke penerbit untuk dibukukan.",
                style = MaterialTheme.typography.bodyLarge.copy(color = TextMain, lineHeight = 24.sp),
                textAlign = TextAlign.Justify
            )

            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                "Alhamdulillah terhitung semenjak bulan Juli 2019 sampai sekarang, KGN telah menerbitkan puluhan buku solo dan antologi. Ke depannya kami akan istiqomah untuk menerbitkan buku setiap bulannya.",
                style = MaterialTheme.typography.bodyLarge.copy(color = TextMain, lineHeight = 24.sp),
                textAlign = TextAlign.Justify
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Card(
                colors = CardDefaults.cardColors(containerColor = PrimaryOrange.copy(alpha = 0.05f)),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Gabung Bersama Kami",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryOrange)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Jika anda berprofesi sebagai pendidik, calon pendidik, tenaga kependidikan, atau anda memiliki kepedulian terhadap pendidikan, silahkan bergabung bersama Komunitas Guru Ngopi (KGN).",
                         style = MaterialTheme.typography.bodyMedium.copy(color = TextMain)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/groups/183126716122089/"))
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Gabung via Facebook", color = Color.White)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "Ikuti Kami",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryCoffee),
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            SocialItem(text = "@komunitasgurungopi")
            SocialItem(text = "@katalog_kgn")
            SocialItem(text = "@kgnpublishing")
            SocialItem(text = "@kgnbooks")
            
            Spacer(modifier = Modifier.height(24.dp))
             Text(
                "Jangan lupa cantumkan hashtag #kgn #komunitasgurungopi untuk setiap postingan yang berkaitan dengan KGN.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun SocialItem(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = PrimaryOrange,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium.copy(color = TextMain, fontWeight = FontWeight.Medium))
    }
}
