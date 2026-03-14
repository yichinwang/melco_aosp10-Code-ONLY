/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.appservice.tbm.ipccontrol.IIpcManagerAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFCS_SETWIFIONOFF;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFCS_SETWIFIONOFF_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.logException;

/**
 * Implementation of setWifiOnOff sender for AtlHi architecture
 */
public final class AtlHiWiFiCommandSender implements IWiFiCommandSender {
    private final IIpcManagerAdapter mIpcManagerAdapter;

    public AtlHiWiFiCommandSender(IIpcManagerAdapter ipcManagerAdapter) {
        mIpcManagerAdapter = Objects.requireNonNull(ipcManagerAdapter,
                                                    "IIpcManagerAdapter can't be null");
    }

    @Override
    public boolean setWifiOnOff(boolean on) {
        MLog.i(TBM_FUNCTION_ID, WFCS_SETWIFIONOFF,
               "AtlHiWiFiCommandSender: Invoke setWifiOnOff to " + on);
        boolean result = false;

        try {
            mIpcManagerAdapter.notifyWiFiOnOff(on);
            result = true;
        } catch (Exception e) {
            logException(WFCS_SETWIFIONOFF_EXCEPTION, e);
        }

        return result;
    }
}
