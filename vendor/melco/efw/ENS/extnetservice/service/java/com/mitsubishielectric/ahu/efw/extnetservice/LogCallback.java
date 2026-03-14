/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;

public class LogCallback extends IResultCallback.Stub {

    private final String mPrefix;
    private static final Logger mLogger =
            new Logger(LogCallback.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);

    public LogCallback(String prefix) {
        mPrefix = prefix;
    }

    @Override
    public void onFinish(int code, String message) {
        mLogger.d(
                "onFinish: "
                        + mPrefix
                        + ", msg:"
                        + message
                        + ", rc: "
                        + ResultCode.getStringRepresentationFor(code));
    }
}
