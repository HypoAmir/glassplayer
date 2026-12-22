package com.example.tgglass;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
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

    // The blurred cover becomes the widget's own frosted glass
    static Bitmap frosted(Bitmap art) {
        int w = 480, h = 220;
        Bitmap tiny = Bitmap.createScaledBitmap(art, 12, 12, true);
        Bitmap mid = Bitmap.createScaledBitmap(tiny, 48, 48, true);
        Bitmap soft = Bitmap.createScaledBitmap(mid, w, w, true);

        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        BitmapShader shader = new BitmapShader(soft, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        Matrix m = new Matrix();
        m.setTranslate(0, (h - w) / 2f);
        shader.setLocalMatrix(m);
        paint.setShader(shader);
        canvas.drawRoundRect(0, 0, w, h, 52, 52, paint);

        // Tint keeps white text readable on bright covers
        paint.setShader(new LinearGradient(0, 0, w, h, 0x40101425, 0x99101425, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(0, 0, w, h, 52, 52, paint);

        // Glossy reflection
        paint.setShader(new LinearGradient(0, 0, 0, h * 0.5f, 0x55FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(6, 4, w - 6, h * 0.5f, 46, 46, paint);

        // Bright glass edge
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3);
        paint.setShader(new LinearGradient(0, 0, w, h,
                new int[] {0xEEFFFFFF, 0x22FFFFFF, 0xAAFFFFFF}, null, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(1.5f, 1.5f, w - 1.5f, h - 1.5f, 51, 51, paint);
        return out;
    }

    // Crops the cover to a circle and shades it like a glass ball
    static Bitmap sphere(Bitmap art) {
        int size = 192;
        float r = size / 2f;
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

        int side = Math.min(art.getWidth(), art.getHeight());
        int x = (art.getWidth() - side) / 2, y = (art.getHeight() - side) / 2;
        Bitmap square = Bitmap.createScaledBitmap(Bitmap.createBitmap(art, x, y, side, side), size, size, true);
        paint.setShader(new BitmapShader(square, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        canvas.drawCircle(r, r, r, paint);

        // Darker edges give the round, 3D look
        paint.setShader(new RadialGradient(r * 0.8f, r * 0.7f, r * 1.35f,
                new int[] {0x00000000, 0x22000000, 0xB0000000},
                new float[] {0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(r, r, r, paint);

        // Light reflection at the top
        paint.setShader(new LinearGradient(0, size * 0.04f, 0, size * 0.45f,
                0xAAFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        canvas.drawOval(size * 0.18f, size * 0.04f, size * 0.82f, size * 0.45f, paint);

        paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3);
        paint.setColor(0x88FFFFFF);
        canvas.drawCircle(r, r, r - 1.5f, paint);
        return out;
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
                if (art != null) v.setImageViewBitmap(R.id.art, sphere(art));
                if (art != null) v.setImageViewBitmap(R.id.bg, frosted(art));
            }
            v.setImageViewResource(R.id.play,
                    playing(mc) ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play);
        }
        v.setViewVisibility(R.id.eq,
                mc != null && playing(mc) ? android.view.View.VISIBLE : android.view.View.GONE);
        AppWidgetManager.getInstance(c).updateAppWidget(new ComponentName(c, GlassWidget.class), v);
    }
}
