package net.rawya.neighbortmd.service.spi;

import android.content.Context;
import android.util.Log;

import net.rawya.dsp.util.AudioEvent;
import net.rawya.dsp.util.AudioUtil;
import net.rawya.neighbortmd.integration.db.to.entity.NoiseTO;
import net.rawya.neighbortmd.integration.db.util.NeighbortmdSQLiteOpenHelper;
import net.rawya.neighbortmd.integration.util.EntityManagerContext;
import net.rawya.neighbortmd.util.AppUtil;
import net.rawya.neighbortmd.util.MonitorThread;
import net.rawya.neighbortmd.util.PropsUtil;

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


public final class NeighbortmdServiceProvider {

    private static final String LOG_TAG = NeighbortmdServiceProvider.class.getName();

    private MonitorThread monitorThread;
    private AudioEvent audioEvent;
    private Context context = null;

    private static NeighbortmdServiceProvider instance = null;

    public static NeighbortmdServiceProvider getInstance() {
        if (null == NeighbortmdServiceProvider.instance) {
            synchronized (NeighbortmdServiceProvider.class) {
                if (null == NeighbortmdServiceProvider.instance) {
                    NeighbortmdServiceProvider.instance = new NeighbortmdServiceProvider();
                    NeighbortmdServiceProvider.instance.init();
                }
            }
        }

        return NeighbortmdServiceProvider.instance;
    }

    private NeighbortmdServiceProvider() {

    }

    private void init() {
    }

    public void startMonitor(Context context) {
        if (false) {
            // drop database
            try {
                AppUtil.getApplication().deleteDatabase(NeighbortmdSQLiteOpenHelper.DATABASE_PATH);
            } catch (Throwable e) {
                Log.e(LOG_TAG, "deleteDatabase failure", e);
            }
        }

        if (null == this.monitorThread) {
            this.monitorThread = new MonitorThread(this.getAudioEvent());
        }

        if (this.monitorThread.isRuning()) {
        } else {
            //Intent intent = new Intent(AppUtil.getContext(), MonitorThread.class);
            //AppUtil.getContext().startService(intent);

            this.monitorThread.start();
        }
    }

    public void stopMonitor() {
        try {
            EntityManagerContext.find(new NoiseTO());
        } catch (Exception e) {
            Log.e(LOG_TAG, "", e);
        }

        if (null == this.monitorThread) {

        } else {
            this.monitorThread.setRuning(false);
            this.monitorThread = null;
        }

        if (true) {
            try {
                EntityManagerContext.close();
            } catch (Exception e) {
                Log.e(LOG_TAG, "", e);
            }
        }

        try {
            PropsUtil.getInstance().commit(this.getAudioEvent());
        } catch (Exception e) {
            Log.e(LOG_TAG, "", e);
        }
    }

    public AudioEvent getAudioEvent() {
        if (null == this.audioEvent) {
            this.audioEvent = new AudioEvent();

            //this.audioEvent.setFourierSize(4096);
            //this.audioEvent.setFourierSize(1024);

            if (true) {
                //this.audioEvent.setSampleRateInHz(AudioUtil.SAMPLE_RATE_IN_8000);
                this.audioEvent.setSampleRateInHz(AudioUtil.SAMPLE_RATE_IN_16000);  //1024
                //this.audioEvent.setSampleRateInHz(AudioUtil.SAMPLE_RATE_IN_32000);
                //this.audioEvent.setSampleRateInHz(AudioUtil.SAMPLE_RATE_IN_44100);

                this.audioEvent.setGain(PropsUtil.getInstance().getGain());
                this.audioEvent.setMagnitudeFactor(PropsUtil.getInstance().getMagnitudeFactor());
                this.audioEvent.setVolumeFactor(PropsUtil.getInstance().getVolumeFactor());

                this.audioEvent.setFiredAllTheTime(false);
                this.audioEvent.setOnlyFilterLowerBin(true);

                this.audioEvent.setFightBackOn(false);
                this.audioEvent.setFightBackScheduleOn(false);
            } else if (false) {
                this.audioEvent.setSampleRateInHz(AudioUtil.SAMPLE_RATE_IN_16000);

                this.audioEvent.setGain(PropsUtil.getInstance().getGain());

                this.audioEvent.setFiredAllTheTime(true);
                this.audioEvent.setFightBackOn(false);
                this.audioEvent.setOnlyFilterLowerBin(false);

                if (audioEvent.isOnlyFilterLowerBin()) {
                    this.audioEvent.setMagnitudeFactor(200); /* 1 ~ 10  magnitudeMax: 50 */
                    this.audioEvent.setVolumeFactor(1);
                } else {
                    this.audioEvent.setMagnitudeFactor(3); /* 1 ~ 5 */
                    this.audioEvent.setVolumeFactor(100);
                }
            } else {
                this.audioEvent.setSampleRateInHz(AudioUtil.SAMPLE_RATE_IN_8000);
                //this.audioEvent.setSampleRateInHz(AudioUtil.SAMPLE_RATE_IN_16000);
                //this.audioEvent.setSampleRateInHz(AudioUtil.SAMPLE_RATE_IN_44100);

                this.audioEvent.setWithMonitor(PropsUtil.getInstance().isMicOpen());
                this.audioEvent.setFiredAllTheTime(PropsUtil.getInstance().isFiredAllTheTime());
                this.audioEvent.setFightBackScheduleOn(PropsUtil.getInstance().isFightBackScheduleOn());
                this.audioEvent.setFightBackOn(false);
                this.audioEvent.setOnlyFilterLowerBin(PropsUtil.getInstance().isOnlyFilterLowerBin());

                this.audioEvent.setGain(PropsUtil.getInstance().getGain());
                this.audioEvent.setMagnitudeFactor(PropsUtil.getInstance().getMagnitudeFactor());
                //this.audioEvent.setVolumeFactor(PropsUtil.getInstance().getVolumeFactor());
                this.audioEvent.setVolumeFactor(1.0);
            }

            AudioUtil.getInstance().allocateAudioEvent(this.audioEvent);
        }

        return this.audioEvent;
    }

}
