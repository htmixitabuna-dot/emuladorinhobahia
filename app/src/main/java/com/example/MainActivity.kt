package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.EmulatorResolution
import com.example.model.ExportFormat
import com.example.model.GamePreset
import com.example.model.GamepadProtocol
import com.example.model.GpuTier
import com.example.model.HostOs
import com.example.model.MarketControllerSpec
import com.example.model.PcInputProfile
import com.example.model.RenderMode
import com.example.ui.EmulatorUiState
import com.example.ui.EmulatorViewModel
import com.example.ui.screens.ControllersScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExportScreen
import com.example.ui.screens.GamesImportScreen
import com.example.ui.screens.PreloaderScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LiteEmuTheme
import kotlinx.coroutines.launch

enum class StudioTab(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  DASHBOARD("dashboard", R.string.nav_dashboard, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
  SETTINGS("settings", R.string.nav_settings, Icons.Filled.Tune, Icons.Outlined.Tune),
  EXPORT("export", R.string.nav_export, Icons.Filled.Code, Icons.Outlined.Code),
}

enum class TopMenuDestination {
  NONE,
  CONTROLS,
  GAMES,
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      LiteEmuTheme {
        LiteEmuApp()
      }
    }
  }
}

@Composable
fun LiteEmuApp(viewModel: EmulatorViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var showPreloader by rememberSaveable { mutableStateOf(true) }
  var currentTab by rememberSaveable { mutableStateOf(StudioTab.DASHBOARD) }
  var topDestination by rememberSaveable { mutableStateOf(TopMenuDestination.NONE) }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val clipboardManager = LocalClipboardManager.current
  val context = LocalContext.current

  val msgCopied = stringResource(R.string.msg_copied)
  val msgSaved = stringResource(R.string.msg_saved)
  val msgLowPowerApplied = stringResource(R.string.msg_low_power_applied)
  val msgPresetApplied = stringResource(R.string.msg_preset_applied)
  val msgGamesScriptCopied = stringResource(R.string.msg_games_script_copied)

  val saveDocumentLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("text/plain"),
  ) { uri ->
    if (uri != null) {
      val content = uiState.generatedScript
      runCatching {
        context.contentResolver.openOutputStream(uri)?.use { stream ->
          stream.write(content.toByteArray(Charsets.UTF_8))
        }
      }.onSuccess {
        scope.launch { snackbarHostState.showSnackbar(msgSaved) }
      }
    }
  }

  val pickGamesLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenMultipleDocuments(),
  ) { uris ->
    if (uris.isNotEmpty()) {
      viewModel.addPickedGameUris(uris)
    }
  }

  var showExitConfirmDialog by rememberSaveable { mutableStateOf(false) }
  val activity = context as? Activity

  if (!showPreloader) {
    if (topDestination != TopMenuDestination.NONE) {
      BackHandler { topDestination = TopMenuDestination.NONE }
    } else if (currentTab != StudioTab.DASHBOARD) {
      BackHandler { currentTab = StudioTab.DASHBOARD }
    } else {
      BackHandler { showExitConfirmDialog = true }
    }
  }

  AnimatedContent(
    targetState = showPreloader,
    transitionSpec = { fadeIn() togetherWith fadeOut() },
    label = "preloaderTransition",
  ) { isPreloading ->
    if (isPreloading) {
      PreloaderScreen(
        isDataLoaded = uiState.isLoaded,
        onScanHardware = viewModel::rescanConnectedHardware,
        onFinished = { showPreloader = false },
      )
    } else {
      LiteEmuContent(
        uiState = uiState,
        currentTab = currentTab,
        topDestination = topDestination,
        snackbarHostState = snackbarHostState,
        onTabSelected = {
          topDestination = TopMenuDestination.NONE
          currentTab = it
        },
        onOpenTopDestination = { dest -> topDestination = dest },
        onShowPreloader = { showPreloader = true },
        onRequestCloseApp = { showExitConfirmDialog = true },
        onActivateLowPower = {
          viewModel.activateLowPowerMode()
          scope.launch { snackbarHostState.showSnackbar(msgLowPowerApplied) }
        },
        onApplyPreset = { preset ->
          viewModel.applyPreset(preset)
          scope.launch { snackbarHostState.showSnackbar(msgPresetApplied) }
        },
        onPrioritizeLowConsumptionChange = viewModel::setPrioritizeLowConsumption,
        onRenderModeChange = viewModel::setRenderMode,
        onHostRamChange = viewModel::setHostRamMb,
        onHostOsChange = viewModel::setHostOs,
        onGpuTierChange = viewModel::setGpuTier,
        onGuestRamChange = viewModel::setGuestRamMb,
        onCpuCoresChange = viewModel::setCpuCores,
        onResolutionChange = viewModel::setResolution,
        onDpiChange = viewModel::setDpi,
        onFpsCapChange = viewModel::setFpsCap,
        onZramChange = viewModel::setEnableZram,
        onLowTextureCacheChange = viewModel::setLowTextureCache,
        onDisableShadowsChange = viewModel::setDisableShadowsMsaa,
        onFormatSelected = viewModel::setExportFormat,
        onCopyConfig = {
          clipboardManager.setText(AnnotatedString(uiState.generatedScript))
          scope.launch { snackbarHostState.showSnackbar(msgCopied) }
        },
        onShareConfig = {
          val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, uiState.exportFormat.fileName)
            putExtra(Intent.EXTRA_TEXT, uiState.generatedScript)
          }
          context.startActivity(Intent.createChooser(shareIntent, uiState.exportFormat.fileName))
        },
        onSaveConfig = {
          saveDocumentLauncher.launch(uiState.exportFormat.fileName)
        },
        onRescanHardware = viewModel::rescanConnectedHardware,
        onPcProfileSelected = viewModel::setPcInputProfile,
        onMouseSensitivityChange = viewModel::setMouseSensitivity,
        onSmartCursorChange = viewModel::setSmartCursorLock,
        onMarketControllerSelected = viewModel::selectMarketController,
        onProtocolSelected = viewModel::setGamepadProtocol,
        onGameSearchQueryChange = viewModel::setGameSearchQuery,
        onPickGameFiles = {
          pickGamesLauncher.launch(
            arrayOf(
              "application/vnd.android.package-archive",
              "application/zip",
              "application/octet-stream",
              "*/*",
            ),
          )
        },
        onRemoveStagedGame = viewModel::removeStagedGame,
        onCopyGamesImportScript = {
          clipboardManager.setText(AnnotatedString(uiState.gameImportScript))
          scope.launch { snackbarHostState.showSnackbar(msgGamesScriptCopied) }
        },
      )
    }
  }

  if (showExitConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showExitConfirmDialog = false },
      containerColor = MaterialTheme.colorScheme.surface,
      icon = {
        Icon(
          imageVector = Icons.Filled.PowerSettingsNew,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
        )
      },
      title = {
        Text(
          text = stringResource(R.string.exit_dialog_title),
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      },
      text = {
        Text(
          text = stringResource(R.string.exit_dialog_message),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showExitConfirmDialog = false
            activity?.finishAffinity()
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
          ),
          modifier = Modifier.testTag("exit_confirm_button"),
        ) {
          Text(text = stringResource(R.string.exit_dialog_confirm))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showExitConfirmDialog = false },
          modifier = Modifier.testTag("exit_cancel_button"),
        ) {
          Text(text = stringResource(R.string.exit_dialog_cancel))
        }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiteEmuContent(
  uiState: EmulatorUiState,
  currentTab: StudioTab,
  topDestination: TopMenuDestination,
  snackbarHostState: SnackbarHostState,
  onTabSelected: (StudioTab) -> Unit,
  onOpenTopDestination: (TopMenuDestination) -> Unit,
  onShowPreloader: () -> Unit,
  onRequestCloseApp: () -> Unit,
  onActivateLowPower: () -> Unit,
  onApplyPreset: (GamePreset) -> Unit,
  onPrioritizeLowConsumptionChange: (Boolean) -> Unit,
  onRenderModeChange: (RenderMode) -> Unit,
  onHostRamChange: (Int) -> Unit,
  onHostOsChange: (HostOs) -> Unit,
  onGpuTierChange: (GpuTier) -> Unit,
  onGuestRamChange: (Int) -> Unit,
  onCpuCoresChange: (Int) -> Unit,
  onResolutionChange: (EmulatorResolution) -> Unit,
  onDpiChange: (Int) -> Unit,
  onFpsCapChange: (Int) -> Unit,
  onZramChange: (Boolean) -> Unit,
  onLowTextureCacheChange: (Boolean) -> Unit,
  onDisableShadowsChange: (Boolean) -> Unit,
  onFormatSelected: (ExportFormat) -> Unit,
  onCopyConfig: () -> Unit,
  onShareConfig: () -> Unit,
  onSaveConfig: () -> Unit,
  onRescanHardware: () -> Unit,
  onPcProfileSelected: (PcInputProfile) -> Unit,
  onMouseSensitivityChange: (Float) -> Unit,
  onSmartCursorChange: (Boolean) -> Unit,
  onMarketControllerSelected: (MarketControllerSpec) -> Unit,
  onProtocolSelected: (GamepadProtocol) -> Unit,
  onGameSearchQueryChange: (String) -> Unit,
  onPickGameFiles: () -> Unit,
  onRemoveStagedGame: (String) -> Unit,
  onCopyGamesImportScript: () -> Unit,
) {
  var overflowMenuExpanded by remember { mutableStateOf(false) }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        TopAppBar(
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
          ),
          navigationIcon = {
            if (topDestination != TopMenuDestination.NONE) {
              IconButton(
                onClick = { onOpenTopDestination(TopMenuDestination.NONE) },
                modifier = Modifier.testTag("top_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Voltar",
                )
              }
            }
          },
          title = {
            when (topDestination) {
              TopMenuDestination.CONTROLS -> Text(
                text = stringResource(R.string.menu_controls),
                style = MaterialTheme.typography.titleLarge,
              )
              TopMenuDestination.GAMES -> Text(
                text = stringResource(R.string.menu_games),
                style = MaterialTheme.typography.titleLarge,
              )
              TopMenuDestination.NONE -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Image(
                  painter = painterResource(id = R.drawable.ic_liteemu_icon),
                  contentDescription = null,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp)),
                )
                Column {
                  Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                  )
                  Text(
                    text = "${uiState.config.renderMode.shortLabel} • ${uiState.config.hostRamMb / 1024} GB PC",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          },
          actions = {
            val controlsSelected = topDestination == TopMenuDestination.CONTROLS
            val gamesSelected = topDestination == TopMenuDestination.GAMES

            FilledTonalIconButton(
              onClick = {
                onOpenTopDestination(
                  if (controlsSelected) TopMenuDestination.NONE else TopMenuDestination.CONTROLS,
                )
              },
              colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = if (controlsSelected) {
                  MaterialTheme.colorScheme.primaryContainer
                } else {
                  MaterialTheme.colorScheme.surfaceContainerHighest
                },
                contentColor = if (controlsSelected) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.onSurface
                },
              ),
              modifier = Modifier.testTag("top_menu_controls_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.SportsEsports,
                contentDescription = stringResource(R.string.menu_controls),
              )
            }

            Spacer(modifier = Modifier.width(6.dp))

            FilledTonalIconButton(
              onClick = {
                onOpenTopDestination(
                  if (gamesSelected) TopMenuDestination.NONE else TopMenuDestination.GAMES,
                )
              },
              colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = if (gamesSelected) {
                  MaterialTheme.colorScheme.primaryContainer
                } else {
                  MaterialTheme.colorScheme.surfaceContainerHighest
                },
                contentColor = if (gamesSelected) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.onSurface
                },
              ),
              modifier = Modifier.testTag("top_menu_games_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.FolderOpen,
                contentDescription = stringResource(R.string.menu_games),
              )
            }

            Box {
              IconButton(
                onClick = { overflowMenuExpanded = true },
                modifier = Modifier.testTag("top_menu_overflow_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.MoreVert,
                  contentDescription = stringResource(R.string.menu_more),
                )
              }
              DropdownMenu(
                expanded = overflowMenuExpanded,
                onDismissRequest = { overflowMenuExpanded = false },
              ) {
                DropdownMenuItem(
                  text = { Text(stringResource(R.string.controls_title)) },
                  leadingIcon = {
                    Icon(Icons.Filled.SportsEsports, contentDescription = null)
                  },
                  onClick = {
                    overflowMenuExpanded = false
                    onOpenTopDestination(TopMenuDestination.CONTROLS)
                  },
                  modifier = Modifier.testTag("dropdown_controls"),
                )
                DropdownMenuItem(
                  text = { Text(stringResource(R.string.games_title)) },
                  leadingIcon = {
                    Icon(Icons.Filled.FolderOpen, contentDescription = null)
                  },
                  onClick = {
                    overflowMenuExpanded = false
                    onOpenTopDestination(TopMenuDestination.GAMES)
                  },
                  modifier = Modifier.testTag("dropdown_games"),
                )
                DropdownMenuItem(
                  text = { Text(stringResource(R.string.menu_preview_preloader)) },
                  leadingIcon = {
                    Icon(Icons.Filled.PlayCircleOutline, contentDescription = null)
                  },
                  onClick = {
                    overflowMenuExpanded = false
                    onShowPreloader()
                  },
                  modifier = Modifier.testTag("dropdown_preloader"),
                )
                DropdownMenuItem(
                  text = { Text(stringResource(R.string.action_close)) },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Filled.PowerSettingsNew,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.error,
                    )
                  },
                  onClick = {
                    overflowMenuExpanded = false
                    onRequestCloseApp()
                  },
                  modifier = Modifier.testTag("dropdown_close"),
                )
              }
            }

            Spacer(modifier = Modifier.width(4.dp))

            FilledTonalIconButton(
              onClick = onRequestCloseApp,
              colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.error,
              ),
              modifier = Modifier.testTag("top_menu_close_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.action_close),
              )
            }
          },
        )
      },
      bottomBar = {
        if (!useNavRail && topDestination == TopMenuDestination.NONE) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
          ) {
            StudioTab.entries.forEach { tab ->
              val selected = currentTab == tab
              val label = stringResource(tab.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { onTabSelected(tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(text = label) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = MaterialTheme.colorScheme.primary,
                  selectedTextColor = MaterialTheme.colorScheme.primary,
                  indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                  unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("nav_bar_${tab.route}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useNavRail && topDestination == TopMenuDestination.NONE) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            StudioTab.entries.forEach { tab ->
              val selected = currentTab == tab
              val label = stringResource(tab.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { onTabSelected(tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(text = label) },
                colors = NavigationRailItemDefaults.colors(
                  selectedIconColor = MaterialTheme.colorScheme.primary,
                  selectedTextColor = MaterialTheme.colorScheme.primary,
                  indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                  unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("nav_rail_${tab.route}"),
              )
            }
          }
        }

        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.TopCenter,
        ) {
          Box(modifier = Modifier.widthIn(max = 840.dp)) {
            when (topDestination) {
              TopMenuDestination.CONTROLS -> ControllersScreen(
                uiState = uiState,
                onRescanHardware = onRescanHardware,
                onPcProfileSelected = onPcProfileSelected,
                onMouseSensitivityChange = onMouseSensitivityChange,
                onSmartCursorChange = onSmartCursorChange,
                onMarketControllerSelected = onMarketControllerSelected,
                onProtocolSelected = onProtocolSelected,
              )
              TopMenuDestination.GAMES -> GamesImportScreen(
                uiState = uiState,
                onSearchQueryChange = onGameSearchQueryChange,
                onPickFilesClick = onPickGameFiles,
                onRemoveGame = onRemoveStagedGame,
                onCopyImportScript = onCopyGamesImportScript,
              )
              TopMenuDestination.NONE -> when (currentTab) {
                StudioTab.DASHBOARD -> DashboardScreen(
                  uiState = uiState,
                  onActivateLowPower = onActivateLowPower,
                  onApplyPreset = onApplyPreset,
                  onNavigateToSettings = { onTabSelected(StudioTab.SETTINGS) },
                  onNavigateToPreview = { onTabSelected(StudioTab.EXPORT) },
                )
                StudioTab.SETTINGS -> SettingsScreen(
                  uiState = uiState,
                  onPrioritizeLowConsumptionChange = onPrioritizeLowConsumptionChange,
                  onRenderModeChange = onRenderModeChange,
                  onHostRamChange = onHostRamChange,
                  onHostOsChange = onHostOsChange,
                  onGpuTierChange = onGpuTierChange,
                  onGuestRamChange = onGuestRamChange,
                  onCpuCoresChange = onCpuCoresChange,
                  onResolutionChange = onResolutionChange,
                  onDpiChange = onDpiChange,
                  onFpsCapChange = onFpsCapChange,
                  onZramChange = onZramChange,
                  onLowTextureCacheChange = onLowTextureCacheChange,
                  onDisableShadowsChange = onDisableShadowsChange,
                )
                StudioTab.EXPORT -> ExportScreen(
                  uiState = uiState,
                  onFormatSelected = onFormatSelected,
                  onCopyConfig = onCopyConfig,
                  onShareConfig = onShareConfig,
                  onSaveConfig = onSaveConfig,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
fun LiteEmuPreloaderPreview() {
  LiteEmuTheme {
    PreloaderScreen(isDataLoaded = true, onScanHardware = {}, onFinished = {})
  }
}

@Preview(showBackground = true)
@Composable
fun LiteEmuDashboardPreview() {
  LiteEmuTheme {
    LiteEmuContent(
      uiState = EmulatorUiState(),
      currentTab = StudioTab.DASHBOARD,
      topDestination = TopMenuDestination.NONE,
      snackbarHostState = remember { SnackbarHostState() },
      onTabSelected = {},
      onOpenTopDestination = {},
      onShowPreloader = {},
      onRequestCloseApp = {},
      onActivateLowPower = {},
      onApplyPreset = {},
      onPrioritizeLowConsumptionChange = {},
      onRenderModeChange = {},
      onHostRamChange = {},
      onHostOsChange = {},
      onGpuTierChange = {},
      onGuestRamChange = {},
      onCpuCoresChange = {},
      onResolutionChange = {},
      onDpiChange = {},
      onFpsCapChange = {},
      onZramChange = {},
      onLowTextureCacheChange = {},
      onDisableShadowsChange = {},
      onFormatSelected = {},
      onCopyConfig = {},
      onShareConfig = {},
      onSaveConfig = {},
      onRescanHardware = {},
      onPcProfileSelected = {},
      onMouseSensitivityChange = {},
      onSmartCursorChange = {},
      onMarketControllerSelected = {},
      onProtocolSelected = {},
      onGameSearchQueryChange = {},
      onPickGameFiles = {},
      onRemoveStagedGame = {},
      onCopyGamesImportScript = {},
    )
  }
}

@Preview(showBackground = true)
@Composable
fun LiteEmuControllersPreview() {
  LiteEmuTheme {
    LiteEmuContent(
      uiState = EmulatorUiState(),
      currentTab = StudioTab.DASHBOARD,
      topDestination = TopMenuDestination.CONTROLS,
      snackbarHostState = remember { SnackbarHostState() },
      onTabSelected = {},
      onOpenTopDestination = {},
      onShowPreloader = {},
      onRequestCloseApp = {},
      onActivateLowPower = {},
      onApplyPreset = {},
      onPrioritizeLowConsumptionChange = {},
      onRenderModeChange = {},
      onHostRamChange = {},
      onHostOsChange = {},
      onGpuTierChange = {},
      onGuestRamChange = {},
      onCpuCoresChange = {},
      onResolutionChange = {},
      onDpiChange = {},
      onFpsCapChange = {},
      onZramChange = {},
      onLowTextureCacheChange = {},
      onDisableShadowsChange = {},
      onFormatSelected = {},
      onCopyConfig = {},
      onShareConfig = {},
      onSaveConfig = {},
      onRescanHardware = {},
      onPcProfileSelected = {},
      onMouseSensitivityChange = {},
      onSmartCursorChange = {},
      onMarketControllerSelected = {},
      onProtocolSelected = {},
      onGameSearchQueryChange = {},
      onPickGameFiles = {},
      onRemoveStagedGame = {},
      onCopyGamesImportScript = {},
    )
  }
}
