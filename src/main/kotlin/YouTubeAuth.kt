import com.google.api.client.auth.oauth2.Credential
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.client.util.store.FileDataStoreFactory
import com.google.api.services.youtube.YouTube
import com.google.api.services.youtube.YouTubeScopes
import org.slf4j.LoggerFactory
import java.io.File
import java.io.FileReader

object YouTubeAuth {
    private val logger = LoggerFactory.getLogger(YouTubeAuth::class.java)
    private val jsonFactory = GsonFactory.getDefaultInstance()
    private val scopes = listOf(YouTubeScopes.YOUTUBE_READONLY)

    private val configDir = File(System.getProperty("user.home"), ".youtube-mcp")
    private val clientSecretsFile = File(configDir, "client_secrets.json")
    private val tokensDir = File(configDir, "tokens")

    fun buildYouTubeClient(): YouTube {
        require(clientSecretsFile.exists()) {
            "client_secrets.json not found at ${clientSecretsFile.absolutePath}. " +
                "Please download OAuth 2.0 credentials from Google Cloud Console."
        }

        val httpTransport = GoogleNetHttpTransport.newTrustedTransport()
        val clientSecrets = GoogleClientSecrets.load(jsonFactory, FileReader(clientSecretsFile))

        val flow = GoogleAuthorizationCodeFlow.Builder(
            httpTransport, jsonFactory, clientSecrets, scopes
        )
            .setDataStoreFactory(FileDataStoreFactory(tokensDir))
            .setAccessType("offline")
            .build()

        val receiver = LocalServerReceiver.Builder().setPort(8888).build()
        val credential: Credential = AuthorizationCodeInstalledApp(flow, receiver).authorize("user")

        logger.info("YouTube OAuth credential obtained successfully")

        return YouTube.Builder(httpTransport, jsonFactory, credential)
            .setApplicationName("youtube-mcp")
            .build()
    }
}
