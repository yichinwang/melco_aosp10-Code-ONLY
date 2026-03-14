/**
 * @file      SiriusxmServiceManager.java
 * @brief     SiriusXM service manager for handling methods.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Archana
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data;

import static com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants.LAST_TUNED_CHANNEL_NUMBER;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.INVALID_STRING_VALUE;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.INVALID_VALUE;
import static com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants.TAG;

import android.annotation.SuppressLint;
import android.app.UiModeManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.Cursor;
import android.media.AudioManager;
import android.net.Uri;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteCallbackList;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.EngineeringModeManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.SiriusxmFactoryResetManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.driverdistraction.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Account;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Alert;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Browse;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Controls;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Diag;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.FirmwareUpdate;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.FwImages;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Preset;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.Related;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface.SiriusxmObjectConverter;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.messagequeue.NotificationQueueManger;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.phone.DeviceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.phone.PhoneManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.preset.PresetManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.profile.ProfileManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.EmmaHelper;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.FirmwareUpdateNotifications;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.IpcSiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCpuComManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmDiagNotifications;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmEngModeNotifications;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmExtendedServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmSharedPreference;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SxmConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.AntennaStatusInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.DownloadingImageStatus;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmFirmwareUpdateListener;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmServiceCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LiveProgress;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetaData;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ModuleVersionInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SignalQualityInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SubscriptionInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.AntennaState;
import com.siriusxm.emma.generated.EmmaAntennaStateType;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ServiceManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Implementation for SiriusxmServiceManager class.
 *        SiriusxmServiceManager class contains the implementations for the SiriusXM.
 */
public class SiriusxmServiceManager {

    /**
     * Member variable for keeping the instance of SiriusxmServiceManager.
     */
    private static SiriusxmServiceManager sSiriusxmServiceManager;

    /**
     * Member variable for keeping the value of source manager null.
     */
    private static final String SOURCE_MANAGER_NULL = "SOURCE_MANAGER_NULL";

    /**
     * Member variable to store default preset false value.
     */
    private static final String DEFAULT_PRESET_FALSE = "false";

    /**
     * Member variable to store default preset true value.
     */
    private static final String DEFAULT_PRESET_TRUE = "true";

    /**
     * Constant to keep content provider tag.
     */
    private static final String CONTENT_PROVIDER_TAG = "content://";

    /**
     * Member variable for keeping array of callback listeners.
     */
    private final RemoteCallbackList<ISiriusxmServiceCallback> mCallbackList;

    /**
     * Member variable for keeping array of callback listeners for Engineering mode.
     */
    private final RemoteCallbackList<ISiriusxmDiagnosticCallback> mEngModeCallbackList;

    /**
     * Member variable for keeping array of callback listeners for diagnostics.
     */
    private final RemoteCallbackList<ISiriusxmDiagCallback> mDiagCallbackList;

    /**
     * Member variable for keeping array of callback listeners for firmware update.
     */
    private final RemoteCallbackList<ISiriusxmFirmwareUpdateListener> mFwUpdateCallbackList;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the broadcast count.
     */
    private int mBroadCastCount;

    /**
     * Member variable for keeping the firmware update broadcast count.
     */
    private int mFwUpBroadCastCount;

    /**
     * Member variable for keeping the broadcast connection status.
     */
    private boolean mBroadCastConnection;

    /**
     * Member variable for keeping the broadcast connection status.
     */
    private boolean mFwUpdateBroadCastConnection;

    /**
     * Member variable for keeping the the instance of SiriusxmNotifications.
     */
    private final SiriusxmNotifications mSiriusxmNotifications;

    /**
     * Member variable for keeping the instance of Control class object.
     */
    private Controls mControl;

    /**
     * Member variable for keeping the instance of Alert class object.
     */
    private Alert mAlert;

    /**
     * Member variable for keeping the instance of Browse class object.
     */
    private Browse mBrowse;

    /**
     * Member variable for keeping the instance of FwImages class object.
     */
    private FwImages mFwImages;

    /**
     * Member variable for keeping the instance of Diag class object.
     */
    private Diag mDiag;

    /**
     * Member variable for keeping the instance of Account class object.
     */
    private Account mAccount;

    /**
     * Member variable for keeping the instance of Related class object.
     */
    private Related mRelated;

    /**
     * Member variable for keeping the instance of Preset class object.
     */
    private Preset mPreset;

    /**
     * Member variable for keeping the instance of Firmware update class object.
     */
    private FirmwareUpdate mFirmwareUpdate;

    /**
     * Member variable for keeping the instance of PresetManager.
     */
    private PresetManager mPresetManager;

    /**
     * Member variable to store PhoneManager.
     */
    private PhoneManager mPhoneManager;

    /**
     * Member variable to store DeviceManager.
     */
    private DeviceManager mDeviceManager;

    /**
     * Member variable to store Context.
     */
    private Context mContext;

    /**
     * Member variable to store EngineeringModeManager.
     */
    private EngineeringModeManager mEngModeManager;

    /**
     * Member variable to store instance of SiriusxmFactoryResetManager.
     */
    private SiriusxmFactoryResetManager mSxmFactoryResetManager;

    /**
     * Member variable for keeping the instance of SiriusxmEngModeNotifications.
     */
    private SiriusxmEngModeNotifications mEngModeNotifications;

    /**
     * Member variable for keeping the instance of SiriusxmDiagNotifications.
     */
    private SiriusxmDiagNotifications mDiagnosticNotifications;

    /**
     * Member variable for keeping the instance of FirmwareUpdateNotifications.
     */
    private FirmwareUpdateNotifications mFirmwareUpdateNotifications;

    /**
     * Member variable for keeping the siriusxm hard key registration.
     */
    private boolean mIsSiriusxmHardKeyRegistered;

    /**
     * Member variable for keeping the instance of SiriusxmAudioManager.
     */
    private final SiriusxmAudioManager mSiriusxmAudioManager;

    /**
     * Member variable for keeping the instance of PresetProfileManager class.
     */
    private ProfileManager mProfileManager;

    /**
     * Member variable to check if emma is ready or not. When notifyPersonalAccountChange() is triggered,
     * if emma is not ready, then call once again loadCurrentProfile() inside onEmmaReady();
     * otherwise no need to call.
     */
    private boolean mShouldLoadProfile = false;

    /**
     * Member variable for keeping the instance of ServiceManager class.
     */
    private ServiceManager mServiceManager;

    /*
     * Variable for getting theme mode on dynamic update.
     */
    private int mThemeMode = INVALID_VALUE;

    /**
     * CountDownTimer for tune to the last channel.
     */
    private CountDownTimer mTuneTimer;

    /**
     * Variable to store the timer running status.
     */
    private boolean mIsTimerRunning = false;

    /**
     * Variable to store the Handler object.
     */
    private Handler mHandler;

    /**
     * Variable to store the Runnable object.
     */
    private Runnable mRunnable;

    /**
     * Variable to store the Signal Availability.
     */
    private boolean mSignal;

    /**
     * Variable to store the Antenna Availability.
     */
    private boolean mAntenna;

    /**
     * Variable to store the Audio Availability.
     */
    private boolean mAudio;

    /**
     * @brief This is the default constructor for SiriusxmServiceManager.
     */
    private SiriusxmServiceManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.SIRIUSXM_SRV_FUNCTION_ID);
        TraceLog.entryLog();
        mCallbackList = new RemoteCallbackList<>();
        mEngModeCallbackList = new RemoteCallbackList<>();
        mDiagCallbackList = new RemoteCallbackList<>();
        mFwUpdateCallbackList = new RemoteCallbackList<>();
        SiriusxmServiceHandler siriusxmServiceHandler;
        siriusxmServiceHandler = new SiriusxmServiceHandler(this);
        SiriusxmEngModeHandler engModeHandler = new SiriusxmEngModeHandler(this);
        mEngModeNotifications = new SiriusxmEngModeNotifications(engModeHandler);
        SiriusxmDiagnosticHandler diagnosticHandler = new SiriusxmDiagnosticHandler(this);
        mDiagnosticNotifications = new SiriusxmDiagNotifications(diagnosticHandler);
        mSiriusxmNotifications = new SiriusxmNotifications(siriusxmServiceHandler);
        FirmwareUpdateHandler firmwareUpdateHandler =  new FirmwareUpdateHandler(this);
        mFirmwareUpdateNotifications = new FirmwareUpdateNotifications(firmwareUpdateHandler);
        mSiriusxmAudioManager = SiriusxmAudioManager.getSiriusxmAudioManagerInstance();
        mEngModeManager = EngineeringModeManager.getInstance();
        mSxmFactoryResetManager = SiriusxmFactoryResetManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to fetch the AntennaState when emma is ready.
     */
    private void getAntennaState() {
        TraceLog.entryLog();
        IAudioPlayerService audioPlayerService = ServiceUtil.getAudioPlayerService(mServiceManager);
        EmmaAntennaStateType antennaStateType = new EmmaAntennaStateType();
        boolean isAntennaAvailable = true;
        if (audioPlayerService.antennaState(antennaStateType).isSuccessful()) {
            TraceLog.log(Log.INFO, TAG, "AntennaState received and status is : "
                    + antennaStateType.get().toString());
            if (AntennaState.AntennaOk == antennaStateType.get()) {
                SiriusxmCpuComManager.getInstance()
                        .statusConvertion(SiriusxmConstants.SXM_ANTENNA_STATE_CONNECT);
            } else if (AntennaState.AntennaDisconnected == antennaStateType.get()) {
                isAntennaAvailable = false;
                SiriusxmCpuComManager.getInstance()
                        .statusConvertion(SiriusxmConstants.SXM_ANTENNA_STATE_OPEN);
            } else if (AntennaState.AntennaShorted == antennaStateType.get()) {
                isAntennaAvailable = false;
                SiriusxmCpuComManager.getInstance()
                        .statusConvertion(SiriusxmConstants.SXM_ANTENNA_STATE_SHORT);
            } else {
                //sonarQube bug fix
                TraceLog.log(Log.INFO, TAG, "AntennaState received  is invalid");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "AntennaState received  is not success");
        }
        String antennaType = antennaStateType.get().toString();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_ANTENNA_STATE, antennaType);
        SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                .notifyAntennaStateChangeEvent(isAntennaAvailable);
        SiriusxmCommonInfo.getInstance().setAntennaAvailable(isAntennaAvailable);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for getting the SiriusxmServiceManager instance.
     * @return SiriusxmServiceManager : SiriusxmServiceManager instance.
     */
    public static synchronized SiriusxmServiceManager getInstance() {
        TraceLog.entryLog();
        if (sSiriusxmServiceManager == null) {
            synchronized (SiriusxmServiceManager.class) {
                if (sSiriusxmServiceManager == null) {
                    sSiriusxmServiceManager = new SiriusxmServiceManager();
                }
            }
        }
        TraceLog.exitLog();
        return sSiriusxmServiceManager;
    }

    /**
     * @brief This method is called when the SiriusXM service starts for resume the playback.
     * @param context : The context of the application.
     */
    public void init(Context context) {
        TraceLog.entryLog();
        mContext = context;
        SiriusxmSharedPreference.getInstance().init(mContext);
        mProfileManager = new ProfileManager(mContext);
        mPresetManager = new PresetManager(mSiriusxmNotifications, mProfileManager);
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_INITIALIZE);
        mPhoneManager = new PhoneManager(mContext, mSiriusxmNotifications);
        mPhoneManager.bindService();
        mDeviceManager = new DeviceManager(mContext, mSiriusxmNotifications);
        mDeviceManager.bindService();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for registering the callback listener.
     * @param hmiAidlObj : Instance of ISiriusxmServiceCallback.
     */
    public void registerAsyncCallBack(ISiriusxmServiceCallback hmiAidlObj) {
        mCallbackList.register(hmiAidlObj);
    }

    /**
     * @brief This method is called for unregister the callback listener.
     * @param hmiAidlObj : Instance of ISiriusxmServiceCallback.
     */
    public void unregisterAsyncCallBack(ISiriusxmServiceCallback hmiAidlObj) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_UNREGISTER_CALL_BACK);
        if (hmiAidlObj != null) {
            mCallbackList.unregister(hmiAidlObj);
        } else {
            mCallbackList.kill();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for tune the channel.
     * @param  channelNumber : Which channel we want tune.
     * @param  tuneReqFromHmi : Variable to identify Tune request from hmi.
     * @return int           : Status of tune.
     */
    public int tuneChannel(long channelNumber, boolean tuneReqFromHmi) {
        TraceLog.entryLog();
        // Fix for CACDF-137644.
        cancelTimer();
        int result = SiriusxmConstants.TunerResult.RESULT_FAIL;
        if (notNull(mControl)) {
            result = mControl.tuneToChannel(channelNumber, tuneReqFromHmi);
        } else {
            mLogUtility.warn(SiriusServiceLogIds.SERVICE_MANAGER_TUNE_CHANNEL, SOURCE_MANAGER_NULL);
        }

        TraceLog.exitLog();
        return result;
    }

    /**
     * @brief This method is called for getting the current station details.
     * @return ChannelInfo : Current Channel info.
     */
    public ChannelInfo getCurrentChannelInfo() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_CURRENT_INFO);
        TraceLog.exitLog();
        return SiriusxmCommonInfo.getInstance().getCurrentChannelInfo();
    }

    /**
     * @brief This method is called for getting the current station metadata.
     * @return MetadataInfo : Current metadata.
     */
    public MetadataInfo getCurrentMetaData() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_CURRENT_META_DATA);
        TraceLog.exitLog();
        return SiriusxmCommonInfo.getInstance().getMetadataInfo();
    }

    /**
     * @brief This method called for getting channel list.
     * @return List<ChannelInfo /> : List of channels.
     */
    public List<ChannelInfo> getChannelList() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_CHANNEL_LIST);
        TraceLog.exitLog();
        ArrayList<ChannelInfo> list = SiriusxmCommonInfo.getInstance().getChannelInfoList();
        if (list == null) {
            callGetChannelListApi(false);
        }
        return list;
    }

    /**
     * @brief This method will update channel list.
     * @param calledFromEmma : Logic defines need force fetch channel list.
     */
    public void callGetChannelListApi(boolean calledFromEmma) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_CALL_CHANNEL_LIST_API);
        if (notNull(mBrowse)) {
            mLogUtility.info(SiriusServiceLogIds.ON_PERSONAL_ACCOUNT_CHANGED,
                    "callGetChannelListApi not null");
            mBrowse.getChannelList(calledFromEmma);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method called for begin broadcast.
     * @return int : Registered broad cast count.
     */
    int beginBroadcast() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_BEGIN_BROADCAST);
        if (!mBroadCastConnection) {
            mBroadCastConnection = true;
            mBroadCastCount = mCallbackList.beginBroadcast();
        }
        TraceLog.exitLog();
        return mBroadCastCount;
    }

    /**
     * @brief This method called on finish broadcast.
     */
    void finishBroadcast() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_FINISH_BROADCAST);
        if (mBroadCastConnection) {
            mCallbackList.finishBroadcast();
            mBroadCastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method called to begin broadcast for engineering mode callback.
     * @return int : Registered broad cast count.
     */
    public int beginBroadcastEngMode() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.ENGMODE_MANAGER_BEGIN_BROADCAST);
        if (!mBroadCastConnection) {
            mBroadCastConnection = true;
            mBroadCastCount = mEngModeCallbackList.beginBroadcast();
        }
        TraceLog.exitLog();
        return mBroadCastCount;
    }

    /**
     * @brief This method called on finish broadcast for engineering mode callbacks.
     */
    public void finishBroadcastEngMode() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.ENGMODE_MANAGER_END_BROADCAST);
        if (mBroadCastConnection) {
            mEngModeCallbackList.finishBroadcast();
            mBroadCastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method called to begin broadcast for diagnostics callback.
     * @return int : Registered broad cast count.
     */
    public int beginBroadcastDiag() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.DIAG_BEGIN_BROADCAST_ENTRY);
        if (!mBroadCastConnection) {
            mBroadCastConnection = true;
            mBroadCastCount = mDiagCallbackList.beginBroadcast();
        }
        TraceLog.exitLog();
        return mBroadCastCount;
    }

    /**
     * @brief This method called on finish broadcast for diagnostics callbacks.
     */
    public void finishBroadcastDiag() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.DIAG_MANAGER_END_BROADCAST_ENTRY);
        if (mBroadCastConnection) {
            mDiagCallbackList.finishBroadcast();
            mBroadCastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method returns HMI callback list.
     * @return RemoteCallbackList : Callback list of AIDL subscribers.
     */
    RemoteCallbackList<ISiriusxmServiceCallback> getCallbackList() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_CALL_BACK_LIST);
        TraceLog.exitLog();
        return mCallbackList;
    }

    /**
     * @brief This method is called getting the For you List.
     */
    public void getForYouList() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_FOR_YOU_LIST);
        if (notNull(mBrowse)) {
            mBrowse.getForYouList();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for getting the super category names.
     */
    public void getSuperCategoryList() {
        if (notNull(mBrowse)) {
            mBrowse.getSuperCategoryList();
        }
    }

    /**
     * @brief This method called for getting category list.
     * @param superCategoryName : Super category name to be passed to get the category list.
     */
    public void getFilteredCategoryList(String superCategoryName) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_CATEGORY_LIST,
                superCategoryName);
        if (notNull(mBrowse)) {
            mBrowse.getFilteredCategoryList(superCategoryName);
        }
    }

    /**
     * @brief This method called for getting sports pxp category list.
     */
    public void getCategoryLogoListForLeague() {
        String logData = "getCategoryLogoListForLeague called";
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, logData);
        mLogUtility.info(SiriusServiceLogIds.GET_CATEGORY_PXP_LOGO, logData);
        if (notNull(mBrowse)) {
            mBrowse.getCategoryLogoListForLeague();
        }
    }

    /**
     * @brief This method called for getting channel list.
     * @param categoryName : Category name to be passed to get the channel list.
     */
    public void getFilteredChannelList(String superCategoryName, String categoryName) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_CHANNEL_LIST,
                superCategoryName);
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_CATEGORY_LIST,
                categoryName);
        if (notNull(mBrowse)) {
            mBrowse.getFilteredChannelList(superCategoryName, categoryName);
        }
    }

    /**
     * @brief This method is called for getting the live sports channel list.
     */
    public void getLiveSportsChannelList() {
        if (notNull(mBrowse)) {
            mBrowse.getLiveSportsChannelList();
        }
    }

    /**
     * @brief This method is called for requesting play state change.
     * @param playState : Play state PlayState.PLAY, PlayState.PAUSE.
     * @param isUnmuteAudio : Is Un mute request from HMI.
     * @return int : Status of the api call.
     */
    public int requestPlayState(int playState, boolean isUnmuteAudio) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_REQUEST_PLAY_STATE,
                "requestPlayState()" + playState);
        return notNull(mControl)
                ? mControl.requestPlayState(playState, isUnmuteAudio) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called for requesting time shift change.
     * @param timeShift : Time shift TimeShift.LIVE, TimeShift.FORWARD, TimeShift.BACKWARD.
     * @return int : Status of the api call.
     */
    public int requestTimeShift(int timeShift) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_REQUEST_TIME_SHIFT,
                timeShift);
        return notNull(mControl)
                ? mControl.requestTimeShift(timeShift) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method called for getting channel list item logo.
     * @param channelNumber : Channel number.
     * @return Uri          : The uri path of the channel logo.
     */
    public Uri getChannelLogo(long channelNumber) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_CHANNEL_LOGO,
                (int) channelNumber);
        return FwImages.getChannelLogoUri(channelNumber);
    }

    /**
     * @brief This method called for getting list of artist and song alert.
     * @return List<ArtistSongAlertInfo /> : List of artist and song info object.
     */
    public List<ArtistSongAlertInfo> getArtistAndSongAlerts() {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_ARTIST_SONG_ALERT);
        return notNull(mAlert)
                ? mAlert.getArtistAndSongAlerts() : Collections.emptyList();
    }

    /**
     * @brief This method called for getting current artist and song alert details.
     * @return ArtistSongAlertInfo : Object cotaining the current artist and song alert detail.
     */
    public ArtistSongAlertInfo getCurrentArtistAndSongAlertDetails() {
        return notNull(mAlert)
                ? mAlert.getCurrentArtistAndSongAlertDetails() : null;
    }

    /**
     * @brief This method called for adding the artist to alerts.
     * @param addOrRemove : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @return int         : Status of the api call.
     */
    public int addArtistAlert(int addOrRemove) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_ADD_ARTIST_ALERT,
                addOrRemove);
        return notNull(mAlert)
                ? mAlert.addOrRemoveArtistAlert(addOrRemove) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method called for adding song to alerts.
     * @param addOrRemove : Which operation to perform AddRemoveAlert.ADD, AddRemoveAlert.REMOVE.
     * @return int         : Status of the api call.
     */
    public int addSongAlert(int addOrRemove) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_ADD_SONG_ALERT,
                addOrRemove);
        return notNull(mAlert)
                ? mAlert.addOrRemoveSongAlert(addOrRemove) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method will remove the alert at the specified index.
     * @param index : Integer value for identifying alert index.
     * @return int   : Status of the api call will be returned.
     */
    public int removeArtistAndSongAlert(int index) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_REMOVE_ARTIST_SONG_ALERT,
                index);
        return notNull(mAlert)
                ? mAlert.removeArtistAndSongAlert(index) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method will disable or enable the alert at the specified index.
     * @param disableOrEnable : Int constant for point the operation enable or disable.
     * @param index           : Integer value for identifying alert index.
     * @return int             : Status of the api call will be returned.
     */
    public int enableOrDisableArtistAndSongAlert(int disableOrEnable, int index) {
        return notNull(mAlert)
                ? mAlert.enableOrDisableArtistAndSongAlert(disableOrEnable, index)
                : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method will disable or enable the all alert.
     * @param disableOrEnable : Int constant for point the operation enable or disable.
     * @return int             : Status of the api call will be returned.
     */
    public int enableArtistAndSongAlertAll(int disableOrEnable) {
        return notNull(mAlert)
                ? mAlert.enableArtistAndSongAlertAll(disableOrEnable) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is used to get the channel logo uri at the specified index.
     * @param type          : The type of image to be displayed(SiriusxmConstants.ImageType).
     * @param channelNumber : The channel number.
     * @return Uri          : The uri path of the image.
     */
    public Uri getImageUriString(int type, long channelNumber) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_IMAGE_URI_STRING,
                type);
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_IMAGE_URI_STRING,
                (int) channelNumber);
        return notNull(mFwImages)
                ? mFwImages.getImageUriString(type, channelNumber) : null;
    }

    /**
     * @brief This method is called to get SiriusxmNotifications.
     * @return SiriusxmNotifications : The private member instance for notification.
     */
    public SiriusxmNotifications getSiriusxmNotifications() {
        return mSiriusxmNotifications;
    }

    /**
     * @brief This method is called to get SiriusxmNotifications.
     * @return SiriusxmNotifications : The private member instance for notification.
     */
    public SiriusxmEngModeNotifications getEngModeNotifications() {
        return mEngModeNotifications;
    }

    /**
     * @brief This method is called to get SiriusxmNotifications.
     * @return SiriusxmNotifications : The private member instance for notification.
     */
    public SiriusxmDiagNotifications getDiagnosticNotifications() {
        return mDiagnosticNotifications;
    }

    /**
     * @brief This method is called to get FirmwareUpdateNotifications.
     * @return FirmwareUpdateNotifications : The private member instance for notification.
     */
    public FirmwareUpdateNotifications getFwUpNotifications() {
        return mFirmwareUpdateNotifications;
    }

    /**
     * @brief This method is called on emma ready.
     */
    public void onEmmaReady() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_ON_EMMA_READY);
        // Set AutoAudioPlay
        if (notNull(mControl)) {
            mControl.setAutoPlayEnabled(true);
        }

        // To start Diag counter.
        boolean isCurrentSourceSxm = SiriusxmCommonInfo.getInstance().getIsCurrentSource();
        mLogUtility.info(SiriusServiceLogIds.DIAG_CURRENTSOURCE_SXM, isCurrentSourceSxm);
        if (isCurrentSourceSxm) {
            startSiriusXmHistoricalData();
        }
        callGetChannelListApi(true);
        TraceLog.log(Log.INFO, SiriusxmConstants.PROFILE_TAG,
                "Should load profile onEmmaReady()" + mShouldLoadProfile);
        if (mShouldLoadProfile) {
            mPresetManager.loadCurrentProfile();
        }
        getAntennaState();
        boolean contextNotNull = mContext != null;
        boolean resourceNotNull = false;
        if (contextNotNull) {
            Resources resources = mContext.getResources();
            resourceNotNull = resources != null;
            if (resourceNotNull) {
                Configuration configuration = resources.getConfiguration();
                onConfigurationUpdated(configuration);
            }
        }
        mLogUtility.info(SiriusServiceLogIds.EMMA_LANGUAGE_UPDATE,
                "contextNotNull:" + contextNotNull + ", resourceNotNull:" + resourceNotNull);
        // For getting live sports contextual banner list.
        SiriusxmObjectConverter.getInstance().getLiveSportsChannelList();

        //set vehicle lockout state to EMMA.
        DriverDistractionManager.getInstance().getJudgementState();

        if (notNull(mDiag)) {
            mDiag.getSxedlVersion();
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to tune to the last channel.
     */
    public void tuneToLast() {
        TraceLog.entryLog();
        if (notNull(mControl)) {
            mControl.tuneToLast();
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "tuneToLast : mControl is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to tune to channel based on channel number for Diag.
     */
    public int tuneToChannel(long channelNumber) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_TUNE_CHANNEL_DIAG, "Channel number: " + channelNumber);
        return notNull(mDiag)
                ? mDiag.tuneToChannel(channelNumber)
                : SiriusxmConstants.ApiResult.RESULT_INVALID;
    }

    /**
     * @brief This method is called to set service manager and to create object for other api calls.
     */
    public void setServiceManager(ServiceManager serviceManager) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_SET_SERVICE_MANAGER);
        mServiceManager = serviceManager;
        mControl = new Controls(serviceManager);
        mAlert = new Alert(serviceManager);
        mBrowse = new Browse(serviceManager);
        mFwImages = new FwImages();
        mDiag = new Diag(serviceManager);
        mEngModeManager.initDiag(mDiag);
        mAccount = new Account(serviceManager);
        mRelated = new Related(serviceManager);
        mPreset = new Preset(serviceManager);
        mFirmwareUpdate = new FirmwareUpdate(serviceManager);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to get files directory path.
     * @return String : The files directory path of the application.
     */
    public String getFileDirPath() {
        return notNull(mContext)
                ? mContext.getFilesDir().getPath() : INVALID_STRING_VALUE;
    }

    /**
     * @brief This method is called to get context.
     * @return Context : The saved context of the application.
     */
    public Context getContext() {
        return mContext;
    }

    /**
     * @brief This method is called to get service state.
     * @return int : The state of the service.
     */
    public int getServiceState() {
        int serviceState = SiriusxmCommonInfo.getInstance().getCurrentState();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_SERVICE_STATE,
                serviceState);
        return serviceState;
    }

    /**
     * @brief This method is called to clear the temp image file saved for browse feature.
     */
    public void clearCachedBrowseImages() {
        TraceLog.entryLog();
        SiriusxmObjectConverter.getInstance().clearCachedBrowseImages();
        TraceLog.exitLog();
    }

    /**
     * @brief  This method can be used to get meta data depending on the channel number.
     * @param  channelNumber : Channel number.
     * @param  needAsyncMetadataUpdate : To be set if client needs async updates.
     * @return MetaData     : The entered channel metadata.
     */
    public MetaData getMetaDataByChannelNumber(int channelNumber, boolean needAsyncMetadataUpdate) {
        return notNull(mBrowse)
                ? mBrowse.getMetaDataByChannelNumber(channelNumber, needAsyncMetadataUpdate) : null;
    }

    /**
     * @brief This method returns HMI callback list.
     * @return RemoteCallbackList : Callback list of AIDL subscribers.
     */
    RemoteCallbackList<ISiriusxmDiagnosticCallback> getEngModeCallbackList() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_ENGMODE_CALL_BACK_LIST_ENTRY);
        TraceLog.exitLog();
        return mEngModeCallbackList;
    }

    /**
     * @brief This method is called to register the callback listener.
     * @param diagCallback : Instance of ISiriusxmDiagnosticCallback.
     */
    public void registerEngModeCallback(ISiriusxmDiagnosticCallback diagCallback) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.ENGMODE_REGISTER_CALLBACK_ENTRY);
        mEngModeCallbackList.register(diagCallback);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to unregister the callback listener.
     * @param diagCallback : Instance of ISiriusxmDiagnosticCallback.
     */
    public void unRegisterEngModeCallback(ISiriusxmDiagnosticCallback diagCallback) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_REMOVE_ENGMODE_CALL_BACK);
        if (diagCallback != null) {
            mEngModeCallbackList.unregister(diagCallback);
        } else {
            mEngModeCallbackList.kill();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method returns HMI callback list.
     * @return RemoteCallbackList : Callback list of AIDL subscribers.
     */
    RemoteCallbackList<ISiriusxmDiagCallback> getDiagCallbackList() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_DIAG_CALL_BACK_LIST);
        TraceLog.exitLog();
        return mDiagCallbackList;
    }

    /**
     * @brief This method is called to register the callback listener.
     * @param diagCallback : Instance of ISiriusxmDiagCallback.
     */
    public void registerDiagnosticsCallback(ISiriusxmDiagCallback diagCallback) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.DIAG_REGISTER_CALLBACK_ENTRY);
        mDiagCallbackList.register(diagCallback);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to unregister the callback listener.
     * @param diagCallback : Instance of ISiriusxmDiagCallback.
     */
    public void unRegisterDiagnosticsCallback(ISiriusxmDiagCallback diagCallback) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_REMOVE_DIAG_CALL_BACK, "removeDiagCallback");
        if (diagCallback != null) {
            mDiagCallbackList.unregister(diagCallback);
        } else {
            mDiagCallbackList.kill();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method returns HMI callback list.
     * @return RemoteCallbackList : Callback list of AIDL subscribers.
     */
    RemoteCallbackList<ISiriusxmFirmwareUpdateListener> getFwUpdateCallbackList() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_FW_UP,
                "getFwUpdateCallbackList");
        TraceLog.exitLog();
        return mFwUpdateCallbackList;
    }

    /**
     * @brief  This method called to begin broadcast for firmware update callback.
     * @return int : Registered broadcast count.
     */
    int beginBroadcastFwUpdate() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_FW_UP,
                "beginBroadcastFwUpdate");
        if (!mFwUpdateBroadCastConnection) {
            mFwUpdateBroadCastConnection = true;
            mFwUpBroadCastCount = mFwUpdateCallbackList.beginBroadcast();
        }
        TraceLog.exitLog();
        return mFwUpBroadCastCount;
    }

    /**
     * @brief This method called on finish broadcast for firmware update callbacks.
     */
    void finishBroadcastFwUpdate() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_FW_UP,
                "finishBroadcastFwUpdate");
        if (mFwUpdateBroadCastConnection) {
            mFwUpdateCallbackList.finishBroadcast();
            mFwUpdateBroadCastConnection = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to register the callback listener.
     * @param firmwareUpdateListener : Instance of ISiriusxmFirmwareUpdateListener.
     */
    private void registerFwUpdateListener(ISiriusxmFirmwareUpdateListener firmwareUpdateListener) {
        TraceLog.entryLog();
        mFwUpdateCallbackList.register(firmwareUpdateListener);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to unregister the callback listener.
     * @param firmwareUpdateListener : Instance of ISiriusxmFirmwareUpdateListener.
     */
    private void unRegisterFwUpdateListener(ISiriusxmFirmwareUpdateListener firmwareUpdateListener) {
        TraceLog.entryLog();
        boolean objectNotNull = firmwareUpdateListener != null;
        mLogUtility.info(SiriusServiceLogIds.FW_UP_REQUEST_UN_REG_LISTENER, objectNotNull);
        if (objectNotNull) {
            mFwUpdateCallbackList.unregister(firmwareUpdateListener);
        } else {
            mFwUpdateCallbackList.kill();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will get the antenna status.
     * @return AntennaStatusInfo   : The instance of the api call.
     */
    public AntennaStatusInfo getAntennaStatusInfo() {
        return notNull(mDiag)
                ? mDiag.getAntennaStatusInfo() : null;
    }

    /**
     * @brief This method will get the signal quality parameters.
     * @return SignalQualityInfo   : The instance of the api call.
     */
    public SignalQualityInfo getSignalQualityParams() {
        return notNull(mDiag)
                ? mDiag.getSignalQualityParams() : null;
    }

    /**
     * @brief This method will get the overlay signal quality parameters.
     * @return SignalOverlayQualityInfo   : The instance of the api call.
     */
    public SignalQualityInfo getOverlaySignalQualityParams() {
        return notNull(mDiag)
                ? mDiag.getOverlaySignalQualityParams() : null;
    }

    /**
     * @brief This method will get the module version.
     * @return ModuleVersionInfo   : The instance of the api call.
     */
    public ModuleVersionInfo getModuleVersionInfo() {
        return notNull(mDiag)
                ? mDiag.getModuleVersionInfo() : null;
    }

    /**
     * @brief This method will get the subscription.
     * @return SubscriptionInfo   : The instance of the api call.
     */
    public SubscriptionInfo getSubscriptionInfo() {
        return notNull(mDiag)
                ? mDiag.getSubscriptionInfo() : null;
    }

    /**
     * @brief This method will call the api get the related channel list.
     * @return int : Api call status success or fail.
     */
    public int getRelatedChannelList() {
        return notNull(mRelated)
                ? mRelated.getRelatedChannelList() : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @breif This method is called to update the state in common info.
     * @param response : Object which containing the state and the type of image.
     */
    public void updateImageState(DownloadingImageStatus response) {
        if (response.getType() == SiriusxmConstants.ImageType.CHANNEL_LIST_LOGO) {
            SiriusxmCommonInfo.getInstance().setChannelListLogoState(response.getState());
            mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_UPDATE_IMAGE_STATE,
                    response.getState());

        }  else {
            //SonarQube bug fix.
            TraceLog.log(Log.INFO, TAG, "Response type invalid");
        }
    }

    /**
     * @brief This method ic used to get the state of the image saved in the common info object.
     * @param type : This is the type of the image state is required,.
     * @return Integer : The status requested.
     */
    @SuppressLint("SwitchIntDef")
    public int getImageTaskState(@SiriusxmConstants.ImageType int type) {
        //SonarQube bug fix.
        int status;
        if (type == SiriusxmConstants.ImageType.CHANNEL_LOGO) {
            status = SiriusxmCommonInfo.getInstance().getChannelListLogoState();
            mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_IMAGE_STATE,
                    status);
        } else {
            status = SiriusxmConstants.ImageState.NOT_READY;
        }
        return status;
    }

    /**
     * @brief This method will return the total artist and alert list count.
     * @return Integer : The total count of artist and song alert if apis failed it will
     *                   return -1.
     */
    public int getCurrentArtistSongAlertCount() {
        return notNull(mAlert)
                ? mAlert.getCurrentArtistSongAlertCount() : INVALID_VALUE;
    }

    /**
     * @brief This method is called to get the subscription status.
     * @return Integer : The subscription status will be returned.
     */
    public int getSubscriptionStatus() {
        return notNull(mAccount)
                ? mAccount.getSubscriptionStatus() : SiriusxmConstants.SubscriptionStatus.ERROR;
    }

    /**
     * @brief This method is called to get currently free to air period state or not.
     * @return Boolean : Currently in free to air period state or not.
     */
    public boolean getFreeToAirPeriodState() {
        return notNull(mAccount) && mAccount.getFreeToAirPeriodState();

    }

    /**
     * @brief This method is called to get trial days remaining.
     * @return Integer : The trail days remaining.
     */
    public int getTrialDaysRemaining() {
        return notNull(mAccount) ? mAccount.getTrialDaysRemaining() : INVALID_VALUE;
    }

    /**
     * @brief This method is called to get is free to air channel outside subscription package.
     * @return Boolean : Is there any free to air channel outside subscription package.
     */
    public boolean getIsSubscribedChannelFta() {
        return notNull(mAccount) && mAccount.getIsSubscribedChannelFta();
    }

    /**
     * @brief This method is called to is radio active or not.
     * @return Boolean : Is radio active or not.
     */
    public boolean getRadioActive() {
        return notNull(mAccount) && mAccount.getRadioActive();
    }

    /**
     * @brief This method is called to get block explicit is enabled or not.
     * @return Integer : The api status success or failure.
     */
    public int getBlockExplicit() {
        return notNull(mAccount)
                ? mAccount.getBlockExplicit() : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called to set block explicit is enabled or not.
     * @param familySafeEnable : Boolean block explicit is to be enabled to disabled
     * @return Integer : The api status success or failure.
     */
    public int setBlockExplicit(boolean familySafeEnable) {
        return notNull(mAccount)
                ? mAccount.setBlockExplicit(familySafeEnable) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called to get the tune start flag.
     * @return Integer : The api status success or failure.
     */
    public int getTuneStart() {
        return notNull(mAccount)
                ? mAccount.getTuneStart() : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called to set the tune start flag.
     * @param tuneStartEnable : Boolean tune start is to be enabled to disabled
     * @return Integer : The api status success or failure.
     */
    public int setTuneStart(boolean tuneStartEnable) {
        return notNull(mAccount)
                ? mAccount.setTuneStart(tuneStartEnable) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called to get the radio id.
     * @return radioId : The result of the api.
     */
    public String getRadioId() {
        return notNull(mAccount)
                ? mAccount.getRadioId() : INVALID_STRING_VALUE;
    }

    /**
     * @brief This method is called to get support contact number.
     * @return Integer : The api status success or failure.
     */
    public int getContactPhoneNumber() {
        return notNull(mAccount)
                ? mAccount.getContactPhoneNumber() : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is used to get all sports team alert details.
     * @return Integer : Status of the api call will be returned.
     */
    public int getAllSportTeamAlerts() {
        return notNull(mAlert)
                ? mAlert.getAllSportTeamAlerts() : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is used to get all sports league list.
     * @return Integer : Status of the api call will be returned.
     */
    public int getAllSportsLeague() {
        return notNull(mAlert)
                ? mAlert.getAllSportsLeague() : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is used to get sports team against league id.
     * @param leagueId : Integer league id.
     * @return Integer  : Status of the api call will be returned.
     */
    public int getSportTeamForLeague(int leagueId) {
        return notNull(mAlert)
                ? mAlert.getSportTeamForLeague(leagueId) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method will fetch and notify now playing sports alert team.
     * @return int : Status of the api call will be returned.
     */
    public int getCurrentSportsAlertDetails() {
        return notNull(mAlert)
                ? mAlert.getCurrentSportsAlertDetails() : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called to add sport team to alerts.
     * @param teamId    : Team id of the sports team.
     * @param leagueId  : League id of the sports team.
     * @param position  : Selected position.
     * @return Integer  : Status of the api call will be returned.
     */
    public int addSportsTeamAlert(int teamId, int leagueId, int position) {
        return notNull(mAlert)
                ? mAlert.addSportsTeamAlert(teamId, leagueId, position) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called to add sport team to alerts.
     * @param teamId   : Team id of the sports team.
     * @param leagueId : League id of the sports team.
     * @param state    : Notification disable or enable state.
     * @return Integer  : Status of the api call will be returned.
     */
    public int addSportsTeamAlertState(int teamId, int leagueId, boolean state) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_ADD_SPORTS_TEAM_ALERT,
                "addSportsTeamAlert.teamId: " + teamId
                        + "addSportsTeamAlert. leagueId: "
                        + leagueId + ", state: " + state);
        return notNull(mAlert)
                ? mAlert.addSportsTeamAlertState(teamId, leagueId, state, INVALID_VALUE)
                : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called to remove sport team from alerts.
     * @param teamId    : Team id of the sports team.
     * @param leagueId  : League id of the sports team.
     * @param position  : Selected item position.
     * @return Integer  : Status of the api call will be returned.
     */
    public int removeSportsTeamAlert(int teamId, int leagueId, int position) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_REMOVE_SPORTS_TEAM_ALERT,
                "removeSportsTeamAlert.teamId: " + teamId
                + ",removeSportsTeamAlert.leagueId: " + leagueId);
        return notNull(mAlert)
                ? mAlert.removeSportsTeamAlert(teamId, leagueId, position) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is used to toggle notification alerts.
     * @param teamId   : Integer team id.
     * @param leagueId : Integer league id.
     * @return Integer  : Status of the api call will be returned.
     */
    public int toggleSportsTeamAlert(int teamId, int leagueId) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_TOGGLE_SPORTS_TEAM_ALERT,
                "toggleSportsTeamAlert.teamId: " + teamId
                        + ",toggleSportsTeamAlert.leagueId: " + leagueId);
        return notNull(mAlert)
                ? mAlert.toggleSportsTeamAlert(teamId, leagueId) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief  This method is used to handle the dynamic user button action in the notification.
     * @param  notificationAction : The notification action performed.
     * @param  queueId : Variable to store the queue id.
     * @return Integer : Status of the api call will be returned.
     */
    public int userMessageEventFeedback(int notificationAction, int queueId) {
        return notNull(mAlert)
                ? mAlert.userMessageEventFeedback(notificationAction, queueId)
                : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief  This method is used to handle the dynamic user button action of notification in notification center.
     * @param  notificationAction : The notification action performed.
     * @param  guId : Variable to store the  guid.
     * @return Integer : Status of the api call will be returned.
     */
    public int userMessageEventFeedback(int notificationAction, String guId) {
        return notNull(mAlert)
                ? mAlert.userMessageEventFeedback(notificationAction, guId)
                : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief  This method is used to remove inbox messages.
     * @param  guId : Variable to store the  guid.
     * @return Integer : Status of the api call will be returned.
     */
    public int removeInboxMessage(String guId) {
        return notNull(mAlert)
                ? mAlert.removeInboxMessage(guId)
                : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method will disable or enable the all sports team alert.
     * @param disableOrEnable : Int constant for point the operation enable or disable.
     * @return int             : Status of the api call will be returned.
     */
    public int enableAllSportsTeamAlert(int disableOrEnable) {
        return notNull(mAlert)
                ? mAlert.enableAllSportsTeamAlert(disableOrEnable) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method will disable or enable all notification.
     * @param disableOrEnable : Int constant for operation enable or disable.
     * @return int             : Status of the api call will be returned.
     */
    public int setAllNotifications(int disableOrEnable) {
        return notNull(mAlert)
                ? mAlert.setAllNotifications(disableOrEnable) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called to get status disabled or enabled all notification.
     * @return int : Status of the api call will be returned.
     */
    public int getAllNotificationStatus() {
        return notNull(mAlert)
                ? mAlert.getAllNotificationStatus() : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is used to get and notify artist and song alert enabled status.
     * @return int : Status of the api call will be returned.
     */
    public int getAllArtistAndSongAlertStatus() {
        return notNull(mAlert)
                ? mAlert.getAllArtistAndSongAlertStatus() : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is used to get and notify sports team alert enabled status.
     * @return int : Status of the api call will be returned.
     */
    public int getAllSportsTeamAlertStatus() {
        return notNull(mAlert)
                ? mAlert.getAllSportsTeamAlertStatus() : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called to get signal availability which will be
     *        update on the basis signal state change event.
     * @return Boolean : Signal available or not.
     */
    public boolean getCurrentSignalAvailability() {
        return SiriusxmCommonInfo.getInstance().isSignalAvailable();
    }

    /**
     * @brief This method is called to get channel availability.
     * @param channelNumber : Channel number for checking availability.
     * @return Boolean : Channel available or not.
     */
    public boolean getChannelAvailability(long channelNumber) {
        return notNull(mControl) && mControl.getChannelAvailability(channelNumber);
    }

    /**
     * @brief This method is called to store the current channel as preset.
     * @param presetIndex : preset index.
     * @param presetType  : type of preset.
     * @return int        : Status of the api call will be returned.
     */
    public int storePreset(int presetIndex, int presetType) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_STORE_PRESET, "storePreset, Preset index: "
                + presetIndex + ",presettype: " + presetType);
        int status;
        if (SiriusxmCommonInfo.getInstance().getValetMode()) {
            status = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        } else {
            status = mPresetManager.storePreset(presetIndex, presetType);
        }
        return status;
    }

    /**
     * @brief This method is called to store the current channel as preset.
     * @param presetIndex : Preset index.
     * @param presetType  : Type of preset.
     * @return int         : Status of the api call will be returned.
     */
    public int storePresetInEmma(int presetIndex, int presetType) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_STORE_PRESET_IN_EMMA,
                presetIndex + ",presettype: " + presetType);
        return notNull(mPreset)
                ? mPreset.storePreset(presetIndex, presetType) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called for getting the preset list.
     * @return List : returns preset list.
     */
    public List<SiriusxmPresetInfo> getPresetList() {
        return notNull(mPresetManager)
                ? mPresetManager.getPresetList() : Collections.emptyList();
    }

    /**
     * @brief This method is to delete preset.
     * @param index : Preset index.
     * @return int           : Delete preset call status.
     */
    public int deletePreset(int index)  {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_DELETE_PRESET,
                index);
        return notNull(mPresetManager)
                ? mPresetManager.deletePreset(index) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is to delete preset.
     * @param index : Preset index.
     * @return int   : Delete preset call status.
     */
    public int deletePresetInEmma(int index) {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_DELETE_PRESET_IN_EMMA,
                index);
        return notNull(mPreset)
                ? mPreset.delete(index) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called for getting the preset list based on visible item count.
     * @param visibleItemsCount : Preset list visible item count.
     * @return List : Returns preset list.
     */
    public List<SiriusxmPresetInfo> getPresetListVisibleItems(int visibleItemsCount) {
        return notNull(mPresetManager)
                ? mPresetManager.getPresetListVisibleItems(visibleItemsCount) : Collections.emptyList();
    }

    /**
     * @brief This method is used to get siriusxm preset info.
     * @return int : Status of the api call will be returned.
     */
    public int getSiriusxmPreset() {
        int status = SiriusxmConstants.ApiResult.RESULT_FAIL;
        String logMessage = "";
        if (mProfileManager.getPresetData() == null) {
            logMessage = "preset data is null";
            mProfileManager.storeDefaultValuestoPersonalAccount();
        }
        String isPresetDefault = mProfileManager.getIsPresetDefault();
        logMessage = logMessage + isPresetDefault;
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_SIRIUSXM_PRESET, logMessage);
        if (isPresetDefault != null && !SiriusxmCommonInfo.getInstance().getValetMode()) {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "getIsPresetDefault: " + logMessage);
            if (DEFAULT_PRESET_TRUE.equalsIgnoreCase(isPresetDefault)
                    && SiriusxmCommonInfo.getInstance().getCurrentState() == SiriusxmConstants.ServiceState.READY
                    && SiriusxmCommonInfo.getInstance().getChannelListReady()) {
                SiriusxmCommonInfo.getInstance().setPresetIsDefault(SxmConstants.DefaultPreset.TRUE);
                mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_SIRIUSXM_PRESET, "Default preset is to set");
                status = notNull(mPreset)
                        ? mPreset.getSiriusxmPreset() : SiriusxmConstants.ApiResult.RESULT_FAIL;
            } else if (DEFAULT_PRESET_FALSE.equalsIgnoreCase(isPresetDefault)) {
                SiriusxmCommonInfo.getInstance().setPresetIsDefault(SxmConstants.DefaultPreset.FALSE);
                mProfileManager.setIsPresetDefault(false);
            } else {
                //sonarQube bug fix
                TraceLog.log(Log.INFO, TAG, "getIsPresetDefault is invalid");
            }
        } else if (SiriusxmCommonInfo.getInstance().getValetMode()) {
            status = notNull(mPreset)
                    ? mPreset.getValetPreset() : SiriusxmConstants.ApiResult.RESULT_FAIL;
        } else {
            TraceLog.log(Log.INFO, TAG, "getIsPresetDefault is null");
        }
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_SIRIUSXM_PRESET_STATUS, status);
        return status;
    }

    /**
     * @brief This method is used for tune preset.
     * @param presetKey : The preset index.
     * @param tuneReqFromHmi : Variable to identify Tune request from hmi.
     * @return int       : Status of the api call will be returned.
     */
    public int tunePreset(int presetKey, boolean tuneReqFromHmi) {
        // Fix for CACDF-137644.
        cancelTimer();
        return notNull(mPreset)
                ? mPreset.tune(presetKey, tuneReqFromHmi) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is to cancel the tune timer.
     */
    public void cancelTimerTracker() {
        mPreset.cancelTimerTracker();
    }

    /**
     * @brief  This method is used to set the current user notification visible.
     * @param  queueId : Variable to store the queue id.
     * @return Integer : Status of the api call will be returned.
     */
    public int setCurrentMessageEventVisible(int queueId) {
        return notNull(mAlert)
                ? mAlert.setCurrentMessageEventVisible(queueId) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief Method to get connected device list.
     * @param profile : Bluetooth profile constant - DeviceConstants.PROFILE_HFP.
     * @return DeviceData : List of device.
     */
    public List<DeviceData> getConnectedDeviceList(int profile) {
        return notNull(mDeviceManager)
                ? mDeviceManager.getConnectedDeviceList(DeviceConstants.PROFILE_HFP)
                : Collections.emptyList();
    }

    /**
     * @brief Method for get Active Phone.
     * @return String : Device Address.
     */
    public String getActivePhone() {
        return notNull(mDeviceManager)
                ? mDeviceManager.getActivePhone() : INVALID_STRING_VALUE;
    }

    /**
     * @brief To start dialing a number.
     * @param number   :  Number to be dialed.
     * @param deviceId :  Device address à deviceData.getDeviceId().
     */
    public void dial(String number, String deviceId) {
        if (notNull(mPhoneManager)) {
            mPhoneManager.dial(number, deviceId);
        }
    }

    /**
     * @brief This method returns the call is active or not.
     * @return boolean : call active or not (True/ false).
     */
    public boolean isActiveCallAvailable() {
        return notNull(mPhoneManager) && mPhoneManager.isActiveCallAvailable();
    }

    /**
     * @brief This method is called for switching source in MediaService.
     * @param source : Media Source.
     * @return int : ChangeSource call status.
     */
    public int changeSource(int source) {
        TraceLog.entryLog();
        boolean isSiriusSource = source == SiriusxmConstants.SourceType.SIRIUS_XM;
        SiriusxmCommonInfo.getInstance().setIsCurrentSource(isSiriusSource);
        TraceLog.log(Log.INFO, TAG, "changeSource to : " + source);
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_CHANGE_SOURCE, source);
        if ((source == SiriusxmConstants.SourceType.SIRIUS_XM) && !mIsSiriusxmHardKeyRegistered) {
            ExternalInputKeyServiceManager.getInstance().registerSiriusExtKeyInputService();
            mIsSiriusxmHardKeyRegistered = true;
            mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_HARDKEY_REGISTERED);
        } else if ((source != SiriusxmConstants.SourceType.SIRIUS_XM) && mIsSiriusxmHardKeyRegistered) {
            ExternalInputKeyServiceManager.getInstance().unRegisterSiriusExtKeyInputService();
            mIsSiriusxmHardKeyRegistered = false;
            mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_HARDKEY_NOT_REGISTERED);
        } else {
            //SonarQube bug fix
            TraceLog.log(Log.INFO, TAG, "Source is not SXM");
        }
        mLogUtility.info(SiriusServiceLogIds.DIAG_CLASS_INSTANCE, "Diag instance:" + mDiag);
        onSourceSwitch(source);
        if (isSiriusSource) {
            IpcSiriusxmServiceManager.getInstance().notifyChannelInfoStatus(
                    SiriusxmCommonInfo.getInstance().getCurrentChannelInfo());
            IpcSiriusxmServiceManager.getInstance().notifyMetadataInfoStatus(
                    SiriusxmCommonInfo.getInstance().getMetadataInfo());
        }
        TraceLog.exitLog();
        return SiriusxmConstants.ZERO_VALUE;
    }

    /**
     * @brief This method is handle operations on media source switch.
     * @param source : Media Source.
     */
    private void onSourceSwitch(int source) {
        if (source == SiriusxmConstants.SourceType.SIRIUS_XM) {
            if (notNull(mControl)) {
                mControl.tuneOnSwitchSource();
            }
            if (notNull(mDiag)) {
                mDiag.startSiriusXmHistoricalData();
            }
            boolean isAudioAvailable = SiriusxmCommonInfo.getInstance().isAudioAvailable();
            TraceLog.log(Log.INFO, TAG, "Source is SXM & Audio availability: "
                    + isAudioAvailable);
            if (isAudioAvailable) {
                SiriusxmAudioManager.getSiriusxmAudioManagerInstance().enableVolumeChange();
            } else {
                SiriusxmAudioManager.getSiriusxmAudioManagerInstance().disableVolumeChange();
            }
        } else {
            // Source switched
            if (notNull(mDiag)) {
                mDiag.stopHistoricalDataTimer();
            }
            SiriusxmAudioManager.getSiriusxmAudioManagerInstance().enableVolumeChange();
        }
    }

    /**
     * @brief Method to set the audio pause/resume status.
     * @param audioState : Audio state pause or resume.
     */
    public void setAudioState(int audioState) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_REQUEST_PLAY_STATE, "setAudioState()");
        TraceLog.log(Log.INFO, TAG, " setAudioState is called with : " + audioState);
        if (audioState == SiriusxmConstants.AudioState.AUDIO_STATUS_PLAY) {
            requestPlayState(SiriusxmConstants.PlayState.PLAY, false);
        } else if (audioState == SiriusxmConstants.AudioState.AUDIO_STATUS_PAUSE) {
            requestPlayState(SiriusxmConstants.PlayState.PAUSE, false);
        } else {
            TraceLog.log(Log.INFO, TAG, "setAudioState called with unhandled param : "
                    + audioState);
        }
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_SET_AUDIO_STATE,  audioState);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to switch or create profile.
     */
    public void onProfileChanged() {
        if (notNull(mAccount)) {
            mAccount.onProfileChanged();
        }
    }

    /**
     * @brief This method used for setting playing preset index.
     * @param index : index of playing preset item.
     */
    public void setMixedPresetIndex(int index) {
        // Setting the currently playing preset item index.
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_SET_PRESET_INDEX, "setMixedPresetIndex:" + index);
        SiriusxmCommonInfo.getInstance().setPresetIndex(index);
        IpcSiriusxmServiceManager.getInstance().setPresetIndex(index);
    }

    /**
     * @brief This method is called to tune channel with direction of knob.
     * @param direction : HardKeyDirection next or previous.
     * @return int       : Api call status success or fail.
     */
    public int tuneChannelWithDirection(int direction) {
        // Fix for CACDF-137644.
        cancelTimer();
        return notNull(mControl)
                ? mControl.hardKeyTuneChannel(direction) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called to tune channel with direction of seek in background.
     * @param direction : HardKeyDirection next or previous.
     * @return int       : Api call status success or fail.
     */
    public int tuneChannelWithDirectionBackground(int direction) {
        // Fix for CACDF-153994.
        cancelTimer();
        return notNull(mControl)
                ? mControl.hardKeyTuneChannelBackGround(direction) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called to tune channel with direction of knob.
     * @param direction : HardKeyDirection next or previous.
     * @param step      : Step size.
     * @return int       : Api call status success or fail.
     */
    public int tuneChannelWithStep(int direction, int step) {
        // Fix for CACDF-137644.
        cancelTimer();
        return notNull(mControl)
                ? mControl.hardKeyTuneChannel(direction, step) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is used to handle tune knob from background.
     * @param direction : Direction f tune knob rotation.
     * @param step      : Step size.
     */
    public void tuneChannelWithStepBackground(int direction, int step) {
        cancelTimer();
        if (notNull(mControl)) {
            mControl.hardKeyTuneChannelBackground(direction, step);
        }
    }

    /**
     * @brief This method is called to get ProfileManager.
     * @return ProfileManager : The private member instance for ProfileManager.
     */
    public ProfileManager getProfileManager() {
        return mProfileManager;
    }

    /**
     * @brief This method is called to call profile only after emma is ready.
     * @param emmaReady : Boolean Flag for emma ready.
     */
    public void loadProfileAfterEmmaReady(boolean emmaReady) {
        mShouldLoadProfile = emmaReady;
    }

    /**
     * @brief This method is called to get support web address.
     * @return int : The api status success or failure.
     */
    public int getSupportWebAddress() {
        return notNull(mAccount)
                ? mAccount.getSupportWebAddress() : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called to play confirmation tone based on the tone type.
     * @param toneType : Type of tone to be played.
     */
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        switch (toneType) {

            case AudioModeManager.CONFIRMATION_TONE_1:
                mSiriusxmAudioManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_1);
                break;

            case AudioModeManager.CONFIRMATION_TONE_2:
                mSiriusxmAudioManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
                break;

            case AudioModeManager.CONFIRMATION_TONE_3:
                mSiriusxmAudioManager.playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_3);
                break;

            default:
                TraceLog.log(Log.INFO, TAG, "Confirmation tone type is invalid");
                break;

        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to play play sound effect based on the tone type.
     * @param toneType : Type of tone to be played.
     */
    public void playSoundEffect(int toneType) {
        TraceLog.entryLog();
        switch (toneType) {

            case AudioManager.FX_FOCUS_NAVIGATION_UP:
                mSiriusxmAudioManager.playSoundEffect(AudioManager.FX_FOCUS_NAVIGATION_UP);
                break;

            case AudioManager.FX_FOCUS_NAVIGATION_DOWN:
                mSiriusxmAudioManager.playSoundEffect(AudioManager.FX_FOCUS_NAVIGATION_DOWN);
                break;

            case AudioManager.FX_FOCUS_NAVIGATION_LEFT:
                mSiriusxmAudioManager.playSoundEffect(AudioManager.FX_FOCUS_NAVIGATION_LEFT);
                break;

            case AudioManager.FX_FOCUS_NAVIGATION_RIGHT:
                mSiriusxmAudioManager.playSoundEffect(AudioManager.FX_FOCUS_NAVIGATION_RIGHT);
                break;

            case AudioManager.FX_KEYPRESS_STANDARD:
                mSiriusxmAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD);
                break;

            case AudioManager.FX_KEYPRESS_SPACEBAR:
                mSiriusxmAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_SPACEBAR);
                break;

            case AudioManager.FX_KEYPRESS_DELETE:
                mSiriusxmAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_DELETE);
                break;

            case AudioManager.FX_KEYPRESS_RETURN:
                mSiriusxmAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_RETURN);
                break;

            case AudioManager.FX_KEYPRESS_INVALID:
                mSiriusxmAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                break;

            case AudioManager.FX_KEY_CLICK:
                mSiriusxmAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                break;

            default:
                TraceLog.log(Log.INFO, TAG, "playSoundEffect type is invalid");
                break;

        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to play Alert tone based on the tone type.
     * @param toneType : Type of tone to be played.
     */
    public void playAlert(int toneType) {
        TraceLog.entryLog();
        switch (toneType) {

            case AudioModeManager.ALERT_TYPE_1:
                mSiriusxmAudioManager.playAlert(AudioModeManager.ALERT_TYPE_1);
                break;

            case AudioModeManager.ALERT_TYPE_2:
                mSiriusxmAudioManager.playAlert(AudioModeManager.ALERT_TYPE_2);
                break;

            case AudioModeManager.ALERT_TYPE_3:
                mSiriusxmAudioManager.playAlert(AudioModeManager.ALERT_TYPE_3);
                break;

            case AudioModeManager.ALERT_TYPE_4:
                mSiriusxmAudioManager.playAlert(AudioModeManager.ALERT_TYPE_4);
                break;

            case AudioModeManager.ALERT_TYPE_5:
                mSiriusxmAudioManager.playAlert(AudioModeManager.ALERT_TYPE_5);
                break;

            case AudioModeManager.ALERT_TYPE_6:
                mSiriusxmAudioManager.playAlert(AudioModeManager.ALERT_TYPE_6);
                break;

            case AudioModeManager.ALERT_TYPE_7:
                mSiriusxmAudioManager.playAlert(AudioModeManager.ALERT_TYPE_7);
                break;

            case AudioModeManager.ALERT_TYPE_8:
                mSiriusxmAudioManager.playAlert(AudioModeManager.ALERT_TYPE_8);
                break;

            default:
                TraceLog.log(Log.INFO, TAG, "Alert tone type is invalid");
                break;

        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to get the current live progress.
     * @return LiveProgress : The saved current live progress
     */
    public LiveProgress getCurrentLiveProgress() {
        return SiriusxmCommonInfo.getInstance().getLiveProgress();
    }

    /**
     * @brief This method is called to start engineering mode.
     */
    public void startEngMode() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_START_ENG_MODE);
        mEngModeManager.startEngMode();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to stop engineering mode.
     * @return int         : The status of the api call.
     */
    public int stopEngModeCallback() {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_STOP_ENG_MODE);
        return mEngModeManager.stopEngModeCallback();
    }

    /**
     * @brief  This method is called to get EMMA version for Engineering mode.
     * @return String       : Returns EMMA version.
     */
    public String getEmmaVersion() {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_ENG_MODE_EMMA_VESION);
        return mEngModeManager.getEmmaVersion();
    }

    /**
     * @brief  This method is called to get Radio Id for Engineering mode.
     * @return String       : Returns Radio Id.
     */
    public String getSxmRadioId() {
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_ENG_MODE_RADIO_ID);
        return mEngModeManager.getRadioId();
    }

    /**
     * @brief This method is called swtich broadcast between home and away team.
     * @param broadCastTeam : Which team broadcast to be tuned.
     * @return int           : The status of the api call.
     */
    public int tuneToTeamBroadcast(int broadCastTeam) {
        return notNull(mControl)
                ? mControl.tuneToTeamBroadcast(broadCastTeam) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is called to check and print the object null.
     * @param object : Object null check to be executed.
     * @return boolean : The object is null or not.
     */
    private boolean notNull(Object object) {
        boolean status;
        if (object == null) {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "notNull() : Object is null");
            status = false;
        } else {
            status = true;
        }
        return status;
    }

    /**
     * @brief  This method called for getting all channel list.
     * @return List<ChannelInfo/> : List of channels.
     */
    public List<ChannelInfo> getAllChannelList() {
        TraceLog.entryLog();
        ArrayList<ChannelInfo> list = SiriusxmCommonInfo.getInstance().getAllChannelList();
        if (list == null) {
            callGetChannelListApi(false);
            mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_CHANNEL_LIST_API_CALL);
        }
        TraceLog.exitLog();
        return list;
    }

    /**
     * @brief This method is called to reset the baseline in sxm.
     */
    public void baselineReset() {
        TraceLog.entryLog();
        mSxmFactoryResetManager.baselineReset();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to reset the baseline in sxm.
     */
    public void baselineResetFileExchange() {
        TraceLog.entryLog();
        mSxmFactoryResetManager.baselineResetFileExchange();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to reset IVSM.
     */
    public void resetIvsm() {
        TraceLog.entryLog();
        if (mAccount != null) {
            mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_RESET_IVSM);
            mSxmFactoryResetManager.resetIvsm();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called for user data reset.
     */
    public void userDataReset() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_USER_DATA_RESET);
        if (mAlert != null) {
            mAlert.removeAllArtistAndSongAlerts();
            mAlert.removeAllSportsAlerts();
        }
        if (mAccount != null) {
            mAccount.resetSettingsOnReset();
        }
        SiriusxmCommonInfo.getInstance().setUserDataResetStatus(SiriusxmConstants.UserResetStatus.COMPLETED);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to clear fw interface class objects.
     */
    public void removeServiceManager() {
        TraceLog.entryLog();
        mServiceManager = null;
        mControl = null;
        mAlert = null;
        mBrowse = null;
        mFwImages = null;
        mDiag = null;
        mEngModeManager.initDiag(null);
        mAccount = null;
        mRelated = null;
        mPreset = null;
        mFirmwareUpdate = null;
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to stop direct tune live update of meta data.
     *        The meta data update will get started after calling api "getMetaDataByChannelNumber".
     */
    public void stopDirectTuneLiveUpdate() {
        SiriusxmCommonInfo.getInstance().stopMetadataUpdate();
    }

    /**
     * @brief This method is called to get currently tuned channel index in Linear Tuner.
     * @return int : Return Channel index value.
     */
    public int getCurrentUpdatedChannelIndex() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_GET_CURRENT_INFO,
                "getCurrentUpdatedChannelIndex");
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                "getCurrentUpdatedChannelIndex() : "
                        + SiriusxmCommonInfo.getInstance().getCurrentUpdatedChannelIndex());
        TraceLog.exitLog();
        return SiriusxmCommonInfo.getInstance().getCurrentUpdatedChannelIndex();
    }

    /**
     * @brief This method is called to tune to next channel with direction.
     * @param direction : This value determines whether to tune to prev/next
     * @return int       : Api call status success or fail.
     */
    public int tuneToNextChannel(int direction) {
        return notNull(mDiag)
                ? mDiag.tuneToNextChannel(direction) : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief This method is to get pellet information.
     */
    public void getPelletInfo() {
        if (mDiag != null) {
            mDiag.getPelletInfo();
        }
    }

    /**
     * @brief This method is called to get current playing channel number.
     * @return long       : Current playing channel number.
     */
    public long getSdarChannelNumber() {
        return notNull(mDiag)
                ? mDiag.getSdarChannelNumber() : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief  This method is used to get the updated siriusxm preset list.
     */
    public void getSiriusPresetList() {
        TraceLog.entryLog();
        if (SiriusxmCommonInfo.getInstance().getChannelListReady()) {
            if (notNull(mPreset)) {
                mPreset.getSiriusxmPreset();
            }
        } else {
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "Channel list is not ready");
        }
        TraceLog.exitLog();
    }

    /**
     * @param packageIndex Int : Package Index.
     * @brief This method is to start select routine API for MPFA.
     */
    public void selectRoutine(int packageIndex) {
        mDiag.selectRoutine(packageIndex);
    }

    /**
     * @brief This method is to start validate package API for MPFA.
     */
    public void validatePackage() {
        mDiag.validatePackage();
    }

    /**
     * @param packageIndex Int : Package Index.
     * @brief This method is to get select routine indication code.
     */
    public void getSelectRoutineWithResult(int packageIndex) {
        mDiag.getSelectRoutineWithResult(packageIndex);
    }

    /**
     * @brief This method is to get validate package indication code.
     */
    public void getValidatePackageWithResult() {
        mDiag.getValidatePackageWithResult();
    }

    /**
     * @brief This method is to set package indication query.
     * @param packageIndex Int : Package Index.
     */
    public int setPackageIndicationQuery(int packageIndex) {
        return notNull(mDiag) ? mDiag.setPackageIndicationQuery(packageIndex)
                : SiriusxmConstants.ApiResult.RESULT_FAIL;
    }

    /**
     * @brief  This method will set UART connection state to given input state.
     * @param  state : Integer state ON or OFF.
     */
    public void setUartConnectionEnabled(boolean state) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_SET_UART_CONNECTION, state);
        if (state) {
            //As per CACAQ-7040 setUARTConnection(ON) is removed. Only setUARTConnection(OFF) is used.
            TraceLog.log(Log.INFO, TAG, "setUartConnectionEnabled is TRUE");
        } else {
            SiriusxmCommonInfo.getInstance().setShouldNotifyUartOff(true);
            EmmaHelper.getInstance().sendMessages(EmmaHelper.Emma.SHUTDOWN);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will get UART connection state to given input state.
     */
    public void getUartConnectionEnabled() {
        TraceLog.entryLog();
        SiriusxmServiceManager.getInstance().getEngModeNotifications()
                .onNotifyUartConnectionEnabled(
                        SiriusxmCommonInfo.getInstance().getUartConnectionStatus());
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to get package indication details.
     */
    public void getPackageIndicationValidate() {
        mDiag.getPackageIndicationValidate();
    }

    /**
     * @brief This method is to get historical data of SiriusXm.
     */
    public int getSiriusXmHistoricalData() {
        return notNull(mDiag)
                ? mDiag.getSiriusXmHistoricalData() : SiriusxmConstants.ApiResult.RESULT_INVALID;
    }

    /**
     * @brief This method is to start calling all notifications on profile switch.
     */
    public void notifyProfileSettingChange() {
        TraceLog.entryLog();
        getTuneStart();
        getBlockExplicit();
        getAllArtistAndSongAlertStatus();
        getAllNotificationStatus();
        getAllSportsTeamAlertStatus();
        getChannelListOnProfileChange();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get latest channel list.
     */
    private void getChannelListOnProfileChange() {
        boolean isBlockExplicitOn = SiriusxmCommonInfo.getInstance().isBlockExplicit();
        ArrayList<ChannelInfo> channelInfoList = SiriusxmCommonInfo.getInstance().getAllChannelList();
        ArrayList<ChannelInfo> nonMatureList = new ArrayList<>();
        int explicitIndex = 0;
        String msg = "Profile change";
        if (!isBlockExplicitOn) {
            msg += "Expct OFF";
            nonMatureList = channelInfoList;
        } else if (channelInfoList != null && !channelInfoList.isEmpty()) {
            msg += "Expct ON";
            for (int i = 0; i < channelInfoList.size(); i++) {
                ChannelInfo channelInfo = channelInfoList.get(i);
                if (!channelInfo.isMature()) {
                    ChannelInfo matureChannelInfo = new ChannelInfo(channelInfo);
                    matureChannelInfo.setChannelIndex(explicitIndex);
                    explicitIndex++;
                    nonMatureList.add(matureChannelInfo);
                }
            }
            msg += "Channel list size "
                    + "[mature: " + channelInfoList.size()
                    + ", nonMature: " + nonMatureList.size() + "]";
        } else {
            msg += "Expct ON, Empty list";
        }
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, msg);
        mLogUtility.info(SiriusServiceLogIds.CHANNEL_LIST_DOWNLOAD_TASK_SIZE, msg);
        SiriusxmCommonInfo.getInstance().setChannelInfoList(nonMatureList);
        SiriusxmServiceManager.getInstance().getSiriusxmNotifications().notifyChannelList();
    }

    /**
     * @brief This method is to start timer to get SXM historical data.
     */
    public void startSiriusXmHistoricalData() {
        mLogUtility.info(SiriusServiceLogIds.DIAG_CLASS_INSTANCE, "Diag instance:" + mDiag);
        if (notNull(mDiag)) {
            mDiag.startSiriusXmHistoricalData();
        }
    }

    /**
     * @brief This method is to reset timer of SXM historical data.
     */
    public void resetTimer() {
        if (notNull(mDiag)) {
            mDiag.resetTimer();
        }
    }

    /**
     * @brief This method is to stop timer of SXM historical data.
     */
    private void stopHistoricalDataTimer() {
        if (notNull(mDiag)) {
            mDiag.stopHistoricalDataTimer();
        }
    }

    /**
     * @brief  This method is used to get the fallback status.
     * @return Array of integers : Array for storing fallback status.
     */
    public int[] getFallBackStatus() {
        boolean antennaAvailable = SiriusxmCommonInfo.getInstance().isAntennaAvailable();
        boolean signalAvailable = SiriusxmCommonInfo.getInstance().isSignalAvailable();
        boolean audioAvailable = SiriusxmCommonInfo.getInstance().isAudioAvailable();
        boolean audioTimeOut = SiriusxmCommonInfo.getInstance().isAudioTimeOut();
        final boolean channelAvailable = SiriusxmCommonInfo.getInstance().isCurrentChannelAvailable();
        int faultEventType = SiriusxmCommonInfo.getInstance().getFaultEvent();
        boolean satModuleError = (faultEventType == SiriusxmConstants.FaultEvent.SAT_MODULE_ERROR);
        int[] fallBackList = new int[SxmConstants.CONST_SIX];
        TraceLog.log(Log.INFO, TAG, "getFallbackStatus - antennaAvailability : "
                + antennaAvailable + " signalAvailable: " + signalAvailable + " audioAvailable: "
                + audioAvailable + " audioTimeout: " + audioTimeOut + " channelAvailable: "
                + channelAvailable + " satModuleError: " + satModuleError);
        fallBackList[SxmConstants.ZERO] = audioAvailable ? SxmConstants.Status.TRUE : SxmConstants.Status.FALSE;
        fallBackList[SxmConstants.ONE] = audioTimeOut ? SxmConstants.Status.TRUE : SxmConstants.Status.FALSE;
        fallBackList[SxmConstants.TWO] = signalAvailable ? SxmConstants.Status.TRUE : SxmConstants.Status.FALSE;
        fallBackList[SxmConstants.THREE] = antennaAvailable ? SxmConstants.Status.TRUE : SxmConstants.Status.FALSE;
        fallBackList[SxmConstants.FOUR] = channelAvailable ? SxmConstants.Status.TRUE : SxmConstants.Status.FALSE;
        fallBackList[SxmConstants.CONST_FIVE] = satModuleError ? SxmConstants.Status.TRUE : SxmConstants.Status.FALSE;
        SiriusxmServiceManager.getInstance().getSiriusxmNotifications()
                .onNotifyFaultEvent(faultEventType);
        return fallBackList;
    }

    /**
     * @brief This method is called when shut down sequence is going to be started.
     */
    public void onShutdown() {
        TraceLog.entryLog();
        if (notNull(mControl)) {
            mControl.stopPlay();
        }
        if (notNull(mBrowse)) {
            mBrowse.onShutdown();
        }
        removeServiceManager();
        TraceLog.exitLog();
    }

    /**
     * @brief This method will return service manager emma object.
     * @return ServiceManager : Emma service manager object.
     */
    public ServiceManager getServiceManager() {
        return mServiceManager;
    }

    /**
     * @brief This method is used to set the replay toggle state.
     * @param state : State of the replay button.ie ON/OFF.
     */
    public void setReplayToggleState(boolean state) {
        SiriusxmCommonInfo.getInstance().setReplayToggleState(state);
    }

    /**
     * @brief This method is used to get the replay toggle state.
     * @return boolean : State of the replay button.ie ON/OFF.
     */
    public boolean getReplayToggleState() {
        return SiriusxmCommonInfo.getInstance().getReplayToggleState();
    }

    /**
     * @brief  This API is defined to start firmware update.
     * @param  firmwareFilePath : String file path of new firmware file.
     * @param  listener : Instance of ISiriusxmFirmwareUpdateListener used for callbacks.
     * @return ApiResult : Int status of api call.
     */
    public int requestSiriusUpdate(String firmwareFilePath,
                                   ISiriusxmFirmwareUpdateListener listener) {
        mLogUtility.info(SiriusServiceLogIds.FW_UP_REQUEST_INFO,
                "FW_UP_REQ path: " + firmwareFilePath + ",listener: " + listener);
        registerFwUpdateListener(listener);
        return checkEmmaAndUpdateFirmware(firmwareFilePath);
    }

    /**
     * @brief  This API is defined to start firmware update.
     * @param  firmwareFilePath : String file path of new firmware file.
     * @return ApiResult : Int status of api call.
     */
    private int checkEmmaAndUpdateFirmware(String firmwareFilePath) {
        int result = SiriusxmConstants.ApiResult.RESULT_FAIL;
        if (SiriusxmCommonInfo.getInstance().getCurrentState()
                == SiriusxmConstants.ServiceState.READY && notNull(mFirmwareUpdate)) {
            mFirmwareUpdate.requestSiriusUpdate(firmwareFilePath);
            result = SiriusxmConstants.ApiResult.RESULT_SUCCESS;
        } else {
            getFwUpNotifications().onStatusUpdate(
                    SiriusxmConstants.FirmwareUpdateStatus.EMMA_NOT_READY);
            mLogUtility.info(SiriusServiceLogIds.FW_UP_REQUEST_EMMA_NOT_READY);
        }
        mLogUtility.info(SiriusServiceLogIds.FW_UP_REQUEST_INFO, "FW_UP_REQ status:" + result);
        return result;
    }

    /**
     * @brief  This API is defined to to remove firmware update callback object.
     *         Must be called before unbind.
     * @param  listener : Instance of ISiriusxmFirmwareUpdateListener.
     * @return ApiResult : Int status of api call.
     */
    public int unregisterListener(ISiriusxmFirmwareUpdateListener listener) {
        mLogUtility.info(SiriusServiceLogIds.FW_UP_REQUEST_INFO,
                "unregisterListener listener: " + listener);
        unRegisterFwUpdateListener(listener);
        return SiriusxmConstants.ApiResult.RESULT_SUCCESS;
    }

    /**
     * @brief This method is called to fetch presets with for team availability changes.
     */
    public void updatePresetSportsTeamAvailability() {
        if (notNull(mPreset)) {
            mPreset.updatePresetSportsTeamAvailability();
        }
    }

    /**
     * @brief Method is called to get vehicle model.
     * @return int : Returns vehicle model
     */
    public int getVehicleModel() {
        TraceLog.entryLog();
        return SiriusxmExtendedServiceManager.getInstance().getVehicleModel();
    }

    /**
     * @brief Method to handle mute on MuteState Changed event.
     * @param state : Audio state pause or play.
     */
    public void handleMute(int state) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.SERVICE_MANAGER_REQUEST_PLAY_STATE,
                "handle mute called");
        TraceLog.log(Log.INFO, TAG, "Mute state is : " + state);
        if (state == SiriusxmConstants.AudioState.AUDIO_STATUS_PLAY) {
            requestPlayState(SiriusxmConstants.PlayState.PLAY, false);
        } else if (state == SiriusxmConstants.AudioState.AUDIO_STATUS_PAUSE) {
            requestPlayState(SiriusxmConstants.PlayState.PAUSE, false);
        } else {
            TraceLog.log(Log.INFO, TAG, "handleMute called with unhandled param : "
                    + state);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when a listener profile is loaded.
     */
    public void onAccountLoaded() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusServiceLogIds.ON_PERSONAL_ACCOUNT_CHANGED, "listner profile change event");
        if (notNull(mAccount)) {
            mAccount.onAccountLoaded();
        }
        if (notNull(mProfileManager)) {
            mProfileManager.onAccountLoaded();
        }
        notifyProfileSettingChange();
        getSiriusxmNotifications().onPresetChanged(SiriusxmConstants.INDEX, null);
        IUserDataService userDataService = ServiceUtil.getUserDataService(mServiceManager);
        if (userDataService != null) {
            NotificationQueueManger.getInstance().notifyAllInboxMessages(userDataService);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "onAccountLoaded() : userDataService is null");
            TraceLog.log(Log.INFO, SiriusxmConstants.PROFILE_TAG, "userDataService is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set the last channel number tuned by corresponding profile.
     */
    public void tuneChannelBasedProfile() {
        TraceLog.entryLog();
        String channelNumber = getLastTunedChannel();
        long chNum = Long.parseLong(channelNumber);
        int tuneStatus = tuneChannel(chNum, false);
        if (tuneStatus == SiriusxmConstants.TunerResult.RESULT_FAIL) {
            tuneToDefaultChannel();
        }
        mLogUtility.info(SiriusServiceLogIds.ON_PERSONAL_ACCOUNT_CHANGED, "channelNumber:"
                + channelNumber + "tuneStatus:" + tuneStatus + "ChNUM" + chNum);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method for tune to default channel.
     */
    public void tuneToDefaultChannel() {
        TraceLog.entryLog();
        if (notNull(mControl)) {
            mControl.tuneToDefaultChannel();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set the last channel number tuned by corresponding profile.
     * @param  channelNumber : Last tuned channel number.
     */
    public void setLastTunedChannel(long channelNumber) {
        TraceLog.entryLog();
        final String url = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + SiriusxmConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(url);
        ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                LAST_TUNED_CHANNEL_NUMBER);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE, String.valueOf(channelNumber));
        mContext.getContentResolver().update(contentUri, contentValues,
                null, null);
        mLogUtility.info(SiriusServiceLogIds.ON_PERSONAL_ACCOUNT_CHANGED, "channelNumber:"
                + channelNumber + "saved to PA");
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the last channel number tuned by corresponding profile.
     * @return String : Last tuned channel number.
     */
    public String getLastTunedChannel() {
        TraceLog.entryLog();
        String channelNumber = null;
        final String url = CONTENT_PROVIDER_TAG + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + SiriusxmConstants.BACK_SLASH + PersonalAccountListenerConstants.PATH_RADIO;
        final Uri contentUri = Uri.parse(url);
        if (contentUri != null) {
            Cursor cursor = mContext.getContentResolver().query(contentUri, null, null,
                    new String[]{LAST_TUNED_CHANNEL_NUMBER}, null);
            if (cursor == null) {
                String fetchChannelNumStatus = "Fetch channel num Status : cursor is null ";
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "getLastTunedChannel" + fetchChannelNumStatus);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, fetchChannelNumStatus);
            } else {
                try {
                    if (cursor.moveToFirst()) {
                        do {
                            channelNumber = cursor.getString(cursor.getColumnIndex(
                                    PersonalAccountListenerConstants.COLUMN_DATA_VALUE));
                            mLogUtility.info(SiriusServiceLogIds.ON_PERSONAL_ACCOUNT_CHANGED, "channelNumber:"
                                    + channelNumber + "get from PA");
                        } while (cursor.moveToNext());
                    } else {
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "cursor position unknown");
                    }
                } finally {
                    cursor.close();
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "Cursor is closed");
                }
            }
        } else {
            String fetchChannelNumUri = "fetch Channel Num Uri Status : contentUri is null";
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, fetchChannelNumUri);
        }
        TraceLog.exitLog();
        return channelNumber;
    }


    /**
     * @brief This is used to invoke on language changes.
     * @param newConfig : New system configuration.
     */
    public void onConfigurationUpdated(Configuration newConfig) {
        TraceLog.entryLog();
        if (notNull(mAccount)) {
            mAccount.updateLanguageToEmma(newConfig);
        }
        if (mContext != null && SiriusxmCommonInfo.getInstance().getSiriusXmPresence()) {
            int themestatus = getThemeMode();
            SiriusxmCommonInfo.getInstance().setThemeModeValue(themestatus);
            mLogUtility.info(SiriusServiceLogIds.SXM_ON_CONFIGURATIONCHANGED, "onConfigurationUpdated");
            if (themestatus != mThemeMode) {
                mThemeMode = themestatus;
                callGetChannelListApi(true);
            }
        } else {
            mLogUtility.info(SiriusServiceLogIds.SXM_FEATURE_AVAILABILITY_SIRIUS_SERVICE_MANAGER,
                    "Siriusxm feature is not available");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called for getting the current station details.
     * @return ChannelInfo : Current Channel info.
     */
    public ChannelInfo getChannelInfoForDirectTune() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return SiriusxmCommonInfo.getInstance().getChannelInfoForDirectTune();
    }

    /**
     * @brief This method is called to get system theme mode.
     * @return theme : theme mode value.
     */
    private int getThemeMode() {
        UiModeManager mUiModeManager = (UiModeManager) SiriusxmServiceManager.getInstance()
                .getContext().getSystemService(Context.UI_MODE_SERVICE);
        int theme = mUiModeManager.getNightMode();
        mLogUtility.info(SiriusServiceLogIds.SXM_ON_CONFIGURATIONCHANGED_THEME, theme);
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "getThemeMode" + theme);
        return theme;
    }

    /**
     * @brief This method is used to finish the timer, if already running.
     */
    public void finishTimer() {
        if (mIsTimerRunning && mTuneTimer != null) {
            mTuneTimer.onFinish();
            mLogUtility.info(SiriusServiceLogIds.SXM_TUNE_TIMER_STATUS, "finishTimer executed");
        } else {
            mLogUtility.info(SiriusServiceLogIds.SXM_TUNE_TIMER_STATUS, "Timer not running");
        }
    }

    /**
     * @brief This method is used to start the tuning timer.
     */
    public void startTuneTimer() {
        cancelTimer();
        new Handler(Looper.getMainLooper()).post(() -> mTuneTimer = new CountDownTimer(
                SxmConstants.TUNE_TIMER_DELAY, SxmConstants.TUNE_TIMER_INTERVAL) {
            /**
             * @brief This method used count the timer.
             * @param millisUntilFinished : The amount of time until finished.
             */
            public void onTick(long millisUntilFinished) {
                mIsTimerRunning = true;
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onTick TuneTimer" + millisUntilFinished);
            }

            /**
             * @brief  Callback fired when the time is up.
             */
            public void onFinish() {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "onFinish TuneTimer");
                mLogUtility.info(SiriusServiceLogIds.SXM_TUNE_TIMER_STATUS, "onFinish TuneTimer executed");
                mIsTimerRunning = false;
                boolean soundState = SiriusxmCommonInfo.getInstance().getSoundState();
                boolean signal = SiriusxmCommonInfo.getInstance().isSignalAvailable();
                String message = "SoundState : " + soundState + " Signal : " + signal;
                mLogUtility.info(SiriusServiceLogIds.SXM_TUNE_TIMER_STATUS, message);
                if (!soundState && signal) {
                    mLogUtility.info(SiriusServiceLogIds.SXM_TUNE_TIMER_STATUS, "tuneToLast called");
                    SiriusxmServiceManager.getInstance().tuneToLast();
                }
                cancel();
            }
        }.start());
    }

    /**
     * @brief This method is used to start the timer to know signal,antenna,audio availability.
     */
    public void startTenSecTimer() {
        mHandler = new Handler(Looper.getMainLooper());
        mRunnable = new Runnable() {
            @Override
            public void run() {
                mSignal = SiriusxmCommonInfo.getInstance().isSignalAvailable();
                mAntenna = SiriusxmCommonInfo.getInstance().isAntennaAvailable();
                mAudio = SiriusxmCommonInfo.getInstance().isAudioAvailable();
                mLogUtility.info(SiriusServiceLogIds.SXM_SIGNAL_STATUS_FOR_TEN_SEC, " SignalAvailability: "
                        + mSignal + " AntennaAvailability :" + mAntenna + " AudioAvailability :" + mAudio);
                if (mHandler != null) {
                    mHandler.postDelayed(this, SxmConstants.SIGNAL_TIMER_TEN_SEC);
                }
            }
        };
        mHandler.post(mRunnable);
    }

    /**
     * @brief This method is used to cancel the timer.
     */
    public void cancelTimer() {
        if (mTuneTimer != null) {
            mTuneTimer.cancel();
            mIsTimerRunning = false;
            mLogUtility.info(SiriusServiceLogIds.SXM_TUNE_TIMER_STATUS,
                    "Timer cancelled");
        } else {
            mLogUtility.info(SiriusServiceLogIds.SXM_TUNE_TIMER_STATUS,
                    "Timer is not running");
        }
    }

    /**
     * @brief This method is used to cancel the timer.
     */
    public void cancelTenSecTimer() {
        if (mHandler != null) {
            mHandler.removeCallbacks(mRunnable);
            mHandler.removeCallbacksAndMessages(null);
            mHandler = null;
            mRunnable = null;
        }
    }

    /**
     * @brief This method is used to update the cloud preset.
     */
    public void updateCloudPreset() {
        mPreset.updateCloudPreset();
    }
}