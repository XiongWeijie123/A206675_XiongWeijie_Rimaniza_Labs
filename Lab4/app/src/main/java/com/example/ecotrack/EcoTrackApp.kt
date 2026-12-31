package com.example.ecotrack

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ecotrack.navigation.EcoDestinations
import com.example.ecotrack.navigation.EcoNavHost
import com.example.ecotrack.navigation.navigateToTopLevel
import com.example.ecotrack.viewmodel.EcoViewModel

// ===========================================================
// LAB 4 - NAVIGATION AND VIEWMODEL
//
// Lab 3 was one screen with everything hoisted inside it. Lab 4
// keeps the same theme, the same top bar and the same bottom bar,
// but the bottom bar now drives a real NavController and the data
// moved into EcoViewModel.
//
//   Scaffold
//    ├── topBar      EcoTrackTopBar  (or a back bar on the detail screen)
//    ├── bottomBar   EcoTrackBottomBar -> navigateToTopLevel(route)
//    └── EcoNavHost  home / goals / stats / entry/{entryId} / profile
//
// The ViewModel is created ONCE here with viewModel(). Because it
// is scoped to the Activity, the very same instance is handed to
// every destination, which is why the numbers agree everywhere.
// ===========================================================
@Composable
fun EcoTrackApp(
    viewModel: EcoViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = EcoDestinations.topLevel.any { route -> route == currentRoute }
    val detailEntryId = backStackEntry?.arguments?.getInt(EcoDestinations.ENTRY_ID_ARG) ?: 0

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (isTopLevel) {
                EcoTrackTopBar()
            } else {
                EcoDetailTopBar(
                    entryId = detailEntryId,
                    onBack = { navController.popBackStack() }
                )
            }
        },
        bottomBar = {
            if (isTopLevel) {
                EcoTrackBottomBar(
                    currentRoute = currentRoute,
                    onSelect = { route -> navController.navigateToTopLevel(route) }
                )
            }
        }
    ) { innerPadding ->
        EcoNavHost(
            navController = navController,
            viewModel = viewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

// -----------------------------------------------------------
// 1. THEMED APP BAR - unchanged from Lab 3, the matric badge
//    stays visible on every top-level screen.
// -----------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EcoTrackTopBar() {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = "EcoTrack",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "YOUR GREEN COMPANION",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        actions = {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(end = 16.dp)
            ) {
                Text(
                    text = "A206675",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

// -----------------------------------------------------------
// 2. DETAIL APP BAR - this is a pushed screen, so it shows the
//    route argument and a back arrow instead of the home badge.
// -----------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EcoDetailTopBar(entryId: Int, onBack: () -> Unit) {
    TopAppBar(
        navigationIcon = {
            IconButton(onClick = onBack) {
                Text(
                    text = "\u2190",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        title = {
            Column {
                Text(
                    text = "Entry #$entryId",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "ROUTE: entry/$entryId",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

// -----------------------------------------------------------
// 3. BOTTOM NAVIGATION - the Lab 3 dot style is kept, but each
//    item is now a route. navigateToTopLevel() keeps the back
//    stack sane (single copy per tab, start destination kept).
// -----------------------------------------------------------
@Composable
private fun EcoTrackBottomBar(
    currentRoute: String?,
    onSelect: (String) -> Unit
) {
    val items = listOf(
        EcoDestinations.HOME to "Home",
        EcoDestinations.GOALS to "Goals",
        EcoDestinations.STATS to "Stats",
        EcoDestinations.PROFILE to "Profile"
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp
    ) {
        items.forEach { (route, label) ->
            val isSelected = currentRoute == route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSelect(route) },
                icon = {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                shape = CircleShape
                            )
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
