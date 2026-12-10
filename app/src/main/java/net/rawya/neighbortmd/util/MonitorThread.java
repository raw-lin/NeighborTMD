package net.rawya.neighbortmd.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.media.MediaPlayer;
import android.media.audiofx.Equalizer;
import android.media.audiofx.Visualizer;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;

import net.rawya.dsp.filter.AudioFilter;
import net.rawya.dsp.util.AudioEvent;
import net.rawya.dsp.util.AudioUtil;

import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.math3.complex.Complex;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Copyright (c) RawYa HOME. All rights reserved.
 * <pre>
 * $Author: rawlin $
 * $Revision: 1.1.1.2 $
 * $Date: 2016/11/13 22:38:47 $
 *
 * Description: $RCSfile: MonitorThread.java,v $
 * </pre>
 */
public class MonitorThread
        extends Thread
// extends IntentService
{


    private static final String LOG_TAG = MonitorThread.class.getName();

    private boolean runing = false;

    //private AudioFilter audioFilter;
    private AudioEvent audioEvent;

//    public static final int SAMPLE_RATE_IN_HZ = 16000;
//    public static final int[] SAMPLE_RATE_IN_HZs = {8000, 11025, 16000, 22050, 32000, 44100, 48000, 96000};
//    private static MonitorThread instance = null;
//
//    public static MonitorThread getInstance() {
//        if (null == MonitorThread.instance) {
//            synchronized (MonitorThread.class) {
//                if (null == MonitorThread.instance) {
//                    MonitorThread.instance = new MonitorThread();
//                    MonitorThread.instance.render();
//                }
//            }
//        }
//
//        return MonitorThread.instance;
//    }

    public MonitorThread() {
        super("MonitorThread");
    }

    public MonitorThread(String name) {
        super("MonitorThread");
    }

    public MonitorThread(AudioEvent audioEvent) {
        super("MonitorThread");

        this.audioEvent = audioEvent;
    }

    //@Override

    protected void onHandleIntent(Intent workIntent) {
//        // Gets data from the incoming Intent
//        String dataString = workIntent.getDataString();
//        ...
//        // Do work here, based on the contents of dataString
//        ...
        Log.d(LOG_TAG, "onHandleIntent: ");
    }

//    public MonitorThread(Context context, AudioEvent audioEvent) {
//        this.audioEvent = audioEvent;
//        this.runing = false;
//
//        this.audioFilter = new AudioFilter(audioEvent);
//    }

    public boolean isRuning() {
        return runing;
    }

    public void setRuning(boolean runing) {
        this.runing = runing;
    }

    public void suppsend() {
        this.runing = false;
    }

    public AudioEvent getAudioEvent() {
        return audioEvent;
    }

    public void setAudioEvent(AudioEvent audioEvent) {
        this.audioEvent = audioEvent;
    }

    private void init() {

    }

    //@Override
    public synchronized void start() {
        if (!this.runing) {
            this.runing = true;
            super.start();
        }
    }

    @Override
    public void run() {
        AudioRecord audioRecord = AudioUtil.getInstance().getAudioRecord(this.audioEvent);
        AudioTrack audioTrack = AudioUtil.getInstance().getAudioTrack(this.audioEvent);
        AudioFilter audioFilter = new AudioFilter(this.audioEvent);

        int runTime = 0;
        int runTimeWait = 450;

        this.getAudioEvent().setWithMonitor(false);

        //this.fightBack(this.audioEvent);

        long audioRecordTime = System.currentTimeMillis();

//        System.out.println("AudioEvent streamVolume: " + AudioUtil.getInstance().getAudioManager().getStreamVolume(AudioManager.STREAM_MUSIC));
//        System.out.println("runing: " + this.runing);
        Log.d(LOG_TAG, "AudioEvent streamVolume: " + AudioUtil.getInstance().getAudioManager().getStreamVolume(AudioManager.STREAM_MUSIC));
        Log.d(LOG_TAG, "runing: " + this.runing);

        //this.runing = false;
        while (this.runing) {

            if (true) {
                try {
                    //Settings.ACTION_VOICE_INPUT_SETTINGS
                    //SAFE_MEDIA_VOLUME_NOT_CONFIGURED
                    //android.provider.Settings
                    //boolean b = android.provider.Settings.Global.putInt(AppUtil.getContext().getContentResolver(), "audio_safe_volume_state", 2);
                    //Settings.ACTION_USER_DICTIONARY_SETTINGS
                    //System.out.println(LOG_TAG + " - " + "audio_safe_volume_state: " + b);
                } catch (Throwable e) {
                    System.err.println(LOG_TAG + " - " + ExceptionUtils.getStackTrace(e));
                    Log.e(LOG_TAG, "", e);
                }
            }

            if (null == audioRecord) {
                audioRecord = AudioUtil.getInstance().getAudioRecord(this.audioEvent);
            }

            if (AudioRecord.RECORDSTATE_RECORDING != audioRecord.getRecordingState()) {
                audioRecord.startRecording();
            }

            // audioData is too large, sound will be legacy.
            short[] audioData = new short[this.audioEvent.getAudioDataSize()];
            int iAudioRecordBuffer = 0;

            try {
                iAudioRecordBuffer = audioRecord.read(audioData, 0, audioData.length);

                if (runTime < runTimeWait) {
//                    System.out.println("audioRecord.read iAudioRecordBuffer: " + iAudioRecordBuffer + " audioData.length: " + audioData.length);
//                    System.out.println("audioRecord.read sample Rate: " + this.audioEvent.getSampleRateInHz() + "/" + iAudioRecordBuffer + " = " + (this.audioEvent.getSampleRateInHz() / iAudioRecordBuffer));

                    Log.d(LOG_TAG, "audioRecord.read iAudioRecordBuffer: " + iAudioRecordBuffer + " audioData.length: " + audioData.length);
                    Log.d(LOG_TAG, "audioRecord.read sample Rate: " + this.audioEvent.getSampleRateInHz() + "/" + iAudioRecordBuffer + " = " + (this.audioEvent.getSampleRateInHz() / iAudioRecordBuffer));

//                    Log.d(LOG_TAG, "audioData: " + (null == audioData ? "is null."
//                            : ToStringBuilder.reflectionToString(audioData, ToStringStyle.MULTI_LINE_STYLE)));
                }

            } catch (Throwable e) {
                audioRecord = null;
                Log.e(LOG_TAG, "", e);
                System.err.println(ExceptionUtils.getStackTrace(e));
            }

            this.audioEvent.setAudioData(audioData);
            //this.audioEvent.setAudioDataSize(audioData.length);
            this.audioEvent.setAudioDataSize(iAudioRecordBuffer);

            try {
                audioFilter.filter(this.audioEvent);
            } catch (Throwable e) {
                Log.e(LOG_TAG, "iAudioRecordBuffer: " + iAudioRecordBuffer);
                Log.e(LOG_TAG, "", e);

                System.err.println("iAudioRecordBuffer: " + iAudioRecordBuffer);
                System.err.println(ExceptionUtils.getStackTrace(e));

                this.runing = false;
            }

            if (this.audioEvent.isFired()) {

                try {
                    // Get an instance of the PowerManager
                    PowerManager mPowerManager = (PowerManager) AppUtil.getApplication().getSystemService(Context.POWER_SERVICE);
                    //powerManager.reboot("Non Thing");

                    // Get an instance of the WindowManager
                    WindowManager mWindowManager = (WindowManager) AppUtil.getApplication().getSystemService(Context.WINDOW_SERVICE);
                    mWindowManager.getDefaultDisplay();

                    // Create a bright wake lock
                    //PowerManager.WakeLock mWakeLock = mPowerManager.newWakeLock(PowerManager, this.getClass().getName());
                    //PowerManager.WakeLock mWakeLock = mPowerManager.newWakeLock(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK, this.getClass().getName());

                    //mWakeLock.acquire();
                    //mWakeLock.release();
                } catch (Throwable e) {
                    System.err.println(ExceptionUtils.getStackTrace(e));
                    Log.e(LOG_TAG, "", e);
                }
                try {

                    Log.d(LOG_TAG, "screen on");

                    // screen on
                    WindowManager mWindowManager = (WindowManager) AppUtil.getContext().getSystemService(Context.WINDOW_SERVICE);
                    //mWindowManager.getDefaultDisplay().
                    Window window = ((Activity) AppUtil.getContext()).getWindow();
                    window.addFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
                } catch (Throwable e) {
                    Log.e(LOG_TAG, "", e);
                    System.err.println(ExceptionUtils.getStackTrace(e));
                }
            }

            try {
                this.filterFightBack(this.audioEvent);
            } catch (Throwable e) {
                Log.e(LOG_TAG, "", e);
                System.err.println(e.getMessage());
            }

            if (runTime < runTimeWait) {
                runTime = runTime + 1;

//                System.out.println(LOG_TAG + " - " + "runTime: " + runTime + ", " + runTimeWait);
                Log.d(LOG_TAG, "runTime, runTimeWait: " + runTime + ", " + runTimeWait);

                this.audioEvent.setWithMonitor(false);
                this.audioEvent.setFightBack(false);
            } else if (runTime < runTimeWait * 8) {

                Log.d(LOG_TAG, "runTime < runTimeWait: " + runTime + " < " + (runTimeWait * 8));

                runTime = runTime + 1;
                if (this.audioEvent.isFightBackOn()) {
                    this.audioEvent.setWithMonitor(true);
                    this.audioEvent.setFightBack(false);
                } else {
                    this.audioEvent.setWithMonitor(true);
                    this.audioEvent.setFightBack(false);
                }
            } else if (!audioEvent.isFightBackOn()) {
                this.audioEvent.setFightBack(false);
            } else {
                this.audioEvent.setWithMonitor(true);
            }

            //this.audioEvent.setFightBackOn(true);
            //this.audioEvent.setFightBack(true);
            if (this.audioEvent.isFightBackForce() || this.audioEvent.isFightBack()) {
                //Log.d(LOG_TAG, "audioEvent.getFiredCount: " + this.audioEvent.getFiredCount());

                this.audioEvent.setFightBack(false);
                this.fightBack(this.audioEvent);
            } else if (this.getAudioEvent().isWithMonitor()) {
                //Log.d(LOG_TAG, "audioEvent.isWithMonitor: " + this.getAudioEvent().isWithMonitor());

                if (null == audioTrack) {
                    audioTrack = AudioUtil.getInstance().getAudioTrack(this.audioEvent);
                    //audioTrack.setVolumeFactor(0.5f); // API 21
                    //audioTrack.setStereoVolume(2, 2);
                    //audioTrack.setVolume(20.0f);
                    //audioTrack.setPlaybackRate();
                    //audioTrack.setPlaybackRate(AudioUtil.SAMPLE_RATE_IN_8000);
                }

                if (AudioTrack.PLAYSTATE_PLAYING != audioTrack.getPlayState()) {
                    audioTrack.play();
                    //audioTrack.setVolume(1.0);
                }

                if (null != this.audioEvent.getAudioData()) {
                    try {
                        Log.d(LOG_TAG, "this.audioEvent.getAudioData().length: " + this.audioEvent.getAudioData().length);
                        //System.out.println("audioTrack.write iAudioRecordBuffer: " + iAudioRecordBuffer);
                        audioTrack.write(this.audioEvent.getAudioData(), 0, iAudioRecordBuffer);
                    } catch (Exception e) {
                        audioTrack = null;

                        Log.e(LOG_TAG, "this.audioEvent.getAudioData().length: " + this.audioEvent.getAudioData().length);
                        Log.e(LOG_TAG, "", e);

                        System.err.println("this.audioEvent.getAudioData().length: " + this.audioEvent.getAudioData().length);
                        System.err.println("audioTrack.write: " + e.getMessage());
                    }
                }

            }
        }

        if (!this.runing) {
            try {
                if (null != audioRecord) {
                    audioRecord.stop();
                    audioRecord.release();
                }
            } catch (Exception e) {
                Log.e(LOG_TAG, "", e);
                System.err.println(e.getMessage());
            }

            try {
                if (null != audioTrack) {
                    audioTrack.stop();
                    audioTrack.release();
                }
            } catch (Exception e) {
                Log.e(LOG_TAG, "", e);
                System.err.println(e.getMessage());
            }
        }

    }

    private void fightBack(AudioEvent audioEvent) {
        MediaPlayer mediaPlayer = null;
        Equalizer mediaPlayerEqualizer = null;
        Visualizer mediaPlayerVisualizer = null;

        audioEvent.setFightBackForce(false);

        AudioManager audioManager = (AudioManager) AppUtil.getContext().getSystemService(Context.AUDIO_SERVICE);
        int volumeMax = 0;
        volumeMax = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        Log.d(LOG_TAG, "audioManager volumeMax: " + volumeMax);

        int volume = 0;
        int volumeOnPlaying = volumeMax - 2;
        int playingTime = 0;
        int playingTimeMax = 1;

        String fightBackMusiz = "/sdcard/tmd.ogg";
        try {
            Log.d(LOG_TAG, "fightBack: " + fightBackMusiz);

            if (null == mediaPlayer) {
                mediaPlayer = MediaPlayer.create(AppUtil.getContext(), android.net.Uri.parse("file:" + fightBackMusiz));
                mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);

                mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                    public void onCompletion(MediaPlayer mediaPlayer) {
                        Log.d(LOG_TAG, "onCompletion: ");
                    }
                });
                mediaPlayer.setOnBufferingUpdateListener(new MediaPlayer.OnBufferingUpdateListener() {
                    public void onBufferingUpdate(MediaPlayer var1, int var2) {
                        Log.d(LOG_TAG, "onBufferingUpdate: " + var2);
                    }
                });

                if (false) {
                    try {
                        //EqualizerHandler mediaPlayerEqualizerHandler = new EqualizerHandler(mediaPlayer.getAudioSessionId());
                        mediaPlayerEqualizer = new Equalizer(1, mediaPlayer.getAudioSessionId());

                        short[] range = mediaPlayerEqualizer.getBandLevelRange();
                        for (int bandIndex = 0; bandIndex < range.length; bandIndex++) {
                            Log.d(LOG_TAG, "range: " + range[bandIndex]);
                        }
                        short bandLevelMin = (null == range || 0 == range.length ? 0 : range[0]);
                        short bandLevelMax = (null == range || range.length < 2 ? 0 : range[1]);

                        for (short bandIndex = 0; bandIndex < mediaPlayerEqualizer.getNumberOfBands(); bandIndex++) {
                            Log.d(LOG_TAG, "bandFreqRange, bandIndex: " + bandIndex + ", " + //
                                    (null == mediaPlayerEqualizer.getBandFreqRange(bandIndex) ? "is null."
                                            : ToStringBuilder.reflectionToString(mediaPlayerEqualizer.getBandFreqRange(bandIndex), ToStringStyle.MULTI_LINE_STYLE)));

                            if (0 == bandIndex) {
                                mediaPlayerEqualizer.setBandLevel(bandIndex, (short) (bandLevelMax * 0.85));
                            } else {
                                mediaPlayerEqualizer.setBandLevel(bandIndex, bandLevelMin);
                            }
                        }

                        mediaPlayerEqualizer.setEnabled(true);

                    } catch (Throwable e) {
                        Log.e(LOG_TAG, "", e);
                    }
                }

                try {
                    mediaPlayerVisualizer = new Visualizer(mediaPlayer.getAudioSessionId());
                    mediaPlayerVisualizer.setCaptureSize((int) Math.pow(2, 10));
                    int maxCR = Visualizer.getMaxCaptureRate();

                    if (false) {
                        mediaPlayerVisualizer.setDataCaptureListener(
                                new Visualizer.OnDataCaptureListener() {
                                    public void onWaveFormDataCapture(Visualizer visualizer,
                                                                      byte[] bytes, int samplingRate) {
                                        Log.d(LOG_TAG, "onWaveFormDataCapture samplingRate: " + samplingRate);

                                        //for (int i = 0; null != bytes && i < bytes.length; i++) {
                                        //    bytes[i] = 0;
                                        //}
                                    }

                                    public void onFftDataCapture(Visualizer visualizer,
                                                                 byte[] fftByte, int samplingRate) {

                                        DecimalFormat doubleFormat = new DecimalFormat("00000.00");
                                        doubleFormat.setNegativePrefix("-");
                                        doubleFormat.setPositivePrefix(" ");

                                        Log.d(LOG_TAG, "onFftDataCapture samplingRate: " + samplingRate);
                                        Log.d(LOG_TAG, "onFftDataCapture fftByte: " + fftByte.length);

                                        Complex[] fourier = new Complex[fftByte.length / 2];

                                        for (int binIndex = 0; binIndex < fourier.length; binIndex++) {
                                            double real = (double) (fftByte[(binIndex * 2) + 0]);
                                            double imag = (double) (fftByte[(binIndex * 2) + 1]);
                                            fourier[binIndex] = new Complex(real, imag);

                                            double freqInHertz = (binIndex * samplingRate) / (double) fourier.length;

                                            Log.d(LOG_TAG, "onFftDataCapture freqInHertz: " + binIndex + ", " + doubleFormat.format(freqInHertz));
                                        }
                                    }
                                }, maxCR / 2 /* rate */, true /* waveform */, true /* fft */);
                    }

                    int[] csr = Visualizer.getCaptureSizeRange();
                    for (int i = 0; null != csr && i < csr.length; i++) {
                        Log.d(LOG_TAG, "csr: " + csr[i]);
                    }

                    mediaPlayerVisualizer.setEnabled(false);
                } catch (Throwable e) {
                    Log.e(LOG_TAG, "", e);
                }
            }

            volume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
            Log.d(LOG_TAG, "audioManager volume: " + volume);

            //mediaPlayer.setVolumeFactor(AudioManager.STREAM_MUSIC, 9);
            mediaPlayer.setLooping(false);
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC,
                    volumeOnPlaying, AudioManager.FLAG_SHOW_UI);
            Log.d(LOG_TAG, "audioManager volumeOnPlaying: " + volumeOnPlaying);
            mediaPlayer.start();
            Log.d(LOG_TAG, "mediaPlayer  on play");

            while (mediaPlayer.isPlaying()) {
                Log.d(LOG_TAG, "mediaPlayer on play: volumeOnPlaying, playingTime: " + volumeOnPlaying + ", " + playingTime);
                playingTime = playingTime + 1;

                // 1m
                if (playingTimeMax < playingTime) {
                    Log.d(LOG_TAG, "mediaPlayer.stop");
                    mediaPlayer.pause();
                    mediaPlayer.reset();
                }
                Thread.sleep(15 * 1000);
            }

            mediaPlayer.release();

            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC,
                    volume, AudioManager.FLAG_SHOW_UI);
            Log.d(LOG_TAG, "mediaPlayer  stop");

            Thread.sleep(18 * 1000);
        } catch (Exception e) {
            mediaPlayer = null;
            Log.d(LOG_TAG, " ", e);
        }
    }

    private void filterFightBack(AudioEvent audioEvent) {
        //Log.d(LOG_TAG, "audioEvent.isFightBackOn: " + this.audioEvent.isFightBackOn());

        boolean fightBack = false;
        Calendar calendar = Calendar.getInstance();

        int week = calendar.get(Calendar.DAY_OF_WEEK);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);
        int firedTime = hour * 60 + minute;

        int firedTimeBeg = 30 * 2 * 4 + 40;
        int firedTimeEnd = 30 * 2 * 6;

        if (false) {
            firedTimeBeg = 0;
            firedTimeEnd = 1;
        } else if (week == Calendar.MONDAY) {
            firedTimeBeg = 0;
        } else if (week == Calendar.THURSDAY) {
            firedTimeBeg = 30 * 0;
        } else if (week == Calendar.WEDNESDAY) {
            firedTimeBeg = 30 * 1;
            firedTimeEnd = 30 * 2 * 6;
        } else if (week == Calendar.THURSDAY) {
            firedTimeBeg = 30 * 2 * 4;
            firedTimeEnd = 30 * 2 * 5 + 30;
        }

        if (this.audioEvent.isFightBackOn()) {
            fightBack = this.audioEvent.isFightBack();
        } else if (this.audioEvent.isFightBack()) {
            int volume = AudioUtil.getInstance().getAudioManager().getStreamVolume(AudioManager.STREAM_MUSIC);

            if (false && firedTimeBeg < firedTime && firedTime < firedTimeEnd) {
                Log.d(LOG_TAG, "hour, minute: " + hour + ", " + minute);
                fightBack = this.audioEvent.isFightBack();
            } else if (2 <= hour && hour <= 5) {
                //fightBack = this.audioEvent.isFired();
            } else if (0 == volume && !this.audioEvent.isFightBackForce()) {
                fightBack = false;
            } else if (false && 0 == volume) {
                AudioUtil.getInstance().getAudioManager().setStreamVolume(AudioManager.STREAM_MUSIC,
                        6, AudioManager.FLAG_SHOW_UI);
            }
        }

        boolean fightBackSchedule = false;
        if (this.audioEvent.isFightBackScheduleOn()) {
            int nextMinute = RandomUtils.nextInt(0, 4);

            List<Integer> scheduleList = new ArrayList();

            scheduleList.add(60 * 1 + 15 + nextMinute); //  01:15
            scheduleList.add(60 * 5 + nextMinute); //  05:00
            scheduleList.add(60 * 12 + 12 + nextMinute); // 12:12
            scheduleList.add(60 * 16 + 11 + nextMinute); // 16:11

        /* Test */
            //scheduleList.add(60 * 11 + 59);

            for (Integer schedule : scheduleList) {
                Calendar calendarFired = Calendar.getInstance();
                //calendarFired.after()

                Calendar calendarEnd = Calendar.getInstance();
                calendarEnd.setTime(calendarFired.getTime());
                calendarEnd.add(Calendar.MINUTE, 10);

                if (schedule.intValue() < firedTime //
                        && firedTime < (schedule.intValue() + 10)) {
                    Log.d(LOG_TAG, "fightBackSchedule: " + Math.round(firedTime / 60) + ":" + (firedTime % 60) //
                            + " " + Math.round(schedule / 60) + ":" + (schedule % 60));
                    fightBackSchedule = true;
                }
            }
        }

        AudioManager audioManager = (AudioManager) AppUtil.getContext().getSystemService(Context.AUDIO_SERVICE);
        int volume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        if (0 == volume && fightBack) {
            fightBack = false;
            Log.d(LOG_TAG, "fightBack=false, volume is 0 ");
        }

        this.audioEvent.setFightBack(fightBack || fightBackSchedule);
    }
}
