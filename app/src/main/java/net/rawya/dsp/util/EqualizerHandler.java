package net.rawya.dsp.util;

import android.media.audiofx.Equalizer;
import android.media.audiofx.Visualizer;
import android.util.Log;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * Copyright (c) RawYa HOME. All rights reserved.
 * <pre>
 * $Author: rawlin $
 * $Revision: 1.1.1.2 $
 * $Date: 2016/11/13 22:38:47 $
 *
 * Description: $RCSfile: MonitorThread.java,v $
 *
 * https://github.com/petalyaa/MediaPlayer/blob/ed5fc6a9a93370c82e92daf3d56123d688a73fce/src/org/pet/mediaplayer/EqualizerHandler.java
 *
 * Low range: 20Hz – 250Hz
 * Mid-range: 250Hz – 4kHz
 * High-range: 4kHz – 20kHz
 * </pre>
 */
public class EqualizerHandler {

    private static final String LOG_TAG = EqualizerHandler.class.getName();

    private static final int PRIORITY = 1;

    private Equalizer equalizer;
    private Visualizer visualizer;

    private short totalBandSize;

    private short maximumBandGain;

    private short minimumBandGain;

    private short gain;

    public EqualizerHandler(int sessionId) throws Throwable {
        try {
            this.equalizer = new Equalizer(EqualizerHandler.PRIORITY, sessionId);
            this.visualizer = new Visualizer(sessionId);
            this.init();

            this.equalizer.setEnabled(true);
            this.visualizer.setEnabled(true);
        } catch (Throwable e) {
            Log.e(LOG_TAG, "", e);
            throw e;
        }
    }

    public void init() {
        ///setTotalBandSize(equalizer.getNumberOfBands());
        //setMinimumBandGain(equalizer.getBandLevelRange()[0]);
        //setMaximumBandGain(equalizer.getBandLevelRange()[1]);

        short[] range = this.equalizer.getBandLevelRange();
        for (int bandIndex = 0; bandIndex < range.length; bandIndex++) {
            Log.d(LOG_TAG, "range: " + range[bandIndex]);
        }
        short bandLevelMin = range[0];
        short bandLevelMax = range[1];

        /*
                 *  30000,120000 is 30 hertZ to 120herZ
                 */
        for (short bandIndex = 0; bandIndex < this.equalizer.getNumberOfBands(); bandIndex++) {
            Log.d(LOG_TAG, "bandFreqRange, bandIndex: " + bandIndex + ", " + //
                    (null == this.equalizer.getBandFreqRange(bandIndex) ? "is null."
                            : ToStringBuilder.reflectionToString(this.equalizer.getBandFreqRange(bandIndex), ToStringStyle.MULTI_LINE_STYLE)));

            if (0 == bandIndex) {
                this.equalizer.setBandLevel(bandIndex, bandLevelMax);
            } else {
                this.equalizer.setBandLevel(bandIndex, bandLevelMin);
            }
        }

        {
            this.visualizer.setCaptureSize(Visualizer.getCaptureSizeRange()[1]);
//            this.visualizer.setDataCaptureListener(new Visualizer.OnDataCaptureListener() {
//                public void onWaveFormDataCapture(Visualizer visualizer, byte[] bytes,
//                                                  int samplingRate) {
//                    //mVisualizerView.updateVisualizer(bytes);
//                }
//            }
        }
    }

    public Equalizer getEqualizer() {
        return equalizer;
    }
}
