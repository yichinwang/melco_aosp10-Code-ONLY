/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.callbackmanager;

import android.support.annotation.NonNull;
import java.util.Objects;

public class CapabilityChangedEvent {
    private final int mDevId;
    private final String mKey;
    private final boolean mAdded;

    public CapabilityChangedEvent(int devId, @NonNull String key, boolean added) {
        mDevId = devId;
        mKey = Objects.requireNonNull(key);
        mAdded = added;
    }

    public int getDevId() {
        return mDevId;
    }

    public String getKey() {
        return mKey;
    }

    public boolean isAdded() {
        return mAdded;
    }

    public String toString() {
        return "id:" + mDevId + "cap:" + mKey + "ad:" + mAdded;
    }
}
