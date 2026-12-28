package ir.roozyaar.daily;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Calendar;

public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context,Intent intent) {
        if(!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction()))return;
        try {
            JSONArray tasks=new JSONArray(context.getSharedPreferences("roozyaar",Context.MODE_PRIVATE).getString("tasks","[]"));
            AlarmManager am=(AlarmManager)context.getSystemService(Context.ALARM_SERVICE);
            for(int x=0;x<tasks.length();x++){
                JSONObject t=tasks.getJSONObject(x);
                if(t.optBoolean("done"))continue;
                int y=t.optInt("year"),m=t.optInt("month",1),d=t.optInt("day",1);
                int[] g=toGregorian(y,m,d);Calendar c=Calendar.getInstance();c.clear();c.set(g[0],g[1]-1,g[2],6,0,0);
                long when=c.getTimeInMillis();if(when<=System.currentTimeMillis())continue;
                long id=t.optLong("id",x+1);
                Intent alarm=new Intent(context,ReminderReceiver.class);
                alarm.setAction("ir.roozyaar.REMINDER."+id);
                alarm.putExtra("task_id",id);alarm.putExtra("title",t.optString("title","یادآوری کار"));
                alarm.putExtra("details",t.optString("details",t.optString("note","")));
                alarm.putExtra("category",t.optString("category",""));
                PendingIntent pi=PendingIntent.getBroadcast(context,(int)(id^(id>>>32)),alarm,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
                try{if(Build.VERSION.SDK_INT>=23)am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi);else am.setExact(AlarmManager.RTC_WAKEUP,when,pi);}
                catch(SecurityException ex){if(Build.VERSION.SDK_INT>=23)am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi);else am.set(AlarmManager.RTC_WAKEUP,when,pi);}
            }
        } catch(Exception ignored) {}
    }
    private static int[] toGregorian(int jy,int jm,int jd){
        jy+=1595;int days=-355668+365*jy+(jy/33)*8+((jy%33+3)/4)+jd+(jm<7?(jm-1)*31:((jm-7)*30+186));
        int gy=400*(days/146097);days%=146097;
        if(days>36524){gy+=100*(--days/36524);days%=36524;if(days>=365)days++;}
        gy+=4*(days/1461);days%=1461;if(days>365){gy+=(days-1)/365;days=(days-1)%365;}
        int gd=days+1;boolean leap=(gy%4==0&&gy%100!=0)||gy%400==0;int[] md={0,31,(leap?29:28),31,30,31,30,31,31,30,31,30,31};int gm=1;
        while(gm<=12&&gd>md[gm]){gd-=md[gm];gm++;}return new int[]{gy,gm,gd};
    }
}
