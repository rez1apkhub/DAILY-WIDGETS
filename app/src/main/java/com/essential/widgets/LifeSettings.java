package com.essential.widgets;

import android.Manifest;
import android.app.*;
import android.app.admin.DevicePolicyManager;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.hardware.*;
import android.net.Uri;
import android.media.MediaPlayer;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.os.*;
import android.provider.*;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.time.*;
import java.util.*;

/** Configuration screens; permissions are opt-in and unrelated widgets remain usable. */
public class LifeSettings extends Activity implements SensorEventListener {
    private String kind;private int widgetId,contactIndex,soundSlot=-1;
    private static final int PICK_TONE=141,PICK_AUDIO=142;
    private MediaPlayer previewPlayer;private final Handler previewHandler=new Handler(Looper.getMainLooper());private LinearLayout root;private TextView status;private ImageView compass;
    private SensorManager sensors;private EditText[] contactNames,contactNumbers;
    private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
    String get(String key,String fallback){return LifeData.get(this,key,fallback);}
    void put(String key,Object value){LifeData.put(this,key,value);}
    void toast(String message){Toast.makeText(this,message,Toast.LENGTH_LONG).show();}
    void save(){LifeWidgets.update(this);toast("Saved");}
    String value(EditText field){return field.getText().toString().trim();}
    TextView line(String s,int size,int color){TextView t=new TextView(this);t.setTextColor(color);t.setTextSize(size);t.setText(s);t.setPadding(0,dp(5),0,dp(5));root.addView(t);return t;}
    void hint(String s){line(s,14,0xffd0e8f0);}
    Button button(String s,Runnable action){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setOnClickListener(v->{try{action.run();}catch(Exception ex){toast("Check input or device support");}});root.addView(b);return b;}
    EditText edit(String label,String text){hint(label);EditText e=new EditText(this);e.setSingleLine(true);e.setTextColor(Color.WHITE);e.setText(text);root.addView(e,new LinearLayout.LayoutParams(-1,-2));return e;}
    Spinner select(String label,String[] choices,String selected){hint(label);Spinner s=new Spinner(this);ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,choices);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(a);s.setSelection(Math.max(0,Arrays.asList(choices).indexOf(selected)));root.addView(s,new LinearLayout.LayoutParams(-1,dp(48)));return s;}
    void permissions(){if(Build.VERSION.SDK_INT>=33&&!LifeData.permission(this,Manifest.permission.POST_NOTIFICATIONS))requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},120);}
    void exact(){if(Build.VERSION.SDK_INT>=31){AlarmManager a=(AlarmManager)getSystemService(ALARM_SERVICE);if(a.canScheduleExactAlarms())toast("Precise alarms allowed");else startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getPackageName())));}else toast("Alarm access available");}
    void refreshAsync(Runnable r){status.setText("Refreshing…");new Thread(()->{try{r.run();LifeWidgets.update(getApplicationContext());runOnUiThread(()->{if(!isFinishing())render();});}catch(Exception e){runOnUiThread(()->status.setText("Refresh failed. Check connection or permission."));}}).start();}
    @Override public void onCreate(Bundle b){super.onCreate(b);kind=getIntent().getStringExtra("kind");if(kind==null)kind="directory";widgetId=getIntent().getIntExtra("widgetId",-1);soundSlot=getIntent().getIntExtra("soundSlot",-1);render();}
    void render(){
        ScrollView scroll=new ScrollView(this);scroll.setFitsSystemWindows(true);scroll.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff0b1c2f,0xff17303b,0xff151d32}));
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(14),dp(18),dp(24));scroll.addView(root);setContentView(scroll);
        line(kind.equals("directory")?"Daily widget settings":kind.equals("alarmSound")?"Alarm "+(soundSlot+1)+" Sound Settings":LifeWidgets.label(kind),24,LifeWidgets.GREEN);status=line("",13,0xff90ffbc);
        switch(kind){
            case "directory":for(int i=0;i<LifeWidgets.KEYS.length;i++){final int n=i;button(LifeWidgets.LABELS[i],()->startActivity(LifeWidgets.config(this,LifeWidgets.KEYS[n],-1)));}break;
            case "lock":lock();break;
            case "shift":shift();break;
            case "agenda":agenda();break;
            case "reminders":records("reminders");notificationSettings();break;
            case "ramadan":case "sun":hint("Uses the same city, coordinates and time zone as Namaz settings. Solar and lunar dates are estimates; verify with your local mosque.");button("Prayer / location settings",()->startActivity(new Intent(this,PrayerSettingsActivity.class)));break;
            case "qibla":qibla();break;
            case "faith":String[] f=LifeWidgets.faith();line(f[0],26,LifeWidgets.GREEN);line(f[1],18,Color.WHITE);hint(f[2]);hint("A small rotating collection of 3 Quran verses and 3 hadith excerpts, with concise Bengali meanings.");break;
            case "focus":focus();break;
            case "contacts":contacts();break;
            case "habit":habit();break;
            case "alarm":alarms();break;
            case "alarmSound":alarmSoundSettings();break;
            case "stopwatch":hint("Elapsed time is shared across stopwatch widgets. The timer pauses on reboot; unsaved running time after the last pause is not retained.");button("Start",()->{LifeWidgets.stopwatchAction(this,0);render();});button("Pause",()->{LifeWidgets.stopwatchAction(this,1);render();});button("Reset",()->{LifeWidgets.stopwatchAction(this,2);render();});status.setText(LifeLogic.duration(LifeWidgets.stopwatchElapsed(this)));button("Add Stopwatch widget",()->GalleryActivity.requestPin(this,LifeWidgets.StopwatchCard.class));break;
            case "timer":quickTimer();break;
            case "progress":hint("Shows the percentage of current day, month and year elapsed. Updates at launcher refresh intervals or with the Refresh button.");button("Add Day Progress widget",()->GalleryActivity.requestPin(this,LifeWidgets.ProgressCard.class));break;
            case "usage":usage();break;
            case "steps":steps();break;
            case "qr":qr();break;
            case "currency":currency();break;
            case "birthdays":case "bills":records(kind);break;
            case "composer":composer();break;
        }
        button("Back",this::finish);
    }
    void lock(){
        button("Add One Touch Screen Lock widget",()->GalleryActivity.requestPin(this,LifeWidgets.LockCard.class));
        button("Widget availability",()->GalleryActivity.showReport(this));
        hint("Recommended: Normal screen lock uses the Android system lock action (Android 9+). Fingerprint and face unlock remain subject to Android and device security rules. This optional service never reads screen content or notifications.");
        button("Use normal lock / enable Accessibility",()->{
            if(Build.VERSION.SDK_INT<28){toast("Normal lock needs Android 9 or later");return;}
            put("lockMode","normal");Base.refresh(this,LifeWidgets.LockCard.class);
            if(!LockAccess.normalReady())startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            else status.setText(LockAccess.status(this));
        });
        hint("Secure Device Admin lock is a separate optional mode. Android requires strong authentication after forced lock.");
        button("Use secure Device Admin mode",()->{
            put("lockMode","secure");Base.refresh(this,LifeWidgets.LockCard.class);
            if(!LifeWidgets.adminEnabled(this)){Intent i=new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN,LifeWidgets.admin(this)).putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,"Force-lock mode requires PIN/password after locking.");startActivityForResult(i,101);}
            else status.setText(LockAccess.status(this));
        });
        button("Add lock shortcut (optional launcher fallback)",()->{
            android.content.pm.ShortcutManager sm=getSystemService(android.content.pm.ShortcutManager.class);
            if(sm==null||!sm.isRequestPinShortcutSupported()){toast("This launcher does not support pinned shortcuts.");return;}
            Intent i=new Intent(this,ShortcutActivity.class).setAction(Intent.ACTION_VIEW).putExtra("code",12);
            android.content.pm.ShortcutInfo info=new android.content.pm.ShortcutInfo.Builder(this,"screen_lock")
                .setShortLabel("Lock screen").setLongLabel("One Touch Screen Lock")
                .setIcon(android.graphics.drawable.Icon.createWithResource(this,R.drawable.lock_preview))
                .setIntent(i).build();
            if(sm.requestPinShortcut(info,null))toast("Confirm Add on the launcher if prompted.");
            else toast("Launcher declined shortcut");
        });
        button("Test: lock now",()->{if(!LockAccess.lock(this))toast("Choose and enable a lock mode first");});
        button("Deactivate old Device Admin permission",()->{if(LifeWidgets.adminEnabled(this))((DevicePolicyManager)getSystemService(DEVICE_POLICY_SERVICE)).removeActiveAdmin(LifeWidgets.admin(this));put("lockMode","normal");Base.refresh(this,LifeWidgets.LockCard.class);status.setText(LockAccess.status(this));});
        status.setText(LockAccess.status(this));
    }
    void alarms(){
        hint("These five saved alarms belong to DAILY WIDGETS. Save the time and label before opening Sound & Snooze. Android does not expose the saved list from other Clock apps. Open the phone's own Clock separately.");
        button("Open default phone Alarm / Clock",()->AlarmEngine.openClock(this));
        button("Add Smart Alarm widget",()->GalleryActivity.requestPin(this,LifeWidgets.AlarmCard.class));
        button("Allow precise alarms",this::exact);button("Allow notifications",this::permissions);button("Notification settings",()->startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName())));
        button("Stop ringing",()->{stopService(new Intent(this,AlarmEngine.RingService.class));((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).cancel(AlarmEngine.NOTIFICATION);});
        for(int i=0;i<AlarmEngine.COUNT;i++){
            final int n=i;
            line("Alarm "+(i+1),18,LifeWidgets.GREEN);
            EditText name=edit("Label",AlarmEngine.label(this,i));
            EditText time=edit("Time (HH:mm)",AlarmEngine.textTime(this,i));
            button("Choose time",()->{int current=AlarmEngine.time(this,n);new TimePickerDialog(this,(picker,hour,minute)->time.setText(String.format(java.util.Locale.US,"%02d:%02d",hour,minute)),current/60,current%60,true).show();});
            Spinner mode=select("Repeat",new String[]{"Once","Daily","Sun–Thu"},AlarmEngine.repeatText(AlarmEngine.repeat(this,i)));
            button("Save alarm "+(i+1),()->{
                LocalTime t=LocalTime.parse(value(time));String label=value(name);if(label.isEmpty())label="Alarm "+(n+1);
                AlarmEngine.save(this,n,t.getHour()*60+t.getMinute(),mode.getSelectedItemPosition(),label);
                AlarmEngine.refresh(this);toast("Saved");render();
            });
                        button("Sound & Snooze • "+AlarmSound.title(this,n),()->startActivityForResult(LifeWidgets.config(this,"alarmSound",widgetId).putExtra("soundSlot",n),143));
            if(AlarmEngine.snoozed(this,i))hint("Snoozed until "+LifeData.dateTime(AlarmEngine.snoozeAt(this,i)));
            button(AlarmEngine.enabled(this,i)||AlarmEngine.snoozed(this,i)?"Turn OFF / cancel snooze":"Turn ON",()->{
                if(!AlarmEngine.toggle(this,n))toast(AlarmEngine.blocked(this).isEmpty()?"Alarm scheduling failed":AlarmEngine.blocked(this));
                AlarmEngine.refresh(this);render();
            });
        }
        status.setText(AlarmEngine.ready(this)?"Alarm permissions ready":AlarmEngine.blocked(this));
    }
    void alarmSoundSettings(){
        if(!AlarmSound.valid(soundSlot)){hint("Select an alarm from Smart Alarm.");return;}
        final int slot=soundSlot;
        line(AlarmEngine.label(this,slot)+" • "+AlarmEngine.textTime(this,slot),20,Color.WHITE);
        status.setText("Settings save automatically");
        hint("Selected ringtone");line(AlarmSound.title(this,slot),17,LifeWidgets.GREEN);
        button("Choose phone ringtone",()->{
            stopPreview();String saved=AlarmSound.uri(this,slot);
            Uri selected=saved.isEmpty()?Settings.System.DEFAULT_ALARM_ALERT_URI:Uri.parse(saved);
            Intent i=new Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE,RingtoneManager.TYPE_ALARM|RingtoneManager.TYPE_RINGTONE|RingtoneManager.TYPE_NOTIFICATION)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT,true)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI,Settings.System.DEFAULT_ALARM_ALERT_URI)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT,false)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,selected)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE,"Alarm "+(slot+1)+" ringtone");
            startActivityForResult(i,PICK_TONE);
        });
        button("Choose audio file",()->{
            stopPreview();Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("audio/*").addCategory(Intent.CATEGORY_OPENABLE)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(i,PICK_AUDIO);
        });
        button("Use system default alarm",()->{stopPreview();AlarmSound.choose(this,slot,null,null);render();});
        button("Preview ringtone (10s)",()->previewTone(slot));
        button("Stop preview",this::stopPreview);
        CheckBox vibration=new CheckBox(this);vibration.setText("Vibration while ringing");vibration.setTextColor(Color.WHITE);vibration.setChecked(AlarmSound.vibrate(this,slot));root.addView(vibration);
        vibration.setOnCheckedChangeListener((b,on)->put(AlarmEngine.k(slot,"vibrate"),on));
        CheckBox gradual=new CheckBox(this);gradual.setText("Gradually increase volume (30 seconds)");gradual.setTextColor(Color.WHITE);gradual.setChecked(AlarmSound.gradual(this,slot));root.addView(gradual);
        gradual.setOnCheckedChangeListener((b,on)->put(AlarmEngine.k(slot,"gradual"),on));
        TextView volumeLabel=line("Alarm volume: "+AlarmSound.volume(this,slot)+"% of system alarm volume",15,Color.WHITE);
        SeekBar volume=new SeekBar(this);volume.setMax(100);volume.setProgress(AlarmSound.volume(this,slot));root.addView(volume,new LinearLayout.LayoutParams(-1,dp(42)));
        volume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onStartTrackingTouch(SeekBar s){}
            public void onStopTrackingTouch(SeekBar s){}
            public void onProgressChanged(SeekBar s,int n,boolean user){volumeLabel.setText("Alarm volume: "+n+"% of system alarm volume");if(user)put(AlarmEngine.k(slot,"volume"),n);}
        });
        String[] options={"Disabled","3 min","5 min","10 min","15 min","20 min","30 min"};
        int[] durations={0,3,5,10,15,20,30};
        int saved=AlarmSound.snooze(this,slot);String current=saved==0?"Disabled":saved+" min";
        Spinner snooze=select("Snooze duration",options,current);
        snooze.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onItemSelected(AdapterView<?> parent,View view,int position,long id){put(AlarmEngine.k(slot,"snoozeMin"),durations[position]);}
            public void onNothingSelected(AdapterView<?> parent){}
        });
        hint("Set vibration ON if you choose 0% volume. Snooze appears on the ringing notification. Toggle an alarm off to cancel its snooze. Audio files stay on your device; unavailable tones fall back to the phone's default alarm. The volume slider never changes system volume.");
        button("Done",()->{stopPreview();AlarmEngine.refresh(this);finish();});
    }
    private void stopPreview(){
        previewHandler.removeCallbacksAndMessages(null);
        MediaPlayer p=previewPlayer;previewPlayer=null;if(p!=null)try{p.release();}catch(RuntimeException ignored){}
    }
    private void previewTone(int slot){stopPreview();previewCandidate(slot,AlarmSound.candidates(this,slot),0);}
    private void previewCandidate(int slot,java.util.List<Uri> candidates,int start){
        for(int n=start;n<candidates.size();n++){
            final int next=n+1;
            try{MediaPlayer p=new MediaPlayer();previewPlayer=p;p.setAudioAttributes(AlarmSound.attributes());
                p.setDataSource(this,candidates.get(n));
                p.setOnPreparedListener(mp->{if(previewPlayer!=mp)return;try{float v=LifeLogic.alarmGain(AlarmSound.volume(this,slot),false,0);mp.setVolume(v,v);mp.start();previewHandler.postDelayed(this::stopPreview,10000);}catch(RuntimeException e){stopPreview();previewCandidate(slot,candidates,next);}});
                p.setOnErrorListener((mp,what,extra)->{if(previewPlayer==mp){stopPreview();previewCandidate(slot,candidates,next);}return true;});
                p.prepareAsync();if(n>0)toast("Previewing fallback tone");return;
            }catch(Exception ex){stopPreview();}
        }
        toast("No playable ringtone. Choose another audio file.");
    }
    private void soundResult(int request,int result,Intent data){
        if(result!=RESULT_OK||data==null||!AlarmSound.valid(soundSlot))return;
        if(request==PICK_TONE){
            Uri uri=(Uri)data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
            if(uri==null){toast("Choose a ringtone or system default");return;}
            String label="Phone ringtone";
            try{Ringtone tone=RingtoneManager.getRingtone(this,uri);if(tone!=null)label=tone.getTitle(this);}catch(RuntimeException ignored){}
            AlarmSound.choose(this,soundSlot,uri,label);
        }else{
            Uri uri=data.getData();if(uri==null)return;
            try{
                getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
                String label="Local audio";
                try(Cursor cur=getContentResolver().query(uri,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null)){if(cur!=null&&cur.moveToFirst())label=cur.getString(0);}catch(Exception ignored){}
                AlarmSound.choose(this,soundSlot,uri,label);
            }catch(RuntimeException e){toast("Could not keep access to this file. Select audio from another folder.");return;}
        }
        stopPreview();render();AlarmEngine.refresh(this);
    }
    void quickTimer(){
        hint("Offline timer with an audible alert. Requires precise-alarm and notification permission. A reboot cancels an unfinished timer.");
        button("Add Quick Timer widget",()->GalleryActivity.requestPin(this,LifeWidgets.TimerCard.class));
        EditText minutes=edit("Minutes (1–180)","5");
        button("Start timer",()->{int m=Integer.parseInt(value(minutes));if(!AlarmEngine.startTimer(this,m)){toast(AlarmEngine.blocked(this).isEmpty()?"Use 1–180 minutes":AlarmEngine.blocked(this));return;}AlarmEngine.refresh(this);toast("Timer started");render();});
        button("Cancel timer",()->{AlarmEngine.stopTimer(this);AlarmEngine.refresh(this);render();});
        button("Stop ringing",()->{stopService(new Intent(this,AlarmEngine.RingService.class));((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).cancel(AlarmEngine.NOTIFICATION);});
        button("Allow precise alarms",this::exact);button("Allow notifications",this::permissions);
        status.setText(AlarmEngine.timerRemaining(this)>0?LifeLogic.duration(AlarmEngine.timerRemaining(this)):AlarmEngine.ready(this)?"Ready":AlarmEngine.blocked(this));
    }
    void shift(){
        EditText name=edit("Duty name",get("shiftName","Office duty")),start=edit("Start (HH:mm)",get("shiftStart","07:00")),end=edit("End (HH:mm; next day for overnight)",get("shiftEnd","15:00"));
        button("Save duty schedule",()->{LocalTime a=LocalTime.parse(value(start)),b=LocalTime.parse(value(end));if(a.equals(b)||value(name).isEmpty())throw new IllegalArgumentException();put("shiftName",value(name));put("shiftStart",a);put("shiftEnd",b);save();});
    }
    void agenda(){hint("Read-only access to Android's locally synced calendars. No separate Google login. Only today and tomorrow are cached; permission can be revoked any time.");
        status.setText(LifeData.permission(this,Manifest.permission.READ_CALENDAR)?"Calendar permission granted":"Calendar permission needed");
        button("Allow calendar / refresh",()->{if(!LifeData.permission(this,Manifest.permission.READ_CALENDAR))requestPermissions(new String[]{Manifest.permission.READ_CALENDAR},121);else refreshAsync(()->LifeData.agenda(getApplicationContext()));});
        for(JSONObject j:LifeData.records(this,"agendaCache"))if(LifeData.permission(this,Manifest.permission.READ_CALENDAR))hint((j.optBoolean("all")?"All day":LifeData.dateTime(j.optLong("at")))+"  "+j.optString("title"));
    }
    void notificationSettings(){hint("Notifications are optional. Exact alarms may need permission. Without it, Android may deliver reminders late during battery saving.");button("Allow notifications",this::permissions);button("Allow precise alarm updates",this::exact);}
    void focus(){
        EditText work=edit("Focus minutes (1–180)",get("focusWorkMin","25")),rest=edit("Break minutes (1–180)",get("focusBreakMin","5"));
        button("Save timer durations",()->{int a=Integer.parseInt(value(work)),b=Integer.parseInt(value(rest));if(a<1||a>180||b<1||b>180)throw new IllegalArgumentException();put("focusWorkMin",a);put("focusBreakMin",b);LifeData.focus(this,2);save();});
        button("Start / resume",()->{LifeData.focus(this,0);save();});button("Pause",()->{LifeData.focus(this,1);save();});button("Reset",()->{LifeData.focus(this,2);save();});notificationSettings();
    }
    void contacts(){
        hint("Choose or enter up to 3 contacts. The widget opens the system dialer; it never initiates a call automatically.");
        contactNames=new EditText[3];contactNumbers=new EditText[3];
        for(int i=0;i<3;i++){final int pos=i;contactNames[i]=edit("Contact "+(i+1)+" name",get("contactName"+i,""));contactNumbers[i]=edit("Phone number",get("contactNumber"+i,""));contactNumbers[i].setInputType(android.text.InputType.TYPE_CLASS_PHONE);button("Pick contact "+(i+1),()->{contactIndex=pos;startActivityForResult(new Intent(Intent.ACTION_PICK,ContactsContract.CommonDataKinds.Phone.CONTENT_URI),102);});}
        button("Save contacts",()->{for(int i=0;i<3;i++){put("contactName"+i,value(contactNames[i]));put("contactNumber"+i,value(contactNumbers[i]));}save();});
    }
    void habit(){EditText[] fields=new EditText[3];for(int i=0;i<3;i++)fields[i]=edit("Habit "+(i+1),LifeData.habitName(this,i));button("Save habits",()->{for(int i=0;i<3;i++){if(value(fields[i]).isEmpty())throw new IllegalArgumentException();}for(int i=0;i<3;i++)put("habitName"+i,value(fields[i]));save();});hint("Tap the three buttons on the widget to complete or undo today's habits. Streak counts consecutive fully completed days.");}
    void usage(){hint("Device mobile and Wi-Fi usage counters are read only after you grant Usage Access. Some Android versions or OEMs may not expose all mobile counters.");status.setText(LifeData.usageAllowed(this)?"Usage access granted":"Usage access required");button("Open usage access",()->startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));button("Refresh usage",()->refreshAsync(()->LifeData.usage(getApplicationContext())));}
    void steps(){
        SensorManager sm=(SensorManager)getSystemService(SENSOR_SERVICE);boolean available=sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)!=null;
        hint(available?"Uses the physical step-counter sensor while tracking runs. Persistent notification; battery restrictions or restarting the phone can stop tracking. It does not estimate missing steps.":"This device does not have a step-counter sensor.");
        EditText goal=edit("Daily goal",get("stepsGoal","8000"));button("Save goal",()->{int n=Integer.parseInt(value(goal));if(n<100||n>100000)throw new IllegalArgumentException();put("stepsGoal",n);save();});
        button("Start tracking",()->{if(!available){toast("Sensor unavailable");return;}if(Build.VERSION.SDK_INT>=29&&!LifeData.permission(this,Manifest.permission.ACTIVITY_RECOGNITION)){requestPermissions(new String[]{Manifest.permission.ACTIVITY_RECOGNITION},122);return;}startForegroundService(new Intent(this,LifeWidgets.StepService.class));permissions();toast("Step tracking requested");});
        button("Stop tracking",()->{stopService(new Intent(this,LifeWidgets.StepService.class));put("stepTracking",false);save();});
    }
    static String wifiEscape(String s){return s.replace("\\","\\\\").replace(";","\\;").replace(",","\\,").replace(":","\\:").replace("\"","\\\"");}
    void qr(){
        hint("Create a scan-ready QR for text, URL or Wi-Fi. Anyone who can see your home screen can scan the QR; avoid sensitive information.");
        EditText title=edit("Widget label",get("qrLabel","Scan QR")),data=edit("Text / link",get("qrData",""));
        button("Save QR",()->{try{if(value(data).isEmpty()||value(data).length()>1000)throw new Exception();LifeWidgets.qr(value(data));put("qrLabel",value(title));put("qrData",value(data));save();}catch(Exception e){toast("Enter a valid shorter QR value");}});
        EditText ssid=edit("Wi-Fi SSID",""),pass=edit("Wi-Fi password","");pass.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        button("Create WPA/WPA2 Wi-Fi QR",()->{if(value(ssid).isEmpty())throw new IllegalArgumentException();data.setText("WIFI:T:WPA;S:"+wifiEscape(value(ssid))+";P:"+wifiEscape(pass.getText().toString())+";;");title.setText("Wi-Fi");toast("Review and tap Save QR above");});
        button("Clear QR",()->{put("qrData","");save();render();});
    }
    void currency(){
        hint("Reference rates only, not cash/bank quotes. Cached for offline display after a successful update.");
        EditText amount=edit("Amount",get("rateAmount","1000"));Spinner base=select("Base currency",new String[]{"BDT","USD","SAR","EUR"},get("rateBase","BDT"));button("Save amount / currency",()->{double n=Double.parseDouble(value(amount));if(!Double.isFinite(n)||n<0||n>1e12)throw new IllegalArgumentException();put("rateAmount",value(amount));put("rateBase",base.getSelectedItem());save();});
        button("Refresh online rates",()->{status.setText("Refreshing…");new Thread(()->{try{LifeData.rates(getApplicationContext());LifeWidgets.update(getApplicationContext());runOnUiThread(()->{if(!isFinishing())render();});}catch(Exception ex){runOnUiThread(()->status.setText("Refresh failed; cached rates kept."));}}).start();});
        hint(LifeData.converted(this));button("Rates by ExchangeRate-API",()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.exchangerate-api.com"))));
    }
    void records(String key){
        boolean reminder=key.equals("reminders"),bill=key.equals("bills");
        EditText title=edit(reminder?"Reminder":bill?"Bill name":"Person / occasion","");EditText date=edit(reminder?"Local date and time (YYYY-MM-DD HH:mm)":bill?"Due date (YYYY-MM-DD)":"Annual date (MM-DD)",reminder?LocalDate.now()+" 09:00":bill?LocalDate.now().toString():"01-01");EditText amount=bill?edit("Amount (BDT)",""):null;
        button("Add",()->{String name=value(title);if(name.isEmpty()||name.length()>100)throw new IllegalArgumentException();JSONObject j=LifeData.entry(name);
            if(reminder){long at=LocalDateTime.parse(value(date).replace(' ','T')).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();if(at<=System.currentTimeMillis())throw new IllegalArgumentException();LifeData.field(j,"at",at);}
            else if(bill){LocalDate due=LocalDate.parse(value(date));double n=Double.parseDouble(value(amount));if(n<0||!Double.isFinite(n))throw new IllegalArgumentException();LifeData.field(j,"day",due.toString());LifeData.field(j,"amount",LifeLogic.money(n));}
            else LifeData.field(j,"day",MonthDay.parse("--"+value(date)).toString());
            LifeData.add(this,key,j);save();render();});
        JSONArray a=LifeData.list(this,key);for(int i=0;i<a.length();i++){JSONObject j=a.optJSONObject(i);if(j==null)continue;final int index=i;
            hint(j.optString("title")+" • "+(reminder?LifeData.dateTime(j.optLong("at")):j.optString("day"))+(bill?" • ৳"+j.optString("amount")+(j.optBoolean("paid")?" • Paid":""):""));
            if(bill)button(j.optBoolean("paid")?"Mark unpaid":"Mark paid",()->{JSONArray cur=LifeData.list(this,key);JSONObject item=cur.optJSONObject(index);if(item!=null){LifeData.field(item,"paid",!item.optBoolean("paid"));LifeData.list(this,key,cur);save();render();}});
            button("Delete "+j.optString("title"),()->new AlertDialog.Builder(this).setMessage("Delete this entry?").setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{LifeData.remove(this,key,index);save();render();}).show());
        }
    }
    void composer(){
        if(widgetId<0){int[] ids=AppWidgetManager.getInstance(this).getAppWidgetIds(new ComponentName(this,LifeWidgets.ComposerCard.class));if(ids.length==0){hint("Add a Smart Widget Composer from the widget gallery, then tap it to choose slots.");button("Open widget gallery",()->startActivity(new Intent(this,GalleryActivity.class)));return;}for(int id:ids)button("Configure widget "+id,()->startActivity(LifeWidgets.config(this,"composer",id)));return;}
        hint("Choose four modules independently. Clock updates live; other modules follow their data refresh schedule.");Spinner[] fields=new Spinner[4];for(int i=0;i<4;i++)fields[i]=select("Slot "+(i+1),LifeWidgets.MODULES,LifeWidgets.slot(this,widgetId,i));button("Save widget layout",()->{SharedPreferences.Editor e=Base.prefs(this).edit();for(int i=0;i<4;i++)e.putString("widget."+widgetId+".composer.slot."+i,fields[i].getSelectedItem().toString());e.apply();save();});
    }
    void qibla(){hint("Keep the phone flat and away from magnetic objects. Live direction uses the rotation-vector sensor and local magnetic declination; if unavailable, use the true-north bearing.");try{double b=LifeWidgets.qibla(this);status.setText("True-north Qibla: "+Math.round(b)+"°");compass=new ImageView(this);compass.setImageBitmap(LifeWidgets.compass(b));root.addView(compass,new LinearLayout.LayoutParams(-1,dp(230)));}catch(Exception e){status.setText("Invalid location");}button("Prayer / location settings",()->startActivity(new Intent(this,PrayerSettingsActivity.class)));}
    @Override protected void onResume(){super.onResume();if(kind==null)return;if(kind.equals("lock")){status.setText(LockAccess.status(this));Base.refresh(this,LifeWidgets.LockCard.class);}if(kind.equals("qibla")){sensors=(SensorManager)getSystemService(SENSOR_SERVICE);Sensor s=sensors.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);if(s!=null)sensors.registerListener(this,s,SensorManager.SENSOR_DELAY_UI);}if(kind.equals("alarm")||kind.equals("timer")){AlarmEngine.ensureScheduled(this);status.setText(AlarmEngine.ready(this)?"Permissions ready":AlarmEngine.blocked(this));AlarmEngine.refresh(this);}if(kind.equals("usage"))status.setText(LifeData.usageAllowed(this)?"Usage access granted":"Usage access required");LifeData.schedule(this);}
    @Override protected void onPause(){stopPreview();if(sensors!=null)sensors.unregisterListener(this);super.onPause();}
    long lastCompass;
    @Override public void onSensorChanged(SensorEvent event){if(compass==null||SystemClock.elapsedRealtime()-lastCompass<100)return;lastCompass=SystemClock.elapsedRealtime();try{float[] r=new float[9],o=new float[3];SensorManager.getRotationMatrixFromVector(r,event.values);SensorManager.getOrientation(r,o);String[] v=PrayerSettingsActivity.read(this);GeomagneticField field=new GeomagneticField(Float.parseFloat(v[1]),Float.parseFloat(v[2]),0,System.currentTimeMillis());double heading=LifeLogic.normalize(Math.toDegrees(o[0])+field.getDeclination()),target=LifeWidgets.qibla(this);compass.setImageBitmap(LifeWidgets.compass(LifeLogic.normalize(target-heading)));status.setText("Heading "+Math.round(heading)+"°  •  Qibla "+Math.round(target)+"°");}catch(Exception ignored){}}
    @Override public void onAccuracyChanged(Sensor sensor,int accuracy){}
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==PICK_TONE||request==PICK_AUDIO){soundResult(request,result,data);return;}if(request==143){render();return;}if(request==101){Base.refresh(this,LifeWidgets.LockCard.class);return;}if(request==102&&result==RESULT_OK&&data!=null&&data.getData()!=null&&contactNames!=null){try(Cursor cur=getContentResolver().query(data.getData(),new String[]{ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,ContactsContract.CommonDataKinds.Phone.NUMBER},null,null,null)){if(cur!=null&&cur.moveToFirst()){contactNames[contactIndex].setText(cur.getString(0));contactNumbers[contactIndex].setText(cur.getString(1));}}catch(Exception ex){toast("Unable to read contact; enter manually");}}}
    @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){super.onRequestPermissionsResult(request,permissions,results);if(results.length>0&&results[0]==android.content.pm.PackageManager.PERMISSION_GRANTED){if(request==121)refreshAsync(()->LifeData.agenda(getApplicationContext()));else if(request==122)toast("Permission granted. Tap Start tracking.");else {if(kind.equals("alarm")||kind.equals("timer"))AlarmEngine.ensureScheduled(this);LifeWidgets.update(this);}}}
}
