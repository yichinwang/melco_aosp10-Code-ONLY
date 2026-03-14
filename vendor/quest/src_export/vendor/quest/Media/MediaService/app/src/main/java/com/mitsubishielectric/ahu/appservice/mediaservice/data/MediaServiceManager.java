/**
 * @file        MediaServiceManager.java
 * @brief       Media Service manager is common gateway between all
 *              media sources and Media Service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data;

import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.MUTE_OFF;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.MUTE_ON;
import static com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.VOLUME_GROUP_ENTERTAINMENT;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.CONST_FALSE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.CONST_TRUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.DEFAULT_SERIAL_NUMBER;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INDEX_ONE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INDEX_ZERO;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.INVALID_VALUE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.PERSONAL_ACCOUNT_UPDATE_FAILED;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.PopupStatus.HIDE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.PopupStatus.SHOW;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.AA_PROJECTION;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.ALEXA;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.AUX;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.BTA;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.CL_PROJECTION;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.CP_PROJECTION;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.DAB;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.NONE;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.RADIO_AM;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.RADIO_FM;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.SIRIUS_XM;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.USB1;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.SourceType.USB2;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;

import android.app.UiModeManager;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;

import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.alexa.AlexaManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.alexa.IAlexaInterface;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.bluetooth.BtManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.database.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.driverdistraction.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.factory.SourceFactory;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.featureset.FeatureSetManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.ipod.IpodManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.mtp.MtpManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.projection.IProjectionInterface;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.projection.ProjectionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.radio.AmManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.radio.DabManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.radio.FmManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.settings.MediaSettingsManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.usb.UsbManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ExternalInputKeyServiceListener.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaAudioManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCommonData;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConnectionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaCpuComManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaExternalKeyManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaIpcSrvManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaKeySenseManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaPhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaPwrManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaScreenManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaServiceSharedPrefs;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaUtils;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.VehiclePowerServiceListener.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.SeekInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.controller.ControllerList;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaListener;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.MediaInitData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.ShortcutData;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @brief MediaServiceManager class contains the implementations for the different media
 *        functionalities of various sources
 */
public class MediaServiceManager {

    /**
     * Member variable for keeping the instance of MediaServiceManager
     */
    private static final MediaServiceManager MEDIA_SERVICE_MANAGER = new MediaServiceManager();

    /**
     * Constant for startup source change delay action timeout 3s
     */
    private static final int STARTUP_SOURCE_CHANGE_DELAY_ACTION_TIMEOUT = 3000;

    /**
     * Member variable for keeping source switch delay
     */
    private static final int SOURCE_SWITCH_DELAY = 250;

    /**
     * Member variable for keeping source switch delay
     */
    private static final String POWER_SERVICE_HANDLER_THREAD_NAME = "PowerServiceHandlerThread";


    /**
     * Member variable for keeping source switch delay
     */
    private static final String SWITCH_SOURCE_HANDLER_THREAD_NAME = "SwitchSourceHandlerThread";

    /**
     * Member variable for keeping callback listeners
     */
    private final RemoteCallbackList<IMediaListener> mCallbackList = new  RemoteCallbackList<>();

    /**
     * Member variable for keeping the instance of SourceFactory.
     */
    private final SourceFactory mSourceFactory = SourceFactory.getInstance();

    /**
     * Member variable to lock projection source change operation synchronization.
     */
    private final Object mProjectionSourceChangeLock = new Object();

    /**
     * Member variable to lock source change operation synchronization.
     */
    private final Object mSourceChangeLock = new Object();

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the broadcast count
     */
    private int mBroadCastCount;

    /**
     * Member variable for keeping the broadcast connection status
     */
    private boolean mBroadCastConnection;

    /**
     * Member variable for keeping the instance of ISourceBase
     */
    private ISourceBase mSourceManager;

    /**
     * Member variable for keeping the the instance of SourceNotifications
     */
    @Nullable
    private SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of Context
     */
    private Context mContext;

    /**
     * Member variable to hold count of usb1 service connected.
     */
    private int mUsb1ServiceCount = 0;

    /**
     * Member variable for keeping KeySense Entertainment Mute Status.
     */
    private int mKeySenseEntertainmentMuteStatus = Constants.MuteState.OFF;

    /**
     * Member variable to hold count of usb1 service connected.
     */
    private int mUsb2ServiceCount = 0;

    /**
     * Member variable to hold count of initialized services.
     */
    private int mServiceInitCount = 0;

    /**
     * Member variable to hold the boolean value of projection started status.
     */
    private boolean mIsProjectionPlayRequested = false;

    /**
     * Member variable for keeping the instance of Database Manager
     */
    private DatabaseManager mDatabaseManager = DatabaseManager.getDatabaseManager();

    /**
     * Member variable for keeping the instance of Settings Manager
     */
    private MediaSettingsManager mMediaSettingsManager =
            MediaSettingsManager.getMediaSettingsManager();

    /**
     * Member variable for keeping the instance of Vehicle Function Service Manager
     */
    private VehicleFuncServiceManager mVehicleFuncServiceManager =
            VehicleFuncServiceManager.getInstance();

    /**
     * Member variable for keeping the instance of Feature set Manager.
     */
    private FeatureSetManager mFeatureSetManager = FeatureSetManager.getInstance();

    /**
     * Member variable for keeping number of memory insertions for USB
     */
    private int mMemoryCount;

    /**
     * Member variable to keep service ready status.
     */
    private boolean mIsServiceReady = false;

    /**
     * Member variable for keeping the singleton instance of MediaAudioManager
     */
    private MediaAudioManager mMediaAudioManager = MediaAudioManager.getInstance();

    /**
     * Member variable for keeping the singleton instance of PersonalAccountManager
     */
    private PersonalAccountManager mPersonalAccManager = PersonalAccountManager.getInstance();

    /**
     * Member variable for keeping the singleton instance of MediaPhoneServiceManager.
     */
    private MediaPhoneServiceManager mMediaPhoneServiceManager = MediaPhoneServiceManager.getInstance();

    /**
     * Member variable for keeping the the instance of DriverDistractionManager
     */
    private DriverDistractionManager mDriverDistractionManager = DriverDistractionManager.getInstance();

    /**
     * Member variable for keeping the singleton instance of MediaCpuComManager
     */
    private MediaCpuComManager mMediaCpuComManager = MediaCpuComManager.getInstance();

    /**
     * Member variable for keeping the singleton instance of MediaPwrManager
     */
    private MediaPwrManager mMediaPwrManager = MediaPwrManager.getInstance();

    /**
     * Member variable for keeping the singleton instance of MediaConfigManager
     */
    private MediaConfigManager mMediaConfigManager = MediaConfigManager.getInstance();

    /**
     * Member variable for keeping the singleton instance of MediaConnectionManager
     */
    private MediaConnectionManager mMediaConnectionManager = MediaConnectionManager.getInstance();

    /**
     * Member variable for keeping the singleton instance of MediaExternalKeyManager
     */
    private MediaExternalKeyManager mMediaExternalKeyManager = MediaExternalKeyManager.getInstance();

    /**
     * Member variable for keeping the singleton instance of MediaIpcSrvManager
     */
    private MediaIpcSrvManager mMediaIpcSrvManager = MediaIpcSrvManager.getInstance();

    /**
     * Member variable for keeping the singleton instance of MediaServiceSharedPrefs
     */
    private MediaServiceSharedPrefs mMediaServiceSharedPrefs =  MediaServiceSharedPrefs.getInstance();

    /**
     * Member variable for keeping the singleton instance of MediaInfotainmentStateManager
     */
    private MediaInfotainmentStateManager mMediaInfotainmentStateManager
            = MediaInfotainmentStateManager.getInstance();

    /**
     * Member variable for keeping the long press enable status.
     */
    private boolean mIsLongPressEnabled;

    /**
     * Member variable for keeping the source advance index
     */
    private int mCurrentSourceAdvanceIndex = INVALID_VALUE;

    /**
     * Variable to keep the status of last source switch requested on startup
     */
    private boolean mIsStartUpSourceSet = false;

    /**
     * Variable to keep the status of external input key event listener.
     */
    private boolean mIsExternalInputKeyRegistered = false;

    /**
     * Variable to store the current audio mode.
     */
    @Nullable
    private EAudioMode mCurrentAudioMode;

    /**
     * Member variable for keeping the instance of Handler Thread for search.
     */
    private HandlerThread mPowerServiceHandlerThread = new HandlerThread(POWER_SERVICE_HANDLER_THREAD_NAME);

    /**
     * Handler to control application start / Stop.
     */
    private Handler mPowerServiceHandler;

    /**
     * Handler to control application init sources.
     */
    private Handler mInitSourcesHandler = new Handler();

    /**
     * Member variable for keeping the instance of Handler Thread for switch last source.
     */
    private HandlerThread mSwitchSourceHandlerThread = new HandlerThread(SWITCH_SOURCE_HANDLER_THREAD_NAME);

    /**
     * Handler for switching to last active source.
     */
    private Handler mSwitchSourceHandler;

    /**
     * Member variable to keep the object of MediaCommonData
     */
    private MediaCommonData mMediaCommonData = MediaCommonData.getMediaCommonData();

    /**
     * Member variable to keep vehicle power stop/stop status.
     */
    private boolean mIsVehiclePwrReady = false;

    /**
     * Variable to store the last active source type for service initializationn.
     */
    private int mLastSourceOnServiceInit = NONE;

    /**
     * Variable to store the object of MediaKeySenseManager.
     */
    private MediaKeySenseManager mMediaKeySenseManager = MediaKeySenseManager.getKeySenseManagerInstance();

    /**
     *  Member variable for synchronizing the vehicle power service callbacks.
     */
    private final Object mVehiclePowerSyncObject = new Object();

    /**
     * Variable contains reference of UiModeManager.
     */
    private UiModeManager mUiModeManager;

    /**
     * Variable for getting theme mode on dynamic update.
     */
    private int mThemeMode = INVALID_VALUE;

    /**
     * Variable for storing the AMM action.
     */
    private int mSourceAction = INVALID_VALUE;


    /**
     * Runnable  application init sources action.
     */
    private Runnable mInitSourcesAction = new Runnable() {
        @Override
        public void run() {
            //To recover from endless loading state in case of crash in platform.
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SERVICE_IS_LAST_SRC_SET, mIsStartUpSourceSet);
            TraceLog.log(Log.INFO, TAG, "mIsStartUpSourceSet : " + mIsStartUpSourceSet);
            if (!mIsStartUpSourceSet) {
                int lastActiveSource = mLastSourceOnServiceInit;
                String lastActiveServiceType = getLastActiveServiceType();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SERVICE_RCVR_LAST_SRC,
                        "lastActiveSource : " + lastActiveSource
                                + ", lastActiveServiceType :" + lastActiveServiceType);
                TraceLog.log(Log.INFO, TAG, "lastActiveSource : " + lastActiveSource
                        + " lastActiveServiceType : " + lastActiveServiceType);
                mMediaAudioManager.setForceSourceSwitch(true);
                if (getLastAttachedDeviceType(lastActiveSource) == Constants.DeviceType.PROJECTION_WIRED_CL) {
                    handleCarlifeLastmode(lastActiveSource);
                } else {
                    switchToLastActiveSource(lastActiveSource, lastActiveServiceType);
                }
                mIsServiceReady = true;
                if (mSourceNotifications != null) {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_NOTIFY_SERVICE_READY,
                            "mInitSourcesAction");
                    mSourceNotifications.notifyServiceReady(true);
                    sendBroadcastToHmi(null);
                }
            }
            mIsStartUpSourceSet = false;
        }
    };

    /**
     * Member variable for listening call backs from vehicle power service.
     */
    private IVehiclePowerServiceListener mVehiclePowerServiceListener = new IVehiclePowerServiceListener() {
        /**
         * @brief Application start
         * @throws RemoteException : remote exception
         */
        @Override
        public void onAppStart() throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ON_APP_START);
            mMediaPwrManager.setVpsEventStatus(Constants.VehiclePowerStatus.START);
            startApplication();
            TraceLog.exitLog();
        }

        /**
         * @brief Application restart
         * @throws RemoteException : remote exception
         */
        @Override
        public void onAppRestart() throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ON_APP_RESTART);
            mMediaPwrManager.setVpsEventStatus(Constants.VehiclePowerStatus.RESTART);
            startApplication();
            TraceLog.exitLog();
        }

        /**
         * @brief Application stop
         * @throws RemoteException : remote exception
         */
        @Override
        public void onAppStop() throws RemoteException {
            TraceLog.entryLog();
            synchronized (mVehiclePowerSyncObject) {
                if (mIsServiceReady) {
                    mMediaServiceSharedPrefs.setSharedPrefInt(Constants.SharedPrefKeys.PREF_KEY_LAST_AUX_CONNECT_STATUS,
                            getDeviceConnectionStatus(Constants.ServiceType.AUX));
                    mMediaServiceSharedPrefs.setSharedPrefInt(
                            Constants.SharedPrefKeys.PREF_KEY_LAST_USB1_CONNECT_STATUS, getConnectionStatus(USB1));
                    mMediaServiceSharedPrefs.setSharedPrefInt(
                            Constants.SharedPrefKeys.PREF_KEY_LAST_USB2_CONNECT_STATUS, getConnectionStatus(USB2));
                    mMediaServiceSharedPrefs.setSharedPrefString(Constants.SharedPrefKeys.PREF_KEY_LAST_USB1_SER_NUM,
                            getConnectedDeviceName(USB1));
                    mMediaServiceSharedPrefs.setSharedPrefString(Constants.SharedPrefKeys.PREF_KEY_LAST_USB2_SER_NUM,
                            getConnectedDeviceName(USB2));
                }
                mIsServiceReady = false;
                mIsVehiclePwrReady = false;
                mMediaAudioManager.setForceSourceSwitch(false);
                TraceLog.log(Log.INFO, TAG, "onAppStop" + mIsServiceReady);
                mLogUtility.info(MediaServiceLogIds
                        .MEDIA_SRV_MGR_ON_APP_STOP_IS_MEDIA_SRV_READY, mIsServiceReady);
                try {
                    mSourceFactory.forceStopServices();
                    unRegisterElements();
                } finally {
                    mMediaPwrManager.stopProcessingComplete();
                    if (mPowerServiceHandler != null) {
                        mPowerServiceHandler.removeCallbacksAndMessages(null);
                    }
                    TraceLog.log(Log.INFO, TAG, "Quiting mPowerServiceHandlerThread!");

                    mPowerServiceHandler = null;
                    mPowerServiceHandlerThread.quit();
                    mPowerServiceHandlerThread.interrupt();
                    mPowerServiceHandlerThread = null;

                    if (mSwitchSourceHandler != null) {
                        mSwitchSourceHandler.removeCallbacksAndMessages(null);
                        mSwitchSourceHandler = null;
                    }
                    if (mSwitchSourceHandlerThread != null) {
                        mSwitchSourceHandlerThread.quit();
                        mSwitchSourceHandlerThread.interrupt();
                        mSwitchSourceHandlerThread = null;
                    }
                    TraceLog.log(Log.INFO, TAG, "Quiting mSwitchSourceHandlerThread!");
                    MediaScreenManager.getInstance().stop();
                }
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ON_APP_STOP_EXIT);
            }

            TraceLog.exitLog();
        }

        /**
         * @brief Application resume
         * @throws RemoteException : remote exception
         */
        @Override
        public void onAppResume() throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ON_APP_RESUME);
            mMediaPwrManager.setVpsEventStatus(Constants.VehiclePowerStatus.RESUME);
            startApplication();
            TraceLog.exitLog();
        }

        /**
         * Method to unregister event listeners.
         */
        private void unRegisterElements() {
            TraceLog.entryLog();
            mStartUpSourceChangeHandler.removeCallbacks(mStartUpSourceChangeAction);
            mStartUpSourceChangeHandler.removeCallbacksAndMessages(null);
            mInitSourcesHandler.removeCallbacks(mInitSourcesAction);
            mInitSourcesHandler.removeCallbacksAndMessages(null);
            mMediaPhoneServiceManager.unBindPhoneService();
            mMediaSettingsManager.unregisterElementsOnStop();
            mMediaKeySenseManager.unRegisterListeners();
            mMediaExternalKeyManager.unregisterTuneScrollKeyListener();
            mMediaExternalKeyManager.unregisterSeekUpDownKeyListener();
            mMediaExternalKeyManager.unregisterModeAdvanceKeyListener();
            if (mMediaConfigManager != null && mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                mMediaExternalKeyManager.unRegisterLeftRightKeyListener();
                mMediaExternalKeyManager.unregisterOkKeyListener();
            }
            mPersonalAccManager.unRegisterPaCallbacks();
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable for listening call backs from AMM.
     */
    private MediaAudioManager.IAudioFocusChangeListener mAudioFocusChangeListener
            = new MediaAudioManager.IAudioFocusChangeListener() {
                /**
                 * @brief Call back event to handle audio focus change
                 * @param audioSourceIdReceived : received audio source Id
                 * @param action : action
                 * @param activeEntertainment : active entertainment source
                 * @param reason : active entertainment source
                 */
                @Override
                public void onAudioFocusChange(int audioSourceIdReceived, int action,
                                               int activeEntertainment, int reason) {
                    TraceLog.entryLog();
                    mStartUpSourceChangeHandler.removeCallbacks(mStartUpSourceChangeAction);
                    mStartUpSourceChangeHandler.removeCallbacksAndMessages(null);
                    String serviceType = mMediaAudioManager.convertToService(audioSourceIdReceived);
                    mSourceAction = action;
                    TraceLog.log(Log.INFO, TAG, "serviceType" + serviceType);
                    TraceLog.log(Log.INFO, TAG, "action" + action);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_AUDIO_FOCUS_SRV_TYPE_AND_ACTN,
                            "serviceType :" + serviceType + ", action :" + action + ", reason :" + reason);
                    if (!TextUtils.equals(serviceType, Constants.ServiceType.INVALID)) {
                        ISourceBase sourceManager = mSourceFactory.getSourceManager(serviceType);
                        TraceLog.log(Log.INFO, TAG, "onAudioFocusChange: sourceManager "
                                + sourceManager);
                        int sourceType = convertServiceTypeToSourceType(serviceType);
                        if (sourceManager != null) {
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_AUDIO_FOCUS_SRC_MNGR,
                                    sourceManager.getCurrentSource());
                            switch (action) {
                                case AudioModeManager.ACTION_START:
                                    if (mSourceManager != null) {
                                        if (mSourceManager instanceof FmManager
                                                || mSourceManager instanceof AmManager
                                                || mSourceManager instanceof DabManager) {
                                            mSourceManager.stop(reason);
                                        } else {
                                            mSourceManager.stop();
                                        }
                                    } else {
                                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                                "onAudioFocusChange ACTION_START mSourceManager");
                                    }
                                    mMediaAudioManager.setForceSourceSwitch(false);
                                    registerExternalInputKeyServiceListener(sourceType);
                                    mSourceManager = sourceManager;
                                    mSourceManager.start(mSourceNotifications);
                                    mSourceManager.play();
                                    setLastSource(sourceType, serviceType);
                                    mMediaSettingsManager.notifySourceChange(sourceType);
                                    break;
                                case AudioModeManager.ACTION_STOP:
                                    unregisterExternalInputKeyServiceListener();
                                    if (sourceManager instanceof FmManager
                                            || sourceManager instanceof AmManager
                                            || sourceManager instanceof DabManager) {
                                        sourceManager.stop(reason);
                                    } else {
                                        sourceManager.stop();
                                    }
                                    //Reset last pause state during source change
                                    setLastPauseState(sourceType, Constants.UserPauseState.OFF);
                                    break;
                                case AudioModeManager.ACTION_PAUSE:
                                    if (!isMediaSource(sourceType)
                                        || ((getLastUserPauseState(sourceType) == Constants.UserPauseState.OFF
                                            && mMediaSettingsManager.getMuteState() == AudioModeManager.MUTE_OFF)
                                            && !isSiriActivatedForSource(sourceManager))) {
                                        sourceManager.pause();
                                    }
                                    break;
                                case AudioModeManager.ACTION_RESUME:
                                    if (!isMediaSource(sourceType)
                                        || ((getLastUserPauseState(sourceType) == Constants.UserPauseState.OFF
                                            && mMediaSettingsManager.getMuteState() == AudioModeManager.MUTE_OFF)
                                            && !isSiriActivatedForSource(sourceManager))) {
                                        if (!(sourceManager instanceof UsbManager)
                                                || ((UsbManager) sourceManager).isResumePlaybackSupported()) {
                                            sourceManager.play();
                                        }
                                    }
                                    sourceManager.resume();
                                    break;
                                case AudioModeManager.ACTION_WAIT:
                                    mSourceManager = sourceManager;
                                    setLastSource(sourceType, serviceType);
                                    break;
                                default:
                                    mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_AUDIO_FOCUS_NOT_HANDLED);
                                    break;
                            }
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "MediaServiceManager onAudioFocusChange mSourceManager");
                        }
                    } else {
                        mLogUtility.warn(MediaServiceLogIds
                                .MEDIA_SRV_MGR_AUDIO_FOCUS_SRC_NOT_HANDLED);
                    }
                    TraceLog.exitLog();
                }

                /**
                 * @brief Method to check siri started change in media.
                 * @param sourceManager : source manager.
                 * @return true if siri session is activated connected.
                 */
                private boolean isSiriActivatedForSource(ISourceBase sourceManager) {
                    TraceLog.entryLog();
                    boolean isSiriActivatedForSource = Constants.CONST_FALSE;
                    if (sourceManager instanceof BtManager) {
                        isSiriActivatedForSource = ((BtManager) sourceManager).isSiriActivatedForSource();
                    } else if (sourceManager instanceof IpodManager) {
                        isSiriActivatedForSource = ((IpodManager) sourceManager).isSiriActivatedForSource();
                    } else {
                        TraceLog.log(Log.WARN, TAG, "MediaServiceManager isSiriActivatedForSource event not handled");
                    }
                    TraceLog.exitLog();
                    return isSiriActivatedForSource;
                }

                /**
                 * @brief Call event to handle audio source focus change.
                 * @param action : action
                 */
                @Override
                public void onProjectionAudioFocusChange(int action, int activeEntertainment) {
                    TraceLog.entryLog();
                    handleProjectionSourceChange(action, activeEntertainment);
                    TraceLog.exitLog();
                }

                /**
                 * @brief Call event to handle call activation.
                 * @param isCallActive : boolean to check call connection.
                 */
                @Override
                public void onPhoneCallActive(boolean isCallActive) {
                    TraceLog.entryLog();
                    if (mSourceManager != null) {
                        if (mSourceManager.getCurrentSource() == BTA && !isCallActive) {
                            mSourceManager.cancelSeek();
                        }
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "mSourceManager is null ");
                    }

                    TraceLog.exitLog();
                }

                /**
                 * @brief Call event to handle audio source focus change for Alexa
                 * @param action : action
                 * @param activeEntertainment : active entertainment source
                 */
                @Override
                public void onAlexaAudioFocusChange(int action, int activeEntertainment) {
                    TraceLog.entryLog();
                    handleAlexaSourceChange(action, activeEntertainment);
                    TraceLog.exitLog();
                }
            };

    /**
     * Handler variable to handle startup source change
     */
    private Handler mStartUpSourceChangeHandler = new Handler();

    /**
     * Runnable action for handling startup source change
     */
    private Runnable mStartUpSourceChangeAction  = () -> {
        TraceLog.entryLog();
        if (mMediaAudioManager != null && mSourceManager != null && mAudioFocusChangeListener != null) {
            mMediaAudioManager.requestLastAudio((throwable, lastAudioSource) -> {
                TraceLog.log(Log.INFO, TAG, "lastAudioSource = " + lastAudioSource);
                String requestedServiceType = convertSourceTypeToServiceType(mSourceManager.getCurrentSource());
                TraceLog.log(Log.INFO, TAG, "requestedServiceType = " + requestedServiceType);
                int requestedAudioSource = mMediaAudioManager.convertToAudioSourceId(requestedServiceType);
                TraceLog.log(Log.INFO, TAG, "requestedAudioSource = " + requestedAudioSource);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_LAST_AMM_AUD_SRC_ID,
                        new Integer[]{lastAudioSource, requestedAudioSource});
                if (requestedAudioSource == lastAudioSource) {
                    int action = AudioModeManager.ACTION_START;
                    if (isProjection(requestedServiceType)) {
                        action = AudioModeManager.ACTION_STOP;
                    }
                    mAudioFocusChangeListener.onAudioFocusChange(requestedAudioSource,
                            action, requestedAudioSource, AudioModeManager.REASON_SOURCE_CHANGE);
                }
            });
        }
        TraceLog.exitLog();
    };

    /**
     * Member variable to handle the service connected call back.
     */
    private IServiceConnection mServiceConnection = new IServiceConnection() {

        /**
         * @brief Callback method to handle service initialization.
         * @param serviceType : int
         */
        @Override
        public void onServiceInitialized(String serviceType) {
            TraceLog.entryLog();
            synchronized (this) {
                if (!mIsVehiclePwrReady) {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ON_SERVICE_INITIALIZE_VEHICLE_STOP_STATUS);
                    return;
                }
                TraceLog.log(Log.INFO, TAG, "Service initialization success serviceType: "
                        + serviceType);
                final int lastSourceId = mLastSourceOnServiceInit;
                TraceLog.log(Log.INFO, TAG, "last source = " + lastSourceId);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_INITIALIZE_SUCCESS,
                        "serviceType : " + serviceType + ", lastSourceId : " + lastSourceId);
                final String lastValidServiceType = getLastValidServiceType(serviceType, lastSourceId);
                if (!TextUtils.equals(lastValidServiceType, Constants.ServiceType.INVALID)) {
                    int sourceType = convertServiceTypeToSourceType(lastValidServiceType);
                    if (lastSourceId == sourceType) {
                        //Last mode implementation- start
                        mMediaAudioManager.setForceSourceSwitch(true);
                        if (!mIsStartUpSourceSet) {
                            mIsStartUpSourceSet = true;
                            synchronized (mSourceChangeLock) {
                                if (getLastAttachedDeviceType(lastSourceId) == Constants.DeviceType.PROJECTION_WIRED_CL) {
                                    handleCarlifeLastmode(lastSourceId);
                                } else {
                                    switchToLastActiveSource(lastSourceId, lastValidServiceType);
                                }
                                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ON_SRV_INIT_LAST_SRC_SET,
                                        serviceType);
                                mIsServiceReady = true;
                                if (mSourceNotifications != null) {
                                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_NOTIFY_SERVICE_READY,
                                            "onServiceInitialized");
                                    mSourceNotifications.notifyServiceReady(true);
                                    sendBroadcastToHmi(null);
                                }
                            }
                        } else {
                            TraceLog.log(Log.INFO, TAG, "lastSource already set!!!");
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ON_SRV_INIT_LAST_SRC_SET_ALREADY,
                                    serviceType);
                        }
                        //Last mode implementation- end
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Not last played source: sourceType: "
                                + sourceType);
                        mLogUtility.info(MediaServiceLogIds
                                .MEDIA_SRV_MGR_INITIALIZE_SUCCESS_NOT_LAST_PLYD_SRC, sourceType);
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG,
                            "last source not matching with connected service");
                    mLogUtility.info(MediaServiceLogIds
                            .MEDIA_SRV_MGR_INITIALIZE_SUCCESS_NOT_LAST_PLYD_SRC_NOT_MATCHNG);
                }
                mServiceInitCount++;
                TraceLog.log(Log.INFO, TAG, "mServiceInitCount : " + mServiceInitCount);
                mLogUtility.info(MediaServiceLogIds
                        .MEDIA_SRV_MGR_INITIALIZE_SUCCESS_SRV_INIT_COUNT, mServiceInitCount);
                if (mServiceInitCount == mSourceFactory.getSupportServiceCount()) {
                    TraceLog.log(Log.INFO, TAG, "All services initialized");
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SERVICE_INIT_COMPLETE);
                } else if (mServiceInitCount > mSourceFactory.getSupportServiceCount()) {
                    TraceLog.log(Log.INFO, TAG, "Service restart handled for serviceType : "
                            + serviceType);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SERVICE_RESTARTED, serviceType);
                } else {
                    TraceLog.log(Log.WARN, TAG, "All services not initialized");
                }
                TraceLog.exitLog();
            }
        }

        /**
         * @brief Callback method to handle service destroy.
         * @param serviceType : int
         */
        @Override
        public void onServiceDeinitialized(String serviceType) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "Service destroyed serviceType: " + serviceType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DE_INITIALIZED, serviceType);
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable to handle the DD control state change call back.
     */
    private DriverDistractionManager.IDdListener mDdListener = new DriverDistractionManager.IDdListener() {
        /**
         * @brief Driver Distraction restriction state changed
         * @param judgementType : judgement Type
         * @param restrictionState : State of Driver Distraction restricted/ non restricted
         */
        @Override
        public void notifyERestrictionStateChanged(int judgementType, int restrictionState) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "judgementType : " + judgementType);
            TraceLog.log(Log.INFO, TAG, "restrictionState : " + restrictionState);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DD_HANDLER,
                    new Integer[]{judgementType, restrictionState});
            if (mSourceNotifications != null) {
                mSourceNotifications.notifyERestrictionStateChanged(judgementType, restrictionState);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable to handle the keysense changes.
     */
    private MediaKeySenseManager.IKsListener mKsListener = new MediaKeySenseManager.IKsListener() {

        /**
         * @brief Notify that the KeySense Entertainmen tMute status have changed.
         * @param muteStatus : keysense mute status
         */
        @Override
        public void notifyKeySenseEntertainmentMuteStatus(int muteStatus, boolean isSbrNotified) {
            TraceLog.entryLog();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MNGR_KEY_SENSE_MSG,
                    "From PF SbrNotified:" + isSbrNotified + "Received MuteStatus:" + muteStatus);
            int popupStatus = SHOW;
            if (!isSbrNotified) {
                popupStatus = HIDE;
            }
            notifyKeySenseMuteStatus(muteStatus, popupStatus);
            TraceLog.exitLog();
        }

        /**
         * @brief Notify the KeySense Volume Limit Status.
         * @param volumeLimitStatus : volume limit status
         * @param volumeLimitLevel : volume level value
         */
        @Override
        public void notifyKeySenseVolumeLimitStatus(int volumeLimitStatus, int volumeLimitLevel) {
            TraceLog.entryLog();
            if (mSourceNotifications != null && isVehicleModelRu()) {
                mSourceNotifications.notifyKeySenseVolumeLimitStatus(volumeLimitStatus, volumeLimitLevel);
                if (volumeLimitStatus == Constants.KeySenseVolumeLimit.LIMIT) {
                    mMediaSettingsManager.setLastEntertainmentVolumeValue(volumeLimitLevel);
                }
                if (mKeySenseEntertainmentMuteStatus == Constants.MuteState.ON) {
                    notifyKeySenseMuteStatus(Constants.MuteState.ON, SHOW);
                }
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Listener class for notifying aidl broadcast from external input key service.
     *        This will notify hmi registered notification.
     */
    private IExternalInputKeyServiceListener mExternalInputKeyServiceListener =
            new IExternalInputKeyServiceListener() {

        /**
         * @brief Listener method for getting external input key press notifications.
         * @param key      : Pressed key name.
         * @param value    : Pressed key action.
         * @param priority : pressed key priority.
         * @throws RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onKeyEvent(int key, int value, int priority) throws RemoteException {
            TraceLog.entryLog();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ON_KEY_CB_KEY_VALUE_PRIORITY,
                    new Integer[]{key, value, priority});
            boolean isPhoneCallActive = mMediaAudioManager.isPhoneCallActive();
            boolean isECallStarted = shouldBlockActionOnECall();
            if (!isMediaServiceReady()
                    || mCurrentAudioMode == EAudioMode.Off
                    || isPhoneCallActive
                    || isECallStarted) {
                String message = "onKeyCB cancelled isMediaServiceReady : " + isMediaServiceReady()
                        + " audioMode : " + mCurrentAudioMode + " isPhoneCallActive :" + isPhoneCallActive
                        + "isECallStarted" + isECallStarted;
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_ON_KEY_CB_CANCELLED, message);
                return;
            }
            TraceLog.log(Log.INFO, TAG, "onKeyCB key : " + key);
            TraceLog.log(Log.INFO, TAG, "onKeyCB value : " + value);
            TraceLog.log(Log.INFO, TAG, "onKeyCB priority : " + priority);
            if (!isKeySenseEntertainmentMuted()) {
                switch (key) {
                    case EKey.SEEK_UP:
                    case EKey.RIGHT:
                        handleSeekUpKey(value, priority);
                        break;
                    case EKey.SEEK_DOWN:
                    case EKey.LEFT:
                        handleSeekDownKey(value, priority);
                        break;
                    case EKey.TUNE_SCROLL:
                        handleTuneScrollKey(value, priority);
                        break;
                    case EKey.MODE_ADVANCE:
                        handleModeAdvanceKey(value, priority);
                        break;
                    case EKey.OK:
                        handleOkKey(value);
                        break;
                    default:
                        mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_ON_KEY_CB_EXT_INPUT_KEY_NOT_HANDLED);
                        break;
                }
            } else {
                //show seatbelt popup
                notifyKeySenseMuteStatus(Constants.MuteState.ON, SHOW);
            }

            TraceLog.exitLog();
        }

        /**
         * @brief Listener method for getting external input long key press notifications.
         * @param key : Pressed key name.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onKeyLongPressEvent(int key) throws RemoteException {
            TraceLog.log(Log.INFO, Constants.TAG, "onKeyLongPressEvent not handled");
        }
    };

    /**
     *  Member variable to handle the ISM service call back.
     */
    private MediaInfotainmentStateManager.IMediaInfotainmentStateListener mMediaInfotainmentStateListener =
            new MediaInfotainmentStateManager.IMediaInfotainmentStateListener() {

        /**
         * Function which will be invoked when service is connected
         */
        @Override
        public void notifyServiceConnected() {
            TraceLog.entryLog();
            if (mIsVehiclePwrReady) {
                mPersonalAccManager.init(mContext, mPersonalAccListener);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Audio mode changes callback
         * @param eAudioMode : audio mode
         */
        @Override
        public void onAudioModeChange(EAudioMode eAudioMode) {
            TraceLog.entryLog();
            mCurrentAudioMode = eAudioMode;
            TraceLog.log(Log.INFO, TAG, "eAudioMode : " + eAudioMode);
            SourceFactory sourceFactory = SourceFactory.getInstance();
            sourceFactory.onAudioModeChange(eAudioMode);
            TraceLog.exitLog();
        }

        /**
         * @brief System state change callback
         * @param eSystemState : system state
         */
        @Override
        public void onSystemStateChange(ESystemState eSystemState) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "eSystemState : " + eSystemState);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ON_SYSTM_STATE_CHANGE, eSystemState.name());
            SourceFactory sourceFactory = SourceFactory.getInstance();
            sourceFactory.onSystemStateChange(eSystemState);
            TraceLog.exitLog();
        }

        /**
         * @brief EIS state change callback
         * @param eisState : EIS state
         */
        @Override
        public void onEisStateChange(EISState eisState) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "eisState : " + eisState);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ON_EIS_STATE_CHANGE, eisState.name());
            SourceFactory sourceFactory = SourceFactory.getInstance();
            sourceFactory.onEisStateChange(eisState);
            int state = Constants.EisState.EIS_STATE_INVALID;
            if (eisState == EISState.CameraRear) {
                state = Constants.EisState.EIS_STATE_CAMERA_REAR;
            } else {
                TraceLog.log(Log.WARN, TAG, "This is not camera eisState : " + state);
            }
            TraceLog.log(Log.INFO, TAG, "eisState notifyCameraStatus : " + state);
            if (mSourceNotifications != null && state != Constants.EisState.EIS_STATE_INVALID) {
                mSourceNotifications.notifyCameraStatus(state);
            }
            TraceLog.exitLog();
        }
    };

    /**
     *  Member variable to handle the IPC service call back.
     */
    private MediaIpcSrvManager.IMediaIpcServiceListener mMediaIpcServiceListener =
            new MediaIpcSrvManager.IMediaIpcServiceListener() {
        /**
         * @brief Function which will be invoked when service is connected
         */
        @Override
        public void notifyServiceConnected() {
            TraceLog.entryLog();
            if (mIsVehiclePwrReady) {
                mMediaInfotainmentStateManager.init(mContext, mMediaInfotainmentStateListener);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable to handle the Vehicle Function service call back.
     */
    private VehicleFuncServiceManager.IVehicleFuncListener mVehicleFuncListener =
            new VehicleFuncServiceManager.IVehicleFuncListener() {
        /**
         * @brief Function which will be invoked when service is connected
         */
        @Override
        public void notifyServiceConnected() {
            TraceLog.entryLog();
            if (mIsVehiclePwrReady) {
                mMediaIpcSrvManager.init(mContext, mMediaIpcServiceListener);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable to handle the Featureset service call back.
     */
    private FeatureSetManager.IFeatureSetServiceListener mFeatureSetServiceListener =
            new FeatureSetManager.IFeatureSetServiceListener() {
        /**
         * @brief Function which will be invoked when service is connected
         */
        @Override
        public void notifyServiceConnected() {
            TraceLog.entryLog();
            if (mIsVehiclePwrReady) {
                mMediaConfigManager.init();
                mVehicleFuncServiceManager.init(mContext, mVehicleFuncListener);
                VehicleConfig vehicleConfig = getVehicleConfiguration();
                if (vehicleConfig != null
                        && vehicleConfig.getVehicleModel().equals(Constants.VehicleModelString.RU)) {
                    mMediaKeySenseManager.init(mKsListener);
                }
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Member variable to handle the Personal account state change call back.
     */
    private PersonalAccountManager.IPersonalAccListener mPersonalAccListener =
            new PersonalAccountManager.IPersonalAccListener() {
        /**
         * @brief Function which will be invoked when there is a account switched
         * @param updateStatus : Variable to indicate the status of update.
         */
        @Override
        public void notifyPersonalAccountChange(int updateStatus) {
            TraceLog.entryLog();
            if (!isMediaServiceReady()) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_NOTIFY_PA_CHNG_MEDIA_SRV_NOT_READY);
                return;
            }
            if (updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED
                    || updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_RESET) {
                mPersonalAccManager.updateSourcesAndFavoritesBasedOnProxy();
                mPersonalAccManager.updateSourcesAndFavoritesBasedOnDabPresence();
                mPersonalAccManager.updateSourcesAndFavoritesBasedOnAlexaPresence();
                mLastSourceOnServiceInit = mPersonalAccManager.getLastSource();
                //Switch to last source of new profile
                switchSourceOnProfileChange();
                if (updateStatus == PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_RESET) {
                    mPersonalAccManager.resetToDefault();
                }
                mPersonalAccManager.initSettings();
                mPersonalAccManager.initProfileCache();
                mMediaSettingsManager.initAudioSettings();
                mSourceNotifications.notifyPersonalAccountChange(updateStatus);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Function which will be invoked when account loaded callback is received
         */
        @Override
        public void notifyAccountLoaded() {
            TraceLog.entryLog();
            mMediaSettingsManager.init(mContext);
            if (mIsVehiclePwrReady) {
                initServices();
            } else {
                TraceLog.log(Log.WARN, TAG, "notifyAccountLoaded : Vehicle power stop status!!!");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Function which will be invoked when service is connected
         */
        @Override
        public void notifyServiceConnected() {
            TraceLog.entryLog();
            if (mIsVehiclePwrReady) {
                mMediaPwrManager.notifyStartComplete();
            }
            TraceLog.exitLog();
        }
    };


    /**
     * @brief Private constructor to make class singleton
     */
    private MediaServiceManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID);
    }

    /**
     * @brief Method to return object for singleton class
     * @return MediaServiceManager : MediaServiceManager object
     */
    public static MediaServiceManager getMediaServiceManager() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return MEDIA_SERVICE_MANAGER;
    }

    /**
     * @brief Method for getting media service ready status
     * @return boolean: service ready status
     */
    public boolean isMediaServiceReady() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIsServiceReady;
    }

    /**
     * @brief This method does initialisation logic for {@link MediaServiceManager}
     * @param context : application context
     */
    public void init(Context context) {
        TraceLog.entryLog();
        mContext = context;
        mSourceNotifications = new SourceNotifications();
        int currentProfileId = getCurrentProfile();
        mMediaServiceSharedPrefs.init(mContext);
        mDatabaseManager.initDb(mContext, currentProfileId);
        mMediaAudioManager.init(mContext, mAudioFocusChangeListener);
        mDriverDistractionManager.init(mDdListener);
        mMediaCpuComManager.init();
        mMediaExternalKeyManager.init(mExternalInputKeyServiceListener);
        mMediaPwrManager.init(mVehiclePowerServiceListener);
        mMediaPwrManager.subscribe();
        TraceLog.log(Log.INFO, TAG, "mProjectionManager created");
        MediaScreenManager.getInstance().init(mContext);
        mMediaConnectionManager.init();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_INIT_PROJ_MGR_CREATD);
        mThemeMode = getThemeMode();
        mMediaCommonData.setThemeModeValue(mThemeMode);
        TraceLog.exitLog();
    }

    /**
     * @brief Register the client objects to notify events from player
     * @param hmiAidlObj : HMI AIDL object
     */
    public void registerAsyncCallBack(IMediaListener hmiAidlObj) {
        TraceLog.entryLog();
        mCallbackList.register(hmiAidlObj);
        TraceLog.exitLog();
    }

    /**
     * @brief Unregister the registered client objects to notify events from player
     * @param hmiAidlObj : HMI AIDL object
     */
    public void unRegisterAsyncCallBack(IMediaListener hmiAidlObj) {
        TraceLog.entryLog();
        if (hmiAidlObj != null) {
            mCallbackList.unregister(hmiAidlObj);
            TraceLog.log(Log.INFO, TAG, "AIDL param is not null");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_UNREG_CLBK_AIDL_PARAM_NOT_NULL);
        } else {
            mCallbackList.kill();
            TraceLog.log(Log.INFO, TAG, "AIDL param is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaServiceManager unRegisterAsyncCallBack hmiAidlObj");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is for switching current source to other,
     *        like RADIO_FM, USB1, BTA, AUX, SIRIUS_XM.
     * @param newSource : Required source
     */
    public void switchSource(int newSource) {
        TraceLog.entryLog();
        synchronized (this) {
            TraceLog.log(Log.INFO, TAG, "switchSource : " + newSource);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SWITCH_SRC, newSource);
            String serviceType = convertSourceTypeToServiceType(newSource);
            if (isProjection(serviceType)) {
                requestProjectionSourceChangeStart(serviceType, Constants.CONST_FALSE);
            } else if (serviceType.equals(Constants.ServiceType.ALEXA)) {
                requestAlexaSourceChangeStart(serviceType, Constants.CONST_FALSE);
            } else {
                mMediaAudioManager.switchAudioFocus(serviceType);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to get current source,
     *        like RADIO_FM, USB1, BTA, AUX, SIRIUS_XM.
     * @return int : current source ID
     */
    public int getCurrentSource() {
        TraceLog.entryLog();
        int currentSource = Constants.SourceType.RADIO_FM;
        if (mSourceManager != null) {
            currentSource = mSourceManager.getCurrentSource();
        }
        TraceLog.log(Log.INFO, TAG, "currentSource : " + currentSource);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_GET_CRNT_SRC, currentSource);
        TraceLog.exitLog();
        return currentSource;
    }

    /**
     * @brief Function to get current play status
     * @return boolean : Current play status
     */
    public boolean getPlayStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceManager.getPlayStatus();
    }

    /**
     * @brief Function to get bt browse list completion status.
     * @return boolean : browse list completion status
     */
    public boolean getBtBrowseListCompletionStatus() {
        return mSourceManager.getBtBrowseListCompletionStatus();
    }

    /**
     * @brief Function to skip current song to next or previous.
     * @param direction : skip direction
     * @param skipCount : skip count
     */
    public void skip(int direction, int skipCount) {
        TraceLog.entryLog();
        if (shouldBlockActionOnECall()) {
            String message = "MediaServiceManager skip action blocked E-Call";
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_E_CALL_ACTION_PERFORMED, message);
            return;
        }
        mSourceManager.skip(direction, skipCount);
        setLastPauseState(getCurrentSource(), Constants.UserPauseState.OFF);
        unlockVolumeChangeOnPlay();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to jump current position to required position.
     * @param seekTime : Required seek time
     */
    public void jumpToPosition(int seekTime) {
        TraceLog.entryLog();
        if (shouldBlockActionOnECall()) {
            if (mSourceManager instanceof UsbManager) {
                ((UsbManager) mSourceManager).notifyLastSeekProgress();
            } else if (mSourceManager instanceof MtpManager) {
                ((MtpManager) mSourceManager).notifyLastSeekProgress();
            } else {
                TraceLog.log(Log.WARN, TAG, "jumpToPosition: manager not handled");
            }
            String message = "MediaServiceManager jumpToPosition action blocked E-Call";
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_E_CALL_ACTION_PERFORMED, message);
            return;
        }
        TraceLog.log(Log.INFO, TAG, "jumpToPosition: " + seekTime);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_JUMP_TO_POSITN, seekTime);
        mSourceManager.jumpToPosition(seekTime);
        setLastPauseState(getCurrentSource(), Constants.UserPauseState.OFF);
        unlockVolumeChangeOnPlay();
        TraceLog.exitLog();
    }

    /**
     * @brief This function is called when a device is attached
     * @param deviceConnectionInfo : deviceConnectionInfo object
     */
    public void deviceAttached(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        if (deviceConnectionInfo != null) {
            TraceLog.log(Log.INFO, TAG, "deviceConnection service type: "
                    + deviceConnectionInfo.getServiceType());
            final int sourceType = deviceConnectionInfo.getSourceType();
            final int deviceType = deviceConnectionInfo.getDeviceType();
            String portId = deviceConnectionInfo.getPortId();
            TraceLog.log(Log.INFO, TAG, "deviceAttached sourceType: " + sourceType);
            TraceLog.log(Log.INFO, TAG, "deviceAttached deviceType: " + deviceType);
            TraceLog.log(Log.INFO, TAG, "deviceAttached portId: " + portId);
            String serialNumber = deviceConnectionInfo.getSerialNumber();
            int currentSourceType = getCurrentSource();
            String lastServiceType = convertSourceTypeToServiceType(currentSourceType);
            mMemoryCount = Constants.DEFAULT_INT_VALUE_ZERO;
            TraceLog.log(Log.INFO, TAG, "lastServiceType: " + lastServiceType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ATTACHED_DEV_INFO_SERIAL_NUM,
                    "serialNumber : " + serialNumber + ", lastServiceType : " + lastServiceType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ATTACHED_DEV_INFO,
                    new Integer[]{sourceType, deviceType, currentSourceType});

            //CACAQ-9333 - sequence start
            //1. Update active port before updating attach status in source manager
            deviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.CONNECTED);
            if (sourceType == USB1 || sourceType == USB2) {
                mMediaCommonData.addUsbDeviceConnectionInfo(deviceConnectionInfo);
                mMediaCommonData.updateActiveUsbPortIdOnConnection(deviceConnectionInfo);
            }

            //2. Update attach status in source manager after updating active port
            String newServiceType = deviceConnectionInfo.getServiceType();
            TraceLog.log(Log.INFO, TAG, "newServiceType: " + newServiceType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_NEW_DEV_TYPE, newServiceType);
            ISourceBase sourceManager = mSourceFactory.getSourceManager(newServiceType);
            if (mIsServiceReady
                    && sourceType == currentSourceType
                    && (sourceType == USB1 || sourceType == USB2)
                    && !TextUtils.equals(lastServiceType, newServiceType)
                    && mSourceManager != null
                    && mSourceManager.getConnectionStatus(mContext) != Constants.ConnectionStatus.CONNECTED) {
                mSourceManager.stop();
                if (sourceManager != null) {
                    mSourceManager = sourceManager;
                    mSourceManager.start(mSourceNotifications);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "MediaServiceManager deviceAttached sourceManager");
                }
            } else {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ATTACHED_USB_SRC_NOT_HANDLED);
            }
            if (sourceManager != null) {
                sourceManager.deviceAttached(serialNumber);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager deviceAttached sourceManager");
            }
            //CACAQ-9333 - sequence end

            if (mIsServiceReady) {
                if (mSourceNotifications != null) {
                    if (sourceType == USB1 || sourceType == USB2) {
                        if (mMediaCommonData.isHandleConnection(sourceType, portId)) {
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_NTFY_DEV_CONN);
                            mSourceNotifications.notifyDeviceConnection(deviceConnectionInfo);
                        } else {
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DEV_ATTACHED_IN_NEXT_PORT);
                        }
                    } else {
                        mSourceNotifications.notifyDeviceConnection(deviceConnectionInfo);
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "MediaServiceManager deviceAttached mSourceNotifications");
                }
                if (sourceType == Constants.SourceType.AUX && !isKeySenseEntertainmentMuted()) {
                    mMediaAudioManager.switchAudioFocus(newServiceType);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Service not ready to notify connection events!!!");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DEV_ATTACHED_MEDIA_SRV_NOT_READY);
            }
            //Set Device Memory Count in DB
            setDeviceMemoryCount(sourceType);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaServiceManager deviceAttached deviceConnectionInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to handle the usb device msc/mtp/ipod ready event
     *        USB msc auto play is handled when usb device is ready
     * @param serviceType : service type
     * @param portId : port Id
     */
    public void onUsbDeviceReady(String serviceType, String portId) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_USB_DEVICE_READY);
        if (mIsServiceReady) {
            String activeServiceType = getLastActiveServiceType();
            int currentSource = convertServiceTypeToSourceType(activeServiceType);
            int newSource = convertServiceTypeToSourceType(serviceType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_USB_DEVICE_READY_SOURCES,
                    "currentSource : " + currentSource
                            + ", newSource : " + newSource
                            + ", portId : " + portId
                            + ", serviceType : " + serviceType);
            if (!TextUtils.equals(serviceType, activeServiceType)) {
                if (mMediaCommonData.isHandleConnection(newSource, portId)) {
                    int usbAutoPlayStatus = mMediaSettingsManager.getAutoPlaySettings();
                    if ((usbAutoPlayStatus == Constants.AutoPlayStatus.AUTO_PLAY_ON
                            && !isKeySenseEntertainmentMuted())
                            || currentSource == newSource) {
                        if (currentSource == newSource
                                && (currentSource == USB1 || currentSource == USB2)) {
                            if (mSwitchSourceHandler != null) {
                                mSwitchSourceHandler.removeCallbacksAndMessages(null);
                            }
                            stopCurrentUsbSource(activeServiceType);
                        }
                        switchToNewUsbSource(activeServiceType, serviceType, newSource);
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "isHandleConnection returns false");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Active service type and received service type are same!!!");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_USB_PLAYLIST_ACTV_SRV_TYPE_SAME);
                switchToNewUsbSource(activeServiceType, serviceType, newSource);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Service not ready to handle device ready!!!");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_USB_DEVICE_READY_MEDIA_SRV_NOT_READY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is called when a projection device is attached
     * @param deviceConnectionInfo : deviceConnectionInfo object
     */
    public void projectionDeviceAttached(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        final int sourceType = deviceConnectionInfo.getSourceType();
        final int deviceType = deviceConnectionInfo.getDeviceType();
        String portId = deviceConnectionInfo.getPortId();
        TraceLog.log(Log.INFO, TAG, "projectionDeviceAttached sourceType: " + sourceType);
        TraceLog.log(Log.INFO, TAG, "projectionDeviceAttached deviceType: " + deviceType);
        TraceLog.log(Log.INFO, TAG, "projectionDeviceAttached portId: " + portId);
        String serialNumber = deviceConnectionInfo.getSerialNumber();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_PROJ_ATTACHED_DEV_INFO_SERIAL_NUM,
                "serialNumber: " + serialNumber + ", portId : " + portId
                        + "serviceType : " + deviceConnectionInfo.getServiceType());
        if (sourceType == USB1 || sourceType == USB2) {
            mMediaCommonData.addUsbDeviceConnectionInfo(deviceConnectionInfo);
            mMediaCommonData.updateActiveUsbPortIdOnProjectionAttach(deviceConnectionInfo);
            if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CL) {
                mPersonalAccManager.setLastActiveCarLifeSource(sourceType);
            }
        } else if (sourceType == CP_PROJECTION
                || sourceType == AA_PROJECTION
                || sourceType == CL_PROJECTION) {
            mMediaServiceSharedPrefs.setSharedPrefInt(Constants.SharedPrefKeys.PREF_KEY_LAST_PROJECTION_DEV_TYPE,
                    deviceType);
            TraceLog.log(Log.INFO, TAG, "WirelessProjectionDeviceType: " + deviceType);
        } else {
            TraceLog.log(Log.INFO, TAG, "projectionDeviceAttached Not a valid Usb source");
        }

        String newServiceType = deviceConnectionInfo.getServiceType();
        synchronized (mSourceChangeLock) {
            if (mIsServiceReady) {
                if (mSourceNotifications != null) {
                    mSourceNotifications.notifyDeviceConnection(deviceConnectionInfo);
                }
                //Projection source auto play handled during connection
                synchronized (mProjectionSourceChangeLock) {
                    handleProjectionAttached(sourceType, deviceType, newServiceType);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Service not ready to notify connection events!!!");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DEV_ATTACHED_MEDIA_SRV_NOT_READY);
            }
        }
        mMediaSettingsManager.getAllVolumeLevel(Constants.VolumeRequest.REQ_PROJECTION_START);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle projection source change logic to on source switch.
     * @param sourceType : source type.
     * @param deviceType : device type.
     * @param newServiceType : newServiceType.
     */
    private void handleProjectionAttached(int sourceType, int deviceType, String newServiceType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_HNDL_PRO_ATTACH,
                sourceType + " : " + deviceType + " : " + newServiceType);
        int currentSourceType = getCurrentSource();
        String activeServiceType = getLastActiveServiceType();
        if ((sourceType == currentSourceType
                && isProjection(activeServiceType))
                && (sourceType != USB1 && sourceType != USB2)) {
            requestProjectionSourceChangeStart(newServiceType, Constants.CONST_TRUE);
        } else if ((sourceType == currentSourceType) && (sourceType == USB1
                || sourceType == USB2)) {
            stopCurrentUsbSource(activeServiceType);
            switchToNewProjectionSource(deviceType);
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid sourceType");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This function is called when a device is detached
     * @param deviceConnectionInfo : deviceConnectionInfo object
     */
    public void deviceDetached(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        if (deviceConnectionInfo != null) {
            int sourceType = deviceConnectionInfo.getSourceType();
            int deviceType = deviceConnectionInfo.getDeviceType();
            String portId = deviceConnectionInfo.getPortId();
            TraceLog.log(Log.INFO, TAG, "deviceDetached sourceType: " + sourceType);
            TraceLog.log(Log.INFO, TAG, "deviceDetached deviceType: " + deviceType);
            TraceLog.log(Log.INFO, TAG, "deviceDetached portId: " + portId);
            String serialNumber = deviceConnectionInfo.getSerialNumber();
            //CACAQ-9333 - sequence start
            //1. Update detach status in source manager before updating active port
            String prevServiceType = deviceConnectionInfo.getServiceType();
            TraceLog.log(Log.INFO, TAG, "prevServiceType: " + prevServiceType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DETACHED_DEV_INFO_SERIAL_NUM,
                    serialNumber + ":" + prevServiceType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DETACHED_DEV_INFO,
                    new Integer[]{sourceType, deviceType});
            deviceConnectionInfo.setConnectionStatus(Constants.ConnectionStatus.DISCONNECTED);
            ISourceBase prevSourceManager = mSourceFactory.getSourceManager(prevServiceType);
            if (prevSourceManager != null) {
                prevSourceManager.deviceDetached(serialNumber);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager deviceDetached prevSourceManager");
            }

            //2. Update active port after updating detach status in source manager
            String previousActivePortId = mMediaCommonData.getCurrentActiveUsbPortId(sourceType);
            if (sourceType == USB1 || sourceType == USB2) {
                mMediaCommonData.removeUsbDeviceConnectionInfo(deviceConnectionInfo);
                mMediaCommonData.updateActiveUsbPortIdOnDisconnection(deviceConnectionInfo);
            }
            String newActivePortId = mMediaCommonData.getCurrentActiveUsbPortId(sourceType);
            TraceLog.log(Log.INFO, TAG, "deviceDetached previousActivePortId:" + previousActivePortId);
            TraceLog.log(Log.INFO, TAG, "deviceDetached newActivePortId:" + newActivePortId);
            //CACAQ-9333 - sequence end
            if (mIsServiceReady) {
                if (sourceType == USB1 || sourceType == USB2) {
                    //CACDF-152843 Fix
                    stopPreviousUsbSource(deviceConnectionInfo.getConnectionStatus(), prevSourceManager);
                    if (!TextUtils.equals(previousActivePortId, newActivePortId)) {
                        boolean isNotify = TextUtils.isEmpty(newActivePortId);
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DEV_DETACHED_IS_NOTIFY_DISCONNECT,
                                isNotify);
                        if (isNotify) {
                            if (mSourceNotifications != null) {
                                mSourceNotifications.notifyDeviceConnection(deviceConnectionInfo);
                            }
                        } else {
                            notifyOtherPortConnection(sourceType, deviceConnectionInfo);
                        }
                        handleDeviceDetach(sourceType);
                    } else {
                        TraceLog.log(Log.WARN, TAG, "deviceDetached not notified: No change in active port:"

                                + newActivePortId);
                    }
                } else {
                    if (mSourceNotifications != null) {
                        mSourceNotifications.notifyDeviceConnection(deviceConnectionInfo);
                    }
                    handleDeviceDetach(sourceType);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Service not ready to handle disconnection events!!!");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DEV_DETACHED_MEDIA_SRV_NOT_READY);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaServiceManager deviceDetached deviceConnectionInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * Method to stop the previous usb source.
     * @param connectionStatus : device connection status.
     * @param prevSourceManager : previous source manager.
     */
    private void stopPreviousUsbSource(int connectionStatus,
                                       ISourceBase prevSourceManager) {
        if (connectionStatus != Constants.ConnectionStatus.CONNECTED) {
            if (prevSourceManager != null) {
                prevSourceManager.stop();
                TraceLog.log(Log.INFO, TAG, "deviceConnectionInfo deviceDetached: ");
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager deviceDetached prevSourceManager");
            }
        }
    }

    /**
     * @brief Method to switch to last source on device disconnection
     * @param sourceType : source type
     */
    public void switchToLastSourceOnDisconnection(int sourceType) {
        TraceLog.entryLog();
        //Switch to last radio band / auto play enabled USB if current active source is disconnected
        if (mIsServiceReady) {
            String lastActiveServiceType = getLastActiveServiceType();
            if (sourceType == getCurrentSource()) {
                if (sourceType == Constants.SourceType.USB1
                        || sourceType == Constants.SourceType.USB2) {
                    if (!isProjection(lastActiveServiceType)) {
                        stopCurrentUsbSource(lastActiveServiceType);
                        String newServiceType = convertSourceTypeToServiceType(sourceType);
                        if (!TextUtils.equals(lastActiveServiceType, newServiceType)
                                && getDeviceConnectionStatus(newServiceType)
                                == Constants.ConnectionStatus.CONNECTED) {
                            switchToNewUsbSource(lastActiveServiceType, newServiceType, sourceType);
                        } else {
                            int otherUsbSourceType = (sourceType == Constants.SourceType.USB1)
                                    ? Constants.SourceType.USB2 : Constants.SourceType.USB1;
                            TraceLog.log(Log.INFO, TAG, "otherUsbSourceType : " + otherUsbSourceType);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DETACHED_OTHR_USB_SRC_TYPE,
                                    otherUsbSourceType);
                            int otherUsbConnectionStatus = getConnectionStatus(otherUsbSourceType);
                            TraceLog.log(Log.INFO, TAG, "otherUsbConnectionStatus : " + otherUsbConnectionStatus);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DETACHED_OTHR_USB_CONNECTN_STATUS,
                                    otherUsbConnectionStatus);
                            int usbAutoPlayStatus = mMediaSettingsManager.getAutoPlaySettings();
                            TraceLog.log(Log.INFO, TAG, "usbAutoPlayStatus : " + usbAutoPlayStatus);
                            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DETACHED_USB_AUTO_PLAY_STATUS,
                                    usbAutoPlayStatus);
                            if (usbAutoPlayStatus == Constants.AutoPlayStatus.AUTO_PLAY_ON
                                    && otherUsbConnectionStatus == Constants.ConnectionStatus.CONNECTED) {
                                String otherUsbServiceType = convertSourceTypeToServiceType(otherUsbSourceType);
                                TraceLog.log(Log.INFO, TAG, "otherUsbServiceType : " + otherUsbServiceType);
                                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DETACHED_OTHR_USB_SRV_TYPE,
                                        otherUsbServiceType);
                                if (isProjection(otherUsbServiceType)) {
                                    switchToLastAvailableSource(false);
                                } else {
                                    mMediaAudioManager.switchAudioFocus(otherUsbServiceType);
                                }
                            } else {
                                switchToLastAvailableSource(false);
                            }
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, " lastSource is projection");
                    }
                } else {
                    if (sourceType != Constants.SourceType.BTA) {
                        switchToLastAvailableSource(false);
                    }
                }
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "Service is not ready for transitions!");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is called when a projection device is attached
     * @param deviceConnectionInfo : deviceConnectionInfo object
     */
    public void projectionDeviceDetached(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        final int sourceType = deviceConnectionInfo.getSourceType();
        final int deviceType = deviceConnectionInfo.getDeviceType();
        String portId = deviceConnectionInfo.getPortId();
        TraceLog.log(Log.INFO, TAG, "projectionDeviceDetached sourceType: " + sourceType);
        TraceLog.log(Log.INFO, TAG, "projectionDeviceDetached deviceType: " + deviceType);
        TraceLog.log(Log.INFO, TAG, "projectionDeviceDetached portId: " + portId);
        String serialNumber = deviceConnectionInfo.getSerialNumber();
        String prevServiceType = deviceConnectionInfo.getServiceType();
        TraceLog.log(Log.INFO, TAG, "prevServiceType: " + prevServiceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_PROJ_DETACHED_DEV_INFO_SERIAL_NUM,
                "serialNumber:" + serialNumber + ", prevServiceType :" + prevServiceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DETACHED_DEV_INFO,
                new Integer[]{sourceType, deviceType});
        String previousActivePortId = mMediaCommonData.getCurrentActiveUsbPortId(sourceType);
        if (sourceType == USB1 || sourceType == USB2) {
            mMediaCommonData.removeUsbDeviceConnectionInfo(deviceConnectionInfo);
            mMediaCommonData.updateActiveUsbPortIdOnProjectionDetach(deviceConnectionInfo);
        } else if (sourceType == Constants.SourceType.CP_PROJECTION
                || sourceType == Constants.SourceType.CL_PROJECTION
                || sourceType == Constants.SourceType.AA_PROJECTION) {
            TraceLog.log(Log.INFO, TAG, "wireless devicetype: " + deviceType);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_USB2_DEV_TYPE, deviceType);
        } else {
            TraceLog.log(Log.INFO, TAG, "Not a valid projection source");
        }
        String newActivePortId = mMediaCommonData.getCurrentActiveUsbPortId(sourceType);
        TraceLog.log(Log.INFO, TAG, "projectionDeviceDetached previousActivePortId:"
                + previousActivePortId);
        TraceLog.log(Log.INFO, TAG, "projectionDeviceDetached newActivePortId:"
                + newActivePortId);

        if (mIsServiceReady) {
            //Notify projection disconnection to hmi
            if (mSourceNotifications != null) {
                mSourceNotifications.notifyDeviceConnection(deviceConnectionInfo);
            }
            //Notify other port device connection on projection disconnect
            synchronized (mProjectionSourceChangeLock) {
                handleProjectionDeviceDetached(deviceConnectionInfo, sourceType,
                        previousActivePortId, newActivePortId);
            }
        }
        if (sourceType == getCurrentSource()) {
            stopProjectionSources();
        }
        mMediaSettingsManager.getAllVolumeLevel(Constants.VolumeRequest.REQ_PROJECTION_END);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to perform projection device detached source operations actions.
     * @param deviceConnectionInfo : device connection info.
     * @param sourceType : source type.
     * @param previousActivePortId : active port id of the source.
     * @param newActivePortId : active projection source action.
     */
    private void handleProjectionDeviceDetached(DeviceConnectionInfo deviceConnectionInfo, int sourceType,
                                                String previousActivePortId, String newActivePortId) {
        TraceLog.entryLog();
        if (sourceType == USB1 || sourceType == USB2) {
            if (!TextUtils.equals(previousActivePortId, newActivePortId)
                    && !TextUtils.isEmpty(newActivePortId)) {
                notifyOtherPortConnection(sourceType, deviceConnectionInfo);
            }
            // CACAQ-10799 Switch to USB on CL disconnect
            String lastActiveServiceType = getLastActiveServiceType();
            if (!TextUtils.isEmpty(lastActiveServiceType)
                    && TextUtils.equals(lastActiveServiceType, Constants.ServiceType.CL_PROJ_SRV)) {
                TraceLog.log(Log.INFO, TAG, "last attached service type is CL_PROJ_SRV");
                switchToUsbOnCarLifeDeviceDisconnection(sourceType);
            } else {
                TraceLog.log(Log.INFO, TAG, "last attached service type is not CL_PROJ_SRV");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SWITCH_TO_USB_DIFF_SRV_TYPE,
                        lastActiveServiceType);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify emergency call status
     * @param emergencyCallStatus : Status of emergecy call
     */
    public void notifyEmergencyCallStatus(int emergencyCallStatus) {
        TraceLog.entryLog();
        if (mSourceManager != null) {
            if (mSourceManager.getCurrentSource() == BTA
                    && emergencyCallStatus == Constants.EPhoneCallStatus.TERMINATED) {
                mSourceManager.cancelSeek();
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mSourceManager is null ");
        }
        if (mSourceNotifications != null) {
            TraceLog.log(Log.INFO, TAG, "notifyEmergencyCallStatus" + emergencyCallStatus);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_NOTIFY_EMERGENCY_CALL_STATUS, emergencyCallStatus);
            mSourceNotifications.notifyEmergencyCallStatus(emergencyCallStatus);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BtManager notifyEmergencyCallStatus SourceNotifications ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Alexa presence change
     * @param alexaPresence : Alexa Presence status
     */
    public void notifyAlexaPresenceChange(int alexaPresence) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_NOTIFY_ALEXA_PRESENCE_CHANGE, alexaPresence);
            mSourceNotifications.notifyAlexaPresenceChange(alexaPresence);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " notifyAlexaPresenceChange SourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify dab presence changed
     * @param dabPresence :dab Presence status
     */
    public void notifyDabPresenceChanged(boolean dabPresence) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_NOTIFY_DAB_PRESENCE_CHANGED);
            mSourceNotifications.notifyDabPresenceChanged(dabPresence);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " notifyDabPresenceChanged SourceNotifications ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to specify device language changed
     */
    public void deviceLanguageChange() {
        TraceLog.entryLog();
        if (mSourceManager != null && isMediaServiceReady()) {
            if (mSourceNotifications != null) {
                mSourceNotifications.notifyLanguageChange();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager deviceLanguageChange mSourceNotifications is null ");
            }
            mSourceManager.deviceLanguageChanged();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaServiceManager deviceLanguageChange source manager is null ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to switch to last available source
     * @param isBootUp : boot up status
     */
    private void switchToLastAvailableSource(boolean isBootUp) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SWITCH_TO_LAST_AVAILABLE_SOURCE);
        switchToAvailableSource(INDEX_ZERO, isBootUp);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to switch to previous available source
     */
    private void switchToPrevAvailableSource() {
        TraceLog.entryLog();
        //ignore first entry in the list
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SWITCH_TO_PREV_AVAILABLE_SOURCE);
        switchToAvailableSource(INDEX_ONE, true);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to switch to available source
     * @param startIndex : start index
     * @param isBootUp : boot up status
     */
    private void switchToAvailableSource(int startIndex, boolean isBootUp) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SWITCH_TO_AVAILABLE_SOURCE,
                "startIndex: " + startIndex + "isBootUp:" + isBootUp);
        List<Integer> lastSourceList = mPersonalAccManager.getLastSourceList(CONST_FALSE);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SWITCH_TO_AVAILABLE_SOURCE,
                "lastSourceList: " + lastSourceList.toString());
        for (int i = startIndex; i < lastSourceList.size(); i++) {
            int lastSource = lastSourceList.get(i);
            int connectionStatus = getConnectionStatus(lastSource);
            String lastServiceType = convertSourceTypeToServiceType(lastSource);
            if (!isProjection(lastServiceType)
                    && ((isMediaSource(lastSource) && connectionStatus == Constants.ConnectionStatus.CONNECTED)
                    || connectionStatus == Constants.ConnectionStatus.NOT_SUPPORTED)) {
                if (isBootUp) {
                    //Update source manager early during boot up
                    mSourceManager = mSourceFactory.getSourceManager(lastServiceType);
                }
                //No need to switch audio focus if service type is projection.
                if (lastSource == Constants.SourceType.ALEXA) {
                    requestAlexaSourceChangeStart(lastServiceType, Constants.CONST_FALSE);
                } else {
                    mMediaAudioManager.switchAudioFocus(lastServiceType);
                }
                break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to switch to last available USb device
     * @param sourceType : source type
     * @param serviceType : service type
     */
    private void switchToLastUsbDevice(int sourceType, String serviceType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SWITCH_TO_LAST_USB_DEV,
                "sourceType: " + sourceType + "serviceType" + serviceType);
        String lastUsbDeviceSerialNo;
        if (sourceType == USB1) {
            lastUsbDeviceSerialNo = mMediaServiceSharedPrefs.getSharedPrefString(
                    Constants.SharedPrefKeys.PREF_KEY_LAST_USB1_SER_NUM, DEFAULT_SERIAL_NUMBER);
        } else {
            lastUsbDeviceSerialNo = mMediaServiceSharedPrefs.getSharedPrefString(
                    Constants.SharedPrefKeys.PREF_KEY_LAST_USB2_SER_NUM, DEFAULT_SERIAL_NUMBER);
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SWITCH_TO_LAST_USB_DEV,
                "lastUsbDeviceSerialNo: " + lastUsbDeviceSerialNo);
        String currentDeviceSerialNo = getConnectedDeviceName(sourceType);

        if (!TextUtils.isEmpty(lastUsbDeviceSerialNo)
                && TextUtils.equals(lastUsbDeviceSerialNo, currentDeviceSerialNo)) {
            //Source change to last active during IGN ON if last device connected is same
            mSourceManager = mSourceFactory.getSourceManager(serviceType);
            mMediaAudioManager.switchAudioFocus(serviceType);
        } else {
            //Source change to last available source during IGN ON if last device connected is not same
            switchToPrevAvailableSource();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to switch to last available source on profile change
     * @param currentSource : current active source
     */
    private void switchToLastAvailableSourceOnProfileChange(int currentSource) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SWITCH_TO_LAST_AVAILABLE_SOURCE);
        List<Integer> lastSourceList = mPersonalAccManager.getLastSourceList(CONST_FALSE);
        for (int i = INDEX_ZERO; i < lastSourceList.size(); i++) {
            int lastSource = lastSourceList.get(i);
            int connectionStatus = getConnectionStatus(lastSource);
            String lastServiceType = convertSourceTypeToServiceType(lastSource);
            if (!isProjection(lastServiceType)
                    && ((isMediaSource(lastSource) && connectionStatus == Constants.ConnectionStatus.CONNECTED)
                    || connectionStatus == Constants.ConnectionStatus.NOT_SUPPORTED)) {
                if (currentSource != lastSource) {
                    if (lastSource != Constants.SourceType.ALEXA) {
                        mMediaAudioManager.switchAudioFocus(lastServiceType);
                    } else {
                        mMediaAudioManager.setForceSourceSwitch(false);
                        requestAlexaSourceChangeStart(lastServiceType, CONST_TRUE);
                    }
                } else {
                    setLastSource(lastSource, lastServiceType);
                }
                break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch to new projection source.
     * @param deviceType : device type.
     */
    private void switchToNewProjectionSource(int deviceType) {
        TraceLog.entryLog();
        int newSource = NONE;
        if (deviceType == Constants.DeviceType.PROJECTION_WIRED_AA) {
            newSource = AA_PROJECTION;
        } else if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CP) {
            newSource = CP_PROJECTION;
        } else if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CL) {
            newSource = CL_PROJECTION;
        } else {
            TraceLog.log(Log.INFO, Constants.TAG, "Invalid device type");
        }
        TraceLog.log(TAG, "newSource:" + newSource);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SWITCH_CURRENT_USB_PROJECTION_SOURCE, newSource);
        changeAudioSource(newSource);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to switch to last available source
     */
    private void switchSourceOnProfileChange() {
        TraceLog.entryLog();
        int lastSource = mPersonalAccManager.getLastSource();
        int currentActiveSource = INVALID_VALUE;
        if (getSourceStateInfo() != null) {
            currentActiveSource = getSourceStateInfo().getSourceType();
        } else {
            TraceLog.log(Log.WARN, TAG, "getSourceStateInfo is null");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SWITCH_SOURCE_PROF_CHANGE, lastSource);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SWITCH_SOURCE_PROF_CHANGE_ACT_SRC, currentActiveSource);
        TraceLog.log(Log.INFO, TAG, "activeSource : " + currentActiveSource + "lastSource : "
                + lastSource);
        String lastServiceType = convertSourceTypeToServiceType(lastSource);
        if (isProjection(lastServiceType)) {
            switchToProjectionOnProfileChange(lastServiceType);
        } else {
            if (currentActiveSource != lastSource) {
                mMediaAudioManager.setForceSourceSwitch(true);
                switchToLastAvailableSourceOnProfileChange(currentActiveSource);
            } else {
                mMediaAudioManager.setForceSourceSwitch(false);
                TraceLog.log(Log.WARN, TAG, "currentActiveSource and lastSource are same");
            }
        }
        if (getUsbDeviceType(USB1) == Constants.DeviceType.PROJECTION_WIRED_CL) {
            mPersonalAccManager.setLastActiveCarLifeSource(USB1);
        } else if (getUsbDeviceType(USB2) == Constants.DeviceType.PROJECTION_WIRED_CL) {
            mPersonalAccManager.setLastActiveCarLifeSource(USB2);
        } else {
            TraceLog.log(Log.INFO, TAG, "CL not connected");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch to projection source on profile change.
     * @param lastServiceType : service type.
     */
    private void switchToProjectionOnProfileChange(String lastServiceType) {
        TraceLog.entryLog();
        boolean isCarLifeSource = !TextUtils.isEmpty(lastServiceType)
                && Objects.equals(lastServiceType, Constants.ServiceType.CL_PROJ_SRV);
        if (isCarLifeSource) {
            int lastActiveCarLifeSource = mPersonalAccManager.getLastActiveCarLifeSource();
            if ((getDeviceConnectionStatus(Constants.ServiceType.CL_PROJ_SRV)
                    == Constants.ConnectionStatus.CONNECTED)
                    && getUsbDeviceType(lastActiveCarLifeSource)
                    == Constants.DeviceType.PROJECTION_WIRED_CL) {
                requestProjectionSourceChangeStart(lastServiceType, Constants.CONST_FALSE);
            } else {
                if (lastActiveCarLifeSource == USB2) {
                    switchToUsbOnCarLifeDeviceDisconnection(USB2);
                } else {
                    switchToUsbOnCarLifeDeviceDisconnection(USB1);
                }
            }
        } else {
            requestProjectionSourceChangeStart(lastServiceType, Constants.CONST_FALSE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to get connection status of specific sourceType
     * @param sourceType : Device sourceType
     * @return int : connection status
     */
    public int getConnectionStatus(int sourceType) {
        TraceLog.entryLog();
        int connectionStatus;
        switch (sourceType) {
            case USB1:
                if (getDeviceConnectionStatus(
                        mMediaCommonData.validateUsbServiceType(Constants.ServiceType.USB_MSC1))
                        == Constants.ConnectionStatus.CONNECTED
                        || getDeviceConnectionStatus(
                                mMediaCommonData.validateUsbServiceType(Constants.ServiceType.USB_MTP1))
                        == Constants.ConnectionStatus.CONNECTED
                        || getDeviceConnectionStatus(
                                mMediaCommonData.validateUsbServiceType(Constants.ServiceType.IPOD1))
                        == Constants.ConnectionStatus.CONNECTED
                        || getDeviceConnectionStatus(Constants.ServiceType.USB_PROJECTION1)
                        == Constants.ConnectionStatus.CONNECTED) {
                    connectionStatus = Constants.ConnectionStatus.CONNECTED;
                } else {
                    connectionStatus = Constants.ConnectionStatus.DISCONNECTED;
                }
                break;
            case USB2:
                if (getDeviceConnectionStatus(
                        mMediaCommonData.validateUsbServiceType(Constants.ServiceType.USB_MSC2))
                        == Constants.ConnectionStatus.CONNECTED
                        || getDeviceConnectionStatus(
                        mMediaCommonData.validateUsbServiceType(Constants.ServiceType.USB_MTP2))
                        == Constants.ConnectionStatus.CONNECTED
                        || getDeviceConnectionStatus(
                        mMediaCommonData.validateUsbServiceType(Constants.ServiceType.IPOD2))
                        == Constants.ConnectionStatus.CONNECTED
                        || getDeviceConnectionStatus(Constants.ServiceType.USB_PROJECTION2)
                        == Constants.ConnectionStatus.CONNECTED) {
                    connectionStatus = Constants.ConnectionStatus.CONNECTED;
                } else {
                    connectionStatus = Constants.ConnectionStatus.DISCONNECTED;
                }
                break;
            default:
                connectionStatus = getDeviceConnectionStatus(
                        convertSourceTypeToServiceType(sourceType));
                break;
        }
        TraceLog.log(Log.INFO, TAG, "sourceType : " + sourceType + "connectionStatus : "
                + connectionStatus);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_CONNECTN_STATUS,
                new Integer[]{sourceType, connectionStatus});
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief his function is to get connection status of specific deviceType
     * @param serviceType : service type
     * @return int : connection status
     */
    public int getDeviceConnectionStatus(String serviceType) {
        TraceLog.entryLog();
        int connectionStatus = Constants.ConnectionStatus.NOT_SUPPORTED;
        ISourceBase sourceManager = mSourceFactory.getSourceManager(serviceType);
        if (sourceManager != null) {
            connectionStatus = sourceManager.getConnectionStatus(mContext);
        }
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief Method to fetch device name.
     * @param serviceType : source type
     * @return String : device name
     */
    public String getDeviceName(String serviceType) {
        String deviceName = Constants.DEFAULT_DEVICE_NAME;
        ISourceBase sourceManager = mSourceFactory.getSourceManager(serviceType);
        if (sourceManager != null) {
            deviceName = sourceManager.getDeviceName();
        }
        TraceLog.exitLog();
        return deviceName;
    }

    /**
     * @brief This function is to get initialization data for HMI
     * @return MediaInitData : media initialization data
     */
    public MediaInitData getMediaInitData() {
        TraceLog.entryLog();
        MediaInitData mediaInitData =  new MediaInitData();
        TraceLog.log(Log.INFO, TAG, "mSourceManager: " + mSourceManager);
        if (mSourceManager != null) {
            mediaInitData.setSourceStateInfo(mSourceManager.getSourceStateInfo());
            mediaInitData.setTrackInfo(mSourceManager.getCurrentTrackInfo());
            mediaInitData.setAlbumArtPath(mSourceManager.getCurrentAlbumArt());
            mediaInitData.setErrorStatus(mSourceManager.getErrorStatus());
            mediaInitData.setUsb1ConnectionStatus(getConnectionStatus(USB1));
            mediaInitData.setCarPlayConnectionStatus(getConnectionStatus(CP_PROJECTION));
            mediaInitData.setAndroidAutoConnectionStatus(getConnectionStatus(AA_PROJECTION));
            mediaInitData.setCarLifeConnectionStatus(getConnectionStatus(CL_PROJECTION));
            mediaInitData.setUsb1DeviceType(mMediaCommonData.getUsbDeviceType(USB1));
            mediaInitData.setBt1ConnectionStatus(getConnectionStatus(BTA));
            mediaInitData.setAuxConnectionStatus(getConnectionStatus(AUX));
            mediaInitData.setBtaDeviceName(getDeviceName(convertSourceTypeToServiceType(Constants.SourceType.BTA)));
            mediaInitData.setUsb1DeviceName(getDeviceName(convertSourceTypeToServiceType(Constants.SourceType.USB1)));

            int connectionStatus = Constants.ConnectionStatus.DISCONNECTED;
            int usbDeviceType = Constants.DeviceType.NONE;
            String deviceName = Constants.DEFAULT_DEVICE_NAME;
            VehicleConfig vehicleConfig = getVehicleConfiguration();
            if (vehicleConfig != null && vehicleConfig.getUsbPresence() >= Constants.UsbPresence.USB_2) {
                connectionStatus = getConnectionStatus(USB2);
                usbDeviceType = mMediaCommonData.getUsbDeviceType(USB2);
                deviceName = getDeviceName(convertSourceTypeToServiceType(Constants.SourceType.USB2));
            } else {
                TraceLog.log(Log.INFO, TAG, "getMediaInitData default values set to USB2");
            }
            mediaInitData.setUsb2ConnectionStatus(connectionStatus);
            mediaInitData.setUsb2DeviceType(usbDeviceType);
            mediaInitData.setUsb2DeviceName(deviceName);

            if (mSourceManager.getPlayStatus()) {
                mediaInitData.setPlayStatus(Constants.PlayStatus.PLAY);
            } else {
                mediaInitData.setPlayStatus(Constants.PlayStatus.PAUSE);
            }
            mediaInitData.setShuffleStatus(mSourceManager.getShuffleStatus());
            mediaInitData.setRepeatStatus(mSourceManager.getRepeatStatus());

            ISourceBase sourceManager = mSourceFactory.getSourceManager(Constants.ServiceType.ALEXA);
            if (sourceManager instanceof AlexaManager) {
                mediaInitData.setAuthState(((IAlexaInterface) sourceManager).isAlexaLinked());
                if (mSourceManager == sourceManager) {
                    mediaInitData.setMspLogoPath(((IAlexaInterface) mSourceManager).getCurrentMspLogo());
                    mediaInitData.setControllerList(((IAlexaInterface) mSourceManager).getControllerList());
                    mediaInitData.setThumbDownState(((IAlexaInterface) mSourceManager).getThumbDownState());
                    mediaInitData.setThumbUpState(((IAlexaInterface) mSourceManager).getThumbUpState());
                }
            }

            mediaInitData.setIndexingStatus(mSourceManager.getIndexingStatus());
            int muteState = mMediaSettingsManager.getMuteState();
            if (muteState == AudioModeManager.MUTE_TOGGLE) {
                muteState = Constants.MuteState.OFF;
            }
            TraceLog.log(TAG, "muteState : " + muteState);
            mediaInitData.setMuteState(muteState);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_GET_MEDIA_INIT_DATA);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaServiceManager getMediaInitData mSourceManager");
        }
        TraceLog.exitLog();
        return mediaInitData;
    }

    /**
     * @brief Method to get current projection connection status.
     * @return Integer : connection status for projection sources.
     */
    private int getProjectionConnectionStatus() {
        TraceLog.entryLog();
        int connectionStatus = Constants.ConnectionStatus.DISCONNECTED;
        if (getConnectionStatus(CP_PROJECTION) == Constants.ConnectionStatus.CONNECTED
            || getConnectionStatus(CL_PROJECTION) == Constants.ConnectionStatus.CONNECTED
            || getConnectionStatus(AA_PROJECTION) == Constants.ConnectionStatus.CONNECTED) {
            connectionStatus = Constants.ConnectionStatus.CONNECTED;
        }
        TraceLog.log(TAG, "connectionStatus :"  + connectionStatus);
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief This function is to get availability status of specific type
     * @param type : Device type
     * @return int : availability status
     */
    public int getAvailabilityStatus(int type) {
        TraceLog.entryLog();
        int availabilityStatus = Constants.AvailabilityStatus.NOT_AVAILABLE;
        ISourceBase sourceManager;
        switch (type) {
            case USB1:
                sourceManager = mSourceFactory.getSourceManager(Constants.ServiceType.USB_MSC1);
                if (sourceManager != null) {
                    availabilityStatus = sourceManager.getAvailabilityStatus();
                }
                break;
            default:
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_DEV_TYPE_NOT_RECOGNISED);
                break;
        }
        TraceLog.exitLog();
        return availabilityStatus;
    }

    /**
     * @brief Function to get current playing track info.
     * @return trackInfo : current playing track info
     */
    public TrackInfo getCurrentTrackInfo() {
        TraceLog.entryLog();
        TrackInfo trackInfo = mSourceManager.getCurrentTrackInfo();
        TraceLog.exitLog();
        return trackInfo;
    }

    /**
     * @brief Function to  be called on begin broadcast
     * @return int : Registered broad cast count
     */
    int beginBroadcast() {
        TraceLog.entryLog();
        if (!mBroadCastConnection) {

            mBroadCastConnection = true;
            mBroadCastCount = mCallbackList.beginBroadcast();
        }
        TraceLog.exitLog();
        return mBroadCastCount;
    }

    /**
     * @brief Function to  be called on finish broadcast.
     */
    void finishBroadcast() {
        TraceLog.entryLog();
        if (mBroadCastConnection) {
            mCallbackList.finishBroadcast();
            mBroadCastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function returns HMI callback list
     * @return RemoteCallbackList : callback list of AIDL subscribers
     */
    RemoteCallbackList<IMediaListener> getCallbackList() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCallbackList;
    }

    /**
     * @brief Function to get album art path
     * @return String : Album art path
     */
    public String getCurrentAlbumArt() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceManager.getCurrentAlbumArt();
    }

    /**
     * @brief Function to get msp logo path
     * @return String : Msp logo path
     */
    public String getCurrentMspLogo() {
        TraceLog.entryLog();
        String mspLogo = null;
        if (mSourceManager instanceof IAlexaInterface) {
            mspLogo = ((IAlexaInterface) mSourceManager).getCurrentMspLogo();
        }
        TraceLog.exitLog();
        return mspLogo;
    }

    /**
     * @brief Function to get indexing status
     * @return MediaIndexingStatus : Current indexing status object
     */
    public MediaIndexingStatus getIndexingStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceManager.getIndexingStatus();
    }

    /**
     * @brief Function to get current source state info
     * @return SourceStateInfo : Current source state info
     */
    public SourceStateInfo getSourceStateInfo() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceManager.getSourceStateInfo();
    }

    /**
     * @brief Function to get current error status
     * @return int : Current current error status
     */
    public int getErrorStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceManager.getErrorStatus();
    }

    /**
     * @brief Function to get favorites from Personal Account
     * @param fromCache :  Boolean to get source list from cache or db
     * @return int[] : Array of source IDs of favorite sources
     */
    public int[] getFavoriteSources(boolean fromCache) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPersonalAccManager.getFavorites(fromCache);
    }

    /**
     * @brief Function to set favorites to Personal Account
     * @param favorites :  Array of source IDs of favorite sources
     */
    public void setFavoriteSources(int[] favorites) {
        int status = mPersonalAccManager.setFavorites(favorites);
        if (mSourceNotifications != null) {
            if (status != PERSONAL_ACCOUNT_UPDATE_FAILED) {
                mSourceNotifications.notifyFavoriteChange(favorites);
                //Reset source advance index on favourite order change
                mCurrentSourceAdvanceIndex = INVALID_VALUE;
            } else {
                mSourceNotifications.notifyDbError();
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaServiceManager setFavoriteSources mSourceNotifications");
        }
    }

    /**
     * @brief Function to get sources from Personal Account
     * @param fromCache :  Boolean to get source list from cache or db
     * @return int[] : Array of source IDs of home screen sources
     */
    public int[] getSourceItems(boolean fromCache) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPersonalAccManager.getSourceItems(fromCache);
    }

    /**
     * @brief Function to set home screen sources to Personal Account
     * @param sourceItems :  Array of source IDs of home screen sources
     */
    public void setSourceItems(int[] sourceItems) {
        int status = mPersonalAccManager.setSourceItems(sourceItems);
        if (status == PERSONAL_ACCOUNT_UPDATE_FAILED) {
            if (mSourceNotifications != null) {
                mSourceNotifications.notifyDbError();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager setSourceItems mSourceNotifications");
            }
        } else {
            //Reset source advance index on source order change
            mCurrentSourceAdvanceIndex = INVALID_VALUE;
        }
    }

    /**
     * @brief Function that provides seek info
     * @param  seekInfo : the seek info
     */
    public void seek(SeekInfo seekInfo) {
        TraceLog.entryLog();
        if (shouldBlockActionOnECall()) {
            String message = "MediaServiceManager seek action blocked E-Call";
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_E_CALL_ACTION_PERFORMED, message);
            return;
        }
        mSourceManager.seek(seekInfo);
        setLastPauseState(getCurrentSource(), Constants.UserPauseState.OFF);
        unlockVolumeChangeOnPlay();
        TraceLog.exitLog();
    }

    /**
     * @brief Function is called when service gets destroyed and calls destroy function
     *        in corresponding connected source
     */
    public void destroy() {
        TraceLog.entryLog();
        mMediaExternalKeyManager.unregisterTuneScrollKeyListener();
        mMediaExternalKeyManager.unregisterSeekUpDownKeyListener();
        mMediaExternalKeyManager.unregisterModeAdvanceKeyListener();
        if (mMediaConfigManager != null && mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
            mMediaExternalKeyManager.unRegisterLeftRightKeyListener();
            mMediaExternalKeyManager.unregisterOkKeyListener();
        }
        mSourceFactory.destroySources();
        mLogUtility.terminate();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the current profile ID
     * @return int : The current profile ID
     */
    private int getCurrentProfile() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return 0;
    }

    /**
     * @brief Function to get shuffle status
     * @return int : shuffle status
     */
    public int getShuffleStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceManager.getShuffleStatus();
    }

    /**
     * @brief Function to get repeat status
     * @return int : Repeat status
     */
    public int getRepeatStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceManager.getRepeatStatus();
    }

    /**
     * @brief Function to get browse list size
     * @param browseContext : Object containing detail of selected browse item
     * @return int : Size of browse list
     */
    public int getCategoryListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        int browseListSize = 0;
        if (isMediaServiceReady()) {
            ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
            if (sourceBrowse != null) {
                browseListSize = sourceBrowse.getCategoryListSize(browseContext);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager getCategoryListSize sourceBrowse");
            }
        }
        TraceLog.exitLog();
        return browseListSize;
    }

    /**
     * @brief Function to get folder list size
     * @param browseContext : Object containing detail of selected browse item
     * @return int : Size of folder list
     */
    public int getFolderListSize(BrowseContext browseContext) {
        TraceLog.entryLog();
        int browseListSize = 0;
        if (isMediaServiceReady()) {
            ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
            if (sourceBrowse != null) {
                browseListSize = sourceBrowse.getFolderListSize(browseContext);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager getFolderListSize sourceBrowse");
            }
        }
        TraceLog.exitLog();
        return browseListSize;
    }

    /**
     * @brief Function to get current track list size
     * @return int : Size of current track list
     */
    public int getCurrentTrackListSize() {
        TraceLog.entryLog();
        int browseListSize = 0;
        if (isMediaServiceReady()) {
            ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
            if (sourceBrowse != null) {
                browseListSize = sourceBrowse.getCurrentTrackListSize();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager getCurrentTrackListSize sourceBrowse");
            }
        }
        TraceLog.exitLog();
        return browseListSize;
    }

    /**
     * @brief This function is to get category list item
     * @param browseFilter : Filter for browse list
     */
    public void getCategoryListItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
            if (sourceBrowse != null) {
                sourceBrowse.getCategoryListItems(browseFilter);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager getCategoryListItems sourceBrowse");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get folder list
     * @param browseFilter : Filter for browse list
     */
    public void getFolderItems(BrowseFilter browseFilter) {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
            if (sourceBrowse != null) {
                sourceBrowse.getFolderItems(browseFilter);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager getFolderItems sourceBrowse");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to get current track list
     * @param startIndex : start index of  current track list
     * @param count : count of current track list
     */
    public void getCurrentTrackListItems(int startIndex, int count) {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
            if (sourceBrowse != null) {
                sourceBrowse.getCurrentTrackListItems(startIndex, count);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager getCurrentTrackListItems sourceBrowse");
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief This function is to play browse context song
     * @param itemContext : Object containing detail of selected browse item
     */
    public void playUsingContext(BrowseContext itemContext) {
        TraceLog.entryLog();
        if (shouldBlockActionOnECall()) {
            String message = "MediaServiceManager playUsingContext action blocked E-Call";
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_E_CALL_ACTION_PERFORMED, message);
            return;
        }
        ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
        if (sourceBrowse != null) {
            sourceBrowse.playUsingContext(itemContext);
            setLastPauseState(getCurrentSource(), Constants.UserPauseState.OFF);
            unlockVolumeChangeOnPlay();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaServiceManager playUsingContext sourceBrowse");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to start Or Stop Search
     * @param categoryType : category type
     * @param searchStatus : search Status
     * @param searchData : search data
     */
    public void startOrStopSearch(int categoryType, int searchStatus, String searchData) {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
            if (sourceBrowse != null) {
                sourceBrowse.startOrStopSearch(categoryType, searchStatus, searchData);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager startOrStopSearch sourceBrowse");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to get search items
     * @param searchString : keyword for search
     * @param categoryType : category type value
     * @return int : item size
     */
    public int getSearchItemSize(String searchString, int categoryType) {
        TraceLog.entryLog();
        int itemSize = 0;
        if (isMediaServiceReady()) {
            ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
            if (sourceBrowse != null) {
                itemSize = sourceBrowse.getSearchItemSize(searchString, categoryType);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager getSearchItemSize sourceBrowse");
            }
        }
        TraceLog.exitLog();
        return itemSize;
    }

    /**
     * @brief This function is to get Search Character Candidates
     * @return String : Search Character Candidates
     */
    public String getSearchCharacterCandidates() {
        TraceLog.entryLog();
        String characters = Constants.CHARACTERS;
        if (isMediaServiceReady()) {
            ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
            if (sourceBrowse != null) {
                characters = sourceBrowse.getSearchCharacterCandidates();
                TraceLog.log(Log.INFO, TAG, "SearchCharacterCandidates: "
                        + characters);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SEARCH_CHARS, characters);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager getSearchCharacterCandidates sourceBrowse");
            }
        }
        TraceLog.exitLog();
        return characters;
    }

    /**
     * @brief Function to get ABC index
     * @return List : List of ABC index
     */
    public List<AbcSectionIndex> getAbcIndexTable() {
        TraceLog.entryLog();
        List<AbcSectionIndex> sectionIndices = null;
        if (isMediaServiceReady()) {
            ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
            if (sourceBrowse != null) {
                sectionIndices =  sourceBrowse.getAbcIndexTable();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager getAbcIndexTable sourceBrowse");
            }
        }
        TraceLog.exitLog();
        return sectionIndices;
    }

    /**
     * @brief Function which informs service the browse has exited
     */
    public void exitBrowse() {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
            if (sourceBrowse != null) {
                sourceBrowse.exitBrowse();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager exitBrowse sourceBrowse");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function which informs service the list has exited
     */
    public void exitList() {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
            if (sourceBrowse != null) {
                sourceBrowse.exitList();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager exitList sourceBrowse");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to play confirmation tone based on the tone type.
     * @param  toneType : Type of tone to be played.
     */
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, TAG, "Type of tone to be played" + toneType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_TONE_TYPE, toneType);
        switch (toneType) {
            case Constants.ConfirmationToneTypes.CONFIRMATION_TONE_1:
            case Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2:
            case Constants.ConfirmationToneTypes.CONFIRMATION_TONE_3:
                mMediaAudioManager.playConfirmationTone(toneType);
                break;
            default:
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_INVALD_CONFIRMATN_TONE_TYPE);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method returns the current state of Driver Distraction.
     * @param judgementType : Driver distraction judgement type.
     * @return int : judgement state
     */
    public int getJudgementState(int judgementType) {
        TraceLog.entryLog();
        int state = Constants.JudgmentState.NOT_RESTRICTED;
        ERestrictionState restrictionState;
        if (Constants.JudgmentType.TYPE_4 == judgementType) {
            restrictionState = mDriverDistractionManager.getJudgementState(EJudgmentType.Type4);
            TraceLog.log(Log.INFO, TAG, "  " + restrictionState);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_JUDGEMENT_TYPE,
                    restrictionState.name());
            if (ERestrictionState.RESTRICTED.equals(restrictionState)) {
                state = Constants.JudgmentState.RESTRICTED;
            } else if (ERestrictionState.NOT_RESTRICTED.equals(restrictionState)) {
                state = Constants.JudgmentState.NOT_RESTRICTED;
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_INVALD_JUDGEMENT_TYPE);
            }
        } else if (Constants.JudgmentType.TYPE_1 == judgementType) {
            restrictionState = mDriverDistractionManager.getJudgementState(EJudgmentType.Type1);
            if (ERestrictionState.RESTRICTED.equals(restrictionState)) {
                state = Constants.JudgmentState.RESTRICTED;
            } else if (ERestrictionState.NOT_RESTRICTED.equals(restrictionState)) {
                state = Constants.JudgmentState.NOT_RESTRICTED;
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_INVALD_JUDGEMENT_TYPE);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "getJudgementType is invalid");
        }
        TraceLog.exitLog();
        return state;
    }

    /**
     * @brief This method returns the vehicle configurations
     * @return VehicleConfig : vehicle configuration
     */
    public VehicleConfig getVehicleConfiguration() {
        TraceLog.entryLog();
        VehicleConfig vehicleConfig = mMediaConfigManager.getVehicleConfiguration();
        TraceLog.exitLog();
        return vehicleConfig;
    }

    /**
     * @brief Method to show projection for device mirroring screen.
     */
    public void showProjection() {
        TraceLog.entryLog();
        String serviceType = getActiveProjectionServiceType();
        if (!TextUtils.equals(serviceType, Constants.ServiceType.INVALID)) {
            ISourceBase sourceManager = mSourceFactory.getSourceManager(serviceType);
            if (sourceManager instanceof IProjectionInterface) {
                ((IProjectionInterface) sourceManager).showProjection();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "Show projection, Projection Source Manager is null");
            }
        } else {
            TraceLog.log(TAG, "Projection device is not connected");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method that must be invoked if projection type if not car Play.
     */
    public void hidPlay() {
        TraceLog.entryLog();
        String serviceType = getActiveProjectionServiceType();
        if (!TextUtils.equals(serviceType, Constants.ServiceType.INVALID)) {
            ISourceBase sourceManager = mSourceFactory.getSourceManager(serviceType);
            if (sourceManager != null && (sourceManager instanceof IProjectionInterface)) {
                ((IProjectionInterface) sourceManager).hidPlay();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "hidPlay Projection Source Manager is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to get the last attached devicetype in specified Source.
     * @param sourceType : Source Type.
     * @return : connected deviceType.
     */
    public int getLastAttachedDeviceType(int sourceType) {
        TraceLog.entryLog();
        int deviceType = Constants.DeviceType.NONE;
        if (sourceType == USB1) {
            deviceType = mMediaServiceSharedPrefs.getSharedPrefInt(
                    Constants.SharedPrefKeys.PREF_KEY_LAST_USB1_DEV_TYPE, Constants.DeviceType.NONE);
        } else if (sourceType == USB2) {
            deviceType = mMediaServiceSharedPrefs.getSharedPrefInt(
                    Constants.SharedPrefKeys.PREF_KEY_LAST_USB2_DEV_TYPE, Constants.DeviceType.NONE);
        } else if (sourceType == CP_PROJECTION || sourceType == AA_PROJECTION
                    || sourceType == CL_PROJECTION) {
            deviceType = mMediaServiceSharedPrefs.getSharedPrefInt(
                    Constants.SharedPrefKeys.PREF_KEY_LAST_PROJECTION_DEV_TYPE, Constants.DeviceType.NONE);
        } else {
            TraceLog.log(Log.WARN, TAG, "Invalid source type");
        }
        TraceLog.log(Log.INFO, TAG, "deviceType : " + deviceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_GET_LAST_ATTACHED_DEV_TYPE, deviceType);
        TraceLog.exitLog();
        return deviceType;
    }


    /**
     * @brief Method to get emergency call status.
     */
    public int getEmergencyCallStatus() {
        TraceLog.entryLog();
        int emergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;
        if (mSourceFactory != null) {
            ISourceBase sourceManager = mSourceFactory.getSourceManager(Constants.ServiceType.BTA);
            if (sourceManager != null) {
                emergencyCallStatus = sourceManager.getEmergencyCallInstantStatus();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_GET_EMGNCY_CALL_STATUS, emergencyCallStatus);
                TraceLog.log(Log.INFO, TAG, "getEmergencyCallStatus" + emergencyCallStatus);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaServiceMgr: getEmergencyCallStatus source factory is null");
            TraceLog.log(Log.INFO, TAG, "getEmergencyCallStatus source factory is null");
        }
        TraceLog.exitLog();
        return emergencyCallStatus;
    }

    /**
     * @brief Method to get emergency call instant status.
     */
    public int getEmergencyCallInstantStatus() {
        TraceLog.entryLog();
        int emergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;
        if (mSourceFactory != null) {
            ISourceBase sourceManager = mSourceFactory.getSourceManager(Constants.ServiceType.BTA);
            if (sourceManager != null) {
                emergencyCallStatus = sourceManager.getEmergencyCallInstantStatus();
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_GET_EMGNCY_CALL_INSTANT_STATUS, emergencyCallStatus);
                TraceLog.log(Log.INFO, TAG, "getEmergencyCallStatus" + emergencyCallStatus);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaServiceMgr: getEmergencyCallInstantStatus source factory is null");
            TraceLog.log(Log.INFO, TAG, "getEmergencyCallInstantStatus source factory is null");
        }
        TraceLog.exitLog();
        return emergencyCallStatus;
    }


    /**
     * @brief Method to show function not available popup during emergency call.
     * @param moduleType : Source Type.
     */
    public void showEmergencyCallActivePopup(int moduleType) {
        TraceLog.entryLog();
        if (mSourceFactory != null) {
            ISourceBase sourceManager = mSourceFactory.getSourceManager(Constants.ServiceType.BTA);
            if (sourceManager != null) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SHOW_EMERGENCY_CALL_POPUP, moduleType);
                TraceLog.log(Log.INFO, TAG, "showEmergencyCallActivePopup" + moduleType);
                sourceManager.showEmergencyCallActivePopup(moduleType);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "showEmergencyCallActivePopup source factory is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current USB device type.
     * @param sourceType : source type
     */
    public int getUsbDeviceType(int sourceType) {
        int deviceType = mMediaCommonData.getUsbDeviceType(sourceType);
        TraceLog.log(Log.INFO, TAG, "deviceType : " + deviceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_GET_USB_DEV_TYPE, deviceType);
        return deviceType;
    }

    /**
     * @brief Method to handle mute on MuteState Changed event.
     * @param muteState : Mute state
     */
    public void handleMute(int muteState) {
        TraceLog.entryLog();
        if (!isMediaServiceReady() || shouldBlockActionOnECall()) {
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_HANDLE_MUTE_MEDIA_SRV_NOT_READY);
            return;
        }
        TraceLog.log(Log.INFO, TAG, "mute state: " + muteState);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_HANDLE_MUTE_STATE, muteState);
        int currentSource = getCurrentSource();
        String serviceType = convertSourceTypeToServiceType(currentSource);
        if (isMediaSource(currentSource) && !isProjection(serviceType)) {
            int deviceType = getUsbDeviceType(currentSource);
            TraceLog.log(Log.INFO, TAG, "deviceType: " + deviceType);
            boolean playStatus = getPlayStatus();
            TraceLog.log(Log.INFO, TAG, "playStatus: " + playStatus);
            int lastPauseState = getLastUserPauseState(currentSource);
            TraceLog.log(Log.INFO, TAG, "lastPauseState: " + lastPauseState);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_HANDLE_MUTE_PL_STATUS, playStatus);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_HANDLE_MUTE_DEV_TYPE_AND_LAST_PAUSE_STATE,
                    new Integer[]{deviceType, lastPauseState});
            if (playStatus && muteState == AudioModeManager.MUTE_ON
                    && deviceType != Constants.DeviceType.IPOD
                    && lastPauseState == Constants.UserPauseState.OFF) {
                mSourceManager.pause();
            } else if (!playStatus && muteState == AudioModeManager.MUTE_OFF
                    && lastPauseState == Constants.UserPauseState.OFF
                    && (deviceType != Constants.DeviceType.IPOD
                    || (mSourceAction == AudioModeManager.ACTION_RESUME))
                    && mSourceAction != AudioModeManager.ACTION_PAUSE) {
                mSourceManager.play();
            } else {
                TraceLog.log(Log.WARN, TAG, "Invalid mute state");
            }

        } else if (currentSource == Constants.SourceType.RADIO_FM
                || currentSource == Constants.SourceType.RADIO_AM
                || currentSource == Constants.SourceType.DAB) {
            TraceLog.log(Log.INFO, TAG, "muteState: " + muteState);
            if (muteState == AudioModeManager.MUTE_ON) {
                mSourceManager.radioMute(muteState);
            } else if (muteState == AudioModeManager.MUTE_OFF) {
                mSourceManager.play();
            } else {
                TraceLog.log(Log.WARN, TAG, "Invalid mute state");
            }

        } else {
            TraceLog.log(Log.INFO, TAG, "current source is not media" + currentSource);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_HANDLE_MUTE_NOT_MEDIA_CRNT_SRC, currentSource);
        }

        if (mSourceNotifications != null) {
            mSourceNotifications.notifyMuteState(muteState);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify the volume change state
     * @param volumeGroup : volume group
     * @param volumeLevel : volume level
     */
    public void notifyVolumeChange(int volumeGroup, int volumeLevel) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyVolumeChange(volumeGroup, volumeLevel);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get media source status
     * @param sourceType : source type
     * @return boolean : media source status
     */
    private boolean isMediaSource(int sourceType) {
        TraceLog.entryLog();

        boolean isMediaSource = false;
        switch (sourceType) {
            case USB1:
            case USB2:
            case BTA:
            case AUX:
            case CP_PROJECTION:
            case AA_PROJECTION:
            case CL_PROJECTION:
            case ALEXA:
                isMediaSource = true;
                break;

            default:
                TraceLog.log(Log.INFO, TAG, "Not Media source");
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_NOT_MEDIA_SRC);
                break;

        }
        TraceLog.log(Log.INFO, TAG, "isMediaSource : " + isMediaSource);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_IS_MEDIA_SRC, isMediaSource);
        TraceLog.exitLog();
        return isMediaSource;
    }

    /**
     * @brief Method to convert service type to source type.
     * @param serviceType : service type
     * @return int : Source type.
     */
    private int convertServiceTypeToSourceType(String serviceType) {
        TraceLog.entryLog();
        int sourceType = NONE;
        if (!TextUtils.isEmpty(serviceType)) {
            if (serviceType.contains(Constants.ServiceType.USB_MSC1)
                    || serviceType.contains(Constants.ServiceType.USB_MTP1)
                    || serviceType.contains(Constants.ServiceType.IPOD1)
                    || serviceType.contains(Constants.ServiceType.USB_PROJECTION1)) {
                sourceType = USB1;

            } else if (serviceType.contains(Constants.ServiceType.USB_MSC2)
                    || serviceType.contains(Constants.ServiceType.USB_MTP2)
                    || serviceType.contains(Constants.ServiceType.IPOD2)
                    || serviceType.contains(Constants.ServiceType.USB_PROJECTION2)) {
                sourceType = USB2;
            } else if (serviceType.equals(Constants.ServiceType.BTA)) {
                sourceType = BTA;
            } else if (serviceType.equals(Constants.ServiceType.AUX)) {
                sourceType = AUX;
            } else if (serviceType.equals(Constants.ServiceType.AM)) {
                sourceType = RADIO_AM;
            } else if (serviceType.equals(Constants.ServiceType.FM)) {
                sourceType = RADIO_FM;
            } else if (serviceType.equals(Constants.ServiceType.SIRIUSXM)) {
                sourceType = SIRIUS_XM;
            } else if (serviceType.equals(Constants.ServiceType.DAB)) {
                sourceType = DAB;
            } else if (serviceType.equals(Constants.ServiceType.CP_PROJ_SRV)) {
                sourceType = CP_PROJECTION;
            } else if (serviceType.equals(Constants.ServiceType.AA_PROJ_SRV)) {
                sourceType = AA_PROJECTION;
            } else if (serviceType.equals(Constants.ServiceType.CL_PROJ_SRV)) {
                sourceType = CL_PROJECTION;
            } else if (serviceType.equals(Constants.ServiceType.ALEXA)) {
                sourceType = ALEXA;
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_INVALD_SRC_TYPE);
            }
        } else {
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_INVALD_SRC_TYPE);
        }
        TraceLog.log(Log.INFO, TAG, "convertServiceTypeToSourceType sourceType: " + sourceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SRC_TYPE, sourceType);
        TraceLog.exitLog();
        return  sourceType;
    }

    /**
     * @brief Method to convert source type to service type.
     * @param sourceType : source Type
     * @return int : Service type.
     */
    public String convertSourceTypeToServiceType(int sourceType) {
        TraceLog.entryLog();
        String serviceType = Constants.ServiceType.INVALID;
        switch (sourceType) {
            case USB1:
                int usb1DeviceType = mMediaCommonData.getUsbDeviceType(USB1);
                if (usb1DeviceType == Constants.DeviceType.MTP) {
                    serviceType = mMediaCommonData.validateUsbServiceType(
                            Constants.ServiceType.USB_MTP1);
                } else if (usb1DeviceType == Constants.DeviceType.IPOD) {
                    serviceType = mMediaCommonData.validateUsbServiceType(
                            Constants.ServiceType.IPOD1);
                } else if (usb1DeviceType == Constants.DeviceType.PROJECTION_WIRED_AA
                        || usb1DeviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                        || usb1DeviceType == Constants.DeviceType.PROJECTION_WIRED_CL) {
                    serviceType = Constants.ServiceType.USB_PROJECTION1;
                } else {
                    serviceType = mMediaCommonData.validateUsbServiceType(
                            Constants.ServiceType.USB_MSC1);
                }
                break;
            case USB2:
                int usb2DeviceType = mMediaCommonData.getUsbDeviceType(USB2);
                if (usb2DeviceType == Constants.DeviceType.MTP) {
                    serviceType = mMediaCommonData.validateUsbServiceType(
                            Constants.ServiceType.USB_MTP2);
                } else if (usb2DeviceType == Constants.DeviceType.IPOD) {
                    serviceType = mMediaCommonData.validateUsbServiceType(
                            Constants.ServiceType.IPOD2);
                } else if (usb2DeviceType == Constants.DeviceType.PROJECTION_WIRED_AA
                        || usb2DeviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                        || usb2DeviceType == Constants.DeviceType.PROJECTION_WIRED_CL) {
                    serviceType = Constants.ServiceType.USB_PROJECTION2;
                } else {
                    serviceType = mMediaCommonData.validateUsbServiceType(
                            Constants.ServiceType.USB_MSC2);
                }
                break;
            case BTA:
                serviceType = Constants.ServiceType.BTA;
                break;
            case AUX:
                serviceType = Constants.ServiceType.AUX;
                break;
            case RADIO_AM:
                serviceType = Constants.ServiceType.AM;
                break;
            case RADIO_FM:
                serviceType = Constants.ServiceType.FM;
                break;
            case SIRIUS_XM:
                serviceType = Constants.ServiceType.SIRIUSXM;
                break;
            case CP_PROJECTION:
                serviceType = Constants.ServiceType.CP_PROJ_SRV;
                break;
            case AA_PROJECTION:
                serviceType = Constants.ServiceType.AA_PROJ_SRV;
                break;
            case CL_PROJECTION:
                serviceType = Constants.ServiceType.CL_PROJ_SRV;
                break;
            case DAB:
                serviceType = Constants.ServiceType.DAB;
                break;
            case ALEXA:
                serviceType = Constants.ServiceType.ALEXA;
                break;
            default:
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_INVALD_SRC_TYPE);
                break;
        }
        TraceLog.log(Log.INFO, TAG, "serviceType: " + serviceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SRV_TYPE, serviceType);
        TraceLog.exitLog();
        return  serviceType;
    }

    /**
     * @brief Converts the service type to device type.
     * @param serviceType : Service type
     * @return int : Device type.
     */
    private int convertServiceTypeToDeviceType(String serviceType) {
        TraceLog.entryLog();
        int deviceType = Constants.DeviceType.NONE;
        if (!TextUtils.isEmpty(serviceType)) {
            ISourceBase sourceManager = mSourceFactory.getSourceManager(serviceType);
            if (sourceManager != null) {
                deviceType = sourceManager.getDeviceType();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "convertServiceTypeToDeviceType Source Manager is null");
            }
        }
        TraceLog.log(Log.INFO, TAG, "serviceType: " + serviceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SRV_TYPE, serviceType);
        TraceLog.exitLog();
        return  deviceType;
    }

    /**
     * @brief Method to get the last valid service type.
     * @param receivedServiceType : Service type
     * @param lastSourceType : source type
     * @return int : valid Service type
     */
    private String getLastValidServiceType(String receivedServiceType, int lastSourceType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "receivedServiceType: " + receivedServiceType);
        TraceLog.log(Log.INFO, TAG, "lastSourceType: " + lastSourceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_LAST_VALID_SRV_TYPE,
                "receivedServiceType : " + receivedServiceType
                        + ", lastSourceType :" + lastSourceType
                        + ", mIsStartUpSourceSet :" + mIsStartUpSourceSet);
        String lastActiveServiceType = getLastActiveServiceType();
        String lastValidServiceType = Constants.ServiceType.INVALID;
        if (!TextUtils.isEmpty(receivedServiceType)) {
            if (receivedServiceType.contains(Constants.ServiceType.USB_MSC1)
                    || receivedServiceType.contains(Constants.ServiceType.USB_MTP1)
                    || receivedServiceType.contains(Constants.ServiceType.IPOD1)
                    || receivedServiceType.contains(Constants.ServiceType.USB_PROJECTION1)) {

                mUsb1ServiceCount++;
                if (lastSourceType == USB1 && !mIsStartUpSourceSet) {
                    if (getDeviceConnectionStatus(lastActiveServiceType)
                            == Constants.ConnectionStatus.CONNECTED) {
                        lastValidServiceType = lastActiveServiceType;
                    } else if (mUsb1ServiceCount == mSourceFactory.getUsbServiceCount(USB1)) {
                        lastValidServiceType = getActiveUsbServiceType(USB1);
                    } else {
                        //Do nothing
                    }
                }

            } else if (receivedServiceType.contains(Constants.ServiceType.USB_MSC2)
                    || receivedServiceType.contains(Constants.ServiceType.USB_MTP2)
                    || receivedServiceType.contains(Constants.ServiceType.IPOD2)
                    || receivedServiceType.contains(Constants.ServiceType.USB_PROJECTION2)) {

                mUsb2ServiceCount++;
                if (lastSourceType == USB2 && !mIsStartUpSourceSet) {
                    if (getDeviceConnectionStatus(lastActiveServiceType)
                            == Constants.ConnectionStatus.CONNECTED) {
                        lastValidServiceType = lastActiveServiceType;
                    } else if (mUsb2ServiceCount == mSourceFactory.getUsbServiceCount(USB2)) {
                        lastValidServiceType = getActiveUsbServiceType(USB2);
                    } else {
                        //Do nothing
                    }
                }

            } else if (receivedServiceType.equals(Constants.ServiceType.AM)
                    || receivedServiceType.equals(Constants.ServiceType.FM)
                    || receivedServiceType.equals(Constants.ServiceType.SIRIUSXM)
                    || receivedServiceType.equals(Constants.ServiceType.DAB))  {
                if (lastSourceType == convertServiceTypeToSourceType(receivedServiceType)) {
                    lastValidServiceType = receivedServiceType;
                }
            } else if (receivedServiceType.equals(Constants.ServiceType.AUX)) {
                if (lastSourceType == Constants.SourceType.AUX) {
                    lastValidServiceType = receivedServiceType;
                }
            } else if (receivedServiceType.equals(Constants.ServiceType.BTA)) {
                if (lastSourceType == Constants.SourceType.BTA) {
                    lastValidServiceType = receivedServiceType;
                }
            } else if (receivedServiceType.equals(Constants.ServiceType.CP_PROJ_SRV)) {
                if (lastSourceType == Constants.SourceType.CP_PROJECTION) {
                    lastValidServiceType = receivedServiceType;
                }
            } else if (receivedServiceType.equals(Constants.ServiceType.AA_PROJ_SRV)) {
                if (lastSourceType == Constants.SourceType.AA_PROJECTION) {
                    lastValidServiceType = receivedServiceType;
                }
            } else if (receivedServiceType.equals(Constants.ServiceType.CL_PROJ_SRV)) {
                if (lastSourceType == Constants.SourceType.CL_PROJECTION) {
                    lastValidServiceType = receivedServiceType;
                }
            } else if (receivedServiceType.equals(Constants.ServiceType.ALEXA)) {
                if (lastSourceType == Constants.SourceType.ALEXA) {
                    lastValidServiceType = receivedServiceType;
                }
            } else {
                mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_INVALD_SRC_TYPE);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "getLastValidServiceType Invalid service type");
        }
        TraceLog.log(Log.INFO, TAG, "lastValidServiceType: " + lastValidServiceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_MODIFIED_LAST_VALID_SRV_TYPE,
                lastValidServiceType);
        TraceLog.exitLog();
        return lastValidServiceType;
    }

    /**
     * @brief This function is for setting the last source
     * @param newSource : source to be changed
     * @param serviceType : service type
     */
    private void setLastSource(int newSource, String serviceType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "newSource : " + newSource);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_NEW_SRC, newSource);
        mMediaCommonData.setLastActiveServiceTypeToSharedPref(serviceType);
        int result = mPersonalAccManager.setLastSource(newSource);
        TraceLog.log(Log.INFO, TAG, "setLastSource result : " + result);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_LAST_SRC_UPDATED_IN_DB, result);
        resetSeekStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief To set device memory count in DB
     * @param sourceType : new source type
     */
    private void setDeviceMemoryCount(int sourceType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "new connected sourceType: " + sourceType);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_MEMORY_SRC_TYPE, sourceType);
        if (sourceType == Constants.SourceType.USB1 || sourceType == Constants.SourceType.USB2) {
            mMemoryCount = mDatabaseManager.getDeviceMemoryInsertions(sourceType);
            mMemoryCount++;
            TraceLog.log(Log.INFO, TAG, "mMemoryCount: " + mMemoryCount);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_MEMORY_COUNT, mMemoryCount);
            mDatabaseManager.setDeviceMemoryInsertions(sourceType, mMemoryCount);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register external input key listener if not already registered.
     * @param sourceType : new source type
     */
    private void registerExternalInputKeyServiceListener(int sourceType) {
        TraceLog.entryLog();
        unregisterExternalInputKeyServiceListener();
        if (isMediaSource(sourceType)) {
            mMediaExternalKeyManager.registerSeekUpDownKeyListener(EKeyPriority.PRIORITY_RESIDENT);
            mMediaExternalKeyManager.registerTuneScrollKeyListener(EKeyPriority.PRIORITY_RESIDENT);
            if (mMediaConfigManager != null && mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                mMediaExternalKeyManager.registerLeftRightKeyListener(EKeyPriority.PRIORITY_RESIDENT);
            }
            mIsExternalInputKeyRegistered = true;
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_EXTERNAL_INPUT_KEY_REGISTERED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle mode advance key
     * @param value : value
     * @param priority : priority
     */
    private void handleModeAdvanceKey(int value, int priority) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "handleModeAdvanceKey value : " + value);
        TraceLog.log(Log.INFO, TAG, "handleModeAdvanceKey priority : " + priority);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SRC_ADVANCE_KEY_VALUES,
                new Integer[]{value, priority});
        if (value == EKeyAction.PRESS) {
            List<Integer> sourceAdvanceList = new ArrayList<>();
            //Add favourite list items to the source advance list
            int[] favouriteSources = getFavoriteSources(CONST_FALSE);
            int favouriteIndex;
            if (favouriteSources != null) {
                for (favouriteIndex = 0; favouriteIndex < favouriteSources.length; favouriteIndex++) {
                    if (favouriteSources[favouriteIndex] != NONE) {
                        sourceAdvanceList.add(favouriteSources[favouriteIndex]);
                    }
                }
            }
            //Add source list items to the source advance list
            int[] sourceItems = getSourceItems(CONST_FALSE);
            int sourceItemsIndex;
            if (sourceItems != null) {
                for (sourceItemsIndex = 0; sourceItemsIndex < sourceItems.length; sourceItemsIndex++) {
                    if (sourceItems[sourceItemsIndex] != NONE) {
                        sourceAdvanceList.add(sourceItems[sourceItemsIndex]);
                    }
                }
            }
            //Removes duplicate source from the array.
            Set<Integer> sources = new LinkedHashSet<>(sourceAdvanceList);
            sourceAdvanceList.clear();
            sourceAdvanceList.addAll(sources);
            if (getSourceStateInfo() != null
                    && sourceAdvanceList.contains(getSourceStateInfo().getSourceType())) {
                int currentActiveSource = getSourceStateInfo().getSourceType();
                int currentActiveSourceIndex = sourceAdvanceList.indexOf(currentActiveSource);
                mCurrentSourceAdvanceIndex = currentActiveSourceIndex;
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SRC_ADVANCE_LIST_LOG,
                        sourceAdvanceList.toString());
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SRC_HANDLE_MODE_KEY_VALUES,
                        " currentActiveSourceIndex : "
                                + currentActiveSourceIndex
                                + "currentActiveSource :" + currentActiveSource);
                TraceLog.log(Log.INFO, Constants.TAG, "currentActiveSourceIndex : "
                        + currentActiveSourceIndex + "mCurrentSourceAdvanceIndex :"
                        + mCurrentSourceAdvanceIndex);
            }
            mCurrentSourceAdvanceIndex++;
            if (mCurrentSourceAdvanceIndex >= sourceAdvanceList.size()) {
                mCurrentSourceAdvanceIndex = 0;
            }

            TraceLog.log(Log.INFO, Constants.TAG, "mCurrentSourceAdvanceIndex : "
                    + mCurrentSourceAdvanceIndex);

            while (mCurrentSourceAdvanceIndex < sourceAdvanceList.size()) {
                int nextSourceType = sourceAdvanceList.get(mCurrentSourceAdvanceIndex);
                String nextServiceType = convertSourceTypeToServiceType(nextSourceType);
                int connectionStatus = getDeviceConnectionStatus(nextServiceType);
                TraceLog.log(Log.INFO, Constants.TAG, "connection status : "
                        + connectionStatus);

                int currentActiveSource = getSourceStateInfo().getSourceType();
                TraceLog.log(Log.INFO, Constants.TAG, "currentActiveSource : "
                        + currentActiveSource);
                boolean shouldProjectionSkip = isProjection(nextServiceType) && mIsProjectionPlayRequested;
                if (((isMediaSource(nextSourceType) && connectionStatus == Constants.ConnectionStatus.CONNECTED)
                        || connectionStatus == Constants.ConnectionStatus.NOT_SUPPORTED)
                        && currentActiveSource != nextSourceType
                        && (!TextUtils.equals(nextServiceType, Constants.ServiceType.USB_PROJECTION1)
                        && !TextUtils.equals(nextServiceType, Constants.ServiceType.USB_PROJECTION2))
                        && !shouldProjectionSkip) {
                    TraceLog.log(Log.INFO, Constants.TAG,
                            "source change requested nextSourceType : " + nextSourceType);
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SRC_ADVANCE_LIST_DETAILS,
                            new Integer[]{nextSourceType, mCurrentSourceAdvanceIndex});
                    if (isProjection(nextServiceType)) {
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SRC_ADVANCE_LIST_LOG,
                                sourceAdvanceList.toString());
                        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SRC_ADVANCE_PROJ_STATUS_PLAY,
                                mIsProjectionPlayRequested);
                        TraceLog.log(Log.INFO, TAG, "projectionServiceType mIsProjectionPlayRequested "
                                + mIsProjectionPlayRequested);
                        if (!mIsProjectionPlayRequested) {
                            requestProjectionSourceChangeStart(nextServiceType, Constants.CONST_FALSE);
                        }
                    } else if (TextUtils.equals(nextServiceType, Constants.ServiceType.ALEXA)) {
                        mIsProjectionPlayRequested = false;
                        requestAlexaSourceChangeStart(nextServiceType, Constants.CONST_FALSE);
                    } else {
                        mIsProjectionPlayRequested = false;
                        mMediaAudioManager.switchAudioFocus(nextServiceType);
                    }
                    break;
                } else {
                    TraceLog.log(Log.INFO, Constants.TAG, "Source not connected so skipping to next");
                    mCurrentSourceAdvanceIndex++;
                    if (mCurrentSourceAdvanceIndex >= sourceAdvanceList.size()) {
                        mCurrentSourceAdvanceIndex = 0;
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister external input keys for
     *      tune knob scroll and seek up/down key.
     */
    private void unregisterExternalInputKeyServiceListener() {
        TraceLog.entryLog();
        if (mIsExternalInputKeyRegistered) {
            mMediaExternalKeyManager.unregisterSeekUpDownKeyListener();
            mMediaExternalKeyManager.unregisterTuneScrollKeyListener();
            if (mMediaConfigManager != null && mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                mMediaExternalKeyManager.unRegisterLeftRightKeyListener();
            }
            mIsExternalInputKeyRegistered = false;
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_EXTERNAL_INPUT_KEY_UNREGISTERED);
        } else {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_EXTERNAL_INPUT_KEY_ALREADY_UNREGISTERED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle seek up key
     * @param value : value
     * @param priority : priority
     */
    private void handleSeekUpKey(int value, int priority) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "handleSeekUpKeyvalue : " + value);
        TraceLog.log(Log.INFO, TAG, "handleSeekUpKey priority : " + priority);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SEEK_UP_KEY_VALUES,
                new Integer[]{value, priority});
        if (mSourceManager != null) {
            int connectionStatus = mSourceManager.getConnectionStatus(mContext);
            if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
                if (value == EKeyAction.SHORT_PRESS) {
                    TraceLog.log(Log.INFO, TAG, "Skip to next");
                    skip(Constants.SkipDirection.NEXT, Constants.DEFAULT_INT_VALUE_ONE);
                } else if (value == EKeyAction.LONG_PRESS) {
                    mIsLongPressEnabled = true;
                    TraceLog.log(Log.INFO, TAG, "Seeking forward start");
                    SeekInfo seekInfo = new SeekInfo(Constants.SeekStatus.SEEK_START,
                            Constants.SeekDirection.FAST_FORWARD);
                    seek(seekInfo);
                } else if (value == EKeyAction.RELEASE) {
                    if (mIsLongPressEnabled) {
                        mIsLongPressEnabled = false;
                        TraceLog.log(Log.INFO, TAG, "Seeking forward  stop ");
                        SeekInfo seekInfo = new SeekInfo(Constants.SeekStatus.SEEK_STOP,
                                Constants.SeekDirection.FAST_FORWARD);
                        seek(seekInfo);
                    }
                } else {
                    TraceLog.log(Log.ERROR, TAG, "Invalid key action");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "current source is not connected");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "handleSeekUpKey SourceManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle seek down key
     * @param value : value
     * @param priority : priority
     */
    private void handleSeekDownKey(int value, int priority) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "handleSeekDownKey value : " + value);
        TraceLog.log(Log.INFO, TAG, "handleSeekDownKey priority : " + priority);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SEEK_DOWN_KEY_VALUES,
                new Integer[]{value, priority});
        if (mSourceManager != null) {
            int connectionStatus = mSourceManager.getConnectionStatus(mContext);
            if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
                if (value == EKeyAction.SHORT_PRESS) {
                    TraceLog.log(Log.INFO, TAG, "Skip to previous");
                    skip(Constants.SkipDirection.PREV, Constants.DEFAULT_INT_VALUE_ONE);
                } else if (value == EKeyAction.LONG_PRESS) {
                    mIsLongPressEnabled = true;
                    TraceLog.log(Log.INFO, TAG, "Seeking rewind start");
                    SeekInfo seekInfo = new SeekInfo(Constants.SeekStatus.SEEK_START,
                            Constants.SeekDirection.FAST_REWIND);
                    seek(seekInfo);
                } else if (value == EKeyAction.RELEASE) {
                    if (mIsLongPressEnabled) {
                        mIsLongPressEnabled = false;
                        TraceLog.log(Log.INFO, TAG, "Seeking rewind  stop ");
                        SeekInfo seekInfo = new SeekInfo(Constants.SeekStatus.SEEK_STOP,
                                Constants.SeekDirection.FAST_REWIND);
                        seek(seekInfo);
                    }
                } else {
                    TraceLog.log(Log.ERROR, TAG, "Invalid key action");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "current source is not connected");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "handleSeekDownKey SourceManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle tune scroll key
     * @param value : value
     * @param priority : priority
     */
    private void handleTuneScrollKey(int value, int priority) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "handleTuneScrollKey value : " + value);
        TraceLog.log(Log.INFO, TAG, "handleTuneScrollKey priority : " + priority);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_TUNE_SCROLL_VALUES,
                new Integer[]{value, priority});
        if (mSourceManager != null) {
            int connectionStatus = mSourceManager.getConnectionStatus(mContext);
            if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
                if (value < Constants.DEFAULT_INT_VALUE_ZERO) {
                    TraceLog.log(Log.INFO, TAG, "Skip to previous times: " + value);
                    skip(Constants.SkipDirection.PREV, Math.abs(value));
                } else if (value > Constants.DEFAULT_INT_VALUE_ZERO) {
                    TraceLog.log(Log.INFO, TAG, "Skip to next times: " + value);
                    skip(Constants.SkipDirection.NEXT, Math.abs(value));
                } else {
                    TraceLog.log(Log.ERROR, TAG, "Invalid value");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "current source is not connected");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "handleTuneScrollKey SourceManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set last pause state.
     * @param source : source Id
     * @param lastPauseState : Last pause state
     */
    private void setLastPauseState(int source, int lastPauseState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "source : " + source);
        TraceLog.log(Log.INFO, TAG, "lastPauseState : " + lastPauseState);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SET_LAST_PAUSE_STATE_SRC,
                new Integer[]{lastPauseState, source});
        if (isMediaSource(source)) {
            mDatabaseManager.setLastUserPauseState(source, lastPauseState);
        } else {
            TraceLog.log(Log.INFO, TAG, "Not media source!!!");
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_SET_LAST_PAUSE_STATE_NOT_MEDIA_SRC);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get last pause state by user.
     * @return int : last user pause state
     */
    private int getLastUserPauseState(int source) {
        TraceLog.entryLog();
        int lastPauseState = Constants.UserPauseState.OFF;
        if (isMediaSource(source)) {
            lastPauseState = mDatabaseManager.getLastUserPauseState(source);
        }
        TraceLog.log(Log.INFO, TAG, "lastPauseState : " + lastPauseState);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_GET_LAST_USER_PAUSE_STATE, lastPauseState);
        TraceLog.exitLog();
        return lastPauseState;
    }

    /**
     * @brief Method to  get available shortcuts.
     * @return list of shortcuts
     */
    public List<ShortcutData> getShortcuts() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPersonalAccManager.getShortcutList(CONST_TRUE);
    }

    /**
     * @brief Method to add shortcut to the table.
     * @param shortcutId : shortcut id.
     * @param shortcutType : sourceType.
     * @param widgetSize : widgetSize.
     */
    public void addShortcutId(String shortcutId, int shortcutType, String widgetSize) {
        TraceLog.entryLog();
        mPersonalAccManager.addShortCut(shortcutId, shortcutType, widgetSize);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove shortcut from the list.
     * @param shortcutId : shortcut id.
     */
    public void removeShortcut(String shortcutId) {
        TraceLog.entryLog();
        mPersonalAccManager.removeShortCut(shortcutId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method which is used to update the elapsed time to DB
     */
    public float updateElapsedTime() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mSourceManager.updateElapsedTimeToDb();
    }

    /**
     * @brief Function to get root folder size based on number of partitions
     * @return int : partition size
     */
    public int getRootFolderListSize() {
        TraceLog.entryLog();
        int itemSize = 0;
        if (isMediaServiceReady()) {
            ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
            if (sourceBrowse != null) {
                itemSize = sourceBrowse.getRootFolderListSize();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager getRootFolderListSize sourceBrowse");
            }
        }
        TraceLog.exitLog();
        return itemSize;
    }

    /**
     * @brief Function to select root folder item from multi partition
     * @param index : index of partition
     */
    public void selectRootFolderItem(int index) {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
            if (sourceBrowse != null) {
                sourceBrowse.selectRootFolderItem(index);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager selectRootFolderItem sourceBrowse");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the status of current playing list
     * @param browseContext : browse context
     * @return boolean : current playing list status
     */
    public boolean isCurrentPlayingList(BrowseContext browseContext) throws RemoteException {
        TraceLog.entryLog();
        boolean status = false;
        if (isMediaServiceReady()) {
            ISourceBase.ISourceBrowse sourceBrowse = mSourceManager.getSourceBrowse();
            if (sourceBrowse != null) {
                status = sourceBrowse.isCurrentPlayingList(browseContext);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager isCurrentPlayingList sourceBrowse");
            }
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to notify ipod A2dp connection status
     * @param port : A2dpconnected Usb port
     * @param connectionStatus : A2dp connection status.
     */
    public void notifyA2dpConnectionStatus(String port, int connectionStatus) {
        TraceLog.entryLog();
        ISourceBase sourceManager = mSourceFactory.getSourceManager(Constants.ServiceType.BTA);
        sourceManager.notifyA2dpConnectionStatus(port, connectionStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify A2dp status to HMI
     * @param a2dpConnStatus : A2dp connection status.
     * @param sourceType : A2dpconnected Usb source type
     */
    public void notifyA2dpStatusToHmi(int a2dpConnStatus, int sourceType) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyA2dpChange(a2dpConnStatus, sourceType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get active projection service type
     * @return String : projection service type
     */
    public String getActiveProjectionServiceType() {
        TraceLog.entryLog();
        String projectionServiceType = Constants.ServiceType.INVALID;
        if (convertServiceTypeToDeviceType(Constants.ServiceType.CP_PROJ_SRV)
                != Constants.DeviceType.NONE) {
            projectionServiceType = Constants.ServiceType.CP_PROJ_SRV;
        } else if (convertServiceTypeToDeviceType(Constants.ServiceType.AA_PROJ_SRV)
                != Constants.DeviceType.NONE) {
            projectionServiceType = Constants.ServiceType.AA_PROJ_SRV;
        } else if (convertServiceTypeToDeviceType(Constants.ServiceType.CL_PROJ_SRV)
                != Constants.DeviceType.NONE) {
            projectionServiceType = Constants.ServiceType.CL_PROJ_SRV;
        } else {
            TraceLog.log(Log.ERROR, TAG, "Invalid service type");
        }
        TraceLog.log(Log.INFO, TAG, "projectionServiceType : " + projectionServiceType);
        TraceLog.exitLog();
        return projectionServiceType;
    }

    /**
     * @brief Method to get active usb service type
     * @param sourceType : source type
     * @return String : projection service type
     */
    public String getActiveUsbServiceType(int sourceType) {
        TraceLog.entryLog();
        String activeUsbServiceType;
        if (sourceType == USB1) {
            if (getDeviceConnectionStatus(
                    mMediaCommonData.validateUsbServiceType(Constants.ServiceType.IPOD1))
                    == Constants.ConnectionStatus.CONNECTED) {
                activeUsbServiceType = mMediaCommonData.validateUsbServiceType(
                        Constants.ServiceType.IPOD1);
            } else if (getDeviceConnectionStatus(
                    mMediaCommonData.validateUsbServiceType(Constants.ServiceType.USB_MTP1))
                    == Constants.ConnectionStatus.CONNECTED) {
                activeUsbServiceType = mMediaCommonData.validateUsbServiceType(
                        Constants.ServiceType.USB_MTP1);
            } else if (getDeviceConnectionStatus(
                    mMediaCommonData.validateUsbServiceType(Constants.ServiceType.USB_PROJECTION1))
                    == Constants.ConnectionStatus.CONNECTED) {
                activeUsbServiceType = Constants.ServiceType.USB_PROJECTION1;
            } else {
                activeUsbServiceType = mMediaCommonData.validateUsbServiceType(
                        Constants.ServiceType.USB_MSC1);
            }
        } else if (sourceType == USB2) {
            if (getDeviceConnectionStatus(
                    mMediaCommonData.validateUsbServiceType(Constants.ServiceType.IPOD2))
                    == Constants.ConnectionStatus.CONNECTED) {
                activeUsbServiceType = mMediaCommonData.validateUsbServiceType(
                        Constants.ServiceType.IPOD2);
            } else if (getDeviceConnectionStatus(
                    mMediaCommonData.validateUsbServiceType(Constants.ServiceType.USB_MTP2))
                    == Constants.ConnectionStatus.CONNECTED) {
                activeUsbServiceType = mMediaCommonData.validateUsbServiceType(
                        Constants.ServiceType.USB_MTP2);
            } else if (getDeviceConnectionStatus(
                    mMediaCommonData.validateUsbServiceType(Constants.ServiceType.USB_PROJECTION2))
                    == Constants.ConnectionStatus.CONNECTED) {
                activeUsbServiceType = Constants.ServiceType.USB_PROJECTION2;
            } else {
                activeUsbServiceType = mMediaCommonData.validateUsbServiceType(
                        Constants.ServiceType.USB_MSC2);
            }
        } else {
            activeUsbServiceType = Constants.ServiceType.INVALID;
        }
        TraceLog.exitLog();
        return activeUsbServiceType;
    }

    /**
     * @brief Method to get active projection source type
     * @return int : projection service type
     */
    public int getActiveProjectionSourceType() {
        TraceLog.entryLog();
        int projectionSourceType = convertServiceTypeToSourceType(getActiveProjectionServiceType());
        TraceLog.log(Log.INFO, TAG, "projectionSourceType : " + projectionSourceType);
        TraceLog.exitLog();
        return projectionSourceType;
    }

    /**
     * @brief Method to get active projection device type
     * @return int : projection service type
     */
    public int getActiveProjectionDeviceType() {
        TraceLog.entryLog();
        int projectionDeviceType = convertServiceTypeToDeviceType(getActiveProjectionServiceType());
        TraceLog.log(Log.INFO, TAG, "projectionDeviceType : " + projectionDeviceType);
        TraceLog.exitLog();
        return projectionDeviceType;
    }

    /**
     * @brief Method to get the status of last projection source
     * @param sourceType : source type
     * @return boolean : projection source status
     */
    public boolean isProjectionSource(int sourceType) {
        TraceLog.entryLog();
        boolean isProjectionSource = false;
        String lastServiceType = getLastActiveServiceType();
        if ((!TextUtils.isEmpty(lastServiceType)
                && !lastServiceType.equals(Constants.ServiceType.INVALID))
                && ((sourceType == Constants.SourceType.USB1
                && lastServiceType.equals(Constants.ServiceType.USB_PROJECTION1))
                || (sourceType == Constants.SourceType.USB2
                && lastServiceType.equals(Constants.ServiceType.USB_PROJECTION2))
                || (sourceType == Constants.SourceType.CP_PROJECTION
                && lastServiceType.equals(Constants.ServiceType.CP_PROJ_SRV))
                || (sourceType == Constants.SourceType.AA_PROJECTION
                && lastServiceType.equals(Constants.ServiceType.AA_PROJ_SRV))
                || (sourceType == Constants.SourceType.CL_PROJECTION
                && lastServiceType.equals(Constants.ServiceType.CL_PROJ_SRV)))) {
            isProjectionSource = true;
        }
        TraceLog.log(Log.INFO, TAG, "sourceType : " + sourceType);
        TraceLog.log(Log.INFO, TAG, "isProjectionSource : " + isProjectionSource);
        TraceLog.exitLog();
        return isProjectionSource;
    }

    /**
     * @brief Function to get projection active status
     * @return boolean : projection active status
     */
    public boolean isProjectionSourceActive() throws RemoteException {
        return ProjectionManager.isIsProjectionSourceActive();
    }

    /**
     * @brief Method to get last active service type
     * @return int : last service type
     */
    public String getLastActiveServiceType() {
        TraceLog.entryLog();
        String lastActiveServiceType = mMediaCommonData.getLastActiveServiceType();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_LAST_ACTIVE_SRV_TYPE, lastActiveServiceType);
        TraceLog.log(TAG, "lastActiveServiceType : " + lastActiveServiceType);
        TraceLog.exitLog();
        return lastActiveServiceType;
    }

    /**
     * @brief Method to start the media application.
     */
    private void startApplication() {
        TraceLog.entryLog();
        synchronized (mVehiclePowerSyncObject) {
            mIsVehiclePwrReady = true;
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MNGR_START_APP);
            if (mPowerServiceHandlerThread == null) {
                mPowerServiceHandlerThread = new HandlerThread(POWER_SERVICE_HANDLER_THREAD_NAME);
                mPowerServiceHandlerThread.start();
                mPowerServiceHandler = new Handler(mPowerServiceHandlerThread.getLooper());
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MNGR_START_APP, "Creating Thread");
                TraceLog.log(Log.INFO, TAG, "Creating Thread!");
            } else if (mPowerServiceHandlerThread.getState() == Thread.State.NEW) {
                mPowerServiceHandlerThread.start();
                mPowerServiceHandler = new Handler(mPowerServiceHandlerThread.getLooper());
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MNGR_START_APP, "Thread.State.NEW");
                TraceLog.log(Log.INFO, TAG, "Thread State = NEW");
            } else if (mPowerServiceHandlerThread.getState() == Thread.State.WAITING) {
                mPowerServiceHandler = new Handler(mPowerServiceHandlerThread.getLooper());
                TraceLog.log(Log.INFO, TAG, "Thread State = WAITING");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MNGR_START_APP, "Thread.State.WAITING");
            } else if (mPowerServiceHandlerThread.getState() == Thread.State.TERMINATED) {
                mPowerServiceHandlerThread = null;
                mPowerServiceHandlerThread = new HandlerThread(POWER_SERVICE_HANDLER_THREAD_NAME);
                mPowerServiceHandlerThread.start();
                mPowerServiceHandler = new Handler(mPowerServiceHandlerThread.getLooper());
                TraceLog.log(Log.INFO, TAG, "Thread State = TERMINATED");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MNGR_START_APP, "Thread.State.TERMINATED");
            } else {
                TraceLog.log(Log.ERROR, TAG, "Invalid handler thread state");
            }
            if (mPowerServiceHandler != null) {
                mPowerServiceHandler.post(this::startInitialization);
            } else {
                TraceLog.log(Log.ERROR, TAG, "mPowerServiceHandler is null!");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * Method to Initialize the services
     */
    private void startInitialization() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_START_APPLICATION);
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyServiceReady(false);
        }
        mMediaExternalKeyManager.registerModeAdvanceKeyListener(EKeyPriority.PRIORITY_RESIDENT);
        mFeatureSetManager.init(mContext, mFeatureSetServiceListener);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset seek status.
     */
    private void resetSeekStatus() {
        TraceLog.entryLog();
        if (mMediaIpcSrvManager != null
                && mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
            mMediaIpcSrvManager.setSeekStatus(Constants.SeekStatus.SEEK_STOP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Alexa source change
     * @param action : action
     * @param activeEntertainment : active entertainment source Id
     */
    private void handleAlexaSourceChange(int action, int activeEntertainment) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "action : " + action
                + " activeEntertainment : " + activeEntertainment);
        if (action == AudioModeManager.ACTION_STOP) {
            if (activeEntertainment != AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC) {
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_STOP_ALEXA);
                ISourceBase alexaManager = mSourceFactory.getSourceManager(Constants.ServiceType.ALEXA);
                if (alexaManager != null) {
                    alexaManager.stop();
                }
            }
        } else if (action == AudioModeManager.ACTION_START) {
            if (activeEntertainment == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ALEXA_MUSIC) {
                unregisterExternalInputKeyServiceListener();
                String activeServiceType = Constants.ServiceType.ALEXA;
                TraceLog.log(TAG, " activeServiceType :" + activeServiceType);
                mSourceManager = mSourceFactory.getSourceManager(activeServiceType);
                setLastSource(mSourceManager.getCurrentSource(), activeServiceType);
                mSourceManager.start(mSourceNotifications);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_START_ALEXA);
            }
        } else {
            TraceLog.log(TAG, "Invalid audiomodemanager action");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle projection source change
     * @param action : action
     * @param activeEntertainment : active entertainment source Id
     */
    private void handleProjectionSourceChange(int action, int activeEntertainment) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "action : " + action);
        TraceLog.log(Log.INFO, TAG, "activeEntertainment : " + activeEntertainment);
        if (action == AudioModeManager.ACTION_STOP) {
            handleProjectionOnActionStop(activeEntertainment);
        } else if (action == AudioModeManager.ACTION_START) {
            if (activeEntertainment
                    == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA
                    || activeEntertainment
                    == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA
                    || activeEntertainment
                    == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA) {
                unregisterExternalInputKeyServiceListener();
                Handler projectionSourceChangeHandler = new Handler(Looper.getMainLooper());
                String activeProjectionServiceType;
                if (activeEntertainment == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA) {
                    activeProjectionServiceType = Constants.ServiceType.CP_PROJ_SRV;
                } else if (activeEntertainment == AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA) {
                    activeProjectionServiceType = Constants.ServiceType.AA_PROJ_SRV;
                } else {
                    activeProjectionServiceType = Constants.ServiceType.CL_PROJ_SRV;
                }
                String projectionServiceType = activeProjectionServiceType;
                TraceLog.log(TAG, " activeProjectionServiceType :" + projectionServiceType);
                projectionSourceChangeHandler.post(() -> switchToProjectionSource(projectionServiceType));
                mIsProjectionPlayRequested = false;
                mMediaSettingsManager.notifySourceChange(convertServiceTypeToSourceType(projectionServiceType));
                TraceLog.log(Log.INFO, TAG, "projectionServiceType mIsProjectionPlayRequested false");
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SRC_ADVANCE_PROJ_STATUS_PLAY_STARTED,
                        projectionServiceType);
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "Invalid audiomodemanager action");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop the projection sources on disconnection.
     */
    private void stopProjectionSources() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_STOP_PROJ_SRCS);
        ISourceBase cpProjection = mSourceFactory.getSourceManager(Constants.ServiceType.CP_PROJ_SRV);
        if (cpProjection != null) {
            cpProjection.stop();
        }
        ISourceBase aaProjection = mSourceFactory.getSourceManager(Constants.ServiceType.AA_PROJ_SRV);
        if (aaProjection != null) {
            aaProjection.stop();
        }
        ISourceBase clProjection = mSourceFactory.getSourceManager(Constants.ServiceType.CL_PROJ_SRV);
        if (clProjection != null) {
            clProjection.stop();
        }
        TraceLog.exitLog();
    }

    /**
     * Method for switching the source to projection
     */
    private void switchToProjectionSource(String serviceType) {
        TraceLog.entryLog();
        synchronized (mProjectionSourceChangeLock) {
            String projectionServiceType = getActiveProjectionServiceType();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ACTV_PROJ_SRV_TYPE_AND_RECVD_SRV_TYPE,
                    "activeProjectionServiceType  : " + projectionServiceType
                            + ", receivedServiceType : " + serviceType);
            mSourceManager = mSourceFactory.getSourceManager(serviceType);
            if (mSourceManager != null) {
                if (!TextUtils.equals(projectionServiceType, Constants.ServiceType.INVALID)
                        && TextUtils.equals(projectionServiceType, serviceType)) {
                    mSourceManager.start(mSourceNotifications);
                    int projectionSourceType = convertServiceTypeToSourceType(serviceType);
                    TraceLog.log(Log.INFO, TAG, "projectionSourceType : " + serviceType);
                    setLastSource(projectionSourceType, serviceType);
                } else {
                    setLastSource(mSourceManager.getCurrentSource(), serviceType);
                    mSourceManager.start(mSourceNotifications);
                    stopProjectionSources();
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_HANDLE_PROJ_SRC_SRV_STILL_INVALID);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "switchToProjectionSource Source Manager is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to switch to last valid source
     * @param lastSourceId : last source id
     * @param lastValidServiceType : last valid service type
     * @return int : last source
     */
    private int switchToLastActiveSource(int lastSourceId, String lastValidServiceType) {
        TraceLog.entryLog();
        int lastSource = Constants.SourceType.RADIO_FM;
        //No need to send audio source switch to AMM if last source is projection
        String lastActiveServiceType = getLastActiveServiceType();
        if (!isProjection(lastActiveServiceType)
                && getLastAttachedDeviceType(lastSourceId) != Constants.DeviceType.PROJECTION_WIRED_CL
                && lastSourceId != Constants.SourceType.ALEXA) {
            int lastAuxConnectionStatus = mMediaServiceSharedPrefs.getSharedPrefInt(
                    Constants.SharedPrefKeys.PREF_KEY_LAST_AUX_CONNECT_STATUS,
                    Constants.ConnectionStatus.DISCONNECTED);
            TraceLog.log(Log.INFO, TAG, "lastAuxConnectionStatus " + lastAuxConnectionStatus);
            int currentAuxConnectionStatus = getDeviceConnectionStatus(Constants.ServiceType.AUX);
            TraceLog.log(Log.INFO, TAG, "currentAuxConnectionStatus " + currentAuxConnectionStatus);

            int lastUsb1ConnectionStatus = mMediaServiceSharedPrefs.getSharedPrefInt(
                    Constants.SharedPrefKeys.PREF_KEY_LAST_USB1_CONNECT_STATUS,
                    Constants.ConnectionStatus.DISCONNECTED);
            TraceLog.log(Log.INFO, TAG, "lastUsb1ConnectionStatus " + lastUsb1ConnectionStatus);
            int currentUsb1ConnectionStatus = getConnectionStatus(USB1);
            TraceLog.log(Log.INFO, TAG, "currentUsb1ConnectionStatus " + currentUsb1ConnectionStatus);

            int lastUsb2ConnectionStatus = mMediaServiceSharedPrefs.getSharedPrefInt(
                    Constants.SharedPrefKeys.PREF_KEY_LAST_USB2_CONNECT_STATUS,
                    Constants.ConnectionStatus.DISCONNECTED);
            TraceLog.log(Log.INFO, TAG, "lastUsb2ConnectionStatus " + lastUsb2ConnectionStatus);
            int currentUsb2ConnectionStatus = getConnectionStatus(USB2);
            TraceLog.log(Log.INFO, TAG, "currentUsb2ConnectionStatus " + currentUsb2ConnectionStatus);

            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_LAST_AUX_CONN_STATUS, new
                    Integer[]{lastAuxConnectionStatus, currentAuxConnectionStatus});
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_LAST_USB1_CONN_STATUS, new
                    Integer[]{lastUsb1ConnectionStatus, currentUsb1ConnectionStatus});
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_LAST_USB2_CONN_STATUS, new
                    Integer[]{lastUsb2ConnectionStatus, currentUsb2ConnectionStatus});

            int usbAutoPlayStatus = mMediaSettingsManager.getAutoPlaySettings();
            TraceLog.log(Log.INFO, TAG, "usbAutoPlayStatus : " + usbAutoPlayStatus);
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DETACHED_USB_AUTO_PLAY_STATUS,
                    usbAutoPlayStatus);

            int lastConnectedUsbSourceType = mMediaCommonData.getLastConnectedUsbSourceType();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_LAST_CONNECTED_USB_SOURCE_TYPE,
                    lastConnectedUsbSourceType);

            //Trigger callback if last AMM audio source and the newly requested Audio source are same
            //Start timer before audio focus change request
            mStartUpSourceChangeHandler.postDelayed(mStartUpSourceChangeAction,
                    STARTUP_SOURCE_CHANGE_DELAY_ACTION_TIMEOUT);

            if ((lastAuxConnectionStatus != currentAuxConnectionStatus)
                    && currentAuxConnectionStatus == Constants.ConnectionStatus.CONNECTED) {

                //Source change to AUX during IGN ON if AUX is connected during IGN OFF state
                mSourceManager = mSourceFactory.getSourceManager(Constants.ServiceType.AUX);
                lastSource = Constants.SourceType.AUX;
                mMediaAudioManager.switchAudioFocus(Constants.ServiceType.AUX);

            } else if (usbAutoPlayStatus == Constants.AutoPlayStatus.AUTO_PLAY_ON
                    && lastUsb1ConnectionStatus != currentUsb1ConnectionStatus
                    && currentUsb1ConnectionStatus == Constants.ConnectionStatus.CONNECTED
                    && lastConnectedUsbSourceType == Constants.SourceType.USB1) {

                //Source change to USB1 during IGN ON if USB1 is connected last during IGN OFF state
                // and auto play is ON
                String usb1ServiceType = convertSourceTypeToServiceType(Constants.SourceType.USB1);
                TraceLog.log(Log.INFO, TAG, "usb1ServiceType : " + usb1ServiceType);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_USB1_SRV_TYPE,
                        usb1ServiceType);
                mSourceManager = mSourceFactory.getSourceManager(usb1ServiceType);
                lastSource = Constants.SourceType.USB1;
                mMediaAudioManager.switchAudioFocus(usb1ServiceType);

            } else if (usbAutoPlayStatus == Constants.AutoPlayStatus.AUTO_PLAY_ON
                    && lastUsb2ConnectionStatus != currentUsb2ConnectionStatus
                    && currentUsb2ConnectionStatus == Constants.ConnectionStatus.CONNECTED
                    && lastConnectedUsbSourceType == Constants.SourceType.USB2) {

                //Source change to USB2 during IGN ON if USB2 is connected last during IGN OFF state
                // and auto play is ON
                String usb2ServiceType = convertSourceTypeToServiceType(Constants.SourceType.USB2);
                TraceLog.log(Log.INFO, TAG, "usb2ServiceType : " + usb2ServiceType);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_USB2_SRV_TYPE,
                        usb2ServiceType);
                mSourceManager = mSourceFactory.getSourceManager(usb2ServiceType);
                lastSource = Constants.SourceType.USB2;
                mMediaAudioManager.switchAudioFocus(usb2ServiceType);

            } else if (lastSourceId == Constants.SourceType.BTA
                    || (!isMediaSource(lastSourceId) && lastSourceId != Constants.SourceType.DAB)
                    || (lastSourceId == Constants.SourceType.DAB && mMediaConfigManager.getDabPresence())
                    || (isMediaSource(lastSourceId) && (getDeviceConnectionStatus(lastValidServiceType)
                    == Constants.ConnectionStatus.CONNECTED))) {
                if (usbAutoPlayStatus != Constants.AutoPlayStatus.AUTO_PLAY_ON
                        && (lastSourceId == USB1 || lastSourceId == USB2)) {
                    switchToLastUsbDevice(lastSourceId, lastValidServiceType);
                } else {
                    //Source change to last active during IGN ON if last source is available
                    mSourceManager = mSourceFactory.getSourceManager(lastValidServiceType);
                    lastSource = lastSourceId;
                    mMediaAudioManager.switchAudioFocus(lastValidServiceType);
                }
            } else {
                //Source change to last available source during IGN ON if last source is not available
                switchToLastAvailableSource(true);
            }
        } else if (lastSourceId == Constants.SourceType.ALEXA
                && mMediaConfigManager.getAlexaPresence() == Constants.AlexaPresence.PRESENT) {
            TraceLog.log(Log.INFO, TAG, "last source is alexa");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_LAST_SOURCE_ALEXA);
            mSourceManager = mSourceFactory.getSourceManager(lastActiveServiceType);
            mMediaAudioManager.setForceSourceSwitch(false);
            requestAlexaSourceChangeStart(lastActiveServiceType, Constants.CONST_TRUE);
        } else {
            TraceLog.log(Log.INFO, TAG, "last source is projection");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_LAST_SOURCE_PROJECTION);
            mSourceManager = mSourceFactory.getSourceManager(lastActiveServiceType);
            requestProjectionSourceChangeStart(lastActiveServiceType, Constants.CONST_TRUE);
        }
        TraceLog.exitLog();
        return lastSource;
    }

    /**
     * @brief Method to initialize services
     */
    private void initServices() {
        TraceLog.entryLog();
        mServiceInitCount = 0;
        mUsb1ServiceCount = 0;
        mUsb2ServiceCount = 0;
        mMediaCommonData.setUsbDeviceType(USB1, Constants.DeviceType.NONE);
        mMediaCommonData.setUsbDeviceType(USB2, Constants.DeviceType.NONE);
        mMediaPhoneServiceManager.init(mContext);
        if (mIsVehiclePwrReady) {
            mLastSourceOnServiceInit = mPersonalAccManager.getLastSource();
            mIsStartUpSourceSet = false;
            mInitSourcesHandler.removeCallbacks(mInitSourcesAction);
            mInitSourcesHandler.postDelayed(mInitSourcesAction,
                    Constants.MEDIA_SRV_INIT_RECOVER_TIMEOUT);
            mMediaConfigManager.reloadVehicleConfig();
            if (mMediaConfigManager.validateVehicleModel(Constants.getWlBaseModels())) {
                mMediaExternalKeyManager.registerOkKeyListener(EKeyPriority.PRIORITY_RESIDENT);
            }
            mSourceFactory.registerAvailableServices();
            mSourceFactory.initSources(mContext, mServiceConnection, mIsVehiclePwrReady);
        } else {
            TraceLog.log(Log.WARN, TAG, "initServices : Vehicle power stop status!!!");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to lock volume change on pause
     */
    private void lockVolumeChangeOnPause() {
        TraceLog.entryLog();
        //Request to block volume change operation when muted during USB_MSC/USB_MTP pause .
        int currentSource = getCurrentSource();
        if (currentSource == Constants.SourceType.USB1
                || currentSource == Constants.SourceType.USB2) {
            int deviceType = getUsbDeviceType(currentSource);
            String serviceType = convertSourceTypeToServiceType(currentSource);
            if (deviceType != Constants.DeviceType.IPOD && !isProjection(serviceType)) {
                mMediaAudioManager.requestIgnoringVolumeChange(MUTE_ON, VOLUME_GROUP_ENTERTAINMENT);
                mMediaAudioManager.requestChangeMuteState(MUTE_ON);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Ignore volume change mute on not requested!!!");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_IGNORE_VOLUME_CHANGE_MUTE_ON_NOT_SEND);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if the current service type is projection or not.
     * @param serviceType : service type.
     * @return boolean : if selected source is projection returns true else false.
     */
    private boolean isProjection(@Constants.ServiceType String serviceType) {
        TraceLog.entryLog();
        boolean isProjection = (Constants.ServiceType.USB_PROJECTION1.equals(serviceType)
                || Constants.ServiceType.USB_PROJECTION2.equals(serviceType)
                || Constants.ServiceType.CP_PROJ_SRV.equals(serviceType)
                || Constants.ServiceType.AA_PROJ_SRV.equals(serviceType)
                || Constants.ServiceType.CL_PROJ_SRV.equals(serviceType));
        TraceLog.log(TAG, "isProjection " + isProjection);
        TraceLog.exitLog();
        return isProjection;
    }

    /**
     * @brief Method to unlock volume change on play
     */
    private void unlockVolumeChangeOnPlay() {
        TraceLog.entryLog();
        //Request to unblock volume change operation when muted during USB_MSC/USB_MTP/BTA play .
        int currentSource = getCurrentSource();
        if (currentSource == Constants.SourceType.USB1
                || currentSource == Constants.SourceType.USB2) {
            int deviceType = getUsbDeviceType(currentSource);
            String serviceType = convertSourceTypeToServiceType(currentSource);
            if (deviceType != Constants.DeviceType.IPOD && !isProjection(serviceType)) {
                mMediaAudioManager.requestIgnoringVolumeChange(MUTE_OFF, VOLUME_GROUP_ENTERTAINMENT);
                mMediaAudioManager.requestChangeMuteState(MUTE_OFF);
            }
        } else if (currentSource == Constants.SourceType.BTA) {
            mMediaAudioManager.requestIgnoringVolumeChange(MUTE_OFF, VOLUME_GROUP_ENTERTAINMENT);
            mMediaAudioManager.requestChangeMuteState(MUTE_OFF);
        } else {
            TraceLog.log(Log.INFO, TAG, "Ignore volume change mute off not requested!!!");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_IGNORE_VOLUME_CHANGE_MUTE_OFF_NOT_SEND);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To send broadcast intent to media hmi to make it live.
     */
    public void sendBroadcastToHmi(Bundle bundle) {
        TraceLog.entryLog();
        MediaUtils.sendBroadcastToHmi(mContext, bundle);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SEND_BRDST_TO_HMI);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start projection play back.
     * @param serviceType : service type.
     * @param isAttachedOrInitialized : boolean to indicate projection device attached or called from service init.
     */
    private void requestProjectionSourceChangeStart(String serviceType, boolean isAttachedOrInitialized) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "serviceType = [" + serviceType
                + "], isAttachedOrInitialized = [" + isAttachedOrInitialized + "]");
        String lastActiveServiceType = getLastActiveServiceType();
        if (!TextUtils.equals(serviceType, lastActiveServiceType)) {
            ISourceBase sourceManager = mSourceFactory.getSourceManager(serviceType);
            if (sourceManager instanceof IProjectionInterface) {
                if (sourceManager.getConnectionStatus(mContext)
                        == Constants.ConnectionStatus.CONNECTED) {
                    sourceManager.play();
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SRC_ADVANCE_PROJ_STATUS_PLAY_START_REQ,
                            serviceType);
                    mIsProjectionPlayRequested = true;
                    TraceLog.log(Log.INFO, TAG, "projectionServiceType mIsProjectionPlayRequested true");

                } else {
                    ((IProjectionInterface) sourceManager).changeAudioSource();
                }
            }
        }
        if (isAttachedOrInitialized) {
            switchToProjectionSource(serviceType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start Alexa play back.
     * @param serviceType : service type.
     * @param isStateInitialized : boolean to indicate api called from service init.
     */
    private void requestAlexaSourceChangeStart(String serviceType, boolean isStateInitialized) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "serviceType = [" + serviceType
                + "], isStateInitialized = [" + isStateInitialized + "]");
        String lastActiveServiceType = getLastActiveServiceType();
        if (!TextUtils.equals(serviceType, lastActiveServiceType) || isStateInitialized) {
            ISourceBase sourceManager = mSourceFactory.getSourceManager(serviceType);
            if (sourceManager instanceof IAlexaInterface) {
                if (isStateInitialized) {
                    ((IAlexaInterface) sourceManager).forceChangeAudioSource();
                } else {
                    ((IAlexaInterface) sourceManager).changeAudioSource();
                }
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_ALEXA_START_REQ, serviceType);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the top activityName.
     */
    public int getTopActivityName() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return MediaScreenManager.getInstance().getTopActivity();
    }

    /**
     * @brief Function to get recent list of sources from Personal Account
     * @return int[] : Array of source ids last used
     */
    public int[] getRecentSourceList(int screenSize) {
        TraceLog.entryLog();
        int[] sourceTypeArray  = null;
        TraceLog.log(Log.INFO, TAG, "screenSize  =  " + screenSize);
        List<Integer> recentSourceList = mPersonalAccManager.getLastSourceList(CONST_TRUE);

        if (recentSourceList != null) {
            sourceTypeArray = recentSourceList.stream()
                    .filter(Objects::nonNull)
                    .mapToInt(Integer::intValue)
                    .toArray();
            TraceLog.log(Log.INFO, TAG, "sourceTypeArray  = [ " + Arrays.toString(sourceTypeArray));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "recentSourceList is null");
        }
        TraceLog.exitLog();
        return sourceTypeArray;
    }

    /**
     * @brief This function is to play current sources
     */
    public void play() {
        TraceLog.entryLog();
        if (shouldBlockActionOnECall()) {
            String message = "MediaServiceManager play action blocked E-Call";
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_E_CALL_ACTION_PERFORMED, message);
            return;
        }
        mSourceManager.play();
        setLastPauseState(getCurrentSource(), Constants.UserPauseState.OFF);
        unlockVolumeChangeOnPlay();
        TraceLog.exitLog();
    }

    /**
     * @param pressStatus status from HMI notifying press / release
     * @brief This function is to play if source is Projection
     */
    public void play(int pressStatus) {
        TraceLog.entryLog();
        setLastPauseState(getCurrentSource(), Constants.UserPauseState.OFF);
        unlockVolumeChangeOnPlay();
        mSourceManager.play(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to pause current source
     */
    public void pause() {
        TraceLog.entryLog();
        if (shouldBlockActionOnECall()) {
            String message = "MediaServiceManager pause action blocked E-Call";
            mLogUtility.warn(MediaServiceLogIds.MEDIA_SRV_MGR_E_CALL_ACTION_PERFORMED, message);
            return;
        }
        mSourceManager.pause();
        setLastPauseState(getCurrentSource(), Constants.UserPauseState.ON);
        lockVolumeChangeOnPause();
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to pause if source is Projection
     * @param pressStatus status from HMI notifying press / release
     */
    public void pause(int pressStatus) {
        TraceLog.entryLog();
        setLastPauseState(getCurrentSource(), Constants.UserPauseState.ON);
        lockVolumeChangeOnPause();
        mSourceManager.pause(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to skip next if source is Projection
     * @param pressStatus status from HMI notifying press / release
     */
    public void next(int pressStatus) {
        TraceLog.entryLog();
        mSourceManager.next(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to skip previous if source is Projection
     * @param pressStatus status from HMI notifying press / release
     */
    public void previous(int pressStatus) {
        TraceLog.entryLog();
        mSourceManager.previous(pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set shuffle status
     * @param shuffleStatus : Shuffle status
     */
    public void setShuffleStatus(int shuffleStatus) {
        TraceLog.entryLog();
        mSourceManager.setShuffleStatus(shuffleStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to shuffle if source is idevice/projection
     * @param pressStatus : status from HMI notifying press / release
     * @param shuffleStatus : Shuffle status
     */
    public void setShuffleStatus(int shuffleStatus, int pressStatus) {
        TraceLog.entryLog();
        mSourceManager.setShuffleStatus(shuffleStatus, pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This function is to repeat if source is idevice/projection
     * @param pressStatus : status from HMI notifying press / release
     * @param repeatStatus  : repeat status
     */
    public void setRepeatStatus(int repeatStatus, int pressStatus) {
        TraceLog.entryLog();
        mSourceManager.setRepeatStatus(repeatStatus, pressStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to set repeat status
     * @param repeatStatus : Repeat status
     */
    public void setRepeatStatus(int repeatStatus) {
        TraceLog.entryLog();
        mSourceManager.setRepeatStatus(repeatStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play the Android auto audio
     */
    public void playAndroidAudio() {
        TraceLog.entryLog();
        String serviceType = getActiveProjectionServiceType();
        if (!TextUtils.equals(serviceType, Constants.ServiceType.INVALID)) {
            ISourceBase sourceManager = mSourceFactory.getSourceManager(serviceType);
            if (sourceManager instanceof IProjectionInterface) {
                sourceManager.play();
            }
        } else {
            TraceLog.log(TAG, "Projection device is not connected");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update top activity to HMI
     * @param topActivity : top activity
     */
    public void updateTopActivity(String topActivity) {
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyTopActivity(topActivity);
        }
    }

    /**
     * @brief Method to notify shortcut source switch source.
     * @param sourceType : service type.
     */
    public void notifyShortcutSourceSwitch(int sourceType) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyShortcutSourceSwitch(sourceType);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "MediaServiceManager notifyShortcutSourceSwitch");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify keysense mute status.
     * @param status : service type.
     * @param popupStatus : popup status
     */
    public void notifyKeySenseMuteStatus(int status, int popupStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MNGR_NTFY_KEY_SENSE_STATUS,
                "current Status:" + mKeySenseEntertainmentMuteStatus
                        + "MuteStatusToHmi:" + status + "popupState:" + popupStatus);
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyKeySenseEntertainmentMuteStatus(status, popupStatus);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "notifyKeySenseMuteStatus mSourceNotifications is null");
        }
        if (mKeySenseEntertainmentMuteStatus != status) {
            mKeySenseEntertainmentMuteStatus = status;
            if (mSourceManager != null && mSourceManager.getSourceStateInfo() != null
                    && mSourceManager.getSourceStateInfo().getSourceStatus() == Constants.SourceState.READY) {
                int currentSource = mSourceManager.getCurrentSource();
                boolean isMediaSource = isMediaSource(currentSource);
                boolean playStatus = getPlayStatus();
                int lastUserPauseState = getLastUserPauseState(currentSource);
                mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MNGR_NTFY_KEY_SENSE_PLAY_CHANGE,
                        "lastUserPauseState: " + lastUserPauseState + "isMediaSource:"
                                + isMediaSource + "playstatus:" + playStatus);
                if (status == Constants.MuteState.ON) {
                    if (!isMediaSource || playStatus) {
                        mSourceManager.pause();
                    }
                } else {
                    if (!isMediaSource || lastUserPauseState == Constants.UserPauseState.OFF) {
                        MediaAudioManager.getInstance().requestIgnoringVolumeChange(MUTE_OFF,
                                VOLUME_GROUP_ENTERTAINMENT);
                        MediaAudioManager.getInstance().requestChangeMuteState(MUTE_OFF);
                        mSourceManager.play();
                    }
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "KeySenseMuteStatus playback not handled");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "notifyKeySenseMuteStatus same status");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to change to projection source when offline.
     * @param sourceType : source type.
     */
    public void changeAudioSource(int sourceType) {
        TraceLog.entryLog();
        String serviceType = convertSourceTypeToServiceType(sourceType);
        ISourceBase sourceBase = mSourceFactory.getSourceManager(serviceType);
        if (sourceBase instanceof ProjectionManager) {
            ((ProjectionManager) sourceBase).changeAudioSource();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "changeAudioSource(" + serviceType + ")");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle Projection On Action stop
     * @param actionEntertainment : ActionEntertainment
     */
    private void handleProjectionOnActionStop(int actionEntertainment) {
        TraceLog.entryLog();
        if (actionEntertainment
                != AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA
                && actionEntertainment
                != AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_ANDROIDAUTO_MEDIA
                && actionEntertainment
                != AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARLIFE_MEDIA) {
            if ((getConnectionStatus(USB1) == Constants.ConnectionStatus.DISCONNECTED
                    && getLastAttachedDeviceType(USB1) != Constants.DeviceType.PROJECTION_WIRED_CL)
                    || (getConnectionStatus(USB1) == Constants.ConnectionStatus.DISCONNECTED
                    && getLastAttachedDeviceType(USB1) == Constants.DeviceType.PROJECTION_WIRED_CL
                    && actionEntertainment
                    != AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3)) {
                mMediaServiceSharedPrefs.setSharedPrefInt(Constants.SharedPrefKeys.PREF_KEY_LAST_USB1_DEV_TYPE,
                        Constants.DeviceType.MSC);
            }
            if ((getConnectionStatus(USB2) == Constants.ConnectionStatus.DISCONNECTED
                    && getLastAttachedDeviceType(USB2) != Constants.DeviceType.PROJECTION_WIRED_CL)
                    || (getConnectionStatus(USB2) == Constants.ConnectionStatus.DISCONNECTED
                    && getLastAttachedDeviceType(USB2) == Constants.DeviceType.PROJECTION_WIRED_CL
                    && actionEntertainment
                    != AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_USB_MP3_2)) {
                mMediaServiceSharedPrefs.setSharedPrefInt(Constants.SharedPrefKeys.PREF_KEY_LAST_USB2_DEV_TYPE,
                        Constants.DeviceType.MSC);
            }
            if (getProjectionConnectionStatus() == Constants.ConnectionStatus.DISCONNECTED) {
                mMediaServiceSharedPrefs.setSharedPrefInt(Constants.SharedPrefKeys.PREF_KEY_LAST_PROJECTION_DEV_TYPE,
                        Constants.DeviceType.NONE);
            }
            stopProjectionSources();
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Handle Carlife Lastmode
     * @param lastsource : Last source
     */
    private void handleCarlifeLastmode(int lastsource) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "last source is projection carlife");
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_LAST_SOURCE_PROJECTION);
        mSourceManager = mSourceFactory.getSourceManager(getLastActiveServiceType());
        String activeProjectionServiceType = getActiveProjectionServiceType();
        if (!TextUtils.equals(activeProjectionServiceType, Constants.ServiceType.INVALID)
                && getDeviceConnectionStatus(activeProjectionServiceType)
                == Constants.ConnectionStatus.CONNECTED) {
            requestProjectionSourceChangeStart(activeProjectionServiceType, Constants.CONST_TRUE);
        } else {
            String newServiceType = convertSourceTypeToServiceType(lastsource);
            TraceLog.log(Log.INFO, TAG, "newServiceType : " + newServiceType);
            mSourceManager = mSourceFactory.getSourceManager(newServiceType);
            if (TextUtils.equals(newServiceType, Constants.ServiceType.ALEXA)) {
                requestAlexaSourceChangeStart(newServiceType, Constants.CONST_FALSE);
            } else {
                mMediaAudioManager.switchAudioFocus(newServiceType);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Switch to last available source after a specific delay
     * @param sourceType : source Type
     */
    private void handleLastSource(int sourceType) {
        TraceLog.entryLog();
        if (mSwitchSourceHandlerThread == null) {
            mSwitchSourceHandlerThread = new HandlerThread(SWITCH_SOURCE_HANDLER_THREAD_NAME);
            mSwitchSourceHandlerThread.start();
            mSwitchSourceHandler = new Handler(mSwitchSourceHandlerThread.getLooper());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DEV_DETACHED, "Creating Thread");
            TraceLog.log(Log.INFO, TAG, "Creating Thread!");
        } else if (mSwitchSourceHandlerThread.getState() == Thread.State.NEW) {
            mSwitchSourceHandlerThread.start();
            mSwitchSourceHandler = new Handler(mSwitchSourceHandlerThread.getLooper());
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DEV_DETACHED, "Thread.State.NEW");
            TraceLog.log(Log.INFO, TAG, "Thread State = NEW");
        } else if (mSwitchSourceHandlerThread.getState() == Thread.State.WAITING) {
            mSwitchSourceHandler = new Handler(mSwitchSourceHandlerThread.getLooper());
            TraceLog.log(Log.INFO, TAG, "Thread State = WAITING");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DEV_DETACHED, "Thread.State.WAITING");
        } else if (mSwitchSourceHandlerThread.getState() == Thread.State.TERMINATED) {
            mSwitchSourceHandlerThread = null;
            mSwitchSourceHandlerThread = new HandlerThread(SWITCH_SOURCE_HANDLER_THREAD_NAME);
            mSwitchSourceHandlerThread.start();
            mSwitchSourceHandler = new Handler(mSwitchSourceHandlerThread.getLooper());
            TraceLog.log(Log.INFO, TAG, "Thread State = TERMINATED");
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_DEV_DETACHED, "Thread.State.TERMINATED");
        } else {
            TraceLog.log(Log.WARN, TAG, "Invalid handler thread state");
        }

        if (mSwitchSourceHandler != null) {
            mSwitchSourceHandler.postDelayed(() -> switchToLastSourceOnDisconnection(sourceType),
                    SOURCE_SWITCH_DELAY);
        } else {
            TraceLog.log(Log.WARN, TAG, "mSwitchSourceHandler is null!");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change to new usb source
     * @param previousServiceType : previous service type
     * @param newServiceType : new service type
     * @param newSourceType : new source type
     */
    private void switchToNewUsbSource(String previousServiceType, String newServiceType,
                                      int newSourceType) {
        TraceLog.entryLog();
        if (!TextUtils.isEmpty(newServiceType)) {
            if (newServiceType.contains(
                    MediaUtils.removePortIdFromServiceType(previousServiceType))) {

                ISourceBase newSourceManager = mSourceFactory.getSourceManager(newServiceType);
                if (newSourceManager != null) {
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_SWITCH_NEW_USB_SRC,
                            "new  source manager started");
                    if (mCurrentAudioMode != EAudioMode.Off) {
                        mSourceManager = newSourceManager;
                        mSourceManager.start(mSourceNotifications);
                        if (!shouldBlockActionOnECall()) {
                            mSourceManager.play();
                        }
                        setLastSource(newSourceType, newServiceType);
                    } else {
                        mMediaAudioManager.switchAudioFocus(newServiceType);
                    }
                }
            } else {
                mMediaAudioManager.switchAudioFocus(newServiceType);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "newServiceType is empty!");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop current source manager
     * @param previousServiceType : previous service type
     */
    private void stopCurrentUsbSource(String previousServiceType) {
        TraceLog.entryLog();
        ISourceBase currentSourceManager = mSourceFactory.getSourceManager(
                previousServiceType);
        if (currentSourceManager != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_STOP_CURRENT_USB_SRC,
                    "Current source manager stopped");
            currentSourceManager.stop();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle active device disconnection
     * @param sourceType : source type
     */
    private void handleDeviceDetach(int sourceType) {
        TraceLog.entryLog();
        handleLastSource(sourceType);
        //Reset last pause state on device removal
        setLastPauseState(sourceType, Constants.UserPauseState.OFF);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify other port connection on active device disconnection
     * @param sourceType : source type
     * @param devConnectInfo : device connection info
     */
    private void notifyOtherPortConnection(int sourceType, DeviceConnectionInfo devConnectInfo) {
        if (devConnectInfo != null) {
            //Notify device type of other port connection to hmi
            DeviceConnectionInfo nextConnectionInfo = mMediaCommonData
                    .getNextAvailablePortConnectionInfo(sourceType, devConnectInfo.getPortId());
            if (mSourceNotifications != null && nextConnectionInfo != null) {
                mSourceNotifications.notifyDeviceConnection(nextConnectionInfo);
            }
        }
    }

    /**
     * @brief Method to handle mute state on OK key pressed.
     * @param value : value
     */
    public void handleOkKey(int value) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "handleSeekDownKey value : " + value);
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_OK_KEY_VALUES, value);
        if (mSourceManager != null && mMediaSettingsManager != null) {
            if (value == EKeyAction.PRESS) {
                int muteState = mMediaSettingsManager.getMuteState();
                TraceLog.log(Log.INFO, TAG, "muteState is " + muteState);
                if (muteState == AudioModeManager.MUTE_OFF) {
                    mMediaSettingsManager.setMuteState(AudioModeManager.MUTE_ON);
                } else {
                    mMediaSettingsManager.setMuteState(AudioModeManager.MUTE_OFF);
                }
            } else {
                TraceLog.log(Log.ERROR, TAG, "Key action is invalid");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaServiceManagerunMute handleOkKey mSourceManager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to getc
     * @return boolean: true if btsa supported devices present else false
     */
    public boolean isKeySenseEntertainmentMuted() {
        TraceLog.entryLog();
        boolean status = false;
        if (isVehicleModelRu() && mKeySenseEntertainmentMuteStatus == Constants.MuteState.ON) {
            status = true;
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MNGR_IS_KEY_SENSE_MUTE, status);
        TraceLog.exitLog();
        return status;

    }

    /**
     * @brief : Method to check vehicle model is Ru or not
     * @return  boolean : true if vehicle model is RU
     */
    private boolean isVehicleModelRu() {
        TraceLog.entryLog();
        boolean status = false;
        VehicleConfig vehicleConfig = getVehicleConfiguration();
        if (vehicleConfig != null
                && TextUtils.equals(vehicleConfig.getVehicleModel(), Constants.VehicleModelString.RU)) {
            status = true;
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MNGR_VHCL_MDL_CHECK, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief : Method to switch to USB on CL device disconnect
     * @param sourceType : source type
     */
    private void switchToUsbOnCarLifeDeviceDisconnection(int sourceType) {
        TraceLog.entryLog();
        String newServiceType = convertSourceTypeToServiceType(sourceType);
        TraceLog.log(Log.INFO, TAG, " new service type : " + newServiceType);
        mLogUtility.info(
                MediaServiceLogIds.MEDIA_SRV_MGR_SWITCH_TO_USB_ON_CL_DISCONNECT, newServiceType);
        mMediaAudioManager.switchAudioFocus(newServiceType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to 15 sec forward and rewind skip.
     * @param skipDirection : skip direction.
     */
    public void forwardRewindSkip(int skipDirection) {
        TraceLog.entryLog();
        mSourceManager.forwardRewindSkip(skipDirection);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set MediaHmi ready
     */
    public void setMediaHmiReady() {
        TraceLog.entryLog();
        MediaScreenManager.getInstance().setMediaHmiReady();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set Media hmi live status
     */
    public void setMediaHmiAlive() {
        MediaScreenManager.getInstance().setMediaHmiAlive();
    }

    /**
     * @brief Method to notify Media hmi to check if live
     */
    public void isMediaHmiAlive() {
        if (mSourceNotifications != null) {
            mSourceNotifications.isMediaHmiAlive();
        }
    }

    /**
     * @brief Method to get current connected device name.
     * @param sourceType : source Type
     * @return string : device name.
     */
    private String getConnectedDeviceName(int sourceType) {
        TraceLog.entryLog();
        String deviceName = DEFAULT_SERIAL_NUMBER;
        String serviceType  = convertSourceTypeToServiceType(sourceType);
        if (!TextUtils.equals(serviceType, Constants.ServiceType.INVALID)) {
            ISourceBase sourceManager = mSourceFactory.getSourceManager(serviceType);
            if (sourceManager != null) {
                deviceName = sourceManager.getSerialNumber();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaServiceManager getConnectedDeviceName SourceManager");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "getConnectedDeviceName invalid service");
        }
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_GET_CON_DEV_NAME,
                "sourceType: " + sourceType + "deviceName: " + deviceName);
        TraceLog.exitLog();
        return deviceName;
    }

    /**
     * @brief Function to slaunch CP projection
     * @param sourceType : source type
     */
    public void showCpProjection(int sourceType) {
        TraceLog.entryLog();
        if (isMediaServiceReady()) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_APP_DRAWER_SRC_SWITCH,
                    "intent source" + sourceType);
            if (isKeySenseEntertainmentMuted()) {
                notifyKeySenseMuteStatus(Constants.MuteState.ON, SHOW);
            } else {
                if (sourceType == Constants.SourceType.CP_PROJECTION) {
                    showProjection();
                    int activeAudioSource = mMediaCommonData.getCurrentActiveAudioSourceId();
                    mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_APP_DRAWER_SRC_SWITCH,
                            "intent activeAudioSource" + activeAudioSource);
                    if (activeAudioSource != AudioSourceIdConstants.AUDIOSOURCE_ID_ENT_CARPLAY_MEDIA) {
                        hidPlay();
                    }
                } else {
                    TraceLog.log(Log.WARN, TAG, " showCpProjection invalid source");
                }
            }
        } else {
            TraceLog.log(Log.WARN, TAG, " showCpProjection service not ready");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if btsa supported devices present
     * @return boolean: true if btsa supported devices present else false
     */
    public boolean isBtPairedDeviceAvailable() {
        TraceLog.entryLog();
        boolean isBtPairedDeviceAvailable = Constants.CONST_FALSE;
        ISourceBase btManager = mSourceFactory.getSourceManager(Constants.ServiceType.BTA);
        if (btManager != null) {
            isBtPairedDeviceAvailable = ((BtManager) btManager).isBtPairedDeviceAvailable();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_IS_BT_PAIRED_DEVICE_AVAILABLE, isBtPairedDeviceAvailable);
            TraceLog.log(Log.INFO, TAG, " mSrvMgr: isBtPairedDeviceAvailable : " + isBtPairedDeviceAvailable);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaServiceMgr: isBtPairedDeviceAvailable source factory is null");
            TraceLog.log(Log.INFO, TAG, "isBtPairedDeviceAvailable source factory is null");
        }
        TraceLog.exitLog();
        return isBtPairedDeviceAvailable;
    }

    /**
     * @brief Function to launch device manager
     */
    public void launchDeviceManager(String packageName) {
        TraceLog.entryLog();
        ISourceBase btManager = mSourceFactory.getSourceManager(Constants.ServiceType.BTA);
        if (btManager != null) {
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_LAUNCH_BT,
                    "launchDeviceManager MediaServiceManager");
            ((BtManager) btManager).launchDeviceManager(packageName);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to check ui action should block when e-call is active.
     * @return boolean : true
     */
    private boolean shouldBlockActionOnECall() {
        TraceLog.entryLog();
        int deviceType = mSourceManager.getDeviceType();
        boolean isECallActive = getEmergencyCallInstantStatus() == Constants.EPhoneCallStatus.STARTED;
        if (deviceType == Constants.DeviceType.IPOD
                || deviceType == Constants.DeviceType.PROJECTION_WIRED_AA
                || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_AA
                || deviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP) {
            isECallActive = false;
        }
        TraceLog.exitLog();
        return isECallActive;
    }

    /**
     * @brief Method to get vehicle power status
     * @return boolean : vehicle power ready status
     */
    public boolean getVehiclePowerReadyStatus() {
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_IS_GT_VLE_PW_SRV_STS, mIsVehiclePwrReady);
        return  mIsVehiclePwrReady;
    }

    /**
     * @brief Method to shoe popup
     */
    public void showKeysensePopup() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MNGR_SHOW_KEY_SENSE_POPUP);
        if (isKeySenseEntertainmentMuted()) {
            notifyKeySenseMuteStatus(Constants.MuteState.ON, SHOW);
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method to get keysense mute status
     * @return : keysense mute status
     */
    public int getKeySenseMuteStatus() {
        TraceLog.entryLog();
        mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MNGR_GET_KEY_SENSE_STATUS, mKeySenseEntertainmentMuteStatus);
        TraceLog.exitLog();
        return mKeySenseEntertainmentMuteStatus;
    }

    /**
     * @brief Method to get current Alexa auth state
     * @return boolean : isAlexaLinked
     */
    public boolean isAlexaLinked() {
        TraceLog.entryLog();
        boolean isAlexaLinked = Constants.CONST_FALSE;
        ISourceBase alexaManager = mSourceFactory.getSourceManager(Constants.ServiceType.ALEXA);
        if (alexaManager != null) {
            isAlexaLinked = ((IAlexaInterface) alexaManager).isAlexaLinked();
            mLogUtility.info(MediaServiceLogIds.MEDIA_SRV_MGR_IS_ALEXA_LINKED, isAlexaLinked);
            TraceLog.log(Log.INFO, TAG, " mSrvMgr: isAlexaLinked : " + isAlexaLinked);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaServiceMgr: isAlexaLinked source factory is null");
            TraceLog.log(Log.INFO, TAG, "isAlexaLinked source factory is null");
        }
        TraceLog.exitLog();
        return isAlexaLinked;
    }

    /**
     * @brief Method to notify Alexa authentication status.
     * @param authState : Alexa authentication state.
     */
    public void onAuthStateChanged(boolean authState) {
        TraceLog.entryLog();
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyAuthStateChange(authState);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaServiceManager onAuthStateChanged mSourceNotifications");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the Alexa getStarted button click
     */
    public void getStartedButtonActivated() {
        TraceLog.entryLog();
        if (mSourceManager instanceof IAlexaInterface) {
            ((IAlexaInterface) mSourceManager).getStartedButtonActivated();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the Alexa alexaButtonActivated button click
     */
    public void alexaButtonActivated() {
        TraceLog.entryLog();
        if (mSourceManager instanceof IAlexaInterface) {
            ((IAlexaInterface) mSourceManager).alexaButtonActivated();
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get thumb down state
     * @return boolean : Thumb down state
     */
    public boolean getThumbDownState() {
        TraceLog.entryLog();
        boolean state = false;
        if (mSourceManager instanceof IAlexaInterface) {
            state = ((IAlexaInterface) mSourceManager).getThumbDownState();
        }
        TraceLog.exitLog();
        return state;
    }

    /**
     * @brief Method to get thumb up state
     * @return boolean : Thumb up state
     */
    public boolean getThumbUpState() {
        TraceLog.entryLog();
        boolean state = false;
        if (mSourceManager instanceof IAlexaInterface) {
            state = ((IAlexaInterface) mSourceManager).getThumbUpState();
        }
        TraceLog.exitLog();
        return state;
    }

    /**
     * @brief Method to get controller list
     * @return ControllerList : Controller list
     */
    public ControllerList getControllerList() {
        TraceLog.entryLog();
        ControllerList controllerList = new ControllerList(new ArrayList<>());
        if (mSourceManager instanceof IAlexaInterface) {
            controllerList = ((IAlexaInterface) mSourceManager).getControllerList();
        }
        TraceLog.exitLog();
        return controllerList;
    }

    /**
     * @brief Method for set Alexa thumb down state.
     * @param thumbDownState : thumb down state
     */
    public void setThumbDownState(boolean thumbDownState) {
        TraceLog.entryLog();
        if (mSourceManager instanceof IAlexaInterface) {
            ((IAlexaInterface) mSourceManager).setThumbDownState(thumbDownState);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for set Alexa thumb up state.
     * @param thumbUpState : thumb up state
     */
    public void setThumbUpState(boolean thumbUpState) {
        TraceLog.entryLog();
        if (mSourceManager instanceof IAlexaInterface) {
            ((IAlexaInterface) mSourceManager).setThumbUpState(thumbUpState);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is used to invoke on theme changes.
     * @param newConfig : New system configuration.
     */
    public void onConfigurationUpdated(Configuration newConfig) {
        TraceLog.entryLog();
        int themeStatus = getThemeMode();
        if (themeStatus != mThemeMode) {
            mThemeMode = themeStatus;
            mMediaCommonData.setThemeModeValue(mThemeMode);
            if (mSourceManager instanceof IAlexaInterface) {
                ((IAlexaInterface) mSourceManager).changeMspLogoOnTheme(mThemeMode);
            }
        }
        if (mSourceNotifications != null) {
            mSourceNotifications.notifyConfigurationChange();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to get system theme mode.
     * @return theme : theme mode value.
     */
    public int getThemeMode() {
        int themeMode = -1;
        if (mContext != null) {
            mUiModeManager = (UiModeManager) mContext.getSystemService(Context.UI_MODE_SERVICE);
            themeMode = mUiModeManager.getNightMode();
            TraceLog.log(TAG, "getThemeMode" + themeMode);
        }
        return themeMode;
    }

    public int getLastSourceOnServiceInit() {
        return mLastSourceOnServiceInit;
    }
}
