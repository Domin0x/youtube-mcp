import io.modelcontextprotocol.kotlin.sdk.server.Server
import io.modelcontextprotocol.kotlin.sdk.server.ServerOptions
import io.modelcontextprotocol.kotlin.sdk.server.StdioServerTransport
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import io.modelcontextprotocol.kotlin.sdk.types.ServerCapabilities
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.runBlocking
import kotlinx.io.asSink
import kotlinx.io.asSource
import kotlinx.io.buffered
import org.slf4j.LoggerFactory

private val logger = LoggerFactory.getLogger("Main")

fun main(): Unit = runBlocking {
    logger.info("Starting YouTube MCP server")

    val youtube = YouTubeAuth.buildYouTubeClient()
    logger.info("YouTube client initialized")

    val server = Server(
        serverInfo = Implementation(
            name = "youtube-mcp",
            version = "1.0.0"
        ),
        options = ServerOptions(
            capabilities = ServerCapabilities(
                tools = ServerCapabilities.Tools(listChanged = false)
            )
        )
    )

    val tools = YouTubeTools(youtube)
    tools.registerAll(server)

    logger.info("Tools registered, starting stdio transport")

    val transport = StdioServerTransport(
        inputStream = System.`in`.asSource().buffered(),
        outputStream = System.out.asSink().buffered()
    )
    server.createSession(transport)

    logger.info("YouTube MCP server running")
    awaitCancellation()
}
