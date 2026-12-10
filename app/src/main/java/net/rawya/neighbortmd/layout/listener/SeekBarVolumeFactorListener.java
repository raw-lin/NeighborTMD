package net.rawya.neighbortmd.layout.listener;

import android.util.Log;
import android.view.View;
import android.widget.SeekBar;
import android.widget.TextView;

import net.rawya.neighbortmd.R;
import net.rawya.neighbortmd.service.delegate.NeighbortmdServiceDelegate;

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
public class SeekBarVolumeFactorListener implements SeekBar.OnSeekBarChangeListener {

    private static final String LOG_TAG = SeekBarVolumeFactorListener.class.getName();

    private View rootView;
    private SeekBar view;

    public SeekBarVolumeFactorListener(View rootView, SeekBar view) {
        this.rootView = rootView;
        this.view = view;

        this.view.setOnSeekBarChangeListener(this);
    }

    public void onProgressChanged(SeekBar widget, int var2, boolean var3) {

        Log.d(LOG_TAG, "onProgressChanged: " + var2 + " " + var3);

        this.process();
        this.render();
    }

    public void onStartTrackingTouch(SeekBar var1) {
        Log.d(LOG_TAG, "onStartTrackingTouch: ");
    }

    public void onStopTrackingTouch(SeekBar var1) {
        Log.d(LOG_TAG, "onStartTrackingTouch: ");

    }

    public void render() {

        Log.d(LOG_TAG, "audioEvent.getVolumeFactor: " + NeighbortmdServiceDelegate.getInstance().getAudioEvent().getVolumeFactor());
        view.setProgress((int) NeighbortmdServiceDelegate.getInstance().getAudioEvent().getVolumeFactor());

        try {
            DecimalFormat numberFormat = new DecimalFormat("00");
            numberFormat.setNegativePrefix("-");
            numberFormat.setPositivePrefix("+");

            TextView textView = (TextView) this.rootView.getRootView().findViewById(R.id.textViewVolumeFactor);
            textView.setText("Vol Factor: " + numberFormat.format(NeighbortmdServiceDelegate.getInstance().getAudioEvent().getVolumeFactor()));
        } catch (Throwable e) {
            Log.e(LOG_TAG, "", e);
        }
    }

    public void process() {

        int volumeFactor = view.getProgress();
        double retVolumeFactor = volumeFactor;
        NeighbortmdServiceDelegate.getInstance().getAudioEvent().setVolumeFactor(retVolumeFactor);
    }
}
