/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.mocks;

import android.bluetooth.BluetoothDevice;
import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;

public class MockIDeviceManager extends Binder implements IDeviceManagerService {

    private String mName;
    private String mMac;
    private String mLinkKey;
    private int mLinkKeyType;

    @Override
    public boolean acceptPairingRequest(BluetoothDevice btDevice) throws RemoteException {
        return false;
    }

    @Override
    public boolean setBluetoothOobInfo(String name, String mac, String linkKey, int linkKeyType) {
        boolean result = false;
        if (name != null && mac != null && linkKey != null && linkKeyType != 0) {
            this.mName = name;
            this.mMac = mac;
            this.mLinkKey = linkKey;
            this.mLinkKeyType = linkKeyType;
            result = true;
        }
        return result;
    }

    public String getName() {
        return mName;
    }

    public String getMac() {
        return mMac;
    }

    public String getLinkKey() {
        return mLinkKey;
    }

    public int getLinkKeyType() {
        return mLinkKeyType;
    }
}
