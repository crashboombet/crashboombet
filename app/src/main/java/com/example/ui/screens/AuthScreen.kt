package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.RegistrationInput
import com.example.ui.components.CrashboomLogo
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CrashRed
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonYellow
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AuthUiState
import com.example.util.Validators

@Composable
fun AuthScreen(
    authState: AuthUiState,
    onRegister: (RegistrationInput) -> Unit,
    onClearError: () -> Unit
) {
    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var nationalId by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var birthDate by rememberSaveable { mutableStateOf("") }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_crash_1798129545481)
    } else null

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NeonGreen,
        unfocusedBorderColor = ObsidianBorder,
        focusedLabelColor = NeonGreen,
        unfocusedLabelColor = TextSecondary,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = NeonYellow,
        focusedContainerColor = ObsidianBlack.copy(alpha = 0.6f),
        unfocusedContainerColor = ObsidianBlack.copy(alpha = 0.45f)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Welcome & Promotional Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(ObsidianSurface)
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_crash_1798129545481,
                    contentDescription = "CrashboomBet",
                    placeholder = previewPainter,
                    error = previewPainter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBlack.copy(alpha = 0.35f),
                                    ObsidianBlack.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(text = "خوش آمدید", color = NeonYellow, isPulse = true)
                        StatusBadge(text = "ثبت‌نام فوری", color = NeonGreen)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CrashboomLogo()
                        Text(
                            text = "به دنیای هیجان، بازی‌های سریع و پیش‌بینی حرفه‌ای خوش آمدید!",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }
            }

            // Promotional Benefits Grid Banner
            NeonCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = NeonYellow.copy(alpha = 0.45f),
                backgroundColor = ObsidianSurface
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(NeonGreen.copy(alpha = 0.08f), ObsidianSurface, NeonYellow.copy(alpha = 0.08f))
                            )
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PromoFeatureTile(
                            icon = Icons.Rounded.Bolt,
                            title = "ضرایب بیشتر",
                            subtitle = "بهترین ضرایب انفجار و بازی‌ها",
                            accent = NeonGreen,
                            modifier = Modifier.weight(1f)
                        )
                        PromoFeatureTile(
                            icon = Icons.Rounded.SportsSoccer,
                            title = "پیش‌بینی‌های دقیق",
                            subtitle = "پوشش زنده مسابقات معتبر",
                            accent = NeonYellow,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PromoFeatureTile(
                            icon = Icons.Rounded.AccountBalanceWallet,
                            title = "برداشت آسان",
                            subtitle = "مدیریت شفاف و سریع موجودی",
                            accent = NeonYellow,
                            modifier = Modifier.weight(1f)
                        )
                        PromoFeatureTile(
                            icon = Icons.Rounded.SupportAgent,
                            title = "پشتیبانی ۲۴ ساعته",
                            subtitle = "پاسخ‌گویی شبانه‌روزی آنلاین",
                            accent = NeonGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Registration Form Card
            NeonCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = NeonGreen.copy(alpha = 0.45f),
                backgroundColor = ObsidianSurface
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ثبت‌نام سریع حساب کاربری",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "فرم زیر را تکمیل کنید تا بلافاصله وارد حساب خود شوید.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = firstName,
                            onValueChange = { firstName = it; onClearError() },
                            label = { Text("نام") },
                            placeholder = { Text("علی") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = NeonGreen)
                            },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reg_firstname_input")
                        )
                        OutlinedTextField(
                            value = lastName,
                            onValueChange = { lastName = it; onClearError() },
                            label = { Text("نام خانوادگی") },
                            placeholder = { Text("رضایی") },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reg_lastname_input")
                        )
                    }

                    OutlinedTextField(
                        value = phone,
                        onValueChange = {
                            phone = Validators.digitsOnly(it).take(11)
                            onClearError()
                        },
                        label = { Text("شماره تلفن همراه") },
                        placeholder = { Text("09123456789") },
                        leadingIcon = {
                            Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = NeonYellow)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_phone_input")
                    )

                    OutlinedTextField(
                        value = nationalId,
                        onValueChange = {
                            nationalId = Validators.digitsOnly(it).take(10)
                            onClearError()
                        },
                        label = { Text("کد ملی") },
                        placeholder = { Text("0012345679") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Badge, contentDescription = null, tint = NeonGreen)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_national_id_input")
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; onClearError() },
                        label = { Text("آدرس ایمیل") },
                        placeholder = { Text("name@example.com") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Email, contentDescription = null, tint = NeonYellow)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_email_input")
                    )

                    OutlinedTextField(
                        value = birthDate,
                        onValueChange = { birthDate = it; onClearError() },
                        label = { Text("تاریخ تولد") },
                        placeholder = { Text("1378/05/12") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Cake, contentDescription = null, tint = NeonGreen)
                        },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_birthdate_input")
                    )

                    if (authState.errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CrashRed.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, CrashRed.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = authState.errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CrashRed,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    if (authState.isRegistering) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = NeonGreen)
                        }
                    } else {
                        NeonPrimaryButton(
                            text = "ثبت‌نام و شروع بازی",
                            onClick = {
                                onRegister(
                                    RegistrationInput(
                                        firstName = firstName,
                                        lastName = lastName,
                                        phone = phone,
                                        nationalId = nationalId,
                                        email = email,
                                        birthDate = birthDate
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "submit_registration_button"
                        )
                    }
                }
            }

            Text(
                text = "پس از ثبت‌نام می‌توانید از بخش «حساب من» به‌صورت ۲۴ ساعته به پشتیبانی پیام دهید.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PromoFeatureTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ObsidianSurfaceHigh,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontSize = 12.sp,
                    color = TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 10.sp,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}
