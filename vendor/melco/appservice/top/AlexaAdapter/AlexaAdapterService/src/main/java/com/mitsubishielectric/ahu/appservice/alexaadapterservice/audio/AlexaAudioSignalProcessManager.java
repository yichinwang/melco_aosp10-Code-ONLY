/**
 * @file        AlexaAudioSignalProcessService.java
 * Class used to handle audio signal processing service events.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.audio;

import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterLog;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.AlexaAdapterServiceLogId;
import com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils.Constants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

/**
 * Class used to handle audio signal processing service events.
 */
public class AlexaAudioSignalProcessManager {

    /**
     * Variable to store the instance of audio signal processing service.
     */
    private static AlexaAudioSignalProcessManager sInstance;

    /**
     * Variable to store the instance of audio signal process service.
     */
    @Nullable
    private AudioSignalProcessingService mSignalProcessingService;

    /**
     * Variable to store the value of signal processing.
     */
    private boolean mIsSignalProcessingStarted = false;

    /**
     * Instance of Handler
     */
    private final Handler mHandler;

    /**
     * Variable to store the instance of LogDog
     */
    private final AlexaAdapterLog mLogUtility;

    /**
     * Variable for keeping audio signal service manager init status
     */
    private boolean mIsInitialized = false;

    /**
     * Variable to store audio signal service manager binder runnable.
     */
    private final Runnable mCheckSignalProcessBinderAction = () -> {
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder signalProcessService = extSrvManager.getService(Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
            setBinder(signalProcessService);
        } else {
            AlexaAdapterLog.getLogInstance().warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioSignalProcessService extSrvManager object is null");
        }
    };

    /**
     * Constructor for the class
     */
    private AlexaAudioSignalProcessManager() {
        mHandler = new Handler(Looper.getMainLooper());
        mLogUtility = AlexaAdapterLog.getLogInstance();
    }

    /**
     * Method to get the static value of audio signal process service.
     * @return instance audio signal process service.
     */
    public static AlexaAudioSignalProcessManager getInstance() {
        if (sInstance == null) {
            sInstance = new AlexaAudioSignalProcessManager();
        }
        return sInstance;
    }

    /**
     * Method to set the binder information for signal process service.
     * @param binder : binder object.
     */
    public void setBinder(IBinder binder) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_SIG_PROCESS_SET_BINDER);
        if (binder == null) {
            mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioSignalProcessService audio signal process manager binder is null");
            if (mHandler != null) {
                mHandler.postDelayed(mCheckSignalProcessBinderAction,
                        Constants.EXTERNAL_SERVICE_BINDER_HANDLER_DELAY);
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "mHandler is null");
            }
        } else {
            mHandler.removeCallbacks(mCheckSignalProcessBinderAction);
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_SIG_PROCESS_SET_BINDER,
                    "AlexaAudioSignalProcessService service binder is not null");
            AudioSignalProcessingService.setBinder(binder);
            mSignalProcessingService = AudioSignalProcessingService.getInstance();
            mIsInitialized = true;
        }
    }

    /**
     * Method for initializing the audio signal service manager.
     */
    public void init() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_SIG_PROCESS_INIT);
        if (!mIsInitialized) {
            ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
            if (extSrvManager != null) {
                IBinder audSignalService = extSrvManager.getService(Const.AUDIO_SIGNAL_PROCESSING_SERVICE);
                setBinder(audSignalService);
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "AlexaAudioSignalProcessService extSrvManager object is null");
            }
        } else {
            mLogUtility.warn(AlexaAdapterServiceLogId.AAS_AUD_SIG_PROCESS_INIT,
                    "AlexaAudioSignalProcessService already initialized...");
        }
    }

    /**
     * Method to start the alexa wake up word.
     */
    public void startSignalProcessing() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_SIG_PROCESS_START);
        if (mSignalProcessingService != null && !mIsSignalProcessingStarted) {
            mSignalProcessingService.setMode(AudioSignalProcessingService.USECASE_ALEXA_VR,
                    AudioSignalProcessingService.SAMPLING_16000);
            mSignalProcessingService.setConfigData(Constants.ALEXA_WUW_VR_CONFIG);
            mSignalProcessingService.start();
            mIsSignalProcessingStarted = true;
            // createAudioBuffer
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioSignalProcessService startSignalProcessing mSignalProcessingService object is null");
        }
    }

    /**
     * Method to start the alexa wake up word.
     */
    public void stopSignalProcessing() {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_SIG_PROCESS_STOP);
        if (mSignalProcessingService != null) {
            mSignalProcessingService.stop();
            mIsSignalProcessingStarted = false;
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioSignalProcessService startSignalProcessing mSignalProcessingService object is null");
        }
    }
}
