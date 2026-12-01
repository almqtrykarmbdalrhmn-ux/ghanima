package com.honestreward.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewarded.ServerSideVerificationOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject

const val SUPPORT_EMAIL = "almqtrykarmbdalrhmn@gmail.com"

@Composable fun Splash(done: () -> Unit) {
    LaunchedEffect(Unit) { delay(2800); done() }
    val enter = remember { Animatable(0f) }
    val txt = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow)) }
    LaunchedEffect(Unit) { delay(650); txt.animateTo(1f, tween(800, easing = FastOutSlowInEasing)) }
    val inf = rememberInfiniteTransition(label = "splash")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "t")
    val pulse by inf.animateFloat(0.88f, 1.12f, infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    val bob by inf.animateFloat(-7f, 7f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob")
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.ghanima_bg), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(300.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val c = center
                    val e = enter.value.coerceIn(0f, 1f)
                    val r = 120.dp.toPx() * pulse
                    drawCircle(Brush.radialGradient(listOf(CYAN.copy(alpha = 0.38f * e), PURPLE.copy(alpha = 0.18f * e), Color.Transparent), c, r * 1.3f), r * 1.3f, c)
                    for (i in 0 until 10) {
                        val a = (t + i / 10f) * 2f * PI.toFloat()
                        val rx = 128.dp.toPx() + (if (i % 2 == 0) 8.dp.toPx() else -4.dp.toPx())
                        val ry = 112.dp.toPx() + (if (i % 2 == 0) -6.dp.toPx() else 6.dp.toPx())
                        val tw = sin((t * 3f + i * 0.37f) * 2f * PI.toFloat()) * 0.5f + 0.5f
                        sparkle(Offset(c.x + cos(a) * rx, c.y + sin(a) * ry), (3f + 7f * tw).dp.toPx(), (if (i % 3 == 0) CYAN else Color.White).copy(alpha = (0.25f + 0.75f * tw) * e))
                    }
                }
                GiftLogo(132.dp, Modifier.graphicsLayer {
                    val sc = enter.value
                    scaleX = sc; scaleY = sc
                    alpha = enter.value.coerceIn(0f, 1f)
                    translationY = bob.dp.toPx()
                    rotationZ = (1f - enter.value.coerceIn(0f, 1f)) * -25f + sin(t * 2f * PI.toFloat()) * 2.5f
                })
            }
            Spacer(Modifier.height(4.dp))
            Text(APP_NAME, color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.graphicsLayer { alpha = txt.value; translationY = (1f - txt.value) * 30.dp.toPx() })
            Spacer(Modifier.height(6.dp))
            Text(tr("اربح · استبدل · استمتع", "Earn · Redeem · Enjoy"), color = CYAN, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.graphicsLayer { alpha = txt.value; translationY = (1f - txt.value) * 40.dp.toPx() })
        }
    }
}

@Composable fun Auth(onOk: () -> Unit, onAdmin: (String) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var reg by remember { mutableStateOf(false) }
    var em by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var pw2 by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var terms by remember { mutableStateOf(false) }
    var rec by remember { mutableStateOf(false) }
    if (terms) { TermsScreen { terms = false }; return }
    if (rec) { Recover { rec = false }; return }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        GiftLogo(96.dp)
        Text(APP_NAME, color = Pal.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(14.dp))
        GlassCard {
            Text(if (reg) tr("إنشاء حساب", "Create account") else tr("تسجيل الدخول", "Log in"), color = Pal.text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(em, { em = it }, label = { Text(tr("البريد الإلكتروني", "Email")) }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
            if (reg) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(phone, { phone = it }, label = { Text(tr("رقم الهاتف", "Phone number")) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(pw, { pw = it }, label = { Text(tr("كلمة المرور", "Password")) }, singleLine = true,
                visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = { TextButton({ show = !show }) { Text(tr("إظهار", "Show")) } }, modifier = Modifier.fillMaxWidth())
            if (reg) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(pw2, { pw2 = it }, label = { Text(tr("تأكيد كلمة المرور", "Confirm password")) }, singleLine = true,
                    visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(14.dp))
            GradButton(if (reg) tr("إنشاء حساب", "Create account") else tr("دخول", "Log in"), enabled = !busy) {
                scope.launch {
                    if (reg && pw != pw2) { Toast.err(tr("كلمتا المرور غير متطابقتين", "Passwords do not match")); return@launch }
                    if (reg && phone.count { it.isDigit() } < 8) { Toast.err(tr("رقم هاتف غير صالح", "Invalid phone number")); return@launch }
                    busy = true
                    try {
                        val body = JSONObject().put("email", em.trim()).put("password", pw).put("device_id", deviceId(ctx))
                        if (reg) body.put("phone", phone.trim())
                        val r = Api.obj("POST", if (reg) "/auth/register" else "/auth/login", body)
                        if (r.has("step")) onAdmin(r.getString("pre")) else { Session.save(ctx, r.getString("token")); onOk() }
                    } catch (e: Exception) {
                        val m = (e as? ApiError)?.message
                        if (m == "email taken") { reg = false; Toast.err(tr("هذا الحساب مسجل مسبقاً", "This account is already registered")) }
                        else if (m == "not registered") { reg = true; Toast.err(tr("هذا الحساب غير مسجل", "This account is not registered")) }
                        else Toast.err(errText(e))
                    } finally { busy = false }
                }
            }
            if (busy) { Spacer(Modifier.height(10.dp)); Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { GhanimaLoader(84.dp) } }
            if (reg) TextButton({ terms = true }) { Text(tr("بإنشاء الحساب توافق على الشروط والقواعد", "By signing up you accept the terms and rules"), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Pal.text, textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline) }
            if (!reg) TextButton({ rec = true }) { Text(tr("نسيت كلمة المرور؟", "Forgot your password?"), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Pal.text, textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline) }
            TextButton({ reg = !reg }) { Text(if (reg) tr("لدي حساب بالفعل", "I already have an account") else tr("إنشاء حساب جديد", "Create a new account"), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Pal.text) }
        }
    }
}

@Composable fun Recover(back: () -> Unit) {
    val scope = rememberCoroutineScope()
    var em by remember { mutableStateOf("") }
    var ph by remember { mutableStateOf("") }
    var p1 by remember { mutableStateOf("") }
    var p2 by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        GiftLogo(80.dp)
        Spacer(Modifier.height(12.dp))
        GlassCard {
            Text(tr("استعادة كلمة المرور", "Recover your password"), color = Pal.text, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Spacer(Modifier.height(6.dp))
            Text(tr("أدخل بريدك الإلكتروني ورقم هاتفك المسجلين في حسابك، ثم كلمة مرور جديدة.", "Enter the email and phone number of your account, then a new password."), color = Pal.soft, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(em, { em = it }, label = { Text(tr("البريد الإلكتروني", "Email")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(ph, { ph = it }, label = { Text(tr("رقم الهاتف", "Phone number")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(p1, { p1 = it }, label = { Text(tr("كلمة المرور الجديدة", "New password")) }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(p2, { p2 = it }, label = { Text(tr("تأكيد كلمة المرور", "Confirm password")) }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(14.dp))
            GradButton(tr("تعيين كلمة المرور", "Set new password"), enabled = !busy) {
                scope.launch {
                    if (p1 != p2) { Toast.err(tr("كلمتا المرور غير متطابقتين", "Passwords do not match")); return@launch }
                    busy = true
                    try {
                        Api.call("POST", "/auth/recover", JSONObject().put("email", em.trim()).put("phone", ph.trim()).put("password", p1))
                        Toast.ok(tr("تم تغيير كلمة المرور، سجّل الدخول الآن", "Password changed, log in now")); back()
                    } catch (e: Exception) { Toast.err(errText(e)) } finally { busy = false }
                }
            }
            if (busy) { Spacer(Modifier.height(10.dp)); Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { GhanimaLoader(72.dp) } }
            TextButton(back) { Text(tr("رجوع", "Back")) }
        }
    }
}

/** Points history: every credit and debit from the server's append-only ledger. */
@Composable fun HistoryScreen(back: () -> Unit) {
    var rows by remember { mutableStateOf<List<JSONObject>?>(null) }
    LaunchedEffect(Unit) { try { rows = Api.arr("GET", "/me/ledger").list() } catch (e: Exception) { Toast.err(errText(e)); rows = emptyList() } }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Pal.text) }
            Text(tr("سجل النقاط", "Points history"), color = Pal.text, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
        }
        val r = rows
        when {
            r == null -> Box(Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) { GhanimaLoader(96.dp) }
            r.isEmpty() -> Text(tr("لا توجد حركات بعد", "No activity yet"), color = Pal.soft, modifier = Modifier.padding(16.dp))
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) { items(r) { x -> HistoryRow(x) } }
        }
    }
}

@Composable fun HistoryRow(x: JSONObject) {
    val amount = x.num("amount")
    val label = when (x.optString("kind")) {
        "ad_reward" -> tr("مكافأة إعلان", "Ad reward")
        "wheel" -> tr("عجلة الحظ", "Lucky wheel")
        "reserve" -> tr("حجز نقاط لطلب", "Points reserved for an order")
        "release" -> tr("إرجاع نقاط", "Points returned")
        "admin_adjust" -> tr("تعديل من الإدارة", "Adjustment by admin")
        else -> x.optString("kind")
    }
    GlassCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(label, color = Pal.text, fontWeight = FontWeight.Bold)
                Text(x.optString("created_at").take(16).replace('T', ' '), color = Pal.soft, fontSize = 12.sp)
            }
            Text(if (amount > 0) "+$amount" else "$amount", color = if (amount > 0) Color(0xFF34D399) else Color(0xFFFF5C70), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        }
    }
}

@Composable fun AdminCode(pre: String, onDone: () -> Unit, cancel: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center) {
        GlassCard {
            Text(tr("هذا حساب الإدارة", "This is the administrator account"), color = Pal.text, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Spacer(Modifier.height(6.dp))
            Text(tr("أدخل رمز الإدارة الثاني للمتابعة", "Enter the second admin code to continue"), color = Pal.soft)
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(code, { code = it }, label = { Text(tr("رمز الإدارة", "Admin code")) }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(14.dp))
            GradButton(tr("دخول", "Enter"), enabled = !busy) {
                scope.launch {
                    busy = true
                    try {
                        val r = Api.obj("POST", "/auth/admin-code", JSONObject().put("pre", pre).put("code", code))
                        Session.save(ctx, r.getString("token")); onDone()
                    } catch (e: Exception) { Toast.err(errText(e)); if ((e as? ApiError)?.message == "login again") cancel() }
                    finally { busy = false }
                }
            }
            TextButton(cancel) { Text(tr("رجوع", "Back")) }
        }
    }
}

@Composable fun Home(me: JSONObject?, goEarn: () -> Unit, goStore: () -> Unit, goWheel: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GiftLogo(46.dp); Spacer(Modifier.width(10.dp))
            Text(APP_NAME, color = Pal.text, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        }
        Box(Modifier.fillMaxWidth().background(Brush.linearGradient(BRAND), RoundedCornerShape(28.dp)).padding(22.dp)) {
            Canvas(Modifier.matchParentSize()) {
                drawCircle(Color.White.copy(alpha = 0.07f), 70.dp.toPx(), Offset(size.width, 0f))
                drawCircle(Color.White.copy(alpha = 0.05f), 50.dp.toPx(), Offset(0f, size.height))
                sparkle(Offset(size.width * 0.88f, size.height * 0.25f), 14.dp.toPx(), Color.White.copy(alpha = 0.55f))
                sparkle(Offset(size.width * 0.74f, size.height * 0.72f), 8.dp.toPx(), Color.White.copy(alpha = 0.35f))
                sparkle(Offset(size.width * 0.93f, size.height * 0.68f), 6.dp.toPx(), Color.White.copy(alpha = 0.3f))
            }
            Column {
                Text(tr("رصيد نقاطك", "Your points"), color = Color.White.copy(alpha = 0.85f))
                Text("${me?.num("balance") ?: "…"}", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Text("${tr("المستوى", "Level")}: ${levelName(me?.num("earned") ?: 0L)}", color = Color(0xFFFFE9A6), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("${tr("المكتسب", "Earned")}: ${me?.num("earned") ?: 0}", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                    Text("${tr("المستبدل", "Redeemed")}: ${me?.num("redeemed") ?: 0}", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                }
            }
        }
        GradButton(tr("اكسب النقاط", "Earn points"), icon = Icons.Filled.PlayArrow) { goEarn() }
        GradButton(tr("المتجر", "Store"), icon = Icons.Filled.ShoppingCart) { goStore() }
        WheelCard(goWheel)
        GoalCard(me?.num("balance") ?: 0L)
        HowItWorks()
        TipsCard()
        Spacer(Modifier.height(8.dp))
    }
}

fun levelName(earned: Long): String = when {
    earned >= 50000L -> tr("ماسي", "Diamond")
    earned >= 10000L -> tr("ذهبي", "Gold")
    earned >= 2000L -> tr("فضي", "Silver")
    else -> tr("برونزي", "Bronze")
}

fun fmtWait(sec: Int): String = String.format(java.util.Locale.US, "%02d:%02d:%02d", sec / 3600, (sec % 3600) / 60, sec % 60)

/** Home card that opens the daily wheel; shows "ready" or the server-side countdown. */
@Composable fun WheelCard(go: () -> Unit) {
    var wait by remember { mutableStateOf(-1) }
    var key by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) { try { wait = Api.obj("GET", "/wheel/status").optInt("wait"); key++ } catch (e: Exception) { } }
    LaunchedEffect(key) { var w = wait; while (w > 0) { delay(1000); w -= 1; wait = w } }
    val inf = rememberInfiniteTransition(label = "wheelcard")
    val spin by inf.animateFloat(0f, 360f, infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "spin")
    val ready = wait == 0
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape).background(Pal.glass, shape)
            .border(if (ready) 2.dp else 1.dp, if (ready) Color(0xFFFFD166) else Pal.glassBorder, shape)
            .clickable(onClick = go).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WheelDisc(if (ready) spin else 0f, Modifier.size(64.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(tr("عجلة الحظ اليومية", "Daily lucky wheel"), color = Pal.text, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
            Text(
                when {
                    wait < 0 -> tr("جارٍ التحميل…", "Loading…")
                    ready -> tr("جاهزة! دوّرها الآن واربح مفاجأة", "Ready! Spin now for a surprise")
                    else -> tr("تتوفر بعد ", "Available in ") + fmtWait(wait)
                },
                color = if (ready) Color(0xFFFFD166) else Pal.soft, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/** Progress toward the cheapest package, so the user always sees how close the next reward is. */
@Composable fun GoalCard(balance: Long) {
    var cheapest by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) {
        try { cheapest = Api.arr("GET", "/packages").list().filter { it.optBoolean("active", true) }.minOfOrNull { it.num("price_points") } ?: 0L } catch (e: Exception) { }
    }
    if (cheapest > 0L) {
        val p = (balance.toFloat() / cheapest.toFloat()).coerceIn(0f, 1f)
        GlassCard {
            Text(tr("هدفك القادم", "Your next goal"), color = PURPLE, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(progress = { p }, modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)), color = PURPLE, trackColor = PURPLE.copy(alpha = 0.18f))
            Spacer(Modifier.height(8.dp))
            Text(
                if (balance >= cheapest) tr("يمكنك الآن طلب أول شحنة من المتجر!", "You can order your first top-up from the store now!")
                else tr("باقي ", "Only ") + (cheapest - balance) + tr(" نقطة لأقرب شحنة", " points left for the nearest top-up"),
                color = Pal.text, fontSize = 14.sp
            )
        }
    }
}

/** Daily wheel screen. Prize and 24h cooldown are decided by the server; the phone clock is not used. */
@Composable fun WheelScreen(refresh: suspend () -> Unit, back: () -> Unit) {
    val scope = rememberCoroutineScope()
    val rot = remember { Animatable(0f) }
    var wait by remember { mutableStateOf(-1) }
    var key by remember { mutableStateOf(0) }
    var spinning by remember { mutableStateOf(false) }
    var prize by remember { mutableStateOf<Int?>(null) }
    var celebrate by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { try { wait = Api.obj("GET", "/wheel/status").optInt("wait"); key++ } catch (e: Exception) { Toast.err(errText(e)); wait = 0 } }
    LaunchedEffect(key) { var w = wait; while (w > 0) { delay(1000); w -= 1; wait = w } }
    fun spin() {
        if (spinning || wait != 0) return
        scope.launch {
            spinning = true; prize = null; celebrate = false
            try {
                val r = Api.obj("POST", "/wheel/spin", JSONObject())
                val p = r.optInt("prize")
                val seg = (0 until 8).random()
                val base = (rot.value / 360f).toInt() * 360f
                val target = base + 360f * 6f + ((360f - (seg * 45f + 22.5f)) % 360f) + (-12..12).random().toFloat()
                rot.animateTo(target, tween(5200, easing = FastOutSlowInEasing))
                prize = p; celebrate = p > 0
                wait = r.optInt("wait", 86400); key++
                refresh()
            } catch (e: Exception) {
                Toast.err(errText(e))
                if ((e as? ApiError)?.message == "wheel not ready") { try { wait = Api.obj("GET", "/wheel/status").optInt("wait"); key++ } catch (x: Exception) { } }
            } finally { spinning = false }
        }
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Pal.text) }
                Text(tr("عجلة الحظ اليومية", "Daily lucky wheel"), color = Pal.text, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            }
            Text(tr("دوّر العجلة مرة كل 24 ساعة، والجائزة مفاجأة!", "Spin once every 24 hours, the prize is a surprise!"), color = Pal.soft, fontSize = 14.sp, textAlign = TextAlign.Center)
            WheelWithPointer(rot.value, 310.dp)
            val pz = prize
            if (pz != null) {
                GlassCard {
                    Text(
                        if (pz > 0) tr("مبروك! ربحت $pz نقاط", "Congratulations! You won $pz points") else tr("حظ أوفر، حاول غداً", "Better luck next time, try again tomorrow"),
                        color = if (pz > 0) Color(0xFFFFD166) else Pal.text, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            when {
                wait < 0 -> GhanimaLoader(72.dp)
                wait == 0 -> GradButton(tr("دوّر العجلة", "Spin the wheel"), enabled = !spinning) { spin() }
                else -> {
                    GradButton(tr("تتوفر بعد ", "Available in ") + fmtWait(wait), enabled = false) { }
                    Text(tr("يُحسب الوقت من الخادم، فتغيير تاريخ الجهاز لا يفيد", "The time is counted by the server, changing your phone date does not help"), color = Pal.soft, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        if (celebrate) Confetti()
    }
}

@Composable fun StepChip(n: Int, title: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier.background(Pal.glass, shape).border(1.dp, Pal.glassBorder, shape).padding(vertical = 14.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(38.dp).background(Brush.linearGradient(BRAND), CircleShape), contentAlignment = Alignment.Center) {
            Text("$n", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text(title, color = Pal.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

@Composable fun HowItWorks() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StepChip(1, tr("شاهد إعلاناً", "Watch an ad"), Modifier.weight(1f))
        StepChip(2, tr("اجمع النقاط", "Collect points"), Modifier.weight(1f))
        StepChip(3, tr("استبدلها بشحنة", "Redeem for a top-up"), Modifier.weight(1f))
    }
}

@Composable fun TipsCard() {
    val tips = listOf(
        tr("شاهد الإعلان حتى نهايته لتصلك النقاط.", "Watch the ad until the end to get your points."),
        tr("لا تضغط على الإعلان، فالمشاهدة وحدها تكفي.", "Do not tap the ad, watching it is enough."),
        tr("تأكد من صحة ID اللاعب قبل إرسال الطلب.", "Double-check your player ID before ordering."),
        tr("الطلبات تُنفَّذ يدوياً وقد تستغرق بعض الوقت.", "Orders are fulfilled manually and may take some time."),
        tr("لا تشارك كلمة مرورك مع أي شخص.", "Never share your password with anyone.")
    )
    GlassCard {
        Text(tr("نصائح لك", "Tips for you"), color = PURPLE, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        Spacer(Modifier.height(8.dp))
        tips.forEach {
            Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
                Box(Modifier.padding(top = 6.dp).size(8.dp).background(Brush.linearGradient(BRAND), CircleShape))
                Spacer(Modifier.width(10.dp))
                Text(it, color = Pal.text, fontSize = 14.sp)
            }
        }
    }
}

@Composable fun WaitOverlay(text: String, progress: Float) {
    Box(Modifier.fillMaxSize().background(Pal.bgTop.copy(alpha = 0.97f)).clickable { }, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                if (progress <= 0f) GhanimaLoader(220.dp)
                else CircularProgressIndicator(progress = { progress }, modifier = Modifier.size(240.dp), strokeWidth = 16.dp, color = PURPLE, trackColor = PURPLE.copy(alpha = 0.15f))
                if (progress > 0f) Text("${(progress * 100).toInt()}%", color = Pal.text, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(24.dp))
            Text(text, color = Pal.text, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
    }
}

@Composable fun Earn(me: JSONObject?, refresh: suspend () -> Unit, back: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { ctx.getSharedPreferences("hr", 0) }
    val rewardScope = remember { kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Main) }
    val nextKey = "ad_next_at_" + (me?.optString("id") ?: "")
    var st by remember { mutableStateOf<JSONObject?>(null) }
    var loading by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }
    var reward by remember { mutableStateOf<String?>(null) }
    // End time of the countdown, saved on the phone so it keeps running when the user leaves the screen or the app (the server enforces the same gap).
    var nextAt by remember { mutableStateOf(prefs.getLong(nextKey, 0L)) }
    var wait by remember { mutableStateOf(0) }
    val total = ((st?.optInt("interval") ?: 60).coerceAtLeast(60))
    fun setNext(ms: Long) { nextAt = ms; prefs.edit().putLong(nextKey, ms).apply() }
    suspend fun loadStatus() {
        try {
            val o = Api.obj("GET", "/ads/status"); st = o
            val w = o.optInt("wait")
            if (w > 0 && System.currentTimeMillis() + w * 1000L > nextAt) setNext(System.currentTimeMillis() + w * 1000L)
        } catch (e: Exception) { Toast.err(errText(e)) }
    }
    LaunchedEffect(Unit) { loadStatus() }
    LaunchedEffect(nextAt) {
        while (true) {
            val w = ((nextAt - System.currentTimeMillis() + 999) / 1000).toInt().coerceIn(0, total)
            wait = w
            if (w <= 0) break
            delay(250)
        }
    }
    fun start() {
        val s0 = st ?: return
        when {
            !s0.optBoolean("enabled") -> note = tr("الإعلانات متوقفة حالياً", "Ads are paused right now")
            s0.optInt("today") >= s0.optInt("limit") -> note = tr("وصلت إلى الحد اليومي من الإعلانات", "You reached today's ad limit")
            wait > 0 -> note = tr("انتظر قليلاً قبل الإعلان التالي", "Wait a moment before the next ad")
            else -> {
                note = null; reward = null; loading = true
                RewardedAd.load(ctx, BuildConfig.ADMOB_REWARDED_UNIT, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        ad.setServerSideVerificationOptions(ServerSideVerificationOptions.Builder().setUserId(me?.optString("id") ?: "").build())
                        scope.launch {
                            val before = runCatching { Api.obj("GET", "/me").num("balance") }.getOrDefault(me?.num("balance") ?: 0L)
                            loading = false
                            ad.show(ctx as Activity) { _ ->
                                // The ad was watched to the end: the countdown starts at once. Points are NEVER added by the app:
                                // the server adds them after Google's signed callback; we only check for the new balance quietly.
                                setNext(System.currentTimeMillis() + total * 1000L)
                                // Own scope: the check keeps running even if the user leaves this screen while the countdown runs.
                                rewardScope.launch {
                                    val added = tr("تمت إضافة 10 نقاط", "+10 points added")
                                    // Testing aid: accepted by the server only while ALLOW_TEST_CREDIT=true (then the points are there at once).
                                    var done = try { Api.obj("POST", "/ads/test-reward", JSONObject()); true } catch (e: Exception) { false }
                                    if (!done) for (i in 1..120) {
                                        // Normal mode: wait for Google's signed confirmation to reach the server (checked twice a second at first).
                                        delay(if (i < 20) 500L else 3000L)
                                        try { if (Api.obj("GET", "/me").num("balance") > before) { done = true; break } } catch (e: Exception) { }
                                    }
                                    if (done) { refresh(); loadStatus(); reward = added }
                                }
                            }
                        }
                    }
                    override fun onAdFailedToLoad(e: LoadAdError) {
                        loading = false
                        note = tr("لديك مكافأة سابقة، حاول لاحقاً بعد بضع دقائق أو ساعات", "You already have a previous reward, try again in a few minutes or hours") + "\n[AdMob " + e.code + ": " + e.message + "]"
                    }
                })
            }
        }
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            reward?.let { Text(it, color = Color(0xFF22C55E), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 12.dp)) }
            GlassCard(Modifier.width(220.dp)) {
                Text(tr("إعلانات اليوم", "Today's ads"), color = Pal.soft, fontSize = 13.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                Text("${st?.optInt("today") ?: 0}/${st?.optInt("limit") ?: 200}", color = Pal.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(30.dp))
            val locked = loading || wait > 0
            // The big round button holds everything: play icon, the branded loader while the ad is prepared, or the countdown.
            Box(Modifier.size(230.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.fillMaxSize().graphicsLayer { alpha = if (locked) 0.55f else 1f }.clip(CircleShape).background(Brush.linearGradient(BRAND), CircleShape)
                        .clickable(enabled = !locked) { start() },
                    contentAlignment = Alignment.Center
                ) { if (!locked) Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(110.dp)) }
                if (loading) GhanimaLoader(150.dp)
                else if (wait > 0) {
                    CircularProgressIndicator(progress = { wait / total.toFloat() }, modifier = Modifier.size(206.dp), strokeWidth = 8.dp, color = Color.White, trackColor = Color.White.copy(alpha = 0.22f))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$wait", color = Color.White, fontSize = 64.sp, fontWeight = FontWeight.ExtraBold)
                        Text(tr("ثانية للإعلان التالي", "s until the next ad"), color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(tr("10 نقاط لكل إعلان", "10 points per ad"), color = Pal.text, fontWeight = FontWeight.Bold)
            note?.let { Text(it, color = PURPLE, textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp)) }
        }
        IconButton(back, Modifier.align(Alignment.TopStart)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Pal.text) }
    }
}

@Composable fun Store(refresh: suspend () -> Unit, onOrdered: () -> Unit) {
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(0) }
    var pk by remember { mutableStateOf(listOf<JSONObject>()) }
    var sel by remember { mutableStateOf<JSONObject?>(null) }
    var pid by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { try { pk = Api.arr("GET", "/packages").list() } catch (e: Exception) { Toast.err(errText(e)) } }
    val game = if (tab == 0) "pubg" else "freefire"
    val unit = if (tab == 0) tr("شدة", "UC") else tr("جوهرة", "Diamonds")
    val shown = pk.filter { it.optString("game") == game }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SegTabs(listOf(tr("شدات ببجي", "PUBG UC"), tr("جواهر فري فاير", "Free Fire Diamonds")), tab) { tab = it }
        LazyVerticalGrid(GridCells.Fixed(2), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            items(shown) { p ->
                GlassCard {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painterResource(if (tab == 0) R.drawable.store_pubg else R.drawable.store_freefire), contentDescription = null,
                            contentScale = ContentScale.Crop, modifier = Modifier.size(116.dp).clip(RoundedCornerShape(22.dp))
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("${p.optInt("amount")} $unit", color = Pal.text, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                        Text("${p.optString("price_points")} ${tr("نقطة", "pts")}", color = PURPLE, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        GradButton(tr("استبدال", "Redeem")) { sel = p; pid = "" }
                    }
                }
            }
        }
    }
    sel?.let { p ->
        AlertDialog(onDismissRequest = { sel = null }, containerColor = Pal.dialog,
            title = { Text("${p.optInt("amount")} $unit = ${p.optString("price_points")} ${tr("نقطة", "pts")}", color = Pal.text) },
            text = { OutlinedTextField(pid, { pid = it.filter { c -> c.isDigit() } }, label = { Text(tr("ID حسابك في اللعبة", "Your in-game account ID")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)) },
            confirmButton = { Button(enabled = !busy, onClick = {
                scope.launch {
                    busy = true
                    try {
                        Api.call("POST", "/orders", JSONObject().put("package_id", p.getInt("id")).put("player_id", pid))
                        sel = null; Toast.ok(tr("تم إرسال طلبك وحجز النقاط", "Order sent and points reserved")); refresh(); onOrdered()
                    } catch (e: Exception) { Toast.err(errText(e)) } finally { busy = false }
                }
            }) { Text(tr("تأكيد", "Confirm")) } },
            dismissButton = { TextButton({ sel = null }) { Text(tr("إلغاء", "Cancel")) } })
    }
}

@Composable fun Orders() {
    var tab by remember { mutableStateOf(0) }
    var os by remember { mutableStateOf(listOf<JSONObject>()) }
    LaunchedEffect(Unit) { while (true) { try { os = Api.arr("GET", "/orders").list() } catch (e: Exception) { }; delay(20000) } }
    val shown = os.filter { when (tab) { 0 -> it.optString("status") !in listOf("completed", "rejected"); 1 -> it.optString("status") == "completed"; else -> it.optString("status") == "rejected" } }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SegTabs(listOf(tr("قيد الانتظار", "Pending"), tr("تم التنفيذ", "Completed"), tr("مرفوض", "Rejected")), tab) { tab = it }
        if (shown.isEmpty()) Text(tr("لا توجد طلبات هنا", "No orders here"), color = Pal.soft, modifier = Modifier.padding(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(shown) { o ->
                GlassCard {
                    val unit = if (o.optString("game") == "pubg") tr("شدة", "UC") else tr("جوهرة", "Diamonds")
                    Text("${o.optInt("amount")} $unit", color = Pal.text, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    Text("${o.optString("cost")} ${tr("نقطة", "pts")}", color = PURPLE, fontWeight = FontWeight.Bold)
                    Text("ID: ${o.optString("player_id")}", color = Pal.soft, fontSize = 13.sp)
                    Text(o.optString("created_at").take(10), color = Pal.soft, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable fun Profile(me: JSONObject?, logout: () -> Unit, openTerms: () -> Unit, openHistory: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var cur by remember { mutableStateOf("") }
    var n1 by remember { mutableStateOf("") }
    var n2 by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard {
            Text(tr("البريد الإلكتروني", "Email"), color = Pal.soft, fontSize = 12.sp)
            Text(me?.optString("email") ?: "", color = Pal.text, fontWeight = FontWeight.Bold)
        }
        PhoneCard(me)
        GlassCard {
            SectionTitle(tr("تغيير كلمة المرور", "Change password"))
            OutlinedTextField(cur, { cur = it }, label = { Text(tr("كلمة المرور الحالية", "Current password")) }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            OutlinedTextField(n1, { n1 = it }, label = { Text(tr("كلمة المرور الجديدة", "New password")) }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            OutlinedTextField(n2, { n2 = it }, label = { Text(tr("تأكيد كلمة المرور الجديدة", "Confirm new password")) }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            Spacer(Modifier.height(12.dp))
            GradButton(tr("حفظ كلمة المرور", "Save password"), enabled = !busy) {
                scope.launch {
                    if (n1 != n2) { Toast.err(tr("كلمتا المرور غير متطابقتين", "Passwords do not match")); return@launch }
                    busy = true
                    try {
                        Api.call("POST", "/me/password", JSONObject().put("current", cur).put("password", n1))
                        cur = ""; n1 = ""; n2 = ""; Toast.ok(tr("تم تغيير كلمة المرور", "Password changed"))
                    } catch (e: Exception) { Toast.err(errText(e)) } finally { busy = false }
                }
            }
        }
        GlassCard {
            SectionTitle(tr("الألوان", "Colors"))
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                THEMES.forEach { t ->
                    val on = Pal.themeId == t.id
                    Column(Modifier.clickable { Pal.setTheme(ctx, t.id) }.padding(2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.size(54.dp).background(Brush.linearGradient(listOf(t.maroon, t.purple, t.blue)), CircleShape)
                                .border(if (on) 3.dp else 1.dp, if (on) Pal.text else Pal.glassBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) { if (on) Text("\u2713", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp) }
                        Spacer(Modifier.height(4.dp))
                        Text(tr(t.ar, t.en), color = if (on) Pal.text else Pal.soft, fontSize = 11.sp, maxLines = 1)
                    }
                }
            }
        }
        GlassCard {
            SectionTitle(tr("المظهر", "Theme"))
            SegTabs(listOf(tr("فاتح", "Light"), tr("داكن", "Dark")), if (Pal.dark) 1 else 0) { Pal.set(ctx, it == 1) }
            SectionTitle(tr("اللغة", "Language"))
            SegTabs(listOf("العربية", "English"), if (Lang.ar) 0 else 1) { Lang.set(ctx, it == 0) }
        }
        GradButton(tr("تواصل مع الدعم", "Contact support"), icon = Icons.Filled.Email) {
            ctx.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$SUPPORT_EMAIL")))
        }
        OutlinedButton(openHistory, Modifier.fillMaxWidth()) { Text(tr("سجل النقاط", "Points history")) }
        OutlinedButton(openTerms, Modifier.fillMaxWidth()) { Text(tr("الشروط والقواعد", "Terms and rules")) }
        OutlinedButton({
            try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://almqtrykarmbdalrhmn-ux.github.io/ghanima/privacy.html"))) }
            catch (e: Exception) { Toast.err(tr("تعذر فتح الرابط", "Could not open the link")) }
        }, Modifier.fillMaxWidth()) { Text(tr("سياسة الخصوصية", "Privacy Policy")) }
        OutlinedButton(logout, Modifier.fillMaxWidth()) { Text(tr("تسجيل الخروج", "Log out")) }
        DeleteAccountButton(logout)
        val dev = deviceId(ctx)
        if (dev.isNotBlank()) Text(
            tr("معرّف الجهاز: ", "Device ID: ") + dev, color = Pal.soft.copy(alpha = 0.4f), fontSize = 11.sp,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 16.dp)
        )
    }
}

/** Shows the saved phone number (masked) or lets an older account add one (needed for password recovery). */
@Composable fun PhoneCard(me: JSONObject?) {
    val scope = rememberCoroutineScope()
    val saved = me?.str("phone_mask") ?: ""
    var added by remember { mutableStateOf(false) }
    var ph by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    GlassCard {
        SectionTitle(tr("رقم الهاتف", "Phone number"))
        if (saved.isNotBlank() || added) {
            Text(if (saved.isNotBlank()) saved else tr("تم حفظ الرقم", "Saved"), color = Pal.text, fontWeight = FontWeight.Bold)
            Text(tr("يُستخدم لاستعادة كلمة المرور", "Used to recover your password"), color = Pal.soft, fontSize = 12.sp)
        } else {
            Text(tr("أضف رقم هاتفك لتتمكن من استعادة كلمة المرور", "Add your phone number so you can recover your password"), color = Pal.soft, fontSize = 13.sp)
            OutlinedTextField(ph, { ph = it }, label = { Text(tr("رقم الهاتف", "Phone number")) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            OutlinedTextField(pw, { pw = it }, label = { Text(tr("كلمة المرور الحالية", "Current password")) }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            Spacer(Modifier.height(12.dp))
            GradButton(tr("حفظ الرقم", "Save number"), enabled = !busy) {
                scope.launch {
                    busy = true
                    try { Api.call("POST", "/me/phone", JSONObject().put("phone", ph.trim()).put("password", pw)); added = true; Toast.ok(tr("تم حفظ رقم الهاتف", "Phone number saved")) }
                    catch (e: Exception) { Toast.err(errText(e)) } finally { busy = false }
                }
            }
        }
    }
}

@Composable fun DeleteAccountButton(logout: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var open by remember { mutableStateOf(false) }
    var pw by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    OutlinedButton({ pw = ""; open = true }, Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF5C70))) { Text(tr("حذف حسابي", "Delete my account")) }
    if (open) AlertDialog(
        onDismissRequest = { if (!busy) open = false }, containerColor = Pal.dialog,
        title = { Text(tr("حذف الحساب نهائياً", "Delete account permanently"), color = Pal.text) },
        text = {
            Column {
                Text(tr("سيتم حذف بياناتك الشخصية وستفقد نقاطك نهائياً، ولا يمكن التراجع. أدخل كلمة المرور للتأكيد.", "Your personal data will be erased and your points lost permanently. This cannot be undone. Enter your password to confirm."), color = Pal.soft)
                OutlinedTextField(pw, { pw = it }, label = { Text(tr("كلمة المرور", "Password")) }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth().padding(top = 10.dp))
            }
        },
        confirmButton = {
            Button(enabled = !busy && pw.isNotBlank(), onClick = {
                scope.launch {
                    busy = true
                    try {
                        Api.call("POST", "/me/delete", JSONObject().put("password", pw))
                        open = false; Session.save(ctx, null); logout(); Toast.ok(tr("تم حذف حسابك", "Your account was deleted"))
                    } catch (e: Exception) { Toast.err(errText(e)) } finally { busy = false }
                }
            }) { Text(tr("حذف", "Delete")) }
        },
        dismissButton = { TextButton({ open = false }) { Text(tr("إلغاء", "Cancel")) } }
    )
}

@Composable fun TermsScreen(back: () -> Unit) {
    val rules = listOf(
        "استخدام أي برامج خارجية أو تحايل على الإعلانات يؤدي إلى حظر الحساب." to "Using any external software or tricking the ads leads to an account ban.",
        "في حال المخالفة لن يصلك أي شحن وتسقط نقاطك." to "In case of violation you will receive no top-ups and your points are forfeited.",
        "حساب واحد لكل شخص." to "One account per person.",
        "تأكد من صحة ID حسابك، فالشحن لـ ID خاطئ مسؤوليتك." to "Make sure your account ID is correct; top-ups to a wrong ID are your responsibility.",
        "يتم الشحن يدوياً، فقد يتأخر تنفيذ الطلبات." to "Top-ups are done manually, so orders may be delayed.",
        "عند رفض الطلب تعود نقاطك تلقائياً." to "When an order is rejected, your points are returned automatically.",
        "التطبيق غير تابع لـ PUBG ولا Free Fire." to "The app is not affiliated with PUBG or Free Fire."
    )
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Pal.text) }
            Text(tr("الشروط والقواعد", "Terms and rules"), color = Pal.text, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(rules.size) { i -> GlassCard { Text("${i + 1}. " + tr(rules[i].first, rules[i].second), color = Pal.text) } }
        }
    }
}

@Composable fun Admin(logout: () -> Unit) {
    val scope = rememberCoroutineScope()
    var orders by remember { mutableStateOf(listOf<JSONObject>()) }
    var confirm by remember { mutableStateOf<Pair<JSONObject, String>?>(null) }
    var msgFor by remember { mutableStateOf<JSONObject?>(null) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    suspend fun load(silent: Boolean = false) { try { orders = Api.arr("GET", "/admin/orders").list() } catch (e: Exception) { if (!silent) Toast.err(errText(e)) } }
    LaunchedEffect(Unit) { while (true) { load(true); delay(15000) } }
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("لوحة الإدارة", "Admin panel"), color = Pal.text, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, modifier = Modifier.weight(1f))
            IconButton({ scope.launch { load() } }) { Icon(Icons.Filled.Refresh, null, tint = Pal.text) }
            TextButton(logout) { Text(tr("خروج", "Log out")) }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(orders) { o ->
                val final = o.optString("status") in listOf("completed", "rejected")
                GlassCard {
                    val unit = if (o.optString("game") == "pubg") "UC" else "Diamonds"
                    Text("${o.optInt("amount")} $unit · ${o.optString("cost")} pts", color = Pal.text, fontWeight = FontWeight.ExtraBold)
                    Text(o.optString("email"), color = Pal.soft, fontSize = 13.sp)
                    Text("ID: ${o.optString("player_id")}", color = Pal.text)
                    Text(o.optString("status"), color = if (final) Pal.soft else PURPLE, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button({ confirm = o to "completed" }, Modifier.weight(1f), enabled = !final) { Text(tr("تنفيذ", "Execute"), fontSize = 12.sp) }
                        OutlinedButton({ confirm = o to "rejected" }, Modifier.weight(1f), enabled = !final) { Text(tr("رفض", "Reject"), fontSize = 12.sp) }
                        OutlinedButton({ msgFor = o; title = ""; body = "" }, Modifier.weight(1f)) { Text(tr("رسالة", "Message"), fontSize = 12.sp) }
                    }
                }
            }
        }
    }
    confirm?.let { (o, st) ->
        AlertDialog(onDismissRequest = { confirm = null }, containerColor = Pal.dialog,
            title = { Text(if (st == "completed") tr("تأكيد التنفيذ؟", "Confirm execution?") else tr("تأكيد الرفض؟", "Confirm rejection?"), color = Pal.text) },
            text = { Text("${o.optString("email")} · ID ${o.optString("player_id")}", color = Pal.soft) },
            confirmButton = { Button({
                scope.launch {
                    try { Api.call("POST", "/admin/orders/${o.optString("id")}/status", JSONObject().put("status", st)); confirm = null; load() }
                    catch (e: Exception) { Toast.err(errText(e)) }
                }
            }) { Text(tr("تأكيد", "Confirm")) } },
            dismissButton = { TextButton({ confirm = null }) { Text(tr("إلغاء", "Cancel")) } })
    }
    msgFor?.let { o ->
        AlertDialog(onDismissRequest = { msgFor = null }, containerColor = Pal.dialog,
            title = { Text(tr("رسالة للمستخدم", "Message to user"), color = Pal.text) },
            text = { Column {
                OutlinedTextField(title, { title = it }, label = { Text(tr("العنوان", "Title")) }, singleLine = true)
                OutlinedTextField(body, { body = it }, label = { Text(tr("الرسالة", "Message")) })
            } },
            confirmButton = { Button({
                scope.launch {
                    try { Api.call("POST", "/admin/notify", JSONObject().put("user_id", o.optString("user_id")).put("title", title).put("body", body)); msgFor = null; Toast.ok(tr("أُرسلت الرسالة", "Message sent")) }
                    catch (e: Exception) { Toast.err(errText(e)) }
                }
            }) { Text(tr("إرسال", "Send")) } },
            dismissButton = { TextButton({ msgFor = null }) { Text(tr("إلغاء", "Cancel")) } })
    }
}
