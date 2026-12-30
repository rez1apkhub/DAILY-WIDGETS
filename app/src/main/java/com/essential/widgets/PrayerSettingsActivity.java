package com.essential.widgets;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;
import java.time.ZoneId;
import java.time.LocalDate;

public class PrayerSettingsActivity extends Activity {
    static final String[] KEYS={"prayerCity","prayerLat","prayerLon","prayerZone","prayerFajrAngle","prayerIshaAngle","prayerAsrFactor","prayerOffsets","prayerSunriseOffset","prayerHijriOffset"};
    static final String[] DEFAULTS={"Dhaka","23.8103","90.4125","Asia/Dhaka","18","18","2","0,0,0,0,0","0","0"};
    static String[] read(Context c){
        String[] values=DEFAULTS.clone();
        for(int i=0;i<KEYS.length;i++)values[i]=Base.prefs(c).getString(KEYS[i],DEFAULTS[i]);
        return values;
    }
    static int[] times(String[] v,LocalDate date){
        return PrayerSchedule.calculate(date,Double.parseDouble(v[1]),Double.parseDouble(v[2]),ZoneId.of(v[3]),Double.parseDouble(v[4]),Double.parseDouble(v[5]),Integer.parseInt(v[6]),PrayerSchedule.offsets(v[7]));
    }
    static PrayerTable table(String[] v,java.time.ZonedDateTime now){
        LocalDate day=now.toLocalDate();
        int sunrise=PrayerSchedule.sunrise(day,Double.parseDouble(v[1]),Double.parseDouble(v[2]),now.getZone(),Integer.parseInt(v[8]));
        return PrayerTable.build(now,times(v,day),sunrise,times(v,day.minusDays(1)),times(v,day.plusDays(1)));
    }
    @Override protected void onResume(){super.onResume();Base.refresh(this,PrayerTimesWidget.class);}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        ScrollView scroll=new ScrollView(this);scroll.setFitsSystemWindows(true);
        scroll.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff0b1c2f,0xff17303b,0xff151d32}));
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(12),dp(18),dp(24));scroll.addView(root);setContentView(scroll);
        TextView title=new TextView(this);title.setText("Namaz time settings");title.setTextSize(23);title.setTextColor(0xff2bff7e);root.addView(title);
        TextView intro=new TextView(this);intro.setText("Offline calculated times. Dhaka is the default preset; enter your city coordinates, time zone and local method. Verify the result with your mosque. High-latitude twilight may be unavailable. Isha ends at the following Fajr in the selected default convention; verify locally. The widget countdown uses hours:minutes:seconds.");intro.setTextColor(Color.WHITE);intro.setPadding(0,dp(8),0,dp(10));root.addView(intro);
        String[] labels={"City label","Latitude (decimal degrees)","Longitude (decimal degrees)","Time zone (e.g. Asia/Dhaka)","Fajr twilight angle (10–22°)","Isha twilight angle (10–22°)","Asr shadow factor (2 Hanafi / 1 standard)","Minute offsets: Fajr,Dhuhr,Asr,Maghrib,Isha","Sunrise correction (minutes, -60 to 60)","Hijri date correction (days, -2 to 2)"};
        String[] current=read(this);EditText[] fields=new EditText[KEYS.length];
        for(int i=0;i<fields.length;i++){
            TextView l=new TextView(this);l.setText(labels[i]);l.setTextColor(0xffd4f7ff);l.setPadding(0,dp(8),0,0);root.addView(l);
            EditText field=new EditText(this);field.setTextColor(Color.WHITE);field.setSingleLine(true);
            if(i==8||i==9)field.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_SIGNED);
            else if(i==1||i==2||i==4||i==5)field.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_SIGNED|InputType.TYPE_NUMBER_FLAG_DECIMAL);
            else if(i==6)field.setInputType(InputType.TYPE_CLASS_NUMBER);
            field.setText(current[i]);fields[i]=field;root.addView(field,new LinearLayout.LayoutParams(-1,-2));
        }
        TextView preview=new TextView(this);preview.setTextColor(0xff91ffc5);preview.setPadding(0,dp(12),0,dp(12));root.addView(preview);
        View.OnClickListener save=v->{
            String[] updated=new String[KEYS.length];
            for(int i=0;i<updated.length;i++)updated[i]=fields[i].getText().toString().trim();
            try{
                if(updated[0].isEmpty()||updated[0].length()>50)throw new IllegalArgumentException();
                java.time.ZonedDateTime now=java.time.ZonedDateTime.now(ZoneId.of(updated[3]));
                PrayerTable table=table(updated,now);
                PrayerTable.hijri(now.toLocalDate(),Integer.parseInt(updated[9]));
                StringBuilder display=new StringBuilder();
                for(int i=0;i<5;i++)display.append(PrayerTable.NAMES[i]).append("  ").append(PrayerTable.time(table.rows[i].start,now.getZone())).append(" – ").append(PrayerTable.time(table.rows[i].end,now.getZone())).append(i==4?"":"\n");
                preview.setText(display.toString());
                android.content.SharedPreferences.Editor e=Base.prefs(this).edit();
                for(int i=0;i<KEYS.length;i++)e.putString(KEYS[i],updated[i]);
                e.apply();Base.refresh(this,PrayerTimesWidget.class);Base.refresh(this,Extra.CalendarCard.class);LifeWidgets.update(this);
                Toast.makeText(this,"Prayer times saved",Toast.LENGTH_SHORT).show();
            }catch(Exception ex){preview.setText("Check coordinates, time zone, angles and offsets. Times may be unavailable at high latitudes.");}
        };
        Button apply=new Button(this);apply.setText("Save & calculate");apply.setOnClickListener(save);root.addView(apply);
        Button dhaka=new Button(this);dhaka.setText("Reset fields to Dhaka preset");dhaka.setOnClickListener(v->{for(int i=0;i<fields.length;i++)fields[i].setText(DEFAULTS[i]);});root.addView(dhaka);
        if(android.os.Build.VERSION.SDK_INT>=31){
            Button alarms=new Button(this);alarms.setText("Allow precise prayer boundary updates");
            alarms.setOnClickListener(v->{
                android.app.AlarmManager am=(android.app.AlarmManager)getSystemService(Context.ALARM_SERVICE);
                if(am!=null&&am.canScheduleExactAlarms()){Base.refresh(this,PrayerTimesWidget.class);Toast.makeText(this,"Precise updates allowed",Toast.LENGTH_SHORT).show();return;}
                try{startActivity(new android.content.Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,android.net.Uri.parse("package:"+getPackageName())));}
                catch(Exception ex){Toast.makeText(this,"Open system alarm access from Settings",Toast.LENGTH_LONG).show();}
            });root.addView(alarms);
        }
        Button back=new Button(this);back.setText("Back");back.setOnClickListener(v->finish());root.addView(back);
    }
}
