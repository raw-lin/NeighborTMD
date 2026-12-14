package net.rawya.neighbortmd.util;

import android.content.SharedPreferences;
import android.util.Log;

import net.rawya.dsp.util.AudioEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Calendar;
import java.util.Properties;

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

public class PropsUtil {

    private static final String LOG_TAG = PropsUtil.class.getName();

    private static final String PREFS_NAME = "neighbortmd.properties";

    //private static final String[] PROPS_PATHS = new String[] { "DuHouse.properties" };

    private static final String PROP_MIC_OPEN = "micOpen";
    private static final String PROP_GAIN = "gain";
    private static final String PROP_MAGNITUDE_FACTOR = "magnitudeFactor";
    private static final String PROP_VOLUME_FACTOR = "volumeFactor";
    private static final String PROP_ONLY_FILTER_LOWERBIN = "onlyFilterLowerBin";
    private static final String PROP_FIRED_ALL_THETIME = "firedAllTheTime";
    private static final String PROP_FIGHT_BACK_SCHEDULE_ON = "fightBackScheduleOn";
    private static final String PROP_FIGHT_BACK_SCHEDULES = "fightBackSchedules";


    private SharedPreferences sharedPreferences;

    private Properties props;

    private static PropsUtil instance = null;

    public static PropsUtil getInstance() {
        if (PropsUtil.instance == null) {
            synchronized (PropsUtil.class) {
                if (PropsUtil.instance == null) {
                    PropsUtil.instance = new PropsUtil();
                    PropsUtil.instance.init();
                }
            }
        }
        return PropsUtil.instance;
    }

    private void init() {
        //this.props = this.loadProperties(PropsUtil.PROPS_PATHS);

//        for (Map.Entry<Object, Object> entry : this.props.entrySet()) {
//            LOG.debug("props: " + entry.getKey() + ", " + entry.getValue());
//        }

        this.sharedPreferences = AppUtil.getContext().getSharedPreferences(PropsUtil.PREFS_NAME, 0);

    }

    public boolean isMicOpen() {
        boolean retMonitorOnStart = this.sharedPreferences.getBoolean(PropsUtil.PROP_MIC_OPEN, Boolean.FALSE);
        Log.d(LOG_TAG, "retMonitorOnStart: " + retMonitorOnStart);
        return retMonitorOnStart;
    }

    public void setMicOpen(boolean monitorOnStart) {
        SharedPreferences.Editor editor = this.sharedPreferences.edit();
        editor.putBoolean(PropsUtil.PROP_MIC_OPEN, monitorOnStart);
        editor.commit();
    }

    public double getGain() {
        float retGain = this.sharedPreferences.getFloat(PropsUtil.PROP_GAIN, 2.00f);
        Log.d(LOG_TAG, "retGain: " + retGain);

        retGain = 2.00f;
        return retGain;
    }

    public void setGain(float gain) {
        SharedPreferences.Editor editor = this.sharedPreferences.edit();
        Log.d(LOG_TAG, "gain: " + gain);
        editor.putFloat(PropsUtil.PROP_GAIN, gain);
        editor.commit();
    }

    public double getMagnitudeFactor() {
        double val = this.sharedPreferences.getFloat(PropsUtil.PROP_MAGNITUDE_FACTOR, 500f);
        Log.d(LOG_TAG, PropsUtil.PROP_MAGNITUDE_FACTOR + ": " + val);
        return val;
    }

    public void setMagnitudeFactor(float val) {
        SharedPreferences.Editor editor = this.sharedPreferences.edit();
        editor.putFloat(PropsUtil.PROP_MAGNITUDE_FACTOR, val);
        editor.commit();
    }

    public float getVolumeFactor() {
        float val = this.sharedPreferences.getFloat(PropsUtil.PROP_VOLUME_FACTOR, 1f);
        val = 1.0f; // for max volume waring
        Log.d(LOG_TAG, PropsUtil.PROP_VOLUME_FACTOR + ": " + val);
        return val;
    }

    public void setVolumeFactor(float val) {
        SharedPreferences.Editor editor = this.sharedPreferences.edit();
        editor.putFloat(PropsUtil.PROP_VOLUME_FACTOR, val);
        editor.commit();
    }

    public boolean isOnlyFilterLowerBin() {
        boolean val = this.sharedPreferences.getBoolean(PropsUtil.PROP_ONLY_FILTER_LOWERBIN, false);
        Log.d(LOG_TAG, PropsUtil.PROP_ONLY_FILTER_LOWERBIN + ": " + val);
        return val;
    }

    public void setOnlyFilterLowerBin(boolean val) {
        SharedPreferences.Editor editor = this.sharedPreferences.edit();
        editor.putBoolean(PropsUtil.PROP_ONLY_FILTER_LOWERBIN, val);
        editor.commit();
    }

    public boolean isFiredAllTheTime() {
        boolean val = this.sharedPreferences.getBoolean(PropsUtil.PROP_FIRED_ALL_THETIME, false);
        Log.d(LOG_TAG, PropsUtil.PROP_FIRED_ALL_THETIME + ": " + val);
        return val;
    }

    public void setFiredAllTheTime(boolean val) {
        SharedPreferences.Editor editor = this.sharedPreferences.edit();
        editor.putBoolean(PropsUtil.PROP_FIRED_ALL_THETIME, val);
        editor.commit();
    }

    public boolean isFightBackScheduleOn() {
        boolean val = this.sharedPreferences.getBoolean(PropsUtil.PROP_FIGHT_BACK_SCHEDULE_ON, true);
        Log.d(LOG_TAG, PropsUtil.PROP_FIGHT_BACK_SCHEDULE_ON + ": " + val);
        return val;
    }

    public void setFightBackScheduleOn(boolean val) {
        SharedPreferences.Editor editor = this.sharedPreferences.edit();
        editor.putBoolean(PropsUtil.PROP_FIGHT_BACK_SCHEDULE_ON, val);
        editor.commit();
    }

    public List<Integer> getFightBackSchedules() {
        String value = this.sharedPreferences.getString(
                PropsUtil.PROP_FIGHT_BACK_SCHEDULES,
                "30:390");
        List<Integer> schedules = new ArrayList<>();

        for (String item : value.split(",")) {
            String[] pair = item.trim().split(":");
            if (pair.length != 2) {
                continue;
            }
            try {
                schedules.add(Integer.parseInt(pair[0].trim()));
                schedules.add(Integer.parseInt(pair[1].trim()));
            } catch (NumberFormatException ignored) {
            }
        }

        if (schedules.size() != 2) {
            schedules = new ArrayList<>();
            int[] defaults = {30, 390};
            for (int valueDefault : defaults) {
                schedules.add(valueDefault);
            }
        }

        return schedules;
    }

    public void setFightBackSchedule(int index, boolean isStart, int minuteOfDay) {
        List<Integer> schedules = this.getFightBackSchedules();
        int scheduleIndex = index * 2 + (isStart ? 0 : 1);
        if (index < 0 || index >= 1) {
            return;
        }

        schedules.set(scheduleIndex, minuteOfDay);
        SharedPreferences.Editor editor = this.sharedPreferences.edit();
        editor.putString(
                PropsUtil.PROP_FIGHT_BACK_SCHEDULES,
                schedules.get(0) + ":" + schedules.get(1));
        editor.commit();
    }

    public boolean isFightBackScheduleActive() {
        if (!this.isFightBackScheduleOn()) {
            return false;
        }

        Calendar calendar = Calendar.getInstance();
        int minuteOfDay = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE);
        List<Integer> schedules = this.getFightBackSchedules();
        for (int i = 0; i + 1 < schedules.size(); i += 2) {
            int start = schedules.get(i);
            int end = schedules.get(i + 1);
            if (start <= end) {
                if (start <= minuteOfDay && minuteOfDay < end) {
                    return true;
                }
            } else if (minuteOfDay >= start || minuteOfDay < end) {
                return true;
            }
        }
        return false;
    }


    public void commit(AudioEvent audioEvent) {
        // All objects are from android.context.Context
        //editor.putBoolean(PropsUtil.PROP_MIC_OPEN, audioEvent.isWithMonitor());
        Log.d(LOG_TAG, "commit audioEvent.getGain: " + new Double(audioEvent.getGain()).floatValue());
        this.setGain((float)audioEvent.getGain());
        this.setMagnitudeFactor((float) audioEvent.getMagnitudeFactor());
        this.setVolumeFactor((float) audioEvent.getVolumeFactor());
        this.setOnlyFilterLowerBin(audioEvent.isOnlyFilterLowerBin());
        this.setFiredAllTheTime(audioEvent.isFiredAllTheTime());
        this.setFightBackScheduleOn(audioEvent.isFightBackScheduleOn());
    }
}
