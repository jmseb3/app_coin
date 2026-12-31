package com.wonddak.coinaverage.ui

import com.wonddak.coinaverage.ui.dialog.LocalDialogInsets
import androidx.compose.runtime.CompositionLocalProvider
import android.app.AlertDialog
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.wonddak.coinaverage.Const
import com.wonddak.coinaverage.room.AppDatabase
import com.wonddak.coinaverage.ui.dialog.NameDialog
import com.wonddak.coinaverage.ui.main.AdvertView
import com.wonddak.coinaverage.ui.main.BackOnPressedExitApp
import com.wonddak.coinaverage.ui.main.DrawerView
import com.wonddak.coinaverage.ui.main.TopAppBarView
import com.wonddak.coinaverage.ui.theme.MATCH1
import com.wonddak.coinaverage.ui.theme.MATCH2
import com.wonddak.coinaverage.ui.view.CoinListView
import com.wonddak.coinaverage.ui.view.GraphView
import com.wonddak.coinaverage.ui.view.MainView
import com.wonddak.coinaverage.ui.view.SettingView
import com.wonddak.coinaverage.util.AdManager
import com.wonddak.coinaverage.util.Config
import com.wonddak.coinaverage.viewmodel.CoinViewModel
import com.wonddak.coinaverage.viewmodel.CoinViewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var keep = true
    private lateinit var viewModel: CoinViewModel
    private lateinit var appUpdateManager: AppUpdateManager
    private val adManager by lazy { AdManager(this) }


    private fun initViewModel() {
        val config = Config.getInstance(this)
        val db = AppDatabase.getInstance(this)
        val factory = CoinViewModelFactory(db, config)
        viewModel = ViewModelProvider(this, factory)[CoinViewModel::class.java]
    }

    private val updateLauncher =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            if (result.resultCode != RESULT_OK) {
                AlertDialog.Builder(this)
                    .setPositiveButton("확인", null)
                    .setMessage(if (result.resultCode == RESULT_CANCELED) "업데이트를 취소했습니다."
                        else "업데이트하지 못했습니다. Play 스토어에서 다시 시도해 주세요.")
                    .show()
            }
        }

    private val updateListener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) {
            popupSnackbarForCompleteUpdate()
        }
    }

    override fun onDestroy() {
        appUpdateManager.unregisterListener(updateListener)
        super.onDestroy()
    }

    private fun initAppUpdater() {
        appUpdateManager = AppUpdateManagerFactory.create(this)
        appUpdateManager.registerListener(updateListener)
        appUpdateManager.appUpdateInfo.addOnSuccessListener(this) { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
            ) {
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    updateLauncher,
                    AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE)
                        .setAllowAssetPackDeletion(true)
                        .build()
                )
            }
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition { keep }
        super.onCreate(savedInstanceState)
        // Android 15+ enforces edge-to-edge for this target SDK.
        if (Build.VERSION.SDK_INT < 35) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
        }

        initViewModel()
        initAppUpdater()
        adManager.initAd()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.id.collect {
                    if (it >= 0) {
                        keep = false
                    }
                }
            }
        }

        setContent {
            MaterialTheme {
                // A surface container using the 'background' color from the theme

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MATCH2
                ) {
                    val scope = rememberCoroutineScope()
                    val drawerState = rememberDrawerState(DrawerValue.Closed)
                    val navController = rememberNavController()
                    val snackbarHostState = remember { SnackbarHostState() }


                    LaunchedEffect(viewModel.showUpdateNeed) {
                        if (viewModel.showUpdateNeed) {
                            val result = snackbarHostState.showSnackbar(
                                message = "업데이트 준비가 끝났습니다. 나중에 재시작해도 됩니다.",
                                actionLabel = "재시작",
                                withDismissAction = true,
                                duration = SnackbarDuration.Long
                            )
                            when(result) {
                                SnackbarResult.ActionPerformed -> {
                                    appUpdateManager.completeUpdate()
                                }
                                SnackbarResult.Dismissed -> viewModel.showUpdateNeed = false
                            }
                        }
                    }
                    val entry by navController.currentBackStackEntryAsState()
                    val route = entry?.destination?.route
                    val selected by viewModel.nowInfo.collectAsState()
                    val title = when (route) {
                        Const.Nav.List -> "종목 목록"
                        Const.Nav.Chart -> "손실 복구율 계산기"
                        Const.Nav.Setting -> "설정"
                        else -> selected?.coinInfo?.coinName.orEmpty()
                    }
                    var showAddDialog by rememberSaveable {
                        mutableStateOf(false)
                    }
                    val rewardTime by viewModel.reward.collectAsState()
                    val rewardEnd = rewardTime + 86_400_000L
                    var adFree by remember(rewardEnd) { mutableStateOf(rewardEnd > System.currentTimeMillis()) }
                    LaunchedEffect(rewardEnd) {
                        delay(rewardEnd - System.currentTimeMillis())
                        adFree = false
                    }
                    val panes = rememberPanes(this@MainActivity, route == Const.Nav.Main)
                    val focus = LocalFocusManager.current
                    CompositionLocalProvider(LocalDialogInsets provides panes.dialogInsets) {
                        panes.secondary?.let { inset ->
                            Box(Modifier.fillMaxSize().padding(inset).consumeWindowInsets(inset).safeDrawingPadding()) {
                                CoinListView(viewModel, selected?.coinInfo?.coinId) {
                                    focus.clearFocus()
                                }
                            }
                        }
                        ModalNavigationDrawer(
                            modifier = Modifier.padding(panes.primary).consumeWindowInsets(panes.primary),
                            drawerState = drawerState,
                            drawerContent = {
                                DrawerView(
                                    route = route,
                                    closeDrawer = {
                                        scope.launch {
                                            drawerState.close()
                                        }
                                    },
                                    navigation = {
                                        navController.navigate(it) {
                                            launchSingleTop = true
                                            popUpTo(Const.Nav.Main)
                                        }
                                    })
                            }
                        ) {
                            val density = LocalDensity.current
                            val keyboard = WindowInsets.ime.getBottom(density)
                            val available = LocalWindowInfo.current.containerDpSize.height -
                                with(density) { keyboard.toDp() }
                            val compactInput = keyboard > 0 && (panes.short || available < 420.dp * density.fontScale)
                            Scaffold(
                                containerColor = MATCH2,
                                contentWindowInsets = WindowInsets.safeDrawing,
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                topBar = {
                                    Column(
                                        Modifier.background(MATCH1).windowInsetsPadding(
                                            WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                                        )
                                    ) {
                                        if (!adFree && !panes.short) {
                                            AdvertView(
                                                paneHeight = LocalWindowInfo.current.containerDpSize.height -
                                                    panes.primary.calculateBottomPadding(),
                                                keyboardVisible = keyboard > 0
                                            )
                                        }
                                        if (!compactInput) TopAppBarView(
                                            title = title,
                                            showAdd = route == Const.Nav.Main || route == Const.Nav.List,
                                            openDrawer = {
                                                scope.launch {
                                                    drawerState.open()
                                                }
                                            }
                                        ) {
                                            showAddDialog = true
                                        }
                                    }
                                },
                            ) { padding ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(padding)
                                        .consumeWindowInsets(padding)
                                ) {
                                    NavHost(
                                        navController = navController,
                                        startDestination = Const.Nav.Main
                                    ) {
                                        composable(Const.Nav.Main) {
                                            BackOnPressedExitApp()
                                            MainView(viewModel = viewModel, compactInput = compactInput)
                                        }
                                        composable(Const.Nav.List) {
                                            CoinListView(viewModel = viewModel) {
                                                navController.popBackStack(Const.Nav.Main, false)
                                            }
                                        }
                                        composable(Const.Nav.Chart) {
                                            GraphView()
                                        }
                                        composable(Const.Nav.Setting) {
                                            SettingView(
                                                rewardEnd = if (adFree) rewardEnd else null,
                                                viewModel = viewModel
                                            ) {
                                                adManager.showRewardAd {
                                                    viewModel.setReward(System.currentTimeMillis())
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (showAddDialog) {
                            NameDialog(
                                coinInfoAndCoinDetail = null,
                                onDismissRequest = { showAddDialog = false },
                            ) { name, isStock ->
                                viewModel.insertCoin(name, isStock)
                                if (route == Const.Nav.List) navController.popBackStack(Const.Nav.Main, false)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()

        appUpdateManager
            .appUpdateInfo
            .addOnSuccessListener(this) { appUpdateInfo ->
                if (appUpdateInfo.updateAvailability()
                    == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
                ) {
                    // If an in-app update is already running, resume the update.
                    appUpdateManager.startUpdateFlowForResult(
                        appUpdateInfo,
                        updateLauncher,
                        AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE)
                            .setAllowAssetPackDeletion(true)
                            .build()
                    )
                }else if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                    popupSnackbarForCompleteUpdate()
                }
            }
    }

    private fun popupSnackbarForCompleteUpdate() {
        viewModel.showUpdateNeed = true
    }

}