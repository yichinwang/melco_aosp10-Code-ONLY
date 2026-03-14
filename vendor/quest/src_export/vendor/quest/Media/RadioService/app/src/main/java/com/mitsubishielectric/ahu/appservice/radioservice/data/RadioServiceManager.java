/**
 * @file      RadioServiceManager.java
 * @brief     Radio Service Base class, Media HMI bind to this class for communicating with
 *            the Radio Tuner
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data;

import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.DEFAULT_VALUE;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.JSON_EXCEPTION;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.ONE_VALUE;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.TAG;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.ZERO_VALUE;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.ArrayMap;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.diagengmode.DiagEngModeManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.preset.PresetManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager.RadioBandManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.settings.RadioSettingsManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkDiagEngListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.DabAnnouncementCategoryData;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.DabManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.IpcRadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioDiagEngModeNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioExtendedServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioLogoManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioMediaDabPresenceNotification;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioMediaDiagNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SettingsValueConstants;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioAnnouncementCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioConnectionCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioDeviceInfoCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioHardwareInspectionCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioImageInfoCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioMediaCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceDiagCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.VenderInfo;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;



/**
 * @brief RadioServiceManager class contains the implementations for the different radio bands
 */
public class RadioServiceManager {


    /**
     * Instance for the String announcementSettingInfo.
     */
    private static final String LOG_CONSTANT_SETTING_INFO = "announcementSettingInfo";

    /**
     * Instance for the String Before.
     */
    private static final String LOG_CONSTANT_BEFORE = "Before";

    /**
     * Instance for the String After.
     */
    private static final String LOG_CONSTANT_AFTER = "After";

    /**
     * Instance for the String announcementSettingInfo size.
     */
    private static final String LOG_CONSTANT_SETTING_INFO_FRWRK_SIZE = "announcementSettingInfoFrWk Size :";

    /**
     * Instance for the String announcement list .
     */
    private static final String LOG_CONSTANT_ANNOUNCEMENT_LIST = "Announcement list";

    /**
     * Instance for the String announcementSettingInfoCh Cache Size : .
     */
    private static final String LOG_CONSTANT_ANNOUNCEMENT_STNG_INFO_CACHE = "announcementSettingInfoCh Cache Size :";

    /**
     * Constant for error message if DiagEngModeManager instance is null.
     */
    private static final String DIAG_ENG_ERROR_MSG = "DiagEngModeManager is null";

    /**
     * Constant for error message if RadioBandManager instance is null.
     */
    private static final String RADIO_MANAGER_NULL_ERROR = "RadioBandManager is null";

    /**
     * Constant for error message if AIDL instance is null.
     */
    private static final String LOG_CONSTANT_AIDL_NULL = "AIDL param is null";

    /**
     * Constant for error message if settingInfos Size :.
     */
    private static final String LOG_CONSTANT_SETTING_INFO_SIZE = "settingInfos Size :";

    /**
     * Constant for logging object reference of AmFmManager.
     */
    private static final String OBJECT_AM_FM_MNGR = "mAmFmManager";

    /**
     * Constant for logging object reference of afType.
     */
    private static final String LOG_CONSTATNT_AF_INVALID = "afType invalid value";

    /**
     * Constant for logging object reference of AmFmManager.
     */
    private static final String LOG_CONSTANT_CACHE = "Cache :";

    /**
     * Constant for logging variable of Cache size .
     */
    private static final String LOG_CONSTANT_CACHE_SIZE = "Cache size :";

    /**
     * Constant for logging variable of notifyVehicleModule Cache size.
     */
    private static final String LOG_CONSTANT_NOTIFY_VEHICLE_MODULE_CACHE_SIZE = "notifyVehicleModule Cache size";

    /**
     * Constant for logging object of DAB Manager
     */
    private static final String DAB_MNGR_NULL = "DabManager instance is null";

    /**
     * Constant for object of DiagEngModeManager.
     */
    private static final String OBJECT_DIAG_ENGMODE_MANAGER = "mDiagEngModeManager";

    /**
     * Constant for object of RadioBandManager.
     */
    private static final String LOG_CONSTANT_RADIO_BAND_MANAGER = "mRadioBandManager ";

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private static RadioServiceManager sRadioServiceManager;

    /**
     * Instance of LogUtility
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID);

    /**
     * Constant for object of AIDL param .
     */
    private static final String LOG_CONSTANT_AIDL_PARAM_IS_NOT_NULL = "AIDL param is not null ";

    /**
     * Constant for logging object reference of HMI Aidl.
     */
    private static final String LOG_CONSTANT_HMI_AIDL = "hmiAidlObj";

    /**
     * Constant for logging object reference AFTER.
     */
    private static final String LOG_CONSTANT_OBJECT_AFTER = "AFTER";

    /**
     * Constant for logging object reference SUCCESS.
     */
    private static final String LOG_CONSTANT_OBJECT_SUCCESS = "SUCCESS";

    /**
     * Constant for logging object reference announcementSettingInfos Size.
     */
    private static final String LOG_CONSTANT_ANNOUNCEMENT_INFO_SIZE = "announcementSettingInfos Size :";


    /**
     * Member variable for keeping the instance of RadioSettingsManager
     */
    private RadioSettingsManager mRadioSettingsManager = RadioSettingsManager.getRadioSettingsManager();

    /**
     * Member variable for keeping the instance of RadioAudioManager.
     */
    private final RadioAudioManager mRadioAudioManager;

    /**
     * Member variable for keeping the the instance of DriverDistractionManager
     */
    private DriverDistractionManager mDriverDistractionManager = DriverDistractionManager.getInstance();

    /**
     * Member variable for keeping array of callback listeners.
     */
    private final RemoteCallbackList<IRadioServiceCallback> mCallbackList
            = new RemoteCallbackList<>();

    /**
     * Member variable for keeping array of callback listeners.
     */
    private final RemoteCallbackList<IRadioAnnouncementCallback> mAnnouncementCallbackList
            = new RemoteCallbackList<>();

    /**
     * Member variable for keeping array of IRadioServiceDiagCallback listeners.
     */
    private final RemoteCallbackList<IRadioServiceDiagCallback> mRadioServiceDiagCallback
            = new RemoteCallbackList<>();

    /**
     * Member variable for keeping array of IRadioDeviceInfoCallback listeners.
     */
    private final RemoteCallbackList<IRadioDeviceInfoCallback> mRadioDeviceInfoCallback
            = new RemoteCallbackList<>();

    /**
     * Member variable for keeping array of IRadioMediaDiagCallback listeners.
     */
    private final RemoteCallbackList<IRadioMediaCallback> mRadioMediaDiagCallback
            = new RemoteCallbackList<>();

    /**
     * Member variable for keeping array of callback listeners.
     */
    private final RemoteCallbackList<IRadioImageInfoCallback> mImageInfoCallbackList
            = new RemoteCallbackList<>();

    /**
     * Member variable for keeping array of IRadioConnectionCallback listeners.
     */
    private final RemoteCallbackList<IRadioConnectionCallback> mConnectionCallbackList
            = new RemoteCallbackList<>();

    /**
     * Member variable for keeping array of IRadioConnectionCallback listeners.
     */
    private final RemoteCallbackList<IRadioHardwareInspectionCallback>
            mRadioHardwareInspectionCallbackRemoteCallbackList = new RemoteCallbackList<>();

    /**
     * Member variable for keeping the broadcast count.
     */
    private int mBroadCastCount;

    /**
     * Member variable for keeping the singleton instance of MediaCpuComManager
     */
    private RadioCpuComManager mRadioCpuComManager = RadioCpuComManager.getInstance();

    /**
     * Member variable for keeping the last band in shared preference.
     */
    private SharedPreferences mSharedPreferences;

    /**
     * Member variable for keeping the broadcast connection status.
     */
    private boolean mBroadCastConnection;

    /**
     * Member variable for keeping the announcement broadcast connection status.
     */
    private boolean mAnnouncementBroadCastConnection;

    /**
     * Member variable for keeping the image info broadcast connection status.
     */
    private boolean mImageInfoBroadCastConnection;

    /**
     * Member variable for keeping the connection info broadcast connection status.
     */
    private boolean mConnectionInfoBroadCastConnection;

    /**
     * Member variable for keeping the RadioServiceDiag broadcast connection status.
     */
    private boolean mRadioServiceDiagEngBroadcastConnection;

    /**
     * Member variable for keeping the RadioInfoDiag broadcast connection status.
     */
    private boolean mRadioDeviceInfoBroadcastConnection;

    /**
     * Member variable for keeping the MediaDiagCallback broadcast connection status.
     */
    private boolean mRadioMediaDiagBroadcastConnection;

    /**
     * Member variable for keeping the MediaDabpresenceCallback broadcast connection status.
     */
    private boolean mRadioMediaDabpresenceBroadcastConnection;

    /**
     * Member variable for keeping the the instance of SourceNotifications.
     */
    private final SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the the instance of RadioDiagEngModeNotifications.
     */
    private final RadioDiagEngModeNotifications mRadioEngModeNotifications;

    /**
     * Member variable for keeping the the instance of RadioMediaDiagNotifications.
     */
    private final RadioMediaDiagNotifications mRadioMediaDiagNotifications;

    /**
     * Member variable for keeping the the instance of RadioMediaDabPresenceNotifications.
     */
    private final RadioMediaDabPresenceNotification mMediaDabPresenceNotification;

    /**
     * Member variable for keeping the instance of RadioBandManager.
     */
    private RadioBandManager mRadioBandManager;

    /**
     * Member variable for keeping the instance of PresetManager.
     */
    private PresetManager mPresetManager;

    /**
     * Member variable for keeping the instance of DiagEngModeManager.
     */
    private DiagEngModeManager mDiagEngModeManager;

    /**
     * Member variable for keeping the radio hard key registration.
     */
    private boolean mIsRadioHardKeyRegistered;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Member variable flag preset tune band change.
     */
    private boolean mPresetTuneBandChange;

    /**
     * Member variable to store preset index.
     */
    private int mPresetIndex;

    private int mMutestatus = RadioConstants.INVALID_VALUE;

    /**
     * Member variable to store preset StationIdInfo.
     */
    private StationIdInfo mPresetStationIdInfo;

    /**
     * Member variable flag for diag band change.
     */
    private boolean mDiagBandChange;

    /**
     * Member variable to store DabManager instance
     */
    private DabManager mDabManager = DabManager.getInstance();

    /**
     * Variable to store the object of MediaKeySenseManager.
     */
    private KeySenseServiceManager mRadioKeySenseManager = KeySenseServiceManager.getKeySenseManagerInstance();

    /**
     * Member variable to store IRadioServiceDiagCallback.
     */
    private IRadioServiceDiagCallback mIRadioServiceDiagCallback;

    /**
     * @brief This is the default constructor for RadioServiceManager.
     */
    private RadioServiceManager() {
        TraceLog.entryLog();
        RadioServiceHandler radioServiceHandler = new RadioServiceHandler(this);
        RadioAnnouncementHandler radioAnnouncementHandler = new RadioAnnouncementHandler(this);
        RadioImageInfoHandler radioImageInfoHandler = new RadioImageInfoHandler(this);
        mSourceNotifications = new SourceNotifications(
                radioServiceHandler, radioAnnouncementHandler, radioImageInfoHandler);
        RadioDiagEngModeHandler radioDiagEngModeHandler = new RadioDiagEngModeHandler(this);
        mRadioEngModeNotifications = new RadioDiagEngModeNotifications(radioDiagEngModeHandler);
        RadioDeviceInfoDiagEngModeHandler deviceInfoDiagEngModeHandler = new RadioDeviceInfoDiagEngModeHandler(this);
        mRadioEngModeNotifications.setRadioDeviceInfoHandler(deviceInfoDiagEngModeHandler);
        RadioConnectionHandler radioConnectionHandler = new RadioConnectionHandler(this);
        mRadioEngModeNotifications.setRadioConnectionInfoHandler(radioConnectionHandler);

        RadioMediaDiagHandler radioMediaDiagHandler = new RadioMediaDiagHandler(this);
        RadioMediaDabPresenceHandler radioMediaDabPresenceHandler = new RadioMediaDabPresenceHandler(this);
        mRadioMediaDiagNotifications = new RadioMediaDiagNotifications(radioMediaDiagHandler);
        mMediaDabPresenceNotification = new RadioMediaDabPresenceNotification(radioMediaDabPresenceHandler);
        RadioHardwareInspectionModeHandler radioHardwareInspectionModeHandler
                = new RadioHardwareInspectionModeHandler(this);
        mRadioEngModeNotifications.setRadioHardwareInspectionHandler(radioHardwareInspectionModeHandler);
        DabManager.getInstance().setSourceNotificationInstance(mSourceNotifications);
        RadioFrameworkListener.getInstance().setSourceNotifications(mSourceNotifications);
        RadioFrameworkListener.getInstance().setRadioEngModeNotifications(mRadioEngModeNotifications);
        RadioBandManager.getInstance().setSourceNotifications(mSourceNotifications);
        RadioFrameworkDiagEngListener.getInstance()
                .setRadioDiagEngModeNotifications(mRadioEngModeNotifications);
        RadioFrameworkDiagEngListener.getInstance().setSourceNotifications(mSourceNotifications);
        RadioFrameworkDiagEngListener.getInstance().setRadioEngModeNotifications(mRadioEngModeNotifications);
        RadioFrameworkInterface.getInstance().setSourceNotifications(mSourceNotifications);
        RadioFrameworkInterface.getInstance().setDiagNotifications(mRadioEngModeNotifications);
        mRadioAudioManager = RadioAudioManager.getRadioAudioManagerInstance();
        ExternalInputKeyServiceManager.getInstance().setSourceNotifications(mSourceNotifications);
        RadioSettingsManager.getRadioSettingsManager().setSourceNotifications(mSourceNotifications);
        RadioInfotainmentStateManager.getInstance().setSourceNotifications(mSourceNotifications);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for getting the RadioServiceManager instance.
     * @return RadioServiceManager : return the RadioServiceManager instance.
     */
    public static synchronized RadioServiceManager getRadioServiceManagerInstance() {
        TraceLog.entryLog();
        if (sRadioServiceManager == null) {
            synchronized (RadioServiceManager.class) {
                if (sRadioServiceManager == null) {
                    sRadioServiceManager = new RadioServiceManager();
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "RadioServiceManager instance is not null");
        }
        sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_GET_SRV_MNG_INSTANCE);
        TraceLog.exitLog();
        return sRadioServiceManager;
    }

    /**
     * @brief  This method is called when the radio service starts for resume the last radio band.
     * @param  context : instance of Context.
     */
    public void init(final Context context) {
        TraceLog.entryLog();
        RadioFrameworkListener.getInstance().setContext(context);
        // initialize radio database
        DatabaseManager.getDatabaseManagerInstance().initDb(context);
        mSharedPreferences = context.getSharedPreferences(RadioConstants.PREF_RADIO,
                Context.MODE_PRIVATE);
        final int lastBand = mSharedPreferences.getInt(RadioConstants.LAST_BAND,
                RadioConstants.Band.BAND_FM);
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_INIT_LAST_BAND, lastBand);
        mPresetManager = new PresetManager(context, mSourceNotifications);
        TraceLog.log(Log.INFO, TAG, "lastBand :" + lastBand);
        if (mRadioBandManager == null) {
            mRadioBandManager = RadioBandManager.getInstance();
            RadioLogoManager.getInstance().setContext(context);
        } else {
            TraceLog.log(Log.INFO, TAG, "Source Manger is not null");
        }
        mAudioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        mDiagEngModeManager = DiagEngModeManager.getInstance();
        mDiagEngModeManager.init(mRadioEngModeNotifications);
        mRadioCpuComManager.init();
        mDriverDistractionManager.init();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called initialize Keysensemanager
     */
    public void initKeySenseManager() {
        TraceLog.entryLog();
        mRadioKeySenseManager.init(mSourceNotifications);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called Deinitialize Keysensemanager
     */
    public void deIntKeySenseManager() {
        TraceLog.entryLog();
        mRadioKeySenseManager.unRegisterListeners();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for switching the radio band.
     * @param  band : radio band mode need to switch.
     * @paran  reason: reason for source change.
     */
    public void changeWaveBand(int band, int reason) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_CHANGE_WAVE_BAND, new Integer[] {band, reason});
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_CHANGE_WAVE_BAND_ON_APP_STOP, RadioCommonInfo
                .getInstance().getIsAppStop());
        RadioCommonInfo.getInstance().setSourceType(band);
        if (!RadioCommonInfo.getInstance().isRadioSource()) {
            if (reason != AudioModeManager.REASON_SHUTDOWN) {
                RadioFrameworkInterface.getInstance().setBand(RadioConstants.Band.BAND_OFF);
            }
            RadioCommonInfo.getInstance().setPreviousRadioBand(RadioConstants.INVALID_VALUE);
            sLogUtility.info(RadioServiceLogIds.RADIO_SRV_MNGR_NOT_RADIO_SOURCE_BAND_OFF);
        } else {
            RadioCommonInfo.getInstance().setPreviousRadioBand(band);
        }
        // Checking the method status whether current audio is radio or not.
        if (RadioCommonInfo.getInstance().isRadioSource() && !mIsRadioHardKeyRegistered) {
            ExternalInputKeyServiceManager.getInstance().registerRadioExtKeyInputService();
            mIsRadioHardKeyRegistered = true;
        } else if (!RadioCommonInfo.getInstance().isRadioSource() && mIsRadioHardKeyRegistered) {
            ExternalInputKeyServiceManager.getInstance().unRegisterRadioExtKeyInputService();
            mIsRadioHardKeyRegistered = false;
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "unHandled case");
            sLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL, "In else case, not radio source");
        }
        if (mDiagBandChange) {
            if (band != RadioConstants.Band.NONE) {
                onDiagAudioFocusChange(band);
                mDiagBandChange = false;
            } else {
                onDiagAudioFocusChange(RadioConstants.Band.BAND_OFF);
            }
        } else {
            IpcRadioServiceManager.getInstance().clearStationInfo();
            IpcRadioServiceManager.getInstance().clearMetaInfo();
            if (band != RadioConstants.Band.NONE) {
                if (mPresetTuneBandChange && mPresetIndex != RadioConstants.INVALID_VALUE
                        && mPresetStationIdInfo != null) {
                    if (RadioCommonInfo.getInstance().isRadioSource()) {
                        RadioCommonInfo.getInstance().setPreviousRadioBand(RadioConstants.INVALID_VALUE);
                    }
                    tunePreset(mPresetIndex, mPresetStationIdInfo);
                } else {
                    onAudioFocusChange(band, RadioConstants.ActionTypes.ACTION_START);
                }
            } else {
                if (reason != AudioModeManager.REASON_SHUTDOWN) {
                    onAudioFocusChange(band, RadioConstants.ActionTypes.ACTION_STOP);
                }
            }
        }
        if (mRadioBandManager != null) {
            SharedPreferences.Editor editor;
            editor = mSharedPreferences.edit();
            editor.putInt(RadioConstants.LAST_BAND, band);
            editor.apply();
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    LOG_CONSTANT_RADIO_BAND_MANAGER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for registering the callback listener.
     * @param  hmiAidlObj : Instance of IRadioServiceCallback.
     */
    public void registerAsyncCallBack(IRadioServiceCallback hmiAidlObj) {
        mCallbackList.register(hmiAidlObj);
    }

    /**
     * @brief  This method is called for unregister the callback listener.
     * @param  hmiAidlObj : Instance of IRadioServiceCallback.
     */
    public void unregisterAsyncCallBack(IRadioServiceCallback hmiAidlObj) {
        TraceLog.entryLog();
        if (hmiAidlObj != null) {
            mCallbackList.unregister(hmiAidlObj);
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_AIDL_PARAM_IS_NOT_NULL);
        } else {
            mCallbackList.kill();
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    LOG_CONSTANT_HMI_AIDL);
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_AIDL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for registering the announcement callback listener.
     * @param  hmiAidlObj : Instance of IRadioAnnouncementCallback.
     */
    public void registerAsyncAnnouncementCallBack(IRadioAnnouncementCallback hmiAidlObj) {
        mAnnouncementCallbackList.register(hmiAidlObj);
    }

    /**
     * @brief  This method is called for unregister the announcement callback listener.
     * @param  hmiAidlObj : Instance of IRadioAnnouncementCallback.
     */
    public void unregisterAsyncAnnouncementCallBack(IRadioAnnouncementCallback hmiAidlObj) {
        TraceLog.entryLog();
        if (hmiAidlObj != null) {
            mAnnouncementCallbackList.unregister(hmiAidlObj);
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_AIDL_PARAM_IS_NOT_NULL);
        } else {
            mAnnouncementCallbackList.kill();
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    LOG_CONSTANT_HMI_AIDL);
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_AIDL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to seek the next/prev available stations.
     * @param  direction : direction to which the seek wil be performed either next or previous.
     * @param  mode : seek mode normal or PiCode.
     * @return int : returns the seek call status.
     */
    public int seek(int direction, int mode) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_SEEK_PARAMS, new Integer[]{direction, mode});

        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null) {
            RadioCommonInfo.getInstance().setActiveButtonAction(RadioConstants.ActiveButtonAction.NO_ACTION);
            result = mRadioBandManager.seek(direction, mode);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called for getting the current station details.
     * @return StationInfo : return the current station info.
     */
    public StationInfo getCurrentStationInfo() {
        StationInfo stationInfo = null;
        if (mRadioBandManager != null) {
            stationInfo = mRadioBandManager.getCurrentStationInfo();
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        return stationInfo;
    }

    /**
     * @brief  This method is called for getting the current station metadata.
     * @return MetaInfo : return the current metadata.
     */
    public MetaInfo getCurrentMetaData() {
        MetaInfo metaInfo = null;
        if (mRadioBandManager != null) {
            metaInfo = mRadioBandManager.getCurrentMetaData();
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        return metaInfo;
    }

    /**
     * @brief  This method is called to get the radio current wave band
     * @return int : band ID.
     */
    public int getCurrentBand() {
        int band = RadioConstants.Band.BAND_OFF;
        if (mRadioBandManager != null) {
            band = mRadioBandManager.getCurrentBand();
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        return band;
    }

    /**
     * @brief  This method is called to step through the stations irrespective of the station
     *         can be played or no reception.
     * @param  direction : direction to which the seek wil be performed either next or previous
     * @param  mode : seek mode either through frequency  or PI.
     * @param  startFrequencyKhz : starting frequency from which step need to be start, if HMI screen
     *         not available  then frequency will set as RadioService.FREQUENCY_MODE_CURRENT
     * @param  stepSize : value of rotary for next/previous directions
     * @return int : returns the step call status.
     */
    public int step(int direction, int mode, int startFrequencyKhz, int stepSize) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_STEP_PARAMS,
                new Integer[]{direction, mode, startFrequencyKhz, stepSize});

        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null) {
            result = mRadioBandManager.step(direction, mode, startFrequencyKhz, stepSize);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called to tune a frequency.
     * @param  band : radio band name.
     * @param  frequency : frequency to which the station to be tuned.
     * @return int : returns the tune call status.
     */
    public int tuneFrequency(int band, int frequency) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_TUNE_FREQUENCY_PARAMS,
                new Integer[]{band, frequency});

        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null) {
            result = mRadioBandManager.tuneFrequency(band, frequency);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called request the station list scan.
     * @param  sortMode : sort mode for station list
     * @return int : returns the requestScanStationList call status.
     */
    public int requestScanStationList(int sortMode) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceDabLogIds.RSM_RQST_SCAN, sortMode);
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null) {
            RadioCommonInfo.getInstance().setSortMode(sortMode);
            result = mRadioBandManager.requestScanStationList();
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called cancel the station list scan request.
     * @return int : returns the cancelRequestScanStationList call status.
     */
    public int cancelRequestScanStationList() {
        TraceLog.entryLog();
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null && RadioCommonInfo.getInstance().getRefreshListStatus()) {
            result = mRadioBandManager.cancelRequestScanStationList();
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called to tune to a station.
     * @param  stationIdInfo : Instance of StationIdInfo for tuning.
     * @return int : returns the tuneService call status.
     */
    public int tuneService(StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null) {
            result = mRadioBandManager.tuneService(stationIdInfo);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called for getting the preset list.
     * @return List : returns preset list.
     */
    public List<PresetInfo> getPresetList() {
        return mPresetManager.getPresetList();
    }

    /**
     * @brief  This method is called for getting the preset list based on visible item count.
     * @param  visibleItemsCount : Preset list visible item count.
     * @return List : returns preset list.
     */
    public List<PresetInfo> getPresetListVisibleItems(int visibleItemsCount) {
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_GET_PRESET_LIST_VISIBLE_ITEMS, visibleItemsCount);
        return mPresetManager.getPresetListVisibleItems(visibleItemsCount);
    }

    /**
     * @brief Method to get the instance of preset manager.
     * @return PresetManager : Instance of preset manager.
     */
    public PresetManager getPresetManagerInstance() {
        return mPresetManager;
    }

    /**
     * @brief This method is to store preset.
     * @param presetIndex : preset index.
     * @param stationInfo : StationInfo object.
     * @param stationIcon : station icon.
     */
    public void storePreset(int presetIndex, StationInfo stationInfo, String stationIcon) throws JSONException {
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_STORE_PRESET,
                new Integer[]{presetIndex, stationInfo.getFrequency()}, stationIcon);
        mPresetManager.storePreset(presetIndex, stationInfo, stationIcon);
    }

    /**
     * @brief  This method is to delete preset.
     * @param  index : preset index.
     * @return int : delete preset call status.
     */
    public int deletePreset(int index) throws JSONException {
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_DELETE_PRESET, index);
        return mPresetManager.deletePreset(index);
    }

    /**
     * @brief This method is to tune preset.
     * @param presetIndex : preset Index.
     * @param stationIdInfo : Object of StationIdInfo.
     * @return int : tunePreset call status.
     */
    public int tunePreset(int presetIndex, StationIdInfo stationIdInfo) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_TUNE_PRESET,
                new Integer[]{presetIndex, stationIdInfo.getBand()});
        int tuneStatus = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (getCurrentBand() == stationIdInfo.getBand() || mPresetTuneBandChange) {
            PresetList presetList = mPresetManager.tunePresetList(presetIndex - ONE_VALUE);
            TraceLog.log(Log.INFO, RadioConstants.TAG,
                    "tunePreset stationName" + presetList.getStationName());
            sLogUtility.info(RadioServiceLogIds.RADIO_SRV_MNGR_TUNE_PRESET_STATION_NAME,
                    presetList.getStationName());
            if (stationIdInfo.getBand() == RadioConstants.Band.BAND_DAB) {
                RadioCommonInfo.getInstance().setTunedPresetStationName(presetList.getStationName());
                RadioCommonInfo.getInstance().setTunedPresetStationShortName(presetList.getStationShortName());
            }
            mRadioBandManager = RadioBandManager.getInstance();
            if (mRadioBandManager != null) {
                tuneStatus = mRadioBandManager.tunePreset(presetList, stationIdInfo);
            } else {
                sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
                TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
            }
            mPresetTuneBandChange = false;
            mPresetIndex = RadioConstants.INVALID_VALUE;
            mPresetStationIdInfo = null;
        } else if (stationIdInfo.getBand() != RadioConstants.Band.NONE) {
            mPresetTuneBandChange = true;
            mPresetIndex = presetIndex;
            mPresetStationIdInfo = stationIdInfo;
            tuneStatus = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
        } else {
            sLogUtility.info(RadioServiceLogIds.RADIO_OBJECT_REFERENCE_NOT_NULL,
                    "In else case,Invalid value");
        }
        TraceLog.exitLog();
        return tuneStatus;
    }

    /**
     * @brief  This method is called to fast seek through the band frequency range.
     * @param  direction : direction to which the seek wil be performed either next or previous.
     * @param  mode : scan mode either through frequency or PI.
     * @param  isDirectTune : Identify whether tune scan from direct tune or not.
     * @return int : returns the scan call status.
     */
    public int tuneScan(int direction, int mode, boolean isDirectTune) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_TUNE_SCAN_PARAMS,
                new Integer[]{direction, mode});
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null) {
            //Fast seek started from HU via long press.
            RadioCommonInfo.getInstance().setActiveButtonAction(RadioConstants
                    .ActiveButtonAction.TOUCH_FAST_SEEK);
            result = mRadioBandManager.tuneScan(direction, mode, isDirectTune);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called to cancel the station fast seek.
     *         When this method is called fast seek will be cancelled and
     *         the station at the start of the fast seek will be tuned.
     * @return int : returns the cancel scan status.
     */
    public int cancelTuneScan() {
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null) {
            result = mRadioBandManager.cancelTuneScan();
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called to stop the station fast seek. When this method is called
     *         fast seek will be cancelled and the last detected station will be tuned.
     * @return int : returns the stop scan status.
     */
    public int stopTuneScan() {
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null) {
            result = mRadioBandManager.stopTuneScan();
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called to request the station list.
     * @param  band : Band name.
     * @param  index : Start index of the list item
     * @param  size : Total list item count required
     * @param  sortMode : sort mode of station list
     */
    public void requestGetStationList(int band, int index, int size, int sortMode) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_GET_STATION_LIST_PARAMS,
                new Integer[]{band, index, size});
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_RADIO_BAND_MANAGER + mRadioBandManager);
        if (mRadioBandManager != null) {
            mRadioBandManager.requestGetStationList(band, index, size, sortMode);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to cancel the station seek. When this method is called
     *         seeking will be cancelled and the station at the start of the seek will be tuned.
     * @return int : returns the cancelSeek status.
     */
    public int cancelSeek() {
        TraceLog.entryLog();
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null) {
            result = mRadioBandManager.cancelSeek();
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called to stop the station seek. When this method is called
     *         seeking will be cancelled and the last detected station will be tuned.
     * @return int : returns the stopSeek status.
     */
    public int stopSeek() {
        TraceLog.entryLog();
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null) {
            result = mRadioBandManager.stopSeek();
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called to request the state of audio ie,MUTE ON or MUTE OFF.
     * @return int : Returns the mute state either mute on or mute off.
     */
    public int requestRadioMuteState() {
        return mRadioAudioManager.requestRadioMuteState();
    }

    /**
     * @brief This method is called to changing the audio mute state.
     * @param muteState : Mute state either mute on or mute off.
     */
    public void changeRadioMute(int muteState) {
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_CHANGE_RADIO_MUTE, muteState);
        mRadioAudioManager.changeRadioMute(muteState);
    }

    /**
     * @brief  This method called for begin broadcast.
     * @return int : returns registered broad cast count.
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
     * @return int : returns registered announcement broad cast count.
     * @brief This method called for begin announcement broadcast.
     */
    int beginAnnouncementBroadcast() {
        TraceLog.entryLog();
        int announcementBroadcastCount = 0;
        if (!mAnnouncementBroadCastConnection) {
            mAnnouncementBroadCastConnection = true;
            announcementBroadcastCount = mAnnouncementCallbackList.beginBroadcast();
        }
        TraceLog.exitLog();
        return announcementBroadcastCount;
    }

    /**
     * @brief  This method called for begin image info broadcast.
     * @return int : returns registered image info broad cast count.
     */
    int beginImageInfoBroadcast() {
        TraceLog.entryLog();
        int imageInfoBroadcastCount = 0;
        if (!mImageInfoBroadCastConnection) {
            mImageInfoBroadCastConnection = true;
            imageInfoBroadcastCount = mImageInfoCallbackList.beginBroadcast();
        }
        TraceLog.exitLog();
        return imageInfoBroadcastCount;
    }

    /**
     * @brief  This method called for engineering mode begin broadcast.
     * @return int : Returns registered broadcast count.
     */
    int beginDiagEngBroadcast() {
        TraceLog.entryLog();
        int diagBroadcastCount = 0;
        if (!mRadioServiceDiagEngBroadcastConnection) {
            mRadioServiceDiagEngBroadcastConnection = true;
            diagBroadcastCount = mRadioServiceDiagCallback.beginBroadcast();
        }
        TraceLog.exitLog();
        return diagBroadcastCount;
    }


    /**
     * @brief  This method called for begin connection info broadcast.
     * @return int : returns registered connection info broad cast count.
     */
    int beginConnectionInfoBroadcast() {
        TraceLog.entryLog();
        int connectionInfoBroadcastCount = 0;
        if (!mConnectionInfoBroadCastConnection) {
            mConnectionInfoBroadCastConnection = true;
            connectionInfoBroadcastCount = mConnectionCallbackList.beginBroadcast();
        }
        TraceLog.exitLog();
        return connectionInfoBroadcastCount;
    }

    /**
     * @brief This method called on finish broadcast.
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
     * @brief This method called on finish announcement broadcast.
     */
    void finishAnnouncementBroadcast() {
        TraceLog.entryLog();
        if (mAnnouncementBroadCastConnection) {
            mAnnouncementCallbackList.finishBroadcast();
            mAnnouncementBroadCastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method called on finish image info broadcast.
     */
    void finishImageInfoBroadcast() {
        TraceLog.entryLog();
        if (mImageInfoBroadCastConnection) {
            mImageInfoCallbackList.finishBroadcast();
            mImageInfoBroadCastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method called on finish connection info broadcast.
     */
    void finishConnectionInfoBroadcast() {
        TraceLog.entryLog();
        if (mConnectionInfoBroadCastConnection) {
            mConnectionCallbackList.finishBroadcast();
            mConnectionInfoBroadCastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method called on engineering mode finish broadcast.
     */
    void finishDiagEngBroadcast() {
        TraceLog.entryLog();
        if (mRadioServiceDiagEngBroadcastConnection) {
            mRadioServiceDiagCallback.finishBroadcast();
            mRadioServiceDiagEngBroadcastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method called for engineering mode begin broadcast.
     * @return int : Returns registered broadcast count.
     */
    int beginDiagEngDeviceInfoBroadcast() {
        TraceLog.entryLog();
        int broadcastCount = RadioConstants.ZERO_VALUE;
        sLogUtility.info(RadioServiceLogIds.DIAG_ENG_MODE_MNGR_START_DIAG, mRadioDeviceInfoBroadcastConnection);
        if (!mRadioDeviceInfoBroadcastConnection) {
            mRadioDeviceInfoBroadcastConnection = true;
            broadcastCount = mRadioDeviceInfoCallback.beginBroadcast();
        }
        TraceLog.exitLog();
        return broadcastCount;
    }

    /**
     * @brief This method called on finish broadcast.
     */
    void finishDiagEngDeviceInfoBroadcast() {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.FINISH_DIAG_ENG_DEVICEINFO_BROADCAST, mRadioDeviceInfoBroadcastConnection);
        if (mRadioDeviceInfoBroadcastConnection) {
            mRadioDeviceInfoCallback.finishBroadcast();
            mRadioDeviceInfoBroadcastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method called for engineering mode begin broadcast.
     * @return int : Returns registered broadcast count.
     */
    int beginHardwareInspectionBroadcast() {
        TraceLog.entryLog();
        int broadcastCount = RadioConstants.ZERO_VALUE;
        sLogUtility.info(RadioServiceLogIds.DIAG_ENG_MODE_MNGR_START_HARDWARE_INSPECTION,
                mRadioDeviceInfoBroadcastConnection);
        if (!mRadioDeviceInfoBroadcastConnection) {
            mRadioDeviceInfoBroadcastConnection = true;
            broadcastCount = mRadioHardwareInspectionCallbackRemoteCallbackList.beginBroadcast();
        }
        TraceLog.exitLog();
        return broadcastCount;
    }

    /**
     * @brief This method called on finish broadcast.
     */
    void finishHardwareInspectionBroadcast() {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.FINISH_HARDWARE_INSPECTION_BROADCAST, mRadioDeviceInfoBroadcastConnection);
        if (mRadioDeviceInfoBroadcastConnection) {
            mRadioHardwareInspectionCallbackRemoteCallbackList.finishBroadcast();
            mRadioDeviceInfoBroadcastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method returns HMI callback list.
     * @return RemoteCallbackList : return callback list of AIDL subscribers.
     */
    RemoteCallbackList<IRadioServiceCallback> getCallbackList() {
        return mCallbackList;
    }

    /**
     * @brief  This method returns HMI announcement callback list.
     * @return RemoteCallbackList : return callback list of AIDL subscribers.
     */
    RemoteCallbackList<IRadioAnnouncementCallback> getAnnouncementCallbackList() {
        return mAnnouncementCallbackList;
    }

    /**
     * @brief  This method returns HMI callback list.
     * @return RemoteCallbackList : return callback list of AIDL subscribers.
     */
    RemoteCallbackList<IRadioServiceDiagCallback> getDiagCallbackList() {
        return mRadioServiceDiagCallback;
    }

    /**
     * @brief  This method returns RadioDeviceInfo callback list.
     * @return RemoteCallbackList : return callback list of AIDL subscribers.
     */
    RemoteCallbackList<IRadioDeviceInfoCallback> getRadioDeviceInfoList() {
        return mRadioDeviceInfoCallback;
    }

    /**
     * @brief  This method returns RadioDeviceInfo callback list.
     * @return RemoteCallbackList : return callback list of AIDL subscribers.
     */
    RemoteCallbackList<IRadioImageInfoCallback> getRadioDeviceImageInfoList() {
        return mImageInfoCallbackList;
    }

    /**
     * @brief  This method returns RadioConnectionInfo callback.
     * @return RemoteCallbackList : return callback list of AIDL subscribers.
     */
    RemoteCallbackList<IRadioConnectionCallback> getRadioConnectionInfoList() {
        return mConnectionCallbackList;
    }

    /**
     * @brief  This method returns IRadioHardwareInspection callback.
     * @return RemoteCallbackList : return callback list of AIDL subscribers.
     */
    RemoteCallbackList<IRadioHardwareInspectionCallback> getRadioHardwareInspectionCallback() {
        return mRadioHardwareInspectionCallbackRemoteCallbackList;
    }

    /**
     * @brief This method gets notified from the RadioAudioManager, when the
     *        source changes .
     * @param sourceType : source type AM/FM.
     * @param action : action start or stop.
     */
    public void onAudioFocusChange(int sourceType, int action) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_AUDIO_FOCUS, new Integer[]{sourceType, action});
        TraceLog.log(Log.INFO, TAG, "sourceType" + sourceType + "action" + action);
        switch (action) {
            case RadioConstants.ActionTypes.ACTION_START:
                if (mRadioBandManager != null) {
                    if (RadioCommonInfo.getInstance().getProfileSwitchedStatus()) {
                        sLogUtility.warn(RadioServiceLogIds.RSM_PROFILE_SWITCH_STATUS_TRUE);
                        StationInfo profileStationInfo = RadioCommonInfo.getInstance().getCurrentProfileStationInfo();
                        if (profileStationInfo != null) {
                            TraceLog.log(Log.INFO, RadioConstants.TAG, "onAudioFocusChange profileStationInfo : "
                                    + profileStationInfo.toString());
                            //tune if data available from profile
                            RadioFrameworkInterface.getInstance().tune(profileStationInfo.getId(),
                                    RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF);
                        } else {

                            sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "profileStationInfo is null");

                        }
                        RadioCommonInfo.getInstance().setProfileSwitchedStatus(false);
                    } else {
                        TraceLog.log(Log.INFO, RadioConstants.TAG, "getProfileSwitchedStatus is false");
                    }
                    mRadioBandManager.changeWaveBand(sourceType);
                } else {
                    sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
                    TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
                }
                break;

            case RadioConstants.ActionTypes.ACTION_STOP:
                if (mRadioBandManager != null) {
                    cancelRequestScanStationList();
                    mRadioBandManager.changeWaveBand(RadioConstants.Band.BAND_OFF);
                } else {
                    sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
                    TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
                }
                break;

            default:
                sLogUtility.warn(RadioServiceLogIds
                        .RADIO_SRV_AUDIO_FOCUS_NOT_HANDLED);
                TraceLog.log(Log.INFO, TAG, "default onAudioFocusChange");
                break;

        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to play confirmation tone based on the tone type.
     * @param  toneType : Type of tone to be played.
     */
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_CONFIRMATION_TONE_TYPE, toneType);
        switch (toneType) {
            case RadioConstants.confirmationTones.CONFIRMATION_TONE_1:
                mRadioAudioManager.playConfirmationTone(RadioConstants.confirmationTones
                        .CONFIRMATION_TONE_1);
                break;
            case RadioConstants.confirmationTones.CONFIRMATION_TONE_3:
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Type of tone to be played" + toneType);
                setPlayConfirmationTone3();
                break;
            default:
                sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_INVALID_CONFIRMATION_TONE);
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Confirmation tone type is invalid");
                break;

        }
        TraceLog.exitLog();
    }

    /**
     * @brief  setting the play confirmation tone of tone type 3.
     */
    public void setPlayConfirmationTone3() {
        TraceLog.entryLog();
        boolean isPresetListEmpty = false;
        List<PresetInfo> presetInfoList = mPresetManager.getPresetList();
        if (presetInfoList != null) {
            for (PresetInfo presetInfo : presetInfoList) {
                if (presetInfo.getBand() != RadioConstants.INVALID_VALUE) {
                    isPresetListEmpty = true;
                    break;
                }
            }
        }
        if (!isPresetListEmpty) {
            if (mAudioManager != null) {
                mAudioManager.playSoundEffect(RadioConstants.confirmationTones.FX_KEYPRESS_INVALID);
            }
        } else {
            sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_PRESET_LIST_NOT_EMPTY);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "Preset list not empty");

        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Diag/EngineeringMode/DealerMode Start notification. After receiving a request,
     *         IRadioServiceDiagCallback.onModeStart is notified.
     * @param  diagMode : Mode type.
     * @param  diagcallback : diag callback
     * @return int : Returns result success or failure.
     */
    public int startDiagEngineeringMode(int diagMode, IRadioServiceDiagCallback diagcallback) {
        TraceLog.entryLog();

        // register the diag callback once the diag mode starts
        int result = RadioConstants.TunerResult.TUNER_RESULT_ERR_PARAM;
        if (sLogUtility != null) {
            sLogUtility.info(RadioServiceLogIds.RADIO_SRV_START_ENGINEERING_MODE, diagMode);
        }
        if (diagMode != RadioConstants.DiagMode.DIAG_MODE_OFF) {
            if (RadioCommonInfo.getInstance().getDiagEngModeStatus() == RadioConstants.DiagMode.DIAG_MODE_OFF) {
                if (diagcallback != null) {
                    mRadioServiceDiagCallback.register(diagcallback);
                    mIRadioServiceDiagCallback = diagcallback;
                    result = mDiagEngModeManager.startDiagEngineeringMode(diagMode);
                    RadioCommonInfo.getInstance().setDiagEngModeStatus(diagMode);
                } else {
                    if (sLogUtility != null) {
                        sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "diagCallBack");
                    }
                    TraceLog.log(Log.INFO, TAG, DIAG_ENG_ERROR_MSG);
                }
            } else if (diagMode == RadioCommonInfo.getInstance().getDiagEngModeStatus()) {
                result = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
            } else {
                TraceLog.log(Log.INFO, TAG, "Can not start mode. Mode is already active");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Can not start mode");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  When endDiagEngineeringMode is called, a registered Callback is disabled.
     * @param  diagMode : Mode type.
     * @return int : Returns result success or failure.
     */
    public int endDiagEngineeringMode(int diagMode) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_END_ENGINEERING_MODE, diagMode);
        int result = RadioConstants.TunerResult.TUNER_RESULT_ERR_PARAM;
        if (diagMode != RadioConstants.DiagMode.DIAG_MODE_OFF
                && diagMode == RadioCommonInfo.getInstance().getDiagEngModeStatus()) {
            if (mDiagEngModeManager != null) {
                result = mDiagEngModeManager.endDiagEngineeringMode(diagMode);
                RadioCommonInfo.getInstance().setDiagEngModeStatus(RadioConstants.DiagMode.DIAG_MODE_OFF);
            } else {
                sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        OBJECT_DIAG_ENGMODE_MANAGER);
                TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Can not end mode");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Method to remove removeRadioServiceDiagCallback.
     */
    public void removeRadioServiceDiagCallback() {

        if (mIRadioServiceDiagCallback != null) {
            mRadioServiceDiagCallback.unregister(mIRadioServiceDiagCallback);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mIRadioServiceDiagCallback");
        }

    }

    /**
     * @brief  Request to acquire Current Station. After receiving the request, a value acquired
     *         by IRadioServiceDiagCallback.onCurrentStation is notified.
     * @param  diagMode : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns result success or failure.
     */
    public int requestGetCurrentStation(int diagMode, int sequenceNo) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_GET_CURRENT_STATION_PARAMS,
                new Integer[]{diagMode, sequenceNo});
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mDiagEngModeManager != null) {
            result = mDiagEngModeManager.requestGetCurrentStation(diagMode, sequenceNo);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, "DiagEngModeManager is null.");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Request to acquire AM signal Qualtiy. After receiving a request, the value acquired
     *         by IRadioServiceDiagCallback.onSignalQualityAm is notified.
     * @param  diagMode : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns result success or failure.
     */
    public int requestGetSignalQualityAm(int diagMode, int sequenceNo) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_GET_SIGNAL_QUALITY_AM_PARAMS,
                new Integer[]{diagMode, sequenceNo});
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mDiagEngModeManager != null) {
            result = mDiagEngModeManager.requestGetSignalQualityAm(diagMode, sequenceNo);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Request to acquire Antenna Status.After receiving the request, the value acquired
     *         by IRadioServiceDiagCallback.onAntennaStatus is notified.
     * @param  diagMode : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns result success or failure.
     */
    public int requestGetAntennaStatus(int diagMode, int sequenceNo) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_GET_ANTENNA_STATUS_PARAMS,
                new Integer[]{diagMode, sequenceNo});
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mDiagEngModeManager != null) {
            result = mDiagEngModeManager.requestGetAntennaStatus(diagMode, sequenceNo);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Request to acquire FM signal Quality. After receiving a request, the value acquired
     *         by IRadioServiceDiagCallback.onSignalQualityFm is notified.
     * @param  diagMode : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns result success or failure.
     */
    public int requestGetSignalQualityFm(int diagMode, int sequenceNo) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_GET_SIGNAL_QUALITY_FM_PARAMS,
                new Integer[]{diagMode, sequenceNo});
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mDiagEngModeManager != null) {
            result = mDiagEngModeManager.requestGetSignalQualityFm(diagMode, sequenceNo);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @param diagMode   : Mode type.
     * @param sequenceNo : Sequence number.
     * @return int : Returns result success or failure.
     * @brief Request to acquire DAB signal Quality. After receiving a request, the value acquired
     *        by IRadioServiceDiagCallback.onSignalQualityDab is notified.
     */
    public int requestGetSignalQualityDab(int diagMode, int sequenceNo) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_GET_SIGNAL_QUALITY_DAB_PARAMS,
                new Integer[]{diagMode, sequenceNo});
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mDiagEngModeManager != null) {
            result = mDiagEngModeManager.requestGetSignalQualityDab(diagMode, sequenceNo);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Alternative Frequency.HMI acquires Alternative Frequency setting.
     * @return int : Returns an integer value realted to AF setting(ON/OFF).
     */
    public int getAf() {
        TraceLog.entryLog();
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mDiagEngModeManager != null) {
            result = mDiagEngModeManager.getAf();
            TraceLog.log(Log.INFO, TAG, "getAf Value : " + result);
            ArrayMap<Integer, Integer> settingsCashData = SettingsValueConstants.getInstance().getSettings();
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE + SettingsValueConstants.getInstance().getSettings());
            if (result == RadioConstants.AfType.AF_TYPE_ON) {
                settingsCashData.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES,
                        RadioConstants.SETTINGS_ENABLE);
                settingsCashData.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY,
                        RadioConstants.SETTINGS_ENABLE);
            } else {
                settingsCashData.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES,
                        RadioConstants.SETTINGS_DISABLE);
                settingsCashData.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY,
                        RadioConstants.ONE_VALUE);
            }
            if (result == RadioConstants.AfType.AF_TYPE_ON) {
                try {
                    if (mRadioSettingsManager != null) {
                        mRadioSettingsManager.setRadioAlternativeFrequency(RadioConstants.SETTINGS_ENABLE);
                    }
                } catch (RemoteException e) {
                    TraceLog.exceptionLog(JSON_EXCEPTION, e);
                }
            } else {
                try {
                    if (mRadioSettingsManager != null) {
                        mRadioSettingsManager.setRadioAlternativeFrequency(RadioConstants.SETTINGS_DISABLE);
                    }
                } catch (RemoteException e) {
                    TraceLog.exceptionLog(JSON_EXCEPTION, e);
                }
            }
            TraceLog.log(Log.INFO, TAG, "Cache Values : " + SettingsValueConstants.getInstance().getSettings());
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief This method is used to get the status of Alternative frequency status from cashe .
     * @return Alternative frequency status.
     */
    public int getAfStatusFromCashe() {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceDabLogIds.RSERM_GET_AF_FROM_CACHE);
        ArrayMap<Integer, Integer> settingsCashData = SettingsValueConstants.getInstance().getSettings();
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE + SettingsValueConstants.getInstance().getSettings());
        TraceLog.exitLog();
        return settingsCashData.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES);
    }

    /**
     * @brief This method is to set alternative frequency type
     * @param afType : Integer value representing alternative frequency type (ON/OFF)
     * @return int: Returns an integer value related to AF setting(ON/OFF)
     */
    public int setAf(int afType) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceDabLogIds.RSERM_SET_AF, afType);
        int resultAf = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        int resultRegional = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        int resultStatus = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null) {
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE + SettingsValueConstants.getInstance().getSettings());
            sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_CACHED_LIST_ID,
                    LOG_CONSTANT_BEFORE + SettingsValueConstants.getInstance().getSettings().toString());
            ArrayMap<Integer, Integer> settingsCashItems = SettingsValueConstants.getInstance().getSettings();
            if (afType == RadioConstants.ONE_VALUE) {
                settingsCashItems.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES,
                        RadioConstants.ONE_VALUE);
                settingsCashItems.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY,
                        RadioConstants.ONE_VALUE);
            } else if (afType == RadioConstants.ZERO_VALUE) {
                settingsCashItems.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES,
                        RadioConstants.ZERO_VALUE);
                settingsCashItems.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY,
                        RadioConstants.ONE_VALUE);
            } else {
                sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_DEFAULT_ELSE_CASE_LOG, "In else case,invalid afType");
            }
            if (settingsCashItems.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES)
                    == RadioConstants.SETTINGS_DISABLE && settingsCashItems.get(SysInterfaceConstant
                    .Kind.RADIO_REGIONAL_RES) == RadioConstants.SETTINGS_DISABLE) {
                sLogUtility.info(RadioServiceDabLogIds.RSERM_SET_AF_ENTRY, "Entry1");
                TraceLog.log(Log.INFO, TAG, "Entry1");
                resultAf = mRadioBandManager.setAf(RadioConstants.AfType.AF_TYPE_OFF);
                resultRegional = mRadioBandManager.setServiceFollowing(RadioConstants.ServiceLinkType
                        .SERVICELINK_TYPE_OFF);
            } else if (settingsCashItems.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES)
                    == RadioConstants.SETTINGS_ENABLE && settingsCashItems.get(SysInterfaceConstant
                    .Kind.RADIO_REGIONAL_RES) == RadioConstants.SETTINGS_DISABLE) {
                sLogUtility.info(RadioServiceDabLogIds.RSERM_SET_AF_ENTRY, "Entry2");
                TraceLog.log(Log.INFO, TAG, "Entry2");
                resultAf = mRadioBandManager.setAf(RadioConstants.AfType.AF_TYPE_AF);
                if (RadioCommonInfo.getInstance().getDabPresence()) {
                    resultRegional = mRadioBandManager.setServiceFollowing(RadioConstants.ServiceLinkType
                            .SERVICELINK_TYPE_ON);
                } else {
                    resultRegional = mRadioBandManager.setServiceFollowing(RadioConstants.ServiceLinkType
                            .SERVICELINK_TYPE_OFF);
                }
            } else if (settingsCashItems.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES)
                    == RadioConstants.SETTINGS_DISABLE && settingsCashItems.get(SysInterfaceConstant
                    .Kind.RADIO_REGIONAL_RES) == RadioConstants.SETTINGS_ENABLE) {
                sLogUtility.info(RadioServiceDabLogIds.RSERM_SET_AF_ENTRY, "Entry3");
                TraceLog.log(Log.INFO, TAG, "Entry3");
                resultAf = mRadioBandManager.setAf(RadioConstants.AfType.AF_TYPE_REGION);
                resultRegional = mRadioBandManager.setServiceFollowing(RadioConstants.ServiceLinkType
                        .SERVICELINK_TYPE_OFF);
            } else if (settingsCashItems.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES)
                    == RadioConstants.SETTINGS_ENABLE && settingsCashItems.get(SysInterfaceConstant
                    .Kind.RADIO_REGIONAL_RES) == RadioConstants.SETTINGS_ENABLE) {
                sLogUtility.info(RadioServiceDabLogIds.RSERM_SET_AF_ENTRY, "Entry4");
                TraceLog.log(Log.INFO, TAG, "Entry4");
                resultAf = mRadioBandManager.setAf(RadioConstants.AfType.AF_TYPE_ON);
                if (RadioCommonInfo.getInstance().getDabPresence()) {
                    resultRegional = mRadioBandManager.setServiceFollowing(RadioConstants.ServiceLinkType
                            .SERVICELINK_TYPE_ON);
                } else {
                    resultRegional = mRadioBandManager.setServiceFollowing(RadioConstants.ServiceLinkType
                            .SERVICELINK_TYPE_OFF);
                }
            } else {
                sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "settingsCacheItems");
            }
            if (resultAf == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS
                    && resultRegional == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                sLogUtility.info(RadioServiceDabLogIds.RSERM_SET_AF_ENTRY, LOG_CONSTANT_OBJECT_SUCCESS);
                resultStatus = RadioConstants.SUCCESS_VALUE;
                TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE + SettingsValueConstants.getInstance().getSettings());
                ArrayMap<Integer, Integer> settingsCashData = SettingsValueConstants.getInstance().getSettings();
                if (afType == RadioConstants.ONE_VALUE) {
                    settingsCashData.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES,
                            RadioConstants.ONE_VALUE);
                    settingsCashData.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY,
                            RadioConstants.ONE_VALUE);
                    //Update Profile
                    RadioSettingsManager.getRadioSettingsManager().updateProfile();
                    if (mRadioSettingsManager != null) {
                        try {
                            mRadioSettingsManager.setRadioAlternativeFrequency(SettingsValueConstants.getInstance()
                                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES));
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog(REMOTE_EXCEPTION, e);
                        }
                    }
                } else if (afType == RadioConstants.ZERO_VALUE) {
                    settingsCashData.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES,
                            RadioConstants.ZERO_VALUE);
                    settingsCashData.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY,
                            RadioConstants.ONE_VALUE);
                    //Update Profile
                    RadioSettingsManager.getRadioSettingsManager().updateProfile();
                    if (mRadioSettingsManager != null) {
                        try {
                            mRadioSettingsManager.setRadioAlternativeFrequency(SettingsValueConstants.getInstance()
                                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES));
                        } catch (RemoteException e) {
                            TraceLog.exceptionLog(REMOTE_EXCEPTION, e);
                        }
                    }
                } else {
                    sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            LOG_CONSTATNT_AF_INVALID);
                }
            }
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE + SettingsValueConstants.getInstance().getSettings());
            sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_CACHED_LIST_ID,
                    LOG_CONSTANT_OBJECT_AFTER + SettingsValueConstants.getInstance().getSettings().toString());

        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return resultStatus;
    }

    /**
     * @brief  Request to acquire time data receiving signal.
     * @param  diagMode : Mode type.
     * @param  sequenceNo : Sequence number.
     * @return int : Returns result success or failure .
     */
    public int requestGetRadioHistoricalData(int diagMode, int sequenceNo) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_GET_RADIO_HISTORICAL_DATA,
                new Integer[]{diagMode, sequenceNo});
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mDiagEngModeManager != null) {
            result = mDiagEngModeManager.requestGetRadioHistoricalData(diagMode, sequenceNo);
            sLogUtility.info(RadioServiceLogIds.RADIO_SRV_GET_RADIO_HISTORY, result);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Frequency tuning request for Diag/Engineering mode.
     * @param  band : Wave band for tuning.
     * @param  tunerType : Tuner for tuning.
     * @param  frequency : frequency for tuning.
     * @return int : Returns result success or failure.
     */
    public int requestTuneFrequency(int band, int tunerType, int frequency) {
        TraceLog.entryLog();

        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band
                + RadioConstants.TAG_TUNER_TYPE + tunerType + " frequency: " + frequency);
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_TUNE_FREQUENCY_PARAMS,
                new Integer[]{band, tunerType, frequency});
        int status = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (band == RadioConstants.Band.BAND_CURRENT) {
            band = RadioCommonInfo.getInstance().getSourceType();
        }
        if (mDiagEngModeManager != null) {
            status = mDiagEngModeManager.requestTuneFrequency(band, tunerType, frequency);
            sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_TUNE_FREQUENCY, status);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Step request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @param  tunerType : Tuner for tuning.
     * @param  direction : Frequency for tuning.
     * @return int : Returns result success or failure.
     */
    public int requestStep(int band, int tunerType, int direction) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band
                + RadioConstants.TAG_TUNER_TYPE + tunerType + " direction: " + direction);
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_STEP_PARAMS,
                new Integer[]{band, tunerType, direction});
        int status = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (band == RadioConstants.Band.BAND_CURRENT) {
            band = RadioCommonInfo.getInstance().getSourceType();
        }
        if (mDiagEngModeManager != null) {
            status = mDiagEngModeManager.requestStep(band, tunerType, direction);
            sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_STEP, status);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Seek Request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @param  tunerType : Tuner for tuning.
     * @param  direction : Seek direction.
     * @return int : Returns result success or failure.
     */
    public int requestSeek(int band, int tunerType, int direction) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band
                + RadioConstants.TAG_TUNER_TYPE + tunerType + " direction: " + direction);
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_SEEK_PARAMS,
                new Integer[]{band, tunerType, direction});
        int status = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (band == RadioConstants.Band.BAND_CURRENT) {
            band = RadioCommonInfo.getInstance().getSourceType();
        }
        if (mDiagEngModeManager != null) {
            status = mDiagEngModeManager.requestSeek(band, tunerType, direction);
            sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_SEEK, status);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_STATUS + status);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief  Seek cancel for Diag/Engineering mode.
     * @return int : Returns result success or failure.
     */
    public int requestCancelSeek() {
        TraceLog.entryLog();
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mDiagEngModeManager != null) {
            result = mDiagEngModeManager.requestCancelSeek();
            sLogUtility.info(RadioServiceLogIds.RADIO_SRV_CANCEL_SEEK, result);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Seek stop for Diag/Engineering mode.
     * @return int : Returns result success or failure.
     */
    public int requestStopSeek() {
        TraceLog.entryLog();
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mDiagEngModeManager != null) {
            result = mDiagEngModeManager.requestStopSeek();
            sLogUtility.info(RadioServiceLogIds.RADIO_SRV_STOP_SEEK, result);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Band Switching request for announcement mode.
     * @param  band : Wave band.
     * @return int : Returns result success or failure.
     */
    public int announcementBandChange(int band) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_CHANGE_BAND, band);
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band);
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioMediaDiagNotifications != null) {
            sLogUtility.info(RadioServiceLogIds.RADIO_ANNOUNCEMENT_BAND_CHANGE_CALLED, band);
            mRadioMediaDiagNotifications.onDiagBandChange(band);
            result = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mRadioMediaDiagNotifications");
            TraceLog.log(Log.INFO, TAG, "mRadioMediaDiagNotifications is null");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Band Switching request for Diag/Engineering mode.
     * @param  band : Wave band.
     * @return int : Returns result success or failure.
     */
    public int requestChangeBand(int band) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_CHANGE_BAND, band);
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band);
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (band != RadioCommonInfo.getInstance().getSourceType()) {
            if (mRadioMediaDiagNotifications != null) {
                sLogUtility.info(RadioServiceDabLogIds.DIAG_BAND_CHANGE_CALLED, band);
                mRadioMediaDiagNotifications.onDiagBandChange(band);
                mDiagBandChange = true;
                result = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
            } else {
                sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mRadioMediaDiagNotifications");
                TraceLog.log(Log.INFO, TAG, "mRadioMediaDiagNotifications is null");
            }
        } else {
            result = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
            mRadioEngModeNotifications.onDiagRequestResult(result,
                    RadioConstants.DiagRequestType.DIAG_REQUEST_TYPE_CHANGEBAND);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Method to change band by diag mode.
     * @param band : Wave band.
     */
    public void onDiagAudioFocusChange(int band) {
        TraceLog.entryLog();
        if (mDiagEngModeManager != null) {
            int result = mDiagEngModeManager.requestChangeBand(band);
            sLogUtility.info(RadioServiceLogIds.RADIO_SRV_CHANGE_BAND, result);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Request register Write of Tuner IC device for Diag/Engineering mode.
     * @param  length : Length of data to be written (maximum size 65535).
     * @param  writeData : Data to be written.
     * @return int : Returns result success or failure.
     */
    public int requestWriteDevice(int length, String writeData) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "length: " + length + " writeData: "
                + writeData);
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_WRITE_DEVICE, length, writeData);
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mDiagEngModeManager != null) {
            result = mDiagEngModeManager.requestWriteDevice(length, writeData);
            sLogUtility.info(RadioServiceLogIds.RADIO_SRV_WRITE_DEVICE, result);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Register Read request of Tuner IC device for Diag/Engineering mode.
     * @param  length : Length of data to be written (maximum size 65535).
     * @param  readAddress : Read Address.
     * @return int : Returns result success or failure.
     */
    public int requestReadDevice(int length, String readAddress) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "length: " + length + " readAddress: "
                + readAddress);
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_READ_DEVICE, length, readAddress);
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mDiagEngModeManager != null) {
            result = mDiagEngModeManager.requestReadDevice(length, readAddress);
            sLogUtility.info(RadioServiceLogIds.RADIO_SRV_READ_DEVICE, result);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_RESULT + result);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief This method used for setting playing preset index.
     * @param index : index of playing preset item.
     */
    public void setMixedPresetIndex(int index) {
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_SET_MIXED_PRESET_INDEX, index);

        // Setting the currently playing preset item index.
        RadioCommonInfo.getInstance().setPresetIndex(index);
    }

    /**
     * @brief  Request to change active radio.
     * @param  changeActive : Flag used to change the active screen.
     * @return int : Returns the result.
     */
    public int changeActiveRadio(boolean changeActive) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_CHANGE_ACTIVE_RADIO, changeActive);
        int tunerErrorResult = RadioConstants.TUNER_RESULT_ERR_NOTSUPPORT;
        if (!changeActive) {
            tunerErrorResult = RadioConstants.TUNER_RESULT_ERR_NOTSUPPORT;
        }
        TraceLog.exitLog();
        return tunerErrorResult;
    }

    /**
     * @brief  Request to get configured region.
     * @return String : Returns configured region.
     */
    public String getConfiguredRegion() {
        TraceLog.entryLog();
        String region = null;
        if (mDiagEngModeManager != null) {
            region = mDiagEngModeManager.getConfiguredRegion();
            sLogUtility.info(RadioServiceLogIds.RADIO_SRV_CONFIGURED_REGION, region);
            TraceLog.log(Log.INFO, TAG, "region: " + region);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
        return region;
    }

    /**
     * @param audioState : Audio state pause or resume.
     * @brief Method to set the audio pause/resume status.
     */
    public void setAudioState(int audioState) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_SET_AUDIO_STATE, new Integer[] {audioState, mMutestatus});
        if (audioState == RadioConstants.AudioState.AUDIO_STATUS_PLAY
                && mMutestatus != RadioConstants.AudioState.AUDIO_STATUS_PAUSE_BY_MUTE) {
            mMutestatus = audioState;
            if (RadioCommonInfo.getInstance().isRadioSource()) {
                // For passing information to IPC
                IpcRadioServiceManager.getInstance()
                        .notifyStationInfoStatus(RadioCommonInfo.getInstance().getCurrentStationInfo(), false);
            } else {
                sLogUtility.info(RadioServiceLogIds.RADIO_SRV_MNGR_SET_AUDIO_STATE_NOT_RADIO_SOURCE);
            }
        } else if (RadioCommonInfo.getInstance().getMuteState() == Constants.MuteState.ON) {
            mMutestatus = RadioConstants.AudioState.AUDIO_STATUS_PAUSE_BY_MUTE;
        } else {
            mMutestatus = audioState;
        }

        // This conditions are used for managing announcement sequence for play and pause
        if (RadioCommonInfo.getInstance().getAnnouncementStatus()) {
            sLogUtility.info(RadioServiceDabLogIds.SET_AUDIO_STATE, audioState);
            if (audioState == RadioConstants.AudioState.AUDIO_STATUS_RESUME) {
                mRadioAudioManager.taEndAction();
            } else if (audioState == RadioConstants.AudioState.AUDIO_STATUS_PAUSE) {
                mRadioAudioManager.taStartAction();
            } else {
                TraceLog.log(Log.INFO, RadioConstants.TAG, "Unhandled");
            }
        }

        if (audioState == RadioConstants.AudioState.AUDIO_STATUS_PAUSE) {
            if (RadioCommonInfo.getInstance().getSeekProgress()) {
                cancelSeek();
            } else if (RadioCommonInfo.getInstance().getFastSeekProgress()) {
                cancelTuneScan();
            } else {
                sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_MNGR_NO_SEEK_OR_FASTSEEK);
            }
        }

        if (mSourceNotifications != null) {
            int scanStatus = RadioCommonInfo.getInstance().getScanProgressOnGoing();
            TraceLog.log(Log.INFO, "RadioService", "scanStatus" + scanStatus);
            sLogUtility.info(RadioServiceLogIds.RADIO_SCAN_PROGRESS_STATUS, scanStatus);
            if (scanStatus != RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF) {
                mSourceNotifications.onAudioStateChanged(audioState);
            } else {
                TraceLog.log(Log.INFO, "RadioService", "Scan progress is on going");
            }
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mSourceNotifications is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Register RadioDeviceInfoCallback for Diag/Engineering mode.
     * @param  diagMode : Mode type(Diag/Eng).
     * @param  callback : DeviceInfoCallback for Diag/Engineering mode
     * @return int: Returns result.
     */
    public int addRadioDeviceInfoCallback(int diagMode, IRadioDeviceInfoCallback callback) {
        TraceLog.entryLog();
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (callback != null) {
            mRadioDeviceInfoCallback.register(callback);
            result = RadioConstants.TunerResult.TUNER_RESULT_SUCCESS;
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "callback");
            TraceLog.log(Log.INFO, TAG, "Callback is null");
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Remove RadioDeviceInfoCallback for Diag/Engineering mode.
     * @param diagMode : Mode type(Diag/Eng).
     * @param callback : DeviceInfoCallback for Diag/Engineering mode.
     */
    public void removeRadioDeviceInfoCallback(int diagMode, IRadioDeviceInfoCallback callback) {
        TraceLog.entryLog();
        // Unregister the diag callback once the diag mode ends
        if (callback != null) {
            mRadioDeviceInfoCallback.unregister(callback);
            TraceLog.log(Log.INFO, TAG, "IRadioDeviceInfoCallback AIDL param is not null");
        } else {
            mRadioDeviceInfoCallback.kill();
            TraceLog.log(Log.INFO, TAG, "IRadioDeviceInfoCallback AIDL param is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for getting the region.
     * @return int: Returns the region.
     */
    public int getMarketArea() {
        TraceLog.entryLog();
        int region = getRegion();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "getMarketArea " + region);
        TraceLog.exitLog();
        return region;
    }

    /**
     * @brief  Method used for getting the region.
     * @return int: Returns the region.
     */
    public int getRegion() {
        TraceLog.entryLog();
        int region = RadioCommonInfo.getInstance().getRegionFromProxiCountryCode();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "getRegion " + region);
        TraceLog.exitLog();
        return region;
    }

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    public int getMarketType() {
        TraceLog.entryLog();
        int marketType = RadioCommonInfo.getInstance().getMarketArea();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "getMarketType " + marketType);
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_MARKET_TYPE, marketType);
        TraceLog.exitLog();
        return marketType;
    }

    /**
     * @brief Method used to get the service link type.
     * @return int: Returns the service link type(ON/OFF).
     */
    public int getServiceFollowing() {
        TraceLog.entryLog();
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null) {
            result = mRadioBandManager.getServiceFollowing();
            TraceLog.log(Log.INFO, TAG, "getServiceFollowing Value : " + result);
            ArrayMap<Integer, Integer> settingsCashData = SettingsValueConstants.getInstance().getSettings();
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE + SettingsValueConstants.getInstance().getSettings());
            if (result == RadioConstants.AfType.AF_TYPE_ON) {
                settingsCashData.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES,
                        RadioConstants.SETTINGS_ENABLE);
                settingsCashData.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_AVAILABILITY,
                        RadioConstants.SETTINGS_ENABLE);
                if (mRadioSettingsManager != null) {
                    mRadioSettingsManager.setRadioRegional(RadioConstants.SETTINGS_ENABLE);
                }

            } else {
                settingsCashData.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES,
                        RadioConstants.SETTINGS_DISABLE);
                settingsCashData.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_AVAILABILITY,
                        RadioConstants.ONE_VALUE);

                if (mRadioSettingsManager != null) {
                    mRadioSettingsManager.setRadioRegional(RadioConstants.SETTINGS_DISABLE);
                }

            }
            TraceLog.log(Log.INFO, TAG, "Cache Values : " + SettingsValueConstants.getInstance().getSettings());
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_DIAG_ENGMODE_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, DIAG_ENG_ERROR_MSG);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Method used to get the service link type.
     * @return int: Returns the service link type(ON/OFF).
     */
    public int getServiceFollowingFromCache() {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceDabLogIds.RSERM_GET_SER_FLOWING_FROM_CACHE);
        ArrayMap<Integer, Integer> settingsCashData = SettingsValueConstants.getInstance().getSettings();
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE + SettingsValueConstants.getInstance().getSettings());
        TraceLog.exitLog();
        return settingsCashData.get(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES);
    }



    /**
     * @brief Method used to set service following type.
     * @param serviceFollowingType : Integer value representing the service link type (ON/OFF).
     * @return int: Returns the service link type.
     */
    public int setServiceFollowing(int serviceFollowingType) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceDabLogIds.RSERM_SET_SER_FLOWING, serviceFollowingType);
        TraceLog.log(Log.INFO, TAG, "serviceFollowingType :" + serviceFollowingType);
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE + SettingsValueConstants.getInstance().getSettings());
        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_CACHED_LIST_SRV_FLW_ID,
                LOG_CONSTANT_BEFORE + SettingsValueConstants.getInstance().getSettings().toString());
        ArrayMap<Integer, Integer> settingsCashData = SettingsValueConstants.getInstance().getSettings();
        if (serviceFollowingType == RadioConstants.ONE_VALUE) {
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES,
                    RadioConstants.ONE_VALUE);
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_AVAILABILITY,
                    RadioConstants.ONE_VALUE);
            //Update Profile
            RadioSettingsManager.getRadioSettingsManager().updateProfile();
            if (mRadioSettingsManager != null) {
                mRadioSettingsManager.setRadioRegional(SettingsValueConstants.getInstance()
                        .getSettings().get(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES));

            }
        } else if (serviceFollowingType == RadioConstants.ZERO_VALUE) {
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES,
                    RadioConstants.ZERO_VALUE);
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_AVAILABILITY,
                    RadioConstants.ONE_VALUE);
            //Update Profile
            RadioSettingsManager.getRadioSettingsManager().updateProfile();
            if (mRadioSettingsManager != null) {
                mRadioSettingsManager.setRadioRegional(SettingsValueConstants.getInstance()
                        .getSettings().get(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES));
            }
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "serviceFollowingType");
        }
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE + SettingsValueConstants.getInstance().getSettings());
        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_CACHED_LIST_SRV_FLW_ID,
                LOG_CONSTANT_OBJECT_AFTER + SettingsValueConstants.getInstance().getSettings().toString());
        TraceLog.exitLog();
        return RadioConstants.SUCCESS_VALUE;
    }

    /**
     * @brief  Method used to set announcement type.
     * @param  types    : List of announcement setting info.
     * @return int      : Returns the integer value representing the announcement type.
     */
    public int setAnnouncementType(List<AnnouncementSettingInfo> types, int check) {
        TraceLog.entryLog();
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null) {
            TraceLog.log(Log.INFO, TAG, "setAnnouncementType Size :" + types.size());
            TraceLog.log(Log.INFO, TAG, "types Size :" + types.toString());
            sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_TYPE_ID,
                    LOG_CONSTANT_BEFORE + types.toString());
            List<AnnouncementSettingInfo> announcementSettingInfos = new ArrayList<>();
            for (AnnouncementSettingInfo announcementSettingInfo : types) {
                if (announcementSettingInfo.getType() != RadioConstants
                        .AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT) {
                    announcementSettingInfos.add(announcementSettingInfo);
                } else if (announcementSettingInfo.getPriority() == RadioConstants.DAB_ANNOUNCEMENT_DISABLE
                        && check == ONE_VALUE) {
                    sLogUtility.info(RadioServiceDabLogIds.DAB_ANNOUNCEMENT_STATUS, "DAB_ANNOUNCEMENT_DISABLE");
                    disableAllAnnouncements();
                } else if (announcementSettingInfo.getPriority() == RadioConstants.DAB_ANNOUNCEMENT_ENABLE
                        && check == ONE_VALUE) {
                    sLogUtility.info(RadioServiceDabLogIds.DAB_ANNOUNCEMENT_STATUS, "DAB_ANNOUNCEMENT_ENABLE");
                    updateListWhenDabAnnouncementEnabled();
                } else if (announcementSettingInfo.getPriority() == RadioConstants.DAB_ANNOUNCEMENT_DISABLE_BACK_BUTTON
                        && check == ONE_VALUE) {
                    sLogUtility.info(RadioServiceDabLogIds.DAB_ANNOUNCEMENT_STATUS,
                            "DAB_ANNOUNCEMENT_DISABLE_BACK_BUTTON");
                    announcementSettingInfo.setPriority(RadioConstants.DAB_ANNOUNCEMENT_DISABLE);
                    sLogUtility.info(RadioServiceDabLogIds.DAB_ANNOUNCEMENT_DATA,
                            "DAB_ANNOUNCEMENT_DISABLE_BACK_BUTTON " + DabAnnouncementCategoryData
                                    .getInstance().getmAnnouncementList().toString());
                } else if (announcementSettingInfo.getPriority() == RadioConstants.DAB_ANNOUNCEMENT_ENABLE_BACK_BUTTON
                        && check == ONE_VALUE) {
                    sLogUtility.info(RadioServiceDabLogIds.DAB_ANNOUNCEMENT_STATUS,
                            "DAB_ANNOUNCEMENT_ENABLE_BACK_BUTTON");
                    announcementSettingInfo.setPriority(RadioConstants.DAB_ANNOUNCEMENT_ENABLE);
                } else {
                    sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            LOG_CONSTANT_SETTING_INFO);
                }
            }
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ANNOUNCEMENT_INFO_SIZE
                    + announcementSettingInfos.size());
            List<AnnouncementSettingInfo> announcementSettingInfoFrWk = new ArrayList<>();
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_SETTING_INFO_FRWRK_SIZE
                    + announcementSettingInfoFrWk.size());
            for (AnnouncementSettingInfo announcementSettingInfo : announcementSettingInfos) {
                if (announcementSettingInfo.getPriority() != RadioConstants.TRAFFIC_DISABLE) {
                    announcementSettingInfoFrWk.add(announcementSettingInfo);
                }
            }
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_SETTING_INFO_FRWRK_SIZE
                    + announcementSettingInfoFrWk.size());
            List<AnnouncementSettingInfo> announcementSettingInfoFrWkResult
                    = getAnnouncementStatusFromCache(false);
            TraceLog.log(Log.INFO, TAG, "announcementSettingInfoFrWkResult Size :"
                    + announcementSettingInfoFrWkResult.size());
            int alarmCheck = DEFAULT_VALUE;
            for (AnnouncementSettingInfo announcementSettingInfo : types) {
                if (announcementSettingInfo.getType() == RadioConstants
                        .AnnouncementType.TYPE_RDS_PTY_ALARM) {
                    alarmCheck = ONE_VALUE;
                }
            }
            List<AnnouncementSettingInfo> finalAnnouncementList;
            if (alarmCheck == ONE_VALUE) {
                finalAnnouncementList = createAnnouncmentListWithAlarm(announcementSettingInfoFrWk);
            } else {
                finalAnnouncementList = createUniqueAnnouncmentList(announcementSettingInfoFrWk);
            }
            List<AnnouncementSettingInfo> announcementFwList = new ArrayList<>();
            for (AnnouncementSettingInfo announcementSettingInfo : finalAnnouncementList) {
                if (announcementSettingInfo.getPriority() == RadioConstants
                        .TRAFFIC_ENABLE) {
                    announcementSettingInfo.setPriority(ZERO_VALUE);
                }
                announcementFwList.add(announcementSettingInfo);
            }
            result = mRadioBandManager.setAnnouncementType(announcementFwList);
            if (result == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                sLogUtility.info(RadioServiceDabLogIds.RSERM_SET_ANNOUNCEMENT, LOG_CONSTANT_OBJECT_SUCCESS);
                sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_TYPE_ID,
                        LOG_CONSTANT_AFTER + announcementFwList.toString());
                List<Integer> type = announcementParser(types);
                setSettingCacheData(type);
            }
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Function used to update the announcementSettingInfoList
     * @return announcementSettingInfoList  : dab announcement updated list
     */
    private void updateListWhenDabAnnouncementEnabled() {
        TraceLog.entryLog();

        SettingsValueConstants.getInstance().getSettings().put(
                SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES,
                DabAnnouncementCategoryData.getInstance().getmAnnouncementList()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES)
        );
        SettingsValueConstants.getInstance().getSettings().put(
                SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES,
                DabAnnouncementCategoryData.getInstance().getmAnnouncementList()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)
        );
        SettingsValueConstants.getInstance().getSettings().put(
                SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES,
                DabAnnouncementCategoryData.getInstance().getmAnnouncementList()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES)
        );
        SettingsValueConstants.getInstance().getSettings().put(
                SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES,
                DabAnnouncementCategoryData.getInstance().getmAnnouncementList()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES)
        );
        SettingsValueConstants.getInstance().getSettings().put(
                SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES,
                DabAnnouncementCategoryData.getInstance().getmAnnouncementList()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES)
        );
        SettingsValueConstants.getInstance().getSettings().put(
                SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES,
                DabAnnouncementCategoryData.getInstance().getmAnnouncementList()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES)
        );
        SettingsValueConstants.getInstance().getSettings().put(
                SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES,
                DabAnnouncementCategoryData.getInstance().getmAnnouncementList()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES)
        );
        SettingsValueConstants.getInstance().getSettings().put(
                SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES,
                DabAnnouncementCategoryData.getInstance().getmAnnouncementList()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES)
        );
        SettingsValueConstants.getInstance().getSettings().put(
                SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES,
                DabAnnouncementCategoryData.getInstance().getmAnnouncementList()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES)
        );
        SettingsValueConstants.getInstance().getSettings().put(
                SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES,
                DabAnnouncementCategoryData.getInstance().getmAnnouncementList()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES)
        );
        SettingsValueConstants.getInstance().getSettings().put(
                SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES,
                DabAnnouncementCategoryData.getInstance().getmAnnouncementList()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES)
        );
        sLogUtility.info(RadioServiceDabLogIds.DAB_ANNOUNCEMENT_DATA,
                "DabAnnouncementCategoryData " + DabAnnouncementCategoryData
                        .getInstance().getmAnnouncementList().toString());
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to update the AnnouncementData
     */
    private void updateAnnouncementDataWithSettingValue() {
        TraceLog.entryLog();
        DabAnnouncementCategoryData.getInstance().getmAnnouncementList().put(
                SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES,
                SettingsValueConstants.getInstance().getSettings()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES)
        );
        DabAnnouncementCategoryData.getInstance().getmAnnouncementList().put(
                SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES,
                SettingsValueConstants.getInstance().getSettings()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES)
        );
        DabAnnouncementCategoryData.getInstance().getmAnnouncementList().put(
                SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES,
                SettingsValueConstants.getInstance().getSettings()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES)
        );
        DabAnnouncementCategoryData.getInstance().getmAnnouncementList().put(
                SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES,
                SettingsValueConstants.getInstance().getSettings()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES)
        );
        DabAnnouncementCategoryData.getInstance().getmAnnouncementList().put(
                SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES,
                SettingsValueConstants.getInstance().getSettings()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES)
        );
        DabAnnouncementCategoryData.getInstance().getmAnnouncementList().put(
                SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES,
                SettingsValueConstants.getInstance().getSettings()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES)
        );
        DabAnnouncementCategoryData.getInstance().getmAnnouncementList().put(
                SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES,
                SettingsValueConstants.getInstance().getSettings()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES)
        );
        DabAnnouncementCategoryData.getInstance().getmAnnouncementList().put(
                SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES,
                SettingsValueConstants.getInstance().getSettings()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES)
        );
        DabAnnouncementCategoryData.getInstance().getmAnnouncementList().put(
                SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES,
                SettingsValueConstants.getInstance().getSettings()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES)
        );
        DabAnnouncementCategoryData.getInstance().getmAnnouncementList().put(
                SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES,
                SettingsValueConstants.getInstance().getSettings()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES)
        );
        DabAnnouncementCategoryData.getInstance().getmAnnouncementList().put(
                SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES,
                SettingsValueConstants.getInstance().getSettings()
                        .get(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES)
        );
        sLogUtility.info(RadioServiceDabLogIds.DAB_ANNOUNCEMENT_DATA,
                "DabAnnouncementCategoryData " + DabAnnouncementCategoryData
                        .getInstance().getmAnnouncementList().toString());
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to disable all announcements.
     */
    private void disableAllAnnouncements() {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceDabLogIds.RSERM_DISABLE_ALL_ANNOUNCEMENT);

        updateAnnouncementDataWithSettingValue();

        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES, ZERO_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES, ZERO_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES, ZERO_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES, ZERO_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES, ZERO_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES, ZERO_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES, ZERO_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES, ZERO_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES, ZERO_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES, ZERO_VALUE);
        SettingsValueConstants.getInstance().getSettings()
                .put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES, ZERO_VALUE);
        sLogUtility.info(RadioServiceDabLogIds.DAB_ANNOUNCEMENT_DATA,
                "disableAllAnnouncements " + DabAnnouncementCategoryData
                        .getInstance().getmAnnouncementList().toString());
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to set announcement type.
     * @param  types    : List of announcement setting info.
     * @return int      : Returns the integer value representing the announcement type.
     */
    public int setAnnouncementDisableButton(List<AnnouncementSettingInfo> types, int typeAnnouncement) {
        TraceLog.entryLog();
        List<AnnouncementSettingInfo> announcementList = new ArrayList<>(types);
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null) {
            TraceLog.log(Log.INFO, TAG, "setAnnouncementType Size :" + types.size());
            TraceLog.log(Log.INFO, TAG, "types Size :" + types.toString());
            sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_DISABLE_ID,
                    LOG_CONSTANT_BEFORE + types.toString());
            List<AnnouncementSettingInfo> announcementSettingInfos = new ArrayList<>();
            for (AnnouncementSettingInfo announcementSettingInfo : types) {
                if (announcementSettingInfo.getType() != RadioConstants
                        .AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT) {
                    announcementSettingInfos.add(announcementSettingInfo);
                }
            }
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ANNOUNCEMENT_INFO_SIZE
                    + announcementSettingInfos.size());
            List<AnnouncementSettingInfo> announcementSettingInfoFrWk = new ArrayList<>();
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_SETTING_INFO_FRWRK_SIZE
                    + announcementSettingInfoFrWk.size());
            if (typeAnnouncement == RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC) {
                for (AnnouncementSettingInfo announcementSettingInfo : announcementSettingInfos) {
                    if (announcementSettingInfo.getPriority() != RadioConstants.TRAFFIC_DISABLE) {
                        announcementSettingInfoFrWk.add(announcementSettingInfo);
                    }
                }
            } else {
                announcementSettingInfoFrWk = announcementSettingInfos;
            }
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_SETTING_INFO_FRWRK_SIZE
                    + announcementSettingInfoFrWk.size());
            AnnouncementSettingInfo announcementSettingInfoAlarm = new AnnouncementSettingInfo();
            announcementSettingInfoAlarm.setType(RadioConstants.AnnouncementType.TYPE_DAB_ALARM);
            AnnouncementSettingInfo announcementSettingInfoPtyAlarm = new AnnouncementSettingInfo();
            announcementSettingInfoPtyAlarm.setType(RadioConstants.AnnouncementType.TYPE_RDS_PTY_ALARM);
            announcementSettingInfoFrWk.add(announcementSettingInfoAlarm);
            announcementSettingInfoFrWk.add(announcementSettingInfoPtyAlarm);
            result = mRadioBandManager.setAnnouncementType(announcementSettingInfoFrWk);
            if (result == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_DISABLE_ID, LOG_CONSTANT_OBJECT_SUCCESS);
                List<Integer> type = announcementParser(announcementList);
                TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ANNOUNCEMENT_LIST + announcementSettingInfoFrWk.size());
                setSettingCacheDataWithDisable(type);
            }
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief Method to parse  Announcement List from framework
     * @param announcementSettingInfos : Announcement List
     * @return List                    : Announcement List
     */
    private List<AnnouncementSettingInfo> createUniqueAnnouncmentList(List<AnnouncementSettingInfo>
                                                                              announcementSettingInfos) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ANNOUNCEMENT_INFO_SIZE
                + announcementSettingInfos.size());
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ANNOUNCEMENT_INFO_SIZE
                + announcementSettingInfos);
        List<AnnouncementSettingInfo> announcementSettingInfoCh = getAnnouncementStatusFromCache(false);
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ANNOUNCEMENT_STNG_INFO_CACHE
                + announcementSettingInfoCh.size());
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ANNOUNCEMENT_STNG_INFO_CACHE
                + announcementSettingInfoCh);
        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_UNIQUE_ID,
                LOG_CONSTANT_BEFORE + announcementSettingInfoCh.toString());
        List<AnnouncementSettingInfo> settingInfoCache = new ArrayList<>();
        int countTrafficAnnouncment = DEFAULT_VALUE;
        for (AnnouncementSettingInfo announcementSettingInfo : announcementSettingInfos) {
            if (announcementSettingInfo.getType() == RadioConstants
                    .AnnouncementType.TYPE_RDS_TRAFFIC) {
                countTrafficAnnouncment++;
            }
        }

        int countTrfficAnnouncmentCache = DEFAULT_VALUE;
        for (AnnouncementSettingInfo announcementSettingInfo : announcementSettingInfoCh) {
            if (announcementSettingInfo.getType() == RadioConstants
                    .AnnouncementType.TYPE_RDS_TRAFFIC) {
                countTrfficAnnouncmentCache++;
            }
        }
        if (countTrafficAnnouncment == DEFAULT_VALUE && countTrfficAnnouncmentCache != DEFAULT_VALUE) {
            for (AnnouncementSettingInfo announcementSettingInfo : announcementSettingInfoCh) {
                if (announcementSettingInfo.getType() != RadioConstants
                        .AnnouncementType.TYPE_RDS_TRAFFIC) {
                    settingInfoCache.add(announcementSettingInfo);
                }
            }
        } else {
            settingInfoCache = announcementSettingInfoCh;
        }
        int countValue = DEFAULT_VALUE;
        for (AnnouncementSettingInfo announcementSettingInfo : announcementSettingInfos) {
            for (AnnouncementSettingInfo announcementSetting : settingInfoCache) {
                if (announcementSettingInfo.getType() == announcementSetting.getType()) {
                    countValue++;
                }
            }
            if (countValue == ZERO_VALUE) {
                countValue = DEFAULT_VALUE;
                settingInfoCache.add(announcementSettingInfo);
            }
        }
        TraceLog.log(Log.INFO, TAG, "announcementSettingInfoCh Size :"
                + settingInfoCache.size());
        TraceLog.log(Log.INFO, TAG, "announcementSettingInfoCh Size :"
                + settingInfoCache);
        List<AnnouncementSettingInfo> settingInfos = new ArrayList<>();
        for (AnnouncementSettingInfo announcementSettingInfo : settingInfoCache) {
            if (announcementSettingInfo.getType() != RadioConstants
                    .AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT) {
                settingInfos.add(announcementSettingInfo);
            }
        }
        if (RadioCommonInfo.getInstance().getDabPresence()) {
            AnnouncementSettingInfo announcementSettingInfoAlarm = new AnnouncementSettingInfo();
            announcementSettingInfoAlarm.setType(RadioConstants.AnnouncementType.TYPE_DAB_ALARM);
            settingInfos.add(announcementSettingInfoAlarm);
        }

        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_UNIQUE_ID,
                LOG_CONSTANT_OBJECT_AFTER + settingInfos.toString());
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_SETTING_INFO_SIZE
                + settingInfos.size());
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_SETTING_INFO_SIZE
                + settingInfos);
        TraceLog.exitLog();
        return settingInfos;
    }

    /**
     * @brief Method to parse  Announcement List from framework
     * @param announcementSettingInfos : Announcement List
     * @return List                    : Announcement List
     */
    private List<AnnouncementSettingInfo> createAnnouncmentListWithAlarm(List<AnnouncementSettingInfo>
                                                                                 announcementSettingInfos) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ANNOUNCEMENT_INFO_SIZE
                + announcementSettingInfos.size());
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ANNOUNCEMENT_INFO_SIZE
                + announcementSettingInfos);
        List<AnnouncementSettingInfo> announcementSettingInfoCh = getAnnouncementStatusFromCache(false);
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ANNOUNCEMENT_STNG_INFO_CACHE
                + announcementSettingInfoCh.size());
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ANNOUNCEMENT_STNG_INFO_CACHE
                + announcementSettingInfoCh);
        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_WITH_ALARM_ID,
                LOG_CONSTANT_BEFORE + announcementSettingInfoCh.toString());

        int countTrfficAnnouncmentCache = DEFAULT_VALUE;
        for (AnnouncementSettingInfo announcementSettingInfo : announcementSettingInfoCh) {
            if (announcementSettingInfo.getType() == RadioConstants
                    .AnnouncementType.TYPE_RDS_TRAFFIC) {
                countTrfficAnnouncmentCache++;
            }
        }
        if (countTrfficAnnouncmentCache != DEFAULT_VALUE) {
            AnnouncementSettingInfo announcementSettingInfo = new AnnouncementSettingInfo();
            announcementSettingInfo.setType(RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC);
            announcementSettingInfos.add(announcementSettingInfo);
        }

        //Remove FM ALARM
        if (!RadioCommonInfo.getInstance().getIsFmSupportedRegion()) {
            for (int iterator = ZERO_VALUE; iterator < announcementSettingInfos.size(); iterator++) {
                if (announcementSettingInfos.get(iterator).getType() == RadioConstants.AnnouncementType
                        .TYPE_RDS_PTY_ALARM) {
                    announcementSettingInfos.remove(iterator);
                    break;
                }
            }
        }

        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_SETTING_INFO_SIZE
                + announcementSettingInfos.size());
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_SETTING_INFO_SIZE
                + announcementSettingInfos);
        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_WITH_ALARM_ID,
                LOG_CONSTANT_OBJECT_AFTER + announcementSettingInfos.toString());
        TraceLog.exitLog();
        return announcementSettingInfos;
    }

    /**
     * Method to parse  Announcement List from framework
     * @param types     : Announcement List.
     * @return List     : Parsed List
     */
    private List<Integer> announcementParser(List<AnnouncementSettingInfo> types) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ANNOUNCEMENT_LIST + types.size());
        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_ANNOUNCEMENT_PARSER_ID,
                LOG_CONSTANT_BEFORE + types.toString());
        List<Integer> type = new ArrayList<>();
        for (AnnouncementSettingInfo announcementSettingInfo : types) {
            switch (announcementSettingInfo.getType()) {
                case RadioConstants.AnnouncementType.TYPE_DAB_ALARM:
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES);
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_AVAILABILITY);
                    break;
                case RadioConstants.AnnouncementType.TYPE_RDS_PTY_ALARM:
                    type.add(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES);
                    break;
                case RadioConstants.AnnouncementType.TYPE_DAB_EVENT_ANNOUNCEMENTS:
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES);
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY);
                    break;
                case RadioConstants.AnnouncementType.TYPE_DAB_FIANANCIAL_REPORT:
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES);
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY);
                    break;
                case RadioConstants.AnnouncementType.TYPE_DAB_NEWS_FLASH:
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES);
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_AVAILABILITY);
                    break;
                case RadioConstants.AnnouncementType.TYPE_DAB_PROGRAM_INFORMATION:
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES);
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY);
                    break;
                case RadioConstants.AnnouncementType.TYPE_DAB_SPECIAL_EVENT:
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES);
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_AVAILABILITY);
                    break;
                case RadioConstants.AnnouncementType.TYPE_DAB_SPORT_REPORT:
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES);
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_AVAILABILITY);
                    break;
                case RadioConstants.AnnouncementType.TYPE_DAB_TRANSPORT_FLASH:
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES);
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY);
                    break;
                case RadioConstants.AnnouncementType.TYPE_DAB_WARNING_AND_SERVICE:
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES);
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY);
                    break;
                case RadioConstants.AnnouncementType.TYPE_DAB_AREA_WEATHER_FLASH:
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES);
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_AVAILABILITY);
                    break;
                case RadioConstants.AnnouncementType.TYPE_DAB_ROAD_TRAFFIC_FLASH:
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES);
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY);
                    break;
                case RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC:
                    type.add(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES);
                    type.add(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY);
                    if (announcementSettingInfo.getPriority() == RadioConstants.TRAFFIC_DISABLE) {
                        TraceLog.log(Log.INFO, TAG, "SETTINGS_DISABLE ");
                        type.add(RadioConstants.SETTINGS_DISABLE);
                    } else if (announcementSettingInfo.getPriority() == RadioConstants.TRAFFIC_ENABLE) {
                        TraceLog.log(Log.INFO, TAG, "SETTINGS_ENABLE ");
                        type.add(RadioConstants.SETTINGS_ENABLE);
                    } else {
                        sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_DEFAULT_ELSE_CASE_LOG,
                                "Invalid traffic announcement priority");
                    }
                    break;
                case RadioConstants.AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT:
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES);
                    type.add(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY);
                    if (announcementSettingInfo.getPriority() == RadioConstants.DAB_ANNOUNCEMENT_DISABLE) {
                        TraceLog.log(Log.INFO, TAG, "DAB ANNOUNCEMENT SETTINGS_DISABLE ");
                        type.add(RadioConstants.DAB_ANNOUNCEMENT_DISABLE);
                    } else if (announcementSettingInfo.getPriority() == RadioConstants.DAB_ANNOUNCEMENT_ENABLE) {
                        TraceLog.log(Log.INFO, TAG, "DAB ANNOUNCEMENT SETTINGS_ENABLE ");
                        type.add(RadioConstants.DAB_ANNOUNCEMENT_ENABLE);
                    } else {
                        sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_DEFAULT_ELSE_CASE_LOG,
                                "Invalid dab announcement priority");
                    }
                    break;
                default:
                    TraceLog.log(Log.INFO, TAG, "Default");
                    break;
            }
        }
        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_ANNOUNCEMENT_PARSER_ID,
                LOG_CONSTANT_OBJECT_AFTER + type.toString());
        TraceLog.exitLog();
        return type;
    }

    /**
     * @brief  Method used to set Cashed settings data.
     * @param type : Clicked status list
     */
    private void setSettingCacheData(List<Integer> type) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ANNOUNCEMENT_LIST + type.size());
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE_SIZE + SettingsValueConstants.getInstance().getSettings());
        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_DATA_LIST_ID,
                LOG_CONSTANT_BEFORE + SettingsValueConstants.getInstance().getSettings().toString());

        ArrayMap<Integer, Integer> settingsCashData = SettingsValueConstants.getInstance().getSettings();

        if (!type.contains(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES)) {
            TraceLog.log(Log.INFO, TAG, "setSettingCacheData ENTER ");
            for (int k = RadioConstants.ZERO_VALUE; k < settingsCashData.size(); k++) {
                int key = settingsCashData.keyAt(k);
                TraceLog.log(Log.INFO, TAG, "KEY " + key);
                if (key != SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES
                        && key != SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_RES
                        && key != SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES
                        && key != SysInterfaceConstant.Kind.RADIO_REGIONAL_RES
                        && key != SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES
                        && key != SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES
                        && key != SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES
                        && key != SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY) {
                    TraceLog.log(Log.INFO, TAG, "SETTINGS_DISABLE ");
                    settingsCashData.put(key, RadioConstants.SETTINGS_DISABLE);
                }
            }
        }

        for (int loopIterator = RadioConstants.ZERO_VALUE; loopIterator < type.size(); loopIterator++) {
            if (settingsCashData.containsKey(type.get(loopIterator))) {
                TraceLog.log(Log.INFO, TAG, "ENABLED ");
                settingsCashData.put(type.get(loopIterator), RadioConstants.SETTINGS_ENABLE);
            }
        }
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE_SIZE + SettingsValueConstants.getInstance().getSettings());

        if (type.contains(RadioConstants.DAB_ANNOUNCEMENT_DISABLE)) {
            TraceLog.log(Log.INFO, TAG, "!!DAB ANNOUNCEMENT SETTINGS_DISABLE ");
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES,
                    RadioConstants.SETTINGS_DISABLE);
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY,
                    RadioConstants.ONE_VALUE);
        }
        if (type.contains(RadioConstants.DAB_ANNOUNCEMENT_ENABLE)) {
            TraceLog.log(Log.INFO, TAG, "!!DAB ANNOUNCEMENT SETTINGS_ENABLE ");
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES,
                    RadioConstants.SETTINGS_ENABLE);
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY,
                    RadioConstants.SETTINGS_ENABLE);
        }
        if (type.contains(RadioConstants.SETTINGS_DISABLE)) {
            TraceLog.log(Log.INFO, TAG, "!!SETTINGS_DISABLE ");
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES,
                    RadioConstants.SETTINGS_DISABLE);
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY,
                    RadioConstants.ONE_VALUE);
        }
        if (type.contains(RadioConstants.SETTINGS_ENABLE)) {
            TraceLog.log(Log.INFO, TAG, "!!SETTINGS_ENABLE ");
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES,
                    RadioConstants.SETTINGS_ENABLE);
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY,
                    RadioConstants.SETTINGS_ENABLE);
        }
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE_SIZE + SettingsValueConstants.getInstance().getSettings());
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_NOTIFY_VEHICLE_MODULE_CACHE_SIZE);
        //Update Profile
        RadioSettingsManager.getRadioSettingsManager().updateProfile();
        notifyVehicleModule();
        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_DATA_LIST_ID,
                LOG_CONSTANT_OBJECT_AFTER + SettingsValueConstants.getInstance().getSettings().toString());
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to set Cashed settings data.
     * @param type : Clicked status list
     */
    private void setSettingCacheDataWithDisable(List<Integer> type) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_WITH_DISABLE_ID,
                LOG_CONSTANT_BEFORE + SettingsValueConstants.getInstance().getSettings().toString());
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ANNOUNCEMENT_LIST + type.size());
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE_SIZE + SettingsValueConstants.getInstance().getSettings());


        TraceLog.log(Log.INFO, TAG, "setSettingCacheData ENTER ");
        SettingsValueConstants.getInstance().setSettings(settingsValueMapConstant());

        ArrayMap<Integer, Integer> settingsCashData = SettingsValueConstants.getInstance().getSettings();

        for (int loopIterator = RadioConstants.ZERO_VALUE; loopIterator < type.size(); loopIterator++) {
            if (settingsCashData.containsKey(type.get(loopIterator))) {
                TraceLog.log(Log.INFO, TAG, "Item " + type.get(loopIterator));
                settingsCashData.put(type.get(loopIterator), RadioConstants.SETTINGS_ENABLE);

            }
        }
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE_SIZE + SettingsValueConstants.getInstance().getSettings());

        if (type.contains(RadioConstants.DAB_ANNOUNCEMENT_DISABLE)) {
            TraceLog.log(Log.INFO, TAG, "!!DAB ANNOUNCEMENT SETTINGS_DISABLE ");
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES,
                    RadioConstants.SETTINGS_DISABLE);
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY,
                    RadioConstants.ONE_VALUE);
        }
        if (type.contains(RadioConstants.DAB_ANNOUNCEMENT_ENABLE)) {
            TraceLog.log(Log.INFO, TAG, "!!DAB ANNOUNCEMENT SETTINGS_ENABLE ");
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES,
                    RadioConstants.SETTINGS_ENABLE);
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY,
                    RadioConstants.SETTINGS_ENABLE);
        }
        if (type.contains(RadioConstants.SETTINGS_DISABLE)) {
            TraceLog.log(Log.INFO, TAG, "!!SETTINGS_DISABLE ");
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES,
                    RadioConstants.SETTINGS_DISABLE);
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY,
                    RadioConstants.ONE_VALUE);
        }
        if (type.contains(RadioConstants.SETTINGS_ENABLE)) {
            TraceLog.log(Log.INFO, TAG, "!!SETTINGS_ENABLE ");
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES,
                    RadioConstants.SETTINGS_ENABLE);
            settingsCashData.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY,
                    RadioConstants.SETTINGS_ENABLE);
        }
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE_SIZE + SettingsValueConstants.getInstance().getSettings());
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_NOTIFY_VEHICLE_MODULE_CACHE_SIZE);
        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_WITH_DISABLE_ID,
                LOG_CONSTANT_OBJECT_AFTER + SettingsValueConstants.getInstance().getSettings().toString());
        //Update Profile
        RadioSettingsManager.getRadioSettingsManager().updateProfile();
        notifyVehicleModule();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to notify vehicle module
     */
    public void notifyVehicleModule() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_NOTIFY_VEHICLE_MODULE_CACHE_SIZE + SettingsValueConstants.getInstance()
                .getSettings().size());
        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_NOTIFY_VCH_ID,
                LOG_CONSTANT_BEFORE + SettingsValueConstants.getInstance().getSettings().toString());
        try {
            mRadioSettingsManager.setRadioTrafficAnnouncement(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES));
            mRadioSettingsManager.setRadioDabAnnouncement(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES));
            mRadioSettingsManager.setRadioAlternativeFrequency(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES));
            mRadioSettingsManager.setRadioRegional(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES));
            mRadioSettingsManager.setRadioDabAlarm(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES));
            mRadioSettingsManager.setRadioDabEventAnnouncement(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES));
            mRadioSettingsManager.setRadioDabFinancialReport(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES));
            mRadioSettingsManager.setRadioDabNewsFlash(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES));
            mRadioSettingsManager.setRadioDabProgramInformation(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES));
            mRadioSettingsManager.setRadioDabSpecialEvent(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES));
            mRadioSettingsManager.setRadioDabSportReport(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES));
            mRadioSettingsManager.setRadioDabTransportFlash(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES));
            mRadioSettingsManager.setRadioDabWarningAnnouncement(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES));
            mRadioSettingsManager.setRadioDabWeatherFlash(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES));
            mRadioSettingsManager.setRadioDabRoadTrafficFlash(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES));
            mRadioSettingsManager.setRadioEmergencyAlarm(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES));
            mRadioSettingsManager.setDabSlideShowSettingStatus(SettingsValueConstants.getInstance()
                    .getSettings().get(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES));
            mRadioSettingsManager.setSelectAll();
            sLogUtility.info(RadioServiceDabLogIds.DAB_VF_NOTIFY,
                    "VF notify");

        } catch (RemoteException e) {
            TraceLog.exceptionLog(REMOTE_EXCEPTION, e);
            sLogUtility.info(RadioServiceDabLogIds.DAB_VF_CATCH_CASE,
                    "catch case executed");
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to get announcement status from store cash.
     * @param status : status value
     * @return List  : Announcement List Item list.
     */
    public List<AnnouncementSettingInfo> getAnnouncementStatusFromCache(boolean status) {
        TraceLog.entryLog();
        ArrayMap<Integer, Integer> settingsCashData = SettingsValueConstants.getInstance().getSettings();
        List<AnnouncementSettingInfo> announcementSettingInfos = new ArrayList<>();

        for (Integer item : settingsCashData.keySet()) {
            int check = RadioConstants.ZERO_VALUE;
            AnnouncementSettingInfo announcementSettingInfo = new AnnouncementSettingInfo();
            switch (item) {
                case SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES:
                    check = RadioConstants.ONE_VALUE;
                    announcementSettingInfo.setType(RadioConstants.AnnouncementType
                            .TYPE_DAB_ALARM);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES:
                    check = RadioConstants.ONE_VALUE;
                    announcementSettingInfo.setType(RadioConstants.AnnouncementType
                            .TYPE_DAB_EVENT_ANNOUNCEMENTS);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES:
                    check = RadioConstants.ONE_VALUE;
                    announcementSettingInfo.setType(RadioConstants.AnnouncementType
                            .TYPE_DAB_FIANANCIAL_REPORT);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES:
                    check = RadioConstants.ONE_VALUE;
                    announcementSettingInfo.setType(RadioConstants.AnnouncementType
                            .TYPE_DAB_NEWS_FLASH);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES:
                    check = RadioConstants.ONE_VALUE;
                    announcementSettingInfo.setType(RadioConstants.AnnouncementType
                            .TYPE_DAB_PROGRAM_INFORMATION);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES:
                    check = RadioConstants.ONE_VALUE;
                    announcementSettingInfo.setType(RadioConstants.AnnouncementType
                            .TYPE_DAB_SPECIAL_EVENT);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES:
                    check = RadioConstants.ONE_VALUE;
                    announcementSettingInfo.setType(RadioConstants.AnnouncementType
                            .TYPE_DAB_SPORT_REPORT);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES:
                    check = RadioConstants.ONE_VALUE;
                    announcementSettingInfo.setType(RadioConstants.AnnouncementType
                            .TYPE_DAB_TRANSPORT_FLASH);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES:
                    check = RadioConstants.ONE_VALUE;
                    announcementSettingInfo.setType(RadioConstants.AnnouncementType
                            .TYPE_DAB_WARNING_AND_SERVICE);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES:
                    check = RadioConstants.ONE_VALUE;
                    announcementSettingInfo.setType(RadioConstants.AnnouncementType
                            .TYPE_DAB_AREA_WEATHER_FLASH);
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES:
                    check = RadioConstants.ONE_VALUE;
                    announcementSettingInfo.setType(RadioConstants.AnnouncementType
                            .TYPE_DAB_ROAD_TRAFFIC_FLASH);
                    break;
                case SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES:
                    check = RadioConstants.ONE_VALUE;
                    announcementSettingInfo.setType(RadioConstants.AnnouncementType
                            .TYPE_RDS_TRAFFIC);
                    if (status) {
                        if (SettingsValueConstants.getInstance().getSettings().get(item)
                                == ONE_VALUE) {
                            announcementSettingInfo.setPriority(RadioConstants.TRAFFIC_ENABLE);
                        } else {
                            announcementSettingInfo.setPriority(RadioConstants.TRAFFIC_DISABLE);
                        }
                    }
                    break;
                case SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES:
                    check = RadioConstants.ONE_VALUE;
                    announcementSettingInfo.setType(RadioConstants.AnnouncementType
                            .TYPE_DAB_DAB_ANNOUNCEMENT);
                    if (status) {
                        if (SettingsValueConstants.getInstance().getSettings().get(item)
                                == ONE_VALUE) {
                            announcementSettingInfo.setPriority(RadioConstants
                                    .DAB_ANNOUNCEMENT_ENABLE);
                        } else {
                            announcementSettingInfo.setPriority(RadioConstants
                                    .DAB_ANNOUNCEMENT_DISABLE);
                        }
                    }
                    break;
                case SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES:
                    check = RadioConstants.ONE_VALUE;
                    announcementSettingInfo.setType(RadioConstants.AnnouncementType
                            .TYPE_RDS_PTY_ALARM);
                    break;
                default:
                    TraceLog.log(Log.INFO, TAG, "default onAudioFocusChange");
                    break;
            }
            if (check == RadioConstants.ONE_VALUE && settingsCashData.get(item).equals(RadioConstants.ONE_VALUE)) {
                announcementSettingInfos.add(announcementSettingInfo);
            }
        }

        TraceLog.log(Log.INFO, TAG, "Announcement list Size : " + announcementSettingInfos.size());
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_ANNOUNCEMENT_LIST + announcementSettingInfos);
        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_ANNCMNT_ID,
                announcementSettingInfos.toString());
        TraceLog.exitLog();
        return announcementSettingInfos;
    }

    /**
     * @breif Method to notify framework about radio settings change.
     */
    public void notifyFrameworkRadioSettings() {
        TraceLog.entryLog();
        List<AnnouncementSettingInfo> announcementSettingInfos = getAnnouncementStatusFromCache(false);
        List<AnnouncementSettingInfo> announcementSettinglist = new ArrayList<>();
        for (AnnouncementSettingInfo announcementSettingInfo : announcementSettingInfos) {
            if (announcementSettingInfo.getType() != RadioConstants
                    .AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT) {
                announcementSettinglist.add(announcementSettingInfo);
            }
        }
        TraceLog.log(Log.INFO, TAG, "announcementSettinglist Size " + announcementSettinglist.size());
        TraceLog.log(Log.INFO, TAG, "announcementSettinglist " + announcementSettinglist);

        if (RadioCommonInfo.getInstance().getDabPresence()) {
            AnnouncementSettingInfo announcementSettingInfoAlarm = new AnnouncementSettingInfo();
            announcementSettingInfoAlarm.setType(RadioConstants.AnnouncementType.TYPE_DAB_ALARM);
            announcementSettinglist.add(announcementSettingInfoAlarm);
        }

        TraceLog.log(Log.INFO, TAG, "announcementSettinglist Size " + announcementSettinglist.size());
        TraceLog.log(Log.INFO, TAG, "announcementSettinglist " + announcementSettinglist);
        int result = mRadioBandManager.setAnnouncementType(announcementSettinglist);
        if (result == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
            sLogUtility.info(RadioServiceDabLogIds.RSERM_FW_CALL_ANNOUNCEMENT);
            TraceLog.log(Log.INFO, TAG, "notifyFrameworkRadioSettings Result " + result);
            TraceLog.log(Log.INFO, TAG, "announcementSettinglist Result " + announcementSettinglist.size());
        }
        notifyVehicleModule();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used to get the announcement setting information.
     * @param radioSettingsList : Settings list
     */
    public void getAnnouncementType(ArrayMap<Integer, Integer> radioSettingsList) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, RadioConstants.TAG, "Cache List 1 :  "
                + SettingsValueConstants.getInstance().getSettings());
        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_ANNCMENT_TYPE_ID,
                LOG_CONSTANT_BEFORE + SettingsValueConstants.getInstance().getSettings().toString());

        SettingsValueConstants.getInstance().setSettings(radioSettingsList);
        int afValue = radioSettingsList.get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES);
        int regionalValue = radioSettingsList.get(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES);
        List<AnnouncementSettingInfo> announcementSettingInfos = getAnnouncementStatusFromCache(true);
        setAnnouncementType(announcementSettingInfos, ONE_VALUE);
        if (regionalValue == ONE_VALUE) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "setServiceFollowing ONE_VALUE" + regionalValue);
            setServiceFollowing(ONE_VALUE);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "setServiceFollowing ZERO_VALUE" + regionalValue);
            setServiceFollowing(ZERO_VALUE);
        }
        if (afValue == ONE_VALUE) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "setAf ONE_VALUE" + afValue);
            setAf(ONE_VALUE);
        } else {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "setAf ZERO_VALUE" + afValue);
            setAf(ZERO_VALUE);
        }
        // Notify the value to HMI
        if (mRadioSettingsManager != null) {
            mRadioSettingsManager.notifySlideShowSettingsToHmi(radioSettingsList.get(
                    SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES));
        }
        TraceLog.log(Log.INFO, RadioConstants.TAG, "Cache List 4 :  "
                + SettingsValueConstants.getInstance().getSettings());
        sLogUtility.info(RadioServiceDabLogIds.DAB_RADIO_ANNCMENT_TYPE_ID,
                LOG_CONSTANT_OBJECT_AFTER + SettingsValueConstants.getInstance().getSettings().toString());
        TraceLog.exitLog();
    }

    /** @brief  Method used for getting the fm2 presence.
     * @return int: Returns the presence of fm2.
     */
    public int getFm2Presence() {
        TraceLog.entryLog();
        int fm2Presence = RadioConstants.DEFAULT_VALUE;
        RadioManager.ModuleProperties moduleProperties = RadioManager.getInstance().getProperties();
        if (moduleProperties != null) {
            List<RadioManager.TunerProperties> prop = moduleProperties.getTunerProperties();
            //As per CACAQ-7747, we have to filter the tuner properties list for checking FM2 presence
            for (int i = RadioConstants.ONE_VALUE; i < prop.size(); i++) {
                RadioManager.TunerProperties properties = prop.get(i);
                if (properties.getBand() == RadioStandard.BAND_FM && properties.getType()
                        == RadioCommon.TUNER_TYPE_SUB) {
                    fm2Presence = RadioConstants.ONE_VALUE;
                    break;
                }
            }
        } else {
            sLogUtility.info(RadioServiceLogIds.RADIO_FRW_INF_MODULE_PROPERTY_NULL);
        }
        TraceLog.log(Log.INFO, TAG, "Proxi FM2: " + fm2Presence);
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_FM2_PRESENCE, fm2Presence);
        TraceLog.exitLog();
        return fm2Presence;
    }

    /**
     * @brief This method is called to register the IRadioMediaCallback.
     * @param radioMediaCallback : instance of IRadioMediaCallback.
     * @throws RemoteException Throws any remote exception occurs.
     */
    public void addRadioMediaDiagCallback(IRadioMediaCallback radioMediaCallback) throws RemoteException {
        TraceLog.entryLog();
        if (radioMediaCallback != null) {
            mRadioMediaDiagCallback.register(radioMediaCallback);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "IRadioMediaDiagCallback");
            TraceLog.log(Log.INFO, TAG, "IRadioMediaDiagCallback is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to register the IRadioMediaCallback.
     * @param mediaDabPresenceCallback : instance of IRadioMediaCallback.
     * @throws RemoteException Throws any remote exception occurs.
     */
    public void addRadioMediaDabPresenceCallback(IRadioMediaCallback mediaDabPresenceCallback) throws RemoteException {
        TraceLog.entryLog();
        if (mediaDabPresenceCallback != null) {
            mRadioMediaDiagCallback.register(mediaDabPresenceCallback);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "IRadioMediaDabpresenceCallback");
            TraceLog.log(Log.INFO, TAG, "IRadioMediaDabpresenceCallback is null");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief  This method called for engineering mode begin broadcast.
     * @return int : Returns registered broadcast count.
     */
    int beginRadioMediaDiagBroadcast() {
        TraceLog.entryLog();
        int broadcastCount = ZERO_VALUE;
        if (!mRadioMediaDiagBroadcastConnection) {
            mRadioMediaDiagBroadcastConnection = true;
            broadcastCount = mRadioMediaDiagCallback.beginBroadcast();
        }
        TraceLog.exitLog();
        return broadcastCount;
    }

    /**
     * @brief This method called on finish broadcast.
     */
    void finishRadioMediaDiagBroadcast() {
        TraceLog.entryLog();
        if (mRadioMediaDiagBroadcastConnection) {
            mRadioMediaDiagCallback.finishBroadcast();
            mRadioMediaDiagBroadcastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method called for engineering mode begin broadcast.
     * @return int : Returns registered broadcast count.
     */
    int beginRadioMediaDabPresenceBroadcast() {
        TraceLog.entryLog();
        int broadcastCount = ZERO_VALUE;
        if (!mRadioMediaDabpresenceBroadcastConnection) {
            mRadioMediaDabpresenceBroadcastConnection = true;
            broadcastCount = mRadioMediaDiagCallback.beginBroadcast();
        }
        TraceLog.exitLog();
        return broadcastCount;
    }

    /**
     * @brief This method called on finish broadcast.
     */
    void finishRadioMediaDabPresenceBroadcast() {
        TraceLog.entryLog();
        if (mRadioMediaDabpresenceBroadcastConnection) {
            mRadioMediaDiagCallback.finishBroadcast();
            mRadioMediaDabpresenceBroadcastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Remove RadioMediaCallback.
     * @param callback : Instance of IRadioMediaDiagCallback.
     */
    public void removeRadioMediaDiagCallback(IRadioMediaCallback callback) {
        TraceLog.entryLog();
        // Unregister the callback.
        if (callback != null) {
            mRadioMediaDiagCallback.unregister(callback);
            TraceLog.log(Log.INFO, TAG, "IRadioMediaDiagCallback AIDL param is not null");
        } else {
            mRadioMediaDiagCallback.kill();
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "IRadioMediaDiagCallback");
            TraceLog.log(Log.INFO, TAG, "IRadioMediaDiagCallback AIDL param is null");
        }
        TraceLog.exitLog();
    }

    /**
            * @brief Remove RadioMediaCallback.
            * @param callback : Instance of IRadioMediaDiagCallback.
     */
    public void removeRadioMediaDabPresenceCallback(IRadioMediaCallback callback) {
        TraceLog.entryLog();
        // Unregister the callback.
        if (callback != null) {
            mRadioMediaDiagCallback.unregister(callback);
            TraceLog.log(Log.INFO, TAG, "IRadioMediaDabpresenceCallback AIDL param is not null");
        } else {
            mRadioMediaDiagCallback.kill();
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "IRadioMediaDabpresenceCallback");
            TraceLog.log(Log.INFO, TAG, "IRadioMediaDabpresenceCallback AIDL param is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method returns RadioDeviceInfo callback list.
     * @return RemoteCallbackList : return callback list of AIDL subscribers.
     */
    RemoteCallbackList<IRadioMediaCallback> getRadioMediaDiagCallbackList() {
        return mRadioMediaDiagCallback;
    }

    /**
     * @brief  This method is called to get AM setting information.
     * @return AmSettingInfo : returns AM setting information.
     */
    public AmSettingInfo getAmSettingInfo() {
        TraceLog.entryLog();
        AmSettingInfo amSettingInfo = null;
        if (mRadioBandManager != null) {
            amSettingInfo = mRadioBandManager.getAmSettingInfo();
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return amSettingInfo;
    }

    /**
     * @brief  This method is called to get FM setting information.
     * @return FmSettingInfo : returns FM setting information.
     */
    public FmSettingInfo getFmSettingInfo() {
        TraceLog.entryLog();
        FmSettingInfo fmSettingInfo = null;
        if (mRadioBandManager != null) {
            fmSettingInfo = mRadioBandManager.getFmSettingInfo();
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return fmSettingInfo;
    }

    /**
     * @brief     Aquire the value converted from the Step number into the frequency.
     * @param     band : WaveBand.
     * @param     step : Step size.
     * @return    int : Returns frequency/UnitKHz.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public int getConvertedStepToFrequency(int band, int step) throws RemoteException {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_CONVERT_STEP_TO_FREQ,
                new Integer[]{band, step});
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band);
        int frequency;
        if (band == RadioConstants.Band.BAND_CURRENT) {
            band = RadioCommonInfo.getInstance().getSourceType();
        }
        if (band == RadioConstants.Band.BAND_AM) {
            frequency = (step * RadioCommonInfo.getInstance().getAmSettingInfo().getStep())
                    + RadioCommonInfo.getInstance().getAmSettingInfo().getLowerFrequency();
        } else if (band == RadioConstants.Band.BAND_FM) {
            frequency = (step * RadioCommonInfo.getInstance().getFmSettingInfo().getStep())
                    + RadioCommonInfo.getInstance().getFmSettingInfo().getLowerFrequency();
        } else {
            frequency = RadioConstants.INVALID_VALUE;
            TraceLog.log(Log.INFO, TAG, "Invalid band");
        }
        TraceLog.exitLog();
        return frequency;
    }

    /**
     * @brief     Acquiring the value converted from frequency into the Step number .
     * @param     band : WaveBand.
     * @param     frequency : Frequency/unitKHz.
     * @return    int : Returns step.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    public int getConvertedFrequencyToStep(int band, int frequency) throws RemoteException {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_INTERFACE_CONVERT_FREQ_TO_STEP,
                new Integer[]{band, frequency});
        TraceLog.log(Log.INFO, RadioConstants.TAG, RadioConstants.TAG_BAND + band);
        int step;
        if (band == RadioConstants.Band.BAND_CURRENT) {
            band = RadioCommonInfo.getInstance().getSourceType();
        }
        if (band == RadioConstants.Band.BAND_AM) {
            step = (frequency - RadioCommonInfo.getInstance().getAmSettingInfo().getLowerFrequency())
                    / RadioCommonInfo.getInstance().getAmSettingInfo().getStep();
        } else if (band == RadioConstants.Band.BAND_FM) {
            step = (frequency - RadioCommonInfo.getInstance().getFmSettingInfo().getLowerFrequency())
                    / RadioCommonInfo.getInstance().getFmSettingInfo().getStep();
        } else {
            step = RadioConstants.INVALID_VALUE;
            TraceLog.log(Log.INFO, TAG, "Invalid band");
        }
        TraceLog.exitLog();
        return step;
    }

    /**
     * @brief  Method used for skip next/previous station.
     * @param  direction : direction to which the seek wil be performed either next or previous
     * @param  startPosition : position of current playings station
     * @param  skipSize : value of rotary for next/previous directions
     * @return int : skip station status.
     */
    public int skipStation(int direction, int startPosition, int skipSize) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_SKIP_STATION_PARAMS,
                new Integer[]{direction, startPosition, skipSize});
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mDabManager != null) {
            result = mDabManager.skipStation(direction, startPosition, skipSize);
        } else {
            sLogUtility.info(RadioServiceDabLogIds.DAB_MANAGER_INSTANCE_NULL, DAB_MNGR_NULL);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  Method used for getting ensemble list.
     * @return List : ensemble list.
     */
    public List<EnsembleInfo> getEnsembleList() {
        List<EnsembleInfo> ensembleInfoList = new ArrayList<>();
        if (mDabManager != null) {
            ensembleInfoList = mDabManager.getEnsembleList();
        } else {
            sLogUtility.info(RadioServiceDabLogIds.DAB_MANAGER_INSTANCE_NULL, DAB_MNGR_NULL);
        }
        return ensembleInfoList;
    }

    /**
     * @brief  Method used for getting genre list.
     * @param band : current active radio band
     * @return List : genre list.
     */
    public List<PtyInfo> getGenreList(int band) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceDabLogIds.DAB_GET_GENRE_LIST_PARAMS, "Band " + band);
        List<PtyInfo> genreList = null;
        if (band == RadioConstants.Band.BAND_DAB && mDabManager != null) {
            genreList = mDabManager.getGenreList();
        } else {
            sLogUtility.info(RadioServiceDabLogIds.DAB_MANAGER_INSTANCE_NULL, DAB_MNGR_NULL);
        }
        TraceLog.exitLog();
        return genreList;
    }

    /**
     * @brief  Method for getting the sublist of genre.
     * @param  band : current active radio band
     * @param  ptyCode : genre list id
     * @param  sortMode : List sorting mode. sorting can be based on frequency,pty code, service id
    and service name.
     * @param  orderMode : List sorting order,the order are ascending and descending.
     * @return int : genre sublist return status.
     */
    public int setFilteredStationListByPty(int band, int ptyCode, int sortMode, int orderMode) {
        sLogUtility.info(RadioServiceDabLogIds.DAB_FILTERED_GENRE_LIST_PARAMS,
                new Integer[]{band, ptyCode, sortMode, orderMode});
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mDabManager != null) {
            result = mDabManager.setFilteredStationListByPty(band, ptyCode, sortMode,
                    orderMode);
        } else {
            sLogUtility.info(RadioServiceDabLogIds.DAB_MANAGER_INSTANCE_NULL, DAB_MNGR_NULL);
        }
        return result;
    }

    /**
     * @brief  Method for getting the sublist of ensemble.
     * @param  band : current active radio band
     * @param  ensembleId : ensemble list id
     * @param  sortMode : List sorting mode. sorting can be based on frequency,pty code, service id
    and service name.
     * @param  orderMode : List sorting order,the order are ascending and descending.
     * @return int : ensemble sublist return status.
     */
    public int setFilteredStationListByEnsemble(int band, int ensembleId, int sortMode, int orderMode) {
        sLogUtility.info(RadioServiceDabLogIds.DAB_FILTERED_ENSEMBLE_LIST_PARAMS,
                new Integer[]{band, ensembleId, sortMode, orderMode});
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mDabManager != null) {
            result = mDabManager.setFilteredStationListByEnsemble(band, ensembleId, sortMode,
                    orderMode);
        } else {
            sLogUtility.info(RadioServiceDabLogIds.DAB_MANAGER_INSTANCE_NULL, DAB_MNGR_NULL);
        }
        return result;
    }

    /**
     * @brief Method to clear DAB genre/ensemble filter
     * @param  band : current active radio band
     * @return int : DAB station list clear filter status.
     */
    public int clearFilteredStationList(int band) {
        TraceLog.entryLog();
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mDabManager != null && band == RadioConstants.Band.BAND_DAB) {
            result = mDabManager.clearFilteredStationList(band);
        } else {
            sLogUtility.info(RadioServiceDabLogIds.DAB_MANAGER_INSTANCE_NULL, DAB_MNGR_NULL);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief This method used for cancel the current announcement.
     */
    public void cancelCurrentAnnouncement() {
        TraceLog.entryLog();
        if (mRadioBandManager != null) {
            mRadioBandManager.cancelCurrentAnnouncement();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used for cancel the selected announcement.
     * @param stationId : stationId information.
     * @param type : announcement type.
     */
    public void cancelAnnouncement(StationIdInfo stationId, int type) {
        TraceLog.entryLog();
        if (mRadioBandManager != null) {
            mRadioBandManager.cancelAnnouncement(stationId, type);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used for disable the announcement.
     * @param type : announcement type.
     */
    public void disableAnnouncement(int type) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceDabLogIds.RSERM_DISABLE_ANNOUNCEMENT);
        TraceLog.log(Log.INFO, RadioConstants.TAG, "disableAnnouncement result:" + type);
        List<AnnouncementSettingInfo> announcementSettingInfos = getAnnouncementStatusFromCache(false);
        List<AnnouncementSettingInfo> settingInfoList = new ArrayList<>();
        for (AnnouncementSettingInfo settingInfo : announcementSettingInfos) {
            if (settingInfo.getType() != type) {
                settingInfoList.add(settingInfo);
            }
        }
        if (type == RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC) {
            AnnouncementSettingInfo announcementSettingInfo = new AnnouncementSettingInfo();
            announcementSettingInfo.setType(RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC);
            announcementSettingInfo.setPriority(RadioConstants.TRAFFIC_DISABLE);
            settingInfoList.add(announcementSettingInfo);
        } else if (type == RadioConstants.AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT) {
            AnnouncementSettingInfo announcementSettingInfo = new AnnouncementSettingInfo();
            announcementSettingInfo.setType(RadioConstants.AnnouncementType.TYPE_DAB_DAB_ANNOUNCEMENT);
            announcementSettingInfo.setPriority(RadioConstants.DAB_ANNOUNCEMENT_DISABLE);
            settingInfoList.add(announcementSettingInfo);
        } else {
            sLogUtility.info(RadioServiceLogIds.RADIO_SERVICE_DEFAULT_ELSE_CASE_LOG, "Invalid announcement type");
        }
        setAnnouncementDisableButton(settingInfoList, type);
        if (mSourceNotifications != null) {
            mSourceNotifications.onAnnouncementSettingChanged(getAnnouncementStatusFromCache(false));
        }
        TraceLog.log(Log.INFO, RadioConstants.TAG, "disableAnnouncement result:" + settingInfoList);
        sLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_TA_DISABLE, settingInfoList.size(),
                "disableAnnouncement");
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for playing selected announcement.
     * @param stationId : stationId information.
     * @param type : announcement type.
     */
    public void tuneAnnouncement(StationIdInfo stationId, int type) {
        TraceLog.entryLog();
        if (mRadioBandManager != null) {
            mRadioBandManager.tuneAnnouncement(stationId, type);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for requesting album art.
     * @param  id : Album art id of current station
     */
    public void requestAlbumArt(int id) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceLogIds.RADIO_SRV_REQUEST_ALBUM_ART_PARAMS, new Integer[]{id});
        if (mRadioBandManager != null) {
            mRadioBandManager.requestAlbumArt(id);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    LOG_CONSTANT_RADIO_BAND_MANAGER);
            TraceLog.log(Log.INFO, TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for registering the callback listener.
     * @param  hmiAidlObj : Instance of IRadioServiceCallback.
     */
    public void registerAsyncImageCallBack(IRadioImageInfoCallback hmiAidlObj) {
        mImageInfoCallbackList.register(hmiAidlObj);
    }

    /**
     * @brief  This method is called for unregister the callback listener.
     * @param  hmiAidlObj : Instance of IRadioServiceCallback.
     */
    public void unregisterAsyncImageCallBack(IRadioImageInfoCallback hmiAidlObj) {
        TraceLog.entryLog();
        if (hmiAidlObj != null) {
            mImageInfoCallbackList.unregister(hmiAidlObj);
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_AIDL_PARAM_IS_NOT_NULL);
        } else {
            mImageInfoCallbackList.kill();
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    LOG_CONSTANT_HMI_AIDL);
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_AIDL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to setPhaseDiversity.
     * @param  phaseDiversityType : phaseDiversityType selected.
     */
    public int setPhaseDiversity(int phaseDiversityType) {
        TraceLog.entryLog();
        int result = RadioConstants.TunerResult.TUNER_RESULT_FAILED;
        if (mRadioBandManager != null) {
            result = mRadioBandManager.setPhaseDiversity(phaseDiversityType);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    LOG_CONSTANT_RADIO_BAND_MANAGER);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief  This method is called for registering the callback listener.
     * @param  hmiAidlObj : Instance of IRadioConnectionCallback.
     */
    public void registerConnectionCallBack(IRadioConnectionCallback hmiAidlObj) {
        TraceLog.entryLog();
        if (hmiAidlObj != null) {
            boolean result = mConnectionCallbackList.register(hmiAidlObj);
            sLogUtility.info(RadioServiceLogIds.REGISTER_CONNECTION_CALLBACK, result);
            if (mRadioBandManager != null && mRadioBandManager.isTunerInitialized()
                    && !RadioCommonInfo.getInstance().isTunerInitConnectStatus()) {
                mRadioEngModeNotifications.onRadioConnected();
            }
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "registerConnectionCallBack hmiAidlObj");
            TraceLog.log(Log.INFO, TAG, "registerConnectionCallBack param is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for unregister the callback listener.
     * @param  hmiAidlObj : Instance of IRadioConnectionCallback.
     */
    public void unregisterConnectionCallBack(IRadioConnectionCallback hmiAidlObj) {
        TraceLog.entryLog();
        if (hmiAidlObj != null) {
            mConnectionCallbackList.unregister(hmiAidlObj);
            TraceLog.log(Log.DEBUG, TAG, LOG_CONSTANT_AIDL_PARAM_IS_NOT_NULL);
        } else {
            mConnectionCallbackList.kill();
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    LOG_CONSTANT_HMI_AIDL);
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_AIDL_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Contains property name corresponding with property value
     * @return HashMap : map list of property value.
     */
    private ArrayMap<Integer, Integer> settingsValueMapConstant() {
        TraceLog.entryLog();
        ArrayMap<Integer, Integer> map = new ArrayMap<>();
        map.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES, SettingsValueConstants.getInstance()
                .getSettings().get(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES));
        map.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES, SettingsValueConstants.getInstance()
                .getSettings().get(SysInterfaceConstant.Kind.RADIO_REGIONAL_RES));
        map.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES, RadioConstants.ZERO_VALUE);
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_AVAILABILITY, RadioConstants.ONE_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_RES, RadioConstants.ZERO_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES, RadioConstants.ZERO_VALUE);

        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES, SettingsValueConstants.getInstance()
                .getSettings().get(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES));
        map.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_AVAILABILITY, RadioConstants.ONE_VALUE);

        int countryCode = RadioCommonInfo.getInstance().getCountryCode();
        if (countryCode == RadioConstants.ProxiCountryCodeRow.UNITED_ARAB_EMIRATES) {
            map.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY, RadioConstants.ONE_VALUE);
        } else {
            map.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_AVAILABILITY, RadioConstants.ZERO_VALUE);
        }
        TraceLog.exitLog();
        return map;
    }

    /**
     * @param band      : WaveBand
     * @param frequency : Frequency/unitKHz
     * @return String : Channel label
     * @brief This method is called to acquire the value converted from frequency into the Channel Label.
     */
    public String getConvertedFrequencyToChannelLabel(int band, int frequency) {
        String returnValue;
        if (band == RadioConstants.Band.BAND_DAB) {
            HashMap<Integer, String> channelMap = RadioCommonInfo.getInstance()
                    .getChannelMap(RadioCommonInfo.getInstance()
                            .getRegionFromProxiCountryCode());
            if (!channelMap.isEmpty() && channelMap.containsKey(frequency)) {
                returnValue = channelMap.get(frequency);
            } else {
                throw new IllegalArgumentException();
            }
        } else {
            throw new IllegalArgumentException();
        }
        return returnValue;
    }

    /**
     * @param band  : Current band
     * @param label : Channel label
     * @return int : Frequency/unitKHz
     * @brief This method is called to aquire the value converted from the Channel Label into the frequency.
     */
    public int getConvertedChannelLabelToFrequency(int band, String label) {
        int returnValue = RadioConstants.INVALID_VALUE;
        if (band == RadioConstants.Band.BAND_DAB) {
            HashMap<Integer, String> channelMap = RadioCommonInfo.getInstance()
                    .getChannelMap(RadioCommonInfo.getInstance()
                            .getRegionFromProxiCountryCode());
            if (!channelMap.isEmpty()) {
                for (int key : channelMap.keySet()) {
                    if (channelMap.get(key).equals(label)) {
                        returnValue = key;
                        break;
                    }
                }
            }
            if (returnValue == RadioConstants.INVALID_VALUE) {
                throw new IllegalArgumentException();
            }
        } else {
            throw new IllegalArgumentException();
        }
        return returnValue;
    }

    /**
     * @param iRadioHardwareInspectionCallback : instance of IRadioHardwareInspectionCallback
     * @return int : Callback register status
     * @throws RemoteException : Throws when binder remote-invocation fails.
     * @brief This method is called to register the callback listener for HardwareInspectionCallback
     */
    public int addHardwareInspectionCallback(IRadioHardwareInspectionCallback iRadioHardwareInspectionCallback) {
        boolean callbackStatus =
                mRadioHardwareInspectionCallbackRemoteCallbackList.register(iRadioHardwareInspectionCallback);
        return callbackStatus ? RadioConstants.TunerResult.TUNER_RESULT_SUCCESS :
                RadioConstants.TunerResult.TUNER_RESULT_FAILED;
    }

    /**
     * @param iRadioHardwareInspectionCallback : instance of IRadioHardwareInspectionCallback
     * @throws RemoteException : Throws when binder remote-invocation fails.
     * @brief This method is called to unregister the callback listener for
     *        HardwareInspectionCallback
     */
    public void removeHardwareInspectionCallback(IRadioHardwareInspectionCallback iRadioHardwareInspectionCallback) {
        TraceLog.entryLog();
        if (iRadioHardwareInspectionCallback != null) {
            mRadioHardwareInspectionCallbackRemoteCallbackList.unregister(iRadioHardwareInspectionCallback);
            TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_AIDL_PARAM_IS_NOT_NULL);
        } else {
            mRadioHardwareInspectionCallbackRemoteCallbackList.kill();
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "callback");
            TraceLog.log(Log.INFO, RadioConstants.TAG, LOG_CONSTANT_AIDL_NULL);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method is called to get vehicle model.
     * @return int : Returns vehicle model
     */
    public int getVehicleModel() {
        TraceLog.entryLog();
        return RadioExtendedServiceManager.getInstance().getVehicleModel();
    }

    /**
     * @brief  Method to get DabSettingInfo details.
     * @return DabSettingInfo: DabSettingInfo
     */
    public DabSettingInfo getDabSettingsInfo() {
        TraceLog.entryLog();
        DabSettingInfo dabSettingInfo = null;
        if (mRadioBandManager != null) {
            dabSettingInfo = mRadioBandManager.getDabSettingInfo();
            TraceLog.log(Log.INFO, TAG, "dabSettingInfo" + dabSettingInfo);
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, OBJECT_AM_FM_MNGR);
            TraceLog.log(Log.INFO, RadioConstants.TAG, RADIO_MANAGER_NULL_ERROR);
        }
        TraceLog.exitLog();
        return dabSettingInfo;
    }

    /**
     * @brief This method is to send Dab presence to MediaService.
     * @param hasPresence : boolean to indicate Dab presence.
     */
    public void updateDabPresence(boolean hasPresence) {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceDabLogIds.DAB_UPDATE_DAB_PRSENCE, hasPresence);
        if (mMediaDabPresenceNotification != null) {

            sLogUtility.warn(RadioServiceLogIds.RADIO_SRV_WARN_LOG, "updateDabPresence " + hasPresence);

            mMediaDabPresenceNotification.onDabPresenceChange(hasPresence);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when media service needs DAB presence.
     */
    public void requestDabPresence() {
        TraceLog.entryLog();
        boolean isDabPresenceReady = RadioCommonInfo.getInstance().getDabPresenceUpdateStatusCheck();
        sLogUtility.info(RadioServiceDabLogIds.DAB_REQUEST_DAB_PRSENCE, isDabPresenceReady);
        if (isDabPresenceReady) {
            updateDabPresence(RadioCommonInfo.getInstance().getDabPresence());
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "DabPresence not ready");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to get vendor info.
     */
    public VenderInfo getVenderInfo() {
        VenderInfo venderInfo = RadioCommonInfo.getInstance().getVenderInfo();
        if (venderInfo != null) {
            sLogUtility.info(RadioServiceLogIds.RADIO_FW_INTERFACE_VENDER_INFO, venderInfo.toString());
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "venderInfo");
        }
        return venderInfo;
    }

    /**
     * @brief  Method to get alternative stations for the current broadcasting station
     * @return MetaInfo: Returns the alternative metaInfo for the current broadcasting station.
     */
    public MetaInfo getLinkMetadataInfo() {
        TraceLog.entryLog();
        RadioManager.ProgramInfo programInfo =  RadioFrameworkInterface.getInstance().getLinkProgramInformation();
        MetaInfo metaInfo = RadioObjectConverter.getInstance()
                .convertToRadioMetaInfo(programInfo);
        if (metaInfo != null && metaInfo.getStationInfo() != null) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, "getLinkMetadataInfo" + metaInfo.toString());
            TraceLog.log(Log.INFO, RadioConstants.TAG, "getLinkMetadataInfo stationInfo"
                    + metaInfo.getStationInfo().toString());
            sLogUtility.info(RadioServiceLogIds.RADIO_SRV_MNGR_GET_LINK_META_INFO,
                    metaInfo.getStationInfo().toString());
        }
        TraceLog.exitLog();
        return metaInfo;
    }

    /**
     * @brief  Method used to get Preset count.
     * @return int: Returns preset count.
     */
    public int getMixedPresetCount() {
        int mCount = ZERO_VALUE;
        if (mPresetManager != null) {
            mCount = mPresetManager.getMixedPresetCount();
        } else {
            sLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mPresetmanager is null");
            TraceLog.log(Log.INFO, RadioConstants.TAG, "mPresetmanager is null");
        }
        return mCount;
    }

    /**
     * @brief This method is called to Save preset count.
     * @param mCount : preset Count .
     */
    public void savePresetCount(int mCount) {
        mPresetManager.savePresetCount(mCount);
    }

    /**
     * @brief This method is used to get the type of Slide show settings from cache .
     * @return Slide Show Settings type.
     */
    public int getSlideShowStatusFromCache() {
        TraceLog.entryLog();
        sLogUtility.info(RadioServiceDabLogIds.RSERM_GET_SLIDE_SHOW_TYPE_FROM_CACHE);
        ArrayMap<Integer, Integer> settingsCashData = SettingsValueConstants.getInstance().getSettings();
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CACHE + SettingsValueConstants.getInstance().getSettings());
        TraceLog.exitLog();
        return settingsCashData.get(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES);
    }
}