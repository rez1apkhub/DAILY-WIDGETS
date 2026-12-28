package com.essential.widgets;

import android.content.Context;
import android.graphics.*;
import android.util.LruCache;

/** Baked optical glass: tinted body, chromatic bevel, caustic rim and specular lighting.
 * No live wallpaper capture and no continuous rendering on the launcher.
 */
final class Glass {
    static final String[] NAMES={"Rainbow","Crystal","Frosted","Obsidian","Golden","Aurora"};
    static final int[][] PALETTES={
        {0xff165f86,0xff373d8c,0xff743b89,0xff67514b},
        {0xff47819e,0xff27455e,0xff607b9a},
        {0xff8babc3,0xff5b738d,0xffa7c6dc},
        {0xff182b46,0xff090f20,0xff313e56},
        {0xffae6a26,0xff4b301e,0xff966536},
        {0xff167a76,0xff255b82,0xff624b93}};
    private static final int[][] RIMS={
        {0xffd0ffff,0xff36e7ff,0xff835dff,0xffff83c5,0xffffdf88,0xff4df2f0,0xffd0ffff},
        {0xffffffff,0xffa7d9fc,0xff63c8e8,0xffd5e5ff,0xfff9ffff,0xff78bad8,0xffffffff},
        {0xffffffff,0xffd3ecff,0xffa6c6e0,0xffdae8fb,0xffffffff,0xff99c1dd,0xffffffff},
        {0xffb1dbff,0xff5388a9,0xff7064b7,0xffb5c6e6,0xff576681,0xff73bac5,0xffb1dbff},
        {0xfffff4ca,0xffffc769,0xffce823e,0xffffe8a4,0xfffff2bd,0xffe89c4b,0xfffff4ca},
        {0xffafffff,0xff4efbd4,0xff4ca3ff,0xffb48aff,0xfff7c3ff,0xff63f8b7,0xffafffff}};
    private static final LruCache<String,Bitmap> CACHE=new LruCache<String,Bitmap>(5*1024*1024){
        @Override protected int sizeOf(String k,Bitmap b){return b.getByteCount();}
    };
    static Bitmap render(Context c,int width,int height,int style){return render(c,width,height,style,75,24,70,55,0,80);}
    static Bitmap render(Context c,int width,int height,int style,int opacity,int radius,int thickness,int shadow,int tint){
        return render(c,width,height,style,opacity,radius,thickness,shadow,tint,80);
    }
    static synchronized Bitmap render(Context c,int width,int height,int style,int opacity,int radius,int thickness,int shadow,int tint,int gloss){
        width=Math.max(48,width);height=Math.max(36,height);style=clamp(style,0,5);
        opacity=clamp(opacity,0,100);thickness=clamp(thickness,0,100);shadow=clamp(shadow,0,100);gloss=clamp(gloss,0,100);
        float scale=Math.min(c.getResources().getDisplayMetrics().density,520f/Math.max(width,height));
        int w=Math.max(1,Math.round(width*scale)),h=Math.max(1,Math.round(height*scale));
        String key="prism2:"+w+":"+h+":"+style+":"+opacity+":"+radius+":"+thickness+":"+shadow+":"+tint+":"+gloss;
        Bitmap hit=CACHE.get(key);if(hit!=null)return hit;
        Bitmap bitmap=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas cv=new Canvas(bitmap);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        float pad=Math.max(2.5f,scale*(3.4f+thickness*.018f));
        RectF body=new RectF(pad,pad,w-pad,h-pad*1.15f);
        if(body.width()<6||body.height()<6)return bitmap;
        float r=Math.max(1f,Math.min(Math.min(body.width(),body.height())*.39f,radius*scale));
        float rim=Math.max(1f,Math.min(Math.min(body.width(),body.height())*.16f,scale*(1.2f+thickness*.056f)));
        int[] rimColors=RIMS[style];
        float glow=gloss/100f;
        // A wide low-alpha chromatic contour adds luminous depth without obscuring wallpaper.
        p.setStyle(Paint.Style.FILL);p.setColor(Color.argb(shadow*125/100,2,5,18));
        p.setShadowLayer(Math.max(1f,scale*4),0,scale*1.8f,p.getColor());
        cv.drawRoundRect(body,r,r,p);p.clearShadowLayer();p.setAlpha(255);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1f,rim*1.50f));
        p.setShader(new SweepGradient(body.centerX(),body.centerY(),alphaColors(rimColors,Math.round(22+glow*46)),null));
        cv.drawRoundRect(body,r,r,p);
        p.setStyle(Paint.Style.FILL);
        int[] colors=PALETTES[style].clone();
        for(int i=0;i<colors.length;i++){
            int col=tint==0?colors[i]:blend(colors[i],tint);
            colors[i]=alpha(col,Math.round(opacity*2.55f));
        }
        p.setShader(new LinearGradient(body.left,body.top,body.right,body.bottom,colors,null,Shader.TileMode.CLAMP));
        cv.drawRoundRect(body,r,r,p);
        // Clip reflections to the optical body. The gradated specular bands are independent
        // of body tint, so even a highly transparent material retains its crystal-like rim.
        Path clip=new Path();clip.addRoundRect(body,r,r,Path.Direction.CW);cv.save();cv.clipPath(clip);
        p.setShader(new LinearGradient(0,body.top,0,body.bottom,
            new int[]{alpha(0xffffffff,Math.round(87*glow)),alpha(0xffffffff,Math.round(14*glow)),
                0x00ffffff,alpha(0xff080c24,Math.round(25*opacity/100f)),alpha(rimColors[4],Math.round(76*glow))},
            new float[]{0,.16f,.43f,.76f,1},Shader.TileMode.CLAMP));
        cv.drawRect(body,p);
        float hotspotRadius=Math.max(1f,Math.min(body.width(),body.height())*.70f);
        p.setShader(new RadialGradient(body.left+rim*1.4f,body.top+rim*.6f,hotspotRadius,
            new int[]{alpha(0xffffffff,Math.round(105*glow)),alpha(rimColors[1],Math.round(42*glow)),0x00ffffff},
            null,Shader.TileMode.CLAMP));cv.drawRect(body,p);
        p.setShader(new RadialGradient(body.right-rim,body.bottom-rim*.4f,hotspotRadius,
            new int[]{alpha(rimColors[4],Math.round(86*glow)),alpha(rimColors[3],Math.round(30*glow)),0x00ffffff},
            null,Shader.TileMode.CLAMP));cv.drawRect(body,p);cv.restore();
        // Chromatic beveled outer wall, sharply defined metallic highlights and inner refraction.
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(rim);
        p.setShader(new SweepGradient(body.centerX(),body.centerY(),alphaColors(rimColors,Math.round(135+glow*110)),null));
        cv.drawRoundRect(body,r,r,p);
        p.setShader(new LinearGradient(body.left,body.top,body.right,body.bottom,
            new int[]{0xeaffffff,alpha(rimColors[1],Math.round(150+glow*90)),
                alpha(rimColors[2],150),alpha(rimColors[4],235),0xf2ffffff},null,Shader.TileMode.CLAMP));
        p.setStrokeWidth(Math.max(.8f,scale*.75f));cv.drawRoundRect(body,r,r,p);
        RectF inner=new RectF(body);inner.inset(rim*.86f,rim*.86f);
        if(inner.width()>4&&inner.height()>4){
            float ri=Math.max(1f,r-rim*.72f);
            p.setStrokeWidth(Math.max(1f,scale*1.2f));
            p.setShader(new LinearGradient(0,inner.top,0,inner.bottom,new int[]{0xC9FFFFFF,0x228DDDFB,0x8B1A2846,0xB8FFFFFF},new float[]{0,.30f,.64f,1},Shader.TileMode.CLAMP));cv.drawRoundRect(inner,ri,ri,p);
            // Narrow specular line at the upper shoulder; no opaque white panel across text.
            p.setShader(new LinearGradient(inner.left,0,inner.right,0,new int[]{0x00ffffff,alpha(0xffffffff,Math.round(225*glow)),alpha(rimColors[1],Math.round(135*glow)),0x00ffffff},null,Shader.TileMode.CLAMP));
            p.setStrokeWidth(Math.max(1f,scale));p.setStrokeCap(Paint.Cap.ROUND);
            float x1=inner.left+ri*.6f,x2=inner.right-ri*.6f;
            if(x2>x1)cv.drawLine(x1,inner.top,x2,inner.top,p);
        }
        p.setShader(null);
        CACHE.put(key,bitmap);return bitmap;
    }
    private static int clamp(int v,int a,int b){return Math.max(a,Math.min(b,v));}
    private static int alpha(int color,int a){return (clamp(a,0,255)<<24)|(color&0xffffff);}
    private static int[] alphaColors(int[] source,int a){int[] c=source.clone();for(int i=0;i<c.length;i++)c[i]=alpha(c[i],a);return c;}
    private static int blend(int a,int b){return Color.rgb((Color.red(a)+Color.red(b))/2,(Color.green(a)+Color.green(b))/2,(Color.blue(a)+Color.blue(b))/2);}
}
