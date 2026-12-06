package com.example.teammaravillaapp.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.teammaravillaapp.model.ProfileOption
import com.example.teammaravillaapp.page.camera.CameraScreen
import com.example.teammaravillaapp.page.categoryfilter.CategoryFilter
import com.example.teammaravillaapp.page.createlist.CreateList
import com.example.teammaravillaapp.page.help.Help
import com.example.teammaravillaapp.page.history.History
import com.example.teammaravillaapp.page.home.Home
import com.example.teammaravillaapp.page.listdetail.ListDetail
import com.example.teammaravillaapp.page.listviewtypes.ListViewTypes
import com.example.teammaravillaapp.page.login.Login
import com.example.teammaravillaapp.page.profile.Profile
import com.example.teammaravillaapp.page.profile.ProfileViewModel
import com.example.teammaravillaapp.page.recipes.Recipes
import com.example.teammaravillaapp.page.recipesdetail.RecipesDetail
import com.example.teammaravillaapp.page.register.Register
import com.example.teammaravillaapp.page.selectlist.SelectList
import com.example.teammaravillaapp.page.session.SessionState
import com.example.teammaravillaapp.page.session.SessionViewModel
import com.example.teammaravillaapp.page.settings.SettingsScreen
import com.example.teammaravillaapp.page.splash.SplashScreen
import com.example.teammaravillaapp.page.stats.Stats
import com.example.teammaravillaapp.ui.app.MainScaffold

/**
 * NavHost principal de TeamMaravillaApp.
 *
 * Responsabilidades:
 * - Declarar el grafo de navegación (destinos y argumentos).
 * - Conectar navegación con el estado global de sesión (mediante [SessionViewModel]).
 * - Aplicar un “efecto de arranque” (Splash → Login/Home) con [SessionNavEffect].
 * - Envolver el contenido en [MainScaffold] para topBar/drawer/snackbars homogéneos.
 *
 * Consideraciones importantes:
 * - El estado [SessionState] NO debería mezclar “sesión actual” con “auto-login”.
 *   La decisión de auto-login por `rememberMe` se recomienda aplicarla en [SessionNavEffect]
 *   o en un “AppEntry/SplashViewModel”, no en el `sessionState`.
 *
 * @param navController Controlador de navegación usado por el grafo.
 * Restricciones:
 * - No nulo.
 * - Debe ser el mismo que usa el Scaffold principal.
 * @param sessionViewModel ViewModel que expone [SessionState] para decidir redirecciones.
 * Restricciones:
 * - No nulo.
 * - Debe vivir a nivel “app” (no por-screen), para evitar resets.
 * @param modifier Modificador externo para el scaffold/host.
 * @param startDestination Ruta inicial del grafo. Por defecto inicia en Splash.
 * Restricciones:
 * - Debe existir en el grafo declarado.
 *
 * @throws IllegalArgumentException Si se configura un [startDestination] que no existe en el grafo.
 * @throws IllegalStateException Puede ocurrir en runtime si se navega a un destino con argumentos inválidos
 * (por ejemplo, ids faltantes o de tipo incorrecto) y el destino asume que existen.
 *
 * @see NavRoute Definición de rutas y argumentos.
 * @see SessionNavEffect Redirección Splash → Login/Home en función de la sesión.
 * @see MainScaffold Contenedor UI global (snackbar, topBar, etc.).
 *
 * Ejemplo de uso:
 * {@code
 * val navController = rememberNavController()
 * val sessionVm: SessionViewModel = hiltViewModel()
 *
 * TeamMaravillaNavHost(
 *   navController = navController,
 *   sessionViewModel = sessionVm
 * )
 * }
 */
@Composable
fun TeamMaravillaNavHost(
    navController: NavHostController,
    sessionViewModel: SessionViewModel,
    modifier: Modifier = Modifier,
    startDestination: String = NavRoute.Splash.route
) {
    val sessionState by sessionViewModel.sessionState.collectAsState()
    val isLoggedIn = sessionState is SessionState.LoggedIn
    val username = (sessionState as? SessionState.LoggedIn)?.username

    val syncMessage by sessionViewModel.syncMessage.collectAsState()
    val notice by sessionViewModel.notice.collectAsState()
    if (sessionState == SessionState.Loading) { CircularProgressIndicator(); return }
    val actions = rememberNavActions(navController)

    SessionNavEffect(
        navController = navController,
        sessionState = sessionState,
        splashDelayMs = 900L
    )

    MainScaffold(
        navController = navController,
        modifier = modifier
    ) { innerModifier, onUiEvent ->

        Column {
        notice?.let { Text(it) }
        syncMessage?.let { message ->
            Text(message)
            androidx.compose.material3.TextButton(onClick = sessionViewModel::retrySync) { Text("Reintentar sincronización") }
        }
        if ((sessionState as? SessionState.LoggedIn)?.networkAuthenticated == false) {
            Text("Sesión caducada: modo local. Cierra sesión y vuelve a entrar para conectar.")
        }
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = innerModifier.weight(1f)
        ) {
            composable(NavRoute.Splash.route) { SplashScreen() }

            composable(NavRoute.Login.route) {
                Login(
                    onGoRegister = { actions.toRegister() },
                    onLoggedIn = { /* La sesión dirige la navegación. */ },
                    onUiEvent = onUiEvent
                )
            }

            composable(NavRoute.Register.route) {
                Register(
                    onBackToLogin = { actions.up() },
                    onRegistered = { actions.toLogin() },
                    onUiEvent = onUiEvent
                )
            }

            composable(NavRoute.Home.route) { backStackEntry ->
                val focusSearch =
                    backStackEntry.savedStateHandle.get<Boolean>("focusSearch") == true

                Home(
                    requestFocusSearch = focusSearch,
                    onFocusSearchConsumed = {
                        backStackEntry.savedStateHandle["focusSearch"] = false
                    },
                    onNavigateCreateList = { actions.toCreateList() },
                    onNavigateRecipes = { actions.toRecipesSingleTop(favorites = true) },
                    onNavigateHistory = { actions.toHistorySingleTop() },
                    onOpenList = { listId -> actions.toListDetail(listId) },
                    onUiEvent = onUiEvent
                )
            }

            composable(NavRoute.CreateList.route) {
                CreateList(
                    onBack = { actions.up() },
                    onListCreated = { listId ->
                        actions.toListDetailAndRemove(
                            routeToPop = NavRoute.CreateList.route,
                            listId = listId
                        )
                    },
                    onUiEvent = onUiEvent
                )
            }

            composable(
                route = NavRoute.ListDetail.route,
                arguments = listOf(navArgument(NavRoute.ListDetail.ARG_LIST_ID) {
                    type = NavType.StringType
                })
            ) {
                ListDetail(
                    onOpenCategoryFilter = { actions.toCategoryFilter() },
                    onOpenListViewTypes = { actions.toListViewTypes() },
                    onUiEvent = onUiEvent
                )
            }

            composable(NavRoute.Recipes.route, arguments = listOf(navArgument("favorites") {
                type = NavType.BoolType
                defaultValue = false
            })) { entry ->
                Recipes(
                    initiallyShowFavorites = entry.arguments?.getBoolean("favorites") == true,
                    onBack = { actions.up() },
                    onRecipeClick = { id -> actions.toRecipesDetail(id) }
                )
            }

            composable(
                route = NavRoute.RecipesDetail.route,
                arguments = listOf(navArgument(NavRoute.RecipesDetail.ARG_RECIPE_ID) {
                    type = NavType.IntType
                })
            ) {
                RecipesDetail(
                    onBack = { actions.up() },
                    onAddToShoppingList = { recipeId -> actions.toSelectList(recipeId) },
                    onUiEvent = onUiEvent
                )
            }

            composable(
                route = NavRoute.SelectList.route,
                arguments = listOf(navArgument(NavRoute.SelectList.ARG_RECIPE_ID) {
                    type = NavType.IntType
                })
            ) {
                SelectList(
                    onBack = { actions.up() },
                    onCreateList = { actions.toCreateList() },
                    onListSelected = { listId ->
                        actions.toListDetailAndRemove(
                            routeToPop = NavRoute.SelectList.route,
                            listId = listId
                        )
                    },
                    onUiEvent = onUiEvent
                )
            }

            composable(NavRoute.Profile.route) {
                val vm: ProfileViewModel = hiltViewModel()

                Profile(
                    onBack = { actions.up() },
                    onNavigate = { option ->
                        when (option) {
                            ProfileOption.LISTS -> actions.toHomeSingleTop()
                            ProfileOption.RECIPES -> actions.toRecipesSingleTop(favorites = true)
                            ProfileOption.SETTINGS -> actions.toSettings()
                            ProfileOption.STATS -> actions.toStats()
                            ProfileOption.HELP -> actions.toHelp()
                            ProfileOption.LOGIN ->
                                if (isLoggedIn) vm.logout() else actions.toLogin()
                        }
                    },
                    username = username,
                    isLoggedIn = isLoggedIn,
                    onUiEvent = onUiEvent
                )
            }

            composable(NavRoute.ListViewTypes.route) {
                ListViewTypes(
                    onCancel = { actions.up() },
                    onSaved = { actions.up() },
                    onUiEvent = onUiEvent
                )
            }

            composable(NavRoute.CategoryFilter.route) {
                CategoryFilter(
                    onCancel = { actions.up() },
                    onSave = { actions.up() },
                    onUiEvent = onUiEvent
                )
            }

            composable(
                route = NavRoute.Camera.route,
                arguments = listOf(
                    navArgument(NavRoute.Camera.ARG_LIST_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val listId = backStackEntry.arguments?.getString(NavRoute.Camera.ARG_LIST_ID)
                CameraScreen(
                    listId = listId,
                    onBack = { actions.up() },
                    onUiEvent = onUiEvent
                )
            }

            composable(NavRoute.Settings.route) {
                SettingsScreen(onBack = { actions.up() })
            }

            composable(NavRoute.Stats.route) {
                Stats(
                    onBack = { actions.up() },
                    onUiEvent = onUiEvent
                )
            }

            composable(NavRoute.Help.route) {
                Help(
                    onBack = { actions.up() },
                    onUiEvent = onUiEvent
                )
            }

            composable(NavRoute.History.route) {
                History(
                    onBack = { actions.up() },
                    onOpenList = { listId -> actions.toListDetail(listId) },
                    onUiEvent = onUiEvent
                )
            }
        }
        }
    }
}
