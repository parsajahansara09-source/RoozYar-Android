package ir.roozyaar.daily;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.net.Uri;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import org.json.*;
import java.util.*;

public class MainActivity extends Activity {
    private static final int BG=Color.rgb(5,6,12), PANEL=Color.rgb(15,17,29), PANEL2=Color.rgb(20,14,31);
    private static final int GOLD=Color.rgb(255,195,70), TEAL=Color.rgb(0,231,207), PURPLE=Color.rgb(205,83,255);
    private static final int WHITE=Color.rgb(250,246,255), MUTED=Color.rgb(174,167,191), RED=Color.rgb(255,100,135);
    private final ArrayList<Task> tasks=new ArrayList<>();
    private LinearLayout root,list;
    private EditText titleInput,detailsInput;
    private Spinner categoryInput,priorityInput;
    private TextView dateInput;
    private int selectedYear,selectedMonth,selectedDay;
    private SharedPreferences prefs;
    private boolean editing=false;
    private boolean exactPromptShown=false;
    private long editingId=-1;

    private static class Task {
        long id; String title,details,category,priority; boolean done; int year,month,day;
        Task(long id,String title,String details,String category,String priority,boolean done,int y,int m,int d){
            this.id=id;this.title=title;this.details=details;this.category=category;this.priority=priority;this.done=done;year=y;month=m;day=d;
        }
    }

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        prefs=getSharedPreferences("roozyaar",MODE_PRIVATE); load();
        Calendar now=Calendar.getInstance(); int[] j=toJalali(now.get(Calendar.YEAR),now.get(Calendar.MONTH)+1,now.get(Calendar.DAY_OF_MONTH));
        selectedYear=j[0];selectedMonth=j[1];selectedDay=j[2];
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},10);
        build(); scheduleAll();
    }

    private int dp(int x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{color,Color.rgb(10,10,19)});d.setCornerRadius(dp(radius));return d;}
    private GradientDrawable outlined(int color,int stroke,int radius){GradientDrawable d=shape(color,radius);d.setStroke(dp(1.5f>1?2:1),stroke);return d;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private TextView text(String s,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.RIGHT);v.setTextDirection(View.TEXT_DIRECTION_RTL);if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return v;}
    private LinearLayout.LayoutParams lp(int w,int h,int bottom){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w,h);p.setMargins(0,0,0,dp(bottom));return p;}
    private EditText edit(String hint,int lines){EditText e=new EditText(this);e.setTextColor(WHITE);e.setHintTextColor(MUTED);e.setHint(hint);e.setTextSize(14);e.setPadding(dp(14),dp(10),dp(14),dp(10));e.setGravity(Gravity.RIGHT|Gravity.TOP);e.setBackground(outlined(PANEL,PURPLE,18));e.setSingleLine(lines==1);if(lines>1){e.setMinLines(lines);e.setMaxLines(5);}return e;}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(BG);b.setTextSize(14);b.setTypeface(null,Typeface.BOLD);b.setAllCaps(false);b.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{TEAL,PURPLE,GOLD}));((GradientDrawable)b.getBackground()).setCornerRadius(dp(18));return b;}
    @Override protected void onResume(){super.onResume();if(prefs!=null)scheduleAll();}

    private void build(){
        ScrollView scroll=new ScrollView(this);
        root=column();
        root.setPadding(dp(16),dp(16),dp(16),dp(26));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(5,5,12),Color.rgb(13,8,24),Color.rgb(4,13,18)}));
        scroll.setFillViewport(true);
        scroll.addView(root);
        setContentView(scroll);

        LinearLayout hero=column();
        hero.setPadding(dp(18),dp(18),dp(18),dp(18));
        hero.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{Color.rgb(24,12,39),Color.rgb(5,30,31),Color.rgb(13,10,20)}));
        ((GradientDrawable)hero.getBackground()).setCornerRadius(dp(26));
        ((GradientDrawable)hero.getBackground()).setStroke(dp(2),GOLD);
        root.addView(hero,lp(-1,-2,dp(16)));
        LinearLayout brand=new LinearLayout(this);
        brand.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        hero.addView(brand);
        TextView crown=text("♛",35,GOLD,true);
        crown.setGravity(Gravity.CENTER);
        brand.addView(crown, new LinearLayout.LayoutParams(dp(48),dp(48)));
        LinearLayout brandWords=column();
        brandWords.setGravity(Gravity.RIGHT);
        brand.addView(brandWords);
        TextView logo=text("روزنگار",27,GOLD,true);
        brandWords.addView(logo);
        TextView signature=text("پــــارس",36,WHITE,true);
        signature.setShadowLayer(dp(12),0,0,PURPLE);
        brandWords.addView(signature);
        TextView tagline=text("✦  برنامه‌ریز شخصی تو  ✦",13,TEAL,true);
        tagline.setPadding(0,dp(6),0,dp(8));
        hero.addView(tagline);
        Calendar now=Calendar.getInstance();
        int[] today=toJalali(now.get(Calendar.YEAR),now.get(Calendar.MONTH)+1,now.get(Calendar.DAY_OF_MONTH));
        TextView date=text("امروز  •  "+jalaliDate(today[0],today[1],today[2]),14,WHITE,true);
        hero.addView(date);

        LinearLayout stats=new LinearLayout(this);
        stats.setGravity(Gravity.CENTER);
        stats.setPadding(0,0,0,dp(20));
        stats.addView(stat("همه کارها",String.valueOf(tasks.size()),TEAL));
        stats.addView(stat("انجام‌شده",String.valueOf(countDone()),PURPLE));
        stats.addView(stat("باقی‌مانده",String.valueOf(tasks.size()-countDone()),GOLD));
        root.addView(stats);

        TextView heading=text(editing?"✦  ویرایش برنامه":"✧  ساخت برنامه جدید  ✧",21,GOLD,true);
        heading.setPadding(dp(2),dp(5),dp(2),dp(12));
        root.addView(heading);
        titleInput=edit("عنوان کار یا برنامه را بنویس…",1);
        root.addView(titleInput,lp(-1,dp(58),dp(10)));
        detailsInput=edit("جزئیات کار: توضیح، آدرس، وسایل لازم یا نکات مهم…",3);
        root.addView(detailsInput,lp(-1,dp(118),dp(12)));

        TextView catLabel=text("◆  دسته‌بندی",13,TEAL,true);
        catLabel.setPadding(dp(3),dp(4),dp(3),dp(6));
        root.addView(catLabel);
        categoryInput=spinner(new String[]{"شخصی","درس و مطالعه","کار و پروژه","سلامتی و ورزش","قرار و ملاقات","خرید و کارهای خانه","مالی","متفرقه"});
        root.addView(categoryInput,lp(-1,dp(54),dp(11)));

        TextView priLabel=text("◆  اهمیت کار",13,PURPLE,true);
        priLabel.setPadding(dp(3),dp(4),dp(3),dp(6));
        root.addView(priLabel);
        priorityInput=spinner(new String[]{"عادی","مهم","فوری"});
        root.addView(priorityInput,lp(-1,dp(54),dp(11)));

        TextView dayLabel=text("◆  تاریخ انجام (تقویم شمسی ایران)",13,GOLD,true);
        dayLabel.setPadding(dp(3),dp(4),dp(3),dp(6));
        root.addView(dayLabel);
        dateInput=text("▦   "+jalaliDate(selectedYear,selectedMonth,selectedDay)+"     تغییر تاریخ",15,WHITE,true);
        dateInput.setGravity(Gravity.CENTER);
        dateInput.setPadding(dp(10),dp(15),dp(10),dp(15));
        dateInput.setBackground(outlined(PANEL2,PURPLE,20));
        root.addView(dateInput,lp(-1,-2,dp(14)));
        dateInput.setOnClickListener(v->showJalaliPicker());

        Button save=button(editing?"✦  ذخیره تغییرات":"＋  افزودن برنامه");
        root.addView(save,lp(-1,dp(60),dp(10)));
        save.setOnClickListener(v->saveForm());
        if(editing){
            TextView cancel=text("لغو و بازگشت",13,MUTED,true);
            cancel.setGravity(Gravity.CENTER);
            root.addView(cancel,lp(-1,dp(40),dp(8)));
            cancel.setOnClickListener(v->{editing=false;editingId=-1;build();});
        }

        TextView listTitle=text("✧  برنامه‌های من  ✧",21,GOLD,true);
        listTitle.setPadding(dp(2),dp(20),dp(2),dp(12));
        root.addView(listTitle);
        list=column();
        root.addView(list);
        render();
        TextView foot=text("♛  با برنامه‌ریزی امروز، فردایت را بساز  •  پارس",12,TEAL,true);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0,dp(24),0,dp(4));
        root.addView(foot);
    }
    private Spinner spinner(String[] items){Spinner s=new Spinner(this);ArrayAdapter<String>a=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,items){@Override public View getView(int p,View c,android.view.ViewGroup parent){TextView v=(TextView)super.getView(p,c,parent);v.setTextColor(WHITE);v.setTextSize(14);v.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);return v;}@Override public View getDropDownView(int p,View c,android.view.ViewGroup parent){TextView v=(TextView)super.getDropDownView(p,c,parent);v.setTextColor(WHITE);v.setBackgroundColor(PANEL);v.setPadding(dp(14),dp(12),dp(14),dp(12));v.setGravity(Gravity.RIGHT);return v;}};a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(a);s.setPadding(dp(8),0,dp(8),0);s.setBackground(outlined(PANEL,GOLD,18));return s;}
    private View stat(String label,String value,int accent){LinearLayout b=column();b.setGravity(Gravity.CENTER);b.setPadding(dp(6),dp(13),dp(6),dp(13));b.setBackground(outlined(PANEL,accent,18));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(4),0,dp(4),0);b.setLayoutParams(p);TextView n=text(value,22,accent,true);n.setGravity(Gravity.CENTER);TextView l=text(label,11,MUTED,false);l.setGravity(Gravity.CENTER);b.addView(n);b.addView(l);return b;}
    private int countDone(){int n=0;for(Task t:tasks)if(t.done)n++;return n;}

    private void showJalaliPicker(){
        LinearLayout box=new LinearLayout(this);box.setPadding(dp(8),dp(12),dp(8),dp(8));box.setGravity(Gravity.CENTER);String[] months={"فروردین","اردیبهشت","خرداد","تیر","مرداد","شهریور","مهر","آبان","آذر","دی","بهمن","اسفند"};
        NumberPicker day=new NumberPicker(this),month=new NumberPicker(this),year=new NumberPicker(this);
        day.setMinValue(1);day.setMaxValue(monthLength(selectedYear,selectedMonth));day.setValue(selectedDay);
        month.setMinValue(1);month.setMaxValue(12);month.setDisplayedValues(months);month.setValue(selectedMonth);
        year.setMinValue(1400);year.setMaxValue(1500);year.setValue(Math.max(1400,Math.min(1500,selectedYear)));
        month.setOnValueChangedListener((p,o,n)->day.setMaxValue(monthLength(year.getValue(),n)));
        year.setOnValueChangedListener((p,o,n)->day.setMaxValue(monthLength(n,month.getValue())));
        box.addView(day,new LinearLayout.LayoutParams(0,dp(150),1));box.addView(month,new LinearLayout.LayoutParams(0,dp(150),1));box.addView(year,new LinearLayout.LayoutParams(0,dp(150),1));
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("انتخاب تاریخ شمسی").setView(box).setNegativeButton("انصراف",null).setPositiveButton("تأیید",(a,b)->{selectedYear=year.getValue();selectedMonth=month.getValue();selectedDay=Math.min(day.getValue(),monthLength(selectedYear,selectedMonth));dateInput.setText("📅  "+jalaliDate(selectedYear,selectedMonth,selectedDay)+"     تغییر تاریخ");}).create();dialog.show();
    }
    private void saveForm(){
        String title=titleInput.getText().toString().trim();if(title.isEmpty()){titleInput.setError("عنوان کار را وارد کن");return;}
        String details=detailsInput.getText().toString().trim(),cat=categoryInput.getSelectedItem().toString(),priority=priorityInput.getSelectedItem().toString();
        if(editing){for(Task t:tasks)if(t.id==editingId){cancelAlarm(t);t.title=title;t.details=details;t.category=cat;t.priority=priority;t.year=selectedYear;t.month=selectedMonth;t.day=selectedDay;schedule(t);break;}}
        else{Task t=new Task(System.currentTimeMillis(),title,details,cat,priority,false,selectedYear,selectedMonth,selectedDay);tasks.add(t);schedule(t);}
        editing=false;editingId=-1;save();((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(titleInput.getWindowToken(),0);build();
    }
    private long alarmTime(Task t){int[] g=toGregorian(t.year,t.month,t.day);Calendar c=Calendar.getInstance();c.clear();c.set(g[0],g[1]-1,g[2],6,0,0);return c.getTimeInMillis();}
    private void schedule(Task t){
        if(t.done)return;long when=alarmTime(t);if(when<System.currentTimeMillis())return;
        AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);
        if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms() && !exactPromptShown){
            exactPromptShown=true;
            new AlertDialog.Builder(this).setTitle("فعال‌سازی یادآوری دقیق")
                .setMessage("برای نمایش اعلان دقیقاً ساعت ۶ صبح، اجازه «هشدارها و یادآوری‌ها» را فعال کن. بدون این اجازه ممکن است اعلان کمی دیرتر نمایش داده شود.")
                .setNegativeButton("فعلاً نه",null)
                .setPositiveButton("رفتن به تنظیمات",(d,w)->{try{startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:"+getPackageName())));}catch(Exception ignored){}})
                .show();
        }
        Intent i=new Intent(this,ReminderReceiver.class);i.setAction("ir.roozyaar.REMINDER."+t.id);i.putExtra("task_id",t.id);i.putExtra("title",t.title);i.putExtra("details",t.details);i.putExtra("category",t.category);
        PendingIntent pi=PendingIntent.getBroadcast(this,(int)(t.id^(t.id>>>32)),i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        try{if(Build.VERSION.SDK_INT>=23)am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi);else am.setExact(AlarmManager.RTC_WAKEUP,when,pi);}
        catch(SecurityException ex){if(Build.VERSION.SDK_INT>=23)am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,when,pi);else am.set(AlarmManager.RTC_WAKEUP,when,pi);}
    }
    private void cancelAlarm(Task t){Intent i=new Intent(this,ReminderReceiver.class);i.setAction("ir.roozyaar.REMINDER."+t.id);PendingIntent pi=PendingIntent.getBroadcast(this,(int)(t.id^(t.id>>>32)),i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);((AlarmManager)getSystemService(ALARM_SERVICE)).cancel(pi);pi.cancel();}
    private void scheduleAll(){for(Task t:tasks)schedule(t);}
    private void render(){
        if(list==null)return;list.removeAllViews();if(tasks.isEmpty()){TextView e=text("هنوز برنامه‌ای ثبت نکرده‌ای. اولین کار مهمت را اضافه کن!",14,MUTED,false);e.setPadding(dp(12),dp(20),dp(12),dp(20));list.addView(e);return;}
        for(int x=tasks.size()-1;x>=0;x--){Task t=tasks.get(x);LinearLayout card=column();card.setPadding(dp(14),dp(13),dp(14),dp(13));card.setBackground(outlined(PANEL,GOLD,18));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.setMargins(0,0,0,dp(10));list.addView(card,cp);
            LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);card.addView(row);CheckBox cb=new CheckBox(this);cb.setButtonTintList(android.content.res.ColorStateList.valueOf(t.done?TEAL:GOLD));cb.setChecked(t.done);row.addView(cb);
            LinearLayout info=column();row.addView(info,new LinearLayout.LayoutParams(0,-2,1));TextView name=text(t.title,16,t.done?MUTED:WHITE,true);if(t.done)name.setPaintFlags(name.getPaintFlags()|android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);info.addView(name);
            int accent=t.priority.equals("فوری")?RED:(t.priority.equals("مهم")?PURPLE:TEAL);
            TextView meta=text(t.category+"  •  "+t.priority+"  •  "+jalaliDate(t.year,t.month,t.day)+"  •  ساعت ۶ صبح",11,accent,true);meta.setPadding(0,dp(5),0,0);info.addView(meta);
            if(!t.details.isEmpty()){TextView detail=text(t.details,13,MUTED,false);detail.setPadding(dp(4),dp(10),dp(4),dp(4));card.addView(detail);}
            LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);card.addView(actions);
            TextView edit=text("ویرایش",12,TEAL,true);edit.setPadding(dp(8),dp(8),dp(8),0);actions.addView(edit);edit.setOnClickListener(v->editTask(t.id));
            TextView del=text("حذف",12,RED,true);del.setPadding(dp(8),dp(8),dp(8),0);actions.addView(del);del.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("این برنامه حذف شود؟").setNegativeButton("انصراف",null).setPositiveButton("حذف",(a,b)->{cancelAlarm(t);tasks.remove(t);save();build();}).show());
            cb.setOnClickListener(v->{t.done=cb.isChecked();if(t.done)cancelAlarm(t);else schedule(t);save();build();});
        }
    }
    private void editTask(long id){for(Task t:tasks)if(t.id==id){editing=true;editingId=id;selectedYear=t.year;selectedMonth=t.month;selectedDay=t.day;build();titleInput.setText(t.title);detailsInput.setText(t.details);setSpinner(categoryInput,t.category);setSpinner(priorityInput,t.priority);return;}}
    private void setSpinner(Spinner s,String value){for(int i=0;i<s.getCount();i++)if(s.getItemAtPosition(i).toString().equals(value)){s.setSelection(i);return;}}
    private void save(){JSONArray a=new JSONArray();for(Task t:tasks){try{JSONObject o=new JSONObject();o.put("id",t.id);o.put("title",t.title);o.put("details",t.details);o.put("category",t.category);o.put("priority",t.priority);o.put("done",t.done);o.put("year",t.year);o.put("month",t.month);o.put("day",t.day);a.put(o);}catch(Exception ignored){}}prefs.edit().putString("tasks",a.toString()).apply();}
    private void load(){try{JSONArray a=new JSONArray(prefs.getString("tasks","[]"));for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);if(o.has("year"))tasks.add(new Task(o.optLong("id",System.currentTimeMillis()+i),o.optString("title"),o.optString("details",o.optString("note","")),o.optString("category","شخصی"),o.optString("priority","عادی"),o.optBoolean("done"),o.optInt("year"),o.optInt("month",1),o.optInt("day",1)));else{long old=o.optLong("reminder",System.currentTimeMillis());Calendar c=Calendar.getInstance();c.setTimeInMillis(old);int[] j=toJalali(c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1,c.get(Calendar.DAY_OF_MONTH));tasks.add(new Task(o.optLong("id",System.currentTimeMillis()+i),o.optString("title"),o.optString("note",""),o.optString("category","شخصی"),"عادی",o.optBoolean("done"),j[0],j[1],j[2]));}}}catch(Exception ignored){}}

    private String jalaliDate(int y,int m,int d){String[] months={"فروردین","اردیبهشت","خرداد","تیر","مرداد","شهریور","مهر","آبان","آذر","دی","بهمن","اسفند"};return fa(d)+" "+months[Math.max(0,Math.min(11,m-1))]+" "+fa(y);}
    private String fa(int n){return String.valueOf(n).replace('0','۰').replace('1','۱').replace('2','۲').replace('3','۳').replace('4','۴').replace('5','۵').replace('6','۶').replace('7','۷').replace('8','۸').replace('9','۹');}
    private int monthLength(int y,int m){if(m<=6)return 31;if(m<=11)return 30;int[] a=toGregorian(y+1,1,1),b=toGregorian(y,1,1);Calendar c=Calendar.getInstance();c.clear();c.set(a[0],a[1]-1,a[2]);long next=c.getTimeInMillis();c.clear();c.set(b[0],b[1]-1,b[2]);return (next-c.getTimeInMillis())/86400000L>365?30:29;}
    private int[] toGregorian(int jy,int jm,int jd){
        jy+=1595;int days=-355668+365*jy+(jy/33)*8+((jy%33+3)/4)+jd+(jm<7?(jm-1)*31:((jm-7)*30+186));
        int gy=400*(days/146097);days%=146097;
        if(days>36524){gy+=100*(--days/36524);days%=36524;if(days>=365)days++;}
        gy+=4*(days/1461);days%=1461;
        if(days>365){gy+=(days-1)/365;days=(days-1)%365;}
        int gd=days+1;boolean leap=(gy%4==0&&gy%100!=0)||gy%400==0;int[] md={0,31,(leap?29:28),31,30,31,30,31,31,30,31,30,31};int gm=1;
        while(gm<=12&&gd>md[gm]){gd-=md[gm];gm++;}return new int[]{gy,gm,gd};
    }
    private int[] toJalali(int gy,int gm,int gd){
        int[] gdm={0,31,((gy%4==0&&gy%100!=0)||gy%400==0)?29:28,31,30,31,30,31,31,30,31,30,31};
        gy-=1600;gm-=1;gd-=1;int gdn=365*gy+(gy+3)/4-(gy+99)/100+(gy+399)/400;
        for(int i=0;i<gm;i++)gdn+=gdm[i+1];gdn+=gd;int jdn=gdn-79;int jnp=jdn/12053;jdn%=12053;
        int jy=979+33*jnp+4*(jdn/1461);jdn%=1461;if(jdn>=366){jy+=(jdn-1)/365;jdn=(jdn-1)%365;}
        int jm,jd;if(jdn<186){jm=1+jdn/31;jd=1+jdn%31;}else{jm=7+(jdn-186)/30;jd=1+(jdn-186)%30;}return new int[]{jy,jm,jd};
    }
}
