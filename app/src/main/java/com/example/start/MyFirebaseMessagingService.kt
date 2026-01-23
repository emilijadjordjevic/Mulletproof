package com.example.start

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.start.home.meetings.MeetingDetailsActivity
import com.example.start.shared.api.AppRealtime
import com.example.start.shared.api.RetrofitInstance
import com.example.start.shared.data_classes.dtos.notifications.NotificationDto
import com.example.start.shared.storage.SessionManager
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MyFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val TAG = "FCM_Service"
        private const val CHANNEL_ID = "meeting_notifications"
        private const val CHANNEL_NAME = "Obaveštenja"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "New FCM token: $token")
        sendTokenToServer(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        Log.d(TAG, "Message received from: ${message.from}")
        Log.d(TAG, "Message data: ${message.data}")

        if (message.data.isNotEmpty()) {
            handleDataPayload(message.data)
        }

        message.notification?.let {
            showNotification(
                title = it.title ?: "Nova notifikacija",
                body = it.body ?: "",
                data = message.data
            )
        }
    }

    private fun handleDataPayload(data: Map<String, String>) {
        val notifId = data["notificationId"] ?: return
        val type = data["type"] ?: "Unknown"
        val title = data["title"] ?: "Nova notifikacija"
        val body = data["body"] ?: ""
        val meetingId = data["meetingId"]
        val meetingInviteId = data["meetingInviteId"]
        val meetingJoinRequestId = data["meetingJoinRequestId"]
        val chatId = data["chatId"]
        val chatMessageId = data["chatMessageId"]
        val createdAt = data["createdAt"] ?: ""
        val isRead = data["isRead"]?.toBoolean() ?: false
        Log.d("FCM_JOINREQ", "meetingJoinRequestId=${data["meetingJoinRequestId"]} keys=${data.keys}")
        val notifDto = NotificationDto(
            id = notifId,
            type = type,
            title = title,
            body = body,
            isRead = isRead,
            createdAt = createdAt,
            meetingId = meetingId,
            meetingInviteId = meetingInviteId,
            chatId = chatId,
            chatMessageId = chatMessageId,
            meetingJoinRequestId = meetingJoinRequestId
        )

        AppRealtime.emitNotif(notifDto)
        showNotification(title, body, data)
    }

    private fun showNotification(title: String, body: String, data: Map<String, String>) {
        val intent = createIntentForNotification(data)

        val pendingIntent = PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.logo_start)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))

        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), notificationBuilder.build())
    }

    private fun createIntentForNotification(data: Map<String, String>): Intent {
        val meetingId = data["meetingId"]
        val chatId = data["chatId"]
        val type = data["type"]

        return when {
            meetingId != null -> {
                Intent(this, MeetingDetailsActivity::class.java).apply {
                    putExtra("MEETING_ID", meetingId)
                    if (type == "ChatMessage" && chatId != null) {
                        putExtra("OPEN_TAB", 1)
                    }
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
            }
            else -> {
                Intent(this, NotifikacijeActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikacije za sastanke i poruke"
                enableLights(true)
                enableVibration(true)
            }

            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun sendTokenToServer(token: String) {
        val session = SessionManager(applicationContext)
        val jwt = session.getToken()

        if (jwt.isNullOrBlank()) {
            Log.w(TAG, "No JWT token, skipping FCM token upload")
            return
        }

        serviceScope.launch {
            try {
                val response = RetrofitInstance.api.registerFcmToken(mapOf("token" to token))
                if (response.isSuccessful) {
                    Log.d(TAG, "FCM token sent to server successfully")
                    session.saveFcmToken(token)
                } else {
                    Log.e(TAG, "Failed to send FCM token: ${response.code()}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error sending FCM token to server", e)
            }
        }
    }
}
