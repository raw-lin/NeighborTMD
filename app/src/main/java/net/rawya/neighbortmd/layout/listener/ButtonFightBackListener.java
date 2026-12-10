package net.rawya.neighbortmd.layout.listener;

import android.util.Log;
import android.view.View;
import android.widget.Button;

import net.rawya.neighbortmd.R;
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
public class ButtonFightBackListener implements Button.OnClickListener {

    private static final String LOG_TAG = ButtonFightBackListener.class.getName();

    private View rootView;

    private Button view;

    public ButtonFightBackListener(View rootView, Button view) {
        this.rootView = rootView;
        this.view = (Button) rootView.findViewById(R.id.buttonFightBackForce);
        view.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        Log.d(ButtonFightBackListener.LOG_TAG, "onClick: ");
        NeighbortmdServiceDelegate.getInstance().getAudioEvent().setFightBackForce(true);

        this.render();
    }

    public void render() {
        if (NeighbortmdServiceDelegate.getInstance().getAudioEvent().isFightBack()) {
            //widget.setBackgroundColor(Color.RED);
        }

    }
}
