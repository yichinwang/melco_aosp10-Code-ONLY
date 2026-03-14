/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PBL_DEC_BT_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PBL_DEC_BT_OFF_PBL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PBL_DEC_PBL_STATE_ACTIVATED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PBL_DEC_WIRELESS_OFF;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PBL_DEC_WIRELESS_OFF_PBL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PBL_DEC_WIRELESS_ON;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PBL_DEC_WIRELESS_ON_PBL;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.IConnectionManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This decorator is intended to handle VcpuActivation type changes and disable wireless
 * communication and block any attempts to change wireless state during PBL state.
 */
public final class PblDecorator implements IConnectionManagerAdapter, IVcpuActivationTypeListener {
    private final IConnectionManagerAdapter mConnectionManagerAdapter;
    private boolean mIsPbl = false;

    public PblDecorator(IConnectionManagerAdapter connectionManagerAdapter) {
        mConnectionManagerAdapter =
                Objects.requireNonNull(
                        connectionManagerAdapter, "ConnectionManagerAdapter instance is null");
    }

    @Override
    public void turnOnWireless() {
        if (!mIsPbl) {
            MLog.i(ISM_FUNCTION_ID, PBL_DEC_WIRELESS_ON);
            mConnectionManagerAdapter.turnOnWireless();
        } else {
            MLog.i(ISM_FUNCTION_ID, PBL_DEC_WIRELESS_ON_PBL);
        }
    }

    @Override
    public void turnOffWireless() {
        if (!mIsPbl) {
            MLog.i(ISM_FUNCTION_ID, PBL_DEC_WIRELESS_OFF);
            mConnectionManagerAdapter.turnOffWireless();
        } else {
            MLog.i(ISM_FUNCTION_ID, PBL_DEC_WIRELESS_OFF_PBL);
        }
    }

    @Override
    public void turnOffBluetooth() {
        if (!mIsPbl) {
            MLog.i(ISM_FUNCTION_ID, PBL_DEC_BT_OFF);
            mConnectionManagerAdapter.turnOffBluetooth();
        } else {
            MLog.i(ISM_FUNCTION_ID, PBL_DEC_BT_OFF_PBL);
        }
    }

    @Override
    public synchronized void onVcpuActivationTypeChanged(EVcpuActivationType vcpuActivationType) {
        if (vcpuActivationType == EVcpuActivationType.PBL) {
            MLog.i(ISM_FUNCTION_ID, PBL_DEC_PBL_STATE_ACTIVATED);
            mIsPbl = true;
            mConnectionManagerAdapter.turnOffWireless();
        }
    }

    @Override
    public synchronized void forceWirelessDisable() {
        mConnectionManagerAdapter.forceWirelessDisable();
    }

    @Override
    public synchronized void forceWirelessEnable() {
        mConnectionManagerAdapter.forceWirelessEnable();
    }
}
