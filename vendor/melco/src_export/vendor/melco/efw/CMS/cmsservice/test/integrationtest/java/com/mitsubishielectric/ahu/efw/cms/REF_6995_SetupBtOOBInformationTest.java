/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.MockIDeviceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;

public class REF_6995_SetupBtOOBInformationTest extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl mCms;
    private MockIDeviceManager mBinder;

    @Override
    protected void setUp() {
        super.setUp();
        mCms = getCmsBinder();
        mBinder = (MockIDeviceManager) getIDeviceManagerService();
    }

    public void testSetBtOobInfo() throws RemoteException {
        DefaultBtOobInfo btOobInfo = new DefaultBtOobInfo("name", "C4:98:80:8D:B5:9A", "lilnk", 1);
        mCms.registerService(Constants.InteractionServiceIdentificator.DEVICE_MANAGER, mBinder);

        assertTrue(mCms.setBluetoothOobInfo(btOobInfo.mName, btOobInfo.mLinkKey, btOobInfo.mMac,
                btOobInfo.mLinkKeyType));

        assertEquals(btOobInfo.mName, mBinder.getName());
        assertEquals(btOobInfo.mMac, mBinder.getMac());
        assertEquals(btOobInfo.mLinkKey, mBinder.getLinkKey());
        assertEquals(btOobInfo.mLinkKeyType, mBinder.getLinkKeyType());
    }

    public void testSetBtOobInfoNonDeviceManager() throws RemoteException {
        DefaultBtOobInfo btOobInfo = new DefaultBtOobInfo("name", "C4:98:80:8D:B5:9A", "lilnk", 1);

        assertFalse(mCms.setBluetoothOobInfo(btOobInfo.mName, btOobInfo.mLinkKey, btOobInfo.mMac,
                btOobInfo.mLinkKeyType));

        assertNull(mBinder.getName());
        assertNull(mBinder.getMac());
        assertNull(mBinder.getLinkKey());
        assertEquals(0, mBinder.getLinkKeyType());
    }

    public void testSetBtOobInfoNullData() throws RemoteException {
        DefaultBtOobInfo btOobInfo = new DefaultBtOobInfo(null, null, null, 0);
        mCms.registerService(Constants.InteractionServiceIdentificator.DEVICE_MANAGER, mBinder);

        assertFalse(mCms.setBluetoothOobInfo(btOobInfo.mName, btOobInfo.mLinkKey, btOobInfo.mMac,
                btOobInfo.mLinkKeyType));

        assertNull(mBinder.getName());
        assertNull(mBinder.getMac());
        assertNull(mBinder.getLinkKey());
        assertEquals(btOobInfo.mLinkKeyType, mBinder.getLinkKeyType());
    }

    public void testSetBtOobInfoNullName() throws RemoteException {
        DefaultBtOobInfo btOobInfo = new DefaultBtOobInfo(null, "C4:98:80:8D:B5:9A", "lilnk", 1);
        mCms.registerService(Constants.InteractionServiceIdentificator.DEVICE_MANAGER, mBinder);

        assertFalse(mCms.setBluetoothOobInfo(btOobInfo.mName, btOobInfo.mLinkKey, btOobInfo.mMac,
                btOobInfo.mLinkKeyType));

        assertNull(mBinder.getName());
        assertNull(mBinder.getMac());
        assertNull(mBinder.getLinkKey());
        assertEquals(0, mBinder.getLinkKeyType());
    }

    public void testSetBtOobInfoNullMac() throws RemoteException {
        DefaultBtOobInfo btOobInfo = new DefaultBtOobInfo("name", null, "lilnk", 1);
        mCms.registerService(Constants.InteractionServiceIdentificator.DEVICE_MANAGER, mBinder);

        assertFalse(mCms.setBluetoothOobInfo(btOobInfo.mName, btOobInfo.mLinkKey, btOobInfo.mMac,
                btOobInfo.mLinkKeyType));

        assertNull(mBinder.getName());
        assertNull(mBinder.getMac());
        assertNull(mBinder.getLinkKey());
        assertEquals(0, mBinder.getLinkKeyType());
    }

    public void testSetBtOobInfoNullLinkKey() throws RemoteException {
        DefaultBtOobInfo btOobInfo = new DefaultBtOobInfo("name", "C4:98:80:8D:B5:9A", null, 1);
        mCms.registerService(Constants.InteractionServiceIdentificator.DEVICE_MANAGER, mBinder);

        assertFalse(mCms.setBluetoothOobInfo(btOobInfo.mName, btOobInfo.mLinkKey, btOobInfo.mMac,
                btOobInfo.mLinkKeyType));

        assertNull(mBinder.getName());
        assertNull(mBinder.getMac());
        assertNull(mBinder.getLinkKey());
        assertEquals(0, mBinder.getLinkKeyType());
    }

    public void testSetBtOobInfoZeroLinkKeyType() throws RemoteException {
        DefaultBtOobInfo btOobInfo = new DefaultBtOobInfo("name", "C4:98:80:8D:B5:9A", "lilnk", 0);
        mCms.registerService(Constants.InteractionServiceIdentificator.DEVICE_MANAGER, mBinder);

        assertFalse(mCms.setBluetoothOobInfo(btOobInfo.mName, btOobInfo.mLinkKey, btOobInfo.mMac,
                btOobInfo.mLinkKeyType));

        assertNull(mBinder.getName());
        assertNull(mBinder.getMac());
        assertNull(mBinder.getLinkKey());
        assertEquals(0, mBinder.getLinkKeyType());
    }

    private static class DefaultBtOobInfo {
        private final String mName;
        private final String mMac;
        private final String mLinkKey;
        private final int mLinkKeyType;

        public DefaultBtOobInfo(String name, String mac, String linkKey, int linkKeyType) {
            this.mName = name;
            this.mMac = mac;
            this.mLinkKey = linkKey;
            this.mLinkKeyType = linkKeyType;
        }
    }
}
