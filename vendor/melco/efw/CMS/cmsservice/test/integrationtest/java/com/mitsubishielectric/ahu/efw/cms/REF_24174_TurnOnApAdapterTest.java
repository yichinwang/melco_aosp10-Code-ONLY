/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.IGNORE_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_START_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.PERSIST_VENDOR_AP_ALLOWED;

import static org.mockito.Mockito.mock;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.TestOffModeCallback;
import com.mitsubishielectric.ahu.efw.cms.representation.melco.VpsManagerRepr;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;

public class REF_24174_TurnOnApAdapterTest extends BaseOnAppStartIntegrationTest {

    private IConnectionManagementService mCms;

    @Override
    protected void setUp() {
        super.setUp();
        mCms = getCmsContext().getLocalService(IConnectionManagementService.class);
    }

    public void testTurnOnAllowedConfig() throws RemoteException {
        getCmsContext().setWirelessConfig(CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY,
                ALLOWED_VALUE + "," + IGNORE_VALUE);

        mCms.turnOnWireless(mock(IConnectionManagementServiceCallback.class));
        String propValue = getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);
        assertTrue(Boolean.parseBoolean(propValue));
    }

    public void testTurnOnDeniedConfig() throws RemoteException {
        getCmsContext().setWirelessConfig(CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY,
                DENIED_VALUE + "," + IGNORE_VALUE);

        mCms.turnOnWireless(mock(IConnectionManagementServiceCallback.class));
        String propValue = getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);
        assertFalse(Boolean.parseBoolean(propValue));
    }

    public void testApConfigAllowedOnAppStart() {
        VpsManagerRepr vps = getVpsManager();

        getCmsContext().setWirelessConfig(CMS_WIRELESS_START_MODE_WIFI_AP_KEY,
                ALLOWED_VALUE + "," + IGNORE_VALUE);

        IVehiclePowerServiceListener listener = vps.getRegisteredService(Const.CMS_SERVICE);
        try {
            listener.onAppStart();
        } catch (RemoteException e) {
            fail("Unexpected RemoteException");
        }

        String propValue = getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);
        assertTrue(Boolean.parseBoolean(propValue));
    }

    public void testTurnOnAllowedConfigInOffMode() throws RemoteException {
        mCms.forceWirelessDisable(new TestOffModeCallback());

        mCms.turnOnWireless(mock(IConnectionManagementServiceCallback.class));
        String propValue = getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);
        assertFalse(Boolean.parseBoolean(propValue));
    }

}
