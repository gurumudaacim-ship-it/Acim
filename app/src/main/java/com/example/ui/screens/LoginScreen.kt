package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StudentEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.PangkalanLogo
import com.example.ui.components.ScoutDatePickerDialog
import com.example.ui.components.ScoutImage
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.CreamSurfaceVariant
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MaroonDark
import com.example.ui.theme.MaroonPrimary
import com.example.ui.theme.MaroonSoft
import com.example.ui.theme.PresentGreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ScoutBrown
import com.example.ui.theme.ScoutBrownSoft
import com.example.ui.theme.SickRed
import com.example.ui.theme.SickRedSoft
import com.example.util.Formatters

@Composable
fun LoginScreen(
    sampleStudents: List<StudentEntity>,
    errorMessage: String?,
    onClearError: () -> Unit,
    onLoginStudent: (String, String) -> Unit,
    onLoginAdmin: (String, String) -> Unit
) {
    var isAdminMode by remember { mutableStateOf(false) }
    var studentName by remember { mutableStateOf("") }
    var studentBirthDate by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    var adminUsername by remember { mutableStateOf("") }
    var adminPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Header with Camp Artwork
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                ScoutImage(
                    source = "drawable:img_pangkalan_hero",
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaroonDark.copy(alpha = 0.72f),
                                    ScoutBrown.copy(alpha = 0.62f),
                                    MaroonPrimary.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    PangkalanLogo(size = 72.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "E PRAMUKA",
                        style = MaterialTheme.typography.displaySmall,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = stringResource(R.string.pangkalan_name),
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldAccent
                    )
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = PureWhite.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "Gudep 26.110–26.112 • Kwarran Cikadu • Cianjur",
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(22.dp))
                }
            }

            // Floating Login Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 18.dp)
                    .padding(top = 0.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = GlassWhite,
                    borderColor = PureWhite,
                    cornerRadius = 24.dp,
                    elevation = 6.dp
                ) {
                    // Role Selector Tabs
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CreamSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            RoleSegmentButton(
                                label = "Siswa",
                                icon = Icons.Filled.Badge,
                                selected = !isAdminMode,
                                onClick = {
                                    isAdminMode = false
                                    onClearError()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_login_student")
                            )
                            RoleSegmentButton(
                                label = "Admin / Pembina",
                                icon = Icons.Filled.AdminPanelSettings,
                                selected = isAdminMode,
                                onClick = {
                                    isAdminMode = true
                                    onClearError()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tab_login_admin")
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    AnimatedContent(
                        targetState = isAdminMode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "login_form_switch"
                    ) { admin ->
                        if (!admin) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Masuk Akun Penggalang",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkDark
                                )
                                Text(
                                    text = "Masukkan nama lengkap dan tanggal lahir. Regu & tingkatan terdeteksi otomatis.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )

                                OutlinedTextField(
                                    value = studentName,
                                    onValueChange = {
                                        studentName = it
                                        onClearError()
                                    },
                                    label = { Text("Nama Lengkap") },
                                    placeholder = { Text("Contoh: Budi Santoso") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Person, contentDescription = null, tint = MaroonPrimary)
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = outlinedFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("student_name_input")
                                )

                                OutlinedTextField(
                                    value = if (studentBirthDate.isNotBlank()) {
                                        "${Formatters.formatIsoDate(studentBirthDate)} ($studentBirthDate)"
                                    } else "",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Tanggal Lahir") },
                                    placeholder = { Text("Pilih tanggal lahir") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = MaroonPrimary)
                                    },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = { showDatePicker = true },
                                            modifier = Modifier.testTag("pick_birth_date_button")
                                        ) {
                                            Icon(
                                                Icons.Filled.CalendarMonth,
                                                contentDescription = "Pilih tanggal lahir",
                                                tint = ScoutBrown
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = outlinedFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showDatePicker = true }
                                        .testTag("student_birthdate_input")
                                )

                                if (errorMessage != null) {
                                    LoginErrorBanner(errorMessage)
                                }

                                Button(
                                    onClick = { onLoginStudent(studentName, studentBirthDate) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaroonPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("student_login_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Masuk Penggalang", style = MaterialTheme.typography.labelLarge)
                                }

                                // Demo Quick Login Pills
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = GoldSoft,
                                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Akun Demo Cepat (Ketuk untuk isi & masuk):",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ScoutBrown
                                        )
                                        val demos = sampleStudents.take(3).ifEmpty {
                                            listOf(
                                                StudentEntity(fullName = "Budi Santoso", birthDate = "2012-05-14", regu = "Elang", rank = "Ramu", gender = "Putra")
                                            )
                                        }
                                        demos.forEach { demo ->
                                            OutlinedButton(
                                                onClick = {
                                                    studentName = demo.fullName
                                                    studentBirthDate = demo.birthDate
                                                    onClearError()
                                                    onLoginStudent(demo.fullName, demo.birthDate)
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, ScoutBrown.copy(alpha = 0.25f)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("demo_student_${demo.regu.lowercase()}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(horizontalAlignment = Alignment.Start) {
                                                        Text(
                                                            text = demo.fullName,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = InkDark
                                                        )
                                                        Text(
                                                            text = "${demo.birthDate} • Regu ${demo.regu} (${demo.rank})",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = InkMuted
                                                        )
                                                    }
                                                    Icon(
                                                        Icons.AutoMirrored.Filled.Login,
                                                        contentDescription = null,
                                                        tint = MaroonPrimary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Portal Admin & Pembina",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = InkDark
                                )
                                Text(
                                    text = "Kelola siswa, presensi manual, materi latihan, kegiatan, dan moderasi galeri.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )

                                OutlinedTextField(
                                    value = adminUsername,
                                    onValueChange = {
                                        adminUsername = it
                                        onClearError()
                                    },
                                    label = { Text("Username") },
                                    placeholder = { Text("admin") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Person, contentDescription = null, tint = ScoutBrown)
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = outlinedFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_username_input")
                                )

                                OutlinedTextField(
                                    value = adminPassword,
                                    onValueChange = {
                                        adminPassword = it
                                        onClearError()
                                    },
                                    label = { Text("Password") },
                                    placeholder = { Text("••••••••") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Lock, contentDescription = null, tint = ScoutBrown)
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { showPassword = !showPassword }) {
                                            Icon(
                                                imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = if (showPassword) "Sembunyikan password" else "Tampilkan password"
                                            )
                                        }
                                    },
                                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = outlinedFieldColors(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_password_input")
                                )

                                if (errorMessage != null) {
                                    LoginErrorBanner(errorMessage)
                                }

                                Button(
                                    onClick = { onLoginAdmin(adminUsername, adminPassword) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ScoutBrown),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("admin_login_button")
                                ) {
                                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Masuk Dashboard Pembina", style = MaterialTheme.typography.labelLarge)
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = ScoutBrownSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Akun Demo Pembina",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = ScoutBrown
                                            )
                                            Text(
                                                text = "admin / pramuka2026",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkDark
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                adminUsername = "admin"
                                                adminPassword = "pramuka2026"
                                                onClearError()
                                                onLoginAdmin("admin", "pramuka2026")
                                            },
                                            modifier = Modifier.testTag("demo_admin_button")
                                        ) {
                                            Text("Isi & Masuk", color = ScoutBrown)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
            ) {
                Icon(Icons.Filled.CloudDone, contentDescription = null, tint = PresentGreen, modifier = Modifier.size(16.dp))
                Text(
                    text = "Offline-ready • Antrean Sinkronisasi Lokal Aktif",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkMuted
                )
            }
        }
    }

    if (showDatePicker) {
        ScoutDatePickerDialog(
            initialIsoDate = studentBirthDate.ifBlank { "2012-05-14" },
            onDismiss = { showDatePicker = false },
            onDateSelected = {
                studentBirthDate = it
                showDatePicker = false
                onClearError()
            }
        )
    }
}

@Composable
private fun RoleSegmentButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(11.dp),
        color = if (selected) PureWhite else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaroonPrimary else InkMuted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) InkDark else InkMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LoginErrorBanner(message: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SickRedSoft,
        border = BorderStroke(1.dp, SickRed.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = SickRed, modifier = Modifier.size(18.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaroonDark)
        }
    }
}

@Composable
fun outlinedFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaroonPrimary,
    unfocusedBorderColor = CreamBorder,
    focusedLabelColor = MaroonPrimary,
    focusedContainerColor = PureWhite,
    unfocusedContainerColor = PureWhite
)
