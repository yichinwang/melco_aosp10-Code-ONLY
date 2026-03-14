package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.CmsUtils.getActiveCapabilityFromMirrorDevice;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.ON_STATUS_CHANGED_ERROR_CODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.ON_STATUS_CHANGED_LINK_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_GROUP_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_BT_PHONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.STANDBY;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.GroupMode.NORMAL;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.spy;

import android.bluetooth.BluetoothDevice;

import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorMode;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorType;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;

import org.mockito.Mockito;

public class DeviceMirrorListenerImplTest extends BaseLogCompareTest {

   private DeviceMirrorListenerImpl mListener;

    public void testNotifySupportedMirrorModeAndroidAuto() {
        DeviceInformation info = getService().createDevice();

        assertEquals("Expected one device ", 1, getService().getDevices().size());
        assertEquals("Expected id == 0", 0, info.getId());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0);

        assertEquals("Expected no setup capabilities", 0, info.getCapabilities().size());
        mListener.notifySupportedMirrorMode(device,
                DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber());

        assertEquals("Expected 2 capabilities", 2, info.getCapabilities().size());

        assertTrue("Expected android auto capability",
                info.getCapabilities()
                        .contains(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));

        assertTrue("Expected wifi android auto capability",
                info.getCapabilities()
                        .contains(DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO));
    }

    public void testNotifySupportedMirrorModeCarPlay() {
        DeviceInformation info = getService().createDevice();

        assertEquals("Expected one device ", 1, getService().getDevices().size());
        assertEquals("Expected id == 0", 0, info.getId());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0);

        assertEquals("Expected no setup capabilities", 0, info.getCapabilities().size());
        mListener.notifySupportedMirrorMode(device,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber());

        assertEquals("Expected 2 capabilities", 2, info.getCapabilities().size());

        assertTrue("Expected carPlay capability",
                info.getCapabilities()
                        .contains(DeviceInformation.DeviceCapability.CAP_CARPLAY));

        assertTrue("Expected wifi carPlay capability",
                info.getCapabilities()
                        .contains(CAP_WIFI_CARPLAY));
    }

    public void testNotifySupportedMirrorModeIPod() {
        DeviceInformation info = getService().createDevice();

        assertEquals("Expected one device ", 1, getService().getDevices().size());
        assertEquals("Expected id == 0", 0, info.getId());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0);

        assertEquals("Expected no setup capabilities", 0, info.getCapabilities().size());
        mListener.notifySupportedMirrorMode(device,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_IPOD.toNumber());

        assertEquals("Expected 1 capability", 1, info.getCapabilities().size());

        assertTrue("Expected IPod capability",
                info.getCapabilities()
                        .contains(DeviceInformation.DeviceCapability.CAP_USB_IPOD));
    }

    public void testNotifySupportedMirrorModeNull() {
        DeviceInformation info = getService().createDevice();

        assertEquals("Expected one device ", 1, getService().getDevices().size());
        assertEquals("Expected id == 0", 0, info.getId());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0);

        assertEquals("Expected no setup capabilities", 0, info.getCapabilities().size());
        mListener.notifySupportedMirrorMode(device,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_NULL.toNumber());

        assertEquals("Expected no setup capabilities", 0, info.getCapabilities().size());
    }

    public void testNotifySupportedMirrorModeCarLife() {
        DeviceInformation info = getService().createDevice();

        assertEquals("Expected one device ", 1, getService().getDevices().size());
        assertEquals("Expected id == 0", 0, info.getId());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0);

        assertEquals("Expected no setup capabilities", 0, info.getCapabilities().size());
        mListener.notifySupportedMirrorMode(device,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber());

        assertEquals("Expected 2 capability", 1, info.getCapabilities().size());


        assertTrue("Expected carLife capability",
                info.getCapabilities()
                        .contains(DeviceInformation.DeviceCapability.CAP_CARLIFE));
    }

    public void testNotifySupportedMirrorModeMultipleMode() {
        DeviceInformation info = getService().createDevice();

        assertEquals("Expected one device ", 1, getService().getDevices().size());
        assertEquals("Expected id == 0", 0, info.getId());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0);

        assertEquals("Expected no setup capabilities", 0, info.getCapabilities().size());

        mListener.notifySupportedMirrorMode(device,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()
                        | DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber());

        assertEquals("Expected 4 capabilities", 4, info.getCapabilities().size());

        assertTrue("Expected android auto capability",
                info.getCapabilities()
                        .contains(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));

        assertTrue("Expected wifi android auto capability",
                info.getCapabilities()
                        .contains(DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO));


        assertTrue("Expected carPlay capability",
                info.getCapabilities()
                        .contains(DeviceInformation.DeviceCapability.CAP_CARPLAY));

        assertTrue("Expected wifi carPlay capability",
                info.getCapabilities()
                        .contains(CAP_WIFI_CARPLAY));
    }

    public void testOnDeviceNameUpdated() {
        final String testBtName = "TestBluetoothDevice";
        DeviceInformation info = getService().createDevice();
        assertTrue("Expected empty name", info.getName().isEmpty());

        BluetoothDevice btDevice = Mockito.mock(BluetoothDevice.class);
        Mockito.when(btDevice.getName()).thenReturn(testBtName);
        Mockito.when(btDevice.toString()).thenReturn("MockedBluetoothDevice");

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0);
        Mockito.when(device.getBluetoothDevice()).thenReturn(btDevice);

        mListener.onDeviceNameUpdated(device);
        assertEquals("Expected one device ",1, getService().getDevices().size());

        assertEquals("Expected following name", testBtName, info.getName());
    }

    public void testOnDeviceNameUpdatedIfRelatedDeviceInformationIsNull() {
        BluetoothDevice btDevice = Mockito.mock(BluetoothDevice.class);
        Mockito.when(btDevice.toString()).thenReturn("MockedBluetoothDevice");

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0);
        Mockito.when(device.getBluetoothDevice()).thenReturn(btDevice);

        mListener.onDeviceNameUpdated(device);
        assertEquals("Expected empty devices collection ", 0, getService().getDevices().size());
    }

    public void testStartingSwitchMode() {
        DeviceInformation info = getService().createDevice();

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0);

        mListener.startingSwitchMode(device, 0);

        // CACAQ-5730
        assertFalse("Expected CMS should not change roll switch state during mode switching",
                getService().isRoleSwitch(0));
    }

    public void testStartingSwitchModeIfDeviceInformationIsNull() throws Exception {
        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0);

        mListener.startingSwitchMode(device, 0);

        assertTrue("Expected empty devices collection", getService().getDevices().isEmpty());
    }

    public void testStartingSwitchModeIfDeviceMirrorDeviceIsNull() throws Exception {
        DeviceInformation device = getService().createDevice();
        device.setConnected(CONN_USB);
        mListener.startingSwitchMode(null, 0);
        assertFalse(getService().isRoleSwitch(device.getId()));

        mListener.startingSwitchMode(null, 0);
        assertFalse(getService().isRoleSwitch(device.getId()));

        getService().setSwitchModeFlag(device.getId());
        mListener.startingSwitchMode(null, 0);
        assertTrue(getService().isRoleSwitch(0));
    }

    public void testStartingResetUsbBus() {
       DeviceInformation info = getService().createDevice();
       DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0);

        mListener.startingResetUsbBus(device);

        // CACAQ-5730
        assertFalse("Expected CMS should not change roll switch state during reset usb bus",
                getService().isRoleSwitch(info.getId()));
    }

    public void testResetUsbFinished() {
        DeviceInformation info = getService().createDevice();
        info.setConnected(CONN_USB);
        getService().setSwitchModeFlag(info.getId());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0);

        mListener.resetUsbFinished(device);

        assertTrue("Expected setup value for USB_ROLE_SWITCH",
                getService().isRoleSwitch(device.getDeviceId()));

        assertTrue("Connection state via USB should be true after reset is finished",
                info.getConnected().contains(CONN_USB));
    }

    public void testResetUsbFinishedIfDeviceMirrorDeviceIsNull() {
        DeviceInformation info = getService().createDevice();
        assertFalse(getService().isRoleSwitch(info.getId()));
        mListener.resetUsbFinished(null);

        assertFalse(getService().isRoleSwitch(info.getId()));
    }

    public void testRoleSwitchFinished() {
        DeviceInformation info = getService().createDevice();
        info.setConnected(CONN_USB);
        getService().setSwitchModeFlag(info.getId());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(info.getId());

        mListener.roleSwitchFinished(device, false);

        assertTrue("Expected true value for USB_ROLE_SWITCH",
                getService().isRoleSwitch(info.getId()));

        assertTrue("Connection state via USB should be true after role is switched",
                info.getConnected().contains(CONN_USB));
    }

    public void testRoleSwitchFinishedIfDeviceMirrorDeviceIsNull() {
        DeviceInformation info = getService().createDevice();
        getService().unsetSwitchModeFlag(info.getId());
        assertFalse(getService().isRoleSwitch(info.getId()));
        mListener.roleSwitchFinished(null, true);

        assertFalse(getService().isRoleSwitch(info.getId()));
    }

    public void testOnStatusChanged() {
        DeviceInformation info = getService().createDevice();

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO,
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE);

        mListener.onStatusChanged(device, DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal(), 0);

        assertEquals("Expected one active capabilities", 1, info.getActiveCapabilities().size());

        assertTrue("Expected android auto capability",
                info.getActiveCapabilities()
                        .contains(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));
        assertEquals("Expected last active capability android auto",
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                info.getLastActiveCapability());

        assertEquals(ACTIVE,
                info.getCapabilityState(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));
    }

    public void testOnStatusChangedWithStandByMode() {
        MockCmsImpl service = spy(getService());
        DeviceInformation info = service.createDevice();
        info.setCapabilityState(DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO, STANDBY);
        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO,
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS);

        mListener.onStatusChanged(device,
                DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR.ordinal(),
                0);

        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));
    }

    public void testOnStatusChangedWithStandByModeAndNullDeviceInfo() {
        MockCmsImpl service = spy(getService());
        DeviceInformation info = service.createDevice();
        DeviceInformationManager devInfoManager = service.getDeviceInformationManager();
        info.setCapabilityState(DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO, STANDBY);
        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO,
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS);

        doAnswer(i -> null).when(devInfoManager).getDeviceInformation(info.getId());

        mListener.onStatusChanged(device,
                DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR.ordinal(),
                0);

        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));
    }

    public void testOnStatusChangedWithGeneratedTerminationAction() {
        MockCmsImpl service = spy(getService());
        DeviceInformation info = spy(service.createDevice());
        info.setCapabilityState(DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO, ACTIVE);
        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO,
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS);

        mListener.onStatusChanged(device,
                DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR.ordinal(),
                0);

        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));
    }

    public void testOnStatusChangedIfLinkStatusDeactivated() {
        DeviceInformation info = getService().createDevice();

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY,
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS);

        mListener.onStatusChanged(device, DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal(), 0);

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        assertEquals("Expected carPlay capability with disactive state",
                DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(DeviceInformation.DeviceCapability.CAP_CARPLAY));

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());
    }

    public void testOnStatusChangedIfLinkStatusConnectionError() {
        DeviceInformation info = getService().createDevice();

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY,
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS);

        mListener.onStatusChanged(device, DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR.ordinal(),
                0);

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        assertEquals("Expected carPlay capability with disactive state",
                DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(DeviceInformation.DeviceCapability.CAP_CARPLAY));

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());
    }

    public void testOnStatusChangedIfLinkStatusConnectFailed() {
        DeviceInformation info = getService().createDevice();

        info.setExtraData(USB_GROUP_MODE, NORMAL.toString());

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY,
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS);

        mListener.onStatusChanged(device, DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED.ordinal(),
                0);

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        assertEquals("Expected carPlay capability with disactive state",
                DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(DeviceInformation.DeviceCapability.CAP_CARPLAY));

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());
    }

    public void testOnStatusChangedIfLinkStatusShowVideo() throws Exception {
        DeviceInformation info = getService().createDevice();

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY,
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS);

        mListener.onStatusChanged(device, DeviceMirrorStatus.LINK_STATUS_SHOW_VIDEO.ordinal(), 0 );

        assertEquals("Expected no active capabilities",1, info.getActiveCapabilities().size() );

        assertEquals("Expected carPlay capability with disactive state",
                DeviceInformation.DeviceCapabilityState.DISACTIVE, info.getCapabilityState(DeviceInformation.DeviceCapability.CAP_CARPLAY));

        assertEquals("Expected invalid last active capability",
                CAP_WIFI_CARPLAY, info.getLastActiveCapability());
    }

    public void testOnStatusChangedIfLinkStatusAAP_FRX() throws Exception {
        DeviceInformation info = getService().createDevice();

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY,
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS);

        mListener.onStatusChanged(device, DeviceMirrorStatus.LINK_STATUS_AAP_FRX.ordinal(), 0 );

        assertEquals("Expected no active capabilities",1, info.getActiveCapabilities().size() );

        assertEquals("Expected carPlay capability with disactive state",
                DeviceInformation.DeviceCapabilityState.DISACTIVE, info.getCapabilityState(DeviceInformation.DeviceCapability.CAP_CARPLAY));

        assertEquals("Expected invalid last active capability",
                CAP_WIFI_CARPLAY, info.getLastActiveCapability());
    }

    public void testOnStatusChangedIfLinkStatusAApUserSwitch() throws Exception {
        DeviceInformation info = getService().createDevice();

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY,
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS);

        mListener.onStatusChanged(device, DeviceMirrorStatus.LINK_STATUS_AAP_USERSWITCH.ordinal(), 0);

        assertEquals("Expected no active capabilities",1, info.getActiveCapabilities().size() );

        assertEquals("Expected carPlay capability with disactive state",
                DeviceInformation.DeviceCapabilityState.DISACTIVE, info.getCapabilityState(DeviceInformation.DeviceCapability.CAP_CARPLAY));

        assertEquals("Expected invalid last active capability",
                CAP_WIFI_CARPLAY, info.getLastActiveCapability());
    }

    public void testOnStatusChangedIfLinkStatusDeactivating() throws Exception {
        DeviceInformation info = getService().createDevice();

        info.setExtraData(USB_GROUP_MODE, NORMAL.toString());
        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY,
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS);

        mListener.onStatusChanged(device, DeviceMirrorStatus.LINK_STATUS_DEACTIVATING.ordinal(), 0 );

        assertEquals("Expected no active capabilities",0, info.getActiveCapabilities().size() );

        assertEquals("Expected carPlay capability with disactive state",
                DeviceInformation.DeviceCapabilityState.DISACTIVE, info.getCapabilityState(DeviceInformation.DeviceCapability.CAP_CARPLAY));

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());
        assertEquals(4, info.getCapabilityState(CAP_WIFI_CARPLAY));
    }

    public void testOnStatusChangedIfLinkStatusActivating() throws Exception {
        DeviceInformation info = getService().createDevice();

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY,
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS);

        mListener.onStatusChanged(device, DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal(), 0 );

        assertEquals("Expected no active capabilities",0, info.getActiveCapabilities().size() );

        assertEquals("Expected carPlay capability with disactive state",
                DeviceInformation.DeviceCapabilityState.DISACTIVE, info.getCapabilityState(DeviceInformation.DeviceCapability.CAP_CARPLAY));

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());
        assertEquals(STANDBY, info.getCapabilityState(CAP_WIFI_CARPLAY));
    }

    public void testOnStatusChangedIfLinkStatusAvailable() {
        DeviceInformation info = getService().createDevice();

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY,
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS);

        mListener.onStatusChanged(device, DeviceMirrorStatus.LINK_STATUS_AVAILABLE.ordinal(), 0);

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        assertEquals("Expected carPlay capability with disactive state",
                DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(DeviceInformation.DeviceCapability.CAP_CARPLAY));

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());
    }

    public void testOnStatusChangedStoreToExtraData() {
        DeviceInformation info = getService().createDevice();
        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO,
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS);

        info.setExtraData(USB_GROUP_MODE, NORMAL.toString());
        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());
        mListener.onStatusChanged(device, DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED.ordinal(),
                1);
        assertEquals("Expected value: 1", "1", info.getExtraData(ON_STATUS_CHANGED_ERROR_CODE));
        assertEquals("Expected value: 6", "6", info.getExtraData(ON_STATUS_CHANGED_LINK_STATUS));
        mListener.onStatusChanged(device, DeviceMirrorStatus.LINK_STATUS_DEACTIVATING.ordinal(), 2);
        assertEquals("Expected value: 2", "2", info.getExtraData(ON_STATUS_CHANGED_ERROR_CODE));
    }

    public void testOnStatusChangedNoCapabilities() {
        DeviceInformation info = getService().createDevice();
        info.unsetCapability("wifi_AA map");

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0);

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());
        Mockito.when(device.getLinkType()).thenReturn(-1);
        assertEquals(getActiveCapabilityFromMirrorDevice(device), null);

        mListener.onStatusChanged(device, DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED.ordinal(),
                1);
        assertEquals("Expected value: 1", "1", info.getExtraData(ON_STATUS_CHANGED_ERROR_CODE));
    }

    public void testGetTermEventByCap() {
        boolean catched = false;
        try {
            DeviceMirrorListenerImpl.getTermEventByCap(CAP_BT_PHONE);
        } catch (RuntimeException e) {
            catched = true;
        }

        assertTrue(catched);
    }

    public void testOnStatusChangedIfLinkStatusInit() {
        DeviceInformation info = getService().createDevice();

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(0,
                DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY,
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS);

        mListener.onStatusChanged(device, DeviceMirrorStatus.LINK_STATUS_INIT.ordinal(), 0);

        assertEquals("Expected no active capabilities", 0, info.getActiveCapabilities().size());

        assertEquals("Expected carPlay capability with disactive state",
                DeviceInformation.DeviceCapabilityState.DISACTIVE,
                info.getCapabilityState(DeviceInformation.DeviceCapability.CAP_CARPLAY));

        assertEquals("Expected invalid last active capability",
                DeviceInformation.DeviceCapability.CAP_INVALID, info.getLastActiveCapability());
    }

    public void testOnStatusChangedIfDeviceMirrorDeviceIsNull() {

        assertTrue("Expected empty device collection" , getService().getDevices().isEmpty() );

        mListener.onStatusChanged(null, DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal(), 0 );

        assertTrue("Expected empty device collection" , getService().getDevices().isEmpty() );
    }

    private DeviceMirrorDevice getMockedDeviceMirrorDevice(int id, DeviceMirrorMode mode, DeviceMirrorType type) {
        DeviceMirrorDevice device = getMockedDeviceMirrorDevice(id);
        Mockito.when(device.getCurrentMode()).thenReturn(mode.toNumber());
        Mockito.when(device.getLinkType()).thenReturn(type.ordinal());
        return  device;
    }

    private DeviceMirrorDevice getMockedDeviceMirrorDevice(int id) {
        DeviceMirrorDevice device = Mockito.mock(DeviceMirrorDevice.class);
        Mockito.when(device.getDeviceId()).thenReturn(id);
        Mockito.when(device.toString()).thenReturn("MockedDeviceMirrorDevice");
        return  device;
    }

    @Override
    public void setUp() throws Exception {
        super.setUp();

        mListener = new DeviceMirrorListenerImpl(getContext(), getService());
    }
}

