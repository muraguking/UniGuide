package com.jeff.eduguide.user

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.jeff.eduguide.data.user.UserRepository
import com.jeff.eduguide.models.Programme
import com.jeff.eduguide.models.UserProfile
import com.jeff.eduguide.utils.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val repository: UserRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _bookmarkedProgrammes = MutableStateFlow<List<Programme>>(emptyList())
    val bookmarkedProgrammes: StateFlow<List<Programme>> = _bookmarkedProgrammes.asStateFlow()
    private val _courseListProgrammes = MutableStateFlow<List<Programme>>(emptyList())
    val courseListProgrammes: StateFlow<List<Programme>> = _courseListProgrammes.asStateFlow()
    val bookmarkedProgrammeIds: StateFlow<Set<String>> = _bookmarkedProgrammes
        .map { programmes -> programmes.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())
    val courseListIds: StateFlow<Set<String>> = _courseListProgrammes
        .map { programmes -> programmes.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadUserProfile()
        loadBookmarks()
        loadCourseList()
    }

    fun loadUserProfile() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _isLoading.value = true
            when (val result = repository.getUserProfile(uid)) {
                is Result.Success -> _userProfile.value = result.data
                is Result.Error -> { /* Handle error */ }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun loadBookmarks() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.getBookmarkedProgrammes(uid).collect { result ->
                if (result is Result.Success) {
                    _bookmarkedProgrammes.value = result.data
                }
            }
        }
    }

    fun toggleBookmark(programmeId: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.toggleBookmark(uid, programmeId)
        }
    }

    fun completeOnboarding(onSuccess: () -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _isLoading.value = true
            when (repository.completeOnboarding(uid)) {
                is Result.Success -> onSuccess()
                is Result.Error -> { /* Handle error */ }
                else -> {}
            }
            _isLoading.value = false
        }
    }

    fun saveSubjectsAndCompleteOnboarding(subjects: Map<String, String>, onSuccess: () -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _isLoading.value = true
            when (repository.saveSubjectsAndCompleteOnboarding(uid, subjects)) {
                is Result.Success -> onSuccess()
                is Result.Error -> { /* noop */ }
                else -> Unit
            }
            _isLoading.value = false
        }
    }

    fun loadCourseList() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.observeCourseList(uid).collect { result ->
                if (result is Result.Success) {
                    _courseListProgrammes.value = result.data
                }
            }
        }
    }

    fun toggleCourseList(programme: Programme) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            when (val inList = repository.isInCourseList(uid, programme.id)) {
                is Result.Success -> {
                    if (inList.data) {
                        repository.removeFromCourseList(uid, programme.id)
                    } else {
                        repository.addToCourseList(uid, programme)
                    }
                }
                else -> Unit
            }
        }
    }
}
