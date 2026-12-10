package net.rawya.neighbortmd.layout.listener;

import android.util.Log;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.SeekBar;

import net.rawya.neighbortmd.service.delegate.NeighbortmdServiceDelegate;
import net.rawya.neighbortmd.service.sto.NoiseSTO;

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
public class CheckBoxNoiseRecordPatternListener implements CheckBox.OnCheckedChangeListener {

    private static final String LOG_TAG = CheckBoxNoiseRecordPatternListener.class.getName();

    private View rootView;

    private CheckBox view;

    private NoiseSTO item;

    private int position;

    public CheckBoxNoiseRecordPatternListener(View rootView, CheckBox view, int position) {
        this.rootView = rootView;
        this.view = view;
        this.position = position;

        view.setOnCheckedChangeListener(this);
    }

    public CheckBox render() {
        return this.view;
    }

    private void process(SeekBar view) {
        Log.d(LOG_TAG, "audioEvent.isOnlyFilterLowerBin: " + NeighbortmdServiceDelegate.getInstance().getAudioEvent().isOnlyFilterLowerBin());
    }

    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {
        Log.d(LOG_TAG, "onCheckedChanged: " + checked + ", " + this.position);

//        NoiseSTO noiseSTO = NoiseRecordAdapter.getInstance().find(this.position);
//        noiseSTO.setPattern(checked);
//        NoiseRecordAdapter.getInstance().update(this.position, noiseSTO);

        //NoiseRecordAdapter.getInstance().notifyDataSetChanged();
    }
}
