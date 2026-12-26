package app.orbis.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.orbis.BuildConfig
import app.orbis.domain.model.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrbisRootScreen(vm: MainViewModel, state: MainUiState) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(16.dp))
                Text("Orbis", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
                Text("v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 20.dp))
                Spacer(Modifier.height(8.dp))
                NavigationDrawerItem(label = { Text("Home / Chat") }, icon = { Icon(Icons.Rounded.ChatBubbleOutline, null) }, selected = state.currentScreen == AppScreen.HOME, onClick = { vm.navigate(AppScreen.HOME); scope.launch { drawerState.close() } }, modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding))
                NavigationDrawerItem(label = { Text("Provider Setup") }, icon = { Icon(Icons.Rounded.Key, null) }, selected = state.currentScreen == AppScreen.SETUP, onClick = { vm.navigate(AppScreen.SETUP); scope.launch { drawerState.close() } }, modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding))
                NavigationDrawerItem(label = { Text("Gallery (${state.mediaItems.size})") }, icon = { Icon(Icons.Rounded.PhotoLibrary, null) }, selected = state.currentScreen == AppScreen.GALLERY, onClick = { vm.navigate(AppScreen.GALLERY); scope.launch { drawerState.close() } }, modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding))
                NavigationDrawerItem(label = { Text("Settings") }, icon = { Icon(Icons.Rounded.Settings, null) }, selected = state.currentScreen == AppScreen.SETTINGS, onClick = { vm.navigate(AppScreen.SETTINGS); scope.launch { drawerState.close() } }, modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding))

                HorizontalDivider(Modifier.padding(vertical = 10.dp, horizontal = 16.dp))
                Text("Saved Chats (${state.chats.size})", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
                OutlinedTextField(
                    value = state.chatSearchQuery,
                    onValueChange = { vm.setChatSearchQuery(it) },
                    placeholder = { Text("Search history") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                )
                val filteredChats = state.chats.filter { state.chatSearchQuery.isBlank() || it.title.contains(state.chatSearchQuery, true) }
                LazyColumn(Modifier.weight(1f)) {
                    items(filteredChats, key = { it.id }) { chat ->
                        ListItem(
                            headlineContent = { Text(chat.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingContent = { Icon(if (chat.isPinned) Icons.Rounded.PushPin else Icons.Rounded.Chat, null, Modifier.size(18.dp)) },
                            trailingContent = {
                                Row {
                                    IconButton(onClick = { vm.togglePinChat(chat.id) }) { Icon(Icons.Rounded.PushPin, "Pin chat", Modifier.size(16.dp)) }
                                    IconButton(onClick = { vm.deleteChat(chat.id) }) { Icon(Icons.Rounded.DeleteOutline, "Delete chat", Modifier.size(16.dp)) }
                                }
                            },
                            modifier = Modifier.clickable {
                                vm.openChat(chat.id)
                                scope.launch { drawerState.close() }
                            },
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = { IconButton(onClick = { scope.launch { drawerState.open() } }) { Icon(Icons.Rounded.Menu, contentDescription = "Open menu") } },
                    title = {
                        FilledTonalButton(onClick = { vm.setModelSheetVisible(true) }, shape = RoundedCornerShape(50)) {
                            Text(state.activeModel?.displayName ?: "Select model", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.ArrowDropDown, null)
                        }
                    },
                    actions = { IconButton(onClick = { vm.newChat() }) { Icon(Icons.Rounded.AddComment, contentDescription = "New chat") } },
                )
            },
            modifier = Modifier.imePadding(),
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                state.availableUpdate?.let { upd ->
                    ElevatedCard(
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Update available: ${upd.latestVersionName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("Download and install over this app without losing history.", style = MaterialTheme.typography.bodySmall)
                            }
                            Button(onClick = { vm.downloadAndInstallUpdate() }, enabled = !state.isDownloadingUpdate) { Text(if (state.isDownloadingUpdate) "${(state.updateProgress * 100).toInt()}%" else "Update") }
                            IconButton(onClick = { vm.dismissUpdateBanner() }) { Icon(Icons.Rounded.Close, "Dismiss") }
                        }
                    }
                }
                state.statusBanner?.let { banner ->
                    AssistChip(
                        onClick = { vm.dismissBanner() },
                        label = { Text(banner) },
                        trailingIcon = { Icon(Icons.Rounded.Close, null, Modifier.size(16.dp)) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
                state.lastError?.let { err -> ErrorCard(err, onDismiss = { vm.dismissError() }) }

                when (state.currentScreen) {
                    AppScreen.HOME -> HomeChatContent(vm, state)
                    AppScreen.SETUP -> SetupContent(vm, state)
                    AppScreen.GALLERY -> GalleryContent(state)
                    AppScreen.JOBS -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No background jobs yet.") }
                    AppScreen.SETTINGS -> SettingsContent(vm, state)
                }
            }
        }
    }

    if (state.showModelSheet) ModelSelectorSheet(vm, state)
}

@Composable
private fun ErrorCard(err: AppError, onDismiss: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(err.shortMessage, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, "Dismiss error") }
            }
            Text(err.suggestedFix, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Hide technical details" else "Show technical details") }
            if (expanded) Text(err.technicalDetail, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun HomeChatContent(vm: MainViewModel, state: MainUiState) {
    val clipboard = LocalClipboardManager.current
    Column(Modifier.fillMaxSize()) {
        if (state.messages.isEmpty()) {
            Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp), verticalArrangement = Arrangement.Center) {
                Text("Hello there", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Text(
                    if (state.activeProfile == null) "Connect your own API key in Provider Setup to get started."
                    else "Connected to ${state.activeProfile.name} • Using ${state.activeModel?.displayName ?: "none"}. History is saved automatically.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(20.dp))
                val suggestions = when (state.activeModel?.effectiveGroup) {
                    ModelGroup.IMAGE -> listOf("Minimalist mountain sunrise", "Soft glass app icon", "Cozy rainy cafe")
                    ModelGroup.SPEECH -> listOf("Welcome to Orbis!", "Read a short intro", "Pronounce a tricky word")
                    else -> listOf("Summarize this idea", "Write a Kotlin function", "Explain quantum basics")
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(suggestions) { chip -> SuggestionChip(onClick = { vm.setPrompt(chip) }, label = { Text(chip) }) }
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 12.dp)) {
                items(state.messages, key = { it.id }) { msg ->
                    val isUser = msg.role == MessageRole.USER
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(if (isUser) "You" else (msg.modelUsed ?: "Assistant"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(4.dp))
                            val display = msg.text.ifEmpty { if (msg.state == MessageState.STREAMING) "Thinking..." else "" }
                            val hasCode = display.contains("```")
                            if (!hasCode) {
                                Text(display, style = MaterialTheme.typography.bodyMedium)
                            } else {
                                val parts = display.split("```")
                                parts.forEachIndexed { idx, part ->
                                    if (idx % 2 == 1) {
                                        val codeText = part.substringAfter('\n', part).trimEnd()
                                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                            Column(Modifier.padding(10.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("Code", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                                                    TextButton(onClick = { clipboard.setText(AnnotatedString(codeText)) }) { Text("Copy code") }
                                                }
                                                Text(codeText, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace))
                                            }
                                        }
                                    } else if (part.isNotBlank()) {
                                        Text(part.trim(), style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                            if (!isUser && msg.text.isNotEmpty()) {
                                Row {
                                    IconButton(onClick = { clipboard.setText(AnnotatedString(msg.text)) }) { Icon(Icons.Rounded.ContentCopy, "Copy reply", Modifier.size(18.dp)) }
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(tonalElevation = 3.dp, shape = RoundedCornerShape(28.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                IconButton(onClick = { vm.navigate(AppScreen.SETUP) }) { Icon(Icons.Rounded.AttachFile, "Attach or setup") }
                TextField(
                    value = state.promptText,
                    onValueChange = { vm.setPrompt(it) },
                    placeholder = { Text("Ask Orbis") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                        focusedIndicatorColor = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                    ),
                    modifier = Modifier.weight(1f),
                    maxLines = 4,
                )
                IconButton(onClick = { if (state.isGenerating) vm.stopGeneration() else vm.sendPrompt() }, modifier = Modifier.size(48.dp)) {
                    Icon(if (state.isGenerating) Icons.Rounded.StopCircle else Icons.Rounded.Send, if (state.isGenerating) "Stop" else "Send")
                }
            }
        }
    }
}

@Composable
private fun SetupContent(vm: MainViewModel, state: MainUiState) {
    var name by remember { mutableStateOf("") }
    var baseUrl by remember { mutableStateOf("") }
    var apiKey by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    var selectedFormat by remember { mutableStateOf<ApiFormat?>(null) }
    var manualModel by remember { mutableStateOf("") }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Connect a Provider", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text("Your API key is encrypted with Android Keystore and saved locally alongside your chat history.", style = MaterialTheme.typography.bodySmall)
        }
        item { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Profile name") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item { OutlinedTextField(value = baseUrl, onValueChange = { baseUrl = it }, label = { Text("Base URL (HTTPS required)") }, placeholder = { Text("api.provider.com") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
        item {
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                label = { Text("API key") },
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = { IconButton(onClick = { showKey = !showKey }) { Icon(if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, "Toggle key") } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = selectedFormat == null, onClick = { selectedFormat = null }, label = { Text("Auto-detect") }) }
                items(ApiFormat.entries) { fmt -> FilterChip(selected = selectedFormat == fmt, onClick = { selectedFormat = fmt }, label = { Text(fmt.displayName) }) }
            }
        }
        item {
            Button(onClick = { vm.connectProfile(name, baseUrl, apiKey, selectedFormat) }, enabled = !state.isConnecting, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text(if (state.isConnecting) "Connecting..." else "Connect & Fetch Models")
            }
        }
        if (state.activeProfile != null) {
            item {
                HorizontalDivider()
                Text("Saved Profile: ${state.activeProfile.name} (${state.activeProfile.detectedFormat.displayName})", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = manualModel, onValueChange = { manualModel = it }, label = { Text("Add model ID") }, modifier = Modifier.weight(1f), singleLine = true)
                    Button(onClick = { vm.addManualModel(manualModel); manualModel = "" }) { Text("Add") }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModelSelectorSheet(vm: MainViewModel, state: MainUiState) {
    var selectedTab by remember { mutableStateOf<ModelGroup?>(null) }
    ModalBottomSheet(onDismissRequest = { vm.setModelSheetVisible(false) }) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(max = 520.dp)) {
            Text("Models (${state.models.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = state.modelSearchQuery, onValueChange = { vm.setModelSearchQuery(it) }, placeholder = { Text("Search models") }, leadingIcon = { Icon(Icons.Rounded.Search, null) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(24.dp))
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = selectedTab == null, onClick = { selectedTab = null }, label = { Text("All") }) }
                items(ModelGroup.entries) { g -> FilterChip(selected = selectedTab == g, onClick = { selectedTab = g }, label = { Text(g.label) }) }
            }
            Spacer(Modifier.height(8.dp))
            val filtered = state.models.filter { m ->
                !m.isHidden && m.status != ModelStatus.FAILED && (selectedTab == null || m.effectiveGroup == selectedTab) &&
                    (state.modelSearchQuery.isBlank() || m.displayName.contains(state.modelSearchQuery, true) || m.id.contains(state.modelSearchQuery, true))
            }
            LazyColumn(Modifier.weight(1f, fill = false)) {
                items(filtered, key = { it.id }) { m ->
                    ListItem(
                        headlineContent = { Text(m.displayName) },
                        supportingContent = { Text("${m.effectiveGroup.label} • ${m.status.name}") },
                        trailingContent = { IconButton(onClick = { vm.toggleFavourite(m.id) }) { Icon(if (m.isFavourite) Icons.Rounded.Star else Icons.Rounded.StarBorder, "Favourite") } },
                        modifier = Modifier.clickable { vm.selectModel(m) },
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun GalleryContent(state: MainUiState) {
    if (state.mediaItems.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Generated images, videos, and audio will appear here.") }
    } else {
        LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.mediaItems, key = { it.id }) { item ->
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("${item.type.name} • ${item.modelId}", style = MaterialTheme.typography.titleSmall)
                        Text(item.prompt, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsContent(vm: MainViewModel, state: MainUiState) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Text("Version: v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.bodySmall)
        Button(onClick = { vm.checkForUpdates(silent = false) }, enabled = !state.isCheckingUpdate, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text(if (state.isCheckingUpdate) "Checking GitHub Releases..." else "Check for updates")
        }
        state.availableUpdate?.let { upd ->
            Button(
                onClick = { vm.downloadAndInstallUpdate() },
                enabled = !state.isDownloadingUpdate,
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text(
                    if (state.isDownloadingUpdate) "Downloading ${upd.latestVersionName}... ${(state.updateProgress * 100).toInt()}%"
                    else "Download & Install ${upd.latestVersionName}"
                )
            }
            if (state.isDownloadingUpdate) {
                LinearProgressIndicator(progress = { state.updateProgress }, modifier = Modifier.fillMaxWidth())
            }
        }
        HorizontalDivider()
        Text("Theme", style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ThemeMode.entries) { mode -> FilterChip(selected = state.themeMode == mode, onClick = { vm.setThemeMode(mode) }, label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }) }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Dynamic color (Android 12+)", modifier = Modifier.weight(1f))
            Switch(checked = state.dynamicColor, onCheckedChange = { vm.setDynamicColor(it) })
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Save generated media automatically", modifier = Modifier.weight(1f))
            Switch(checked = state.autoSaveMedia, onCheckedChange = { vm.setAutoSaveMedia(it) })
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { vm.clearCacheOnly() },
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Text("Clear cache (keeps keys & chats)")
        }
        Button(onClick = { vm.deleteAllData() }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error), modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Delete all app data")
        }
    }
}
