package com.itb.postview_offline_app.ui.features.postdetail



import androidx.lifecycle.SavedStateHandle
import com.itb.postview_offline_app.domain.model.Post
import com.itb.postview_offline_app.domain.repository.PostRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.hamcrest.CoreMatchers.equalTo
import org.hamcrest.CoreMatchers.nullValue
import org.hamcrest.MatcherAssert.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test

class PostDetailViewModelTest {


    private lateinit var mockRepository: PostRepository
    private lateinit var mockSavedStateHandle: SavedStateHandle


    private val testDispatcher = StandardTestDispatcher()


    private lateinit var viewModel: PostDetailViewModel


    private val testPost = Post(1, 1, "Test Title", "Test Body")

    @Before
    fun setup() {

        Dispatchers.setMain(testDispatcher)


        mockRepository = mockk(relaxed = true)
    }

    @After
    fun tearDown() {

        Dispatchers.resetMain()
    }

    @Test
    fun `when postID is valid, uiState shows post and stops loading`() = runTest {
        // Given

        val postFlow = MutableStateFlow<Post?>(testPost)
        every { mockRepository.getPostById(1) } returns postFlow


        mockSavedStateHandle = SavedStateHandle().apply {
            set("postId", "1")
        }

        // When

        viewModel = PostDetailViewModel(mockRepository, mockSavedStateHandle)


        testDispatcher.scheduler.advanceUntilIdle()

        // Then

        val finalState = viewModel.uiState.value
        assertThat(finalState.isLoading, equalTo(false))
        assertThat(finalState.post, equalTo(testPost))


        coVerify { mockRepository.refreshPostById(1) }
    }

    @Test
    fun `when postID is valid but repository returns null, uiState shows null post`() = runTest {
        // Given

        val postFlow = MutableStateFlow<Post?>(null)
        every { mockRepository.getPostById(1) } returns postFlow


        mockSavedStateHandle = SavedStateHandle().apply {
            set("postId", "1")
        }

        // When
        viewModel = PostDetailViewModel(mockRepository, mockSavedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val finalState = viewModel.uiState.value
        assertThat(finalState.isLoading, equalTo(false))
        assertThat(finalState.post, nullValue())
    }

    @Test
    fun `when postID is missing from SavedStateHandle, uiState stops loading with null post`() = runTest {
        // Given

        mockSavedStateHandle = SavedStateHandle() // No "postId"

        // When
        viewModel = PostDetailViewModel(mockRepository, mockSavedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val finalState = viewModel.uiState.value
        assertThat(finalState.isLoading, equalTo(false))
        assertThat(finalState.post, nullValue())
    }

    @Test
    fun `when postID is invalid, uiState stops loading with null post`() = runTest {
        // Given

        mockSavedStateHandle = SavedStateHandle().apply {
            set("postId", "not_an_id")
        }

        // When
        viewModel = PostDetailViewModel(mockRepository, mockSavedStateHandle)
        testDispatcher.scheduler.advanceUntilIdle()

        // Then
        val finalState = viewModel.uiState.value
        assertThat(finalState.isLoading, equalTo(false))
        assertThat(finalState.post, nullValue())
    }
}