/**
 * @file PersonalAccountSettingsManager.java
 * @brief Helps to get the data from Personalaccount Db and update in to CAN and
 *     take the latest data after getting notify from CAN and update same in Personalaccount Db.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Susmita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount;

import static com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.constant.EtServiceConstants.INVALID_INT_VALUE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.ACCOUNT_CHANGED_VIA_RESET;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.ACCOUNT_DATA_LOADED;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.ACCOUNT_LOADED;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.database.Cursor;
import android.net.Uri;
import android.os.IBinder;
import android.os.RemoteException;
import android.provider.Settings;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatCache;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.IComfortSeatsFormatter;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyCmdConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyConstantPNet;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IpcInterfaceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.constant.PersonalAccountSettingConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.IVehicleControlsFormatter;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlsValue;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CfgRqSettingReq;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CfgRqSettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.IVsmFormatter;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.MainStatusChangeNotification;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicProfileData;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicsVehicleSetting2Request;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicsVehicleSetting3Request;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicsVehicleSetting4Request;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.VsmServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.CfgFeatureConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountUtilInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountVehicleListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.VehicleControlServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Helps to get the data from Personalaccount Db and update in to CAN and
 *     take the latest data after getting notify from CAN and update same in Personalaccount Db.
 */
public class PersonalAccountSettingsManager extends IPersonalAccountListener.Stub
    implements ServiceConnection, IPersonalAccountSettingsManager {

    /**
     * Constant for Message get LanguageIds
     */
    private static final String GET_LANGUAGE_ID = "getLanguageIds";

    /**
     * Instance of PersonalAccountCloudDataManager.
     */
    private static final PersonalAccountCloudDataManager PERSONAL_ACCOUNT_CLOUD_DATA_MANAGER
            =  PersonalAccountCloudDataManager.getInstance();

    /**
     * Member variable to hold the static instance of PersonalAccountSettingsManager.
     */
    private static PersonalAccountSettingsManager sPersonalAccountSettingsManager;

    /**
     * Member boolean variable to hold status of wait for IPC setting 2 is received
     */
    private boolean mIsWaitForTelematic2Ack = false;

    /**
     * Member boolean variable to hold status of wait for IPC setting 3 is received
     */
    private boolean mIsWaitForTelematic3Ack = false;

    /**
     * Member boolean variable to hold status of wait for IPC setting 4 is received
     */
    private boolean mIsWaitForTelematic4Ack = false;

    /**
     * Member boolean variable to hold status of wait for IPC setting 2 is received
     */
    private boolean mIsWaitForTelematicFd1Ack = false;

    /**
     * Member boolean variable to hold status of whether we need to update from Profile Database.
     */
    private boolean mIsNeedToUpdateShortcutFromProfile = true;

    /**
     * Member variable to hold the instance of Timer used to send Telematic 2 setting request
     */
    private Timer mTelematicFd1SettingTimer = new Timer(VsmServiceConstants.ACK_TIMEOUT_TELEMATIC_FD_1) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTelematicFd1SettingTimer.stop();
            sendTelematicFd1Request();
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to send Telematic 2 setting request
     */
    private Timer mTelematic2SettingTimer = new Timer(VsmServiceConstants.ACK_TIMEOUT_TELEMATIC_2) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTelematic2SettingTimer.stop();
            sendTelematic2Request();
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to send Telematic 3 setting request
     */
    private Timer mTelematic3SettingTimer = new Timer(VsmServiceConstants.ACK_TIMEOUT_TELEMATIC_3) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTelematic3SettingTimer.stop();
            sendTelematic3Request();
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to send Telematic 4 setting request
     */
    private Timer mTelematic4SettingTimer = new Timer(VsmServiceConstants.ACK_TIMEOUT_TELEMATIC_3) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTelematic4SettingTimer.stop();
            sendTelematic4Request();
            exitLog();
        }
    };

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the instance on IPersonalAccountListenerService.
     */
    private IPersonalAccountListenerService mIPersonalAccountListenerService = null;

    /**
     * Member variable to hold the instance of PropertyValueConstant.
     */
    private ConcurrentHashMap<Integer, Integer> mMap;

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private HashMap<Integer, Integer> mPropertyValueMap;

    /**
     * Member variable to store instance of VehicleCpuComManager.
     */
    private VehicleCpuComManager mVehicleCpuComManager;

    /**
     * Member variable to store instance of VehicleCpuComManager.
     */

    private IVsmFormatter mVsmFormatter = null;

    /**
     * Member variable to store instance of VehicleControlsFormatter.
     */
    private IVehicleControlsFormatter mVehicleControlsFormatter = null;

    /**
     * Member variable to store instance of ComfortSeatFormatter.
     */
    private IComfortSeatsFormatter mComfortSeatFormatter = null;

    /**
     * Member variable to hold the instance of IpcInterfaceManager.
     */
    private IpcInterfaceManager mIpcInterfaceManager;

    /**
     * Member variable to store instance of TelematicProfileData.
     */
    private TelematicProfileData mTelematicProfileData = new TelematicProfileData();


    /**
     * Member variable to hold the instance on IPersonalAccountVehicleInterface.
     */
    private IPersonalAccountVehicleInterface mIPersonalAccountVehicleInterface = null;

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value of Hvac Features.
     */
    private ConcurrentHashMap<Integer, Integer> mComfortFunctionValueMap;

    /**
     * Member variable holds list of mapping data between property name and corresponding sub
     * command value
     */
    private HashMap<Integer, Integer> mSubCmdMap = new PropertyCmdConstant()
        .propertyCmdMapConstant();

    /**
     * Member variable holds list of mapping data between property name and corresponding Cfg
     * feature Id.
     */
    private HashMap<Integer, Integer> mCfgFeatureIdMap = new PropertyConstantPNet()
        .propertyCfgMapConstant();

    /**
     * Member variable holds list of Profile related mapping data between property name and corresponding
     * sub command value for PNet
     */
    private HashMap<Integer, Integer> mSubCmdProfileMapPnet = new PropertyConstantPNet()
        .propertyProfileCmdMapConstantPNet();

    /**
     * Member variable holds list of mapping data between property name and corresponding
     * sub command value for PNet
     */
    private HashMap<Integer, Integer> mSubCmdMapPnet = new PropertyConstantPNet()
        .propertyCmdMapConstantPNet();

    /**
     * Member variable to hold the instance of Util class.
     */
    private Util mUtil = new Util();

    /**
     * Member variable to hold the instance of the flag to know the personal account notification is
     * after device reboot.
     */
    private boolean mIsOnRebootNotification = true;

    /**
     * Member variable to hold the status that the notification has been received by reset.
     */
    private boolean mIsChangedByReset = false;

    /**
     * Member variable to hold the Minimum threshold.
     */
    private int mMinimumEntryValue = 50;

    /**
     * Member variable to hold instance of Context
     */
    private Context mContext = null;

    /**
     * Member variable to store account name
     */
    private String mAccountName = "";

    /**
     * Member variable to store account name
     */
    private int mAccountId;

    /**
     * Instance of Language Ids.
     */
    private int[] mLanguageIds = new int[VehicleServiceConstants.DEFAULT_INT_VALUE];

    /**
     * Instance of Additional Language Ids.
     */
    private int[] mAdditionalLanguageIds = new int[VehicleServiceConstants.DEFAULT_INT_VALUE];

    /**
     * Member variable to hold initial language received from personal account;
     */
    private int mInitialLanguageIdFromPersonalAccount;

    /**
     * Instance of IComfortSeatServiceInterface.
     */
    private IPersonalAccountUtilInterface mPersonalAccUtilServiceInterface = null;

    /**
     * Member variable to store instance of IPersonalAccount Vehicle Listener.
     */
    private IPersonalAccountVehicleListener mPersonalAccountVehicleListener =
        new IPersonalAccountVehicleListener.Stub() {

            /**
             * @brief Method to notify RestoreSettingsToDefault Status.
             * @param restoreStatus : integer status
             */
            @Override
            public void notifyRestoreSettingsToDefaultStatus(int restoreStatus) {
                entryLog();
                exitLog();
            }

            /**
             * @brief Method to notify ClearPersonalAccountData Status.
             * @param clearStatus : integer status
             */
            @Override
            public void notifyClearPersonalAccountDataStatus(int clearStatus) {
                entryLog();
                exitLog();
            }

            /**
             * @brief Method to handle Account Name Changed from Personal account.
             * @param newName : Variable to indicate profile name.
             * @throws RemoteException : exception.
             */
            @Override
            public void onAccountNameChanged(String newName) throws RemoteException {
                mAccountName = newName;
            }
        };

    /**
     * @brief Default constructor
     */
    public PersonalAccountSettingsManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mVehicleCpuComManager = VehicleCpuComManager.getInstance();
        mIpcInterfaceManager = IpcInterfaceManager.getInstance();
        mPropertyValueMap = PropertyValueConstant.getInstance()
            .getProprtyValue();
        mComfortFunctionValueMap = ComfortSeatCache.getInstance()
            .getComfortSeatCacheMap();
    }

    /**
     * @param listener : Object of IVsmFormatter.
     * @brief Method for adding Presenter Listener.
     */
    public void addPersonalAccountListener(IVsmFormatter listener) {
        TraceLog.entryLog();
        mVsmFormatter = listener;
        TraceLog.exitLog();
    }

    /**
     * @param listener : Object of IVsmFormatter.
     * @brief Method for adding Presenter Listener.
     */
    public void addVehicleControlPersonalAccountListener(IVehicleControlsFormatter listener) {
        TraceLog.entryLog();
        mVehicleControlsFormatter = listener;
        TraceLog.exitLog();
    }

    /**
     * @param listener : Object of ComfortSeatFormatter.
     * @brief Method for adding Presenter Listener.
     */
    public void addComfortSeatsPersonalAccountListener(IComfortSeatsFormatter listener) {
        TraceLog.entryLog();
        mComfortSeatFormatter = listener;
        TraceLog.exitLog();
    }

    /**
     * @return PersonalAccountSettingsManager : Instance of PersonalAccountSettingsManager.
     * @brief Method to get static instance of PersonalAccountSettingsManager.
     */
    public static PersonalAccountSettingsManager getInstance() {
        TraceLog.entryLog();
        if (sPersonalAccountSettingsManager == null) {
            synchronized (PersonalAccountSettingsManager.class) {
                sPersonalAccountSettingsManager = new PersonalAccountSettingsManager();
            }
        }
        TraceLog.exitLog();
        return sPersonalAccountSettingsManager;
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder service) {
        if (service != null) {
            mIPersonalAccountListenerService = IPersonalAccountListenerService.Stub
                .asInterface(service);
            if (mIPersonalAccountListenerService != null) {
                try {
                    if (mContext != null) {
                        PERSONAL_ACCOUNT_CLOUD_DATA_MANAGER.registerCallbackForCloudProfileData(mContext);
                    }
                    mIPersonalAccountVehicleInterface = mIPersonalAccountListenerService.registerVehicleInterface();
                    mIPersonalAccountListenerService.registerVehicleInterface();
                    mIPersonalAccountListenerService.registerCallBack(this);
                    mIPersonalAccountListenerService.registerCallBackForVehicleModule(mPersonalAccountVehicleListener);
                    mPersonalAccUtilServiceInterface = mIPersonalAccountListenerService.registerUtilInterfaces();
                    if (mIPersonalAccountVehicleInterface != null) {
                        PropertyValueConstant.getInstance().setDefaultLanguage(mIPersonalAccountVehicleInterface
                            .getDefaultTextLanguage());
                        mAccountName = mIPersonalAccountVehicleInterface.getAccountName();
                    }
                    mIsOnRebootNotification = true;
                    updateCanOnAccountChange();
                } catch (RemoteException e) {
                    mLoggerInstance.warn(VehicleServiceLogId.PA_SERVICE_CONNECTED_NULL_EXCP, e.getMessage());
                    TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
                }
            }
        }
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        try {
            if (mIPersonalAccountListenerService != null) {
                mIPersonalAccountListenerService.unregisterCallback(this);
                PERSONAL_ACCOUNT_CLOUD_DATA_MANAGER.unregisterCallbackForCloudProfileData();
                mIPersonalAccountListenerService = null;
                mIPersonalAccountVehicleInterface = null;
                mPersonalAccUtilServiceInterface = null;
                if (mContext != null) {
                    bindPersonalAccountService(mContext);
                }
            }
        } catch (RemoteException e) {
            mLoggerInstance.warn(VehicleServiceLogId
                .VEHICLE_SERVICE_PERSONAL_ACCOUNT_DISCONNECTED_EXCEPTION, e.getMessage());
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
        }
    }

    /**
     * @brief Method to get the Personal Account Listener
     */
    public IPersonalAccountListenerService getIPersonalAccountListenerService() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIPersonalAccountListenerService;
    }


    @Override
    public void notifyPersonalAccountChange(int updateStatus) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_UPDATESTATUS_FORM_PERSONALACCOUNT_SERVICE,
            updateStatus);
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "notifyPersonalAccountChange updateStatus : "
            + updateStatus + " mIsOnRebootNotification : " + mIsOnRebootNotification);
        if (updateStatus == ACCOUNT_DATA_LOADED || updateStatus == ACCOUNT_LOADED) {
            if (updateStatus == ACCOUNT_DATA_LOADED) {
                mIsOnRebootNotification = false;
            } else {
                mIsOnRebootNotification = true;
            }
            mIsWaitForTelematic2Ack = false;
            mIsWaitForTelematic3Ack = false;
            mIsWaitForTelematic4Ack = false;
            updateCanOnAccountChange();
            try {
                if (mIPersonalAccountVehicleInterface != null) {
                    mAccountName = mIPersonalAccountVehicleInterface.getAccountName();
                }
            } catch (RemoteException e) {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_PERSONAL_ACCOUNT_EXCEPTION, e.getMessage());
                TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
            }
        } else if (updateStatus == ACCOUNT_CHANGED_VIA_RESET) {
            mIsChangedByReset = true;
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "PA updateStatus" + updateStatus);
        }
        exitLog();
    }

    /**
     * @param context : instance of Context
     * @brief Method to bind PersonalAccountService.
     */
    public void bindPersonalAccountService(Context context) {
        entryLog();
        mContext = context;
        if (mIPersonalAccountListenerService == null) {
            Intent profileServiceIntent = new Intent();
            profileServiceIntent.setAction(PersonalAccountListenerConstants.SERVICE_BIND_ACTION);
            profileServiceIntent.setClassName(
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME,
                PersonalAccountListenerConstants.PROFILE_SERVICE_PACKAGE_NAME
                    + PersonalAccountListenerConstants.PROFILE_SERVICE_CLASS_NAME);
            profileServiceIntent.putExtra(PersonalAccountListenerConstants.BINDER_TYPE,
                PersonalAccountListenerConstants.BINDER_DEFAULT_TYPE);
            boolean bRet = context.bindService(profileServiceIntent,
                this, Context.BIND_AUTO_CREATE);
            if (bRet) {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PERSONAL_ACCOUNT_BIND_SUCCESS);
            } else {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PERSONAL_ACCOUNT_BIND_FAIL);
            }
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PA_SERVICE_ALREADY_CONNECTED);
        }
        exitLog();
    }

    /**
     * @brief Update setting value in CAN when there is a account switched.
     */
    public void updateCanOnAccountChange() {
        entryLog();
        setIsNeedToUpdateShortcutFromProfile(true);
        // Update saved Comfort Seats properties
        updateComfortSeatsOnAccountChange();
        if (!mIsChangedByReset) {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_UPDATECANONACCOUNTCHANGE);
            final Uri contentUri = Uri.parse(PersonalAccountSettingConstants.URI);
            HashMap<Integer, Integer> propertyValueMap = PropertyValueConstant.getInstance().propertyValueMapConstant();
            mMap = new ConcurrentHashMap<>(propertyValueMap);
            HashMap<Integer, Integer> tmp = new Util().getPropertyValueMap();
            ConcurrentHashMap<Integer, Integer> tmpControlMap = VehicleControlsValue.getInstance()
                    .getControlValue();
            if (null != tmp) {
                if (tmp.containsKey(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT)
                        && mUtil.isPNetArchitecture()) {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "Value in hash map is- " + tmp.get(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT));
                    mMap.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                        tmp.get(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT));
                }
            }
            if (null != tmpControlMap) {
                if (tmpControlMap.containsKey(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS)) {
                    mMap.put(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS,
                            tmpControlMap.get(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS));
                }
            }

            Cursor c = mContext.getContentResolver().query(contentUri, null, null,
                null, null);
            if (c != null) {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "Cursorcount " + c.getCount());
                if (c.getCount() < mMinimumEntryValue) {
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_KEY_NOT_FOUND);
                    if (mIsOnRebootNotification) {
                        mLoggerInstance.info(VehicleServiceLogId
                                .VEHICLE_CONTROLS_HU_FIRST_BOOT_SERVICE_SWITCH,
                            getDefaultLanguageIds());
                        mIpcInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            getDefaultLanguageIds());
                        if (!mUtil.isPNetArchitecture() && !mUtil.isDT25()) {
                            mVsmFormatter.setStatus(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                                    mMap.get(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24));
                        }
                    } else {
                        mLoggerInstance.info(VehicleServiceLogId
                            .VEHICLE_CONTROLS_HU_FIRST_BOOT_SERVICE_SWITCH, getDefaultLanguageIds());
                        mMap.put(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            mUtil.getLanguageConstantValue(getDefaultLanguageIds()));
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            " getDefaultLanguageIds() " + getDefaultLanguageIds());
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "PA mMap CAN_ARCHI = "
                            + mMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE));
                        int vehicleModel = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
                        if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {
                            mMap.put(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE,
                                VsmServiceInterfaceConstants.CanArchitecture.ATL_MID);
                        }
                    }
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "mMap" + mMap.get(VsmServiceInterfaceConstants.Kind.LANGUAGE));

                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "PNet : " + mUtil.isPNetArchitecture());
                    if (mUtil.isPNetArchitecture()) {
                        mMap.remove(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24);
                        mMap.remove(VsmServiceInterfaceConstants.Kind.LANGUAGE);
                    }
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "clearing shortcuts");
                    clearShortCutsCache(VehicleControlsValue.getInstance().getControlValue());
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "inserting in db");
                    HashMap<Integer, Integer> convertConcurrentMapToHashMap = new HashMap<>(mMap);
                    TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "PAM insertAllDataInDb convert: speed: "
                            + convertConcurrentMapToHashMap.get(VsmServiceInterfaceConstants.Kind.UNITS_SPEED)
                            + ",mapSize: " + convertConcurrentMapToHashMap.size());
                    insertAllDataInDb(convertConcurrentMapToHashMap, contentUri);
                    if (!mUtil.isPNetArchitecture()) {
                        setRadioOffDelay(convertConcurrentMapToHashMap);
                    }
                    notifyControlData();

                } else if ((c.moveToFirst())) {
                    do {
                        int value;
                        int key;

                        try {
                            value = Integer.parseInt(c.getString(c.getColumnIndex(
                                PersonalAccountListenerConstants.COLUMN_DATA_VALUE)));
                            key = Integer.parseInt(c.getString(c.getColumnIndex(
                                PersonalAccountListenerConstants.COLUMN_DATA_KEY)));
                            if (key == VsmServiceInterfaceConstants.Kind.UNITS_SPEED) {
                                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                                        "updateCanOnAccountChange from PADB key: " + key
                                                + ",value: " + value);
                            }
                            if (key == VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT) {
                                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                    "Auto on driver comfort:" + value);
                                mLoggerInstance.info(
                                    VehicleServiceLogId.VEHICLE_SERVICE_AUTO_ON_DRIVER_COMFORT_DB_VALUE,
                                    value);
                            } else if (key ==  VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24
                                && (!mUtil.isPNetArchitecture() && !mUtil.isDT25())) { mVsmFormatter
                                    .setStatus(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                                        mMap.get(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24));
                            }

                            if (key != VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS) {
                                mMap.put(key, value);
                            } else {
                                if (mUtil.isDT25() && mIsOnRebootNotification) {
                                    mMap.put(key, value);
                                }
                            }
                            if (key == VsmServiceInterfaceConstants.Kind.UNITS_SPEED) {
                                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                                        "updateCanOnAccountChange map after map update key: " + key
                                                + ",value: " + mMap.get(VsmServiceInterfaceConstants.Kind.UNITS_SPEED));
                            }
                            if (tmp != null && mMap != null) {
                                if (tmp.containsKey(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE)
                                        && tmp.get(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE) != null) {
                                    mMap.put(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                                            tmp.get(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE));
                                }
                            }
                        } catch (NullPointerException ex) {
                            TraceLog.exceptionLog(VehicleServiceConstants.TAG, ex);
                            key = VehicleServiceConstants.INITIAL_VALUE;
                        }

                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "key_" + key + "mMap.get(key)");
                        if (mSubCmdMap.containsKey(key) && mSubCmdMap.get(key)
                                != VCpuCommands.SUBCMD_MAIN_STATUS_CHANGE_NOTIFICATION
                                && !mUtil.isPNetArchitecture()) {
                            if (mMap != null && mMap.get(key) != null && mMap.containsKey(key)) {
                                if (key == VsmServiceInterfaceConstants.Kind.UNITS_SPEED) {
                                    TraceLog.log(Log.WARN, "VSMIPC", "PA Speed map value: "
                                            + mMap.get(VsmServiceInterfaceConstants.Kind.UNITS_SPEED));
                                }
                                Integer settingValue = mMap.get(key);
                                if (settingValue != null) {
                                    if (mTelematicProfileData != null) {
                                        if (key == VsmServiceInterfaceConstants.Kind.UNITS_SPEED) {
                                            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                                                    "PAM updateCanOnAccountChange fillData kind: "
                                                            + key + ",value: " + settingValue);
                                        }
                                        mTelematicProfileData.fillData(key, settingValue);
                                    }
                                }
                            }
                        } else if (!isVehicleControlShortcutProperty(key)
                                && key != VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4
                                && key != VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3
                                && key != VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1
                                && key != VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER
                                && key != VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS
                                && key != VsmServiceInterfaceConstants.Kind.NOTIFY_TIME_SETTING_COMPLETION
                                && key != VsmServiceInterfaceConstants.Kind.BLIND_SPOT_ALERT_WARNING_POPUP
                                && key != VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER
                                && key != VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER
                                && key != VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT
                                && key != VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP
                                && !mUtil.isIpcVehicleSetup2Kind(key)) {

                            if (mSubCmdMapPnet.containsKey(key) && mMap.get(key) != null) {
                                if ((!mUtil.isPNetArchitecture())
                                        || (mUtil.isPNetArchitecture()
                                        && !mSubCmdMapPnet.containsKey(key))) {
                                    Integer settingValue = mMap.get(key);
                                    if (settingValue != null) {
                                        mVsmFormatter.updateSettingDetails(key, settingValue);
                                        mVsmFormatter.notifyStatus(key, settingValue);
                                    }
                                }
                            }
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "Non Vsm Kind - " + key);
                        }


                    } while (c.moveToNext());

                    if (!mUtil.isPNetArchitecture()) {
                        HashMap<Integer, Integer> convertConcurrentMapToHashMap = new HashMap<>(mMap);
                        setRadioOffDelay(convertConcurrentMapToHashMap);
                    }
                    notifyControlData();

                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "End of cursor");
                }
                c.close();
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "Cursor is null");
            }

            int currentTrailer = VehicleServiceConstants.TRAILER_SETTING_CURRENT_INVALID;
            if (Util.getTrailerValueFromSharedPreference(mContext, VehicleServiceConstants.CURRENT_TRAILER)
                != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                currentTrailer = Util.getTrailerValueFromSharedPreference(mContext,
                        VehicleServiceConstants.CURRENT_TRAILER);

                mVsmFormatter.updateSettingDetails(VsmServiceInterfaceConstants
                        .Kind.TRAILER_SETTING_CURRENT_TRAILER, currentTrailer);
                mVsmFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                    currentTrailer);
            }
            if (mUtil.isDT25()) {
                int currentTrailerName = mUtil.getActualTrailerNameHmiValue(
                        mUtil.getTrailerValueFromSharedPreferenceDT25(mContext,
                        VehicleServiceConstants.CURRENT_TRAILER_NAME + currentTrailer,
                                VehicleServiceConstants.DEFAULT_VALUE));
                int currentTrailerBrakeType = mUtil.getTrailerValueFromSharedPreferenceDT25(mContext,
                        VehicleServiceConstants.CURRENT_TRAILER_BRAKE + currentTrailer,
                        VehicleServiceConstants.DEFAULT_VALUE);
                if (currentTrailerName != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                    mVsmFormatter.updateSettingDetails(VsmServiceInterfaceConstants
                                    .Kind.TRAILER_SETTING_TRAILER_NAME,
                            currentTrailerName);
                    mVsmFormatter.notifyStatus(VsmServiceInterfaceConstants
                                    .Kind.TRAILER_SETTING_TRAILER_NAME,
                            currentTrailerName);
                }
                if (currentTrailerBrakeType != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                    mVsmFormatter.updateSettingDetails(VsmServiceInterfaceConstants
                                    .Kind.TRAILER_SETTING_BRAKING,
                            currentTrailerBrakeType);
                    mVsmFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                            currentTrailerBrakeType);
                }
            }
            if (Util.getTrailerValueFromSharedPreference(mContext,
                VehicleServiceConstants.TRAILER_NAME)
                != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mVsmFormatter.updateSettingDetails(VsmServiceInterfaceConstants
                        .Kind.TRAILER_SETTING_TRAILER_NAME,
                        Util.getTrailerValueFromSharedPreference(mContext,
                                VehicleServiceConstants.TRAILER_NAME));
                mVsmFormatter.notifyStatus(VsmServiceInterfaceConstants
                        .Kind.TRAILER_SETTING_TRAILER_NAME,
                        Util.getTrailerValueFromSharedPreference(mContext,
                                VehicleServiceConstants.TRAILER_NAME));
            }

            if (Util.getTrailerValueFromSharedPreference(mContext,
                VehicleServiceConstants.TRAILER_ONE)
                != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mVsmFormatter.updateSettingDetails(VsmServiceInterfaceConstants.Kind.TRAILER_ONE,
                    Util.getTrailerValueFromSharedPreference(mContext,
                        VehicleServiceConstants.TRAILER_ONE));
                mVsmFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_ONE,
                    Util.getTrailerValueFromSharedPreference(mContext,
                        VehicleServiceConstants.TRAILER_ONE));
            }

            if (Util.getTrailerValueFromSharedPreference(mContext,
                VehicleServiceConstants.TRAILER_TWO)
                != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mVsmFormatter.updateSettingDetails(VsmServiceInterfaceConstants
                        .Kind.TRAILER_TWO,
                    Util.getTrailerValueFromSharedPreference(mContext,
                        VehicleServiceConstants.TRAILER_TWO));
                mVsmFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_TWO,
                    Util.getTrailerValueFromSharedPreference(mContext,
                        VehicleServiceConstants.TRAILER_TWO));
            }

            if (Util.getTrailerValueFromSharedPreference(mContext,
                VehicleServiceConstants.TRAILER_THREE)
                != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mVsmFormatter.updateSettingDetails(VsmServiceInterfaceConstants.Kind.TRAILER_THREE,
                    Util.getTrailerValueFromSharedPreference(mContext,
                        VehicleServiceConstants.TRAILER_THREE));
                mVsmFormatter.notifyStatus(VsmServiceInterfaceConstants
                        .Kind.TRAILER_THREE,
                    Util.getTrailerValueFromSharedPreference(mContext,
                        VehicleServiceConstants.TRAILER_THREE));
            }

            if (Util.getTrailerValueFromSharedPreference(mContext, VehicleServiceConstants.TRAILER_FOUR)
                != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mVsmFormatter.updateSettingDetails(VsmServiceInterfaceConstants
                        .Kind.TRAILER_FOUR,
                    Util.getTrailerValueFromSharedPreference(mContext, VehicleServiceConstants.TRAILER_FOUR));
                mVsmFormatter.notifyStatus(VsmServiceInterfaceConstants
                        .Kind.TRAILER_FOUR,
                    Util.getTrailerValueFromSharedPreference(mContext,
                        VehicleServiceConstants.TRAILER_FOUR));
            }

            if (Util.getTrailerBrakingValueFromSharedPreference(mContext,
                VehicleServiceConstants.CURRENT_BRAKE_TYPE)
                != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mVsmFormatter.updateSettingDetails(VsmServiceInterfaceConstants
                        .Kind.TRAILER_SETTING_BRAKING,
                        Util.getTrailerBrakingValueFromSharedPreference(mContext,
                                VehicleServiceConstants.CURRENT_BRAKE_TYPE));
                mVsmFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                        Util.getTrailerBrakingValueFromSharedPreference(mContext,
                                VehicleServiceConstants.CURRENT_BRAKE_TYPE));
            }
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "PA mIsOnRebootNotification: " + mIsOnRebootNotification);
            if (!mIsOnRebootNotification) {

                if (mUtil.isPNetArchitecture()) {

                    int settingId;
                    for (HashMap.Entry<Integer, Integer> settingEntry : mMap.entrySet()) {
                        settingId = settingEntry.getKey();
                        if (mSubCmdProfileMapPnet.containsKey(settingId)) {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "Kind in Profile Cfg map- "
                                + settingId + "value: " + mMap.get(settingId));
                            mLoggerInstance.info(VehicleServiceLogId
                                    .VEHICLE_SERVICE_AUTO_ON_DRIVER_COMFORT_DB_VALUE_PROFILE_SWITCH_BEFORE,
                                mMap.get(settingId));
                            int actualValue = mUtil.getActualValue(settingId, mMap.get(settingId));
                            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "UnitSet map value:- "
                                + mMap.get(VsmServiceInterfaceConstants.Kind.UNIT_SET));
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "Cfg set value " + actualValue);
                            mLoggerInstance.info(
                                VehicleServiceLogId
                                    .VEHICLE_SERVICE_AUTO_ON_DRIVER_COMFORT_DB_VALUE_PROFILE_SWITCH_AFTER,
                                actualValue);

                            if (isCfgReqFeatureAvailable(settingId)) {
                                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                    "Feature available for sending CfgReq on Profile switch");

                                if (settingId == VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE
                                    || settingId == VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION
                                    || settingId == VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE
                                    || settingId == VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE
                                    || settingId == VsmServiceInterfaceConstants.Kind.UNITS_SPEED
                                    || settingId == VsmServiceInterfaceConstants.Kind.HP_UNITS
                                    || settingId == VsmServiceInterfaceConstants.Kind.TORQUE_UNIT) {
                                    TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                                        "Cfg set value_for unit set " + settingId);
                                    sendCfgUnitSettingsRequest(settingId, VsmServiceConstants.THIRD_INDEX);
                                }

                                sendCfgSettingsRequestOnProfileSwitch(settingId, actualValue);
                            }
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "Kind not in Profile Cfg map- " + settingId);
                        }
                    }

                } else {

                    TelematicProfileData telematicProfileData = new TelematicProfileData(VsmServiceManager
                        .getInstance().getTelemtaicSettingReq());
                    int vehicleModel = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
                    if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                        || mUtil.isDT25()) {
                        if (mUtil.isWL23()) {
                            if (mTelematicProfileData.getDataByteWl23() != null && (! mTelematicProfileData
                                .equals(telematicProfileData))) {
                                mIpcInterfaceManager.setTelematicSettingStatusRequest(IpcManagerConstants
                                    .RequestType.TELEMATIC_REQ_1, mTelematicProfileData.getDataByteWl23());
                            }
                        } else if (mUtil.isDT25()) {
                            if (mTelematicProfileData.getDataByteDT25() != null && (! mTelematicProfileData
                                .equals(telematicProfileData))) {
                                byte[] data = mTelematicProfileData.getDataByteDT25();
                                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                                        "updateCanOnAccountChange setTelematicSettingStatusRequest IPC data: "
                                                + Arrays.toString(data));
                                mIpcInterfaceManager.setTelematicSettingStatusRequest(IpcManagerConstants
                                    .RequestType.TELEMATIC_REQ_1, data);
                                mTelematicFd1SettingTimer.start();
                            }
                            if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER)
                                    != mMap.get(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER)) {
                                if (mTelematicFd1SettingTimer.isRunning()) {
                                    mIsWaitForTelematicFd1Ack = true;
                                } else {
                                    mIpcInterfaceManager.setStatus(VsmServiceInterfaceConstants
                                                    .Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                                            mMap.get(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER));
                                }
                            } else {
                                TraceLog.log(Log.INFO, "DT25_PersonalAccountSettingsManager_VF ",
                                        " mPropertyValueMap==mMap");
                            }
                        } else {
                            if (mTelematicProfileData.getDataByteWl() != null && (! mTelematicProfileData
                                .equals(telematicProfileData))) {
                                mIpcInterfaceManager.setTelematicSettingStatusRequest(IpcManagerConstants
                                    .RequestType.TELEMATIC_REQ_1, mTelematicProfileData.getDataByteWl());
                            }
                        }
                    } else {
                        if (mTelematicProfileData.getDataByte() != null && (! mTelematicProfileData
                            .equals(telematicProfileData))) {
                            mIpcInterfaceManager.setTelematicSettingStatusRequest(IpcManagerConstants
                                .RequestType.TELEMATIC_REQ_1, mTelematicProfileData.getDataByte());
                        }
                        if (mTelematicProfileData.getTelematic2DataByte() != null && (!mTelematicProfileData
                            .equals(telematicProfileData))) {
                            if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.TORO_MCA
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.RENEGADE) {
                                TelematicsVehicleSetting2Request mTelematicsVehicleSetting2Request
                                    = new TelematicsVehicleSetting2Request(mTelematicProfileData
                                    .getTelematic2DataByte());
                                mVehicleCpuComManager.sendCommand(mTelematicsVehicleSetting2Request);
                            } else {
                                mIsWaitForTelematic2Ack = true;
                                mTelematic2SettingTimer.start();
                            }
                        }
                        if (mTelematicProfileData.getTelematic3DataByte() != null && (!mTelematicProfileData
                            .equals(telematicProfileData))) {
                            TraceLog.log(Log.INFO, "VSMIPC", "Tel Req3 mTelematicProfileData: "
                                + Arrays.toString(mTelematicProfileData.getTelematic3DataByte()));

                            if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.TORO_MCA
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.RENEGADE
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.BEV
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.TIPO
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.B_UV
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.FASTBACK
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.D_UV) {

                                TelematicsVehicleSetting3Request mTelematicIpcSetting3Request
                                    = new TelematicsVehicleSetting3Request(mTelematicProfileData
                                    .getTelematic3DataByte());
                                mVehicleCpuComManager.sendCommand(mTelematicIpcSetting3Request);
                            } else {
                                mIsWaitForTelematic3Ack = true;
                            }
                        }
                        if (mTelematicProfileData.getTelematic4DataByte() != null && (!mTelematicProfileData
                            .equals(telematicProfileData))) {
                            if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.TORO_MCA
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.RENEGADE
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.BEV
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.TIPO
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.B_UV
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.FASTBACK
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.D_UV
                                || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {
                                TelematicsVehicleSetting4Request mTelematicIpcSetting4Request
                                    = new TelematicsVehicleSetting4Request(mTelematicProfileData
                                    .getTelematic4DataByte());
                                mVehicleCpuComManager.sendCommand(mTelematicIpcSetting4Request);
                            } else {
                                mIsWaitForTelematic4Ack = true;
                            }
                        }
                    }
                }
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "Else Comfort ");
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_AUTO_ON_DRIVER_COMFORT_DB_VALUE, "-1");
            }

            mVehicleCpuComManager.getVsmNotificationBasedOnVehicleModel();

            int workingCondition = VsmServiceManager.getInstance()
                .getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION);
            try {
                if (mIPersonalAccountVehicleInterface != null) {
                    if ((workingCondition == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID
                        || mIsOnRebootNotification)) {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "onSettingsLoaded true");
                        mIPersonalAccountVehicleInterface.onSettingsLoaded(true);
                    } else if (workingCondition == VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID) {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "onSettingsLoaded false");
                        mIPersonalAccountVehicleInterface.onSettingsLoaded(false);
                    } else {
                        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PERSONALACCOUNT_WORKING_CONDITION,
                            workingCondition);
                    }
                }
            } catch (RemoteException e) {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_PERSONAL_ACCOUNT_EXCEPTION, e.getMessage());
                TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
            } catch (NullPointerException e) {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_PERSONAL_ACCOUNT_EXCEPTION, e.getMessage());
                TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
            }
        } else {
            try {
                mIsChangedByReset = false;
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CHANGE_BY_RESET);
                mVsmFormatter.setStatus(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                    PropertyValueConstant.getInstance().propertyValueMapConstant()
                        .get(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24));
                mIPersonalAccountVehicleInterface.onSettingsLoaded(true);
            } catch (RemoteException e) {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_PERSONAL_ACCOUNT_EXCEPTION,
                    e.getMessage());
                TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
            }
        }
        setIsNeedToUpdateShortcutFromProfile(true);
        exitLog();
    }

    /**
     * @brief Method to clear shortcut data from mMap
     */
    private void clearShortCutsCache(ConcurrentHashMap<Integer, Integer> map) {
        Log.d(VehicleServiceConstants.TAG, " clearing shortcuts");
        map.put(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT,
            VehicleControlServiceInterfaceConstants.INVALID_VALUE);
        map.put(VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_TAB,
                VehicleControlServiceInterfaceConstants.INVALID_VALUE);
    }

    /**
     * @param kind : Setting Id.
     * @return boolean Control feature or not
     * @brief Method to check whether the Kind is Control Shortcut feature property
     */
    private boolean isVehicleControlShortcutProperty(int kind) {
        return kind == VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA
            || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA
            || kind == VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA
            || kind == VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1
            || kind == VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1
            || kind == VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2
            || kind == VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2;
    }

    /**
     * @param kind : Setting Id.
     * @return boolean Comfort Seats feature or not
     * @brief Method to check whether the Kind is Comfort feature property
     */
    private boolean isComfortSeatShortcutKind(int kind) {
        return kind == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT
            || kind == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT
            || kind == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT
            || kind == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT
            || kind == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL;
    }

    /**
     * @brief Method to notify Vehicle Control Related Data.
     */
    private void notifyControlData() {
        entryLog();
        mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS,
            mMap.get(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS));

        mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA,
            mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_FWD_FACING_CAMERA));
        mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA,
            mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_SURROUND_CAMERA));
        mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1,
            mMap.get(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_1));
        mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1,
            mMap.get(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_1));
        mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2,
            mMap.get(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_FRONT_AXLE_2));
        mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2,
            mMap.get(VsmServiceInterfaceConstants.Kind.TIRE_PRESSURE_REAR_AXLE_2));

        if (getIsNeedToUpdateShortcutFromProfile()) {
            mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA,
                    mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_VIEW_CAMERA));
            mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF,
                    mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_SCREEN_OFF));


            mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_TAB,
                    mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_TAB));
            mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT,
                    mMap.get(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT));
            mVehicleControlsFormatter.notifyStatus(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT,
                    mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT));
            mVehicleControlsFormatter.notifyStatus(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT,
                    mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT));
            mVehicleControlsFormatter.notifyStatus(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT,
                    mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT));
            mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA,
                    mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_CARGO_CAMERA));
            if (mMap.containsKey(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA)) {
                mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants
                                .Kind.VEHICLE_TRAILER_REVERSE_CAMERA,
                        mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA));
            }
            mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants
                            .Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA,
                    mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA));
            mVehicleControlsFormatter.notifyStatus(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW,
                    mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW));
            mVehicleControlsFormatter.notifyStatus(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW,
                    mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW));
            mVehicleControlsFormatter.notifyStatus(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW,
                    mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW));
            mVehicleControlsFormatter.notifyStatus(
                    VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW,
                    mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW));
            mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1,
                    mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_1));
            mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2,
                    mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_AUX_CAMERA_2));
            mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW,
                    mMap.get(VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW));
            mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW,
                    mMap.get(VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW));
        }

        //CACSS11006
        mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA,
            mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_FRONT_CAMERA));
        mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA,
            mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_TOP_PLUS_REAR_CAMERA));
        mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA,
            mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_FRONT_CROSS_PATH_CAMERA));
        mVehicleControlsFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA,
            mMap.get(VsmServiceInterfaceConstants.Kind.VEHICLE_REAR_CROSS_PATH_CAMERA));

        exitLog();
    }

    /**
     * @param settingData : Setting Data
     * @brief Method to set radio off delay
     */
    private void setRadioOffDelay(HashMap<Integer, Integer> settingData) {
        entryLog();
        if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                || mUtil.isDT25()) {
            mVehicleCpuComManager.sendCommand(new MainStatusChangeNotification(VsmServiceInterfaceConstants
                .Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY, settingData
                .get(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY)));
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "EOPD Kind - "
                + settingData
                .get(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY));

        } else {
            mVehicleCpuComManager.sendCommand(new MainStatusChangeNotification(VsmServiceInterfaceConstants
                .Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY, settingData.get(VsmServiceInterfaceConstants
                .Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY)));
            mLoggerInstance.info(VehicleServiceLogId
                    .VEHICLE_SERVICE_RADIO_OFF_DELAY_DEFAULT_VALUE,
                new Integer[]{VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                    settingData.get(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY)});

        }

        exitLog();
    }

    /**
     * @param settingData : Setting Data
     * @param uri         : Uri data
     * @brief Method to insert all the data in DB.
     */
    private void insertAllDataInDb(HashMap<Integer, Integer> settingData, Uri uri) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.PA_INSERT_ALL_DATA);
        mUtil.setPropertyValueMap(settingData);
        ContentValues[] contentValues = new ContentValues[settingData.size()];
        Iterator it = settingData.entrySet().iterator();
        int i = 0;
        while (it.hasNext()) {
            Map.Entry pairs = (Map.Entry) it.next();
            contentValues[i] = new ContentValues();
            contentValues[i].put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                String.valueOf(pairs.getKey()));
            contentValues[i].put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE,
                String.valueOf(pairs.getValue()));

            int kind = (int) pairs.getKey();
            if (mSubCmdMap.containsKey(kind) && mSubCmdMap.get(kind)
                    != VCpuCommands.SUBCMD_MAIN_STATUS_CHANGE_NOTIFICATION
                    && !mUtil.isPNetArchitecture()) {
                if (kind == VsmServiceInterfaceConstants.Kind.UNITS_SPEED) {
                    TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                            "PAM insertAllDataInDb fillData kind: " + kind + ",value: "
                                    + settingData.get(kind));
                }
                mTelematicProfileData.fillData(kind, settingData.get(kind));
            } else if (!isVehicleControlShortcutProperty(kind)
                    && kind != VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4
                    && kind != VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3
                    && kind != VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1
                    && kind != VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER
                    && kind != VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS
                    && kind != VsmServiceInterfaceConstants.Kind.BLIND_SPOT_ALERT_WARNING_POPUP
                    && kind != VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER
                    && kind != VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER
                    && kind != VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT
                    && kind != VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP
                    && !mUtil.isIpcVehicleSetup2Kind(kind)) {
                if ((!mUtil.isPNetArchitecture()) || (mUtil.isPNetArchitecture()
                        && !mSubCmdMapPnet.containsKey(kind))) {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "kind "
                        + kind + " settingData.get(kind): "
                        + settingData.get(kind));
                    mVsmFormatter.updateSettingDetails(kind, settingData.get(kind));
                    mVsmFormatter.notifyStatus(kind, settingData.get(kind));
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "VSM notifyStatus insertAllDataInDb");
                }

            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "Non Vsm Kind - "
                    + pairs.getKey());
            }

            i++;
        }
        if (mContext != null) {
            mContext.getContentResolver().bulkInsert(uri, contentValues);
            mLoggerInstance.info(VehicleServiceLogId.PA_INSERT_ALL_DATA_ADDED);
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "Context is null");
        }
        exitLog();
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief When setting value change, it will update to personal account database after
     *     getting notify from CAN
     */
    public void setDataToPersonalAccountDb(int settingId, int settingValue) {
        entryLog();
        if (settingId < 1500 || isExceptionalSettingsId(settingId)) {
            insertDataIntoDb(settingId, settingValue);
        }
        exitLog();
    }

    /**
     * @param settingsId : integer value
     * @return : boolean value
     * @brief : This method is used to find the exceptional settings id that need to store in db.
     */
    private boolean isExceptionalSettingsId(int settingsId) {
        boolean isExceptional = false;
        if (settingsId == VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS_SHORTCUT
            || settingsId == VsmServiceInterfaceConstants.Kind.VEHICLE_CAMERA_TAB
            || settingsId == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_POWER_SIDE_STEP_SHORTCUT
            || settingsId == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_THIRD_ROW_HEADREST_SHORTCUT
            || settingsId == VsmServiceInterfaceConstants.Kind.VEHICLE_CONTROLS_BED_LOWERING_MODE_SHORTCUT
            || settingsId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_REVERSE_CAMERA
            || settingsId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA
            || settingsId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_FRONT_VIEW
            || settingsId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_REAR_VIEW
            || settingsId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_LEFT_VIEW
            || settingsId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_360_SURROUND_VIEW_CAMERA_RIGHT_VIEW
            || settingsId == VsmServiceInterfaceConstants.Kind.LEFT_MIRROR_VIEW
            || settingsId == VsmServiceInterfaceConstants.Kind.RIGHT_MIRROR_VIEW
            || settingsId == VsmServiceInterfaceConstants.Kind.UNIT_SET) {
            isExceptional = true;
        } else {

            isExceptional = false;
        }
        return isExceptional;
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief When setting value change, it will update to personal account database after
     *     getting notify from CAN
     */
    public void setComfortSeatsDataToPersonalAccountDb(int settingId, int settingValue) {
        entryLog();
        insertDataIntoDb(settingId, settingValue);
        exitLog();
    }

    /**
     * @brief Update Comfort Seats value in CAN when there is a account switched.
     */
    public void updateComfortSeatsOnAccountChange() {
        entryLog();
        final Uri contentUri = Uri.parse(PersonalAccountSettingConstants.URI);
        mComfortFunctionValueMap = ComfortSeatCache.getInstance().getComfortSeatCacheMap();
        setDefaultShortcutIds();
        int kind;
        for (HashMap.Entry<Integer, Integer> settingEntry : mComfortFunctionValueMap.entrySet()) {
            kind = settingEntry.getKey();
            if (mContext != null && isComfortShortcutFeatureKind(settingEntry.getKey())) {
                Cursor c = mContext.getContentResolver().query(contentUri, null, null,
                    new String[]{settingEntry.getKey().toString()}, null);
                if (c != null) {
                    if (c.getCount() < 1) {
                        setComfortSeatsDataToPersonalAccountDb(kind, mComfortFunctionValueMap.get(kind));
                        if (mComfortSeatFormatter != null && mComfortFunctionValueMap.containsKey(kind)) {
                            if (isComfortSeatShortcutKind(kind)) {
                                mComfortSeatFormatter.notifyStatus(kind, mComfortFunctionValueMap.get(kind));
                            }
                        }

                    } else if (c.moveToFirst()) {
                        do {
                            int value;
                            try {
                                value = Integer.parseInt(c.getString(c.getColumnIndex(
                                    PersonalAccountListenerConstants.COLUMN_DATA_VALUE)));
                            } catch (NullPointerException e) {
                                TraceLog.exceptionLog(VehicleServiceConstants.TAG, e);
                                value = ComfortSeatServiceConstants.INVALID_INT_VALUE;
                            }

                            if (mComfortSeatFormatter != null && mComfortFunctionValueMap.containsKey(kind)) {
                                if (isComfortSeatShortcutKind(kind)) {
                                    mComfortSeatFormatter.notifyStatus(kind, value);
                                }
                            }

                        } while (c.moveToNext());
                    } else {
                        TraceLog.log(Log.INFO, ComfortSeatServiceConstants.COMFORT_SEAT_TAG,
                            "NOT EXPECTED VALUE ");
                    }
                }

                if (c != null) {
                    c.close();
                }
            }
        }

        exitLog();
    }

    /**
     * @brief Method to initialise shortcut id
     */
    private void setDefaultShortcutIds() {
        if (mComfortFunctionValueMap != null && !mComfortFunctionValueMap.isEmpty()) {
            mComfortFunctionValueMap.put(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT,
                ComfortSeatServiceConstants.INVALID_INT_VALUE);
            mComfortFunctionValueMap.put(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT,
                ComfortSeatServiceConstants.INVALID_INT_VALUE);
            mComfortFunctionValueMap.put(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT,
                ComfortSeatServiceConstants.INVALID_INT_VALUE);
            mComfortFunctionValueMap.put(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT,
                ComfortSeatServiceConstants.INVALID_INT_VALUE);
            mComfortFunctionValueMap.put(ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL,
                ComfortSeatServiceConstants.INVALID_INT_VALUE);
        }
    }

    /**
     * @param featureId : Feature ID
     * @brief Method to check Shortcut feature.
     */
    private boolean isComfortShortcutFeatureKind(int featureId) {
        return featureId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_HEATED_SEAT
            || featureId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.DRIVER_VENTED_SEAT
            || featureId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_HEATED_SEAT
            || featureId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.PASSENGER_VENTED_SEAT
            || featureId == ComfortSeatInterfaceConstants.ComfortShortCutFeatureId.HEATED_STEERING_WHEEL;
    }


    /**
     * @param settingId    : Property Id
     * @param settingValue : Property Value
     * @brief Method to store data in DB.
     */
    private void insertDataIntoDb(int settingId, int settingValue) {
        entryLog();
        checkTouchScreenBeepStatus(settingId, settingValue);

        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PERSONALACCOUNT_SETTING_ID,
            settingId);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PERSONALACCOUNT_SETTING_VALUE,
            settingValue);
        final Uri contentUri = Uri.parse(PersonalAccountSettingConstants.URI);
        ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
            String.valueOf(settingId));
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE,
            String.valueOf(settingValue));

        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PERSONALACCOUNT_DB_CONTENTVALUES,
            contentValues.toString());
        TraceLog.log(Log.INFO, "Comfort_Settings", "COLUMN_DATA_KEY:" + settingId + ",Value:" + settingValue);
        if (mContext != null) {
            int retValue = mContext.getContentResolver().update(contentUri, contentValues,
                null, null);
            TraceLog.log(Log.INFO, "Comfort_settings", "Insert return value:" + retValue);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PERSONALACCOUNT_DB_UPDATED_STATUS, retValue);
        }
        exitLog();
    }

    /**
     * @param settingId    : setting id
     * @param settingValue : setting value
     * @brief Enable or disable TouchScreenBeep based on status
     */
    private void checkTouchScreenBeepStatus(int settingId, int settingValue) {
        entryLog();
        if (settingId == VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP) {
            if (mContext != null) {
                if (settingValue == VsmServiceConstants.TouchScreenBeep.OFF) {
                    Settings.System.putInt(mContext.getContentResolver(), Settings.System
                        .SOUND_EFFECTS_ENABLED, VsmServiceConstants.TouchScreenBeep.ON);
                } else if (settingValue == VsmServiceConstants.TouchScreenBeep.ON) {
                    Settings.System.putInt(mContext.getContentResolver(), Settings.System
                        .SOUND_EFFECTS_ENABLED, VsmServiceConstants.TouchScreenBeep.OFF);

                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "NOT EXPECTED VALUE : " + settingValue);
                }
            }
        }
        exitLog();
    }

    /**
     * @return account name
     * @brief Method to return the Account Name received from Personal Account.
     */
    public String getAccountName() {
        if (mAccountName.equalsIgnoreCase("")) {
            mAccountName = Utils.getStringResource(mContext, VehicleServiceConstants.PopupConstant
                .PROFILE_DEFAULT_ACCOUNT_NAME);
        }
        return mAccountName;
    }


    /**
     * @return account name
     * @brief Method to return the Account Id received from Personal Account.
     */
    public int getAccountId() {
        entryLog();
        try {
            if (mPersonalAccUtilServiceInterface != null) {
                mAccountId = mPersonalAccUtilServiceInterface.getActiveAccountId();
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, " mPersonalAccUtilServiceInterface is null");
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        exitLog();
        return mAccountId;
    }


    /**
     * @return array of language id's
     * @brief Method to return the language list ids received from Personal Account.
     */
    public int[] getLanguageIds() {
        entryLog();
        log(Log.INFO, VehicleServiceConstants.TAG, GET_LANGUAGE_ID
            + Arrays.toString(mLanguageIds));
        mLoggerInstance.info(VehicleServiceLogId
            .SYS_PERSONAL_GET_LANGUAGE_ID_ARRAY, Arrays.toString(mLanguageIds));
        if (mLanguageIds.length == VehicleServiceConstants.DEFAULT_INT_VALUE
            && mIPersonalAccountVehicleInterface != null) {
            log(Log.INFO, VehicleServiceConstants.TAG, GET_LANGUAGE_ID
                + "mLanguageIds size " + mLanguageIds.length);


            try {
                mIPersonalAccountListenerService.registerCallBackForVehicleModule(mPersonalAccountVehicleListener);

                mLanguageIds = mIPersonalAccountVehicleInterface.getTextLanguagetSet();
                log(VehicleServiceConstants.TAG, "Text languages list" + Arrays.toString(mLanguageIds));

                mLoggerInstance.info(VehicleServiceLogId
                    .VEHICLE_SERVICE_TEXT_LANGUAGE_LIST, Arrays.toString(mLanguageIds));

                mAdditionalLanguageIds = mIPersonalAccountVehicleInterface.getAdditionalLanguagetSet();

                log(VehicleServiceConstants.TAG, "Additional languages list" + Arrays.toString(mAdditionalLanguageIds));
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_ADDITIONAL_LANGUAGE_LIST);

                mInitialLanguageIdFromPersonalAccount = mIPersonalAccountVehicleInterface.getDefaultTextLanguage();

                log(VehicleServiceConstants.TAG, "default language" + mInitialLanguageIdFromPersonalAccount);
                mLoggerInstance.info(VehicleServiceLogId
                    .VEHICLE_SERVICE_DEFAULT_LANGUAGE, mInitialLanguageIdFromPersonalAccount);

            } catch (RemoteException e) {
                mLoggerInstance.warn(VehicleServiceLogId
                    .SYS_PERSONAL_GET_LANGUAGE_ID_EXCEPTION, e.getMessage());
                TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
            }
        } else {
            log(Log.INFO, VehicleServiceConstants.TAG, GET_LANGUAGE_ID
                + "mLanguageIds size " + mLanguageIds.length);
            log(Log.INFO, VehicleServiceConstants.TAG, GET_LANGUAGE_ID
                + "mIPersonalAccountVehicleInterface " + mIPersonalAccountVehicleInterface);
            mLoggerInstance.warn(VehicleServiceLogId
                .SYS_PERSONAL_GET_LANGUAGE_ID_PA_INTERFACE_NULL, "IPersonalAccountVehicleInterface "
                + mIPersonalAccountVehicleInterface);
        }
        exitLog();
        return mLanguageIds.clone();
    }

    /**
     * @return default language id.
     * @brief Method to return default language.
     */
    public int getDefaultLanguageIds() {
        entryLog();
        try {
            if (mIPersonalAccountVehicleInterface != null) {
                mInitialLanguageIdFromPersonalAccount = mIPersonalAccountVehicleInterface.getDefaultTextLanguage();
            }
        } catch (RemoteException e) {
            mLoggerInstance.warn(VehicleServiceLogId
                .SYS_PERSONAL_GET_LANGUAGE_ID_EXCEPTION, e.getMessage());
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
        }
        exitLog();
        return mInitialLanguageIdFromPersonalAccount;
    }

    /**
     * @return array of additional language id's
     * @brief Method to return the additional language list ids received from Personal Account.
     */
    public int[] getmAdditionalLanguageIds() {
        entryLog();
        exitLog();
        return mAdditionalLanguageIds.clone();
    }

    /**
     * @return byte array values.
     * @brief To get PersonalAccount Data.
     */
    public int[] getPersonalAccData() {
        int[] data = null;
        try {
            if (mPersonalAccUtilServiceInterface != null) {
                data = mPersonalAccUtilServiceInterface.getPersonalAccountDataValues();
                mLoggerInstance.debug(VehicleServiceLogId.SYS_PERSONAL_GET_ACCOUNT_DATA,
                    new Integer[]{data[IpcManagerConstants.PersonalAccData.PROFILE_NUMBER],
                        data[IpcManagerConstants.PersonalAccData.PROFILE_SAVE_RECALL],
                        data[IpcManagerConstants.PersonalAccData.CLEAR_PERSONAL_DATA],
                        data[IpcManagerConstants.PersonalAccData.RETSORE_DEFAULT_SETTING]});
            }
        } catch (RemoteException e) {
            TraceLog.exceptionLog(HvacServiceConstants.TAG, e);
            mLoggerInstance.warn(VehicleServiceLogId.SYS_PERSONAL_GET_ACCOUNT_DATA_ERR,
                e.getMessage());
        }
        return data;
    }

    /**
     * @param kind : Kind
     * @return int : return particuler kind value from DB.
     * @brief Method to get the particular kind
     */
    public int getParticularKindValue(int kind) {
        int kindValue = VsmServiceInterfaceConstants.INVALID_VALUE;
        final Uri contentUri = Uri.parse(PersonalAccountSettingConstants.URI);
        Cursor c = mContext.getContentResolver().query(contentUri, null, null,
            null, null);
        if (mContext != null) {

            if (c != null) {
                if ((c.moveToFirst())) {
                    do {
                        int value = Integer.parseInt(c.getString(c.getColumnIndex(
                            PersonalAccountListenerConstants.COLUMN_DATA_VALUE)));
                        int key = Integer.parseInt(c.getString(c.getColumnIndex(
                            PersonalAccountListenerConstants.COLUMN_DATA_KEY)));
                        if (key == VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION
                            || key == VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION) {
                            kindValue = value;
                        }
                    } while (c.moveToNext());
                }
            }
        }
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, " getParticularKindValue: setting ID : "
            + kind + " values : " + kindValue);
        return kindValue;
    }

    /**
     * @brief Method to get the particular value
     * @param kind : Kind
     * @return int : return particuler kind value from DB.
     */
    public int getValueOfSettingsFromDb(int kind) {
        TraceLog.entryLog();
        final Uri contentUri = Uri.parse(PersonalAccountSettingConstants.URI);
        int value = INVALID_INT_VALUE;
        if (mContext != null) {
            Cursor c = mContext.getContentResolver().query(contentUri, null, null,
                    new String[]{String.valueOf(kind)}, null);
            if (c != null) {
                if ((c.moveToFirst())) {
                    do {
                        value = Integer.parseInt(c.getString(c.getColumnIndex(
                                PersonalAccountListenerConstants.COLUMN_DATA_VALUE)));
                    } while (c.moveToNext());
                }
            } else {
                value = INVALID_INT_VALUE;
            }
        } else {
            mLoggerInstance.info(VehicleServiceLogId
                    .VEHICLE_SRV_CONNECTED_PROFILE_CONTEXT_NULL);
        }
        TraceLog.exitLog();
        return value;
    }


    /**
     * @brief  Method to send telematic setting 2 request
     */
    public void sendTelematic2Request() {
        entryLog();
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "sendTelematic2Request : "
                + mTelematic2SettingTimer.isRunning());
        if (mTelematic2SettingTimer.isRunning()) {
            mTelematic2SettingTimer.stop();
        }
        TelematicProfileData telematicProfileData = new TelematicProfileData(VsmServiceManager
                .getInstance().getTelemtaicSettingReq());
        mIsWaitForTelematic2Ack = false;
        int vehicleModel = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        if (mTelematicProfileData.getTelematic2DataByte() != null && (!mTelematicProfileData
                .equals(telematicProfileData))) {
            if (vehicleModel != VsmServiceInterfaceConstants.VehicleModel.TORO_MCA
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.RENEGADE) {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "sendTelematic2Request send request");
                mIpcInterfaceManager.setTelematicSettingStatusRequest(IpcManagerConstants
                        .RequestType.TELEMATIC_REQ_2, mTelematicProfileData.getTelematic2DataByte());
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "sendTelematic2Request - othern car model");
            }
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "sendTelematic2Request - No changes");
        }
        exitLog();
    }

    /**
     * @brief  Method to send telematic setting 3 request
     */
    public void sendTelematic3Request() {
        entryLog();
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "sendTelematic3Request : "
                + mTelematic3SettingTimer.isRunning());
        if (mTelematic3SettingTimer.isRunning()) {
            mTelematic3SettingTimer.stop();
        }
        mIsWaitForTelematic3Ack = false;
        TelematicProfileData telematicProfileData = new TelematicProfileData(VsmServiceManager
                .getInstance().getTelemtaicSettingReq());
        int vehicleModel = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        if (mTelematicProfileData.getTelematic3DataByte() != null && (!mTelematicProfileData
                .equals(telematicProfileData))) {
            if (vehicleModel != VsmServiceInterfaceConstants.VehicleModel.TORO_MCA
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.RENEGADE
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.BEV
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.DUCATO
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.TIPO
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.B_UV
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.FASTBACK
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.D_UV) {

                mIpcInterfaceManager.setTelematicSettingStatusRequest(IpcManagerConstants
                        .RequestType.TELEMATIC_REQ_3, mTelematicProfileData.getTelematic3DataByte());
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "sendTelematic3Request - othern car model");
            }
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "sendTelematic3Request - No changes");
        }
        exitLog();
    }

    /**
     * @brief  Method to send telematic setting 4 request
     */
    public void sendTelematic4Request() {
        entryLog();
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "sendTelematic4Request : "
                + mTelematic4SettingTimer.isRunning());
        if (mTelematic4SettingTimer.isRunning()) {
            mTelematic4SettingTimer.stop();
        }
        mIsWaitForTelematic4Ack = false;
        TelematicProfileData telematicProfileData = new TelematicProfileData(VsmServiceManager
                .getInstance().getTelemtaicSettingReq());
        int vehicleModel = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        if (mTelematicProfileData.getTelematic4DataByte() != null && (!mTelematicProfileData
                .equals(telematicProfileData))) {
            if (vehicleModel != VsmServiceInterfaceConstants.VehicleModel.TORO_MCA
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.RENEGADE
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.BEV
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.DUCATO
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.TIPO
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.B_UV
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.FASTBACK
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.D_UV
                    && vehicleModel != VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {
                mIpcInterfaceManager.setTelematicSettingStatusRequest(IpcManagerConstants
                        .RequestType.TELEMATIC_REQ_4, mTelematicProfileData.getTelematic4DataByte());
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "sendTelematic4Request - othern car model");
            }
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "sendTelematic4Request - No changes");
        }
        exitLog();
    }


    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief Method to send CFG Request Request on Profile switch
     */
    private void sendCfgSettingsRequestOnProfileSwitch(int settingId, int settingValue) {
        entryLog();
        CfgRqSettingReq cfgRqSettingReq = new CfgRqSettingReq();
        cfgRqSettingReq.setCfgFeature(mCfgFeatureIdMap.get(settingId).byteValue());
        if (mUtil.isCfgSetRequired(settingId)) {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                "CFGREQ_settingId" + settingId + "settingValue" + settingValue);
            cfgRqSettingReq.setCfgStatRq(CpuComServiceConstants.CfgStatRq.CFG_SPEC);
            cfgRqSettingReq.setCfgSet((byte) settingValue);
        } else {
            cfgRqSettingReq.setCfgStatRq((byte) settingValue);
            cfgRqSettingReq.setCfgSet(CpuComServiceConstants.CfgStatRq.CFG_DEF);
        }
        CfgRqSettingRequest cfgRqSettingRequest = new CfgRqSettingRequest(cfgRqSettingReq);
        mVehicleCpuComManager.sendCommand(cfgRqSettingRequest);
        TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "cfgRqSettingRequest sent");
        exitLog();
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief Method to send CFG Request Request
     */
    private void sendCfgUnitSettingsRequest(int settingId, int settingValue) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SET_TELEMATIC4_REQ,
            new Integer[]{settingId, settingValue});

        CfgRqSettingReq cfgRqSettingReq = new CfgRqSettingReq();
        cfgRqSettingReq.setCfgFeature(Integer.valueOf(CfgFeatureConstants.CfgFeatureId.CFG_UNIT_SET).byteValue());
        if (mUtil.isCfgSetRequired(settingId)) {
            cfgRqSettingReq.setCfgStatRq(CpuComServiceConstants.CfgStatRq.CFG_SPEC);
            cfgRqSettingReq.setCfgSet((byte) settingValue);
        } else {
            cfgRqSettingReq.setCfgStatRq((byte) settingValue);
            cfgRqSettingReq.setCfgSet(CpuComServiceConstants.CfgStatRq.CFG_DEF);
        }
        CfgRqSettingRequest cfgRqSettingRequest = new CfgRqSettingRequest(cfgRqSettingReq);
        mVehicleCpuComManager.sendCommand(cfgRqSettingRequest);
        exitLog();
    }

    /**
     * @return true -if CFG_REQ needs to be sent, false -otherwise
     * @brief Method to check if CFG_REQ Feature is available
     */
    public boolean isCfgReqFeatureAvailable(int kind) {
        entryLog();
        boolean isCfgPresent;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.UNITS_SPEED:
            case VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE:
            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:
            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:
            case VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE:
            case VsmServiceInterfaceConstants.Kind.HP_UNITS:
            case VsmServiceInterfaceConstants.Kind.TORQUE_UNIT:

                isCfgPresent = !FeatureSetServiceManager.getInstance()
                    .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.UNIT_SET);
                break;

            case VsmServiceInterfaceConstants.Kind.UNIT_SET:

                isCfgPresent = FeatureSetServiceManager.getInstance()
                    .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.UNIT_SET);
                break;

            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:

                isCfgPresent = FeatureSetServiceManager.getInstance().getVsmIntFeature(VsmServiceInterfaceConstants
                    .Kind.AUTO_ON_DRIVER_COMFORT) > VsmServiceInterfaceConstants.DEFAULT_INT_VALUE;
                break;

            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:

                isCfgPresent = FeatureSetServiceManager.getInstance()
                    .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY);
                break;

            default:
                isCfgPresent = false;
                break;

        }
        exitLog();
        return isCfgPresent;
    }

    /**
     * @brief Method to start Telematic3 Setting Timer
     */
    public void startTelematic3SettingTimer() {
        if (mTelematic3SettingTimer != null) {
            mTelematic3SettingTimer.start();
        }
    }

    /**
     * @brief Method to start Telematic4 Setting Timer
     */
    public void startTelematic4SettingTimer() {
        if (mTelematic4SettingTimer != null) {
            mTelematic4SettingTimer.start();
        }
    }

    /**
     * @brief Method to get isWaitForTelematic2Ack value
     * @return boolean : Returns isWaitForTelematic2Ack.
     */
    public boolean getIsWaitForTelematic2Ack() {
        return mIsWaitForTelematic2Ack;
    }

    /**
     * @brief Method to get isWaitForTelematic3Ack value
     * @return boolean : Returns isWaitForTelematic3Ack.
     */
    public boolean getIsWaitForTelematic3Ack() {
        return mIsWaitForTelematic3Ack;
    }

    /**
     * @brief Method to get isWaitForTelematic4Ack value
     * @return boolean : Returns isWaitForTelematic4Ack.
     */
    public boolean getIsWaitForTelematic4Ack() {
        return mIsWaitForTelematic4Ack;
    }

    /**
     * @brief Method to get isWaitForTelematic5Ack value
     * @return boolean : Returns isWaitForTelematic5Ack.
     */
    public boolean getIsWaitForTelematicFd1Ack() {
        return mIsWaitForTelematicFd1Ack;
    }

    /**
     * @brief  Method to send telematic setting 2 request
     */
    public void sendTelematicFd1Request() {
        entryLog();
        TraceLog.log(Log.INFO, "DT25_PersonalAccountManager", "sendTelematic5Request : "
                + mTelematicFd1SettingTimer.isRunning());
        if (mTelematicFd1SettingTimer.isRunning()) {
            mTelematicFd1SettingTimer.stop();
        }
        mIsWaitForTelematicFd1Ack = false;
        if (mUtil.isDT25()) {
            mIpcInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                    mMap.get(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER));
            mIpcInterfaceManager.setRetryFuelSaverValue(
                    mMap.get(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER));
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "sendTelematic5Request - othern car model");
        }
        exitLog();
    }

    /**
     * @brief Method to check whether we need to update the map with profile Databases value.
     * @return boolean : mIsNeedToUpdateShortcutFromProfile
     */
    public boolean getIsNeedToUpdateShortcutFromProfile() {
        return mIsNeedToUpdateShortcutFromProfile;
    }

    /**
     * @brief Method to set flag for whether we need to update the map with profile Databases value.
     * @param isNeedToUpdateShortcutFromProfile : flag value to set.
     */
    public void setIsNeedToUpdateShortcutFromProfile(boolean isNeedToUpdateShortcutFromProfile) {
        this.mIsNeedToUpdateShortcutFromProfile = isNeedToUpdateShortcutFromProfile;
    }

}
