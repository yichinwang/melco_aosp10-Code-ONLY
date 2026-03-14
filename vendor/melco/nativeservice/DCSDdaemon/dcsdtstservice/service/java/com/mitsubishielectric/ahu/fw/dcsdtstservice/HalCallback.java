package com.mitsubishielectric.ahu.fw.dcsdtstservice;

import com.mitsubishielectric.ahu.dcsdinterface.V1_0.IDCSDCallback;
import android.util.Log;

public class HalCallback extends IDCSDCallback.Stub {
    private static final String LOG_TAG = DcsdTestService.class.getSimpleName();
    public HalCallback() {Log.i(LOG_TAG,"HalCallback()");}

    @Override
    public void notifyKnobControl(byte volumeValue_,byte volumeDirection_,byte tuneValue_,
            byte tuneDirection_) {
        Log.i(LOG_TAG, "notifyKnobControl(vol=" + volumeValue_
                + ", voldir=" + volumeDirection_
                + ", tune=" + tuneValue_
                +", tunedir=" + tuneDirection_ + ")");
    }

    @Override
    public void notifyDcsdType(byte dcsdType) {
        Log.i(LOG_TAG, "notifyDcsdType(type=" + dcsdType + ")");
    }

    @Override
    public void notifyLinkStatus(boolean status) {
        Log.i(LOG_TAG, "notifyLinkStatus(status=" + status + ")");
    }
}
