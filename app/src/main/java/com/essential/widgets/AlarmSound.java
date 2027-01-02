package com.essential.widgets;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.provider.Settings;
import java.util.*;

/** Device-local preferences only. Neither sound selection nor playback changes the system alarm volume. */
final class AlarmSound {
    static final int DEFAULT_SNOOZE=5;
    static boolean valid(int slot){return slot>=0&&slot<AlarmEngine.COUNT;}
    static String uri(Context c,int slot){return valid(slot)?LifeData.get(c,AlarmEngine.k(slot,"toneUri"),""):"";}
    static String title(Context c,int slot){return uri(c,slot).isEmpty()?"System default alarm":LifeData.get(c,AlarmEngine.k(slot,"toneName"),"Custom ringtone");}
    static boolean vibrate(Context c,int slot){return valid(slot)&&LifeData.bool(c,AlarmEngine.k(slot,"vibrate"));}
    static boolean gradual(Context c,int slot){return valid(slot)&&LifeData.bool(c,AlarmEngine.k(slot,"gradual"));}
    static int volume(Context c,int slot){return valid(slot)?LifeData.integer(c,AlarmEngine.k(slot,"volume"),100,0,100):100;}
    static int snooze(Context c,int slot){return valid(slot)?LifeData.integer(c,AlarmEngine.k(slot,"snoozeMin"),DEFAULT_SNOOZE,0,30):0;}
    static void choose(Context c,int slot,Uri uri,String name){
        if(!valid(slot))return;
        if(uri==null||Settings.System.DEFAULT_ALARM_ALERT_URI.equals(uri)){LifeData.put(c,AlarmEngine.k(slot,"toneUri"),"");LifeData.put(c,AlarmEngine.k(slot,"toneName"),"");return;}
        LifeData.put(c,AlarmEngine.k(slot,"toneUri"),uri.toString());
        LifeData.put(c,AlarmEngine.k(slot,"toneName"),name==null||name.trim().isEmpty()?"Custom ringtone":name);
    }
    static AudioAttributes attributes(){return new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();}
    static List<Uri> candidates(Context c,int slot){
        LinkedHashSet<Uri> list=new LinkedHashSet<>();
        String custom=uri(c,slot);
        if(!custom.isEmpty()){Uri u=Uri.parse(custom);if("content".equals(u.getScheme())||"android.resource".equals(u.getScheme()))list.add(u);}
        list.add(Settings.System.DEFAULT_ALARM_ALERT_URI);
        try{list.add(RingtoneManager.getActualDefaultRingtoneUri(c,RingtoneManager.TYPE_ALARM));}catch(RuntimeException ignored){}
        list.add(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));
        try{list.add(RingtoneManager.getValidRingtoneUri(c));}catch(RuntimeException ignored){}
        list.remove(null);return new ArrayList<>(list);
    }
    private AlarmSound(){}
}
