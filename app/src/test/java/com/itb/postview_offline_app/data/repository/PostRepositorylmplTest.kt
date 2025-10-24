package com.itb.postview_offline_app.data.repository

import com.itb.postview_offline_app.data.local.PostDao
import com.itb.postview_offline_app.data.local.PostEntity
import com.itb.postview_offline_app.data.remote.ServiceAgent
import com.itb.postview_offline_app.data.remote.dto.PostDto
import io.mockk.coEvery
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.io.IOException

class FakePostDao : PostDao {

    private val postsFlow = MutableStateFlow<List<PostEntity>>(emptyList())

    override suspend fun upsertAll(posts: List<PostEntity>) {
        postsFlow.value = posts
    }

    override fun getAll(): Flow<List<PostEntity>> {
        return postsFlow
    }

    override fun getById(id: Int): Flow<PostEntity> {
        return flow { postsFlow.value.find { it.id == id }?.let { emit(it) } }
    }
}


class PostRepositoryImplTest {


    private lateinit var mockServiceAgent: ServiceAgent
    private lateinit var fakeDao: FakePostDao


    private lateinit var repository: PostRepositoryImpl

    @Before
    fun setup() {

        mockServiceAgent = mockk()
        fakeDao = FakePostDao()


        repository = PostRepositoryImpl(dao = fakeDao, service = mockServiceAgent)
    }

    @Test
    fun `repositorio se incializa vacio`() = runTest {
        // Given:


        // When:
        val posts = repository.getPosts().firstOrNull()

        // Then: The list must be empty
        assertEquals(0, posts?.size)
    }

    @Test
    fun `refreshPosts fetches from network, saves to DAO, and getPosts emits new data`() = runTest {


        // Given:
        val fakeApiPosts = listOf(
            PostDto(1, 1, "DTO Title 1", "DTO Body 1"),
            PostDto(2, 2, "DTO Title 2", "DTO Body 2")
        )

        coEvery { mockServiceAgent.getPosts() } returns fakeApiPosts

        // When
        repository.refreshPosts()

        // Then:

        val postsFromRepo = repository.getPosts().firstOrNull()

        assertEquals(2, postsFromRepo?.size)
        assertEquals("DTO Title 1", postsFromRepo?.get(0)?.title) // Check mapping
        assertEquals(1, postsFromRepo?.get(0)?.id)
    }

    @Test
    fun `refreshPosts fails with network error, getPosts continues to emit old local data`() = runTest {


        // Given:
        val localEntity = PostEntity(1, 1, "Local Title", "Local Body")
        fakeDao.upsertAll(listOf(localEntity))


        val initialPosts = repository.getPosts().firstOrNull()
        assertEquals("Local Title", initialPosts?.get(0)?.title)
        assertEquals(1, initialPosts?.size)

        // Given
        coEvery { mockServiceAgent.getPosts() } throws IOException("No Internet")

        // When
        repository.refreshPosts()

        // Then:

        val finalPosts = repository.getPosts().firstOrNull()

        assertEquals(1, finalPosts?.size)
        assertEquals("Local Title", finalPosts?.get(0)?.title)
    }

    @Test
    fun `getPostById observes the correct post`() = runTest {

        val localEntities = listOf(
            PostEntity(1, 1, "Title 1", "Body 1"),
            PostEntity(2, 2, "Title 2", "Body 2"),
            PostEntity(3, 3, "Title 3", "Body 3")
        )
        fakeDao.upsertAll(localEntities)

        // When:
        val postFlow = repository.getPostById(2)

        // Then:
        val post = postFlow.firstOrNull()
        assertEquals(2, post?.id)
        assertEquals("Title 2", post?.title)
    }

    @Test
    fun `getPostById returns null when post not found`() = runTest {


        // Given:
        val localEntities = listOf(
            PostEntity(1, 1, "Title 1", "Body 1"),
            PostEntity(2, 2, "Title 2", "Body 2")
        )
        fakeDao.upsertAll(localEntities)

        // When:
        val postFlow = repository.getPostById(99)

        // Then
        val post = postFlow.firstOrNull()
        assertEquals(null, post)
    }
}