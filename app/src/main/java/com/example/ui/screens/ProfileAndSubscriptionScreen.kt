package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CefrLevel
import com.example.data.model.UserProfileEntity
import com.example.ui.components.CefrBadge
import com.example.ui.components.LisanTopBar
import com.example.ui.components.PremiumBadge
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldPremium
import com.example.ui.theme.RoseError
import com.example.ui.theme.VioletPrimary

@Composable
fun ProfileScreen(
    user: UserProfileEntity,
    darkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onSaveProfile: (String, String, String, String) -> Unit,
    onOpenSubscription: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenProgress: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    var name by remember(user.id) { mutableStateOf(user.name) }
    var email by remember(user.id) { mutableStateOf(user.email) }
    var enLevel by remember(user.id, user.englishLevel) { mutableStateOf(user.englishLevel) }
    var frLevel by remember(user.id, user.frenchLevel) { mutableStateOf(user.frenchLevel) }
    var confirmDelete by remember { mutableStateOf(false) }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("تأكيد حذف الحساب والبيانات") },
            text = { Text("سيتم حذف جميع بيانات التقدم، الأخطاء، والمحادثات المحفوظة محلياً على هذا الجهاز.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDeleteAccount()
                }) { Text("حذف نهائي", color = RoseError) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("إلغاء") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LisanTopBar(
            title = "الملف الشخصي والإعدادات",
            subtitle = if (user.isPremium) "عضوية Premium مفعّلة" else "الباقة المجانية (Free)"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(VioletPrimary, CyanAccent))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(user.name.take(1), style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(user.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CefrBadge(levelCode = "EN ${user.englishLevel}")
                                CefrBadge(levelCode = "FR ${user.frenchLevel}")
                                if (user.isPremium) PremiumBadge()
                            }
                        }
                    }
                }
            }

            // Admin Dashboard Entry
            if (user.isAdmin) {
                item {
                    Button(
                        onClick = onOpenAdmin,
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("profile_admin_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary, contentColor = Color.White)
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("فتح لوحة التحكم الإدارية (Admin Dashboard)")
                    }
                }
            }

            // Subscription Banner
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = GoldPremium.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, GoldPremium.copy(alpha = 0.45f)),
                    onClick = onOpenSubscription
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = GoldPremium)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (user.isPremium) "أنت مشترك في LISAN Premium" else "الترقية إلى LISAN Premium", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("إدارة الاشتراك والمزايا المتاحة", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Edit Profile Form
            item {
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("تعديل البيانات والمستوى", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("الاسم") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("البريد الإلكتروني") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Text("مستوى الإنجليزية:", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            CefrLevel.entries.forEach { l ->
                                FilterChip(selected = enLevel == l.code, onClick = { enLevel = l.code }, label = { Text(l.code) })
                            }
                        }
                        Text("مستوى الفرنسية:", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            CefrLevel.entries.forEach { l ->
                                FilterChip(selected = frLevel == l.code, onClick = { frLevel = l.code }, label = { Text(l.code) })
                            }
                        }
                        Button(
                            onClick = { onSaveProfile(name, email, enLevel, frLevel) },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_profile_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("حفظ التعديلات") }
                    }
                }
            }

            // Dark Mode toggle
            item {
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Filled.DarkMode, contentDescription = null, tint = CyanAccent)
                            Text("الوضع الداكن", style = MaterialTheme.typography.titleMedium)
                        }
                        Switch(checked = darkMode, onCheckedChange = { onToggleDarkMode() })
                    }
                }
            }

            item {
                OutlinedButton(onClick = onOpenProgress, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp)) {
                    Text("عرض الإحصائيات والشارات وترتيب المستخدمين")
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onSignOut, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("خروج")
                    }
                    OutlinedButton(
                        onClick = { confirmDelete = true },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, RoseError.copy(alpha = 0.55f))
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = RoseError)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("حذف الحساب", color = RoseError)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
fun SubscriptionScreen(
    isPremium: Boolean,
    onTogglePlan: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LisanTopBar(title = "باقات الاشتراك", subtitle = "Free & Premium (قابلة للإدارة من الإدارة)", onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                PlanCard(
                    title = "الباقة المجانية (Free)",
                    price = "مجاناً",
                    features = listOf("الدروس الأساسية A1–B1", "اختبارات تفاعلية أساسية", "حفظ الكلمات في دفتر المراجعة", "استخدام محدود للأستاذ الذكي"),
                    active = !isPremium,
                    accent = CyanAccent,
                    onClick = { onTogglePlan(false) },
                    buttonText = if (!isPremium) "الباقة الحالية" else "التبديل إلى المجانية"
                )
            }
            item {
                PlanCard(
                    title = "LISAN Premium",
                    price = "وصول كامل",
                    features = listOf("جميع الدروس والمستويات A1–C2", "محادثات أوسع مع الأستاذ الذكي", "أدوات نطق متقدمة وسرعات متعددة", "مراجعة متباعدة مخصصة وإحصائيات تفصيلية", "تجربة نظيفة دون إعلانات"),
                    active = isPremium,
                    accent = GoldPremium,
                    onClick = { onTogglePlan(true) },
                    buttonText = if (isPremium) "مفعّلة حالياً ✓" else "تفعيل Premium تجريبياً"
                )
            }
            item {
                Text(
                    text = "ملاحظة: يمكن لمدير المنصة تعديل حالة اشتراك أي مستخدم مباشرة من لوحة التحكم الإدارية. عمليات الدفع الحقيقية تتطلب ربط متجر Google Play Billing.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PlanCard(
    title: String,
    price: String,
    features: List<String>,
    active: Boolean,
    accent: Color,
    buttonText: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (active) 2.dp else 1.dp, if (active) accent else MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(price, style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.Bold)
            }
            features.forEach { f ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                    Text(f, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (active) EmeraldSuccess else accent, contentColor = Color.White)
            ) {
                Text(buttonText)
            }
        }
    }
}
