package me.weishu.kernelsu.data.repository

interface SettingsRepository {
    // ---- remaining upstream VM fields (expanded sections + extension placeholders) ----
    var activeBackgroundFile: String
    var hasActiveBackground: Boolean
    var derivesKeyColorFromBackground: Boolean
    var builtinZygisk: Boolean
    var moduleSortManual: Boolean
    var moduleSortMetamoduleFirst: Boolean
    var moduleSortNameOrder: String
    var moduleSortWebUiFirst: Boolean
    var moduleSortZygiskFirst: Boolean
    var appearanceSectionExpanded: Boolean
    var backgroundAppearanceExpanded: Boolean
    var backgroundSectionExpanded: Boolean
    var bottomBarSectionExpanded: Boolean
    var colorsSectionExpanded: Boolean
    var detailsSectionExpanded: Boolean
    var homeCardSectionExpanded: Boolean
    var interactionSectionExpanded: Boolean
    var themePackageSectionExpanded: Boolean
    fun getAvcSpoofStatus(): String
    fun isAvcSpoofEnabled(): Boolean
    fun setAvcSpoofEnabled(enabled: Boolean): Boolean
    fun getMountHideStatus(): String
    fun isMountHideEnabled(): Boolean
    fun setMountHideEnabled(enabled: Boolean): Int

    // ---- SukiSU Nova remaining appearance fields ----
    var showAiHomeCard: Boolean
    var customHomeTitle: String
    var checkCiUpdate: Boolean
    var autoDeleteUpdateApk: Boolean
    var autoDeleteModuleZip: Boolean
    var extractColorFromBackground: Boolean
    var hideHomeWarnings: Boolean
    var showFullStatus: Boolean
    var appIconId: String
    var appLanguage: String
    var appIconDynamicColor: Boolean
    var customTexts: Map<String, String>

    var uiMode: String
    var checkUpdate: Boolean
    var checkModuleUpdate: Boolean
    var themeMode: Int
    var miuixMonet: Boolean
    var keyColor: Int
    var colorStyle: String
    var colorSpec: String

    /** Serialized SukiSU Nova appearance overlay (color tokens + image effects). */
    var customAppearanceJson: String

    // ---- SukiSU Nova theme store config ----
    var themeStoreBaseUrl: String
    var themeStoreToken: String
    var themeStoreAuthorId: String
    var themeStoreAuthorName: String
    var themeStoreAdminUrl: String
    var themeStoreExtraSources: List<me.weishu.kernelsu.data.model.ThemeStoreSourceConfig>
    var themeStoreUploadSource: String
    var themeStoreGridLayout: Boolean

    // ---- SukiSU Nova theme package fields (adaptive/background/home appearance) ----
    var customBackgroundUri: String
    var customBackgroundUpdatedAt: Long
    var useSystemWallpaper: Boolean
    var cardBackgroundAlphaPercent: Int
    var customBackgroundBlurPercent: Int
    var customBackgroundScrimPercent: Int
    var hideHomeCardStatusText: Boolean
    var hideHomeCardDecoration: Boolean
    var homeCardImagePath: String
    var homeStatusAlignment: String
    var homeStatusScale: Float
    var homePillScale: Float
    var homeStatusWidthFraction: Float
    var homeCardImageStyle: String
    var showHomeCardImageWithoutBackground: Boolean
    var bottomBarIcons: Map<String, String>
    var adaptiveThemeJson: String
    var adaptiveAppliedMode: Int
    var adaptiveDraftJson: String
    var enableProgressiveBlur: Boolean
    var homeLayout: String
    var homeCardStickers: List<me.weishu.kernelsu.ui.util.HomeCardSticker>

    /** Absolute path of the user-chosen app background image; empty means disabled. */
    var appBackgroundPath: String

    /** How opaque the theme surface stays on top of the background image (0f..0.95f). */
    var appBackgroundDim: Float

    /**
     * How dark the cards, lists and sheets stay on top of the background image (0f..0.95f).
     * A negative value means "follow [appBackgroundDim]".
     */
    var appCardDim: Float
    var enablePredictiveBack: Boolean
    var enableSwipeDismiss: Boolean
    var pagerInterceptionMode: Int
    var enableBlur: Boolean
    var enableFloatingBottomBar: Boolean
    var enableFloatingBottomBarBlur: Boolean
    var enableNavigationBadge: Boolean
    var navigationRailExpanded: Boolean
    var pageScale: Float
    var moduleDescriptionMaxLines: Int
    var enableWebDebugging: Boolean
    var moduleSortEnabledFirst: Boolean
    var moduleSortActionFirst: Boolean
    /** Name of the [me.weishu.kernelsu.ui.screen.modulerepo.RepoSort] entry. */
    var moduleRepoSortOrder: String
    var superuserShowSystemApps: Boolean
    var superuserShowOnlyPrimaryUserApps: Boolean
    var superuserSortOption: Int
    var suLogFilters: Set<String>?
    var autoJailbreak: Boolean
    var useSoftReboot: Boolean
    val intentToken: String

    suspend fun getSuCompatStatus(): String
    suspend fun getSuCompatPersistValue(): Long?
    fun isSuEnabled(): Boolean
    fun setSuEnabled(enabled: Boolean): Boolean
    fun setSuCompatModePref(mode: Int)
    fun getSuCompatModePref(): Int

    suspend fun getKernelUmountStatus(): String
    fun isKernelUmountEnabled(): Boolean
    fun setKernelUmountEnabled(enabled: Boolean): Boolean

    suspend fun getSelinuxHideStatus(): String
    fun isSelinuxHideEnabled(): Boolean
    fun setSelinuxHideEnabled(enabled: Boolean): Int

    suspend fun getSulogStatus(): String
    suspend fun getSulogPersistValue(): Long?
    suspend fun getSulogValue(): Long?
    fun setSulogEnabled(enabled: Boolean): Boolean

    suspend fun getAdbRootStatus(): String
    suspend fun getAdbRootPersistValue(): Long?
    suspend fun getAdbRootValue(): Long?
    fun setAdbRootEnabled(enabled: Boolean): Boolean
    suspend fun getShellSuAdbOnlyStatus(): String
    suspend fun getShellSuAdbOnlyPersistValue(): Long?
    suspend fun getShellSuAdbOnlyValue(): Long?
    fun setShellSuAdbOnlyEnabled(enabled: Boolean): Boolean

    fun isDefaultUmountModules(): Boolean
    fun setDefaultUmountModules(enabled: Boolean): Boolean

    fun isLkmMode(): Boolean

    fun execKsudFeatureSave()
}
