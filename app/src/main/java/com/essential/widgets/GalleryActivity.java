package com.essential.widgets;

import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.util.Log;
import java.util.HashSet;
import java.util.Set;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.Locale;

/** A lightweight native visual catalog with search and installed-only filtering. */
public class GalleryActivity extends Activity {
    private final ArrayList<Class<? extends Base>> types=new ArrayList<>();
    private final ArrayList<String> names=new ArrayList<>();
    private final String[] symbols={"◷","☀","✓","▰","▦","▰","◫","⚙","✎","◴","▧","☾","●","৳","⌁","❝","▦","◉","◷","♫","◴","☾","▦"};
    private LinearLayout cards;
    private EditText search;
    private CheckBox installed;
    private TextView registryStatus;
    static Set<ComponentName> registered(Context c){
        Set<ComponentName> set=new HashSet<>();
        for(AppWidgetProviderInfo info:AppWidgetManager.getInstance(c).getInstalledProvidersForPackage(c.getPackageName(),null))
            if(info.provider!=null)set.add(info.provider);
        return set;
    }
    static String version(Context c){
        try{return c.getPackageManager().getPackageInfo(c.getPackageName(),0).versionName;}
        catch(Exception e){return "unknown";}
    }
    static String report(Context c){
        Set<ComponentName> registered=registered(c);
        StringBuilder missing=new StringBuilder();
        int found=0;
        for(int i=0;i<LifeWidgets.TYPES.length;i++){
            if(registered.contains(new ComponentName(c,LifeWidgets.TYPES[i])))found++;
            else missing.append("\n• ").append(LifeWidgets.LABELS[i]);
        }
        return "DAILY WIDGETS v"+version(c)+"\nAndroid registered widgets: "+registered.size()+" / "+(4+Extra.TYPES.length)
                +"\nNew widgets registered: "+found+" / "+LifeWidgets.TYPES.length
                +"\nOne Touch Screen Lock: "+(registered.contains(new ComponentName(c,LifeWidgets.LockCard.class))?"Registered":"Missing")
                +"\nLauncher supports direct widget pin: "+(AppWidgetManager.getInstance(c).isRequestPinAppWidgetSupported()?"Yes":"No")
                +(missing.length()==0?"":"\nMissing new widgets:"+missing);
    }
    static void showReport(Activity a){
        String text=report(a);
        Log.i("DailyWidgetsRegistry",text);
        new AlertDialog.Builder(a).setTitle("Widget availability").setMessage(text)
                .setPositiveButton("Copy report",(d,w)->{
                    ClipboardManager cb=(ClipboardManager)a.getSystemService(Context.CLIPBOARD_SERVICE);
                    if(cb!=null)cb.setPrimaryClip(ClipData.newPlainText("Widget availability",text));
                }).setNegativeButton("Close",null).show();
    }
    static void requestPin(Activity a,Class<?> type){
        AppWidgetManager m=AppWidgetManager.getInstance(a);
        ComponentName name=new ComponentName(a,type);
        if(!registered(a).contains(name)){
            new AlertDialog.Builder(a).setTitle("Android has not registered this widget")
                .setMessage("Restart the phone and check Widget availability. Do not clear launcher data or uninstall the app.")
                .setPositiveButton("Widget availability",(d,w)->showReport(a)).setNegativeButton("Close",null).show();
            return;
        }
        try{
            if(m.isRequestPinAppWidgetSupported()){
                // A true return value means the launcher accepted the request, not that the widget is already pinned.
                if(m.requestPinAppWidget(name,null,null))
                    Toast.makeText(a,"Confirm Add on the launcher if prompted.",Toast.LENGTH_LONG).show();
                else
                    new AlertDialog.Builder(a).setTitle("Launcher declined the request").setMessage("Try the home-screen widget picker again after restarting the phone. For Screen Lock, a shortcut is also available in its settings.").setPositiveButton("OK",null).show();
            }else new AlertDialog.Builder(a).setTitle("Direct pin unavailable").setMessage("This launcher does not support direct widget pinning. Try the home-screen widget picker. For Screen Lock, check the optional shortcut in its settings.").setPositiveButton("OK",null).show();
        }catch(Exception e){Toast.makeText(a,"Launcher could not add the widget. Open Widget availability.",Toast.LENGTH_LONG).show();}
    }
    private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
    @Override protected void onCreate(Bundle saved){
        super.onCreate(saved);
        types.add(ClockWidget.class);types.add(WeatherWidget.class);types.add(TodoWidget.class);types.add(SystemWidget.class);
        names.add("Clock & week");names.add("Weather");names.add("To-do & notes");names.add("Battery / storage / torch");
        for(int i=0;i<Extra.TYPES.length;i++){types.add(Extra.TYPES[i]);names.add(Extra.LABELS[i]);}
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setFitsSystemWindows(true);
        root.setPadding(dp(12),dp(8),dp(12),dp(8));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff080f25,0xff17203f,0xff102b38}));
        setContentView(root);
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
        Button back=new Button(this);back.setText("‹");back.setContentDescription("Back");header.addView(back,new LinearLayout.LayoutParams(dp(48),dp(44)));back.setOnClickListener(v->finish());
        TextView heading=label("Widget Gallery",23);heading.setTypeface(Typeface.DEFAULT_BOLD);header.addView(heading,new LinearLayout.LayoutParams(0,-2,1));root.addView(header);
        registryStatus=label("",12);registryStatus.setTextColor(0xff9affc3);registryStatus.setPadding(dp(6),dp(2),dp(6),dp(4));root.addView(registryStatus);
        Button diagnostics=new Button(this);diagnostics.setText("Check widget availability");diagnostics.setAllCaps(false);diagnostics.setOnClickListener(v->showReport(this));root.addView(diagnostics,new LinearLayout.LayoutParams(-1,dp(44)));
        search=new EditText(this);search.setSingleLine();search.setTextColor(Color.WHITE);search.setHintTextColor(0xffb3cadc);search.setHint("Search widgets");
        root.addView(search,new LinearLayout.LayoutParams(-1,dp(46)));
        installed=new CheckBox(this);installed.setText("Show installed only");installed.setTextColor(0xffd3eeff);
        root.addView(installed);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        cards=new LinearLayout(this);cards.setOrientation(1);cards.setPadding(0,dp(4),0,dp(16));scroll.addView(cards);
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int b,int c){rebuild();}public void afterTextChanged(Editable e){}});
        installed.setOnCheckedChangeListener((b,v)->rebuild());String initial=getIntent().getStringExtra("search");if(initial!=null)search.setText(initial);rebuild();
    }
    @Override protected void onResume(){super.onResume();if(cards!=null)rebuild();}
    private TextView label(String s,int size){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(Color.WHITE);return v;}
    private void rebuild(){
        if(cards==null)return;cards.removeAllViews();
        String filter=search.getText().toString().trim().toLowerCase(Locale.ROOT);
        AppWidgetManager m=AppWidgetManager.getInstance(this);
        Set<ComponentName> registered=registered(this);
        int newFound=0;for(Class<? extends Base> t:LifeWidgets.TYPES)if(registered.contains(new ComponentName(this,t)))newFound++;
        registryStatus.setText("v"+version(this)+"  •  "+registered.size()+"/"+(4+Extra.TYPES.length)+" registered  •  "+newFound+"/"+LifeWidgets.TYPES.length+" new");
        LinearLayout row=null;int shown=0;
        // New widgets appear first, including Screen Lock. Existing catalog indices remain stable.
        int firstNew=types.indexOf(LifeWidgets.LockCard.class);
        if(firstNew<0)firstNew=0;
        for(int position=0;position<types.size();position++){
            int i=(position+firstNew)%types.size();
            Class<? extends Base> type=types.get(i);
            int count=m.getAppWidgetIds(new ComponentName(this,type)).length;
            if(installed.isChecked()&&count==0||!names.get(i).toLowerCase(Locale.ROOT).contains(filter))continue;
            if(shown%2==0){row=new LinearLayout(this);row.setOrientation(0);cards.addView(row,new LinearLayout.LayoutParams(-1,-2));}
            final int index=i;
            FrameLayout tile=new FrameLayout(this);
            LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(0,dp(124),1);params.setMargins(dp(2),dp(3),dp(2),dp(3));row.addView(tile,params);
            ImageView glass=new ImageView(this);glass.setScaleType(ImageView.ScaleType.FIT_XY);glass.setImageBitmap(Glass.render(this,160,124,index%GlassTheme.LEGACY_COUNT,78,23,76,50,0));
            glass.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);tile.addView(glass,new FrameLayout.LayoutParams(-1,-1));
            LinearLayout col=new LinearLayout(this);col.setOrientation(1);col.setGravity(Gravity.CENTER);col.setPadding(dp(7),dp(5),dp(7),dp(5));tile.addView(col,new FrameLayout.LayoutParams(-1,-1));
            TextView icon=label(index<symbols.length?symbols[index]:new String[]{"🔒","◷","▤","◉","☾","☀","◈","❝","◴","☎","✓","⏰","⌁","●","▦","৳","☆","৳","▦","◴","⏱","◔"}[index-symbols.length],27);icon.setGravity(Gravity.CENTER);icon.setTextColor(0xffb7ffed);icon.setShadowLayer(dp(4),0,0,0xff299dcf);col.addView(icon,new LinearLayout.LayoutParams(-1,-2));
            TextView title=label(names.get(index),13);title.setTypeface(Typeface.DEFAULT_BOLD);title.setGravity(Gravity.CENTER);title.setMaxLines(2);col.addView(title,new LinearLayout.LayoutParams(-1,-2));
            boolean available=registered.contains(new ComponentName(this,type));
            TextView status=label(!available?"Not registered — check availability":count==0?"＋ Add widget":count+" installed · ＋ Add",10);status.setGravity(Gravity.CENTER);status.setPadding(0,dp(4),0,0);status.setTextColor(0xffd7faff);col.addView(status,new LinearLayout.LayoutParams(-1,-2));
            tile.setContentDescription(names.get(index)+", "+count+" installed. Add widget");tile.setFocusable(true);tile.setClickable(true);tile.setOnClickListener(v->pin(type));shown++;
        }
        if(shown==0){TextView empty=label("No matching widgets",14);empty.setGravity(Gravity.CENTER);empty.setPadding(0,dp(32),0,0);cards.addView(empty);}
        else if(shown%2==1&&row!=null){row.addView(new View(this),new LinearLayout.LayoutParams(0,dp(124),1));}
    }
    private void pin(Class<?> type){requestPin(this,type);}
}
