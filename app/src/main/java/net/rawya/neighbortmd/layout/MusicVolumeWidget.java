package net.rawya.neighbortmd.layout;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.util.Log;
import android.widget.RemoteViews;

import net.rawya.neighbortmd.R;
import net.rawya.neighbortmd.util.AppUtil;

/**
 * Copyright (c) RawYa HOME. All rights reserved.
 * <pre>
 * $Author: rawlin $
 * $Revision: 1.1.1.1 $
 * $Date: 2016/11/13 16:05:20 $
 *
 * Description: $RCSfile: AudioUtil.java,v $
 * </pre>
 */
public class MusicVolumeWidget extends AppWidgetProvider {

    private static final String LOG_TAG = MusicVolumeWidget.class.getName();

    private static final String[] MUSIC_VOLUME_WIDGET_CLICKED = new String[]{"0", "2"};

    static void updateAppWidget(Context context, AppWidgetManager appWidgetManager,
                                int appWidgetId) {

        Log.d(LOG_TAG, "updateAppWidget: ");

        // CharSequence widgetText = context.getString(R.string.appwidget_text);
        // Construct the RemoteViews object
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.music_volume_widget);

        // Instruct the widget manager to update the widget
        appWidgetManager.updateAppWidget(appWidgetId, remoteViews);

    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        Log.d(LOG_TAG, "onUpdate: ");

        // There may be multiple widgets active, so update all of them
        for (int appWidgetId : appWidgetIds) {
            ///updateAppWidget(context, appWidgetManager, appWidgetId);
        }

        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.music_volume_widget);

        //remoteViews.setInt(R.id.progressBarWidgetMusicVolume, );

        {
            RemoteViews emoteViews = new RemoteViews(context.getPackageName(), R.id.progressBarWidgetMusicVolume);
            Log.d(LOG_TAG, "onUpdate: " + emoteViews.getClass());

        }

//        {
//            TextView textView = new TextView(this);
//            textView.setId((int)999);
//
//            textView.setText("test");
//
//            textView.setLayoutParams(new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT));
//            mLayout.addView(textView, 1);
//        }

        if (true) {
            // OK
            ComponentName musicVolumeWidget = new ComponentName(context, MusicVolumeWidget.class);

            //  Attach an on-click listener to the progressBarWidgetMusicVolume
            remoteViews.setOnClickPendingIntent(R.id.progressBarWidgetMusicVolume, this.getPendingSelfIntent(context, MusicVolumeWidget.MUSIC_VOLUME_WIDGET_CLICKED[0]));
            appWidgetManager.updateAppWidget(musicVolumeWidget, remoteViews);
        }

        if (true) {
            // OK
            ComponentName musicVolumeWidget = new ComponentName(context, MusicVolumeWidget.class);

            //  Attach an on-click listener to the progressBarWidgetMusicVolume
            remoteViews.setOnClickPendingIntent(R.id.progressBar, this.getPendingSelfIntent(context, MusicVolumeWidget.MUSIC_VOLUME_WIDGET_CLICKED[1]));
            appWidgetManager.updateAppWidget(musicVolumeWidget, remoteViews);
        }
    }

    @Override
    public void onEnabled(Context context) {
        Log.d(LOG_TAG, "onEnabled: ");
        // Enter relevant functionality for when the first widget is created
    }

    @Override
    public void onDisabled(Context context) {
        Log.d(LOG_TAG, "onDisabled: ");
        // Enter relevant functionality for when the last widget is disabled
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);

        Log.d(LOG_TAG, "onReceive: " + intent.getAction());

        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);

//        int appWidgetIds[] = appWidgetManager.getAppWidgetIds(
//                new ComponentName(context, MusicVolumeWidget.class));
//        appWidgetManager.notifyAppWidgetViewDataChanged(appWidgetIds, R.id.progressBarWidgetMusicVolume);

        int volumeIndex = 0;

        //ProgressBar widget = (ProgressBar) intent.get

        for (int i = 0; i < MusicVolumeWidget.MUSIC_VOLUME_WIDGET_CLICKED.length; i++) {
            if (MusicVolumeWidget.MUSIC_VOLUME_WIDGET_CLICKED[i].equals(intent.getAction())) {
                volumeIndex = i;
            }
        }

        AudioManager audioManager = (AudioManager) AppUtil.getContext().getSystemService(Context.AUDIO_SERVICE);
        int volumeMax = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int volume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        int volumePlus = 0;

        if (0 == volumeIndex) {
            if (0 == volume) {
                volumePlus = +1;
            } else if (0 < volume) {
                volumePlus = -1;
            }
        } else if (volume == volumeIndex) {
            volumePlus = +1;
        } else if (volume < volumeIndex) {
            volumePlus = +1;
        } else if (volumeIndex < volume) {
            volumePlus = -1;
        }

        if (volumeMax < (volume + volumePlus)) {
            volumePlus = 0;
        }

        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, volume + volumePlus, 0);
    }

    protected PendingIntent getPendingSelfIntent(Context context, String action) {
        Intent intent = new Intent(context, MusicVolumeWidget.class);
        intent.setAction(action);

        return PendingIntent.getBroadcast(context, 0, intent, 0);
    }
}

