package com.example.gpsmapcamera

import com.example.gpsmapcamera.ui.navigation.Screen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class NavigationTest {

    @Test
    fun testAllElevenScreenRoutesAreValidAndUnique() {
        val routes = listOf(
            Screen.Splash.route,
            Screen.Permission.route,
            Screen.Language.route,
            Screen.Camera.route,
            Screen.Template.route,
            Screen.TemplateCustomizer.route,
            Screen.EditAddress.route,
            Screen.AddEditLocation.route,
            Screen.Storage.route,
            Screen.Settings.route,
            Screen.FileName.route
        )

        // Verify total screen routes count is exactly 11
        assertEquals(11, routes.size)

        // Verify all routes are unique
        val uniqueRoutes = routes.toSet()
        assertEquals(11, uniqueRoutes.size)
    }

    @Test
    fun testTemplateCustomizerParameterizedRoute() {
        val parameterizedRoute = Screen.TemplateCustomizer.createRoute("classic_template")
        assertEquals("template_customizer/classic_template", parameterizedRoute)
        assertNotNull(parameterizedRoute)
    }

    @Test
    fun testImageOnMapRouteIsValidAndUnique() {
        val allRoutes = listOf(
            Screen.Splash.route,
            Screen.Permission.route,
            Screen.Language.route,
            Screen.Camera.route,
            Screen.Template.route,
            Screen.TemplateCustomizer.route,
            Screen.EditAddress.route,
            Screen.AddEditLocation.route,
            Screen.Storage.route,
            Screen.PhoneStorage.route,
            Screen.Gallery.route,
            Screen.Viewer.route,
            Screen.Settings.route,
            Screen.FileName.route,
            Screen.ImageOnMap.route
        )
        assertEquals("image_on_map", Screen.ImageOnMap.route)
        assertEquals(allRoutes.size, allRoutes.toSet().size)
    }
}
