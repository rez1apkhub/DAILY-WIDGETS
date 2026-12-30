package com.essential.widgets;

import android.app.Activity;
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
        search=new EditText(this);search.setSingleLine();search.setTextColor(Color.WHITE);search.setHintTextColor(0xffb3cadc);search.setHint("Search widgets");
        root.addView(search,new LinearLayout.LayoutParams(-1,dp(46)));
        installed=new CheckBox(this);installed.setText("Show installed only");installed.setTextColor(0xffd3eeff);
        root.addView(installed);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        cards=new LinearLayout(this);cards.setOrientation(1);cards.setPadding(0,dp(4),0,dp(16));scroll.addView(cards);
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int b,int c){rebuild();}public void afterTextChanged(Editable e){}});
        installed.setOnCheckedChangeListener((b,v)->rebuild());rebuild();
    }
    @Override protected void onResume(){super.onResume();if(cards!=null)rebuild();}
    private TextView label(String s,int size){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(Color.WHITE);return v;}
    private void rebuild(){
        if(cards==null)return;cards.removeAllViews();
        String filter=search.getText().toString().trim().toLowerCase(Locale.ROOT);
        AppWidgetManager m=AppWidgetManager.getInstance(this);
        LinearLayout row=null;int shown=0;
        for(int i=0;i<types.size();i++){
            Class<? extends Base> type=types.get(i);
            int count=m.getAppWidgetIds(new ComponentName(this,type)).length;
            if(installed.isChecked()&&count==0||!names.get(i).toLowerCase(Locale.ROOT).contains(filter))continue;
            if(shown%2==0){row=new LinearLayout(this);row.setOrientation(0);cards.addView(row,new LinearLayout.LayoutParams(-1,-2));}
            final int index=i;
            FrameLayout tile=new FrameLayout(this);
            LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(0,dp(124),1);params.setMargins(dp(2),dp(3),dp(2),dp(3));row.addView(tile,params);
            ImageView glass=new ImageView(this);glass.setScaleType(ImageView.ScaleType.FIT_XY);glass.setImageBitmap(Glass.render(this,160,124,index%Glass.NAMES.length,78,23,76,50,0));
            glass.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);tile.addView(glass,new FrameLayout.LayoutParams(-1,-1));
            LinearLayout col=new LinearLayout(this);col.setOrientation(1);col.setGravity(Gravity.CENTER);col.setPadding(dp(7),dp(5),dp(7),dp(5));tile.addView(col,new FrameLayout.LayoutParams(-1,-1));
            TextView icon=label(index<symbols.length?symbols[index]:new String[]{"🔒","◷","▤","◉","☾","☀","◈","❝","◴","☎","✓","⏰","⌁","●","▦","৳","☆","৳","▦"}[index-symbols.length],27);icon.setGravity(Gravity.CENTER);icon.setTextColor(0xffb7ffed);icon.setShadowLayer(dp(4),0,0,0xff299dcf);col.addView(icon,new LinearLayout.LayoutParams(-1,-2));
            TextView title=label(names.get(index),13);title.setTypeface(Typeface.DEFAULT_BOLD);title.setGravity(Gravity.CENTER);title.setMaxLines(2);col.addView(title,new LinearLayout.LayoutParams(-1,-2));
            TextView status=label(count==0?"＋ Add widget":count+" installed · ＋ Add",10);status.setGravity(Gravity.CENTER);status.setPadding(0,dp(4),0,0);status.setTextColor(0xffd7faff);col.addView(status,new LinearLayout.LayoutParams(-1,-2));
            tile.setContentDescription(names.get(index)+", "+count+" installed. Add widget");tile.setFocusable(true);tile.setClickable(true);tile.setOnClickListener(v->pin(type));shown++;
        }
        if(shown==0){TextView empty=label("No matching widgets",14);empty.setGravity(Gravity.CENTER);empty.setPadding(0,dp(32),0,0);cards.addView(empty);}
        else if(shown%2==1&&row!=null){row.addView(new View(this),new LinearLayout.LayoutParams(0,dp(124),1));}
    }
    private void pin(Class<?> type){
        AppWidgetManager m=AppWidgetManager.getInstance(this);
        if(m.isRequestPinAppWidgetSupported()){
            if(!m.requestPinAppWidget(new ComponentName(this,type),null,null))Toast.makeText(this,"Launcher declined the request",Toast.LENGTH_SHORT).show();
        }else Toast.makeText(this,"Long-press the home screen and choose Widgets",Toast.LENGTH_LONG).show();
    }
}
