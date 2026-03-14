package com.mitsubishielectric.ahu.efw.cms;

public class REF_7374_WifiApInterfaceNameTest extends BaseOnAppStartIntegrationTest {

    public void testGetWifiApInterfaceName() {
        String apInterfaceName = getCmsBinder().getApInterfaceName();
        assertEquals("wlan1", apInterfaceName);
    }
}
