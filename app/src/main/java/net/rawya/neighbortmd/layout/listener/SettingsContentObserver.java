package net.rawya.neighbortmd.layout.listener;

import android.content.Context;
import android.database.ContentObserver;
import android.media.AudioManager;
import android.os.Handler;
import android.util.Log;

import net.rawya.neighbortmd.util.AppUtil;

/**
 * Copyright (c) RawYa HOME. All rights reserved.
 * <pre>
 * $Author:$
 * $Revision: $
 * $Date:  $
 *
 * Description: $RCSfile: $
 * </pre>
 */
public class SettingsContentObserver extends ContentObserver {

    private static final String LOG_TAG = SettingsContentObserver.class.getName();

    private int previousVolume;

    public SettingsContentObserver(Handler handler) {
        super(handler);

        AudioManager audio = (AudioManager) AppUtil.getContext().getSystemService(Context.AUDIO_SERVICE);
        previousVolume = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
    }

    @Override
    public boolean deliverSelfNotifications() {
        Log.d(LOG_TAG, "ContentObserver deliverSelfNotifications");

        return super.deliverSelfNotifications();
    }

    @Override
    public void onChange(boolean selfChange) {
        super.onChange(selfChange);

        AudioManager audio = (AudioManager) AppUtil.getContext().getSystemService(Context.AUDIO_SERVICE);
        int currentVolume = audio.getStreamVolume(AudioManager.STREAM_MUSIC);

        int delta = previousVolume - currentVolume;

        if (delta > 0) {
            Log.d(LOG_TAG, "ContentObserver onStartTrackingTouch: Decreased");
            previousVolume = currentVolume;
        } else if (delta < 0)
            Log.d(LOG_TAG, "ContentObserver onStartTrackingTouch: Increased");
        previousVolume = currentVolume;
    }
}

