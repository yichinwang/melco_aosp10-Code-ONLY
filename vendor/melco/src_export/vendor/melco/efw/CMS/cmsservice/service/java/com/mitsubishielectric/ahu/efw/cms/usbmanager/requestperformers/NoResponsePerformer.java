/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse;

public class NoResponsePerformer implements IRequestPerformer {
    @NonNull
    @Override
    public Result perform(int portNum) {
        return new Result(UsbModeResponse.DEPRECATED);
    }
}
