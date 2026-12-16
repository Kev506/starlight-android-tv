package com.starlight.models

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.navigation.NavHostController
import com.starlight.computers.ComputerManagerService.ComputerManagerBinder
import com.starlight.navigation.Screens
import com.starlight.nvstream.http.ComputerDetails
import com.starlight.nvstream.http.NvApp
import com.starlight.ui.helpers.ComputerHelper
import com.starlight.ui.helpers.DataCollectionHelper
import com.starlight.ui.helpers.FavoritesHelper
import com.starlight.ui.helpers.GameScreenHelper
import com.starlight.ui.helpers.HomeScreenHelper
import com.starlight.ui.helpers.OptionsHelper.TvItem
import com.starlight.ui.helpers.TvHomeHelper
import com.starlight.utils.AppComputerObject
import com.starlight.utils.ComputerObject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainViewModel : ViewModel() {

    var sessionStartTime: Long = 0L

    // Start tv stream session timer
    fun startSessionTimer() {
        sessionStartTime = System.currentTimeMillis()
    }

    // Get elapsed tv stream session time
    fun getElapsedSessionTimeSeconds(): Long {
        if (sessionStartTime == 0L) return 0L
        return (System.currentTimeMillis() - sessionStartTime) / 1000
    }

    // Clear tv stream session timer
    fun clearSessionTimer() {
        sessionStartTime = 0L
    }

    // MutableLiveData for tracking is menu required
    val isMenuRequired: LiveData<Boolean>
        field = MutableLiveData(true)

    // MutableLiveData for tracking is computer screen
    val isComputerScreen: LiveData<Boolean>
        field = MutableLiveData(true)

    // MutableLiveData for tracking is video screen
    val isVideoScreen: LiveData<Boolean>
        field = MutableLiveData(false)

    // MutableLiveData for tracking is deep link
    val isNotDeepLink: LiveData<Boolean>
        field = MutableLiveData(false)

    // MutableLiveData for tracking has session resumed
    val resumeSession: LiveData<Boolean>
        field = MutableLiveData(false)

    // MutableLiveData for tracking is back in progress
    val isBackInProgress: LiveData<Boolean>
        field = MutableLiveData(false)

    // MutableLiveData for tracking selected app
    val selectedApp: LiveData<AppComputerObject?>
        field = MutableLiveData<AppComputerObject?>()

    // MutableLiveData for setting video id
    val videoId: LiveData<String>
        field = MutableLiveData<String>()

    // MutableLiveData for tracking computer manager binder
    val binder: LiveData<ComputerManagerBinder>
        field = MutableLiveData<ComputerManagerBinder>()

    // MutableLiveData for tracking computer details
    val getComputer: LiveData<ComputerDetails>
        field = MutableLiveData<ComputerDetails>()

    // MutableLiveData for tracking home screen helper
    val homeViewHelper: LiveData<HomeScreenHelper>
        field = MutableLiveData<HomeScreenHelper>()

    // MutableLiveData for tracking game screen helper
    val gameScreenHelper: LiveData<GameScreenHelper>
        field = MutableLiveData<GameScreenHelper>()

    // MutableLiveData for tracking favorites helper
    val favsHelper: LiveData<FavoritesHelper>
        field = MutableLiveData<FavoritesHelper>()

    // MutableLiveData for tracking data collection helper
    val dataCollectionHelper: LiveData<DataCollectionHelper>
        field = MutableLiveData<DataCollectionHelper>()

    // MutableLiveData for tracking computer helper
    val computerHelper: LiveData<ComputerHelper>
        field = MutableLiveData<ComputerHelper>()

    // MutableLiveData for tracking tv screen helper
    val tvHelper: LiveData<TvHomeHelper>
        field = MutableLiveData<TvHomeHelper>()

    // MutableLiveData for tracking start with quit
    val startWithQuit: LiveData<Boolean>
        field = MutableLiveData(false)

    // MutableStateFlow for tracking pc state
    val noPcFoundState: LiveData<Boolean>
        field = MutableLiveData(true)

    // MutableLiveData for tracking refresh id
    val refreshId: LiveData<Int>
        field = MutableLiveData(0)

    // MutableStateFlow for tracking crash count
    val crashCountFlow: LiveData<Int>
        field = MutableLiveData(0)

    // MutableStateFlow for tracking crash state
    val crashStateFlow: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for language data
    val languageChanged: LiveData<Boolean>
        field = MutableLiveData<Boolean>()

    // LiveData for reloaded data
    val reloaded: LiveData<Boolean>
        field = MutableLiveData<Boolean>()

    // LiveData for app running state
    val isAppRunning: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for app stopped state
    val isStopped: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for details screen state
    val isDetailsScreen: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for options screen state
    val isOptionsScreen: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for screen state
    val screen: LiveData<String>
        field = MutableLiveData<String>()

    // LiveData for TV screen state
    val isTVScreen: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for navigation controller
    val navController: LiveData<NavHostController>
        field = MutableLiveData<NavHostController>()

    // LiveData for show dialog state
    val showDialog: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for alert dialog state
    val openAlertDialog: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for tv alert dialog state
    val tvOpenAlertDialog: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for loader state
    val showLoaderState: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for app loader state
    val showAppLoaderState: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for computer loader state
    val showComputerLoaderState: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for paired state
    val isPaired: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for offline state
    val isOffline: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for dialog message
    val dialogMessage: LiveData<String>
        field = MutableLiveData("")

    // LiveData for dialog title
    val dialogTitle: LiveData<String>
        field = MutableLiveData("")

    // LiveData for button text
    val cancelButtonText: LiveData<String>
        field = MutableLiveData("")

    // LiveData for confirm button text
    val confirmButtonText: LiveData<String>
        field = MutableLiveData("")

    // LiveData for neutral button text
    val neutralButtonText: LiveData<String>
        field = MutableLiveData("")

    // LiveData for is cancel required
    val isCancelRequired: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for is neutral required
    val isNeutralRequired: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for dialog image
    val image: LiveData<Int>
        field = MutableLiveData<Int>()

    // LiveData for download progress
    private val _downloadProgress = MutableStateFlow(0f)
    val downloadProgress = _downloadProgress.asStateFlow()

    // LiveData for quitting Dialog
    val isQuitting: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for show progress dialog
    val showProgressDialog: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for progress message
    val progressMessage: LiveData<String>
        field = MutableLiveData("")

    // LiveData for error state
    val isErrorState: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for perf overlay
    val perfOverlay: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for perf overlay text
    val perfOverlayText: LiveData<String>
        field = MutableLiveData("")

    // LiveData for stats required
    val statsRequired: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for in-stream quick settings overlay
    val showInStreamSettings: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for notification overlay
    val notificationOverlay: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for notification overlay text
    val notificationOverlayText: LiveData<String>
        field = MutableLiveData("")

    // LiveData for dismiss on back
    val dismissOnBack: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for doNetTest
    val doNetTest: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for isHelp
    val isHelp: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for isCrash
    val isCrash: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for isDelete
    val isDelete: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for isPairing
    val isPairing: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for selected PC
    val selectedPc: LiveData<ComputerDetails?>
        field = MutableLiveData<ComputerDetails?>()

    // LiveData for last running appId
    val lastRunningAppId: LiveData<Int>
        field = MutableLiveData(0)

    // LiveData for side menu state
    val isSideMenuOpen: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for selected menu item
    val menuItemSelected: LiveData<Int>
        field = MutableLiveData(0)

    // LiveData for is main view
    val isMainView: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for is moving
    val isGridMoving: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for is favorites visible
    val isFavoritesVisible: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for drawer can focus
    val currentRoute: LiveData<String>
        field = MutableLiveData(Screens.MainScreen.route)

    // LiveData for stats enabled
    val isStatsEnabled: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for has favorites
    val hasFavorites: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for has database
    val hasDataBase: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for database cleared
    val isDatabaseCleared: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for computer changed
    val computerChanged: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for can go back
    val canGoBack: LiveData<Boolean>
        field = MutableLiveData(true)

    // LiveData for is favs
    val isFavs: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for pair state
    val pairState: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for show hidden apps
    val showHiddenApps: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for is hdr supported
    val isHdrSupported: LiveData<Boolean>
        field = MutableLiveData(false)

    // LiveData for unique id string
    val uniqueIdString: LiveData<String>
        field = MutableLiveData("")

    // LiveData for uuid string
    val uuidString: LiveData<String>
        field = MutableLiveData("")

    // LiveData for url
    val url: LiveData<String>
        field = MutableLiveData("")

    // LiveData for pc name
    val pcName: LiveData<String>
        field = MutableLiveData("")

    // LiveData for app name
    val appName: LiveData<String>
        field = MutableLiveData("")

    // LiveData for name
    val name: LiveData<String>
        field = MutableLiveData("")

    // LiveData for app id
    val appId: LiveData<String>
        field = MutableLiveData("")

    // LiveData for app
    val app: LiveData<NvApp>
        field = MutableLiveData<NvApp>()

    // LiveData for x509 cert
    val cert: LiveData<ByteArray>
        field = MutableLiveData<ByteArray>()

    // LiveData for computer manager binder
    val managerBinder: LiveData<ComputerManagerBinder>
        field = MutableLiveData<ComputerManagerBinder>()

    // LiveData for computer details
    val computer: LiveData<ComputerDetails>
        field = MutableLiveData<ComputerDetails>()

    // LiveData for cached app name
    val cachedAppName: LiveData<String>
        field = MutableLiveData("")

    // Items list for the OptionsScreen
    val items = mutableStateListOf<TvItem>()
    val tvItems: List<TvItem> = items

    // Videos list for the VideoScreen
    val videos = mutableStateListOf<DbVideoItem>()
    val videoItems: List<DbVideoItem> = videos

    // Items list for the grid
    val appItems = mutableStateListOf<AppComputerObject>()
    val itemList: List<AppComputerObject> = appItems

    // All apps list for the grid
    val allApps = mutableListOf<AppComputerObject>()

    // Computer objects list for the grids
    val computerObjects = mutableListOf<ComputerObject>()

    // Computers list for the grids
    val computerItems = mutableStateListOf<ComputerObject>()
    val computers: List<ComputerObject> = computerItems

    fun setCachedAppName(value: String?) {
        this.cachedAppName.value = value ?: ""
    }

    fun setComputer(computer: ComputerDetails?) {
        this.computer.value = computer
    }

    fun setManagerBinder(value: ComputerManagerBinder) {
        this.managerBinder.value = value
    }

    fun setCert(value: ByteArray?) {
        this.cert.value = value
    }

    fun setApp(value: NvApp) {
        this.app.value = value
    }

    fun setAppId(value: String) {
        this.appId.value = value
    }

    fun setName(value: String) {
        this.name.value = value
    }

    fun setAppName(value: String) {
        this.appName.value = value
    }

    fun setPcName(value: String) {
        this.pcName.value = value
    }

    fun setUrl(value: String) {
        this.url.value = value
    }

    fun setUuidString(value: String?) {
        this.uuidString.value = value
    }

    fun setUniqueIdString(value: String) {
        this.uniqueIdString.value = value
    }

    fun setIsHdrSupported(value: Boolean) {
        this.isHdrSupported.value = value
    }

    fun setShowHiddenApps(value: Boolean) {
        this.showHiddenApps.value = value
    }

    fun setPairState(value: Boolean) {
        this.pairState.value = value
    }

    fun setisFavs(value: Boolean) {
        this.isFavs.value = value
    }

    fun setCanGoBack(value: Boolean) {
        this.canGoBack.value = value
    }

    fun setComputerChanged(value: Boolean) {
        computerChanged.value = value
    }

    fun setIsDatabaseCleared(value: Boolean) {
        isDatabaseCleared.value = value
    }

    fun setLanguageChanged(value: Boolean) {
        languageChanged.value = value
    }

    fun setReloaded(reloaded: Boolean) {
        this.reloaded.value = reloaded
    }

    fun setAppRunning(isAppRunning: Boolean) {
        this.isAppRunning.value = isAppRunning
    }

    fun setIsStopped(isStopped: Boolean) {
        this.isStopped.value = isStopped
    }

    fun setDetailsScreenState(isDetailsScreen: Boolean) {
        this.isDetailsScreen.value = isDetailsScreen
    }

    fun setOptionsScreenState(isOptionsScreen: Boolean) {
        this.isOptionsScreen.value = isOptionsScreen
    }

    fun setScreenState(screen: String) {
        this.screen.value = screen
    }

    fun setTVScreenState(isTVScreen: Boolean) {
        this.isTVScreen.value = isTVScreen
    }

    fun setNavController(controller: NavHostController) {
        navController.value = controller
    }

    fun updateNoPcFound(noPcFound: Boolean) {
        noPcFoundState.value = noPcFound
    }

    fun updateCrashState(crashState: Boolean) {
        crashStateFlow.value = crashState
    }

    fun updateCrashCount(crashCount: Int) {
        crashCountFlow.value = crashCount
    }

    fun triggerReload() {
        refreshId.value = (refreshId.value ?: 0) + 1
    }

    fun setDialogValue(value: Boolean) {
        openAlertDialog.value = value
    }

    fun setDialogMessage(text: String) {
        dialogMessage.value = text
    }

    fun setDialogTitle(text: String) {
        dialogTitle.value = text
    }

    fun setCancelButtonLabel(text: String) {
        cancelButtonText.value = text
    }

    fun setConfirmButtonLabel(text: String) {
        confirmButtonText.value = text
    }

    fun setIsCancelRequired(value: Boolean) {
        isCancelRequired.value = value
    }

    fun setIsNeutralRequired(value: Boolean) {
        isNeutralRequired.value = value
    }

    fun setDialogImage(image: Int) {
        this.image.value = image
    }

    fun setLoaderValue(value: Boolean) {
        showLoaderState.value = value
    }

    fun setComputerLoaderValue(value: Boolean) {
        showComputerLoaderState.value = value
    }

    fun updateDownloadProgress(progress: Float) {
        _downloadProgress.value = progress
    }

    fun setIsQuitting(value: Boolean) {
        isQuitting.value = value
    }

    fun setProgressDialog(value: Boolean) {
        showProgressDialog.value = value
    }

    fun setProgressMessage(value: String) {
        progressMessage.value = value
    }

    fun setIsError(value: Boolean) {
        isErrorState.value = value
    }

    fun setPerfOverlay(value: Boolean) {
        perfOverlay.value = value
    }

    fun setPerfText(value: String) {
        perfOverlayText.value = value
    }

    fun setNotificationOverlay(value: Boolean) {
        notificationOverlay.value = value
    }

    fun setNotificationText(value: String) {
        notificationOverlayText.value = value
    }

    fun setDismissOnBack(value: Boolean) {
        dismissOnBack.value = value
    }

    fun setSelectedApp(app: AppComputerObject?) {
        selectedApp.value = app
    }

    fun setBinder(binder: ComputerManagerBinder?) {
        this.binder.value = binder
    }

    fun setComputerDetails(computer: ComputerDetails?) {
        getComputer.value = computer ?: ComputerDetails()
    }

    fun setStartWithQuit(value: Boolean) {
        startWithQuit.value = value
    }

    fun setDoNetTest(value: Boolean) {
        doNetTest.value = value
    }

    fun setIsHelp(value: Boolean) {
        isHelp.value = value
    }

    fun setIsCrash(value: Boolean) {
        isCrash.value = value
    }

    fun setIsDelete(value: Boolean) {
        isDelete.value = value
    }

    fun setIsPairing(value: Boolean) {
        isPairing.value = value
    }

    fun setSelectedPc(computer: ComputerDetails?) {
        selectedPc.value = computer
    }

    fun setLastRunningAppId(appId: Int) {
        lastRunningAppId.value = appId
    }

    fun setIsSideMenuOpen(value: Boolean) {
        isSideMenuOpen.value = value
    }

    fun setComputerHelper(value: ComputerHelper) {
        computerHelper.value = value
    }

    fun setTvHelper(value: TvHomeHelper) {
        tvHelper.value = value
    }

    fun setItemSelected(value: Int) {
        menuItemSelected.value = value
    }

    fun setDataCollectionHelper(value: DataCollectionHelper) {
        dataCollectionHelper.value = value
    }

    fun setIsMainView(value: Boolean) {
        isMainView.value = value
    }

    fun setIsGridMoving(moving: Boolean) {
        isGridMoving.value = moving
    }

    fun setHomeViewHelper(homeViewHelper: HomeScreenHelper) {
        this.homeViewHelper.value = homeViewHelper
    }

    fun setGameScreenHelper(gameScreenHelper: GameScreenHelper) {
        this.gameScreenHelper.value = gameScreenHelper
    }

    fun setFavsHelper(favsHelper: FavoritesHelper) {
        this.favsHelper.value = favsHelper
    }

    fun setFavoritesVisibility(visible: Boolean) {
        isFavoritesVisible.value = visible
    }

    fun setRoute(route: String) {
        currentRoute.value = route
    }

    fun setIsPaired(value: Boolean) {
        isPaired.value = value
    }

    fun setIsOffline(value: Boolean) {
        isOffline.value = value
    }

    fun setHasFavorites(value: Boolean) {
        hasFavorites.value = value
    }

    fun setIsStatsEnabled(value: Boolean) {
        isStatsEnabled.value = value
    }

    fun setHasDataBase(value: Boolean) {
        hasDataBase.value = value
    }

    fun setStatsRequired(value: Boolean) {
        statsRequired.value = value
    }

    fun setVideoId(value: String?) {
        videoId.value = value ?: ""
    }

    fun setIsMenuRequired(value: Boolean) {
        isMenuRequired.value = value
    }

    fun setBackInProgress(value: Boolean) {
        isBackInProgress.value = value
    }

    fun setAppLoaderValue(value: Boolean) {
        showAppLoaderState.value = value
    }

    fun setResumeSession(value: Boolean) {
        resumeSession.value = value
    }

    fun setIsNotDeepLink(value: Boolean) {
        isNotDeepLink.value = value
    }

    fun setTvAlertDialog(value: Boolean) {
        tvOpenAlertDialog.value = value
    }

    fun setIsVideoScreen(value: Boolean) {
        isVideoScreen.value = value
    }

    fun setIsComputerScreen(value: Boolean) {
        isComputerScreen.value = value
    }

    fun setShowDialog(value: Boolean) {
        showDialog.value = value
    }

    fun setShowInStreamSettings(value: Boolean) {
        showInStreamSettings.value = value
    }

}