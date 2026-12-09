package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.*
import com.example.ui.components.ZoneCard
import com.example.ui.theme.LocalZoneTokens
import com.example.ui.theme.StudyMasterTheme
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * PART 3 — OPENING ANIMATION
 * Animated Study Master logo, floating books/pencils/stars/numbers/letters,
 * glow particles, zone-aware visual effects, and lightweight Reduce Motion fallback.
 */
@Composable
fun OpeningAnimationScreen(
    zone: StudentZone,
    reduceMotion: Boolean,
    onFinished: () -> Unit
) {
    val tokens = LocalZoneTokens.current
    LaunchedEffect(Unit) {
        delay(if (reduceMotion) 900L else 1900L)
        onFinished()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "opening_particles")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing)
        ),
        label = "float_phase"
    )
    val logoScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "logo_scale"
    )

    val floatingGlyphs = remember { listOf("📚", "✏️", "⭐", "123", "ABC", "কখ", "π", "📐") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF090E1C),
                        tokens.heroGradientStart.copy(alpha = 0.85f),
                        tokens.heroGradientEnd.copy(alpha = 0.75f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!reduceMotion) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                for (i in 0 until 18) {
                    val angle = phase + i * 0.65f
                    val px = ((i * 197) % 100) / 100f * w + cos(angle) * 28f
                    val py = ((i * 313) % 100) / 100f * h + sin(angle) * 32f
                    val radius = (3f + (i % 5) * 2.2f)
                    drawCircle(
                        color = tokens.accentGlow.copy(alpha = 0.28f + (i % 3) * 0.12f),
                        radius = radius,
                        center = Offset(px, py)
                    )
                }
            }
            // Floating academic symbols (books, pencils, stars, numbers & letters)
            floatingGlyphs.forEachIndexed { idx, glyph ->
                val xOff = ((idx % 4) - 1.5f) * 84f + if (!reduceMotion) cos(phase + idx) * 10f else 0f
                val yOff = (if (idx < 4) -190f else 190f) + ((idx % 2) * 36f) + if (!reduceMotion) sin(phase + idx) * 14f else 0f
                Text(
                    text = glyph,
                    fontSize = 22.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(x = xOff.dp, y = yOff.dp)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .scale(logoScale)
                    .clip(RoundedCornerShape(28.dp))
                    .border(2.dp, tokens.accentGlow.copy(alpha = 0.9f), RoundedCornerShape(28.dp))
                    .background(Color(0xFF0F172A)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_study_master_icon_1796800564970),
                    contentDescription = "Study Master Logo",
                    modifier = Modifier.fillMaxSize().padding(10.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = CoreLockBaseline.APP_BRAND_NAME,
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = tr(CoreLockBaseline.APP_TAGLINE_EN, CoreLockBaseline.APP_TAGLINE_BN),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))
            Surface(
                color = Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = tr(zone.titleEn, zone.titleBn),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}

/**
 * PART 3 — FIRST-TIME ONBOARDING
 * Live-adapts appearance as soon as the student selects any of the 4 Permanent Zones!
 */
@Composable
fun OnboardingScreen(
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onComplete: (name: String, className: String, zone: StudentZone, avatarUri: String?, avatarEmoji: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedZone by remember { mutableStateOf(StudentZone.JUNIOR) }
    var selectedClass by remember { mutableStateOf(StudentZone.JUNIOR.classOptions.first()) }
    var avatarUri by remember { mutableStateOf<String?>(null) }
    var avatarEmoji by remember { mutableStateOf("🎓") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val emojiChoices = listOf("🎓", "🚀", "🦉", "🌟", "📚", "🎨", "🔬", "💻")

    // Zero-permission Google Play compliant Android Photo Picker
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) avatarUri = uri.toString()
    }

    val isDarkZone = selectedZone == StudentZone.SENIOR || selectedZone == StudentZone.ADVANCED

    StudyMasterTheme(zone = selectedZone, darkTheme = isDarkZone, language = currentLanguage) {
        val tokens = LocalZoneTokens.current
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Header + Language Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_study_master_icon_1796800564970),
                            contentDescription = "Study Master",
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Column {
                            Text(
                                CoreLockBaseline.APP_BRAND_NAME,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                tr(currentLanguage, CoreLockBaseline.APP_TAGLINE_EN, CoreLockBaseline.APP_TAGLINE_BN),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = currentLanguage == lang,
                                onClick = { onLanguageChange(lang) },
                                label = { Text(lang.displayName) }
                            )
                        }
                    }
                }

                // Live Zone Preview Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius))
                ) {
                    when (selectedZone) {
                        StudentZone.KIDS -> Image(
                            painter = painterResource(id = R.drawable.img_zone_kids_banner_1796800566574),
                            contentDescription = "Kids Zone Theme",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        StudentZone.JUNIOR -> Image(
                            painter = painterResource(id = R.drawable.img_zone_junior_banner_1796802427691),
                            contentDescription = "Junior Zone Theme",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        StudentZone.SENIOR, StudentZone.ADVANCED -> Image(
                            painter = painterResource(id = R.drawable.img_zone_pro_banner_1796800565898),
                            contentDescription = "Executive Zone Theme",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Black.copy(alpha = 0.20f), Color.Black.copy(alpha = 0.65f))
                                )
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Column {
                            Text(
                                text = tr(currentLanguage, "Welcome to ${selectedZone.titleEn}", "${selectedZone.titleBn}-এ স্বাগতম"),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tr(currentLanguage, selectedZone.subtitleEn, selectedZone.subtitleBn),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                // 1. Name Input
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = tr(currentLanguage, "1. What is your name?", "১. তোমার/আপনার নাম কী?"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorMsg = null },
                        label = { Text(tr(currentLanguage, "Student Name", "শিক্ষার্থীর নাম")) },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input")
                    )
                    if (errorMsg != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }

                // 2. Choose Permanent Zone (live switches visual appearance!)
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = tr(currentLanguage, "2. Which zone should open?", "২. কোন জোন খুলবে?"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StudentZone.entries.forEach { zone ->
                            val isSelected = selectedZone == zone
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        selectedZone = zone
                                        if (selectedClass !in zone.classOptions) {
                                            selectedClass = zone.classOptions.first()
                                        }
                                    }
                                    .testTag("zone_option_${zone.id}"),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tr(currentLanguage, zone.titleEn, zone.titleBn),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = tr(currentLanguage, zone.subtitleEn, zone.subtitleBn),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Class / Category Selection
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = tr(currentLanguage, "3. Which class or category?", "৩. তুমি কোন শ্রেণি বা বিভাগে?"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        selectedZone.classOptions.forEach { cls ->
                            FilterChip(
                                selected = selectedClass == cls,
                                onClick = { selectedClass = cls },
                                label = { Text(cls) },
                                modifier = Modifier.testTag("class_chip_$cls")
                            )
                        }
                    }
                }

                // 4. Optional Profile Picture or Avatar Emoji
                ZoneCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = tr(currentLanguage, "4. Profile Picture (Optional)", "৪. প্রোফাইল ছবি (ঐচ্ছিক)"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarUri != null) {
                                AsyncImage(
                                    model = Uri.parse(avatarUri),
                                    contentDescription = "Selected avatar",
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(avatarEmoji, fontSize = 30.sp)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(tr(currentLanguage, "Pick Photo", "ছবি বাছাই করুন"))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        emojiChoices.forEach { emoji ->
                            val picked = avatarUri == null && avatarEmoji == emoji
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (picked) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                    .clickable { avatarUri = null; avatarEmoji = emoji },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(emoji, fontSize = 20.sp)
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        if (name.trim().isEmpty()) {
                            errorMsg = tr(currentLanguage, "Please enter your name to begin.", "শুরু করতে অনুগ্রহ করে নাম লিখুন।")
                        } else {
                            onComplete(name.trim(), selectedClass, selectedZone, avatarUri, avatarEmoji)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("onboarding_start_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = tr(currentLanguage, "Launch My Dashboard", "আমার ড্যাশবোর্ড শুরু করুন"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null)
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
