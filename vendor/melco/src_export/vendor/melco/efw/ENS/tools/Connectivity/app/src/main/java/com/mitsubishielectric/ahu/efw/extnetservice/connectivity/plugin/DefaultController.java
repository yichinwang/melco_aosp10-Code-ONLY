package com.mitsubishielectric.ahu.efw.extnetservice.connectivity.plugin;

import android.os.ParcelUuid;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.extnetservice.connectivity.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkControllerManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;

public class DefaultController extends IEntityController.Stub {
    private static final String TAG = Utils.getTag(DefaultPlugin.class.getSimpleName());
    private final Logger mLog = new Logger(TAG);
    private final ExtNetworkControllerManager mController;
    private int requestSetAvailableCounter = 0;
    private int requestSetExtraDataCounter = 0;
    private int requestSetFlagCounter = 0;
    private int requestRemoveCounter = 0;

    public DefaultController(@NonNull ExtNetworkControllerManager controller) {
        mController = controller;
    }

    @Override
    public boolean requestSetAvailable(ParcelUuid id, boolean available) throws RemoteException {
        mLog.d("requestSetAvailable(" + id + ", " + available + ")");
        requestSetAvailableCounter++;

        return true;
    }

    @Override
    public boolean requestSetExtraData(ParcelUuid id, String key, String value)
            throws RemoteException {
        mLog.d("requestSetExtraData(" + id + ", " + key + ", " + value + ")");
        requestSetExtraDataCounter++;

        return true;
    }

    @Override
    public boolean requestSetFlag(ParcelUuid id, String flag, boolean addNotRemove)
            throws RemoteException {
        mLog.d("requestSetFlag(" + id + ", " + flag + ", " + addNotRemove + ")");
        requestSetFlagCounter++;

        return true;
    }

    @Override
    public boolean requestRemove(ParcelUuid id) throws RemoteException {
        mLog.d("requestRemove(" + id + ")");
        requestRemoveCounter++;

        return true;
    }

    public int getRequestSetAvailableCounter() {
        return requestSetAvailableCounter;
    }

    public int getRequestSetExtraDataCounter() {
        return requestSetExtraDataCounter;
    }

    public int getRequestSetFlagCounter() {
        return requestSetFlagCounter;
    }

    public int getRequestRemoveCounter() {
        return requestRemoveCounter;
    }
}
