package com.example.reski

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private var selectedMood: String = ""

    // 🔥 URL DATABASE ASIA
    private val DATABASE_URL =
        "https://dayliolite-eea30-default-rtdb.asia-southeast1.firebasedatabase.app"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔥 INISIALISASI FIREBASE
        FirebaseApp.initializeApp(this)

        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()

        // CEK LOGIN AUTO
        if (auth.currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // 🔹 Minta izin notifikasi Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }

        // 🔹 Buat channel notifikasi
        createNotificationChannel()

        // 🔹 Set alarm harian
        setDailyMoodReminder()

        val etNote = findViewById<EditText>(R.id.etNote)
        val btnSave = findViewById<Button>(R.id.btnSave)

        // EMOJI
        val moodHappy = findViewById<TextView>(R.id.moodHappy)
        val moodGood = findViewById<TextView>(R.id.moodGood)
        val moodOkay = findViewById<TextView>(R.id.moodOkay)
        val moodSad = findViewById<TextView>(R.id.moodSad)
        val moodAngry = findViewById<TextView>(R.id.moodAngry)

        fun selectMood(mood: String) {
            selectedMood = mood
            Toast.makeText(this, "Mood dipilih: $mood", Toast.LENGTH_SHORT).show()
        }

        moodHappy.setOnClickListener { selectMood("Happy 😊") }
        moodGood.setOnClickListener { selectMood("Good 🙂") }
        moodOkay.setOnClickListener { selectMood("Okay 😐") }
        moodSad.setOnClickListener { selectMood("Sad 😢") }
        moodAngry.setOnClickListener { selectMood("Angry 😡") }

        btnSave.setOnClickListener {
            if (selectedMood.isEmpty()) {
                Toast.makeText(this, "Pilih mood dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            saveMood(selectedMood, etNote.text.toString())
        }

        // BOTTOM NAV
        findViewById<Button>(R.id.navHome).setOnClickListener { }
        findViewById<Button>(R.id.navHistory).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
        findViewById<Button>(R.id.navLogout).setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun saveMood(mood: String, note: String) {
        val user = auth.currentUser ?: return

        val date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        val moodData = mapOf(
            "mood" to mood,
            "note" to note,
            "date" to date
        )

        FirebaseDatabase.getInstance(DATABASE_URL)
            .getReference("users")
            .child(user.uid)
            .child("moods")
            .push()
            .setValue(moodData)
            .addOnSuccessListener {
                Toast.makeText(this, "Mood tersimpan ke History ✔", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "ERROR: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    // 🔹 Channel notifikasi
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Mood Reminder"
            val descriptionText = "Notifikasi harian untuk pilih mood"
            val importance = android.app.NotificationManager.IMPORTANCE_HIGH
            val channel = android.app.NotificationChannel("mood_channel", name, importance)
            channel.description = descriptionText
            val notificationManager =
                getSystemService(android.app.NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    // 🔹 Alarm harian
    private fun setDailyMoodReminder() {
        val intent = Intent(this, MoodReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager

        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, 9) // jam 9 pagi
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }
}
