/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice.environment;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import com.mitsubishielectric.ahu.efw.pppconservice.pppplugin.PppActionWrapper;

public class MockActionWrapper extends PppActionWrapper {

    private PppConnectionCommand mConnectionCommand;

    @Override
    public boolean doAction(ParcelUuid uuid, boolean available, PppConnectionCommand config) {
        mConnectionCommand = config;
        return true;
    }

    public PppConnectionCommand getConnectionCommand() {
        return mConnectionCommand;
    }
}
