/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.tbmcontrollerlib;

import android.annotation.NonNull;
import android.annotation.Nullable;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IFcaTbmControlService;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ICallStateChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ISubscriptionChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IWiFiStateChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IPrivacyModeChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IDeviceListChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.ISignalStatusChangeCallback;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IErrorCallBack;
import com.mitsubishielectric.ahu.appservice.fcatbmcontrolserviceinterface.IResetCallBack;

import com.fca.uconnect.managers.ITBMController;
import com.fca.uconnect.CallSequenceInvalid;
import com.fca.uconnect.NoCallActive;
import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.TimeoutException;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
//import java.util.concurrent.TimeoutException;

import java.util.Set;
import java.util.HashSet;

public final class TBMController implements ITBMController {

    private final IFcaTbmControlService mService;

    private final Set<FcaWiFiStateChange> mFcaWiFiStateChangeList = new HashSet<>();
    private final Set<FcaPrivacyModeChange> mFcaPrivacyModeChangeList = new HashSet<>();
    private final Set<FcaSignalStatusChange> mFcaSignalStatusChangeList = new HashSet<>();
    private final Set<FcaDeviceListChange> mFcaDeviceListChangeList = new HashSet<>();
    private final Set<FcaCallStateChange> mFcaCallStateChangeList = new HashSet<>();
    private final Set<FcaSubscriptionChange> mFcaSubscriptionChangeList = new HashSet<>();
    private final Set<ErrorCallBack> mErrorCallBackList = new HashSet<>();
    private final Set<FcaResetCallBack> mResetCallBackList = new HashSet<>();

    private int mCachedCallType = TYPE_CALL_NoCall;
    private int mCachedCallStatus = STATE_CALL_NOT_AVAILABLE;
    private boolean mCachedCallProvisioningStatus;
    private String mCachedWiFiSSID = "";
    private String mCachedWiFiPassword = "";
    private int mCachedWiFiSts = WIFI_STS_SNA;
    private String[] mCachedDeviceList = new String[0];
    private int mCachedLTEStatus = STATE_LTE_UNKNOWN;
    private int mCachedSigStat = SIGNAL_STRENGTH_LEVEL_SNA;
    private int mCachedBubFailSts = 0;
    private boolean mCachedGpsFailSts;
    private boolean mCachedEcallFailSts;
    private boolean mCachedWifiFailSts;
    private boolean mCachedSystemFailSts;

    private final IResetCallBack mIResetCallBack =
            new IResetCallBack.Stub() {

                @Override
                public synchronized void onResetAckReceived(int Reset_Type) {
                    for (FcaResetCallBack cb : mResetCallBackList) {
                        cb.onResetAckReceived(Reset_Type);
                    }
                }

                @Override
                public synchronized void onResetFail(int Reset_Type) {
                    for (FcaResetCallBack cb : mResetCallBackList) {
                        cb.onResetFail(Reset_Type);
                    }
                }
            };

    private final IWiFiStateChangeCallback mIWiFiStateChangeCallback =
            new IWiFiStateChangeCallback.Stub() {

                @Override
                public synchronized void onWiFiSSIDChanged(String ssid) {
                    mCachedWiFiSSID = ssid;
                    for (FcaWiFiStateChange cb : mFcaWiFiStateChangeList) {
                        cb.onWiFiSSIDChanged(ssid);
                    }
                }

                @Override
                public synchronized void onWiFiPasswordChanged(String password) {
                    mCachedWiFiPassword = password;
                    for (FcaWiFiStateChange cb : mFcaWiFiStateChangeList) {
                        cb.onWiFiPasswordChanged(password);
                    }
                }

                @Override
                public synchronized void onWiFiStsChanged(int wifiSts) {
                    mCachedWiFiSts = wifiSts;
                    for (FcaWiFiStateChange cb : mFcaWiFiStateChangeList) {
                        cb.onWiFiStsChanged(wifiSts);
                    }
                }
            };

    private final IPrivacyModeChangeCallback mIPrivacyModeChangeCallback =
            new IPrivacyModeChangeCallback.Stub() {

                @Override
                public synchronized void onPrivacyModeChanged(boolean privacyMode) {
                    for (FcaPrivacyModeChange cb : mFcaPrivacyModeChangeList) {
                        cb.onPrivacyModeChanged(privacyMode);
                    }
                }
            };

    private final ISignalStatusChangeCallback mISignalStatusChangeCallback =
            new ISignalStatusChangeCallback.Stub() {

                @Override
                public synchronized void onLTEStsChanged(int lteSts) {
                    mCachedLTEStatus = lteSts;
                    for (FcaSignalStatusChange cb : mFcaSignalStatusChangeList) {
                        cb.onLTEStsChanged(lteSts);
                    }
                }

                @Override
                public synchronized void onSigStatChanged(int sigStat) {
                    mCachedSigStat = sigStat;
                    for (FcaSignalStatusChange cb : mFcaSignalStatusChangeList) {
                        cb.onSigStatChanged(sigStat);
                    }
                }
            };

    private final IDeviceListChangeCallback mIDeviceListChangeCallback =
            new IDeviceListChangeCallback.Stub() {

                @Override
                public synchronized void onDeviceListChanged(String[] deviceList) {
                    mCachedDeviceList = deviceList;
                    for (FcaDeviceListChange cb : mFcaDeviceListChangeList) {
                        cb.onDeviceListChanged(deviceList);
                    }
                }
            };

    private final ICallStateChangeCallback mICallStateChangeCallback =
            new ICallStateChangeCallback.Stub() {

                @Override
                public synchronized void onCallStateChanged(int callType, int callState, int callTerminateReason) {
                    mCachedCallType = callType;
                    mCachedCallStatus = callState;
                    for (FcaCallStateChange cb : mFcaCallStateChangeList) {
                        cb.onCallStateChanged(callType, callState);
                    }
                }
            };

    private final ISubscriptionChangeCallback mISubscriptionChangeCallback =
            new ISubscriptionChangeCallback.Stub() {

                @Override
                public synchronized void onConciergeChanged(boolean conciergeEnabled) {
                    for (FcaSubscriptionChange cb : mFcaSubscriptionChangeList) {
                        cb.onConciergeChanged(conciergeEnabled);
                    }
                }

                @Override
                public synchronized void onCallProvisioningChanged(boolean provisioningEnabled) {
                    mCachedCallProvisioningStatus = provisioningEnabled;
                    for (FcaSubscriptionChange cb : mFcaSubscriptionChangeList) {
                        cb.onCallProvisioningChanged(provisioningEnabled);
                    }
                }
            };

    private final IErrorCallBack mErrorCallBack =
            new IErrorCallBack.Stub() {

                @Override
                public synchronized void onWiFiFailStsChanged(boolean wifiFailSts) {
                    mCachedWifiFailSts = wifiFailSts;
                    for (ErrorCallBack cb : mErrorCallBackList) {
                        cb.onWiFiFailStsChanged(wifiFailSts);
                    }
                }

                @Override
                public synchronized void onBUBFailStsChanged(int bubFailSts) {
                    mCachedBubFailSts = bubFailSts;
                    for (ErrorCallBack cb : mErrorCallBackList) {
                        cb.onBUBFailStsChanged(bubFailSts);
                    }
                }

                @Override
                public synchronized void onGPSFailStsChanged(boolean gpsFailSts) {
                    mCachedGpsFailSts = gpsFailSts;
                    for (ErrorCallBack cb : mErrorCallBackList) {
                        cb.onGPSFailStsChanged(gpsFailSts);
                    }
                }

                @Override
                public synchronized void onEcallFailStsChanged(boolean sosFailSts) {
                    mCachedEcallFailSts = sosFailSts;
                    for (ErrorCallBack cb : mErrorCallBackList) {
                        cb.onEcallFailStsChanged(sosFailSts);
                    }
                }

                @Override
                public synchronized void onSystemFailStsChanged(boolean systemFailSts) {
                    mCachedSystemFailSts = systemFailSts;
                    for (ErrorCallBack cb : mErrorCallBackList) {
                        cb.onSystemFailStsChanged(systemFailSts);
                    }
                }
            };

    /**
     * Constructor
     *
     * @param serviceConnection reference to the instance of FcaTbmControlService
     * to perform a calls
     */
    public TBMController(IFcaTbmControlService serviceConnection) {
        mService = serviceConnection;
    }

    /**
     * Get the version of TBMController
     *
     * @return version in MajorVer.MinorVer format.
     */
    @Override
    public String getManagerVersion() {
        return version;
    }

    /**
     * Set WiFi on or off.
     *
     * @param wifi to turn wifi on (true) or off (false).
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean setWiFiOnOff(boolean wifi) throws PropertyNotSupported {
        try {
            return mService.setWiFiOnOff(wifi);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Get the privacy mode on/off state.
     *
     * @return true for privacy mode on and false for privacy mode off.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean getPrivacyMode() throws PropertyNotSupported {
        try {
            return mService.getPrivacyMode();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Set privacy mode on or off.
     *
     * @param privacyMode to turn privacy mode on (true) or off (false).
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean setPrivacyMode(boolean privacyMode) throws PropertyNotSupported {
        try {
            return mService.setPrivacyMode(privacyMode);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Set the SSID value for the WiFi in the TBM.
     *
     * @param SSID for the WiFi in the TBM.
     * @return true for success that the command was executed. Use the call back to know
     * when the actual change is made by the TBM.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public String getWiFiSSID() throws PropertyNotSupported {
        try {
            return mService.getWiFiSSID();
        } catch (RemoteException e) {
            return "";
        }
    }

    /**
     * Set the SSID value for the WiFi in the TBM.
     *
     * @param SSID for the WiFi in the TBM.
     * @return true for success that the command was executed. Use the call back to know
     * when the actual change is made by the TBM.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean setWiFiSSID(final String WiFiSSID) throws PropertyNotSupported {
        try {
            return mService.setWiFiSSID(WiFiSSID);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Get the password for the WiFi in the TBM.
     *
     * @return TBM WiFi Password.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     * @throws TimeoutException if the request cannot be performed in 5 seconds
     */
    @Override
    public String getWiFiPassword() throws PropertyNotSupported, TimeoutException {
        String result;
        ExecutorService executorService = Executors.newSingleThreadExecutor();

        // Do the call in a separate thread, get a Future back
        Future<String> future = executorService.submit(() -> {
            try {
                return mService.getWiFiPassword();
            } catch (RemoteException e) {
                return "";
            }
        });

        try {
            // Wait for 5 seconds until the result is returned
            result = future.get(5L, TimeUnit.SECONDS);
        } catch (java.util.concurrent.TimeoutException e) {
            throw new TimeoutException();
        } catch (InterruptedException e) {
            result = "";
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            if (e.getMessage().startsWith("java.lang.SecurityException"))
                throw (new java.lang.SecurityException(e.getMessage()));
            result = "";
        }

        executorService.shutdownNow();
        return result;
    }

    /**
     * Set the password for the WiFi in the TBM.
     *
     * @param Password for the TBM WiFi.
     * @return true for success that the command was executed. Use the call back to know
     * when the actual change is made by the TBM.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean setWiFiPassword(final String Password) throws PropertyNotSupported {
        try {
            return mService.setWiFiPassword(Password);
        } catch (RemoteException e) {
            return false;
        }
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
    public String[] getWiFiConnectedDeviceList() throws PropertyNotSupported {
        try {
            return mService.getWiFiConnectedDeviceList();
        } catch (RemoteException e) {
            return new String[0];
        }
    }

    /**
     * Ask the TBM to perform a reset.
     *
     * @param Reset_Type
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean tbmReset(final int Reset_Type) throws PropertyNotSupported {
        try {
            return mService.tbmReset(Reset_Type);
        } catch (RemoteException e) {
            return false;
        }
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
    public boolean makeAssistCall(final int Call_Type) throws PropertyNotSupported {
        try {
            return mService.makeAssistCall(Call_Type);
        } catch (RemoteException e) {
            return false;
        }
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
    public boolean makeEcall() throws PropertyNotSupported {
        try {
            return mService.makeEcall();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Trigger an IVA, In Vehicle Activation call.
     *
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean makeIVAcall() throws PropertyNotSupported {
        try {
            return mService.makeIVAcall();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Inform TBM to start dialing the Assist call. As a side-effect, this will disconnect BT and Projection Devices.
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
    public boolean startAssistCall() throws PropertyNotSupported, CallSequenceInvalid {
        try {
            return mService.startAssistCall();
        } catch (RemoteException e) {
            return false;
        }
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
    public boolean startIVACall() throws PropertyNotSupported, CallSequenceInvalid {
        try {
            return mService.startIVACall();
        } catch (RemoteException e) {
            return false;
        }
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
    @Override
    public boolean cancelECall() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        try {
            return mService.cancelECall();
        } catch (RemoteException e) {
            return false;
        }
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
    public boolean cancelAssistCall() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        try {
            return mService.cancelAssistCall();
        } catch (RemoteException e) {
            return false;
        }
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
    public boolean cancelIVACall() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        try {
            return mService.cancelIVACall();
        } catch (RemoteException e) {
            return false;
        }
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
    @Override
    public boolean terminateECall() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        try {
            return mService.terminateECall();
        } catch (RemoteException e) {
            return false;
        }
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
    public boolean terminateAssistCall() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        try {
            return mService.terminateAssistCall();
        } catch (RemoteException e) {
            return false;
        }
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
    public boolean terminateIVACall() throws PropertyNotSupported, CallSequenceInvalid, NoCallActive {
        try {
            return mService.terminateIVACall();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Get the current value of CallState.
     *
     * @return Int CallState.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public int getCallState() throws PropertyNotSupported {
        try {
            return mService.getCallState();
        } catch (RemoteException e) {
            return 0;
        }
    }

    /**
     * Get the current value of CallType.
     *
     * @return Int CallType
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public int getCallType() throws PropertyNotSupported {
        try {
            return mService.getCallType();
        } catch (RemoteException e) {
            return 0;
        }
    }

    /**
     * Get WiFi subscription status.
     *
     * @return WiFiSts
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public int getWiFiSts() throws PropertyNotSupported {
        try {
            return mService.getWiFiSts();
        } catch (RemoteException e) {
            return 0;
        }
    }

    /**
     * Get LTE status value.
     *
     * @return LTESts
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public int getLTESts() throws PropertyNotSupported {
        try {
            return mService.getLTESts();
        } catch (RemoteException e) {
            return 0;
        }
    }

    /**
     * Get Signal status value.
     *
     * @return SigStat
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public int getSigStat() throws PropertyNotSupported {
        try {
            return mService.getSigStat();
        } catch (RemoteException e) {
            return 0;
        }
    }

    /**
     * Get whether concierge is enabled.
     *
     * @return true if conciergeEnabled
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean getConciergeEnabled() throws PropertyNotSupported {
        try {
            return mService.getConciergeEnabled();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Get whether Call provisioning is enabled.
     *
     * @return true if CallProvisioningEnabled.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean getCallProvisioningEnabled(final int Call_Type) throws PropertyNotSupported {
        try {
            return mService.getCallProvisioningEnabled(Call_Type);
        } catch (RemoteException e) {
            return false;
        }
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
        try {
            return mService.getWiFiFailSts();
        } catch (RemoteException e) {
            return false;
        }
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
        try {
            return mService.getBUBFailSts();
        } catch (RemoteException e) {
            return 0;
        }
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
        try {
            return mService.getGPSFailSts();
        } catch (RemoteException e) {
            return false;
        }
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
        try {
            return mService.getEcallFailSts();
        } catch (RemoteException e) {
            return false;
        }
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
        try {
            return mService.getSystemFailSts();
        } catch (RemoteException e) {
            return false;
        }
    }

    interface ExcPredicate<T_SrCb> {
        public boolean execute(T_SrCb callback) throws RemoteException;
    };

    /** Represents a callback registration result. */
    class RegResult {
        /** Holds overall registration result. */
        private final boolean mSuccess;
        /** An indication that there was a call to the service. */
        private final boolean mServiceCalled;

        /**
         * Constructor.
         * @param success an overall registration result.
         * @param serviceCalled an indication that there was a call to the service.
         */
        RegResult(boolean success, boolean serviceCalled) {
            mSuccess = success;
            mServiceCalled = serviceCalled;
        }

        /**
         * Getter for overall registration result.
         * @return overall registration result
         */
        public boolean getSuccess() {
            return mSuccess;
        }

        /**
         * Getter for an indication that there was a call to the service.
         * @return indication that there was a call to the service
         */
        public boolean getServiceCalled() {
            return mServiceCalled;
        }
    }

    private synchronized <T_SrCb, T_DstCb> RegResult reg_Callback(final @NonNull T_DstCb callback,
            @NonNull Set<T_DstCb> list, @NonNull T_SrCb src,
            @NonNull ExcPredicate<T_SrCb> regMethod)
            throws PropertyNotSupported, RemoteException {

        boolean ret = true;
        boolean serviceCalled = false;

        // Register this callback if list is empty
        if (list.isEmpty()) {
            // Add callback to list to be able to process it during registration in service
            list.add(callback);
            ret = regMethod.execute(src);
            serviceCalled = true;
            if (!ret) {
                list.remove(callback);
            }
        } else {
            ret = list.add(callback);
        }

        return new RegResult(ret, serviceCalled);
    }

    private synchronized <T_SrCb, T_DstCb> boolean unreg_Callback(final @Nullable T_DstCb callback,
            @NonNull Set<T_DstCb> list, @NonNull T_SrCb src,
            @NonNull ExcPredicate<T_SrCb> unregMethod)
            throws PropertyNotSupported, RemoteException {

        if (callback == null) {
            return false;
        }

        boolean ret = list.remove(callback);
        boolean empty = list.isEmpty();

        // Unregister this callback if list is now empty

        if (ret && empty) {
            ret = unregMethod.execute(src);
        }

        return ret;
    }

    /**
     * Registers a call back for an app reset or clear personal data.
     *
     * @param callBack for TBM ack or failure.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean registerResetCallback(final FcaResetCallBack resetCallBack)
            throws PropertyNotSupported {
        if (resetCallBack == null) {
            return false;
        }
        try {
            RegResult result = reg_Callback(resetCallBack, mResetCallBackList,
                    mIResetCallBack, mService::registerResetCallback);
            return result.getSuccess();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Unregisters a call back for an app reset or clear personal data.
     *
     * @param callBack for TBM ack or failure.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean unregisterResetCallback(final FcaResetCallBack resetCallBack)
            throws PropertyNotSupported {
        try {
            return unreg_Callback(resetCallBack, mResetCallBackList,
                    mIResetCallBack, mService::unregisterResetCallback);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Registers a call back for WiFi state Changes.
     *
     * @param fcaWiFiStateChange is a WiFi call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean registerWiFiStateChange(final FcaWiFiStateChange fcaWiFiStateChange)
            throws PropertyNotSupported {
        if (fcaWiFiStateChange == null) {
            return false;
        }
        try {
            RegResult result = reg_Callback(fcaWiFiStateChange, mFcaWiFiStateChangeList,
                    mIWiFiStateChangeCallback, mService::registerWiFiStateChange);

            if (result.getSuccess() && !result.getServiceCalled()) {
                fcaWiFiStateChange.onWiFiSSIDChanged(mCachedWiFiSSID);
                fcaWiFiStateChange.onWiFiPasswordChanged(mCachedWiFiPassword);
                fcaWiFiStateChange.onWiFiStsChanged(mCachedWiFiSts);
            }

            return result.getSuccess();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Unregisters a call back for WiFi state Changes.
     *
     * @param fcaWiFiStateChange is a WiFi call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean unregisterWiFiStateChange(final FcaWiFiStateChange fcaWiFiStateChange)
            throws PropertyNotSupported {
        try {
            return unreg_Callback(fcaWiFiStateChange, mFcaWiFiStateChangeList,
                    mIWiFiStateChangeCallback, mService::unregisterWiFiStateChange);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Registers a call back for privacy mode Changes.
     *
     * @param fcaPrivacyModeChange is a privacy mode call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean registerPrivacyModeChange(final FcaPrivacyModeChange fcaPrivacyModeChange)
            throws PropertyNotSupported {
        if (fcaPrivacyModeChange == null) {
            return false;
        }
        try {
            RegResult result = reg_Callback(fcaPrivacyModeChange, mFcaPrivacyModeChangeList,
                    mIPrivacyModeChangeCallback, mService::registerPrivacyModeChange);
            return result.getSuccess();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Unregisters a call back for privacy mode Changes.
     *
     * @param fcaPrivacyModeChange is a privacy mode call back instance.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean unregisterPrivacyModeChange(final FcaPrivacyModeChange fcaPrivacyModeChange)
            throws PropertyNotSupported {
        try {
            return unreg_Callback(fcaPrivacyModeChange, mFcaPrivacyModeChangeList,
                    mIPrivacyModeChangeCallback, mService::unregisterPrivacyModeChange
            );
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Registers a listener for Signal Status Changes.
     *
     * @param listener, a SignalStatusListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean registerSignalStatusChange(final FcaSignalStatusChange fcaSignalStatusChange)
            throws PropertyNotSupported {
        if (fcaSignalStatusChange == null) {
            return false;
        }
        try {
            RegResult result = reg_Callback(fcaSignalStatusChange, mFcaSignalStatusChangeList,
                    mISignalStatusChangeCallback, mService::registerSignalStatusChange);

            if (result.getSuccess() && !result.getServiceCalled()) {
                fcaSignalStatusChange.onLTEStsChanged(mCachedLTEStatus);
                fcaSignalStatusChange.onSigStatChanged(mCachedSigStat);
            }

            return result.getSuccess();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Unregisters a listener for Signal State Changes.
     *
     * @param listener, a SignalStatusListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean unregisterSignalStatusChange(final FcaSignalStatusChange fcaSignalStatusChange)
            throws PropertyNotSupported {
        try {
            return unreg_Callback(fcaSignalStatusChange, mFcaSignalStatusChangeList,
                    mISignalStatusChangeCallback, mService::unregisterSignalStatusChange);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Register a listener to DeviceList changes.
     *
     * @param listener for the DeviceList.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean registerDeviceListChange(final FcaDeviceListChange fcaDeviceListChange)
            throws PropertyNotSupported {
        if (fcaDeviceListChange == null) {
            return false;
        }
        try {
            RegResult result = reg_Callback(fcaDeviceListChange, mFcaDeviceListChangeList,
                    mIDeviceListChangeCallback, mService::registerDeviceListChange);

            if (result.getSuccess() && !result.getServiceCalled()) {
                fcaDeviceListChange.onDeviceListChanged(mCachedDeviceList);
            }

            return result.getSuccess();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Remove a listener to DeviceList changes.
     *
     * @param listener for the DeviceList.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean unregisterDeviceListChange(final FcaDeviceListChange fcaDeviceListChange)
            throws PropertyNotSupported {
        try {
            return unreg_Callback(fcaDeviceListChange, mFcaDeviceListChangeList,
                    mIDeviceListChangeCallback, mService::unregisterDeviceListChange);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Registers a listener to Call State changes.
     *
     * @param call state listener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean registerCallChange(FcaCallStateChange fcaCallStateChange)
            throws PropertyNotSupported {
        if (fcaCallStateChange == null) {
            return false;
        }
        try {
            RegResult result = reg_Callback(fcaCallStateChange, mFcaCallStateChangeList,
                    mICallStateChangeCallback, mService::registerCallChange);

            if (result.getSuccess() && !result.getServiceCalled()) {
                fcaCallStateChange.onCallStateChanged(mCachedCallType, mCachedCallStatus);
            }

            return result.getSuccess();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Unregisters a listener to Call State Changes.
     *
     * @param call state listener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean unregisterCallChange(FcaCallStateChange fcaCallStateChange)
            throws PropertyNotSupported {
        try {
            return unreg_Callback(fcaCallStateChange, mFcaCallStateChangeList,
                    mICallStateChangeCallback, mService::unregisterCallChange);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Registers a listener for Subscription Status Changes.
     *
     * @param listener, a SubscriptionListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean registerSubscriptionChange(FcaSubscriptionChange subscriptionChange)
            throws PropertyNotSupported {
        if (subscriptionChange == null) {
            return false;
        }
        try {
            RegResult result = reg_Callback(subscriptionChange, mFcaSubscriptionChangeList,
                    mISubscriptionChangeCallback, mService::registerSubscriptionChange);

            if (result.getSuccess() && !result.getServiceCalled()) {
                subscriptionChange.onCallProvisioningChanged(mCachedCallProvisioningStatus);
            }

            return result.getSuccess();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Unregisters a listener for Subscription Status Changes.
     *
     * @param listener, a SubscriptionListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean unregisterSubscriptionChange(FcaSubscriptionChange subscriptionChange)
            throws PropertyNotSupported {
        try {
            return unreg_Callback(subscriptionChange, mFcaSubscriptionChangeList,
                    mISubscriptionChangeCallback, mService::unregisterSubscriptionChange);
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Registers a listener for TBM Errors.
     *
     * @param listener, an ErrorListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean registerErrorChange(final ErrorCallBack errorCallBack)
            throws PropertyNotSupported {
        if (errorCallBack == null) {
            return false;
        }
        try {
            RegResult result = reg_Callback(errorCallBack, mErrorCallBackList,
                    mErrorCallBack, mService::registerErrorChange);

            if (result.getSuccess() && !result.getServiceCalled()) {
                errorCallBack.onBUBFailStsChanged(mCachedBubFailSts);
                errorCallBack.onGPSFailStsChanged(mCachedGpsFailSts);
                errorCallBack.onEcallFailStsChanged(mCachedEcallFailSts);
                errorCallBack.onWiFiFailStsChanged(mCachedWifiFailSts);
                errorCallBack.onSystemFailStsChanged(mCachedSystemFailSts);
            }

            return result.getSuccess();
        } catch (RemoteException e) {
            return false;
        }
    }

    /**
     * Unregisters a listener for TBM Errors.
     *
     * @param listener, an ErrorListener.
     * @return true for success.
     * @throws PropertyNotSupported if the method is not implemented on a platform.
     */
    @Override
    public boolean unregisterErrorChange(final ErrorCallBack errorCallBack)
            throws PropertyNotSupported {
        try {
            return unreg_Callback(errorCallBack, mErrorCallBackList,
                    mErrorCallBack, mService::unregisterErrorChange);
        } catch (RemoteException e) {
            return false;
        }
    }
}
