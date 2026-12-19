package com.starlight.ui.composables

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Border
import androidx.tv.material3.ListItem
import androidx.tv.material3.ListItemDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import com.starlight.R
import com.starlight.activities.MainView
import com.starlight.games.GameDataBaseManager
import com.starlight.models.MainViewModel
import com.starlight.navigation.Screens
import com.starlight.preferences.PreferenceKeys
import com.starlight.preferences.PreferenceKeys.dataStoreConfigFlow
import com.starlight.preferences.PreferenceKeys.rendererFlow
import com.starlight.preferences.PreferenceKeys.resolutionFlow
import com.starlight.preferences.PreferenceKeys.unlockFpsFlow
import com.starlight.ui.adapters.AppAdapter.Companion.favAppIds
import com.starlight.ui.adapters.AppAdapter.Companion.sunFavAppIds
import com.starlight.ui.composables.settings.AdvancedSettingsPage
import com.starlight.ui.composables.settings.AudioSettingsPage
import com.starlight.ui.composables.settings.BasicSettingsPage
import com.starlight.ui.composables.settings.GamepadSettingsPage
import com.starlight.ui.composables.settings.InputSettingsPage
import com.starlight.ui.composables.settings.PrivacySettingsPage
import com.starlight.ui.composables.settings.SettingsCategoriesPage
import com.starlight.ui.composables.settings.SettingsCategory
import com.starlight.ui.composables.settings.SettingsDialogRequest
import com.starlight.ui.composables.settings.SettingsDialogsHost
import com.starlight.ui.composables.settings.SettingsPage
import com.starlight.ui.composables.settings.UiSettingsPage
import com.starlight.ui.composables.settings.rememberSettingsCapabilities
import com.starlight.ui.dialogs.AlertDialog
import com.starlight.ui.helpers.CacheHelper
import com.starlight.ui.helpers.TvChannelHelper
import com.starlight.utils.Constants.DATABASE_PREF
import com.starlight.utils.Constants.DEFAULT_RENDERER_PREF
import com.starlight.utils.Constants.DEFAULT_RESOLUTION
import com.starlight.utils.Constants.ENABLE_HDR_PREF_STRING
import com.starlight.utils.Constants.FAVORITES_PREF
import com.starlight.utils.Constants.SETUP_GUIDE_URL
import com.starlight.utils.Constants.SUN_FAVORITES_PREF
import com.starlight.utils.LimeLog
import com.starlight.utils.Starlight.Companion.dataStore
import com.starlight.utils.isClassicAndroidTV
import com.starlight.utils.isGoogleTV
import com.starlight.utils.isProjectivyInstalled
import com.starlight.utils.isTvDevice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

/**
 * Created by Kevin Andrews on 18/12/2026.
 */

@Composable
fun OptionsOverlay(
    hdrActive: Boolean,
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val activity = LocalActivity.current as AppCompatActivity
    val coroutineScope = rememberCoroutineScope()

    val openAlertDialog by viewModel.openAlertDialog.observeAsState(false)
    val showLoader by viewModel.showLoaderState.observeAsState(false)
    val message by viewModel.dialogMessage.observeAsState("")
    val title by viewModel.dialogTitle.observeAsState("")
    val cancelButtonLabel by viewModel.cancelButtonText.observeAsState("")
    val confirmButtonLabel by viewModel.confirmButtonText.observeAsState("")
    val icon by viewModel.image.observeAsState(null)
    val isCancelRequired by viewModel.isCancelRequired.observeAsState(false)
    val navController by viewModel.navController.observeAsState()
    val cacheSize by viewModel.cacheSize.observeAsState("")

    val isDatabaseSelected = remember { mutableStateOf(false) }
    val isCleanSweep = remember { mutableStateOf(false) }
    val tvChannelHelper = remember { TvChannelHelper(activity) }
    val isAllowedGTV = remember { isTvDevice() || isGoogleTV() && isProjectivyInstalled() }
    val isNormalATV = remember { isTvDevice() && isClassicAndroidTV() }
    val dbExists = remember { doesDatabaseExist(activity) }
    val isAmazonDevice = remember { Build.MANUFACTURER.equals("Amazon", ignoreCase = true) }

    var currentPage by remember { mutableStateOf<SettingsPage>(SettingsPage.Options) }
    var lastSelectedCategory by remember { mutableStateOf(SettingsCategory.PRIVACY) }
    var activeSettingsDialog by remember { mutableStateOf<SettingsDialogRequest?>(null) }
    var pendingOptionsDialogKey by remember { mutableStateOf<String?>(null) }

    val config by context.dataStoreConfigFlow.collectAsStateWithLifecycle(initialValue = null)
    val unlockFpsValue by context.unlockFpsFlow.collectAsStateWithLifecycle(false)
    val resolutionValue by context.resolutionFlow.collectAsStateWithLifecycle(DEFAULT_RESOLUTION)
    val renderer by context.rendererFlow.collectAsStateWithLifecycle(DEFAULT_RENDERER_PREF)

    val capabilities = rememberSettingsCapabilities(
        activity = activity,
        renderer = renderer,
        resolutionValue = resolutionValue,
        unlockFpsValue = unlockFpsValue,
    )

    val hasModalOpen = openAlertDialog || activeSettingsDialog != null || showLoader

    fun handleBackStep() {
        when (currentPage) {
            SettingsPage.Options -> onDismiss()
            SettingsPage.Categories -> currentPage = SettingsPage.Options
            is SettingsPage.Category -> currentPage = SettingsPage.Categories
        }
    }

    fun toggleBooleanPref(prefKey: String, newValue: Boolean) {
        coroutineScope.launch(Dispatchers.IO) {
            context.dataStore.edit { preferences ->
                preferences[booleanPreferencesKey(prefKey)] = newValue
            }
        }
    }

    BackHandler(enabled = !hasModalOpen) {
        handleBackStep()
    }

    val headerIconRes = when (val page = currentPage) {
        SettingsPage.Options, SettingsPage.Categories -> R.drawable.baseline_settings_24
        is SettingsPage.Category -> page.category.iconRes
    }

    val headerTitle = when (val page = currentPage) {
        SettingsPage.Options -> stringResource(R.string.options)
        SettingsPage.Categories -> stringResource(R.string.settings)
        is SettingsPage.Category -> stringResource(page.category.titleRes)
    }

    val headerHint = when (currentPage) {
        SettingsPage.Options -> stringResource(R.string.quick_settings_hint)
        SettingsPage.Categories, is SettingsPage.Category -> stringResource(R.string.settings_back_hint)
    }

    Surface(
        modifier = modifier
            .fillMaxHeight()
            .width(420.dp)
            .onPreviewKeyEvent { event ->
                val keyCode = event.nativeKeyEvent.keyCode
                if (!hasModalOpen &&
                    (keyCode == KeyEvent.KEYCODE_DPAD_LEFT ||
                            keyCode == KeyEvent.KEYCODE_DPAD_RIGHT)
                ) {
                    return@onPreviewKeyEvent true
                }
                if (!hasModalOpen &&
                    event.type == KeyEventType.KeyDown &&
                    event.nativeKeyEvent.repeatCount == 0
                ) {
                    if (keyCode == KeyEvent.KEYCODE_BACK ||
                        keyCode == KeyEvent.KEYCODE_BUTTON_B
                    ) {
                        handleBackStep()
                        return@onPreviewKeyEvent true
                    }
                }
                false
            },
        colors = SurfaceDefaults.colors(
            containerColor = Color(0xFF014259).copy(alpha = 0.9f)
        ),
        shape = RoundedCornerShape(16.dp),
        border = Border(
            border = BorderStroke(1.dp, Color(0x6633B5E5)),
            shape = RoundedCornerShape(16.dp)
        ),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Image(
                    painter = painterResource(headerIconRes),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(Color(0xFF25B9EF)),
                    modifier = Modifier.size(28.dp)
                )
                Column {
                    Text(
                        text = headerTitle,
                        color = White,
                        fontSize = 16.sp,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = headerHint,
                        color = Color(0xFFB0BEC5),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedContent(
                targetState = currentPage,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    val isForward = targetState.depth > initialState.depth
                    if (isForward) {
                        (slideInHorizontally(animationSpec = tween(220)) { it / 3 } +
                                fadeIn(animationSpec = tween(220))) togetherWith
                                (slideOutHorizontally(animationSpec = tween(180)) { -it / 3 } +
                                        fadeOut(animationSpec = tween(150)))
                    } else {
                        (slideInHorizontally(animationSpec = tween(220)) { -it / 3 } +
                                fadeIn(animationSpec = tween(220))) togetherWith
                                (slideOutHorizontally(animationSpec = tween(180)) { it / 3 } +
                                        fadeOut(animationSpec = tween(150)))
                    }
                },
                label = "settings_drilldown_content",
            ) { page ->
                when (page) {
                    SettingsPage.Options -> {
                        OptionsRootPage(
                            hdrActive = hdrActive,
                            isAmazonDevice = isAmazonDevice,
                            dbExists = dbExists,
                            cacheSize = cacheSize,
                            openAlertDialog = openAlertDialog,
                            pendingOptionsDialogKey = pendingOptionsDialogKey,
                            onClearPendingDialogKey = { pendingOptionsDialogKey = null },
                            viewModel = viewModel,
                            onOpenSettings = { currentPage = SettingsPage.Categories },
                            onOpenHelp = {
                                viewModel.setIsMenuRequired(false)
                                viewModel.setUrl(SETUP_GUIDE_URL)
                                navController?.navigate(Screens.HelpScreen.route) {
                                    launchSingleTop = true
                                }
                                onDismiss()
                            },
                            onToggleHdr = { newValue ->
                                toggleBooleanPref(ENABLE_HDR_PREF_STRING, newValue)
                                Toast.makeText(
                                    context,
                                    resources.getString(
                                        if (newValue) R.string.hdr_on else R.string.hdr_off
                                    ),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onRequestClearFavorites = {
                                pendingOptionsDialogKey = "quick_favorites_overlay"
                                viewModel.setDialogImage(R.drawable.baseline_delete_sweep_24)
                                viewModel.setDialogTitle(resources.getString(R.string.clear_favorites))
                                viewModel.setDialogMessage(
                                    if (!isAllowedGTV or !isNormalATV) {
                                        resources.getString(R.string.are_you_sure_you_want_to_clear_all_favorites)
                                    } else {
                                        resources.getString(R.string.clear_favs_msg)
                                    }
                                )
                                viewModel.setConfirmButtonLabel(resources.getString(R.string.yes))
                                viewModel.setCancelButtonLabel(resources.getString(R.string.cancel))
                                viewModel.setIsCancelRequired(true)
                                viewModel.setDialogValue(true)
                                isCleanSweep.value = true
                            },
                            onRequestUpdateDatabase = {
                                pendingOptionsDialogKey = "quick_database"
                                viewModel.setDialogImage(R.drawable.baseline_update_24)
                                viewModel.setDialogTitle(resources.getString(R.string.update_database))
                                viewModel.setDialogMessage(resources.getString(R.string.update_the_database))
                                viewModel.setConfirmButtonLabel(resources.getString(R.string.yes))
                                viewModel.setCancelButtonLabel(resources.getString(R.string.cancel))
                                viewModel.setIsCancelRequired(true)
                                viewModel.setDialogValue(true)
                                isDatabaseSelected.value = true
                            },
                            onClearCache = {
                                coroutineScope.launch {
                                    CacheHelper.clearAppCache(context, viewModel)
                                }
                            },
                        )
                    }

                    SettingsPage.Categories -> {
                        SettingsCategoriesPage(
                            lastSelectedCategory = lastSelectedCategory,
                            onSelectCategory = { category ->
                                lastSelectedCategory = category
                                currentPage = SettingsPage.Category(category)
                            },
                        )
                    }

                    is SettingsPage.Category -> {
                        val currentConfig = config
                        if (currentConfig != null) {
                            val isSettingsDialogOpen = activeSettingsDialog != null || showLoader
                            when (page.category) {
                                SettingsCategory.PRIVACY -> PrivacySettingsPage(
                                    currentConfig = currentConfig,
                                    viewModel = viewModel,
                                    isDialogOpen = isSettingsDialogOpen,
                                    onToggleBooleanPref = ::toggleBooleanPref,
                                    onCloseOverlay = onDismiss,
                                )

                                SettingsCategory.BASIC -> BasicSettingsPage(
                                    currentConfig = currentConfig,
                                    capabilities = capabilities,
                                    isDialogOpen = isSettingsDialogOpen,
                                    onToggleBooleanPref = ::toggleBooleanPref,
                                    onOpenDialog = { activeSettingsDialog = it },
                                )

                                SettingsCategory.AUDIO -> AudioSettingsPage(
                                    currentConfig = currentConfig,
                                    capabilities = capabilities,
                                    isDialogOpen = isSettingsDialogOpen,
                                    onToggleBooleanPref = ::toggleBooleanPref,
                                    onOpenDialog = { activeSettingsDialog = it },
                                )

                                SettingsCategory.GAMEPAD -> GamepadSettingsPage(
                                    currentConfig = currentConfig,
                                    capabilities = capabilities,
                                    isDialogOpen = isSettingsDialogOpen,
                                    onToggleBooleanPref = ::toggleBooleanPref,
                                    onOpenDialog = { activeSettingsDialog = it },
                                )

                                SettingsCategory.INPUT -> InputSettingsPage(
                                    currentConfig = currentConfig,
                                    capabilities = capabilities,
                                    isDialogOpen = isSettingsDialogOpen,
                                    onToggleBooleanPref = ::toggleBooleanPref,
                                )

                                SettingsCategory.UI -> UiSettingsPage(
                                    currentConfig = currentConfig,
                                    capabilities = capabilities,
                                    isDialogOpen = isSettingsDialogOpen,
                                    onToggleBooleanPref = ::toggleBooleanPref,
                                    onOpenDialog = { activeSettingsDialog = it },
                                )

                                SettingsCategory.ADVANCED -> AdvancedSettingsPage(
                                    currentConfig = currentConfig,
                                    capabilities = capabilities,
                                    viewModel = viewModel,
                                    isDialogOpen = isSettingsDialogOpen,
                                    onToggleBooleanPref = ::toggleBooleanPref,
                                    onOpenDialog = { activeSettingsDialog = it },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (openAlertDialog) {
        icon?.let { dialogIcon ->
            AlertDialog(
                onDismissRequest = {
                    viewModel.setDialogValue(false)
                    isDatabaseSelected.value = false
                    isCleanSweep.value = false
                },
                onConfirmation = {
                    if (isDatabaseSelected.value) {
                        coroutineScope.launch {
                            val dbManager = GameDataBaseManager.getInstance(context)
                            dbManager?.deleteGameData(context, dbManager.writableDatabase)

                            context.dataStore.edit { preferences ->
                                preferences[booleanPreferencesKey(DATABASE_PREF)] = false
                            }

                            viewModel.setIsDatabaseCleared(true)
                            val intent = Intent(activity, MainView::class.java).apply {
                                val bundle = Bundle()
                                bundle.putBoolean("DATABASE_CLEARED", true)
                                putExtra("appBundle", bundle)
                            }.addFlags(
                                Intent.FLAG_ACTIVITY_CLEAR_TASK or
                                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                        Intent.FLAG_ACTIVITY_NO_ANIMATION
                            )
                            activity.startActivity(intent)
                            activity.finish()
                        }

                        viewModel.setDialogValue(false)
                        isDatabaseSelected.value = false
                        onDismiss()
                    } else if (isCleanSweep.value) {
                        val isSunshine = viewModel.name.value == "Sunshine"
                        val dynamicList = if (isSunshine) sunFavAppIds else favAppIds
                        val key = if (isSunshine) SUN_FAVORITES_PREF else FAVORITES_PREF

                        coroutineScope.launch(Dispatchers.Main) {
                            dynamicList.forEach { app ->
                                if (isAllowedGTV or isNormalATV) {
                                    try {
                                        tvChannelHelper.deleteProgram(
                                            viewModel.computer.value!!,
                                            app
                                        )
                                    } catch (e: Exception) {
                                        LimeLog.warning("Failed to delete program ${e.message}")
                                    }
                                }
                            }
                            dynamicList.clear()
                            viewModel.setFavoritesVisibility(false)

                            PreferenceKeys.deleteArrayList(stringPreferencesKey(key), activity)
                        }
                        isCleanSweep.value = false
                        viewModel.setDialogValue(false)
                    } else {
                        viewModel.setDialogValue(false)
                    }
                },
                dialogTitle = title,
                dialogText = message,
                icon = dialogIcon,
                confirm = confirmButtonLabel,
                dismiss = cancelButtonLabel,
                neutral = "",
                isNeutralRequired = false,
                isCancelRequired = isCancelRequired,
                onNeutralRequest = {},
                dismissOnBackPress = true,
                viewModel = viewModel
            )
        }
    }

    config?.let { currentConfig ->
        SettingsDialogsHost(
            activeDialog = activeSettingsDialog,
            currentConfig = currentConfig,
            capabilities = capabilities,
            viewModel = viewModel,
            activity = activity,
            onUpdateDialog = { activeSettingsDialog = it },
            onCloseOverlay = onDismiss,
        )
    }
}

@Composable
private fun OptionsRootPage(
    hdrActive: Boolean,
    isAmazonDevice: Boolean,
    dbExists: Boolean,
    cacheSize: String,
    openAlertDialog: Boolean,
    pendingOptionsDialogKey: String?,
    onClearPendingDialogKey: () -> Unit,
    viewModel: MainViewModel,
    onOpenSettings: () -> Unit,
    onOpenHelp: () -> Unit,
    onToggleHdr: (Boolean) -> Unit,
    onRequestClearFavorites: () -> Unit,
    onRequestUpdateDatabase: () -> Unit,
    onClearCache: () -> Unit,
) {
    val listState = rememberLazyListState()
    val settingsFocusRequester = remember { FocusRequester() }
    val favoritesFocusRequester = remember { FocusRequester() }
    val databaseFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        try {
            settingsFocusRequester.requestFocus()
        } catch (_: Exception) {
            // Focus requester may not be attached if transitioned away quickly
        }
    }

    LaunchedEffect(openAlertDialog) {
        if (!openAlertDialog && pendingOptionsDialogKey != null) {
            val target = when (pendingOptionsDialogKey) {
                "quick_favorites_overlay" -> favoritesFocusRequester
                "quick_database" -> databaseFocusRequester
                else -> settingsFocusRequester
            }
            onClearPendingDialogKey()
            try {
                target.requestFocus()
            } catch (_: Exception) {
                try {
                    settingsFocusRequester.requestFocus()
                } catch (_: Exception) {
                    // Ignore if detached
                }
            }
        }
    }

    // Keep parameters used for future checks / clarity without unused warnings
    val showFavoritesClear = viewModel.isComputerScreen.value == false && (
            (viewModel.name.value != "Sunshine" && favAppIds.isNotEmpty()) ||
                    (viewModel.name.value == "Sunshine" && sunFavAppIds.isNotEmpty())
            )
    val showDatabaseUpdate = viewModel.isComputerScreen.value == false && dbExists

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .selectableGroup(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item(key = "header_misc") {
            QuickSettingsSectionHeader(
                title = stringResource(R.string.settings)
            )
        }

        item(key = "quick_settings") {
            ListItem(
                overlineContent = {
                    Text(
                        text = stringResource(R.string.settings),
                        color = Color(0xFFCAEFF4),
                        fontSize = 15.sp,
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                },
                headlineContent = {
                    Text(
                        text = stringResource(R.string.all_settings),
                        color = White,
                        fontSize = 13.sp
                    )
                },
                trailingContent = {
                    Text(
                        text = "›",
                        color = Color(0xFF25B9EF),
                        fontSize = 20.sp
                    )
                },
                onClick = onOpenSettings,
                selected = false,
                scale = ListItemDefaults.scale(
                    focusedScale = 1f,
                    selectedScale = 1f
                ),
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    focusedContainerColor = Color(0x6633B5E5),
                    pressedContainerColor = Color(0x9933B5E5),
                    pressedContentColor = White
                ),
                modifier = Modifier.focusRequester(settingsFocusRequester)
            )
        }

        if (!isAmazonDevice) {
            item(key = "quick_help") {
                ListItem(
                    overlineContent = {
                        Text(
                            text = stringResource(R.string.help),
                            color = Color(0xFFCAEFF4),
                            fontSize = 15.sp,
                            modifier = Modifier.padding(bottom = 10.dp),
                        )
                    },
                    headlineContent = {
                        Text(
                            text = stringResource(R.string.support_and_help),
                            color = White,
                            fontSize = 13.sp
                        )
                    },
                    trailingContent = {
                        Text(
                            text = "›",
                            color = Color(0xFF25B9EF),
                            fontSize = 20.sp
                        )
                    },
                    onClick = onOpenHelp,
                    selected = false,
                    scale = ListItemDefaults.scale(
                        focusedScale = 1f,
                        selectedScale = 1f
                    ),
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent,
                        focusedContainerColor = Color(0x6633B5E5),
                        pressedContainerColor = Color(0x9933B5E5),
                        pressedContentColor = White
                    )
                )
            }
        }

        item(key = "header_advanced") {
            QuickSettingsSectionHeader(
                title = stringResource(R.string.category_advanced_settings)
            )
        }

        item(key = "quick_hdr_overlay") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.title_enable_hdr),
                summary = stringResource(R.string.summary_enable_hdr),
                checked = hdrActive,
                onToggle = onToggleHdr
            )
        }

        if (showFavoritesClear) {
            item(key = "quick_favorites_overlay") {
                ListItem(
                    modifier = Modifier.focusRequester(favoritesFocusRequester),
                    overlineContent = {
                        Text(
                            text = stringResource(R.string.favorites),
                            color = Color(0xFFCAEFF4),
                            fontSize = 15.sp,
                            modifier = Modifier.padding(bottom = 10.dp),
                        )
                    },
                    headlineContent = {
                        Text(
                            text = stringResource(R.string.clear_favorites),
                            color = White,
                            fontSize = 13.sp
                        )
                    },
                    onClick = onRequestClearFavorites,
                    selected = false,
                    scale = ListItemDefaults.scale(
                        focusedScale = 1f,
                        selectedScale = 1f
                    ),
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent,
                        focusedContainerColor = Color(0x6633B5E5),
                        pressedContainerColor = Color(0x9933B5E5),
                        pressedContentColor = White
                    )
                )
            }
        }

        if (showDatabaseUpdate) {
            item(key = "quick_database") {
                ListItem(
                    modifier = Modifier.focusRequester(databaseFocusRequester),
                    overlineContent = {
                        Text(
                            text = stringResource(R.string.database),
                            color = Color(0xFFCAEFF4),
                            fontSize = 15.sp,
                            modifier = Modifier.padding(bottom = 10.dp),
                        )
                    },
                    headlineContent = {
                        Text(
                            text = stringResource(R.string.update_database),
                            color = White,
                            fontSize = 13.sp
                        )
                    },
                    onClick = onRequestUpdateDatabase,
                    selected = false,
                    scale = ListItemDefaults.scale(
                        focusedScale = 1f,
                        selectedScale = 1f
                    ),
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent,
                        focusedContainerColor = Color(0x6633B5E5),
                        pressedContainerColor = Color(0x9933B5E5),
                        pressedContentColor = White
                    )
                )
            }
        }

        item(key = "quick_cache") {
            ListItem(
                overlineContent = {
                    Text(
                        text = stringResource(R.string.clear_cache),
                        color = Color(0xFFCAEFF4),
                        fontSize = 15.sp,
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                },
                headlineContent = {
                    Text(
                        text = cacheSize,
                        color = White,
                        fontSize = 13.sp
                    )
                },
                onClick = onClearCache,
                selected = false,
                scale = ListItemDefaults.scale(
                    focusedScale = 1f,
                    selectedScale = 1f
                ),
                colors = ListItemDefaults.colors(
                    containerColor = Color.Transparent,
                    focusedContainerColor = Color(0x6633B5E5),
                    pressedContainerColor = Color(0x9933B5E5),
                    pressedContentColor = White
                )
            )
        }
    }
}

private fun doesDatabaseExist(context: Context): Boolean {
    val dbFile: File = context.getDatabasePath(GameDataBaseManager.DB_NAME)
    return dbFile.exists()
}
