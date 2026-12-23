package com.example.gpsmapcamera.data.preferences

import com.example.gpsmapcamera.data.analytics.AppAnalytics
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.emptyPreferences
import com.example.gpsmapcamera.data.model.AdFreeTime
import com.example.gpsmapcamera.data.model.AppThemeMode
import com.example.gpsmapcamera.data.model.AspectRatioOption
import com.example.gpsmapcamera.data.model.CameraSettingsState
import com.example.gpsmapcamera.data.model.DEFAULT_SUBFOLDER
import com.example.gpsmapcamera.data.model.DEFAULT_SUBFOLDERS
import com.example.gpsmapcamera.data.model.GallerySort
import com.example.gpsmapcamera.data.model.GallerySortKey
import com.example.gpsmapcamera.data.model.CompassPositionOption
import com.example.gpsmapcamera.data.model.CoordinateFormat
import com.example.gpsmapcamera.data.model.FileNameComponentItem
import com.example.gpsmapcamera.data.model.FileNameComponentType
import com.example.gpsmapcamera.data.model.FileNameConfig
import com.example.gpsmapcamera.data.model.FlashMode
import com.example.gpsmapcamera.data.model.GridMode
import com.example.gpsmapcamera.data.model.MapStyleType
import com.example.gpsmapcamera.data.model.PresetTemplates
import com.example.gpsmapcamera.data.model.JobStatus
import com.example.gpsmapcamera.data.model.FieldWorkJob
import com.example.gpsmapcamera.data.model.DeliveryStatus
import com.example.gpsmapcamera.data.model.MaterialDelivery
import com.example.gpsmapcamera.data.model.PriorityLevel
import com.example.gpsmapcamera.data.model.InspectionResult
import com.example.gpsmapcamera.data.model.SiteInspection
import com.example.gpsmapcamera.data.model.WorkStatus
import com.example.gpsmapcamera.data.model.ConstructionProgress
import com.example.gpsmapcamera.data.model.ScreenTapAction
import com.example.gpsmapcamera.data.model.StampFontStyle
import com.example.gpsmapcamera.data.model.StampOrientationOption
import com.example.gpsmapcamera.data.model.StampPositionOption
import com.example.gpsmapcamera.data.model.StampSizeOption
import com.example.gpsmapcamera.data.model.StampTemplateConfig
import com.example.gpsmapcamera.data.model.VolumeButtonAction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "gps_map_camera_prefs",
    // A damaged settings file used to crash the app on every start; it now starts with default settings.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

/** Custom name that earlier versions put into every file name by default. */
private const val OLD_DEFAULT_CUSTOM_NAME = "ByGPSMapCamera"

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val AD_FREE_UNTIL = longPreferencesKey("ad_free_until")
        val ACTIVE_SAVED_LOCATION_ID = longPreferencesKey("active_saved_location_id")
        val ACTIVE_TEMPLATE_ID = stringPreferencesKey("active_template_id")
        val TEMPLATE_OVERRIDES_JSON = stringPreferencesKey("template_overrides_json")
        val TEMPLATE_BADGE_SEEN = booleanPreferencesKey("template_badge_seen")

        val FLASH_MODE = stringPreferencesKey("flash_mode")
        val ASPECT_RATIO = stringPreferencesKey("aspect_ratio")
        val TIMER_SECONDS = intPreferencesKey("timer_seconds")
        val GRID_MODE = stringPreferencesKey("grid_mode")
        val MANUAL_FOCUS = booleanPreferencesKey("manual_focus")
        val MIRROR_FRONT = booleanPreferencesKey("mirror_front")
        val SHUTTER_SOUND = booleanPreferencesKey("shutter_sound")
        val WHITE_BALANCE_AUTO = booleanPreferencesKey("white_balance_auto")
        val CAMERA_LEVEL = booleanPreferencesKey("camera_level")
        val VIDEO_WITH_VOICE = booleanPreferencesKey("video_with_voice")
        val EXPOSURE_INDEX = intPreferencesKey("exposure_index")
        val SHOW_STAMP = booleanPreferencesKey("show_stamp")
        val LENS_BACK = booleanPreferencesKey("lens_back")
        val SAVE_ORIGINAL = booleanPreferencesKey("save_original")
        // A new name on purpose: earlier versions stored the old default (on) together with any other setting.
        val QUICK_SHARE = booleanPreferencesKey("quick_share_opt_in")
        val SHOW_REPORTS_TAB = booleanPreferencesKey("show_reports_tab")
        val SHOW_APP_LOGO = booleanPreferencesKey("show_app_logo")
        val SHOW_CAM_INDICATOR = booleanPreferencesKey("show_cam_indicator")
        val SAVE_PHONE_STORAGE = booleanPreferencesKey("save_phone_storage")
        val GOOGLE_DRIVE_CONNECTED = booleanPreferencesKey("google_drive_connected")
        val SAVE_SD_CARD = booleanPreferencesKey("save_sd_card")
        val QR_DETECTION = booleanPreferencesKey("qr_detection")
        val CUSTOM_NOTE = stringPreferencesKey("custom_note")
        val PHOTO_RES = stringPreferencesKey("photo_res")
        val VIDEO_QUALITY = stringPreferencesKey("video_quality")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val VOLUME_ACTION = stringPreferencesKey("volume_action")
        val TAP_ACTION = stringPreferencesKey("tap_action")
        val STAMP_ORIENTATION = stringPreferencesKey("stamp_orientation")
        val EMAIL_PHOTO = stringPreferencesKey("email_photo")
        val COMPANY_NAME = stringPreferencesKey("company_name")
        val COMPANY_LOGO = stringPreferencesKey("company_logo")
        val PROJECT_NAME = stringPreferencesKey("project_name")
        val SITE_NOTES = stringPreferencesKey("site_notes")
        val CP_PROJECT_NAME = stringPreferencesKey("cp_project_name")
        val CP_WORK_TYPE = stringPreferencesKey("cp_work_type")
        val CP_FLOOR_AREA = stringPreferencesKey("cp_floor_area")
        val CP_WORK_STATUS = stringPreferencesKey("cp_work_status")
        val CP_PROGRESS = intPreferencesKey("cp_progress_percent")
        val SI_SITE_NAME = stringPreferencesKey("si_site_name")
        val SI_TYPE = stringPreferencesKey("si_inspection_type")
        val SI_FLOOR_AREA = stringPreferencesKey("si_floor_area")
        val SI_RESULT = stringPreferencesKey("si_result")
        val SI_DEFECT = stringPreferencesKey("si_defect_type")
        val SI_PRIORITY = stringPreferencesKey("si_priority")
        val SI_INSPECTOR = stringPreferencesKey("si_inspector")
        /** No longer used: Remarks was removed from Site Inspection; cleared on the next save. */
        val SI_REMARKS = stringPreferencesKey("si_remarks")
        val FW_CUSTOMER = stringPreferencesKey("fw_customer")
        val FW_SERVICE = stringPreferencesKey("fw_service_type")
        val FW_JOB_ID = stringPreferencesKey("fw_job_id")
        val FW_TECHNICIAN = stringPreferencesKey("fw_technician")
        val FW_STATUS = stringPreferencesKey("fw_status")
        val FW_NOTES = stringPreferencesKey("fw_work_notes")
        val MD_PROJECT = stringPreferencesKey("md_project")
        val MD_MATERIAL = stringPreferencesKey("md_material_type")
        val MD_QUANTITY = stringPreferencesKey("md_quantity")
        val MD_UNIT = stringPreferencesKey("md_unit")
        val MD_SUPPLIER = stringPreferencesKey("md_supplier")
        val MD_VEHICLE = stringPreferencesKey("md_vehicle")
        val MD_INVOICE = stringPreferencesKey("md_invoice")
        val MD_STATUS = stringPreferencesKey("md_status")

        val FN_CONFIG_JSON = stringPreferencesKey("fn_config_json")
        val FN_NEXT_NUM = intPreferencesKey("fn_next_num")
        /** Set once the file name settings were saved by a version without "ByGPSMapCamera" switched on by default. */
        val FN_SAVED_V2 = booleanPreferencesKey("fn_saved_v2")
        val STORAGE_FOLDER_NAME = stringPreferencesKey("storage_folder_name")
        val SAVE_SUBFOLDER = stringPreferencesKey("save_subfolder")
        val SUBFOLDERS = stringPreferencesKey("subfolders")
        val GALLERY_SORT = stringPreferencesKey("gallery_sort")
        val GALLERY_DESCENDING = booleanPreferencesKey("gallery_descending")
        val GALLERY_COMPACT = booleanPreferencesKey("gallery_compact")
    }

    val languageCode: Flow<String> = context.dataStore.data.map { it[Keys.LANGUAGE_CODE] ?: "en" }
    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { it[Keys.ONBOARDING_DONE] ?: false }

    /** Time (epoch ms) until which the user has switched ads off; 0 when never used. */
    val adFreeUntil: Flow<Long> = context.dataStore.data.map { it[Keys.AD_FREE_UNTIL] ?: 0L }

    val activeSavedLocationId: Flow<Long?> = context.dataStore.data.map { prefs ->
        val id = prefs[Keys.ACTIVE_SAVED_LOCATION_ID] ?: -1L
        if (id > 0L) id else null
    }

    val templateBadgeVisible: Flow<Boolean> = context.dataStore.data.map { prefs ->
        !(prefs[Keys.TEMPLATE_BADGE_SEEN] ?: false)
    }

    val storageFolderName: Flow<String> = context.dataStore.data.map { prefs ->
        sanitizeFolderName(prefs[Keys.STORAGE_FOLDER_NAME])
    }

    /** Folder inside the storage folder that new photos and videos are saved in. */
    val saveSubfolder: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.SAVE_SUBFOLDER]?.takeIf { it.isNotBlank() } ?: DEFAULT_SUBFOLDER
    }

    /** The folders offered in Phone Storage, in the order they were added. */
    val subfolders: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val stored = prefs[Keys.SUBFOLDERS]?.split("\n")?.filter { it.isNotBlank() }.orEmpty()
        (DEFAULT_SUBFOLDERS + stored).distinct()
    }

    val gallerySort: Flow<GallerySort> = context.dataStore.data.map { prefs ->
        GallerySort(
            key = prefs[Keys.GALLERY_SORT]?.let { runCatching { GallerySortKey.valueOf(it) }.getOrNull() } ?: GallerySortKey.LAST_UPDATED,
            descending = prefs[Keys.GALLERY_DESCENDING] ?: true,
            compactGrid = prefs[Keys.GALLERY_COMPACT] ?: false
        )
    }

    suspend fun setSaveSubfolder(name: String) {
        context.dataStore.edit { it[Keys.SAVE_SUBFOLDER] = sanitizeSubfolderName(name) ?: DEFAULT_SUBFOLDER }
    }

    /** Adds a folder and returns its stored name, or null when the name can't be used. */
    suspend fun addSubfolder(name: String): String? {
        val clean = sanitizeSubfolderName(name) ?: return null
        context.dataStore.edit { prefs ->
            val stored = prefs[Keys.SUBFOLDERS]?.split("\n")?.filter { it.isNotBlank() }.orEmpty()
            if ((DEFAULT_SUBFOLDERS + stored).none { it.equals(clean, ignoreCase = true) }) {
                prefs[Keys.SUBFOLDERS] = (stored + clean).joinToString("\n")
            }
        }
        return clean
    }

    suspend fun setGallerySort(sort: GallerySort) {
        context.dataStore.edit {
            it[Keys.GALLERY_SORT] = sort.key.name
            it[Keys.GALLERY_DESCENDING] = sort.descending
            it[Keys.GALLERY_COMPACT] = sort.compactGrid
        }
    }

    val cameraSettings: Flow<CameraSettingsState> = context.dataStore.data.map { prefs ->
        readCameraSettings(prefs)
    }

    val fileNameConfig: Flow<FileNameConfig> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.FN_CONFIG_JSON]
        val nextNum = prefs[Keys.FN_NEXT_NUM] ?: 1
        if (raw.isNullOrBlank()) {
            FileNameConfig(nextSequenceNumber = nextNum)
        } else {
            val decoded = decodeFileNameConfig(raw, nextNum)
            // Names saved by older versions still carry the old default "ByGPSMapCamera"; it is now off
            // unless the user switches it on again in File Name.
            if (prefs[Keys.FN_SAVED_V2] == true || decoded.customName1 != OLD_DEFAULT_CUSTOM_NAME) decoded
            else decoded.copy(components = decoded.components.map {
                if (it.type == FileNameComponentType.CUSTOM_NAME_1) it.copy(enabled = false) else it
            })
        }
    }

    private fun normalizeTemplateId(raw: String?): String = when (raw) {
        "classic" -> "classic_template"
        "default", "modern", null -> PresetTemplates.first().templateId
        else -> if (PresetTemplates.any { it.templateId == raw }) raw else PresetTemplates.first().templateId
    }

    val activeTemplateId: Flow<String> = context.dataStore.data.map { prefs ->
        normalizeTemplateId(prefs[Keys.ACTIVE_TEMPLATE_ID])
    }

    val templateConfigs: Flow<Map<String, StampTemplateConfig>> = context.dataStore.data.map { prefs ->
        val base = PresetTemplates.associateBy { it.templateId }.toMutableMap()
        val raw = prefs[Keys.TEMPLATE_OVERRIDES_JSON]
        if (!raw.isNullOrBlank()) {
            runCatching {
                val root = JSONObject(raw)
                root.keys().forEach { key ->
                    val obj = root.getJSONObject(key)
                    val defaultCfg = base[key] ?: StampTemplateConfig(templateId = key, name = key)
                    base[key] = decodeTemplate(obj, defaultCfg)
                }
            }
        }
        base
    }

    val activeTemplate: Flow<StampTemplateConfig> = context.dataStore.data.map { prefs ->
        val activeId = normalizeTemplateId(prefs[Keys.ACTIVE_TEMPLATE_ID])
        val defaultCfg = PresetTemplates.firstOrNull { it.templateId == activeId } ?: PresetTemplates.first()
        val raw = prefs[Keys.TEMPLATE_OVERRIDES_JSON]
        if (!raw.isNullOrBlank()) {
            runCatching {
                val root = JSONObject(raw)
                if (root.has(activeId)) decodeTemplate(root.getJSONObject(activeId), defaultCfg) else defaultCfg
            }.getOrDefault(defaultCfg)
        } else {
            defaultCfg
        }
    }

    suspend fun setLanguageCode(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE_CODE] = code }
        AppAnalytics.log("language_changed", "language" to code)
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun startAdFreeTime() {
        context.dataStore.edit { it[Keys.AD_FREE_UNTIL] = System.currentTimeMillis() + AdFreeTime.DURATION_MS }
    }

    suspend fun setActiveSavedLocationId(id: Long?) {
        context.dataStore.edit { it[Keys.ACTIVE_SAVED_LOCATION_ID] = id ?: -1L }
        AppAnalytics.log("address_selected", "type" to if (id == null || id < 0) "detected" else "saved")
    }

    suspend fun setActiveTemplateId(templateId: String) {
        context.dataStore.edit {
            it[Keys.ACTIVE_TEMPLATE_ID] = templateId
            it[Keys.TEMPLATE_BADGE_SEEN] = true
        }
        AppAnalytics.log("template_selected", "template_id" to templateId)
    }

    suspend fun markTemplateBadgeSeen() {
        context.dataStore.edit { it[Keys.TEMPLATE_BADGE_SEEN] = true }
    }

    suspend fun saveTemplateConfig(config: StampTemplateConfig) {
        context.dataStore.edit { prefs ->
            val raw = prefs[Keys.TEMPLATE_OVERRIDES_JSON]
            val root = if (!raw.isNullOrBlank()) {
                runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
            } else {
                JSONObject()
            }
            root.put(config.templateId, encodeTemplate(config))
            prefs[Keys.TEMPLATE_OVERRIDES_JSON] = root.toString()
            prefs[Keys.TEMPLATE_BADGE_SEEN] = true
        }
    }

    suspend fun updateCameraSettings(transform: (CameraSettingsState) -> CameraSettingsState) {
        context.dataStore.edit { prefs ->
            val current = readCameraSettings(prefs)
            val next = transform(current)
            prefs[Keys.FLASH_MODE] = next.flashMode.name
            prefs[Keys.ASPECT_RATIO] = next.aspectRatio.name
            prefs[Keys.TIMER_SECONDS] = next.timerSeconds
            prefs[Keys.GRID_MODE] = next.gridMode.name
            prefs[Keys.MANUAL_FOCUS] = next.manualFocus
            prefs[Keys.MIRROR_FRONT] = next.mirrorFrontCamera
            prefs[Keys.SHUTTER_SOUND] = next.shutterSoundEnabled
            prefs[Keys.WHITE_BALANCE_AUTO] = next.whiteBalanceAuto
            prefs[Keys.CAMERA_LEVEL] = next.cameraLevelEnabled
            prefs[Keys.VIDEO_WITH_VOICE] = next.videoWithVoice
            prefs[Keys.EXPOSURE_INDEX] = next.exposureIndex
            prefs[Keys.SHOW_STAMP] = next.showStampOverlay
            prefs[Keys.LENS_BACK] = next.lensFacingBack
            prefs[Keys.SAVE_ORIGINAL] = next.saveOriginalCopy
            prefs[Keys.QUICK_SHARE] = next.quickShareAfterCapture
            prefs[Keys.SHOW_REPORTS_TAB] = next.showReportsTab
            prefs[Keys.SHOW_APP_LOGO] = next.showAppLogoOnStamp
            prefs[Keys.SHOW_CAM_INDICATOR] = next.showCameraIndicatorOnStamp
            prefs[Keys.SAVE_PHONE_STORAGE] = next.saveToPhoneStorage
            prefs[Keys.GOOGLE_DRIVE_CONNECTED] = next.googleDriveConnected
            prefs[Keys.SAVE_SD_CARD] = next.saveToSdCard
            prefs[Keys.QR_DETECTION] = next.qrCodeDetectionEnabled
            prefs[Keys.CUSTOM_NOTE] = next.customNote
            prefs[Keys.PHOTO_RES] = next.photoResolutionLabel
            prefs[Keys.VIDEO_QUALITY] = next.videoQualityLabel
            prefs[Keys.THEME_MODE] = next.appThemeMode.name
            prefs[Keys.VOLUME_ACTION] = next.volumeButtonAction.name
            prefs[Keys.TAP_ACTION] = next.screenTapAction.name
            prefs[Keys.STAMP_ORIENTATION] = next.stampOrientation.name
            prefs[Keys.EMAIL_PHOTO] = next.emailPhotoDefault
            prefs[Keys.COMPANY_NAME] = next.companyName
            prefs[Keys.COMPANY_LOGO] = next.companyLogoUri.orEmpty()
            prefs[Keys.PROJECT_NAME] = next.projectName
            prefs[Keys.SITE_NOTES] = next.siteNotes
            prefs[Keys.CP_PROJECT_NAME] = next.constructionProgress.projectName
            prefs[Keys.CP_WORK_TYPE] = next.constructionProgress.workType
            prefs[Keys.CP_FLOOR_AREA] = next.constructionProgress.floorArea
            prefs[Keys.CP_WORK_STATUS] = next.constructionProgress.workStatus.name
            prefs[Keys.CP_PROGRESS] = next.constructionProgress.progressPercent
            next.siteInspection.let { si ->
                prefs[Keys.SI_SITE_NAME] = si.siteName
                prefs[Keys.SI_TYPE] = si.inspectionType
                prefs[Keys.SI_FLOOR_AREA] = si.floorArea
                prefs[Keys.SI_RESULT] = si.result?.name.orEmpty()
                prefs[Keys.SI_DEFECT] = si.defectType
                prefs[Keys.SI_PRIORITY] = si.priority?.name.orEmpty()
                prefs[Keys.SI_INSPECTOR] = si.inspectorName
                prefs.remove(Keys.SI_REMARKS)
            }
            next.fieldWorkJob.let { fw ->
                prefs[Keys.FW_CUSTOMER] = fw.customerName
                prefs[Keys.FW_SERVICE] = fw.serviceType
                prefs[Keys.FW_JOB_ID] = fw.jobId
                prefs[Keys.FW_TECHNICIAN] = fw.technicianName
                prefs[Keys.FW_STATUS] = fw.status?.name.orEmpty()
                prefs[Keys.FW_NOTES] = fw.workNotes
            }
            next.materialDelivery.let { md ->
                prefs[Keys.MD_PROJECT] = md.projectName
                prefs[Keys.MD_MATERIAL] = md.materialType
                prefs[Keys.MD_QUANTITY] = md.quantity
                prefs[Keys.MD_UNIT] = md.unit
                prefs[Keys.MD_SUPPLIER] = md.supplierName
                prefs[Keys.MD_VEHICLE] = md.vehicleNumber
                prefs[Keys.MD_INVOICE] = md.invoiceNumber
                prefs[Keys.MD_STATUS] = md.status?.name.orEmpty()
            }
        }
    }

    suspend fun saveFileNameConfig(config: FileNameConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FN_CONFIG_JSON] = encodeFileNameConfig(config)
            prefs[Keys.FN_NEXT_NUM] = config.nextSequenceNumber
            prefs[Keys.FN_SAVED_V2] = true
        }
    }

    suspend fun incrementFileSequence(): Int {
        var used = 1
        context.dataStore.edit { prefs ->
            used = prefs[Keys.FN_NEXT_NUM] ?: 1
            prefs[Keys.FN_NEXT_NUM] = used + 1
        }
        return used
    }

    suspend fun currentStorageFolder(): String = storageFolderName.first()

    suspend fun setStorageFolderName(name: String) {
        context.dataStore.edit { it[Keys.STORAGE_FOLDER_NAME] = sanitizeFolderName(name) }
    }

    /**
     * MediaStore silently replaces characters that are invalid in folder names (e.g. "Test*Fold:er"
     * is stored as "Test_Fold_er"), after which the app's own folder queries no longer matched and
     * new captures vanished from Storage/Preview. Apply the same rule up front.
     */
    /** Same rules as the storage folder; also no "/" so it stays one level deep. */
    private fun sanitizeSubfolderName(raw: String): String? =
        raw.replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), "_").trim().trim('.').trim().take(40).ifBlank { null }

    private fun sanitizeFolderName(raw: String?): String {
        val cleaned = raw.orEmpty()
            .replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), "_")
            .trim()
            .trim('.')
            .trim()
            .take(60)
        return cleaned.ifBlank { "GPS Map Camera" }
    }

    private fun readCameraSettings(prefs: Preferences): CameraSettingsState = CameraSettingsState(
        flashMode = prefs[Keys.FLASH_MODE]?.let { runCatching { FlashMode.valueOf(it) }.getOrNull() } ?: FlashMode.OFF,
        aspectRatio = prefs[Keys.ASPECT_RATIO]?.let { runCatching { AspectRatioOption.valueOf(it) }.getOrNull() } ?: AspectRatioOption.RATIO_4_3,
        timerSeconds = prefs[Keys.TIMER_SECONDS] ?: 0,
        gridMode = prefs[Keys.GRID_MODE]?.let { runCatching { GridMode.valueOf(it) }.getOrNull() } ?: GridMode.OFF,
        manualFocus = prefs[Keys.MANUAL_FOCUS] ?: false,
        mirrorFrontCamera = prefs[Keys.MIRROR_FRONT] ?: false,
        shutterSoundEnabled = prefs[Keys.SHUTTER_SOUND] ?: false,
        whiteBalanceAuto = prefs[Keys.WHITE_BALANCE_AUTO] ?: true,
        cameraLevelEnabled = prefs[Keys.CAMERA_LEVEL] ?: false,
        videoWithVoice = prefs[Keys.VIDEO_WITH_VOICE] ?: true,
        exposureIndex = prefs[Keys.EXPOSURE_INDEX] ?: 0,
        showStampOverlay = prefs[Keys.SHOW_STAMP] ?: true,
        lensFacingBack = prefs[Keys.LENS_BACK] ?: true,
        saveOriginalCopy = prefs[Keys.SAVE_ORIGINAL] ?: false,
        quickShareAfterCapture = prefs[Keys.QUICK_SHARE] ?: false,
        showReportsTab = prefs[Keys.SHOW_REPORTS_TAB] ?: true,
        showAppLogoOnStamp = prefs[Keys.SHOW_APP_LOGO] ?: true,
        showCameraIndicatorOnStamp = prefs[Keys.SHOW_CAM_INDICATOR] ?: false,
        saveToPhoneStorage = prefs[Keys.SAVE_PHONE_STORAGE] ?: true,
        googleDriveConnected = prefs[Keys.GOOGLE_DRIVE_CONNECTED] ?: false,
        saveToSdCard = prefs[Keys.SAVE_SD_CARD] ?: false,
        qrCodeDetectionEnabled = prefs[Keys.QR_DETECTION] ?: false,
        customNote = prefs[Keys.CUSTOM_NOTE] ?: "Captured by GPS Map Camera",
        photoResolutionLabel = prefs[Keys.PHOTO_RES] ?: "High",
        videoQualityLabel = prefs[Keys.VIDEO_QUALITY] ?: "HD",
        appThemeMode = prefs[Keys.THEME_MODE]?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() } ?: AppThemeMode.LIGHT,
        volumeButtonAction = prefs[Keys.VOLUME_ACTION]?.let { runCatching { VolumeButtonAction.valueOf(it) }.getOrNull() } ?: VolumeButtonAction.PHOTO_CAPTURE,
        screenTapAction = prefs[Keys.TAP_ACTION]?.let { runCatching { ScreenTapAction.valueOf(it) }.getOrNull() } ?: ScreenTapAction.FOCUS,
        stampOrientation = prefs[Keys.STAMP_ORIENTATION]?.let { runCatching { StampOrientationOption.valueOf(it) }.getOrNull() } ?: StampOrientationOption.AUTOMATIC,
        emailPhotoDefault = prefs[Keys.EMAIL_PHOTO] ?: "Off",
        companyName = prefs[Keys.COMPANY_NAME].orEmpty(),
        companyLogoUri = prefs[Keys.COMPANY_LOGO]?.ifBlank { null },
        projectName = prefs[Keys.PROJECT_NAME].orEmpty(),
        siteNotes = prefs[Keys.SITE_NOTES].orEmpty(),
        constructionProgress = ConstructionProgress(
            projectName = prefs[Keys.CP_PROJECT_NAME].orEmpty(),
            workType = prefs[Keys.CP_WORK_TYPE].orEmpty(),
            floorArea = prefs[Keys.CP_FLOOR_AREA].orEmpty(),
            workStatus = prefs[Keys.CP_WORK_STATUS]?.let { runCatching { WorkStatus.valueOf(it) }.getOrNull() } ?: WorkStatus.NOT_STARTED,
            progressPercent = (prefs[Keys.CP_PROGRESS] ?: 0).coerceIn(0, 100)
        ),
        siteInspection = SiteInspection(
            siteName = prefs[Keys.SI_SITE_NAME].orEmpty(),
            inspectionType = prefs[Keys.SI_TYPE].orEmpty(),
            floorArea = prefs[Keys.SI_FLOOR_AREA].orEmpty(),
            result = prefs[Keys.SI_RESULT]?.let { runCatching { InspectionResult.valueOf(it) }.getOrNull() },
            defectType = prefs[Keys.SI_DEFECT].orEmpty(),
            priority = prefs[Keys.SI_PRIORITY]?.let { runCatching { PriorityLevel.valueOf(it) }.getOrNull() },
            inspectorName = prefs[Keys.SI_INSPECTOR].orEmpty()
        ),
        fieldWorkJob = FieldWorkJob(
            customerName = prefs[Keys.FW_CUSTOMER].orEmpty(),
            serviceType = prefs[Keys.FW_SERVICE].orEmpty(),
            jobId = prefs[Keys.FW_JOB_ID].orEmpty(),
            technicianName = prefs[Keys.FW_TECHNICIAN].orEmpty(),
            status = prefs[Keys.FW_STATUS]?.let { runCatching { JobStatus.valueOf(it) }.getOrNull() },
            workNotes = prefs[Keys.FW_NOTES].orEmpty()
        ),
        materialDelivery = MaterialDelivery(
            projectName = prefs[Keys.MD_PROJECT].orEmpty(),
            materialType = prefs[Keys.MD_MATERIAL].orEmpty(),
            quantity = prefs[Keys.MD_QUANTITY].orEmpty(),
            unit = prefs[Keys.MD_UNIT].orEmpty(),
            supplierName = prefs[Keys.MD_SUPPLIER].orEmpty(),
            vehicleNumber = prefs[Keys.MD_VEHICLE].orEmpty(),
            invoiceNumber = prefs[Keys.MD_INVOICE].orEmpty(),
            status = prefs[Keys.MD_STATUS]?.let { runCatching { DeliveryStatus.valueOf(it) }.getOrNull() }
        )
    )

    private fun encodeFileNameConfig(cfg: FileNameConfig): String {
        val arr = JSONArray()
        cfg.components.forEach { item ->
            arr.put(JSONObject().apply {
                put("type", item.type.name)
                put("enabled", item.enabled)
            })
        }
        return JSONObject().apply {
            put("enabled", cfg.enabled)
            put("components", arr)
            put("dateTimeFormat", cfg.dateTimeFormat)
            put("customName1", cfg.customName1)
            put("customName2", cfg.customName2)
            put("customName3", cfg.customName3)
            put("latLongFormat", cfg.latLongFormat.name)
            put("separator", cfg.separator)
        }.toString()
    }

    private fun decodeFileNameConfig(raw: String, nextNum: Int): FileNameConfig {
        return runCatching {
            val obj = JSONObject(raw)
            val arr = obj.optJSONArray("components")
            val defaultOrder = FileNameConfig().components
            val decodedList = if (arr != null && arr.length() > 0) {
                val parsed = (0 until arr.length()).mapNotNull { idx ->
                    val entry = arr.optJSONObject(idx) ?: return@mapNotNull null
                    val type = runCatching { FileNameComponentType.valueOf(entry.optString("type")) }.getOrNull()
                        ?: return@mapNotNull null
                    FileNameComponentItem(type, entry.optBoolean("enabled", false))
                }
                val seen = parsed.map { it.type }.toSet()
                parsed + defaultOrder.filter { it.type !in seen }
            } else {
                defaultOrder
            }
            FileNameConfig(
                enabled = obj.optBoolean("enabled", true),
                components = decodedList,
                dateTimeFormat = obj.optString("dateTimeFormat", "yyyyMMdd_hhmma"),
                customName1 = obj.optString("customName1", "ByGPSMapCamera"),
                customName2 = obj.optString("customName2", "Site"),
                customName3 = obj.optString("customName3", "Proof"),
                latLongFormat = runCatching {
                    CoordinateFormat.valueOf(obj.optString("latLongFormat", CoordinateFormat.DECIMAL.name))
                }.getOrDefault(CoordinateFormat.DECIMAL),
                separator = obj.optString("separator", "_"),
                nextSequenceNumber = nextNum
            )
        }.getOrDefault(FileNameConfig(nextSequenceNumber = nextNum))
    }

    private fun encodeTemplate(cfg: StampTemplateConfig): JSONObject = JSONObject().apply {
        put("templateId", cfg.templateId)
        put("name", cfg.name)
        put("mapType", cfg.mapType.name)
        put("showMapThumbnail", cfg.showMapThumbnail)
        put("showShortAddress", cfg.showShortAddress)
        put("showFullAddress", cfg.showFullAddress)
        put("showCountryFlag", cfg.showCountryFlag)
        put("showLatLong", cfg.showLatLong)
        put("coordinateFormat", cfg.coordinateFormat.name)
        put("showPlusCode", cfg.showPlusCode)
        put("showDateTime", cfg.showDateTime)
        put("dateTimePattern", cfg.dateTimePattern)
        put("showTimeZone", cfg.showTimeZone)
        put("showNumbering", cfg.showNumbering)
        put("sequenceNumber", cfg.sequenceNumber)
        put("showLogo", cfg.showLogo)
        put("customLogoUri", cfg.customLogoUri ?: "")
        put("showNote", cfg.showNote)
        put("showPersonName", cfg.showPersonName)
        put("personName", cfg.personName)
        put("showContactNumber", cfg.showContactNumber)
        put("contactNumber", cfg.contactNumber)
        put("showWeather", cfg.showWeather)
        put("showCompass", cfg.showCompass)
        put("showMagneticField", cfg.showMagneticField)
        put("showWind", cfg.showWind)
        put("showHumidity", cfg.showHumidity)
        put("showPressure", cfg.showPressure)
        put("showAltitude", cfg.showAltitude)
        put("showAccuracy", cfg.showAccuracy)
        put("showSoundLevel", cfg.showSoundLevel)
        put("showOrientationLabel", cfg.showOrientationLabel)
        put("showAqi", cfg.showAqi)
        put("showAzimuthBearing", cfg.showAzimuthBearing)
        put("showAppBadge", cfg.showAppBadge)
        put("showCompanyName", cfg.showCompanyName)
        put("showProjectName", cfg.showProjectName)
        put("showSiteNotes", cfg.showSiteNotes)
        put("fontStyle", cfg.fontStyle.name)
        put("stampColorMode", cfg.stampColorMode)
        put("stampSize", cfg.stampSize.name)
        put("stampPosition", cfg.stampPosition.name)
        put("compassPosition", cfg.compassPosition.name)
        put("mapScalePercent", cfg.mapScalePercent)
        put("overlayOpacity", cfg.overlayOpacity.toDouble())
    }

    private fun decodeTemplate(obj: JSONObject, fallback: StampTemplateConfig): StampTemplateConfig {
        return fallback.copy(
            mapType = runCatching { MapStyleType.valueOf(obj.optString("mapType", fallback.mapType.name)) }.getOrDefault(fallback.mapType),
            showMapThumbnail = obj.optBoolean("showMapThumbnail", fallback.showMapThumbnail),
            showShortAddress = obj.optBoolean("showShortAddress", fallback.showShortAddress),
            showFullAddress = obj.optBoolean("showFullAddress", fallback.showFullAddress),
            showCountryFlag = obj.optBoolean("showCountryFlag", fallback.showCountryFlag),
            showLatLong = obj.optBoolean("showLatLong", fallback.showLatLong),
            coordinateFormat = runCatching { CoordinateFormat.valueOf(obj.optString("coordinateFormat", fallback.coordinateFormat.name)) }.getOrDefault(fallback.coordinateFormat),
            showPlusCode = obj.optBoolean("showPlusCode", fallback.showPlusCode),
            showDateTime = obj.optBoolean("showDateTime", fallback.showDateTime),
            dateTimePattern = obj.optString("dateTimePattern", fallback.dateTimePattern),
            showTimeZone = obj.optBoolean("showTimeZone", fallback.showTimeZone),
            showNumbering = obj.optBoolean("showNumbering", fallback.showNumbering),
            sequenceNumber = obj.optInt("sequenceNumber", fallback.sequenceNumber),
            showLogo = obj.optBoolean("showLogo", fallback.showLogo),
            customLogoUri = obj.optString("customLogoUri", "").ifBlank { null },
            showNote = obj.optBoolean("showNote", fallback.showNote),
            showPersonName = obj.optBoolean("showPersonName", fallback.showPersonName),
            personName = obj.optString("personName", fallback.personName),
            showContactNumber = obj.optBoolean("showContactNumber", fallback.showContactNumber),
            contactNumber = obj.optString("contactNumber", fallback.contactNumber),
            showWeather = obj.optBoolean("showWeather", fallback.showWeather),
            showCompass = obj.optBoolean("showCompass", fallback.showCompass),
            showMagneticField = obj.optBoolean("showMagneticField", fallback.showMagneticField),
            showWind = obj.optBoolean("showWind", fallback.showWind),
            showHumidity = obj.optBoolean("showHumidity", fallback.showHumidity),
            showPressure = obj.optBoolean("showPressure", fallback.showPressure),
            showAltitude = obj.optBoolean("showAltitude", fallback.showAltitude),
            showAccuracy = obj.optBoolean("showAccuracy", fallback.showAccuracy),
            showSoundLevel = obj.optBoolean("showSoundLevel", fallback.showSoundLevel),
            showOrientationLabel = obj.optBoolean("showOrientationLabel", fallback.showOrientationLabel),
            showAqi = obj.optBoolean("showAqi", fallback.showAqi),
            showAzimuthBearing = obj.optBoolean("showAzimuthBearing", fallback.showAzimuthBearing),
            showAppBadge = obj.optBoolean("showAppBadge", fallback.showAppBadge),
            showCompanyName = obj.optBoolean("showCompanyName", fallback.showCompanyName),
            showProjectName = obj.optBoolean("showProjectName", fallback.showProjectName),
            showSiteNotes = obj.optBoolean("showSiteNotes", fallback.showSiteNotes),
            fontStyle = runCatching { StampFontStyle.valueOf(obj.optString("fontStyle", fallback.fontStyle.name)) }.getOrDefault(fallback.fontStyle),
            stampColorMode = obj.optString("stampColorMode", fallback.stampColorMode),
            stampSize = runCatching { StampSizeOption.valueOf(obj.optString("stampSize", fallback.stampSize.name)) }.getOrDefault(fallback.stampSize),
            stampPosition = runCatching { StampPositionOption.valueOf(obj.optString("stampPosition", fallback.stampPosition.name)) }.getOrDefault(fallback.stampPosition),
            compassPosition = runCatching { CompassPositionOption.valueOf(obj.optString("compassPosition", fallback.compassPosition.name)) }.getOrDefault(fallback.compassPosition),
            mapScalePercent = obj.optInt("mapScalePercent", fallback.mapScalePercent),
            overlayOpacity = obj.optDouble("overlayOpacity", fallback.overlayOpacity.toDouble()).toFloat()
        )
    }
}
