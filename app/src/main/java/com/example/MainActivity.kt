package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    createNotificationChannel()
    showWelcomeNotification()
    setContent {
      MyApplicationTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          GridBrowserScreen()
        }
      }
    }
  }

  private fun createNotificationChannel() {
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
      val name = "NEBULA Browser Notifications"
      val descriptionText = "Shield alerts and active status notifications"
      val importance = android.app.NotificationManager.IMPORTANCE_DEFAULT
      val channel = android.app.NotificationChannel("nebula_channel_id", name, importance).apply {
        description = descriptionText
      }
      val notificationManager = getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
      notificationManager.createNotificationChannel(channel)
    }
  }

  private fun showWelcomeNotification() {
    val builder = androidx.core.app.NotificationCompat.Builder(this, "nebula_channel_id")
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("NEBULA Browser Active")
        .setContentText("Ad-Blocker & Tracker Shield is active. Safe browsing initiated!")
        .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)

    try {
      val notificationManager = androidx.core.app.NotificationManagerCompat.from(this)
      if (androidx.core.app.ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED || android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) {
        notificationManager.notify(1001, builder.build())
      }
    } catch (e: SecurityException) {
      // Permission not granted yet, will notify after permission popup
    }
  }

  companion object {
    fun showNotification(context: android.content.Context, title: String, message: String, notificationId: Int = 1002) {
      val builder = androidx.core.app.NotificationCompat.Builder(context, "nebula_channel_id")
          .setSmallIcon(android.R.drawable.ic_dialog_info)
          .setContentTitle(title)
          .setContentText(message)
          .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)
          .setAutoCancel(true)

      try {
        val notificationManager = androidx.core.app.NotificationManagerCompat.from(context)
        if (androidx.core.app.ActivityCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED || android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU) {
          notificationManager.notify(notificationId, builder.build())
        }
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
  }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
  Text(text = "Hello $name!", modifier = modifier)
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
  MyApplicationTheme { Greeting("Android") }
}
