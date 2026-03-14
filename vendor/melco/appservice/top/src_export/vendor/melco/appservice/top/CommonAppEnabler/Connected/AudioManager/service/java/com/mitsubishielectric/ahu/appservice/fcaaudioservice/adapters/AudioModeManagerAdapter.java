/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters;

import android.annotation.NonNull;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.fca.uconnect.managers.IAudioManager;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcaaudioservice.adapters.MediaServiceAdapter;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.IFcaIAudioCallback;
import com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface.ParcelAudioSettings;
import com.mitsubishielectric.ahu.lib.utillib.adapters.ICaeAdapter;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.AudioSettings;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.Callback;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.OnAudioSettingsChangedListener;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.OnAudioSourceStateListener;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;

import java.util.List;

public final class AudioModeManagerAdapter implements ICaeAdapter<AudioModeManager> {

    private final int AUDIO_SETTINGS_TIME_OUT = 10;

    private AtomicBoolean mAudioSettingsRequestReceived = new AtomicBoolean(false);
    private AudioSettings mAudioSettings = null;
    private CountDownLatch mAudioSettingsCountLatch = new CountDownLatch(1);
    private final ReentrantLock mGetAudioSettingsLock = new ReentrantLock();
    private AudioModeManager mAudioModeManager = null;

    private RemoteCallbackList<IFcaIAudioCallback> mIFcaIAudioCallback =
            new RemoteCallbackList<>();
    private Handler mAidlAudioCallbackEventsHandler = null;

    private final static AudioModeManagerAdapter INSTANCE = new AudioModeManagerAdapter();

    private AudioModeManagerAdapter() {}

    public static AudioModeManagerAdapter getInstance() {
        return INSTANCE;
    }

    public void initializeCallback(RemoteCallbackList<IFcaIAudioCallback> fcaRemoteCbList,
            Handler audioCbEventsHandler) {
        mIFcaIAudioCallback = fcaRemoteCbList;
        mAidlAudioCallbackEventsHandler = audioCbEventsHandler;
    }

    @Override
    public boolean initializeConnection(@NonNull AudioModeManager audioMode) {
        if (isAdapterInitialized()) {
            terminateConnection();
        }
        mAudioModeManager = audioMode;

        // Register a callback to listen for audio manager notifications
        // to change the currently active audio source.
        // mAudioModeManager wraps RemoteException internally.
        mAudioModeManager.registerOnAudioSourceStateListener(
                mOnAudioSourceStateListener);
        mAudioModeManager.registerOnAudioSettingsChangedListener(
                mOnAudioSettingsChangedListener);

        return true;
    }

    @Override
    public boolean terminateConnection() {
        // unregister a callback from the AudioModeManager if it has been
        // registered previously.
        // (and AudioModeManager has been initialized respectively)
        if (isAdapterInitialized()) {
            mAudioModeManager.unregisterOnAudioSourceStateListener(
                    mOnAudioSourceStateListener);
            mAudioModeManager.unregisterOnAudioSettingsChangedListener(
                    mOnAudioSettingsChangedListener);
            mAudioModeManager = null;
        }
        return true;
    }

    @Override
    public boolean isAdapterInitialized() {
        return mAidlAudioCallbackEventsHandler != null && mAudioModeManager != null;
    }

    public ParcelAudioSettings getCurrentAudioSettings() {
        AudioCallback<AudioSettings> audioSettingsCallback = new AudioCallback<>();

        /* ParcelAudioSettings variable initialize with null because there is two cases when
         * null should be returned from getCurrentAudioSettings method:
         * 1) AudioManager waited 10 seconds and does not receive a response from AMM
         * 2) AudioCallback returned error (exception and null value as a result)
         * In these cases mAudioSettings variable stays as null and null is returned
         * from method
         */
        ParcelAudioSettings parcelAudioSettings = null;
        if (!isAdapterInitialized()) {
            return parcelAudioSettings;
        }

        /* Send a request to get AUDIO settings
        *
        * Since the request is asynchronous, we use mAudioSettingsCountLatch and wait
        * for a callback from AudioManagement
        */
        try {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_REQUEST_AUDIO_SETTINGS);

            mAudioSettingsRequestReceived.set(false);
            mGetAudioSettingsLock.lock();

            if (!mAudioSettingsRequestReceived.get()) {
                mAudioModeManager.requestAudioSetting(audioSettingsCallback);

                /*
                * According to the current implementation of AudioModeManager
                * and Android PF Design 6.3.1.7(Audio settings).
                *
                * AudioModeManager sends request to V-CPU for getting current AudioSetting
                * and waits for a response 10 seconds. If it did not get a responce - the next
                * method invocation will make its own request to AMM and will not use old
                * AudioSetting value.
                * Therefore the variable AUDIO_SETTINGS_TIME_OUT is also seted for 10 seconds
                */
                if (!mAudioSettingsCountLatch.await(AUDIO_SETTINGS_TIME_OUT, TimeUnit.SECONDS)) {
                    /* mAudioSettingsRequestReceived is set to false in this case to
                    * ensure that next method invocation will request updated data
                    * from AMM and not use old data
                    */
                    mAudioSettingsRequestReceived.set(false);
                    mAudioSettings = null;
                    MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_AUDIO_TIMEOUT_EXCEEDED);
                }
                mAudioSettingsCountLatch = new CountDownLatch(1);
            }
            /* Set current AUDIO settings for 2ndPartyApp
            * (Equilization, Balance, Fader)
            *
            * The return value of the Audio settings is an object and we need
            * to set the current value of the audio settings for ParcelAudioSettings
            * that is returned to 2ndPartyApp with eq, balance and fader settings
            */
            if (mAudioSettings != null) {
                MLog.i(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_SET_AUDIO_SETTINGS);
                parcelAudioSettings = createParcelAudioSettings();
            } else {
                /* mAudioSettingsRequestReceived is set to false in this case to
                * ensure that next method invocation will request updated data
                * from AMM and not use old data even if callback from AMM is returned
                * just in time with timeout break in mAudioSettingsCountLatch
                */
                mAudioSettingsRequestReceived.set(false);
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                            FcaAudioServiceLog.LOG_ID_AUDIO_SETTINGS_NULL);
            }
        } catch (InterruptedException e) {
            MLog.e(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_INTERRUPTED_EXCEPTION);
            /**
             * We can get here only from a remote AIDL-call context, i.e., from here:
             * getCurrentAudioSettings (FcaAudioService)
             * This means this code is executed in a thread pool the platform maintains
             * inside our process. Therefore, as we do not control the entire call stack of
             * the interrupted thread, we should propagate this exception to the upper level.
             */
            Thread.currentThread().interrupt();
        } finally {
            mGetAudioSettingsLock.unlock();
        }

        return parcelAudioSettings;
    }

    public String getCurrentConnectedAudioSource() {
        // If active source cannot be determined, return null
        String res = null;
        if (!isAdapterInitialized()) {
            return res;
        }

        /* Send a request to get AUDIO sources
        *
        * We get list of AudioSourceStateInfo which have
        * current audio sources
        */
        List<AudioModeManager.AudioSourceStateInfo> sourceInfo =
                mAudioModeManager.getAudioSourceStateInfo();
        String activeSource = determineActiveAudioSource(sourceInfo);

        // check whether a physical media device is connected
        if (MediaServiceAdapter.getInstance().isMediaDeviceConnected(activeSource)) {
            res = activeSource;
        }

        return res;
    }

    private String determineActiveAudioSource(List<AudioModeManager.AudioSourceStateInfo> sourceInfo) {
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_API_CALLED, "determineActiveAudioSource");

        /**
         * Get current active AUDIO sources for 2ndPartyApp
         *
         * The return value of the Audio sources must be active
         * and of type "Entertaiment".
         * After that mapping the audio sources, since we get int values from
         * the AudioModeManager, and for a 2ndPartyApp, the String type is required
         */
        String activeAudioSource = "";
        for (AudioModeManager.AudioSourceStateInfo info: sourceInfo) {
            if (info.audioSourceState == AudioModeManager.AUDIOSOURCE_STATE_PLAY &&
                info.audioSourceType == AudioModeManager.AUDIOSOURCE_TYPE_ENTERTAINMENT) {

                activeAudioSource = mapAudioSource(info.audioSourceId);

                /**
                 * If the processed audio source is valid, consider it as active and
                 * return it without processing the rest of the audio sources.
                 * If the encountered audio source is invalid, continue processing.
                 */
                if (!activeAudioSource.isEmpty()) {
                    break;
                }
            } else {
                MLog.i(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_AUDIO_SOURCE_NOT_ACTIVE_OR_NOT_ENTERTAINMENT);
            }
        }

        return activeAudioSource;
    }

    private String mapAudioSource(int audioSourceId) {
        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_MAPPING_AUDIO_SOURCE, audioSourceId);

        String source = "";

        switch (audioSourceId) {
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_BTA:
                source = IAudioManager.VALUE_AUDIOSOURCE_BT;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_AM:
                source = IAudioManager.VALUE_AUDIOSOURCE_AM;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_SIRIUS:
                source = IAudioManager.VALUE_AUDIOSOURCE_SXM;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_AUX_AUDIO:
                source = IAudioManager.VALUE_AUDIOSOURCE_AUX;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_MTP_2:
                source = IAudioManager.VALUE_AUDIOSOURCE_USB1;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_2:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_IPOD_OUT:
                source = IAudioManager.VALUE_AUDIOSOURCE_IPOD;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA:
                source = IAudioManager.VALUE_AUDIOSOURCE_PROJECTION;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_FM:
            // PTY31 audio sources
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_PTY_ALARM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_RDS_TRAFFIC:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_PTY_ALARM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_RDS_TRAFFIC:
                source = IAudioManager.VALUE_AUDIOSOURCE_FM;
                break;
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_RADIO_DAB:
            // PTY31 audio sources
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ALARM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_ROAD_TRAFFIC_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_TRANSPORT_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_WARNING_AND_SERVICE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_NEWS_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_AREA_WEATHER_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_EVENT_ANNOUNCEMENTS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPECIAL_EVENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_PROGRAM_INFORMATION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_SPORT_REPORT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_OTHER_DAB_FINANCIAL_REPORT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ALARM:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_ROAD_TRAFFIC_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_TRANSPORT_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_WARNING_AND_SERVICE:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_NEWS_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_AREA_WEATHER_FLASH:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_EVENT_ANNOUNCEMENTS:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_SPECIAL_EVENT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_PROGRAM_INFORMATION:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_SPORT_REPORT:
            case AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_TA_SELF_DAB_FINANCIAL_REPORT:
                source = IAudioManager.VALUE_AUDIOSOURCE_DAB;
                break;
            default:
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_AUDIO_SOURCE_NOT_ON_LIST);
        }

        MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_CURRENT_AUDIO_SOURCE, source);

        return source;
    }

    /**
     * Packs an AMM AudioSettings object into Uconnect API Parcel.
     * "null" can be returned if the obtained from AMM object is "null".
     */
    private ParcelAudioSettings createParcelAudioSettings() {
        ParcelAudioSettings res = null;

        if (mAudioSettings != null) {
            res = new ParcelAudioSettings();
            res.setFaderSettings(mAudioSettings.fade);
            res.setBalanceSettings(mAudioSettings.balance);
            res.setLowFreqEQSettings(mAudioSettings.equalizerBass);
            res.setMidFreqEQSettings(mAudioSettings.equalizerMid);
            res.setHighFreqEQSettings(mAudioSettings.equalizerTreble);
        }

        return res;
    }

    private final OnAudioSourceStateListener mOnAudioSourceStateListener =
            new OnAudioSourceStateListener() {
        @Override
        public void onAudioSourceStateChanged(
                final List<AudioModeManager.AudioSourceStateInfo> sourceInfo) {
            mAidlAudioCallbackEventsHandler.post(() -> {
                onAudioSourceStateChangedAsync(sourceInfo);
            });
        }

        private void onAudioSourceStateChangedAsync(
                List<AudioModeManager.AudioSourceStateInfo> sourceInfo) {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_ON_AUDIO_SOURCE_STATE_CHANGED);

            // If active source cannot be determined, return null
            String res = null;

            String activeAudioSource = determineActiveAudioSource(sourceInfo);
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_NOTIFY_AUDIO_SOURCE_CHANGED, activeAudioSource);

            // check whether a physical media device is connected
            if (MediaServiceAdapter.getInstance().isMediaDeviceConnected(activeAudioSource)) {
                res = activeAudioSource;
            }

            for (int i = mIFcaIAudioCallback.beginBroadcast() - 1; i >= 0; i--) {
                try {
                    // Even if we cannot determine activeSource, we notify clients
                    // that the previous value is not valid anymore by returning null
                    mIFcaIAudioCallback.getBroadcastItem(i).onAudioSourceChange(res);
                } catch (RemoteException e) {
                    MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_REMOTE_EXCEPTION);
                }
            }
            mIFcaIAudioCallback.finishBroadcast();
        }
    };

    private final OnAudioSettingsChangedListener mOnAudioSettingsChangedListener =
            new OnAudioSettingsChangedListener() {
        @Override
        public void onAudioSettingsChanged(final AudioSettings audioSettings) {
            mAidlAudioCallbackEventsHandler.post(() -> {
                onAudioSettingsChangedAsync(audioSettings);
            });
        }

        private void onAudioSettingsChangedAsync(AudioSettings audioSettings) {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                FcaAudioServiceLog.LOG_ID_ON_AUDIO_SETTINGS_CHANGED);

            mAudioSettings = audioSettings;
            ParcelAudioSettings res = createParcelAudioSettings();

            for (int i = mIFcaIAudioCallback.beginBroadcast() - 1; i >= 0; i--) {
                try {
                    /**
                     * Even if "null" is received, we notify 2ndPartyApps that
                     * the previous audio settings are not valid anymore.
                     */
                    mIFcaIAudioCallback.getBroadcastItem(i).onAudioSettingsChange(res);
                } catch (RemoteException e) {
                    MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_REMOTE_EXCEPTION);
                }
            }
            mIFcaIAudioCallback.finishBroadcast();
        }
    };

    public class AudioCallback<V> implements Callback<V> {
        @Override
        public void onResponse(Throwable e, V value) {
            MLog.i(FcaAudioServiceLog.FUNC_ID,
                    FcaAudioServiceLog.LOG_ID_AUDIO_CALLBACK_RESPONSE);
            if (e != null) {
                MLog.w(FcaAudioServiceLog.FUNC_ID,
                        FcaAudioServiceLog.LOG_ID_AUDIO_CALLBACK_ERROR,
                        e.getMessage());
                mAudioSettings = null;
            }
            else {
                mAudioSettings = (AudioModeManager.AudioSettings) value;
            }
            mAudioSettingsRequestReceived.set(true);
            mAudioSettingsCountLatch.countDown();
        }
    }
}
