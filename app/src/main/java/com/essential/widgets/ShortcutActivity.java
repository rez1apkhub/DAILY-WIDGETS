package com.essential.widgets;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;
public class ShortcutActivity extends Activity {
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        int code=getIntent().getIntExtra("code",10);
        if(code==12){
            if(!LockAccess.lock(this))startActivity(LifeWidgets.config(this,"lock",-1));
            finish();return;
        }
        Intent i;
        switch(code){
        case 1:i=new Intent(Settings.ACTION_WIFI_SETTINGS);break;
        case 2:i=new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);break;
        case 3:i=new Intent(Settings.ACTION_DISPLAY_SETTINGS);break;
        case 8:i=new Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA);break;
        case 9:case 13:i=new Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS);break;
        case 11:i=Intent.makeMainSelectorActivity(Intent.ACTION_MAIN,Intent.CATEGORY_APP_MUSIC);break;
        default:i=new Intent(Settings.ACTION_SETTINGS);
        }
        try{startActivity(i);}catch(Exception e){Toast.makeText(this,"No compatible app installed",Toast.LENGTH_SHORT).show();}
        finish();
    }
}
