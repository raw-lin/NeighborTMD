package net.rawya.neighbortmd.layout.listener;

import android.util.Log;
import android.view.View;
import android.widget.Button;

import net.rawya.dsp.util.AudioEvent;
import net.rawya.neighbortmd.R;
import net.rawya.neighbortmd.service.delegate.NeighbortmdServiceDelegate;
import net.rawya.neighbortmd.util.MonitorThread;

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
public class ButtonFightBackListener implements Button.OnClickListener {

    private static final String LOG_TAG = ButtonFightBackListener.class.getName();

    private View rootView;

    private Button view;
    private Thread fightBackThread;

    public ButtonFightBackListener(View rootView, Button view) {
        this.rootView = rootView;
        this.view = (Button) rootView.findViewById(R.id.buttonFightBackForce);
        view.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        Log.d(LOG_TAG, "Starting forced fight-back playback");
        if (fightBackThread != null && fightBackThread.isAlive()) {
            Log.w(LOG_TAG, "Fight-back playback is already running");
            return;
        }

        AudioEvent audioEvent = NeighbortmdServiceDelegate.getInstance().getAudioEvent();
        fightBackThread = new Thread(
                () -> new MonitorThread(audioEvent).playFightBackNow(),
                "FightBackPlayback");
        fightBackThread.start();
    }

    public void render() {
        if (NeighbortmdServiceDelegate.getInstance().getAudioEvent().isFightBack()) {
            //widget.setBackgroundColor(Color.RED);
        }

    }
}
