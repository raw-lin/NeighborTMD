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
public class SeekBarGainListener implements SeekBar.OnSeekBarChangeListener {

    private static final String LOG_TAG = SeekBarGainListener.class.getName();

    private View rootView;

    private SeekBar view;

    public SeekBarGainListener(View rootView, SeekBar view) {
        this.rootView = rootView;
        this.view = view;
        this.view.setOnSeekBarChangeListener(this);
    }

    @Override
    public void onProgressChanged(SeekBar widget, int var2, boolean var3) {
        Log.d(LOG_TAG, "onProgressChanged: " + var2 + " " + var3);

        if (true == var3) {
            this.process(widget);
            this.render();
        } else {
            this.render();
        }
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
        double gain = 0;
        int progress = 0;
        double progressMid = view.getMax() / 2.0;
        gain = NeighbortmdServiceDelegate.getInstance().getAudioEvent().getGain();

        gain = 100 * Math.log10(gain);

        progress = (int) Math.round(gain + progressMid);

        Log.d(LOG_TAG, "render audioEvent.getGain: " + NeighbortmdServiceDelegate.getInstance().getAudioEvent().getGain());

        if (progress != view.getProgress()) {
            view.setProgress(progress);
        }

        try {
            DecimalFormat numberFormat = new DecimalFormat("00.00");
            TextView textView = (TextView) this.rootView.getRootView().findViewById(R.id.textViewGain);
            textView.setText("render Gain: " + numberFormat.format(NeighbortmdServiceDelegate.getInstance().getAudioEvent().getGain()));
        } catch (Throwable e) {
            Log.e(LOG_TAG, "", e);
        }
    }

    private void process(SeekBar view) {
        int progress = view.getProgress();
        double progressMid = view.getMax() / 2.0;
        double gain = 0;

        gain = progress - progressMid;
        gain = Math.pow(10, gain / 100.0);

        NeighbortmdServiceDelegate.getInstance().getAudioEvent().setGain(gain);

        Log.d(LOG_TAG, "process audioEvent.getGain: " + NeighbortmdServiceDelegate.getInstance().getAudioEvent().getGain());
    }
}
