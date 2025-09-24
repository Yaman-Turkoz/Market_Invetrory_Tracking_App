package com.example.yamanturkoz.marketinventorytrackingapp.backgroundService

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.icu.text.CaseMap.Title
import android.os.Build
import android.util.Log
import androidx.appcompat.app.AppCompatActivity.NOTIFICATION_SERVICE
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat.getSystemService
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.yamanturkoz.marketinventorytrackingapp.MainActivity
import com.example.yamanturkoz.marketinventorytrackingapp.R
import com.example.yamanturkoz.marketinventorytrackingapp.db.MarketRoomDatabase
import com.example.yamanturkoz.marketinventorytrackingapp.db.Product

class LowStockAlertService(context: Context, workerParams: WorkerParameters) : Worker(context, workerParams) {


    val NOTIFICATION_ID = 22 //Notification ID use to update or cancel notification
    val NOTIFICATION_CHANNEL_ID = "notify" // ID for notification channel

    override fun doWork(): Result {
        val lowStockProducts = MarketRoomDatabase.getDatabase(applicationContext).getDao().getAllProductsForNotification().filter { it.quantity < 5 }


        if (lowStockProducts.isNotEmpty()) {
            sendNotification(applicationContext, "Some products are low in stock!")

        }

        return Result.success()
    }

    fun sendNotification(context: Context, msg: String?) {
        //sends notification with a custom message.
        //Retrieves the NotificationManager service, which is responsible for managing notifications

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Stock Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            // Configure the notification channel.
            notificationManager.createNotificationChannel(notificationChannel)
        }
        //features of notification
        val notificationBuilder = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
        notificationBuilder.setAutoCancel(true)//disappears in click
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Warning")
            //set lights
            .setContentText(msg)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
        notificationManager.notify(NOTIFICATION_ID, notificationBuilder.build())
        Log.d("NOTIFICATION", "sendNotification end")
    }

}