package net.rawya.neighbortmd.layout.listener;

import android.util.Log;
import android.view.View;
import android.app.TimePickerDialog;
import android.text.format.DateFormat;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;

import net.rawya.neighbortmd.R;
import net.rawya.neighbortmd.service.delegate.NeighbortmdServiceDelegate;
import net.rawya.neighbortmd.util.PropsUtil;

import java.util.List;
import java.util.Locale;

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
        this.renderScheduleButtons();
    }

    public CheckBox render() {
        return this.view;
    }

    private void renderScheduleButtons() {
        int[][] buttonIds = {
                {R.id.buttonFightBackSchedule1Start, R.id.buttonFightBackSchedule1End}
        };
        List<Integer> schedules = PropsUtil.getInstance().getFightBackSchedules();

        for (int i = 0; i < buttonIds.length; i++) {
            final int index = i;
            for (int timeIndex = 0; timeIndex < 2; timeIndex++) {
                final boolean isStart = timeIndex == 0;
                Button button = (Button) this.rootView.findViewById(buttonIds[i][timeIndex]);
                int minuteOfDay = schedules.get(index * 2 + timeIndex);
                button.setText(String.format(Locale.TAIWAN, "%02d:%02d",
                        minuteOfDay / 60, minuteOfDay % 60));
                button.setOnClickListener(v -> showTimePicker(index, isStart, button));
            }
        }
    }

    private void showTimePicker(int index, boolean isStart, Button button) {
        int minuteOfDay = PropsUtil.getInstance().getFightBackSchedules()
                .get(index * 2 + (isStart ? 0 : 1));
        new TimePickerDialog(
                this.rootView.getContext(),
                (picker, hour, minute) -> {
                    int newMinuteOfDay = hour * 60 + minute;
                    PropsUtil.getInstance().setFightBackSchedule(index, isStart, newMinuteOfDay);
                    button.setText(String.format(Locale.TAIWAN, "%02d:%02d", hour, minute));
                },
                minuteOfDay / 60,
                minuteOfDay % 60,
                DateFormat.is24HourFormat(this.rootView.getContext())).show();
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
