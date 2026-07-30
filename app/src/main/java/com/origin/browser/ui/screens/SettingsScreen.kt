package com.origin.browser.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.origin.browser.R
import com.origin.browser.ui.theme.*
import kotlinx.coroutines.launch

enum class SearchEngine(val label: String, val searchUrl: String) {
    GOOGLE("Google", "https://www.google.com/search?q="),
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q="),
    BING("Bing", "https://www.bing.com/search?q=")
}

private enum class SettingsTab {
    PROFILE,
    PRIVACY,
    ABOUT
}

@Composable
fun SettingsScreen(
    userName: String,
    defaultSearchEngine: SearchEngine,
    isAdBlockEnabled: Boolean,
    isForceDarkMode: Boolean,
    isStealthMode: Boolean,
    customSearchEngineUrl: String,
    customAdBlockerUrl: String,
    onClose: () -> Unit,
    onSaveName: (String) -> Unit,
    onSearchEngineChanged: (SearchEngine) -> Unit,
    onToggleAdBlock: () -> Unit,
    onToggleForceDarkMode: () -> Unit,
    onToggleStealthMode: () -> Unit,
    onCustomSearchEngineUrlChanged: (String) -> Unit,
    onCustomAdBlockerUrlChanged: (String) -> Unit,
    onClearBrowsingData: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenHowToUse: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(SettingsTab.PROFILE) }

    val ntype82 = FontFamily(Font(R.font.ntype82_regular))

    val tabIconRes = mapOf(
        SettingsTab.PROFILE to R.drawable.ic_personalisation,
        SettingsTab.PRIVACY to R.drawable.ic_privacy,
        SettingsTab.ABOUT to R.drawable.ic_about
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OriginDarkBackground)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Settings",
                fontFamily = ntype82,
                color = OriginWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
            )

            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    SettingsTab.PROFILE -> ProfileTab(
                        userName = userName,
                        defaultSearchEngine = defaultSearchEngine,
                        customSearchEngineUrl = customSearchEngineUrl,
                        onSaveName = onSaveName,
                        onSearchEngineChanged = onSearchEngineChanged,
                        onCustomSearchEngineUrlChanged = onCustomSearchEngineUrlChanged,
                        ntype82 = ntype82
                    )
                    SettingsTab.PRIVACY -> PrivacyTab(
                        isAdBlockEnabled = isAdBlockEnabled,
                        isForceDarkMode = isForceDarkMode,
                        isStealthMode = isStealthMode,
                        customAdBlockerUrl = customAdBlockerUrl,
                        onToggleAdBlock = onToggleAdBlock,
                        onToggleForceDarkMode = onToggleForceDarkMode,
                        onToggleStealthMode = onToggleStealthMode,
                        onCustomAdBlockerUrlChanged = onCustomAdBlockerUrlChanged,
                        onClearBrowsingData = onClearBrowsingData,
                        onOpenHistory = onOpenHistory
                    )
                    SettingsTab.ABOUT -> AboutTab(context = context, onOpenHowToUse = onOpenHowToUse)
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .fillMaxWidth()
                .height(56.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(OriginBlack)
                    .border(1.dp, OriginWhite, CircleShape)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsTab.entries.forEach { tab ->
                        val isActive = selectedTab == tab
                        val tabLabel = when (tab) {
                            SettingsTab.PROFILE -> "Profile"
                            SettingsTab.PRIVACY -> "Privacy"
                            SettingsTab.ABOUT -> "About"
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(if (isActive) OriginWhite else Color.Transparent)
                                .clickable { selectedTab = tab },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = tabIconRes[tab]!!),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    colorFilter = ColorFilter.tint(
                                        if (isActive) OriginDarkBackground else OriginWhite
                                    )
                                )
                                Text(
                                    text = tabLabel,
                                    color = if (isActive) OriginDarkBackground else OriginWhite,
                                    fontSize = 13.sp,
                                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(OriginBlack)
                    .border(1.dp, OriginWhite, CircleShape)
                    .clickable { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_close),
                    contentDescription = "Close",
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileTab(
    userName: String,
    defaultSearchEngine: SearchEngine,
    customSearchEngineUrl: String,
    onSaveName: (String) -> Unit,
    onSearchEngineChanged: (SearchEngine) -> Unit,
    onCustomSearchEngineUrlChanged: (String) -> Unit,
    ntype82: FontFamily
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var editingName by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf(userName) }
    var showEngineMenu by remember { mutableStateOf(false) }
    var editingCustomSearchUrl by remember { mutableStateOf(false) }
    var customSearchUrlInput by remember { mutableStateOf(customSearchEngineUrl) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Profile & Personalisation", ntype82)

        SettingsCard {
            Column {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { if (!editingName) editingName = true }
                        .padding(16.dp)
                ) {
                    Text("User Greeting Name", color = OriginWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))
                    if (editingName) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OriginWhite,
                                unfocusedBorderColor = OriginOutline,
                                focusedTextColor = OriginWhite,
                                unfocusedTextColor = OriginWhite,
                                focusedContainerColor = OriginSurface,
                                unfocusedContainerColor = OriginSurface,
                                cursorColor = OriginWhite
                            ),
                            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                editingName = false
                                onSaveName(nameInput)
                            }),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TextButton(onClick = {
                                editingName = false
                                nameInput = userName
                            }) {
                                Text("Cancel", color = OriginMutedText, fontSize = 13.sp)
                            }
                            TextButton(onClick = {
                                editingName = false
                                onSaveName(nameInput)
                            }) {
                                Text("Save", color = OriginWhite, fontSize = 13.sp)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (userName.isNotBlank()) userName else "Tap to set name",
                                color = OriginMutedText,
                                fontSize = 14.sp
                            )
                            Text("Edit", color = OriginOutlineHighlight, fontSize = 13.sp)
                        }
                    }
                }

                HorizontalDivider(color = OriginOutline, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))

                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showEngineMenu = true }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Default Search Engine", color = OriginWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(defaultSearchEngine.label, color = OriginMutedText, fontSize = 14.sp)
                        }
                        Text("▾", color = OriginOutlineHighlight, fontSize = 16.sp)
                    }
                    DropdownMenu(
                        expanded = showEngineMenu,
                        onDismissRequest = { showEngineMenu = false },
                        modifier = Modifier
                            .background(OriginSurface)
                            .border(1.dp, OriginOutline, RoundedCornerShape(8.dp))
                    ) {
                        SearchEngine.entries.forEach { engine ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        engine.label,
                                        color = if (engine == defaultSearchEngine) OriginWhite else OriginMutedText
                                    )
                                },
                                onClick = {
                                    showEngineMenu = false
                                    onSearchEngineChanged(engine)
                                }
                            )
                        }
                    }
                }

                HorizontalDivider(color = OriginOutline, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { if (!editingCustomSearchUrl) editingCustomSearchUrl = true }
                        .padding(16.dp)
                ) {
                    Text("Custom Search Engine URL", color = OriginWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Override default engine. Use %s as query placeholder",
                        color = OriginMutedText,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (editingCustomSearchUrl) {
                        OutlinedTextField(
                            value = customSearchUrlInput,
                            onValueChange = { customSearchUrlInput = it },
                            placeholder = { Text("https://...?q=%s", color = OriginMutedText, fontSize = 13.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OriginWhite,
                                unfocusedBorderColor = OriginOutline,
                                focusedTextColor = OriginWhite,
                                unfocusedTextColor = OriginWhite,
                                focusedContainerColor = OriginSurface,
                                unfocusedContainerColor = OriginSurface,
                                cursorColor = OriginWhite
                            ),
                            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                editingCustomSearchUrl = false
                                onCustomSearchEngineUrlChanged(customSearchUrlInput.trim())
                            }),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TextButton(onClick = {
                                editingCustomSearchUrl = false
                                customSearchUrlInput = customSearchEngineUrl
                            }) {
                                Text("Cancel", color = OriginMutedText, fontSize = 13.sp)
                            }
                            TextButton(onClick = {
                                editingCustomSearchUrl = false
                                onCustomSearchEngineUrlChanged(customSearchUrlInput.trim())
                            }) {
                                Text("Save", color = OriginWhite, fontSize = 13.sp)
                            }
                        }
                    } else {
                        Text(
                            text = if (customSearchEngineUrl.isNotBlank()) customSearchEngineUrl else "Tap to set custom search URL",
                            color = OriginMutedText,
                            fontSize = 13.sp
                        )
                    }
                }

                HorizontalDivider(color = OriginOutline, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val intent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                            context.startActivity(intent)
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Set as Default Browser", color = OriginWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Make Origin your default browser", color = OriginMutedText, fontSize = 13.sp)
                    }
                    Text("Open", color = OriginOutlineHighlight, fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun PrivacyTab(
    isAdBlockEnabled: Boolean,
    isForceDarkMode: Boolean,
    isStealthMode: Boolean,
    customAdBlockerUrl: String,
    onToggleAdBlock: () -> Unit,
    onToggleForceDarkMode: () -> Unit,
    onToggleStealthMode: () -> Unit,
    onCustomAdBlockerUrlChanged: (String) -> Unit,
    onClearBrowsingData: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val scrollState = rememberScrollState()
    var editingCustomAdBlockerUrl by remember { mutableStateOf(false) }
    var customAdBlockerUrlInput by remember { mutableStateOf(customAdBlockerUrl) }
    val headingFont = FontFamily(Font(R.font.ntype82_regular))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Privacy", headingFont)

        SettingsCard {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenHistory() }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Browsing History", color = OriginWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("View or clear browsing history", color = OriginMutedText, fontSize = 13.sp)
                    }
                    Text("View →", color = OriginOutlineHighlight, fontSize = 13.sp)
                }

                HorizontalDivider(color = OriginOutline, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onClearBrowsingData() }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Clear Browsing Data", color = OriginWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Remove cache, cookies, and site data", color = OriginMutedText, fontSize = 13.sp)
                    }
                    Text("Clear", color = Color(0xFFFF6B6B), fontSize = 13.sp)
                }

                HorizontalDivider(color = OriginOutline, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Block Ads & Trackers", color = OriginWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            if (isAdBlockEnabled) "Blocking ads and trackers" else "Allowing ads and trackers",
                            color = OriginMutedText,
                            fontSize = 13.sp
                        )
                    }
                    Switch(
                        checked = isAdBlockEnabled,
                        onCheckedChange = { onToggleAdBlock() },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = OriginWhite,
                            uncheckedTrackColor = OriginOutline,
                            checkedThumbColor = OriginDarkBackground,
                            uncheckedThumbColor = OriginMutedText
                        )
                    )
                }

                HorizontalDivider(color = OriginOutline, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { if (!editingCustomAdBlockerUrl) editingCustomAdBlockerUrl = true }
                        .padding(16.dp)
                ) {
                    Text("Custom Ad Blocker URL", color = OriginWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Use a custom blocklist URL for ad filtering",
                        color = OriginMutedText,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    if (editingCustomAdBlockerUrl) {
                        OutlinedTextField(
                            value = customAdBlockerUrlInput,
                            onValueChange = { customAdBlockerUrlInput = it },
                            placeholder = { Text("https://...", color = OriginMutedText, fontSize = 13.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = OriginWhite,
                                unfocusedBorderColor = OriginOutline,
                                focusedTextColor = OriginWhite,
                                unfocusedTextColor = OriginWhite,
                                focusedContainerColor = OriginSurface,
                                unfocusedContainerColor = OriginSurface,
                                cursorColor = OriginWhite
                            ),
                            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                editingCustomAdBlockerUrl = false
                                onCustomAdBlockerUrlChanged(customAdBlockerUrlInput.trim())
                            }),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TextButton(onClick = {
                                editingCustomAdBlockerUrl = false
                                customAdBlockerUrlInput = customAdBlockerUrl
                            }) {
                                Text("Cancel", color = OriginMutedText, fontSize = 13.sp)
                            }
                            TextButton(onClick = {
                                editingCustomAdBlockerUrl = false
                                onCustomAdBlockerUrlChanged(customAdBlockerUrlInput.trim())
                            }) {
                                Text("Save", color = OriginWhite, fontSize = 13.sp)
                            }
                        }
                    } else {
                        Text(
                            text = if (customAdBlockerUrl.isNotBlank()) customAdBlockerUrl else "Tap to set custom ad blocker URL",
                            color = OriginMutedText,
                            fontSize = 13.sp
                        )
                    }
                }

                HorizontalDivider(color = OriginOutline, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Stealth Mode", color = OriginWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            if (isStealthMode) "Browse without saving history" else "History and data are saved",
                            color = OriginMutedText,
                            fontSize = 13.sp
                        )
                    }
                    Switch(
                        checked = isStealthMode,
                        onCheckedChange = { onToggleStealthMode() },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = OriginWhite,
                            uncheckedTrackColor = OriginOutline,
                            checkedThumbColor = OriginDarkBackground,
                            uncheckedThumbColor = OriginMutedText
                        )
                    )
                }

                HorizontalDivider(color = OriginOutline, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Force Webpage Dark Mode", color = OriginWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            if (isForceDarkMode) "Force dark theme on all websites" else "Respect website theme",
                            color = OriginMutedText,
                            fontSize = 13.sp
                        )
                    }
                    Switch(
                        checked = isForceDarkMode,
                        onCheckedChange = { onToggleForceDarkMode() },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = OriginWhite,
                            uncheckedTrackColor = OriginOutline,
                            checkedThumbColor = OriginDarkBackground,
                            uncheckedThumbColor = OriginMutedText
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun AboutTab(context: Context, onOpenHowToUse: () -> Unit) {
    val ntype82 = FontFamily(Font(R.font.ntype82_regular))
    val scrollState = rememberScrollState()
    val versionName = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
        } catch (_: Exception) {
            "1.0.0"
        }
    }
    val imageLoader = remember {
        ImageLoader.Builder(context)
            .components { add(OkHttpNetworkFetcherFactory()) }
            .build()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("About & Zero-Data Guarantee", ntype82)

        SettingsCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("App Version", color = OriginWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text("v$versionName", color = OriginMutedText, fontSize = 14.sp)
                }
                HorizontalDivider(color = OriginOutline, thickness = 0.5.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenHowToUse() },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("How to Use", color = OriginWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text("→", color = OriginMutedText, fontSize = 14.sp)
                }
                Text(
                    text = "Zero telemetry, no accounts, all data stays on your device.",
                    color = OriginMutedText,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }
        }

        SettingsCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Made by Origin Labs",
                    color = OriginWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                HorizontalDivider(color = OriginOutline, thickness = 0.5.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/rkyzen")))
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AsyncImage(
                            model = "https://github.com/rkyzen.png",
                            contentDescription = null,
                            imageLoader = imageLoader,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                        Column {
                            Text("rkyzen", color = OriginWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("Main Developer", color = OriginMutedText, fontSize = 12.sp)
                        }
                    }
                    Text("GitHub →", color = OriginOutlineHighlight, fontSize = 13.sp)
                }

                HorizontalDivider(color = OriginOutline, thickness = 0.5.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/shubh72010")))
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AsyncImage(
                            model = "https://github.com/shubh72010.png",
                            contentDescription = null,
                            imageLoader = imageLoader,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                        Column {
                            Text("Folius", color = OriginWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("UI and Developer", color = OriginMutedText, fontSize = 12.sp)
                        }
                    }
                    Text("GitHub →", color = OriginOutlineHighlight, fontSize = 13.sp)
                }

                HorizontalDivider(color = OriginOutline, thickness = 0.5.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/oliver-lebaigue-bright-bench")))
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AsyncImage(
                            model = "https://github.com/oliver-lebaigue-bright-bench.png",
                            contentDescription = null,
                            imageLoader = imageLoader,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                        Column {
                            Text("oliver-lebaigue-bright-bench", color = OriginWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("Developer", color = OriginMutedText, fontSize = 12.sp)
                        }
                    }
                    Text("GitHub →", color = OriginOutlineHighlight, fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun SectionHeader(title: String, headingFont: FontFamily) {
    Text(
        text = title,
        fontFamily = headingFont,
        color = OriginMutedText.copy(alpha = 0.7f),
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(OriginSurface, RoundedCornerShape(14.dp))
            .border(1.dp, OriginOutline, RoundedCornerShape(14.dp)),
        content = content
    )
}
