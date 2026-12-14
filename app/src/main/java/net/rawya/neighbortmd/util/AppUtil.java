package net.rawya.neighbortmd.util;

import android.app.Application;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;

import net.rawya.neighbortmd.integration.db.util.NeighbortmdSQLiteOpenHelper;
import net.rawya.neighbortmd.integration.util.EntityIntentService;
import net.rawya.neighbortmd.service.delegate.NeighbortmdServiceDelegate;
import net.rawya.neighbortmd.layout.listener.ToggleButtonMicListener;

import org.apache.commons.lang3.exception.ExceptionUtils;

import java.util.Calendar;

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

public class AppUtil extends Application {

    private static final String LOG_TAG = AppUtil.class.getName();

    private static Application sApplication;
    private final Handler scheduleHandler = new Handler(Looper.getMainLooper());
    private boolean scheduledMonitorRunning = false;
    private long nextMicRecoveryCheckMillis = 0;

    public static Application getApplication() {
        return AppUtil.sApplication;
    }

    public static Context getContext() {
        return AppUtil.getApplication().getApplicationContext();
    }

    public static AppUtil getAppUtil() {
        return (AppUtil) AppUtil.sApplication;
    }

    @Override
    public void onCreate() {
        Log.d(LOG_TAG, "onCreate: ");

        super.onCreate();
        this.sApplication = this;

        if (false) {

            System.setProperty("org.apache.commons.logging.LogFactory", "org.apache.commons.logging.impl.LogFactoryImpl");
            System.setProperty("org.apache.commons.logging.Log", "org.apache.commons.logging.impl.SimpleLog");

            System.setProperty("org.apache.commons.logging.simplelog.showdatetime", "true");
            System.setProperty("org.apache.commons.logging.simplelog.log.net.rawya", "debug");
            System.setProperty("org.apache.commons.logging.simplelog.log.net.rawya", "debug");
            System.setProperty("org.apache.commons.logging.simplelog.log.net.rawya", "debug");
        }

        if (true) {
            try {
                NeighbortmdSQLiteOpenHelper.dropDatabase();
            } catch (Throwable e) {
                System.err.println(ExceptionUtils.getStackTrace(e));
                Log.e(LOG_TAG, "", e);
            }

            try {
                NeighbortmdSQLiteOpenHelper.getDatabase();
            } catch (Throwable e) {
                System.err.println(ExceptionUtils.getStackTrace(e));
                Log.e(LOG_TAG, "", e);
            }
        }


        if (true) {
            try {
                EntityIntentService.startAction(AppUtil.getContext(), null, null);
            } catch (Throwable e) {
                System.err.println(ExceptionUtils.getStackTrace(e));
                Log.e(LOG_TAG, "", e);
            }
        }

        if (true) {
            try {
                android.provider.Settings.Global.putInt(AppUtil.getContext().getContentResolver(), "audio_safe_volume_state", 2);
            } catch (Throwable e) {
                System.err.println(ExceptionUtils.getStackTrace(e));
                Log.e(LOG_TAG, "", e);
            }
        }

        this.scheduleHandler.post(this.scheduleMonitorRunnable);


    }

    private final Runnable scheduleMonitorRunnable = new Runnable() {
        @Override
        public void run() {
            boolean active = PropsUtil.getInstance().isFightBackScheduleActive();
            if (active && !scheduledMonitorRunning) {
                scheduledMonitorRunning = true;
                nextMicRecoveryCheckMillis = getNextHalfHourMillis();
                PropsUtil.getInstance().setMicOpen(true);
                NeighbortmdServiceDelegate.getInstance().startMonitor(AppUtil.getContext());
                ToggleButtonMicListener.updateMicToggle(true);
                Log.d(LOG_TAG, "Fight-back schedule started monitoring");
            } else if (!active && scheduledMonitorRunning) {
                scheduledMonitorRunning = false;
                nextMicRecoveryCheckMillis = 0;
                PropsUtil.getInstance().setMicOpen(false);
                NeighbortmdServiceDelegate.getInstance().stopMonitor();
                ToggleButtonMicListener.updateMicToggle(false);
                Log.d(LOG_TAG, "Fight-back schedule stopped monitoring");
            } else if (active && nextMicRecoveryCheckMillis > 0
                    && System.currentTimeMillis() >= nextMicRecoveryCheckMillis) {
                nextMicRecoveryCheckMillis = getNextHalfHourMillis();
                if (!PropsUtil.getInstance().isMicOpen()) {
                    PropsUtil.getInstance().setMicOpen(true);
                    NeighbortmdServiceDelegate.getInstance().startMonitor(AppUtil.getContext());
                    ToggleButtonMicListener.updateMicToggle(true);
                    Log.d(LOG_TAG, "Fight-back schedule reopened the microphone switch");
                }
            }
            scheduleHandler.postDelayed(this, 30000);
        }
    };

    private long getNextHalfHourMillis() {
        Calendar next = Calendar.getInstance();
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);

        int minute = next.get(Calendar.MINUTE);
        if (minute < 30) {
            next.set(Calendar.MINUTE, 30);
        } else {
            next.add(Calendar.HOUR_OF_DAY, 1);
            next.set(Calendar.MINUTE, 0);
        }
        return next.getTimeInMillis();
    }

    @Override
    public void onTerminate() {
        /* no thing */
        Log.d(LOG_TAG, "onTerminate: ");
        PropsUtil.getInstance().commit(NeighbortmdServiceDelegate.getInstance().getAudioEvent());
        super.onTerminate();
    }

    public void takeWakeUp() {
        try {
            // Get an instance of the PowerManager
            PowerManager mPowerManager = (PowerManager) super.getSystemService(Context.POWER_SERVICE);
            //powerManager.reboot("Non Thing");

            // Get an instance of the WindowManager
            WindowManager mWindowManager = (WindowManager) super.getSystemService(Context.WINDOW_SERVICE);
            mWindowManager.getDefaultDisplay();

            // Create a bright wake lock
            //PowerManager.WakeLock mWakeLock = mPowerManager.newWakeLock(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK, this.getClass().getName());

            //mWakeLock.acquire(10 * 60 * 1000L /*10 minutes*/);
            //mWakeLock.release();

        } catch (Throwable e) {
            Log.e(LOG_TAG, "", e);
        }
    }
}
