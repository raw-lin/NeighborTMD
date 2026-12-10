package net.rawya.neighbortmd.layout.listener;

import android.content.Context;
import android.database.ContentObserver;
import android.media.AudioManager;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.SeekBar;
import android.widget.TextView;

import net.rawya.neighbortmd.R;

import java.text.DecimalFormat;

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
public class SeekBarVolumeListener extends ContentObserver implements SeekBar.OnSeekBarChangeListener {

    private static final String LOG_TAG = SeekBarVolumeListener.class.getName();

    private View rootView;

    private SeekBar view;

    public SeekBarVolumeListener(View rootView, SeekBar view) {
        super(new Handler());
        this.rootView = rootView;
        this.view = view;

        this.rootView.getContext().getContentResolver().registerContentObserver(android.provider.Settings.System.CONTENT_URI, true, this);

        AudioManager audioManager = (AudioManager) rootView.getContext().getSystemService(Context.AUDIO_SERVICE);
        int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        Log.d(LOG_TAG, "maxVolume: " + maxVolume);

        view.setMax(maxVolume);
        view.setOnSeekBarChangeListener(this);
        this.render();
    }

    @Override
    public void onProgressChanged(SeekBar widget, int progress, boolean fromUser) {

        Log.d(LOG_TAG, "onProgressChanged: " + progress + " " + fromUser);

        this.process(widget);
    }

    @Override
    public void onStartTrackingTouch(SeekBar var1) {
        Log.d(LOG_TAG, "onStartTrackingTouch: ");
    }

    @Override
    public void onStopTrackingTouch(SeekBar var1) {
        Log.d(LOG_TAG, "onStartTrackingTouch: ");

    }

    public void render() {

        AudioManager audioManager = (AudioManager) this.rootView.getContext().getSystemService(Context.AUDIO_SERVICE);
        int volume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);

        Log.d(LOG_TAG, "volume: " + volume + ", " + view.getProgress());

        if (volume != this.view.getProgress()) {
            this.view.setProgress(volume);
        }

        try {
            DecimalFormat numberFormat = new DecimalFormat("00");
            numberFormat.setNegativePrefix("-");
            numberFormat.setPositivePrefix("+");

            TextView textView = (TextView) this.rootView.getRootView().findViewById(R.id.textViewVolume);
            textView.setText("Volume: " + numberFormat.format(volume));
        } catch (Exception e) {
            Log.e(LOG_TAG, "", e);
        }
    }

    public void process(SeekBar view) {
        int progress = view.getProgress();

        AudioManager audioManager = (AudioManager) view.getContext().getSystemService(Context.AUDIO_SERVICE);
        int volume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);

        if (volume != progress) {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, progress, AudioManager.FLAG_SHOW_UI);
        }
    }

    @Override
    public boolean deliverSelfNotifications() {
        Log.d(LOG_TAG, "deliverSelfNotifications");

        return super.deliverSelfNotifications();
    }

    @Override
    public void onChange(boolean selfChange) {
        Log.d(LOG_TAG, "onChange: " + selfChange);

        super.onChange(selfChange);

        this.render();
    }
}
