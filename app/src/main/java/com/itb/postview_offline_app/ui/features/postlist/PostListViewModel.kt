package com.itb.postview_offline_app.ui.features.postlist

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

data class PostListUiState(
    val isLoading: Boolean = false,
    val posts: List<Post> = emptyList()
    // We could add an 'isOffline' or 'error' property here
    // if we modify the repository to report failures.
)

class PostListViewModel(
    private val repository: PostRepository
) : ViewModel() {


    private val _uiState = MutableStateFlow(PostListUiState(isLoading = true))

    val uiState: StateFlow<PostListUiState> = _uiState.asStateFlow()

    init {

        observePosts()


        refreshPosts()
    }


    private fun observePosts() {
        viewModelScope.launch {
            repository.getPosts().collect { posts ->
                _uiState.update {
                    it.copy(
                        posts = posts,
                        isLoading = false // Data has been loaded (or updated)
                    )
                }
            }
        }
    }


    fun refreshPosts() {
        // Show loading spinner while refreshing
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch(Dispatchers.IO) {

            repository.refreshPosts()
        }
    }
}

