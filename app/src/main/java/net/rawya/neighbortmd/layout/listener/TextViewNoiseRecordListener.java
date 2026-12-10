package net.rawya.neighbortmd.layout.listener;

import android.view.View;
import android.widget.TextView;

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

public class TextViewNoiseRecordListener implements TextView.OnClickListener {

    private static final String LOG_TAG = TextViewNoiseRecordListener.class.getName();

    private View rootView;
    private TextView view;

    private int position;

    public TextViewNoiseRecordListener(View rootView, TextView view, int position) {
        this.rootView = rootView;
        this.view = view;
        this.position = position;

        view.setOnClickListener(this);
    }

    public TextView render() {
        return this.view;
    }

    @Override
    public void onClick(View view) {
        //Toast.makeText(AppUtil.getContext(), "play: " + this.position, Toast.LENGTH_SHORT).show();
        //NoiseRecordAdapter.getInstance().play(this.position);
    }
}
