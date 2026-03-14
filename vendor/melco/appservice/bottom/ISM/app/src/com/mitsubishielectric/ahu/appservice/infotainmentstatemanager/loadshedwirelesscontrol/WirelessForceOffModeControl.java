/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loadshedwirelesscontrol;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.IConnectionManagerAdapter;
import java.util.Objects;

/**
 * This class is responsible for Wireless 'Off mode' enabling/disabling depending on LoadShed state
 * change
 */
public final class WirelessForceOffModeControl implements ILoadShedWirelessControl {
    private final IConnectionManagerAdapter mConnectionManagerAdapter;

    public WirelessForceOffModeControl(IConnectionManagerAdapter connectionManagerAdapter) {
        mConnectionManagerAdapter =
                Objects.requireNonNull(
                        connectionManagerAdapter,
                        "ISM. WirelessForceOffModeControl. ConnectionManagerAdapter instance is null");
    }

    @Override
    public void onLoadShedStateChanged(boolean loadShedState) {
        if (loadShedState) {
            mConnectionManagerAdapter.forceWirelessDisable();
        } else {
            mConnectionManagerAdapter.forceWirelessEnable();
        }
    }
}
