/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import android.os.Binder;
import android.os.IBinder;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.tbm.IFcaSubscriptionChange;
import com.mitsubishielectric.ahu.appservice.tbm.IFcaCallStateChange;

import java.util.concurrent.ExecutionException;
/**
 * API for Telematics Box Module Service
 */

public class ITbmService {

    static boolean exceptionMode = false;
    static boolean regCallbackMode = false;

    static public void setExceptionMode(boolean mode) {
        exceptionMode = mode;
    }

    static public void setRegCallbackMode(boolean mode) {
        regCallbackMode = mode;
    }

    public static class Stub implements IBinder {

        /**
         * Mock of asInterface() function of AIDL
         *
         * @param iBinder is not used in this function, it is needed for test environment
         * @return IExtSrvMngService value which will be generated in this function
         */
        public static ITbmService asInterface(IBinder iBinder) {
            return new ITbmService();
        }
    };

    /**
     * Get WiFi on or off.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     *
     */
    private static int getWiFiOnOffFlag = 0;
    public boolean getWiFiOnOff() throws RemoteException {
        switch (ITbmService.getWiFiOnOffFlag) {
            case 0:
                ITbmService.getWiFiOnOffFlag++;
                return false;
            case 1:
                ITbmService.getWiFiOnOffFlag++;
                return true;
            case 2:
                ITbmService.getWiFiOnOffFlag++;
                throw new RemoteException();
            default:
                ITbmService.getWiFiOnOffFlag = 0;
                return false;
        }
    }

    /**
     * Set WiFi on or off.
     *
     * @param wifi to turn wifi on (true) or off (false).
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     *
     */
    private static int setWiFiOnOffFlag = 0;
    public boolean setWiFiOnOff(boolean wifi) throws RemoteException {
        switch (ITbmService.setWiFiOnOffFlag) {
            case 0:
                ITbmService.setWiFiOnOffFlag++;
                return false;
            case 1:
                ITbmService.setWiFiOnOffFlag++;
                return true;
            case 2:
                ITbmService.setWiFiOnOffFlag++;
                throw new RemoteException();
            default:
                ITbmService.setWiFiOnOffFlag = 0;
                return wifi;
        }
    }

    /**
     * Get WiFi subscription status.
     *
     * This API is used to check if the WiFi Hotspot feature is subscribed
     * and WiFi Hotspot is enabled. Called after the request to turn WiFi On /Off.
     *
     * @return WiFiSts
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    private static int getWiFiStsFlag = 0;
    public EWifiStatus getWiFiSts() throws RemoteException {
        switch (ITbmService.getWiFiStsFlag) {
            case 0:
                ITbmService.getWiFiStsFlag++;
                return EWifiStatus.WIFI_STS_OFF;
            case 1:
                ITbmService.getWiFiStsFlag++;
                return EWifiStatus.WIFI_STS_ON;
            case 2:
                ITbmService.getWiFiStsFlag++;
                return EWifiStatus.WIFI_STS_SNA;
            case 3:
                ITbmService.getWiFiStsFlag++;
                return EWifiStatus.WIFI_STS_DEFAULT;
            case 4:
                ITbmService.getWiFiStsFlag++;
                return null;
            default:
                ITbmService.getWiFiStsFlag = 0;
                throw new RemoteException();
        }
     }

    /**
     * Send TBM reset request to TBM service
     * @param resetType {@link EResetType}
     * @return false if telematics box module is not present
     */
    private static int tbmResetFlag = 0;
    public boolean tbmReset(EResetType resetType) throws RemoteException {

        if(ITbmService.tbmResetFlag == 1) {
            ITbmService.tbmResetFlag = 0;
            throw new RemoteException();
        }

        if(resetType == EResetType.TYPE_RESET_WIFI_SETTING) {
            ITbmService.tbmResetFlag++;
            return true;
        }

        return false;
    }

    /**
     * Trigger an E-Call or SOS call
     * @return false if feature is disabled
     */
    private int makeECallFlag = 0;
    public boolean makeECall() throws RemoteException {
        if (makeECallFlag == 0) {
            makeECallFlag++;
            return false;
        }
        makeECallFlag = 0;
        throw new RemoteException();
    }

    /**
     * Trigger an Assist Call
     * @param callRequest {@link ECallRequest}
     * @return false if feature is disabled
     */
    public boolean makeAssistCall(ECallType callType) throws RemoteException {
        if (callType == ECallType.TYPE_CALL_NO_CALL) {
            throw new RemoteException();
        }
        return true;
    }

    /**
     * Trigger an IVA (In Vehicle Activation) call
     * @return false if feature is disabled
     */
    private int makeIVACallFlag = 0;
    public boolean makeIVACall() throws RemoteException {
        if (makeIVACallFlag == 0) {
            makeIVACallFlag++;
            return false;
        }
        makeIVACallFlag = 0;
        throw new RemoteException();
    }

    /**
     * Send E-Call start request to TBM service
     * @return false if feature is disabled
     */
    private int startECallFlag = 0;
    public boolean startECall() throws RemoteException {
        if (startECallFlag == 0) {
            startECallFlag++;
            return false;
        }
        startECallFlag = 0;
        throw new RemoteException();
    }

    /**
     * Send Assist Call start request to TBM service
     * @return false if feature is disabled
     */
    private int startAssistCallFlag = 0;
    public boolean startAssistCall() throws RemoteException {
        if (startAssistCallFlag == 0) {
            startAssistCallFlag++;
            return false;
        }
        startAssistCallFlag = 0;
        throw new RemoteException();
    }

    /**
     * Send IVA Call start request to TBM service
     * @return false if feature is disabled
     */
    private int startIVACallFlag = 0;
    public boolean startIVACall() throws RemoteException {
        if (startIVACallFlag == 0) {
            startIVACallFlag++;
            return false;
        }
        startIVACallFlag = 0;
        throw new RemoteException();
    }

    /**
     * Send E-Call cancel request to TBM service
     * @return false if E-Call feature is disabled
     * or if E-Call is not in pre-dialing state, true otherwise
     */
    private int cancelECallFlag = 0;
    public boolean cancelECall() throws RemoteException {
        if (cancelECallFlag == 0) {
            cancelECallFlag++;
            return false;
        }
        cancelECallFlag = 0;
        throw new RemoteException();
    }

    /**
     * Send Assist Call cancel request to TBM service
     * @return false if assist-call feature is disabled
     */
    private int cancelAssistCallFlag = 0;
    public boolean cancelAssistCall() throws RemoteException {
        if (cancelAssistCallFlag == 0) {
            cancelAssistCallFlag++;
            return false;
        }
        cancelAssistCallFlag = 0;
        throw new RemoteException();
    }

    /**
     * Send IVA Call cancel request to TBM service
     * @return false if IVA Call feature is disabled
     */
    private int cancelIVACallFlag = 0;
    public boolean cancelIVACall() throws RemoteException {
        if (cancelIVACallFlag == 0) {
            cancelIVACallFlag++;
            return false;
        }
        cancelIVACallFlag = 0;
        throw new RemoteException();
    }

    /**
     * Send E-Call termination request to TBM service
     * @return false if E-Call feature is disabled
     */
    private int terminateECallFlag = 0;
    public boolean terminateECall() throws RemoteException {
        if (terminateECallFlag == 0) {
            terminateECallFlag++;
            return false;
        }
        terminateECallFlag = 0;
        throw new RemoteException();
    }

    /**
     * Send Assist Call termination request to TBM service
     * @return false if assist-call feature is disabled
     */
    private int terminateAssistCallFlag = 0;
    public boolean terminateAssistCall() throws RemoteException {
        if (terminateAssistCallFlag == 0) {
            terminateAssistCallFlag++;
            return false;
        }
        terminateAssistCallFlag = 0;
        throw new RemoteException();
    }

    /**
     * Send IVA Call termination request to TBM service
     * @return false if IVA Call feature is disabled
     */
    private int terminateIVACallFlag = 0;
    public boolean terminateIVACall() throws RemoteException {
        if (terminateIVACallFlag == 0) {
            terminateIVACallFlag++;
            return false;
        }
        terminateIVACallFlag = 0;
        throw new RemoteException();
    }

    /**
     * Get the current value of CallState
     * @return current CallState {@link ECallStatus}
     */
    private static int getCallStateFlag = 0;
    public ECallStatus getCallState() throws RemoteException {
        switch (ITbmService.getCallStateFlag) {
            case 0:
                ITbmService.getCallStateFlag++;
                return ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE;
            case 1:
                ITbmService.getCallStateFlag++;
                return ECallStatus.STATE_CALL_IDLE;
            case 2:
                ITbmService.getCallStateFlag++;
                return ECallStatus.STATE_CALL_DIALING;
            case 3:
                ITbmService.getCallStateFlag++;
                return ECallStatus.STATE_CALL_ATTEMPT_FAIL;
            case 4:
                ITbmService.getCallStateFlag++;
                return ECallStatus.STATE_CALL_CALL_ESTABLISHED;
            case 5:
                ITbmService.getCallStateFlag++;
                return ECallStatus.STATE_CALL_CALL_FAIL;
            case 6:
                ITbmService.getCallStateFlag++;
                return ECallStatus.STATE_CALL_CALL_ENDED;
            case 7:
                ITbmService.getCallStateFlag++;
                return ECallStatus.STATE_CALL_CALLBACK_WAIT;
            case 8:
                ITbmService.getCallStateFlag++;
                return ECallStatus.STATE_CALL_INCOMING_CALL;
            case 9:
                ITbmService.getCallStateFlag++;
                return ECallStatus.STATE_CALL_LOADING;
            case 10:
                ITbmService.getCallStateFlag++;
                return ECallStatus.STATE_CALL_MENU;
            case 11:
                ITbmService.getCallStateFlag++;
                return ECallStatus.STATE_CALL_AUTO_BCALL_LOADING;
            case 12:
                ITbmService.getCallStateFlag++;
                return ECallStatus.STATE_CALL_CALL_UPGRADE;
            case 13:
                ITbmService.getCallStateFlag++;
                return ECallStatus.STATE_CALL_SNA;
            case 14:
                ITbmService.getCallStateFlag++;
                return ECallStatus.STATE_CALL_DEFAULT;
            case 15:
                ITbmService.getCallStateFlag++;
                return null;
            default:
                ITbmService.getCallTypeFlag = 0;
                throw new RemoteException();
        }
    }

    /**
     * Get the current value of CallType
     * @return current {@link ECallType}
     */
    private static int getCallTypeFlag = 0;
    public ECallType getCallType() throws RemoteException {
        switch (ITbmService.getCallTypeFlag) {
            case 0:
                ITbmService.getCallTypeFlag++;
                return ECallType.TYPE_CALL_NO_CALL;
            case 1:
                ITbmService.getCallTypeFlag++;
                return ECallType.TYPE_CALL_ASSIST;
            case 2:
                ITbmService.getCallTypeFlag++;
                return ECallType.TYPE_CALL_CONCIERGE;
            case 3:
                ITbmService.getCallTypeFlag++;
                return ECallType.TYPE_CALL_ECALL;
            case 4:
                ITbmService.getCallTypeFlag++;
                return ECallType.TYPE_CALL_CALLBACK;
            case 5:
                ITbmService.getCallTypeFlag++;
                return ECallType.TYPE_CALL_ACNCALL;
            case 6:
                ITbmService.getCallTypeFlag++;
                return ECallType.TYPE_CALL_ASSIST_1;
            case 7:
                ITbmService.getCallTypeFlag++;
                return ECallType.TYPE_CALL_ASSIST_2;
            case 8:
                ITbmService.getCallTypeFlag++;
                return ECallType.TYPE_CALL_ASSIST_3;
            case 9:
                ITbmService.getCallTypeFlag++;
                return ECallType.TYPE_CALL_ASSIST_4;
            case 10:
                ITbmService.getCallTypeFlag++;
                return ECallType.TYPE_CALL_SNA;
            case 11:
                ITbmService.getCallTypeFlag++;
                return ECallType.TYPE_CALL_IVA;
            case 12:
                ITbmService.getCallTypeFlag++;
                return null;
            case 13:
                ITbmService.getCallTypeFlag++;
                return ECallType.TYPE_CALL_AUTOASSISTCALL;
            default:
                ITbmService.getCallTypeFlag = 0;
                throw new RemoteException();
        }

    }

    /**
     * Get LTE status value
     * @return LTE Status {@link ELTEStatus}
     */
    private int getLTEStsFlag = 0;
    public ELTEStatus getLTESts() throws RemoteException {
        if (getLTEStsFlag == 0) {
            getLTEStsFlag++;
            return ELTEStatus.STATE_LTE_H_PLUS;
        }
        getLTEStsFlag = 0;
        throw new RemoteException();
    }

    /**
     * Get Signal status value
     * @return Signal Strength {@link ESignalStrength}
     */
    private int getSigStatFlag = 0;
    public ESignalStrength getSigStat() throws RemoteException {
        if (getSigStatFlag == 0) {
            getSigStatFlag++;
            return ESignalStrength.SIGNAL_STRENGTH_LEVEL_3;
        }
        getSigStatFlag = 0;
        throw new RemoteException();
    }

    /**
     * Get whether Call provisioning is enabled
     * @return true if provisioning is enabled, false otherwise
     */
    private int getCallProvisioningEnabledFlag = 0;
    public boolean getCallProvisioningEnabled(ECallType callType) throws RemoteException {
        if (getCallProvisioningEnabledFlag < 2) {
            getCallProvisioningEnabledFlag++;
            return getCallProvisioningEnabledFlag == 2;
        }
        getCallProvisioningEnabledFlag = 0;
        throw new RemoteException();
    }

    int getWiFiFailStsFlag = 0;
    public EFailStatus getWiFiFailSts() throws RemoteException {
        if (getWiFiFailStsFlag < 2) {
            getWiFiFailStsFlag++;
            if(getWiFiFailStsFlag == 2) {
                return EFailStatus.FAIL_STATUS_PRESENT;
            }
            return EFailStatus.FAIL_STATUS_NOT_PRESENT;
        }
        getWiFiFailStsFlag = 0;
        throw new RemoteException();
    }

    /**
    * Return current fail status of GPS.
    * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.EFailStatus}
    */
    int getGPSFailStsFlag = 0;
    public EFailStatus getGPSFailSts() throws RemoteException {
        if (getGPSFailStsFlag < 2) {
            getGPSFailStsFlag++;
            if(getGPSFailStsFlag == 2) {
                return EFailStatus.FAIL_STATUS_PRESENT;
            }
            return EFailStatus.FAIL_STATUS_NOT_PRESENT;
        }
        getGPSFailStsFlag = 0;
        throw new RemoteException();
    }

    /**
    * Return current fail status of emergency call.
    * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.EFailStatus}
    */
    int getEcallFailStsFlag = 0;
    public EFailStatus getEcallFailSts() throws RemoteException {
        if (getEcallFailStsFlag < 2) {
            getEcallFailStsFlag++;
            if(getEcallFailStsFlag == 2) {
                return EFailStatus.FAIL_STATUS_PRESENT;
            }
            return EFailStatus.FAIL_STATUS_NOT_PRESENT;
        }
        getEcallFailStsFlag = 0;
        throw new RemoteException();
    }

    /**
    * Return current fail status of system.
    * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.EFailStatus}
    */
    int getSystemFailStsFlag = 0;
    public EFailStatus getSystemFailSts() throws RemoteException {
        if (getSystemFailStsFlag < 2) {
            getSystemFailStsFlag++;
            if(getSystemFailStsFlag == 2) {
                return EFailStatus.FAIL_STATUS_PRESENT;
            }
            return EFailStatus.FAIL_STATUS_NOT_PRESENT;
        }
        getSystemFailStsFlag = 0;
        throw new RemoteException();
    }

    /**
     * Return current fail status of BUB.
     * @return enum {@link com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus}
     */
    int getBUBFailStsFlag = 0;
    public EBUBFailStatus getBUBFailSts() throws RemoteException {
        if (getBUBFailStsFlag < 2) {
            getBUBFailStsFlag++;
            if(getBUBFailStsFlag == 2) {
                return EBUBFailStatus.BUB_FAIL_STATUS_MAINTENANCE_FAIL;
            }
            return EBUBFailStatus.BUB_FAIL_STATUS_NO_FAIL;
        }
        getBUBFailStsFlag = 0;
        throw new RemoteException();
    }

    /**
     * Subscribe listener for subscription status changes
     * @param subscriptionChange {@link IFcaSubscriptionChange}
     * @return true if subscription is success, false otherwise
     */
    public boolean registerSubscriptionChange(IFcaSubscriptionChange subscriptionChange) throws RemoteException {
        if (exceptionMode) {
            throw new RemoteException();
        }
        return regCallbackMode;
    }

    /**
     * Subscribe listener for call status changes
     * @param fcaCallStateChange {@link IFcaCallStateChange}
     * @return true if subscription is success, false otherwise
     */
    public boolean registerCallChange(IFcaCallStateChange fcaCallStateChange) throws RemoteException {
        if (exceptionMode) {
            throw new RemoteException();
        }
        return regCallbackMode;
    }

    /**
     * Unsubscribe listener from subscription status changes
     * @param subscriptionChange {@link IFcaSubscriptionChange}
     * @return true if unsubscription is success, false otherwise
     */
    public boolean unregisterSubscriptionChange(IFcaSubscriptionChange subscriptionChange) throws RemoteException {
        return false;
    }

    /**
     * Unsubscribe listener from call status changes
     * @param fcaCallStateChange {@link IFcaCallStateChange}
     * @return true if unsubscription is success, false otherwise
     */
    public boolean unregisterCallChange(IFcaCallStateChange fcaCallStateChange) throws RemoteException {
        return false;
    }

    /**
     * Subscribe listener for signal status changes
     * @param fcaSignalStatusChange {@link IFcaSignalStatusChange}
     * @return true if subscription is success, false otherwise
     */
    public boolean registerSignalStatusChange(IFcaSignalStatusChange fcaSignalStatusChange) throws RemoteException {
        if (exceptionMode) {
            throw new RemoteException();
        }
        return regCallbackMode;
    }

    /**
     * Unsubscribe listener from signal status changes
     * @param fcaSignalStatusChange {@link IFcaSignalStatusChange}
     * @return true if unsubscription is success, false otherwise
     */
    public boolean unregisterSignalStatusChange(IFcaSignalStatusChange fcaSignalStatusChange) throws RemoteException {
        return false;
    }

    /**
     * Subscribe listener for system error status changes
     * @param errorCallBack {@link IErrorCallBack}
     * @return true if subscription is success, false otherwise
     */
    public boolean registerErrorChange(IErrorCallBack errorCallBack) throws RemoteException {
        if (exceptionMode) {
            throw new RemoteException();
        }
        return regCallbackMode;
    }

    /**
     * Unsubscribe listener from system error status changes
     * @param errorCallBack {@link IErrorCallBack}
     * @return true if unsubscription is success, false otherwise
     */
    public boolean unregisterErrorChange(IErrorCallBack errorCallBack) throws RemoteException {
        return false;
    }

    /**
     * Subscribe listener for system reset notifications
     * @param resetCallBack {@link IFcaResetCallback}
     * @return true if subscription is success, false otherwise
     */
    public boolean registerResetCallback(IFcaResetCallback resetCallBack) throws RemoteException {
        if (exceptionMode) {
            throw new RemoteException();
        }
        return regCallbackMode;
    }

    /**
     * Unsubscribe listener from system reset notifications
     * @param resetCallBack {@link IFcaResetCallback}
     * @return true if unsubscription is success, false otherwise
     */
    public boolean unregisterResetCallback(IFcaResetCallback resetCallBack) throws RemoteException {
        return false;
    }

    /**
     * Get the SSID value for the Wifi in the TBM
     * @return WiFi SSID
     */
    private int getWifiSSIDFlag = 0;
    private static String WIFI_SSID;
    public String getWifiSSID() throws RemoteException {
        if (getWifiSSIDFlag == 0) {
            getWifiSSIDFlag++;
            return WIFI_SSID;
        }
        getWifiSSIDFlag = 0;
        throw new RemoteException();
    }

    /**
     * Set the SSID value for the Wifi in the TBM
     * @param wifiSSID - service set identifier to be set
     * @return true, if setting is successful, false otherwise
     */
    private int setWifiSSIDFlag = 0;
    public boolean setWifiSSID(String wifiSSID) throws RemoteException {
        if (setWifiSSIDFlag == 0) {
            setWifiSSIDFlag++;
            WIFI_SSID = wifiSSID;
            return true;
        }
        setWifiSSIDFlag = 0;
        throw new RemoteException();
    }

    /**
     * Subscribe listener for notifying WiFi state change
     * @param fcaWiFiStateChange {@link IFcaWiFiStateChange}
     * @return true if subscription is success, false otherwise
     */
    public boolean registerWiFiStateChange(IFcaWiFiStateChange fcaWiFiStateChange) throws RemoteException {
        if (exceptionMode) {
            throw new RemoteException();
        }
        return regCallbackMode;
    }

    /**
     * Unsubscribe listener from WiFi state change
     * @param fcaWiFiStateChange {@link IFcaWiFiStateChange}
     * @return true if unsubscription is success, false otherwise
     */
    public boolean unregisterWiFiStateChange(IFcaWiFiStateChange fcaWiFiStateChange) throws RemoteException {
        return false;
    }

    /**
     * Get the password value for the Wifi in the TBM
     * @return WiFi password
     */
    private int getWifiPasswordFlag = 0;
    private static String WIFI_PASSWORD;
    public String getWifiPassword() throws RemoteException {
        if (getWifiPasswordFlag == 0) {
            getWifiPasswordFlag++;
            return WIFI_PASSWORD;
        }
        getWifiPasswordFlag = 0;
        throw new RemoteException();
    }

    /**
     * Set the password value for the Wifi in the TBM
     * @param password - WiFi password to be set
     * @return true, if setting is successful, false otherwise
     */
    private int setWifiPasswordFlag = 0;
    public boolean setWifiPassword(String password) throws RemoteException {
        if (setWifiPasswordFlag == 0) {
            setWifiPasswordFlag++;
            WIFI_PASSWORD = password;
            return true;
        }
        setWifiPasswordFlag = 0;
        throw new RemoteException();
    }

    /**
     * Get the current list of devices connected to the Wifi
     * @return list of devices connected to the Wifi
     */
    private int getWifiConnectedDeviceListFlag = 0;
    public String[] getWifiConnectedDeviceList() throws RemoteException {
        if (getWifiConnectedDeviceListFlag == 0) {
            getWifiConnectedDeviceListFlag++;
            return new String[0];
        }
        else{
            getWifiConnectedDeviceListFlag = 0;
            throw new RemoteException();
        }
    }

    /**
     * Subscribe listener for notifying list of devices connected change
     * @param fcaDeviceListChange {@link IFcaDeviceListChange}
     * @return true if subscription is success, false otherwise
     */
    public boolean registerDeviceListChange(IFcaDeviceListChange fcaDeviceListChange) throws RemoteException {
        if (exceptionMode) {
            throw new RemoteException();
        }
        return regCallbackMode;
    }

    /**
     * Unsubscribe listener from list of devices connected change
     * @param fcaDeviceListChange {@link IFcaDeviceListChange}
     * @return true if unsubscription is success, false otherwise
     */
    public boolean unregisterDeviceListChange(IFcaDeviceListChange fcaDeviceListChange) throws RemoteException {
        return false;
    }
}
