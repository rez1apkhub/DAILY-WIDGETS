package com.essential.widgets;

import java.util.HashMap;
import java.util.Map;

public final class ThemeChecks {
    private static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);}
    public static void main(String[] args){
        check(GlassTheme.NAMES.length==10,"Ten selectable materials");
        for(int i=0;i<6;i++)check(GlassTheme.clamp(i)==i,"Legacy style IDs preserved");
        for(int id:GlassTheme.FEATURED){
            GlassTheme.Preset p=GlassTheme.preset(id);
            check(p.style==id,"Preset ID");
            check(p.radius>=4&&p.radius<=48&&p.opacity>=0&&p.opacity<=100&&p.thickness>=0&&p.thickness<=100&&p.shadow>=0&&p.shadow<=100,"Preset limits");
        }
        for(int opacity=0;opacity<=100;opacity++){
            int clear=GlassTheme.bodyAlpha(GlassTheme.CLEAR_MULTI,opacity);
            int frost=GlassTheme.bodyAlpha(GlassTheme.FROSTED_MULTI,opacity);
            int single=GlassTheme.bodyAlpha(GlassTheme.SINGLE_COLOR,opacity);
            check(GlassTheme.bodyAlpha(GlassTheme.TRANSPARENT,opacity)==0,"Transparent ignores opacity");
            check(clear<=single&&single<=frost&&frost<=255,"Distinct opacity behavior");
        }
        check(GlassTheme.preset(GlassTheme.TRANSPARENT).thickness>0&&GlassTheme.preset(GlassTheme.TRANSPARENT).shadow==0,"Transparent rim with no shadow");
        check(GlassTheme.transparentRim(0)==42&&GlassTheme.transparentRim(1)==8&&GlassTheme.transparentRim(100)==100,"Border adjustment and legacy zero-thickness migration");
        check(GlassTheme.preset(GlassTheme.SINGLE_COLOR).tint!=0,"Single color default");
        check(GlassTheme.key(-1,"glassStyle").equals("glassStyle")&&GlassTheme.key(42,"glassStyle").equals("widget.42.glassStyle"),"Scope key");
        Map<String,Integer> settings=new HashMap<>();
        settings.put("glassStyle",GlassTheme.FROSTED_MULTI);
        settings.put("widget.42.glassStyle",GlassTheme.CLEAR_MULTI);
        settings.put("widget.42.tint",0xff33ef9d);
        settings.put("widget.42.fontSize",18);
        settings.put("widget.42.calendarOffset",3);
        settings.put("widget.42.composerSlot0",1);
        settings.put("widget.51.glassStyle",GlassTheme.TRANSPARENT);
        settings.put("life.smartAlarm.0.time",430);
        settings.put("theme",2);
        check(settings.getOrDefault(GlassTheme.key(42,"glassStyle"),settings.get("glassStyle"))==GlassTheme.CLEAR_MULTI,"Individual override");
        check(settings.getOrDefault(GlassTheme.key(51,"glassStyle"),settings.get("glassStyle"))==GlassTheme.TRANSPARENT,"Second individual style");
        check(settings.getOrDefault(GlassTheme.key(70,"glassStyle"),settings.get("glassStyle"))==GlassTheme.FROSTED_MULTI,"Global inheritance");
        settings.keySet().removeIf(GlassTheme::isInstanceDesignKey);
        check(!settings.containsKey("widget.42.glassStyle")&&!settings.containsKey("widget.42.tint")&&!settings.containsKey("widget.51.glassStyle"),"Apply all clears design overrides");
        check(settings.size()==5&&settings.get("widget.42.calendarOffset")==3&&settings.get("widget.42.composerSlot0")==1&&settings.get("life.smartAlarm.0.time")==430&&settings.get("theme")==2,"Content and global values preserved");
        check(!GlassTheme.isInstanceDesignKey("widget.-1.glassStyle")&&!GlassTheme.isInstanceDesignKey("widget.x.tint")&&!GlassTheme.isInstanceDesignKey("widget.2.tint.extra")&&!GlassTheme.isInstanceDesignKey("glassStyle"),"Malformed and global keys not removed");
        check(GlassTheme.clamp(-10)==0&&GlassTheme.clamp(100)==9,"Valid bounds");
        System.out.println("PASS: 10 material IDs, preset defaults, transparent alpha, clear/frosted contrast, independent widget and global design keys, apply-all isolation.");
    }
}
