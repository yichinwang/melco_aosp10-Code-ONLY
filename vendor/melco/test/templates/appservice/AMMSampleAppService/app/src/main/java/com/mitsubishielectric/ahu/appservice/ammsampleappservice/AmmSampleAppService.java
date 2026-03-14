/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ammsampleappservice;

import android.app.Service;
import android.content.ContentUris;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.AudioTrack;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.provider.MediaStore;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;

import java.io.IOException;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.ammsampleappservice.AmmSampleAppServiceLog.SAMPLE_FUNCTION_ID;

public class AmmSampleAppService extends Service implements
        MediaPlayer.OnErrorListener, MediaPlayer.OnPreparedListener {

    private static final int RESP_ERROR = -1;
    private static final int ID_ENT_USB_MP3 = 4;
    private static final int BUFFER_SIZE = 3840;
    private static final int USER_ACTION = 10001;
    private static final int ID_INF_CARPLAY_TELEPHONY = 64;
    private static final int MICGIAN_MIN = -20;
    private static final int MICGAIN_MAX = 20;
    private static final String RESPONSE_VALUE = "Response_Value";
    private static final String MUSIC_ENT_PATH = "abcd.mp3";
    private static final int READ_SIZE = 960;
    private static final int START_INDEX = 0;
    private int mSource = 64;

    private final int CARPLAY_TELEPHONY_NB = 97;
    private final int CARPLAY_TELEPHONY_WB = 64;
    private final int CARPLAY_FACETIME = 65;
    private final int CARPLAY_SPEECHRECOGNITION = 66;
    private final int AA_MICROPHONE = 60;
    private final int RATE_8000 = 8000;
    private final int RATE_16000 = 16000;
    private final int RATE_24000 = 24000;
    private final int CP_TELEPHONY_NB = 0;
    private final int CP_TELEPHONY_WB = 1;
    private final int CP_FACETIME = 2;
    private final int CP_SPEECH_RECOGNITION = 3;
    private final int AA_MICROPHONE_CASE = 4;

    private final String CONFIG_DATA_AA_VR_FILE = "SSE_AA_VR.scd";
    private final String CONFIG_DATA_CP_FT_FILE = "SSE_CP_FT.scd";
    private final String CONFIG_DATA_CP_SIRI_FILE = "SSE_CP_Siri.scd";
    private final String CONFIG_DATA_CP_TEL_8K_FILE = "SSE_CP_Tel_NB.scd";
    private final String CONFIG_DATA_CP_TEL_16K_FILE = "SSE_CP_Tel_WB.scd";

    private AmmSampleServiceConnecter mServiceConnecter;
    private ServiceLog mServiceLog;
    private AudioManager mAudioManager;
    private boolean mMediaPlayerPreparedEntertainment = false;
    private MediaPlayer mMediaPlayerEntertainment;
    private MediaPlayer mMediaPlayerInfo;
    private IAudioResponseListener mVolumeListener = null;
    private boolean mIsPaused = false;
    private boolean mIsStopped = false;
    private boolean mIsMuted = false;
    long mStartTime;
    private String mConfigData = null;
    private Thread mLoop = null;
    boolean mStopLoop = false;
    private AudioTrack mAudioTrack;
    private AudioRecord mAudioRecord;
    private int mSampleRateFw = 8000;
    private int mSignalProcessingSampling = AudioSignalProcessingService.SAMPLING_8000;
    private boolean mCarPlay = false;
    AudioSignalProcessingService mSignalProcManager;
    private boolean isUseExternalMedia = false;

    /**
     * Lifecycle onCreate.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        // Required if using logdog.
        MLog.initialize(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.logMessageFormats);
        String className = AmmSampleAppService.class.getCanonicalName();
        mServiceLog = new ServiceLog(SAMPLE_FUNCTION_ID, className);
        mServiceLog.logOnCreate();

        mServiceConnecter = new AmmSampleServiceConnecter(this, className, SAMPLE_FUNCTION_ID);
        // register your application's FUNCTION ID for Logdog.
        mServiceConnecter.setServiceListener(new IServiceConnectionListener() {
            @Override
            public void onConnected() {
                onAudioModeManagerConnected();
            }
        });

        // Should implement for using Extended FW.
        // register BroadcastReceiver of Extended Service Manager.
        mServiceConnecter.registerEsmBroadcastReceiver();

        mMediaPlayerEntertainment = new MediaPlayer();
        mMediaPlayerInfo = new MediaPlayer();
        mAudioManager = (AudioManager) this.getSystemService(AUDIO_SERVICE);
    }

    /**
     * Lifecycle onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();

        // Should implement for using Extended FW.
        // unsubscribe to Vehicle Power Service.
        // unregister BroadcastReceiver of Extended Service Manager.
        mServiceLog.logOnDestroy();
        mServiceConnecter.disconnect();
        if (mMediaPlayerEntertainment != null) {
            mMediaPlayerEntertainment.release();
        }
        if (mMediaPlayerInfo != null) {
            mMediaPlayerInfo.release();
        }
        if (mCarPlay) {
            mSignalProcManager.stop();
            mAudioManager.setParameters("CAR_PLAY_AA=false");
        }
    }

    /**
     * onStartCommand.
     * called from VehiclePowerService at coldboot or from ActiveManager at selfreboot.
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        mServiceLog.logOnStartCommand();
        super.onStartCommand(intent, flags, startId);

        // Should implement for using Extended FW.
        // connect to Extended FW Manager.
        // and should return START_STICKY.
        mServiceConnecter.connectToEsm(intent);

        return START_STICKY;
    }

    /**
     * onBind().
     * Implementation that considers the operation when called before onStartCommand.
     *
     * @param intent The Intent that was used to bind to this service.
     */
    @Override
    public IBinder onBind(Intent intent) {
        mServiceLog.logOnBind();
        mServiceConnecter.connectToEsm(null);
        return mIAmmSampleAppService;
    }

    /**
     * Define your application's IBinder.
     */
    private final IAmmSampleAppService.Stub mIAmmSampleAppService = new IAmmSampleAppService.Stub() {

        @Override
        public void changeVolume(int volumeGroup, int volumeLevel) throws RemoteException {
            AudioModeManager.getInstance().requestChangeVolume(volumeGroup,
                    volumeLevel);
        }

        @Override
        public void getAudioAttributes(Bundle audioAttributes) throws RemoteException {
            try {
                AudioAttributes audio = AudioModeManager.getInstance().getAudioAttributes(ID_ENT_USB_MP3);
                audioAttributes.putParcelable(RESPONSE_VALUE, audio);
            } catch (IllegalArgumentException e) {
                return;
            }

        }

        @Override
        public void startInterrupt() throws RemoteException {
            onStartInterrupt();
        }

        @Override
        public void stopInterrupt() throws RemoteException {
            onStopInterrupt();
        }

        @Override
        public void playAudio() throws RemoteException {
//            Log.w("AmmSampleAppService", "entered playAudio");
            if (mMediaPlayerPreparedEntertainment == false && mIsStopped == false) {
                AudioModeManager.getInstance().requestSourceChangeStart(ID_ENT_USB_MP3,
                        mOnEntertainmentActionListener);
            } else {
                mOnEntertainmentActionListener.onRequestEntertainmentAction(ID_ENT_USB_MP3,
                        AudioModeManager.ACTION_START, new AudioModeManager.ReasonInfo());
            }
        }

        @Override
        public void pauseAudio() throws RemoteException {
            /**
             * This is introduced because once we call stop interrupt, EntertainmentActionListener
             * ACTION_RESUME will get triggered and music player will resume playing
             */
//            Log.w("AmmSampleAppService", "entered pauseAudio");
            AudioModeManager.ReasonInfo reasonInfo = new AudioModeManager.ReasonInfo();
            reasonInfo.reason = USER_ACTION;
            mOnEntertainmentActionListener.onRequestEntertainmentAction(ID_ENT_USB_MP3,
                    AudioModeManager.ACTION_PAUSE, reasonInfo);
        }

        @Override
        public void stopAudio() throws RemoteException {
//            Log.w("AmmSampleAppService", "entered stopAudio");
            mOnEntertainmentActionListener.onRequestEntertainmentAction(ID_ENT_USB_MP3, AudioModeManager.ACTION_STOP,
                    new AudioModeManager.ReasonInfo());
        }

        @Override
        public void changeMediaSource(boolean isUseExternalMedia) throws RemoteException {
//            Log.i("AmmSampleAppService", "changeMediaSource() is called\n");
            if (AmmSampleAppService.this.isUseExternalMedia != isUseExternalMedia) {
                AmmSampleAppService.this.isUseExternalMedia = isUseExternalMedia;
                try {
                    AmmSampleAppService.this.mIAmmSampleAppService.stopAudio();
                } catch (RemoteException e) {
                    return;
                }
            }
        }

        @Override
        public int setSource(int sourceId) throws RemoteException {
            int ret = 0;
            switch (sourceId) {
                case CP_TELEPHONY_NB:
                    mSource = CARPLAY_TELEPHONY_NB;
                    ret = RATE_8000;
                    mSampleRateFw = RATE_8000;
                    mConfigData = CONFIG_DATA_CP_TEL_8K_FILE;
                    mSignalProcessingSampling = AudioSignalProcessingService.SAMPLING_8000;
                    break;
                case CP_TELEPHONY_WB:
                    mSource = CARPLAY_TELEPHONY_WB;
                    ret = RATE_16000;
                    mSampleRateFw = RATE_16000;
                    mConfigData = CONFIG_DATA_CP_TEL_16K_FILE;
                    mSignalProcessingSampling = AudioSignalProcessingService.SAMPLING_16000;
                    break;
                case CP_FACETIME:
                    mSource = CARPLAY_FACETIME;
                    ret = RATE_24000;
                    mSampleRateFw = RATE_24000;
                    mConfigData = CONFIG_DATA_CP_FT_FILE;
                    mSignalProcessingSampling = AudioSignalProcessingService.SAMPLING_24000;
                    break;
                case CP_SPEECH_RECOGNITION:
                    mSource = CARPLAY_SPEECHRECOGNITION;
                    ret = RATE_24000;
                    mSampleRateFw = RATE_24000;
                    mConfigData = CONFIG_DATA_CP_SIRI_FILE;
                    mSignalProcessingSampling = AudioSignalProcessingService.SAMPLING_24000;
                    break;
                case AA_MICROPHONE_CASE:
                    mSource = AA_MICROPHONE;
                    ret = RATE_16000;
                    mSampleRateFw = RATE_16000;
                    mConfigData = CONFIG_DATA_AA_VR_FILE;
                    mSignalProcessingSampling = AudioSignalProcessingService.SAMPLING_16000;
                    break;
            }
            return ret;
        }

        @Override
        public int setMicGain(int micGain) throws RemoteException {
            if (micGain < MICGIAN_MIN || micGain > MICGAIN_MAX) {
                return RESP_ERROR;
            }
            mSignalProcManager.setMicGain(micGain);
            // For test purpose we will read getMicGain and verify the value is set
            int result = mSignalProcManager.getMicGain();
            return result;
        }

        @Override
        public void setMicMute(IAudioResponseListener listener) throws RemoteException {
            Bundle responseBundle = new Bundle();
            mIsMuted = mSignalProcManager.getMicMute();
            mSignalProcManager.setMicMute(!mIsMuted);
            if (mIsMuted) {
                responseBundle.putString(RESPONSE_VALUE, getString(R.string.mic_mute));
            } else {
                responseBundle.putString(RESPONSE_VALUE, getString(R.string.mic_unmute));
            }
            listener.onResponse(responseBundle);
        }

        @Override
        public void setConfigData() throws RemoteException {
            mSignalProcManager.setConfigData(mConfigData);
        }

        @Override
        public void setMode() throws RemoteException {
            mSignalProcManager.setMode(AudioSignalProcessingService.USECASE_MIC_ONLY,
                    mSignalProcessingSampling);
        }

        @Override
        public void enable() throws RemoteException {
            mSignalProcManager.enable();
        }

        @Override
        public void disable() throws RemoteException {
            mSignalProcManager.disable();
        }

        @Override
        public void startAsp(final IAudioResponseListener listener) throws RemoteException {
            final Bundle responseBundle = new Bundle();
            final String[] response = new String[1];
            try {
                if (mSampleRateFw == RATE_8000) {
                    setRate8000();
                    response[0] = getString(R.string.playeight_k);
                } else {
                    setRate16000();
                    response[0] = getString(R.string.playonesix);
                }
                responseBundle.putString(RESPONSE_VALUE, response[0]);
                listener.onResponse(responseBundle);
            } catch (RemoteException e) {
                MLog.i(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.START_ASP_ERROR);
            }
        }

        @Override
        public void stopAsp() throws RemoteException {
            setRateStop();
        }
    };


    private void onAudioModeManagerConnected() {
        AudioModeManager.getInstance().registerOnEntertainmentMuteStateChangeListener(
                mOnEntertainmentMuteStateListener);

        AudioModeManager.getInstance().registerOnVolumeChangeListener(
                mOnVolumeStateListener);

        AudioModeManager.getInstance().registerOnAudioSourceStateListener(
                mOnAudioSourceStateListener);

        mSignalProcManager = AudioSignalProcessingService.getInstance();
    }

    private void onStartInterrupt() {
        int audioSourceId = ID_INF_CARPLAY_TELEPHONY;
        mStartTime = System.currentTimeMillis();
        AudioModeManager.getInstance().startInterrupt(audioSourceId, mOnInformationActionListener);
    }

    private void onStopInterrupt() {
        int audioSourceId = ID_INF_CARPLAY_TELEPHONY;
        try {
            AudioModeManager.getInstance().stopInterrupt(audioSourceId,
                    mOnInformationActionListener);
        } catch (IllegalStateException e) {
            MLog.i(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ONSTOP_INTERRUPT_ERROR);
        }
    }

    private AudioModeManager.OnInformationActionListener mOnInformationActionListener =
            new AudioModeManager.OnInformationActionListener() {

                @Override
                public void onRequestInformationAction(int audioSourceId, int action,
                                                       AudioModeManager.ReasonInfo reasonInfo) {
                    if (action == AudioModeManager.ACTION_START) {
                        long now = System.currentTimeMillis();
                    }
                    switch (action) {
                        case AudioModeManager.ACTION_START:
                            MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_START");
                            break;
                        case AudioModeManager.ACTION_PAUSE:
                            MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_PAUSE");
                            break;
                        case AudioModeManager.ACTION_STOP:
                            MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_STOP");
                            break;
                        case AudioModeManager.ACTION_WAIT:
                            MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_WAIT");
                            break;
                        case AudioModeManager.ACTION_RESUME:
                            MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_RESUME");
                            break;
                        case AudioModeManager.ACTION_DENY:
                            MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_DENY");
                            break;
                        default:
                            MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "Unable to recognize entertainment command");
                    }
                }
            };

    private AudioModeManager.OnEntertainmentMuteStateListener mOnEntertainmentMuteStateListener =
            new AudioModeManager.OnEntertainmentMuteStateListener() {
                @Override
                public void onEntertainmentMuteStateChanged(int muteState) {
                    if (mMediaPlayerPreparedEntertainment == true) {
                        if (muteState == 1) {
                            mMediaPlayerEntertainment.pause();
                        } else {
                            mMediaPlayerEntertainment.start();
                        }
                    }
                }
            };

    private AudioModeManager.OnVolumeStateListener mOnVolumeStateListener =
            new AudioModeManager.OnVolumeStateListener() {
                @Override
                public void onVolumeStateChanged(@AudioModeManager.VolumeGroup int volumeGroup,
                                                 int volumeLevel,
                                                 boolean changedByUser) {
                    Bundle volumeBundle = new Bundle();
                    volumeBundle.putInt(RESPONSE_VALUE, volumeLevel);
                    try {
                        mVolumeListener.onResponse(volumeBundle);
                    } catch (RemoteException e) {
                        MLog.i(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ONVOLUME_STATE_LISTENER_ERROR);
                    }
                }
            };

    private AudioModeManager.OnAudioSourceStateListener mOnAudioSourceStateListener =
            new AudioModeManager.OnAudioSourceStateListener() {
                @Override
                public void onAudioSourceStateChanged(
                        List<AudioModeManager.AudioSourceStateInfo> list) {
                }
            };


    private AudioModeManager.OnEntertainmentActionListener mOnEntertainmentActionListener =
            new AudioModeManager.OnEntertainmentActionListener() {

                @Override
                public void onRequestEntertainmentAction(int audioSourceId, int action,
                                                         AudioModeManager.ReasonInfo reasonInfo) {
                    if (mMediaPlayerPreparedEntertainment == false) {
                        if (action == AudioModeManager.ACTION_START) {
//                            Log.w("AmmSampleAppService", "entered onRequestEntertainmentAction");
                            registerEntertainmentPlayer(audioSourceId);
                        }
                    }
                    switch (action) {
                        case AudioModeManager.ACTION_START:
                            if (!mMediaPlayerEntertainment.isPlaying()) {
                                MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_START");
                                mMediaPlayerEntertainment.start();
                                mIsPaused = false;
                            }
                            break;
                        case AudioModeManager.ACTION_PAUSE:
                            if (mMediaPlayerEntertainment.isPlaying()) {
                                MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_PAUSE");
                                mMediaPlayerEntertainment.pause();
                                /**
                                 * We enable paused flag when ACTION_PAUSED is because of USER_ACTION
                                 */
                                if (reasonInfo.reason == USER_ACTION) {
                                    mIsPaused = true;
                                } else {
                                    mIsPaused = false;
                                }
                            }
                            break;
                        case AudioModeManager.ACTION_STOP:
                            if (mMediaPlayerEntertainment.isPlaying() || mIsPaused) {
                                MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_STOP");

                                mMediaPlayerEntertainment.stop();
                                mMediaPlayerEntertainment.reset();
                                mMediaPlayerPreparedEntertainment = false;
                                mIsStopped = true;
                            }
                            break;
                        case AudioModeManager.ACTION_RESUME:
                            MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_RESUME");

                            if (!mIsPaused) {
                                mMediaPlayerEntertainment.start();
                                mIsPaused = false;
                            }
                            break;
                        case AudioModeManager.ACTION_WAIT:
                            MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_WAIT");

                            mMediaPlayerEntertainment.pause();
                            break;
                        case AudioModeManager.ACTION_DENY:
                            MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.ACTION_LOG, "ACTION_DENY");

                            mMediaPlayerEntertainment.stop();
                            break;
                        default:
                    }
                }
            };

    public void setRate8000() {
        mSource = CARPLAY_TELEPHONY_NB;
        mSampleRateFw = RATE_8000;
        mConfigData = CONFIG_DATA_CP_TEL_8K_FILE;
        mSignalProcessingSampling = AudioSignalProcessingService.SAMPLING_8000;
        mCarPlay = true;
        mSignalProcManager.setMode(AudioSignalProcessingService.USECASE_MIC_ONLY,
                mSignalProcessingSampling);
        if (mConfigData != null) {
            mSignalProcManager.setConfigData(mConfigData);
        }
        mSignalProcManager.start();
        AudioModeManager.getInstance().startInterrupt(mSource, mOnInformationActionListener);
        startLoopTread();
    }

    public void setRate16000() {
        mSource = CARPLAY_TELEPHONY_WB;
        mSampleRateFw = RATE_16000;
        mConfigData = CONFIG_DATA_CP_TEL_16K_FILE;
        mSignalProcessingSampling = AudioSignalProcessingService.SAMPLING_16000;
        mCarPlay = true;
        mSignalProcManager.setMode(AudioSignalProcessingService.USECASE_MIC_ONLY,
                mSignalProcessingSampling);
        if (mConfigData != null) {
            mSignalProcManager.setConfigData(mConfigData);
        }
        mSignalProcManager.start();
        AudioModeManager.getInstance().startInterrupt(mSource, mOnInformationActionListener);
        startLoopTread();
    }

    public void setRateStop() {
        mCarPlay = false;
        stopLoopTread();
        AudioModeManager.getInstance().stopInterrupt(mSource, mOnInformationActionListener);
        mSignalProcManager.stop();
    }

    /**
     * Record Audio from Microphone and save to audiotrack.
     */
    public void startLoopTread() {
        mLoop = new Thread() {
            @Override
            public void run() {
                try {
                    recordAndPlay();
                } catch (IOException e) {
                    MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.START_LOOP_THREAD_ERROR);
                }
            }
        };
        mStopLoop = false;
        mLoop.start();
    }

    /**
     * Stop recording from Microphone.
     */
    public void stopLoopTread() {
        mStopLoop = true;
        try {
            if (mLoop != null) {
                mLoop.join();
            }
        } catch (InterruptedException e) {
            MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.STOP_LOOP_THREAD_ERROR);
            mLoop.interrupt();
        }
    }

    private void recordAndPlay() throws IOException {
        short[] lin = new short[BUFFER_SIZE];//3840
        int num = 0;
        startAR();
        startAT();
        while (!mStopLoop) {
            num = mAudioRecord.read(lin, START_INDEX, READ_SIZE);
            mAudioTrack.write(lin, START_INDEX, num);
        }
        stopAT();
        stopAR();
    }

    /**
     * Start Audio Record
     */
    private void startAR() {
        int min = AudioRecord.getMinBufferSize(mSampleRateFw, AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT);

        mAudioRecord = new AudioRecord.Builder()
                .setAudioSource(MediaRecorder.AudioSource.MIC)
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(mSampleRateFw)
                        .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                        .build())
                .setBufferSizeInBytes(bufferSizeFrames(mSampleRateFw) * 2)
                .build();
        mAudioRecord.startRecording();
    }

    /**
     * Stop Audio Record
     */
    private void stopAR() {
        if (mAudioRecord != null) {
            mAudioRecord.stop();
            mAudioRecord.release();
            mAudioRecord = null;
        }
    }

    private int bufferSizeFrames(int sampleRate) {
        switch (sampleRate) {
            case RATE_8000:
                return 128;
            case RATE_16000:
            case RATE_24000:
            default:
                return 256;
        }
    }

    /**
     * Start Audio Track
     */
    private void startAT() {
        int maxJitter = AudioTrack.getMinBufferSize(mSampleRateFw, AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT);
        AudioAttributes attr = null;
        AudioAttributes.Builder builder = null;
        attr = AudioModeManager.getInstance().getAudioAttributes(mSource);
        // attr = AudioModeManager.getInstance().getAudioAttributes(ID_ENT_USB_MP3);
        mAudioTrack = new AudioTrack.Builder()
                .setAudioAttributes(attr)
                .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(mSampleRateFw)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                .setBufferSizeInBytes(bufferSizeFrames(mSampleRateFw) * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                .build();
        mAudioTrack.play();
    }

    /**
     * Stop Audio Track
     */
    private void stopAT() {
        if (mAudioTrack != null) {
            mAudioTrack.stop();
            mAudioTrack.release();
            mAudioTrack = null;
        }
    }

    private void registerEntertainmentPlayer(int sourceId) {
//        Log.w("AmmSampleAppService", "entered registerEntertainmentPlayer");
        if (!mIsStopped) {
            mMediaPlayerPreparedEntertainment = false;

            if (mMediaPlayerEntertainment.isPlaying() == true) {
                mMediaPlayerEntertainment.stop();
                mMediaPlayerEntertainment.reset();
            }

            try {
                mMediaPlayerEntertainment.setAudioAttributes(
                        AudioModeManager.getInstance().getAudioAttributes(sourceId));
            } catch (IllegalArgumentException e) {
                return;
            }
            mMediaPlayerEntertainment.setOnCompletionListener(mMediaCompleteListener);
            mMediaPlayerEntertainment.setOnPreparedListener(this);
            mMediaPlayerEntertainment.setOnErrorListener(this);
        }
        startMediaPlayer();
        mIsStopped = false;
    }

    private void startMediaPlayer() {
//        Log.w("AmmSampleAppService", "entered startMediaPlayer");
        try {
            if (isUseExternalMedia == false) {
                // Use assets file
                AssetFileDescriptor descriptor = getAssets().openFd(MUSIC_ENT_PATH);
                mMediaPlayerEntertainment.setDataSource(descriptor.getFileDescriptor(), descriptor.getStartOffset(),
                        descriptor.getLength());
                descriptor.close();
            } else {
                // Use external media file
//                Log.w("AmmSampleAppService", "Use external media file");
                Uri uri = null;
                Cursor cursor = getContentResolver().query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, null, null, null, null);
                if (cursor == null) {
//                    Log.w("AmmSampleAppService", "AmmSampleAppService could not find: Cursor is null");
                    MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.EXTERNAL_CONTENT_URI_NULL);
                } else if (!cursor.moveToFirst()) {
//                    Log.w("AmmSampleAppService", "AmmSampleAppService could not find: No media file");
                    MLog.d(SAMPLE_FUNCTION_ID, AmmSampleAppServiceLog.LogID.NO_MEDIA_FILE);
                } else {
                    int idColum = cursor.getColumnIndex(MediaStore.Audio.Media._ID);
                    long id = cursor.getLong(idColum);
                    uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id);
//                    Log.w("AmmSampleAppService", cursor.getColumnName(0));
                }
                if (uri != null) {
//                    Log.w("AmmSampleAppService", "setDataSource to mediaplayer");
                    mMediaPlayerEntertainment.setDataSource(this, uri);
                }
            }
        } catch (Exception e) {
//            Log.w("AmmSampleAppService", "Exception occurred");
//            e.printStackTrace();
            return;
        }
        mMediaPlayerEntertainment.prepareAsync();
    }

    private MediaPlayer.OnCompletionListener mMediaCompleteListener = new MediaPlayer.OnCompletionListener() {
        @Override
        public void onCompletion(MediaPlayer mp) {
        }
    };

    @Override
    public boolean onError(MediaPlayer mp, int what, int extra) {
        return false;
    }

    @Override
    public void onPrepared(MediaPlayer mp) {
        mp.start();
        mMediaPlayerPreparedEntertainment = true;
    }
}
