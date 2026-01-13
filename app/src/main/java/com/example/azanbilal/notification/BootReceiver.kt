package com.example.azanbilal.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // هنا سيتم استدعاء منطق إعادة الجدولة عند تشغيل الجهاز
            // ملاحظة: بما أننا لا نملك قاعدة بيانات دائمة بعد، 
            // سيتم تفعيل هذا الجزء عند ربطه بمصدر البيانات المستمر.
        }
    }
}
