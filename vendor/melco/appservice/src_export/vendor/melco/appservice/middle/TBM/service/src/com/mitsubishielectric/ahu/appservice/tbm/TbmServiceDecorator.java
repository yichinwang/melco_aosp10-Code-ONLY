/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_CANCEL_A_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_CANCEL_E_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_CANCEL_IVA_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_BUB_FAIL_STS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_CALL_STATE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_CALL_TYPE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_ECALL_FAIL_STS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_GPS_FAIL_STS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_LTE_STATUS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_PROVISION_STATUS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_SIGNAL_STATUS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_SOS_CALL_STATUS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_SOS_CALL_TYPE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_SYSTEM_FAIL_STS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_WIFI_DEVICES;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_WIFI_FAIL_STS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_WIFI_PASSWRD;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_WIFI_SSID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_GET_WIFI_STATUS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_MAKE_A_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_MAKE_E_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_MAKE_IVA_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_REG_CALL_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_REG_DEVICE_LST_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_REG_ERROR_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_REG_SIG_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_REG_SOS_CALL_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_REG_SUBSCR_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_REG_WIFI_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_SET_WIFI_ONOFF;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_SET_WIFI_PASSWRD;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_SET_WIFI_SSID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_START_A_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_START_IVA_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_TERMINATE_A_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_TERMINATE_E_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_TERMINATE_IVA_CALL;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_UNREG_CALL_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_UNREG_DEVICE_LST_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_UNREG_ERROR_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_UNREG_SIG_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_UNREG_SOS_CALL_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_UNREG_SUBSCR_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMSA_UNREG_WIFI_CHANGE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_SD_INFO;

import android.content.Context;
import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.concurrent.atomic.AtomicReference;

/**
 * This class' purpose is to serve as a decorator for TbmService until it's initialized
 * and ESM and other services are bound.
 */
public final class TbmServiceDecorator extends ITbmService.Stub {

    private static final String DEFAULT_VALUE = "default value";
    private static final String EMPTY_VALUE = "empty value";
    private static final String FALSE = "false";

    private final AtomicReference<ITbmService> mTbmService = new AtomicReference<>();
    private final Context mContext;

    public TbmServiceDecorator(Context context) {
        mContext = context;
    }

    @Override
    public boolean makeECall() throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("makeECall()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_MAKE_E_CALL, getCallerInfo());
            result = mTbmService.get().makeECall();
        }
        return result;
    }

    @Override
    public boolean makeAssistCall(ECallType callType) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("makeAssistCall()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_MAKE_A_CALL,
                    getCallerInfo() + "; CallType: " + callType.toString());
            result = mTbmService.get().makeAssistCall(callType);
        }
        return result;
    }

    @Override
    public boolean makeIVACall() throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("makeIVACall()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_MAKE_IVA_CALL, getCallerInfo());
            result = mTbmService.get().makeIVACall();
        }
        return result;
    }

    @Override
    public boolean startAssistCall() throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("startAssistCall()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_START_A_CALL, getCallerInfo());
            result = mTbmService.get().startAssistCall();
        }
        return result;
    }

    @Override
    public boolean startIVACall() throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("startIVACall()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_START_IVA_CALL, getCallerInfo());
            result = mTbmService.get().startIVACall();
        }
        return result;
    }

    @Override
    public boolean cancelECall() throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("cancelECall()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_CANCEL_E_CALL, getCallerInfo());
            result = mTbmService.get().cancelECall();
        }
        return result;
    }

    @Override
    public boolean cancelAssistCall() throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("cancelAssistCall()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_CANCEL_A_CALL, getCallerInfo());
            result = mTbmService.get().cancelAssistCall();
        }
        return result;
    }

    @Override
    public boolean cancelIVACall() throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("cancelIVACall()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_CANCEL_IVA_CALL, getCallerInfo());
            result = mTbmService.get().cancelIVACall();
        }
        return result;
    }

    @Override
    public boolean terminateECall() throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("terminateECall()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_TERMINATE_E_CALL, getCallerInfo());
            result = mTbmService.get().terminateECall();
        }
        return result;
    }

    @Override
    public boolean terminateAssistCall() throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("terminateAssistCall()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_TERMINATE_A_CALL, getCallerInfo());
            result = mTbmService.get().terminateAssistCall();
        }
        return result;
    }

    @Override
    public boolean terminateIVACall() throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("terminateIVACall()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_TERMINATE_IVA_CALL, getCallerInfo());
            result = mTbmService.get().terminateIVACall();
        }
        return result;
    }

    @Override
    public ECallStatus getCallState() throws RemoteException {
        ECallStatus result;
        if (mTbmService.get() == null) {
            logWarning("getCallState()", DEFAULT_VALUE);
            result = ECallStatus.STATE_CALL_SNA;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_CALL_STATE, getCallerInfo());
            result = mTbmService.get().getCallState();
        }
        return result;
    }

    @Override
    public ECallType getCallType() throws RemoteException {
        ECallType result;
        if (mTbmService.get() == null) {
            logWarning("getCallType()", DEFAULT_VALUE);
            result = ECallType.TYPE_CALL_SNA;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_CALL_TYPE, getCallerInfo());
            result = mTbmService.get().getCallType();
        }
        return result;
    }

    @Override
    public ELTEStatus getLTESts() throws RemoteException {
        ELTEStatus result;
        if (mTbmService.get() == null) {
            logWarning("getLTESts()", DEFAULT_VALUE);
            result = ELTEStatus.STATE_LTE_UNKNOWN;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_LTE_STATUS, getCallerInfo());
            result = mTbmService.get().getLTESts();
        }
        return result;
    }

    @Override
    public ESignalStrength getSigStat() throws RemoteException {
        ESignalStrength result;
        if (mTbmService.get() == null) {
            logWarning("getSigStat()", DEFAULT_VALUE);
            result = ESignalStrength.SIGNAL_STRENGTH_LEVEL_SNA;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_SIGNAL_STATUS, getCallerInfo());
            result = mTbmService.get().getSigStat();
        }
        return result;
    }

    @Override
    public boolean getCallProvisioningEnabled(ECallType callType) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("getCallProvisioningEnabled()", FALSE);
            result = false;
        } else {
            result = mTbmService.get().getCallProvisioningEnabled(callType);
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_PROVISION_STATUS,
                    getCallerInfo() + "; status: " + result);
        }
        return result;
    }

    @Override
    public boolean registerSubscriptionChange(IFcaSubscriptionChange subscriptionChange) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("registerSubscriptionChange()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_REG_SUBSCR_CHANGE, getCallerInfo());
            result = mTbmService.get().registerSubscriptionChange(subscriptionChange);
        }
        return result;
    }

    @Override
    public boolean registerCallChange(IFcaCallStateChange fcaCallStateChange) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("registerCallChange()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_REG_CALL_CHANGE, getCallerInfo());
            result = mTbmService.get().registerCallChange(fcaCallStateChange);
        }
        return result;
    }

    @Override
    public boolean unregisterSubscriptionChange(IFcaSubscriptionChange subscriptionChange) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("unregisterSubscriptionChange()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_UNREG_SUBSCR_CHANGE, getCallerInfo());
            result = mTbmService.get().unregisterSubscriptionChange(subscriptionChange);
        }
        return result;
    }

    @Override
    public boolean unregisterCallChange(IFcaCallStateChange fcaCallStateChange) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("unregisterCallChange()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_UNREG_CALL_CHANGE, getCallerInfo());
            result = mTbmService.get().unregisterCallChange(fcaCallStateChange);
        }
        return result;
    }

    @Override
    public boolean registerSignalStatusChange(IFcaSignalStatusChange fcaSignalStatusChange) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("registerSignalStatusChange()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_REG_SIG_CHANGE, getCallerInfo());
            result = mTbmService.get().registerSignalStatusChange(fcaSignalStatusChange);
        }
        return result;
    }

    @Override
    public boolean unregisterSignalStatusChange(IFcaSignalStatusChange fcaSignalStatusChange) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("unregisterSignalStatusChange()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_UNREG_SIG_CHANGE, getCallerInfo());
            result = mTbmService.get().unregisterSignalStatusChange(fcaSignalStatusChange);
        }
        return result;
    }

    @Override
    public boolean registerErrorChange(IErrorCallBack errorCallBack) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("registerErrorChange()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_REG_ERROR_CHANGE, getCallerInfo());
            result = mTbmService.get().registerErrorChange(errorCallBack);
        }
        return result;
    }

    @Override
    public boolean unregisterErrorChange(IErrorCallBack errorCallBack) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("unregisterErrorChange()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_UNREG_ERROR_CHANGE, getCallerInfo());
            result = mTbmService.get().unregisterErrorChange(errorCallBack);
        }
        return result;
    }

    @Override
    public String getWifiSSID() throws RemoteException {
        String result;
        if (mTbmService.get() == null) {
            logWarning("getWifiSSID()", EMPTY_VALUE);
            result = "";
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_WIFI_SSID, getCallerInfo());
            result = mTbmService.get().getWifiSSID();
        }
        return result;
    }

    @Override
    public boolean setWifiSSID(String wifiSSID) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("setWifiSSID()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_SET_WIFI_SSID,
                    getCallerInfo() + "; SSID: " + wifiSSID);
            result = mTbmService.get().setWifiSSID(wifiSSID);
        }
        return result;
    }

    @Override
    public boolean registerWiFiStateChange(IFcaWiFiStateChange fcaWiFiStateChange) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("registerWiFiStateChange()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_REG_WIFI_CHANGE, getCallerInfo());
            result = mTbmService.get().registerWiFiStateChange(fcaWiFiStateChange);
        }
        return result;
    }

    @Override
    public boolean unregisterWiFiStateChange(IFcaWiFiStateChange fcaWiFiStateChange) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("unregisterWiFiStateChange()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_UNREG_WIFI_CHANGE, getCallerInfo());
            result = mTbmService.get().unregisterWiFiStateChange(fcaWiFiStateChange);
        }
        return result;
    }

    @Override
    public String getWifiPassword() throws RemoteException {
        String result;
        if (mTbmService.get() == null) {
            logWarning("getWifiPassword()", EMPTY_VALUE);
            result = "";
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_WIFI_PASSWRD, getCallerInfo());
            result = mTbmService.get().getWifiPassword();
        }
        return result;
    }

    @Override
    public boolean setWifiPassword(String password) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("setWifiPassword()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_SET_WIFI_PASSWRD,
                    getCallerInfo() + "; Password: " + password);
            result = mTbmService.get().setWifiPassword(password);
        }
        return result;
    }

    @Override
    public String[] getWifiConnectedDeviceList() throws RemoteException {
        String[] result;
        if (mTbmService.get() == null) {
            logWarning("getWifiConnectedDeviceList()", EMPTY_VALUE);
            result = new String[0];
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_WIFI_DEVICES, getCallerInfo());
            result = mTbmService.get().getWifiConnectedDeviceList();
        }
        return result;
    }

    @Override
    public boolean registerDeviceListChange(IFcaDeviceListChange fcaDeviceListChange) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("registerDeviceListChange()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_REG_DEVICE_LST_CHANGE, getCallerInfo());
            result = mTbmService.get().registerDeviceListChange(fcaDeviceListChange);
        }
        return result;
    }

    @Override
    public boolean unregisterDeviceListChange(IFcaDeviceListChange fcaDeviceListChange) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("unregisterDeviceListChange()", FALSE);
            result = false;
        } else {
            MLog.i(TBM_FUNCTION_ID, TBMSA_UNREG_DEVICE_LST_CHANGE, getCallerInfo());
            result = mTbmService.get().unregisterDeviceListChange(fcaDeviceListChange);
        }
        return result;
    }

    @Override
    public EWifiStatus getWiFiSts() throws RemoteException {
        EWifiStatus result;
        if (mTbmService.get() == null) {
            logWarning("getWiFiSts()", DEFAULT_VALUE);
            result = EWifiStatus.WIFI_STS_SNA;
        } else {
            result = mTbmService.get().getWiFiSts();
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_WIFI_STATUS,
                    getCallerInfo() + "; return value: " + result);
        }
        return result;
    }

    @Override
    public boolean setWiFiOnOff(boolean wifi) throws RemoteException {
        boolean result;
        if (mTbmService.get() == null) {
            logWarning("setWiFiOnOff()", FALSE);
            result = false;
        } else {
            result = mTbmService.get().setWiFiOnOff(wifi);
            MLog.i(TBM_FUNCTION_ID, TBMSA_SET_WIFI_ONOFF, getCallerInfo()
                    + "; On = " + wifi
                    + "; return value: " + result);
        }
        return result;
    }

    @Override
    public EFailStatus getWiFiFailSts() throws RemoteException {
        EFailStatus result;
        if (mTbmService.get() == null) {
            logWarning("getWiFiFailSts()", DEFAULT_VALUE);
            result = EFailStatus.DEFAULT;
        } else {
            result = mTbmService.get().getWiFiFailSts();
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_WIFI_FAIL_STS,
                    getCallerInfo() + "; return value: " + result);
        }
        return result;
    }

    @Override
    public EFailStatus getGPSFailSts() throws RemoteException {
        EFailStatus result;
        if (mTbmService.get() == null) {
            logWarning("getGPSFailSts()", DEFAULT_VALUE);
            result = EFailStatus.DEFAULT;
        } else {
            result = mTbmService.get().getGPSFailSts();
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_GPS_FAIL_STS,
                    getCallerInfo() + "; return value: " + result);
        }
        return result;
    }

    @Override
    public EFailStatus getEcallFailSts() throws RemoteException {
        EFailStatus result;
        if (mTbmService.get() == null) {
            logWarning("getEcallFailSts()", DEFAULT_VALUE);
            result = EFailStatus.DEFAULT;
        } else {
            result = mTbmService.get().getEcallFailSts();
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_ECALL_FAIL_STS,
                    getCallerInfo() + "; return value: " + result);
        }
        return result;
    }

    @Override
    public EFailStatus getSystemFailSts() throws RemoteException {
        EFailStatus result;
        if (mTbmService.get() == null) {
            logWarning("getSystemFailSts()", DEFAULT_VALUE);
            result = EFailStatus.DEFAULT;
        } else {
            result = mTbmService.get().getSystemFailSts();
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_SYSTEM_FAIL_STS,
                    getCallerInfo() + "; return value: " + result);
        }
        return result;
    }

    @Override
    public EBUBFailStatus getBUBFailSts() throws RemoteException {
        EBUBFailStatus result;
        if (mTbmService.get() == null) {
            logWarning("getSystemFailSts()", DEFAULT_VALUE);
            result = EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT;
        } else {
            result = mTbmService.get().getBUBFailSts();
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_BUB_FAIL_STS,
                    getCallerInfo() + "; return value: " + result);
        }
        return result;
    }

    @Override
    public SOSCallType getSOSCallType() throws RemoteException {
        SOSCallType sosCallType;
        if (mTbmService.get() == null) {
            logWarning("getSOSCallType()", DEFAULT_VALUE);
            sosCallType = SOSCallType.TYPE_SOSCALL_SNA;
        } else {
            sosCallType = mTbmService.get().getSOSCallType();
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_SOS_CALL_TYPE,
                    getCallerInfo() + "; return value: " + sosCallType.toString());
        }
        return sosCallType;
    }

    @Override
    public SOSCallStatus getSOSCallStatus() throws RemoteException {
        SOSCallStatus sosCallStatus;
        if (mTbmService.get() == null) {
            logWarning("getSOSCallStatus()", DEFAULT_VALUE);
            sosCallStatus = SOSCallStatus.STATE_SOSCALL_SNA;
        } else {
            sosCallStatus = mTbmService.get().getSOSCallStatus();
            MLog.i(TBM_FUNCTION_ID, TBMSA_GET_SOS_CALL_STATUS,
                    getCallerInfo() + "; return value: " + sosCallStatus.toString());
        }
        return sosCallStatus;
    }

    @Override
    public boolean registerSOSCallChange(ISosCallStateChange sosCallStateChange)
            throws RemoteException {
        boolean status;
        if (mTbmService.get() == null) {
            logWarning("registerSOSCallChange()", FALSE);
            status = false;
        } else {
            status = mTbmService.get().registerSOSCallChange(sosCallStateChange);
            MLog.i(TBM_FUNCTION_ID, TBMSA_REG_SOS_CALL_CHANGE, getCallerInfo());
        }
        return status;
    }

    @Override
    public boolean unregisterSOSCallChange(ISosCallStateChange sosCallStateChange)
            throws RemoteException {
        boolean status;
        if (mTbmService.get() == null) {
            logWarning("unregisterSOSCallChange()", FALSE);
            status = false;
        } else {
            status = mTbmService.get().unregisterSOSCallChange(sosCallStateChange);
            MLog.i(TBM_FUNCTION_ID, TBMSA_UNREG_SOS_CALL_CHANGE, getCallerInfo());
        }
        return status;
    }

    public void setTbmService(ITbmService service) {
        MLog.i(TBM_FUNCTION_ID, TBM_SD_INFO, "setTbmService(): setting TBM service to "
               + ((service != null) ? service.toString() : "uninitialized service"));
        mTbmService.set(service);
    }

    private void logWarning(String functionName, String value) {
        MLog.w(TBM_FUNCTION_ID, TBM_SD_INFO, functionName + ": TbmService is null, returning "
               + value);
    }

    private String getCallerInfo() {
        return mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                + "; caller PID: " + Binder.getCallingPid();
    }
}
