package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.service;

import android.app.Service;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Process;
import android.os.RemoteException;
import android.support.annotation.Nullable;
import android.util.Log;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.IMicTestService;

import java.io.IOException;
import java.util.Random;

public class MicTestService extends Service {
    private static final String ESM_SERVICE = "ExtSrvMngService";
    private static final String ESM_PACKAGE =
            "com.mitsubishielectric.ahu.efw.lib.extendedservicemanager";

    // All differences between R1L(gen2) and HAC are above this comment
    // The corresponding sources should be identical below

    private static String mFileName1 = null;
    private static String mFileName2 = null;
    final Random r = new Random();
    private final String LOG_TAG = MicTestService.class.getSimpleName();
    private final Object sync1 = new Object();
    private final Object sync2 = new Object();
    AudioMicManager mMicManager;
    Thread t1, t2;
    boolean mMic1, mMic2 = false;
    boolean stopTest = false;
    ServiceConnection mServiceConnection;
    private IBinder mEsmBinder;
    private IBinder mAudioBinder;
    private MediaRecorder mRecorder1 = new MediaRecorder();
    private MediaRecorder mRecorder2 = new MediaRecorder();
    private OnMicEventListener_Inf_AA_Micro mListener1 = new OnMicEventListener_Inf_AA_Micro();
    private OnMicEventListener_Inf_Carplay_Telephony
            mListener2 = new OnMicEventListener_Inf_Carplay_Telephony();
    private final IMicTestService.Stub mBinder = new IMicTestService.Stub() {
        @Override
        public void startTest() throws RemoteException {
            stopTest = false;

            t1 = new Thread() {
                public void run() {
                    while (true) {
                        if (stopTest) {
                            return;
                        }
                        synchronized (sync1) {
                            Log.d(LOG_TAG, "requestMic 1 T=" + Thread.currentThread().getId());

                            mMicManager.requestMic(
                                    AudioSourceIdConstants
                                            .AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                                    mListener1);
                        }
                        Sleep();
                        synchronized (sync1) {
                            if (mMic1) {
                                try {
                                    mMicManager.releaseMic(
                                            AudioSourceIdConstants
                                                    .AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                                            mListener1);
                                    stopAndReleaseRecorder(mRecorder1);
                                    mMic1 = false;
                                    Log.d(LOG_TAG,
                                            "releaseMic 1 T=" + Thread.currentThread().getId());

                                } catch (IllegalStateException e) {
                                    Log.d(LOG_TAG, e.getMessage());
                                }
                            }
                        }
                        Sleep();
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
                            Log.d(LOG_TAG, "requestMic 2 T=" + Thread.currentThread().getId());
                            mMicManager.requestMic(
                                    AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
                                    mListener2);
                        }
                        Sleep();
                        synchronized (sync2) {
                            if (mMic2) {
                                try {
                                    mMicManager.releaseMic(
                                            AudioSourceIdConstants
                                                    .AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,

                                            mListener2);
                                    mMic2 = false;
                                    stopAndReleaseRecorder(mRecorder2);
                                    Log.d(LOG_TAG,
                                            "releaseMic 2 T=" + Thread.currentThread().getId());
                                } catch (IllegalStateException e) {
                                    Log.d(LOG_TAG, e.getMessage());
                                }

                            }

                            Sleep();
                        }
                    }
                }
            };

            t2.start();
            t1.start();
        }

        @Override
        public void stopTest() throws RemoteException {
            stopTest = true;
        }

        @Override
        public void requestMic1() {
            try {
                Log.d(LOG_TAG, "on request Inf_AA_Micro T=" + Thread.currentThread().getId());

                mMicManager.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                        mListener1);

            } catch (Exception e) {
                Log.e(LOG_TAG, "request Inf_AA_Micro failed");
            }
        }

        @Override
        public void releaseMic1() {
            try {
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

        @Override
        public void requestMic2() {
            try {
                Log.d(LOG_TAG, "on request Inf_CARPLAY_Telephony T=" + Thread.currentThread().getId());

                mMicManager.requestMic(AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
                        mListener2);

            } catch (Exception e) {
                Log.e(LOG_TAG, "request Inf_CARPLAY_Telephony failed");
            }
        }

        @Override
        public void releaseMic2() {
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

    };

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
            Log.d(LOG_TAG, stopException.getMessage());
        }
        try {
            mediaRecorder.reset();
        } catch (IllegalStateException e) {
            Log.e(LOG_TAG, e.getMessage());
        }
        mediaRecorder.release();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        Log.d(LOG_TAG, "onBind T=" + Thread.currentThread().getId());

        mFileName1 = getExternalCacheDir().getAbsolutePath();
        mFileName1 += "/request_Inf_AA_Micro_TestService.3gp";

        mFileName2 = getExternalCacheDir().getAbsolutePath();
        mFileName2 += "/request_Inf_Carplay_Telephony_TestService.3gp";

        bindAllService();

        return mBinder;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(LOG_TAG, "onStartCommand T=" + Thread.currentThread().getId());

        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        Log.d(LOG_TAG, "onDestroy T=" + Thread.currentThread().getId());
        unbindService(mServiceConnection);

    }

    private void Sleep() {
        try {
            Thread.sleep(r.nextInt(2000 - 1000) + 1000L);
        } catch (InterruptedException e) {
            Log.e(LOG_TAG, "Sleep interrupted: ", e);
            Thread.currentThread().interrupt();
        }
    }

    private void connectToEsm() {
        Intent intent = new Intent();
        intent.setClassName(ESM_PACKAGE, ESM_PACKAGE + "." + ESM_SERVICE);

        mServiceConnection = new ServiceConnection() {
            public void onServiceConnected(ComponentName name, IBinder binder) {
                if (binder == null) {
                    Log.e(LOG_TAG, "ESM binder is null");
                    return;
                }

                Log.d(LOG_TAG, "ESM started !!!! ");
                mEsmBinder = binder;
                ExtSrvManager.setBinder(mEsmBinder);
                connectToAudio();

            }

            public void onServiceDisconnected(ComponentName name) {
                Log.d(LOG_TAG, "MainActivity onServiceDisconnected");
            }
        };
        bindService(intent, mServiceConnection, BIND_AUTO_CREATE);
    }

    private void connectToAudio() {
        Log.d(LOG_TAG, "connectToAudioManager");

        Intent intent = new Intent();
        intent.setComponent(new ComponentName(
                "com.mitsubishielectric.ahu.efw.lib.audiomanagement",
                "com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeService"));

        Bundle bd = new Bundle();
        bd.putBinder(Const.ESM_SERVICE, mEsmBinder);
        intent.putExtras(bd);

        //startService(intent);

        while (mAudioBinder == null) {
            mAudioBinder = ExtSrvManager.getInstance().getService(Const.AUDIO_MIC_SERVICE);
            Log.d(LOG_TAG, "Retry get audio binder");
        }
        AudioMicManager.setBinder(mAudioBinder);
        mMicManager = AudioMicManager.getInstance();
        Log.d(LOG_TAG, "Instance of MicManager got");
    }

    private void bindAllService() {
        Log.d(LOG_TAG, "bindService call T=" + Thread.currentThread().getId() +
                " P=" + Process.myPid());

        connectToEsm();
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
                        Log.d(LOG_TAG, "OnMicEventListener_Inf_AA_Micro.EVENT_RELEASE_NOTIFICATION T="
                                + Thread.currentThread().getId() +
                                "MIC1 = " + mMic1);
                        try {

                            mMicManager.releaseMic(
                                    AudioSourceIdConstants
                                            .AUDIOSOURCE_ID_INF_ANDROIDAUTO_MICROPHONE,
                                    this);
                            mMic1 = false;
                            stopAndReleaseRecorder(mRecorder1);
                        } catch (IllegalStateException e) {
                            Log.d(LOG_TAG, e.getMessage());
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
                        Log.d(LOG_TAG, "OnMicEventListener_Inf_Carplay_Telephony.EVENT_GRANTED start T="
                                + Thread.currentThread().getId());
                        mRecorder2 = prepareAndStartRecorder(mFileName2);
                        Log.d(LOG_TAG, "OnMicEventListener_Inf_Carplay_Telephony.EVENT_GRANTED stop T="
                                + Thread.currentThread().getId());
                        mMic2 = true;
                        break;
                    case AudioMicManager.EVENT_RELEASE_NOTIFICATION:
                        Log.d(LOG_TAG, "OnMicEventListener_Inf_Carplay_Telephony.EVENT_RELEASE_NOTIFICATION T="
                                + Thread.currentThread().getId() +
                                "MIC2 = " + mMic2);
                        try {
                            mMicManager.releaseMic(
                                    AudioSourceIdConstants.AUDIOSOURCE_ID_INF_CARPLAY_TELEPHONY,
                                    this);
                            mMic2 = false;
                            stopAndReleaseRecorder(mRecorder2);
                        } catch (IllegalStateException e) {
                            Log.d(LOG_TAG, e.getMessage());
                        }
                        break;
                    case AudioMicManager.EVENT_NOT_GRANTED:
                        Log.d(LOG_TAG, "OnMicEventListener_Inf_Carplay_Telephony.EVENT_NOT_GRANTED T="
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
}
