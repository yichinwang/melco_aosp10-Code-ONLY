///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    PhoneManagerListener.java
/// @brief   The interface of callback LinkController.
/// @details The interface of callback LinkController.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-04
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-04                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.LinkDeviceData;
import com.mitsubishielectric.ahu.efw.lib.cms.BluetoothOobInfo;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneStatus;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TurnByTurnInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;

import java.util.List;

/**
 * The interface of callback PhoneManager.
 */
public interface PhoneManagerListener {

    /**
     * The callback method will be called when status of device is changed.
     *
     * @param linkDevice LinkDevice object.
     * @param linkStatus the status of linkdevice.
     */
    void onStatusChanged(DeviceMirrorDevice linkDevice, DeviceMirrorConst.DeviceMirrorStatus
            linkStatus, DeviceMirrorConst.LinkErrorCode errorCode);

    /**
     * Aap notifi LinkController whether support Android Auto wireless.
     *
     * @param linkDevice The remote device.
     * @param support true: support ,false:not support.
     * @param seriNum  usb seriNum.
     */
    void notifySupportAapWireless(DeviceMirrorDevice linkDevice, boolean support, String seriNum);

    /**
     * Notifi LinkController to create Wifi Ap.
     *
     * @param linkDevice The remote device.
     * @param isMdRequest true: md request ,false:not md request.
     */
    void nofityCreateWifiAp(DeviceMirrorDevice linkDevice,
        boolean isMdRequest);

    /**
     * Set current {@link BluetoothOobInfo} information into bluetooth adapter.
     * Request < Set Bluetooth OOB info >
     */
    void setBluetoothOobInfo(String name, String linkKey, String mac, int linkKeyType);

    /**
     * Get current {@link BluetoothOobInfo} from bluetooth adapter.
     * Request < Get Bluetooth OOB info >
     *
     * @return {@link BluetoothOobInfo} or <code>null</code> if info can't be
     *         obtained
     */
    BluetoothOobInfo getBluetoothOobInfo();

    /**
     * Merge of two identical devices into one.
     *
     * @param devName
     *            paired device name
     * @param devMac
     *            paired device MAC address
     */
    void mergeDevice(String devName, String devMac);

    /**
     * Request < Clean up other device > Disconnect bluetooth devices which are
     * currenly connected.
     *
     * @param currentMode
     *            The mode of  the current connected device.
     * @param mac
     *            Connect the device itself to Bluetooth Mac.
     * @param type
     *            flag ( All / Headset / A2DPSink profiles).
     */
    void disconnectBtDevicesByQuery(int currentMode, String mac, int type);

    /**
     * Request < Clean up other device > Disconnect bluetooth devices which are
     * currenly connected.
     *
     * @param currentMode
     *            The mode of  the current connected device.
     * @param id
     *            Connect the device itself to Bluetooth Id.
     * @param type
     *            flag ( All / Headset / A2DPSink profiles).
     */
    void disconnectBtDevicesByQueryId(int currentMode, int id, int type);

    /**
     * Get the serialNumber of the device through the Bt request and update it.
     *
     * @param serialNumber
     *            the serialNumber of the device
     * @param linkDevice
     *            The remote device.
     */
    void updateSerialNumberByBtRequest(String serialNumber, DeviceMirrorDevice linkDevice);

    /**
     * Update the serialNumber of the device to CMS.
     *
     * @param serialNumber
     *            the serialNumber of the device
     * @param linkDevice
     *            the remote device
     */
    void saveDeviceSerialNumber(String serialNumber, DeviceMirrorDevice linkDevice);

    /**
     * Notify cp session starting to hide enable carplay popup in first wireless connect.
     */
    void notifyPopupCpSessionStarting();

    /**
     * This method is used to notify wireless capability updated.
     *
     * @param wirelessCap wireless carplay status.
     */
    void notifyWirelessCarPlayCapabilityUpdated(int wirelessCap);

    /**
     * This method is used to notify wireless capability force updated.
     *
     * @param wirelessCap wireless carplay status.
     */
    void notifyWirelessCarPlayCapabilityForceUpdated(DeviceMirrorDevice dev, int wirelessCap);

    /**
     * This method is used to notify start OOB pairing.
     *
     * @param deviceId
     *            device id
     */
    void notifyStartOobPairing(int deviceId);

    /**
     * Check the connecting cp device is first connect or not.
     *
     * @param deviceId
     *            device id
     */
    boolean checkIsFirstConnCp(int deviceId);

    /**
     * Save connected flag of the connected cp device.
     *
     * @param deviceId
     *            device id
     */
    void saveConnCpValue(int deviceId);

    /**
     * force reset ap for wireless cp connection workaround.
     *
     * @param dev
     *            DeviceMirrorDevice dev
     */
    void forceResetAp(DeviceMirrorDevice dev);

    void delayForceResetAp(DeviceMirrorDevice dev);

    void notifyMissedCall(String displayName);

    void saveCpClientMacAddrRecv(byte[] clientMac, int deviceId);

    void cancelShowMissedCall();

    /**
     * The callback of battery level change.
     * @param batteryLevel Battery level.
     * @param timeRemainingS Time remain.
     * @param batteryCritical Battery Critical.
     */
    void onBatteryStatusNotification(int batteryLevel,int timeRemainingS, boolean batteryCritical);

    /**
     * The poor wirless network callback.
     */
    void onPoorWirelessNetworkConnectivity();

    /**
     * Return support channel list.
     * @param mode 0 - CP 5G, 1 - CP 2G, 2 - AA 5G
     */
    int[] getSupportedWiFiChannels(int mode);

    /**
     * Return whether DMM connecting,connected or disconnecting.
     */
    boolean isHuBusy();

    /**
     * This device is not support aa.
     *
     * @param linkDevice The remote device.
     */
    void onNotSupportAa(DeviceMirrorDevice linkDevice);

    /**
     * @brief This interface received value from Phone.
     * @param infoCode : infoCode contains to Phone status.
     * @param utfText1 : utfText1 contains Phone info 1.
     * @param utfText2 : utfText2 contains Phone info 2.
     * @param utfText3 : utfText3 contains Phone info 3.
     */
    void notifyPhoneStatus(int infoCode,String utfText1, String utfText2, String utfText3);

    /**
     * @brief This interface received value from Phone.
     * @param status : Phone status.
     * @param callId : 1 the first call 2 the second call.
     */
    void notifyPhoneStatus(int callId, DeviceMirrorConst.PhoneStatus status);

    /**
     * @brief This interface received value from Phone.
     * @param data1 : phone data 1.
     * @param data2 : phone data 2.
     * @param data3 : phone data 3.
     */
    void notifyPhoneInformation(PhoneData data1, PhoneData data2, PhoneData data3);

    /**
     * @brief This interface received value from Phone.
     * @param status   : Phone status.
     * @param infoCode : infoCode contains to Phone status.
     * @param utfText : utfText1 contains Phone info.
     */
    void notifyPhoneStatusInformation(PhoneStatus status,
                                      int infoCode, String utfText);

    /**
     * @brief This interface received value from Phone.
     * @param infoCode : info code of navigation service.
     * @param textInformation : Name of the road/Street details.
     * @param turnByTurnInformation : contains TurnByTurn information such as Pictogram Id, unit etc.
     */
    void notifyNavigationTurnByTurn(int infoCode,
                        String textInformation,TurnByTurnInformation turnByTurnInformation);

    /**
     * @brief This interface received value from Phone.
     */
    void notifyAaNavigationTurnByTurn(int infoCode, String textInformation, int[] turnByTurnInformation);

    /**
     * @brief This interface notify MD request start wireless AA.
     * @param mirrorDevice : Rfcomm device.
     * @param isTimeout : MD wifi request timeout or not.
     */
    void notifyMdRequestWifiStart(DeviceMirrorDevice mirrorDevice, boolean isTimeout);

    /**
    * Get Carplay Favortie Status Information.
    */
    int getCarplayFavortieStatus();

    /**
     * @brief This interface received value from Phone.
     * @param status   : Phone status.
     * @param infoCode : infoCode contains to Phone status.
     * @param callList : call item list.
     */
    void notifyPhoneBrowsingStatusInformation(PhoneStatus status,
                                      int infoCode, List<CallListItem> callList);

    /**
     * Callback of sending CarLife connecting progress.
     *
     * @param progress
     *     The current connecting progress.
     */
    void notifyCarLifeProgressChange(int progress);

    /**
     * @brief This interface received value from Phone.
     * @param callId : 1 the first call 2 the second call.
     * @param name : Phone name.
     */
    void notifyPhoneName(int callId, String name);

    /**
     * @brief This interface received value from Phone.
     * @param callId : 1 the first call 2 the second call.
     * @param number : Phone number.
     */
    void notifyPhoneNumber(int callId, String number);

    /**
     * @brief This interface received value from Phone.
     * @param callId : 1 the first call 2 the second call.
     * @param time : Phone time.
     */
    void notifyPhoneCallTime(int callId, long time);

    /**
     * @brief This interface received value from Phone.
     * @param status : mute status.
     */
    void notifyPhoneMuteStatus(int status);

    /**
     * Return Device BT Address.
     * @param deviceId Device ID
     */
    String getBluetoothMacByDeviceId(int deviceId);

    /**
    * @brief This interface received on app foreground.
    */
    void onAppForeground();

    /**
     * @brief This interface received on app background.
     */
    void onAppBackground();

    /**
     * Save first wirless cp connecting.
     */
    void saveFirstConnectVauleForWirelessCp(int deviceId);

    /**
     * End SmartProjection Process.
     */
    void forceExitProcess();

    /**
     * clear local ipc media information.
     */
    void clearLocalIpcMediaInfor();

    /**
     * Get Ui mode from setting.
     */
    int getUiModeFromSetting();

    /**
     * Get the reason for sending WifiStartRequest.
     */
    String getStartRequestReason(int deviceId);

    /**
     * Get the sensor isavailable through the sensorType CACSS-13458.
     */
    boolean getSensorIsAvailable(int sensorFeatureId);
}

