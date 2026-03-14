/**
 * @file VsmServiceManager.java
 * @brief VsmServiceManager provides all functionality related to vsmService
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Susmita
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;

import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.HvacServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceListener;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.List;

/**
 * @brief VsmServiceManager provides all functionality related to VsmService
 */
public class VsmServiceManager implements IVsmServiceManager, IVsmFormatDataChangeNotify {

    /**
     * Instance of VsmServiceManager
     */
    private static VsmServiceManager sVehicVsmServiceManager;

    /**
     * sLockObj is an instance of Object.
     */
    private static Object sLockObj = new Object();

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * mCallbacks is an instance of RemoteCallbackList
     */
    private final RemoteCallbackList<IVsmServiceListener> mCallbacks =
        new RemoteCallbackList<>();

    /**
     * Instance of VsmNotificationHandler.
     */
    private VsmServiceManager.VsmNotificationHandler mHandler = new VsmServiceManager.VsmNotificationHandler();

    /**
     * mCallbackHashMap is an instance of RemoteCallbackList
     */
    private final HashMap<Integer, RemoteCallbackList> mCallbackHashMap = new HashMap<Integer,
        RemoteCallbackList>();

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private HashMap<Integer, Integer> mPropertyValueMap = PropertyValueConstant.getInstance()
        .getProprtyValue();

    /**
     * Member variable to hold the instance of EtFormatter.
     */
    private VsmFormatter mVsmFormatter;

    /**
     * Member variable to hold the instance of EtFormatter.
     */
    private Util mUtil;

    /**
     * Member variable to store the instance of Working Mode Status.
     */
    private int mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;

    /**
     * Member variable to store the value of EPB Working Mode Status.
     */
    private int mEpbWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;

    /**
     * Member variable to store the value of EPB Working Mode Status.
     */
    private int mTrailerWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;

    /**
     * Member variable to store the value of BRAND CONFIG VALUES Status.
     */
    private int mBrandConfigName = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Member variable to store the instance of Working Mode Status.
     */
    private int mAntitheftStatus = VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE;

    /**
     * Instance for the feature set service.
     */
    private FeatureSetServiceManager mFeatureSetServiceManager;

    /**
     * instance of context
     */
    private Context mContext;

    /**
     * Default constructor
     */
    private VsmServiceManager() {
        entryLog();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mFeatureSetServiceManager = FeatureSetServiceManager.getInstance();
        mVsmFormatter = new VsmFormatter();
        mUtil = new Util();
        mVsmFormatter.subscribeEtFormatListener(this);
        exitLog();
    }

    /**
     * @return instance of VsmServiceManager
     * @brief Get instance of VsmServiceManager
     */
    public static VsmServiceManager getInstance() {
        TraceLog.entryLog();
        if (sVehicVsmServiceManager == null) {
            synchronized (VsmServiceManager.class) {
                sVehicVsmServiceManager = new VsmServiceManager();
            }
        }
        TraceLog.exitLog();
        return sVehicVsmServiceManager;
    }

    /**
     * @brief Method to set application context.
     */
    @Override
    public void setContext(Context context) {
        entryLog();
        if (context != null) {
            mContext = context;
            mVsmFormatter.setContext(context);
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_NULL_CONTEXT);
        }
        exitLog();
    }

    /**
     * @param kind          : Setting Id.
     * @param propertyValue : Setting value.
     * @brief Method to set setting property.
     */
    @Override
    public void setStatus(int kind, int propertyValue) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SET_STATUS_KIND_VSM, kind);

        mVsmFormatter.setStatus(kind, propertyValue);
        exitLog();
    }

    /**
     * @param kind : setting type
     * @return int : setting value
     * @brief Get setting status
     */
    @Override
    public int getStatus(int kind) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_GET_STATUS_KIND,
                kind);
        int value = VsmServiceInterfaceConstants.INVALID_VALUE;
        if (kind == VsmServiceInterfaceConstants.Kind.LAST_MODE) {
            value = Util.getLastModeValueFromSharedPreference(mContext, VsmServiceInterfaceConstants.LAST_MODE_STATUS);
        } else if (kind == VsmServiceInterfaceConstants.Kind.TRAILER_ONE) {
            if (mUtil.isDT25()) {
                value = Util.getTrailerValueFromSharedPreferenceDT25(mContext,
                        VehicleServiceConstants.T_ONE, VehicleServiceConstants.DEFAULT_VALUE);
            } else {
                value = mPropertyValueMap.get(kind);
            }
        } else if (kind == VsmServiceInterfaceConstants.Kind.TRAILER_TWO) {
            if (mUtil.isDT25()) {
                value = Util.getTrailerValueFromSharedPreferenceDT25(mContext,
                        VehicleServiceConstants.T_TWO, VehicleServiceConstants.DEFAULT_VALUE);
            } else {
                value = mPropertyValueMap.get(kind);
            }
        } else if (kind == VsmServiceInterfaceConstants.Kind.TRAILER_THREE) {
            if (mUtil.isDT25()) {
                value = Util.getTrailerValueFromSharedPreferenceDT25(mContext,
                        VehicleServiceConstants.T_THREE, VehicleServiceConstants.DEFAULT_VALUE);
            } else {
                value = mPropertyValueMap.get(kind);
            }
        } else if (kind == VsmServiceInterfaceConstants.Kind.TRAILER_FOUR) {
            if (mUtil.isDT25()) {
                value = Util.getTrailerValueFromSharedPreferenceDT25(mContext,
                        VehicleServiceConstants.T_FOUR, VehicleServiceConstants.DEFAULT_VALUE);
            } else {
                value = mPropertyValueMap.get(kind);
            }
        } else if (mPropertyValueMap != null && mPropertyValueMap.containsKey(kind)) {
            if (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO) {
                value = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO);
            } else {
                value = mPropertyValueMap.get(kind);
            }
        } else if (kind == VsmServiceInterfaceConstants.Kind.WORKING_CONDITION) {
            value = mWorkingModeStatus;
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_GET_STATUS_WORKING_CONDITION, value);
        } else if (kind == VsmServiceInterfaceConstants.Kind.ANTI_THEFT_STATUS) {
            value = mAntitheftStatus;
        } else if (kind == VsmServiceInterfaceConstants.Kind.EPB_WORKING_CONDITION) {
            value = mEpbWorkingModeStatus;
        } else if (kind == VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2) {
            value = mBrandConfigName;
        } else if (kind == VsmServiceInterfaceConstants.Kind.CONTROL_TAB_AVAILABILITY) {
            value = mVsmFormatter.getControlTabAvailability();
        } else if (kind == VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT_FEATURE) {
            value = mFeatureSetServiceManager.getComfortIntFeature(
                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT_FEATURE);
        } else if (kind == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_TIRE_PRESSURE_WORKING_CONDITION) {
            value = mTrailerWorkingModeStatus;
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_GET_STATUS_INVALID_SETTINGS_ID);
        }
        exitLog();
        return value;
    }

    /**
     * @param vsmServiceListener : Instance of vsm service listener.
     * @brief Method to subscribe the callbacks related to Setting functions.
     */
    @Override
    public void subscribeServiceListner(IVsmServiceListener vsmServiceListener) {
        entryLog();
        if (vsmServiceListener != null) {
            mCallbacks.register(vsmServiceListener);
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_SUBSCRIBE_INVALID_VSM_SERVICE_LISTENER);
        }
        exitLog();
    }

    /**
     * @param vsmServiceListener : Instance of vsm service listener.
     * @brief Method to unsubscribe the callbacks related to setting functions.
     */
    @Override
    public void unsubscribeServiceListner(IVsmServiceListener vsmServiceListener) {
        entryLog();
        if (vsmServiceListener != null) {
            mCallbacks.unregister(vsmServiceListener);
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_UNSUBSCRIBE_INVALID_VSM_SERVICE_LISTENER);
        }
        exitLog();
    }

    /**
     * @param propertyKind       : Instance of propertyKind.
     * @param vsmServiceListener : Instance of IVsmServiceListener.
     * @brief This interface subscribes the listener of IVsmServiceListener.
     */
    @Override
    public void subscribeVsmServiceListener(int propertyKind, IVsmServiceListener vsmServiceListener) {

        if (propertyKind > VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE) {
            int hashMapKey = propertyKind;

            if (mCallbackHashMap.containsKey(hashMapKey)) {
                RemoteCallbackList remoteCallbackList = mCallbackHashMap.get(hashMapKey);
                remoteCallbackList.register(vsmServiceListener);
                mCallbackHashMap.put(hashMapKey, remoteCallbackList);
            } else {
                RemoteCallbackList<IVsmServiceListener> remoteCallbackList = new
                    RemoteCallbackList<IVsmServiceListener>();
                remoteCallbackList.register(vsmServiceListener);
                mCallbackHashMap.put(hashMapKey, remoteCallbackList);
            }

        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_PROPERTY_SUBSCRIPTION);
        }
    }

    /**
     * @param propertyKind       : Instance of propertyKind.
     * @param vsmServiceListener : Instance of IVsmServiceListener.
     * @brief This interface unsubscribes the listener of IVsmServiceListener.
     */
    @Override
    public void unsubscribeVsmServiceListener(int propertyKind, IVsmServiceListener vsmServiceListener) {

        if (propertyKind > VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE) {

            int hashMapKey = propertyKind;

            if (mCallbackHashMap.containsKey(hashMapKey)) {
                RemoteCallbackList remoteCallbackList = mCallbackHashMap.get(hashMapKey);
                remoteCallbackList.unregister(vsmServiceListener);

                int listenerNumber;
                synchronized (sLockObj) {
                    listenerNumber = remoteCallbackList.beginBroadcast();
                    remoteCallbackList.finishBroadcast();
                }

                if (listenerNumber != 0) {
                    mCallbackHashMap.put(hashMapKey, remoteCallbackList);
                } else {
                    mCallbackHashMap.remove(hashMapKey);
                }

            } else {
                mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_VALUE_NOT_FOUND_IN_MAP);
            }
        } else {
            mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_INVALID_PROPERTY_UNSUBSCRIPTION);
        }
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief notifyPropertyChange
     */
    @Override
    public void notifyStatus(int settingId, int settingValue) {
        entryLog();
        if (settingId == VsmServiceInterfaceConstants.Kind.WORKING_CONDITION) {
            mWorkingModeStatus = settingValue;
        } else if (settingId == VsmServiceInterfaceConstants.Kind.ANTI_THEFT_STATUS) {
            mAntitheftStatus = settingValue;
        } else if (settingId == VsmServiceInterfaceConstants.Kind.EPB_WORKING_CONDITION) {
            mEpbWorkingModeStatus = settingValue;
        } else if (settingId == VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2) {
            mBrandConfigName = settingValue;
        } else if (settingId == VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_TIRE_PRESSURE_WORKING_CONDITION) {
            mTrailerWorkingModeStatus = settingValue;
        } else {
            TraceLog.log(Log.INFO, TAG,
                "NOTIFY, VALUE : " + settingId);
        }

        Bundle bundle = new Bundle();
        bundle.putInt("kind", settingId);
        bundle.putInt("value", settingValue);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallbacks);
            mHandler.sendMessage(msg);
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_NULL_HANDLER_VSM_NOTIFY_STATUS);
        }

        /* if (mCallbacks != null) {
            int broadcastCount = mCallbacks.beginBroadcast();
            for (int index = 0; index < broadcastCount; index++) {
                try {
                    mCallbacks.getBroadcastItem(index).notifyStatus(settingId, settingValue);
                } catch (RemoteException remoteException) {
                    TraceLog.exceptionLog("RemoteException", remoteException);
                }
            }
            mCallbacks.finishBroadcast();
        }*/

        RemoteCallbackList<IVsmServiceListener> remoteCallbackList = mCallbackHashMap.get(settingId);

        if (remoteCallbackList != null) {
            synchronized (sLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CALLBACKNUM,
                    callbackNum);
                for (int iCount = 0; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyStatus(settingId, settingValue);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_REMOTE_EXCEPTION,
                            remoteException.getMessage());
                        TraceLog.exceptionLog(TAG, remoteException);
                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        }

        exitLog();
    }

    /**
     * @brief : This method is used to close cancelable popup.
     */
    public void closeCancelableIgnPopup(int kind, int value) {
        entryLog();
        if (null != mVsmFormatter) {
            mVsmFormatter.notifyStatus(kind, value);
        }
        exitLog();
    }

    /**
     * @brief Method to handle EPB popup
     */
    public void handleEpbPopup(int kind, int value) {
        mVsmFormatter.handleEpbServicePopups(kind, value);
    }

    /**
     * @brief Method to handle EPB popup
     */
    public void handleDeleteTirePressureOk() {
        if (getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO)
            > mUtil.getTrailerSpeedConst()) {
            setStatus(VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DRIVER_DISTRACTION,
                VsmServiceInterfaceConstants.INITIAL_VALUE);
        } else {
            mVsmFormatter.handleDeleteTirePressurePopup();
            mVsmFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind
                .TRAILER_TIRE_PRESSURE_DELETE_POPUP_YES, VsmServiceConstants.DEFAULT_VALUE);
        }
    }

    /**
     * @brief Method to handle delete tyre pressure on setup all tyre
     */
    public void handleSetupAllTyreDeleteTirePressureOk() {
        if (getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO)
            > mUtil.getTrailerSpeedConst()) {
            setStatus(VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DRIVER_DISTRACTION,
                VsmServiceInterfaceConstants.INITIAL_VALUE);
        } else {
            TraceLog.log(Log.WARN, "VsmServiceManager:", "handleSetupAllTyreDeleteTirePressureOk()");
            mVsmFormatter.handleDeleteTirePressurePopup();
            mVsmFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind
                .SET_UP_ALL_TIRES_DELETE_POPUP_YES, VsmServiceConstants.DEFAULT_VALUE);
        }
    }

    /**
     * @brief Method to handle EPB popup
     */
    public void handleDeleteTirePressureCancel() {
        mVsmFormatter.notifyStatus(VsmServiceInterfaceConstants.Kind
            .TRAILER_TIRE_PRESSURE_DELETE_POPUP_NO, VsmServiceConstants.DEFAULT_VALUE);
    }

    public void handleEnableEpbfdbk() {
        mVsmFormatter.handleEnableEpbfdbkStatus();
    }

    /**
     * @brief Handler class for VSM Notification
     */
    private static class VsmNotificationHandler extends Handler {

        /**
         * Weak reference object
         */
        private WeakReference<RemoteCallbackList<IVsmServiceListener>> mCallback;

        /**
         * Variable contains reference of LogUtility.
         */
        private LogUtility mLoggerInstance;

        /**
         * @param callback : IVsmServiceListener callback list.
         * @brief Method to set callback reference of list of IVsmServiceListener.
         */
        public void setCallbackListener(RemoteCallbackList<IVsmServiceListener> callback) {
            mCallback = new WeakReference<>(callback);
        }

        /**
         * @param msg : Inastance of message bundle.
         * @breif This method executes handler specified task
         */
        @Override
        public void handleMessage(Message msg) {
            Bundle bundle = msg.getData();
            int kind = bundle.getInt("kind");
            int value = bundle.getInt("value");

            RemoteCallbackList<IVsmServiceListener> callback = mCallback.get();
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

            if (callback != null) {
                int broadcastCount = callback.beginBroadcast();
                for (int index = 0; index < broadcastCount; index++) {
                    try {
                        callback.getBroadcastItem(index).notifyStatus(kind, value);
                    } catch (RemoteException remoteException) {
                        mLoggerInstance.warn(VehicleServiceLogId
                            .VEHICLE_SERVICE_CALL_BACK_REMOTE_EXCEPTION, remoteException.getMessage());
                        //TraceLog.exceptionLog(TAG, remoteException);
                    }
                }
                callback.finishBroadcast();
            }
        }
    }

    /**
     * @return TelematicSettingReq : instance of TelematicSettingReq
     * @brief Method to set the telematic setting request.
     */
    @Override
    public TelematicSettingReq getTelemtaicSettingReq() {
        return mVsmFormatter.getTelematicSettingReq();
    }

    /**
     * @return List<SettingsListItem> : list of setting related to kind </SettingsListItem>.
     * @brief Method to get Setting list based the kind.
     */
    @Override
    public List<SettingsListItem> getSettingList(int propertyKind) throws RemoteException {
        return SettingDataSource.getInstance().getAvailableSettings(propertyKind);
    }

    /**
     * @return True or false on availability.
     * @brief Method to get the Epb availability for the current vahicle.
     */
    @Override
    public boolean getEpbAvailability() {
        return mFeatureSetServiceManager.isHvacFeatureAvailable(HvacServiceInterfaceConstants
            .FeatureKind.MAINTENANCE_MODE_WORKING_CONDITION);
    }

    /**
     * @param status status value.
     * @breif Method to update Ebp mode status.
     */
    @Override
    public void setMaintenanceMode(int status) {
        mVsmFormatter.setMaintenanceMode(status);
    }

    /**
     * @return Screen size.
     * @breif Method to collect the screen size.
     */
    @Override
    public int screenSize() {
        entryLog();
        int screenSize = VsmServiceConstants.DEFAULT_INT_VALUE;
        if (mContext != null) {
            screenSize = ScreenResolution.getInstance(mContext.getApplicationContext()).getScreenSize();
        }
        mLoggerInstance.info(VehicleServiceLogId.VSM_SERVICE_SCREEN_SIZE, screenSize);
        exitLog();
        return screenSize;

    }

    /**
     * This method is used to get the camera tab availability status.
     *
     * @return boolean : rturn true if camera tab is present.
     */
    @Override
    public boolean getCameraTabAvailabilityStatus() {
        return mVsmFormatter.getCameraTabFuncAvailability();
    }

    /**
     * @brief Method to handle EPB popup
     */
    public void handleKeySensePopup(int kind) {
        Log.d("quest", "363 VsmSericeManager");
        Log.d("quest", "364 handleKeySensePopup kind " + kind);
        mVsmFormatter.handleKeySenseServicePopups(kind);
    }

    @Override
    public int getKeySensePinNumber() {
        return Util.getValueFromSharedPreference(mContext, VehicleServiceConstants.KEY_SAVE_PIN_NUMBER);
    }

    @Override
    public int getKeySenseStatus() {
        return Util.getValueFromSharedPreference(mContext, VehicleServiceConstants.KEY_KEYSENSE_STATUS);
    }

    @Override
    public void startTimer() {
        mVsmFormatter.keySenseStartTimer();
    }

    @Override
    public int comparePiN(int inputPiN) {
        return mVsmFormatter.comparePiN(inputPiN);
    }

    @Override
    public int getTimerRunningStatus() {
        return mVsmFormatter.getTimerRunningStatus();
    }

    /**
     * @param data Data byte array of OutSide Rtc Get Response.
     * @brief Method to get the rtc Time
     */
    public void rtcGetResponse(byte[] data) {
        mVsmFormatter.rtcGetResponse(data);
    }

    /**
     * @param data Data byte array of OutSide Rtc Get Response.
     * @brief Method to get the rtc Time
     */
    public void batteryResetResponse(byte[] data) {
        mVsmFormatter.batteryResetResponse(data);
    }

}
