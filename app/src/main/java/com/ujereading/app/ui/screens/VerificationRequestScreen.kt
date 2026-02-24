package com.ujereading.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.VerificationViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificationRequestScreen(
    navController: NavController,
    viewModel: VerificationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    var selectedType by remember { mutableStateOf<String?>(null) }
    var institution by remember { mutableStateOf("") }
    var background by remember { mutableStateOf("") }
    var specialty by remember { mutableStateOf("") }
    var showSuccessDialog by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collect {
            snackbarHostState.showSnackbar(it)
        }
    }
    
    LaunchedEffect(uiState) {
        if (uiState is VerificationUiState.Success) {
            showSuccessDialog = true
        }
    }
    
    // Success Dialog
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            title = null,
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 16.dp)
                ) {
                    // Success animation placeholder
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(40.dp))
                            .background(Color(0xFF22C55E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "🎉 Pengajuan Berhasil!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = TextMain,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Terima kasih telah mendaftar sebagai penulis. Pengajuan Anda akan direview oleh admin dalam 1-3 hari kerja.",
                        fontSize = 14.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Anda akan mendapat notifikasi setelah pengajuan disetujui.",
                        fontSize = 13.sp,
                        color = PrimaryOrange,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        navController.navigate("create") {
                            popUpTo("verification_request") { inclusive = true }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Lanjut ke Dashboard Kreator", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Daftar Menjadi Penulis", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Header Info
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = PrimaryOrange,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Menjadi Penulis Terverifikasi",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Hanya ustadz dan santri terverifikasi yang dapat menulis dan mempublikasikan konten di platform ini. Hal ini untuk menjaga kualitas dan kemurnian konten sesuai manhaj salafus shalih.",
                        fontSize = 13.sp,
                        color = TextMuted,
                        lineHeight = 20.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Type Selection
            Text("Pilih Kategori", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TypeCard(
                    icon = Icons.Outlined.School,
                    title = "Santri",
                    description = "Pelajar/mahasiswa pesantren atau lembaga Islam",
                    selected = selectedType == "santri",
                    onClick = { selectedType = "santri" },
                    modifier = Modifier.weight(1f)
                )
                TypeCard(
                    icon = Icons.Outlined.Person,
                    title = "Ustadz",
                    description = "Pengajar/guru di pesantren atau lembaga Islam",
                    selected = selectedType == "ustadz",
                    onClick = { selectedType = "ustadz" },
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Institution Field
            Text("Nama Pesantren/Lembaga *", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = institution,
                onValueChange = { institution = it },
                placeholder = { Text("Contoh: Pondok Pesantren Darussalam") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryOrange,
                    cursorColor = PrimaryOrange
                ),
                shape = RoundedCornerShape(12.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Background Field
            Text("Latar Belakang/Alasan *", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = background,
                onValueChange = { background = it },
                placeholder = { Text("Ceritakan latar belakang Anda dan motivasi menulis...") },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryOrange,
                    cursorColor = PrimaryOrange
                ),
                shape = RoundedCornerShape(12.dp),
                maxLines = 5
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Specialty Field (Optional) - Dropdown
            Text("Spesialisasi (Opsional)", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            
            val specialtyOptions = listOf(
                "" to "Pilih Spesialisasi (Opsional)",
                "Keagamaan" to "Keagamaan",
                "Pendidikan" to "Pendidikan", 
                "Best Practice Guru" to "Best Practice Guru",
                "Antologi" to "Antologi",
                "Kisah Inspiratif" to "Kisah Inspiratif",
                "Sejarah" to "Sejarah",
                "Bahasa & Sastra" to "Bahasa & Sastra",
                "Umum" to "Umum"
            )
            var specialtyExpanded by remember { mutableStateOf(false) }
            
            ExposedDropdownMenuBox(
                expanded = specialtyExpanded,
                onExpandedChange = { specialtyExpanded = !specialtyExpanded }
            ) {
                OutlinedTextField(
                    value = if (specialty.isEmpty()) "Pilih Spesialisasi (Opsional)" else specialty,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = specialtyExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryOrange,
                        cursorColor = PrimaryOrange
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = specialtyExpanded,
                    onDismissRequest = { specialtyExpanded = false }
                ) {
                    specialtyOptions.forEach { (value, label) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                specialty = value
                                specialtyExpanded = false
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Info Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F9FF)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Outlined.Info,
                        contentDescription = null,
                        tint = Color(0xFF0284C7),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Pengajuan akan direview oleh admin dalam 1-3 hari kerja. Anda akan mendapat notifikasi setelah pengajuan disetujui.",
                        fontSize = 12.sp,
                        color = Color(0xFF0369A1),
                        lineHeight = 18.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Submit Button
            val canSubmit = selectedType != null && institution.isNotBlank() && background.length >= 20
            
            Button(
                onClick = {
                    viewModel.submitVerification(
                        creatorType = selectedType!!,
                        institution = institution,
                        background = background,
                        specialty = specialty.ifBlank { null }
                    )
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = canSubmit && uiState !is VerificationUiState.Loading,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (uiState is VerificationUiState.Loading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Kirim Pengajuan", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
            
            if (!canSubmit && selectedType != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    if (institution.isBlank()) "* Nama pesantren/lembaga wajib diisi"
                    else if (background.length < 20) "* Latar belakang minimal 20 karakter"
                    else "",
                    color = Color(0xFFDC2626),
                    fontSize = 12.sp
                )
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun TypeCard(
    icon: ImageVector,
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) PrimaryOrange else Color.LightGray,
                shape = RoundedCornerShape(16.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) PrimaryOrange.copy(alpha = 0.1f) else Color.White
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) PrimaryOrange else Color(0xFFF5F5F5)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (selected) Color.White else TextMuted,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (selected) PrimaryOrange else TextMain
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                description,
                fontSize = 11.sp,
                color = TextMuted,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

// ViewModel and State
sealed class VerificationUiState {
    object Idle : VerificationUiState()
    object Loading : VerificationUiState()
    object Success : VerificationUiState()
    data class Error(val message: String) : VerificationUiState()
}
