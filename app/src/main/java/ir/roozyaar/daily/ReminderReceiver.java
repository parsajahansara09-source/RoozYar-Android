package ir.roozyaar.daily;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;

public class ReminderReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        String title=intent.getStringExtra("title");
        String details=intent.getStringExtra("details");
        String category=intent.getStringExtra("category");
        if(title==null||title.trim().isEmpty())title="یادآوری روزنگار";
        if(details==null||details.trim().isEmpty())details="وقت انجام برنامه‌ای است که برای امروز ثبت کرده‌ای.";
        if(Build.VERSION.SDK_INT>=26){
            NotificationChannel channel=new NotificationChannel("tasks","یادآوری‌های روزنگار",NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("یادآوری برنامه‌ها در ساعت ۶ صبح");
            channel.enableVibration(true);
            ((NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE)).createNotificationChannel(channel);
        }
        NotificationCompat.Builder n=new NotificationCompat.Builder(context,"tasks")
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("روزنگار | "+title)
            .setContentText(details)
            .setStyle(new NotificationCompat.BigTextStyle().bigText(details+(category==null?"":"\nدسته‌بندی: "+category)))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC);
        int id=(int)intent.getLongExtra("task_id",System.currentTimeMillis());
        ((NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE)).notify(id,n.build());
    }
}
