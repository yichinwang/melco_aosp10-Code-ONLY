package com.mitsubishielectric.ahu.efw.cms.mocks;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;

public class CmsCallback implements IConnectionManagementServiceCallback {
    private int result;

    @Override
    public void onFinish(int i) throws RemoteException {
        result = i;
    }

    public int getResult() {
        return result;
    }

    @Override
    public IBinder asBinder() {
        return null;
    }
}
