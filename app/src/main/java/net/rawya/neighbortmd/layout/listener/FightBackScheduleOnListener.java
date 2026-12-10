package net.rawya.neighbortmd.layout.listener;

import android.util.Log;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;

import net.rawya.neighbortmd.service.delegate.NeighbortmdServiceDelegate;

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
public class FightBackScheduleOnListener implements CheckBox.OnCheckedChangeListener {

    private static final String LOG_TAG = FightBackScheduleOnListener.class.getName();

    private View rootView;
    private CheckBox view;

    public FightBackScheduleOnListener(View rootView, CheckBox view) {
        this.rootView = rootView;
        this.view = view;

        if (NeighbortmdServiceDelegate.getInstance().getAudioEvent().isFightBackScheduleOn()) {
            this.view.setChecked(true);
        } else {
            this.view.setChecked(false);
        }

        this.view.setOnCheckedChangeListener(this);
    }

    public CheckBox render() {
        return this.view;
    }

    private void process(CheckBox view) {
        Log.d(LOG_TAG, "audioEvent.isFightBackScheduleOn: " + NeighbortmdServiceDelegate.getInstance().getAudioEvent().isFightBackScheduleOn());
    }

    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {
        Log.d(LOG_TAG, "onCheckedChanged: " + checked);

        NeighbortmdServiceDelegate.getInstance().getAudioEvent().setFightBackScheduleOn(checked);
    }
}
