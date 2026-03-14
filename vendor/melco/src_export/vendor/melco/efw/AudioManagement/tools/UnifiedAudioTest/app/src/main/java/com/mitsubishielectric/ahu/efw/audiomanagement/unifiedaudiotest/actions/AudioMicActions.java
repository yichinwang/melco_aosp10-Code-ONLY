package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.actions;

import static android.content.Context.BIND_AUTO_CREATE;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.IMicTestService;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.command.ICommandSetup;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.command.IHandleCommand;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.service.MicTestService;
import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.utils.ServiceConnector;

import java.io.IOException;
import java.util.Map;
import java.util.Random;

public class AudioMicActions implements ICommandSetup {
    private static final String LOG_TAG = AudioMicActions.class.getSimpleName();
    private final String MEASURE_TAG = "AudioMicManagerTimeMeasure";

    private static String mFileName0 = null;
    private static String mFileName1 = null;
    private static String mFileName2 = null;

    private final Random r = new Random();

    private final Object sync1 = new Object();
    private final Object sync2 = new Object();

    private ServiceConnector mServiceConnector;
    private Intent mStartAudioMicTestServiceIntent;
    private AudioMicManager mMicManager;

    private ServiceConnection mAudioMicTestServiceConnection;

    private Thread t1, t2;

    private boolean mMic0, mMic1, mMic2, mMic3 = false;

    private IBinder testServiceBinder;
    private IMicTestService testService;

    private MediaRecorder mRecorder0 = new MediaRecorder();
    private MediaRecorder mRecorder1 = new MediaRecorder();
    private MediaRecorder mRecorder2 = new MediaRecorder();

    private OnMicEventListener_Inf_ECALL
            mListener0 = new OnMicEventListener_Inf_ECALL();
    private OnMicEventListener_Inf_AA_Micro
            mListener1 = new OnMicEventListener_Inf_AA_Micro();
    private OnMicEventListener_Inf_Carplay_Telephony
            mListener2 = new OnMicEventListener_Inf_Carplay_Telephony();
    private OnMicEventListener_Inf_AlexaWakeup
            mListenerAlexa = new OnMicEventListener_Inf_AlexaWakeup();
    private OnMicEventListener_Inf_AlexaVR
            mListenerAlexaVR = new OnMicEventListener_Inf_AlexaVR();

    private boolean stopTest = false;

    private long mStartTime;

    private AudioRecord audioRecord;
    private AudioRecord audioRecordAlexa;

    public AudioMicActions(ServiceConnector serviceConnector) {
        mServiceConnector = serviceConnector;
        mFileName0 = mServiceConnector.getContext().getExternalCacheDir().getAbsolutePath();
        mFileName0 += "/request_Inf_ECALL.3gp";

        mFileName1 = mServiceConnector.getContext().getExternalCacheDir().getAbsolutePath();
        mFileName1 += "/request_Inf_AA_Micro.3gp";

        mFileName2 = mServiceConnector.getContext().getExternalCacheDir().getAbsolutePath();
        mFileName2 += "/request_Inf_Carplay_Telephony.3gp";

        mServiceConnector.registerDelayConstructor(this::onServiceConnected);
        bindTestService();
    }

    private void onServiceConnected() {
        mMicManager = mServiceConnector.getAudioMicManager();
    }

    private void bindTestService() {

        if (mAudioMicTestServiceConnection == null) {
            mAudioMicTestServiceConnection = new ServiceConnection() {
                @Override
                public void onServiceConnected(ComponentName name, IBinder iBinder) {
                    testServiceBinder = iBinder;
                }

                @Override
                public void onServiceDisconnected(ComponentName name) {

                }
            };
        }
        Log.d(LOG_TAG, "bindService call T=" + Thread.currentThread().getId());
        mStartAudioMicTestServiceIntent = new Intent(mServiceConnector.getApplicationContext(),
                MicTestService.class);
        mServiceConnector.getContext().bindService(mStartAudioMicTestServiceIntent,
                mAudioMicTestServiceConnection, BIND_AUTO_CREATE);
    }

    class OnMicEventListener_Inf_ECALL implements AudioMicManager.OnMicEventListener {
        @Override
        public void onMicEvent(int micEvent) {
            switch (micEvent) {
                case AudioMicManager.EVENT_GRANTED:
                    Log.d(LOG_TAG, "OnMicEventListener_Inf_ECALL.EVENT_GRANTED start T="
                            + Thread.currentThread().getId());
                    mRecorder0 = prepareAndStartRecorder(mFileName0);
                    mMic0 = true;
                    Log.d(LOG_TAG, "OnMicEventListener_Inf_ECALL.EVENT_GRANTED stop T="
                            + Thread.currentThread().getId());
                    break;
                case AudioMicManager.EVENT_RELEASE_NOTIFICATION:

                    Log.d(LOG_TAG, "OnMicEventListener_Inf_ECALL.EVENT_RELEASE_NOTIFICATION T="
                            + Thread.currentThread().getId() +
                            "MIC1 = " + mMic0);
                    stopAndReleaseRecorder(mRecorder0);

                    try {
                        mMicManager.releaseMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL,
                                this);
                    } catch (IllegalStateException illE) {
                        Log.d(LOG_TAG, illE.getMessage());
                    }

                    mMic0 = false;
                    break;
                case AudioMicManager.EVENT_NOT_GRANTED:
                    Log.d(LOG_TAG, "OnMicEventListener_Inf_ECALL.EVENT_NOT_GRANTED T="
                            + Thread.currentThread().getId());
                    mMic0 = false;
                    break;
                case AudioMicManager.EVENT_ERROR:
                    Log.d(LOG_TAG, "OnMicEventListener_Inf_ECALL.EVENT_ERROR T="
                            + Thread.currentThread().getId());
                    break;
            }

        }
    }

    class OnMicEventListener_Inf_AA_Micro implements AudioMicManager.OnMicEventListener {
        @Override
        public void onMicEvent(int micEvent) {
            synchronized (sync1) {
                switch (micEvent) {
                    case AudioMicManager.EVENT_GRANTED:
                        Log.d(LOG_TAG, "OnMicEventListener_Inf_AA_Micro.EVENT_GRANTED start T="
                                + Thread.currentThread().getId());
                        mRecorder1 = prepareAndStartRecorder(mFileName1);
                        mMic1 = true;
                        Log.d(LOG_TAG, "OnMicEventListener_Inf_AA_Micro.EVENT_GRANTED stop T="
                                + Thread.currentThread().getId());
                        break;
                    case AudioMicManager.EVENT_RELEASE_NOTIFICATION:
                        Log.d(LOG_TAG,
                                "OnMicEventListener_Inf_AA_Micro.EVENT_RELEASE_NOTIFICATION Start T="
                                        + Thread.currentThread().getId() +
                                        " MIC1 = " + mMic1);
                        if (mMic1) {

                            try {
                                mMicManager.releaseMic(
                                        AudioSourceIdConstants
                                                .AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,

                                        this);
                                stopAndReleaseRecorder(mRecorder1);
                                mMic1 = false;
                                Log.d(LOG_TAG,
                                        "OnMicEventListener_Inf_AA_Micro.EVENT_RELEASE_NOTIFICATION "
                                                + "Stop T="
                                                + Thread.currentThread().getId() +
                                                " MIC1 = " + mMic1);
                            } catch (IllegalStateException e) {
                                Log.d(LOG_TAG, e.getMessage());
                            }
                        }
                        break;
                    case AudioMicManager.EVENT_NOT_GRANTED:
                        Log.d(LOG_TAG, "OnMicEventListener_Inf_AA_Micro.EVENT_NOT_GRANTED T="
                                + Thread.currentThread().getId());
                        mMic1 = false;
                        break;
                    case AudioMicManager.EVENT_ERROR:
                        Log.d(LOG_TAG, "OnMicEventListener_Inf_AA_Micro.EVENT_ERROR T="
                                + Thread.currentThread().getId());
                        break;
                }
            }

        }
    }

    class OnMicEventListener_Inf_Carplay_Telephony implements AudioMicManager.OnMicEventListener {
        @Override
        public void onMicEvent(int micEvent) {
            synchronized (sync2) {
                switch (micEvent) {
                    case AudioMicManager.EVENT_GRANTED:
                        long now = System.currentTimeMillis();
                        Log.d(MEASURE_TAG, String.format("Time passed from mic_in request is %d ms",
                                now - mStartTime));

                        Log.d(LOG_TAG,
                                "OnMicEventListener_Inf_Carplay_Telephony.EVENT_GRANTED start T="
                                        + Thread.currentThread().getId());
                        mRecorder2 = prepareAndStartRecorder(mFileName2);
                        mMic2 = true;
                        Log.d(LOG_TAG,
                                "OnMicEventListener_Inf_Carplay_Telephony.EVENT_GRANTED stop T="
                                        + Thread.currentThread().getId());
                        break;
                    case AudioMicManager.EVENT_RELEASE_NOTIFICATION:
                        Log.d(LOG_TAG,
                                "OnMicEventListener_Inf_Carplay_Telephony.EVENT_RELEASE_NOTIFICATION StartT="
                                        + Thread.currentThread().getId() +
                                        "MIC2 = " + mMic2);
                        if (mMic2) {
                            try {
                                mMicManager.releaseMic(
                                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
                                        this);
                                stopAndReleaseRecorder(mRecorder2);
                                mMic2 = false;
                                Log.d(LOG_TAG,
                                        "OnMicEventListener_Inf_Carplay_Telephony.EVENT_RELEASE_NOTIFICATION "
                                                + "Stop T="

                                                + Thread.currentThread().getId() +
                                                "MIC2 = " + mMic2);
                            } catch (IllegalStateException e) {
                                Log.d(LOG_TAG, e.getMessage());
                            }

                        }
                        break;
                    case AudioMicManager.EVENT_NOT_GRANTED:
                        Log.d(LOG_TAG,
                                "OnMicEventListener_Inf_Carplay_Telephony.EVENT_NOT_GRANTED T="
                                        + Thread.currentThread().getId());
                        mMic2 = false;
                        break;
                    case AudioMicManager.EVENT_ERROR:
                        Log.d(LOG_TAG, "OnMicEventListener_Inf_Carplay_Telephony.EVENT_ERROR T="
                                + Thread.currentThread().getId());
                        break;

                }
            }
        }

    }

    class OnMicEventListener_Inf_AlexaWakeup implements AudioMicManager.OnMicEventListener {
        @Override
        public void onMicEvent(int micEvent) {}

        @Override
        public void onMicEvent(int micEvent, int audioSourceId) {
            switch (micEvent) {
                case AudioMicManager.EVENT_GRANTED:
                    Log.d(LOG_TAG, "OnMicEventListener_Inf_AlexaWakeup.EVENT_GRANTED start T="
                            + Thread.currentThread().getId());
                    audioRecordAlexa.startRecording();
                    mMic3 = true;
                    Log.d(LOG_TAG, "OnMicEventListener_Inf_AlexaWakeup.EVENT_GRANTED stop T="
                            + Thread.currentThread().getId());
                    break;
                case AudioMicManager.EVENT_RELEASE_NOTIFICATION:

                    Log.d(LOG_TAG,
                            "OnMicEventListener_Inf_AlexaWakeup.EVENT_RELEASE_NOTIFICATION T="
                                    + Thread.currentThread().getId() +
                                    "MIC3 = " + mMic3 + " AudioSourceId = " + audioSourceId);
                    audioRecordAlexa.stop();
                    if (audioSourceId != AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR) {
                        Log.d(LOG_TAG,
                                "OnMicEventListener_Inf_AlexaWakeup.EVENT_RELEASE_NOTIFICATION "
                                        + "stop and release audiorecord T="
                                        + Thread.currentThread().getId());
                        audioRecordAlexa.release();
                    }

                    try {
                        mMicManager.releaseMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD,
                                this);
                    } catch (IllegalStateException illE) {
                        Log.d(LOG_TAG, illE.getMessage());
                    }

                    mMic3 = false;
                    break;
                case AudioMicManager.EVENT_NOT_GRANTED:
                    Log.d(LOG_TAG, "OnMicEventListener_Inf_AlexaWakeup.EVENT_NOT_GRANTED T="
                            + Thread.currentThread().getId());
                    mMic3 = false;
                    break;
                case AudioMicManager.EVENT_ERROR:
                    Log.d(LOG_TAG, "OnMicEventListener_Inf_AlexaWakeup.EVENT_ERROR T="
                            + Thread.currentThread().getId());
                    break;
            }

        }
    }

    class OnMicEventListener_Inf_AlexaVR implements AudioMicManager.OnMicEventListener {
        @Override
        public void onMicEvent(int micEvent) {
            switch (micEvent) {
                case AudioMicManager.EVENT_GRANTED:
                    Log.d(LOG_TAG, "OnMicEventListener_Inf_AlexaVR.EVENT_GRANTED start T="
                            + Thread.currentThread().getId());
                    audioRecordAlexa.startRecording();
                    mMic3 = true;
                    Log.d(LOG_TAG, "OnMicEventListener_Inf_AlexaVR.EVENT_GRANTED stop T="
                            + Thread.currentThread().getId());
                    break;
                case AudioMicManager.EVENT_RELEASE_NOTIFICATION:

                    Log.d(LOG_TAG,
                            "OnMicEventListener_Inf_AlexaVR.EVENT_RELEASE_NOTIFICATION T="
                                    + Thread.currentThread().getId() +
                                    "MIC3 = " + mMic3);
                    audioRecordAlexa.stop();
                    audioRecordAlexa.release();

                    try {
                        mMicManager.releaseMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR,
                                this);
                    } catch (IllegalStateException illE) {
                        Log.d(LOG_TAG, illE.getMessage());
                    }

                    mMic3 = false;
                    break;
                case AudioMicManager.EVENT_NOT_GRANTED:
                    Log.d(LOG_TAG, "OnMicEventListener_Inf_AlexaVR.EVENT_NOT_GRANTED T="
                            + Thread.currentThread().getId());
                    mMic3 = false;
                    break;
                case AudioMicManager.EVENT_ERROR:
                    Log.d(LOG_TAG, "OnMicEventListener_Inf_AlexaVR.EVENT_ERROR T="
                            + Thread.currentThread().getId());
                    break;
            }

        }

    }

    private MediaRecorder prepareAndStartRecorder(String mFileName) {
        MediaRecorder mediaRecorder = new MediaRecorder();
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        mediaRecorder.setOutputFile(mFileName);
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
        try {
            mediaRecorder.prepare();
        } catch (IOException e) {
            Log.e(LOG_TAG, "prepare() failed");
        }
        mediaRecorder.start();
        return mediaRecorder;
    }

    private void stopAndReleaseRecorder(MediaRecorder mediaRecorder) {
        try {
            mediaRecorder.stop();
        } catch (RuntimeException stopException) {
            Log.e(LOG_TAG, stopException.getMessage());
        }
        try {
            mediaRecorder.reset();
        } catch (IllegalStateException e) {
            Log.e(LOG_TAG, e.getMessage());
        }
        mediaRecorder.release();
    }

    public void requestAAMicro() {
        try {
            Log.d(LOG_TAG, "on request Inf_AA_Micro T=" + Thread.currentThread().getId());

            mMicManager.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                    mListener1);

        } catch (Exception e) {
            Log.e(LOG_TAG, "request Inf_AA_Micro failed");
        }
    }

    public void requestCPTeleph() {
        try {
            Log.d(LOG_TAG, "on request Inf_CARPLAY_Telephony T=" + Thread.currentThread().getId());
            Log.d(MEASURE_TAG,
                    "on request Inf_CARPLAY_Telephony T=" + Thread.currentThread().getId());
            mStartTime = System.currentTimeMillis();
            mMicManager.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
                    mListener2);

        } catch (Exception e) {
            Log.e(LOG_TAG, "request Inf_CARPLAY_Telephony failed");
        }
    }

    public void releaseAAMicro() {
        try {
            Log.d(LOG_TAG, "release Inf_AA_Micro T=" + Thread.currentThread().getId());
            if (mMic1) {
                Log.d(LOG_TAG, "on release Inf_AA_Micro T=" + Thread.currentThread().getId());
                stopAndReleaseRecorder(mRecorder1);
                mMic1 = false;
                mMicManager.releaseMic(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                        mListener1);
            } else {
                mMicManager.releaseMic(
                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                        mListener1);
            }

        } catch (IllegalStateException illE) {
            Log.e(LOG_TAG, "release Inf_AA_Micro illegal state: " + illE.getMessage());
        } catch (Exception e) {
            Log.e(LOG_TAG, "release Inf_AA_Micro failed");
        }
    }

    public void releaseCPTeleph() {
        try {
            Log.d(LOG_TAG, "release Inf_CARPLAY_Telephony T=" + Thread.currentThread().getId());
            if (mMic2) {
                stopAndReleaseRecorder(mRecorder2);
                mMic2 = false;
                mMicManager.releaseMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
                        mListener2);
            } else {
                mMicManager.releaseMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
                        mListener2);
            }

        } catch (IllegalStateException illE) {
            Log.e(LOG_TAG, "release Inf_CARPLAY_Telephony illegal state: " + illE.getMessage());
        } catch (Exception e) {
            Log.e(LOG_TAG, "release Inf_CARPLAY_Telephony failed");
        }
    }

    public void startTest() {

        stopTest = false;

        t1 = new Thread() {
            public void run() {
                while (true) {
                    if (stopTest) {
                        return;
                    }
                    synchronized (sync1) {
                        Log.d(LOG_TAG, "requestMic 1 START T=" + Thread.currentThread().getId());


                        mMicManager.requestMic(
                                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                                mListener1);

                        Log.d(LOG_TAG, "requestMic 1 STOP T=" + Thread.currentThread().getId());
                    }
                    Sleep();
                    synchronized (sync1) {

                        if (mMic1) {
                            try {

                                Log.d(LOG_TAG,
                                        "releaseMic 1 START T=" + Thread.currentThread().getId()
                                                + " MIC1 = " + mMic1);
                                mMicManager.releaseMic(
                                        AudioSourceIdConstants
                                                .AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,


                                        mListener1);
                                stopAndReleaseRecorder(mRecorder1);
                                mMic1 = false;
                                Log.d(LOG_TAG,
                                        "releaseMic 1 STOP T=" + Thread.currentThread().getId()
                                                + " MIC1 = " + mMic1);


                            } catch (IllegalStateException e) {
                                Log.d(LOG_TAG, e.getMessage());
                            }


                            Sleep();
                        }
                    }
                }
            }
        };


        t2 = new Thread() {
            public void run() {
                while (true) {

                    if (stopTest) {
                        return;
                    }
                    synchronized (sync2) {
                        Log.d(LOG_TAG, "requestMic 2 START T=" + Thread.currentThread().getId());

                        mMicManager.requestMic(
                                AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
                                mListener2);

                        Log.d(LOG_TAG, "requestMic 2 STOP T=" + Thread.currentThread().getId());
                    }
                    Sleep();
                    synchronized (sync2) {
                        if (mMic2) {
                            try {
                                Log.d(LOG_TAG,
                                        "releaseMic 2 START T=" + Thread.currentThread().getId());
                                mMicManager.releaseMic(
                                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,

                                        mListener2);
                                mMic2 = false;
                                stopAndReleaseRecorder(mRecorder2);
                                Log.d(LOG_TAG,
                                        "releaseMic 2 STOP T=" + Thread.currentThread().getId());


                            } catch (IllegalStateException e) {
                                Log.d(LOG_TAG, e.getMessage());
                            }
                            Sleep();
                        }
                    }
                }
            }

        };

        t2.start();
        t1.start();

        if (testService == null) {
            testService = IMicTestService.Stub.asInterface(testServiceBinder);
        }

        try {
            testService.startTest();
        } catch (RemoteException e) {
            Log.e(LOG_TAG, "onBtnStartTest RemoteException: ", e);
        }

    }

    public void stopTest() {
        stopTest = true;
        if (testService == null) {
            testService = IMicTestService.Stub.asInterface(testServiceBinder);
        }
        try {
            testService.stopTest();
        } catch (RemoteException e) {
            Log.e(LOG_TAG, "onBtnStopTest RemoteException: ", e);
        }
    }

    public void requestAAMicroServ() {
        if (testService == null) {
            testService = IMicTestService.Stub.asInterface(testServiceBinder);
        }

        try {
            testService.requestMic1();
        } catch (RemoteException e) {
            Log.e(LOG_TAG, "onBtnRequestAAMicroServ RemoteException: ", e);
        }
    }

    public void releaseAAMicroServ() {
        if (testService == null) {
            testService = IMicTestService.Stub.asInterface(testServiceBinder);
        }

        try {
            testService.releaseMic1();
        } catch (RemoteException e) {
            Log.e(LOG_TAG, "onBtnReleaseAAMicroServ RemoteException: ", e);
        }
    }

    public void requestCPTelephServ() {
        if (testService == null) {
            testService = IMicTestService.Stub.asInterface(testServiceBinder);
        }

        try {
            testService.requestMic2();
        } catch (RemoteException e) {
            Log.e(LOG_TAG, "onBtnRequestCPTelephServ RemoteException: ", e);
        }
    }

    public void releaseCPTelephServ() {
        if (testService == null) {
            testService = IMicTestService.Stub.asInterface(testServiceBinder);
        }

        try {
            testService.releaseMic2();
        } catch (RemoteException e) {
            Log.e(LOG_TAG, "onBtnReleaseCPTelephServ RemoteException: ", e);
        }
    }

    public void requestECall() {
        try {
            Log.d(LOG_TAG, "on request Inf_ECALL T=" + Thread.currentThread().getId());

            int mSampleRateFw = 16000;


            audioRecord = new AudioRecord.Builder()
                    .setAudioSource(MediaRecorder.AudioSource.MIC)
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(mSampleRateFw)
                            .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                            .build())
                    .setBufferSizeInBytes(256 * 2)
                    .build();

            audioRecord.startRecording();

            Log.e(LOG_TAG, "inputStreamCheck start ----");

            mMicManager.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL, mListener0);
            if (mMicManager.inputStreamCheck()) {
                Log.e(LOG_TAG, "inputStreamCheck TRUE");
            } else {
                Log.e(LOG_TAG, "inputStreamCheck FALSE");
            }


        } catch (Exception e) {
            Log.e(LOG_TAG, "request Inf_ECALL failed");
        }
    }

    public void releaseECall() {
        try {
            audioRecord.stop();
            Log.d(LOG_TAG, "on release Inf_ECALL T=" + Thread.currentThread().getId());
            if (mMic0) {
                stopAndReleaseRecorder(mRecorder0);
                mMic0 = false;
                try {
                    mMicManager.releaseMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ECALL,
                            mListener0);
                } catch (IllegalStateException illE) {
                    Log.d(LOG_TAG, illE.getMessage());
                }
            }
        } catch (Exception e) {
            Log.e(LOG_TAG, "release Inf_ECALL failed");
        }
    }

    public void requestAlexaWakeupWord() {
        try {
            Log.d(LOG_TAG, "on request Inf_AlexaWakeup T=" + Thread.currentThread().getId());

            if (audioRecordAlexa  == null) {
                audioRecordAlexa = new AudioRecord.Builder()
                        .setAudioSource(MediaRecorder.AudioSource.MIC)
                        .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(16000)
                                .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                                .build())
                        .setBufferSizeInBytes(256 * 2)
                        .build();
            }

            Log.e(LOG_TAG, "inputStreamCheck start ----");

            mMicManager.setTransient(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD, true);
            mMicManager.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD, mListenerAlexa);
            if (mMicManager.inputStreamCheck()) {
                Log.e(LOG_TAG, "inputStreamCheck TRUE");
            } else {
                Log.e(LOG_TAG, "inputStreamCheck FALSE");
            }


        } catch (Exception e) {
            Log.e(LOG_TAG, "request Inf_AlexaWakeUp failed");
        }
    }

    public void releaseAlexaWakeupWord() {
        try {
            Log.d(LOG_TAG, "on release Inf_AlexaWakeup T=" + Thread.currentThread().getId());
            if (mMic3) {
                audioRecordAlexa.stop();
                mMic3 = false;
                try {
                    mMicManager.releaseMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_WAKEUP_WORD,
                            mListenerAlexa);
                } catch (IllegalStateException illE) {
                    Log.d(LOG_TAG, illE.getMessage());
                }
            }
        } catch (Exception e) {
            Log.e(LOG_TAG, "release Inf_AlexaWakeup failed");
        }
    }

    public void requestAlexaVR() {
        try {
            if (audioRecordAlexa  == null) {
                audioRecordAlexa = new AudioRecord.Builder()
                        .setAudioSource(MediaRecorder.AudioSource.MIC)
                        .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(16000)
                                .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                                .build())
                        .setBufferSizeInBytes(256 * 2)
                        .build();
            }

            Log.d(LOG_TAG, "on request Inf_AlexaVR T=" + Thread.currentThread().getId());
            mMicManager.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR,
                    mListenerAlexaVR);
        } catch (Exception e) {
            Log.e(LOG_TAG, "request Inf_AlexaVR failed");
        }
    }

    public void releaseAlexaVR() {
        try {
            audioRecordAlexa.stop();
            Log.d(LOG_TAG, "on release Inf_AlexaVR T=" + Thread.currentThread().getId());
            if (mMic3) {
                stopAndReleaseRecorder(mRecorder0);
                mMic3 = false;
                try {
                    mMicManager.releaseMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ALEXA_VR,
                            mListenerAlexaVR);
                } catch (IllegalStateException illE) {
                    Log.d(LOG_TAG, illE.getMessage());
                }
            }
        } catch (Exception e) {
            Log.e(LOG_TAG, "release Inf_AlexaVR failed");
        }
    }

    public void inputStreamCheck() {
        try {
            mMicManager.inputStreamCheck();
        } catch (InterruptedException e) {
            Log.e(LOG_TAG, "OnBtnInputStreamCheck interrupted: ", e);
            Thread.currentThread().interrupt();
        }
    }

    private void Sleep() {
        try {
            Thread.sleep(r.nextInt(2000 - 1000) + 1000L);
        } catch (InterruptedException e) {
            Log.e(LOG_TAG, "Sleep interrupted: ", e);
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void close() {
        Log.d(LOG_TAG, "close T=" + Thread.currentThread().getId());

        mServiceConnector.getContext().stopService(mStartAudioMicTestServiceIntent);
        mServiceConnector.getContext().unbindService(mAudioMicTestServiceConnection);
    }

    @Override
    public void setupCommandCallbacks(Map<String, IHandleCommand> callbacks) {
        Log.d(LOG_TAG, "Init callbacks");

        callbacks.put("MIC_requestAAMicro", (n, v) -> requestAAMicro());
        callbacks.put("MIC_requestCPTeleph", (n, v) -> requestCPTeleph());
        callbacks.put("MIC_releaseAAMicro", (n, v) -> releaseAAMicro());
        callbacks.put("MIC_releaseCPTeleph", (n, v) -> releaseCPTeleph());
        callbacks.put("MIC_startTest", (n, v) -> startTest());
        callbacks.put("MIC_stopTest", (n, v) -> stopTest());
        callbacks.put("MIC_requestAAMicroServ", (n, v) -> requestAAMicroServ());
        callbacks.put("MIC_requestCPTelephServ", (n, v) -> requestCPTelephServ());
        callbacks.put("MIC_releaseAAMicroServ", (n, v) -> releaseAAMicroServ());
        callbacks.put("MIC_releaseCPTelephServ", (n, v) -> releaseCPTelephServ());
        callbacks.put("MIC_requestECall", (n, v) -> requestECall());
        callbacks.put("MIC_releaseECall", (n, v) -> releaseECall());
    }

    public ServiceConnector getServiceConnector() {
        return mServiceConnector;
    }
}
