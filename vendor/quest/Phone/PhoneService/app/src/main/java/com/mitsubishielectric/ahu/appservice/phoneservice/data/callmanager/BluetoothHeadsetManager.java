/**
 * @file        BluetoothHeadsetManager.java
 * @brief       This file handles Voice recognition initiation.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Albin Gladious Jacob
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.phoneservice.IDeviceManagerServiceStatus;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneExternalInputKeyManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSourceIdConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.reflect.InvocationTargetException;
import java.util.Map;

/**
 * @brief This class handles Voice recognition initiation.
 */
public class BluetoothHeadsetManager {

    /**
     * Constant String for Tracelog.
     */

    private static final String LOG_STOP_VOICE = " Stop Voice recognition ";

    /**
     * Constant String for Tracelog.
     */

    private static final String LOG_BLUETOOTH_OBJECT_NULL = "BluetoothDevice object is null";

    /**
     * Constant String for Tracelog.
     */

    private static final String LOG_VR_DISCONNECTED = "vr disconnected";

    /**
     *  Static instance of BluetoothHeadsetManager
     */
    private static BluetoothHeadsetManager sInstance;

    /**
     * Instance of VrStatusTransfer.
     */
    private IVrStatusTransfer mIVrStatusTransfer;

    /**
     * Variable for VR status
     */
    private int mVrStatus = PhoneServiceConstants.VOICE_RECOGNITION_DISCONNECTED;


    /**
     * Variable for storing call active status
     */
    private boolean mIsCallActive = false;

    /**
     * Variable for storing the ongoing VR status
     */
    private boolean mIsVrOnGoing = false;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Application context instance
     */
    private final Context mContext;

    /**
     * Receiver object for listening VR events
     */
    private final VrEventReceiver mVrEventReceiver;

    /**
     * Instance of IDeviceManagerServiceStatus interface.
     */
    private final IDeviceManagerServiceStatus mIDeviceServiceStatus;

    /**
     * Instance of Object to get BluetoothProfile object
     */
    private Object mVrProxy = null;

    /**
     * Instance of PhoneServiceUtilities
     */
    private PhoneServiceUtilities mPhoneServiceUtilities;

    /**
     * Instance of BluetoothDevice
     */
    private BluetoothDevice mBluetoothDevice;

    /**
     * Instance of PhoneExternalInputKeyManager.
     */
    private PhoneExternalInputKeyManager mPhoneExternalInputKeyManager;

    /**
     * @brief Constructor performs initialisation and registers receiver.
     * @param context : Service context.
     * @param deviceConnectionListener : IDeviceManagerServiceStatus interface instance
     */
    private BluetoothHeadsetManager(Context context,
                                   IDeviceManagerServiceStatus deviceConnectionListener) {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        TraceLog.entryLog();
        mContext = context;
        mVrEventReceiver = new VrEventReceiver();
        mPhoneServiceUtilities = new PhoneServiceUtilities(context);
        mIDeviceServiceStatus = deviceConnectionListener;
        mPhoneExternalInputKeyManager = PhoneExternalInputKeyManager.getInstance(mContext);
        getProfileProxy();
        registerReceiver();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get singleton instance of BluetoothHeadsetManager
     * @param context : Instance of context
     * @param deviceConnectionListener : instance of IDeviceManagerServiceStatus
     * @return BluetoothHeadsetManager : instance of BluetoothHeadsetManager
     */
    public static synchronized BluetoothHeadsetManager getInstance(Context context,
            IDeviceManagerServiceStatus deviceConnectionListener) {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new BluetoothHeadsetManager(context, deviceConnectionListener);
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Function used to register VR events
     */
    private void registerReceiver() {
        TraceLog.entryLog();
        IntentFilter filter = new IntentFilter();
        filter.addAction(PhoneServiceConstants.ACTION_AG_EVENT);
        mContext.registerReceiver(mVrEventReceiver, filter);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send VR broadcast.
     * @param isVrConnected : Vr connected status
     * @param deviceId : deviceId of the device
     */
    private void sendVrBroadcast(boolean isVrConnected, String deviceId) {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_VR_CONNECTION_STATUS,
                " VR_status :" + isVrConnected + " DeviceId : " + deviceId);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "isVrConnected " + isVrConnected + " DeviceId : " + deviceId);
        bundle.putString(PhoneConstants.BUNDLE_DEVICE_ADDRESS, deviceId);
        if (isVrConnected) {
            bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.VR_CONNECTED);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "VR_CONNECTED ");
        } else {
            bundle.putInt(DeviceConstants.BUNDLE_POPUP_TYPE, DeviceConstants.PopupType.VR_DISCONNECTED);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "VR_DISCONNECTED ");
        }

        Intent intent = new Intent();
        intent.setAction(PhoneServiceConstants.PHONE_BROADCAST_ACTION);
        intent.putExtras(bundle);
        mPhoneServiceUtilities.sendIntentToHmi(intent, bundle);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "sendIntentToHmi ");
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start Voice Recognition
     * @param device : Bluetooth device
     * @return boolean: True if the operation was success otherwise false
     */
    public boolean startVoiceRecognition(BluetoothDevice device) {
        TraceLog.entryLog();
        boolean returnValue = false;
        if (device != null) {
            try {
                returnValue = (boolean) mVrProxy.getClass()
                        .getMethod(PhoneServiceConstants.METHOD_START_VOICE_RECOGNITION,
                                BluetoothDevice.class)
                        .invoke(mVrProxy, device);
                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_START_VOICE_RECOGNITION_BHMANANGER,
                        "startVoiceRecognition", "started VoiceRecognition");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "startVoiceRecognition");
            } catch (NoSuchMethodException | IllegalAccessException
                    | InvocationTargetException exception) {
                TraceLog.exceptionLog(" Start Voice recognition ", exception);
                mLogerInstance.error(PhoneServiceLogIds
                                .PS_BHM_START_VOICE_RECOGNITION_STATUS_CHANGED_ILLEGAL_ACCESS_EXCEPTION,
                        exception.getMessage(), " Start Voice recognition " + exception);
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PS_BHM_START_VOICE_RECOGNITION_DEVICE_ID_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId is null");
        }
        TraceLog.exitLog();
        return returnValue;
    }

    /**
     * @brief Method to stop Voice Recognition
     * @return boolean: True if the operation was success otherwise false
     */
    public boolean stopVoiceRecognition() {
        TraceLog.entryLog();
        boolean returnValue = false;
        if (mBluetoothDevice != null && mVrProxy != null) {
            try {
                returnValue = (boolean) mVrProxy.getClass()
                        .getMethod(PhoneServiceConstants.METHOD_STOP_VOICE_RECOGNITION,
                                BluetoothDevice.class)
                        .invoke(mVrProxy, mBluetoothDevice);
                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_STOP_VOICE_RECOGNITION, "stopVoiceRecognition");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "stopVoiceRecognition");
            } catch (NoSuchMethodException | IllegalAccessException
                    | InvocationTargetException exception) {
                TraceLog.exceptionLog(LOG_STOP_VOICE, exception);
                mLogerInstance.error(PhoneServiceLogIds
                                .PS_BHM_STOP_VOICE_RECOGNITION_STATUS_CHANGED_ILLEGAL_ACCESS_EXCEPTION,
                        exception.getMessage(), LOG_STOP_VOICE + exception);
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_BLUETOOTH_OBJECT_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_BLUETOOTH_OBJECT_NULL);
        }
        TraceLog.exitLog();
        return returnValue;
    }

    /**
     * @brief Method to get Audio state.
     * @param bluetoothDevice : bluetooth device name
     * @return int : audio state.
     */
    public int getAudioState(@NonNull BluetoothDevice bluetoothDevice) {
        int audioState = PhoneServiceConstants.DEFAULT_AUDIO_STATE;
        try {
            if (mVrProxy != null) {
                audioState = (int) mVrProxy.getClass()
                        .getMethod(PhoneServiceConstants.METHOD_GET_AUDIO_STATE,
                                BluetoothDevice.class)
                        .invoke(mVrProxy, bluetoothDevice);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                        "audio state " + audioState);
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.BHM_GAS_MVR_PROXY_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                        "BHM getAudioState mVrProxy is null");

            }
        } catch (NoSuchMethodException | IllegalAccessException
                | InvocationTargetException exception) {
            TraceLog.exceptionLog(LOG_STOP_VOICE, exception);
            mLogerInstance.error(PhoneServiceLogIds
                            .PS_BHM_STOP_VOICE_RECOGNITION_STATUS_CHANGED_ILLEGAL_ACCESS_EXCEPTION,
                    exception.getMessage(), LOG_STOP_VOICE + exception);
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                "audio state return " + audioState);
        return audioState;
    }

    /**
     * @brief Function used to get the profile proxy object
     */
    private void getProfileProxy() {
        TraceLog.entryLog();
        final BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
        BluetoothHeadsetServiceConnection mProfileListener = new BluetoothHeadsetServiceConnection();
        try {
            // get the field value of FIELD_HEADSET_CLIENT from BluetoothProfile class
            final int bluetoothClientProfile = BluetoothProfile.class
                    .getField(PhoneServiceConstants.FIELD_HEADSET_CLIENT).getInt(null);
            btAdapter.getProfileProxy(mContext, mProfileListener, bluetoothClientProfile);
            mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_PROFILE_PROXY_FOR_HFP,
                    "getProfileProxy() for HFP called ");
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                    "getProfileProxy() for HFP called ");
        } catch (IllegalAccessException | NoSuchFieldException exception) {
            mLogerInstance.error(PhoneServiceLogIds.PHONE_SERVICE_BLURTOOTH_HEADSET_MANAGER_PROFILE_PROXY_EXCEPTION,
                    "BluetoothHeadsetManangerException in HFP getProfileProxy()",
                    "Exception in HFP getProfileProxy()" + exception);
            TraceLog.exceptionLog("Exception in HFP getProfileProxy()", exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notifying voice recognition connection change
     * @param intent : The intent being received
     */
    void notifyVrChange(Intent intent) {
        TraceLog.entryLog();
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        PhoneServiceManager phoneServiceManager = PhoneServiceManager.getInstance(mContext);
        phoneServiceManager.isProxiNaviPresenceEnabled();
        String vehicleModel = mPhoneExternalInputKeyManager.notifyVehicleInfo();
        mLogerInstance.info(PhoneServiceLogIds.PS_BHM_NOTIFY_VR_VEHICLE_INFO, vehicleModel);
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "BHM notifyvr Vehicle info: " + vehicleModel);
        if (intent != null) {
            mVrStatus = intent.getIntExtra(PhoneServiceConstants
                    .EXTRA_VOICE_RECOGNITION, PhoneServiceConstants.INVALID_AG_EVENT_STATUS);
            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            if (device != null) {
                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_VOICE_RECOGNITION_STATUS,
                        mVrStatus, "Voice recognition Status :" + mVrStatus);
                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_EXTRAS,
                        " Extras intent");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Voice recognition Status :"
                        + mVrStatus + " Extras " + intent.getExtras().toString());
                if (PhoneServiceConstants.INVALID_AG_EVENT_STATUS != mVrStatus) {
                    if (mIVrStatusTransfer != null) {
                        mIVrStatusTransfer.setVrState(mVrStatus);
                    }
                    mIDeviceServiceStatus.notifyVoiceRecognitionStatusChange(mVrStatus);
                    mIDeviceServiceStatus.notifyVoiceRecognitionStatusToMedia(intent, mVrStatus);
                    if (phoneAudioManager != null) {
                        String deviceId = device.getAddress();
                        if (deviceId != null) {
                            if (mVrStatus == PhoneServiceConstants.VOICE_RECOGNITION_CONNECTED) {
                                mIsVrOnGoing = true;
                                mIDeviceServiceStatus.notifyVoiceRecognitionEnableDisable(PhoneServiceConstants
                                        .VOICE_RECOGNITION_CONNECTED);
                                mBluetoothDevice = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                                mPhoneExternalInputKeyManager.subscribeMediaSwcKeys();
                                mLogerInstance.info(PhoneServiceLogIds.PS_NOTIFY_VR_SUBSCRIBE_ANS_KEY_DUV);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "PS notify vr subscribe ans key DUV");
                                mPhoneExternalInputKeyManager.subscribePhoneVrKeys();
                                // Fix for CACDF-102562 SWC preset up can be performed during VR fix
                                checkCallOrVrActive();
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " BHSM subscribeMediaSwcKeys");
                                // CACAQ-9197 - Audio source id 108 is used for VR.
                                phoneAudioManager.manageVrAudio(mVrStatus,
                                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR);
                                //CACDF-119890: send the deviceId along with siri status to HMI
                                sendVrBroadcast(true, deviceId);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "vr mange audio connected");
                                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_VR_CONNECTED,
                                        "vr connected");
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "vr connected");
                            } else if (mVrStatus == PhoneServiceConstants.VOICE_RECOGNITION_DISCONNECTED) {
                                mIDeviceServiceStatus.notifyVoiceRecognitionEnableDisable(PhoneServiceConstants
                                        .VOICE_RECOGNITION_DISCONNECTED);
                                mBluetoothDevice = null;
                                mIsVrOnGoing = false;
                                mPhoneExternalInputKeyManager.unsubscribeMediaSwcKeys();

                                boolean dialCallStatus = phoneServiceManager.isDialCallAvailable();
                                if (checkAndUnSubscribeVrKeys(dialCallStatus, vehicleModel)) {
                                    //unsubscribe phone vr keys on bt disconnect
                                    mLogerInstance.info(PhoneServiceLogIds.PS_NV_UNSUBSCRIBE_ANS_KEY_DUV);
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG,
                                            "notifyVrChange Unsubscribe ans key DUV");
                                    mPhoneExternalInputKeyManager.unsubscribePhoneVrKeys();
                                }
                                //CACSS-14069 : Unsubscribe phone pick up key for alexa
                                mPhoneExternalInputKeyManager.unsubscribePhonePickUpKeys();
                                checkCallOrVrActive();
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, " BHSM unsubscribeMediaSwcKeys");
                                phoneAudioManager.manageVrAudio(mVrStatus,
                                        AudioSourceIdConstants.AUDIOSOURCE_ID_INF_BLUETOOTH_VR);
                                //CACDF-119890: send the deviceId along with siri status to HMI
                                sendVrBroadcast(false, deviceId);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "vr mange audio disconnected");
                                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_VR_DISCONNECTED);
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, LOG_VR_DISCONNECTED);
                            } else {
                                mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_INVALID_VR_STATUS);
                                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Invalid vr status");
                            }
                        } else {
                            mLogerInstance.warn(PhoneServiceLogIds.BHM_DEVICE_ID_NULL);
                            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "DEVICE ID NULL");
                        }
                    }
                } else {
                    mVrStatus = PhoneServiceConstants.VOICE_RECOGNITION_DISCONNECTED;
                    mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_INVALID_AG_EVENT);
                    TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "Invalid AG event");
                }
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_DEVICE_NULL);
                TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "device is null");
                mVrStatus = PhoneServiceConstants.VOICE_RECOGNITION_DISCONNECTED;
                mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_INVALID_AG_EVENT);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Invalid AG event");
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_INTENT_NULL);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Intent is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Media SWC key subscription and unsubscription based on call and VR active status
     */
    public void checkCallOrVrActive() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "BHS mIsVrOnGoing : " + mIsVrOnGoing
                + "BHS isCallActive : " + mIsCallActive);
        mLogerInstance.info(PhoneServiceLogIds.PS_BHS_VR_CONNECTION_STATUS, mIsVrOnGoing);
        mLogerInstance.info(PhoneServiceLogIds.PS_BHS_ACTIVE_CALL_STATUS, mIsCallActive);
        // Media SWC key is subscribed if either call or VR is active
        if (mIsCallActive || mIsVrOnGoing) {
            mPhoneExternalInputKeyManager.subscribeMediaSwcKeys();
            mLogerInstance.info(PhoneServiceLogIds.PS_BHS_SUBSCRIBE_MEDIA_SWC_KEY);
        } else {
            mPhoneExternalInputKeyManager.unsubscribeMediaSwcKeys();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for setting active call status
     * @param isCallActive : Call active status
     */

    public void setCallActive(boolean isCallActive) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "BHS isCallActive : " + isCallActive);
        mIsCallActive = isCallActive;
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_VOICE_RECOGNITION_STATUS,
                mIsCallActive);
        TraceLog.exitLog();

    }

    /**
     * @brief Method for getting voice recognition connection status
     * @return  boolean : VR status
     */
    public boolean getVrStatus() {
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mVrStatus" + mIsVrOnGoing);
        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_VOICE_RECOGNITION_STATUS,
                mIsVrOnGoing);
        return mIsVrOnGoing;
    }

    /**
     * @brief Function used to broadcast VR status
     * @param isConnected : VR connection status
     * @param deviceId : deviceId of VR Phone
     */
    public void broadCastVrStatus(boolean isConnected, String deviceId) {
        TraceLog.entryLog();
        if (isConnected) {
            if (mIVrStatusTransfer != null) {
                mIVrStatusTransfer.manageFakeCallAudio(PhoneServiceConstants.FAKE_CALL_ACTIVE);
                sendVrBroadcast(true, deviceId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "sending VrBroadcast");
            } else {
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "mIVrStatusTransfer null");
            }
        } else {
            if (mIVrStatusTransfer != null) {
                mIVrStatusTransfer.manageFakeCallAudio(PhoneServiceConstants.FAKE_CALL_INACTIVE);
                sendVrBroadcast(false, deviceId);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "removing VrBroadcast");
            } else {
                TraceLog.log(Log.WARN, PhoneServiceConstants.TAG, "mIVrStatusTransfer null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send dtmf tone
     * @param bluetoothDevice : bluetooth device
     * @param digit : dtmf tone digit
     * @return boolean : True if the operation was success otherwise false
     */
    public boolean sendDtmf(BluetoothDevice bluetoothDevice, byte digit) {
        TraceLog.entryLog();
        boolean returnValue = false;

        if (bluetoothDevice != null && mVrProxy != null) {
            try {
                returnValue = (boolean) mVrProxy.getClass()
                        .getMethod(PhoneServiceConstants.METHOD_PLAY_DTMF_TONE,
                                BluetoothDevice.class, byte.class)
                        .invoke(mVrProxy, bluetoothDevice, digit);
                mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_SEND_DTMF, "sendDtmf");
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "sendDtmf");
            } catch (NoSuchMethodException | IllegalAccessException
                    | InvocationTargetException exception) {
                TraceLog.exceptionLog(" Send DTMF  ", exception);
                mLogerInstance.error(PhoneServiceLogIds
                                .PS_BHM_SEND_DTMF_STATUS_CHANGED_ILLEGAL_ACCESS_EXCEPTION,
                        exception.getMessage(), " send Dtmf tone" + exception);
            }
        } else {
            mLogerInstance.warn(PhoneServiceLogIds.PHONE_SERVICE_BLUETOOTH_OBJECT_NULL);
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, LOG_BLUETOOTH_OBJECT_NULL);
        }
        TraceLog.exitLog();
        return returnValue;

    }

    /**
     * @brief Method to check VR status and disconnect.
     * @param deviceId : id of the device.
     */
    public void handleVoiceRecognitionOnBtDisconnect(String deviceId) {
        TraceLog.entryLog();
        PhoneAudioManager phoneAudioManager = PhoneAudioManager.getInstance();
        PhoneServiceManager phoneServiceManager = PhoneServiceManager.getInstance(mContext);
        phoneServiceManager.isProxiNaviPresenceEnabled();
        String vehicleModel = mPhoneExternalInputKeyManager.notifyVehicleInfo();
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "hvrobd_vr vehicleModel :" + vehicleModel);
        mLogerInstance.info(PhoneServiceLogIds.PS_HVROBD_VEHICLE_MODEL, vehicleModel);
        if (mBluetoothDevice != null) {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "hvrobd_vr_ongoing_status:" + mIsVrOnGoing);
            mLogerInstance.info(PhoneServiceLogIds.PS_HVROBD_VR_STATUS, "VR_ONGOING_STATUS: " + mIsVrOnGoing);
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceId: " + deviceId
                    + " getAddress: " + mBluetoothDevice.getAddress());
            mLogerInstance.info(PhoneServiceLogIds.PS_HVROBD_DEVICE_ID, "deviceId: " + deviceId);
            mLogerInstance.info(PhoneServiceLogIds.PS_HVROBD_GET_ADDRESS_ID,
                    "getAddress: " + mBluetoothDevice.getAddress());
            if (deviceId != null && deviceId.equals(mBluetoothDevice.getAddress())) {
                //When Siri status is ongoing and BT device is disconnected(by user interaction/out of range),
                // then VR has to be disconnected.
                if (mIsVrOnGoing) {
                    mIDeviceServiceStatus.notifyVoiceRecognitionEnableDisable(PhoneServiceConstants
                            .VOICE_RECOGNITION_DISCONNECTED);
                    mIsVrOnGoing = false;
                    if (phoneAudioManager != null) {
                        if (mIVrStatusTransfer != null) {
                            mIVrStatusTransfer.setVrState(PhoneServiceConstants
                                    .VOICE_RECOGNITION_DISCONNECTED);
                        }
                        mPhoneExternalInputKeyManager.unsubscribeMediaSwcKeys();
                        boolean dialCallStatus = phoneServiceManager.isDialCallAvailable();
                        if (checkAndUnSubscribeVrKeys(dialCallStatus, vehicleModel)) {
                            //unsubscribe phone vr keys on bt disconnect
                            mLogerInstance.info(PhoneServiceLogIds.PS_HVROBD_UNSUBSCRIBE_ANS_KEY_DUV);
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "HVROBD Unsubscribe ans key DUV");
                            mPhoneExternalInputKeyManager.unsubscribePhoneVrKeys();
                        }
                        Map<String, DeviceData> pairedDeviceListMap = phoneServiceManager.getPairedDeviceList();
                        //CACSS-14069 : Unsubscribe phone pick up key for alexa
                        mPhoneExternalInputKeyManager.unsubscribePhonePickUpKeys();
                        if (pairedDeviceListMap != null && !pairedDeviceListMap.isEmpty()) {
                            DeviceData deviceData = pairedDeviceListMap.get(mBluetoothDevice.getAddress());
                            if (deviceData != null) {
                                boolean appleOrNot = deviceData.isAppleorNot();
                                if (appleOrNot) {
                                    phoneServiceManager.notifySiriStatusToMedia(PhoneConstants.SIRI_ENDED,
                                            mBluetoothDevice.getAddress());
                                } else {
                                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Its android device");
                                }
                            } else {
                                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceData null");
                            }
                        } else {
                            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "pairedDeviceListMap null");
                        }
                        phoneAudioManager.manageVrAudio(PhoneServiceConstants
                                .VOICE_RECOGNITION_DISCONNECTED, AudioSourceIdConstants
                                .AUDIOSOURCE_ID_INF_BLUETOOTH_VR);
                        sendVrBroadcast(false, deviceId);
                        mBluetoothDevice = null;
                        mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_VR_DISCONNECTED_HFP,
                                LOG_VR_DISCONNECTED + deviceId);
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "vr disconnected via HFP");
                    } else {
                        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "phoneAudioManager is null");
                        mLogerInstance.warn(PhoneServiceLogIds.PS_PHONE_AUDIO_MANAGER_NULL);
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "mVrStatus is disconnected");
                    mLogerInstance.warn(PhoneServiceLogIds.PS_VR_STATUS_DISCONNECTED);
                    //do nothing
                }
            } else {
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "deviceIds are different");
                mLogerInstance.warn(PhoneServiceLogIds.PS_DEVICE_IDS_DIFFERENT);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "BluetoothDevice is null");
            mLogerInstance.warn(PhoneServiceLogIds.PS_BLUETOOTH_DEVICE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check unsubscribe required or not.
     * @param dialCallAvailableStatus : dial call status.
     * @param vehicleModel : vehicle model.
     * @return status for VR unsubscribe.
     */
    private boolean checkAndUnSubscribeVrKeys(boolean dialCallAvailableStatus, String vehicleModel) {
        TraceLog.entryLog();
        boolean status = ((vehicleModel.equals(PhoneServiceConstants.VehicleModel.DUV)
                || vehicleModel.equals(PhoneServiceConstants.VehicleModel.RENEGADE_MCA)
                || (vehicleModel.equals(PhoneServiceConstants.VehicleModel.COMPASS)
                && mPhoneExternalInputKeyManager.isProxiNaviPresenceEnabled()))
                && !dialCallAvailableStatus)
                || vehicleModel.equals(PhoneServiceConstants.VehicleModel.RENEGADE)
                || vehicleModel.equals(PhoneServiceConstants.VehicleModel.TORO_MCA)
                || vehicleModel.equals(PhoneServiceConstants.VehicleModel.ARGOX)
                || PhoneServiceUtilities.isDtOrHdccOrRuAlexaVariant(mContext);
        TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG,
                "checkAndUnSubscribeVrKeys status: " + status);
        mLogerInstance.info(PhoneServiceLogIds.CHK_UNSUB_VR_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to check active Phone VR status.
     * @param deviceId : device id of the device.
     * @return boolean : true if vr is activated.
     */
    public boolean checkVrActiveStatus(String deviceId) {
        TraceLog.entryLog();
        boolean vrActiveStatus = false;
        if (mBluetoothDevice != null && mBluetoothDevice.getAddress() != null) {
            if (mVrStatus == PhoneServiceConstants.VOICE_RECOGNITION_CONNECTED
                    && !(mBluetoothDevice.getAddress()).equals(deviceId)) {
                vrActiveStatus = true;
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneServiceConstants.TAG, "mBluetoothDevice null");
            mLogerInstance.info(PhoneServiceLogIds.PS_BHM_VR_ACTIVE_STATUS_BT_NULL);
        }
        TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "vrActive status" + vrActiveStatus);
        mLogerInstance.info(PhoneServiceLogIds.PS_BHM_VR_ACTIVE_STATUS, vrActiveStatus);
        TraceLog.exitLog();
        return vrActiveStatus;
    }


    /**
     * @brief ServiceConnection class for Bluetooth profile
     */
    private class BluetoothHeadsetServiceConnection implements BluetoothProfile.ServiceListener {

        /**
         * @brief Called to notify the client when the proxy object has been connected
         *     to the service.
         * @param profile : FIELD_HEADSET_CLIENT profile
         * @param proxy :   proxy object
         */
        @Override
        public void onServiceConnected(int profile, BluetoothProfile proxy) {
            TraceLog.entryLog();
            mVrProxy = proxy;
            mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_VR_PROXY_OBTAINED,
                     mVrProxy.toString());
            TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Vrproxy obtained : "
                    + mVrProxy.toString());
            TraceLog.exitLog();
        }

        /**
         * @brief Called to notify the client that this proxy object has been
         *     disconnected from the service.
         * @param profile : FIELD_HEADSET_CLIENT profile
         */
        @Override
        public void onServiceDisconnected(int profile) {
            TraceLog.entryLog();
            // handle service disconnection, if HFP profile is not connected
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Receiver class used to handle VR events
     */
    private class VrEventReceiver extends BroadcastReceiver {

        /**
         * @brief Constructor of VrEventReceiver class
         */
        public VrEventReceiver() {
            super();
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Method receives VR events
         * @param context : The Context in which the receiver is running.
         * @param intent : The Intent being received.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (context != null && intent != null) {
                String action = intent.getAction();
                mLogerInstance.info(PhoneServiceLogIds.PS_BHM_ON_RECIEVE_ACTION, action);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "action : " + action);
                if (action != null && action.equals(PhoneServiceConstants.ACTION_AG_EVENT)) {
                    notifyVrChange(intent);
                } else {
                    mLogerInstance.info(PhoneServiceLogIds.PHONE_SERVICE_ACTION_NULL);
                    TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Action : Null");
                }
            } else {
                mLogerInstance.warn(PhoneServiceLogIds.PS_BHCM_ON_RECIEVE_CONTEXT_NULL);
                TraceLog.log(Log.INFO, PhoneServiceConstants.TAG, "Context or Intent : Null");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to set IVrStatusTransfer instance.
     * @param instance : instance of phone service manager.
     */
    public void setPhoneMangerInstance(IVrStatusTransfer instance) {
        this.mIVrStatusTransfer = instance;
    }


    /**
     * @brief Interface to transfer VR status.
     */
    public interface IVrStatusTransfer {

        /**
         * @brief Method to transfer VR status.
         * @param vrState : VR state
         */
        void setVrState(int vrState);


        /**
         * @param fakeCallState : Fake Call Active or not
         * @brief Method to transfer Fake Call status
         */
        void manageFakeCallAudio(int fakeCallState);

    }
}



