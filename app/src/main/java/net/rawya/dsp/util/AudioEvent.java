package net.rawya.dsp.util;

/**
 * Copyright (c) RawYa HOME. All rights reserved.
 * <pre>
 * $Author: rawlin $
 * $Revision: 1.1.1.1 $
 * $Date: 2016/11/13 16:05:20 $
 *
 * Description: $RCSfile: AudioEvent.java,v $
 * </pre>
 */

import android.media.AudioFormat;


public class AudioEvent {
    private static final String LOG_TAG = AudioEvent.class.getName();

    private int sampleRateInHz;

    private int audioFormat = AudioFormat.CHANNEL_IN_MONO;

    private int audioEncoding = AudioFormat.ENCODING_PCM_16BIT;

    private short[] audioData;
    private int audioDataSize;

    // fourierTransformed
    //private int fourierSize = 4096;
    //private int binIndexMax = 1024;
    /*  spectrum (Magnitude):  功率頻譜 強度 振幅 dB(Magnitude) */
    private double magnitudeFactor;
    private boolean onlyFilterLowerBin;

    private double[] binIndexFactor;

    /*   輸入的音量 (Input Gain),  Gain = 10 x log (Power out/Power in) */
    private double gain = 0.8;

    private double volumeFactor = 1;

    private boolean fired;
    private boolean firedAllTheTime;

    private double firedPeriod = 1000 * 5; //mis
    private double firedPeriodStart;

    private boolean fightBackOn;
    private boolean fightBack;
    private boolean fightBackForce;
    private boolean fightBackScheduleOn;

    private boolean withMonitor;

    public AudioEvent() {
    }

    public int getAudioFormat() {
        return audioFormat;
    }

    public AudioEvent setAudioFormat(int audioFormat) {
        this.audioFormat = audioFormat;
        return this;
    }

    public int getSampleRateInHz() {
        return sampleRateInHz;
    }

    public void setSampleRateInHz(int sampleRateInHz) {
        this.sampleRateInHz = sampleRateInHz;
    }

    public int getAudioEncoding() {
        return audioEncoding;
    }

    public void setAudioEncoding(int audioENcoding) {
        this.audioEncoding = audioENcoding;
    }

    public short[] getAudioData() {
        return audioData;
    }

    public void setAudioData(short[] audioData) {
        this.audioData = audioData;
    }

    public double getGain() {
        return gain;
    }

    public void setGain(double gain) {
        this.gain = gain;
    }

    public double getVolumeFactor() {
        return this.volumeFactor;
    }

    public void setVolumeFactor(double volumeFactor) {
        this.volumeFactor = volumeFactor;
    }


    public double getFiredPeriodStart() {
        return firedPeriodStart;
    }

    public void setFiredPeriodStart(double firedPeriodStart) {
        this.firedPeriodStart = firedPeriodStart;
    }

    public double getFiredPeriod() {
        return firedPeriod;
    }

    public void setFiredPeriod(double firedPeriod) {
        this.firedPeriod = firedPeriod;
    }

    public boolean isFired() {
        return fired;
    }

    public void setFired(boolean fired) {
        this.fired = fired;
    }

    public boolean isFightBack() {
        return this.fightBack;
    }

    public void setFightBack(boolean fightBack) {
        this.fightBack = fightBack;
    }

    public boolean isWithMonitor() {
        return withMonitor;
    }

    public void setWithMonitor(boolean withMonitor) {
        this.withMonitor = withMonitor;
    }

    public boolean isFightBackOn() {
        return this.fightBackOn;
    }

    public void setFightBackOn(boolean fightBackOn) {
        this.fightBackOn = fightBackOn;
    }

    public boolean isFiredAllTheTime() {
        return this.firedAllTheTime;
    }

    public void setFiredAllTheTime(boolean firedAllTheTime) {
        this.firedAllTheTime = firedAllTheTime;
    }

    public double getMagnitudeFactor() {
        return magnitudeFactor;
    }

    public void setMagnitudeFactor(double magnitudeFactor) {
        this.magnitudeFactor = magnitudeFactor;
    }

    public boolean isOnlyFilterLowerBin() {
        return onlyFilterLowerBin;
    }

    public void setOnlyFilterLowerBin(boolean onlyFilterLowerBin) {
        this.onlyFilterLowerBin = onlyFilterLowerBin;
    }

    public double[] getBinIndexFactor() {
        return binIndexFactor;
    }

    public void setBinIndexFactor(double[] binIndexFactor) {
        this.binIndexFactor = binIndexFactor;
    }

    public int getAudioDataSize() {
        return audioDataSize;
    }

    public void setAudioDataSize(int audioDataSize) {
        this.audioDataSize = audioDataSize;
    }

    public boolean isFightBackForce() {
        return this.fightBackForce;
    }

    public void setFightBackForce(boolean fightBackForce) {
        this.fightBackForce = fightBackForce;
    }

    public boolean isFightBackScheduleOn() {
        return this.fightBackScheduleOn;
    }

    public void setFightBackScheduleOn(boolean fightBackScheduleOn) {
        this.fightBackScheduleOn = fightBackScheduleOn;
    }
}
