package com.itb.postview_offline_app.ui.features.postdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itb.postview_offline_app.domain.model.Post
import com.itb.postview_offline_app.domain.repository.PostRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PostDetailUiState(
    val isLoading: Boolean = false,
    val post: Post? = null
)

class PostDetailViewModel(
    private val repository: PostRepository,
    savedStateHandle: SavedStateHandle // Injected by Koin to get nav args
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostDetailUiState(isLoading = true))
    val uiState: StateFlow<PostDetailUiState> = _uiState.asStateFlow()

    init {

        val postId = savedStateHandle.get<String>("postId")?.toIntOrNull()

        if (postId != null) {
            observePost(postId)
            refreshPost(postId)
        } else {
            // Handle error case where ID is missing
            _uiState.update { it.copy(isLoading = false) }
        }
    }


    private fun observePost(id: Int) {
        viewModelScope.launch {
            repository.getPostById(id).collect { post ->
                _uiState.update {
                    it.copy(
                        post = post,
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun refreshPost(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.refreshPostById(id)
        }
    }
}