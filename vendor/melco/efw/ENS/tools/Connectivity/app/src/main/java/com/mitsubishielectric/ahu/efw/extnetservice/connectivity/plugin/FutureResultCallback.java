package com.mitsubishielectric.ahu.efw.extnetservice.connectivity.plugin;

import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.FutureTask;

public class FutureResultCallback extends IResultCallback.Stub {
    private FutureTask<Void> mTask;
    private int result;
    private Instant mStartTime;
    private Instant mEndTime;

    public FutureResultCallback() {
        reset();
    }

    @Override
    public void onFinish(int i, String s) {
        result = i;
        mEndTime = Instant.now();
        mTask.run();
    }

    public int get() {
        try {
            mTask.get();
        } catch (Exception e) {
            result = ResultCode.RC_ERROR.getCode();
        }
        return result;
    }

    public void reset() {
        mTask = new FutureTask<>(() -> null);
        mStartTime = Instant.now();
    }

    public long getExecutionTime() {
        return Duration.between(mStartTime, mEndTime).toMillis();
    }
}
