package com.essential.widgets;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Customize defaults or a single installed widget. Changes are committed only on Save. */
public class StudioActivity extends Activity {
    private LinearLayout page;
    private Spinner target,style;
    private SeekBar opacity,radius,thick,shadow,font,gloss;
    private EditText textColor,tint;
    private ImageView preview;
    private TextView sample;
    private final ArrayList<Integer> ids=new ArrayList<>();
    private boolean loading;
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        ScrollView scroll=new ScrollView(this);scroll.setFitsSystemWindows(true);scroll.setBackgroundColor(0xff101728);
        page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(18),dp(16),dp(18),dp(24));scroll.addView(page);setContentView(scroll);
        label("Liquid Glass Studio",26);label("Choose a specific installed widget or change the defaults for new widgets.",13);
        ArrayList<String> names=new ArrayList<>();ids.add(-1);names.add("Default design");
        AppWidgetManager m=AppWidgetManager.getInstance(this);
        ArrayList<Class<? extends Base>> types=new ArrayList<>(Arrays.asList(Extra.TYPES));
        types.addAll(Arrays.asList(ClockWidget.class,WeatherWidget.class,TodoWidget.class,SystemWidget.class));
        for(Class<? extends Base> type:types)for(int id:m.getAppWidgetIds(new ComponentName(this,type))){
            ids.add(id);AppWidgetProviderInfo info=m.getAppWidgetInfo(id);
            names.add((info==null?type.getSimpleName():info.loadLabel(getPackageManager()))+" #"+id);
        }
        target=spinner(names.toArray(new String[0]));
        FrameLayout frame=new FrameLayout(this);page.addView(frame,new LinearLayout.LayoutParams(-1,dp(154)));
        preview=new ImageView(this);preview.setScaleType(ImageView.ScaleType.FIT_XY);frame.addView(preview,new FrameLayout.LayoutParams(-1,-1));
        sample=new TextView(this);sample.setGravity(Gravity.CENTER);sample.setText("10:45\nLiquid Glass");sample.setTextColor(Color.WHITE);sample.setShadowLayer(dp(4),0,0,0x992bff7e);frame.addView(sample,new FrameLayout.LayoutParams(-1,-1));
        label("Material",14);style=spinner(Glass.NAMES);
        label("Quick optical presets",14);
        LinearLayout presets=new LinearLayout(this);presets.setOrientation(0);page.addView(presets);
        String[] presetNames={"Prism","Crystal","Night"};
        for(int i=0;i<presetNames.length;i++){final int index=i;Button b1=new Button(this);b1.setAllCaps(false);b1.setText(presetNames[i]);presets.addView(b1,new LinearLayout.LayoutParams(0,-2,1));b1.setOnClickListener(v->applyPreset(index));}
        opacity=slider("Glass opacity",100);radius=slider("Corner radius",48);thick=slider("Glass thickness",100);shadow=slider("Depth shadow",100);gloss=slider("Optical reflection / rainbow glow",100);font=slider("Text size (new cards)",32);
        label("Text color (#RRGGBB)",14);textColor=input();label("Custom tint (#RRGGBB or blank)",14);tint=input();
        Button save=new Button(this);save.setText("Save design");page.addView(save);save.setOnClickListener(v->save());
        Button reset=new Button(this);reset.setText("Reset selected design");page.addView(reset);reset.setOnClickListener(v->{
            int id=ids.get(target.getSelectedItemPosition());android.content.SharedPreferences.Editor e=Base.prefs(this).edit();
            for(String key:new String[]{"glassStyle","opacity","radius","thickness","shadow","gloss","fontSize","textColor","tint"})e.remove(id<0?key:"widget."+id+"."+key);
            e.apply();load();Base.refreshAll(this);
        });
        target.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int n,long id){load();}});
        style.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int n,long id){render();}});
        android.text.TextWatcher watcher=new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){render();}public void afterTextChanged(android.text.Editable e){}};
        textColor.addTextChangedListener(watcher);tint.addTextChangedListener(watcher);load();
    }
    private void label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(0xffe4f9ff);t.setPadding(0,dp(8),0,dp(5));page.addView(t);}
    private Spinner spinner(String[] items){Spinner s=new Spinner(this);s.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,items));page.addView(s);return s;}
    private EditText input(){EditText e=new EditText(this);e.setSingleLine();e.setTextColor(Color.WHITE);page.addView(e);return e;}
    private SeekBar slider(String name,int max){label(name,14);SeekBar b=new SeekBar(this);b.setMax(max);page.addView(b);b.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean user){render();}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});return b;}
    private int color(EditText field,int fallback){try{return Color.parseColor(field.getText().toString().trim());}catch(Exception e){return fallback;}}
    private String hex(int col){return String.format(Locale.US,"#%06X",col&0xffffff);}
    private void load(){
        if(target==null||tint==null)return;loading=true;int id=ids.get(Math.max(0,target.getSelectedItemPosition()));
        style.setSelection(Base.bounded(this,id,"glassStyle",0,0,5));opacity.setProgress(Base.bounded(this,id,"opacity",75,0,100));radius.setProgress(Base.bounded(this,id,"radius",25,4,48));thick.setProgress(Base.bounded(this,id,"thickness",65,0,100));shadow.setProgress(Base.bounded(this,id,"shadow",55,0,100));gloss.setProgress(Base.bounded(this,id,"gloss",80,0,100));font.setProgress(Base.bounded(this,id,"fontSize",22,12,32));textColor.setText(hex(Base.widgetColor(this,id)));int t=Base.setting(this,id,"tint",0);tint.setText(t==0?"":hex(t));loading=false;render();
    }
    private void render(){if(loading||preview==null||tint==null||font==null)return;preview.setImageBitmap(Glass.render(this,320,154,style.getSelectedItemPosition(),opacity.getProgress(),Math.max(4,radius.getProgress()),thick.getProgress(),shadow.getProgress(),color(tint,0),gloss.getProgress()));sample.setTextColor(color(textColor,Color.WHITE));sample.setTextSize(Math.max(12,font.getProgress()));}
    private void applyPreset(int index){
        if(gloss==null||tint==null)return;
        loading=true;tint.setText("");textColor.setText("#FFFFFF");
        if(index==0){style.setSelection(0);opacity.setProgress(72);radius.setProgress(26);thick.setProgress(84);shadow.setProgress(58);gloss.setProgress(96);}
        else if(index==1){style.setSelection(1);opacity.setProgress(30);radius.setProgress(23);thick.setProgress(68);shadow.setProgress(46);gloss.setProgress(90);}
        else{style.setSelection(3);opacity.setProgress(91);radius.setProgress(21);thick.setProgress(59);shadow.setProgress(66);gloss.setProgress(68);}
        loading=false;render();
    }
    private void save(){
        if(color(textColor,0)==0||(!tint.getText().toString().trim().isEmpty()&&color(tint,0)==0)){Toast.makeText(this,"Enter a valid hex color",Toast.LENGTH_SHORT).show();return;}
        int id=ids.get(target.getSelectedItemPosition());String p=id<0?"":"widget."+id+".";
        Base.prefs(this).edit().putInt(p+"glassStyle",style.getSelectedItemPosition()).putInt(p+"opacity",opacity.getProgress()).putInt(p+"radius",Math.max(4,radius.getProgress())).putInt(p+"thickness",thick.getProgress()).putInt(p+"shadow",shadow.getProgress()).putInt(p+"gloss",gloss.getProgress()).putInt(p+"fontSize",Math.max(12,font.getProgress())).putInt(p+"textColor",color(textColor,Color.WHITE)).putInt(p+"tint",color(tint,0)).apply();
        Base.refreshAll(this);Toast.makeText(this,"Design saved",Toast.LENGTH_SHORT).show();
    }
}
