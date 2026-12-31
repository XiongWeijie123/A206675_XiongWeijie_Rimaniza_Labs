package com.example.ecotrack.navigation

/**
 * Lab 4 - Task 1: every screen of the app has one stable route.
 * Routes are plain Strings so they are easy to explain and easy to change.
 */
object EcoDestinations {

    // Top level destinations (each one is also a tab in the bottom bar)
    const val HOME = "home"
    const val GOALS = "goals"
    const val STATS = "stats"
    const val PROFILE = "profile"

    // Detail destination: the route declares a typed argument placeholder {entryId}
    const val ENTRY_ID_ARG = "entryId"
    const val ENTRY_DETAIL = "entry/{$ENTRY_ID_ARG}"

    /** Builds a real, filled-in route: entry/3 */
    fun entryDetail(entryId: Int): String = "entry/$entryId"

    /** The routes that keep the bottom navigation bar visible. */
    val topLevel: List<String> = listOf(HOME, GOALS, STATS, PROFILE)
}
