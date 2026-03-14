/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.fcahardkeylib;

import com.mitsubishielectric.ahu.appservice.fcahardkeyserviceinterface.IFcaHardKeyService;
import com.fca.uconnect.managers.IHardKeyManager;

public final class HardKeyManager implements IHardKeyManager {

    public final static long TIME_INVALID = -1;

    private final String mVersion = "PowerModeManager v0.1";

    private final IFcaHardKeyService mService;

    public HardKeyManager(IFcaHardKeyService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return mVersion;
    }

    @Override
    public boolean unregisterScrollKnobChange(int KeyCode, FCAIScrollKnobCallback callBack) {
        return true;
    }

    @Override
    public boolean registerKeyChange(int KeyCode, FCAIHardKeyCallback callBack) {
        return true;
    }

    @Override
    public boolean unregisterKeyChange(int KeyCode, FCAIHardKeyCallback callBack) {
        return true;
    }

    @Override
    public boolean registerScrollKnobChange(int KeyCode, FCAIScrollKnobCallback callBack) {
        return true;
    }

}
