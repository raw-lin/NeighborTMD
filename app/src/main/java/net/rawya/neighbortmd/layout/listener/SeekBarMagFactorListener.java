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
public class SeekBarMagFactorListener implements SeekBar.OnSeekBarChangeListener {

    private static final String LOG_TAG = SeekBarMagFactorListener.class.getName();

    private View rootView;

    private SeekBar view;

    public SeekBarMagFactorListener(View rootView, SeekBar view) {
        this.rootView = rootView;
        this.view = view;
        this.view.setOnSeekBarChangeListener(this);
    }

    @Override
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

    public SeekBar render() {
        double magFactor = 0;
        magFactor = NeighbortmdServiceDelegate.getInstance().getAudioEvent().getMagnitudeFactor();
        Log.d(LOG_TAG, "magFactor: " + magFactor);

        int progress = (int) Math.round(magFactor);
        if (progress != view.getProgress()) {
            view.setProgress(progress);
        }

        try {
            DecimalFormat numberFormat = new DecimalFormat("000");

            TextView textView = (TextView) this.rootView.getRootView().findViewById(R.id.textViewMagFactor);
            textView.setText("Mag. Factor: " + numberFormat.format(magFactor));
        } catch (Throwable e) {
            Log.e(LOG_TAG, "", e);
        }

        return this.view;
    }

    public void process() {
        int magFactor = view.getProgress();
        double retMagFactor = magFactor;
        NeighbortmdServiceDelegate.getInstance().getAudioEvent().setMagnitudeFactor(retMagFactor);
    }
}
