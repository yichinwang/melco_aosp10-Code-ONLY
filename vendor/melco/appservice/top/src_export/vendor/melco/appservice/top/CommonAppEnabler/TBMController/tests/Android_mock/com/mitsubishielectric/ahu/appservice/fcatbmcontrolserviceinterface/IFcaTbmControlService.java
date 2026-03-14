
package com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;
import android.annotation.Nullable;

import java.util.concurrent.ExecutionException;

import static java.lang.System.out;

public final class IFcaTbmControlService extends Context
{
    /**
     *  Reset_Type
     */
    public static final int TYPE_RESET_WIFI_SETTING            = 1;
    public static final int TYPE_RESET_RESTORE_APP             = 2;
    public static final int TYPE_RESET_CLEAR_PERSONAL_DATA     = 3;
    public static final int TYPE_RESET_RESTORE_DEFAULT_SETTING = 4;

    /**
     * Call_Type
     */
    public static final int TYPE_CALL_NO_CALL        = 0;
    public static final int TYPE_CALL_ASSIST         = 1;
    public static final int TYPE_CALL_CONCIERGE      = 2;
    public static final int TYPE_CALL_ECALL          = 3;
    public static final int TYPE_CALL_CALLBACK       = 4;
    public static final int TYPE_CALL_ACNCALL        = 5;
    public static final int TYPE_CALL_ASSIST_1       = 6;
    public static final int TYPE_CALL_ASSIST_2       = 7;
    public static final int TYPE_CALL_ASSIST_3       = 8;
    public static final int TYPE_CALL_ASSIST_4       = 9;
    public static final int TYPE_CALL_SNA            = 10;
    public static final int TYPE_CALL_IVA            = 50;

    /**
     * Call_State values. Values are persisted by the TBM controller.
     *
     * Call termination reasons will not be defined here. The HU only needs to know if the call is
     * in-progress or not.
     */
    public static final int STATE_CALL_NOT_AVAILABLE    = 0;
    public static final int STATE_CALL_IDLE             = 1;
    public static final int STATE_CALL_DIALING          = 2;
    public static final int STATE_CALL_ATTEMPT_FAIL     = 3;
    public static final int STATE_CALL_CALL_ESTABLISHED = 4;
    public static final int STATE_CALL_FAIL             = 5;
    public static final int STATE_CALL_ENDED            = 6;
    public static final int STATE_CALL_CALLBACK_WAIT    = 7;
    public static final int STATE_CALL_INCOMING_CALL    = 8;
    public static final int STATE_CALL_LOADING          = 9;
    public static final int STATE_CALL_MENU             = 10;
    public static final int STATE_CALL_CALL_UPGRADE     = 11;
    public static final int STATE_CALL_SNA              = 15;

    /*
     * LTESts
     */
    public static final int STATE_LTE_NONE    = 0;
    public static final int STATE_LTE_2G      = 1;
    public static final int STATE_LTE_3G      = 2;
    public static final int STATE_LTE_4G      = 3;
    public static final int STATE_LTE_E       = 4;
    public static final int STATE_LTE_H_PLUS  = 5;
    public static final int STATE_LTE_UNKNOWN = 6;

    /*
     * Sig_Stat
     */
    public static final int SIGNAL_STRENGTH_LEVEL_0   = 0;
    public static final int SIGNAL_STRENGTH_LEVEL_1   = 1;
    public static final int SIGNAL_STRENGTH_LEVEL_2   = 2;
    public static final int SIGNAL_STRENGTH_LEVEL_3   = 3;
    public static final int SIGNAL_STRENGTH_LEVEL_4   = 4;
    public static final int SIGNAL_STRENGTH_LEVEL_5   = 5;
    public static final int SIGNAL_STRENGTH_LEVEL_SNA = 7;

    /*
     * WiFi Status
     */
    public static final int WIFI_STS_OFF = 0;
    public static final int WIFI_STS_ON = 1;
    public static final int WIFI_STS_SNA = 3;

    public IWiFiStateChangeCallback m_fcaWiFiStateChange;
    public IPrivacyModeChangeCallback m_fcaPrivacyModeChange;
    public ISignalStatusChangeCallback m_fcaSignalStatusChange;
    public IDeviceListChangeCallback m_fcaDeviceListChange;
    public ICallStateChangeCallback m_callStateChange;
    public ISubscriptionChangeCallback m_subscriptionChange;
    public IErrorCallBack m_errorCallBack;
    public IResetCallBack m_resetCallBack;

    public static final int TST_RETMODE_TRUE = 1;
    public static final int TST_RETMODE_FALSE = 2;
    public static final int TST_RETMODE_EXCEPTION = 3;
    public static final int TST_RETMODE_EXEC_EXCEPTION = 4;
    public static final int TST_RETMODE_INTERRUPT_EXCEPTION = 5;
    public static final int TST_RETMODE_SLEEP = 6;
    public static final int TST_RETMODE_EXEC_EXCEPTION_SECURITY_MSG = 7;

    int m_retmode = TST_RETMODE_TRUE;

    public void setRetMode(int val) {
        m_retmode = val;
    }

    public static class Stub implements IBinder {

        /**
         * Mock of asInterface() function of AIDL
         *
         * @param iBinder is not used in this function, it is needed for test environment
         * @return IFcaTbmControlService value which will be generated in this function
         */
        public static IFcaTbmControlService asInterface(IBinder iBinder) {
            return new IFcaTbmControlService();
        }


        public boolean getWiFiOnOff() {
            return false;
        }

        /**
         * Set WiFi on or off.
         *
         * @param wifi to turn wifi on (true) or off (false).
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         *
         */
        public boolean setWiFiOnOff(boolean wifi) {
            return false;
        }

        /**
         * Get the privacy mode on/off state.
         *
         * @return true for privacy mode on and false for privacy mode off.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         *
         */
        public boolean getPrivacyMode() {
            return false;
        }

        /**
         * Set privacy mode on or off.
         *
         * @param privacyMode to turn privacy mode on (true) or off (false).
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         *
         */
        public boolean setPrivacyMode(boolean privacyMode) {
            return false;
        }

        /**
         * Get the SSID value for the WiFi in the TBM.
         *
         * @return SSID for the TBM WiFi.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         *
         */
        public String getWiFiSSID() {
            return "";
        }

        /**
         * Set the SSID value for the WiFi in the TBM.
         *
         * @param SSID for the WiFi in the TBM.
         * @return true for success that the command was executed. Use the call back to know
         * when the actual change is made by the TBM.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         *
         */
        public boolean setWiFiSSID(String WiFiSSID) {
            return false;
        }

        /**
         * Get the password for the WiFi in the TBM.
         *
         * @return TBM WiFi Password.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         *
         */
        public String getWiFiPassword() {
            return "";
        }

        /**
         * Set the password for the WiFi in the TBM.
         *
         * @param Password for the TBM WiFi.
         * @return true for success that the command was executed. Use the call back to know
         * when the actual change is made by the TBM.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         *
         */
        public boolean setWiFiPassword(String Password) {
            return false;
        }

        /**
         * Get the current list of devices connected to the WiFi in the TBM.
         *
         * Usage:
         * String[] localDevices;
         * RegisterDeviceListListener
         *    (new connectedDevicesListener(
         *        onChange(String[] devices){localDevices = devices});
         * localDevices = GetWiFiConnectedDeviceList();
         *
         * @return an array of devices display names connected to the TBM WiFi.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public String[] getWiFiConnectedDeviceList() {
            return new String[0];
        }

        /**
         * Ask the TBM to perform a reset.
         *
         * @param Reset_Type
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean tbmReset(int Reset_Type) {
            return false;
        }

        /**
         * Trigger an Assist Call.
         *
         * The number of call centers is hard coded in the Assist app.
         *
         * @param Call_Type
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean makeAssistCall(int Call_Type) {
            return false;
        }

        /**
         * Trigger an E Call or SOS call.  As a side-effect, this will disconnect
         * BT and Projection Devices,
         * as well as ongoing assist calls.  It is up to the app to verify User intention
         * to continue with the disconnect.
         *
         * @return true for success.
         *
         * Permissions:
         * COM.FCA.PERMISSION_TBM_CALL_SECURE_WRITE
         */
        public boolean makeEcall() {
            return false;
        }

        /**
         * Trigger an IVA, In Vehicle Activation call.
         *
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean makeIVAcall() {
            return false;
        }

        /**
         * Inform TBM to start dialing the Assist call. As a side-effect, this will disconnect
         * BT and Projection Devices.
         * It is up to the app to verify User intention to continue with the disconnect.
         *
         * The makeAssistCall must be called prior to this API.
         *
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         * @throws CallSequenceInvalid an app is requesting a call state change without the
         * required predecessor state changes.
         */
        public boolean startAssistCall() {
            return false;
        }

        /**
         * Inform TBM to start dialing the E call. As a side-effect, this will disconnect
         * BT and Projection Devices.
         * It is up to the app to verify User intention to continue with the disconnect.
         *
         * The makeECall must be called prior to this API.
         *
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         * @throws CallSequenceInvalid an app is requesting a call state change without the
         * required predecessor state changes.
         */
        public boolean startECall() {
            return false;
        }

        /**
         * Inform TBM to start dialing the IVA call. As a side-effect, this will disconnect
         * BT and Projection Devices.
         * It is up to the app to verify User intention to continue with the disconnect.
         *
         * The makeIVACall must be called prior to this API.
         *
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         * @throws CallSequenceInvalid an app is requesting a call state change without the
         * required predecessor state changes.
         */
        public boolean startIVACall() {
            return false;
        }

        /**
         * Cancels a pending Ecall (pre-dialing state only).
         *
         * After the call is ended, BT and projection will be re-enabled after receiving callState
         * idle from TBM.
         *
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         * @throws CallSequenceInvalid an app is requesting a call state change without the
         * required predecessor state changes.
         * @throws NoCallActive if a call has not been started.
         */
        public boolean cancelECall() {
            return false;
        }

        /**
         * Cancels an assist call (any state).
         *
         * After the call is ended, BT and projection will be re-enabled after receiving callState
         * idle from TBM.
         *
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         * @throws CallSequenceInvalid an app is requesting a call state change without the
         * required predecessor state changes.
         * @throws NoCallActive if a call has not been started.
         */
        public boolean cancelAssistCall() {
            return false;
        }

        /**
         * Cancels an IVA call (any state).
         *
         * After the call is ended, BT and projection will be re-enabled after receiving callState
         * idle from TBM.
         *
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         * @throws CallSequenceInvalid an app is requesting a call state change without the
         * required predecessor state changes.
         * @throws NoCallActive if a call has not been started.
         */
        public boolean cancelIVACall() {
            return false;
        }

        /**
         * Terminates an Ecall after the call is ended.
         *
         * Terminate indicates to the TBM that there will not be a recall. Terminate
         * closes all call sessions when the customer enters declines to start another Ecall.
         *
         * BT and projection will be re-enabled after receiving callState idle from TBM.
         *
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         * @throws CallSequenceInvalid an app is requesting a call state change without the
         * required predecessor state changes.
         * @throws NoCallActive if a call has not been started.
         */
        public boolean terminateECall() {
            return false;
        }

        /**
         * Terminates an Assist call after the call is ended.
         *
         * Terminate indicates to the TBM that there will not be a recall. Terminate
         * closes all call sessions when the customer enters declines to start another assist call.
         *
         * BT and projection will be re-enabled after receiving callState idle from TBM.
         *
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         * @throws CallSequenceInvalid an app is requesting a call state change without the
         * required predecessor state changes.
         * @throws NoCallActive if a call has not been started.
         */
        public boolean terminateAssistCall() {
            return false;
        }

        /**
         * Terminates an IVA call after the call is ended.
         *
         * Terminate indicates to the TBM that there will not be a recall. Terminate
         * closes all call sessions when the customer enters declines to start another IVA call.
         *
         * BT and projection will be re-enabled after receiving callState idle from TBM.
         *
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         * @throws CallSequenceInvalid an app is requesting a call state change without the
         * required predecessor state changes.
         * @throws NoCallActive if a call has not been started.
         */
        public boolean terminateIVACall() {
            return false;
        }

        /**
         * Get the current value of CallState.
         *
         * @return Int CallState.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public int getCallState() {
            return 0;
        }

        /**
         * Get the current value of CallType.
         *
         * @return Int CallType
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        private int getCallTypeFlag = TYPE_CALL_NO_CALL;
        public int getCallType() {
            int result;
            switch (getCallTypeFlag) {
                case TYPE_CALL_NO_CALL:
                    result = TYPE_CALL_NO_CALL;
                    getCallTypeFlag = TYPE_CALL_ASSIST;
                    break;
                case TYPE_CALL_ASSIST:
                    result = TYPE_CALL_ASSIST;
                    getCallTypeFlag = TYPE_CALL_CONCIERGE;
                    break;
                case TYPE_CALL_CONCIERGE:
                    result = TYPE_CALL_CONCIERGE;
                    getCallTypeFlag = TYPE_CALL_ECALL;
                    break;
                case TYPE_CALL_ECALL:
                    result = TYPE_CALL_ECALL;
                    getCallTypeFlag = TYPE_CALL_CALLBACK;
                    break;
                case TYPE_CALL_CALLBACK:
                    result = TYPE_CALL_CALLBACK;
                    getCallTypeFlag = TYPE_CALL_ACNCALL;
                    break;
                case TYPE_CALL_ACNCALL:
                    result = TYPE_CALL_ACNCALL;
                    getCallTypeFlag = TYPE_CALL_ASSIST_1;
                    break;
                case TYPE_CALL_ASSIST_1:
                    result = TYPE_CALL_ASSIST_1;
                    getCallTypeFlag = TYPE_CALL_ASSIST_2;
                    break;
                case TYPE_CALL_ASSIST_2:
                    result = TYPE_CALL_ASSIST_2;
                    getCallTypeFlag = TYPE_CALL_ASSIST_3;
                    break;
                case TYPE_CALL_ASSIST_3:
                    result = TYPE_CALL_ASSIST_3;
                    getCallTypeFlag = TYPE_CALL_ASSIST_4;
                    break;
                case TYPE_CALL_ASSIST_4:
                    result = TYPE_CALL_ASSIST_4;
                    getCallTypeFlag = 1024;
                    break;
                default:
                    result = TYPE_CALL_NO_CALL;
                    getCallTypeFlag = TYPE_CALL_NO_CALL;
            }
            return result;
        }

        /**
         * Get WiFi subscription status.
         *
         * @return WiFiSts
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public int getWiFiSts() {
            return 0;
        }

        /**
         * Get LTE status value.
         *
         * @return LTESts
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         *
         */
        private static boolean getLTEStsflag = false;
        public int getLTESts() throws RemoteException {
            Stub.getLTEStsflag = !Stub.getLTEStsflag;
            if (Stub.getLTEStsflag ){
                return STATE_LTE_NONE;
            }
            throw new RemoteException();
        }

        /**
         * Get Signal status value.
         *
         * @return SigStat
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public int  getSigStat() {
            return 0;
        }

        /**
         * Get whether concierge is enabled.
         *
         * @return true if conciergeEnabled
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean getConciergeEnabled() {
            return false;
        }

        /**
         * Get whether Call provisioning is enabled.
         *
         * @return true if CallProvisioningEnabled.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean getCallProvisioningEnabled(int Call_Type) {
            return false;
        }

        /**
         * Get WiFi fail status.
         *
         * The get should be used to get the initial state in-case a failure occurred before app
         * start.
         *
         * @return wifiFailSts, true for  WiFi failed and false if WiFi did has not failed.
         */
        public boolean getWiFiFailSts() {
            return false;
        }

        /**
         * Get BUB (Built In Battery) fail status.
         *
         * The get should be used to get the initial state in-case a failure occurred before app
         * start.
         *
         * @return bubFailSts, refer to DBC for actual return values.
         */
        public int getBUBFailSts() {
            return 0;
        }

        /**
         * Get the GPs fail status.
         *
         * The get should be used to get the initial state in-case a failure occurred before app
         * start.
         *
         * @return gpsFailSts
         */
        public boolean getGPSFailSts() {
            return false;
        }

        /**
         * Get the ECall fail status.
         *
         * The get should be used to get the initial state in-case a failure occurred before app
         * start.
         *
         * @return sosFailSts
         */
        public boolean getEcallFailSts() {
            return false;
        }

        /**
         * Get the system fail status.
         *
         * The get should be used to get the initial state in-case a failure occurred before app
         * start.
         *
         * @return systemFailSts
         */
        public boolean getSystemFailSts() {
            return false;
        }

        /**
         * Registers a call back for an app reset or clear personal data.
         *
         * @param callBack for TBM ack or failure.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean registerResetCallback(IResetCallBack resetCallBack) {
            return false;
        }

        /**
         * Unregisters a call back for an app reset or clear personal data.
         *
         * @param callBack for TBM ack or failure.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean unregisterResetCallback(IResetCallBack resetCallBack) {
            return false;
        }

        /**
         * Registers a call back for WiFi state Changes.
         *
         * @param fcaWiFiStateChange is a WiFi call back instance.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean registerWiFiStateChange(IWiFiStateChangeCallback fcaWiFiStateChange) {
            return false;
        }

        /**
         * Unregisters a call back for WiFi state Changes.
         *
         * @param fcaWiFiStateChange is a WiFi call back instance.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean unregisterWiFiStateChange(IWiFiStateChangeCallback fcaWiFiStateChange) {
            return false;
        }

        /**
         * Registers a call back for privacy mode Changes.
         *
         * @param fcaPrivacyModeChange is a privacy mode call back instance.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean registerPrivacyModeChange(IPrivacyModeChangeCallback fcaPrivacyModeChange) {
            return false;
        }

        /**
         * Unregisters a call back for privacy mode Changes.
         *
         * @param fcaPrivacyModeChange is a privacy mode call back instance.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean unregisterPrivacyModeChange(IPrivacyModeChangeCallback fcaPrivacyModeChange) {
            return false;
        }

        /**
         * Registers a listener for Signal Status Changes.
         *
         * @param listener, a SignalStatusListener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean registerSignalStatusChange(ISignalStatusChangeCallback fcaSignalStatusChange) {
            return false;
        }

        /**
         * Unregisters a listener for Signal State Changes.
         *
         * @param listener, a SignalStatusListener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean unregisterSignalStatusChange(ISignalStatusChangeCallback fcaSignalStatusChange) {
            return false;
        }

        /**
         * Register a listener to DeviceList changes.
         *
         * @param listener for the DeviceList.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean registerDeviceListChange(IDeviceListChangeCallback fcaDeviceListChange) {
            return false;
        }

        /**
         * Remove a listener to DeviceList changes.
         *
         * @param listener for the DeviceList.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean unregisterDeviceListChange(IDeviceListChangeCallback fcaDeviceListChange) {
            return false;
        }

        /**
         * Registers a listener to Call State changes.
         *
         * @param call state listener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean registerCallChange(ICallStateChangeCallback callStateChange) {
            return false;
        }

        /**
         * Unregisters a listener to Call State Changes.
         *
         * @param call state listener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean unregisterCallChange(ICallStateChangeCallback callStateChange) {
            return false;
        }

        /**
         * Registers a listener for Subscription Status Changes.
         *
         * @param listener, a SubscriptionListener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean registerSubscriptionChange(ISubscriptionChangeCallback subscriptionChange) {
            return false;
        }

        /**
         * Unregisters a listener for Subscription Status Changes.
         *
         * @param listener, a SubscriptionListener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean unregisterSubscriptionChange(ISubscriptionChangeCallback subscriptionChange) {
            return false;
        }

        /**
         * Registers a listener for TBM Errors.
         *
         * @param listener, an ErrorListener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean registerErrorChange(IErrorCallBack errorCallBack) {
            return false;
        }

        /**
         * Unregisters a listener for TBM Errors.
         *
         * @param listener, an ErrorListener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        public boolean unregisterErrorChange(IErrorCallBack errorCallBack) {
            return false;
        }
    }



    /**
     * Get the WiFi on/off state.
     *
     * @return true for  WiFi on and false for WiFi off.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean getWiFiOnOff() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Set WiFi on or off.
     *
     * @param wifi to turn wifi on (true) or off (false).
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     *
     */
    public boolean setWiFiOnOff(boolean wifi) throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return wifi;
    }

    /**
     * Get the privacy mode on/off state.
     *
     * @return true for privacy mode on and false for privacy mode off.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     *
     */
    public boolean getPrivacyMode() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Set privacy mode on or off.
     *
     * @param privacyMode to turn privacy mode on (true) or off (false).
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     *
     */
    public boolean setPrivacyMode(boolean privacyMode) throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Get the SSID value for the WiFi in the TBM.
     *
     * @return SSID for the TBM WiFi.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     *
     */
    public String getWiFiSSID() throws RemoteException {
        if(m_retmode == TST_RETMODE_TRUE) {
            return "TstSSID";
        }
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return "";
    }

    /**
     * Set the SSID value for the WiFi in the TBM.
     *
     * @param SSID for the WiFi in the TBM.
     * @return true for success that the command was executed. Use the call back to know
     * when the actual change is made by the TBM.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     *
     */
    public boolean setWiFiSSID(String WiFiSSID) throws RemoteException {
        if(WiFiSSID == "TstSSID") {
            return true;
        }
        if(WiFiSSID == null) {
            throw new RemoteException();
        }
        if(WiFiSSID == "") {
            return false;
        }
        return false;
    }

    /**
     * Get the password for the WiFi in the TBM.
     *
     * @return TBM WiFi Password.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     *
     */
    public String getWiFiPassword() throws RemoteException, InterruptedException, ExecutionException {
        if(m_retmode == TST_RETMODE_TRUE) {
            return "TstPassword";
        }
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        if(m_retmode == TST_RETMODE_SLEEP) {
            java.lang.Thread.sleep(6000);
            return "";
        }
        if (m_retmode == TST_RETMODE_EXEC_EXCEPTION) {
            throw new ExecutionException(null);
        }
        if (m_retmode == TST_RETMODE_INTERRUPT_EXCEPTION) {
            Thread.currentThread().getThreadGroup().interrupt();
        }
        if (m_retmode == TST_RETMODE_EXEC_EXCEPTION_SECURITY_MSG) {
            throw new RuntimeException() {

                @Override
                public String toString() {
                    return "java.lang.SecurityException";
                }

            };
        }
        return "";
    }

    /**
     * Set the password for the WiFi in the TBM.
     *
     * @param Password for the TBM WiFi.
     * @return true for success that the command was executed. Use the call back to know
     * when the actual change is made by the TBM.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     *
     */
    public boolean setWiFiPassword(String Password) throws RemoteException {
        if(Password == "TstPassword") {
            return true;
        }
        if(Password == null) {
            throw new RemoteException();
        }
        if(Password == "") {
            return false;
        }
        return false;
    }

    /**
     * Get the current list of devices connected to the WiFi in the TBM.
     *
     * Usage:
     * String[] localDevices;
     * RegisterDeviceListListener
     *    (new connectedDevicesListener(
     *        onChange(String[] devices){localDevices = devices});
     * localDevices = GetWiFiConnectedDeviceList();
     *
     * @return an array of devices display names connected to the TBM WiFi.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public String[] getWiFiConnectedDeviceList() throws RemoteException {
        if(m_retmode == TST_RETMODE_TRUE) {
            String[] arr = {"aaa", "bbb", "ccc"};
            return arr;
        }
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return new String[0];
    }

    /**
     * Ask the TBM to perform a reset.
     *
     * @param Reset_Type
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean tbmReset(int Reset_Type) throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Trigger an Assist Call.
     *
     * The number of call centers is hard coded in the Assist app.
     *
     * @param Call_Type
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean makeAssistCall(int Call_Type) throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Trigger an E Call or SOS call.  As a side-effect, this will disconnect
     * BT and Projection Devices,
     * as well as ongoing assist calls.  It is up to the app to verify User intention
     * to continue with the disconnect.
     *
     * @return true for success.
     *
     * Permissions:
     * COM.FCA.PERMISSION_TBM_CALL_SECURE_WRITE
     */
    public boolean makeEcall() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Trigger an IVA, In Vehicle Activation call.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean makeIVAcall() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Inform TBM to start dialing the Assist call. As a side-effect, this will disconnect
     * BT and Projection Devices.
     * It is up to the app to verify User intention to continue with the disconnect.
     *
     * The makeAssistCall must be called prior to this API.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     */
    public boolean startAssistCall() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Inform TBM to start dialing the E call. As a side-effect, this will disconnect
     * BT and Projection Devices.
     * It is up to the app to verify User intention to continue with the disconnect.
     *
     * The makeECall must be called prior to this API.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     */
    public boolean startECall() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Inform TBM to start dialing the IVA call. As a side-effect, this will disconnect
     * BT and Projection Devices.
     * It is up to the app to verify User intention to continue with the disconnect.
     *
     * The makeIVACall must be called prior to this API.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     */
    public boolean startIVACall() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Cancels a pending Ecall (pre-dialing state only).
     *
     * After the call is ended, BT and projection will be re-enabled after receiving callState
     * idle from TBM.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     * @throws NoCallActive if a call has not been started.
     */
    public boolean cancelECall() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Cancels an assist call (any state).
     *
     * After the call is ended, BT and projection will be re-enabled after receiving callState
     * idle from TBM.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     * @throws NoCallActive if a call has not been started.
     */
    public boolean cancelAssistCall() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Cancels an IVA call (any state).
     *
     * After the call is ended, BT and projection will be re-enabled after receiving callState
     * idle from TBM.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     * @throws NoCallActive if a call has not been started.
     */
    public boolean cancelIVACall() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Terminates an Ecall after the call is ended.
     *
     * Terminate indicates to the TBM that there will not be a recall. Terminate
     * closes all call sessions when the customer enters declines to start another Ecall.
     *
     * BT and projection will be re-enabled after receiving callState idle from TBM.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     * @throws NoCallActive if a call has not been started.
     */
    public boolean terminateECall() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Terminates an Assist call after the call is ended.
     *
     * Terminate indicates to the TBM that there will not be a recall. Terminate
     * closes all call sessions when the customer enters declines to start another assist call.
     *
     * BT and projection will be re-enabled after receiving callState idle from TBM.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     * @throws NoCallActive if a call has not been started.
     */
    public boolean terminateAssistCall() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Terminates an IVA call after the call is ended.
     *
     * Terminate indicates to the TBM that there will not be a recall. Terminate
     * closes all call sessions when the customer enters declines to start another IVA call.
     *
     * BT and projection will be re-enabled after receiving callState idle from TBM.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws CallSequenceInvalid an app is requesting a call state change without the
     * required predecessor state changes.
     * @throws NoCallActive if a call has not been started.
     */
    public boolean terminateIVACall() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Get the current value of CallState.
     *
     * @return Int CallState.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public int getCallState() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode;
    }

    /**
     * Get the current value of CallType.
     *
     * @return Int CallType
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public int getCallType() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode;
    }

    /**
     * Get WiFi subscription status.
     *
     * @return WiFiSts
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public int getWiFiSts() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode;
    }

    /**
     * Get LTE status value.
     *
     * @return LTESts
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     *
     */
    public int getLTESts() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode;
    }

    /**
     * Get Signal status value.
     *
     * @return SigStat
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public int  getSigStat() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode;
    }

    /**
     * Get whether concierge is enabled.
     *
     * @return true if conciergeEnabled
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean getConciergeEnabled() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Get whether Call provisioning is enabled.
     *
     * @return true if CallProvisioningEnabled.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean getCallProvisioningEnabled(int Call_Type) throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Get WiFi fail status.
     *
     * The get should be used to get the initial state in-case a failure occurred before app
     * start.
     *
     * @return wifiFailSts, true for  WiFi failed and false if WiFi did has not failed.
     */
    public boolean getWiFiFailSts() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Get BUB (Built In Battery) fail status.
     *
     * The get should be used to get the initial state in-case a failure occurred before app
     * start.
     *
     * @return bubFailSts, refer to DBC for actual return values.
     */
    public int getBUBFailSts() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode;
    }

    /**
     * Get the GPs fail status.
     *
     * The get should be used to get the initial state in-case a failure occurred before app
     * start.
     *
     * @return gpsFailSts
     */
    public boolean getGPSFailSts() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Get the ECall fail status.
     *
     * The get should be used to get the initial state in-case a failure occurred before app
     * start.
     *
     * @return sosFailSts
     */
    public boolean getEcallFailSts() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Get the system fail status.
     *
     * The get should be used to get the initial state in-case a failure occurred before app
     * start.
     *
     * @return systemFailSts
     */
    public boolean getSystemFailSts() throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Registers a call back for an app reset or clear personal data.
     *
     * @param callBack for TBM ack or failure.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean registerResetCallback(final IResetCallBack resetCallBack)
              throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        m_resetCallBack = resetCallBack;
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Unregisters a call back for an app reset or clear personal data.
     *
     * @param callBack for TBM ack or failure.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean unregisterResetCallback(final IResetCallBack resetCallBack)
              throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }


    /**
     * Registers a call back for WiFi state Changes.
     *
     * @param fcaWiFiStateChange is a WiFi call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean registerWiFiStateChange(IWiFiStateChangeCallback fcaWiFiStateChange)
            throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        m_fcaWiFiStateChange = fcaWiFiStateChange;
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Unregisters a call back for WiFi state Changes.
     *
     * @param fcaWiFiStateChange is a WiFi call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean unregisterWiFiStateChange(IWiFiStateChangeCallback fcaWiFiStateChange)
            throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Registers a call back for privacy mode Changes.
     *
     * @param fcaPrivacyModeChange is a privacy mode call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean registerPrivacyModeChange(IPrivacyModeChangeCallback fcaPrivacyModeChange)
            throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        m_fcaPrivacyModeChange = fcaPrivacyModeChange;
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Unregisters a call back for privacy mode Changes.
     *
     * @param fcaPrivacyModeChange is a privacy mode call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean unregisterPrivacyModeChange(IPrivacyModeChangeCallback fcaPrivacyModeChange)
            throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;

    }

    /**
     * Registers a listener for Signal Status Changes.
     *
     * @param listener, a SignalStatusListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean registerSignalStatusChange(ISignalStatusChangeCallback fcaSignalStatusChange)
            throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        m_fcaSignalStatusChange = fcaSignalStatusChange;
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Unregisters a listener for Signal State Changes.
     *
     * @param listener, a SignalStatusListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean unregisterSignalStatusChange(ISignalStatusChangeCallback fcaSignalStatusChange)
            throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Register a listener to DeviceList changes.
     *
     * @param listener for the DeviceList.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean registerDeviceListChange(IDeviceListChangeCallback fcaDeviceListChange)
            throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        m_fcaDeviceListChange = fcaDeviceListChange;
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Remove a listener to DeviceList changes.
     *
     * @param listener for the DeviceList.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean unregisterDeviceListChange(IDeviceListChangeCallback fcaDeviceListChange)
            throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Registers a listener to Call State changes.
     *
     * @param call state listener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean registerCallChange(ICallStateChangeCallback callStateChange)
            throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        m_callStateChange = callStateChange;
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Unregisters a listener to Call State Changes.
     *
     * @param call state listener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean unregisterCallChange(ICallStateChangeCallback callStateChange)
            throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Registers a listener for Subscription Status Changes.
     *
     * @param listener, a SubscriptionListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean registerSubscriptionChange(ISubscriptionChangeCallback subscriptionChange)
            throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        m_subscriptionChange = subscriptionChange;
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Unregisters a listener for Subscription Status Changes.
     *
     * @param listener, a SubscriptionListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean unregisterSubscriptionChange(ISubscriptionChangeCallback subscriptionChange)
            throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Registers a listener for TBM Errors.
     *
     * @param listener, an ErrorListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean registerErrorChange(IErrorCallBack errorCallBack) throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        m_errorCallBack = errorCallBack;
        return m_retmode == TST_RETMODE_TRUE;
    }

    /**
     * Unregisters a listener for TBM Errors.
     *
     * @param listener, an ErrorListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    public boolean unregisterErrorChange(IErrorCallBack errorCallBack) throws RemoteException {
        if(m_retmode == TST_RETMODE_EXCEPTION) {
            throw new RemoteException();
        }
        return m_retmode == TST_RETMODE_TRUE;
    }
}
