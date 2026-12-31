package com.zerox.medistock
import android.os.Bundle
import android.content.Context
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zerox.medistock.data.*
import kotlinx.coroutines.launch
import java.util.Locale

private val Green = Color(0xFF00D98B)
private val Bg = Color(0xFF080B0A)
private val DarkSurface = Color(0xFF151E19)
private val MutedText = Color(0xFF89968F)
private val Crimson = Color(0xFFFF626B)

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  val dao = MedicineDatabase.get(this).dao()
  val prefs = getSharedPreferences("stock_x_settings", MODE_PRIVATE)
  setContent {
   var darkMode by remember { mutableStateOf(prefs.getBoolean("dark_mode", true)) }
   val scheme = if (darkMode) darkColorScheme(primary = Green, onPrimary = Color(0xFF002116), secondary = Color(0xFF6DE7B4), background = Bg, onBackground = Color(0xFFF4F7F5), surface = DarkSurface, onSurface = Color(0xFFF4F7F5), surfaceVariant = Color(0xFF202B25), onSurfaceVariant = MutedText, outline = Color(0xFF34443B), error = Crimson) else lightColorScheme(primary = Color(0xFF087A53), onPrimary = Color.White, background = Color(0xFFF3F7F4), onBackground = Color(0xFF14221B), surface = Color.White, onSurface = Color(0xFF14221B), surfaceVariant = Color(0xFFE7EFEA), onSurfaceVariant = Color(0xFF62736A), outline = Color(0xFFD3DED7))
   MaterialTheme(colorScheme = scheme) {
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(5000); showSplash = false }
    var introSeen by remember { mutableStateOf(prefs.getBoolean("intro_seen", false)) }
    var startProfileSetup by remember { mutableStateOf(false) }
    var guestExplored by remember { mutableStateOf(prefs.getBoolean("guest_explored", false)) }
    var profileCreated by remember { mutableStateOf(prefs.getBoolean("profile_created", false)) }
    var guestSession by remember { mutableStateOf(false) }
    if (showSplash) StockXSplash()
    else if (!introSeen) StockXOnboarding(
     onGetStarted = { introSeen = true; startProfileSetup = true; prefs.edit().putBoolean("intro_seen", true).apply() },
     onGuest = { introSeen = true; guestExplored = true; guestSession = true; prefs.edit().putBoolean("intro_seen", true).putBoolean("guest_explored", true).apply() }
    )
    else if (startProfileSetup && !profileCreated) ProfileSetup(
     onComplete = { owner, shop ->
      prefs.edit().putBoolean("profile_created", true).putString("owner_name", owner).putString("shop_name", shop).apply()
      profileCreated = true
     }
    )
    else if (!guestExplored && !profileCreated) GuestWelcome(
     onExplore = { guestExplored = true; guestSession = true; prefs.edit().putBoolean("guest_explored", true).apply() },
     onCreateAccount = { guestExplored = true; prefs.edit().putBoolean("guest_explored", true).apply() }
    )
    else if (!profileCreated && !guestSession) ProfileSetup(
     onComplete = { owner, shop ->
      prefs.edit().putBoolean("profile_created", true).putString("owner_name", owner).putString("shop_name", shop).apply()
      profileCreated = true
     }
    )
    else MediStockApp(this@MainActivity, dao, darkMode, prefs) { enabled -> darkMode = enabled; prefs.edit().putBoolean("dark_mode", enabled).apply() }
   }
  }
 }
}

@Composable
private fun StockXOnboarding(onGetStarted: () -> Unit, onGuest: () -> Unit) {
 val dark = Color(0xFF020906)
 val emerald = Color(0xFF00E99A)
 Box(
  Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF010403), Color(0xFF03150E), Color(0xFF010604)))).padding(horizontal = 27.dp),
  contentAlignment = Alignment.Center
 ) {
  Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
   Spacer(Modifier.weight(0.65f))
   Box(Modifier.size(278.dp), contentAlignment = Alignment.Center) {
    Box(Modifier.size(260.dp).background(Brush.radialGradient(listOf(Color(0x4400E99A), Color(0x1600D98B), Color.Transparent)), CircleShape))
    Box(Modifier.offset(x = 88.dp, y = 65.dp).size(68.dp, 25.dp).rotate(-35f).background(Brush.horizontalGradient(listOf(Color(0xFF00B879), Color(0xFF5BFFD0))), RoundedCornerShape(50)))
    Box(Modifier.offset(x = (-92).dp, y = 65.dp).size(54.dp, 22.dp).rotate(18f).background(Color(0xFFE7F4EF), RoundedCornerShape(50)))
    Box(Modifier.offset(x = 94.dp, y = (-24).dp).size(45.dp, 18.dp).rotate(-32f).background(Brush.horizontalGradient(listOf(Color(0xFF00B879), Color(0xFFB9FFE6))), RoundedCornerShape(50)))
    Box(Modifier.offset(y = 12.dp).size(132.dp, 154.dp), contentAlignment = Alignment.TopCenter) {
     Box(Modifier.padding(top = 2.dp).size(86.dp, 27.dp).background(Brush.verticalGradient(listOf(Color(0xFF087B57), Color(0xFF00D98B))), RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp, bottomStart = 5.dp, bottomEnd = 5.dp)))
     Box(Modifier.padding(top = 24.dp).size(118.dp, 125.dp).background(Brush.linearGradient(listOf(Color(0xFF00B879), Color(0xFFE9FFF6), Color(0xFFB8E9D7))), RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) {
      Box(Modifier.size(58.dp).background(Color(0xFF087A53), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
       Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(52.dp))
      }
     }
    }
    Icon(Icons.Default.TrendingUp, null, tint = emerald, modifier = Modifier.offset(x = 105.dp, y = (-94).dp).size(47.dp))
   }
   Spacer(Modifier.height(22.dp))
   Text("Manage Your", color = Color(0xFFF4FAF6), fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
   Row(horizontalArrangement = Arrangement.Center) {
    Text("Medicine Stock ", color = Color(0xFFF4FAF6), fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
    Text("Easily", color = emerald, fontSize = 25.sp, fontWeight = FontWeight.Bold)
   }
   Spacer(Modifier.height(14.dp))
   Text("Track inventory, monitor stock and never run out of medicines.", color = Color(0xFFA7B7AE), fontSize = 14.sp, lineHeight = 21.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth(0.88f))
   Spacer(Modifier.height(26.dp))
   Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
    repeat(3) { i -> Box(Modifier.size(if (i == 0) 9.dp else 7.dp).background(if (i == 0) emerald else Color(0xFF385047), CircleShape)) }
   }
   Spacer(Modifier.weight(0.48f))
   Button(onClick = onGetStarted, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(17.dp), colors = ButtonDefaults.buttonColors(containerColor = emerald, contentColor = Color(0xFF002116))) {
    Text("Get Started", fontSize = 15.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.width(8.dp))
    Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(19.dp))
   }
   TextButton(onClick = onGuest, modifier = Modifier.padding(top = 7.dp, bottom = 22.dp)) {
    Text("Continue as Guest", color = Color(0xFFC2D0C8), fontSize = 13.sp, fontWeight = FontWeight.Medium)
   }
  }
 }
}

@Composable
private fun GuestWelcome(onExplore: () -> Unit, onCreateAccount: () -> Unit) {
 Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp), contentAlignment = Alignment.Center) {
  Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
   Box(Modifier.size(104.dp).background(Color(0xFF10271D), RoundedCornerShape(32.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Inventory2, null, tint = Green, modifier = Modifier.size(54.dp)) }
   Text("STOCK X", color = Green, fontSize = 31.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
   Text("Your shop. In control.", color = MaterialTheme.colorScheme.onBackground, fontSize = 23.sp, fontWeight = FontWeight.Bold)
   Text("Explore inventory, stock movement and reports before creating your profile.", color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
   Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
     Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Explore, null, tint = Green); Spacer(Modifier.width(10.dp)); Text("Guest preview", fontWeight = FontWeight.Bold) }
     Text("No sign-up needed to take a look around. Your locally entered demo data stays on this device.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
     Button(onClick = onExplore, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Icon(Icons.Default.ArrowForward, null); Spacer(Modifier.width(8.dp)); Text("Explore as guest") }
     TextButton(onClick = onCreateAccount, modifier = Modifier.fillMaxWidth()) { Text("I want to create my profile") }
    }
   }
   Text("DEVELOPED BY ZEROX", color = MutedText, fontSize = 11.sp, letterSpacing = 2.sp)
  }
 }
}

@Composable
private fun ProfileSetup(onComplete: (String, String) -> Unit) {
 var owner by remember { mutableStateOf("") }
 var shop by remember { mutableStateOf("") }
 Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp), verticalArrangement = Arrangement.Center) {
  Box(Modifier.size(66.dp).background(Color(0xFF10271D), RoundedCornerShape(22.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.PersonAddAlt1, null, tint = Green, modifier = Modifier.size(32.dp)) }
  Spacer(Modifier.height(22.dp))
  Text("Welcome back.", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
  Text("Create your profile to continue using STOCK X.", color = MaterialTheme.colorScheme.onSurfaceVariant)
  Spacer(Modifier.height(24.dp))
  OutlinedTextField(owner, { owner = it }, Modifier.fillMaxWidth(), label = { Text("Owner name") }, leadingIcon = { Icon(Icons.Default.Person, null) }, singleLine = true, shape = RoundedCornerShape(16.dp))
  Spacer(Modifier.height(12.dp))
  OutlinedTextField(shop, { shop = it }, Modifier.fillMaxWidth(), label = { Text("Shop name") }, leadingIcon = { Icon(Icons.Default.Store, null) }, singleLine = true, shape = RoundedCornerShape(16.dp))
  Spacer(Modifier.height(18.dp))
  Button(onClick = { onComplete(owner.trim(), shop.trim()) }, enabled = owner.isNotBlank() && shop.isNotBlank(), modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp)) { Text("Create profile & continue") }
  Text("Your guest inventory remains saved on this device.", color = MutedText, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
 }
}

@Composable
private fun MediStockApp(context: Context, dao: MedicineDao, darkMode: Boolean, prefs: android.content.SharedPreferences, onDarkModeChange: (Boolean) -> Unit) {
 val medicines by dao.observeAll().collectAsState(initial = emptyList())
 val movements by dao.observeMovements(0L, Long.MAX_VALUE).collectAsState(initial = emptyList())
 val scope = rememberCoroutineScope()
 var page by remember { mutableIntStateOf(0) }
 var addOpen by remember { mutableStateOf(false) }
 var selected by remember { mutableStateOf<MedicineEntity?>(null) }
 var mode by remember { mutableStateOf("IN") }
 var search by remember { mutableStateOf("") }
 Scaffold(containerColor = MaterialTheme.colorScheme.background,
  floatingActionButton = { if (page == 1) FloatingActionButton(onClick = { addOpen = true }, containerColor = Green, contentColor = Color.White) { Icon(Icons.Default.Add, "Add medicine") } },
  bottomBar = { NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
   val labels = listOf("Home", "Inventory", "Shortlist", "More")
   val icons = listOf(Icons.Default.Home, Icons.Default.Inventory2, Icons.Default.ShoppingCart, Icons.Default.MoreHoriz)
   labels.forEachIndexed { i, label -> NavigationBarItem(selected = page == i, onClick = { page = i }, icon = { Icon(icons[i], label) }, label = { Text(label) }) }
  } }
 ) { pad ->
  when (page) {
   0 -> HomeScreen(medicines, movements, Modifier.padding(pad), { page = 1 }, { addOpen = true }, prefs.getString("owner_name", "Owner") ?: "Owner", prefs.getString("shop_name", "My Shop") ?: "My Shop")
   1 -> InventoryScreen(medicines, search, { search = it }, Modifier.padding(pad), { page = 0 }, { item, action -> selected = item; mode = action })
   2 -> ShortlistScreen(dao, medicines, Modifier.padding(pad))
   3 -> MoreScreen(Modifier.padding(pad), darkMode, onDarkModeChange, { page = 4 }, { page = 5 }, prefs.getString("owner_name", "Owner") ?: "Owner", prefs.getString("shop_name", "My Shop") ?: "My Shop")
   4 -> MonthlyReportScreen(context, dao, medicines) { page = 3 }
   5 -> DailyShortlistReportsScreen(dao, Modifier.padding(pad)) { page = 3 }
  }
 }
 if (addOpen) AddMedicineDialog({ addOpen = false }) { n, s, c, p, q, min ->
  scope.launch { dao.insert(MedicineEntity(name = n, strength = s, company = c, unitPrice = p, quantity = q, minimumStock = min)) }
  addOpen = false
 }
 selected?.let { item -> StockDialog(item, mode, { selected = null }) { amount ->
  val updated = if (mode == "IN") item.quantity + amount else item.quantity - amount
  scope.launch {
   dao.saveMovementAndQty(
    StockMovementEntity(medicineId = item.id, medicineName = item.name, movementType = mode, quantity = amount, unitPrice = item.unitPrice, totalAmount = amount * item.unitPrice),
    updated
   )
  }
  selected = null
 } }
}

@Composable
private fun HomeScreen(data: List<MedicineEntity>, movements: List<StockMovementEntity>, modifier: Modifier, inventory: () -> Unit, add: () -> Unit, ownerName: String, shopName: String) {
 val lowItems = data.filter { it.quantity <= it.minimumStock }
 val low = lowItems.size
 val value = data.sumOf { it.quantity * it.unitPrice }
 val todayStart = remember { java.util.Calendar.getInstance().apply { set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0); set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0) }.timeInMillis }
 val today = movements.filter { it.occurredAt >= todayStart }
 val stockIn = today.filter { it.movementType.equals("IN", true) }.sumOf { it.quantity }
 val stockOut = today.filter { it.movementType.equals("OUT", true) }.sumOf { it.quantity }
 val recent = movements.sortedByDescending { it.occurredAt }.take(4)
 val emerald = Color(0xFF00E99A)
 val soft = Color(0xFF9AA9A1)
 LazyColumn(modifier.fillMaxSize().background(Color(0xFF050908)).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(15.dp), contentPadding = PaddingValues(top = 22.dp, bottom = 24.dp)) {
  item {
   Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    Column(Modifier.weight(1f)) {
     Text("GOOD DAY, ${ownerName.uppercase()}", color = Color(0xFF55D8A6), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp)
     Spacer(Modifier.height(5.dp))
     Text("Your dashboard", color = Color(0xFFF1F7F3), fontSize = 27.sp, fontWeight = FontWeight.Bold)
     Text("Here's what's happening in your shop.", color = soft, fontSize = 13.sp)
    }
    Box(Modifier.size(46.dp).background(Color(0xFF10241A), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Store, null, tint = emerald, modifier = Modifier.size(23.dp)) }
   }
  }
  item {
   Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF07583D), Color(0xFF06261B), Color(0xFF07130E))), RoundedCornerShape(23.dp)).padding(20.dp)) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
     Text("ACTIVE SHOP", color = Color(0xFFB8D5C6), fontSize = 10.sp, letterSpacing = 1.3.sp, modifier = Modifier.weight(1f))
     Row(Modifier.background(Color(0x3329DFA0), RoundedCornerShape(30.dp)).padding(horizontal = 11.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(7.dp).background(emerald, CircleShape)); Spacer(Modifier.width(6.dp)); Text("ACTIVE", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold) }
    }
    Spacer(Modifier.height(17.dp))
    Text(shopName, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(16.dp))
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x3348A987)))
    Spacer(Modifier.height(13.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
     Column { Text("MEDICINES", color = Color(0xFFB8D5C6), fontSize = 9.sp, letterSpacing = 1.sp); Text(data.size.toString(), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.SemiBold) }
     Column { Text("LOW STOCK", color = Color(0xFFB8D5C6), fontSize = 9.sp, letterSpacing = 1.sp); Text(low.toString(), color = Color(0xFFFFC16B), fontSize = 21.sp, fontWeight = FontWeight.SemiBold) }
    }
   }
  }
  item {
   Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text("Stock overview", color = Color(0xFFF0F6F2), fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); Text("LIVE SUMMARY", color = Color(0xFF56D8A7), fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp) }
   Spacer(Modifier.height(10.dp))
   Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { HomeMetricCard("Stock value", "৳" + String.format(Locale.US, "%.0f", value), Icons.Default.AccountBalanceWallet, Modifier.weight(1f)); HomeMetricCard("Total items", data.size.toString(), Icons.Default.Medication, Modifier.weight(1f)) }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { HomeMetricCard("Low stock", low.toString(), Icons.Default.WarningAmber, Modifier.weight(1f), low > 0); HomeMetricCard("Boxes in hand", data.sumOf { it.quantity }.toString(), Icons.Default.Inventory2, Modifier.weight(1f)) }
   }
  }
  item {
   Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text("Today's Activity", color = Color(0xFFF0F6F2), fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); Text("TODAY", color = soft, fontSize = 9.sp, letterSpacing = 1.sp) }
   Spacer(Modifier.height(10.dp))
   Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { HomeActivityCard("Stock In", "+$stockIn", Icons.Default.TrendingUp, Color(0xFF35DFA1), Modifier.weight(1f)); HomeActivityCard("Stock Out", "-$stockOut", Icons.Default.TrendingDown, Color(0xFFFF737B), Modifier.weight(1f)) }
  }
  item {
   Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text("Quick actions", color = Color(0xFFF0F6F2), fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); Text("SHORTCUTS", color = soft, fontSize = 9.sp, letterSpacing = 1.sp) }
   Spacer(Modifier.height(10.dp))
   Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { HomeQuickAction("Add medicine", "Register new stock item", Icons.Default.Add, add, Modifier.weight(1f)); HomeQuickAction("Inventory", "Browse all medicines", Icons.Default.Inventory2, inventory, Modifier.weight(1f)) }
  }
  item {
   Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    Column(Modifier.weight(1f)) { Text("Needs attention", color = Color(0xFFF0F6F2), fontSize = 18.sp, fontWeight = FontWeight.Bold); Text("Medicines running low", color = soft, fontSize = 12.sp) }
    TextButton(onClick = inventory) { Text("View all", color = Color(0xFF55D8A6)) }
   }
   if (lowItems.isEmpty()) HomeNotice("All medicines are sufficiently stocked.", "No low-stock alerts right now.", Icons.Default.CheckCircle)
   else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { lowItems.take(3).forEach { med ->
    Row(Modifier.fillMaxWidth().background(Color(0xFF111917), RoundedCornerShape(15.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
     Box(Modifier.size(42.dp).background(Color(0xFF342719), RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Medication, null, tint = Color(0xFFFFB65C)) }
     Spacer(Modifier.width(10.dp))
     Column(Modifier.weight(1f)) { Text(med.name + if (med.strength.isNotBlank()) " " + med.strength else "", color = Color(0xFFF1F6F2), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1); Text(med.company.ifBlank { "Medicine stock" }, color = soft, fontSize = 10.sp, maxLines = 1) }
     Column(horizontalAlignment = Alignment.End) { Text("${med.quantity} left", color = Color(0xFFFFB65C), fontSize = 12.sp, fontWeight = FontWeight.Bold); Text("Min ${med.minimumStock}", color = soft, fontSize = 10.sp) }
    }
   } }
  }
  item {
   Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text("Recent activity", color = Color(0xFFF0F6F2), fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); Text("LATEST", color = soft, fontSize = 9.sp, letterSpacing = 1.sp) }
   Spacer(Modifier.height(9.dp))
   if (recent.isEmpty()) HomeNotice("No stock activity yet.", "Your stock movements will appear here.", Icons.Default.History)
   else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { recent.forEach { move ->
    val isIn = move.movementType.equals("IN", true)
    Row(Modifier.fillMaxWidth().background(Color(0xFF111917), RoundedCornerShape(14.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
     Box(Modifier.size(38.dp).background(if (isIn) Color(0xFF103526) else Color(0xFF351D22), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) { Icon(if (isIn) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward, null, tint = if (isIn) Color(0xFF39DFA2) else Color(0xFFFF777F)) }
     Spacer(Modifier.width(10.dp))
     Column(Modifier.weight(1f)) { Text(move.medicineName, color = Color(0xFFF1F6F2), fontSize = 12.sp, fontWeight = FontWeight.SemiBold); Text(if (isIn) "Stock In" else "Stock Out", color = soft, fontSize = 10.sp) }
     Text((if (isIn) "+" else "-") + move.quantity, color = if (isIn) Color(0xFF39DFA2) else Color(0xFFFF777F), fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
   } }
  }
 }
}

@Composable
private fun HomeMetricCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, warning: Boolean = false) {
 Column(modifier.background(Color(0xFF111917), RoundedCornerShape(18.dp)).border(1.dp, Color(0xFF1D2923), RoundedCornerShape(18.dp)).padding(14.dp)) {
  Box(Modifier.size(38.dp).background(if (warning) Color(0xFF38291A) else Color(0xFF123529), RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = if (warning) Color(0xFFFFB65C) else Color(0xFF35DFA1), modifier = Modifier.size(20.dp)) }
  Spacer(Modifier.height(12.dp))
  Text(value, color = Color(0xFFF3F8F5), fontSize = 21.sp, fontWeight = FontWeight.Bold, maxLines = 1)
  Spacer(Modifier.height(4.dp))
  Text(label, color = Color(0xFF9AA9A1), fontSize = 11.sp)
 }
}

@Composable
private fun HomeActivityCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, modifier: Modifier) {
 Row(modifier.background(Color(0xFF111917), RoundedCornerShape(15.dp)).border(1.dp, Color(0xFF1D2923), RoundedCornerShape(15.dp)).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
  Icon(icon, null, tint = tint, modifier = Modifier.size(23.dp))
  Spacer(Modifier.width(9.dp))
  Column { Text(label, color = Color(0xFF9AA9A1), fontSize = 10.sp); Text(value, color = Color(0xFFF2F7F4), fontSize = 17.sp, fontWeight = FontWeight.Bold) }
 }
}

@Composable
private fun HomeQuickAction(label: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, modifier: Modifier) {
 Row(modifier.clip(RoundedCornerShape(15.dp)).background(Color(0xFF111917)).clickable(onClick = onClick).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
  Box(Modifier.size(42.dp).background(Color(0xFF123529), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Color(0xFF35DFA1)) }
  Spacer(Modifier.width(9.dp))
  Column(Modifier.weight(1f)) { Text(label, color = Color(0xFFF1F6F2), fontSize = 12.sp, fontWeight = FontWeight.SemiBold); Text(subtitle, color = Color(0xFF9AA9A1), fontSize = 9.sp, maxLines = 2) }
 }
}

@Composable
private fun HomeNotice(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
 Row(Modifier.fillMaxWidth().background(Color(0xFF111917), RoundedCornerShape(15.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
  Icon(icon, null, tint = Color(0xFF35DFA1), modifier = Modifier.size(24.dp))
  Spacer(Modifier.width(10.dp))
  Column { Text(title, color = Color(0xFFF1F6F2), fontSize = 12.sp, fontWeight = FontWeight.SemiBold); Text(subtitle, color = Color(0xFF9AA9A1), fontSize = 10.sp) }
 }
}

@Composable
private fun InventoryScreen(data: List<MedicineEntity>, search: String, onSearch: (String) -> Unit, modifier: Modifier, onBack: () -> Unit, onStock: (MedicineEntity, String) -> Unit) {
 var selectedFilter by remember { mutableStateOf("All") }
 var lowFirst by remember { mutableStateOf(false) }
 val lowCount = data.count { it.quantity <= it.minimumStock }
 val inStockCount = data.size - lowCount
 val matching = data.filter { it.name.contains(search, true) || it.company.contains(search, true) || it.strength.contains(search, true) }
 val filtered = matching.filter {
  when (selectedFilter) {
   "In Stock" -> it.quantity > it.minimumStock
   "Low Stock" -> it.quantity <= it.minimumStock
   else -> true
  }
 }.let { list -> if (lowFirst) list.sortedBy { if (it.quantity <= it.minimumStock) 0 else 1 } else list }
 Column(modifier.fillMaxSize().background(Color(0xFF050908)).padding(horizontal = 16.dp)) {
  Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
   IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) { Icon(Icons.Default.ArrowBack, "Back", tint = Color(0xFFEAF5EF)) }
   Text("Inventory", color = Color(0xFFF3F8F5), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
   Spacer(Modifier.size(40.dp))
  }
  Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
   OutlinedTextField(
    value = search, onValueChange = onSearch,
    modifier = Modifier.weight(1f).height(48.dp),
    placeholder = { Text("Search medicines...", color = Color(0xFF8B9991), fontSize = 13.sp) },
    leadingIcon = { Icon(Icons.Default.Search, null, tint = Color(0xFF9BAAA2), modifier = Modifier.size(19.dp)) },
    singleLine = true, shape = RoundedCornerShape(13.dp),
    colors = OutlinedTextFieldDefaults.colors(
     focusedContainerColor = Color(0xFF111917), unfocusedContainerColor = Color(0xFF111917),
     focusedBorderColor = Color(0xFF26362F), unfocusedBorderColor = Color(0xFF26362F),
     focusedTextColor = Color(0xFFF0F6F2), unfocusedTextColor = Color(0xFFF0F6F2),
     cursorColor = Green
    )
   )
   Spacer(Modifier.width(9.dp))
   IconButton(onClick = { lowFirst = !lowFirst }, modifier = Modifier.size(48.dp).background(Color(0xFF111917), RoundedCornerShape(13.dp)).border(1.dp, Color(0xFF26362F), RoundedCornerShape(13.dp))) {
    Icon(Icons.Default.FilterList, "Prioritize low stock", tint = if (lowFirst) Green else Color(0xFFB7C4BD))
   }
  }
  Spacer(Modifier.height(16.dp))
  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
   listOf("All" to data.size, "In Stock" to inStockCount, "Low Stock" to lowCount).forEach { (label, count) ->
    val active = selectedFilter == label
    Box(
     Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(10.dp))
      .background(if (active) Green else Color(0xFF151D19))
      .border(1.dp, if (active) Green else Color(0xFF26332D), RoundedCornerShape(10.dp))
      .clickable { selectedFilter = label },
     contentAlignment = Alignment.Center
    ) {
     Text("$label ($count)", color = if (active) Color(0xFF002116) else Color(0xFFD0DAD4), fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
    }
   }
  }
  Spacer(Modifier.height(14.dp))
  if (filtered.isEmpty()) {
   Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(Modifier.padding(top = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
     Box(Modifier.size(64.dp).background(Color(0xFF10241A), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Inventory2, null, tint = Green, modifier = Modifier.size(30.dp)) }
     Spacer(Modifier.height(12.dp))
     Text(if (search.isNotBlank()) "No matching medicines" else if (selectedFilter == "Low Stock") "No low-stock medicines" else "No medicines yet", color = Color(0xFFE5EEE8), fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
     Text(if (search.isNotBlank()) "Try another medicine name or strength." else "Add a medicine to see it in your inventory.", color = Color(0xFF8B9991), fontSize = 12.sp)
    }
   }
  } else {
   LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
    items(filtered, key = { it.id }) { medicine ->
     InventoryReferenceCard(medicine, onStock)
    }
   }
  }
 }
}

@Composable
private fun InventoryReferenceCard(item: MedicineEntity, onStock: (MedicineEntity, String) -> Unit) {
 val low = item.quantity <= item.minimumStock
 val accent = if (low) Color(0xFFFFB65C) else Green
 Card(
  colors = CardDefaults.cardColors(containerColor = Color(0xFF111917)),
  shape = RoundedCornerShape(15.dp),
  modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF1D2923), RoundedCornerShape(15.dp))
 ) {
  Row(Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
   Box(Modifier.size(48.dp).background(if (low) Color(0xFF292116) else Color(0xFF142820), RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
    Box(Modifier.size(27.dp, 35.dp).background(Brush.linearGradient(if (low) listOf(Color(0xFFFFD48B), Color(0xFFB77B32)) else listOf(Color(0xFFBCE8F5), Color(0xFF438DB5))), RoundedCornerShape(4.dp)), contentAlignment = Alignment.Center) {
     Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
      Box(Modifier.fillMaxWidth().height(4.dp).background(if (low) Color(0xFF8E5523) else Color(0xFF17658B)))
      Spacer(Modifier.height(4.dp))
      Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(14.dp))
     }
    }
   }
   Spacer(Modifier.width(11.dp))
   Column(Modifier.weight(1f)) {
    Text(item.name + if (item.strength.isNotBlank()) " " + item.strength else "", color = Color(0xFFF1F6F2), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    Text("Stock: ${item.quantity} pcs", color = Color(0xFF9BA9A1), fontSize = 11.sp)
    if (item.company.isNotBlank()) Text(item.company, color = Color(0xFF75857B), fontSize = 10.sp, maxLines = 1)
   }
   Spacer(Modifier.width(6.dp))
   Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(7.dp)) {
    Box(Modifier.background(if (low) Color(0xFF3A2918) else Color(0xFF0D3023), RoundedCornerShape(8.dp)).padding(horizontal = 9.dp, vertical = 5.dp)) {
     Text(if (low) "Low Stock" else "In Stock", color = if (low) Color(0xFFFFB65C) else Color(0xFF39E6A5), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
     TextButton(onClick = { onStock(item, "OUT") }, contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp), modifier = Modifier.height(27.dp)) { Text("OUT", color = Color(0xFFFF8585), fontSize = 9.sp) }
     TextButton(onClick = { onStock(item, "IN") }, contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp), modifier = Modifier.height(27.dp)) { Text("IN", color = Green, fontSize = 9.sp) }
    }
   }
  }
 }
}

@Composable
private fun MedicineCard(item: MedicineEntity, onStock: (MedicineEntity, String) -> Unit) {
 Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth()) {
  Column(Modifier.padding(14.dp)) {
   Row(verticalAlignment = Alignment.CenterVertically) {
    Column(Modifier.weight(1f)) { Text(item.name, fontWeight = FontWeight.Bold, fontSize = 16.sp); Text(listOf(item.strength, item.company).filter { it.isNotBlank() }.joinToString(" • "), color = Color.Gray, fontSize = 12.sp) }
    Text(if (item.quantity <= item.minimumStock) "LOW STOCK" else "IN STOCK", color = if (item.quantity <= item.minimumStock) Color(0xFFB45A19) else Green, fontSize = 10.sp, fontWeight = FontWeight.Bold)
   }
   Spacer(Modifier.height(10.dp))
   Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
    Column { Text("Qty: " + item.quantity, fontWeight = FontWeight.SemiBold); Text("৳" + String.format(Locale.US, "%.2f", item.unitPrice) + " / unit", color = Color.Gray, fontSize = 12.sp) }
    Row { OutlinedButton(onClick = { onStock(item, "OUT") }) { Text("OUT") }; Spacer(Modifier.width(5.dp)); Button(onClick = { onStock(item, "IN") }) { Text("IN") } }
   }
  }
 }
}

@Composable
private fun ShortlistScreen(dao: MedicineDao, medicines: List<MedicineEntity>, modifier: Modifier) {
 var today by remember { mutableStateOf(java.time.LocalDate.now().toString()) }
 var dailyList by remember { mutableStateOf<DailyPurchaseListEntity?>(null) }
 val scope = rememberCoroutineScope()
 var query by remember { mutableStateOf("") }
 var selectedMedicine by remember { mutableStateOf<MedicineEntity?>(null) }
 var quantity by remember { mutableStateOf("1") }
 var estimatedPrice by remember { mutableStateOf("0") }
 var purchaseTarget by remember { mutableStateOf<DailyPurchaseItemEntity?>(null) }
 var actualQty by remember { mutableStateOf("1") }
 var actualPrice by remember { mutableStateOf("0") }
 var syncMode by remember { mutableStateOf("MANUAL") }
 val catalog by dao.searchCatalog(query.trim().lowercase(), query.trim().lowercase()).collectAsState(initial = emptyList())
 LaunchedEffect(Unit) { while (true) { kotlinx.coroutines.delay(30_000); val currentDate = java.time.LocalDate.now().toString(); if (currentDate != today) today = currentDate } }
 LaunchedEffect(today) { dailyList = dao.ensureDailyList(today, System.currentTimeMillis()) }
 val listId = dailyList?.id ?: 0L
 val dailyItems by dao.observeDailyItems(listId).collectAsState(initial = emptyList())
 val estimatedTotal = dailyItems.filter { it.purchaseStatus != "CANCELLED" }.sumOf { it.quantity * it.estimatedUnitPrice }
 val actualTotal = dailyItems.sumOf { it.purchasedQuantity * it.actualUnitPrice }
 val suggestions = medicines.filter { query.isNotBlank() && (it.name.contains(query, true) || it.strength.contains(query, true)) }.take(6)
 val matchingCatalog = catalog.filter { query.isNotBlank() && it.name.contains(query, true) }
 Column(modifier.fillMaxSize().background(Color(0xFF050908)).padding(horizontal = 16.dp)) {
  Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 5.dp), verticalAlignment = Alignment.CenterVertically) {
   Column(Modifier.weight(1f)) {
    Text("DAILY PURCHASE PLANNER", color = Color(0xFF55D8A6), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
    Text("Shortlist", color = Color(0xFFF1F7F3), fontSize = 26.sp, fontWeight = FontWeight.Bold)
    Text(today, color = Color(0xFF9AA9A1), fontSize = 12.sp)
   }
   Box(Modifier.background(Color(0xFF103526), RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 9.dp)) { Text("TODAY", color = Green, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
  }
  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
   DailySummaryCard("Medicines", dailyItems.size.toString(), Modifier.weight(1f))
   DailySummaryCard("Estimated", "৳" + String.format(Locale.US, "%.0f", estimatedTotal), Modifier.weight(1f))
   DailySummaryCard("Purchased", "৳" + String.format(Locale.US, "%.0f", actualTotal), Modifier.weight(1f))
  }
  Spacer(Modifier.height(15.dp))
  Text("ADD MEDICINE", color = Color(0xFF55D8A6), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
  Spacer(Modifier.height(7.dp))
  OutlinedTextField(
   value = query, onValueChange = { query = it; selectedMedicine = null }, modifier = Modifier.fillMaxWidth(),
   placeholder = { Text("Search medicine name...", color = Color(0xFF8B9991), fontSize = 13.sp) },
   leadingIcon = { Icon(Icons.Default.Search, null, tint = Green) }, singleLine = true, shape = RoundedCornerShape(13.dp),
   colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color(0xFF111917), unfocusedContainerColor = Color(0xFF111917), focusedBorderColor = Green, unfocusedBorderColor = Color(0xFF26362F), focusedTextColor = Color(0xFFF0F6F2), unfocusedTextColor = Color(0xFFF0F6F2), cursorColor = Green)
  )
  if (query.isNotBlank() && selectedMedicine == null && (suggestions.isNotEmpty() || matchingCatalog.isNotEmpty())) {
   Column(Modifier.fillMaxWidth().padding(top = 4.dp).background(Color(0xFF111917), RoundedCornerShape(12.dp))) {
    suggestions.distinctBy { it.id }.forEach { med ->
     Row(Modifier.fillMaxWidth().clickable { selectedMedicine = med; query = med.name; estimatedPrice = med.unitPrice.toString() }.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Default.Medication, null, tint = Green, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(9.dp))
      Column(Modifier.weight(1f)) { Text(med.name, color = Color.White, fontSize = 13.sp); Text(listOf(med.strength, med.company).filter { it.isNotBlank() }.joinToString(" • "), color = MutedText, fontSize = 10.sp) }
      Text("Inventory", color = Green, fontSize = 9.sp)
     }
    }
    matchingCatalog.forEach { med ->
     if (suggestions.none { it.name.equals(med.name, true) }) {
      Row(Modifier.fillMaxWidth().clickable { selectedMedicine = medicines.firstOrNull { it.name.equals(med.name, true) }; query = med.name; estimatedPrice = selectedMedicine?.unitPrice?.toString() ?: "0" }.padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
       Icon(Icons.Default.History, null, tint = Green, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(9.dp)); Text(med.name + if (med.strength.isNotBlank()) " " + med.strength else "", color = Color.White, fontSize = 13.sp)
      }
     }
    }
   }
  }
  Row(Modifier.fillMaxWidth().padding(top = 9.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
   OutlinedTextField(quantity, { quantity = it.filter(Char::isDigit) }, Modifier.weight(0.8f), label = { Text("Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Green, unfocusedBorderColor = Color(0xFF26362F)))
   OutlinedTextField(estimatedPrice, { estimatedPrice = it.filter { ch -> ch.isDigit() || ch == '.' } }, Modifier.weight(1f), label = { Text("Unit price ৳") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(12.dp), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Green, unfocusedBorderColor = Color(0xFF26362F)))
   Button(onClick = {
    val name = selectedMedicine?.name ?: query.trim()
    val qty = quantity.toIntOrNull() ?: 0
    val price = estimatedPrice.toDoubleOrNull() ?: 0.0
    val list = dailyList
    if (name.isNotBlank() && qty > 0 && list != null && list.status == "OPEN") {
     val med = selectedMedicine
     scope.launch {
      dao.insertCatalog(MedicineCatalogEntity(normalizedName = name.lowercase(), name = name, strength = med?.strength ?: "", company = med?.company ?: ""))
      dao.refreshCatalog(name.lowercase(), name, med?.strength ?: "", med?.company ?: "", System.currentTimeMillis())
      dao.addOrIncreaseDailyItem(DailyPurchaseItemEntity(listId = list.id, medicineId = med?.id, medicineName = name, strength = med?.strength ?: "", quantity = qty, estimatedUnitPrice = price))
      query = ""; quantity = "1"; estimatedPrice = "0"; selectedMedicine = null
     }
    }
   }, enabled = dailyList?.status == "OPEN" && query.isNotBlank() && (quantity.toIntOrNull() ?: 0) > 0, modifier = Modifier.height(54.dp), shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 13.dp)) { Icon(Icons.Default.Add, null); Text("Add", fontSize = 12.sp) }
  }
  Spacer(Modifier.height(16.dp))
  Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
   Text("Today's items", color = Color(0xFFF0F6F2), fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
   Text("${dailyItems.size} ITEMS", color = MutedText, fontSize = 9.sp, letterSpacing = 1.sp)
  }
  if (dailyItems.isEmpty()) {
   Box(Modifier.fillMaxWidth().padding(top = 28.dp), contentAlignment = Alignment.Center) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
     Icon(Icons.Default.ShoppingCart, null, tint = Color(0xFF4B6B5A), modifier = Modifier.size(42.dp)); Spacer(Modifier.height(8.dp))
     Text("Your shortlist is empty", color = Color(0xFFE8F0EB), fontWeight = FontWeight.SemiBold)
     Text("Search a medicine above to add today's purchase.", color = MutedText, fontSize = 11.sp)
    }
   }
  } else {
   LazyColumn(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
    items(dailyItems, key = { it.id }) { item ->
     Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF111917)), shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF1D2923), RoundedCornerShape(15.dp))) {
      Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
       Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
         Text(item.medicineName + if (item.strength.isNotBlank()) " " + item.strength else "", color = Color(0xFFF1F6F2), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
         Text("Qty ${item.quantity} • ৳${String.format(Locale.US, "%.2f", item.estimatedUnitPrice)} each", color = MutedText, fontSize = 10.sp)
        }
        val statusColor = when(item.purchaseStatus) { "PURCHASED" -> Green; "PARTIAL" -> Color(0xFFFFC16B); else -> Color(0xFF9AA9A1) }
        Text(item.purchaseStatus, color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
       }
       Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Estimate: ৳${String.format(Locale.US, "%.0f", item.quantity * item.estimatedUnitPrice)}", color = Color(0xFFD7E2DB), fontSize = 11.sp, modifier = Modifier.weight(1f))
        if (item.purchaseStatus != "PURCHASED" && dailyList?.status == "OPEN") TextButton(onClick = { purchaseTarget = item; actualQty = (item.quantity - item.purchasedQuantity).coerceAtLeast(0).toString(); actualPrice = item.estimatedUnitPrice.toString(); syncMode = item.stockSyncMode }) { Text("Record purchase", color = Green, fontSize = 10.sp) }
        if (item.purchaseStatus == "PENDING") TextButton(onClick = { scope.launch { dao.deletePendingItem(item.id) } }) { Text("Remove", color = Crimson, fontSize = 10.sp) }
       }
       if (item.purchasedQuantity > 0) {
        Text("Bought ${item.purchasedQuantity} • Actual ৳${String.format(Locale.US, "%.2f", item.actualUnitPrice)} each", color = Green, fontSize = 10.sp)
        if (!item.inventorySynced && item.medicineId != null) {
         Row(verticalAlignment = Alignment.CenterVertically) {
          Text("Not added to inventory", color = Color(0xFFFFC16B), fontSize = 10.sp, modifier = Modifier.weight(1f))
          TextButton(onClick = { scope.launch { dao.syncPurchaseToInventory(item.id, System.currentTimeMillis()) } }) { Text("Stock IN", color = Green, fontSize = 10.sp) }
         }
        } else if (item.inventorySynced) Text("Inventory updated", color = Green, fontSize = 10.sp)
       }
      }
     }
    }
   }
  }
  if (dailyList?.status == "CLOSED") Text("This day is closed. Pending items have been carried to the next day.", color = Color(0xFFFFC16B), fontSize = 11.sp, modifier = Modifier.padding(vertical = 8.dp))
 }
 if (purchaseTarget != null) {
  val target = purchaseTarget!!
  AlertDialog(onDismissRequest = { purchaseTarget = null }, title = { Text("Record purchase") }, text = {
   Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(target.medicineName, fontWeight = FontWeight.Bold)
    OutlinedTextField(actualQty, { actualQty = it.filter(Char::isDigit) }, label = { Text("Purchased quantity (remaining ${(target.quantity - target.purchasedQuantity).coerceAtLeast(0)})") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
    OutlinedTextField(actualPrice, { actualPrice = it.filter { ch -> ch.isDigit() || ch == '.' } }, label = { Text("Actual unit price ৳") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
    Text("Inventory handling", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
    Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(syncMode == "AUTO", { syncMode = "AUTO" }, enabled = target.purchasedQuantity == 0); Text("Automatic Stock IN", fontSize = 11.sp) }
    Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(syncMode == "MANUAL", { syncMode = "MANUAL" }, enabled = target.purchasedQuantity == 0); Text("Manual Stock IN", fontSize = 11.sp) }
   }
  }, confirmButton = { Button(enabled = (actualQty.toIntOrNull() ?: 0) in 1..(target.quantity - target.purchasedQuantity).coerceAtLeast(0), onClick = {
   val q = actualQty.toIntOrNull() ?: 0; val p = actualPrice.toDoubleOrNull() ?: 0.0
   scope.launch { dao.recordPurchase(target.id, q, p, syncMode, System.currentTimeMillis()) }
   purchaseTarget = null
  }) { Text("Save purchase") } }, dismissButton = { TextButton(onClick = { purchaseTarget = null }) { Text("Cancel") } })
 }
}

@Composable
private fun DailySummaryCard(title: String, value: String, modifier: Modifier) {
 Column(modifier.background(Color(0xFF111917), RoundedCornerShape(13.dp)).border(1.dp, Color(0xFF1D2923), RoundedCornerShape(13.dp)).padding(10.dp)) {
  Text(title, color = MutedText, fontSize = 9.sp); Spacer(Modifier.height(5.dp)); Text(value, color = Color(0xFFF2F7F4), fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
 }
}

@Composable
private fun MoreScreen(modifier: Modifier, darkMode: Boolean, onDarkModeChange: (Boolean) -> Unit, onReports: () -> Unit, onDailyReports: () -> Unit, ownerName: String, shopName: String) {
 val uri = LocalUriHandler.current
 LazyColumn(modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
  item { Text("Settings", fontSize = 27.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 22.dp), color = MaterialTheme.colorScheme.onBackground) }
  item {
   Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
    Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
     Box(Modifier.size(54.dp).background(Color(0xFF123A29), RoundedCornerShape(19.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Store, null, tint = Green, modifier = Modifier.size(27.dp)) }
     Spacer(Modifier.width(13.dp))
     Column(Modifier.weight(1f)) { Text(shopName, fontWeight = FontWeight.Bold, fontSize = 17.sp); Text("Owner: $ownerName", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp) }
     Icon(Icons.Default.Verified, null, tint = Green)
    }
   }
  }
  item { Text("PREFERENCES", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp) }
  item {
   Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(20.dp)) {
    ListItem(leadingContent = { Icon(Icons.Default.DarkMode, null, tint = Green) }, headlineContent = { Text("Dark mode", fontWeight = FontWeight.SemiBold) }, supportingContent = { Text(if (darkMode) "ZEROX Midnight is active" else "Switch to ZEROX Midnight") }, trailingContent = { Switch(checked = darkMode, onCheckedChange = onDarkModeChange) })
   }
  }
  item {
   Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onReports)) {
    ListItem(leadingContent = { Icon(Icons.Default.PictureAsPdf, null, tint = Green) }, headlineContent = { Text("Month-end report", fontWeight = FontWeight.SemiBold) }, supportingContent = { Text("Sales, purchases and remaining stock PDF") }, trailingContent = { Icon(Icons.Default.ChevronRight, null) })
   }
  }
  item {
   Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onDailyReports)) {
    ListItem(leadingContent = { Icon(Icons.Default.ShoppingCart, null, tint = Green) }, headlineContent = { Text("Daily shortlist reports", fontWeight = FontWeight.SemiBold) }, supportingContent = { Text("Past daily purchase lists, carry-forward and actual spend") }, trailingContent = { Icon(Icons.Default.ChevronRight, null) })
   }
  }
  item { Text("DEVELOPER", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp) }
  item {
   Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(26.dp), modifier = Modifier.fillMaxWidth()) {
    Column(Modifier.padding(18.dp)) {
     Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
       Modifier.size(88.dp).border(3.dp, Brush.linearGradient(listOf(Color(0xFF00F59B), Color(0xFF087A53))), CircleShape).padding(4.dp).clip(CircleShape),
       contentAlignment = Alignment.Center
      ) {
       Image(painter = painterResource(id = R.drawable.developer_shafin), contentDescription = "SHAFIN — STOCK X developer portrait", modifier = Modifier.fillMaxSize().clip(CircleShape))
      }
      Spacer(Modifier.width(14.dp))
      Column(Modifier.weight(1f)) {
       Text("SHAFIN", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
       Text("FOUNDER & DEVELOPER", color = Green, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.0.sp)
       Text("ZEROX • STOCK X", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
      }
      Icon(Icons.Default.Verified, null, tint = Green)
     }
     Spacer(Modifier.height(17.dp))
     Text("CONNECT WITH ME", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
     Spacer(Modifier.height(9.dp))
     Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
      DeveloperLink("Instagram", Icons.Default.CameraAlt, Modifier.weight(1f)) { uri.openUri("https://www.instagram.com/shafin_434?bqrl=MWlzOHk2eWQ0YjVqNA==") }
      DeveloperLink("Facebook", Icons.Default.People, Modifier.weight(1f)) { uri.openUri("https://www.facebook.com/share/1CR39ArkRv/") }
     }
    }
   }
  }
  item { Text("ZEROX • STOCK X 1.0.0", color = MutedText, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
 }
}

@Composable
private fun DeveloperLink(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
 Card(modifier.clickable(onClick = onClick), shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
  Row(Modifier.padding(horizontal = 12.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
   Icon(icon, null, tint = Green, modifier = Modifier.size(19.dp))
   Spacer(Modifier.width(7.dp))
   Text(label, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
  }
 }
}

@Composable
private fun StockXSplash() {
 var stage by remember { mutableIntStateOf(0) }
 LaunchedEffect(Unit) {
  delay(900)
  stage = 1
  delay(900)
  stage = 2
  delay(900)
  stage = 3
 }
 val watermarkAlpha by androidx.compose.animation.core.animateFloatAsState(
  targetValue = if (stage >= 3) 0.115f else 0f,
  animationSpec = tween(durationMillis = 1250),
  label = "developerWatermarkAlpha"
 )
 Box(
  Modifier.fillMaxSize().background(Color(0xFF070B09)),
  contentAlignment = Alignment.Center
 ) {
  if (stage >= 3) {
   Image(
    painter = painterResource(id = R.drawable.developer_shafin),
    contentDescription = "SHAFIN portrait watermark",
    contentScale = ContentScale.Crop,
    modifier = Modifier.fillMaxSize().alpha(watermarkAlpha)
   )
   Box(
    Modifier.fillMaxSize().background(
     Brush.verticalGradient(
      listOf(Color(0xE6070B09), Color(0xC9070B09), Color(0xF2070B09))
     )
    )
   )
   Box(
    Modifier.fillMaxSize().background(
     Brush.radialGradient(
      listOf(Color(0x3310D98B), Color(0x1600A86B), Color.Transparent)
     )
    )
   )
  } else {
   Box(
    Modifier.fillMaxSize().background(
     Brush.verticalGradient(
      listOf(Color(0xFF010503), Color(0xFF03150E), Color(0xFF010604))
     )
    )
   )
  }

  Box(
   Modifier.size(280.dp).background(
    Brush.radialGradient(
     listOf(Color(0x3300F59B), Color(0x1400D98B), Color.Transparent)
    ),
    CircleShape
   ),
   contentAlignment = Alignment.Center
  ) {
   Column(horizontalAlignment = Alignment.CenterHorizontally) {
    AnimatedVisibility(
     visible = stage == 0,
     enter = fadeIn(tween(650)) + scaleIn(initialScale = 0.68f, animationSpec = tween(850)),
     exit = fadeOut(tween(420)) + scaleOut(targetScale = 0.78f, animationSpec = tween(420))
    ) {
     Text("X", color = Color(0xFF00E99A), fontSize = 132.sp, fontWeight = FontWeight.Black, letterSpacing = (-8).sp)
    }

    AnimatedVisibility(
     visible = stage == 1,
     enter = fadeIn(tween(650)) + scaleIn(initialScale = 0.88f, animationSpec = tween(700)),
     exit = fadeOut(tween(380)) + scaleOut(targetScale = 0.92f, animationSpec = tween(380))
    ) {
     Row(verticalAlignment = Alignment.CenterVertically) {
      Text("STOCK ", color = Color(0xFFF5FFF9), fontSize = 39.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
      Text("X", color = Color(0xFF00E99A), fontSize = 43.sp, fontWeight = FontWeight.Black)
     }
    }

    AnimatedVisibility(
     visible = stage == 2,
     enter = fadeIn(tween(650)) + scaleIn(initialScale = 0.94f, animationSpec = tween(650)),
     exit = fadeOut(tween(420))
    ) {
     Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text("STOCK X", color = Color(0xFFF5FFF9), fontSize = 37.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp)
      Spacer(Modifier.height(13.dp))
      Box(Modifier.width(76.dp).height(2.dp).background(Color(0xFF00D98B), RoundedCornerShape(2.dp)))
      Spacer(Modifier.height(15.dp))
      Text("INVENTORY  •  CONTROL  •  MANAGEMENT", color = Color(0xFF9AA9A1), fontSize = 9.sp, letterSpacing = 1.1.sp)
     }
    }

    AnimatedVisibility(
     visible = stage >= 3,
     enter = fadeIn(tween(1050, delayMillis = 280)) + scaleIn(initialScale = 0.96f, animationSpec = tween(1150, delayMillis = 280))
    ) {
     Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
       "DEVELOPED BY",
       color = Color(0xFFD7E9E0),
       fontSize = 12.sp,
       fontWeight = FontWeight.Medium,
       letterSpacing = 3.2.sp
      )
      Spacer(Modifier.height(8.dp))
      Text(
       "ZEROX",
       color = Color(0xFF00E99A),
       fontSize = 37.sp,
       fontWeight = FontWeight.Black,
       letterSpacing = 5.sp
      )
      Spacer(Modifier.height(13.dp))
      Box(Modifier.width(62.dp).height(2.dp).background(
       Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF00E99A), Color.Transparent)),
       RoundedCornerShape(2.dp)
      ))
      Spacer(Modifier.height(12.dp))
      Text(
       "YOUR INVENTORY. YOUR CONTROL.",
       color = Color(0xFF91A79B),
       fontSize = 9.sp,
       letterSpacing = 1.2.sp
      )
     }
    }
   }
  }
 }
}

@Composable
private fun AddMedicineDialog(close: () -> Unit, save: (String, String, String, Double, Int, Int) -> Unit) {
 var name by remember { mutableStateOf("") }
 var strength by remember { mutableStateOf("") }
 var company by remember { mutableStateOf("") }
 var price by remember { mutableStateOf("0") }
 var qty by remember { mutableStateOf("0") }
 var min by remember { mutableStateOf("10") }
 AlertDialog(onDismissRequest = close, title = { Text("Add medicine") }, text = {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
   OutlinedTextField(name, { name = it }, label = { Text("Medicine name *") }, singleLine = true)
   OutlinedTextField(strength, { strength = it }, label = { Text("Strength") }, singleLine = true)
   OutlinedTextField(company, { company = it }, label = { Text("Company") }, singleLine = true)
   OutlinedTextField(price, { price = it }, label = { Text("Unit price (৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
   OutlinedTextField(qty, { qty = it }, label = { Text("Opening quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
   OutlinedTextField(min, { min = it }, label = { Text("Low-stock threshold") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
  }
 }, confirmButton = { Button(enabled = name.isNotBlank(), onClick = { save(name.trim(), strength.trim(), company.trim(), price.toDoubleOrNull() ?: 0.0, qty.toIntOrNull()?.coerceAtLeast(0) ?: 0, min.toIntOrNull()?.coerceAtLeast(0) ?: 10) }) { Text("Save") } }, dismissButton = { TextButton(onClick = close) { Text("Cancel") } })
}

@Composable
private fun StockDialog(item: MedicineEntity, mode: String, close: () -> Unit, confirm: (Int) -> Unit) {
 var amount by remember { mutableStateOf("1") }
 val number = amount.toIntOrNull() ?: 0
 AlertDialog(onDismissRequest = close, title = { Text(if (mode == "IN") "Stock in" else "Stock out") }, text = {
  Column { Text(item.name, fontWeight = FontWeight.Bold); Text("Available: " + item.quantity, color = Color.Gray); OutlinedTextField(amount, { amount = it.filter(Char::isDigit) }, label = { Text("Quantity") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)); if (mode == "OUT" && number > item.quantity) Text("Insufficient stock", color = Color.Red) }
 }, confirmButton = { Button(enabled = number > 0 && (mode == "IN" || number <= item.quantity), onClick = { confirm(number) }) { Text("Confirm") } }, dismissButton = { TextButton(onClick = close) { Text("Cancel") } })
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier) {
 Card(modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(17.dp)) { Column(Modifier.padding(15.dp)) { Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp); Text(value, color = MaterialTheme.colorScheme.primary, fontSize = 20.sp, fontWeight = FontWeight.Bold) } }
}
@Composable
private fun ActionCard(label: String, action: () -> Unit, modifier: Modifier) {
 Card(modifier.height(64.dp).clickable(onClick = action), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(15.dp)) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(label, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold) } }
}
@Composable
private fun EmptyCard(title: String, description: String) {
 Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp)) { Text(title, fontWeight = FontWeight.Bold); Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp) } }
}


@Composable
private fun DailyShortlistReportsScreen(dao: MedicineDao, modifier: Modifier, onBack: () -> Unit) {
 val lists by dao.observeDailyLists().collectAsState(initial = emptyList())
 var selectedId by remember { mutableStateOf<Long?>(null) }
 val selectedItems by dao.observeDailyItems(selectedId ?: -1L).collectAsState(initial = emptyList())
 val selectedList = lists.firstOrNull { it.id == selectedId }
 val estimate = selectedItems.sumOf { it.quantity * it.estimatedUnitPrice }
 val spent = selectedItems.sumOf { it.purchasedQuantity * it.actualUnitPrice }
 Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(horizontal = 16.dp)) {
  Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
   IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
   Column(Modifier.weight(1f)) {
    Text("SHORTLIST ARCHIVE", color = Green, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
    Text("Daily reports", fontSize = 23.sp, fontWeight = FontWeight.Bold)
   }
  }
  if (selectedList == null) {
   if (lists.isEmpty()) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
     Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Icon(Icons.Default.ReceiptLong, null, tint = Green, modifier = Modifier.size(42.dp))
      Spacer(Modifier.height(10.dp))
      Text("No daily reports yet", fontWeight = FontWeight.Bold)
      Text("Your shortlist history will appear here.", color = MutedText, fontSize = 12.sp)
     }
    }
   } else {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
     items(lists, key = { it.id }) { list ->
      Card(Modifier.fillMaxWidth().clickable { selectedId = list.id }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
       Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).background(Color(0xFF103526), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.CalendarMonth, null, tint = Green) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
         Text(list.localDate, fontWeight = FontWeight.Bold)
         Text(if (list.status == "CLOSED") "Day completed" else "Current day", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        }
        Icon(Icons.Default.ChevronRight, null, tint = Green)
       }
      }
     }
    }
   }
  } else {
   TextButton(onClick = { selectedId = null }) { Icon(Icons.Default.ArrowBack, null); Spacer(Modifier.width(5.dp)); Text("All reports") }
   Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
     Text(selectedList.localDate, fontSize = 18.sp, fontWeight = FontWeight.Bold)
     Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Estimated total", color = MutedText); Text("৳" + String.format(Locale.US, "%.2f", estimate), fontWeight = FontWeight.SemiBold) }
     Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Actual spent", color = MutedText); Text("৳" + String.format(Locale.US, "%.2f", spent), color = Green, fontWeight = FontWeight.Bold) }
     Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Remaining estimate", color = MutedText); Text("৳" + String.format(Locale.US, "%.2f", (estimate-spent).coerceAtLeast(0.0))) }
    }
   }
   Spacer(Modifier.height(12.dp))
   LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
    items(selectedItems, key = { it.id }) { item ->
     Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
      Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
       Column(Modifier.weight(1f)) {
        Text(item.medicineName + if (item.strength.isNotBlank()) " " + item.strength else "", fontWeight = FontWeight.SemiBold)
        Text("Planned: ${item.quantity} • Bought: ${item.purchasedQuantity} • ${item.purchaseStatus}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
       }
       Column(horizontalAlignment = Alignment.End) {
        Text("৳" + String.format(Locale.US, "%.2f", item.purchasedQuantity * item.actualUnitPrice), color = Green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Text("Spent", color = MutedText, fontSize = 9.sp)
       }
      }
     }
    }
   }
  }
 }
}
