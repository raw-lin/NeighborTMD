package net.rawya.neighbortmd.layout.listener;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ToggleButton;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import net.rawya.neighbortmd.R;
import net.rawya.neighbortmd.service.delegate.NeighbortmdServiceDelegate;
import net.rawya.neighbortmd.util.PropsUtil;

import java.lang.ref.WeakReference;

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

public class ToggleButtonMicListener implements ToggleButton.OnCheckedChangeListener {

    private static final String LOG_TAG = ToggleButtonMicListener.class.getName();

    public final static int RESOURCE = R.id.toggleMonitor;

    private View rootView;
    private ToggleButton view;
    private static WeakReference<ToggleButton> currentView;

    public static void updateMicToggle(boolean checked) {
        if (currentView == null) {
            return;
        }
        ToggleButton toggle = currentView.get();
        if (toggle == null) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(() -> toggle.setChecked(checked));
    }

    public ToggleButtonMicListener(View rootView) {
        this(rootView, (ToggleButton) rootView.findViewById(ToggleButtonMicListener.RESOURCE));
    }

    public ToggleButtonMicListener(View rootView, ToggleButton view) {
        this.rootView = rootView;
        this.view = view;
        currentView = new WeakReference<>(view);

        view.setOnCheckedChangeListener(this);
    }

    @MainThread
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Log.d(LOG_TAG, "onViewCreated: ");
    }

    @Override
    public void onCheckedChanged(CompoundButton widget, boolean checked) {
        Log.d(LOG_TAG, "onCheckedChanged: " + widget.isChecked() + " " + checked);

        this.procerss((ToggleButton) widget);
    }

    public void render() {
        Log.d(LOG_TAG, "render: ");
        if (PropsUtil.getInstance().isMicOpen()) {
            this.view.setChecked(true);
        } else {
            this.view.setChecked(false);
        }
    }

    public void procerss(ToggleButton widget) {
        Log.d(LOG_TAG, "procerss: ");
        if (widget.isChecked()) {
            PropsUtil.getInstance().setMicOpen(true);
            NeighbortmdServiceDelegate.getInstance().startMonitor(widget.getContext());
        } else {
            PropsUtil.getInstance().setMicOpen(false);
            NeighbortmdServiceDelegate.getInstance().stopMonitor();
        }
    }
}
