package com.gokcank.suterazisi

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey

@Serializable data object Settings : NavKey

@Serializable data object About : NavKey

@Serializable data object Onboarding : NavKey
