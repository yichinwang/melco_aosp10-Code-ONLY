package com.mitsubishielectric.ahu.fw.dcsdtstservice;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.dcsdinterface.V1_0.IDCSDNotifyer;
import com.mitsubishielectric.ahu.dcsdinterface.V1_0.IDCSDCallback;

public class HalCaller {
    private IDCSDNotifyer mDcsdHal;
    private final IDCSDCallback mCallback;
    private static final String LOG_TAG = HalCaller.class.getSimpleName();

    public HalCaller() {
        try {
            mDcsdHal = IDCSDNotifyer.getService();
            Log.i(LOG_TAG, "getService() " + mDcsdHal);
        } catch (RemoteException ex) {
            Log.e(LOG_TAG, "getService()", ex);
        }
        mCallback = new HalCallback();
    }

    public void registerCallback() {
        try {
            mDcsdHal.registerListener(mCallback);
            Log.i(LOG_TAG, "registerCallback() " + mCallback);
        } catch (RemoteException ex) {
            Log.e(LOG_TAG, "registerListener()", ex);
        }
    }

    public void unregisterCallback() {
        try {
            mDcsdHal.unregisterListener(mCallback);
            Log.i(LOG_TAG, "unregisterCallback() " + mCallback);
        } catch (RemoteException ex) {
            Log.e(LOG_TAG, "unregisterListener()", ex);
        }
    }

    public boolean getLinkStatus() {
        boolean status = false;
        try {
            status = mDcsdHal.getLinkStatus();
            Log.i(LOG_TAG, "DCSD link status: " + status);
        } catch (RemoteException ex) {
            Log.e(LOG_TAG, "getLinkStatus()", ex);
        }
        return status;
    }

    public byte getDcsdType() {
        byte type = 0;
        try {
            type = mDcsdHal.getDcsdType();
            Log.i(LOG_TAG, "DCSD type: " + type);
        } catch (RemoteException ex) {
            Log.e(LOG_TAG, "getDcsdType()", ex);
        }
        return type;
    }
}
