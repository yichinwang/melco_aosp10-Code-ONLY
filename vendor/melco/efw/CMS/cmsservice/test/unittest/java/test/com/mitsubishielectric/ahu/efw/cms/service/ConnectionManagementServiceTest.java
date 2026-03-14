package com.mitsubishielectric.ahu.efw.cms.service;

import android.net.wifi.WifiManager;

import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContext;

import junit.framework.TestCase;

public class ConnectionManagementServiceTest extends TestCase {

    public void testUnknownLocalService() {
        ConnectionManagementService context = new CmsContext();
        try {
            context.getLocalService(WifiManager.class);
            fail("Should be failed but ok");
        } catch (RuntimeException e) {

        }
    }
}
