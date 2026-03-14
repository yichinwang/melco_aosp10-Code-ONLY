/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager.alexasecurity;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISACTIVE;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;

public class AlexaControllerTest extends BaseLogCompareTest {

    private AlexaController mAlexaController;
    private DeviceInformationManager mDevInfoManager;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mDevInfoManager = getDeviceInformationManager();
        mAlexaController = new AlexaController(mDevInfoManager);
    }

    public void testIsWiredProjectionModeInactiveNoWiredDevice() {
        mDevInfoManager.createDevice().setCapability(CAP_WIFI_CARPLAY);
        assertTrue(mAlexaController.isWiredProjectionModeInactive());
    }

    public void testIsWiredProjectionModeInactiveCarplayDevice() {
        mDevInfoManager.createDevice().setCapabilityState(CAP_CARPLAY, ACTIVE);
        assertFalse(mAlexaController.isWiredProjectionModeInactive());
    }

    public void testIsWiredProjectionModeInactiveAndroidAutoDevice() {
        mDevInfoManager.createDevice().setCapabilityState(CAP_ANDROIDAUTO, ACTIVE);
        assertFalse(mAlexaController.isWiredProjectionModeInactive());
    }

    public void testIsDeviceWithWirelessCpAaCapExistWirelessCarplay() {
        mDevInfoManager.createDevice().setCapability(CAP_WIFI_CARPLAY);
        assertTrue(mAlexaController.isDeviceWithWirelessCpAaCapExist());
    }

    public void testIsDeviceWithWirelessCpAaCapExistWirelessAndroidAuto() {
        mDevInfoManager.createDevice().setCapability(CAP_WIFI_ANDROIDAUTO);
        assertTrue(mAlexaController.isDeviceWithWirelessCpAaCapExist());
    }

    public void testIsApAllowedWirelessExistWiredInactive() {
        mDevInfoManager.createDevice().setCapability(CAP_WIFI_ANDROIDAUTO);
        mDevInfoManager.createDevice().setCapabilityState(CAP_ANDROIDAUTO, DISACTIVE);
        assertTrue(mAlexaController.isApAllowed());
    }

    public void testIsApAllowedWirelessExistWiredActive() {
        mDevInfoManager.createDevice().setCapability(CAP_WIFI_ANDROIDAUTO);
        mDevInfoManager.createDevice().setCapabilityState(CAP_ANDROIDAUTO, ACTIVE);
        assertFalse(mAlexaController.isApAllowed());
    }

    public void testIsApAllowedWirelessNotExistWiredInactive() {
        mDevInfoManager.createDevice().setCapabilityState(CAP_ANDROIDAUTO, DISACTIVE);
        assertFalse(mAlexaController.isApAllowed());
    }

    public void testIsApAllowedWirelessNotExistWiredActive() {
        mDevInfoManager.createDevice().setCapabilityState(CAP_ANDROIDAUTO, ACTIVE);
        assertFalse(mAlexaController.isApAllowed());
    }

}
