
package com.example.btrack

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotificationsActivity : AppCompatActivity() {

    private lateinit var notificationsContainer: LinearLayout
    private lateinit var tvEmptyNotifications: TextView

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val notifications = mutableListOf<Map<String, Any>>()
    private val readNotificationIds = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_notifications)

        notificationsContainer =
            findViewById(R.id.notificationsContainer)

        tvEmptyNotifications =
            findViewById(R.id.tvEmptyNotifications)

        findViewById<TextView>(R.id.tvBack).setOnClickListener {
            finish()
        }

        loadNotifications()
    }

    private fun loadNotifications() {

        val currentUser = auth.currentUser

        if (currentUser == null) {
            showEmptyState("Please login to view notifications.")
            return
        }

        notificationsContainer.removeAllViews()
        tvEmptyNotifications.visibility = View.GONE

        val userId = currentUser.uid

        // Load read notification IDs for this student
        db.collection("users")
            .document(userId)
            .collection("readNotifications")
            .get()
            .addOnSuccessListener { readSnapshot ->

                readNotificationIds.clear()

                for (document in readSnapshot.documents) {
                    readNotificationIds.add(document.id)
                }

                loadGlobalAndPersonalNotifications(userId)
            }
            .addOnFailureListener { exception ->

                showEmptyState(
                    "Firebase Error: ${exception.message}"
                )
            }
    }

    private fun loadGlobalAndPersonalNotifications(userId: String) {

        val collection = db.collection("notifications")

        collection
            .whereEqualTo("audience", "all")
            .get()
            .addOnSuccessListener { globalSnapshot ->

                val globalItems = globalSnapshot.documents.mapNotNull {
                        document ->

                    document.data?.let { data ->
                        data + ("notificationId" to document.id)
                    }
                }

                collection
                    .whereEqualTo("audience", userId)
                    .get()
                    .addOnSuccessListener { personalSnapshot ->

                        val personalItems =
                            personalSnapshot.documents.mapNotNull {
                                    document ->

                                document.data?.let { data ->
                                    data + ("notificationId" to document.id)
                                }
                            }

                        notifications.clear()
                        notifications.addAll(globalItems)
                        notifications.addAll(personalItems)

                        // Sort newest first
                        notifications.sortByDescending {
                            getTimestamp(it)
                        }

                        displayNotifications()
                    }
                    .addOnFailureListener {

                        notifications.clear()
                        notifications.addAll(globalItems)

                        displayNotifications()
                    }
            }
            .addOnFailureListener {

                showEmptyState(
                    "Unable to load notifications. Please try again."
                )
            }
    }

    private fun displayNotifications() {

        notificationsContainer.removeAllViews()

        if (notifications.isEmpty()) {
            showEmptyState("🔔 No notifications yet")
            return
        }

        tvEmptyNotifications.visibility = View.GONE

        for (notification in notifications) {

            val notificationId =
                notification["notificationId"]?.toString() ?: continue

            val title =
                notification["title"]?.toString() ?: "Notification"

            val message =
                notification["message"]?.toString() ?: ""

            val type =
                notification["type"]?.toString() ?: "general"

            val timestamp = getTimestamp(notification)

            val isRead = readNotificationIds.contains(notificationId)

            val card = createNotificationCard(
                notificationId,
                title,
                message,
                type,
                timestamp,
                isRead
            )

            notificationsContainer.addView(card)
        }
    }

    private fun createNotificationCard(
        notificationId: String,
        title: String,
        message: String,
        type: String,
        timestamp: Long,
        isRead: Boolean
    ): LinearLayout {

        val card = LinearLayout(this)

        card.orientation = LinearLayout.VERTICAL

        card.setPadding(18, 18, 18, 18)

        card.background = android.graphics.drawable.GradientDrawable().apply {
            cornerRadius = 24f
            setColor(getCardColor(type))
        }

        val cardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        cardParams.bottomMargin = dp(15)

        card.layoutParams = cardParams

        // Title row
        val titleRow = LinearLayout(this)

        titleRow.orientation = LinearLayout.HORIZONTAL
        titleRow.gravity = Gravity.CENTER_VERTICAL

        val tvTitle = TextView(this)

        tvTitle.text = "${getIcon(type)}  $title"
        tvTitle.textSize = 18f
        tvTitle.setTextColor(Color.parseColor("#172B4D"))
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD)

        val titleParams = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1f
        )

        titleRow.addView(tvTitle, titleParams)

        if (!isRead) {

            val unreadBadge = TextView(this)

            unreadBadge.text = "NEW"
            unreadBadge.textSize = 10f
            unreadBadge.setTextColor(Color.WHITE)
            unreadBadge.setPadding(dp(8), dp(4), dp(8), dp(4))

            unreadBadge.background =
                android.graphics.drawable.GradientDrawable().apply {
                    cornerRadius = dp(20).toFloat()
                    setColor(Color.parseColor("#E91E63"))
                }

            titleRow.addView(unreadBadge)
        }

        card.addView(titleRow)

        // Message
        val tvMessage = TextView(this)

        tvMessage.text = message
        tvMessage.textSize = 14f
        tvMessage.setTextColor(Color.parseColor("#444444"))

        val messageParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        messageParams.topMargin = dp(10)

        card.addView(tvMessage, messageParams)

        // Date
        val tvDate = TextView(this)

        tvDate.text = formatTimestamp(timestamp)
        tvDate.textSize = 12f
        tvDate.setTextColor(Color.parseColor("#6698CC"))

        val dateParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        dateParams.topMargin = dp(12)

        card.addView(tvDate, dateParams)

        // Read status / action
        if (!isRead) {

            val tvMarkRead = TextView(this)

            tvMarkRead.text = "Mark as read ✓"
            tvMarkRead.textSize = 13f
            tvMarkRead.setTextColor(Color.parseColor("#172B4D"))
            tvMarkRead.setTypeface(null, android.graphics.Typeface.BOLD)

            val readParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            readParams.topMargin = dp(14)

            card.addView(tvMarkRead, readParams)

            tvMarkRead.setOnClickListener {

                markNotificationRead(notificationId)

                tvMarkRead.visibility = View.GONE
            }
        }

        return card
    }

    private fun markNotificationRead(notificationId: String) {

        val currentUser = auth.currentUser ?: return

        db.collection("users")
            .document(currentUser.uid)
            .collection("readNotifications")
            .document(notificationId)
            .set(
                mapOf(
                    "read" to true,
                    "readAt" to System.currentTimeMillis()
                )
            )
            .addOnSuccessListener {

                readNotificationIds.add(notificationId)

                Toast.makeText(
                    this,
                    "Marked as read",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Unable to update read status",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun showEmptyState(message: String) {

        notificationsContainer.removeAllViews()

        tvEmptyNotifications.text = message
        tvEmptyNotifications.visibility = View.VISIBLE
    }

    private fun getCardColor(type: String): Int {

        return when (type.lowercase(Locale.ROOT)) {

            "delay" ->
                Color.parseColor("#E5EFF9")

            "route" ->
                Color.parseColor("#FCE8EF")

            "announcement" ->
                Color.parseColor("#F8F0D9")

            else ->
                Color.parseColor("#E5EFF9")
        }
    }

    private fun getIcon(type: String): String {

        return when (type.lowercase(Locale.ROOT)) {

            "delay" -> "🚌"

            "route" -> "📢"

            "announcement" -> "✅"

            else -> "🔔"
        }
    }

    private fun getTimestamp(
        notification: Map<String, Any>
    ): Long {

        return when (val value = notification["timestamp"]) {

            is Long -> value

            is Int -> value.toLong()

            is Double -> value.toLong()

            else -> 0L
        }
    }

    private fun formatTimestamp(timestamp: Long): String {

        if (timestamp <= 0L) {
            return "Date unavailable"
        }

        return SimpleDateFormat(
            "dd MMM yyyy • hh:mm a",
            Locale.getDefault()
        ).format(Date(timestamp))
    }

    private fun dp(value: Int): Int {

        return (value * resources.displayMetrics.density).toInt()
    }
}
