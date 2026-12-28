package com.essential.widgets;

import android.content.Context;
import android.graphics.*;
import android.util.LruCache;

/** Baked glass material; no background service or animated GPU work. */
final class Glass {
    static final String[] NAMES={"Rainbow","Crystal","Frosted","Obsidian","Golden","Aurora"};
    static final int[][] PALETTES={
        {0xff43e7e1,0xff5465b8,0xffab6bcc,0xffffc887},
        {0xffb6e4fa,0xff39546e,0xffd9f4ff},
        {0xffc6d7e4,0xff637d90,0xffedf4fb},
        {0xff26334b,0xff101827,0xff38465c},
        {0xfff8c96a,0xff76401d,0xfff2d48c},
        {0xff36dfb0,0xff245085,0xffb27bea}};
    private static final LruCache<String,Bitmap> CACHE=new LruCache<String,Bitmap>(4*1024*1024) {
        @Override protected int sizeOf(String k,Bitmap b){return b.getByteCount();}
    };
    static Bitmap render(Context c,int width,int height,int style){return render(c,width,height,style,75,25,65,55,0);}
    static synchronized Bitmap render(Context c,int width,int height,int style,int opacity,int radius,int thickness,int shadow,int tint){
        width=Math.max(48,width);height=Math.max(36,height);
        float scale=Math.min(c.getResources().getDisplayMetrics().density,480f/Math.max(width,height));
        int w=Math.max(1,Math.round(width*scale)),h=Math.max(1,Math.round(height*scale));
        String key=w+":"+h+":"+style+":"+opacity+":"+radius+":"+thickness+":"+shadow+":"+tint;
        Bitmap hit=CACHE.get(key);if(hit!=null)return hit;
        Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(b);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        float e=Math.max(1,scale*(1+thickness/22f));
        float pad=Math.max(2,scale*3),r=Math.min(Math.min(w,h)/2f-pad,Math.max(2,radius*scale));
        RectF rect=new RectF(pad,pad,w-pad,h-pad*1.5f);
        if(rect.width()<4||rect.height()<4)return b;
        p.setColor(Color.argb(shadow*110/100,3,10,26));p.setShadowLayer(Math.max(1,scale*3),0,scale*2,p.getColor());
        canvas.drawRoundRect(rect,r,r,p);p.clearShadowLayer();
        int[] colors=PALETTES[Math.max(0,Math.min(style,5))].clone();
        for(int i=0;i<colors.length;i++){int col=colors[i];if(tint!=0)col=blend(col,tint);colors[i]=(opacity*255/100<<24)|(col&0xffffff);}
        p.setShader(new LinearGradient(0,0,w,h,colors,null,Shader.TileMode.CLAMP));canvas.drawRoundRect(rect,r,r,p);
        p.setShader(new LinearGradient(0,rect.top,0,rect.bottom,new int[]{0x99ffffff,0x05ffffff,0x25000000,0x88ffffff},new float[]{0,.24f,.78f,1},Shader.TileMode.CLAMP));canvas.drawRoundRect(rect,r,r,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(e);
        p.setShader(new LinearGradient(0,0,w,h,new int[]{0xfaffffff,0xaa8dfbff,0xb78a82d8,0xfaffffff,0xd8ffc68a},null,Shader.TileMode.CLAMP));canvas.drawRoundRect(rect,r,r,p);
        p.setStrokeWidth(Math.max(1,scale));p.setShader(new LinearGradient(0,0,0,h,new int[]{0xaaffffff,0x448ca1bc,0xbbffffff},null,Shader.TileMode.CLAMP));
        RectF inner=new RectF(rect);inner.inset(e,e);if(inner.width()>2&&inner.height()>2)canvas.drawRoundRect(inner,Math.max(1,r-e),Math.max(1,r-e),p);
        CACHE.put(key,b);return b;
    }
    private static int blend(int a,int b){return Color.rgb((Color.red(a)+Color.red(b))/2,(Color.green(a)+Color.green(b))/2,(Color.blue(a)+Color.blue(b))/2);}
}
