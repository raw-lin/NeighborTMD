package net.rawya.dsp.util;

import java.util.Arrays;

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

public class AudioSample {
    private static final String LOG_TAG = AudioSample.class.getName();

    private short[] audioData;
    private short[] audioDataOut;
    private int sampleRateInHz;

    private double[] sampleData;

    private double[] freqInHertz;
    private double[] magnitude;

    private double[] binFactor;
    private int[] moment;

    private boolean fired;

    private AudioSample() {

    }

    public static AudioSample newInstance(AudioEvent audioEvent) {

        AudioSample reAudioSample = new AudioSample();
        if (null != audioEvent) {
            reAudioSample.setAudioData(new short[audioEvent.getAudioData().length]);
            reAudioSample.setSampleRateInHz(audioEvent.getSampleRateInHz());
        }

        reAudioSample.setAudioData(Arrays.copyOf(audioEvent.getAudioData(), audioEvent.getAudioData().length));

        return reAudioSample;
    }

    public double[] getMagnitude() {
        return magnitude;
    }

    public void setMagnitude(double[] magnitude) {
        this.magnitude = magnitude;
    }

    public double[] getBinFactor() {
        return binFactor;
    }

    public void setBinFactor(double[] binFactor) {
        this.binFactor = binFactor;
    }

    public double[] getFreqInHertz() {
        return this.freqInHertz;
    }

    public void setFreqInHertz(double[] freqInHertz) {
        this.freqInHertz = freqInHertz;
    }

    public double[] getSampleData() {
        return this.sampleData;
    }

    public void setSampleData(double[] sampleData) {
        this.sampleData = sampleData;
    }

    public short[] getAudioData() {
        return this.audioData;
    }

    public void setAudioData(short[] audioData) {
        this.audioData = audioData;
    }

    public int getSampleRateInHz() {
        return this.sampleRateInHz;
    }

    public void setSampleRateInHz(int sampleRateInHz) {
        this.sampleRateInHz = sampleRateInHz;
    }

    public boolean isFired() {
        return this.fired;
    }

    public void setFired(boolean fired) {
        this.fired = fired;
    }

    public short[] getAudioDataOut() {
        return audioDataOut;
    }

    public void setAudioDataOut(short[] audioDataOut) {
        this.audioDataOut = audioDataOut;
    }

    public int[] getMoment() {
        return moment;
    }

    public void setMoment(int[] moment) {
        this.moment = moment;
    }
}
