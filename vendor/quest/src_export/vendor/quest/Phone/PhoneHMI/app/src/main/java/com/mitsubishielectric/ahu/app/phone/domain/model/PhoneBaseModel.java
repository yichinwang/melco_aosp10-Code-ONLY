/**
 * @file      PhoneBaseModel.java
 * @brief     Connect the Model to service
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Karthika K S
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.phone.PhoneShortcutManager;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PersonalAccountServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PopupServicePresenter;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief This class is used to bind the service and service connection.
 */
public class PhoneBaseModel implements IPhoneModel, IPhoneModel.IInitializeFinished,
        IDeviceDataStatusObserver, IVrStatusObserver, IProjectionScreenShowingObserver {

    /**
     * Singleton instance for IncomingCallModel
     */
    private static IPhoneModel sPhoneBaseModel = null;

    /**
     * ArrayList objects to store popup lists.
     */
    private ConcurrentHashMap<Integer, Integer> mPopupList = new ConcurrentHashMap<>();

    /**
     * Interface instance of ISwitchPhoneTab.
     */
    private ISwitchPhoneTab mSwitchPhoneTabListener;

    /**
     * Interface instance of IConnectionChange.
     */
    private IConnectionChange mConnectionChangeListener;

    /**
     * Interface instance of IVoiceRecognitionChange.
     */
    private IVoiceRecognitionChange mVrChangeListener;

    /**
     * Interface instance of IInitializeFinished to get the bind success
     */
    private final List<IInitializeFinished> mModelListenerList =  new ArrayList<>();

    /**
     *  Instance of PhoneCallbackManagerModel
     */
    private final PhoneCallbackManagerModel mPhoneCallbackManagerModel;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to represent module status
     */
    private boolean mSetPhoneModuleUpStatus = true;

    /**
     * Variable to represent DM screen visible status
     */
    private boolean mDmScreenVisible = false;

    /**
     * variable to store object of PhoneServiceInterface
     */
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * variable to store object of DeviceServiceInterface
     */
    private DeviceServiceInterface mDeviceServiceInterface;

    /**
     * variable to store object of PersonalAccountServiceInterface
     */
    private PersonalAccountServiceInterface mPersonalAccountServiceInterface;

    /**
     * Instance of context
     */
    private Context mContext;

    /**
     * variable to store the last viewed tab id.
     */
    private int mLastViewedTabId;

    /**
     * variable to store region of device
     */
    private int mRegion = PhoneHmiConstants.CUSTOM_REGION_CODE;

    /**
     * variable to store vehicle variant
     */
    private int mVehicleVariant = PhoneHmiConstants.CUSTOM_VEHICLE_VARIANT;

    /**
     * variable to store country code of device
     */
    private int mVariantCountryCode = PhoneHmiConstants.CUSTOM_VARIANT_COUNTRY_CODE;

    /**
     * Variable to represent shortcut screen activity status
     */
    private boolean mShortcutActivityStatus = false;

    /**
     * Variable to represent product enabled Status
     */
    private boolean mProductEnabledStatus = false;

    /**
     * @brief Constructor
     */
    private PhoneBaseModel() {
        mPhoneCallbackManagerModel = PhoneCallbackManagerModel.getInstance();
        mDeviceServiceInterface = DeviceServiceInterface.getInstance();
        mPhoneServiceInterface = PhoneServiceInterface.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mPersonalAccountServiceInterface = PersonalAccountServiceInterface.getInstance();
        setListener();
    }

    /**
     * @brief Method used to add listeners.
     */
    private void setListener() {
        TraceLog.entryLog();
        addListener();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to get the singleton instance of PhoneBaseModel.
     * @return IPhoneModel : Instance of phone base model
     */
    public static synchronized IPhoneModel getInstance() {
        TraceLog.entryLog();
        if (sPhoneBaseModel == null) {
            sPhoneBaseModel = new PhoneBaseModel();
        }
        TraceLog.exitLog();
        return sPhoneBaseModel;
    }

    /**
     * @brief Method to return the Context object
     * @return Context - Intance of Context set
     */
    @Override
    public Context getContext() {
        return mContext;
    }

    /**
     * @brief Method used to set call status change listener object.
     * @param listener : Model interface reference to update bind details from model to
     *        presenter.
     */
    public void setInitializeFinishedListener(IInitializeFinished listener) {
        TraceLog.entryLog();
        if (listener != null) {
            mModelListenerList.add(listener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to bind service
     * @param context : Object of context
     */
    @Override
    public void initialize(Context context) {
        TraceLog.entryLog();
        mContext = context;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Phonebasemodel initialize");
        mLogUtility.info(PhoneHmiLogIds.PHONE_BASE_MODEL_INITIALIZE);
        mPhoneServiceInterface.bindService(context);
        mDeviceServiceInterface.bindService(context);
        mPersonalAccountServiceInterface.bindService(context);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to unbind service
     * @param context : Object of context
     */
    @Override
    public void deInitialize(Context context) {
        TraceLog.entryLog();
        boolean phoneServiceStatus = mPhoneServiceInterface.getPhoneServiceConnected();
        boolean deviceManagerServiceStatus = mDeviceServiceInterface.getDeviceServiceConnected();
        boolean personalAccountServiceStatus
                = mPersonalAccountServiceInterface.getPersonalAccountServiceConnected();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                "phoneServiceStatus : " + phoneServiceStatus
                        + " deviceManagerServiceStatus : " + deviceManagerServiceStatus
                        + " personalAccountServiceStatus : " + personalAccountServiceStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_SERVICE_STATUS, phoneServiceStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_DEVICE_MANAGER_SERVICE_STATUS, deviceManagerServiceStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_PERSONAL_ACCOUNT_SERVICE_STATUS, personalAccountServiceStatus);
        if (phoneServiceStatus) {
            mPhoneServiceInterface.unbindService();
        } else {
            // Do nothing
        }

        if (deviceManagerServiceStatus) {
            mDeviceServiceInterface.unbindService();
        } else {
            // Do nothing
        }

        if (personalAccountServiceStatus) {
            mPersonalAccountServiceInterface.unbindService();
        } else {
            // Do nothing
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to add listener of CallbackManager.
     */
    @Override
    public void addListener() {
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE,
                this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants
                        .TYPE_VOICE_RECOGNITION_STATUS_CHANGE, this);
        mPhoneCallbackManagerModel.registerObserver(PhoneHmiConstants
                        .TYPE_PROJECTION_SCREEN_SHOWING, this);
    }

    /**
     * @brief Method to register tune scroll knob key.
     */
    @Override
    public void registerTuneScrollKnobKey() {
        TraceLog.entryLog();
        if (mPhoneServiceInterface != null) {
            mPhoneServiceInterface.registerTuneKnobScrollKey();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unregister tune scroll knob key.
     */
    @Override
    public void unregisterTuneScrollKnobKey() {
        TraceLog.entryLog();
        if (mPhoneServiceInterface != null) {
            mPhoneServiceInterface.unregisterTuneKnobScrollKey();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to stop voice recognition
     */
    @Override
    public void stopVoiceRecognition() {
        TraceLog.entryLog();
        if (mPhoneServiceInterface != null) {
            mPhoneServiceInterface.stopVoiceRecognition();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to remove listener of CallbackManager.
     */
    @Override
    public void removeListener() {
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_SERVICE_BIND_STATUS,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants.TYPE_DEVICE_DATA_STATUS_CHANGE,
                this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants
                        .TYPE_VOICE_RECOGNITION_STATUS_CHANGE, this);
        mPhoneCallbackManagerModel.unRegisterObserver(PhoneHmiConstants
                        .TYPE_PROJECTION_SCREEN_SHOWING, this);
    }

    /**
     * @brief Overridden function used to set service reference.
     */
    @Override
    public void onBindSuccess() {
        TraceLog.entryLog();
        Iterator<IInitializeFinished> iterator = mModelListenerList.iterator();
        while (iterator.hasNext()) {
            IInitializeFinished listener = iterator.next();
            if (listener != null) {
                listener.onBindSuccess();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to set service reference.
     */
    @Override
    public void onRebindSuccess() {
        TraceLog.entryLog();
        //Do nothing
        TraceLog.exitLog();
    }

    /**
     * @brief The method is used to set the ISwitchPhoneTab listener
     * @param switchCallTab : Contains the ISwitchPhoneTab instance.
     */
    @Override
    public void setPhonePresenter(ISwitchPhoneTab switchCallTab) {
        if (switchCallTab != null) {
            mSwitchPhoneTabListener = switchCallTab;
        }
    }

    /**
     * @brief The method is used to set the IDeviceConnectionStatus listener
     * @param listener : Contains the IDeviceConnectionStatus instance.
     */
    @Override
    public void setDeviceDataStatusChangeListener(IConnectionChange listener) {
        if (listener != null) {
            mConnectionChangeListener = listener;
        }
    }

    /**
     * @brief The method is used to set the IVoiceRecognitionChange listener
     * @param listener : Contains the IVoiceRecognitionChange instance.
     */
    @Override
    public void setVrStatusChangeListener(IVoiceRecognitionChange listener) {
        if (listener != null) {
            mVrChangeListener = listener;
        }
    }

    /**
     *@brief Method invoked when device status is changed.
     *@param deviceData : Instance of DeviceData.
     */
    @Override
    public void onDeviceDataStatusChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        // Do nothing.
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to notify the call status changes to phone fragment presenter
     */
    @Override
    public void rebindSuccessDeviceManager() {
        //Do nothing
    }

    /**
     * @brief This method is used for handling the supported profile list change event
     *        from service.
     *@param deviceData : Instance of DeviceData.
     */
    @Override
    public void onSupportedProfileListChanged(@NonNull DeviceData deviceData) {
        // Do nothing.
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        // Do nothing.
    }

    /**
     * @brief to handle the connected device details events.
     * @param deviceData : instance of DeviceData
     */
    @Override
    public void onAudioGatewayStateChanged(DeviceData deviceData) {
        // Need to implement
    }

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    @Override
    public void onHfpConnectionStatusChanged(@NonNull String deviceId, @NonNull int hfpStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "hfpStatus=> " + hfpStatus);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BASE_HFP_CONNECTION_STATUS, hfpStatus);

        if (hfpStatus == PhoneHmiConstants.FUNCTION_STATE_CONNECT) {
            onConnected();
            //Inform the PhoneShortcutManager about device connection for update the
            //shortcuts with disabled state
            PhoneShortcutManager.getInstance().onDeviceConnected(deviceId);
        } else if (hfpStatus == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT) {
            //When device is disconnected,need to transit into 'Devices' tab.
            onDisconnected(deviceId);
            //Inform the PhoneShortcutManager about device connection for update the
            //shortcuts with disabled state
            PhoneShortcutManager.getInstance().onDeviceDisconnected(deviceId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid connection status");
            mLogUtility.info(PhoneHmiLogIds.PHONE_BASE_INVALID_CONNECTION_STATUS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when PBAP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param pbapStatus : PBAP status.
     */
    @Override
    public void onPbapConnectionStatusChanged(String deviceId, int pbapStatus) {
        // Do nothing.
    }

    /**
     * @brief This method will be invoked when A2dp connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param a2dpStatus : A2dp status.
     */
    @Override
    public void onA2dpConnectionStatusChanged(String deviceId, int a2dpStatus) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_BASE_A2DP_CONNECTION_STATUS, a2dpStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when AVRCP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param avrcpStatus : AVRCP status.
     */
    @Override
    public void onAvrcpConnectionStatusChanged(String deviceId, int avrcpStatus) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PHONE_BASE_AVRCP_CONNECTION_STATUS, avrcpStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This method invoked when any device is deleted from HU
     * @param deviceId : represents the device id of deleted device .
     * @param isLeastUsedDevice : True if deleted device is least used device otherwise false
     * @param deviceData : represents the device data of deleted device .
     */
    @Override
    public void onDeviceDeletion(String deviceId, boolean isLeastUsedDevice, DeviceData deviceData) {
        //Do nothing.
    }

    /**
     * @brief This method will be invoked when Projection connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param projectionStatus : Projection status.
     * @param profileType : Type of Projection used.
     */
    @Override
    public void onProjectionConnectionStatusChanged(String deviceId, int projectionStatus, int
            profileType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId=> " + deviceId
                + " projectionStatus=> " + projectionStatus + " profileType=> " + profileType);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BASE_PROJECTION_CONNECTION_STATUS_DEVICE_ID,
                deviceId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BASE_PROJECTION_CONNECTION_STATUS,
                new Integer[]{projectionStatus, profileType});
        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.changeTabEnableStatus();
            mConnectionChangeListener.onProjectionConnectionStatusChanged(deviceId, projectionStatus, profileType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Bluetooth device capabilities changed.
     * @param deviceId : Device MAC address.
     */
    @Override
    public void onBtDeviceCapabilitiesChanged(String deviceId) {
        //Do nothing
    }

    /**
     * @brief Method used for notifying tbm call state change.
     * @param eCallStatus : Represents the E call status.
     */
    @Override
    public void notifyTbmCallStateChanged(int eCallStatus) {
        //Do nothing.
    }

    /**
     * @brief Overridden function used to reset the phone tab.
     */
    @Override
    public void resetPhoneTab() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PBM resetPhoneTab() entry");
        mLogUtility.info(PhoneHmiLogIds.PBM_RESET_PHONE_TAB_ENTRY);
        if (mSwitchPhoneTabListener != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "mSwitchPhoneTabListener.resetPhoneTab() called in resetPhoneTab");
            mSwitchPhoneTabListener.resetPhoneTab();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "SwitchPhoneTabListener is null");
            mLogUtility.info(PhoneHmiLogIds.PBM_RPT_SWITCH_PHN_TAB_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method for switch to call tab
     * @param callDataList : contains list of call data
     */
    @Override
    public void switchToCallTab(List<CallData> callDataList) {
        TraceLog.entryLog();
        if (mSwitchPhoneTabListener != null) {
            mSwitchPhoneTabListener.switchToCallTab(callDataList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to enable shortcut calls.
     * @param deviceId : Contains device id
     */
    @Override
    public void isShortcutEnable(String deviceId) {
        TraceLog.entryLog();
        if (mSwitchPhoneTabListener != null) {
            mSwitchPhoneTabListener.isShortcutEnable(deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to send incoming call status to the view.
     * @param callData : Contains the Incoming call details
     * @param incomingStatus :Contains the call status used to check whether it is an Incoming call
     */
    @Override
    public void incomingCallStatusChanged(CallData callData, boolean incomingStatus) {
        TraceLog.entryLog();
        if (mSwitchPhoneTabListener != null) {
            mSwitchPhoneTabListener.incomingCallStatusChanged(callData, incomingStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set display status of phone screen
     * @param displayState : display state of phone screen
     */
    @Override
    public void setPhoneDisplayStatus(int displayState) {
        TraceLog.entryLog();
        if (mPhoneServiceInterface != null) {
            mPhoneServiceInterface.setPhoneDisplayState(displayState);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PBM_SPDS_MPHN_SRVC_INTRFCE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set module up status.
     * @param status : status of phone module.
     */
    @Override
    public void setPhoneModuleActiveStatus(boolean status) {
        mSetPhoneModuleUpStatus = status;
    }

    /**
     * @brief Function used to set display status of DM screen.
     * @param status : status of DM screen.
     */
    @Override
    public void setDmScreenActiveStatus(boolean status) {
        mDmScreenVisible = status;
    }

    /**
     * @brief Function used to get display status of DM screen.
     * @return boolean : DM screen active status
     */
    @Override
    public boolean getDmScreenActiveStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getDmScreenActiveStatus:" + mDmScreenVisible);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BASE_DM_SCREEN_ACTV_STATUS,
                mDmScreenVisible);
        return mDmScreenVisible;
    }


    /**
     * @brief Function used to get module up status.
     */
    @Override
    public boolean getPhoneModuleActiveStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "GetPhoneModuleUpStatus : "
                + mSetPhoneModuleUpStatus);
        return mSetPhoneModuleUpStatus;
    }

    /**
     * @brief Function used to get shortcut activity up status.
     */
    @Override
    public boolean getShortcutActivityStatus() {
        return mShortcutActivityStatus;
    }

    /**
     * @brief Function used to get shortcut activity up status.
     * @param shortcutActivityStatus : status of shortcut activity.
     */
    @Override
    public void setShortcutActivityStatus(boolean shortcutActivityStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SCA status : " + shortcutActivityStatus);
        this.mShortcutActivityStatus = shortcutActivityStatus;
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to handle device disconnection.
     * @param deviceId : Id of a particular device.
     */
    private void onDisconnected(@NonNull String deviceId) {
        TraceLog.entryLog();
        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.onDisconnected(deviceId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle device connection.
     */
    private void onConnected() {
        TraceLog.entryLog();
        if (mConnectionChangeListener != null) {
            mConnectionChangeListener.onConnected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to notify voice recognition status
     * @param vrStatus : Voice recognition status.1 if voice recognition starts else 0.
     */
    @Override
    public void voiceRecognitionStatusChanged(@PhoneHmiConstants.VoiceRecognition int vrStatus) {
        TraceLog.entryLog();
        if (mVrChangeListener != null) {
            mVrChangeListener.voiceRecognitionStatusChanged(vrStatus);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "VrChangeListener is null");
            mLogUtility.warn(PhoneHmiLogIds.PBM_VRSC_MVR_CHANGE_LSTNR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to set the popups list.
     * @param popupList : Contains the popup list
     */
    @Override
    public void setPopupList(ConcurrentHashMap<Integer, Integer> popupList) {
        TraceLog.entryLog();
        mPopupList = popupList;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPopupList : " + mPopupList);
        if (mPopupList != null && !mPopupList.isEmpty()) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_BASE_MODEL_PRESENTER_SET_POPUP_LIST, mPopupList.size(),
                    "mPopupList = " + mPopupList.toString());
            mLogUtility.info(PhoneHmiLogIds.PHONE_BASE_MODEL_PRESENTER_SET_POPUP_LIST_DETAILS, mPopupList.toString());
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PBM_SPL_MPOPUP_LIST_NULL);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to get popups list.
     * @return ConcurrentHashMap&lt;Integer, Integer&gt; : Returns the popup list.
     */
    @Override
    public ConcurrentHashMap<Integer, Integer> getPopupList() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mPopupList : " + mPopupList);
        if (mPopupList != null && !mPopupList.isEmpty()) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_BASE_MODEL_PRESENTER_GET_POPUP_LIST, mPopupList.size(),
                    "mPopupList = " + mPopupList);
            mLogUtility.info(PhoneHmiLogIds.PHONE_BASE_MODEL_PRESENTER_GET_POPUP_LIST_DETAILS, mPopupList.toString());
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PBM_CHM_MPOPUP_LIST_NULL);
        }
        return mPopupList;
    }

    /**
     * @brief Overridden function used to check and clear the popup Id from popup list.
     * @param popupId : Contains the popup Id which needs to be clear
     * @param receiptNumber : Contains the popup receipt number.
     */
    @Override
    public void clearPopupId(int popupId, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "popupId : "
                + popupId + " receiptNumber : " + receiptNumber);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BASE_MODEL_CLEAR_POPUP_ID, new Integer[]{popupId, receiptNumber},
                "popupId_" + popupId + "_receiptNumber" + receiptNumber);
        if (mPopupList != null && mPopupList.containsKey(popupId)
                && mPopupList.get(popupId) != null && mPopupList.get(popupId) == receiptNumber) {
            mPopupList.remove(popupId);
        } else {
            // Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset the auto connection.
     */
    @Override
    public void resetAutoConnection() {
        TraceLog.entryLog();
        mDeviceServiceInterface.resetAutoConnection();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the last viewed tab id.
     * @param lastViewedTabId : Last viewed tab id.
     */
    @Override
    public void setLastViewedTab(int lastViewedTabId) {
        mLastViewedTabId = lastViewedTabId;
    }

    /**
     * @brief Method used to get the last viewed tab id.
     * @return int : return last viewed tab id.
     */
    @Override
    public int getLastViewedTab() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mLastViewedTabId" + mLastViewedTabId);
        mLogUtility.info(PhoneHmiLogIds.PHONE_BASE_GET_LAST_VIWD_TAB,
                mLastViewedTabId);
        return mLastViewedTabId;
    }

    /**
     * @brief Method used to get the region.
     * @return int : return region.
     */
    @Override
    public int getRegion() {
        if (mRegion < PhoneHmiConstants.CONSTANT_ZERO) {
            mRegion = mPhoneServiceInterface.getMarketArea();
        }
        return mRegion;
    }

    /**
     * @brief Method used to get the vehicle variant.
     * @return int : return vehicle variant.
     */
    @Override
    public int getVehicleVariant() {
        if (mVehicleVariant < PhoneHmiConstants.CONSTANT_ZERO) {
            mVehicleVariant = mPhoneServiceInterface.getVehicleModel();
        }
        return mVehicleVariant;
    }

    /**
     * @brief Method used to get the country code.
     * @return int : return country code.
     */
    @Override
    public int getVariantCountryCode() {
        if (mVariantCountryCode < PhoneHmiConstants.CONSTANT_ZERO) {
            mVariantCountryCode = mPhoneServiceInterface.getVariantCountryCode();
        }
        return mVariantCountryCode;
    }

    /**
     * @brief Method used to trigger when ever projection screen showing.
     * @param isShowing : true if projection screen is in foreground
     */
    @Override
    public void onProjectionScreenShowing(boolean isShowing) {
        mLogUtility.info(PhoneHmiLogIds.PBM_ON_PROJECTION_SCREEN_SHOWING, isShowing);
        // CACDF-59715: Close popup when projection screen is showing
        if (isShowing) {
            PopupServicePresenter.getInstance(mContext).cancelAllPopups();
            //FRCR-1073:Remove APP menu highlight if projection screen is in foreground
            PhoneFragmentPresenter.getInstance().removeAppMenuHighlight(mContext);
        } else {
            // Ignore notification
        }
    }

    /**
     * @brief Method to notify package name while top activity changed.
     * @param packageName : package name.
     */
    @Override
    public void packageNameOnTopActivityChanged(String packageName) {
        //Do nothing
    }

    /**
     * @brief Method to get product enabled Status.
     * @return boolean : Return product enabled status.
     */
    @Override
    public boolean getProductEnabledStatus() {
        return mProductEnabledStatus;
    }

    /**
     * @brief Method to save product enabled Status.
     * @param productEnabledStatus : boolean product enabled status
     */
    @Override
    public void setProductEnabledStatus(boolean productEnabledStatus) {
        TraceLog.entryLog();
        this.mProductEnabledStatus = productEnabledStatus;
        mLogUtility.info(PhoneHmiLogIds.IS_PRODUCT_ENABLED, productEnabledStatus);
        TraceLog.exitLog();
    }

}
