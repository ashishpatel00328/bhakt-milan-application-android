package com.infravo.bhaktmilan.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.infravo.bhaktmilan.data.mapper.toUiModel
import com.infravo.bhaktmilan.data.network.NetworkResult
import com.infravo.bhaktmilan.data.remote.repository.ProfileRepository
import com.infravo.bhaktmilan.data.remote.response.OnlineStatusResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()

    // The backend's next URL contains the cursor and random seed. Keep and use it
    // unchanged; the Android app must never reconstruct this URL.
    private var nextProfilesUrl: String? = null
    private var firstPageJob: Job? = null
    private var nextPageJob: Job? = null
    private var requestGeneration = 0L

    // null gender means backend default (opposite gender of authenticated user).
    // "all", "male", and "female" are explicit selections.
    private var currentGender: String? = null
    private var currentNew: Boolean = false
    private var currentActiveNow: Boolean = false

    // Online status cache used only for presence display, not list filtering.
    private val _onlineStatuses =
        MutableStateFlow<Map<Int, OnlineStatusResponse>>(emptyMap())
    val onlineStatuses: StateFlow<Map<Int, OnlineStatusResponse>> =
        _onlineStatuses.asStateFlow()

    private val loadingStatusUserIds = mutableSetOf<Int>()

    init {
        // Omit gender on the initial request so the backend applies its
        // authenticated-user default gender behaviour.
        loadProfiles(gender = null, new = false, activeNow = false)
    }

    /**
     * Loads a fresh first page. Every filter change starts a new generation,
     * cancels in-flight requests, clears old results and resets pagination.
     * The `page` argument is retained for source compatibility with existing calls;
     * cursor pagination is controlled exclusively by the backend `next` URL.
     */
    fun loadProfiles(
        page: Int = 1,
        gender: String? = currentGender,
        new: Boolean? = if (currentNew) true else null,
        activeNow: Boolean? = if (currentActiveNow) true else null
    ) {
        firstPageJob?.cancel()
        nextPageJob?.cancel()

        requestGeneration += 1
        val requestId = requestGeneration

        currentGender = gender
        currentNew = new == true
        currentActiveNow = activeNow == true

        nextProfilesUrl = null
        _isLoadingMore.value = false

        _uiState.value = _uiState.value.copy(
            isLoading = true,
            profiles = emptyList(),
            error = null,
            selectedGender = currentGender,
            isNewSelected = currentNew,
            isActiveNowSelected = currentActiveNow
        )

        firstPageJob = viewModelScope.launch {
            try {
                when (
                    val result = repository.getProfiles(
                        pageSize = 20,
                        gender = currentGender,
                        new = if (currentNew) true else null,
                        activeNow = if (currentActiveNow) true else null
                    )
                ) {
                    is NetworkResult.Success -> {
                        if (requestId != requestGeneration) return@launch

                        val pageData = result.data.data
                        val mappedProfiles = pageData.results.map { it.toUiModel() }
                        nextProfilesUrl = pageData.next

                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            profiles = mappedProfiles.distinctBy { it.profileId },
                            error = null
                        )
                    }

                    is NetworkResult.Error -> {
                        if (requestId != requestGeneration) return@launch
                        nextProfilesUrl = null
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            profiles = emptyList(),
                            error = result.message
                        )
                    }

                    is NetworkResult.Loading -> Unit
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (requestId == requestGeneration) {
                    nextProfilesUrl = null
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        profiles = emptyList(),
                        error = e.message ?: "Unable to load profiles."
                    )
                }
            } finally {
                if (requestId == requestGeneration) {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                    firstPageJob = null
                }
            }
        }
    }

    /** Applies any combination of gender, New and Online filters. */
    fun applyFilters(
        gender: String? = currentGender,
        new: Boolean = currentNew,
        activeNow: Boolean = currentActiveNow
    ) {
        require(gender == null || gender in setOf("all", "male", "female")) {
            "gender must be null, all, male, or female"
        }

        loadProfiles(
            gender = gender,
            new = if (new) true else null,
            activeNow = if (activeNow) true else null
        )
    }

    /** Restores backend default gender and disables New/Online filters. */
    fun resetFilters() {
        applyFilters(gender = null, new = false, activeNow = false)
    }

    /** Loads the exact next URL returned by the backend, including cursor + seed. */
    fun loadNextProfiles() {
        val url = nextProfilesUrl ?: return
        if (firstPageJob?.isActive == true || nextPageJob?.isActive == true) return
        if (_isLoadingMore.value) return

        val requestId = requestGeneration
        _isLoadingMore.value = true

        nextPageJob = viewModelScope.launch {
            try {
                when (val result = repository.getNextProfiles(url)) {
                    is NetworkResult.Success -> {
                        if (requestId != requestGeneration) return@launch

                        val pageData = result.data.data
                        val newProfiles = pageData.results.map { it.toUiModel() }
                        val existingProfiles = _uiState.value.profiles

                        _uiState.value = _uiState.value.copy(
                            profiles = (existingProfiles + newProfiles)
                                .distinctBy { it.profileId },
                            error = null
                        )
                        nextProfilesUrl = pageData.next
                    }

                    is NetworkResult.Error -> {
                        if (requestId != requestGeneration) return@launch
                        _uiState.value = _uiState.value.copy(error = result.message)
                        // Keep the same next URL so a later scroll can retry.
                    }

                    is NetworkResult.Loading -> Unit
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (requestId == requestGeneration) {
                    _uiState.value = _uiState.value.copy(
                        error = e.message ?: "Unable to load more profiles."
                    )
                }
            } finally {
                if (requestId == requestGeneration) {
                    _isLoadingMore.value = false
                    nextPageJob = null
                }
            }
        }
    }

    /** Presence fallback for card display only; never used to filter profiles. */
    fun loadOnlineStatus(userId: Int) {
        android.util.Log.e("PRESENCE_TRACE", "STEP 1: ViewModel called, userId=$userId")
        if (userId <= 0) {
            android.util.Log.e("ONLINE_STATUS", "Invalid userId: $userId")
            return
        }
        if (userId in loadingStatusUserIds) return
        if (_onlineStatuses.value.containsKey(userId)) return

        loadingStatusUserIds.add(userId)
        viewModelScope.launch {
            try {
                android.util.Log.d("ONLINE_STATUS", "Calling API for userId=$userId")
                when (val result = repository.getOnlineStatus(userId)) {
                    is NetworkResult.Success -> {
                        android.util.Log.d("ONLINE_STATUS", "API SUCCESS: ${result.data}")
                        _onlineStatuses.value = _onlineStatuses.value + (userId to result.data)
                    }
                    is NetworkResult.Error -> {
                        android.util.Log.e("ONLINE_STATUS", "API ERROR: $result")
                    }
                    is NetworkResult.Loading -> {
                        android.util.Log.d("ONLINE_STATUS", "API LOADING: userId=$userId")
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("ONLINE_STATUS", "Exception for userId=$userId", e)
            } finally {
                loadingStatusUserIds.remove(userId)
            }
        }
    }

    /** Refreshes the first page while retaining all selected filters. */
    fun refresh() {
        loadProfiles(
            gender = currentGender,
            new = if (currentNew) true else null,
            activeNow = if (currentActiveNow) true else null
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
