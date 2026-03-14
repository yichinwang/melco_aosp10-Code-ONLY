package com.mitsubishielectric.ahu.efw.audiomanagement.unifiedaudiotest.utils;

import static android.content.Context.BIND_AUTO_CREATE;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Process;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.widget.Toast;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import java.util.ArrayList;
import java.util.Locale;

public class ServiceConnector {
    private static final String ESM_PACKAGE =
            "com.mitsubishielectric.ahu.efw.extendedservicemanager";
    private static final String CPUCOM_PACKAGE = "com.mitsubishielectric.ahu.efw.cpucomservice";

    // All differences between R1L(gen2) and HAC are above this comment
    // The corresponding sources should be identical below

    private IBinder mEsmBinder;
    private IBinder mCpuBinder;
    private IBinder mAudioBinder;
    private IBinder mAudioSignalBinder;
    private IBinder mAudioMicBinder;
    private AudioManager mAudioManager;
    private AudioModeManager mAudioModeManager;
    private AudioMicManager mAudioMicManager;
    private CpuComManager mCpuComManager;
    private AudioSignalProcessingService mAudioSignalProcessingService;
    private Context mContext;
    private static final String ESM_SERVICE = "ExtSrvMngService";
    private static final String CPUCOM_SERVICE = "CpuComService";

    private String LOG_TAG = "ServiceConnector";

    private ArrayList<IDelayConstruction> mIDelayConstructions = new ArrayList<>();

    private TextToSpeech mTts;

    public ServiceConnector(Context context) {
        mContext = context;
        mAudioManager = context.getApplicationContext().getSystemService(AudioManager.class);
    }

    public void registerDelayConstructor(IDelayConstruction delayConstruction) {
        mIDelayConstructions.add(delayConstruction);
    }

    public void bindAllService() {
        Log.d("APP_TAG", "bindService call T=" + Thread.currentThread().getId() +
                " P=" + Process.myPid());

        connectToEsm();
    }

    private void connectToEsm() {

        Intent intent = new Intent();
        intent.setClassName(ESM_PACKAGE, ESM_PACKAGE + "." + ESM_SERVICE);

        ServiceConnection serviceConnection = new ServiceConnection() {
            public void onServiceConnected(ComponentName name, IBinder binder) {
                if (binder == null) {
                    Log.e(LOG_TAG, "ESM binder is null");
                    return;
                }

                Log.d(LOG_TAG, "ESM started !!!! ");
                mEsmBinder = binder;
                ExtSrvManager.setBinder(mEsmBinder);
                connectToCpu();

            }

            public void onServiceDisconnected(ComponentName name) {
                Log.d(LOG_TAG, "MainActivity onServiceDisconnected");
            }
        };
        mContext.bindService(intent, serviceConnection, BIND_AUTO_CREATE);
    }

    private void connectToCpu() {
        Log.d(LOG_TAG, "connectToCpu");
        Intent intent = new Intent();
        intent.setClassName(CPUCOM_PACKAGE, CPUCOM_PACKAGE + "." + CPUCOM_SERVICE);

        Bundle bundle = new Bundle();
        bundle.putBinder(Const.ESM_SERVICE, mEsmBinder);
        intent.putExtras(bundle);

        while (mCpuBinder == null) {
            mCpuBinder = ExtSrvManager.getInstance().getService(Const.CPU_COM_SERVICE);
            Log.d(LOG_TAG, "Retry get cpu binder");
        }
        CpuComManager.setBinder(mCpuBinder);

        mCpuComManager = CpuComManager.getInstance();
        if (mCpuComManager == null) {
            Log.e(LOG_TAG, "CPUCOMMANAGER ERROR");
        } else {
            Log.d(LOG_TAG, "CPUCOM connected !!!");
            connectToAudio();
        }
    }

    private void connectToAudio() {
        Log.d(LOG_TAG, "connectToAudioManager");

        Intent intent = new Intent();
        intent.setComponent(new ComponentName(
                "com.mitsubishielectric.ahu.efw.audiomanagement",
                "com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService"));

        Bundle bundle = new Bundle();
        bundle.putBinder(Const.ESM_SERVICE, mEsmBinder);
        intent.putExtras(bundle);

        while (mAudioBinder == null) {
            mAudioBinder = ExtSrvManager.getInstance().getService(Const.AUDIO_MODE_SERVICE);
            Log.d(LOG_TAG, "Retry get audio binder");
        }
        AudioModeManager.setBinder(mAudioBinder);

        mAudioModeManager = AudioModeManager.getInstance();
        if (mAudioModeManager == null) {
            Log.e(LOG_TAG, "AudioModeManager ERROR");
        } else {
            Log.d(LOG_TAG, "AudioModeManager connected !!!");
        }

        while (mAudioSignalBinder == null) {
            mAudioSignalBinder = ExtSrvManager.getInstance().
                    getService(Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
            Log.d(LOG_TAG, "Retry get audio signal processing binder");
        }

        AudioSignalProcessingService.setBinder(mAudioSignalBinder);

        mAudioSignalProcessingService = AudioSignalProcessingService.getInstance();
        if (mAudioSignalProcessingService == null) {
            Log.e(LOG_TAG, "AudioSignalProcessingService ERROR");
        } else {
            Log.d(LOG_TAG, "AudioSignalProcessingService connected !!!");
        }


        while (mAudioMicBinder == null) {
            mAudioMicBinder = ExtSrvManager.getInstance().getService(Const.AUDIO_MIC_SERVICE);
            Log.d(LOG_TAG, "Retry get audio mic binder");
        }

        AudioMicManager.setBinder(mAudioMicBinder);

        mAudioMicManager = AudioMicManager.getInstance();
        if (mAudioMicManager == null) {
            Log.e(LOG_TAG, "AudioMicManager ERROR");
        } else {
            Log.d(LOG_TAG, "AudioMicManager connected !!!");
        }

        for(IDelayConstruction construction : mIDelayConstructions) {
            construction.onDelayConstruction();
        }

        mTts = new TextToSpeech(getApplicationContext(), new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if (status == TextToSpeech.SUCCESS) {
                    int ttsLang = mTts.setLanguage(Locale.US);

                    if (ttsLang == TextToSpeech.LANG_MISSING_DATA
                            || ttsLang == TextToSpeech.LANG_NOT_SUPPORTED) {
                        Log.e("TTS", "The Language is not supported!");
                    } else {
                        Log.i("TTS", "Language Supported.");
                    }
                    Log.i("TTS", "Initialization success.");
                } else {
                    Toast.makeText(getApplicationContext(), "TTS Initialization failed!",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

    }

    public AudioManager getAudioManager() {
        return mAudioManager;
    }

    public AudioModeManager getAudioModeManager() {
        return mAudioModeManager;
    }

    public AudioSignalProcessingService getAudioSignalProcessingService() {
        return mAudioSignalProcessingService;
    }

    public AudioMicManager getAudioMicManager() {
        return mAudioMicManager;
    }

    public CpuComManager getCpuManager() {
        return mCpuComManager;
    }

    public Context getContext() {
        return mContext;
    }

    public Context getApplicationContext() {
        return mContext.getApplicationContext();
    }

    public void reinit() {
        bindAllService();
    }

    public TextToSpeech getTts() {
        return mTts;
    }
}
