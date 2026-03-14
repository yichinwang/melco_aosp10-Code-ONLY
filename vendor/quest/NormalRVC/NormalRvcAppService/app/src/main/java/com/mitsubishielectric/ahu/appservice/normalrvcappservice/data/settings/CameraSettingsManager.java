/**
 * @file        CameraSettingsManager.java
 * @brief       This class will handle all settings related tasks.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Zubair KK
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.settings;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.DEFAULT_INDEX_ONE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_CHMSL_GUIDELINE_SETTING;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_DELAY_SETTING;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_DYNAMIC_CHMSL_CENTERLINE_SETTING;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_FFC_GUIDELINE_SETTING;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_GUIDELINE_SETTING;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_STATIC_GUIDELINE_SETTING;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_SVC_DELAY_SETTING;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_SVC_GUIDELINE_SETTING;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_SWING_DOOR_SETTING;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_TRAILER_SETTINGS_CONNECTION_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_TRAILER_SETTINGS_DATA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IAidlNotificationConstants.NOTIFY_TRAILER_SETTINGS_PROGRAM_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.CVADAS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.FORWARD_FACING_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.REAR_VIEW_CAMERA_ANALOG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.REAR_VIEW_CAMERA_DIGITAL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.SURROUND_VIEW_CAMERA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.TRSC_CVPM;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.ICameraTypes.TRSC_RVCM;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.INVALID_VEHICLE_SETTINGS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.D2;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DJ;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.PROMASTER;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.RU;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.IVehicleLineConfiguration.WL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_SETTINGS_MGR_GETSETTINGS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_BROADCAST_COUNT;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_BROADCAST_COUNT_MSG_WHAT;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_BROADCAST_COUNT_SVC;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_CAMERA_DAEMON_INTERFACE_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_CAMERA_GET_SWING_DOOR_STATUS_DAEMON_INTERFACE_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_CAMERA_SET_SWING_DOOR_STATUS_DAEMON_INTERFACE_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_CAM_SET_INIT;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_DELAY_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_DYNAMIC_CHMSL_CENTERLINE_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_FFC_GUIDELINE_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_GUIDELINE_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_STATIC_GUIDELINE_SETTING_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_SURROUND_DELAY_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_SURROUND_GUIDELINE_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_SVC_DELAY_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_SVC_GUIDELINE_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_SWING_DOOR_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_SWING_DOOR_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_TRAILER_CONNECTION_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_GET_VIRTUAL_WALL_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_HANDLE_MESSAGE_NOT_RECOGNISED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_ILLEGAL_STATE_EXCEPTION;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_IPCINTERFACEMGR_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_MNORMAL_RVC_SERVICE_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_NOTIFY_GUIDELINE_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_NOTIFY_STATIC_GUIDELINE_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_NRML_RVC_GET_OPT_MGR_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_NRML_RVC_GET_TRLR_MGR_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_ON_SETTING_SET_SETTING;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_ON_SETTING_SET_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_ON_TRAILER_CONNECTION_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_ON_TRAILER_CONNECTION_STATUS_FROM_NCD;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_ON_TRAILER_CONNECTION_STATUS_TO_VF;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_ON_TRAILER_PROGRAM_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_ON_TRAILER_PROGRAM_STATUS_TO_VF;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_ON_TRAILER_SETTINGS_CHANGED;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_ON_TRAILER_SETTINGS_CHANGED_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_ON_TRAILER_SETTINGS_DATA_TO_NCD;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_ON_TRAILER_SETTINGS_DATA_TO_VF;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_CHMSL_GUIDELINE_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_DELAY_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_DYNAMIC_CHMSL_CENTERLINE_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_FRONT_GUIDELINE_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_GUIDELINE_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_GUIDELINE_STATUS_CAMERA_ANALOG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_STATIC_GUIDELINE_SETTING_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_SURROUND_DELAY_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_SURROUND_GUIDELINE_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_SVC_DELAY_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_SVC_GUIDELINE_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_SWING_DOOR_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_TRAILER_SETTINGS_CHANGED_NULL;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_TRAILER_SETTINGS_DATA;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_SET_VITUAL_WALL_STATUS;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.NORMAL_RVC_APP_SERVICE_TRAILER_SETTINGS_DATA;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.CHMSL_GUIDELINE;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.DELAY_SETTING;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.DYNAMIC_CHMSL_CENTERLINE;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.FRONT_GUIDELINE_SETTING;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.GUIDELINE_SETTING;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.STATIC_GUIDELINE_SETTING;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.SVC_DELAY_SETTING;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.SVC_GUIDELINE_SETTING;
import static com.mitsubishielectric.ahu.normalrvc.ISettingManager.VIRTUAL_WALL_SETTING;

import android.os.Handler;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.ipc.IpcInterfaceManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraSettingsNotificationAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ICameraSvcSettingsNotificationAidl;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.normalrvc.ICameraOptionsManager;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;
import com.mitsubishielectric.ahu.normalrvc.ISettingManager;
import com.mitsubishielectric.ahu.normalrvc.ISettingsListener;
import com.mitsubishielectric.ahu.normalrvc.ITrailerSettingsListener;
import com.mitsubishielectric.ahu.normalrvc.ITrailerSettingsManager;
import com.mitsubishielectric.ahu.normalrvc.ITrailerSettingsStatusListener;
import com.mitsubishielectric.ahu.normalrvc.TrailerSettings;

import java.lang.ref.WeakReference;
import java.util.Arrays;

/**
 * @brief This class will handle all settings related tasks.
 */
public class CameraSettingsManager {

    /**
     * Static variable to store zero value.
     */
    private static final int VALUE_ZERO = 0;
    /**
     * Static variable to store one value.
     */
    private static final int VALUE_ONE = 1;

    /**
     * Static variable to store integer value 2.
     */
    private static final int VALUE_TWO = 2;

    /**
     * Static variable to store integer value 3.
     */
    private static final int VALUE_THREE = 3;

    /**
     * Static variable to store integer value 4.
     */
    private static final int VALUE_FOUR = 4;

    /**
     * Static variable to store integer value 5.
     */
    private static final int VALUE_FIVE = 5;
    /**
     * Member variable to store {@link NormalRvcAppServiceManager} object.
     */
    private final NormalRvcAppServiceManager mNormalRvcAppServiceManager
            = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
    /**
     * Member variable to store {@link INormalRVCService} object.
     */
    private INormalRVCService mNormalRvcService;
    /**
     *  Member variable to store {@link ICameraOptionsManager} object
     */
    private ICameraOptionsManager mNcdCameraOptionsManager = null;
    /**
     * Member variable for keeping settings callback listeners
     */
    private final RemoteCallbackList<ICameraSettingsNotificationAidl>
            mCameraSettingsNotificationCallbackList = new RemoteCallbackList<>();
    /**
     * Member variable for keeping svc settings callback listeners
     */
    private final RemoteCallbackList<ICameraSvcSettingsNotificationAidl>
            mCameraSvcSettingsNotificationCallbackList = new RemoteCallbackList<>();
    /**
     * Member variable to store handler object
     */
    private NotificationHandler mNotificationHandler = new NotificationHandler(this);
    /**
     * Logger instance for logging logdog
     */
    private LogUtility mLogUtility;
    /**
     * Member variable to store Ipc interface manager object
     */
    private IpcInterfaceManager mIpcInterfaceManager;
    /**
     * @brief Member variable to store {@link ISettingsListener} object
     */
    private ISettingsListener mSettingsListener = new SettingsListenerStub();
    /**
     * @brief Member variable to get vehicle model
     */
    private int mVehicleModel = NormalRvcAppServiceConstants.INVALID_VEHICLE_CONFIGURATION;
    /**
     * Member variable to get vehicle model year
     */
    private int mVehicleModelYear = NormalRvcAppServiceConstants.INVALID_VEHICLE_MODEL_YEAR;
    /**
     * Member variable to get pnet vehicle line configuration
     */
    private int mPnetVehicleModel = NormalRvcAppServiceConstants.INVALID_VEHICLE_CONFIGURATION;
    /**
     * Member variable to store vehicle model is supported or not
     */
    private boolean mIsVehicleModelSupported = false;
    /**
     *  Member variable to store {@link ITrailerSettingsListener} object
     */
    private ITrailerSettingsListener mTrailerSettingsListener = new TrailerSettingsListener();

    /**
     *  Member variable to store {@link ITrailerSettingsStatusListener} object
     */
    private ITrailerSettingsStatusListener mTrailerSettingsStatusListener = new TrailerSettingsStatusListener();

    /**
     *  Member variable to store {@link ITrailerSettingsManager} object
     */
    private ITrailerSettingsManager mTrailerSettingsManager = null;

    /**
     *  Member variable to store {@link TrailerSettings} object
     */
    private TrailerSettings mTrailerSettings = new TrailerSettings();

    /**
     *  Member variable to store trailer settings parameters unit
     */
    private int mTrailerSettingsUnit = VALUE_ZERO;

    /**
     * Member variable to get camera type
     */
    private int mCameraType;

    /**
     * @brief Method to init settings.
     */
    public void init() {
        TraceLog.log(Log.INFO, TAG, "CameraSettingsManager init");
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
        mIpcInterfaceManager = IpcInterfaceManager.getInstance();
        mNormalRvcService = mNormalRvcAppServiceManager.getNormalRvcService();
        mNcdCameraOptionsManager = mNormalRvcAppServiceManager.getNcdCameraOptionsManager();
        mVehicleModel = mNormalRvcAppServiceManager.getVehicleModel();
        mIsVehicleModelSupported = mNormalRvcAppServiceManager.isVehicleModelSupported();
        mVehicleModelYear = mNormalRvcAppServiceManager.getVehicleModelYear();
        mPnetVehicleModel = mNormalRvcAppServiceManager.getPnetVehicleModel();
        mCameraType = mNormalRvcAppServiceManager.getCameraType();
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_CAM_SET_INIT,
                new Integer[]{mVehicleModel, mPnetVehicleModel, mCameraType});
        if (mNormalRvcService != null) {
            try {
                mNormalRvcService.addSettingsListener(mSettingsListener);
            } catch (RemoteException e) {
                TraceLog.exceptionLog("RemoteException", e);
                mLogUtility.warn(
                        NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
            }
        }
    }

    /**
     * @brief Api to register async connection
     * @param cameraSettingsNotificationAidl : ICameraSettingsNotificationAidl object
     */
    public void registerSettingsAsyncConnection(
            ICameraSettingsNotificationAidl cameraSettingsNotificationAidl) {
        TraceLog.entryLog();
        mCameraSettingsNotificationCallbackList.register(cameraSettingsNotificationAidl);
        TraceLog.exitLog();
    }

    /**
     * @brief Api to unregister async connection
     * @param cameraSettingsNotificationAidl : ICameraSettingsNotificationAidl object
     */
    public void unregisterSettingsAsyncConnection(
            ICameraSettingsNotificationAidl cameraSettingsNotificationAidl) {
        TraceLog.entryLog();
        mCameraSettingsNotificationCallbackList.unregister(cameraSettingsNotificationAidl);
        TraceLog.exitLog();
    }

    /**
     * @brief Api to register async connection
     * @param cameraSvcSettingsNotificationAidl : ICameraSvcSettingsNotificationAidl object
     */
    public void registerSvcSettingsAsyncConnection(
            ICameraSvcSettingsNotificationAidl cameraSvcSettingsNotificationAidl) {
        TraceLog.entryLog();
        mCameraSvcSettingsNotificationCallbackList.register(cameraSvcSettingsNotificationAidl);
        TraceLog.exitLog();
    }

    /**
     * @brief Api to unregister async connection
     * @param cameraSvcSettingsNotificationAidl : ICameraSvcSettingsNotificationAidl object
     */
    public void unregisterSvcSettingsAsyncConnection(
            ICameraSvcSettingsNotificationAidl cameraSvcSettingsNotificationAidl) {
        TraceLog.entryLog();
        mCameraSvcSettingsNotificationCallbackList.unregister(cameraSvcSettingsNotificationAidl);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get delay status
     * @return boolean: delay status
     */
    public boolean getDelayStatus() {
        boolean delaySetting = false;
        try {
            if (mNormalRvcService != null) {
                delaySetting = mNormalRvcService.getSettingManager().getSetting(DELAY_SETTING);
                TraceLog.log(Log.INFO, TAG, "getDelayStatus" + delaySetting);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_DELAY_STATUS, delaySetting);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getDelayStatus", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        return delaySetting;
    }

    /**
     * @brief Method to set delay status
     * @param status : delay status
     */
    public void setDelayStatus(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "EnteringDelayStatus");
        int iStatus = status ? 1 : 0;
        if (mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.D2
                || mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.DJ
                || mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT
                || mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.DS
                || mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.RU) {
            setDelayStatusToDaemon(status);
            TraceLog.log(Log.INFO, TAG, "setDelayStatus to Daemon" + iStatus
                    + "for mPnetVehicleModel: " + mPnetVehicleModel);
        } else if (mCameraType != SURROUND_VIEW_CAMERA) {
            if ((mCameraType == REAR_VIEW_CAMERA_DIGITAL
                    || mCameraType == TRSC_RVCM || mCameraType == CVADAS) && mIsVehicleModelSupported) {
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_DELAY_STATUS,
                        new Integer[]{iStatus, mCameraType});
                TraceLog.log(Log.INFO, TAG, "setDelayStatus sets to IPC" + iStatus
                        + "for VehicleModel: " + mVehicleModel + ", mCameraType:" + mCameraType);
                setDelayStatusToIpc(status);
            } else {
                setDelayStatusToDaemon(status);
                if (mVehicleModel != NormalRvcAppServiceConstants.IVehicleLineConfiguration.BEV
                        && mVehicleModel != NormalRvcAppServiceConstants.IVehicleLineConfiguration.TORO
                        && mVehicleModel != NormalRvcAppServiceConstants.IVehicleLineConfiguration.DUCATO
                        && mVehicleModel != NormalRvcAppServiceConstants.IVehicleLineConfiguration.PROMASTER
                        && mVehicleModel != NormalRvcAppServiceConstants.IVehicleLineConfiguration.JUNIORJEEP
                        && mVehicleModel != NormalRvcAppServiceConstants.IVehicleLineConfiguration.TIPO) {
                    if (mVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.RENEGADE
                            && mCameraType == REAR_VIEW_CAMERA_ANALOG) {
                        TraceLog.log(Log.INFO, TAG, "Delay settings value not set to IPC");
                    } else {
                        if (mIpcInterfaceManager != null) {
                            mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY, iStatus);
                            TraceLog.log(Log.INFO, TAG, "setDelayStatus to IPC" + iStatus);
                        } else {
                            ipcInterfaceManagerNullLog();
                        }
                    }
                }
                TraceLog.exitLog();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Delay status not handled");
        }
    }

    /**
     * @brief Method to set delay status to daemon.
     * @param status : delay status
     */
    public void setDelayStatusToDaemon(boolean status) {
        TraceLog.entryLog();
        if (mCameraType != SURROUND_VIEW_CAMERA) {
            try {
                if (mNormalRvcService != null) {
                    mNormalRvcService.getSettingManager().setSetting(DELAY_SETTING, status);
                    mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_DELAY_STATUS, status);
                    TraceLog.log(Log.INFO, TAG, "setDelayStatus to Daemon" + status);
                } else {
                    interfaceNullLog();
                    mLogUtility.info(NORMAL_RVC_APP_SERVICE_CAMERA_DAEMON_INTERFACE_NULL);
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setDelayStatus", e);
                mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get guideline status
     * @return boolean: delay status
     */
    public boolean getGuidelineStatus() {
        boolean guidelineSetting = false;
        try {
            if (mNormalRvcService != null) {
                guidelineSetting = mNormalRvcService.getSettingManager().getSetting(GUIDELINE_SETTING);
                TraceLog.log(Log.INFO, TAG, "getGuidelineStatus from NCD" + guidelineSetting);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_GUIDELINE_STATUS, guidelineSetting);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getGuidelineStatus", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        return guidelineSetting;
    }

    /**
     * @brief Method to set guideline status to daemon.
     * @param status : guideline status
     */
    public void setGuidelineStatusToDaemon(boolean status)  {
        TraceLog.entryLog();
        try {
            if (mCameraType != SURROUND_VIEW_CAMERA) {
                if (mNormalRvcService != null) {
                    mNormalRvcService.getSettingManager().setSetting(GUIDELINE_SETTING, status);
                    TraceLog.log(Log.INFO, TAG, "Set Guideline status to Daemon");
                }
            }
            TraceLog.exitLog();
        } catch (RemoteException e) {
            TraceLog.exceptionLog("setGuideline status to daemon", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
    }

    /**
     * @brief Method to set guideline status
     * @param status : delay status
     */
    public void setGuidelineStatus(boolean status) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "EnteringSetGuidelineStatus");
        if (mCameraType != SURROUND_VIEW_CAMERA) {
            int iStatus = status ? 1 : 0;
            mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_GUIDELINE_STATUS, status);
            if (mVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.BEV
                    || mVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.JUNIORJEEP
                    || mVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.PROMASTER
                    || mVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.DUCATO) {
                setGuidelineStatusToDaemon(status);
            } else if (mPnetVehicleModel == DS || mPnetVehicleModel == DT || mPnetVehicleModel == DJ
                    || mPnetVehicleModel == D2 || mPnetVehicleModel == RU) {
                if (mPnetVehicleModel != RU) {
                    if (mNormalRvcAppServiceManager.getFeatureSetServiceManager()
                            .isFeatureAvailable(
                                    FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_STATIC_GUIDELINES.getFeatureId())) {
                        boolean staticGuidelineSetting = getStaticGuidelineStatus();
                        if (status && staticGuidelineSetting) {
                            setStaticGuidelineStatusToDemon(false);
                            mNotificationHandler.sendMessage(
                                    mNotificationHandler.obtainMessage(NOTIFY_STATIC_GUIDELINE_SETTING, false));
                        }
                    } else {
                        // CACDF-108587
                        setStaticGuidelineStatusToDemon(false);
                    }
                }
                setGuidelineStatusToDaemon(status);
            } else if ((mCameraType == REAR_VIEW_CAMERA_ANALOG)
                    && (mVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.TORO
                    || mVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.TIPO
                    || mVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.RENEGADE)) {
                if (mIpcInterfaceManager != null) {
                    mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID, iStatus);
                    TraceLog.log(Log.INFO, TAG, "setGuidelineStatus to IPC" + iStatus);
                    mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_GUIDELINE_STATUS_CAMERA_ANALOG, status);
                } else {
                    ipcInterfaceManagerNullLog();
                }
            } else if ((mCameraType == REAR_VIEW_CAMERA_DIGITAL
                    || mCameraType == TRSC_RVCM || mCameraType == CVADAS) && mIsVehicleModelSupported) {
                if (mNormalRvcAppServiceManager.getFeatureSetServiceManager()
                        .isFeatureAvailable(
                                FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_STATIC_GUIDELINES.getFeatureId())) {
                    boolean staticGuidelineSetting = getStaticGuidelineStatus();
                    if (status && staticGuidelineSetting) {
                        setStaticGuidelineStatusToIpc(false);
                        TraceLog.log(Log.INFO, TAG, "set staticGuidelineStatus as false to IPC Manager");
                        mNotificationHandler.sendMessage(
                                mNotificationHandler.obtainMessage(NOTIFY_STATIC_GUIDELINE_SETTING, false));
                        TraceLog.log(Log.INFO, TAG, "set staticGuidelineStatus as false to system settings hmi");
                    }
                }
                setGuidelineStatusToIpc(status);
                TraceLog.log(Log.INFO, TAG, "setGuidelineStatus to IPC Manager" + iStatus);

            } else {
                setGuidelineStatusToDaemon(status);
                if (mIpcInterfaceManager != null) {
                    mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID, iStatus);
                    TraceLog.log(Log.INFO, TAG, "setGuidelineStatus to IPC" + iStatus);
                } else {
                    ipcInterfaceManagerNullLog();
                }
            }
            printGuidelineStatus(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set guideline status to system setting hmi
     * @param status : guideline status
     */
    public void setGuidelineStatusToSystemSettingHmi(boolean status) {
        TraceLog.entryLog();
        mNotificationHandler.sendMessage(
                mNotificationHandler.obtainMessage(NOTIFY_GUIDELINE_SETTING, status));
        TraceLog.log(Log.INFO, TAG, "Guideline status send to System setting hmi");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set static guideline status to system setting hmi
     * @param status : guideline status
     */
    public void setStaticGuidelineStatusToSystemSettingHmi(boolean status) {
        TraceLog.entryLog();
        mNotificationHandler.sendMessage(
                mNotificationHandler.obtainMessage(NOTIFY_STATIC_GUIDELINE_SETTING, status));
        TraceLog.log(Log.INFO, TAG, "Static Guideline status send to System setting hmi");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set delay status to system setting hmi
     * @param status : delay status
     */
    public void setDelayStatusToSystemSettingHmi(boolean status) {
        TraceLog.entryLog();
        mNotificationHandler.sendMessage(
                mNotificationHandler.obtainMessage(NOTIFY_DELAY_SETTING, status));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set guideline status to IPC
     * @param status : guideline status
     */
    public void setGuidelineStatusToIpc(boolean status) {
        TraceLog.entryLog();
        int iStatus = status ? 1 : 0;
        if (mIpcInterfaceManager != null) {
            mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID, iStatus);
            TraceLog.log(Log.INFO, TAG, "setGuidelineStatus to IPC" + iStatus);
        } else {
            ipcInterfaceManagerNullLog();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set static guideline status to IPC
     * @param status : static guideline status
     */
    public void setStaticGuidelineStatusToIpc(boolean status) {
        TraceLog.entryLog();
        int iStatus = status ? 1 : 0;
        if (mIpcInterfaceManager != null) {
            mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.STATIC_GRID, iStatus);
            TraceLog.log(Log.INFO, TAG, "setStaticGuidelineStatus to IPC" + iStatus);
        } else {
            ipcInterfaceManagerNullLog();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set delay status to IPC
     * @param status : delay status
     */
    public void setDelayStatusToIpc(boolean status) {
        TraceLog.entryLog();
        int iStatus = status ? 1 : 0;
        if (mIpcInterfaceManager != null) {
            mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY, iStatus);
            TraceLog.log(Log.INFO, TAG, "setDelayStatus to IPC" + iStatus);
        } else {
            ipcInterfaceManagerNullLog();
        }
        TraceLog.exitLog();
    }

    private void traceLogGuidelineStatusException(RemoteException e) {
        TraceLog.exceptionLog("setGuidelineStatus Exception", e);
    }

    /**
     * @brief Method to notify guideline status
     * @param status : delay status
     */
    public void notifyGuidelineStatus(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_NOTIFY_GUIDELINE_STATUS, status);
        if (mNormalRvcService != null) {
            try {
                mNormalRvcService.getSettingManager().setSetting(GUIDELINE_SETTING, status);
                TraceLog.log(Log.INFO, TAG, "send guideline status to Daemon ");
            } catch (RemoteException e) {
                traceLogGuidelineStatusException(e);
                mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
            }
        }
        printGuidelineStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify guideline status
     * @param status : guideline status
     */
    public void notifyStaticGuidelineStatus(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_NOTIFY_STATIC_GUIDELINE_STATUS, status);
        if (mNormalRvcService != null) {
            try {
                mNormalRvcService.getSettingManager().setSetting(STATIC_GUIDELINE_SETTING, status);
                TraceLog.log(Log.INFO, TAG, "static guideline status to Daemon after getting initial update from IPC");
            } catch (RemoteException e) {
                traceLogGuidelineStatusException(e);
                mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
            }
        }
        printGuidelineStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get static guideline status
     * @return boolean : static guideline status
     */
    public boolean getStaticGuidelineStatus() {
        TraceLog.entryLog();
        boolean staticGuidelineSetting = false;
        try {
            if (mNormalRvcService != null) {
                staticGuidelineSetting = mNormalRvcService.getSettingManager().getSetting(STATIC_GUIDELINE_SETTING);
                TraceLog.log(Log.INFO, TAG, "getStaticGuidelineStatus from NCD " + staticGuidelineSetting);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_STATIC_GUIDELINE_SETTING_STATUS, staticGuidelineSetting);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getStaticGuidelineStatus", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
        return staticGuidelineSetting;
    }

    /**
     * @brief Method to set static guideline status
     * @param status : static guideline status
     */
    public void setStaticGuidelineStatus(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_STATIC_GUIDELINE_SETTING_STATUS, status);
        if (mPnetVehicleModel == DT || mPnetVehicleModel == DJ || mPnetVehicleModel == DS
                || mPnetVehicleModel == D2) {
            if (mNormalRvcAppServiceManager.getFeatureSetServiceManager().isFeatureAvailable(
                    FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DYNAMIC_GUIDELINES.getFeatureId())) {
                boolean guidelineSetting = getGuidelineStatus();
                if (status && guidelineSetting) {
                    setGuidelineStatusToDaemon(false);
                    mNotificationHandler.sendMessage(
                            mNotificationHandler.obtainMessage(NOTIFY_GUIDELINE_SETTING, false));
                }
            } else {
                setGuidelineStatusToDaemon(false);
            }
            setStaticGuidelineStatusToDemon(status);
        } else if ((mCameraType == REAR_VIEW_CAMERA_DIGITAL
                || mCameraType == TRSC_RVCM) && mIsVehicleModelSupported) {
            if (mNormalRvcAppServiceManager.getFeatureSetServiceManager()
                    .isFeatureAvailable(
                            FeatureSet.FEATURE_CAMERA_BACKUP_CAMERA_DYNAMIC_GUIDELINES.getFeatureId())) {
                boolean guidelineSetting = getGuidelineStatus();
                if (status && guidelineSetting) {
                    setGuidelineStatusToIpc(false);
                    TraceLog.log(Log.INFO, TAG, "set GuidelineStatus as false to IPC Manager");
                    mNotificationHandler.sendMessage(
                            mNotificationHandler.obtainMessage(NOTIFY_GUIDELINE_SETTING, false));
                    TraceLog.log(Log.INFO, TAG, "set GuidelineStatus as false to System settings hmi");
                }
            }
            setStaticGuidelineStatusToIpc(status);
            TraceLog.log(Log.INFO, TAG, "set Static GuidelineStatus to IPC Manager");
        } else {
            TraceLog.log(Log.INFO, TAG, "setStaticGuidelineStatus: No conditions satisfied");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set static guideline status to demon
     * @param status static guideline status
     */
    public void setStaticGuidelineStatusToDemon(boolean status) {
        TraceLog.entryLog();
        try {
            if (mCameraType != SURROUND_VIEW_CAMERA) {
                if (mNormalRvcService != null) {
                    mNormalRvcService.getSettingManager().setSetting(STATIC_GUIDELINE_SETTING, status);
                    TraceLog.log(Log.INFO, TAG, "Set Static Guideline status to Daemon");
                    TraceLog.log(Log.WARN, TAG, "Set Static Guideline status to Daemon");
                    mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_STATIC_GUIDELINE_SETTING_STATUS, status);
                }
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("set Static Guideline status to daemon", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Api to get surround view delay status
     * @return boolean : surround view delay status
     */
    public boolean getSurroundViewDelayStatus() throws RemoteException {
        TraceLog.entryLog();
        boolean surroundViewDelaySetting = false;
        try {
            if (mNormalRvcService != null) {
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_SURROUND_DELAY_STATUS);
                surroundViewDelaySetting = mNormalRvcService.getSettingManager().getSetting(SVC_DELAY_SETTING);
                TraceLog.log(Log.INFO, TAG, "getSVCDelaySetting " + surroundViewDelaySetting);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_SVC_DELAY_STATUS, surroundViewDelaySetting);
            } else {
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_MNORMAL_RVC_SERVICE_NULL);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSurroundViewDelayStatus", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
        return surroundViewDelaySetting;
    }

    /**
     * @brief Api to set surround view delay status
     * @param status : surround view delay status
     */
    public void setSurroundViewDelayStatus(boolean status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_SURROUND_DELAY_STATUS,
                "cameraType:" + mCameraType + "status:" + status);
        if (mCameraType == SURROUND_VIEW_CAMERA || mCameraType == TRSC_CVPM) {
            int iStatus = status ? 1 : 0;
            if (mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.DJ
                    || mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT
                    || mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.D2
                    || mVehicleModel == PROMASTER) {
                setSurroundViewDelayStatusToDaemon(status);
                TraceLog.log(Log.INFO, TAG, "No need to setSVCDelayStatus to IPC" + iStatus
                        + " mPnetVehicleModel:" + mPnetVehicleModel);
            } else {
                setSurroundViewDelayStatusToDaemon(status);
                if (mIpcInterfaceManager != null) {
                    mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.SVC_DELAY, iStatus);
                    TraceLog.log(Log.INFO, TAG, "setSVCDelayStatus to IPC" + iStatus);
                } else {
                    ipcInterfaceManagerNullLog();
                }
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_SVC_DELAY_STATUS, status);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "setSurroundViewDelayStatus invalid camera type");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Api to set surround view delay status to daemon
     * @param status : surround view delay status
     */
    public void setSurroundViewDelayStatusToDaemon(boolean status) {
        TraceLog.entryLog();
        if (mCameraType == SURROUND_VIEW_CAMERA || mCameraType == TRSC_CVPM) {
            try {
                if (mNormalRvcService != null) {
                    mNormalRvcService.getSettingManager().setSetting(SVC_DELAY_SETTING, status);
                    mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_SVC_DELAY_STATUS, status);
                    TraceLog.log(Log.INFO, TAG, "setSurroundViewDelayStatus" + status);
                } else {
                    interfaceNullLog();
                    mLogUtility.info(NORMAL_RVC_APP_SERVICE_CAMERA_DAEMON_INTERFACE_NULL);
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setSurroundViewDelayStatus", e);
                mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "setSurroundViewDelayStatusToDaemon not handled" + status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Api to get surround view guideline status
     * @return boolean : surround view guideline status
     */
    public boolean getSurroundViewGuidelineStatus() throws RemoteException {
        TraceLog.entryLog();
        boolean surroundViewGuidelineSetting = false;
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_SURROUND_GUIDELINE_STATUS);
        try {
            if (mNormalRvcService != null) {
                surroundViewGuidelineSetting = mNormalRvcService.getSettingManager().getSetting(SVC_GUIDELINE_SETTING);
                TraceLog.log(Log.INFO, TAG, "getSVCGuidelineStatus " + surroundViewGuidelineSetting);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_SVC_GUIDELINE_STATUS, surroundViewGuidelineSetting);
            } else {
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_MNORMAL_RVC_SERVICE_NULL);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSurroundViewGuidelineStatus", e);
            mLogUtility.warn(
                    NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        if (mCameraType == SURROUND_VIEW_CAMERA && mVehicleModel == PROMASTER) {
            mNormalRvcAppServiceManager.setSvcGuidelineStatus(surroundViewGuidelineSetting);
        }
        TraceLog.exitLog();
        return surroundViewGuidelineSetting;
    }

    /**
     * @brief Api to set surround view guideline status
     * @param status : surround view guideline status
     */
    public void setSurroundViewGuidelineStatus(boolean status) throws RemoteException {
        TraceLog.entryLog();
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_SURROUND_GUIDELINE_STATUS,
                "cameraType:" + mCameraType + "status:" + status);
        if (mCameraType == SURROUND_VIEW_CAMERA || mCameraType == TRSC_CVPM) {
            int iStatus = status ? 1 : 0;
            if (mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.DJ
                    || mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT
                    || mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.D2) {
                setSurroundViewGuidelineStatusToDaemon(status);
                TraceLog.log(Log.INFO, TAG, "No need to setSVCGuidelineStatus to IPC" + iStatus
                        + " mPnetVehicleModel:" + mPnetVehicleModel);
            } else {
                setSurroundViewGuidelineStatusToDaemon(status);
                if (mIpcInterfaceManager != null) {
                    mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.SVC_GUIDELINES, iStatus);
                    TraceLog.log(Log.INFO, TAG, "setSVCGuidelineStatus to IPC" + iStatus);
                } else {
                    ipcInterfaceManagerNullLog();
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "setSurroundViewGuidelineStatus invalid camera type");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Api to set surround view guideline status to daemon
     * @param status : surround view guideline status
     */
    public void setSurroundViewGuidelineStatusToDaemon(boolean status) {
        TraceLog.entryLog();
        if (mCameraType == SURROUND_VIEW_CAMERA || mCameraType == TRSC_CVPM) {
            try {
                if (mNormalRvcService != null) {
                    mNormalRvcService.getSettingManager().setSetting(SVC_GUIDELINE_SETTING, status);
                    mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_SVC_GUIDELINE_STATUS, status);
                    TraceLog.log(Log.INFO, TAG, "setSurroundViewGuidelineStatus" + status);
                } else {
                    interfaceNullLog();
                    mLogUtility.info(NORMAL_RVC_APP_SERVICE_CAMERA_DAEMON_INTERFACE_NULL);
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setSurroundViewGuidelineStatus", e);
                mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "setSurroundViewGuidelineStatusToDaemon not handled" + status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Api to get virtual wall status
     * @return boolean : virtual wall status
     */
    public boolean getVirtualWallStatus() throws RemoteException {
        TraceLog.entryLog();
        boolean virtualWallSetting = false;
        try {
            if (mNormalRvcService != null) {
                virtualWallSetting = mNormalRvcService.getSettingManager().getSetting(VIRTUAL_WALL_SETTING);
                TraceLog.log(Log.INFO, TAG, "getVirtualWallStatus " + virtualWallSetting);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_VIRTUAL_WALL_STATUS, virtualWallSetting);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSurroundViewGuidelineStatus", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
        return virtualWallSetting;
    }

    /**
     * @brief Api to set virtual wall status
     * @param status : virtual wall status
     */
    public void setVirtualWallStatus(boolean status) throws RemoteException {
        TraceLog.entryLog();
        int iStatus = status ? 1 : 0;
        if ((mVehicleModel == WL)
                && (mCameraType == SURROUND_VIEW_CAMERA || mCameraType == FORWARD_FACING_CAMERA
                || mCameraType == REAR_VIEW_CAMERA_DIGITAL)) {
            if (mIpcInterfaceManager != null) {
                mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.VIRTUAL_WALL, iStatus);
                TraceLog.log(Log.INFO, TAG, "setVirtualWallStatus to IPC" + iStatus);
            } else {
                ipcInterfaceManagerNullLog();
            }
            setVirtualWallStatusToDaemon(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Api to set virtual wall status to daemon
     * @param status : virtual wall status
     */
    public void setVirtualWallStatusToDaemon(boolean status) {
        TraceLog.entryLog();
        if ((mVehicleModel == WL)
                && (mCameraType == SURROUND_VIEW_CAMERA || mCameraType == FORWARD_FACING_CAMERA
                || mCameraType == REAR_VIEW_CAMERA_DIGITAL)) {
            try {
                if (mNormalRvcService != null) {
                    mNormalRvcService.getSettingManager().setSetting(VIRTUAL_WALL_SETTING, status);
                    mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_VITUAL_WALL_STATUS, status);
                    TraceLog.log(Log.INFO, TAG, "setVirtualWallStatus" + status);
                } else {
                    interfaceNullLog();
                    mLogUtility.info(NORMAL_RVC_APP_SERVICE_CAMERA_DAEMON_INTERFACE_NULL);
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setVirtualWallStatus", e);
                mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Api to get front facing guideline status
     * @return boolean : front facing guideline status
     */
    public boolean getFrontFacingGuidelineStatus() {
        TraceLog.entryLog();
        boolean frontGuidelineSetting = false;
        try {
            if (mNormalRvcService != null) {
                frontGuidelineSetting = mNormalRvcService.getSettingManager().getSetting(FRONT_GUIDELINE_SETTING);
                TraceLog.log(Log.INFO, TAG, "getFFCGuidelineStatus " + frontGuidelineSetting);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_FFC_GUIDELINE_STATUS, frontGuidelineSetting);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getFrontFacingGuidelineStatus", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
        return frontGuidelineSetting;
    }

    /**
     * @brief Api to get swing door status
     * @return boolean : swing door status
     */
    public boolean getSwingDoorStatus() {
        TraceLog.entryLog();
        boolean swingDoorSetting = false;
        try {
            if (mNormalRvcService != null) {
                TraceLog.log(Log.INFO, TAG, "before getSwingDoorStatus : mNormalRvcService Not null ");
                swingDoorSetting = mNormalRvcService.getSettingManager()
                        .getSetting(ISettingManager.SWING_DOORS_SETTING);
                TraceLog.log(Log.INFO, TAG, "getSwingDoorStatus " + swingDoorSetting);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_SWING_DOOR_STATUS, swingDoorSetting);
            } else {
                interfaceNullLog();
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_CAMERA_GET_SWING_DOOR_STATUS_DAEMON_INTERFACE_NULL);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSwingDoorStatus", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_GET_SWING_DOOR_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
        return swingDoorSetting;
    }

    /**
     * @brief Api to get trailer svc program status
     * @return boolean : trailer svc program status
     */
    public boolean getTrailerSvcSettingsProgramStatus() throws RemoteException {
        TraceLog.entryLog();
        boolean programStatus = mNormalRvcAppServiceManager.getTrailerSettingsProgramStatus();
        TraceLog.log(Log.INFO, TAG, "getTrailerSvcSettingsProgramStatus " + programStatus);
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_ON_TRAILER_PROGRAM_STATUS_TO_VF, programStatus);
        TraceLog.exitLog();
        return programStatus;
    }

    /**
     * @brief Api to get trailer svc connection status
     * @return boolean : trailer svc connection status
     */
    public boolean getTrailerSvcConnectionStatus() throws RemoteException {
        TraceLog.entryLog();
        boolean connectionStatus = mNormalRvcAppServiceManager.getTrailerSvcConnectionStatus();
        TraceLog.log(Log.INFO, TAG, "getTrailerSvcConnectionStatus " + connectionStatus);
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_ON_TRAILER_CONNECTION_STATUS_TO_VF, connectionStatus);
        TraceLog.exitLog();
        return connectionStatus;
    }

    /**
     * @brief Api to get trailer svc settings values
     * @return int[] : trailer settings data
     */
    public int[] getTrailerSettingsValues() throws RemoteException {
        TraceLog.entryLog();
        int[] trailerSettings = mNormalRvcAppServiceManager.getTrailerSettingsData();
        TraceLog.log(Log.INFO, TAG, "getTrailerSettingsValues: height"
                + trailerSettings[VALUE_ONE] + " : length: " + trailerSettings[VALUE_TWO]
                + " : type: " + trailerSettings[VALUE_THREE] + " : width: "
                + trailerSettings[VALUE_FOUR]);
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_ON_TRAILER_SETTINGS_DATA_TO_VF,
                new Integer[]{trailerSettings[VALUE_ONE], trailerSettings[VALUE_TWO],
                trailerSettings[VALUE_THREE], trailerSettings[VALUE_FOUR]});
        TraceLog.exitLog();
        return trailerSettings;
    }

    /**
     * @brief Api to set front facing guideline status
     * @param status : front facing guideline status
     */
    public void setFrontFacingGuidelineStatus(boolean status) throws RemoteException {
        TraceLog.entryLog();
        int iStatus = status ? 1 : 0;
        if ((mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.DJ
                || mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.DT
                || mPnetVehicleModel == NormalRvcAppServiceConstants.IVehicleLineConfiguration.D2)
                && (mCameraType == SURROUND_VIEW_CAMERA || mCameraType == TRSC_CVPM)) {
            setFrontFacingGuidelineStatusToDaemon(status);
            TraceLog.log(Log.INFO, TAG, "No need to setFrontFacingGuidelineStatus to IPC" + iStatus
                    + " mPnetVehicleModel:" + mPnetVehicleModel);
        } else if ((mVehicleModel == WL)
                && (mCameraType == SURROUND_VIEW_CAMERA || mCameraType == FORWARD_FACING_CAMERA)) {
            setFrontFacingGuidelineStatusToDaemon(status);
            if (mIpcInterfaceManager != null) {
                mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES, iStatus);
                TraceLog.log(Log.INFO, TAG, "setFFCGuidelineStatus to IPC" + iStatus);
            } else {
                ipcInterfaceManagerNullLog();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Front facing guideline status not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Api to set swing door status
     * @param status : swing door status
     */
    public void setSwingDoorStatus(boolean status) throws RemoteException {
        TraceLog.entryLog();
        if (mVehicleModel == PROMASTER) {
            setSwingDoorStatusToDaemon(status);
            TraceLog.log(Log.INFO, TAG, "setSwingDoorStatus to Daemon" + status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Api to set front facing guideline status to daemon
     * @param status : front facing guideline status
     */
    public void setFrontFacingGuidelineStatusToDaemon(boolean status) {
        TraceLog.entryLog();
        if ((mVehicleModel == WL || mPnetVehicleModel == DJ || mPnetVehicleModel == DT || mPnetVehicleModel == D2)
                && (mCameraType == SURROUND_VIEW_CAMERA || mCameraType == FORWARD_FACING_CAMERA
                || mCameraType == TRSC_CVPM)) {
            try {
                if (mNormalRvcService != null) {
                    mNormalRvcService.getSettingManager().setSetting(FRONT_GUIDELINE_SETTING, status);
                    mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_FRONT_GUIDELINE_STATUS, status);
                    TraceLog.log(Log.INFO, TAG, "setFrontFacingGuidelineStatus" + status);
                } else {
                    interfaceNullLog();
                    mLogUtility.info(NORMAL_RVC_APP_SERVICE_CAMERA_DAEMON_INTERFACE_NULL);
                }
            } catch (RemoteException e) {
                TraceLog.exceptionLog("setFrontFacingGuidelineStatus", e);
                mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Api to set Swing door status to daemon
     * @param status : swing door status
     */
    public void setSwingDoorStatusToDaemon(boolean status) throws RemoteException {
        TraceLog.entryLog();
        try {
            if (mNormalRvcService != null) {
                TraceLog.log(Log.INFO, TAG, "before setSwingDoorStatus : mNormalRvcService Not null ");
                mNormalRvcService.getSettingManager().setSetting(ISettingManager.SWING_DOORS_SETTING, status);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_SWING_DOOR_STATUS, status);
                TraceLog.log(Log.INFO, TAG, "setSwingDoorStatus" + status);
            } else {
                interfaceNullLog();
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_CAMERA_SET_SWING_DOOR_STATUS_DAEMON_INTERFACE_NULL);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("setSwingDoorStatus", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get chmsl guideline status
     * @return boolean: chmsl guideline status
     */
    public boolean getChmslGuidelineStatus() {
        boolean chmslGuidelineSetting = false;
        // As per comment in CACDF-110880
        /*try {
            if (mNormalRvcService != null) {
                chmslGuidelineSetting = mNormalRvcService.getSettingManager().getSetting(CHMSL_GUIDELINE);
                TraceLog.log(Log.INFO, TAG, "getChmslGuidelineStatus" + chmslGuidelineSetting);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_CHMSL_GUIDELINE_STATUS, chmslGuidelineSetting);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getChmslGuidelineStatus", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }*/
        return chmslGuidelineSetting;
    }

    /**
     * @brief Method to set chmsl guideline status
     * @param status chmsl guideline status
     */
    public void setChmslGuidelineStatus(boolean status) {
        // As per comment in CACDF-110880
        /*TraceLog.entryLog();
        if (mPnetVehicleModel == DJ || mPnetVehicleModel == D2) {
            setChmslGuidelineStatusToDemon(status);
        }
        TraceLog.exitLog();*/
    }

    /**
     * @brief Method to set chmsl guideline status to demon
     * @param status chmsl guideline status
     */
    private void setChmslGuidelineStatusToDemon(boolean status) {
        TraceLog.entryLog();
        try {
            if (mNormalRvcService != null) {
                mNormalRvcService.getSettingManager().setSetting(CHMSL_GUIDELINE, status);
                TraceLog.log(Log.INFO, TAG, "setChmslGuidelineStatus " + status);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_CHMSL_GUIDELINE_STATUS, status);
            } else {
                interfaceNullLog();
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_CAMERA_DAEMON_INTERFACE_NULL);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("setChmslGuidelineStatus", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get dynamic chmsl centerline status
     * @return boolean: dynamic chmsl centerline status
     */
    public boolean getDynamicChmslCenterlineStatus() {
        boolean dynamicChmslCenterlineStatus = false;
        try {
            if (mNormalRvcService != null) {
                dynamicChmslCenterlineStatus = mNormalRvcService.getSettingManager()
                        .getSetting(DYNAMIC_CHMSL_CENTERLINE);
                TraceLog.log(Log.INFO, TAG, "getDynamicChmslCenterlineStatus" + dynamicChmslCenterlineStatus);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_DYNAMIC_CHMSL_CENTERLINE_STATUS,
                        dynamicChmslCenterlineStatus);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getDynamicChmslCenterlineStatus", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        return dynamicChmslCenterlineStatus;
    }

    /**
     * @brief Method to set dynamic chmsl centerline status
     * @param status dynamic chmsl centerline status
     */
    public void setDynamicChmslCenterlineStatus(boolean status) {
        TraceLog.entryLog();
        if ((mPnetVehicleModel == DJ || mPnetVehicleModel == D2)
                && (mCameraType == SURROUND_VIEW_CAMERA || mCameraType == TRSC_CVPM)) {
            setDynamicChmslCenterlineStatusToDemon(status);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set dynamic chmsl centerline status to demon
     * @param status dynamic chmsl centerline status
     */
    private void setDynamicChmslCenterlineStatusToDemon(boolean status) {
        TraceLog.entryLog();
        try {
            if (mNormalRvcService != null) {
                mNormalRvcService.getSettingManager().setSetting(DYNAMIC_CHMSL_CENTERLINE, status);
                TraceLog.log(Log.INFO, TAG, "setDynamicCenterlineStatus " + status);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_DYNAMIC_CHMSL_CENTERLINE_STATUS, status);
            } else {
                interfaceNullLog();
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_CAMERA_DAEMON_INTERFACE_NULL);
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("setDynamicChmslCenterlineStatus", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Api to get all settings value
     * @return int[] : settings values
     */
    public int[] getSettings() {
        TraceLog.entryLog();
        int delaySettings = INVALID_VEHICLE_SETTINGS;
        int guidelineSettings = INVALID_VEHICLE_SETTINGS;
        int surroundDelaySettings = INVALID_VEHICLE_SETTINGS;
        int surroundGuidelineSettings = INVALID_VEHICLE_SETTINGS;
        int virtualWallSettings = INVALID_VEHICLE_SETTINGS;
        int frontGuidelineSettings = INVALID_VEHICLE_SETTINGS;
        int swingDoorSettings = INVALID_VEHICLE_SETTINGS;
        try {
            if (mNormalRvcService != null) {
                delaySettings = (mNormalRvcService.getSettingManager().getSetting(DELAY_SETTING))
                        ? VALUE_ONE : VALUE_ZERO;
                guidelineSettings = (mNormalRvcService.getSettingManager().getSetting(GUIDELINE_SETTING))
                        ? VALUE_ONE : VALUE_ZERO;
                surroundDelaySettings = (mNormalRvcService.getSettingManager().getSetting(SVC_DELAY_SETTING))
                        ? VALUE_ONE : VALUE_ZERO;
                surroundGuidelineSettings = (mNormalRvcService.getSettingManager().getSetting(SVC_GUIDELINE_SETTING))
                        ? VALUE_ONE : VALUE_ZERO;
                virtualWallSettings = (mNormalRvcService.getSettingManager().getSetting(VIRTUAL_WALL_SETTING))
                        ? VALUE_ONE : VALUE_ZERO;
                frontGuidelineSettings = (mNormalRvcService.getSettingManager().getSetting(FRONT_GUIDELINE_SETTING))
                        ? VALUE_ONE : VALUE_ZERO;
                swingDoorSettings = (mNormalRvcService.getSettingManager()
                        .getSetting(ISettingManager.SWING_DOORS_SETTING))
                        ? VALUE_ONE : VALUE_ZERO;
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("getSettings", e);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        int[] cameraSettings = new int[]{
            delaySettings, guidelineSettings, surroundDelaySettings,
            surroundGuidelineSettings, virtualWallSettings,
            frontGuidelineSettings, swingDoorSettings};
        TraceLog.log(Log.INFO, TAG, "getSettings: " + cameraSettings);
        mLogUtility.warn(CAMERA_SETTINGS_MGR_GETSETTINGS, Arrays.toString(cameraSettings));
        TraceLog.exitLog();
        return cameraSettings;
    }

    /**
     * @brief Method to set trailer surround setting values
     * @param settingsData : Trailer Surround settings object
     */
    public void setTrailerSettings(int[] settingsData) {
        TraceLog.entryLog();
        if (settingsData != null) {
            mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_TRAILER_SETTINGS_DATA, Arrays.toString(settingsData));
            TraceLog.log(Log.INFO, TAG, "TrailerSettingsData from VF: " + Arrays.toString(settingsData));
            for (int i = DEFAULT_INDEX_ONE; i < settingsData.length; i++) {
                switch (i) {
                    case VALUE_ONE:
                        mTrailerSettings.setHeight(getTrailerSettingsDataFromVf(settingsData[i]));
                        break;
                    case VALUE_TWO:
                        mTrailerSettings.setLength(getTrailerSettingsDataFromVf(settingsData[i]));
                        break;
                    case VALUE_THREE:
                        mTrailerSettings.setType((byte) settingsData[i]);
                        break;
                    case VALUE_FOUR:
                        mTrailerSettings.setWidth(getTrailerSettingsDataFromVf(settingsData[i]));
                        break;
                    default:
                        TraceLog.log(Log.INFO, TAG, "value not handled");
                        break;
                }
            }

            if (mPnetVehicleModel == DJ || mPnetVehicleModel == DT || mPnetVehicleModel == D2) {
                try {
                    if (mTrailerSettingsManager != null) {
                        TraceLog.log(Log.INFO, TAG, "TrailerSettingsDataSet: height"
                                + mTrailerSettings.getHeight() + " : length: " + mTrailerSettings.getLength()
                                + " : type: " + mTrailerSettings.getType() + " : width: "
                                + mTrailerSettings.getWidth());
                        mLogUtility.info(NORMAL_RVC_APP_SERVICE_ON_TRAILER_SETTINGS_DATA_TO_NCD, new Integer[]{
                            mTrailerSettings.getHeight(), mTrailerSettings.getLength(),
                            (int) mTrailerSettings.getType(), mTrailerSettings.getWidth()});
                        mTrailerSettingsManager.setTrailerSettings(mTrailerSettings);
                    } else {
                        mLogUtility.info(NORMAL_RVC_APP_SERVICE_NRML_RVC_GET_TRLR_MGR_NULL);
                    }
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("RemoteException", e);
                    mLogUtility.warn(
                            NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "setTrailerSettings pNet vehicle model is not matching");
            }
        } else {
            mLogUtility.info(NORMAL_RVC_APP_SERVICE_SET_TRAILER_SETTINGS_CHANGED_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add Trailer SVC event listeners
     */
    public void addTrailerSvcEventListeners() {
        TraceLog.entryLog();
        try {
            mPnetVehicleModel = mNormalRvcAppServiceManager.getPnetVehicleModel();
            mNcdCameraOptionsManager = mNormalRvcAppServiceManager.getNcdCameraOptionsManager();
            if (mPnetVehicleModel == DJ || mPnetVehicleModel == D2 || mPnetVehicleModel == DT) {
                if (mNormalRvcAppServiceManager.getFeatureSetServiceManager().getTrailerSvcAvailability()) {
                    if (mNcdCameraOptionsManager != null) {
                        mTrailerSettingsManager = mNcdCameraOptionsManager.getTrailerSettingsManager();
                        if (mTrailerSettingsManager != null) {
                            mTrailerSettingsManager.addTrailerSettingsListener(mTrailerSettingsListener);
                            mTrailerSettingsManager.addTrailerSettingsStatusListener(mTrailerSettingsStatusListener);
                            int trailerSvcConnectionStatus = mTrailerSettingsManager.getTrailerConnectedStatus();
                            mLogUtility.info(NORMAL_RVC_APP_SERVICE_GET_TRAILER_CONNECTION_STATUS,
                                    trailerSvcConnectionStatus);
                            boolean isTrailerSvcConnected = (trailerSvcConnectionStatus == CONST_ONE);
                            mNormalRvcAppServiceManager.setTrailerSvcConnectionStatus(isTrailerSvcConnected);
                            TraceLog.log(Log.INFO, TAG, "getTrailerConnectedStatus: " + trailerSvcConnectionStatus);
                            notifytrailerSvcConnectionStatus(trailerSvcConnectionStatus);
                            mNormalRvcAppServiceManager.updateTrailerSvcIconsStatus();
                        } else {
                            TraceLog.log(Log.INFO, TAG, "TrailerSettingsManager is null");
                            mLogUtility.info(NORMAL_RVC_APP_SERVICE_NRML_RVC_GET_TRLR_MGR_NULL);
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "CameraOptionsManager is null");
                        mLogUtility.info(NORMAL_RVC_APP_SERVICE_NRML_RVC_GET_OPT_MGR_NULL);
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "TrailerSvc not available");
                }
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("RemoteException", e);
            mLogUtility.warn(
                    NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove added event listeners
     */
    public void removeEventListeners() {
        TraceLog.entryLog();
        try {
            if (mPnetVehicleModel == DJ || mPnetVehicleModel == DT || mPnetVehicleModel == D2) {
                if (mNormalRvcAppServiceManager.getFeatureSetServiceManager().getTrailerSvcAvailability()) {
                    if (mNcdCameraOptionsManager != null) {
                        mTrailerSettingsManager = mNcdCameraOptionsManager.getTrailerSettingsManager();
                        if (mTrailerSettingsManager != null) {
                            mTrailerSettingsManager.removeTrailerSettingsListener(mTrailerSettingsListener);
                            mTrailerSettingsManager.removeTrailerSettingsStatusListener(mTrailerSettingsStatusListener);
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "CameraOptionsManager is null");
                        mLogUtility.info(NORMAL_RVC_APP_SERVICE_NRML_RVC_GET_OPT_MGR_NULL);
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "TrailerSvc not available");
                }
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog("RemoteException", e);
            mLogUtility.warn(
                    NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handler class to send notification
     */
    static final class NotificationHandler extends Handler {

        /**
         * Logger instance for logging logdog
         */
        private LogUtility mLogUtility;
        /**
         * Member variable to keep {@link CameraSettingsManager} object
         */
        private WeakReference<CameraSettingsManager> mCameraSettingsManagerWeakReference;

        /**
         * @brief default constructor
         * @param cameraSettingsManagerWeakReference : {@link CameraSettingsManager} weak reference
         */
        NotificationHandler(CameraSettingsManager
                                    cameraSettingsManagerWeakReference) {
            mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
            mCameraSettingsManagerWeakReference =
                    new WeakReference<>(cameraSettingsManagerWeakReference);
        }

        /**
         * @brief Function to be called on handle message
         * @param message : Message message
         */
        @Override
        public void handleMessage(Message message) {
            TraceLog.entryLog();
            CameraSettingsManager cameraSettingsManager
                    = mCameraSettingsManagerWeakReference.get();
            if (cameraSettingsManager != null && message != null) {
                RemoteCallbackList<ICameraSettingsNotificationAidl> rvcAppServiceListenerCallbackList =
                        cameraSettingsManager.mCameraSettingsNotificationCallbackList;
                RemoteCallbackList<ICameraSvcSettingsNotificationAidl> svcAppServiceListenerCallbackList =
                        cameraSettingsManager.mCameraSvcSettingsNotificationCallbackList;
                int broadcastCount = rvcAppServiceListenerCallbackList.beginBroadcast();
                int broadcastCountSvc = svcAppServiceListenerCallbackList.beginBroadcast();
                TraceLog.log(Log.INFO, TAG, "handleMessage: broadcastCount" + broadcastCount);
                TraceLog.log(Log.INFO, TAG, "handleMessage: broadcastCountSvc" + broadcastCountSvc);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_BROADCAST_COUNT, broadcastCount);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_BROADCAST_COUNT_SVC, broadcastCountSvc);
                try {
                    /**
                     * This for loop iterates through number of application bind to service
                     */
                    for (int i = 0; i < broadcastCount; i++) {
                        mLogUtility.info(NORMAL_RVC_APP_SERVICE_BROADCAST_COUNT_MSG_WHAT, message.what);
                        switch (message.what) {
                            case NOTIFY_DELAY_SETTING:
                                rvcAppServiceListenerCallbackList.getBroadcastItem(
                                        i).notifyDelayStatus((boolean) message.obj);
                                break;
                            case NOTIFY_GUIDELINE_SETTING:
                                rvcAppServiceListenerCallbackList.getBroadcastItem(i)
                                        .notifyGuidelineStatus((boolean) message.obj);
                                break;
                            case NOTIFY_SWING_DOOR_SETTING:
                                TraceLog.log(Log.INFO, TAG, "handleMessage: NOTIFY_SWING_DOOR_SETTING"
                                        + (boolean) message.obj);
                                rvcAppServiceListenerCallbackList.getBroadcastItem(i)
                                        .notifySwingDoorStatus((boolean) message.obj);
                                break;
                            default:
                                mLogUtility.warn(NORMAL_RVC_APP_SERVICE_HANDLE_MESSAGE_NOT_RECOGNISED);
                                break;
                        }
                    }
                    for (int i = 0; i < broadcastCountSvc; i++) {
                        mLogUtility.info(NORMAL_RVC_APP_SERVICE_BROADCAST_COUNT_MSG_WHAT, message.what);
                        switch (message.what) {
                            case NOTIFY_SVC_DELAY_SETTING:
                                TraceLog.log(Log.INFO, TAG, "handleMessage: NOTIFY_SVC_DELAY_SETTING"
                                        + (boolean) message.obj);
                                svcAppServiceListenerCallbackList.getBroadcastItem(i)
                                        .notifySvcDelayStatus((boolean) message.obj);
                                break;
                            case NOTIFY_SVC_GUIDELINE_SETTING:
                                TraceLog.log(Log.INFO, TAG, "handleMessage: NOTIFY_SVC_GUIDELINE_SETTING"
                                        + (boolean) message.obj);
                                svcAppServiceListenerCallbackList.getBroadcastItem(i)
                                        .notifySvcGuidelineStatus((boolean) message.obj);
                                break;
                            case NOTIFY_STATIC_GUIDELINE_SETTING:
                                TraceLog.log(Log.INFO, TAG, "handleMessage: NOTIFY_STATIC_GUIDELINE_SETTING"
                                        + (boolean) message.obj);
                                svcAppServiceListenerCallbackList.getBroadcastItem(i)
                                        .notifySvcStaticGuidelineStatus((boolean) message.obj);
                                break;
                            case NOTIFY_TRAILER_SETTINGS_DATA:
                                TraceLog.log(Log.INFO, TAG, "handleMessage: NOTIFY_TRAILER_SETTINGS_DATA");
                                svcAppServiceListenerCallbackList.getBroadcastItem(i)
                                        .notifyTrailerSettingsValues((int[]) message.obj);
                                break;
                            case NOTIFY_TRAILER_SETTINGS_CONNECTION_STATUS:
                                TraceLog.log(Log.INFO, TAG, "handleMessage: Trailer Connection Status");
                                svcAppServiceListenerCallbackList.getBroadcastItem(i)
                                        .notifyTrailerSettingsConnectionStatus((boolean) message.obj);
                                break;
                            case NOTIFY_FFC_GUIDELINE_SETTING:
                                TraceLog.log(Log.INFO, TAG, "handleMessage: NOTIFY_FFC_GUIDELINE_SETTING");
                                svcAppServiceListenerCallbackList.getBroadcastItem(i)
                                        .notifyFfcGuidelineStatus((boolean) message.obj);
                                break;
                            case NOTIFY_CHMSL_GUIDELINE_SETTING:
                                TraceLog.log(Log.INFO, TAG, "handleMessage: NOTIFY_CHMSL_GUIDELINE_SETTING");
                                svcAppServiceListenerCallbackList.getBroadcastItem(i)
                                        .notifyChmslGuidelineStatus((boolean) message.obj);
                                break;
                            case NOTIFY_DYNAMIC_CHMSL_CENTERLINE_SETTING:
                                TraceLog.log(Log.INFO, TAG, "handleMessage: NOTIFY_DYNAMIC_CHMSL_CENTERLINE_SETTING");
                                svcAppServiceListenerCallbackList.getBroadcastItem(i)
                                        .notifyDynamicChmslCenterlineStatus((boolean) message.obj);
                                break;
                            case NOTIFY_TRAILER_SETTINGS_PROGRAM_STATUS:
                                TraceLog.log(Log.INFO, TAG, "handleMessage: NOTIFY_TRAILER_SVC_PROGRAM_STATUS");
                                svcAppServiceListenerCallbackList.getBroadcastItem(i)
                                        .notifyTrailerSettingsProgramStatus((boolean) message.obj);
                                break;
                            default:
                                mLogUtility.warn(NORMAL_RVC_APP_SERVICE_HANDLE_MESSAGE_NOT_RECOGNISED);
                                break;
                        }
                    }
                } catch (RemoteException e) {
                    TraceLog.exceptionLog("RemoteException: ", e);
                    mLogUtility.warn(
                            NORMAL_RVC_APP_SERVICE_REMOTE_EXCEPTION, e.toString());
                } catch (IllegalStateException e) {
                    mLogUtility.warn(NORMAL_RVC_APP_SERVICE_ILLEGAL_STATE_EXCEPTION, e.toString());
                    TraceLog.exceptionLog("IllegalStateException: ", e);
                } finally {
                    rvcAppServiceListenerCallbackList.finishBroadcast();
                    svcAppServiceListenerCallbackList.finishBroadcast();
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This class will handle all settings callbacks.
     */
    public class SettingsListenerStub extends ISettingsListener.Stub {

        /**
         * @brief default constructor
         */
        public SettingsListenerStub() {
            TraceLog.log(Log.INFO, TAG, "SettingsListenerStub: ");
        }

        /**
         * @param setting : number of setting
         * @param status  : setting status
         * @brief This method is to notify setting status
         */

        @Override
        public void onSettingSet(int setting, boolean status) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onSettingSet setting: " + setting + "status: " + status);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_ON_SETTING_SET_SETTING, setting);
            mLogUtility.warn(NORMAL_RVC_APP_SERVICE_ON_SETTING_SET_STATUS, status);
            switch (setting) {
                case DELAY_SETTING:
                    mNotificationHandler.sendMessage(mNotificationHandler
                            .obtainMessage(NOTIFY_DELAY_SETTING, status));
                    break;
                case GUIDELINE_SETTING:
                    mNotificationHandler.sendMessage(mNotificationHandler
                            .obtainMessage(NOTIFY_GUIDELINE_SETTING, status));
                    break;
                case STATIC_GUIDELINE_SETTING:
                    TraceLog.log(Log.INFO, TAG, "onSettingSet: STATIC_GUIDELINE_SETTING" + status);
                    mNotificationHandler.sendMessage(
                            mNotificationHandler.obtainMessage(NOTIFY_STATIC_GUIDELINE_SETTING, status));
                    break;
                case ISettingManager.SWING_DOORS_SETTING:
                    TraceLog.log(Log.INFO, TAG, "onSettingSet: SWING_DOORS_SETTING" + status);
                    mNotificationHandler.sendMessage(mNotificationHandler
                            .obtainMessage(NOTIFY_SWING_DOOR_SETTING, status));
                    break;
                case ISettingManager.SVC_DELAY_SETTING:
                    TraceLog.log(Log.INFO, TAG, "onSettingSet: SVC_DELAY_SETTING" + status);
                    mNotificationHandler.sendMessage(mNotificationHandler
                            .obtainMessage(NOTIFY_SVC_DELAY_SETTING, status));
                    break;
                case ISettingManager.SVC_GUIDELINE_SETTING:
                    TraceLog.log(Log.INFO, TAG, "onSettingSet: SVC_GUIDELINE_SETTING" + status);
                    mNotificationHandler.sendMessage(mNotificationHandler
                            .obtainMessage(NOTIFY_SVC_GUIDELINE_SETTING, status));
                    break;
                case ISettingManager.FRONT_GUIDELINE_SETTING:
                    TraceLog.log(Log.INFO, TAG, "onSettingSet: FRONT_GUIDELINE_SETTING" + status);
                    mNotificationHandler.sendMessage(mNotificationHandler
                            .obtainMessage(NOTIFY_FFC_GUIDELINE_SETTING, status));
                    break;
                case CHMSL_GUIDELINE:
                    TraceLog.log(Log.INFO, TAG, "onSettingSet: CHMSL_GUIDELINE_SETTING" + status);
                    // Removed as per comment in CACDF-110880
                    /*mNotificationHandler.sendMessage(mNotificationHandler
                            .obtainMessage(NOTIFY_CHMSL_GUIDELINE_SETTING, status));*/
                    break;
                case DYNAMIC_CHMSL_CENTERLINE:
                    TraceLog.log(Log.INFO, TAG, "onSettingSet: DYNAMIC_CHMSL_CENTERLINE" + status);
                    mNotificationHandler.sendMessage(mNotificationHandler
                            .obtainMessage(NOTIFY_DYNAMIC_CHMSL_CENTERLINE_SETTING, status));
                    break;
                default:
                    TraceLog.log(Log.INFO, TAG, "Unknown setting:" + setting);
            }
            TraceLog.exitLog();
        }
    }


    /**
     * @brief Trailer Settings listener class
     */
    public class TrailerSettingsListener extends ITrailerSettingsListener.Stub {

        /**
         * @brief This api will be invoked when trailer settings changes.
         * @param trailerSettings : trailer settings values
         */
        @Override
        public void onTrailerSettingsChanged(TrailerSettings trailerSettings) throws RemoteException {
            TraceLog.entryLog();
            if (trailerSettings != null) {
                TraceLog.log(Log.INFO, TAG, "onTrailerSettingsChanged: height"
                        + trailerSettings.getHeight() + " : length: " + trailerSettings.getLength()
                        + " : type: " + trailerSettings.getType() + " : width: " + trailerSettings.getWidth());
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_ON_TRAILER_SETTINGS_CHANGED, new Integer[]{
                        trailerSettings.getHeight(), trailerSettings.getLength(), (int) trailerSettings.getType(),
                        trailerSettings.getWidth()});

                int[] trailerSettingsData = new int[VALUE_FIVE];
                trailerSettingsData[VALUE_ZERO] = mTrailerSettingsUnit;
                trailerSettingsData[VALUE_ONE] = getTrailerSettingsDataFromNcd(trailerSettings.getHeight());
                trailerSettingsData[VALUE_TWO] = getTrailerSettingsDataFromNcd(trailerSettings.getLength());
                trailerSettingsData[VALUE_THREE] = (int) trailerSettings.getType();
                trailerSettingsData[VALUE_FOUR] = getTrailerSettingsDataFromNcd(trailerSettings.getWidth());

                mNormalRvcAppServiceManager.setTrailerSettingsData(trailerSettingsData);
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_TRAILER_SETTINGS_DATA,
                        Arrays.toString(trailerSettingsData));
                mNotificationHandler.sendMessage(mNotificationHandler
                        .obtainMessage(NOTIFY_TRAILER_SETTINGS_DATA, trailerSettingsData));
            } else {
                mLogUtility.info(NORMAL_RVC_APP_SERVICE_ON_TRAILER_SETTINGS_CHANGED_NULL);
            }
        }
    }

    /**
     * @brief method to get valid trailer settings data.
     * @param settingsData : trailer settings value from platform
     * @return int : validated settings value
     */
    private int getTrailerSettingsDataFromNcd(int settingsData) {
        TraceLog.entryLog();
        int validSettingsData = INVALID_VEHICLE_SETTINGS;
        if (settingsData != NormalRvcAppServiceConstants.DEFAULT_TRAILER_VALUE) {
            validSettingsData = settingsData;
        }
        TraceLog.log(Log.INFO, TAG, "getValidTrailerSettingsData settingsData:" + settingsData
                + "validSettingsData:" + validSettingsData);
        TraceLog.exitLog();
        return validSettingsData;
    }

    /**
     * @brief method to get valid trailer settings data.
     * @param settingsData : trailer settings value from platform
     * @return int : validated settings value
     */
    private int getTrailerSettingsDataFromVf(int settingsData) {
        TraceLog.entryLog();
        int validSettingsData = NormalRvcAppServiceConstants.DEFAULT_TRAILER_VALUE;
        if (settingsData != INVALID_VEHICLE_SETTINGS) {
            validSettingsData = settingsData;
        }
        TraceLog.log(Log.INFO, TAG, "setValidTrailerSettingsData settingsData:" + settingsData
                + "validSettingsData:" + validSettingsData);
        TraceLog.exitLog();
        return validSettingsData;
    }

    /**
     * @brief Trailer Settings listener class
     */
    public class TrailerSettingsStatusListener extends ITrailerSettingsStatusListener.Stub {
        /**
         * @brief This api will be invoked when trailer setting connection status changes.
         * @param status : trailer settings values
         */
        @Override
        public void onTrailerSettingsStatusChanged(int status) throws RemoteException {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onTrailerSettingsStatusChanged: " + status);
            mLogUtility.info(NORMAL_RVC_APP_SERVICE_ON_TRAILER_CONNECTION_STATUS_FROM_NCD, status);
            boolean isTrailerSvcConnected = (status == CONST_ONE);
            mNormalRvcAppServiceManager.setTrailerSvcConnectionStatus(isTrailerSvcConnected);
            notifytrailerSvcConnectionStatus(status);
            mNormalRvcAppServiceManager.updateTrailerSvcIconsStatus();
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to print log
     */
    private void interfaceNullLog() {
        TraceLog.log(Log.INFO, TAG, "Camera Daemon service interface is null");
    }

    /**
     * @brief Method to print null log for IpcInterfaceManager instance
     */
    private void ipcInterfaceManagerNullLog() {
        TraceLog.log(Log.INFO, TAG, "mIpcInterfaceManager is null");
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_IPCINTERFACEMGR_NULL);
    }

    /**
     * @brief Method to print guidelineStatus
     */
    private void printGuidelineStatus(boolean status) {
        TraceLog.log(Log.INFO, TAG, "setGuidelineStatus" + status);
    }

    /**
     * @brief Method to notify connection status to VF.
     * @param status : connection status
     */
    private void notifytrailerSvcConnectionStatus(int status) {
        TraceLog.entryLog();
        boolean connectionStatus = false;
        if (status == VALUE_ONE) {
            connectionStatus = true;
        }
        mNormalRvcAppServiceManager.setTrailerSvcConnectionStatus(connectionStatus);
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_ON_TRAILER_CONNECTION_STATUS, connectionStatus);
        TraceLog.log(Log.INFO, TAG, "onTrailerSettingsConnectionStatus: " + connectionStatus);
        mNotificationHandler.sendMessage(mNotificationHandler
                .obtainMessage(NOTIFY_TRAILER_SETTINGS_CONNECTION_STATUS, connectionStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify program status to VF.
     * @param status : program status
     */
    public void notifyTrailerSvcProgramStatus(boolean status) {
        TraceLog.entryLog();
        boolean programStatus = status;
        mLogUtility.info(NORMAL_RVC_APP_SERVICE_ON_TRAILER_PROGRAM_STATUS, programStatus);
        TraceLog.log(Log.INFO, TAG, "onTrailerSettingsProgramStatus: " + programStatus);
        mNotificationHandler.sendMessage(mNotificationHandler
                .obtainMessage(NOTIFY_TRAILER_SETTINGS_PROGRAM_STATUS, programStatus));
        TraceLog.exitLog();
    }
}
