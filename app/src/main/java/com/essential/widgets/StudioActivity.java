package com.essential.widgets;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Native global/per-instance theme editor. The preview uses the real background renderer. */
public class StudioActivity extends Activity {
    private LinearLayout page;
    private Spinner target,style;
    private SeekBar opacity,radius,thick,shadow,font;
    private EditText textColor,tint;
    private ImageView preview;
    private TextView sample,scopeStatus,modeDescription;
    private Button save,applyAll,reset;
    private final ArrayList<View> tintControls=new ArrayList<>();
    private final ArrayList<Integer> ids=new ArrayList<>();
    private final ArrayList<String> names=new ArrayList<>();
    private final ArrayList<LinearLayout> presetCards=new ArrayList<>();
    private boolean loading;
    private int activeStyle=-1;
    private static final int GREEN=0xff39f5ae,CYAN=0xff69dcff,TEXT=0xffecfaff;
    private int dp(int v){return Math.round(v*getResources().getDisplayMetrics().density);}
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        ScrollView scroll=new ScrollView(this);scroll.setFitsSystemWindows(true);scroll.setFillViewport(true);
        scroll.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff091428,0xff1b183a,0xff0b2b32}));
        page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(16),dp(12),dp(16),dp(26));
        scroll.addView(page);setContentView(scroll);

        TextView back=label("‹  DAILY WIDGETS",14, CYAN,true);back.setOnClickListener(v->finish());
        label("Widget Theme Studio",26,TEXT,true);
        label("Select a widget or set one global theme.",13,0xffbbcedf,false);
        collectTargets();
        target=spinner(names.toArray(new String[0]));
        scopeStatus=label("",12,CYAN,false);

        FrameLayout frame=wallpaperFrame();
        page.addView(frame,new LinearLayout.LayoutParams(-1,dp(158)));
        preview=new ImageView(this);preview.setScaleType(ImageView.ScaleType.FIT_XY);
        FrameLayout.LayoutParams pp=new FrameLayout.LayoutParams(-1,-1);pp.setMargins(dp(12),dp(10),dp(12),dp(10));
        frame.addView(preview,pp);
        sample=new TextView(this);sample.setGravity(Gravity.CENTER);sample.setText("12:45\nDaily Widgets");sample.setTextColor(Color.WHITE);
        sample.setTypeface(Typeface.DEFAULT_BOLD);sample.setShadowLayer(dp(3),0,dp(1),0xbb081527);
        frame.addView(sample,new FrameLayout.LayoutParams(-1,-1));
        modeDescription=label("",12,0xffc6d9e7,false);

        label("Choose a glass theme",17,TEXT,true);
        for(int r=0;r<2;r++){
            LinearLayout row=new LinearLayout(this);row.setOrientation(0);page.addView(row,new LinearLayout.LayoutParams(-1,-2));
            for(int k=0;k<2;k++)addPresetCard(row,GlassTheme.FEATURED[r*2+k]);
        }
        label("All materials",14,TEXT,true);style=spinner(Glass.NAMES);

        label("Glass color",17,TEXT,true);
        addTintPalette();
        tint=input("Custom glass tint  #RRGGBB (blank = material colors)");
        tintControls.add(tint);
        opacity=slider("Glass opacity",100);radius=slider("Corner radius (dp)",48);radius.setMin(4);
        thick=slider("Rim thickness",100);shadow=slider("Depth shadow",100);
        label("Text & readability",17,TEXT,true);
        font=slider("Text size (supported widgets)",32);font.setMin(12);
        textColor=input("Text color  #RRGGBB (blank = automatic)");
        label("Clock glow, holidays, active prayer and other status colors remain distinct.",12,0xffc6d9e7,false);

        save=button("Save global theme",GREEN);save.setOnClickListener(v->save(false));
        applyAll=button("Apply this design to EVERY widget",CYAN);
        applyAll.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Apply to every widget?")
            .setMessage("This replaces individual theme and color overrides only. Task lists, alarm times, calendar settings and all other widget content stay unchanged.")
            .setNegativeButton("Cancel",null).setPositiveButton("Apply all",(d,w)->save(true)).show());
        reset=button("Reset global to original design",0xffb8a3ff);
        reset.setOnClickListener(v->{
            int id=selectedId();
            new AlertDialog.Builder(this).setTitle(id<0?"Reset global design?":"Use global theme?")
                .setMessage(id<0?"Restore the original glass defaults. Individual custom designs are kept.":"Remove this widget's design override and inherit the global theme again.")
                .setNegativeButton("Cancel",null).setPositiveButton("Reset",(d,w)->resetSelected()).show();
        });

        target.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int n,long id){load();}});
        style.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int n,long id){if(!loading&&activeStyle!=n)applyPreset(n);}});
        android.text.TextWatcher watcher=new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){render();}public void afterTextChanged(android.text.Editable e){}};
        textColor.addTextChangedListener(watcher);tint.addTextChangedListener(watcher);
        load();
    }

    private void collectTargets(){
        ids.add(-1);names.add("Global theme — all widgets");
        AppWidgetManager m=AppWidgetManager.getInstance(this);
        ArrayList<Class<? extends Base>> types=new ArrayList<>(Arrays.asList(Extra.TYPES));
        types.addAll(Arrays.asList(ClockWidget.class,WeatherWidget.class,TodoWidget.class,SystemWidget.class));
        TreeMap<String,Integer> entries=new TreeMap<>();
        for(Class<? extends Base> type:types)for(int id:m.getAppWidgetIds(new ComponentName(this,type))){
            AppWidgetProviderInfo info=m.getAppWidgetInfo(id);
            String title=info==null?type.getSimpleName():String.valueOf(info.loadLabel(getPackageManager()));
            Bundle options=m.getAppWidgetOptions(id);
            int w=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,0),h=options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,0);
            entries.put(title+" #"+id+(w>0&&h>0?" · "+w+"×"+h+"dp":""),id);
        }
        for(Map.Entry<String,Integer> entry:entries.entrySet()){names.add(entry.getKey());ids.add(entry.getValue());}
    }
    private int selectedId(){return ids.get(Math.max(0,target.getSelectedItemPosition()));}
    private boolean hasOverride(int id){
        if(id<0)return false;
        for(String key:GlassTheme.DESIGN_KEYS)if(Base.prefs(this).contains(GlassTheme.key(id,key)))return true;
        return false;
    }
    private TextView label(String value,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);t.setPadding(0,dp(7),0,dp(5));page.addView(t);return t;
    }
    private GradientDrawable outline(int tint,int body,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(body);d.setCornerRadius(dp(radius));d.setStroke(dp(1),tint);return d;
    }
    private FrameLayout wallpaperFrame(){
        FrameLayout f=new FrameLayout(this);
        GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff164e71,0xff2845a2,0xff862b73,0xff17594d});
        g.setCornerRadius(dp(16));f.setBackground(g);f.setClipToOutline(true);
        View streak=new View(this);
        streak.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0x44ffffff,0x0083d5ff,0x3349fff0}));
        FrameLayout.LayoutParams sp=new FrameLayout.LayoutParams(dp(24),-1,Gravity.CENTER_VERTICAL|Gravity.CENTER_HORIZONTAL);
        streak.setRotation(32);f.addView(streak,sp);
        return f;
    }
    private void addPresetCard(LinearLayout row,int material){
        LinearLayout tile=new LinearLayout(this);tile.setOrientation(1);tile.setPadding(dp(5),dp(5),dp(5),dp(5));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(tile,lp);
        FrameLayout f=wallpaperFrame();tile.addView(f,new LinearLayout.LayoutParams(-1,dp(67)));
        GlassTheme.Preset p=GlassTheme.preset(material);
        ImageView iv=new ImageView(this);iv.setScaleType(ImageView.ScaleType.FIT_XY);
        iv.setImageBitmap(Glass.render(this,150,75,material,p.opacity,p.radius,p.thickness,p.shadow,p.tint));
        FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(-1,-1);ip.setMargins(dp(5),dp(5),dp(5),dp(5));f.addView(iv,ip);
        TextView txt=new TextView(this);txt.setText("12:45");txt.setTextColor(Color.WHITE);txt.setTextSize(15);txt.setTypeface(Typeface.DEFAULT_BOLD);txt.setGravity(Gravity.CENTER);
        txt.setShadowLayer(dp(2),0,1,0xff091526);f.addView(txt,new FrameLayout.LayoutParams(-1,-1));
        TextView caption=new TextView(this);caption.setText(Glass.NAMES[material]);caption.setTextSize(12);caption.setMinHeight(dp(35));caption.setGravity(Gravity.CENTER);caption.setTextColor(TEXT);
        tile.addView(caption,new LinearLayout.LayoutParams(-1,-2));tile.setFocusable(true);
        tile.setContentDescription("Choose "+Glass.NAMES[material]);tile.setOnClickListener(v->applyPreset(material));presetCards.add(tile);
    }
    private Spinner spinner(String[] items){
        Spinner s=new Spinner(this);s.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,items));
        s.setPadding(dp(12),0,dp(8),0);
        page.addView(s,new LinearLayout.LayoutParams(-1,dp(48)));return s;
    }
    private EditText input(String hint){
        EditText e=new EditText(this);e.setSingleLine();e.setTextColor(Color.WHITE);e.setHintTextColor(0xffa6bacd);
        e.setHint(hint);e.setTextSize(13);page.addView(e,new LinearLayout.LayoutParams(-1,dp(50)));return e;
    }
    private void addTintPalette(){
        int[] colors={0,0xff29d9ff,0xff33ef9d,0xff9c7aff,0xfffe83bd,0xffffb94d,0xff5f92ff,0xffe0efff};
        String[] labels={"Auto","Cyan","Green","Violet","Rose","Amber","Blue","Silver"};
        for(int r=0;r<2;r++){
            LinearLayout row=new LinearLayout(this);page.addView(row,new LinearLayout.LayoutParams(-1,-2));
            for(int k=0;k<4;k++){
                int index=r*4+k;int color=colors[index];
                TextView chip=new TextView(this);chip.setText(labels[index]);chip.setTextSize(12);chip.setGravity(Gravity.CENTER);chip.setTextColor(index!=0?0xff091828:TEXT);
                chip.setBackground(outline(index==0?CYAN:color,index==0?0xff233951:color,12));
                LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(40),1);cp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(chip,cp);
                chip.setFocusable(true);chip.setContentDescription(labels[index]+" glass tint");
                chip.setOnClickListener(v->{if(tint!=null)tint.setText(color==0?"":hex(color));});
                tintControls.add(chip);
            }
        }
    }
    private SeekBar slider(String name,int max){
        TextView title=label(name,14,TEXT,false);
        SeekBar bar=new SeekBar(this);bar.setMax(max);bar.setTag(title);page.addView(bar);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int p,boolean user){title.setText(name+"  ·  "+p);render();}
            public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}
        });return bar;
    }
    private Button button(String name,int color){
        Button b=new Button(this);b.setAllCaps(false);b.setText(name);b.setTextColor(TEXT);b.setBackground(outline(color,0xff17374a,15));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(49));lp.topMargin=dp(9);page.addView(b,lp);return b;
    }
    private int color(EditText field,int fallback){
        if(field==null)return fallback;String value=field.getText().toString().trim();
        if(value.isEmpty())return fallback;
        if(!value.matches("#?[0-9a-fA-F]{6}"))return fallback;
        if(!value.startsWith("#"))value="#"+value;
        try{return Color.parseColor(value);}catch(IllegalArgumentException e){return fallback;}
    }
    private String hex(int col){return String.format(Locale.US,"#%06X",col&0xffffff);}
    private void load(){
        if(target==null||tint==null||textColor==null||font==null||save==null)return;
        loading=true;int id=selectedId();
        activeStyle=Base.glassStyle(this,id);style.setSelection(activeStyle);
        opacity.setProgress(Base.bounded(this,id,"opacity",75,0,100));radius.setProgress(Base.bounded(this,id,"radius",25,4,48));
        thick.setMin(GlassTheme.isTransparent(activeStyle)?8:0);
        int rim=Base.bounded(this,id,"thickness",65,0,100);thick.setProgress(GlassTheme.isTransparent(activeStyle)?GlassTheme.transparentRim(rim):rim);shadow.setProgress(Base.bounded(this,id,"shadow",55,0,100));
        font.setProgress(Base.bounded(this,id,"fontSize",22,12,32));
        boolean explicit=Base.prefs(this).contains("textColor")||(id>=0&&Base.prefs(this).contains(GlassTheme.key(id,"textColor")));
        textColor.setText(explicit?hex(Base.widgetColor(this,id)):"");
        int t=Base.setting(this,id,"tint",0);tint.setText(t==0?"":hex(t));
        scopeStatus.setText(id<0?(ids.size()==1?"Global default • pin a widget to customize it individually":"Global default • individual overrides are kept"):
            hasOverride(id)?"Custom design for this widget":"This widget inherits the global design");
        save.setText(id<0?"Save global theme":"Save this widget only");applyAll.setVisibility(id<0?View.VISIBLE:View.GONE);
        reset.setText(id<0?"Reset global to original design":"Use global theme again");
        loading=false;render();
    }
    private void applyPreset(int material){
        if(tint==null||font==null)return;
        GlassTheme.Preset p=GlassTheme.preset(material);loading=true;
        activeStyle=p.style;style.setSelection(p.style);thick.setMin(GlassTheme.isTransparent(p.style)?8:0);
        opacity.setProgress(p.opacity);radius.setProgress(p.radius);thick.setProgress(p.thickness);shadow.setProgress(p.shadow);
        tint.setText(p.tint==0?"":hex(p.tint));loading=false;render();
    }
    private void render(){
        if(loading||preview==null||tint==null||textColor==null||font==null||style==null||shadow==null)return;
        int material=GlassTheme.clamp(style.getSelectedItemPosition());boolean transparent=GlassTheme.isTransparent(material);
        for(View v:tintControls){v.setEnabled(!transparent);v.setAlpha(transparent?.42f:1f);}
        for(SeekBar bar:new SeekBar[]{opacity,shadow}){bar.setEnabled(!transparent);bar.setAlpha(transparent?.42f:1f);}
        for(int i=0;i<presetCards.size();i++){
            boolean selected=GlassTheme.FEATURED[i]==material;
            presetCards.get(i).setBackground(outline(selected?GREEN:0xff38566b,selected?0x5531b78d:0x33213249,14));
        }
        preview.setImageBitmap(Glass.render(this,320,138,material,opacity.getProgress(),Math.max(4,radius.getProgress()),thick.getProgress(),shadow.getProgress(),color(tint,0)));
        sample.setTextColor(color(textColor,Color.WHITE));sample.setTextSize(Math.max(12,font.getProgress()));
        String description;
        switch(material){
            case GlassTheme.CLEAR_MULTI:description="Light multicolor glass; wallpaper shows through.";break;
            case GlassTheme.TRANSPARENT:description="Fully transparent center with a subtle glass border. Adjust the corner radius and rim thickness.";break;
            case GlassTheme.FROSTED_MULTI:description="Soft satin multicolor finish. Simulated frosting, not live wallpaper blur.";break;
            case GlassTheme.SINGLE_COLOR:description="Choose a tint for a matching single-color glass finish.";break;
            default:description="Original glass material. Adjust opacity, tint and shape.";break;
        }
        modeDescription.setText(description+" Preview uses a sample wallpaper.");
    }
    private boolean valid(EditText field){return field.getText().toString().trim().isEmpty()||color(field,0)!=0;}
    private void save(boolean all){
        if(!valid(textColor)||(!GlassTheme.isTransparent(activeStyle)&&!valid(tint))){
            Toast.makeText(this,"Enter a valid six-digit hex color",Toast.LENGTH_SHORT).show();return;
        }
        int id=all?-1:selectedId();
        if(id>=0&&AppWidgetManager.getInstance(this).getAppWidgetInfo(id)==null){Toast.makeText(this,"This widget was removed. Reopen Theme Studio.",Toast.LENGTH_LONG).show();return;}
        SharedPreferences prefs=Base.prefs(this);SharedPreferences.Editor e=prefs.edit();
        if(all)for(String key:prefs.getAll().keySet())if(GlassTheme.isInstanceDesignKey(key))e.remove(key);
        e.putInt(GlassTheme.key(id,"glassStyle"),GlassTheme.clamp(activeStyle))
            .putInt(GlassTheme.key(id,"opacity"),opacity.getProgress()).putInt(GlassTheme.key(id,"radius"),Math.max(4,radius.getProgress()))
            .putInt(GlassTheme.key(id,"thickness"),thick.getProgress()).putInt(GlassTheme.key(id,"shadow"),shadow.getProgress())
            .putInt(GlassTheme.key(id,"fontSize"),Math.max(12,font.getProgress()))
            .putInt(GlassTheme.key(id,"tint"),color(tint,0));
        if(textColor.getText().toString().trim().isEmpty())e.remove(GlassTheme.key(id,"textColor"));
        else e.putInt(GlassTheme.key(id,"textColor"),color(textColor,Color.WHITE));
        e.apply();Base.refreshAll(this);load();
        Toast.makeText(this,all?"Theme applied to every widget":id<0?"Global theme saved":"Widget design saved",Toast.LENGTH_SHORT).show();
    }
    private void resetSelected(){
        SharedPreferences.Editor e=Base.prefs(this).edit();
        for(String key:GlassTheme.DESIGN_KEYS)e.remove(GlassTheme.key(selectedId(),key));
        e.apply();load();Base.refreshAll(this);Toast.makeText(this,"Design reset",Toast.LENGTH_SHORT).show();
    }
}
