package com.essential.widgets;

import android.content.Context;
import android.content.Intent;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.BatteryManager;
import android.os.Environment;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.StatFs;
import android.widget.RemoteViews;
import android.widget.Toast;

import java.util.Locale;

public class SystemWidget extends Base {
    private static final String TORCH = "com.essential.widgets.TORCH";
    private static final String REFRESH = "com.essential.widgets.SYSTEM";

    private static final int[] LAYOUTS = {
            R.layout.widget_system_0, R.layout.widget_system_1, R.layout.widget_system_2, R.layout.widget_system_3};

    @Override
    RemoteViews build(Context c, int width, int height) {
        RemoteViews v = new RemoteViews(c.getPackageName(), LAYOUTS[theme(c)]);
        BatteryManager battery = (BatteryManager) c.getSystemService(Context.BATTERY_SERVICE);
        v.setTextViewText(R.id.battery,
                battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) + "%\nBattery");
        long free = new StatFs(Environment.getDataDirectory().getPath()).getAvailableBytes();
        v.setTextViewText(R.id.storage, String.format(Locale.getDefault(), "%.1f GB\nFree", free / 1e9));
        boolean on = prefs(c).getBoolean("torch", false);
        if(width<190){for(int id:new int[]{R.id.battery,R.id.storage,R.id.torch})v.setTextViewTextSize(id,2,width<145?8:10);}
        v.setTextViewText(R.id.torch, width<155?(on?"🔦\nON":"🔦\nOFF"):(on?"🔦\nTorch on":"🔦\nTorch off"));
        v.setTextColor(R.id.torch, on ? 0xFFFFFFFF : accent(c));
        v.setOnClickPendingIntent(R.id.battery, tap(c, REFRESH, 1));
        v.setOnClickPendingIntent(R.id.storage, tap(c, REFRESH, 1));
        v.setOnClickPendingIntent(R.id.torch, tap(c, TORCH, 2));
        return v;
    }

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (REFRESH.equals(i.getAction())) refresh(c, SystemWidget.class);
        if (TORCH.equals(i.getAction())) toggleTorch(c.getApplicationContext());
    }

    /** Asks the phone for the real torch state first, then switches it. */
    private void toggleTorch(final Context c) {
        final CameraManager cameras = (CameraManager) c.getSystemService(Context.CAMERA_SERVICE);
        final String camera = flashCamera(cameras);
        if (camera == null) {
            Toast.makeText(c, "No flash found", Toast.LENGTH_SHORT).show();
            return;
        }
        final PendingResult result = goAsync();
        final HandlerThread thread = new HandlerThread("torch");
        thread.start();
        CameraManager.TorchCallback callback = new CameraManager.TorchCallback() {
            private boolean done;

            @Override
            public void onTorchModeChanged(String id, boolean enabled) {
                if (done || !id.equals(camera)) return;
                done = true;
                cameras.unregisterTorchCallback(this);
                try {
                    cameras.setTorchMode(camera, !enabled);
                    prefs(c).edit().putBoolean("torch", !enabled).apply();
                    refresh(c, SystemWidget.class);
                } catch (Exception e) {
                    new Handler(c.getMainLooper()).post(
                            () -> Toast.makeText(c, "Torch is busy", Toast.LENGTH_SHORT).show());
                } finally {
                    result.finish();
                    thread.quitSafely();
                }
            }
            @Override public void onTorchModeUnavailable(String id) {
                if(done||!id.equals(camera))return;done=true;
                cameras.unregisterTorchCallback(this);result.finish();thread.quitSafely();
            }
        };
        Handler handler=new Handler(thread.getLooper());
        try{cameras.registerTorchCallback(callback, handler);}
        catch(Exception e){result.finish();thread.quitSafely();return;}
        handler.postDelayed(()->{
            if(thread.isAlive()){cameras.unregisterTorchCallback(callback);try{result.finish();}catch(Exception ignored){}thread.quitSafely();}
        },3000);
    }

    private static String flashCamera(CameraManager cameras) {
        try {
            for (String id : cameras.getCameraIdList()) {
                Boolean flash = cameras.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                if (flash != null && flash) return id;
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }
}
