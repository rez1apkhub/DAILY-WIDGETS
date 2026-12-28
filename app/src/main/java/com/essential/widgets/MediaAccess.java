package com.essential.widgets;

import android.content.ComponentName;
import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.service.notification.NotificationListenerService;
import java.util.List;

/** Optional permission. Never reads or stores notification text. */
public class MediaAccess extends NotificationListenerService {
    private MediaSessionManager manager;
    private MediaController active;
    private final MediaController.Callback callback=new MediaController.Callback(){
        @Override public void onMetadataChanged(MediaMetadata data){refresh();}
        @Override public void onPlaybackStateChanged(PlaybackState state){refresh();}
        @Override public void onSessionDestroyed(){attach(null);}
    };
    private final MediaSessionManager.OnActiveSessionsChangedListener listener=controllers->attach(pick(controllers));
    static MediaController pick(List<MediaController> list){
        if(list==null||list.isEmpty())return null;
        for(MediaController m:list){PlaybackState s=m.getPlaybackState();if(s!=null&&s.getState()==PlaybackState.STATE_PLAYING)return m;}
        return list.get(0);
    }
    static MediaController current(Context c){
        try{return pick(((MediaSessionManager)c.getSystemService(Context.MEDIA_SESSION_SERVICE)).getActiveSessions(new ComponentName(c,MediaAccess.class)));}
        catch(Exception e){return null;}
    }
    private void refresh(){Base.refresh(this,Extra.MusicCard.class);}
    private void attach(MediaController next){
        if(active!=null)active.unregisterCallback(callback);
        active=next;if(active!=null)active.registerCallback(callback);refresh();
    }
    @Override public void onListenerConnected(){
        manager=(MediaSessionManager)getSystemService(MEDIA_SESSION_SERVICE);
        try{manager.addOnActiveSessionsChangedListener(listener,new ComponentName(this,MediaAccess.class));attach(current(this));}catch(Exception e){refresh();}
    }
    @Override public void onListenerDisconnected(){
        if(manager!=null)manager.removeOnActiveSessionsChangedListener(listener);
        if(active!=null)active.unregisterCallback(callback);active=null;refresh();
    }
    @Override public void onDestroy(){if(manager!=null)manager.removeOnActiveSessionsChangedListener(listener);if(active!=null)active.unregisterCallback(callback);super.onDestroy();}
}
