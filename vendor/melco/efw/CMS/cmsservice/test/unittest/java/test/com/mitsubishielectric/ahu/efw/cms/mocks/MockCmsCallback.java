package com.mitsubishielectric.ahu.efw.cms.mocks;

import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.LogCMS;

public class MockCmsCallback extends IConnectionManagementServiceCallback.Stub {

    private final LogCMS mLog;
    private int mResult = -1;

    public MockCmsCallback() {
        this(null);
    }

    public MockCmsCallback(LogCMS log) {
        mLog = log;
    }

    @Override
    public final void onFinish(int i) {
        if (mLog != null) {
            mLog.d("MockCmsCallback with mResult: " + i);
        }
        finish(i);
        mResult = i;
    }

    public int getResult() {
        return mResult;
    }

    public void finish(int i) {

    }

    @Override
    public String toString() {
        return "Mock CMS callback";
    }
}