/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.common.wireless;

import android.support.annotation.NonNull;
import java.util.Objects;

public class SwitchRequest {
    private final boolean mEnable;
    private final ISwitchCallback mCallback;
    private boolean mPreformed;

    SwitchRequest(@NonNull ISwitchCallback callback, boolean enable) {
        Objects.requireNonNull(callback);
        mEnable = enable;
        mCallback = callback;
        mPreformed = false;
    }

    public boolean isEnable() {
        return mEnable;
    }

    @NonNull
    public ISwitchCallback getCallback() {
        return mCallback;
    }

    public boolean isPerformed() {
        return mPreformed;
    }

    public void performed() {
        mPreformed = true;
    }

    @Override
    @NonNull
    public String toString() {
        return "SwitchRequest{" + "mEnable=" + mEnable + ", mPreformed=" + mPreformed + '}';
    }
}
