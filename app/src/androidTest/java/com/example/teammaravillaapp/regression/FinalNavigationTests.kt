package com.example.teammaravillaapp.regression

import androidx.compose.material3.Text
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.teammaravillaapp.navigation.NavActions
import com.example.teammaravillaapp.navigation.NavRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class FinalNavigationTests {
    @get:Rule val compose = createComposeRule()
    private lateinit var nav: NavHostController
    private lateinit var actions: NavActions

    private fun graph() {
        compose.setContent {
            val controller = rememberNavController()
            SideEffect { nav = controller; actions = NavActions(controller) }
            NavHost(controller, startDestination = NavRoute.Home.route) {
                composable(NavRoute.Home.route) { Text("Home") }
                composable(NavRoute.ListDetail.route,
                    arguments = listOf(navArgument("listId") { type = NavType.StringType })) { Text("List") }
                composable(NavRoute.Recipes.route,
                    arguments = listOf(navArgument("favorites") { type = NavType.BoolType; defaultValue = false })) { Text("Recipes") }
                composable(NavRoute.Profile.route) { Text("Profile") }
                composable(NavRoute.Settings.route) { Text("Settings") }
            }
        }
        compose.waitForIdle()
    }

    @Test fun explicitFavoritesAndCatalogIgnorePreviouslySavedArguments() {
        graph()
        compose.runOnIdle { actions.toRecipesSingleTop(false) }
        compose.runOnIdle { actions.toProfileSingleTop() }
        compose.runOnIdle { actions.toRecipesSingleTop(true) }
        compose.runOnIdle {
            assertEquals(true, nav.currentBackStackEntry?.arguments?.getBoolean("favorites"))
            actions.toRecipesSingleTop(true)
        }
        compose.runOnIdle {
            assertEquals(true, nav.currentBackStackEntry?.arguments?.getBoolean("favorites"))
            actions.toRecipesSingleTop(false)
        }
        compose.runOnIdle {
            assertEquals(false, nav.currentBackStackEntry?.arguments?.getBoolean("favorites"))
            nav.popBackStack()
        }
        compose.runOnIdle { assertEquals(NavRoute.Home.route, nav.currentDestination?.route) }
    }

    @Test fun profileSingleTapRestoresSettingsAndRootActionRemovesItWithoutDuplicates() {
        graph()
        compose.runOnIdle { actions.toProfileSingleTop() }
        compose.runOnIdle { actions.toSettings() }
        compose.runOnIdle { actions.toHomeSingleTop() }
        compose.runOnIdle { actions.toProfileSingleTop() }
        compose.runOnIdle {
            assertEquals(NavRoute.Settings.route, nav.currentDestination?.route)
            actions.toProfileRoot()
        }
        compose.runOnIdle {
            assertEquals(NavRoute.Profile.route, nav.currentDestination?.route)
            actions.toProfileRoot()
        }
        compose.runOnIdle {
            assertEquals(NavRoute.Profile.route, nav.currentDestination?.route)
            nav.popBackStack()
        }
        compose.runOnIdle {
            assertEquals(NavRoute.Home.route, nav.currentDestination?.route)
            actions.toProfileSingleTop()
        }
        compose.runOnIdle { assertEquals(NavRoute.Profile.route, nav.currentDestination?.route) }
    }

    @Test fun homeSingleTapRestoresDetailAndRootActionRemovesItWithoutDuplicates() {
        graph()
        compose.runOnIdle { actions.toListDetail("list-1") }
        compose.runOnIdle { actions.toProfileSingleTop() }
        compose.runOnIdle { actions.toHomeSingleTop() }
        compose.runOnIdle {
            assertEquals(NavRoute.ListDetail.route, nav.currentDestination?.route)
            actions.toHomeRoot()
        }
        compose.runOnIdle {
            assertEquals(NavRoute.Home.route, nav.currentDestination?.route)
            actions.toHomeRoot()
        }
        compose.runOnIdle {
            assertEquals(NavRoute.Home.route, nav.currentDestination?.route)
            assertFalse(nav.previousBackStackEntry != null)
        }
    }
}
