package com.example.tgglass;

import android.content.ComponentName;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.service.notification.NotificationListenerService;
import java.util.List;

public class MediaListener extends NotificationListenerService {
    static MediaController controller;
    private MediaSessionManager manager;

    private final MediaController.Callback callback = new MediaController.Callback() {
        @Override public void onPlaybackStateChanged(PlaybackState s) { GlassWidget.refresh(MediaListener.this); }
        @Override public void onMetadataChanged(MediaMetadata m) { GlassWidget.refresh(MediaListener.this); }
        @Override public void onSessionDestroyed() { attach(null); }
    };

    private final MediaSessionManager.OnActiveSessionsChangedListener sessions = this::pick;

    @Override
    public void onListenerConnected() {
        ComponentName me = new ComponentName(this, MediaListener.class);
        manager = getSystemService(MediaSessionManager.class);
        manager.addOnActiveSessionsChangedListener(sessions, me);
        pick(manager.getActiveSessions(me));
    }

    @Override
    public void onListenerDisconnected() {
        if (manager != null) manager.removeOnActiveSessionsChangedListener(sessions);
        attach(null);
    }

    // Only Telegram (including common forks) and Telegram X
    private void pick(List<MediaController> list) {
        MediaController found = null;
        if (list != null) {
            for (MediaController c : list) {
                String p = c.getPackageName();
                if (p.startsWith("org.telegram") || p.equals("org.thunderdog.challegram")) {
                    found = c;
                    break;
                }
            }
        }
        attach(found);
    }

    private void attach(MediaController c) {
        if (controller != null) controller.unregisterCallback(callback);
        controller = c;
        if (c != null) c.registerCallback(callback);
        GlassWidget.refresh(this);
    }
}
