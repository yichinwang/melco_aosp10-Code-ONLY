/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcatbmcontrolservice;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;

import com.fca.uconnectservice.AppManagerConstants;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IFcaTbmControlService;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ICallStateChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ISubscriptionChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IWiFiStateChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IPrivacyModeChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IDeviceListChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ISignalStatusChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IErrorCallBack;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IResetCallBack;

/**
 * Created by Andriy Khulap on 12-JUL-2019
 *
 */
public final class FcaTbmControlService extends Service {

    private final TbmServiceAdapter mTbm = new TbmServiceAdapter();
    private final SystemSettingServiceAdapter mSSS = new SystemSettingServiceAdapter();

    private boolean mSamStatus;
    private boolean mSamStatusReceived;
    private Context mContext;

    private BroadcastReceiver mSamStatusReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null) {
                if (intent.hasExtra(AppManagerConstants.EXTRA_SAM)) {
                    mSamStatus = intent.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false);
                    mSamStatusReceived = true;
                    MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                        mSamStatus ? FcaTbmControlServiceLog.LOD_ID_SAM_ENABLED
                        : FcaTbmControlServiceLog.LOD_ID_SAM_DISABLED);
                }
            }
        }
    };

    private void registerIntentReceiver() {
        this.registerReceiver(mSamStatusReceiver,
                new IntentFilter(AppManagerConstants.ACTION_SEND_SAM), AppManagerConstants.PERMISSION, null);
    }

    private void requestSamStatus() {
        if (!mSamStatusReceived) {
            if (mContext != null) {
                Intent intent = new Intent(AppManagerConstants.ACTION_CHECK_SAM);
                intent.setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
                intent.putExtra(AppManagerConstants.EXTRA_PACKAGE_NAME, mContext.getPackageName());
                this.sendBroadcast(intent);
            }
        }
    }

    private void checkPermission(String permission, String message) {
        if (!mSamStatus) {
            enforceCallingPermission(permission, message);
        }
    }

    private final IFcaTbmControlService.Stub mBinder = new IFcaTbmControlService.Stub() {

        /**
         * Set WiFi on or off.
         *
         * @param wifi to turn wifi on (true) or off (false).
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         *
         */
        @Override
        public boolean setWiFiOnOff(boolean wifi) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "setWiFiOnOff()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_SET_WIFI_ON_OFF);

            return mTbm.setWiFiOnOff(wifi);
        }

        /**
         * Get the privacy mode on/off state.
         *
         * @return true for privacy mode on and false for privacy mode off.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         *
         */
        @Override
        public boolean getPrivacyMode() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getPrivacyMode()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_GET_PRIVACY_MODE);

            return mSSS.getPrivacyMode();
        }

        /**
         * Set privacy mode on or off.
         *
         * @param privacyMode to turn privacy mode on (true) or off (false).
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         *
         */
        @Override
        public boolean setPrivacyMode(boolean privacyMode) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "setPrivacyMode()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_SET_PRIVACY_MODE);

            return mSSS.setPrivacyMode(privacyMode);
        }

        /**
         * Get the SSID value for the WiFi in the TBM.
         *
         * @return SSID for the TBM WiFi.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         *
         */
        @Override
        public String getWiFiSSID() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getWiFiSSID()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_GET_WIFI_SS_ID);

            return mTbm.getWiFiSSID();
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
        @Override
        public boolean setWiFiSSID(String WiFiSSID) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "setWiFiSSID()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_SET_WIFI_SS_ID);

            return mTbm.setWiFiSSID(WiFiSSID);
        }

        /**
         * Get the password for the WiFi in the TBM.
         *
         * @return TBM WiFi Password.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         *
         */
        @Override
        public String getWiFiPassword() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getWiFiPassword()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_GET_WIFI_PASSWORD);

            return mTbm.getWiFiPassword();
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
        @Override
        public boolean setWiFiPassword(String Password) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "setWiFiPassword()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_SET_WIFI_PASSWORD);

            return mTbm.setWiFiPassword(Password);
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
        @Override
        public String[] getWiFiConnectedDeviceList() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getWiFiConnectedDeviceList()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_GET_WIFI_CONNECTED_DEVICE_LIST);

            return mTbm.getWiFiConnectedDeviceList();
        }

        /**
         * Ask the TBM to perform a reset.
         *
         * @param Reset_Type
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean tbmReset(int Reset_Type) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "tbmReset()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_TBM_RESET);

            return mSSS.Reset(Reset_Type);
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
        @Override
        public boolean makeAssistCall(int Call_Type) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "makeAssistCall()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_MAKE_ASSIST_CALL);

            return mTbm.makeAssistCall(Call_Type);
        }

        /**
         * Trigger an E Call or SOS call.  As a side-effect, this will disconnect BT and Projection Devices,
         * as well as ongoing assist calls.  It is up to the app to verify User intention to continue with the
         * disconnect.
         *
         * @return true for success.
         *
         * Permissions:
         * COM.FCA.PERMISSION_TBM_CALL_SECURE_WRITE
         */
        @Override
        public boolean makeEcall() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "makeEcall()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_MAKE_ECALL);

            return mTbm.makeEcall();
        }

        /**
         * Trigger an IVA, In Vehicle Activation call.
         *
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean makeIVAcall() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "makeIVAcall()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_MAKE_IVA_CALL);

            return mTbm.makeIVAcall();
        }

        /**
         * Inform TBM to start dialing the Assist call.
         * As a side-effect, this will disconnect BT and Projection Devices.
         * It is up to the app to verify User intention to continue with the disconnect.
         *
         * The makeAssistCall must be called prior to this API.
         *
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         * @throws CallSequenceInvalid an app is requesting a call state change without the
         * required predecessor state changes.
         */
        @Override
        public boolean startAssistCall() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "startAssistCall()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_START_ASSIST_CALL);

            return mTbm.startAssistCall();
        }

        /**
         * Inform TBM to start dialing the IVA call. As a side-effect, this will disconnect BT and Projection Devices.
         * It is up to the app to verify User intention to continue with the disconnect.
         *
         * The makeIVACall must be called prior to this API.
         *
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         * @throws CallSequenceInvalid an app is requesting a call state change without the
         * required predecessor state changes.
         */
        @Override
        public boolean startIVACall() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "startIVACall()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_START_IVA_CALL);

            return mTbm.startIVACall();
        }

        /**
         * Cancels a pending Ecall (pre-dialing state only).
         *
         * After the call is ended, BT and projection will be re-enabled after receiving callState
         * idle from TBM.
         *
         */
        @Override
        public boolean cancelECall() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "cancelECall()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_CANCEL_ECALL);

            return mTbm.cancelECall();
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
        @Override
        public boolean cancelAssistCall() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "cancelAssistCall()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_CANCEL_ASSIST_CALL);

            return mTbm.cancelAssistCall();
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
        @Override
        public boolean cancelIVACall() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "cancelIVACall()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_CANCEL_IVA_CALL);

            return mTbm.cancelIVACall();
        }

        /**
         * Terminates an Ecall after the call is ended.
         *
         * Terminate indicates to the TBM that there will not be a recall. Terminate
         * closes all call sessions when the customer enters declines to start another Ecall.
         *
         * BT and projection will be re-enabled after receiving callState idle from TBM.
         *
         */
        @Override
        public boolean terminateECall() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "terminateECall()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_TERMINATE_ECALL);

            return mTbm.terminateECall();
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
        @Override
        public boolean terminateAssistCall() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "terminateAssistCall()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_TERMINATE_ASSIST_CALL);

            return mTbm.terminateAssistCall();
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
        @Override
        public boolean terminateIVACall() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_WRITE_HIGH",
                "terminateIVACall()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_TERMINATE_IVA_CALL);

            return mTbm.terminateIVACall();
        }

        /**
         * Get the current value of CallState.
         *
         * @return Int CallState.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public int getCallState() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getCallState()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_GET_CALL_STATE);

            return mTbm.getCallState();
        }

        /**
         * Get the current value of CallType.
         *
         * @return Int CallType
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public int getCallType() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getCallType()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_GET_CALL_TYPE);

            return mTbm.getCallType();
        }

        /**
         * Get WiFi subscription status.
         *
         * @return WiFiSts
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public int getWiFiSts() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getWiFiSts()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_GET_WIFI_STS);

            return mTbm.getWiFiSts();
        }

        /**
         * Get LTE status value.
         *
         * @return LTESts
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         *
         */
        @Override
        public int getLTESts(){
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getLTESts()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_GET_LTESTS);

            return mTbm.getLTESts();
        }

        /**
         * Get Signal status value.
         *
         * @return SigStat
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public int getSigStat() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getSigStat()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_GET_SIGSTAT);

            return mTbm.getSigStat();
        }

        /**
         * Get whether concierge is enabled.
         *
         * @return true if conciergeEnabled
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean getConciergeEnabled() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getConciergeEnabled()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_GET_CONCIERGE_ENABLED);

            return mTbm.getConciergeEnabled();
        }

        /**
         * Get whether Call provisioning is enabled.
         *
         * @return true if CallProvisioningEnabled.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean getCallProvisioningEnabled(int Call_Type) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getCallProvisioningEnabled()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_GET_CALL_PROVISIONING_ENABLED);

            return mTbm.getCallProvisioningEnabled(Call_Type);
        }

        /**
         * Get WiFi fail status.
         *
         * The get should be used to get the initial state in-case a failure occurred before app
         * start.
         *
         * @return wifiFailSts, true for  WiFi failed and false if WiFi did has not failed.
         */
        @Override
        public boolean getWiFiFailSts() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getWiFiFailSts()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                  FcaTbmControlServiceLog.LOG_ID_GET_WIFI_FAIL_STS);

            return mTbm.getWiFiFailSts();
        }

        /**
         * Get BUB (Built In Battery) fail status.
         *
         * The get should be used to get the initial state in-case a failure occurred before app
         * start.
         *
         * @return bubFailSts, refer to DBC for actual return values.
         */
        @Override
        public int getBUBFailSts() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getBUBFailSts()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                  FcaTbmControlServiceLog.LOG_ID_GET_BUB_FAIL_STS);

            return mTbm.getBUBFailSts();
        }

        /**
         * Get the GPs fail status.
         *
         * The get should be used to get the initial state in-case a failure occurred before app
         * start.
         *
         * @return gpsFailSts
         */
        @Override
        public boolean getGPSFailSts() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getGPSFailSts()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                  FcaTbmControlServiceLog.LOG_ID_GET_GPS_FAIL_STS);

            return mTbm.getGPSFailSts();
        }

        /**
         * Get the ECall fail status.
         *
         * The get should be used to get the initial state in-case a failure occurred before app
         * start.
         *
         * @return sosFailSts
         */
        @Override
        public boolean getEcallFailSts() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getEcallFailSts()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                  FcaTbmControlServiceLog.LOG_ID_GET_ECALL_FAIL_STS);

            return mTbm.getEcallFailSts();
        }

        /**
         * Get the system fail status.
         *
         * The get should be used to get the initial state in-case a failure occurred before app
         * start.
         *
         * @return systemFailSts
         */
        @Override
        public boolean getSystemFailSts() {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "getSystemFailSts()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                  FcaTbmControlServiceLog.LOG_ID_GET_SYSTEM_FAIL_STS);

            return mTbm.getSystemFailSts();
        }

        /**
         * Registers a call back for an app reset or clear personal data.
         *
         * @param callBack for TBM ack or failure.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean registerResetCallback(IResetCallBack resetCallBack) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "registerResetCallback()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                  FcaTbmControlServiceLog.LOG_ID_REGISTER_RESET_CALLBACK);

            return mSSS.registerResetCallback(resetCallBack);
        }

        /**
         * Unregisters a call back for an app reset or clear personal data.
         *
         * @param callBack for TBM ack or failure.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean unregisterResetCallback(IResetCallBack resetCallBack) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "unregisterResetCallback()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                  FcaTbmControlServiceLog.LOG_ID_UNREGISTER_RESET_CALLBACK);

            return mSSS.unregisterResetCallback(resetCallBack);
        }

        /**
         * Registers a call back for WiFi state Changes.
         *
         * @param fcaWiFiStateChange is a WiFi call back instance.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean registerWiFiStateChange(IWiFiStateChangeCallback fcaWiFiStateChange) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "registerWiFiStateChange()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_REGISTER_WIFI_STATE_CHANGE);

            return mTbm.registerWiFiStateChange(fcaWiFiStateChange);
        }

        /**
         * Unregisters a call back for WiFi state Changes.
         *
         * @param fcaWiFiStateChange is a WiFi call back instance.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean unregisterWiFiStateChange(IWiFiStateChangeCallback fcaWiFiStateChange) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "unregisterWiFiStateChange()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_UNREGISTER_WIFI_STATE_CHANGE);

            return mTbm.unregisterWiFiStateChange(fcaWiFiStateChange);
        }

        /**
         * Registers a call back for privacy mode Changes.
         *
         * @param fcaPrivacyModeChange is a privacy mode call back instance.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean registerPrivacyModeChange(IPrivacyModeChangeCallback fcaPrivacyModeChange) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "registerPrivacyModeChange()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_REGISTER_PRIVACY_MODE_CHANGE);

            return mSSS.registerPrivacyModeChange(fcaPrivacyModeChange);
        }

        /**
         * Unregisters a call back for privacy mode Changes.
         *
         * @param fcaPrivacyModeChange is a privacy mode call back instance.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean unregisterPrivacyModeChange(IPrivacyModeChangeCallback fcaPrivacyModeChange) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "unregisterPrivacyModeChange()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_UNREGISTER_PRIVACY_MODE_CHANGE);

            return mSSS.unregisterPrivacyModeChange(fcaPrivacyModeChange);
        }

        /**
         * Registers a listener for Signal Status Changes.
         *
         * @param listener, a SignalStatusListener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean registerSignalStatusChange(ISignalStatusChangeCallback fcaSignalStatusChange) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "registerSignalStatusChange()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_REGISTER_SIGNAL_STATUS_CHANGE);

            return mTbm.registerSignalStatusChange(fcaSignalStatusChange);
        }

        /**
         * Unregisters a listener for Signal State Changes.
         *
         * @param listener, a SignalStatusListener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean unregisterSignalStatusChange(ISignalStatusChangeCallback fcaSignalStatusChange) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "unregisterSignalStatusChange()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_UNREGISTER_SIGNAL_STATUS_CHANGE);

            return mTbm.unregisterSignalStatusChange(fcaSignalStatusChange);
        }

        /**
         * Register a listener to DeviceList changes.
         *
         * @param listener for the DeviceList.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean registerDeviceListChange(IDeviceListChangeCallback fcaDeviceListChange) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "registerDeviceListChange()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_REGISTER_DEVICE_LISTCHANGE);

            return mTbm.registerDeviceListChange(fcaDeviceListChange);
        }

        /**
         * Remove a listener to DeviceList changes.
         *
         * @param listener for the DeviceList.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean unregisterDeviceListChange(IDeviceListChangeCallback fcaDeviceListChange) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "unregisterDeviceListChange()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_UNREGISTER_DEVICE_LISTCHANGE);

            return mTbm.unregisterDeviceListChange(fcaDeviceListChange);
        }

        /**
         * Registers a listener to Call State Changes.
         *
         * @param call state listener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean registerCallChange(ICallStateChangeCallback callStateChange) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "registerCallChange()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_REGISTER_CALL_CHANGE);

            return mTbm.registerCallChange(callStateChange);
        }

        /**
         * Unregisters a listener to Call State Changes.
         *
         * @param call state listener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean unregisterCallChange(ICallStateChangeCallback callStateChange) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "unregisterCallChange()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_UNREGISTER_CALL_CHANGE);

            return mTbm.unregisterCallChange(callStateChange);
        }

        /**
         * Registers a listener for Subscription Status Changes.
         *
         * @param listener, a SubscriptionListener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */

        @Override
        public boolean registerSubscriptionChange(ISubscriptionChangeCallback subscriptionChange) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "registerSubscriptionChange()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_REGISTER_SUBSCRIPTION_CHANGE);

            return mTbm.registerSubscriptionChange(subscriptionChange);
        }

        /**
         * Unregisters a listener for Subscription Status Changes.
         *
         * @param listener, a SubscriptionListener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean unregisterSubscriptionChange(ISubscriptionChangeCallback subscriptionChange) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "unregisterSubscriptionChange()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_UNREGISTER_SUBSCRIPTION_CHANGE);

            return mTbm.unregisterSubscriptionChange(subscriptionChange);
        }

        /**
         * Registers a listener for TBM Errors.
         *
         * @param listener, an ErrorListener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean registerErrorChange(IErrorCallBack errorCallBack) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "registerErrorChange()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_REGISTER_ERROR_CHANGE);

            return mTbm.registerErrorChange(errorCallBack);
        }

        /**
         * Unregisters a listener for TBM Errors.
         *
         * @param listener, an ErrorListener.
         * @return true for success.
         * @throws PropertyNotSupported if the method is not implemented on a platform.
         */
        @Override
        public boolean unregisterErrorChange(IErrorCallBack errorCallBack) {
            checkPermission( "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_TBM_READ_HIGH",
                "unregisterErrorChange()");

            MLog.i(FcaTbmControlServiceLog.FUNC_ID,
                   FcaTbmControlServiceLog.LOG_ID_UNREGISTER_ERROR_CHANGE);

            return mTbm.unregisterErrorChange(errorCallBack);
        }

    };

    /**
     * onBind request handler.
     *
     * @param  intent intent that was used to bind to this service, as given to bindService()
     * @return        IBinder through which clients can use this service
     */
    @Override
    public IBinder onBind(Intent intent) {
        MLog.i(FcaTbmControlServiceLog.FUNC_ID,
               FcaTbmControlServiceLog.LOG_ID_ON_BIND);

        requestSamStatus();
        return mBinder;
    }

    /**
     * Start service handler.
     *
     * @param intent  Intent supplied to Context.startService()
     * @param flags   additional data about this start request
     * @param startId an unique integer representing this specific request to start
     * @return        value indicates what semantics the system should use for the service's
     *                current started state. Always returns START_STICKY
     */
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        MLog.i(FcaTbmControlServiceLog.FUNC_ID,
               FcaTbmControlServiceLog.LOG_ID_ON_START_COMMAND,
               flags);

        super.onStartCommand(intent, flags, startId);
        return START_STICKY;
    }

    /**
     * Service creation handler.
     */
    @Override
    public void onCreate() {
        MLog.initialize(FcaTbmControlServiceLog.FUNC_ID, FcaTbmControlServiceLog.logMessageFormats);
        MLog.i(FcaTbmControlServiceLog.FUNC_ID,
               FcaTbmControlServiceLog.LOG_ID_ON_CREATE);

        mContext = this;
        super.onCreate();
        registerIntentReceiver();
        mTbm.ConnectToTbmService(this);
        mSSS.ConnectToSystemSettingService(this);
    }

    /**
     * Service destruction handler.
     */
    @Override
    public void onDestroy() {
        MLog.i(FcaTbmControlServiceLog.FUNC_ID,
               FcaTbmControlServiceLog.LOG_ID_ON_DESTROY);
        MLog.terminate(FcaTbmControlServiceLog.FUNC_ID);

        this.unregisterReceiver(mSamStatusReceiver);
        mTbm.DisconnectFromTbmService();
        mSSS.DisconnectFromSystemSettingService();
        super.onDestroy();
    }
}
