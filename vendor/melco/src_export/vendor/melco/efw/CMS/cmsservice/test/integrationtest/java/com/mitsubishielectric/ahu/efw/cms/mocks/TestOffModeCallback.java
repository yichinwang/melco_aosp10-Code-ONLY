/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.mocks;

import android.os.IBinder;
import android.support.annotation.Nullable;

import com.mitsubishielectric.ahu.efw.lib.cms.IOffModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;

public class TestOffModeCallback implements IOffModeCallback {

    private OffModeResult mOffModeResult = null;

    @Override
    public void onFinish(OffModeResult offModeResult) {
        mOffModeResult = offModeResult;
    }

    @Nullable
    public OffModeResult getResult() {
        return mOffModeResult;
    }

    @Override
    public IBinder asBinder() {
        return null;
    }
}