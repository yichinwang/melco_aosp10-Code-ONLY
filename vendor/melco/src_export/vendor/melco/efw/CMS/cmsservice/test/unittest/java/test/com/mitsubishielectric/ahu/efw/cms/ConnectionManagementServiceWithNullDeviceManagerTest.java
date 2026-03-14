package com.mitsubishielectric.ahu.efw.cms;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.MockIDeviceManager;

public class ConnectionManagementServiceWithNullDeviceManagerTest extends BaseLogCompareTest {

    public void testSetBluetoothOobInfo() {
        try {
            getService().setBluetoothOobInfo("name", "lilnk", "11:22:33:44:55", 1);
        } catch (RemoteException e) {
            fail("Exception is not expected: " + e.getMessage());
        }
    }

    @Override
    protected void registerDeviceManager(MockIDeviceManager deviceManager) {
        // do not register device manager
    }
}
