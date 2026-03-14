/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import android.support.annotation.NonNull;

public interface IRequestPerformer {
    @NonNull
    Result perform(int portNum);
}
