package com.autowall.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.LoadAdError

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.autowall.app.ui.theme.WallpaperTheme
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyGridState
import java.io.File
import android.widget.Toast
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.autowall.app.data.CloudinaryWallpaper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize Google Mobile Ads SDK
        MobileAds.initialize(this) {}
        
        // Request storage permissions for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) 
                != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.READ_MEDIA_IMAGES), 100)
            }
        }
        
        setContent {
            WallpaperTheme {
                WallpaperApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperApp(viewModel: MainViewModel = viewModel()) {
    var selectedTab by remember { mutableStateOf(0) }
    var showDownloadedScreen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    if (showDownloadedScreen) {
        DownloadedWallpapersScreen(
            onNavigateBack = { showDownloadedScreen = false },
            onAddToRotation = { file, type ->
                scope.launch {
                    val success = WallpaperDownloadManager.addDownloadedToRotation(context, file, type)
                    if (success) {
                        viewModel.loadImages()
                        Toast.makeText(context, "Added to ${type.name} rotation", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Failed to add wallpaper", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
        return
    }
    
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        stringResource(R.string.app_name),
                        fontWeight = FontWeight.Bold
                    ) 
                },
                actions = {
                    if (selectedTab == 2) {
                        IconButton(onClick = { showDownloadedScreen = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "Downloaded")
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text("Home Screen") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    label = { Text("Lock Screen") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Star, contentDescription = null) },
                    label = { Text("Library") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            AnimatedVisibility(
                visible = selectedTab == 0,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                WallpaperScreen(
                    viewModel = viewModel,
                    type = WallpaperManagerHelper.ScreenType.HOME
                )
            }
            
            AnimatedVisibility(
                visible = selectedTab == 1,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                WallpaperScreen(
                    viewModel = viewModel,
                    type = WallpaperManagerHelper.ScreenType.LOCK
                )
            }
            
            AnimatedVisibility(
                visible = selectedTab == 2,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                var showAddDialog by remember { mutableStateOf<CloudinaryWallpaper?>(null) }
                
                LibraryScreen(
                    onWallpaperClick = { /* Could add preview dialog */ },
                    onDownloadClick = { wallpaper ->
                        WallpaperDownloadManager.downloadWallpaper(context, wallpaper)
                    },
                    onAddToRotationClick = { wallpaper ->
                        showAddDialog = wallpaper
                    }
                )
                
                // Add to Rotation Dialog
                showAddDialog?.let { wallpaper ->
                    AlertDialog(
                        onDismissRequest = { showAddDialog = null },
                        title = { Text("Add to Rotation") },
                        text = { Text("Choose which screen to add this wallpaper to:") },
                        confirmButton = {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            val success = WallpaperDownloadManager.downloadAndAddToRotation(
                                                context, 
                                                wallpaper, 
                                                WallpaperManagerHelper.ScreenType.HOME
                                            )
                                            if (success) {
                                                viewModel.loadImages()
                                                Toast.makeText(context, "Added to Home rotation", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Failed to add wallpaper", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        showAddDialog = null
                                    }
                                ) {
                                    Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Home")
                                }
                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            val success = WallpaperDownloadManager.downloadAndAddToRotation(
                                                context, 
                                                wallpaper, 
                                                WallpaperManagerHelper.ScreenType.LOCK
                                            )
                                            if (success) {
                                                viewModel.loadImages()
                                                Toast.makeText(context, "Added to Lock rotation", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Failed to add wallpaper", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        showAddDialog = null
                                    }
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Lock")
                                }
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showAddDialog = null }) {
                                Text("Cancel")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun WallpaperScreen(
    viewModel: MainViewModel,
    type: WallpaperManagerHelper.ScreenType
) {
    val wallpaperPaths by if (type == WallpaperManagerHelper.ScreenType.HOME) 
        viewModel.homeWallpaperPaths.collectAsState() 
    else 
        viewModel.lockWallpaperPaths.collectAsState()
        
    val isRotationEnabled by if (type == WallpaperManagerHelper.ScreenType.HOME) 
        viewModel.isHomeRotationEnabled.collectAsState() 
    else 
        viewModel.isLockRotationEnabled.collectAsState()

    val savedRotationMode by if (type == WallpaperManagerHelper.ScreenType.HOME)
        viewModel.homeRotationMode.collectAsState()
    else
        viewModel.lockRotationMode.collectAsState()
    
    val context = LocalContext.current
    
    // Load saved interval and time settings
    val savedIntervalMinutes = remember(type) {
        WallpaperManagerHelper.getRotationInterval(context, type)
    }
    val savedTimeMinutes = remember(type) {
        WallpaperManagerHelper.getRotationTime(context, type)
    }
    
    // Calculate initial values from saved data
    val initialInterval = remember(savedIntervalMinutes) {
        when {
            savedIntervalMinutes >= 60 * 24 -> Triple((savedIntervalMinutes / (60 * 24)).toString(), "Days", savedIntervalMinutes)
            savedIntervalMinutes >= 60 -> Triple((savedIntervalMinutes / 60).toString(), "Hours", savedIntervalMinutes)
            else -> Triple(savedIntervalMinutes.toString(), "Minutes", savedIntervalMinutes)
        }
    }
    
    val initialDailyTime = remember(savedTimeMinutes) {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.HOUR_OF_DAY, savedTimeMinutes / 60)
        calendar.set(java.util.Calendar.MINUTE, savedTimeMinutes % 60)
        calendar
    }
        
    var intervalText by remember(type) { mutableStateOf(initialInterval.first) }
    var expanded by remember { mutableStateOf(false) }
    val units = listOf("Minutes", "Hours", "Days")
    var selectedUnit by remember(type) { mutableStateOf(initialInterval.second) }
    var showPermissionDialog by remember { mutableStateOf(false) }
    
    var rotationMode by remember(type) { mutableStateOf(savedRotationMode) }
    var dailyTime by remember(type) { mutableStateOf(initialDailyTime) }
    var interstitialAd by remember { mutableStateOf<InterstitialAd?>(null) }

    // Load interstitial ad
    DisposableEffect(Unit) {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            context,
            "ca-app-pub-7436647128164281/6327129411",
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                }
            }
        )
        onDispose { }
    }

    // Sync UI state with saved state when it changes
    androidx.compose.runtime.LaunchedEffect(savedRotationMode) {
        rotationMode = savedRotationMode
    }
    
    // Sync interval text when saved interval changes
    androidx.compose.runtime.LaunchedEffect(savedIntervalMinutes) {
        val newInterval = when {
            savedIntervalMinutes >= 60 * 24 -> Triple((savedIntervalMinutes / (60 * 24)).toString(), "Days", savedIntervalMinutes)
            savedIntervalMinutes >= 60 -> Triple((savedIntervalMinutes / 60).toString(), "Hours", savedIntervalMinutes)
            else -> Triple(savedIntervalMinutes.toString(), "Minutes", savedIntervalMinutes)
        }
        intervalText = newInterval.first
        selectedUnit = newInterval.second
    }
    
    // Sync daily time when saved time changes
    androidx.compose.runtime.LaunchedEffect(savedTimeMinutes) {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.HOUR_OF_DAY, savedTimeMinutes / 60)
        calendar.set(java.util.Calendar.MINUTE, savedTimeMinutes % 60)
        dailyTime = calendar
    }

    fun checkExactAlarmPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            return alarmManager.canScheduleExactAlarms()
        }
        return true
    }

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("Permission Required") },
            text = { Text("To change wallpapers at exact intervals, this app needs permission to schedule exact alarms. Please grant this permission in Settings.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionDialog = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                            context.startActivity(intent)
                        }
                    }
                ) {
                    Text("Open Settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(),
        onResult = { uris ->
            viewModel.addImages(uris, type)
        }
    )

    val lazyGridState = rememberLazyGridState()
    val state = rememberReorderableLazyGridState(lazyGridState) { from, to ->
        val newList = wallpaperPaths.toMutableList().apply {
            add(to.index, removeAt(from.index))
        }
        viewModel.reorderImages(newList, type)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 150.dp)
        ) {
            Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Rotation Settings", 
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        
                        if (isRotationEnabled) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.padding(start = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.size(4.dp))
                                    Text(
                                        "Active",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Mode Selection
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { if (!isRotationEnabled) rotationMode = WallpaperManagerHelper.RotationMode.INTERVAL },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (rotationMode == WallpaperManagerHelper.RotationMode.INTERVAL) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (rotationMode == WallpaperManagerHelper.RotationMode.INTERVAL) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isRotationEnabled
                        ) {
                            Text("Interval")
                        }
                        Button(
                            onClick = { if (!isRotationEnabled) rotationMode = WallpaperManagerHelper.RotationMode.DAILY },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (rotationMode == WallpaperManagerHelper.RotationMode.DAILY) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (rotationMode == WallpaperManagerHelper.RotationMode.DAILY) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isRotationEnabled
                        ) {
                            Text("Daily")
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (rotationMode == WallpaperManagerHelper.RotationMode.INTERVAL) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = intervalText,
                                onValueChange = { intervalText = it },
                                label = { Text("Interval") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                enabled = !isRotationEnabled
                            )
                            
                            Box {
                                Button(
                                    onClick = { expanded = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(56.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    ),
                                    enabled = !isRotationEnabled
                                ) {
                                    Text(selectedUnit)
                                }
                                androidx.compose.material3.DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    units.forEach { unit ->
                                        androidx.compose.material3.DropdownMenuItem(
                                            text = { Text(unit) },
                                            onClick = {
                                                selectedUnit = unit
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                val timePickerDialog = android.app.TimePickerDialog(
                                    context,
                                    { _, hourOfDay, minute ->
                                        val newTime = java.util.Calendar.getInstance()
                                        newTime.set(java.util.Calendar.HOUR_OF_DAY, hourOfDay)
                                        newTime.set(java.util.Calendar.MINUTE, minute)
                                        dailyTime = newTime
                                    },
                                    dailyTime.get(java.util.Calendar.HOUR_OF_DAY),
                                    dailyTime.get(java.util.Calendar.MINUTE),
                                    false
                                )
                                timePickerDialog.show()
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            enabled = !isRotationEnabled
                        ) {
                            val hour = dailyTime.get(java.util.Calendar.HOUR_OF_DAY)
                            val minute = dailyTime.get(java.util.Calendar.MINUTE)
                            val amPm = if (dailyTime.get(java.util.Calendar.AM_PM) == java.util.Calendar.AM) "AM" else "PM"
                            val hour12 = if (hour % 12 == 0) 12 else hour % 12
                            val minuteStr = if (minute < 10) "0$minute" else "$minute"
                            Text("Set Time: $hour12:$minuteStr $amPm", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    if (isRotationEnabled) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null)
                                Spacer(modifier = Modifier.size(8.dp))
                                
                                val statusText = if (rotationMode == WallpaperManagerHelper.RotationMode.INTERVAL) {
                                    "Running every $intervalText $selectedUnit"
                                } else {
                                    val hour = dailyTime.get(java.util.Calendar.HOUR_OF_DAY)
                                    val minute = dailyTime.get(java.util.Calendar.MINUTE)
                                    val amPm = if (dailyTime.get(java.util.Calendar.AM_PM) == java.util.Calendar.AM) "AM" else "PM"
                                    val hour12 = if (hour % 12 == 0) 12 else hour % 12
                                    val minuteStr = if (minute < 10) "0$minute" else "$minute"
                                    "Running daily at $hour12:$minuteStr $amPm"
                                }
                                
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                if (isRotationEnabled) {
                                    viewModel.stopRotation(type)
                                } else {
                                    if (checkExactAlarmPermission()) {
                                        // Show interstitial ad before starting rotation
                                        interstitialAd?.show(context as MainActivity) ?: run {
                                            // If ad not ready, proceed anyway
                                        }
                                        
                                        val rawInterval = intervalText.toLongOrNull() ?: 15
                                        val intervalMinutes = when (selectedUnit) {
                                            "Hours" -> rawInterval * 60
                                            "Days" -> rawInterval * 60 * 24
                                            else -> rawInterval
                                        }
                                        val dailyTimeMinutes = dailyTime.get(java.util.Calendar.HOUR_OF_DAY) * 60 + dailyTime.get(java.util.Calendar.MINUTE)
                                        
                                        viewModel.startRotation(type, rotationMode, intervalMinutes, dailyTimeMinutes)
                                        
                                        // Reload interstitial for next time
                                        val adRequest = AdRequest.Builder().build()
                                        InterstitialAd.load(
                                            context,
                                            "ca-app-pub-7436647128164281/6327129411",
                                            adRequest,
                                            object : InterstitialAdLoadCallback() {
                                                override fun onAdLoaded(ad: InterstitialAd) {
                                                    interstitialAd = ad
                                                }
                                            }
                                        )
                                    } else {
                                        showPermissionDialog = true
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRotationEnabled) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(if (isRotationEnabled) "Stop" else "Start")
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Wallpapers (${wallpaperPaths.size})", 
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 4.dp)
                )
                
                if (wallpaperPaths.isNotEmpty()) {
                    var isShuffling by remember { mutableStateOf(false) }
                    val rotation by androidx.compose.animation.core.animateFloatAsState(
                        targetValue = if (isShuffling) 360f else 0f,
                        animationSpec = androidx.compose.animation.core.tween(
                            durationMillis = 500,
                            easing = androidx.compose.animation.core.FastOutSlowInEasing
                        ),
                        finishedListener = { isShuffling = false }
                    )
                    
                    IconButton(
                        onClick = { 
                            isShuffling = true
                            viewModel.shuffleImages(type)
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Shuffle wallpapers",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.graphicsLayer {
                                rotationZ = rotation
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))

            if (wallpaperPaths.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No wallpapers added yet",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            "Tap the + button to add images",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                // Grid layout with rows of 3 items
                wallpaperPaths.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { path ->
                            Box(modifier = Modifier.weight(1f)) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.75f),
                                    shape = RoundedCornerShape(12.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Box {
                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(path)
                                                .crossfade(true)
                                                .size(400)
                                                .build(),
                                            contentDescription = null,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                        
                                        IconButton(
                                            onClick = { viewModel.removeImage(path, type) },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(32.dp)
                                                .background(
                                                    Color.Black.copy(alpha = 0.5f),
                                                    RoundedCornerShape(50)
                                                )
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        
                        // Add empty spaces if row has less than 3 items
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
        
        // Banner Ad at bottom
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(60.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp
        ) {
            AndroidView(
                factory = { context ->
                    AdView(context).apply {
                        setAdSize(AdSize.BANNER)
                        adUnitId = "ca-app-pub-7436647128164281/5186256371"
                        loadAd(AdRequest.Builder().build())
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        FloatingActionButton(
            onClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 74.dp, end = 24.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Images")
        }
    }
}

@Composable
fun WallpaperItem(
    path: String, 
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    elevation: Dp = 2.dp
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        modifier = modifier.aspectRatio(0.75f)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = coil.request.ImageRequest.Builder(LocalContext.current)
                    .data(File(path))
                    .crossfade(true)
                    .size(400)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.3f)),
                            startY = 0f,
                            endY = Float.POSITIVE_INFINITY
                        )
                    )
            )
            
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .background(Color.Black.copy(alpha = 0.4f), shape = RoundedCornerShape(50))
                    .size(28.dp)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.White,
                    modifier = Modifier.padding(6.dp)
                )
            }
        }
    }
}