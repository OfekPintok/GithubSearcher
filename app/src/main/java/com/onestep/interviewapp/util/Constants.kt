package com.onestep.interviewapp.util

object Constants {
    const val DATABASE_NAME = "github_db"

    // Network timeouts
    const val CONNECT_TIMEOUT = 30L
    const val READ_TIMEOUT = 30L

    // Cache configuration
    const val CACHE_TTL_MINUTES = 5
    const val CACHE_TTL_MILLIS = CACHE_TTL_MINUTES * 60 * 1000L

    // UI
    const val REPOSITORY_LIST_ITEM_HEIGHT = 120
    const val DEFAULT_SEARCH_QUERY = "android"
}
