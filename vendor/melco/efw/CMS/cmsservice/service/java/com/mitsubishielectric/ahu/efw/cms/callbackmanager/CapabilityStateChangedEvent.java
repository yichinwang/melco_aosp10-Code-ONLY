/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.callbackmanager;

import android.support.annotation.NonNull;
import java.util.Objects;

public class CapabilityStateChangedEvent {
    private final int mDevId;
    private final String mKey;
    private final int mOld;
    private final int mState;

    public CapabilityStateChangedEvent(int devId, @NonNull String key, int old, int state) {
        mDevId = devId;
        mKey = Objects.requireNonNull(key);
        mOld = old;
        mState = state;
    }

    public int getDevId() {
        return mDevId;
    }

    public String getKey() {
        return mKey;
    }

    public int getOld() {
        return mOld;
    }

    public int getState() {
        return mState;
    }

    public String toString() {
        return "id:" + mDevId + "cap:" + mKey + "old:" + mOld + "new:" + mState;
    }
}
