package com.essential.widgets;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.*;
import java.util.Map;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

/** Add widgets, manage tasks and notes, choose the city, transparency and accent color. */
public class MainActivity extends Activity {
    private LinearLayout page;
    private LinearLayout taskList;
    private EditText note;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(20), dp(20), dp(32));
        ScrollView scroll = new ScrollView(this);
        scroll.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF2A0E45, 0xFF0B0F24, 0xFF06303A}));
        scroll.setFitsSystemWindows(true);
        scroll.addView(page);
        setContentView(scroll);

        title("DAILY WIDGETS", 28);
        title("Personalize", 18);
        LinearLayout row1=new LinearLayout(this);row1.setOrientation(0);page.addView(row1);
        homeTile(row1,"◈","Liquid Glass Studio",0,v->startActivity(new Intent(this,StudioActivity.class)));
        homeTile(row1,"▦","Widget Gallery",5,v->showGallery());
        LinearLayout row2=new LinearLayout(this);row2.setOrientation(0);page.addView(row2);
        homeTile(row2,"⚙","Content & preferences",4,v->showContent());
        homeTile(row2,"↻","Backup / Restore",2,v->backupMenu());
        button("New widget settings", v->startActivity(LifeWidgets.config(this,"directory",-1)));
        footer("Developed by Md. Rezwanul Islam");
        title("Notes & tasks", 18);
        title("To-do", 18);
        final EditText task = field("New task", "");
        button("Add task", v -> {
            String text = task.getText().toString().trim();
            if (text.isEmpty()) return;
            Tasks.add(this, text);
            task.setText("");
            showTasks();
        });
        taskList = new LinearLayout(this);
        taskList.setOrientation(LinearLayout.VERTICAL);
        page.addView(taskList);

        title("Note", 18);
        note = field("Write a note", Base.prefs(this).getString("note", ""));
        button("Save note", v -> {
            saveNote();
            toast("Saved");
        });

        title("Weather city", 18);
        final EditText city = field("City name", Base.prefs(this).getString("city", "Dhaka"));
        button("Save city", v -> {
            String name = city.getText().toString().trim();
            if (name.isEmpty()) return;
            Base.prefs(this).edit().putString("city", name)
                    .remove("temp").remove("range").remove("condition").remove("forecast").apply();
            Base.refresh(this, WeatherWidget.class);
            new Thread(() -> WeatherWidget.fetch(getApplicationContext())).start();
            toast("Saved");
        });
        title("Weather data by Open-Meteo.com", 12);

    }

    private void pin(Class<?> type){
        AppWidgetManager m=getSystemService(AppWidgetManager.class);
        if(m.isRequestPinAppWidgetSupported()){
            if(!m.requestPinAppWidget(new ComponentName(this,type),null,null))toast("Launcher declined the request");
        }else toast("Long press the home screen, then choose Widgets");
    }
    private void showGallery(){startActivity(new Intent(this,GalleryActivity.class));}
    private void homeTile(LinearLayout row,String icon,String label,int material,View.OnClickListener click){
        android.widget.FrameLayout tile=new android.widget.FrameLayout(this);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(92),1);p.setMargins(dp(2),dp(3),dp(2),dp(3));row.addView(tile,p);
        android.widget.ImageView bg=new android.widget.ImageView(this);bg.setScaleType(android.widget.ImageView.ScaleType.FIT_XY);bg.setImageBitmap(Glass.render(this,160,92,material,82,24,81,55,0));bg.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);tile.addView(bg,new android.widget.FrameLayout.LayoutParams(-1,-1));
        LinearLayout content=new LinearLayout(this);content.setOrientation(1);content.setGravity(Gravity.CENTER);content.setPadding(dp(8),dp(4),dp(8),dp(4));tile.addView(content,new android.widget.FrameLayout.LayoutParams(-1,-1));
        TextView symbol=new TextView(this);symbol.setText(icon);symbol.setTextSize(25);symbol.setTextColor(0xffa4ffee);symbol.setGravity(Gravity.CENTER);symbol.setShadowLayer(dp(4),0,0,0xaa58ffe0);content.addView(symbol);
        TextView text=new TextView(this);text.setText(label);text.setTextSize(13);text.setTextColor(0xffffffff);text.setTypeface(Typeface.DEFAULT_BOLD);text.setGravity(Gravity.CENTER);text.setMaxLines(2);content.addView(text);
        tile.setContentDescription(label);tile.setFocusable(true);tile.setOnClickListener(click);
    }
    private void showContent(){
        String[] labels={"Countdown event","Islamic prayer times (manual)","Daily inspiration","Budget / spending","World clock zone","Photo frame","Optional music access","Weather forecast","Namaz times (automatic)"};
        new AlertDialog.Builder(this).setTitle("Widget content").setItems(labels,(d,i)->{
            if(i==0)editFields("Countdown",new String[]{"Event name","Target date (YYYY-MM-DD)"},new String[]{"eventName","eventDate"},new String[]{"My event",""});
            else if(i==1)editFields("Prayer schedule",new String[]{"Verified local prayer schedule (manual)"},new String[]{"prayerTimes"},new String[]{""});
            else if(i==2)editFields("Daily inspiration",new String[]{"Your quote"},new String[]{"quote"},new String[]{""});
            else if(i==3)editFields("Budget",new String[]{"Currency","Spent","Budget"},new String[]{"currency","expense","budget"},new String[]{"৳","0","0"});
            else if(i==4)editFields("World clock",new String[]{"Time zone (e.g. Asia/Dhaka, Europe/London)"},new String[]{"worldZone"},new String[]{"Asia/Dhaka"});
            else if(i==6){new AlertDialog.Builder(this).setTitle("Music controls").setMessage("Android requires notification access to discover active media sessions. Daily Widgets does not read or save notification text. You may skip this and use music shortcuts instead.").setNegativeButton("Cancel",null).setPositiveButton("Open settings",(a,b)->startActivity(new Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))).show();}
            else if(i==7){showForecast();}
            else if(i==8){startActivity(new Intent(this,PrayerSettingsActivity.class));}
            else {Intent in=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(in,101);}
        }).setNegativeButton("Close",null).show();
    }
    private void showForecast(){
        String summary=Base.prefs(this).getString("forecast","No cached forecast. Refresh with internet access.");
        new AlertDialog.Builder(this).setTitle(Base.prefs(this).getString("city","Dhaka")+" weather").setMessage(summary)
            .setNegativeButton("Close",null).setPositiveButton("Refresh",(d,w)->{toast("Refreshing weather…");new Thread(()->{WeatherWidget.fetch(getApplicationContext());runOnUiThread(()->{if(!isFinishing())showForecast();});}).start();}).show();
    }
    private void editFields(String name,String[] labels,String[] keys,String[] defaults){
        LinearLayout fields=new LinearLayout(this);fields.setOrientation(1);fields.setPadding(dp(16),dp(8),dp(16),dp(8));
        EditText[] values=new EditText[keys.length];
        for(int i=0;i<keys.length;i++){TextView label=new TextView(this);label.setText(labels[i]);fields.addView(label);values[i]=new EditText(this);values[i].setText(Base.prefs(this).getString(keys[i],defaults[i]));fields.addView(values[i]);}
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(name).setView(fields).setNegativeButton("Cancel",null).setPositiveButton("Save",null).create();
        dialog.setOnShowListener(x->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            android.content.SharedPreferences.Editor e=Base.prefs(this).edit();
            try{
                for(int i=0;i<keys.length;i++){String value=values[i].getText().toString().trim();
                    if(keys[i].equals("eventDate"))java.time.LocalDate.parse(value);
                    if(keys[i].equals("worldZone"))java.time.ZoneId.of(value);
                    if(keys[i].equals("expense")||keys[i].equals("budget")){java.math.BigDecimal amount=new java.math.BigDecimal(value);if(amount.signum()<0)throw new IllegalArgumentException();value=amount.stripTrailingZeros().toPlainString();}
                    if(value.length()>1000)throw new IllegalArgumentException();e.putString(keys[i],value);}
                e.apply();Base.refreshAll(this);dialog.dismiss();toast("Saved");
            }catch(Exception ex){toast("Check date, time zone, amount or text length");}
        }));dialog.show();
    }
    private void backupMenu(){
        new AlertDialog.Builder(this).setTitle("Local data backup").setItems(new String[]{"Export settings and text data","Restore settings and text data"},(d,i)->{
            Intent in=new Intent(i==0?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT).setType("application/json").addCategory(Intent.CATEGORY_OPENABLE);
            if(i==0)in.putExtra(Intent.EXTRA_TITLE,"DailyWidgets-backup.json");startActivityForResult(in,i==0?102:103);
        }).setNegativeButton("Cancel",null).show();
    }
    private boolean allowedBackup(String key){if(key.startsWith("life."))return java.util.Arrays.asList("life.shiftName","life.shiftStart","life.shiftEnd","life.reminders","life.birthdays","life.bills","life.focusWorkMin","life.focusBreakMin","life.habitName0","life.habitName1","life.habitName2","life.stepsGoal","life.rateBase","life.rateAmount").contains(key)||key.matches("life\\.habit\\.[0-2]\\.\\d{4}-\\d{2}-\\d{2}");return java.util.Arrays.asList("theme","opacity","glassStyle","radius","thickness","shadow","gloss","fontSize","textColor","tint","tasks","note","city","eventName","eventDate","prayerTimes","prayerCity","prayerLat","prayerLon","prayerZone","prayerFajrAngle","prayerIshaAngle","prayerAsrFactor","prayerOffsets","prayerSunriseOffset","prayerHijriOffset","quote","currency","expense","budget","worldZone","tasbih","water","waterDay").contains(key);}
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);if(result!=RESULT_OK||data==null||data.getData()==null)return;
        try{
            if(request==101){
                BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
                try(InputStream in=getContentResolver().openInputStream(data.getData())){BitmapFactory.decodeStream(in,null,o);}
                if(o.outWidth<1||o.outHeight<1)throw new IOException("Image");
                o.inSampleSize=1;while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>640)o.inSampleSize*=2;o.inJustDecodeBounds=false;
                Bitmap b;try(InputStream in=getContentResolver().openInputStream(data.getData())){b=BitmapFactory.decodeStream(in,null,o);}
                if(b==null)throw new IOException("Image");
                try(OutputStream out=new FileOutputStream(new File(getFilesDir(),"widget-photo.jpg"))){if(!b.compress(Bitmap.CompressFormat.JPEG,90,out))throw new IOException("Image");}b.recycle();Base.refreshAll(this);toast("Photo saved");
            }else if(request==102){
                JSONObject obj=new JSONObject();obj.put("format",1);
                for(Map.Entry<String,?> entry:Base.prefs(this).getAll().entrySet())if(allowedBackup(entry.getKey()))obj.put(entry.getKey(),entry.getValue());
                try(OutputStream out=getContentResolver().openOutputStream(data.getData())){out.write(obj.toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}toast("Backup saved");
            }else if(request==103){
                String json;try(InputStream in=getContentResolver().openInputStream(data.getData());ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){if(out.size()+n>500000)throw new IOException("Too large");out.write(buf,0,n);}json=out.toString("UTF-8");}
                JSONObject obj=new JSONObject(json);if(obj.optInt("format")!=1)throw new IOException("Format");
                new AlertDialog.Builder(this).setTitle("Restore backup?").setMessage("This replaces backed-up settings and text data. Photos, widget positions, contact details, QR contents and live tracking are not included.").setNegativeButton("Cancel",null).setPositiveButton("Restore",(d,w)->{
                    android.content.SharedPreferences.Editor e=Base.prefs(this).edit();
                    for(java.util.Iterator<String> keys=obj.keys();keys.hasNext();){String key=keys.next();if(!allowedBackup(key))continue;Object val=obj.opt(key);
                        boolean integer=java.util.Arrays.asList("theme","opacity","glassStyle","radius","thickness","shadow","gloss","fontSize","textColor","tint","tasbih","water").contains(key);
                        if(integer&&val instanceof Number)e.putInt(key,((Number)val).intValue());else if(!integer&&val instanceof String)e.putString(key,(String)val);}
                    e.remove("temp").remove("condition").remove("range").remove("forecast").apply();note.setText(Base.prefs(this).getString("note",""));showTasks();Base.refreshAll(this);LifeData.schedule(this);toast("Restored");
                }).show();
            }
        }catch(Exception e){toast("Unable to read or save file");}
    }

    /** Small credit line with a different glowing color on each word. */
    private void footer(String text) {
        SpannableString colored = new SpannableString(text);
        int[] palette = {0xFF2BFF7E, 0xFF22F0FF, 0xFFFF4FD8, 0xFFFFE61F, 0xFFFF9F2E};
        int start = 0;
        int i = 0;
        for (String word : text.split(" ")) {
            colored.setSpan(new ForegroundColorSpan(palette[i++ % palette.length]),
                    start, start + word.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            start += word.length() + 1;
        }
        TextView t = new TextView(this);
        t.setText(colored);
        t.setTextSize(13);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER);
        t.setShadowLayer(8, 0, 0, 0xAAFFFFFF);
        t.setPadding(0, dp(28), 0, dp(8));
        page.addView(t);
    }

    @Override
    protected void onResume() {
        super.onResume();
        showTasks();
        Base.refreshAll(this);
    }

    @Override
    protected void onPause() {
        if(note!=null)saveNote();
        super.onPause();
    }

    private void saveNote() {
        Base.prefs(this).edit().putString("note", note.getText().toString().trim()).apply();
        Base.refresh(this, TodoWidget.class);
        Base.refresh(this,Extra.NoteCard.class);
    }

    private void showTasks() {
        taskList.removeAllViews();
        JSONArray list = Tasks.all(this);
        for (int i = 0; i < list.length(); i++) {
            final int index = i;
            JSONObject t = list.optJSONObject(i);
            if(t==null)continue;
            LinearLayout row = new LinearLayout(this);
            TextView text = new TextView(this);
            text.setText((t.optBoolean("done") ? "☑  " : "☐  ") + t.optString("text"));
            text.setTextColor(0xFFFFFFFF);
            text.setTextSize(16);
            text.setMinHeight(dp(48));
            text.setPadding(0, dp(12), 0, dp(12));
            text.setOnClickListener(v -> {
                Tasks.toggle(this, index);
                showTasks();
            });
            row.addView(text, new LinearLayout.LayoutParams(0, -2, 1));
            Button delete = new Button(this);
            delete.setText("Delete");
            delete.setOnClickListener(v -> {
                Tasks.remove(this, index);
                showTasks();
            });
            row.addView(delete);
            taskList.addView(row);
        }
    }

    private void addWidgetButton(String name, Class<?> type) {
        button("Add: " + name, v -> {
            AppWidgetManager m = getSystemService(AppWidgetManager.class);
            if (m.isRequestPinAppWidgetSupported()) {
                m.requestPinAppWidget(new ComponentName(this, type), null, null);
            } else {
                toast("Long press the home screen, then choose Widgets");
            }
        });
    }

    private void title(String text, int size) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(Base.accent(this));
        t.setPadding(0, dp(16), 0, dp(8));
        page.addView(t);
    }

    private EditText field(String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setTextColor(0xFFFFFFFF);
        e.setHintTextColor(0xFFB8C0D8);
        page.addView(e);
        return e;
    }

    private void button(String text, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(0xFFFFFFFF);
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0x99FF2FD6, 0x9925D9FF, 0x997B4DFF});
        shape.setStroke(dp(1), 0xB3E8FBFF);
        shape.setCornerRadius(dp(24));
        b.setBackground(shape);
        b.setOnClickListener(action);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(48));
        p.topMargin = dp(8);
        page.addView(b, p);
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
