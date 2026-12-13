package net.rawya.dsp.util;

import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.media.MediaRecorder;
import android.media.audiofx.AcousticEchoCanceler;
import android.media.audiofx.AutomaticGainControl;
import android.media.audiofx.Equalizer;
import android.media.audiofx.NoiseSuppressor;
import android.util.Log;

import net.rawya.neighbortmd.util.AppUtil;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.apache.commons.lang3.exception.ExceptionUtils;

/**
 * Copyright (c) RawYa HOME. All rights reserved.
 * <pre>
 * $Author: rawlin $
 * $Revision: 1.1.1.1 $
 * $Date: 2016/11/13 16:05:20 $
 *
 * Description: $RCSfile: AudioUtil.java,v $
 * </pre>
 */
public class AudioUtil {

    private static final String LOG_TAG = AudioUtil.class.getName();

    /* sampling rate 取樣頻率：一秒鐘有多少個訊號。數值越高，音質越好 */
    /* 當取樣頻率是 48000Hz 、框是 512 個訊號，則此框占有 512/48000 ≈ 0.01 秒 */
    public static final int[] SAMPLE_RATE_IN_HZs = {8000, 11025, 16000, 22050, 32000, 44100, 48000, 96000};
    public static final int SAMPLE_RATE_IN_8000 = AudioUtil.SAMPLE_RATE_IN_HZs[0];
    public static final int SAMPLE_RATE_IN_11025 = AudioUtil.SAMPLE_RATE_IN_HZs[1];
    public static final int SAMPLE_RATE_IN_16000 = AudioUtil.SAMPLE_RATE_IN_HZs[2];
    public static final int SAMPLE_RATE_IN_22050 = AudioUtil.SAMPLE_RATE_IN_HZs[3];
    public static final int SAMPLE_RATE_IN_32000 = AudioUtil.SAMPLE_RATE_IN_HZs[4];
    public static final int SAMPLE_RATE_IN_44100 = AudioUtil.SAMPLE_RATE_IN_HZs[5];
    public static final int SAMPLE_RATE_IN_48000 = AudioUtil.SAMPLE_RATE_IN_HZs[6];
    public static final int SAMPLE_RATE_IN_960000 = AudioUtil.SAMPLE_RATE_IN_HZs[7];

    private int audioDataSize = 0;

    private int secondFrameCount = 25;

    private AudioTrack audioTrack = null;

    private static AudioUtil instance = null;

    public static AudioUtil getInstance() {
        if (null == AudioUtil.instance) {
            synchronized (AudioUtil.class) {
                if (null == AudioUtil.instance) {
                    AudioUtil.instance = new AudioUtil();
                    AudioUtil.instance.init();
                }
            }
        }

        return AudioUtil.instance;
    }

    private AudioUtil() {

    }

    private void init() {

    }

    public void allocateAudioEvent(AudioEvent audioEvent) {

        Log.d(LOG_TAG, "audioEvent.sampleRateInHz: " + audioEvent.getSampleRateInHz());
        int audioRecordMinBufferSizeInByte = 0;
        try {
            audioRecordMinBufferSizeInByte = AudioRecord.getMinBufferSize(audioEvent.getSampleRateInHz(), audioEvent.getAudioFormat(), audioEvent.getAudioEncoding());
            //audioRecordMinBufferSizeInByte = audioRecordMinBufferSizeInByte * 2;
            //System.out.println(LOG_TAG + " - " + "audioRecordMinBufferSizeInByte: " + audioRecordMinBufferSizeInByte);
            Log.d(LOG_TAG, "audioRecordMinBufferSizeInByte: " + audioRecordMinBufferSizeInByte);
        } catch (Throwable t) {
            System.err.println(LOG_TAG + " - " + ExceptionUtils.getMessage(t));
            System.err.println(LOG_TAG + " - " + ExceptionUtils.getStackTrace(t));
        }
        try {
            audioEvent.setAudioDataSize(Math.round(audioRecordMinBufferSizeInByte));
            //audioEvent.setAudioDataSize(Math.round(audioRecordMinBufferSizeInByte / 2));
            //System.out.println(LOG_TAG + " - " + "audioEvent.audioDataSize: " + audioEvent.getAudioDataSize());
            Log.d(LOG_TAG, "audioEvent.audioDataSize: " + audioEvent.getAudioDataSize());
        } catch (Throwable t) {
            System.err.println(t);
        }
//        Log.d(LOG_TAG, "ret audioEvent: " + (null == audioEvent ? "is null."
//                : ToStringBuilder.reflectionToString(audioEvent, ToStringStyle.MULTI_LINE_STYLE)));
    }

    public AudioRecord getAudioRecord(AudioEvent audioEvent) {
        AudioRecord audioRecord = null;

        //System.out.println(LOG_TAG + " - " + "audioEvent.getAudioDataSize: " + audioEvent.getAudioDataSize());
        Log.d(LOG_TAG, "audioEvent.getAudioDataSize: " + audioEvent.getAudioDataSize());

        audioRecord = new AudioRecord(MediaRecorder.AudioSource.MIC, audioEvent.getSampleRateInHz(), //
                audioEvent.getAudioFormat(), //
                audioEvent.getAudioEncoding(), audioEvent.getAudioDataSize() * 2);

        audioRecord.setRecordPositionUpdateListener(new AudioRecord.OnRecordPositionUpdateListener() {
            public void onMarkerReached(AudioRecord var1) {
                Log.d(LOG_TAG, "onMarkerReached");
            }

            public void onPeriodicNotification(AudioRecord var1) {
//                System.out.println(LOG_TAG + " - " + "onPeriodicNotification");
                Log.d(LOG_TAG, "onPeriodicNotification");
            }
        });

        //System.out.println(LOG_TAG + " - " + "audioRecord.getAudioSource: " + audioRecord.getAudioSource());
        //System.out.println(LOG_TAG + " - " + "audioRecord.getSampleRate: " + audioRecord.getSampleRate());
        //System.out.println(LOG_TAG + " - " + "audioRecord.getAudioFormat: " + audioRecord.getAudioFormat());
        //System.out.println(LOG_TAG + " - " + "audioRecord.getChannelCount: " + audioRecord.getChannelCount());

        Log.d(LOG_TAG, "audioRecord.getAudioSource: " + audioRecord.getAudioSource());
        Log.d(LOG_TAG, "audioRecord.getSampleRate: " + audioRecord.getSampleRate());
        Log.d(LOG_TAG, "audioRecord.getAudioFormat: " + audioRecord.getAudioFormat());
        Log.d(LOG_TAG, "audioRecord.getChannelCount: " + audioRecord.getChannelCount());

        // read 25 st for 1 sec
        // bufSz = samplingFreqHz * sampleSize * channelNum * bufCapacitySec;

        try {
            //System.out.println(LOG_TAG + " - " + "audioRecord.getNotificationMarkerPosition: " + audioRecord.getNotificationMarkerPosition());
            Log.d(LOG_TAG, "audioRecord.getNotificationMarkerPosition: " + audioRecord.getNotificationMarkerPosition());
        } catch (Throwable e) {
            System.err.println(e.getMessage());
            Log.e(LOG_TAG, "AudioUtil: ", e);
        }

        try {
            Log.d(LOG_TAG, "audioRecord.getPositionNotificationPeriod: " + audioRecord.getPositionNotificationPeriod());
        } catch (Throwable e) {
            //System.err.println(e.getMessage());
            Log.e(LOG_TAG, "AudioUtil: ", e);
        }

        //Log.d(LOG_TAG, "audioRecord.getBufferSizeInFrames: " + audioRecord.getBufferSizeInFrames());

        Log.d(LOG_TAG, "audioRecord AcousticEchoCanceler.isAvailable: " + AcousticEchoCanceler.isAvailable());
        if (AcousticEchoCanceler.isAvailable()) {
            try {
                AcousticEchoCanceler echoCancler = AcousticEchoCanceler.create(audioRecord.getAudioSessionId());
                if (echoCancler == null) {
                    throw new IllegalStateException("AcousticEchoCanceler.create() returned null");
                }
                echoCancler.setEnabled(true);
            } catch (Throwable e) {
                System.err.println(e.getMessage());
                Log.e(LOG_TAG, "AudioUtil: ", e);
            }
        }

        Log.d(LOG_TAG, "audioRecord AutomaticGainControl.isAvailable: " + AutomaticGainControl.isAvailable());
        if (false && AutomaticGainControl.isAvailable()) {
            AutomaticGainControl automaticGainControl = AutomaticGainControl.create(audioRecord.getAudioSessionId());
            automaticGainControl.setEnabled(true);
        }

        Log.d(LOG_TAG, "audioRecord NoiseSuppressor.isAvailable: " + NoiseSuppressor.isAvailable());
        if (NoiseSuppressor.isAvailable()) {
            try {
                NoiseSuppressor noiseSuppressor = NoiseSuppressor.create(audioRecord.getAudioSessionId());
                if (noiseSuppressor == null) {
                    throw new IllegalStateException("NoiseSuppressor.create() returned null");
                }
                noiseSuppressor.setEnabled(true);
            } catch (Throwable e) {
                System.err.println(e.getMessage());
                Log.e(LOG_TAG, "AudioUtil: ", e);
            }
        }

//        if (audioRecord.getState() == AudioRecord.READ_BLOCKING) {
//            audioRecord.release();
//            Log.d(LOG_TAG, "this.audioRecord: READ_BLOCKING " + audioRecord.getState());
//        }

        try {
            int audioRecordMinBufferSize = AudioRecord.getMinBufferSize(audioRecord.getSampleRate(), audioRecord.getChannelCount(), audioRecord.getAudioFormat());
            //System.out.println(LOG_TAG + " - " + "audioRecordMinBufferSize: " + audioRecordMinBufferSize);

            this.secondFrameCount = audioRecord.getSampleRate() / audioRecordMinBufferSize;
            //System.out.println(LOG_TAG + " - " + "audioRecord secondFrameCount: " + this.secondFrameCount);
            Log.d(LOG_TAG, "audioRecord secondFrameCount: " + this.secondFrameCount);

//            System.out.println(LOG_TAG + " - " + "audioRecord reAudioEvent: " + (null == audioEvent ? "is null."
//                    : ToStringBuilder.reflectionToString(audioEvent, ToStringStyle.MULTI_LINE_STYLE)));

            Log.d(LOG_TAG, "audioRecord reAudioEvent: " + (null == audioEvent ? "is null."
                    : ToStringBuilder.reflectionToString(audioEvent, ToStringStyle.MULTI_LINE_STYLE)));
        } catch (Throwable t) {
//            System.err.println(LOG_TAG + " - " + ExceptionUtils.getMessage(t));
//            System.err.println(LOG_TAG + " - " + ExceptionUtils.getStackTrace(t));
            Log.e(LOG_TAG, "", t);
        }

        try {
            //EqualizerHandler audioRecordEqualizerHandler = new EqualizerHandler(audioRecord.getAudioSessionId());
            //audioRecordEqualizerHandler
        } catch (Throwable e) {
            System.err.println(e.getMessage());
            Log.e(LOG_TAG, "", e);
        }

        return audioRecord;
    }

    public AudioTrack getAudioTrack(AudioEvent audioEvent) {
        AudioTrack audioTrack = null;

//        System.out.println(LOG_TAG + " - " + "audioEvent: " + (null == audioEvent ? "is null."
//                : ToStringBuilder.reflectionToString(audioEvent, ToStringStyle.MULTI_LINE_STYLE)));
//        System.out.println(LOG_TAG + " - " + "audioEvent.getAudioFormat: " + (null == audioEvent ? "is null." : audioEvent.getAudioFormat()));
//
//        System.out.println(LOG_TAG + " - " + "audioTrack.getNativeOutputSampleRate: " + AudioTrack.getNativeOutputSampleRate(AudioManager.STREAM_MUSIC));

        Log.d(LOG_TAG, "audioEvent: " + (null == audioEvent ? "is null."
                : ToStringBuilder.reflectionToString(audioEvent, ToStringStyle.MULTI_LINE_STYLE)));
        Log.d(LOG_TAG, "audioTrack.getNativeOutputSampleRate: " + AudioTrack.getNativeOutputSampleRate(AudioManager.STREAM_MUSIC));

        int audioTrackMinBufferSize = 0;
        try {
            //audioTrackMinBufferSize = AudioTrack.getMinBufferSize(audioEvent.getSampleRateInHz(), audioEvent.getAudioFormat(), audioEvent.getAudioEncoding());
            audioTrackMinBufferSize = AudioTrack.getMinBufferSize(audioEvent.getSampleRateInHz(), AudioFormat.CHANNEL_IN_STEREO, audioEvent.getAudioEncoding());
//            System.out.println(LOG_TAG + " - " + "audioTrackMinBufferSize: " + audioTrackMinBufferSize);

        } catch (Throwable t) {
            Log.e(LOG_TAG, "", t);

//            System.err.println(LOG_TAG + " - " + ExceptionUtils.getMessage(t));
//            System.err.println(LOG_TAG + " - " + ExceptionUtils.getStackTrace(t));
        }

        if (audioTrackMinBufferSize <= 0) {
            audioTrackMinBufferSize = 2048;
        }
//        System.out.println(LOG_TAG + " - " + "audioTrackMinBufferSize: " + audioTrackMinBufferSize);
        Log.d(LOG_TAG, "audioTrackMinBufferSize: " + audioTrackMinBufferSize);

        audioTrack = new AudioTrack(AudioManager.STREAM_MUSIC, audioEvent.getSampleRateInHz(), AudioFormat.CHANNEL_OUT_MONO, audioEvent.getAudioEncoding(), audioTrackMinBufferSize, AudioTrack.MODE_STREAM);

        if (false) {
            try {
                Equalizer audioTrackEqualizer = new Equalizer(1, audioTrack.getAudioSessionId());

                short[] bandLevelRange = audioTrackEqualizer.getBandLevelRange();
                for (int bandIndex = 0; bandIndex < bandLevelRange.length; bandIndex++) {
                    Log.d(LOG_TAG, "bandLevelRange: " + bandLevelRange[bandIndex]);
                }
                short bandLevelMin = (null == bandLevelRange || 0 == bandLevelRange.length ? 0 : bandLevelRange[0]);
                short bandLevelMax = (null == bandLevelRange || bandLevelRange.length < 2 ? 0 : bandLevelRange[1]);

                for (short bandIndex = 0; bandIndex < audioTrackEqualizer.getNumberOfBands(); bandIndex++) {
                    Log.d(LOG_TAG, "bandFreqRange, bandIndex: " + bandIndex + ", " + //
                            (null == audioTrackEqualizer.getBandFreqRange(bandIndex) ? "is null."
                                    : ToStringBuilder.reflectionToString(audioTrackEqualizer.getBandFreqRange(bandIndex), ToStringStyle.MULTI_LINE_STYLE)));

                    if (0 == bandIndex) {
                        audioTrackEqualizer.setBandLevel(bandIndex, (short) (bandLevelMax - 1));
                    } else {
                        audioTrackEqualizer.setBandLevel(bandIndex, bandLevelMin);
                    }
                }

                //audioTrackEqualizer.setEnabled(true);

            } catch (Throwable e) {
                Log.e(LOG_TAG, "", e);
//                System.err.println(LOG_TAG + " - " + ExceptionUtils.getStackTrace(e));
            }
        }

        return audioTrack;
    }

    public AudioManager getAudioManager() {
        AudioManager audioManager = (AudioManager) AppUtil.getContext().getSystemService(Context.AUDIO_SERVICE);

        return audioManager;
    }

    public void sineWave(double sample[], float freq, int sampleRateInHz, double amplitube) {
        for (int i = 0; i < sample.length; ++i) {
            //sample[i] = Math.sin(2 * Math.PI * i * freq / (sampleRateInHz * 1.0)) * amplitube;
            sample[i] = Math.sin(2 * i * Math.PI / Math.pow(2, 4)) * amplitube;
        }
    }

    /**
     * <pre>
     * pre-emphasis ：有時候錄音環境不佳，錄製到的聲音濛濛霧霧。微分運算可使聲音清晰。副作用是音量下降。
     * 連續函數的情況下，簡諧波，微分之後，仍是簡諧波。離散數列的情況下，波形會稍微失真。
     * </pre>
     *
     * @param srcSample
     * @param dstSample
     */
    public void emphasize(double srcSample[], double dstSample[]) {
        dstSample[0] = srcSample[0];
        for (int i = 1; i < srcSample.length; ++i) {
            dstSample[i] = srcSample[i] - 0.95 * srcSample[i - 1];
            // 有人喜歡進行微調，於是附加權重，例如0.95。
        }
    }

    /**
     * <pre></pre>
     * smoothing ：有時候錄音環境不佳，錄製到的聲音唧唧吱吱。平均值可抑制雜訊。副作用是聲音模糊不清、音量下降。
     * 連續函數的情況下，簡諧波，取區間平均值，仍是簡諧波。離散數列的情況下，波形會稍微失真。
     * </pre>
     *
     * @param src
     * @param dst
     * @param n
     * @param k
     */
    void smooth(double src[], double dst[], int n, int k) {
        int sum = 0;
        for (int i = 0; i < n; ++i) {
            sum += src[i];
            if (i - k >= 0) sum -= src[i - k];
            dst[i] = sum / k;
        }
    }
}
