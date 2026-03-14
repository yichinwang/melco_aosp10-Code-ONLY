/**
 * @file PersonalAccountCloudDataManager.java
 * @brief Class used to get the setting details from cloud and update the settings
 * with new values.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED.
 * @author Binet B
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyConstantPNet;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IpcInterfaceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.constant.PersonalAccountSettingConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CfgRqSettingReq;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.CfgRqSettingRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.IVsmFormatter;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.TelematicSettingReq;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountUtilInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * @brief Class used to get the setting details from cloud and to update the settings
 *     with new values from cloud.
 */
public class PersonalAccountCloudDataManager extends IPersonalAccountConnectedProfileListener
        .Stub implements IPersonalAccountCloudDataManager {

    /**
     * Member variable to store VF module Id.
     */
    private static final int MODULE_ID = PersonalAccountSettingConstants.MODULE_ID;

    /**
     * Member variable to hold the instance on PersonalAccountCloudDataManager.
     */
    private static final PersonalAccountCloudDataManager PERSONAL_ACCOUNT_CLOUD_DATA_MANAGER =
            new PersonalAccountCloudDataManager();

    /**
     * Member variable to hold instance of Context
     */
    private Context mContext;

    /**
     * Member variable to hold the instance on PersonalAccountSettingsManager.
     */
    private PersonalAccountSettingsManager mPersonalAccountSettingsManager;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the instance of profile settings value from cloud
     */
    private HashMap<Integer, Integer> mValidSettingsMap = new HashMap<>();

    /**
     * Member variable to hold the instance of changed settings items from valid settings.
     */
    private HashMap<Integer, Integer> mChangedFromValidSettingsMap = new HashMap<>();


    /**
     * Member variable holds clould profile settings list.
     */
    private ArrayList<Integer> mSettingsList;

    /**
     * Instance of Util.
     */
    private Util mUtil = new Util();

    /**
     * Instance of IPersonalAccountUtilInterface.
     */
    private IPersonalAccountUtilInterface mPersonalAccUtilServiceInterface;

    /**
     * Member variable to store instance of VehicleCpuComManager.
     */
    private VehicleCpuComManager mVehicleCpuComManager;

    /**
     * Member variable to store instance of IVsmFormatter.
     */
    private IVsmFormatter mVsmFormatter;

    /**
     * Instance of CloudSettingItemData.
     */
    private  CloudSettingItemData mCloudSettingItemData;

    /**
     * Member variable to hold the instance of IpcInterfaceManager.
     */
    private IpcInterfaceManager mIpcInterfaceManager;

    /**
     * Member variable to hold response data position.
     */
    private HashMap<Integer, Integer> mSettingResponseDataPosition = new HashMap<>();

    /**
     * Member variable to hold the request command corresponding to the setting id.
     */
    private HashMap<Integer, Integer> mSettingReponseCommand = new HashMap<>();

    /**
     * Member variable holds list of mapping data between property name and corresponding Cfg
     * feature Id.
     */
    private HashMap<Integer, Integer> mCfgFeatureIdCloudSettingsMap = new PropertyConstantPNet()
            .propertyCfgMapCloudSettings();

    /**
     * Member variable holds mapping of setting Id and corresponding response kind.
     */
    private HashMap<Integer, Integer> mSettingResponseKindMap = new HashMap<>();

    /**
     * Member variable to hold changed setting items with valid response.
     */
    private ArrayList<CloudSettingItemData> mChangedCloudSettingItemDataList = new ArrayList<>();

    /**
     * Member variable to hold changed setting items with valid response for DT25.
     */
    private ArrayList<Integer> mChangedCloudSettingListDt25 = new ArrayList<>();

    /**
     * Member variable holds list of mapping data between property name and corresponding Cfg
     * feature Id.
     */
    private HashMap<Integer, Integer> mCfgFeatureIdUnitMap = new PropertyConstantPNet()
            .propertyCfgMapUnitConstant();

    /**
     * Member boolean variable to hold the change status of fuel saver display in cluster settings.
     */
    private boolean mIsFuelSaverSettingChanged = false;


    /**
     * Member variable to hold the instance of Timer used to notify cloud settings value.
     */
    private Timer mCloudProfileSettingTimer = new Timer(VehicleServiceConstants
            .CONNECTED_PROFILE_TIMEOUT) {

        @Override
        public void onTimerStopped() {
            TraceLog.entryLog();
            mCloudProfileSettingTimer.stop();
            if (mCloudSettingItemData != null) {
                sendChangedSettingsRequest();
            } else {
                mLoggerInstance.info(VehicleServiceLogId
                                .VEHICLE_SERVICE_PERSONAL_ACCOUNT_CLOUD_SETTING_DATA_NULL,
                        "onTimerStopped");
            }
            TraceLog.exitLog();
        }
    };


    /**
     * Member variable to hold the instance of Timer used to notify cloud settings value.
     */
    private Timer mTelematicCloudProfileSettingTimer = new Timer(VehicleServiceConstants
            .CONNECTED_PROFILE_TELEMATIC_TIMEOUT) {

        @Override
        public void onTimerStopped() {
            TraceLog.entryLog();
            mTelematicCloudProfileSettingTimer.stop();
            if (mIsFuelSaverSettingChanged) {
                mIpcInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind
                                .FUEL_SAVER_DISPLAY_IN_CLUSTER,
                        mChangedFromValidSettingsMap.get(VsmServiceInterfaceConstants.Kind
                                .FUEL_SAVER_DISPLAY_IN_CLUSTER));
                mChangedFromValidSettingsMap.clear();
                mIsFuelSaverSettingChanged = false;
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Default constructor.
     */
    public PersonalAccountCloudDataManager() {
        TraceLog.entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mPersonalAccountSettingsManager = PersonalAccountSettingsManager.getInstance();
        mVehicleCpuComManager = VehicleCpuComManager.getInstance();
        mSettingsList = cloudProfileSettingsList();
        mIpcInterfaceManager = IpcInterfaceManager.getInstance();
        mSettingReponseCommand = settingResponseCommandMap();
        mSettingResponseKindMap = settingResponseKindMap();
        mSettingResponseDataPosition = settingResponseDataPosition();
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get static instance of PersonalAccountCloudDataManager.
     * @return PersonalAccountCloudDataManager : Instance of PersonalAccountCloudDataManager.
     */
    public static PersonalAccountCloudDataManager getInstance() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return PERSONAL_ACCOUNT_CLOUD_DATA_MANAGER;
    }

    /**
     * @param profilePropertyData : cloud profile data
     * @brief Method used to Notify cloud profile data.
     */
    @Override
    public void notifyProfilePropertyChangeFromCloud(String profilePropertyData) throws RemoteException {
        TraceLog.entryLog();
        boolean isValid = false;
        int kind = 0;
        String value;
        boolean isNotified = false;

        mLoggerInstance.info(VehicleServiceLogId
                .VEHICLE_SRV_CONNECTED_PROPERTY_CHANGE_NOTIFICATION, profilePropertyData);
        clearCloudSettingDetails();
        try {
            if (profilePropertyData != null) {
                JSONObject jsonObject = new JSONObject(profilePropertyData);
                for (int i = 0; i < mSettingsList.size(); i++) {
                    kind = mSettingsList.get(i);
                    value = getValueFromJsonObject(jsonObject, String.valueOf(kind));
                    mLoggerInstance.info(VehicleServiceLogId
                                    .VEHICLE_SRV_CONNECTED_PROFILE_PROPERTY_CHANGE_VALUES,
                            "kind:" + kind + "Value:" + value);
                    if (value != null) {
                        isValid = isValidCloudSettingData(kind, Integer.parseInt(value));
                        if (isValid) {
                            addCloudProfileSettingDetails(kind, Integer.parseInt(value));
                            if (isNotified) {
                                continue;
                            }
                            if (!mValidSettingsMap.isEmpty()
                                    && mPersonalAccUtilServiceInterface != null) {
                                mLoggerInstance.info(VehicleServiceLogId
                                                .VEHICLE_SRV_CONNECTED_PROFILE_NOTIFY_KEY_VALUE_CHANGE,
                                        "isValid:" + isValid);
                                if (!mUtil.isSystemSettingsKindForConnectedProfile(kind)) {
                                    mPersonalAccUtilServiceInterface.notifyKeyValueChange(MODULE_ID, isValid);
                                    isNotified = true;
                                }
                            }
                        }
                    }
                }
            } else {
                mLoggerInstance.info(VehicleServiceLogId
                        .VEHICLE_SRV_CONNECTED_PROFILE_PROFILE_PROPERTY_DATA_NULL);
            }
            if (!mValidSettingsMap.isEmpty()) {
                mChangedFromValidSettingsMap = getChangedSettingFromValidSettingItems();
                mLoggerInstance.info(VehicleServiceLogId
                                .VEHICLE_SRV_CONNECTED_PROFILE_CHANGED_FROM_VALID_SETTINGS_MAP,
                        "ChangedFromValidSettingsMap:" + mChangedFromValidSettingsMap);
                sendChangedSettingsRequest();
            } else {
                if (mPersonalAccUtilServiceInterface != null) {
                    mLoggerInstance.info(VehicleServiceLogId
                            .VEHICLE_SRV_CONNECTED_PROFILE_NO_VALID_KEYS, isValid);
                    mPersonalAccUtilServiceInterface.notifyKeyValueChange(MODULE_ID, isValid);

                } else {
                    mLoggerInstance.info(VehicleServiceLogId
                            .VEHICLE_SRV_PERSONAL_ACCOUNT_UTIL_SERVICE_INTERFACE_NULL, isValid);
                }
            }
        } catch (JSONException e) {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_CONNECTED_PROFILE_JSON_EXCEPTION,
                    e.getMessage());
        } catch (RemoteException e) {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_CONNECTED_PROFILE_REMOTE_EXCEPTION,
                    e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register callback for cloud profile data.
     * @param context : Instance of Context.
     */
    @Override
    public void registerCallbackForCloudProfileData(Context context) {
        TraceLog.entryLog();
        try {
            if (mPersonalAccountSettingsManager == null) {
                mPersonalAccountSettingsManager = PersonalAccountSettingsManager.getInstance();
            }
            if (mPersonalAccountSettingsManager
                    .getIPersonalAccountListenerService() != null) {
                mLoggerInstance.info(VehicleServiceLogId
                        .VEHICLE_SRV_CONNECTED_PROFILE_REGISTER, "registerCallbackForCloudProfileData");
                mContext = context;
                mPersonalAccountSettingsManager
                        .getIPersonalAccountListenerService().registerCallBackForCloudData(this);
                mPersonalAccUtilServiceInterface = mPersonalAccountSettingsManager
                        .getIPersonalAccountListenerService()
                        .registerUtilInterfaces();
            }
        } catch (RemoteException e) {
            mLoggerInstance.warn(VehicleServiceLogId
                    .VEHICLE_SRV_CONNECTED_PROFILE_REMOTE_EXCEPTION, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister callback for cloud profile data.
     */
    @Override
    public void unregisterCallbackForCloudProfileData() {
        TraceLog.entryLog();
        try {
            if (mPersonalAccountSettingsManager == null) {
                mPersonalAccountSettingsManager = PersonalAccountSettingsManager.getInstance();
            }
            if (mPersonalAccountSettingsManager
                    .getIPersonalAccountListenerService() != null) {
                mLoggerInstance.info(VehicleServiceLogId
                        .VEHICLE_SRV_PERSONAL_ACCOUNT_UNREGISTER_CALLBACK_FOR_CLOUD_DATA);
                mPersonalAccountSettingsManager
                        .getIPersonalAccountListenerService().unregisterCallbackForCloudData(this);
            }
        } catch (RemoteException e) {
            mLoggerInstance.warn(VehicleServiceLogId
                    .VEHICLE_SRV_CONNECTED_PROFILE_REMOTE_EXCEPTION, e.getMessage());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add changed settings details to list.
     * @param cloudSettingItemData  : instance of CloudSettingItemData.
     */
    @Override
    public void addResponseReceivedCloudSettingDetails(CloudSettingItemData cloudSettingItemData) {
        TraceLog.entryLog();
        if (cloudSettingItemData != null) {
            mChangedCloudSettingItemDataList.add(cloudSettingItemData);
        } else {
            mLoggerInstance.info(VehicleServiceLogId
                            .VEHICLE_SERVICE_PERSONAL_ACCOUNT_CLOUD_SETTING_DATA_NULL,
                    "addResponseReceivedCloudSettingDetails");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to add changed settings details to list.
     * @param kind  : Changed settings id.
     */
    @Override
    public void addResponseReceivedCloudSettingsForDT25(int kind) {
        TraceLog.entryLog();
        mChangedCloudSettingListDt25.add(kind);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for getting the CloudSettingItemData instance.
     * @return Cloud setting item details : CloudSettingItemData instance.
     */
    @Override
    public CloudSettingItemData getCloudSettingDetails() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCloudSettingItemData;
    }

    /**
     * @brief Method for getting cloud setting timer status.
     * @return timer status : boolean type.
     */
    @Override
    public boolean isCloudSettingTimerRunning() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mCloudProfileSettingTimer.isRunning();
    }

    /**
     * @brief Method for getting cloud setting timer status.
     * @return timer status : boolean type.
     */
    @Override
    public boolean isTelematicCloudSettingTimerRunning() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mTelematicCloudProfileSettingTimer.isRunning();
    }


    /**
     * @brief Method to stop cloud setting timer.
     */
    @Override
    public void stopCloudSettingTimer() {
        TraceLog.entryLog();
        mCloudProfileSettingTimer.stop();
        if (mCloudSettingItemData != null) {
            sendChangedSettingsRequest();
        } else {
            mLoggerInstance.info(VehicleServiceLogId
                            .VEHICLE_SERVICE_PERSONAL_ACCOUNT_CLOUD_SETTING_DATA_NULL,
                    "stopCloudSettingTimer");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for adding Listener.
     * @param listener : Object of IVsmFormatter.
     */
    public void addPersonalAccountCloudDataListener(IVsmFormatter listener) {
        TraceLog.entryLog();
        mVsmFormatter = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify the changed settings value from data base.
     * @param type : Profile property change type.
     */
    @Override
    public void notifyProfilePropertyChanges(int type) throws RemoteException {
        TraceLog.entryLog();
        int value;
        mLoggerInstance.info(VehicleServiceLogId
                .VEHICLE_SRV_CONNECTED_PROFILE_CLOUD_SETTING_DATA, type);
        if (type == PersonalAccountSettingConstants.CLOUD_ACCOUNT_DATA_LOADED) {
            if (mUtil.isDT25()) {
                for (int i = 0; i < mChangedCloudSettingListDt25.size(); i++) {
                    value = getValueOfSettingsFromDb(mChangedCloudSettingListDt25.get(i));
                    mVsmFormatter.notifyStatus(mChangedCloudSettingListDt25.get(i), value);
                }
            } else {
                for (int i = 0; i < mChangedCloudSettingItemDataList.size(); i++) {
                    value = getValueOfSettingsFromDb(mChangedCloudSettingItemDataList.get(i).getKind());
                    mVsmFormatter.notifyStatus(mChangedCloudSettingItemDataList.get(i).getKind(), value);
                }
            }
            clearCloudSettingDetails();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to clear cloud setting details.
     */
    private void clearCloudSettingDetails() {
        TraceLog.entryLog();
        mValidSettingsMap.clear();
        mChangedFromValidSettingsMap.clear();
        mChangedCloudSettingItemDataList.clear();
        if (mUtil.isDT25()) {
            mChangedCloudSettingListDt25.clear();
        } else {
            mCloudSettingItemData = null;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the key value.
     * @param jsonObject : Json object
     * @param key     : key
     * @return String : value of kind
     */
    private String getValueFromJsonObject(JSONObject jsonObject, String key) {
        TraceLog.entryLog();
        String value;
        if (jsonObject.isNull(key)) {
            value = null;
        } else {
            value = jsonObject.optString(key, null);
        }
        TraceLog.exitLog();
        return value;
    }


    /**
     * @brief Method to send request for changed setting id's.
     */
    private void sendChangedSettingsRequest() {
        TraceLog.entryLog();
        TelematicSettingReq telematicSettingReq = mVsmFormatter.getTelematicSettingReq();
        if (!mChangedFromValidSettingsMap.isEmpty()) {
            for (Integer kind : mChangedFromValidSettingsMap.keySet()) {
                if (mUtil.isDT25()) {
                    if (kind != VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER) {
                        telematicSettingReq = dt25TelematicSettingRequest(kind, mChangedFromValidSettingsMap
                                .get(kind), telematicSettingReq);
                    }
                } else {
                    if (!mUtil.isSystemSettingsKindForConnectedProfile(kind)) {
                        mCloudSettingItemData = new CloudSettingItemData(kind, mChangedFromValidSettingsMap
                                .get(kind), mSettingResponseKindMap.get(kind), mSettingReponseCommand
                                .get(kind), mSettingResponseDataPosition.get(kind),
                                mCfgFeatureIdCloudSettingsMap.get(kind),
                                false);
                        if (kind == VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE
                                || kind == VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION
                                || kind == VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE
                                || kind == VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE
                                || kind == VsmServiceInterfaceConstants.Kind.UNITS_SPEED
                                || kind == VsmServiceInterfaceConstants.Kind.HP_UNITS
                                || kind == VsmServiceInterfaceConstants.Kind.TORQUE_UNIT) {
                            sendCfgUnitSettingsRequest(kind, VsmServiceConstants.THIRD_INDEX);
                        }
                        sendCfgCloudSettingsRequest(mCloudSettingItemData);
                        mChangedFromValidSettingsMap.remove(kind);
                    }
                    return;
                }
            }
            if (mUtil.isDT25()) {
                boolean isChangedSettingsMapContainsFuelSaver = mChangedFromValidSettingsMap
                        .containsKey(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER);

                if (((mChangedFromValidSettingsMap.size() == VehicleServiceConstants
                        .CONNECTED_PROFILE_CHANGED_SETTINGS_MAP_SIZE_ONE)
                        && !isChangedSettingsMapContainsFuelSaver) || mChangedFromValidSettingsMap
                        .size() > VehicleServiceConstants.CONNECTED_PROFILE_CHANGED_SETTINGS_MAP_SIZE_ONE) {
                    mIpcInterfaceManager.setTelematicSettingStatusRequest(IpcManagerConstants
                                    .RequestType.TELEMATIC_REQ_1,
                            mVsmFormatter.getByteArrayForTelematicRequestForDT25(telematicSettingReq));
                    mTelematicCloudProfileSettingTimer.start();
                }
                if (isChangedSettingsMapContainsFuelSaver) {
                    if (!isTelematicCloudSettingTimerRunning()) {
                        mIpcInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind
                                        .FUEL_SAVER_DISPLAY_IN_CLUSTER,
                                mChangedFromValidSettingsMap.get(VsmServiceInterfaceConstants.Kind
                                        .FUEL_SAVER_DISPLAY_IN_CLUSTER));
                        mChangedFromValidSettingsMap.clear();
                    } else {
                        mIsFuelSaverSettingChanged = true;
                        return;
                    }
                } else {
                    mChangedFromValidSettingsMap.clear();
                }
            }
        } else {
            notifyCloudSettingChangeStatus();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the telematic setting request for settings with value change.
     * @param settingId : Settings id.
     * @param settingValue : Settings value.
     */
    private TelematicSettingReq dt25TelematicSettingRequest(int settingId, int
            settingValue, TelematicSettingReq telematicSettingReq) {

        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.UNITS_SPEED:
                telematicSettingReq.setSpeedUnit(mUtil. getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind.UNITS));
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE:
                telematicSettingReq.setDistanceUnit(mUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind.UNITS));
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:
                telematicSettingReq.setConsumptionUnit(mUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind.UNITS));
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:
                telematicSettingReq.setTyrePressureUnit((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE:
                telematicSettingReq.setTemperatureUnit((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.HP_UNITS:
                telematicSettingReq.setHpUnit((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.TORQUE_UNIT:
                telematicSettingReq.setTorqueUnit(mUtil. getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind.UNITS));
                break;

            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
                telematicSettingReq.setAutoOnComfort(mUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind
                                .SEATS_COMFORT));
                telematicSettingReq.setRemStNrmlStEnbl(mUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind
                                .SEATS_COMFORT));
                break;

            case VsmServiceInterfaceConstants.Kind.LANGUAGE:
                telematicSettingReq.setLanguage(mUtil.getCpuComServicePropertyConstant(
                        settingId, settingValue, VsmServiceInterfaceConstants.Kind.LANGUAGE));
                break;

            case VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24:
                telematicSettingReq.setHourMode((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER:
                telematicSettingReq.setPhoneRepetition((byte) mUtil
                        .getActualValue(VsmServiceInterfaceConstants.Kind
                                .DISPLAY_PHONE_REPETITION, settingValue));
                break;

            default:
                break;
        }
        return telematicSettingReq;
    }


    /**
     * @brief Method to add valid cloud settings details to map.
     * @param kind : Settings id.
     * @param value : Settings value.
     */
    private void addCloudProfileSettingDetails(int kind, int value) {
        TraceLog.entryLog();
        mValidSettingsMap.put(kind, value);
        TraceLog.exitLog();
    }

    /**
     * @brief method used to notify changed settings status to PA service.
     */
    public void notifyCloudSettingChangeStatus() {
        TraceLog.entryLog();
        int updateStatus = PersonalAccountSettingConstants.NO_CHANGE;
        if (!mChangedCloudSettingItemDataList.isEmpty() || !mChangedCloudSettingListDt25.isEmpty()) {
            updateStatus = PersonalAccountSettingConstants.UPDATE_SUCCEED;
        }
        try {
            if (mPersonalAccUtilServiceInterface != null) {
                mLoggerInstance.info(VehicleServiceLogId
                                .VEHICLE_SRV_CONNECTED_PROFILE_NOTIFY_PROFILE_PROPERTY_CHANGE,
                        "updateStatus:" + updateStatus);
                mPersonalAccUtilServiceInterface.notifyProfilePropertyChangeStatus(MODULE_ID,
                            updateStatus);
            } else {
                mLoggerInstance.info(VehicleServiceLogId
                        .VEHICLE_SRV_PERSONAL_ACCOUNT_UTIL_SERVICE_INTERFACE_NULL);
            }
        } catch (RemoteException e) {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SRV_CONNECTED_PROFILE_REMOTE_EXCEPTION,
                    e.getMessage());
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to send CFG Request Request.
     * @param cloudSettingItemData    : instance of CloudSettingItemData.
     */
    private void sendCfgCloudSettingsRequest(CloudSettingItemData cloudSettingItemData) {
        TraceLog.entryLog();
        if (cloudSettingItemData != null) {
            int settingId = cloudSettingItemData.getKind();
            int settingValue = mUtil.getActualValue(settingId,
                    cloudSettingItemData.getSettingValue());
            mLoggerInstance.info(VehicleServiceLogId
                    .VEHICLE_SRV_CONNECTED_PROFILE_SEND_CFG, new Integer[]{settingId, settingValue});
            CfgRqSettingReq cfgRqSettingReq = new CfgRqSettingReq();
            cfgRqSettingReq.setCfgFeature(mCfgFeatureIdCloudSettingsMap.get(settingId).byteValue());
            if (mUtil.isCfgSetRequired(settingId)) {
                cfgRqSettingReq.setCfgStatRq(CpuComServiceConstants.CfgStatRq.CFG_SPEC);
                cfgRqSettingReq.setCfgSet((byte) settingValue);
            } else {
                cfgRqSettingReq.setCfgStatRq((byte) settingValue);
                cfgRqSettingReq.setCfgSet(CpuComServiceConstants.CfgStatRq.CFG_DEF);
            }
            CfgRqSettingRequest cfgRqSettingRequest = new CfgRqSettingRequest(cfgRqSettingReq);
            mCloudProfileSettingTimer.start();
            mVehicleCpuComManager.sendCommand(cfgRqSettingRequest);
            TraceLog.exitLog();
        } else {
            mLoggerInstance.info(VehicleServiceLogId
                            .VEHICLE_SERVICE_PERSONAL_ACCOUNT_CLOUD_SETTING_DATA_NULL,
                    "sendCfgCloudSettingsRequest");
        }
    }

    /**
     * @brief Method to send CFG Request
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     */
    private void sendCfgUnitSettingsRequest(int settingId, int settingValue) {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleServiceLogId
                .VEHICLE_SRV_CONNECTED_PROFILE_UNIT_SEND_CFG, new Integer[]{settingId, settingValue});
        CfgRqSettingReq cfgRqSettingReq = new CfgRqSettingReq();
        cfgRqSettingReq.setCfgFeature(mCfgFeatureIdUnitMap.get(settingId).byteValue());
        if (mUtil.isCfgSetRequired(settingId)) {
            cfgRqSettingReq.setCfgStatRq(CpuComServiceConstants.CfgStatRq.CFG_SPEC);
            cfgRqSettingReq.setCfgSet((byte) settingValue);
        } else {
            cfgRqSettingReq.setCfgStatRq((byte) settingValue);
            cfgRqSettingReq.setCfgSet(CpuComServiceConstants.CfgStatRq.CFG_DEF);
        }
        CfgRqSettingRequest cfgRqSettingRequest = new CfgRqSettingRequest(cfgRqSettingReq);
        mCloudProfileSettingTimer.start();
        mVehicleCpuComManager.sendCommand(cfgRqSettingRequest);
        TraceLog.exitLog();
    }


    /**
     * @brief Method for getting the changed settings details.
     * @return changedSettingsMap : Map of changed settings.
     */
    private HashMap<Integer, Integer> getChangedSettingFromValidSettingItems() {
        TraceLog.entryLog();
        HashMap<Integer, Integer> changedSettingsMap = new HashMap<>();
        for (Integer kind : mValidSettingsMap.keySet()) {

            if (PropertyValueConstant.getInstance()
                    .getProprtyValue().get(kind) != mValidSettingsMap.get(kind)) {
                changedSettingsMap.put(kind, mValidSettingsMap.get(kind));
            }
        }
        TraceLog.exitLog();
        return changedSettingsMap;
    }

    /**
     * @brief Method is used to get the  settings id and feature id map.
     * @return settingResponseKindMap : Map of settings and feature id.
     */
    private HashMap<Integer, Integer> settingResponseKindMap() {
        TraceLog.entryLog();
        HashMap<Integer, Integer> settingResponseKindMap = new HashMap<>();
        settingResponseKindMap.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I2_STATUS);
        settingResponseKindMap.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I2_STATUS);
        settingResponseKindMap.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I2_STATUS);
        settingResponseKindMap.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I2_STATUS);
        settingResponseKindMap.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I2_STATUS);
        settingResponseKindMap.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I2_STATUS);
        settingResponseKindMap.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I2_STATUS);
        settingResponseKindMap.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                VsmServiceConstants.VsmCpuComKindConstants.CSWM_A1_STATUS);
        TraceLog.exitLog();
        return settingResponseKindMap;
    }

    /**
     * @brief Method is used to get the settings id request command map.
     * @return settingResponseDataPosition: Map of settings and response data position.
     */
    private HashMap<Integer, Integer> settingResponseDataPosition() {
        TraceLog.entryLog();
        HashMap<Integer, Integer> settingResponseDataPosition = new HashMap<>();
        settingResponseDataPosition.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                PersonalAccountSettingConstants.DATA_POSITION_THREE);
        settingResponseDataPosition.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                PersonalAccountSettingConstants.DATA_POSITION_ONE);
        settingResponseDataPosition.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                PersonalAccountSettingConstants.DATA_POSITION_ZERO);
        settingResponseDataPosition.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                PersonalAccountSettingConstants.DATA_POSITION_SIX);
        settingResponseDataPosition.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                PersonalAccountSettingConstants.DATA_POSITION_FOUR);
        settingResponseDataPosition.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                PersonalAccountSettingConstants.DATA_POSITION_TWO);
        settingResponseDataPosition.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                PersonalAccountSettingConstants.DATA_POSITION_FIVE);
        settingResponseDataPosition.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                PersonalAccountSettingConstants.DATA_POSITION_ZERO);
        TraceLog.exitLog();
        return settingResponseDataPosition;
    }

    /**
     * @brief Method is used to get the  settings id response command map.
     * @return settingResponseCommand : Map of settings and response command.
     */
    private HashMap<Integer, Integer> settingResponseCommandMap() {
        TraceLog.entryLog();
        HashMap<Integer, Integer> settingResponseCommand = new HashMap<>();
        settingResponseCommand.put(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                PersonalAccountSettingConstants.UNIT_SPEED_RESPONSE_COMMAND);
        settingResponseCommand.put(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                PersonalAccountSettingConstants.UNIT_DISTANCE_RESPONSE_COMMAND);
        settingResponseCommand.put(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                PersonalAccountSettingConstants.UNIT_FUEL_CONSUMPTION_RESPONSE_COMMAND);
        settingResponseCommand.put(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                PersonalAccountSettingConstants.UNIT_PRESSURE_RESPONSE_COMMAND);
        settingResponseCommand.put(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                PersonalAccountSettingConstants.UNIT_TEMPERATURE_RESPONSE_COMMAND);
        settingResponseCommand.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                PersonalAccountSettingConstants.UNIT_POWER_RESPONSE_COMMAND);
        settingResponseCommand.put(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                PersonalAccountSettingConstants.UNIT_TORQUE_RESPONSE_COMMAND);
        settingResponseCommand.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                PersonalAccountSettingConstants.AUTO_ON_COMFORT_RESPONSE_COMMAND);
        TraceLog.exitLog();
        return settingResponseCommand;
    }


    /**
     * @brief Method is used to get the cloud settings list.
     * @return cloudProfileSettingsList : ArrayList of the settings.
     */
    private ArrayList<Integer> cloudProfileSettingsList() {
        TraceLog.entryLog();
        ArrayList<Integer> cloudProfileSettingsList = new ArrayList<>();
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.UNITS_SPEED);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.HP_UNITS);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.LANGUAGE);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24);
        cloudProfileSettingsList.add(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER);

        TraceLog.exitLog();
        return cloudProfileSettingsList;
    }


    /**
     * @brief Method to get the value of settings from data base.
     * @param kind : Kind
     * @return int : setting value.
     */
    public int getValueOfSettingsFromDb(int kind) {
        TraceLog.entryLog();
        final Uri contentUri = Uri.parse(PersonalAccountSettingConstants.URI);
        int value = 0;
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
            }
        } else {
            mLoggerInstance.info(VehicleServiceLogId
                    .VEHICLE_SRV_CONNECTED_PROFILE_CONTEXT_NULL);
        }
        TraceLog.exitLog();
        return value;
    }

    /**
     * @brief Method is used to check the validity of settings.
     * @param kind : kind value
     * @param value : settings value
     * @return boolean : isValid
     */
    private boolean isValidCloudSettingData(int kind, int value) {
        TraceLog.entryLog();
        boolean isValid = false;

        if (mVsmFormatter.getWorkingModeStatus()
                == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID) {

            if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(kind)) {
                switch (kind) {
                    case VsmServiceInterfaceConstants.Kind.UNITS_SPEED:
                        if (value == VehicleServiceConstants.SpeedId.KPH || value
                                == VehicleServiceConstants.SpeedId.MPH) {
                            isValid = true;
                        }
                        break;

                    case VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE:
                        if (value == VehicleServiceConstants.DistanceUnitId.KM || value
                                == VehicleServiceConstants.DistanceUnitId.MILES) {
                            isValid = true;
                        }
                        break;

                    case VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION:
                        if (value == VehicleServiceConstants.ConsumptionUnitId
                                .KM_PER_LITRE || value
                                == VehicleServiceConstants.ConsumptionUnitId
                                .LITRES_PER_100KM || value
                                == VehicleServiceConstants.ConsumptionUnitId
                                .MILES_PER_GALLON || value
                                == VehicleServiceConstants.ConsumptionUnitId
                                .MILES_PER_GALLON_US) {
                            isValid = true;
                        }
                        break;

                    case VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE:
                        if (value == VehicleServiceConstants.PressureUnitId.PSI
                                || value == VehicleServiceConstants.PressureUnitId.KPA
                                || value == VehicleServiceConstants.PressureUnitId.BAR) {
                            isValid = true;
                        }
                        break;

                    case VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE:
                        if (value == VehicleServiceConstants.TemperatureUnitId.CELSIUS
                                || value == VehicleServiceConstants.TemperatureUnitId.FAHRENHEIT) {

                            isValid = true;
                        }
                        break;

                    case VsmServiceInterfaceConstants.Kind.HP_UNITS:
                        if (value == VehicleServiceConstants.PnetPowerUnit.KW
                                || value == VehicleServiceConstants.PnetPowerUnit.HP_UK
                                || value == VehicleServiceConstants.PnetPowerUnit.HP_US) {
                            isValid = true;
                        }
                        break;

                    case VsmServiceInterfaceConstants.Kind.TORQUE_UNIT:
                        if (value == VehicleServiceConstants.TorqueUnit.LB_FT || value
                                == VehicleServiceConstants.TorqueUnit.NM) {
                            isValid = true;
                        }
                        break;

                    case VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
                        if (value != VsmServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                            isValid = true;
                        }
                        break;

                    default:
                        break;
                }
            }


            if ((kind == VsmServiceInterfaceConstants.Kind.LANGUAGE
                    || kind == VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24
                    || kind == VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER)
                    && value != VsmServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                isValid = true;
            }
            if (kind == VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT) {
                int autoOnDriverComfortFeatureValue = FeatureSetServiceManager.getInstance()
                        .getVsmIntFeature(VsmServiceInterfaceConstants.Kind
                                .AUTO_ON_DRIVER_COMFORT);
                mLoggerInstance.info(VehicleServiceLogId
                                .AUTO_ON_DRIVER_COMFORT_FEATURE_VALUE,
                        "autoOnDriverComfortFeatureValue:"
                                + autoOnDriverComfortFeatureValue);
                switch (autoOnDriverComfortFeatureValue) {
                    case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_TWO:
                        if (value == VehicleServiceConstants.AutoOnComfortId.OFF
                                || value == VehicleServiceConstants.AutoOnComfortId
                                .REMOTE_START) {
                            isValid = true;
                        }
                        break;

                    case VsmServiceInterfaceConstants.HalfHmiSensibility.LEVEL_THREE:
                        if (value == VehicleServiceConstants.AutoOnComfortId.OFF || value
                                == VehicleServiceConstants.AutoOnComfortId.REMOTE_START
                                || value == VehicleServiceConstants.AutoOnComfortId
                                .REMOTE_NORMAL_START) {
                            isValid = true;
                        }
                        break;
                    default:
                        break;
                }
            }
        }
        mLoggerInstance.info(VehicleServiceLogId
                        .VEHICLE_SRV_CONNECTED_PROFILE_VALID_CHECK,
                "kind:" + kind + "value:" + value + "working Mode"
                        + mVsmFormatter.getWorkingModeStatus() + "isFeatureAvailable"
                        + FeatureSetServiceManager.getInstance()
                        .isVsmFeatureAvailable(kind) + "isValid:" + isValid);
        TraceLog.exitLog();

        return isValid;
    }
}
