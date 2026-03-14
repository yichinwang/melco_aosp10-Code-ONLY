/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_APP_RESTART;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_APP_RESUME;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_APP_START;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CMS_IS_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_BT_OFF_CMS_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_MGR_BT_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_MGR_DISABLE_OFF_MODE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_MGR_ENABLE_OFF_MODE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_MGR_FORCE_WIRELESS_DISABLE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_MGR_FORCE_WIRELESS_ENABLE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_MGR_GET_OFF_MODE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_MGR_OFF_MODE_RES;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_MGR_OFF_MODE_RES_EXC;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_MGR_OFF_MODE_STATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_MGR_RADIO_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_MGR_RADIO_ON;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_MGR_RES;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_RADIO_OFF_CMS_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_RADIO_ON_CMS_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_SET_MANAGER;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_CONN_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_FW_SERVICE_RESTARTED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_OFF_MODE_ALREADY_DISABLED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_OFF_MODE_ALREADY_ENABLED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_WIRELESS_DISABLE_CMS_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.CMA_WIRELESS_ENABLE_CMS_NULL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.logException;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.offModeStateToString;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.CMS_SERVICE;

import android.os.IBinder;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.restart.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IOffModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This adapter is intended to simplify interaction with ConnectionManagerService in ISM. If on/off
 * request received while CMD manager still not set, this adapter will store current wireless state
 * and perform request to CMS once manager set. Also, it holds current wireless state and prevents
 * double on/off.
 */
public final class ConnectionManagerAdapter
        implements IConnectionManagerAdapter,
                IFwServiceRestartEventReceiver,
                IVehiclePowerServiceStateListener {

    private enum WirelessState {
        ON,
        OFF,
        BT_OFF,
        UNDEFINED
    }

    private enum OffModeState {
        DISABLED,
        ENABLED,
        UNDEFINED
    }

    private ConnectionManagementServiceManager mConnectionManagementServiceManager;
    private final IConnectionManagementServiceCallback mCallback =
            new IConnectionManagementServiceCallback.Stub() {
                @Override
                public void onFinish(int i) {
                    MLog.i(ISM_FUNCTION_ID, CMA_CONN_MGR_RES, i);
                }
            };
    private final IOffModeCallback mOffModeCallback =
            new IOffModeCallback.Stub() {
                @Override
                public void onFinish(OffModeResult offModeResult) {
                    try {
                        final String offModeState =
                                offModeStateToString(offModeResult.getOffModeState());
                        MLog.i(ISM_FUNCTION_ID, CMA_CONN_MGR_OFF_MODE_RES, offModeState);
                    } catch (Exception e) {
                        logException(CMA_CONN_MGR_OFF_MODE_RES_EXC, e);
                    }
                }
            };
    private WirelessState mWirelessState = WirelessState.UNDEFINED;
    private OffModeState mOffModeState = OffModeState.UNDEFINED;

    public synchronized void setConnectionManager(ConnectionManagementServiceManager cms) {
        MLog.i(ISM_FUNCTION_ID, CMA_CONN_SET_MANAGER, mWirelessState.toString());
        mConnectionManagementServiceManager =
                Objects.requireNonNull(cms, "CMS Manager instance is null");
        processCurrentState();
    }

    private void processCurrentState() {
        processCurrentOffMode();
        processCurrentWirelessState();
    }

    private void processCurrentWirelessState() {
        if (mWirelessState == WirelessState.ON) {
            on();
        } else if (mWirelessState == WirelessState.OFF) {
            off();
        } else if (mWirelessState == WirelessState.BT_OFF) {
            btOff();
        }
    }

    private void processCurrentOffMode() {
        if (mOffModeState == OffModeState.ENABLED) {
            enableOffMode();
        } else if (mOffModeState == OffModeState.DISABLED) {
            disableOffMode();
        }
    }

    @Override
    public synchronized void onAppStart() {
        MLog.i(ISM_FUNCTION_ID, CMA_APP_START, mWirelessState.toString());
        checkAndNotifyWirelessOn();
    }

    @Override
    public synchronized void onAppRestart() {
        MLog.i(ISM_FUNCTION_ID, CMA_APP_RESTART, mWirelessState.toString());
        checkAndNotifyWirelessOn();
    }

    @Override
    public void onAppStop() {}

    @Override
    public synchronized void onAppResume() {
        MLog.i(ISM_FUNCTION_ID, CMA_APP_RESUME, mWirelessState.toString());
        checkAndNotifyWirelessOn();
    }

    private void checkAndNotifyWirelessOn() {
        if (mConnectionManagementServiceManager == null) {
            MLog.i(ISM_FUNCTION_ID, CMA_CMS_IS_NULL);
            return;
        }
        if (mWirelessState == WirelessState.ON) {
            on();
        }
    }

    @Override
    public synchronized void onFwServiceRestarted(String serviceName, IBinder binder) {
        if (serviceName.equals(CMS_SERVICE)) {
            MLog.i(ISM_FUNCTION_ID, CMA_FW_SERVICE_RESTARTED, mWirelessState.toString());
            if (mConnectionManagementServiceManager != null) {
                processCurrentState();
            } else {
                MLog.i(ISM_FUNCTION_ID, CMA_CMS_IS_NULL);
            }
        }
    }

    @Override
    public synchronized void turnOnWireless() {
        if (mWirelessState == WirelessState.ON) {
            return;
        }
        mWirelessState = WirelessState.ON;
        MLog.i(ISM_FUNCTION_ID, CMA_CONN_STATE_CHANGED, mWirelessState.toString());
        if (mConnectionManagementServiceManager != null) {
            on();
        } else {
            MLog.i(ISM_FUNCTION_ID, CMA_CONN_RADIO_ON_CMS_NULL);
        }
    }

    @Override
    public synchronized void turnOffWireless() {
        if (mWirelessState == WirelessState.OFF) {
            return;
        }
        mWirelessState = WirelessState.OFF;
        MLog.i(ISM_FUNCTION_ID, CMA_CONN_STATE_CHANGED, mWirelessState.toString());
        if (mConnectionManagementServiceManager != null) {
            off();
        } else {
            MLog.i(ISM_FUNCTION_ID, CMA_CONN_RADIO_OFF_CMS_NULL);
        }
    }

    @Override
    public synchronized void turnOffBluetooth() {
        if (mWirelessState == WirelessState.BT_OFF) {
            return;
        }
        mWirelessState = WirelessState.BT_OFF;
        MLog.i(ISM_FUNCTION_ID, CMA_CONN_STATE_CHANGED, mWirelessState.toString());
        if (mConnectionManagementServiceManager != null) {
            btOff();
        } else {
            MLog.i(ISM_FUNCTION_ID, CMA_CONN_BT_OFF_CMS_NULL);
        }
    }

    @Override
    public synchronized void forceWirelessDisable() {
        mOffModeState = OffModeState.ENABLED;
        MLog.i(ISM_FUNCTION_ID, CMA_CONN_MGR_FORCE_WIRELESS_DISABLE);
        if (mConnectionManagementServiceManager != null) {
            enableOffMode();
        } else {
            MLog.i(ISM_FUNCTION_ID, CMA_WIRELESS_DISABLE_CMS_NULL);
        }
    }

    @Override
    public synchronized void forceWirelessEnable() {
        mOffModeState = OffModeState.DISABLED;
        MLog.i(ISM_FUNCTION_ID, CMA_CONN_MGR_FORCE_WIRELESS_ENABLE);
        if (mConnectionManagementServiceManager != null) {
            disableOffMode();
        } else {
            MLog.i(ISM_FUNCTION_ID, CMA_WIRELESS_ENABLE_CMS_NULL);
        }
    }

    private OffModeResult getOffMode() {
        MLog.i(ISM_FUNCTION_ID, CMA_CONN_MGR_GET_OFF_MODE);
        OffModeResult result = null;

        try {
            result = mConnectionManagementServiceManager.getOffMode();
            final String offModeState = offModeStateToString(result.getOffModeState());
            MLog.i(ISM_FUNCTION_ID, CMA_CONN_MGR_OFF_MODE_STATE, offModeState);
        } catch (Exception e) {
            logException(CMA_CONN_MGR_OFF_MODE_RES_EXC, e);
        }

        return result;
    }

    private void on() {
        MLog.i(ISM_FUNCTION_ID, CMA_CONN_MGR_RADIO_ON);
        mConnectionManagementServiceManager.turnOnWireless(mCallback);
    }

    private void off() {
        MLog.i(ISM_FUNCTION_ID, CMA_CONN_MGR_RADIO_OFF);
        mConnectionManagementServiceManager.turnOffWireless(mCallback);
    }

    private void btOff() {
        MLog.i(ISM_FUNCTION_ID, CMA_CONN_MGR_BT_OFF);
        mConnectionManagementServiceManager.turnOffBluetooth(mCallback);
    }

    private void enableOffMode() {
        final OffModeResult offModeResult = getOffMode();
        if (offModeResult != null) {
            if (offModeResult.getOffModeState() != OffModeResult.OFF_MODE_ENABLED) {
                MLog.i(ISM_FUNCTION_ID, CMA_CONN_MGR_ENABLE_OFF_MODE);
                mConnectionManagementServiceManager.forceWirelessDisable(mOffModeCallback);
            } else {
                MLog.i(ISM_FUNCTION_ID, CMA_OFF_MODE_ALREADY_ENABLED);
            }
        }
    }

    private void disableOffMode() {
        final OffModeResult offModeResult = getOffMode();
        if (offModeResult != null) {
            if (offModeResult.getOffModeState() != OffModeResult.OFF_MODE_DISABLED) {
                MLog.i(ISM_FUNCTION_ID, CMA_CONN_MGR_DISABLE_OFF_MODE);
                mConnectionManagementServiceManager.forceWirelessEnable(mOffModeCallback);
            } else {
                MLog.i(ISM_FUNCTION_ID, CMA_OFF_MODE_ALREADY_DISABLED);
            }
        }
    }
}
