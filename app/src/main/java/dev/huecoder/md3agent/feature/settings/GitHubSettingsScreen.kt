package dev.huecoder.md3agent.feature.settings

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.huecoder.md3agent.R
import dev.huecoder.md3agent.data.settings.SecretCipher
import dev.huecoder.md3agent.ui.components.SettingsScaffold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

@Composable
fun GitHubSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember(context) { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    val cipher = remember { SecretCipher("giagent.github.token") }
    var token by remember { mutableStateOf("") }
    var savedToken by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(context.getString(R.string.github_not_connected)) }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val encrypted = preferences.getString(KEY_TOKEN, null)
        if (!encrypted.isNullOrBlank()) {
            runCatching { cipher.decrypt(encrypted) }.onSuccess {
                token = it
                savedToken = it
            }.onFailure {
                status = context.getString(R.string.github_test_failed, it.message ?: "Encrypted token unavailable")
            }
        }
    }

    SettingsScaffold(stringResource(R.string.settings_github), onBack) { padding ->
        Column(Modifier.settingsPage(padding).padding(horizontal = 16.dp)) {
            Text(
                text = stringResource(R.string.github_token_help),
                modifier = Modifier.padding(bottom = 12.dp),
            )
            OutlinedTextField(
                value = token,
                onValueChange = { token = it.trim() },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.github_token_label)) },
                placeholder = { Text(stringResource(R.string.github_token_hint)) },
                singleLine = true,
            )
            Button(
                onClick = {
                    if (!isSupportedToken(token)) {
                        status = context.getString(R.string.github_token_invalid)
                    } else {
                        val encrypted = cipher.encrypt(token)
                        preferences.edit().putString(KEY_TOKEN, encrypted).apply()
                        savedToken = token
                        status = context.getString(R.string.github_token_saved)
                    }
                },
                enabled = token.isNotBlank() && token != savedToken,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) { Text(stringResource(R.string.settings_save)) }

            Button(
                onClick = {
                    busy = true
                    status = context.getString(R.string.github_not_connected)
                    scope.launch {
                        try {
                            val login = withContext(Dispatchers.IO) { verifyToken(token) }
                            val encrypted = cipher.encrypt(token)
                            preferences.edit().putString(KEY_TOKEN, encrypted).apply()
                            savedToken = token
                            status = context.getString(R.string.github_connected, login)
                        } catch (error: Exception) {
                            status = context.getString(R.string.github_test_failed, error.message ?: "Unknown error")
                        } finally {
                            busy = false
                        }
                    }
                },
                enabled = token.isNotBlank() && !busy,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            ) { Text(if (busy) "Connecting…" else stringResource(R.string.github_test)) }

            Text(status, modifier = Modifier.padding(top = 16.dp))
            Button(
                onClick = {
                    preferences.edit().remove(KEY_TOKEN).apply()
                    token = ""
                    savedToken = ""
                    status = context.getString(R.string.github_token_cleared)
                },
                enabled = savedToken.isNotBlank(),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            ) { Text("Remove token") }
        }
    }
}

private fun isSupportedToken(value: String): Boolean =
    value.startsWith("github_pat_") || value.startsWith("ghp_") || value.startsWith("gho_")

private fun verifyToken(token: String): String {
    if (!isSupportedToken(token)) throw IllegalArgumentException("Unsupported GitHub token format")
    val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
    val request = Request.Builder()
        .url("https://api.github.com/user")
        .header("Authorization", "Bearer $token")
        .header("Accept", "application/vnd.github+json")
        .header("X-GitHub-Api-Version", "2022-11-28")
        .build()
    client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) {
            throw IOException("GitHub API returned HTTP ${response.code}")
        }
        val body = response.body?.string() ?: throw IOException("GitHub returned an empty response")
        return JSONObject(body).optString("login").takeIf { it.isNotBlank() }
            ?: throw IOException("GitHub account name missing")
    }
}

private const val PREFS_NAME = "gi_agent_github"
private const val KEY_TOKEN = "encrypted_pat"
