package com.mitsubishielectric.ahu.efw.cms;

import android.os.IBinder;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;

public interface LocalCmsCallback extends IConnectionManagementServiceCallback {

    @Override
    void onFinish(int i);

    @Override
    @Nullable
    default IBinder asBinder() {
        return null;
    }
}
