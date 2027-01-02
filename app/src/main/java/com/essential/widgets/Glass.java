package com.essential.widgets;

import android.content.Context;
import android.graphics.*;
import android.util.LruCache;

/** Baked glass material; no background service or animated GPU work. */
final class Glass {
    static final String[] NAMES=GlassTheme.NAMES;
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
        style=GlassTheme.clamp(style);
        if(GlassTheme.isTransparent(style)){opacity=0;thickness=GlassTheme.transparentRim(thickness);shadow=0;tint=0;}
        width=Math.max(48,width);height=Math.max(36,height);
        float scale=Math.min(c.getResources().getDisplayMetrics().density,480f/Math.max(width,height));
        int w=Math.max(1,Math.round(width*scale)),h=Math.max(1,Math.round(height*scale));
        String key=w+":"+h+":"+style+":"+opacity+":"+radius+":"+thickness+":"+shadow+":"+tint;
        Bitmap hit=CACHE.get(key);if(hit!=null)return hit;
        if(style>=GlassTheme.LEGACY_COUNT){
            Bitmap b=renderModern(w,h,scale,style,opacity,radius,thickness,shadow,tint);CACHE.put(key,b);return b;
        }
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
    /** Translucent colored or satin finishes, with no wallpaper sampling or GPU animation. */
    private static Bitmap renderModern(int w,int h,float scale,int style,int opacity,int radius,int thickness,int shadow,int tint){
        Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas cv=new Canvas(b);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        float pad=Math.max(2,scale*3),rim=thickness<=0?0:Math.max(0.7f,scale*(0.7f+thickness/42f));
        RectF rect=new RectF(pad,pad,w-pad,h-pad*1.5f);
        if(rect.width()<4||rect.height()<4)return b;
        float r=Math.max(1,Math.min(Math.min(rect.width(),rect.height())/2f,radius*scale));
        if(GlassTheme.isTransparent(style)){
            // Clear center: stroke only, with a soft neutral glass edge and no shadow or fill.
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(.7f,scale*(.55f+thickness/52f)));
            p.setShader(new LinearGradient(0,0,w,h,new int[]{0xdde6faff,0x779cbbc9,0xb8d1e6ee,0xccecfbff},null,Shader.TileMode.CLAMP));
            cv.drawRoundRect(rect,r,r,p);
            float inset=Math.max(1f,scale*(1.1f+thickness/52f));
            RectF inner=new RectF(rect);inner.inset(inset,inset);
            if(inner.width()>2&&inner.height()>2){
                p.setStrokeWidth(Math.max(.55f,.55f*scale));
                p.setShader(new LinearGradient(0,rect.top,0,rect.bottom,new int[]{0x6cffffff,0x1effffff,0x49e0f5ff},null,Shader.TileMode.CLAMP));
                cv.drawRoundRect(inner,Math.max(1,r-inset),Math.max(1,r-inset),p);
            }
            return b;
        }
        boolean frosted=style==GlassTheme.FROSTED_MULTI,single=style==GlassTheme.SINGLE_COLOR;
        int a=GlassTheme.bodyAlpha(style,opacity);
        int[] shades={0xff28e7ed,0xff4c7bff,0xffb879f6,0xffff8ec7,0xffffd48b};
        if(single){
            int t=tint==0?0xff29d9ff:tint;
            shades=new int[]{mix(t,Color.WHITE,.42f),t,mix(t,0xff172641,.43f),mix(t,Color.WHITE,.16f)};
        }else if(tint!=0){
            for(int i=0;i<shades.length;i++)shades[i]=mix(shades[i],tint,.72f);
        }
        if(shadow>0&&a>0){
            p.setColor(argb(Math.min(a,shadow*75/100),0xff051324));
            p.setShadowLayer(Math.max(1,scale*3),0,scale*1.4f,p.getColor());
            cv.drawRoundRect(rect,r,r,p);p.clearShadowLayer();
        }
        int[] body=shades.clone();
        for(int i=0;i<body.length;i++){
            int shade=frosted?mix(shades[i],0xffe5f1ff,.28f):shades[i];
            body[i]=argb(a,shade);
        }
        p.setColor(Color.WHITE);
        p.setShader(new LinearGradient(0,0,w,h,body,null,Shader.TileMode.CLAMP));
        cv.drawRoundRect(rect,r,r,p);
        if(a>0){
            p.setShader(new LinearGradient(0,rect.top,0,rect.bottom,
                new int[]{argb(frosted?a/3:a/4,Color.WHITE),0x00ffffff,argb(a/7,0xff102338),argb(a/5,Color.WHITE)},
                new float[]{0,.28f,.78f,1},Shader.TileMode.CLAMP));
            cv.drawRoundRect(rect,r,r,p);
        }
        if(frosted&&a>0){
            // Fine static satin grain, restricted to the glass shape. This is a simulated frosted finish.
            p.setShader(null);
            Path clip=new Path();clip.addRoundRect(rect,r,r,Path.Direction.CW);cv.save();cv.clipPath(clip);
            java.util.Random grain=new java.util.Random(6821);
            int n=Math.min(2800,Math.max(120,(w*h)/35));
            for(int i=0;i<n;i++){
                int alpha=4+grain.nextInt(Math.max(1,Math.min(19,a/6)));
                p.setColor(argb(alpha,i%3==0?0xff1a3559:Color.WHITE));
                cv.drawCircle(rect.left+grain.nextFloat()*rect.width(),rect.top+grain.nextFloat()*rect.height(),
                    .28f+grain.nextFloat()*.6f,p);
            }
            cv.restore();
        }
        if(rim>0){
            int[] edge=shades.clone();
            for(int i=0;i<edge.length;i++)edge[i]=argb(frosted?175:230,mix(shades[i],Color.WHITE,.24f));
            p.setColor(Color.WHITE);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(rim);
            p.setShader(new LinearGradient(0,0,w,h,edge,null,Shader.TileMode.CLAMP));cv.drawRoundRect(rect,r,r,p);
            RectF inner=new RectF(rect);inner.inset(rim+scale*.5f,rim+scale*.5f);
            if(inner.width()>2&&inner.height()>2){
                p.setStrokeWidth(Math.max(.6f,scale*.7f));p.setShader(new LinearGradient(0,rect.top,0,rect.bottom,
                    new int[]{0xbaffffff,0x17ffffff,0x75ffffff},null,Shader.TileMode.CLAMP));
                cv.drawRoundRect(inner,Math.max(1,r-rim),Math.max(1,r-rim),p);
            }
        }
        return b;
    }
    private static int argb(int alpha,int color){return (Math.max(0,Math.min(255,alpha))<<24)|(color&0xffffff);}
    private static int mix(int a,int b,float f){
        return Color.rgb(Math.round(Color.red(a)*(1-f)+Color.red(b)*f),
            Math.round(Color.green(a)*(1-f)+Color.green(b)*f),Math.round(Color.blue(a)*(1-f)+Color.blue(b)*f));
    }
    private static int blend(int a,int b){return Color.rgb((Color.red(a)+Color.red(b))/2,(Color.green(a)+Color.green(b))/2,(Color.blue(a)+Color.blue(b))/2);}
}
