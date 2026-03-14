/**
 * @file        AlexaAudioSignalProcessService.java
 * Class used to handle audio mic events.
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
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

/**
 * Class used to handle audio mic events.
 */
public class AlexaAudioMicManager {

    /**
     * Variable to store the instance of audio mic service.
     */
    private static AlexaAudioMicManager sInstance;

    /**
     * Variable to store the instance of audio mic service.
     */
    @Nullable
    private AudioMicManager mAudioMicManager;

    /**
     * Instance of Handler
     */
    private final Handler mMicHandler;

    /**
     * Variable to store the instance of LogDog
     */
    private final AlexaAdapterLog mLogUtility;

    /**
     * Variable for keeping audio mic manager init status
     */
    private boolean mIsInitialized = false;

    /**
     * Variable to store audio mic manager binder runnable.
     */
    private final Runnable mCheckAudioMicBinderAction = () -> {
        ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
        if (extSrvManager != null) {
            IBinder signalProcessService = extSrvManager.getService(Const.AUDIO_MIC_SERVICE);
            setBinder(signalProcessService);
        } else {
            AlexaAdapterLog.getLogInstance().warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioMicManager extSrvManager object is null");
        }
    };

    /**
     * Variable to store the variable of the audio mic listener.
     */
    private AlexaMicEventListener mOnMicEventListener;

    /**
     * Constructor for the class
     */
    private AlexaAudioMicManager() {
        mMicHandler = new Handler(Looper.getMainLooper());
        mLogUtility = AlexaAdapterLog.getLogInstance();
    }

    /**
     * Method to get the static value of audio mic service.
     * @return instance audio mic service.
     */
    public static AlexaAudioMicManager getInstance() {
        if (sInstance == null) {
            sInstance = new AlexaAudioMicManager();
        }
        return sInstance;
    }

    /**
     * Method to set the binder audio mic manager iBinder.
     * @param iBinder : iBinder object.
     */
    public void setBinder(IBinder iBinder) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_MIC_MGR_SET_BINDER);
        if (iBinder == null) {
            mLogUtility.info(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioMicManager audio mic iBinder is null");
            if (mMicHandler != null) {
                mMicHandler.postDelayed(mCheckAudioMicBinderAction,
                        Constants.EXTERNAL_SERVICE_BINDER_HANDLER_DELAY);
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "mHandler is null");
            }
        } else {
            mMicHandler.removeCallbacks(mCheckAudioMicBinderAction);
            mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_MIC_MGR_SET_BINDER,
                    "AlexaAudioMicManager service iBinder is not null");
            AudioMicManager.setBinder(iBinder);
            mAudioMicManager = AudioMicManager.getInstance();
            mIsInitialized = true;
        }
    }

    /**
     * Method for initializing the audio signal service manager.
     */
    public void init(IMicEventListener micEventListener) {
        mOnMicEventListener = new AlexaMicEventListener(micEventListener);
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_MIC_MGR_INIT);
        if (!mIsInitialized) {
            ExtSrvManager extSrvManager = ExtSrvManager.getInstance();
            if (extSrvManager != null) {
                IBinder audioMicService = extSrvManager.getService(Const.AUDIO_MIC_SERVICE);
                setBinder(audioMicService);
            } else {
                mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                        "AlexaAudioMicManager extSrvManager object is null");
            }
        } else {
            mLogUtility.warn(AlexaAdapterServiceLogId.AAS_AUD_MIC_MGR_INIT,
                    "AlexaAudioMicManager already initialized...");
        }
    }

    /**
     * Method to request mic change events.
     * @param source : source event.
     */
    public void requestMic(int source) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_MIC_MGR_REQUEST_MIC, source);
        if (mAudioMicManager != null) {
            mAudioMicManager.requestMic(source, mOnMicEventListener);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioMicManager requestMic");
        }
    }

    /**
     * Method to request mic change events.
     * @param source : source event.
     */
    public void releaseMic(int source) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_MIC_MGR_RELEASE_MIC, source);
        if (mAudioMicManager != null) {
            try {
                mAudioMicManager.releaseMic(source, mOnMicEventListener);
            } catch (IllegalStateException e) {
                //exception
            }
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioMicManager releaseMic");
        }
    }

    /**
     * Method to set transient state events.
     * @param audioSourceId : audioSourceId event.
     */
    public void setTransientState(int audioSourceId) {
        mLogUtility.info(AlexaAdapterServiceLogId.AAS_AUD_MIC_MGR_SET_TRANSIENT_STATE,
                audioSourceId);
        if (mAudioMicManager != null) {
            mAudioMicManager.setTransient(audioSourceId, true);
        } else {
            mLogUtility.warn(AlexaAdapterLog.OBJECT_REFERENCE_IS_NULL,
                    "AlexaAudioMicManager setTransientState");
        }
    }

    /**
     * File used to handle mic change event listener.
     */
    private static class AlexaMicEventListener implements AudioMicManager.OnMicEventListener {

        /**
         * Variable to store the object mic change event listener.
         */
        private final AlexaAudioMicManager.IMicEventListener mImIMicEventListener;

        /**
         * Constructor for the audio mic change event listener.
         * @param micEventListener : mic change event.
         */
        public AlexaMicEventListener(AlexaAudioMicManager.IMicEventListener micEventListener) {
            mImIMicEventListener = micEventListener;
        }

        /**
         * Method to handle mic change events.
         * @param permissionStatus : permission status.
         */
        @Override
        public void onMicEvent(int permissionStatus) {
            mImIMicEventListener.onMicEvent(permissionStatus);
        }

        /**
         * Method to handle mic change events.
         * @param permissionStatus : permission status.
         */
        @Override
        public void onMicEvent(int permissionStatus, int audioSourceId) {
            mImIMicEventListener.onMicEvent(permissionStatus, audioSourceId);
        }
    }

    /**
     * Interface to check the alexa mic change event listener.
     */
    public interface IMicEventListener {
        /**
         * Method to handle mic change events.
         * @param permissionStatus : permission status.
         */
        default void onMicEvent(int permissionStatus) {
            // default method.
        }

        /**
         * Method to handle mic change events.
         * @param permissionStatus : permission status.
         */
        void onMicEvent(int permissionStatus, int audioSourceId);
    }
}
