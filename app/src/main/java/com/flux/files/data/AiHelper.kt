package com.flux.files.data

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object AiHelper {
    const val DEFAULT_MODEL = "gemini-2.5-flash"

    fun ask(apiKey: String, model: String, prompt: String): Result<String> {
        val key = apiKey.trim()
        if (key.isEmpty()) {
            return Result.failure(IllegalStateException("Add your Gemini API key in Settings → Flux AI first."))
        }
        val useModel = model.trim().ifEmpty { DEFAULT_MODEL }
        return try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$useModel:generateContent?key=$key")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 30_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }
            val body = JSONObject().put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", prompt))
                    )
                )
            )
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use {
                it.write(body.toString())
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val raw = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            if (code !in 200..299) {
                val msg = runCatching {
                    JSONObject(raw).optJSONObject("error")?.optString("message")
                }.getOrNull() ?: "HTTP $code"
                return Result.failure(RuntimeException(msg))
            }
            val text = JSONObject(raw)
                .optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text")
                ?.trim()
            if (text.isNullOrEmpty()) Result.failure(RuntimeException("Empty response from AI."))
            else Result.success(text)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun summarizePrompt(fileName: String, content: String): String =
        "Summarize the following file concisely in bullet points.\n\nFile: $fileName\n\n${content.take(12_000)}"

    fun organizePrompt(fileNames: List<String>): String =
        "Suggest a clean folder structure and cleaner filenames for these files on an Android phone. Keep it short, practical, and easy to follow:\n\n" +
            fileNames.take(50).joinToString("\n") { "- $it" }

    fun explainPrompt(fileName: String, content: String): String =
        "Explain what this file does, flag any obvious errors or issues, and suggest improvements if relevant.\n\nFile: $fileName\n\n${content.take(12_000)}"
}
