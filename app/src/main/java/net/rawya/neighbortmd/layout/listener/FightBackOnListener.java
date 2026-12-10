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
public class FightBackOnListener implements CheckBox.OnCheckedChangeListener {

    private static final String LOG_TAG = FightBackOnListener.class.getName();

    private View rootView;
    private CheckBox view;

    public FightBackOnListener(View rootView, CheckBox view) {
        this.rootView = rootView;
        this.view = view;

        if (NeighbortmdServiceDelegate.getInstance().getAudioEvent().isFightBackOn()) {
            this.view.setChecked(true);
        } else {
            this.view.setChecked(false);
        }

        this.view.setOnCheckedChangeListener(this);
    }

    public CheckBox render() {

        return view;
    }

    private void process() {
        Log.d(LOG_TAG, "audioEvent.isFightBackOn: " + NeighbortmdServiceDelegate.getInstance().getAudioEvent().isFightBackOn());
    }

    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {
        Log.d(LOG_TAG, "onCheckedChanged: " + checked);

        if (checked != NeighbortmdServiceDelegate.getInstance().getAudioEvent().isFightBackOn()) {
            NeighbortmdServiceDelegate.getInstance().getAudioEvent().setFightBackOn(checked);
        }
    }
}
