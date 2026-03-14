/**
 * @file        DeviceControlManager.java
 * @brief       This class interacts with Device Manager Service.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Nagarjuna
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.phone;

import static com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant.DEFAULT_BUNDLE_INT_VALUE;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerVehicleCallbacks;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.ITbmDeviceManagerCallBacks;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;


/**
 * @brief DeviceControlManager class interacts with Device Manager Service.
 */
public class DeviceControlManager extends IDeviceManagerVehicleCallbacks.Stub implements
        ServiceConnection {

    /**
     * Member variable to hold the static instance of DeviceControlManager.
     */
    private static final DeviceControlManager PHONE_CTL_MANAGER = new DeviceControlManager();

    /**
     * Member variable to hold the Device Manager service package name.
     */
    private static final String DMS_PACKAGE =
            "com.mitsubishielectric.ahu.appservice.devicemanagerservice";

    /**
     * Member variable to hold the Device Manager service Class name.
     */
    private static final String DMS_SERVICE =
            "com.mitsubishielectric.ahu.appservice.devicemanagerservice.DeviceManagerService";

    /**
     * Constant to hold the message Device Manager Service - .
     */
    private static final String DEVICE_MANAGER_SERVICE = "Device Manager Service - ";

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Instance of IDeviceManagerService.
     */
    private IDeviceManagerService mDeviceManagerService = null;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Member variable to store instance of ITbmDeviceManagerCallBacks Listener.
     */
    private ITbmDeviceManagerCallBacks mITbmDeviceManagerCallBacks = new ITbmDeviceManagerCallBacks.Stub() {
        @Override
        public void notifyTbmCallStateChanged(int eCallStatus) throws RemoteException {
            mLoggerInstance.info(SystemSettingServiceLogId
                    .DEVICE_CONTROL_MANAGER_NOTIFY_GET_ECALL_STATUS, eCallStatus);
            SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                    .SETTING_ECALL_STATUS, getECallStatus(eCallStatus));
        }
    };

    /**
     * Default constructor
     */
    private DeviceControlManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

    }

    /**
     * @brief Method to get static instance of DeviceControlManager.
     * @return DeviceControlManager : Instance of DeviceControlManager.
     */
    public static DeviceControlManager getInstance() {
        entryLog();
        exitLog();
        return PHONE_CTL_MANAGER;
    }

    /**
     * @brief Method to Bind with Device Manager service through intent.
     * @param context : Context type.
     */
    public void bindService(Context context) {
        entryLog();
        mContext = context;
        if (mDeviceManagerService == null) {
            Intent extSrvMngIntent = new Intent();
            extSrvMngIntent.setClassName(DMS_PACKAGE, DMS_SERVICE);
            extSrvMngIntent.putExtra(SystemSettingServiceConstant.BINDER_TYPE,
                    DEFAULT_BUNDLE_INT_VALUE);
            log("class name", DMS_PACKAGE + DMS_SERVICE);
            mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_SERVICE_PACKAGE_CLASS_NAME);
            if (context.bindService(extSrvMngIntent, this, Context
                    .BIND_AUTO_CREATE)) {
                mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_SERVICE_BINDING_SUCCESSFUL);
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_SERVICE_BINDING_FAILED);
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_SERVICE_CONNECTION_STATUS);
        }
        exitLog();
    }

    /**
     * @brief Method will call once Device Manager Service Connected
     * @param componentName : Component Name.
     * @param iBinder : Binder.
     */
    @Override
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        entryLog();
        mDeviceManagerService = IDeviceManagerService.Stub.asInterface(iBinder);
        try {
            mDeviceManagerService.registerVehicleCallbacks(this);
            mDeviceManagerService.registerTbmDeviceManagerCallbacks(mITbmDeviceManagerCallBacks);
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_SERVICE_INTERFACE_NOT_FOUND,
                    remoteException.getMessage());

        }
        exitLog();
    }

    /**
     * @brief Method will call once Device Manager Service disconnected.
     * @param componentName : Component Name
     */
    @Override
    public void onServiceDisconnected(ComponentName componentName) {
        entryLog();
        mDeviceManagerService = null;
        if (mContext != null) {
            bindService(mContext);
        }
        exitLog();
    }

    /**
     * @brief Method to set property value to respective property using Device Manager Service.
     * @param settingId : propertyId.
     * @param settingValue : propertyValue to set.
     */
    public void setProperty(int settingId, int settingValue) {
        entryLog();
        if (mDeviceManagerService == null) {
            mLoggerInstance.info(SystemSettingServiceLogId
                    .DEVICE_CONTROL_MANAGER_SET_PROPERTY_DEVICE_MANAGER_SERVICE_NULL);
            SystemSettingManager.getInstance().bindService();
        }
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_ALL:
                try {
                    if (mDeviceManagerService != null) {
                        mDeviceManagerService.setGlobalDndStatus(getBooleanBasedOnInteger(
                            settingValue));
                    } else {
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .DEVICE_CONTROL_MANAGER_SET_PROPERTY_DEVICE_MANAGER_SERVICE_NULL);
                    }
                } catch (RemoteException remoteException) {
                    mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_DISTURB_ALL_EXCEPTION1,
                            remoteException.getMessage());
                } catch (NullPointerException remoteException) {
                    mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_DISTURB_ALL_NULL_EXCEPTION1,
                            remoteException.getMessage());
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_MODE:
                try {
                    if (mDeviceManagerService != null) {
                        mDeviceManagerService.setActivePhoneDndStatus(getBooleanBasedOnInteger(
                            settingValue));
                    } else {
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .DEVICE_CONTROL_MANAGER_SET_PROPERTY_DEVICE_MANAGER_SERVICE_NULL);
                    }
                } catch (RemoteException remoteException) {
                    mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_SET_DO_NOT_DISTURB_MODE,
                            remoteException.getMessage());
                } catch (NullPointerException remoteException) {
                    mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_DO_NOT_DISTURB_NULL_EXCEPTION1,
                            remoteException.getMessage());
                }
                break;

            case VsmServiceInterfaceConstants.Kind.ENABLE_TWO_ACTIVE_PHONES:
                try {
                    if (mDeviceManagerService != null) {
                        mDeviceManagerService.setMultiPhoneSupport(getBooleanBasedOnInteger(
                            settingValue));
                    } else {
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .DEVICE_CONTROL_MANAGER_SET_PROPERTY_DEVICE_MANAGER_SERVICE_NULL);
                    }
                } catch (RemoteException remoteException) {
                    mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_ACTIVE_PHONE_EXCEPTION1,
                            remoteException.getMessage());
                } catch (NullPointerException remoteException) {
                    mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_ACTIVE_PHONE_NULL_EXCEPTION1,
                            remoteException.getMessage());
                }
                break;
            case VsmServiceInterfaceConstants.Kind.SETTING_ECALL_NOT_AVAILABLE_POPUP:
                if (getECallStatus() == DeviceConstants.EPhoneCallStatus.STARTED) {
                    showFunctionNotAvailablePopup();
                }
                break;
            case VsmServiceInterfaceConstants.Kind.DEVICE_MAMAGER:
                launchDeviceManager();
                break;

            default:
                break;
        }
        exitLog();
    }

    /**
     * @brief Method to get property value from Device Manager Service.
     * @param settingId : property Id.
     * @return int : current value.
     */
    public int getProperty(int settingId) {
        entryLog();
        if (mDeviceManagerService == null) {
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .DEVICE_CONTROL_MANAGER_GET_PROPERTY_DEVICE_MANAGER_SERVICE_NULL);
            SystemSettingManager.getInstance().bindService();
        }
        int currentValue = 0;
        switch (settingId) {
            case VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_ALL:
                if (mDeviceManagerService != null) {
                    try {
                        currentValue = getIntegerBasedOnBoolean(mDeviceManagerService
                                .getGlobalDndStatus());
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .DEVICE_CONTROL_MANAGER_GET_DO_NOT_DISTURB_ALL, currentValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_DISTURB_ALL_EXCEPTION,
                                remoteException.getMessage());
                    } catch (NullPointerException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_DISTURB_ALL_NULL_EXCEPTION,
                                remoteException.getMessage());
                    }
                } else {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .DEVICE_CONTROL_MANAGER_GET_PROPERTY_DEVICE_MANAGER_SERVICE_NULL);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.DO_NOT_DISTURB_MODE:
                if (mDeviceManagerService != null) {
                    try {
                        currentValue = getIntegerBasedOnBoolean(mDeviceManagerService
                                .getActivePhoneDndStatus());
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .DEVICE_CONTROL_MANAGER_GET_DO_NOT_DISTURB_MODE, currentValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_DO_NOT_DISTURB_MODE,
                                remoteException.getMessage());
                    } catch (NullPointerException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_DO_NOT_DISTURB_NULL_EXCEPTION,
                                remoteException.getMessage());
                    }
                } else {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .DEVICE_CONTROL_MANAGER_GET_PROPERTY_DEVICE_MANAGER_SERVICE_NULL);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.ENABLE_TWO_ACTIVE_PHONES:
                if (mDeviceManagerService != null) {
                    try {
                        currentValue = getIntegerBasedOnBoolean(mDeviceManagerService
                                .isMultiPhoneSupportEnabled());
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .DEVICE_CONTROL_MANAGER_GET_ENABLE_TWO_ACTIVE_PHONES, currentValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_ACTIVE_PHONE_EXCEPTION,
                                remoteException.getMessage());
                    } catch (NullPointerException remoteException) {
                        mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_ACTIVE_PHONE_NULL_EXCEPTION,
                                remoteException.getMessage());
                    }
                } else {
                    mLoggerInstance.warn(SystemSettingServiceLogId
                            .DEVICE_CONTROL_MANAGER_GET_PROPERTY_DEVICE_MANAGER_SERVICE_NULL);
                }
                break;
            case VsmServiceInterfaceConstants.Kind.SETTING_ECALL_STATUS:
                currentValue = getECallStatus();
                break;
            default:
                break;
        }

        exitLog();
        return currentValue;
    }

    /**
     * @brief Method for notifying global DND status change
     * @param status : DND status
     */
    @Override
    public void notifyGlobalDndStatusChanged(boolean status) throws RemoteException {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId
                .DEVICE_CONTROL_MANAGER_NOTIFY_DO_NOT_DISTURB_ALL, status);
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .DO_NOT_DISTURB_ALL, getIntegerBasedOnBoolean(status));
        exitLog();
    }

    /**
     * @brief Method for notifying MultiPhone support change
     * @param status : True if MultiPhone support enable otherwise false
     */
    @Override
    public void notifyMultiPhoneSupportChanged(boolean status) throws RemoteException {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId
                .DEVICE_CONTROL_MANAGER_NOTIFY_ENABLE_TWO_ACTIVE_PHONES, status);
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .ENABLE_TWO_ACTIVE_PHONES, getIntegerBasedOnBoolean(status));
        exitLog();
    }

    /**
     * @brief Method for notifying ActivePhone DND status change
     * @param status : DND status
     */
    @Override
    public void notifyActivePhoneDndStatusChanged(boolean status) throws RemoteException {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId
                .DEVICE_CONTROL_MANAGER_NOTIFY_DO_NOT_DISTURB_MODE, status);
        SystemSettingManager.getInstance().notifyStatus(VsmServiceInterfaceConstants.Kind
                .DO_NOT_DISTURB_MODE, getIntegerBasedOnBoolean(status));
        exitLog();
    }

    /**
     * @brief Method to get Boolean based on Integer.
     * @param value : value
     * @return boolean : converted boolean value.
     */
    private boolean getBooleanBasedOnInteger(int value) {
        entryLog();
        boolean status;
        if (value == 1) {
            status = true;
        } else {
            status = false;
        }
        exitLog();
        return status;
    }

    /**
     * @brief Method to get Integer based on Boolean.
     * @param status : boolean status.
     * @return int : converted int value.
     */
    private int getIntegerBasedOnBoolean(boolean status) {
        entryLog();
        int value;
        if (status) {
            value = 1;
        } else {
            value = 0;
        }
        exitLog();
        return value;
    }

    /**
     * @brief Method to get E call status using Device Manager Service.
     * @return int : E call status.
     */
    public int getECallStatus() {
        int eCallStatus = DeviceConstants.EPhoneCallStatus.TERMINATED;
        try {
            if (mDeviceManagerService != null) {
                eCallStatus = mDeviceManagerService.getECallStatus();
            } else {
                mLoggerInstance.info(SystemSettingServiceLogId
                        .DEVICE_CONTROL_MANAGER_GET_ECALL_DEVICE_MANAGER_SERVICE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_ECALL_EXCEPTION,
                remoteException.getMessage());
        } catch (NullPointerException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_ECALL_NULL_EXCEPTION,
                    remoteException.getMessage());
        }
        return getECallStatus(eCallStatus);
    }

    /**
     * @brief Method to get E call status using Device Manager Service.
     * @param value : E call status in DMS format.
     * @return int : E call status.
     */
    public int getECallStatus(int value) {
        if (value == DeviceConstants.EPhoneCallStatus.STARTED) {
            value = SystemSettingServiceConstant.INITIAL_VALUE;
        } else {
            value = SystemSettingServiceConstant.INITIAL_VALUE_ONE;
        }
        return value;
    }

    /**
     * @brief Method to show function not available popup.
     */
    public void showFunctionNotAvailablePopup() {
        try {
            if (mDeviceManagerService != null) {
                mDeviceManagerService.showFunctionNotAvailablePopup(DeviceConstants.ModuleType.VEHICLE);
                SystemSettingManager.getInstance()
                        .playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .DEVICE_CONTROL_MANAGER_GET_POPUP_DEVICE_MANAGER_SERVICE_NULL);
            }
        } catch (RemoteException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_SHOW_NA_POPUP_EXCEPTION,
                remoteException.getMessage());
        } catch (NullPointerException remoteException) {
            mLoggerInstance.warn(SystemSettingServiceLogId.DEVICE_CONTROL_SHOW_NA_POPUP_NULL_EXCEPTION,
                    remoteException.getMessage());
        }
    }

    /**
     * @brief Method to show launch device manager.
     */
    public void launchDeviceManager() {
        try {
            if (mDeviceManagerService != null) {
                mDeviceManagerService.launchDeviceManager(SystemSettingServiceConstant.VEHICLE_PACKAGE_NAME);
            } else {
                TraceLog.log(Log.INFO, "DeviceControlmanager", "mDeviceManagerService is null ");

            }
        } catch (RemoteException remoteException) {
            TraceLog.log(Log.INFO, "Deviceontrolmanager",
                    "DEVICE_CONTROL_LAUNCH_DEVICE_NULL_EXCEPTION " + remoteException.getMessage());
        } catch (NullPointerException remoteException) {
            TraceLog.log(Log.INFO, "Deviceontrolmanager",
                    "DEVICE_CONTROL_LAUNCH_DEVICE_NULL_EXCEPTION " + remoteException.getMessage());

        }
    }
}
