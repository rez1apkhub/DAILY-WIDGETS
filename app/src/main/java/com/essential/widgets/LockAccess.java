package com.essential.widgets;

import android.accessibilityservice.AccessibilityService;
import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.view.accessibility.AccessibilityEvent;

/** Optional lock-only service. It neither subscribes to UI events nor retrieves window content. */
public final class LockAccess extends AccessibilityService {
    private static volatile LockAccess active;
    @Override protected void onServiceConnected(){
        super.onServiceConnected();active=this;Base.refresh(this,LifeWidgets.LockCard.class);
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) { /* No observation. */ }
    @Override public void onInterrupt() { }
    @Override public boolean onUnbind(Intent intent){
        if(active==this)active=null;
        Base.refresh(this,LifeWidgets.LockCard.class);return super.onUnbind(intent);
    }
    @Override public void onDestroy(){if(active==this)active=null;super.onDestroy();}
    static boolean normalReady(){return Build.VERSION.SDK_INT>=28&&active!=null;}
    static boolean secureMode(Context c){return "secure".equals(LifeData.get(c,"lockMode","normal"));}
    static boolean ready(Context c){return secureMode(c)?LifeWidgets.adminEnabled(c):normalReady();}
    static String status(Context c){
        if(secureMode(c))return LifeWidgets.adminEnabled(c)?"Secure mode • PIN/password required after lock":"Secure mode • Device Admin setup required";
        if(Build.VERSION.SDK_INT<28)return "Normal mode needs Android 9 or later";
        return normalReady()?"Normal mode • system lock ready":"Normal mode • enable the lock-only Accessibility service";
    }
    static boolean lock(Context c){
        try {
            if(secureMode(c)){
                if(!LifeWidgets.adminEnabled(c))return false;
                DevicePolicyManager d=(DevicePolicyManager)c.getSystemService(Context.DEVICE_POLICY_SERVICE);
                if(d==null)return false;d.lockNow();return true;
            }
            LockAccess service=active;
            return Build.VERSION.SDK_INT>=28&&service!=null&&service.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
        }catch(RuntimeException e){return false;}
    }
}
