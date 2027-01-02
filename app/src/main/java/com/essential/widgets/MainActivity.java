package com.essential.widgets;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.GradientDrawable;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Space;
import android.view.inputmethod.EditorInfo;
import android.content.res.Configuration;
import android.view.WindowManager;
import android.graphics.BitmapFactory;
import java.io.*;
import java.util.Map;
import android.graphics.Typeface;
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
    private EditText newTask;
    static final String OPEN_TASKS="com.essential.widgets.OPEN_TASKS";
    private EditText note;
    private boolean dashboard=true;
    private static final int CYAN=0xff30d7ff,PINK=0xffff76cc,PURPLE=0xffb594ff,GOLD=0xffffc85f,GREEN=0xff39f5ae,BLUE=0xff6cafff;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if(!routeTasks(getIntent()))showDashboard();
    }
    @Override protected void onNewIntent(Intent intent){
        super.onNewIntent(intent);
        setIntent(intent);
        routeTasks(intent);
    }
    private boolean routeTasks(Intent intent){
        if(intent==null||!OPEN_TASKS.equals(intent.getAction()))return false;
        showNotes();
        if(intent.getBooleanExtra("focusNewTask",false)&&newTask!=null){
            newTask.requestFocus();
            newTask.post(()->{
                if(newTask!=null&&newTask.hasFocus())
                    ((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
                        .showSoftInput(newTask,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
            });
        }
        return true;
    }
    private void showNotes(){
        if(note!=null)saveNote();
        dashboard=false;
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(20), dp(20), dp(32));
        ScrollView scroll = new ScrollView(this);
        scroll.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF2A0E45, 0xFF0B0F24, 0xFF06303A}));
        scroll.setFitsSystemWindows(true);
        scroll.addView(page);
        setContentView(scroll);

        button("‹  Back to DAILY WIDGETS",v->showDashboard());
        title("PRODUCTIVITY",24);
        title("Notes & tasks", 18);
        title("To-do", 18);
        final EditText task = field("New task", "");
        newTask=task;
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
        showTasks();
    }

    // Responsive eight-tile home page inspired by the supplied IPV Product Info layout.
    private void showDashboard(){
        if(note!=null){saveNote();note=null;}taskList=null;newTask=null;dashboard=true;
        FrameLayout canvas=new FrameLayout(this);canvas.setFitsSystemWindows(true);
        canvas.setBackgroundColor(0xff060f20);
        View backdrop=new View(this){
            final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onDraw(Canvas c){
                float w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
                paint.setShader(new LinearGradient(0,0,w,h,new int[]{0xff081426,0xff10273a,0xff090c24},null,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,paint);paint.setShader(null);
                paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(1));paint.setColor(0x244adfff);
                for(int k=0;k<6;k++)c.drawCircle(w*.03f,h*.13f,dp(32+k*24),paint);
                paint.setColor(0x247cafff);for(int k=0;k<5;k++)c.drawCircle(w*.93f,h*.88f,dp(28+k*26),paint);
                paint.setStrokeWidth(dp(1));paint.setColor(0x1862e5ff);
                for(int i=0;i<7;i++){float y=h*(i+1)/8;float x=(i%2==0?.15f:.72f)*w;c.drawLine(0,y,x,y,paint);c.drawLine(x,y,x+dp(29),y-dp(29),paint);c.drawLine(x+dp(29),y-dp(29),w,y-dp(29),paint);}
                paint.setStyle(Paint.Style.FILL);
            }
        };canvas.addView(backdrop,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(10),dp(8),dp(10),dp(8));canvas.addView(root,new FrameLayout.LayoutParams(-1,-1));setContentView(canvas);

        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);root.addView(header,new LinearLayout.LayoutParams(-1,dp(78)));
        FrameLayout logo=new FrameLayout(this);logo.setBackground(glassBox(CYAN,24));header.addView(logo,new LinearLayout.LayoutParams(dp(70),dp(70)));
        ImageView icon=new ImageView(this);icon.setImageResource(getApplicationInfo().icon);icon.setScaleType(ImageView.ScaleType.FIT_CENTER);FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(-1,-1);ip.setMargins(dp(5),dp(5),dp(5),dp(5));logo.addView(icon,ip);
        LinearLayout name=new LinearLayout(this);name.setOrientation(1);name.setGravity(Gravity.CENTER);LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(0,-1,1);np.setMargins(dp(6),0,dp(6),0);header.addView(name,np);
        TextView appName=text("DAILY",19,Color.WHITE,true);appName.setGravity(Gravity.CENTER);name.addView(appName);
        TextView appName2=text("WIDGETS",19,0xffd8f7ff,true);appName2.setGravity(Gravity.CENTER);name.addView(appName2);
        TextView version=text("V"+GalleryActivity.version(this),10,0xff96cfdb,false);version.setGravity(Gravity.CENTER);name.addView(version);
        TextView credit=text("Developed by\nMd. Rezwanul\nIslam",12,GREEN,true);credit.setGravity(Gravity.CENTER);credit.setShadowLayer(dp(5),0,0,0xff14ff8a);credit.setBackground(glassBox(GREEN,23));header.addView(credit,new LinearLayout.LayoutParams(dp(112),dp(70)));
        TextView section=text("WIDGET CONTROL CENTER",14,Color.WHITE,true);section.setGravity(Gravity.CENTER);section.setBackground(glassBox(PURPLE,22));LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,dp(32));sp.setMargins(0,dp(5),0,dp(5));root.addView(section,sp);

        LinearLayout searchBar=new LinearLayout(this);searchBar.setGravity(Gravity.CENTER_VERTICAL);searchBar.setBackground(glassBox(CYAN,26));LinearLayout.LayoutParams sr=new LinearLayout.LayoutParams(-1,dp(44));sr.setMargins(0,0,0,dp(6));root.addView(searchBar,sr);root.setFocusableInTouchMode(true);root.requestFocus();
        TextView lens=text("⌕",25,0xffa9efff,true);lens.setGravity(Gravity.CENTER);searchBar.addView(lens,new LinearLayout.LayoutParams(dp(42),-1));
        EditText search=new EditText(this);search.setTextColor(Color.WHITE);search.setHintTextColor(0xffd0e8f4);search.setHint("Search widgets");search.setTextSize(15);search.setSingleLine(true);search.setBackgroundColor(Color.TRANSPARENT);search.setPadding(0,0,0,0);search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);searchBar.addView(search,new LinearLayout.LayoutParams(0,-1,1));
        Runnable doSearch=()->{Intent i=new Intent(this,GalleryActivity.class).putExtra("search",search.getText().toString().trim());startActivity(i);};
        TextView go=text("Go",13,CYAN,true);go.setGravity(Gravity.CENTER);go.setOnClickListener(v->doSearch.run());searchBar.addView(go,new LinearLayout.LayoutParams(dp(44),-1));
        search.setOnEditorActionListener((v,id,event)->{if(id==EditorInfo.IME_ACTION_SEARCH){doSearch.run();return true;}return false;});lens.setOnClickListener(v->doSearch.run());

        LinearLayout grid=new LinearLayout(this);grid.setOrientation(1);
        boolean compact=getResources().getConfiguration().screenHeightDp<570;
        if(compact){ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.addView(grid,new ScrollView.LayoutParams(-1,-2));root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));}
        else root.addView(grid,new LinearLayout.LayoutParams(-1,0,1));
        String[] icons={"🧩","🔒","⏰","🗓","📝","🕌","🛠","💎"};
        String[] labels={"Widget\nGallery","One Touch\nScreen Lock","Smart Alarm\n& Timer","Calendar\n& Holidays","Productivity","Islamic\nWidgets","Smart\nUtilities","Widget Theme\nStudio"};
        int[] colors={CYAN,GREEN,GOLD,PURPLE,PINK,BLUE,0xff8bdd69,0xffd59bff};
        Runnable[] actions={this::showGallery,()->openLife("lock"),this::alarmMenu,this::calendarMenu,this::productivityMenu,this::islamicMenu,this::utilityMenu,()->startActivity(new Intent(this,StudioActivity.class))};
        for(int r=0;r<4;r++){
            LinearLayout row=new LinearLayout(this);grid.addView(row,new LinearLayout.LayoutParams(-1,compact?dp(105):0,compact?0:1));
            for(int j=0;j<2;j++){int i=r*2+j;Runnable action=actions[i];dashboardTile(row,icons[i],labels[i],colors[i],action);}
        }
        LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(nav,new LinearLayout.LayoutParams(-1,dp(56)));
        String[] navIcon={"⌂","▦","⚡","⚙"},navName={"Home","Widgets","Tools","Settings"};
        int[] navColor={CYAN,BLUE,GOLD,PURPLE};
        Runnable[] navAction={()->{},this::showGallery,this::utilityMenu,this::settingsMenu};
        for(int i=0;i<4;i++){
            final Runnable action=navAction[i];TextView tab=text(navIcon[i]+"\n"+navName[i],12,Color.WHITE,true);
            tab.setGravity(Gravity.CENTER);tab.setBackground(glassBox(navColor[i],20));tab.setShadowLayer(dp(2),0,0,navColor[i]);
            LinearLayout.LayoutParams t=new LinearLayout.LayoutParams(0,-1,1);t.setMargins(dp(2),dp(4),dp(2),0);nav.addView(tab,t);tab.setOnClickListener(v->action.run());tab.setContentDescription(navName[i]);
        }
    }
    private TextView text(String value,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);return t;}
    private GradientDrawable gradient(int[] colors,int stroke,int width,int radius){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,colors);d.setCornerRadius(dp(radius));d.setStroke(Math.max(1,dp(width)),stroke);return d;}
    private Drawable glassBox(int tint,int radius){
        int dark=0xff112136,light=0xff263a50,soft=(tint&0x00ffffff)|0x55000000;
        int r=Color.red(tint),g=Color.green(tint),b=Color.blue(tint);
        int col1=Color.rgb((r+3*Color.red(light))/4,(g+3*Color.green(light))/4,(b+3*Color.blue(light))/4);
        int col2=Color.rgb((r+7*Color.red(dark))/8,(g+7*Color.green(dark))/8,(b+7*Color.blue(dark))/8);
        GradientDrawable outer=gradient(new int[]{0x5526a8dc,0x22070824},soft,2,radius);
        GradientDrawable inner=gradient(new int[]{col1,col2,0xff122c39},tint,1,Math.max(5,radius-3));
        LayerDrawable layers=new LayerDrawable(new Drawable[]{outer,inner});layers.setLayerInset(1,dp(3),dp(3),dp(3),dp(3));return layers;
    }
    private void dashboardTile(LinearLayout row,String symbol,String label,int tint,Runnable action){
        LinearLayout tile=new LinearLayout(this);tile.setOrientation(0);tile.setGravity(Gravity.CENTER_VERTICAL);tile.setPadding(dp(9),dp(5),dp(8),dp(5));tile.setBackground(glassBox(tint,24));tile.setElevation(dp(2));
        LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,-1,1);tp.setMargins(dp(2),dp(2),dp(2),dp(3));row.addView(tile,tp);
        TextView icon=text(symbol,31,tint,true);icon.setGravity(Gravity.CENTER);icon.setShadowLayer(dp(5),0,0,tint);icon.setIncludeFontPadding(false);tile.addView(icon,new LinearLayout.LayoutParams(dp(47),-1));
        TextView caption=text(label,14,Color.WHITE,true);caption.setGravity(Gravity.CENTER_VERTICAL);caption.setMaxLines(3);caption.setShadowLayer(dp(2),0,1,0xff060e18);
        tile.addView(caption,new LinearLayout.LayoutParams(0,-1,1));tile.setFocusable(true);tile.setContentDescription(label.replace('\n',' '));tile.setOnClickListener(v->action.run());
    }
    private void openLife(String key){startActivity(LifeWidgets.config(this,key,-1));}
    private void choices(String title,String[] labels,Runnable[] actions){new AlertDialog.Builder(this).setTitle(title).setItems(labels,(d,i)->actions[i].run()).setNegativeButton("Close",null).show();}
    private void alarmMenu(){choices("Smart Alarm & Timer",new String[]{"Smart Alarm settings","Add Smart Alarm widget","Open phone Clock","Quick Timer","Live Stopwatch"},new Runnable[]{()->openLife("alarm"),()->GalleryActivity.requestPin(this,LifeWidgets.AlarmCard.class),()->AlarmEngine.openClock(this),()->openLife("timer"),()->openLife("stopwatch")});}
    private void calendarMenu(){choices("Calendar & holidays",new String[]{"Add Clock & Week widget","Add Calendar widget","Add Bangladesh Holiday widget","Birthday & Anniversary","Day Progress"},new Runnable[]{()->GalleryActivity.requestPin(this,ClockWidget.class),()->GalleryActivity.requestPin(this,Extra.CalendarCard.class),()->GalleryActivity.requestPin(this,HolidayWidget.class),()->openLife("birthdays"),()->openLife("progress")});}
    private void productivityMenu(){choices("Productivity",new String[]{"To-do & Sticky notes","Daily Agenda","Smart Reminders","Office Duty / Shift","Focus Timer","Habit Tracker","Bill Tracker"},new Runnable[]{this::showNotes,()->openLife("agenda"),()->openLife("reminders"),()->openLife("shift"),()->openLife("focus"),()->openLife("habit"),()->openLife("bills")});}
    private void islamicMenu(){choices("Islamic widgets",new String[]{"Namaz settings","Ramadan Sehri & Iftar","Qibla Direction","Daily Quran & Hadith","Sunrise & Sunset"},new Runnable[]{()->startActivity(new Intent(this,PrayerSettingsActivity.class)),()->openLife("ramadan"),()->openLife("qibla"),()->openLife("faith"),()->openLife("sun")});}
    private void utilityMenu(){choices("Smart utilities",new String[]{"Quick Timer","Live Stopwatch","Day Progress","Saved Alarm","Quick Contacts","Data Usage","Daily Steps","QR Code","Currency Converter","Smart Widget Composer","All widget settings"},new Runnable[]{()->openLife("timer"),()->openLife("stopwatch"),()->openLife("progress"),()->openLife("alarm"),()->openLife("contacts"),()->openLife("usage"),()->openLife("steps"),()->openLife("qr"),()->openLife("currency"),()->openLife("composer"),()->openLife("directory")});}
    private void settingsMenu(){choices("Settings",new String[]{"Screen Lock settings","Widget content & preferences","Widget Theme Studio","Notes, tasks & weather city","Backup / Restore","Check Android widget availability"},new Runnable[]{()->openLife("lock"),this::showContent,()->startActivity(new Intent(this,StudioActivity.class)),this::showNotes,this::backupMenu,()->GalleryActivity.showReport(this)});}
    @Override public void onBackPressed(){if(!dashboard)showDashboard();else super.onBackPressed();}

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
    private boolean allowedBackup(String key){if(key.matches("life\\.smartAlarm\\.[0-4]\\.(time|repeat|label|vibrate|gradual|volume|snoozeMin)"))return true;if(key.startsWith("life."))return java.util.Arrays.asList("life.shiftName","life.shiftStart","life.shiftEnd","life.reminders","life.birthdays","life.bills","life.focusWorkMin","life.focusBreakMin","life.habitName0","life.habitName1","life.habitName2","life.stepsGoal","life.rateBase","life.rateAmount").contains(key)||key.matches("life\\.habit\\.[0-2]\\.\\d{4}-\\d{2}-\\d{2}");return java.util.Arrays.asList("theme","opacity","glassStyle","radius","thickness","shadow","gloss","fontSize","textColor","tint","tasks","note","city","eventName","eventDate","prayerTimes","prayerCity","prayerLat","prayerLon","prayerZone","prayerFajrAngle","prayerIshaAngle","prayerAsrFactor","prayerOffsets","prayerSunriseOffset","prayerHijriOffset","quote","currency","expense","budget","worldZone","tasbih","water","waterDay").contains(key);}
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
                    e.remove("temp").remove("condition").remove("range").remove("forecast").apply();if(note!=null)note.setText(Base.prefs(this).getString("note",""));showTasks();AlarmEngine.reschedule(this,Intent.ACTION_MY_PACKAGE_REPLACED);Base.refreshAll(this);LifeData.schedule(this);toast("Restored");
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
        if(taskList==null)return;
        taskList.removeAllViews();
        TaskListModel model=Tasks.snapshot(this);
        showTaskGroup(model.group(false),false);
        showTaskGroup(model.group(true),true);
    }

    private void showTaskGroup(java.util.List<TaskListModel.Task> tasks, boolean completed){
        TextView heading=text((completed?"Completed":"Pending")+" ("+tasks.size()+")",17,completed?GREEN:CYAN,true);
        heading.setPadding(0,dp(16),0,dp(7));
        taskList.addView(heading);
        if(completed&&!tasks.isEmpty()){
            TextView hint=text("Uncheck a task to restore it to your home screen.",12,0xffb8c0d8,false);
            hint.setPadding(0,0,0,dp(6));taskList.addView(hint);
        }
        if(tasks.isEmpty()){
            TextView empty=text(completed?"No completed tasks":"No pending tasks",14,0xffb8c0d8,false);
            empty.setPadding(0,dp(4),0,dp(10));taskList.addView(empty);
        }
        for(int i=0;i<tasks.size();i++){
            TaskListModel.Task t=tasks.get(i);
            String id=t.id;
            LinearLayout card=new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(8),dp(5),dp(8),dp(6));
            card.setBackground(glassBox(completed?GREEN:CYAN,16));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);
            cp.bottomMargin=dp(7);taskList.addView(card,cp);

            android.widget.CheckBox check=new android.widget.CheckBox(this);
            check.setText(t.text);
            check.setTextColor(completed?0xffa5f8c8:0xffffffff);
            check.setTextSize(15);
            check.setMinHeight(dp(48));
            check.setButtonTintList(android.content.res.ColorStateList.valueOf(completed?GREEN:CYAN));
            check.setChecked(completed);
            if(completed)check.setPaintFlags(check.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG);
            check.setOnCheckedChangeListener((view,checked)->{
                Tasks.setDone(this,id,checked);
                showTasks();
                toast(checked?"Completed — restore below if needed":"Restored to home screen");
            });
            card.addView(check,new LinearLayout.LayoutParams(-1,-2));

            LinearLayout actions=new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            card.addView(actions,new LinearLayout.LayoutParams(-1,-2));
            taskControl(actions,"Edit","Edit task",CYAN,true,()->editTask(id));
            taskControl(actions,"↑","Move task up",PURPLE,i>0,()->{Tasks.move(this,id,-1);showTasks();});
            taskControl(actions,"↓","Move task down",PURPLE,i<tasks.size()-1,()->{Tasks.move(this,id,1);showTasks();});
            taskControl(actions,"Delete","Delete task",PINK,true,()->confirmTaskDelete(id));
        }
    }

    private void taskControl(LinearLayout row,String label,String description,int tint,boolean enabled,Runnable action){
        Button b=new Button(this);
        b.setText(label);b.setAllCaps(false);b.setTextSize(12);
        b.setTextColor(enabled?0xffffffff:0xff8995a7);
        b.setMinimumWidth(0);b.setMinWidth(0);b.setPadding(0,0,0,0);
        b.setBackground(glassBox(tint,12));
        b.setContentDescription(description);b.setEnabled(enabled);b.setAlpha(enabled?1f:.45f);
        b.setOnClickListener(v->action.run());
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,dp(44),1f);
        bp.setMargins(dp(2),0,dp(2),0);row.addView(b,bp);
    }

    private void editTask(String id){
        TaskListModel.Task task=Tasks.snapshot(this).find(id);
        if(task==null){showTasks();return;}
        EditText input=new EditText(this);
        input.setText(task.text);
        input.setTextColor(Color.WHITE);
        input.setHint("Task description");
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setMinLines(2);input.setMaxLines(7);
        input.setSelection(input.length());
        LinearLayout holder=new LinearLayout(this);holder.setPadding(dp(20),dp(8),dp(20),0);
        holder.addView(input,new LinearLayout.LayoutParams(-1,-2));
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Edit task")
            .setView(holder).setNegativeButton("Cancel",null).setPositiveButton("Save",null).create();
        dialog.setOnShowListener(d->{
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
                String value=input.getText().toString().trim();
                if(value.isEmpty()){input.setError("Enter a task");return;}
                if(Tasks.snapshot(this).find(id)==null){dialog.dismiss();showTasks();toast("Task no longer exists");return;}
                Tasks.edit(this,id,value);
                dialog.dismiss();showTasks();toast("Saved");
            });
            input.requestFocus();
            if(dialog.getWindow()!=null)dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        });
        dialog.show();
    }

    private void confirmTaskDelete(String id){
        TaskListModel.Task task=Tasks.snapshot(this).find(id);
        if(task==null){showTasks();return;}
        new AlertDialog.Builder(this).setTitle("Delete task?")
            .setMessage(task.text+"\n\nThis removes the task from your saved list.")
            .setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{
                Tasks.remove(this,id);showTasks();toast("Deleted");
            }).show();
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
