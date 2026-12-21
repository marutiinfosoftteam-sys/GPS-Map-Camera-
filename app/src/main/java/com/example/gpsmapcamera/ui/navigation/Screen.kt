package com.example.gpsmapcamera.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Permission : Screen("permission")
    object Language : Screen("language") {
        const val FROM_SETTINGS_ROUTE = "language/settings"
    }
    object Camera : Screen("camera")
    object Template : Screen("template")
    object TemplateCustomizer : Screen("template_customizer/{templateId}") {
        fun createRoute(templateId: String) = "template_customizer/$templateId"
    }
    object ConstructionProgress : Screen("construction_progress")
    object SiteInspectionDefect : Screen("site_inspection_defect")
    object FieldWorkJob : Screen("field_work_job")
    object MaterialDeliveryProof : Screen("material_delivery_proof")
    object EditAddress : Screen("edit_address")
    object AddEditLocation : Screen("add_edit_location") {
        const val EDIT_ROUTE = "add_edit_location/{locationId}"
        fun createEditRoute(locationId: Long) = "add_edit_location/$locationId"
    }
    object Storage : Screen("storage")
    object PhoneStorage : Screen("phone_storage")
    object Gallery : Screen("gallery?folder={folder}&place={place}") {
        fun createRoute(folder: String? = null, place: String? = null): String =
            "gallery?folder=${android.net.Uri.encode(folder.orEmpty())}&place=${android.net.Uri.encode(place.orEmpty())}"
    }
    object Viewer : Screen("viewer")
    object Settings : Screen("settings")
    object FileName : Screen("file_name")
    object ImageOnMap : Screen("image_on_map")
    object Reports : Screen("reports")
    object PhotoReport : Screen("reports/photo")
    object BeforeAfterReport : Screen("reports/before_after")
    object GeoExport : Screen("reports/geo/{kind}") {
        fun createRoute(kind: String) = "reports/geo/$kind"
    }
    object GeoExportHistory : Screen("reports/geo_history/{kind}") {
        fun createRoute(kind: String) = "reports/geo_history/$kind"
    }
}
