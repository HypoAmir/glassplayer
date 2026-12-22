package com.example.tgglass;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.view.KeyEvent;
import android.widget.RemoteViews;

public class GlassWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) { refresh(c); }

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        int key = i.getIntExtra("key", 0);
        if (key == 0) return;
        AudioManager audio = c.getSystemService(AudioManager.class);
        MediaController mc = MediaListener.controller;
        if (mc == null) {
            audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, key));
            audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, key));
        } else if (key == KeyEvent.KEYCODE_MEDIA_NEXT) {
            mc.getTransportControls().skipToNext();
        } else if (key == KeyEvent.KEYCODE_MEDIA_PREVIOUS) {
            mc.getTransportControls().skipToPrevious();
        } else if (playing(mc)) {
            mc.getTransportControls().pause();
        } else {
            mc.getTransportControls().play();
        }
    }

    static boolean playing(MediaController mc) {
        PlaybackState s = mc.getPlaybackState();
        return s != null && s.getState() == PlaybackState.STATE_PLAYING;
    }

    static PendingIntent press(Context c, int key) {
        Intent i = new Intent(c, GlassWidget.class).setAction("press" + key).putExtra("key", key);
        return PendingIntent.getBroadcast(c, key, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void refresh(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        v.setOnClickPendingIntent(R.id.prev, press(c, KeyEvent.KEYCODE_MEDIA_PREVIOUS));
        v.setOnClickPendingIntent(R.id.play, press(c, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
        v.setOnClickPendingIntent(R.id.next, press(c, KeyEvent.KEYCODE_MEDIA_NEXT));
        MediaController mc = MediaListener.controller;
        if (mc != null) {
            MediaMetadata d = mc.getMetadata();
            if (d != null) {
                v.setTextViewText(R.id.title, d.getText(MediaMetadata.METADATA_KEY_TITLE));
                v.setTextViewText(R.id.artist, d.getText(MediaMetadata.METADATA_KEY_ARTIST));
                Bitmap art = d.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
                if (art != null) v.setImageViewBitmap(R.id.art, Bitmap.createScaledBitmap(art, 192, 192, true));
            }
            v.setImageViewResource(R.id.play,
                    playing(mc) ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play);
        }
        AppWidgetManager.getInstance(c).updateAppWidget(new ComponentName(c, GlassWidget.class), v);
    }
}
