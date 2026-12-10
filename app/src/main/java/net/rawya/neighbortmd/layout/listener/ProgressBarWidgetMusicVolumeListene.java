package net.rawya.neighbortmd.layout.listener;

import android.content.Context;
import android.media.AudioManager;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ProgressBar;

import net.rawya.neighbortmd.R;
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

public class ProgressBarWidgetMusicVolumeListene implements ProgressBar.OnTouchListener {

    private static final String LOG_TAG = ProgressBarWidgetMusicVolumeListene.class.getName();

    public final static int RESOURCE = R.id.progressBarWidgetMusicVolume;

    private ProgressBar widget;

    private int volumeMax;

    public ProgressBarWidgetMusicVolumeListene(ProgressBar widget) {
        this.widget = widget;

        AudioManager audioManager = (AudioManager) AppUtil.getContext().getSystemService(Context.AUDIO_SERVICE);
        this.volumeMax = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);

        if (null != this.widget) {
            //this.widget.setMax(volumeMax);
        }


    }

    public void render() {

    }

    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        Log.d(LOG_TAG, "onTouch: " + motionEvent.getYPrecision());

        return false;
    }
}
