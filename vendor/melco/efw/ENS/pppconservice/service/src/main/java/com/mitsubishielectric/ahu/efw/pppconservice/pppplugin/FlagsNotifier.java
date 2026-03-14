/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice.pppplugin;

import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants.Ppp.ModemFlag;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import java.util.List;

final class FlagsNotifier implements Runnable {

    private final ExtNetworkControllerManager mController =
            ExtNetworkControllerManager.getInstance();
    private final ParcelUuid mUuid;
    private final String mFlag;
    private final String mFlagsStr;

    FlagsNotifier(ParcelUuid uuid, String flag, String flagsStr) {
        mUuid = uuid;
        mFlag = flag;
        mFlagsStr = flagsStr;
    }

    @Override
    public void run() {
        final int defaultFlagsValue = -1;
        int numericFlags = Utils.getIntFromStr(mFlagsStr, defaultFlagsValue);
        if (numericFlags != defaultFlagsValue) {
            List<ModemFlag> flags = ModemFlag.fromSyncFlagString(mFlag);
            for (ModemFlag modemFlag : flags) {
                boolean flagStatus = (numericFlags & modemFlag.getMask()) != 0;
                mController.setFlagWithoutRequest(mUuid, modemFlag.getSyncFlag(), flagStatus);
            }
        }
    }
}
