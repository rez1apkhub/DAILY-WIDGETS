package com.essential.widgets;

import java.util.Arrays;
import java.util.List;

/** Stable persisted material IDs and theme-only preference scope. No Android dependency. */
final class GlassTheme {
    static final int LEGACY_COUNT=6,CLEAR_MULTI=6,TRANSPARENT=7,FROSTED_MULTI=8,SINGLE_COLOR=9;
    static final String[] NAMES={"Rainbow (classic)","Crystal (classic)","Frosted (classic)","Obsidian","Golden","Aurora",
        "Clear Multicolor","Pure Transparent","Frosted Multicolor","Single Color Glass"};
    static final List<String> DESIGN_KEYS=Arrays.asList("glassStyle","opacity","radius","thickness","shadow","gloss","fontSize","textColor","tint");
    static final int[] FEATURED={CLEAR_MULTI,TRANSPARENT,FROSTED_MULTI,SINGLE_COLOR};
    static final class Preset {
        final int style,opacity,radius,thickness,shadow,tint;
        Preset(int style,int opacity,int radius,int thickness,int shadow,int tint){
            this.style=style;this.opacity=opacity;this.radius=radius;this.thickness=thickness;this.shadow=shadow;this.tint=tint;
        }
    }
    static int clamp(int style){return Math.max(0,Math.min(NAMES.length-1,style));}
    static boolean isTransparent(int style){return clamp(style)==TRANSPARENT;}
    static String key(int id,String property){return id<0?property:"widget."+id+"."+property;}
    static boolean isInstanceDesignKey(String key){
        if(key==null||!key.startsWith("widget."))return false;
        int end=key.indexOf('.',7);
        if(end<=7)return false;
        for(int i=7;i<end;i++)if(key.charAt(i)<'0'||key.charAt(i)>'9')return false;
        return DESIGN_KEYS.contains(key.substring(end+1));
    }
    static Preset preset(int style){
        switch(clamp(style)){
            case CLEAR_MULTI:return new Preset(CLEAR_MULTI,48,25,60,18,0);
            case TRANSPARENT:return new Preset(TRANSPARENT,0,25,42,0,0);
            case FROSTED_MULTI:return new Preset(FROSTED_MULTI,76,25,55,28,0);
            case SINGLE_COLOR:return new Preset(SINGLE_COLOR,55,25,60,22,0xff29d9ff);
            case 1:return new Preset(1,30,23,68,46,0);
            case 2:return new Preset(2,75,25,65,55,0);
            case 3:return new Preset(3,91,21,59,66,0);
            case 4:return new Preset(4,75,25,65,55,0);
            case 5:return new Preset(5,75,25,65,55,0);
            default:return new Preset(0,75,25,65,55,0);
        }
    }
    /** Old borderless transparent settings (0) migrate visually to the requested thin rim. */
    static int transparentRim(int thickness){return thickness<=0?42:Math.max(8,Math.min(100,thickness));}
    /** New materials use distinct opacity ranges; transparent body always has zero alpha. */
    static int bodyAlpha(int style,int opacity){
        opacity=Math.max(0,Math.min(100,opacity));style=clamp(style);
        if(style==TRANSPARENT)return 0;
        if(style==CLEAR_MULTI)return Math.round(opacity*1.45f);
        if(style==FROSTED_MULTI)return Math.round(opacity*2.3f);
        if(style==SINGLE_COLOR)return Math.round(opacity*1.85f);
        return opacity*255/100;
    }
    private GlassTheme(){}
}
