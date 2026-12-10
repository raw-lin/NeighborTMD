package net.rawya.dsp.filter;

import android.util.Log;

import net.rawya.dsp.util.AudioEvent;
import net.rawya.dsp.util.AudioSample;
import net.rawya.dsp.util.AudioUtil;
import net.rawya.neighbortmd.integration.db.to.entity.NoiseDataTO;
import net.rawya.neighbortmd.integration.db.to.entity.NoiseTO;
import net.rawya.neighbortmd.integration.util.EntityManagerContext;
import net.rawya.neighbortmd.util.AppUtil;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.queue.CircularFifoQueue;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.math3.complex.Complex;
import org.apache.commons.math3.transform.DftNormalization;
import org.apache.commons.math3.transform.FastFourierTransformer;
import org.apache.commons.math3.transform.TransformType;

import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;

/**
 * Copyright (c) RawYa HOME. All rights reserved.
 * <pre>
 * $Author: rawlin $
 * $Revision: 1.1.1.2 $
 * $Date: 2016/11/13 22:38:47 $
 *
 * Description: $RCSfile: AudioFilter.java,v $
 *
 * # frequency values of FFT output array
 * element 0 = represents 0 Hz frequency (the special DC slot)
 * element 1 = represents 1st (fundamental) harmonic
 * = 44100/512 = 86.13 Hz (width)
 * (lowest is 0 hz, highest is 86.13 Hz and center = 86.13/2 = 43.06 Hz)
 *
 * element 2 = represents fundamental x 2
 * = 86.13 x 2 = 172.26 Hz
 * (Lowest is 172.26 - 86.13 Hz = 86.13 Hz, highest is 172.26
 * center = 172.26 - 86.13/2 = 129.2 Hz)
 * ....
 * element 15 = represents fundamental x 15
 * = 86.13 x 15 = 1291.8 Hz (1.298 KHz)
 * (lowest is 1291.8 Hz - 86.13 = 1208.67 Hz, highest is 1291.8
 * center = 1291.8 - 86.13/2 = 1248.74 Hz)
 * and so on
 * </pre>
 */

public class AudioFilter {

    private static final String LOG_TAG = AudioFilter.class.getName();
    //private final double MAGNITUDE_AVG = 95.0; // gain 1.0
    private final double MAGNITUDE_AVG = 65.0; // gain p,15

    private CircularFifoQueue<Short> audioDataQueue;
    private int audioDataQueueSize = 2048 * 2;

    private DecimalFormat doubleFormat;
    private DecimalFormat magnitudeFormat;
    private DecimalFormat numberFormat;
    private DecimalFormat binIndexFactorFormat;

    private long recordTimestamp = 0;

    private int binIndexLength;
    private int lowerBinIndex = 3; // nothing
    private final int matchedLowerBinIndex = 4; //7;//2;

    // SAMPLE_RATE_IN_16000
    //private double lowerFreqMin = 15.0;
    //private double lowerFreqMax = 50.0;

    // SAMPLE_RATE_IN_32000
    private double lowerFreqMin = 15.0;
    private double lowerFreqMax = 42.0;

    // SAMPLE_RATE_IN_44100
    //private double lowerFreqMin = 10.0;
    //private double lowerFreqMax = 100.0;

    private double upperFreqMin = this.lowerFreqMax;
    private double upperFreqMax = 80.0;

    private int[] lowerBinIndexs = null;
    private int[] upperBinIndexs = null;

    private int lowerBinFactorMix = 0;
    private double lowerBinFactorPreMix = 0;
    private double lowerBinFactorVoted = 0;
    private double lowerBinFactorPreVoted = 0;

    private int upperBinFactorMix = 0;
    private double upperBinFactorPreMix = 0;
    private double upperBinFactorVoted = 0;
    private double upperBinFactorPreVoted = 0;

    private int lowerMomentMix = 0;
    private double lowerMomentPreMix = 0;

    private double[] magnitudeAvgMax;

    private double[] window;
    private FastFourierTransformer transformer;

    private boolean withGain = true;
    private boolean withEmphasize = false;
    private boolean withSmoothing = false;

    private boolean withProcessOut;

//    private double lowerBinMax = 2000;
//    private double upperBinMin = 2000;

    private int sampleRateInHz = 0;
    private short[] audioDataOut;

    /*   輸入的音量 (Input Gain),  Gain = 10 x log (Power out/Power in) */
    private double gain = 0.1;

    private Complex[] fourier;
    private int fourierSize = 0;
    private int fourierSizeMin = 512 * 2 * 2;

    private boolean firedAllTheTime;
    private boolean onlyFilterLowerBinMagnitude;
    private boolean fightBackOn;
    private boolean fightBack;

    private boolean fired;
    private int firedCountMax = 25 * 3;
    private int firedCount;
    private int fightBackCount = 20;
    private double firedMagnitude = 100;
    private long firedTimestamp;

    private CircularFifoQueue<AudioSample> audioSampleQueue;
    private int audioSampleQueueSize = firedCountMax;

    /*  spectrum (Magnitude):  功率頻譜 強度 振幅 dB(Magnitude) */
    private double magnitudeFactor;

    private boolean withMonitor;

    private double[] magnitudeAvg;

    private double volumeFactor;

    private int magnitudeAvgLogCount;

    public AudioFilter(AudioEvent audioEvent) {
        this.init(audioEvent);
    }

    private void init(AudioEvent audioEvent) {
        this.transformer = new FastFourierTransformer(DftNormalization.STANDARD);

        this.audioSampleQueue = new CircularFifoQueue(this.audioSampleQueueSize);
        //this.audioDataQueue = new CircularFifoQueue(this.audioDataQueueSize);

        this.doubleFormat = new DecimalFormat("00000.00");
        this.doubleFormat.setNegativePrefix("-");
        this.doubleFormat.setPositivePrefix(" ");

        this.magnitudeFormat = new DecimalFormat("000.00");
        //this.magnitudeFormat.setNegativePrefix("-");
        //this.magnitudeFormat.setPositivePrefix(" ");

        this.numberFormat = new DecimalFormat("00");
        this.numberFormat.setNegativePrefix("-");
        this.numberFormat.setPositivePrefix(" ");

        this.binIndexFactorFormat = new DecimalFormat("0.0");
        this.numberFormat.setNegativePrefix("-");
        this.numberFormat.setPositivePrefix(" ");

        this.firedCount = 0;
    }

    private void reset(AudioEvent audioEvent, AudioSample audioSample) throws Exception {
        audioEvent.setBinIndexFactor(new double[this.fourierSize]);
        this.audioDataOut = Arrays.copyOf(audioEvent.getAudioData(), audioEvent.getAudioDataSize());

        if (this.gain != audioEvent.getGain()) {
            this.gain = audioEvent.getGain();
            //System.out.println(LOG_TAG + " - " + "reset gain: " + this.gain);
            Log.i(LOG_TAG, "reset gain: " + this.gain);

//            Log.d(LOG_TAG, "audioEvent: " + (null == audioEvent ? "is null."
//                    : ToStringBuilder.reflectionToString(audioEvent, ToStringStyle.MULTI_LINE_STYLE)));
        }

        if (this.magnitudeFactor != audioEvent.getMagnitudeFactor()) {
            this.magnitudeFactor = audioEvent.getMagnitudeFactor();
            //System.out.println(LOG_TAG + " - " + "reset magnitudeFactor: " + this.magnitudeFactor);
            Log.d(LOG_TAG, "reset magnitudeFactor: " + this.magnitudeFactor);
        }

        if (this.volumeFactor != audioEvent.getVolumeFactor()) {
            this.volumeFactor = audioEvent.getVolumeFactor();
            //System.out.println(LOG_TAG + " - " + "reset volumeFactor: " + this.volumeFactor);
            Log.d(LOG_TAG, "reset volumeFactor: " + this.volumeFactor);
        }

        if (0 == this.fourierSize || null == this.fourier) {
            this.fourierSize = 2;
            while (this.fourierSize <= Math.max(audioEvent.getAudioDataSize(), this.fourierSizeMin)) {
                this.fourierSize = this.fourierSize * 2;
            }

            //System.out.println(LOG_TAG + " - " + "reset fourierSize, audioDataSize: " + this.fourierSize + ", " + audioEvent.getAudioDataSize());
            Log.d(LOG_TAG, "reset fourierSize, audioDataSize: " + this.fourierSize + ", " + audioEvent.getAudioDataSize());
        }

//        long currentTimestamp = Calendar.getInstance().getTimeInMillis();
//        if (0 < this.recordTimestamp) {
//            long x = currentTimestamp - this.recordTimestamp;
//            if (1000/25 < x) {
//                Log.d(LOG_TAG, "reset recordTimestamp: " + recordTimestamp);
//                this.fourierSizeMin = this.fourierSizeMin / 2;
//
//                Log.d(LOG_TAG, "reset fourierSizeMin: " + x + " " + this.fourierSizeMin);
//            }
//        }
//        this.recordTimestamp = currentTimestamp;

        if (this.sampleRateInHz != audioEvent.getSampleRateInHz()) {
            this.sampleRateInHz = audioEvent.getSampleRateInHz();

            /* 聽覺頻率範圍限制在大約20赫茲到2萬赫茲（20千赫） 20 20000*/

            Log.d(LOG_TAG, "reset this.fourierSize: " + this.fourierSize);
            Log.d(LOG_TAG, "reset this.sampleRateInHz: " + this.sampleRateInHz);

            List<Integer> lowerBinIndexList = new ArrayList();
            List<Integer> upperBinIndexList = new ArrayList();

            this.fourier = new Complex[this.fourierSize];

            this.magnitudeAvg = new double[this.fourier.length];
            this.magnitudeAvgMax = new double[this.fourier.length];

            for (int binIndex = 0; binIndex < this.fourier.length; binIndex++) {
                double freqInHertz = binIndex * this.sampleRateInHz / (double) this.fourier.length;
                this.magnitudeAvg[binIndex] = MAGNITUDE_AVG;
                //this.magnitudeAvg[binIndex] = MAGNITUDE_AVG * (this.gain + 0.6);
                this.magnitudeAvgMax[binIndex] = MAGNITUDE_AVG + 10.0;
                //Log.d(LOG_TAG, "reset freqInHertz:" + this.doubleFormat.format(freqInHertz) );

                if (0 == binIndex) {
                } else if (this.lowerFreqMin < freqInHertz //
                        && freqInHertz < this.lowerFreqMax) {
                    lowerBinIndexList.add(binIndex);

                    Log.d(LOG_TAG, "reset binIndex lowerBinIndexs:" + this.format(binIndex) + //
                            " " + this.doubleFormat.format(freqInHertz) + //
                            "");

                } else if (this.upperFreqMin < freqInHertz && freqInHertz < this.upperFreqMax) {
                    upperBinIndexList.add(binIndex);
                    Log.d(LOG_TAG, "reset binIndex upperBinIndexs:" + this.format(binIndex) + " " + this.doubleFormat.format(freqInHertz) + //
                            "");
                }
            }

            this.lowerBinIndexs = new int[lowerBinIndexList.size()];
            for (int i = 0; i < lowerBinIndexList.size(); i++) {
                this.lowerBinIndexs[i] = lowerBinIndexList.get(i).intValue();
            }

            this.upperBinIndexs = new int[upperBinIndexList.size()];
            for (int i = 0; i < upperBinIndexList.size(); i++) {
                this.upperBinIndexs[i] = upperBinIndexList.get(i).intValue();
            }

            if (0 == upperBinIndexList.size()) {
                this.binIndexLength = 1 + this.lowerBinIndexs[this.lowerBinIndexs.length - 1];
            } else {
                this.binIndexLength = 1 + this.upperBinIndexs[this.upperBinIndexs.length - 1];
            }

            if (false) {
                Log.d(LOG_TAG, "reset fourier lowerBinIndexs: " + //
                        " " + (null == this.lowerBinIndexs ? "is null." : ToStringBuilder.reflectionToString(this.lowerBinIndexs, ToStringStyle.MULTI_LINE_STYLE)));
            }

            if (false) {
                Log.d(LOG_TAG, " AudioFilter fourier upperBinIndexs: " + //
                        " " + (null == this.upperBinIndexs ? "is null." : ToStringBuilder.reflectionToString(this.upperBinIndexs, ToStringStyle.MULTI_LINE_STYLE)));
            }

            this.lowerBinIndex = this.lowerBinIndexs[0];
            //this.magnitudeAvg[03] = MAGNITUDE_AVG * 0.75;

        }

        {
            // reset audioSample
            audioSample.setSampleData(new double[this.fourier.length]);
            audioSample.setFreqInHertz(new double[this.fourier.length]);
            for (int binIndex = 0; binIndex < this.fourier.length; binIndex++) {
                double freqInHertz = (binIndex * this.sampleRateInHz) / (double) this.fourierSize;
                audioSample.getFreqInHertz()[binIndex] = freqInHertz;

                //Log.d(LOG_TAG, "reset reAudioSample.getFreqInHertz: " + this.numberFormat.format(binIndex) + " " + this.doubleFormat.format(audioSample.getFreqInHertz()[binIndex]));
            }

            audioSample.setMagnitude(new double[this.fourier.length]);
            audioSample.setBinFactor(new double[this.fourier.length]);
            audioSample.setMoment(new int[this.fourier.length]);
        }

        this.lowerBinFactorMix = 0;
        this.lowerBinFactorPreMix = 0;
        this.lowerBinFactorVoted = 0;
        this.lowerBinFactorPreVoted = 0;

        this.upperBinFactorMix = 0;
        this.upperBinFactorPreMix = 0;
        this.upperBinFactorVoted = 0;
        this.upperBinFactorPreVoted = 0;

        this.lowerMomentMix = 0;
        this.lowerMomentPreMix = 0;

        this.onlyFilterLowerBinMagnitude = audioEvent.isOnlyFilterLowerBin();
        this.volumeFactor = audioEvent.getVolumeFactor();
        this.withMonitor = audioEvent.isWithMonitor();
        this.firedAllTheTime = audioEvent.isFiredAllTheTime();
        this.fired = false;
        this.fightBack = audioEvent.isFightBack();
        this.fightBackOn = audioEvent.isFightBackOn();
    }

    private String format(Object obj) {
        String reFormat = "";

        if (obj instanceof Integer) {
            Integer intObj = (Integer) obj;

            if (0 > intObj) {
                reFormat = this.numberFormat.format(intObj);
            } else {
                reFormat = this.numberFormat.format(intObj);
            }
        }

        return reFormat;
    }

    private void processIn(AudioSample audioSample) {
        // Amplitube
        // 每個時間點的振動高低，可以描繪成函數圖形，橫向是時間軸，縱向是每個時刻的振動高低位置。

        double[] reSampleData = audioSample.getSampleData();

        double sumhSmoothing = 0;

        for (int i = 0; i < reSampleData.length; i++) {
            if (i < audioSample.getAudioData().length) {
                reSampleData[i] = audioSample.getAudioData()[i] * 1.0;
            } else {
                reSampleData[i] = 0;
            }

            if (this.withGain) {
                // 聲音訊號的數值，代表空氣振動的幅度。基準訂為 0 ，範圍訂為 ±32767 （當位元深度是 16-bit ）
                // 音量放大（縮小）。振幅乘上倍率。波形於垂直方向伸展或壓扁。
                reSampleData[i] = reSampleData[i] * this.gain;
            }

            if (false && this.withEmphasize) {
                // pre-emphasis ：有時候錄音環境不佳，錄製到的聲音濛濛霧霧。微分運算可使聲音清晰。副作用是音量下降。
                // 連續函數的情況下，簡諧波，微分之後，仍是簡諧波。離散數列的情況下，波形會稍微失真。

                if (0 == i) {
                    reSampleData[i] = reSampleData[i];
                } else {
                    reSampleData[i] = reSampleData[i] - 0.95 * reSampleData[i - 1];
                }
            }

            // not good
            if (false && this.withSmoothing) {
                // 有時候錄音環境不佳，錄製到的聲音唧唧吱吱。平均值可抑制雜訊。副作用是聲音模糊不清、音量下降。
                // 連續函數的情況下，簡諧波，取區間平均值，仍是簡諧波。離散數列的情況下，波形會稍微失真。
                // // 延遲 16000 / 48000 = 0.25 秒，音量減少一半。k = 16000;
                int k = Math.round(audioSample.getSampleData().length / 3);
                sumhSmoothing = sumhSmoothing + reSampleData[i];
                if (i - k >= 0) {
                    sumhSmoothing = sumhSmoothing - reSampleData[i - k];
                    reSampleData[i] = sumhSmoothing / k;
                }
            }

            if (Short.MAX_VALUE < reSampleData[i]) {
                //System.out.println(LOG_TAG + ": " + "audioSample.getAudioData InValue: MAX_VALUE ");
                Log.d(LOG_TAG, "audioSample.getAudioData InValue: MAX_VALUE ");
                reSampleData[i] = Short.MAX_VALUE;
            } else if (reSampleData[i] < Short.MIN_VALUE) {
                //System.out.println(LOG_TAG + ": " + "audioSample.getAudioData InValue: MIN_VALUE ");

                reSampleData[i] = Short.MIN_VALUE;
            }
        }

//        reSampleData = new double[this.fourierSize];
//        AudioUtil.getInstance().sineWave(reSampleData, 16, this.sampleRateInHz, 30);

        audioSample.setSampleData(reSampleData);

        //this.fourier = this.transformer.transform(reSampleData, TransformType.FORWARD);

        FastFourierTransformer fourierTransformer = new FastFourierTransformer(DftNormalization.STANDARD);
        this.fourier = fourierTransformer.transform(reSampleData, TransformType.FORWARD);

//        Log.d(LOG_TAG, "reSampleData: " + (null == reSampleData ? "is null."
//                : ToStringBuilder.reflectionToString(reSampleData, ToStringStyle.MULTI_LINE_STYLE)));

//        Log.d(LOG_TAG, "reSampleData[ 1]: " + (null == reSampleData ? "is null."
//                : reSampleData[1]));
//        Log.d(LOG_TAG, "reSampleData[-1]: " + (null == reSampleData ? "is null."
//                : reSampleData[reSampleData.length - 1]));
    }

    /**
     * magnitude [dB] = 20 * Log(sqr(Re^2 + Im^2))
     * +db = 10*log10(b) -> 2 ~ 10
     */
    private double toMagnitude(Complex complex) {
        double retMagnitude = 0d;
//double magnitude = 20 * Math.log10(Math.sqrt(real * real + imaginary * imaginary));
        retMagnitude = Math.pow(complex.getReal(), 2) + Math.pow(complex.getImaginary(), 2);
        //retMagnitude = retMagnitude / (double) bufferSize;
        retMagnitude = Math.sqrt(retMagnitude);
        retMagnitude = Math.log10(retMagnitude);
        retMagnitude = 20.0 * retMagnitude;

        //int dbValue = (int) (10 * Math.log10(retMagnitude));

        if (retMagnitude < 0) {
            retMagnitude = 0;
        }

        return retMagnitude;
    }

    private Complex toComplex(Complex complex, double magnitude, double magnitudeFired) {
        Complex retComplex = null;

        double magnitudeFac = 0;
        if (false) {
            magnitudeFac = (magnitudeFired - magnitude) / 20.0;
            magnitudeFac = Math.pow(10, magnitudeFac);
        } else {
            magnitudeFac = this.magnitudeFactor;

            //magnitudeFac = magnitudeFac * (this.firedCount / (this.firedCountMax * 1.0));
            //magnitudeFac = magnitudeFac * Math.sqrt(this.firedCount / (this.firedCountMax * 1.0));
            magnitudeFac = magnitudeFac * Math.pow(this.firedCount / (this.firedCountMax * 1.0), 3);
            // XmagnitudeFac = magnitudeFac * (this.firedCount / (this.firedCountMax * 1.0) + 0.3);
        }

        retComplex = complex.multiply(magnitudeFac);

        return retComplex;
    }

    private String toLogTxt(AudioSample audioSample, AudioSample audioSamplePre, int binIndex) {
        return this.toLogTxt(audioSample, audioSamplePre, binIndex, 0.0);
    }

    private String toLogTxt(AudioSample audioSample, AudioSample audioSamplePre, int binIndex, double magnitudeFired) {
        String retLogTxt = " ";

        if (true) {
            if (ArrayUtils.contains(this.lowerBinIndexs, binIndex)) {
                retLogTxt = retLogTxt + "lowerBin: ";
            } else if (ArrayUtils.contains(this.upperBinIndexs, binIndex)) {
                retLogTxt = retLogTxt + "upperBin: ";
            }

            //retLogTxt = retLogTxt + DateFormatUtils.format(this.firedTimestamp, "yyyy-MM-dd HH:mm:ss.SSS ");
            //retLogTxt = retLogTxt + DateFormatUtils.format(this.firedTimestamp, "MM-dd HH:mm:ss.SSS ");

            retLogTxt = retLogTxt + doubleFormat.format(audioSample.getFreqInHertz()[binIndex]) + "" + this.numberFormat.format(binIndex);

            retLogTxt = retLogTxt + ", fired: " + BooleanUtils.toString(this.fired, "1", "0");

            retLogTxt = retLogTxt + ", magnitudePre: " + (null == audioSamplePre ? "xxxxx.xx" : this.magnitudeFormat.format(audioSamplePre.getMagnitude()[binIndex]));
            retLogTxt = retLogTxt + ", binFactorPre: " + (null == audioSamplePre ? "x.x" : audioSamplePre.getBinFactor()[binIndex]);

            retLogTxt = retLogTxt + ", magnitude: " + this.magnitudeFormat.format(audioSample.getMagnitude()[binIndex]);
            retLogTxt = retLogTxt + ", magnitudeAvg: " + magnitudeFormat.format(this.magnitudeAvg[binIndex]);
            retLogTxt = retLogTxt + ", magnitudeAvgMax: " + this.magnitudeFormat.format(this.magnitudeAvgMax[binIndex]);

            if (ArrayUtils.contains(this.lowerBinIndexs, binIndex)) {
                retLogTxt = retLogTxt + ", lowerBinFactorPreMix: " + this.lowerBinFactorPreMix;
                retLogTxt = retLogTxt + ", lowerBinFactorMix: " + this.lowerBinFactorMix;
            } else if (ArrayUtils.contains(this.upperBinIndexs, binIndex)) {
                retLogTxt = retLogTxt + ", upperBinFactorPreMix: " + this.upperBinFactorPreMix;
                retLogTxt = retLogTxt + ", upperBinFactorMix: " + this.upperBinFactorMix;
            }

            retLogTxt = retLogTxt + ", binFactor: " + audioSample.getBinFactor()[binIndex];
            //double binIndexFactor = audioSample.getBinFactor()[binIndex] * lowerBinFactorMix / (this.lowerBinIndexs.length * 1.0);

            retLogTxt = retLogTxt + ", firedCount: " + this.numberFormat.format(this.firedCount);
            retLogTxt = retLogTxt + ", fightBack: " + BooleanUtils.toString(this.fightBack, "1", "0");

            retLogTxt = retLogTxt + ", momentPre: " + (null == audioSamplePre ? " x.x" : this.numberFormat.format(audioSamplePre.getMoment()[binIndex]));
            retLogTxt = retLogTxt + ", moment: " + this.numberFormat.format(audioSample.getMoment()[binIndex]);
            if (ArrayUtils.contains(this.lowerBinIndexs, binIndex)) {
                retLogTxt = retLogTxt + ", lowerMomentPreMix: " + this.numberFormat.format(this.lowerMomentPreMix);
                retLogTxt = retLogTxt + ", lowerMomentMix: " + this.numberFormat.format(this.lowerMomentMix);
            } else if (ArrayUtils.contains(this.upperBinIndexs, binIndex)) {
                retLogTxt = retLogTxt + ", upperMomentPreMix: " + " xx";
                retLogTxt = retLogTxt + ", upperMomentMix: " + " xx";
            }

            retLogTxt = retLogTxt + ", magnitudeFired: " + this.doubleFormat.format(magnitudeFired);

            retLogTxt = retLogTxt + " " + this.doubleFormat.format(this.fourier[binIndex].getReal());
            retLogTxt = retLogTxt + " " + this.doubleFormat.format(this.fourier[binIndex].getImaginary());
            retLogTxt = retLogTxt + " " + this.doubleFormat.format(this.fourier[binIndex].getArgument());
        }

        return retLogTxt;
    }

    private void processFourier(AudioSample audioSample, AudioSample audioSamplePre, int binIndex) {
        double real = (this.fourier[binIndex].getReal());
        double imaginary = (this.fourier[binIndex].getImaginary());

        // magnitude [dB] = 20 * Log(sqr(Re^2 + Im^2))
        //double magnitude = 20 * Math.log10(Math.sqrt(real * real + imaginary * imaginary));
        double magnitude = this.toMagnitude(this.fourier[binIndex]);
        audioSample.getMagnitude()[binIndex] = magnitude;

        // 相位調變（調相） phase 幅角
        double argument = this.fourier[binIndex].getArgument();
    }

    private void processFourier(AudioSample audioSample) {
        AudioSample audioSamplePre = null;
        if (this.audioSampleQueue.size() > 0) {
            audioSamplePre = this.audioSampleQueue.get(this.audioSampleQueue.size() - 1);
        }

        for (int binIndex = 0; binIndex < this.fourierSize; binIndex++) {
            this.processFourier(audioSample, audioSamplePre, binIndex);

            //frequency = (sampleRate * index) / audioFrames;
        }
    }

    private void processMagnitude(AudioSample audioSample) {
        AudioSample audioSamplePre = null;
        if (this.audioSampleQueue.size() > 0) {
            audioSamplePre = this.audioSampleQueue.get(this.audioSampleQueue.size() - 1);
        }

        this.magnitudeAvgLogCount = this.magnitudeAvgLogCount + 1;
        for (int binIndex = 0; binIndex < this.fourier.length; binIndex++) {

            if (0 == binIndex) {
            } else {
                this.processMagnitude(audioSample, audioSamplePre, binIndex);
            }
        }
        if (25 * 30 < this.magnitudeAvgLogCount) {
            this.magnitudeAvgLogCount = 0;
        }
    }

    private void processMagnitude(AudioSample audioSample, AudioSample audioSamplePre, int binIndex) {

        AudioSample audioSampleAvg = null;
        double magnitudeFired = 0.0;
        if (0 == binIndex) {

        } else if (ArrayUtils.contains(this.lowerBinIndexs, binIndex)
                || ArrayUtils.contains(this.upperBinIndexs, binIndex)) {

            double argA = Math.pow(0.1, 2); //55.09672487608897
            if (this.audioSampleQueue.isEmpty() && 0 == this.magnitudeAvg[binIndex]) {
                argA = 1.0001;
            } else if (!this.withMonitor) {
                argA = 0.7;
            } else if (null != audioSamplePre && null != audioSamplePre.getBinFactor() && 0 < audioSamplePre.getBinFactor()[binIndex]) {
                argA = 0.005;
            } else if (this.fired && this.withMonitor) {
                argA = Math.pow(0.1, 9);
            } else if (this.firedCount > 0 && this.withMonitor) {
                argA = 0;//Math.pow(0.01, 13);
            } else if (null != audioSamplePre && 0 < audioSamplePre.getBinFactor()[binIndex] //
                    && 0.0 < audioSample.getBinFactor()[binIndex] && this.withMonitor) {
                argA = 0.0;
            } else if (0.0 < audioSample.getBinFactor()[binIndex] && this.withMonitor) {
                argA = Math.pow(0.1, 11);
            } else if (1.0 < audioSample.getBinFactor()[binIndex] && this.withMonitor) {
                argA = Math.pow(0.1, 13);

            } else if (audioSample.getMagnitude()[binIndex] > this.magnitudeAvg[binIndex]) {
                argA = Math.pow(0.1, 2);
            } else if (audioSample.getMagnitude()[binIndex] < this.magnitudeAvg[binIndex]) {
                argA = Math.pow(0.1, 2);
            }

            double magnitudesAvg = Math.sqrt( //
                    argA * Math.pow(audioSample.getMagnitude()[binIndex], 2) + //
                            (1 < argA ? 0 : 1 - argA) * Math.pow(this.magnitudeAvg[binIndex], 2) //
            );

            // old
//            double magnitudesAvg = Math.sqrt( //
//                    argA * Math.pow(audioSample.getMagnitude()[binIndex], 2) + //
//                            (1 < argA ? 0 : 1 - argA) * Math.pow(this.magnitudeAvg[binIndex], 2) //
//            );

            this.magnitudeAvg[binIndex] = magnitudesAvg;

//            if (magnitudesAvg < 10) {
//                this.magnitudeFactor = 390;
//            } else if (magnitudesAvg < 40) {
//                this.magnitudeFactor = 390;
//            } else {
//                this.magnitudeFactor = 390;
//            }

            if (this.onlyFilterLowerBinMagnitude) {
                if (ArrayUtils.contains(this.lowerBinIndexs, binIndex)) {
                    //this.fourier[binIndex] = this.fourier[binIndex].multiply(this.magnitudeFactor);
                    this.fourier[binIndex] = this.toComplex(this.fourier[binIndex], audioSample.getMagnitude()[binIndex], this.firedMagnitude);
                } else {
                    this.fourier[binIndex] = this.fourier[binIndex].multiply(0.0);
                }
            } else {
                //this.fourier[binIndex] = this.fourier[binIndex].multiply(this.magnitudeFactor);
                this.fourier[binIndex] = this.toComplex(this.fourier[binIndex], audioSample.getMagnitude()[binIndex], this.firedMagnitude);
            }
        } else {
            //this.magnitudeAvg[binIndex] = 0;

            if (this.onlyFilterLowerBinMagnitude) {
                this.fourier[binIndex] = this.fourier[binIndex].multiply(0.0);
            } else {
                //this.fourier[binIndex] = this.fourier[binIndex].multiply(this.magnitudeFactor);
                this.fourier[binIndex] = this.toComplex(this.fourier[binIndex], audioSample.getMagnitude()[binIndex], this.firedMagnitude);
            }
        }

        boolean isLog = true;
        if (isLog) {
            if (ArrayUtils.contains(this.lowerBinIndexs, binIndex) || //
                    ArrayUtils.contains(this.upperBinIndexs, binIndex)
                    ) {

                if (false && 2 < this.lowerBinFactorPreMix) {
                /* make lagency for log */
                    magnitudeFired = this.toMagnitude(this.fourier[binIndex]);
                    //System.out.println("magnitudeAvg " + this.toLogTxt(audioSample, audioSamplePre, binIndex, magnitudeFired));
                    Log.d(LOG_TAG, "magnitudeAvg " + this.toLogTxt(audioSample, audioSamplePre, binIndex, magnitudeFired));
                } else if (false && 4 < this.lowerMomentPreMix) {
                    magnitudeFired = this.toMagnitude(this.fourier[binIndex]);
                    //System.out.println("magnitudeAvg " + this.toLogTxt(audioSample, audioSamplePre, binIndex, magnitudeFired));
                    Log.d(LOG_TAG, "magnitudeAvg " + this.toLogTxt(audioSample, audioSamplePre, binIndex, magnitudeFired));
                } else if (25 * 30 < this.magnitudeAvgLogCount) {
                    magnitudeFired = this.toMagnitude(this.fourier[binIndex]);
                    //System.out.println("magnitudeAvg " + this.toLogTxt(audioSample, audioSamplePre, binIndex, magnitudeFired));
                    Log.d(LOG_TAG, "magnitudeAvg " + this.toLogTxt(audioSample, audioSamplePre, binIndex, magnitudeFired));

                    //} else if ((this.lowerBinFactorPreVoted - 1) < this.lowerBinFactorPreMix & 0 < this.lowerBinFactorMix) {
                } else if (0 < this.lowerBinFactorMix) {
                    magnitudeFired = this.toMagnitude(this.fourier[binIndex]);
                    //System.out.println("magnitudeAvg " + this.toLogTxt(audioSample, audioSamplePre, binIndex, magnitudeFired));
                    Log.d(LOG_TAG, "magnitudeAvg " + this.toLogTxt(audioSample, audioSamplePre, binIndex, magnitudeFired));

                } else if (false && (
                        1 == 0
                                //|| 1 == 1
                                || (null != audioSamplePre && null != audioSamplePre.getBinFactor() && audioSamplePre.getBinFactor()[05] > 0)
                        //|| audioSample.getMagnitude()[05] > (this.magnitudeAvgMax[05])
                        //|| audioSample.getMagnitude()[this.matchedLowerBinIndex] > (this.magnitudeAvgMax[this.matchedLowerBinIndex])
                )) {
                    //}else if (true){
                    magnitudeFired = this.toMagnitude(this.fourier[binIndex]);
                    //System.out.println("magnitudeAvg " + this.toLogTxt(audioSample, audioSamplePre, binIndex, magnitudeFired));
                    Log.d(LOG_TAG, "magnitudeAvg " + this.toLogTxt(audioSample, audioSamplePre, binIndex, magnitudeFired));
                } else if (false) {
                    magnitudeFired = this.toMagnitude(this.fourier[binIndex]);
                    //System.out.println("magnitudeAvg Every " + this.toLogTxt(audioSample, audioSamplePre, binIndex, magnitudeFired));
                    Log.d(LOG_TAG, "magnitudeAvg Every " + this.toLogTxt(audioSample, audioSamplePre, binIndex, magnitudeFired));
                }
            } else if (ArrayUtils.contains(this.upperBinIndexs, binIndex)) {

            }
        }
    }

    private void process(AudioSample audioSample) {

        AudioSample audioSamplePre = null;
        if (this.audioSampleQueue.size() > 0) {
            audioSamplePre = this.audioSampleQueue.get(this.audioSampleQueue.size() - 1);
        }

        int fourierFilterSize = this.fourier.length;

        if (this.onlyFilterLowerBinMagnitude) {
            fourierFilterSize = this.lowerBinIndexs[this.lowerBinIndexs.length - 1];
        }

        for (int binIndex = 0; binIndex < fourierFilterSize; binIndex++) {
            this.processFourier(audioSample, audioSamplePre, binIndex);
        }

        for (int binIndex = 0; binIndex < fourierFilterSize; binIndex++) {
            this.fourier[binIndex] = this.toComplex(this.fourier[binIndex], audioSample.getMagnitude()[binIndex], this.firedMagnitude);
        }
    }

    private void processFire(AudioSample audioSample) {

        boolean withFiredLog = false;

        AudioSample audioSamplePeek = this.audioSampleQueue.peek();
        AudioSample audioSamplePre = null;
        if (this.audioSampleQueue.size() > 0) {
            audioSamplePre = this.audioSampleQueue.get(this.audioSampleQueue.size() - 1);
        }

        //Log.d(LOG_TAG, "binIndex   fired: ");
        //Log.d(LOG_TAG, "binIndex  unFired: ");

        //for (int lowerBinIndex = 0; lowerBinIndex < this.lowerBinIndexs.length; lowerBinIndex++) {
        //    int binIndex = this.lowerBinIndexs[lowerBinIndex];
        for (int binIndex = 0; binIndex < this.fourier.length; binIndex++) {
            this.processFire(audioSample, audioSamplePre, audioSamplePeek, binIndex);
        }

        this.lowerBinFactorPreVoted = (this.lowerBinIndexs.length) * 2.0 / 3.0 - this.lowerBinIndexs.length * 0.10;
        this.lowerBinFactorVoted = (this.lowerBinIndexs.length) * 2.0 / 3.0 - this.lowerBinIndexs.length * 0.10;


        boolean logUnfired = false;

        // upperFactorPreMix: 2.0 X
        this.firedCount = (0 < this.firedCount ? this.firedCount - 1 : 0);
        if (this.lowerBinFactorPreVoted < this.lowerBinFactorPreMix & 0 < lowerBinFactorMix) {
            if ((this.lowerBinFactorVoted - 0) < this.lowerBinFactorMix) {
                //if ((this.firedCountMax * 0.8 < this.firedCount && ((this.lowerMomentPreMix / 2 + 0.5) * 1) < this.lowerMomentMix)) {
                if (this.firedCountMax * 0.8 < this.firedCount) {
                    //System.out.println("  fired disabled: lowerMomentPreMix: " + this.lowerMomentPreMix + ", lowerMomentMix: " + this.lowerMomentMix);
                    Log.d(LOG_TAG, "  fired disabled: firedCount: " + this.firedCount + ", lowerMomentPreMix: " + this.lowerMomentPreMix + ", lowerMomentMix: " + this.lowerMomentMix);
                    withFiredLog = true;

                    this.fired = false;
                    this.firedCount = 0;
                } else if (this.fightBackOn && (this.firedCountMax * 0.1) < this.firedCount && this.firedCount < (this.fightBackCount)) {

                    //System.out.println("  fired fightBack:  firedCount: " + this.firedCount);
                    Log.d(LOG_TAG, "  fired fightBack:  firedCount: " + this.firedCount);
                    withFiredLog = true;

                    this.fightBack = true;
                    this.fired = false;
                    this.firedCount = (0 < this.firedCount ? this.firedCount : this.firedCountMax);
                } else {
                    this.fired = true;
                    this.firedCount = (0 < this.firedCount ? this.firedCount : this.firedCountMax);

                    //                    if(this.firedCount == (this.firedCountMax - 2)) {
                    //                        this.fired = false;
                    //                    }else {
                    //                        this.fired = true;
                    //                    }
                }
            } else {
                this.fired = false;
            }

            //System.out.println("unFired Voted lowerBinFactorPreVoted: " + magnitudeFormat.format(this.lowerBinFactorPreVoted) + " < " + this.lowerBinFactorPreMix + ",  lowerBinFactorVoted: " + magnitudeFormat.format(this.lowerBinFactorVoted) + " <  " + this.lowerBinFactorMix
            //        + ", fired: " + BooleanUtils.toString(this.fired, "1", "0") + ", firedCount: " + this.numberFormat.format(this.firedCount));
            Log.d(LOG_TAG, "unFired Voted lowerBinFactorPreVoted: " + magnitudeFormat.format(this.lowerBinFactorPreVoted) + " < " + this.lowerBinFactorPreMix + ",  lowerBinFactorVoted: " + magnitudeFormat.format(this.lowerBinFactorVoted) + " <  " + this.lowerBinFactorMix
                    + ", fired: " + BooleanUtils.toString(this.fired, "1", "0") + ", firedCount: " + this.numberFormat.format(this.firedCount));
        } else {
            this.fired = false;
        }

        int upperFactorMix = 0;
        double[] upperBinAvgMax = new double[this.fourier.length];
        for (int upperBinIndex = 0; upperBinIndex < this.upperBinIndexs.length; upperBinIndex++) {
            int binIndex = this.upperBinIndexs[upperBinIndex];

            //this.upperBinMin = audioEvent.getMagnitudesAvg()[binIndex] * 1.27; // min value

            upperBinAvgMax[binIndex] = this.magnitudeAvg[binIndex] * 1.30; //
            audioSample.getBinFactor()[binIndex] = ((upperBinAvgMax[binIndex] < audioSample.getMagnitude()[binIndex]) ? 1 : 0);

            //audioEvent.getMagnitudesAvg()[binIndex] = audioEvent.getMagnitudesAvg()[binIndex] * 0.9;

            upperFactorMix = upperFactorMix + (int) audioSample.getBinFactor()[binIndex];
        }

        //boolean factorMix = lowerBinFactorMix;
        for (int binIndex = 0; binIndex < this.binIndexLength; binIndex++) {
            //if (1 == lowerBinFactorMix && ((ArrayUtils.contains(this.lowerBinIndexs, binIndex)) || (ArrayUtils.contains(this.upperBinIndexs, binIndex) || 13 == binIndex || 14 == binIndex))) {
            if (((ArrayUtils.contains(this.lowerBinIndexs, binIndex)) || (ArrayUtils.contains(this.upperBinIndexs, binIndex)))) {

                //this.lowerBinUnFired = 50;
                if (false) {
                } else if (ArrayUtils.contains(this.lowerBinIndexs, binIndex)) {
                    //  || (ArrayUtils.contains(this.upperBinIndexs, binIndex))
                    if (this.fired) {
                        //System.out.println("  fired " + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                        Log.d(LOG_TAG, "  fired " + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                    } else if ((1 == 0 || (this.firedCountMax - 2) < this.firedCount)) {
                        //System.out.println("  fired " + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                        Log.d(LOG_TAG, "  fired " + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                    } else if (this.fightBack) {
                        //System.out.println("  fired " + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                        Log.d(LOG_TAG, "  fired " + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                    } else if (withFiredLog) {
                        //System.out.println("  fired " + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                        Log.d(LOG_TAG, "  fired " + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                    } else if (this.lowerBinFactorPreVoted < this.lowerBinFactorPreMix & 0 < lowerBinFactorMix) {
                        //System.out.println("unFired Voted" + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                        Log.d(LOG_TAG, "unFired Voted" + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                    } else if (this.lowerBinFactorPreVoted < this.lowerBinFactorPreMix) {
                        //System.out.println("unFired " + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                        Log.d(LOG_TAG, "unFired " + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                    } else if (false) {
                        //System.out.println("unFired " + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                        Log.d(LOG_TAG, "unFired " + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                    }
                }
            }
        }

    }

    private void processFire(AudioSample audioSample, AudioSample audioSamplePre, AudioSample audioSamplePeek, int binIndex) {

        if (false || //
                ArrayUtils.contains(this.lowerBinIndexs, binIndex) || //
                ArrayUtils.contains(this.upperBinIndexs, binIndex) || //
                false) {

            audioSample.getBinFactor()[binIndex] = ((this.magnitudeAvgMax[binIndex] < audioSample.getMagnitude()[binIndex]) ? 1 : 0);

            if (ArrayUtils.contains(this.lowerBinIndexs, binIndex)) {

                if (null != audioSamplePre && null != audioSamplePre.getBinFactor() && 0 < (int) audioSamplePre.getBinFactor()[binIndex]) {
                    if (audioSample.getMagnitude()[binIndex] > this.magnitudeAvg[binIndex]) {
                        //audioSample.getBinFactor()[binIndex] = audioSample.getBinFactor()[binIndex] + 0.5;
                    }
                }

                this.lowerBinFactorMix = this.lowerBinFactorMix + (int) audioSample.getBinFactor()[binIndex];
                this.lowerBinFactorPreMix = this.lowerBinFactorPreMix + (null == audioSamplePre ? 0 : audioSamplePre.getBinFactor()[binIndex]);


            } else if (ArrayUtils.contains(this.upperBinIndexs, binIndex)) {
                this.upperBinFactorMix = this.upperBinFactorMix + (int) audioSample.getBinFactor()[binIndex];
                this.upperBinFactorPreMix = this.upperBinFactorPreMix + (null == audioSamplePre ? 0 : audioSamplePre.getBinFactor()[binIndex]);
            }

            if (null != audioSamplePre) {
                if (audioSample.getMagnitude()[binIndex] < audioSamplePre.getMagnitude()[binIndex]) {
                    audioSample.getMoment()[binIndex] = -1;
                } else if (audioSamplePre.getMagnitude()[binIndex] < audioSample.getMagnitude()[binIndex]) {
                    audioSample.getMoment()[binIndex] = 1;
                } else {
                    audioSample.getMoment()[binIndex] = audioSamplePre.getMoment()[binIndex];
                }

                if (ArrayUtils.contains(this.lowerBinIndexs, binIndex)) {
                    if (0 < audioSamplePre.getMoment()[binIndex]) {
                        this.lowerMomentPreMix = this.lowerMomentPreMix + 1;
                    }

                    if (0 < audioSample.getMoment()[binIndex]) {
                        this.lowerMomentMix = this.lowerMomentMix + 1;
                    }
                }
            }

//            this.magnitudeAvgMax[binIndex] = Math.sqrt(Math.pow(this.magnitudeAvg[binIndex], 2) + //
//                    Math.pow(this.magnitudeAvg[binIndex] - 4.4, 2));

            double magnitudeAvgFactor = 7.0;

            magnitudeAvgFactor = 15;
            //magnitudeAvgFactor = audioSample.getMagnitude()[binIndex] * 0.15;
            if ((!this.withMonitor && (0 >= this.magnitudeAvgMax[binIndex]) || (this.magnitudeAvg[binIndex] > this.magnitudeAvgMax[binIndex]))) {
                this.magnitudeAvgMax[binIndex] = Math.sqrt(Math.pow(this.magnitudeAvg[binIndex], 2) + Math.pow(magnitudeAvgFactor, 2));
                //Math.sqrt(Math.pow(this.magnitudeAvg[binIndex], 2) + Math.pow(magnitudeAvgFactor, 2));
            } else if (!this.withMonitor) {
                this.magnitudeAvgMax[binIndex] = Math.sqrt(Math.pow(this.magnitudeAvg[binIndex], 2) + Math.pow(magnitudeAvgFactor, 2));
                //} else if (this.fired || this.firedCount > 0) {
            } else if (this.fired) {
                if (ArrayUtils.contains(this.lowerBinIndexs, binIndex)) {
                    //System.out.println(" fired  magnitudeAvgMax " + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                    Log.d(LOG_TAG, "  fired magnitudeAvgMax " + this.toLogTxt(audioSample, audioSamplePre, binIndex));
                }
            } else if (false && audioSamplePre.getBinFactor()[binIndex] > 0) {
                if (audioSample.getMagnitude()[binIndex] > this.magnitudeAvgMax[binIndex]) {

                } else {

                }
            } else if (true) {

                if (50 > this.magnitudeAvg[binIndex]) {
                    magnitudeAvgFactor = this.magnitudeAvg[binIndex] - 39.51;
                } else if (60 > this.magnitudeAvg[binIndex]) {
                    magnitudeAvgFactor = this.magnitudeAvg[binIndex] - 45.51;
                } else if (70 > this.magnitudeAvg[binIndex]) {
                    magnitudeAvgFactor = this.magnitudeAvg[binIndex] - 49.51;
                } else if (80 > this.magnitudeAvg[binIndex]) {
                    magnitudeAvgFactor = this.magnitudeAvg[binIndex] - 34.51;
                } else if (90 > this.magnitudeAvg[binIndex]) {
                    magnitudeAvgFactor = this.magnitudeAvg[binIndex] - 55.51;
                } else {
                    magnitudeAvgFactor = 25.51;
                }

                magnitudeAvgFactor = this.magnitudeAvg[binIndex] / 10.0 * 2 + 30.5;
                //magnitudeAvgFactor = 20.00 + 0.01 * 135;

                this.magnitudeAvgMax[binIndex] = Math.sqrt(Math.pow(this.magnitudeAvg[binIndex], 2) + Math.pow(magnitudeAvgFactor, 2));
            } else if (audioSample.getMagnitude()[binIndex] > this.magnitudeAvgMax[binIndex]) {

                if (0 < audioSamplePre.getBinFactor()[binIndex]) {
                    magnitudeAvgFactor = audioSample.getMagnitude()[binIndex] - this.magnitudeAvgMax[binIndex];
                    magnitudeAvgFactor = magnitudeAvgFactor * 0.05;
                    magnitudeAvgFactor = 0.11;
                    this.magnitudeAvgMax[binIndex] = Math.sqrt(Math.pow(this.magnitudeAvgMax[binIndex], 2) + Math.pow(magnitudeAvgFactor, 2));
                    //this.magnitudeAvgMax[binIndex] = this.magnitudeAvgMax[binIndex] + 2;
                } else {
                    magnitudeAvgFactor = audioSample.getMagnitude()[binIndex] - this.magnitudeAvgMax[binIndex];
                    magnitudeAvgFactor = magnitudeAvgFactor * 0.21;
                    magnitudeAvgFactor = 0.21;
                    this.magnitudeAvgMax[binIndex] = Math.sqrt(Math.pow(this.magnitudeAvgMax[binIndex], 2) + Math.pow(magnitudeAvgFactor, 2));
                }

            } else if (audioSample.getMagnitude()[binIndex] > this.magnitudeAvg[binIndex]) {

                if (0 < audioSamplePre.getBinFactor()[binIndex]) {
                    magnitudeAvgFactor = audioSample.getMagnitude()[binIndex] - this.magnitudeAvg[binIndex];
                    magnitudeAvgFactor = 0.51;
                    //this.magnitudeAvgMax[binIndex] = this.magnitudeAvgMax[binIndex] - 2;
                    this.magnitudeAvgMax[binIndex] = Math.sqrt(Math.pow(this.magnitudeAvgMax[binIndex], 2) - Math.pow(magnitudeAvgFactor, 2));
                } else {
                    magnitudeAvgFactor = audioSample.getMagnitude()[binIndex] - this.magnitudeAvg[binIndex];
                    magnitudeAvgFactor = 0.51;
                    this.magnitudeAvgMax[binIndex] = Math.sqrt(Math.pow(this.magnitudeAvgMax[binIndex], 2) - Math.pow(magnitudeAvgFactor, 2));
                }

                //magnitudeAvgFactor = audioSample.getMagnitude()[binIndex] - this.magnitudeAvg[binIndex];
                //this.magnitudeAvgMax[binIndex] = Math.sqrt(Math.pow(this.magnitudeAvgMax[binIndex], 2) + Math.pow(magnitudeAvgFactor, 2));

                //magnitudeAvgFactor = this.magnitudeAvgMax[binIndex] - audioSample.getMagnitude()[binIndex] - 1;
                //this.magnitudeAvgMax[binIndex] = Math.sqrt(Math.pow(this.magnitudeAvgMax[binIndex], 2) - Math.pow(magnitudeAvgFactor, 2));
                //magnitudeAvgFactor = 0.8;


            } else if (audioSample.getMagnitude()[binIndex] < this.magnitudeAvg[binIndex]) {

                if (0 < audioSamplePre.getBinFactor()[binIndex]) {
                    //magnitudeAvgFactor = this.magnitudeAvg[binIndex] - audioSample.getMagnitude()[binIndex];
                    magnitudeAvgFactor = 0.61;
                    this.magnitudeAvgMax[binIndex] = Math.sqrt(Math.pow(this.magnitudeAvgMax[binIndex], 2) - Math.pow(magnitudeAvgFactor, 2));
                } else {
                    //magnitudeAvgFactor = this.magnitudeAvg[binIndex] - audioSample.getMagnitude()[binIndex];
                    magnitudeAvgFactor = 0.61;
                    //magnitudeAvgFactor = magnitudeAvgFactor * 1.11;
                    this.magnitudeAvgMax[binIndex] = Math.sqrt(Math.pow(this.magnitudeAvgMax[binIndex], 2) - Math.pow(magnitudeAvgFactor, 2));
                }
            }
            //this.magnitudeAvgMax[binIndex] = this.magnitudeAvgMax[binIndex] - 3;
            //this.magnitudeAvgMax[binIndex] = this.magnitudeAvgMax[binIndex] - 3;

            //this.magnitudeAvgMax[binIndex] = this.magnitudeAvgMax[binIndex] + 2;

//            double magnitudePre = (null == audioSamplePre ? 0 : audioSamplePre.getMagnitude()[lowerBinIndex]);


//            if (this.magnitudeAvg[binIndex] < 5.0) {
//                magnitudeAvgFactor = 30.0;
//            } else if (this.magnitudeAvg[binIndex] < 10.0) {
//                magnitudeAvgFactor = 30.0;
//            } else if (this.magnitudeAvg[binIndex] < 20.0) {
//                magnitudeAvgFactor = 30.0;
//            } else if (this.magnitudeAvg[binIndex] < 25.0) {
//                magnitudeAvgFactor = 33.0;
//            } else if (this.magnitudeAvg[binIndex] < 30.0) {
//                magnitudeAvgFactor = 33.0;
//            } else if (this.magnitudeAvg[binIndex] < 35.0) {
//                magnitudeAvgFactor = 33.0;
//            } else if (this.magnitudeAvg[binIndex] < 40.0) {
//                magnitudeAvgFactor = 33.0;
//            } else if (this.magnitudeAvg[binIndex] < 50.0) {
//                magnitudeAvgFactor = 33.0;
//            } else if (this.magnitudeAvg[binIndex] < 60.0) {
//                magnitudeAvgFactor = 33.0;
//            } else if (this.magnitudeAvg[binIndex] < 65.0) {
//                magnitudeAvgFactor = 33.0;
//            } else if (this.magnitudeAvg[binIndex] < 70.0) {
//                magnitudeAvgFactor = 33.0;
//            } else if (this.magnitudeAvg[binIndex] < 75.0) {
//                magnitudeAvgFactor = 33.0;
//            } else if (this.magnitudeAvg[binIndex] < 80.0) {
//                magnitudeAvgFactor = 33.0;
//            } else if (this.magnitudeAvg[binIndex] < 85.0) {
//                magnitudeAvgFactor = 33.0;
//            } else {
//                magnitudeAvgFactor = 35.5;
//            }


//            magnitudeAvgFactor = Math.abs( audioSample.getMagnitude()[binIndex]- this.magnitudeAvg[binIndex]) * 15;

//            if (ArrayUtils.contains(this.lowerBinIndexs, binIndex)) {
//
//            }
//            if (0==binIndex) {
//                magnitudeAvgFactor = 20.0;
//            }else if (1==binIndex) {
//                magnitudeAvgFactor = 25.0;
//            }else if (2==binIndex) {
//                magnitudeAvgFactor = 33.0;
//            }else{
//                magnitudeAvgFactor = 33.0;
//            }


            // 50 is max
            //this.magnitudeAvgMax[binIndex] = Math.sqrt(Math.pow(this.magnitudeAvg[binIndex], 2) + Math.pow(26, 2)); //10~ close 20
            // this.magnitudeAvgMax[binIndex] = Math.sqrt(Math.pow(this.magnitudeAvg[binIndex], 2) + Math.pow(9, 2)); //0~10


        }
    }

    private void processOut(AudioSample audioSample) {
        AudioSample audioSamplePre = null;
        if (this.audioSampleQueue.size() > 0) {
            audioSamplePre = this.audioSampleQueue.get(this.audioSampleQueue.size() - 1);
        }

        AudioSample audioSampleEcho = this.audioSampleQueue.peek();

        int outValueCount = 0;

        //Log.d(LOG_TAG, "this.withProcessOut: " + this.withProcessOut);
        Complex[] reverseFourier;

        if (true) {
            reverseFourier = this.transformer.transform(this.fourier, TransformType.INVERSE);
        } else {
            Complex[] fourierOut = new Complex[this.fourier.length];
            double[] sampleDataOut = new double[audioSample.getAudioData().length];
            for (int i = 0; i < sampleDataOut.length; i++) {
                sampleDataOut[i] = audioSample.getAudioData()[i] * 0.2;
            }
            FastFourierTransformer fourierTransformer = new FastFourierTransformer(DftNormalization.STANDARD);
            fourierOut = fourierTransformer.transform(sampleDataOut, TransformType.FORWARD);
            //System.out.println("fourierOut.length: " + fourierOut.length);
            for (int binIndex = 0; binIndex < fourierOut.length; binIndex++) {
                if (this.onlyFilterLowerBinMagnitude) {
                    if (ArrayUtils.contains(this.lowerBinIndexs, binIndex)) {
                        //this.fourier[binIndex] = this.fourier[binIndex].multiply(this.magnitudeFactor);
                        //fourierOut[binIndex] = this.toComplex(fourierOut[binIndex], audioSample.getMagnitude()[binIndex], this.firedMagnitude);
                    } else {
                        fourierOut[binIndex] = fourierOut[binIndex].multiply(0.0);
                    }
                }
            }
            reverseFourier = this.transformer.transform(fourierOut, TransformType.INVERSE);
        }

        this.audioDataOut = new short[audioSample.getAudioData().length];
        short[] audioDataOutEcho = new short[audioSample.getAudioData().length];

        //double[] triangle = new double[audioEvent.getAudioData().length];
        //this.windowTriangle(triangle);

        boolean withEcho = false;
        double gainFactor = Math.pow(10, this.volumeFactor / 10.0);
        for (int i = 0; i < audioSample.getAudioData().length; i++) {
            double sData = reverseFourier[i].getReal();
            double sDataEcho = 0d;

            double fireMagnitudeFactor = (this.firedCount) / (this.firedCountMax * 2.0) * (100 / this.magnitudeFactor);

            if (this.fired) {
                fireMagnitudeFactor = 1.0;
            } else {
                fireMagnitudeFactor = (this.firedCount) / (this.firedCountMax) * 0.2;
            }
            sDataEcho = sData + (null == audioSampleEcho ? 0 : audioSampleEcho.getAudioDataOut()[i] * fireMagnitudeFactor);

            audioDataOutEcho[i] = (short) Math.round(sDataEcho);

            if (false) {
                // 聲音訊號的數值，代表空氣振動的幅度。基準訂為 0 ，範圍訂為 ±32767 （當位元深度是 16-bit ）
                if (false || sData < (Short.MIN_VALUE * 0.9) //
                        || (Short.MAX_VALUE * 0.9) < sData) {

                    // https://www.symbolab.com/solver/function-asymptotes-calculator/asymptotes%20f%5Cleft(x%5Cright)%3D2%5Ccdot%5Cleft(%5Cfrac%7B1%7D%7B1%2B%20e%5E%7B-6%5Ccdot%5Cfrac%7Bx%5E1%7D%7B10%7D%7D%7D-0.5%5Cright)%5Ccdot10
                    double factor = (6 * sData) / (double) Short.MAX_VALUE;
                    factor = 1.0 + Math.pow(Math.E, -factor);
                    factor = (1.0 / factor - 0.5);
                    factor = factor * (double) Short.MAX_VALUE;
                    sData = factor;
                }
            }

            if (0 == this.gain) {
                this.audioDataOut[i] = (short) Math.round(sData);
            } else if (false && Short.MAX_VALUE < Math.round(sData * (1.2f / this.gain))) {
                outValueCount = outValueCount + 1;
                audioDataOut[i] = Short.MAX_VALUE;
                //this.magnitudeFactor = this.magnitudeFactor * 0.9;
                Log.d(LOG_TAG, "audioSample.getAudioData OutValue: MAX_VALUE " + //
                        this.volumeFactor + ", " + this.numberFormat.format(outValueCount) + ", " + audioSample.getAudioData().length);
            } else if (false && Math.round(sData * (1.2f / this.gain)) < Short.MIN_VALUE) {
                outValueCount = outValueCount + 1;
                audioDataOut[i] = Short.MIN_VALUE;
                //this.magnitudeFactor = this.magnitudeFactor * 0.9;
                Log.d(LOG_TAG, "audioSample.getAudioData OutValue: MIN_VALUE " + //
                        this.volumeFactor + ", " + this.numberFormat.format(outValueCount) + ", " + audioSample.getAudioData().length);
            } else {
                //this.audioDataOut[i] = (short) Math.round(sData * (1.2 / this.gain));
                //this.audioDataOut[i] = (short) Math.round(sData * (0.8 / this.gain));
                //this.audioDataOut[i] = (short) Math.round((sData * 0.20) / this.gain);
                this.audioDataOut[i] = (short) Math.round(sData * 1.0);
            }
        }

        audioSample.setAudioDataOut(this.audioDataOut);

        AudioSample audioSampleOut = audioSample;

        if (this.audioSampleQueue.maxSize() == this.audioSampleQueue.size()) {
            audioSampleOut = this.audioSampleQueue.poll();
        }

        if (true && null != audioSamplePre) {
            audioSampleOut = audioSamplePre;
        } else {
            audioSampleOut = audioSample;
        }

        if (withEcho) {
            this.audioDataOut = audioDataOutEcho;
        } else {
            this.audioDataOut = audioSampleOut.getAudioDataOut();
        }
    }

    private void windowHamming(double samples[]) {
        this.window = new double[samples.length];

        for (int i = 0; i < samples.length; i++) {
            //samples[i] = samples[i] * (0.54f - 0.46f * Math.cos(Math.PI * i / (samples.length - 1)));
            this.window[i] = (0.54f - 0.46f * Math.cos(Math.PI * i / (samples.length - 1)));
            samples[i] = samples[i] * this.window[i];
        }
    }

    private void windowTriangle(double window[]) {
        for (int i = 0; i < window.length / 2; ++i) {
            window[i] = window[window.length - 1 - i] = (float) i / (float) (window.length / 2);
        }
    }

    private AudioSample getAudioSamplePre() {
        AudioSample audioSamplePre = null;
        if (this.audioSampleQueue.size() > 0) {
            audioSamplePre = this.audioSampleQueue.get(this.audioSampleQueue.size() - 1);
        }

        return audioSamplePre;
    }

    public void filter(AudioEvent audioEvent) throws Throwable {

        try {
            //for (int i = 0; i < audioEvent.getAudioData().length; i++) {
            //    this.audioDataQueue.add(audioEvent.getAudioData()[i]);

            //Log.d(LOG_TAG, "this.audioDataQueue.size: " + this.audioDataQueue.size());
            //}

            AudioSample audioSamplePre = this.getAudioSamplePre();
            AudioSample audioSample = AudioSample.newInstance(audioEvent);
            this.reset(audioEvent, audioSample);

            this.processIn(audioSample);

            if (true && !this.firedAllTheTime && !this.onlyFilterLowerBinMagnitude) { // test device first
                //this.processFourier(audioSample);
                this.process(audioSample);
            } else if (true) {
                this.processFourier(audioSample);
                this.processFire(audioSample);
                this.processMagnitude(audioSample);
            }

            this.processOut(audioSample);

            if (this.firedAllTheTime) {
                audioEvent.setAudioData(this.audioDataOut);
            } else if (0 < this.firedCount) {
                audioEvent.setAudioData(this.audioDataOut);
            } else {
                audioEvent.setAudioData(new short[audioSample.getAudioData().length]);
            }

            {
                audioSample.setFired(this.fired);
                audioEvent.setFightBack(audioEvent.isFightBack() || this.fightBack);
            }

            //this.firedCountMax < this.firedCount
            if (false && null != audioSamplePre && audioEvent.isWithMonitor() && this.fired) {

                // write database
                NoiseTO srcNoiseTO = new NoiseTO();
                srcNoiseTO.setNoiseTimestamp(new Timestamp(Calendar.getInstance().getTimeInMillis()));
                srcNoiseTO.setNoiseDataTOs(new HashSet<NoiseDataTO>());

                for (int i = 0; i < audioSample.getAudioData().length; i++) {
                    NoiseDataTO srcNoiseDataTO = new NoiseDataTO();
                    srcNoiseTO.getNoiseDataTOs().add(srcNoiseDataTO);
                    //Log.d(LOG_TAG, "audioSample.getAudioData: " + audioSample.getAudioData()[i]);
                    srcNoiseDataTO.setSample(audioSamplePre.getAudioData()[i]);
                }

                //EntityManagerContext.merge(srcNoiseTO);
                EntityManagerContext.entityQueue.add(srcNoiseTO);
            }

            if (false) {
                Log.d(LOG_TAG, "audioSample.getAudioData: " + (null == audioSample || null == audioSample.getAudioData() ? "is null."
                        : ToStringBuilder.reflectionToString(audioSample.getAudioData(), ToStringStyle.MULTI_LINE_STYLE)));
            }

            if (false) {
                Log.d(LOG_TAG, "audioEvent.getAudioData: " + (null == audioEvent || null == audioEvent.getAudioData() ? "is null."
                        : ToStringBuilder.reflectionToString(audioEvent.getAudioData(), ToStringStyle.MULTI_LINE_STYLE)));
            }

            this.audioSampleQueue.add(audioSample);

        } catch (Throwable e) {
            System.err.println(e.getMessage());
            Log.e(LOG_TAG, "", e);

            throw e;
        }
    }
}
