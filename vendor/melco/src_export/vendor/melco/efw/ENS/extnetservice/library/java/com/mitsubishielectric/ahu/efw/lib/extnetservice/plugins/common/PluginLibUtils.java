/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.common;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.plugins.TransactCommand;

class PluginLibUtils {

    private static final Logger LOG =
            new Logger(PluginLibUtils.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);

    private PluginLibUtils() {}

    static int executeTransactCommand(TransactCommand command, IResultCallback callback) {
        int execResult = command.execute(ExtNetworkControllerManager.getInstance());
        if (callback != null) {
            try {
                callback.onFinish(
                        execResult,
                        "Registering finished with "
                                + ResultCode.getStringRepresentationFor(execResult));
            } catch (RemoteException e) {
                LOG.e("Exception occurred during onFinish notification", e);
            }
        }
        return execResult;
    }
}
