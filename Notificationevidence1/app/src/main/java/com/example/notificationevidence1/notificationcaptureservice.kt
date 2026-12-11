package com.example.notificationevidence1

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class NotificationCaptureService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        super.onNotificationPosted(sbn)

        val extras = sbn.notification.extras

        val appName = sbn.packageName
        val title = extras.getCharSequence("android.title")?.toString() ?: "No title"
        val message = extras.getCharSequence("android.text")?.toString() ?: "No message"
        val timestamp = sbn.postTime

        Log.d("NotificationEvidence", "App: $appName")
        Log.d("NotificationEvidence", "Title: $title")
        Log.d("NotificationEvidence", "Message: $message")
        Log.d("NotificationEvidence", "Timestamp: $timestamp")

        sendToESP32(appName, title, message, timestamp)
    }

    private fun sendToESP32(

        appName: String,
        title: String,
        message: String,
        timestamp: Long
    ) {
        Thread {
            var connection: HttpURLConnection? = null

            try {
                Log.d("NotificationEvidence", "Starting ESP32 transfer...")

                val json = JSONObject().apply {
                    put("app", appName)
                    put("title", title)
                    put("message", message)
                    put("timestamp", timestamp)
                }

                Log.d("NotificationEvidence", "Sending data: $json")

                val url = URL("http://10.222.20.141/notification")
                connection = url.openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.doOutput = true

                connection.outputStream.use { output ->
                    output.write(json.toString().toByteArray(Charsets.UTF_8))
                }

                val responseCode = connection.responseCode

                Log.d("NotificationEvidence", "ESP32 response: $responseCode")

                val responseStream =
                    if (responseCode in 200..299) connection.inputStream
                    else connection.errorStream

                val responseText = responseStream?.bufferedReader()?.use {
                    it.readText()
                }

                Log.d("NotificationEvidence", "ESP32 reply: $responseText")

            } catch (e: Exception) {
                Log.e("NotificationEvidence", "ESP32 sending failed: ${e.message}", e)

            } finally {
                connection?.disconnect()
            }

        }.start()
    }
}