import com.google.api.services.youtube.YouTube
import io.modelcontextprotocol.kotlin.sdk.Tool
import io.modelcontextprotocol.kotlin.sdk.server.Server
import io.modelcontextprotocol.kotlin.sdk.types.CallToolResult
import io.modelcontextprotocol.kotlin.sdk.types.TextContent
import kotlinx.serialization.json.buildJsonObject
import org.slf4j.LoggerFactory

class YouTubeTools(private val youtube: YouTube) {
    private val logger = LoggerFactory.getLogger(YouTubeTools::class.java)

    fun registerAll(server: Server) {
        registerListWatchLater(server)
    }

    private fun registerListWatchLater(server: Server) {
        server.addTool(
            name = "list_watch_later",
            description = "Returns the last 5 videos from your YouTube Watch Later playlist",
            inputSchema = Tool.Input(
                properties = buildJsonObject {},
                required = emptyList()
            )
        ) { _ ->
            listWatchLater()
        }
    }

    fun listWatchLater(): CallToolResult {
        return try {
            logger.info("Fetching Watch Later playlist items")

            val itemsResponse = youtube.playlistItems()
                .list(listOf("snippet"))
                .setPlaylistId("WL")
                .setMaxResults(5L)
                .execute()

            val items = itemsResponse.items ?: emptyList()

            if (items.isEmpty()) {
                return CallToolResult(
                    content = listOf(TextContent(text = "Your Watch Later playlist is empty."))
                )
            }

            val lines = buildString {
                appendLine("Watch Later playlist (last ${items.size} videos):")
                appendLine()
                items.forEachIndexed { index, item ->
                    val snippet = item.snippet
                    val videoId = snippet.resourceId.videoId
                    val title = snippet.title ?: "Unknown title"
                    val channel = snippet.videoOwnerChannelTitle ?: "Unknown channel"
                    val published = snippet.publishedAt?.toString() ?: "Unknown date"
                    val url = "https://www.youtube.com/watch?v=$videoId"

                    appendLine("${index + 1}. $title")
                    appendLine("   Channel: $channel")
                    appendLine("   Added: $published")
                    appendLine("   URL: $url")
                    appendLine("   Video ID: $videoId")
                    if (index < items.size - 1) appendLine()
                }
            }

            CallToolResult(
                content = listOf(TextContent(text = lines.trim()))
            )
        } catch (e: Exception) {
            logger.error("Failed to fetch Watch Later playlist", e)
            CallToolResult(
                content = listOf(TextContent(text = "Error fetching Watch Later playlist: ${e.message}")),
                isError = true
            )
        }
    }
}
