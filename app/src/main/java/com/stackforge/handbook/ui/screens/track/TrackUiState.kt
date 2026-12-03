package com.stackforge.handbook.ui.screens.track

import com.stackforge.handbook.domain.handbook.Track

data class TrackUiState(
    val isLoading: Boolean = true,
    val track: Track? = null,
    val completedIds: Set<String> = emptySet(),
    val message: String? = null,
    val messageSuccess: Boolean = false
)
