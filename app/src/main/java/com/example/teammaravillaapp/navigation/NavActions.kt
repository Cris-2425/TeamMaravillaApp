package com.example.teammaravillaapp.navigation

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavOptionsBuilder

/**
 * Conjunto de acciones de navegación tipadas para centralizar rutas y opciones.
 *
 * Objetivos:
 * - Evitar strings sueltos por la UI.
 * - Unificar patrones de navegación (singleTop, restoreState, popUpTo).
 *
 * @param navController Controlador de navegación.
 */
class NavActions(private val navController: NavHostController) {

    // -------- Helpers --------

    private fun navigate(route: String, builder: (NavOptionsBuilder.() -> Unit)? = null) {
        navController.navigate(route) { builder?.invoke(this) }
    }

    fun up(): Boolean = navController.navigateUp()

    // -------- Top level --------

    fun toLogin() = navigate(NavRoute.Login.route) {
        val startId = navController.graph.findStartDestination().id
        popUpTo(startId) { inclusive = false }
        launchSingleTop = true
    }

    // -------- Main flow --------

    fun toCreateList() = navigate(NavRoute.CreateList.route)

    fun toListDetail(listId: String) =
        navigate(NavRoute.ListDetail.createRoute(listId))

    fun toRecipesDetail(recipeId: Int) =
        navigate(NavRoute.RecipesDetail.createRoute(recipeId))

    fun toSelectList(recipeId: Int) =
        navigate(NavRoute.SelectList.createRoute(recipeId))

    fun toSettings() = navigate(NavRoute.Settings.route)
    fun toStats() = navigate(NavRoute.Stats.route)
    fun toHelp() = navigate(NavRoute.Help.route)

    fun toCamera(listId: String? = null) =
        navigate(NavRoute.Camera.createRoute(listId))

    fun toListViewTypes() = navigate(NavRoute.ListViewTypes.route)
    fun toCategoryFilter() = navigate(NavRoute.CategoryFilter.route)

    fun toRegister() = navigate(NavRoute.Register.route) { launchSingleTop = true }

    // -------- SingleTop helpers --------

    fun toListDetailAndRemove(routeToPop: String, listId: String) =
        navigate(NavRoute.ListDetail.createRoute(listId)) {
            popUpTo(routeToPop) { inclusive = true }
            launchSingleTop = true
        }

    // -------- Tabs: singleTop + restoreState --------

    fun toHomeSingleTop() = navigate(NavRoute.Home.route) {
        popUpTo(NavRoute.Home.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    fun toHomeRoot() {
        if (!navController.popBackStack(NavRoute.Home.route, inclusive = false)) {
            navigate(NavRoute.Home.route) { launchSingleTop = true }
        }
        navController.clearBackStack(NavRoute.Home.route)
    }

    fun toRecipesSingleTop(favorites: Boolean = false) = navigate(NavRoute.Recipes.createRoute(favorites)) {
        popUpTo(NavRoute.Home.route) { saveState = true }
        launchSingleTop = true
        // Un acceso explícito debe aplicar su filtro, no los argumentos de una pila guardada.
        restoreState = false
    }

    fun toHistorySingleTop() = navigate(NavRoute.History.route) {
        popUpTo(NavRoute.Home.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    fun toProfileRoot() {
        if (navController.currentDestination?.route != NavRoute.Profile.route &&
            !navController.popBackStack(NavRoute.Profile.route, inclusive = false)) {
            navigate(NavRoute.Profile.route) {
                popUpTo(NavRoute.Home.route) { inclusive = false }
                launchSingleTop = true
                restoreState = false
            }
        }
        navController.clearBackStack(NavRoute.Profile.route)
    }

    fun toProfileSingleTop() = navigate(NavRoute.Profile.route) {
        popUpTo(NavRoute.Home.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
