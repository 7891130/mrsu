package me.weishu.kernelsu.data.repository

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.edit
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import com.topjohnwu.superuser.ShellUtils
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.magica.BootCompletedReceiver
import me.weishu.kernelsu.ui.UiMode
import me.weishu.kernelsu.ui.screen.modulerepo.RepoSort
import me.weishu.kernelsu.ui.util.execKsud
import me.weishu.kernelsu.ui.util.getFeaturePersistValue
import me.weishu.kernelsu.ui.util.getFeatureValue
import me.weishu.kernelsu.ui.util.getFeatureStatus
import java.security.SecureRandom


// SukiSU Nova home appearance preference keys
internal const val KEY_CUSTOM_HOME_TITLE = "custom_home_title"
internal const val KEY_HIDE_HOME_CARD_DECORATION = "hide_home_card_decoration"
internal const val KEY_HIDE_HOME_CARD_STATUS_TEXT = "hide_home_card_status_text"
internal const val KEY_HOME_CARD_STICKERS = "home_card_stickers"
internal const val KEY_HOME_CARD_IMAGE_PATH = "home_card_image_path"
internal const val KEY_HOME_CARD_IMAGE_STYLE = "home_card_image_style"
internal const val KEY_HOME_LAYOUT = "home_layout"
internal const val KEY_HOME_STATUS_ALIGNMENT = "home_status_alignment"
internal const val KEY_HOME_STATUS_SCALE = "home_status_scale"
internal const val KEY_HOME_PILL_SCALE = "home_pill_scale"
internal const val KEY_HOME_STATUS_WIDTH_FRACTION = "home_status_width_fraction"
internal const val KEY_SHOW_HOME_CARD_IMAGE_WITHOUT_BACKGROUND = "show_home_card_image_without_background"

private const val SETTINGS_PREFS = "settings"
private const val KEY_USE_SOFT_REBOOT = "soft_reboot"

/** Prefer soft reboot: always in jailbreak mode, or when the setting is enabled. */
fun isSoftRebootPreferred(): Boolean =
    Natives.isLateLoadMode || ksuApp.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
        .getBoolean(KEY_USE_SOFT_REBOOT, false)

class SettingsRepositoryImpl : SettingsRepository {

    private companion object {
        private const val INTENT_TOKEN_KEY = "intent_token"
        private val secureRandom = SecureRandom()
    }

    private val prefs by lazy {
        ksuApp.getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
    }

    override var uiMode: String
        get() = prefs.getString("ui_mode", UiMode.DEFAULT_VALUE) ?: UiMode.DEFAULT_VALUE
        set(value) = prefs.edit { putString("ui_mode", value) }

    override var checkUpdate: Boolean
        get() = prefs.getBoolean("check_update", true)
        set(value) = prefs.edit { putBoolean("check_update", value) }

    override var checkModuleUpdate: Boolean
        get() = prefs.getBoolean("module_check_update", true)
        set(value) = prefs.edit { putBoolean("module_check_update", value) }

    override var themeMode: Int
        get() = prefs.getInt("color_mode", 0)
        set(value) = prefs.edit { putInt("color_mode", value) }

    override var miuixMonet: Boolean
        get() = prefs.getBoolean("miuix_monet", false)
        set(value) = prefs.edit { putBoolean("miuix_monet", value) }

    override var keyColor: Int
        get() = prefs.getInt("key_color", 0)
        set(value) = prefs.edit { putInt("key_color", value) }

    override var colorStyle: String
        get() = prefs.getString("color_style", PaletteStyle.TonalSpot.name) ?: PaletteStyle.TonalSpot.name
        set(value) = prefs.edit { putString("color_style", value) }

    override var colorSpec: String
        get() = prefs.getString("color_spec", ColorSpec.SpecVersion.SPEC_2025.name) ?: ColorSpec.SpecVersion.SPEC_2025.name
        set(value) = prefs.edit { putString("color_spec", value) }

    override var customAppearanceJson: String
        get() = prefs.getString("custom_appearance_json", "") ?: ""
        set(value) = prefs.edit { putString("custom_appearance_json", value) }

    // ---- remaining upstream VM fields ----
    override var activeBackgroundFile: String
        get() = prefs.getString("active_background_file", "") ?: ""
        set(value) = prefs.edit { putString("active_background_file", value) }
    override var hasActiveBackground: Boolean
        get() = prefs.getBoolean("has_active_background", false)
        set(value) = prefs.edit { putBoolean("has_active_background", value) }
    override var derivesKeyColorFromBackground: Boolean
        get() = prefs.getBoolean("derives_key_color_from_background", false)
        set(value) = prefs.edit { putBoolean("derives_key_color_from_background", value) }
    override var builtinZygisk: Boolean
        get() = prefs.getBoolean("builtin_zygisk", false)
        set(value) = prefs.edit { putBoolean("builtin_zygisk", value) }
    override var moduleSortManual: Boolean
        get() = prefs.getBoolean("module_sort_manual", false)
        set(value) = prefs.edit { putBoolean("module_sort_manual", value) }
    override var moduleSortMetamoduleFirst: Boolean
        get() = prefs.getBoolean("module_sort_metamodule_first", false)
        set(value) = prefs.edit { putBoolean("module_sort_metamodule_first", value) }
    override var moduleSortNameOrder: String
        get() = prefs.getString("module_sort_name_order", "") ?: ""
        set(value) = prefs.edit { putString("module_sort_name_order", value) }
    override var moduleSortWebUiFirst: Boolean
        get() = prefs.getBoolean("module_sort_webui_first", false)
        set(value) = prefs.edit { putBoolean("module_sort_webui_first", value) }
    override var moduleSortZygiskFirst: Boolean
        get() = prefs.getBoolean("module_sort_zygisk_first", false)
        set(value) = prefs.edit { putBoolean("module_sort_zygisk_first", value) }
    override var appearanceSectionExpanded: Boolean
        get() = prefs.getBoolean("appearance_section_expanded", true)
        set(value) = prefs.edit { putBoolean("appearance_section_expanded", value) }
    override var backgroundAppearanceExpanded: Boolean
        get() = prefs.getBoolean("background_appearance_expanded", false)
        set(value) = prefs.edit { putBoolean("background_appearance_expanded", value) }
    override var backgroundSectionExpanded: Boolean
        get() = prefs.getBoolean("background_section_expanded", false)
        set(value) = prefs.edit { putBoolean("background_section_expanded", value) }
    override var bottomBarSectionExpanded: Boolean
        get() = prefs.getBoolean("bottom_bar_section_expanded", false)
        set(value) = prefs.edit { putBoolean("bottom_bar_section_expanded", value) }
    override var colorsSectionExpanded: Boolean
        get() = prefs.getBoolean("colors_section_expanded", true)
        set(value) = prefs.edit { putBoolean("colors_section_expanded", value) }
    override var detailsSectionExpanded: Boolean
        get() = prefs.getBoolean("details_section_expanded", false)
        set(value) = prefs.edit { putBoolean("details_section_expanded", value) }
    override var homeCardSectionExpanded: Boolean
        get() = prefs.getBoolean("home_card_section_expanded", false)
        set(value) = prefs.edit { putBoolean("home_card_section_expanded", value) }
    override var interactionSectionExpanded: Boolean
        get() = prefs.getBoolean("interaction_section_expanded", false)
        set(value) = prefs.edit { putBoolean("interaction_section_expanded", value) }
    override var themePackageSectionExpanded: Boolean
        get() = prefs.getBoolean("theme_package_section_expanded", false)
        set(value) = prefs.edit { putBoolean("theme_package_section_expanded", value) }
    override fun getAvcSpoofStatus(): String = ""
    override fun isAvcSpoofEnabled(): Boolean = false
    override fun setAvcSpoofEnabled(enabled: Boolean): Boolean = false
    override fun getMountHideStatus(): String = ""
    override fun isMountHideEnabled(): Boolean = false
    override fun setMountHideEnabled(enabled: Boolean): Int = 0

    // ---- SukiSU Nova remaining appearance fields ----
    override var showAiHomeCard: Boolean
        get() = prefs.getBoolean("show_ai_home_card", false)
        set(value) = prefs.edit { putBoolean("show_ai_home_card", value) }
    override var customHomeTitle: String
        get() = prefs.getString("custom_home_title", "") ?: ""
        set(value) = prefs.edit { putString("custom_home_title", value) }
    override var checkCiUpdate: Boolean
        get() = prefs.getBoolean("check_ci_update", false)
        set(value) = prefs.edit { putBoolean("check_ci_update", value) }
    override var autoDeleteUpdateApk: Boolean
        get() = prefs.getBoolean("auto_delete_update_apk", false)
        set(value) = prefs.edit { putBoolean("auto_delete_update_apk", value) }
    override var autoDeleteModuleZip: Boolean
        get() = prefs.getBoolean("auto_delete_module_zip", false)
        set(value) = prefs.edit { putBoolean("auto_delete_module_zip", value) }
    override var extractColorFromBackground: Boolean
        get() = prefs.getBoolean("extract_color_from_background", false)
        set(value) = prefs.edit { putBoolean("extract_color_from_background", value) }
    override var hideHomeWarnings: Boolean
        get() = prefs.getBoolean("hide_home_warnings", false)
        set(value) = prefs.edit { putBoolean("hide_home_warnings", value) }
    override var showFullStatus: Boolean
        get() = prefs.getBoolean("show_full_status", true)
        set(value) = prefs.edit { putBoolean("show_full_status", value) }
    override var appIconId: String
        get() = prefs.getString("app_icon_id", "") ?: ""
        set(value) = prefs.edit { putString("app_icon_id", value) }
    override var appLanguage: String
        get() = prefs.getString("app_language", "") ?: ""
        set(value) = prefs.edit { putString("app_language", value) }
    override var appIconDynamicColor: Boolean
        get() = prefs.getBoolean("app_icon_dynamic_color", false)
        set(value) = prefs.edit { putBoolean("app_icon_dynamic_color", value) }
    override var customTexts: Map<String, String>
        get() {
            val raw = prefs.getString("custom_texts", null) ?: return emptyMap()
            return runCatching { Json.decodeFromString<Map<String, String>>(raw) }.getOrDefault(emptyMap())
        }
        set(value) = prefs.edit { putString("custom_texts", Json.encodeToString(value)) }

    // ---- SukiSU Nova theme store config ----
    override var themeStoreBaseUrl: String
        get() = prefs.getString("theme_store_base_url", "") ?: ""
        set(value) = prefs.edit { putString("theme_store_base_url", value) }

    override var themeStoreToken: String
        get() = prefs.getString("theme_store_token", "") ?: ""
        set(value) = prefs.edit { putString("theme_store_token", value) }

    override var themeStoreAuthorId: String
        get() = prefs.getString("theme_store_author_id", "") ?: ""
        set(value) = prefs.edit { putString("theme_store_author_id", value) }

    override var themeStoreAuthorName: String
        get() = prefs.getString("theme_store_author_name", "") ?: ""
        set(value) = prefs.edit { putString("theme_store_author_name", value) }

    override var themeStoreAdminUrl: String
        get() = prefs.getString("theme_store_admin_url", "") ?: ""
        set(value) = prefs.edit { putString("theme_store_admin_url", value) }

    override var themeStoreExtraSources: List<me.weishu.kernelsu.data.model.ThemeStoreSourceConfig>
        get() {
            val raw = prefs.getString("theme_store_extra_sources", null) ?: return emptyList()
            return runCatching {
                Json.decodeFromString<List<me.weishu.kernelsu.data.model.ThemeStoreSourceConfig>>(raw)
            }.getOrDefault(emptyList())
        }
        set(value) = prefs.edit {
            putString("theme_store_extra_sources", Json.encodeToString(value))
        }

    override var themeStoreUploadSource: String
        get() = prefs.getString("theme_store_upload_source", "") ?: ""
        set(value) = prefs.edit { putString("theme_store_upload_source", value) }

    override var themeStoreGridLayout: Boolean
        get() = prefs.getBoolean("theme_store_grid_layout", true)
        set(value) = prefs.edit { putBoolean("theme_store_grid_layout", value) }

    // ---- SukiSU Nova theme package fields ----
    override var customBackgroundUri: String
        get() = prefs.getString("custom_bg_uri", "") ?: ""
        set(value) = prefs.edit { putString("custom_bg_uri", value) }

    override var customBackgroundUpdatedAt: Long
        get() = prefs.getLong("custom_bg_updated_at", 0L)
        set(value) = prefs.edit { putLong("custom_bg_updated_at", value) }

    override var useSystemWallpaper: Boolean
        get() = prefs.getBoolean("use_system_wallpaper", false)
        set(value) = prefs.edit { putBoolean("use_system_wallpaper", value) }

    override var cardBackgroundAlphaPercent: Int
        get() = prefs.getInt("card_bg_alpha_percent", 70)
        set(value) = prefs.edit { putInt("card_bg_alpha_percent", value) }

    override var customBackgroundBlurPercent: Int
        get() = prefs.getInt("custom_bg_blur_percent", 0)
        set(value) = prefs.edit { putInt("custom_bg_blur_percent", value.coerceIn(0, 100)) }

    override var customBackgroundScrimPercent: Int
        get() = prefs.getInt("custom_bg_scrim_percent", 30)
        set(value) = prefs.edit { putInt("custom_bg_scrim_percent", value.coerceIn(0, 100)) }

    override var hideHomeCardStatusText: Boolean
        get() = prefs.getBoolean("hide_home_card_status_text", false)
        set(value) = prefs.edit { putBoolean("hide_home_card_status_text", value) }

    override var hideHomeCardDecoration: Boolean
        get() = prefs.getBoolean("hide_home_card_decoration", false)
        set(value) = prefs.edit { putBoolean("hide_home_card_decoration", value) }

    override var homeCardImagePath: String
        get() = prefs.getString("home_card_image_path", "") ?: ""
        set(value) = prefs.edit { putString("home_card_image_path", value) }

    override var homeStatusAlignment: String
        get() = prefs.getString("home_status_alignment", "start") ?: "start"
        set(value) = prefs.edit { putString("home_status_alignment", value) }

    override var homeStatusScale: Float
        get() = prefs.getFloat("home_status_scale", 1f)
        set(value) = prefs.edit { putFloat("home_status_scale", value) }

    override var homePillScale: Float
        get() = prefs.getFloat("home_pill_scale", 1f)
        set(value) = prefs.edit { putFloat("home_pill_scale", value) }

    override var homeStatusWidthFraction: Float
        get() = prefs.getFloat("home_status_width_fraction", 1f)
        set(value) = prefs.edit { putFloat("home_status_width_fraction", value) }

    override var homeCardImageStyle: String
        get() = prefs.getString("home_card_image_style", "default") ?: "default"
        set(value) = prefs.edit { putString("home_card_image_style", value) }

    override var showHomeCardImageWithoutBackground: Boolean
        get() = prefs.getBoolean("show_home_card_image_without_background", false)
        set(value) = prefs.edit { putBoolean("show_home_card_image_without_background", value) }

    override var bottomBarIcons: Map<String, String>
        get() {
            val raw = prefs.getString("bottom_bar_icons", null) ?: return emptyMap()
            return runCatching { Json.decodeFromString<Map<String, String>>(raw) }
                .getOrDefault(emptyMap()).filterValues { it.isNotBlank() }
        }
        set(value) = prefs.edit {
            putString("bottom_bar_icons", Json.encodeToString(value.filterValues { it.isNotBlank() }))
        }

    override var adaptiveThemeJson: String
        get() = prefs.getString("adaptive_theme_json", "") ?: ""
        set(value) = prefs.edit { putString("adaptive_theme_json", value) }

    override var adaptiveAppliedMode: Int
        get() = prefs.getInt("adaptive_applied_mode", -1)
        set(value) = prefs.edit { putInt("adaptive_applied_mode", value) }

    override var adaptiveDraftJson: String
        get() = prefs.getString("adaptive_draft_json", "") ?: ""
        set(value) = prefs.edit { putString("adaptive_draft_json", value) }

    override var enableProgressiveBlur: Boolean
        get() = prefs.getBoolean("enable_progressive_blur", false)
        set(value) = prefs.edit { putBoolean("enable_progressive_blur", value) }

    override var homeLayout: String
        get() = prefs.getString("home_layout", "classic") ?: "classic"
        set(value) = prefs.edit { putString("home_layout", value) }

    override var homeCardStickers: List<me.weishu.kernelsu.ui.util.HomeCardSticker>
        get() {
            val raw = prefs.getString("home_card_stickers", null) ?: return emptyList()
            return runCatching {
                Json.decodeFromString<List<me.weishu.kernelsu.ui.util.HomeCardSticker>>(raw)
            }.getOrDefault(emptyList()).take(me.weishu.kernelsu.ui.util.HomeCardSticker.MAX_COUNT)
        }
        set(value) = prefs.edit {
            putString(
                "home_card_stickers",
                Json.encodeToString(value.take(me.weishu.kernelsu.ui.util.HomeCardSticker.MAX_COUNT)),
            )
        }

    override var appBackgroundPath: String
        // No wallpaper ships by default: fall back to the stock KernelSU solid theme background.
        get() = prefs.getString("app_background_path", null) ?: ""
        set(value) = prefs.edit { putString("app_background_path", value) }

    override var appBackgroundDim: Float
        get() = prefs.getFloat("app_background_dim", 0.30f)
        set(value) = prefs.edit { putFloat("app_background_dim", value.coerceIn(0f, 0.95f)) }

    override var appCardDim: Float
        get() = prefs.getFloat("app_card_dim", 0.29f)
        set(value) = prefs.edit { putFloat("app_card_dim", value.coerceIn(-1f, 0.95f)) }

    override var enablePredictiveBack: Boolean
        get() = prefs.getBoolean("enable_predictive_back", false)
        set(value) = prefs.edit { putBoolean("enable_predictive_back", value) }

    override var enableSwipeDismiss: Boolean
        get() = prefs.getBoolean("enable_swipe_dismiss", true)
        set(value) = prefs.edit { putBoolean("enable_swipe_dismiss", value) }

    override var pagerInterceptionMode: Int
        get() = prefs.getInt("pager_interception_mode", 1)
        set(value) = prefs.edit { putInt("pager_interception_mode", value.coerceIn(0, 2)) }

    override var enableBlur: Boolean
        get() = prefs.getBoolean("enable_blur", false)
        set(value) = prefs.edit { putBoolean("enable_blur", value) }

    override var enableFloatingBottomBar: Boolean
        get() = prefs.getBoolean("enable_floating_bottom_bar", true)
        set(value) = prefs.edit { putBoolean("enable_floating_bottom_bar", value) }

    override var enableFloatingBottomBarBlur: Boolean
        get() = prefs.getBoolean("enable_floating_bottom_bar_blur", true)
        set(value) = prefs.edit { putBoolean("enable_floating_bottom_bar_blur", value) }

    override var enableNavigationBadge: Boolean
        get() = prefs.getBoolean("enable_navigation_badge", true)
        set(value) = prefs.edit { putBoolean("enable_navigation_badge", value) }

    override var navigationRailExpanded: Boolean
        get() = prefs.getBoolean("nav_rail_expanded", false)
        set(value) = prefs.edit { putBoolean("nav_rail_expanded", value) }

    override var pageScale: Float
        get() = prefs.getFloat("page_scale", 1.0f)
        set(value) = prefs.edit { putFloat("page_scale", value) }

    override var moduleDescriptionMaxLines: Int
        get() = prefs.getInt("module_description_max_lines", 4)
        set(value) = prefs.edit { putInt("module_description_max_lines", value) }

    override var enableWebDebugging: Boolean
        get() = prefs.getBoolean("enable_web_debugging", false)
        set(value) = prefs.edit { putBoolean("enable_web_debugging", value) }

    override var moduleSortEnabledFirst: Boolean
        get() = prefs.getBoolean("module_sort_enabled_first", false)
        set(value) = prefs.edit { putBoolean("module_sort_enabled_first", value) }

    override var moduleSortActionFirst: Boolean
        get() = prefs.getBoolean("module_sort_action_first", false)
        set(value) = prefs.edit { putBoolean("module_sort_action_first", value) }

    override var moduleRepoSortOrder: String
        get() = RepoSort.fromStored(
            name = prefs.getString("module_repo_sort", null),
            legacyOrdinal = if (prefs.contains("module_repo_sort_order")) prefs.getInt("module_repo_sort_order", 0) else null,
        ).name
        set(value) = prefs.edit {
            putString("module_repo_sort", value)
            remove("module_repo_sort_order")
        }

    override var superuserShowSystemApps: Boolean
        get() = prefs.getBoolean("show_system_apps", false)
        set(value) = prefs.edit { putBoolean("show_system_apps", value) }

    override var superuserShowOnlyPrimaryUserApps: Boolean
        get() = prefs.getBoolean("show_only_primary_user_apps", false)
        set(value) = prefs.edit { putBoolean("show_only_primary_user_apps", value) }

    override var superuserSortOption: Int
        get() = prefs.getInt("superuser_sort_option", 0)
        set(value) = prefs.edit { putInt("superuser_sort_option", value) }

    override var suLogFilters: Set<String>?
        get() = prefs.getStringSet("sulog_filters", null)?.toSet()
        set(filters) = prefs.edit { putStringSet("sulog_filters", filters) }

    override var autoJailbreak: Boolean
        get() = prefs.getBoolean("auto_jailbreak", false)
        set(value) {
            runCatching {
                ksuApp.packageManager.setComponentEnabledSetting(
                    ComponentName(ksuApp, BootCompletedReceiver::class.java),
                    if (value) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }.onFailure {
                Log.e("Settings", "failed to change boot receiver state to $value", it)
            }
            prefs.edit {
                putBoolean("auto_jailbreak", value)
            }
        }

    override var useSoftReboot: Boolean
        get() = prefs.getBoolean(KEY_USE_SOFT_REBOOT, false)
        set(value) = prefs.edit { putBoolean(KEY_USE_SOFT_REBOOT, value) }

    override val intentToken: String
        get() {
        val existing = prefs.getString(INTENT_TOKEN_KEY, null)
        if (!existing.isNullOrBlank()) return existing
        val token = ByteArray(32).also(secureRandom::nextBytes)
            .joinToString(separator = "") { "%02x".format(it) }
        prefs.edit { putString(INTENT_TOKEN_KEY, token) }
        return token
    }

    override suspend fun getSuCompatStatus(): String = getFeatureStatus("su_compat")

    override suspend fun getSuCompatPersistValue(): Long? = getFeaturePersistValue("su_compat")

    override fun isSuEnabled(): Boolean = Natives.isSuEnabled()

    override fun setSuEnabled(enabled: Boolean): Boolean = Natives.setSuEnabled(enabled)

    override fun setSuCompatModePref(mode: Int) = prefs.edit { putInt("su_compat_mode", mode) }

    override fun getSuCompatModePref(): Int = prefs.getInt("su_compat_mode", 0)

    override suspend fun getKernelUmountStatus(): String = getFeatureStatus("kernel_umount")

    override fun isKernelUmountEnabled(): Boolean = Natives.isKernelUmountEnabled()

    override fun setKernelUmountEnabled(enabled: Boolean): Boolean = Natives.setKernelUmountEnabled(enabled)

    override suspend fun getSelinuxHideStatus(): String = getFeatureStatus("selinux_hide")

    override fun isSelinuxHideEnabled(): Boolean = Natives.isSelinuxHideEnabled()

    override fun setSelinuxHideEnabled(enabled: Boolean): Int = Natives.setSelinuxHideEnabled(enabled)

    override suspend fun getSulogStatus(): String = getFeatureStatus("sulog")

    override suspend fun getSulogPersistValue(): Long? = getFeaturePersistValue("sulog")

    override suspend fun getSulogValue(): Long? = getFeatureValue("sulog")

    override fun setSulogEnabled(enabled: Boolean): Boolean = execKsud("feature set sulog ${if (enabled) 1 else 0}", true)

    override suspend fun getAdbRootStatus(): String = getFeatureStatus("adb_root")

    override suspend fun getAdbRootPersistValue(): Long? = getFeaturePersistValue("adb_root")

    override suspend fun getAdbRootValue(): Long? = getFeatureValue("adb_root")

    override fun setAdbRootEnabled(enabled: Boolean): Boolean =
        if (execKsud("feature set adb_root ${if (enabled) 1 else 0}", true)) {
            ShellUtils.fastCmd("setprop ctl.restart adbd")
            true
        } else {
            false
        }

    override suspend fun getShellSuAdbOnlyStatus(): String = getFeatureStatus("shell_su_adb_only")

    override suspend fun getShellSuAdbOnlyPersistValue(): Long? = getFeaturePersistValue("shell_su_adb_only")

    override suspend fun getShellSuAdbOnlyValue(): Long? = getFeatureValue("shell_su_adb_only")

    override fun setShellSuAdbOnlyEnabled(enabled: Boolean): Boolean =
        execKsud("feature set shell_su_adb_only ${if (enabled) 1 else 0}", true)

    override fun isDefaultUmountModules(): Boolean = Natives.isDefaultUmountModules()

    override fun setDefaultUmountModules(enabled: Boolean): Boolean = Natives.setDefaultUmountModules(enabled)

    override fun isLkmMode(): Boolean = Natives.isLkmMode

    override fun execKsudFeatureSave() {
        execKsud("feature save", true)
    }
}
