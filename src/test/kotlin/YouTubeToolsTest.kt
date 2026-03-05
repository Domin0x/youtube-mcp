import com.google.api.client.util.DateTime
import com.google.api.services.youtube.YouTube
import com.google.api.services.youtube.model.PlaylistItem
import com.google.api.services.youtube.model.PlaylistItemListResponse
import com.google.api.services.youtube.model.PlaylistItemSnippet
import com.google.api.services.youtube.model.ResourceId
import io.mockk.every
import io.mockk.mockk
import io.modelcontextprotocol.kotlin.sdk.types.TextContent
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class YouTubeToolsTest {

    private fun makeItem(videoId: String, title: String, channel: String): PlaylistItem {
        val resourceId = ResourceId().apply { kind = "youtube#video"; this.videoId = videoId }
        val snippet = PlaylistItemSnippet().apply {
            this.title = title
            this.videoOwnerChannelTitle = channel
            this.resourceId = resourceId
            this.publishedAt = DateTime("2024-01-15T10:00:00.000Z")
        }
        return PlaylistItem().apply { this.snippet = snippet }
    }

    private fun mockYouTube(items: List<PlaylistItem>): YouTube {
        val response = PlaylistItemListResponse().apply { this.items = items }
        val listRequest = mockk<YouTube.PlaylistItems.List>()
        every { listRequest.setPlaylistId(any()) } returns listRequest
        every { listRequest.setMaxResults(any<Long>()) } returns listRequest
        every { listRequest.execute() } returns response

        val playlistItems = mockk<YouTube.PlaylistItems>()
        every { playlistItems.list(any<List<String>>()) } returns listRequest

        val youtube = mockk<YouTube>()
        every { youtube.playlistItems() } returns playlistItems
        return youtube
    }

    @Test
    fun `listWatchLater returns formatted video list`() {
        val items = listOf(
            makeItem("abc123", "My Kotlin Tutorial", "Dev Channel"),
            makeItem("xyz789", "Gradle Deep Dive", "Build Tools TV")
        )
        val tools = YouTubeTools(mockYouTube(items))

        val result = tools.listWatchLater()

        assertFalse(result.isError ?: false)
        val text = (result.content.first() as TextContent).text
        assertTrue(text.contains("1. My Kotlin Tutorial"))
        assertTrue(text.contains("Channel: Dev Channel"))
        assertTrue(text.contains("https://www.youtube.com/watch?v=abc123"))
        assertTrue(text.contains("2. Gradle Deep Dive"))
        assertTrue(text.contains("https://www.youtube.com/watch?v=xyz789"))
    }

    @Test
    fun `listWatchLater returns empty message when playlist is empty`() {
        val tools = YouTubeTools(mockYouTube(emptyList()))

        val result = tools.listWatchLater()

        assertFalse(result.isError ?: false)
        val text = (result.content.first() as TextContent).text
        assertTrue(text.contains("empty"))
    }

    @Test
    fun `listWatchLater returns error result on exception`() {
        val listRequest = mockk<YouTube.PlaylistItems.List>()
        every { listRequest.setPlaylistId(any()) } returns listRequest
        every { listRequest.setMaxResults(any<Long>()) } returns listRequest
        every { listRequest.execute() } throws RuntimeException("API quota exceeded")

        val playlistItems = mockk<YouTube.PlaylistItems>()
        every { playlistItems.list(any<List<String>>()) } returns listRequest

        val youtube = mockk<YouTube>()
        every { youtube.playlistItems() } returns playlistItems

        val result = YouTubeTools(youtube).listWatchLater()

        assertTrue(result.isError ?: false)
        val text = (result.content.first() as TextContent).text
        assertTrue(text.contains("API quota exceeded"))
    }

    @Test
    fun `listWatchLater includes video ID in output`() {
        val items = listOf(makeItem("vid001", "Test Video", "Test Channel"))
        val tools = YouTubeTools(mockYouTube(items))

        val result = tools.listWatchLater()

        val text = (result.content.first() as TextContent).text
        assertTrue(text.contains("Video ID: vid001"))
    }
}
