package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;

import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockDeviceStorage;

import junit.framework.TestCase;

import org.junit.Test;
import org.mockito.Mockito;


public class RoleSwitcherTest extends TestCase {

    private ConnectionManagementService mContext = Mockito.mock(ConnectionManagementService.class);
    private DeviceInformationManager mDeviceManager =
            new DeviceInformationManager(new MockDeviceStorage(), mContext);
    private RoleSwitcher mRoleSwitcher;

    @Override
    protected void setUp() {
        mRoleSwitcher = new RoleSwitcher(mContext);
        Mockito.when(mContext.getLocalService(IDeviceInfoManager.class)).thenReturn(mDeviceManager);
    }

    @Test
    public void testIsRoleSwitch() {
        int incorrectId = -1;
        int idOfUncreatedDevice = 6;
        DeviceInformation device1 = mDeviceManager.createDevice();
        device1.setConnected(CONN_USB);
        DeviceInformation device2 = mDeviceManager.createDevice();

        mRoleSwitcher.setSwitchModeFlag(device1.getId());

        assertTrue(mRoleSwitcher.isRoleSwitch(device1.getId()));
        assertFalse(mRoleSwitcher.isRoleSwitch(device2.getId()));
        assertFalse(mRoleSwitcher.isRoleSwitch(incorrectId));
        assertFalse(mRoleSwitcher.isRoleSwitch(idOfUncreatedDevice));
    }

    @Test
    public void testSetUnsetAndClearRoleSwitchFlag() {
        int incorrectId = -1;
        DeviceInformation device1 = mDeviceManager.createDevice();
        device1.setConnected(CONN_USB);
        DeviceInformation device2 = mDeviceManager.createDevice();
        DeviceInformation device3 = mDeviceManager.createDevice();
        device3.setConnected(CONN_USB);

        mRoleSwitcher.setSwitchModeFlag(device1.getId());
        mRoleSwitcher.setSwitchModeFlag(device2.getId());
        mRoleSwitcher.setSwitchModeFlag(device3.getId());
        mRoleSwitcher.setSwitchModeFlag(incorrectId);

        assertTrue(mRoleSwitcher.isRoleSwitch(device1.getId()));
        assertFalse(mRoleSwitcher.isRoleSwitch(device2.getId()));
        assertTrue(mRoleSwitcher.isRoleSwitch(device3.getId()));
        assertFalse(mRoleSwitcher.isRoleSwitch(incorrectId));

        mRoleSwitcher.unsetSwitchModeFlag(device3.getId());
        mRoleSwitcher.unsetSwitchModeFlag(incorrectId);

        assertTrue(mRoleSwitcher.isRoleSwitch(device1.getId()));
        assertFalse(mRoleSwitcher.isRoleSwitch(device3.getId()));

        mRoleSwitcher.setSwitchModeFlag(device3.getId());
        mRoleSwitcher.clearRoleSwitchMap();

        assertFalse(mRoleSwitcher.isRoleSwitch(device1.getId()));
        assertFalse(mRoleSwitcher.isRoleSwitch(device2.getId()));
        assertFalse(mRoleSwitcher.isRoleSwitch(device3.getId()));
        assertFalse(mRoleSwitcher.isRoleSwitch(incorrectId));
    }
}
