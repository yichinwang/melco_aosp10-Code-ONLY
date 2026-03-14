package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;

public class REF_7378_RsnPropertyTest extends BaseOnAppStartIntegrationTest {

    public void testRsnPropertyIsSet() throws RemoteException {
        IConnectionManagementService cms  =
                getCmsContext().getLocalService(IConnectionManagementService.class);
        getCmsBinder().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);

        getCmsContext().setWirelessConfig(
                WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY,
                WirelessModeConfig.DENIED_VALUE + "," + WirelessModeConfig.DISABLED_VALUE);

        cms.turnOnWireless(new IConnectionManagementServiceCallback.Stub() {
            @Override
            public void onFinish(int i) {}
        });

        String rsn = getCmsContext().getSystemProperty("vendor.cms.vendor_elements.rsn");
        assertEquals("30180100000fac040100000fac040200000fac02000fac088c00", rsn);
    }

    public void testRsnPropertyClean() throws RemoteException {
        IConnectionManagementService cms  =
                getCmsContext().getLocalService(IConnectionManagementService.class);

        cms.turnOffWireless(new IConnectionManagementServiceCallback.Stub() {
            @Override
            public void onFinish(int i) {}
        });

        String rsn = getCmsContext().getSystemProperty("vendor.cms.vendor_elements.rsn");
        assertNull(rsn);
    }
}
