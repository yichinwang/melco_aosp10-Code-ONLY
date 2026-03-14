package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import android.net.wifi.WifiManager;

import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

public class REF_6738_SetupVendorIePropertyTest extends BaseOnAppStartIntegrationTest {

    @Override
    protected void setUp() {
        super.setUp();
    }

    public void testVendorIeSetDuringWifiApStart() {
        getCmsContext().getLocalService(IDeviceInfoManager.class).
                createDevice().setCapability(DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY);
        getCmsContext().setSystemProperty("persist.vendor.ap_allowed", "true");

        getCmsContext().getSharedPreferences().edit()
                .putString(CmsUtils.WIFI_PRESHARED_KEY, "f6f7961d-7e22-42ef-91e5-5641de250142")
                .apply();

        String sizeBefore = getCmsContext().getSystemProperty("vendor.cms.vendor_elements.size");
        assertNull(sizeBefore);
        String propBefore = getCmsContext().getSystemProperty("vendor.cms.vendor_elements.0");
        assertNull(propBefore);

        int result = getCmsBinder().setupWifiApWithMode(Constants.WIFI_5HGZ_BAND, CAP_WIFI_CARPLAY);
        assertEquals(Constants.SUCCESS_STATUS, result);

        int state = getWifiManagerRepr().getWifiApState();
        assertEquals(WifiManager.WIFI_AP_STATE_ENABLED, state);

        String size = getCmsContext().getSystemProperty("vendor.cms.vendor_elements.size");
        assertEquals("1", size);
        String prop = getCmsContext().getSystemProperty("vendor.cms.vendor_elements.0");
        assertEquals("dd0800a0400000020023", prop);
    }
}
