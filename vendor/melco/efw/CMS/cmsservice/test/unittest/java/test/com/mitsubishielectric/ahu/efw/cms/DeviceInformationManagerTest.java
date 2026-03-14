/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.BT_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.MERGED_TO;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_BUSNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_DEVNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_MTP;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISACTIVE;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import com.mitsubishielectric.ahu.efw.cms.callbackmanager.IInternalCallbackManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockDeviceStorage;
import com.mitsubishielectric.ahu.efw.cms.statemachine.StatePriorityTable;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import junit.framework.TestCase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class DeviceInformationManagerTest extends TestCase {

    private static final String USB_SERIAL = "/usb";
    private static final String BT_MAC = "00:00:00:00:01";
    private static final String BT_NAME = "BtDevice";
    private static final String NEW_BT_NAME = "newBtName";

    private final StatePriorityTable mStatePriorityTable = mock(StatePriorityTable.class);
    private DeviceInformationManager mDeviceManager;
    private final ICmsContext mContext = mock(ICmsContext.class);
    private final IInternalCallbackManager mIIntCallbackManager = mock(
            IInternalCallbackManager.class);

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        doAnswer(i -> mIIntCallbackManager).when(mContext).getLocalService(
                eq(IInternalCallbackManager.class));

        mDeviceManager = new DeviceInformationManager(new MockDeviceStorage(), mContext);
    }

    public void testCreateDevice() {
        DeviceInformation d1 = mDeviceManager.createDevice();
        DeviceInformation d2 = mDeviceManager.createDevice();

        assertEquals(0, d1.getId());
        assertEquals(1, d2.getId());
    }

    public void testCreateDeviceIdGeneration() {
        IDeviceStorage storage = new MockDeviceStorage();
        DeviceInformationManager manager;

        DeviceInformation info = new DeviceInformation(Integer.MAX_VALUE);
        info.setExtraData(USB_ID, "some id");
        info.setExtraData(BT_ADDRESS, "00:00:00:00:00:00");
        storage.save(info);

        manager = new DeviceInformationManager(storage, mContext);
        manager.restoreDevices();

        DeviceInformation dev = manager.createDevice();
        manager.setExtraData(dev.getId(), USB_ID, "some id");
        manager.setExtraData(dev.getId(), BT_ADDRESS, "00:00:00:00:00:00");

        assertEquals(0, dev.getId());
        dev = manager.createDevice();
        manager.setExtraData(dev.getId(), USB_ID, "some id");
        manager.setExtraData(dev.getId(), BT_ADDRESS, "00:00:00:00:00:00");
        assertEquals(1, dev.getId());

        manager.removeDevice(Integer.MAX_VALUE);

        manager = new DeviceInformationManager(storage, mContext);
        manager.restoreDevices();
        dev = manager.createDevice();
        assertEquals(2, dev.getId());
        dev = manager.createDevice();
        assertEquals(3, dev.getId());

        dev = new DeviceInformation(Integer.MAX_VALUE - 1);
        dev.setExtraData(USB_ID, "some id");
        dev.setExtraData(BT_ADDRESS, "00:00:00:00:00:00");
        storage.save(dev);
        manager.removeDevice(2);

        manager = new DeviceInformationManager(storage, mContext);
        manager.restoreDevices();
        dev = manager.createDevice();
        assertEquals(Integer.MAX_VALUE, dev.getId());
        dev = manager.createDevice();
        assertEquals(2, dev.getId());
    }

    public void testMergeDevicesDifferent() {
        DeviceInformation usbDevice = createFakeUsbDevice();
        DeviceInformation btDevice = createFakeBtDevice();

        int usbDeviceId = usbDevice.getId();
        int btDeviceId = btDevice.getId();

        assertNotSame("usb and bt devices should have different ids before merge",
                usbDeviceId,
                btDeviceId);

        assertTrue("Devices were merged" ,
                mDeviceManager.mergeDevices(BT_MAC, usbDeviceId, mStatePriorityTable));
        assertNotNull("Bt device should exist after merge",
                mDeviceManager.getDeviceInformation(btDeviceId));
        assertEquals("" + usbDeviceId, mDeviceManager.getExtraData(btDeviceId, MERGED_TO));

        DeviceInformation result = mDeviceManager.getDeviceInformation(usbDeviceId);
        assertNotNull("Usb device should exist after merge", result);

        assertEquals(usbDeviceId, result.getId());

        assertEquals("BT mac is wrong after merge",
                BT_MAC, result.getExtraData(BT_ADDRESS));
        assertEquals("USB serial is wrong after merge",
                USB_SERIAL, result.getExtraData(USB_ID));
    }

    public void testMergeDevicesAlreadyMerged() {
        DeviceInformation usbDevice = createFakeUsbDevice();
        createFakeBtDevice();

        int usbDeviceId = usbDevice.getId();

        assertTrue("Devices were not merged but should" ,
                mDeviceManager.mergeDevices(BT_MAC, usbDeviceId, mStatePriorityTable));
        assertFalse("Devices were merged but should not",
                mDeviceManager.mergeDevices(BT_MAC, usbDeviceId, mStatePriorityTable));
    }

    public void testMergeDevicesBtDeviceNotExist() {
        DeviceInformation usbDevice = createFakeUsbDevice();

        assertFalse("Bt device is null but devices were merged",
                mDeviceManager.mergeDevices(BT_MAC, usbDevice.getId(),
                        mStatePriorityTable));

    }

    public void testMergeDevicesUsbDeviceNotExist() {
        createFakeBtDevice();

        assertFalse("USB device is null but devices were merged",
                mDeviceManager.mergeDevices(BT_MAC, Constants.INVALID_DEVICE_ID,
                        mStatePriorityTable));
    }

    public void testAddBtDeviceCreate() {
        final int correctSize = 1;
        int deviceId = mDeviceManager.addBtDevice(BT_NAME, BT_MAC);

        assertEquals("Expected one device",
                mDeviceManager.getDevices().size(), correctSize);

        DeviceInformation di = mDeviceManager.getDeviceInformation(deviceId);

        assertNotNull("Bt device was not created. id: " + deviceId, di);
        assertEquals("Bt device was created without address", BT_MAC, di.getExtraData(BT_ADDRESS));
    }

    public void testAddBtDeviceNameUpdated() {
        final int  correctSize = 1;
        int deviceId = mDeviceManager.addBtDevice(BT_NAME, BT_MAC);

        assertEquals("Expected one device",
                mDeviceManager.getDevices().size(), correctSize);

        DeviceInformation di = mDeviceManager.getDeviceInformation(deviceId);
        assertNotSame(Constants.INVALID_DEVICE_ID, deviceId);
        assertNotNull(di);
        assertEquals(BT_NAME, di.getName());

        int deviceIdUpdated = mDeviceManager.addBtDevice(NEW_BT_NAME, BT_MAC);
        assertEquals("New device was created instead of update name", deviceId, deviceIdUpdated);

        DeviceInformation diUpdated = mDeviceManager.getDeviceInformation(deviceIdUpdated);
        assertNotNull(diUpdated);

        assertEquals("Device name was not updated", NEW_BT_NAME, diUpdated.getName());
    }

    public void testSetDeviceNameWithIncorrectId() {
        assertFalse("Device name wasn't updated", mDeviceManager.setDeviceName(Constants.INVALID_DEVICE_ID, NEW_BT_NAME));
    }

    public void testAddBtDeviceExist() {
        final int correctSize = 1;
        int deviceIdFirst = mDeviceManager.addBtDevice(BT_NAME, BT_MAC);

        assertEquals("Expected one device in collection",
                correctSize, mDeviceManager.getDevices().size());
        int deviceIdSecond = mDeviceManager.addBtDevice(BT_NAME, BT_MAC);
        assertEquals("Expected one device in collection",
                correctSize, mDeviceManager.getDevices().size());

        assertEquals("Expected than devices id are equals", deviceIdFirst, deviceIdSecond);
    }

    public void testRemoveDevice() {
        final int correctSize  = 0;
        DeviceInformation usbDevice = createFakeUsbDevice();

        assertTrue("usbDevice was added to devices collection", mDeviceManager.getDevices().size() > correctSize);
        mDeviceManager.removeDevice(usbDevice.getId());
        assertEquals("usbDevice was added to devices collection", correctSize, mDeviceManager.getDevices().size());
    }

    public void testRemoveDeviceWithIncorrectId() {
        assertFalse("Attempt to remove device with incorrect id",
                mDeviceManager.removeDevice(Constants.INVALID_DEVICE_ID));
    }

    public void testGetDeviceInfo() {
        DeviceInformation btDevice = createFakeBtDevice();

        assertEquals("Get bt device by id from collection",
                btDevice.getId(), mDeviceManager.getDeviceInformation(btDevice.getId()).getId());

        mDeviceManager.removeDevice(btDevice.getId());

        assertNull("Check than collection is empty",
                mDeviceManager.getDeviceInformation(btDevice.getId()));
    }

    public void testSetCapability() {
        DeviceInformation usbDevice = createFakeUsbDevice();
        boolean isCapabilitySet = mDeviceManager.setCapability(usbDevice.getId(),
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO, true);

        assertTrue("Capability was set", isCapabilitySet);

        assertTrue("Check then capability was set into device",
                usbDevice.getCapabilities().contains(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));
    }

    public void testSetCapabilityIsNull() {
        boolean isCapabilitySet = mDeviceManager.setCapability(0,
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        assertFalse(isCapabilitySet);
    }

    public void testSetCapIsNull() {
        boolean isCapabilitySet = mDeviceManager.setCapState(0,
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO, 0);
        assertFalse(isCapabilitySet);
    }

    public void testUnsetCapability() {
        DeviceInformation usbDevice = createFakeUsbDevice();
        mDeviceManager.setCapability(usbDevice.getId(),
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO, true);

        boolean isCapabilityUnset = mDeviceManager.setCapability(usbDevice.getId(),
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO, false);

        assertTrue("Capability was unset", isCapabilityUnset);

        assertFalse("Check then capability was unset into device",
                usbDevice.getCapabilities().contains(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));
    }

    public void testUnsetCapabilityIsNull() {
        boolean isCapabilityUnset = mDeviceManager.unsetCapability(0,
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        assertFalse(isCapabilityUnset);
    }

    public void testSetCapabilityWithInvalidDeviceId() {

        assertFalse("Capability wasn't set ", mDeviceManager.setCapability(Constants.INVALID_DEVICE_ID,
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO, true));
    }

    public void testUnsetCapabilityIfItNotSet() {
        final int correctSize = 0;
        DeviceInformation usbDevice = createFakeUsbDevice();

        assertEquals("Size of capabilities is zero", correctSize, usbDevice.getCapabilities().size());

        assertFalse("Capability wasn't set and wasn't unset ",  mDeviceManager.setCapability(usbDevice.getId(),
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,false));

        assertEquals("Size of capabilities is zero", correctSize, usbDevice.getCapabilities().size());
    }

    public void testGetDevices() {
        DeviceInformation usbDevice = createFakeUsbDevice();
        DeviceInformation btDevice = createFakeUsbDevice();

        List<DeviceInformation> devices = mDeviceManager.getDevices();

        final int correctSize = 2;
        assertEquals("List contains two devices", correctSize, devices.size());

        final int usbDeviceIndex = 0;
        assertEquals("Compare usbDevice id", usbDevice.getId(), devices.get(usbDeviceIndex).getId());

        final int btDeviceIndex = 1;
        assertEquals("Compare btDevice id", btDevice.getId(), devices.get(btDeviceIndex).getId());
    }

    public void testSetDeviceExtraData() {
        DeviceInformation usbDevice = createFakeUsbDevice();

        assertNull("Extra data by BT_ADDRESS key is empty", usbDevice.getExtraData(BT_ADDRESS));

        mDeviceManager.setExtraData(usbDevice.getId(),BT_ADDRESS, BT_MAC);

        assertEquals("Extra data was set", BT_MAC,  usbDevice.getExtraData(BT_ADDRESS));
    }

    public void testSetDeviceExtraDataWithIncorrectId() {
        assertFalse("Extra data wasn't set",
                mDeviceManager.setExtraData(Constants.INVALID_DEVICE_ID, BT_ADDRESS, BT_MAC));
    }

    public void testFindDeviceByName() {
        int usbDeviceId = createFakeUsbDevice().getId();

        mDeviceManager.setDeviceName(usbDeviceId, BT_NAME);

        int deviceId = mDeviceManager.findDeviceByName(BT_NAME);

        assertEquals("Device was found", usbDeviceId, deviceId);
    }

    public void testSetConnection() {
        DeviceInformation usbDevice = createFakeUsbDevice();

        assertFalse("Connection by Usb wasn't set", usbDevice.getConnected().contains(Constants.ConnectionMethodKey.CONN_USB));

        mDeviceManager.setConnected(usbDevice.getId(), Constants.ConnectionMethodKey.CONN_USB, true);

        assertTrue("Connection by Usb was set", usbDevice.getConnected().contains(Constants.ConnectionMethodKey.CONN_USB));

        final int correctSize = 1;
        assertEquals("Was set only one connection type", correctSize, usbDevice.getConnected().size());
    }

    public void testUnsetConnection() {
        DeviceInformation usbDevice = createFakeUsbDevice();

        assertFalse("Connection by Usb wasn't set", usbDevice.getConnected().contains(Constants.ConnectionMethodKey.CONN_USB));

        mDeviceManager.setConnected(usbDevice.getId(), Constants.ConnectionMethodKey.CONN_USB, true);
        mDeviceManager.setConnected(usbDevice.getId(), Constants.ConnectionMethodKey.CONN_USB, false);

        assertFalse("Connection by Usb wasn't set", usbDevice.getConnected().contains(Constants.ConnectionMethodKey.CONN_USB));

        final int correctSize = 0;
        assertEquals("Was set only one connection type", correctSize, usbDevice.getConnected().size());
    }

    public void testSetConnectionWithInvalidId(){
        final int correctSize = 0;
        assertEquals("Empty devices list", correctSize, mDeviceManager.getDevices().size());
        mDeviceManager.setConnected(Constants.INVALID_DEVICE_ID, Constants.ConnectionMethodKey.CONN_USB, true);
        assertEquals("Empty devices list", correctSize, mDeviceManager.getDevices().size());
    }

    public void testSetCapabilityState() {
        DeviceInformation device = createFakeUsbDevice();
        assertTrue("Device capabilities are empty",
                device.getCapabilityStatus().isEmpty() && device.getCapabilities().isEmpty());

        mDeviceManager.setCapabilityState(device.getId(),
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);

        assertEquals("Was set capability Android auto with state Active",
                ACTIVE,
                device.getCapabilityState(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));
    }

    public void testSetCapabilityStateWithIncorrectId() {
        assertFalse("Attempt to set capability state with invalid id",
                mDeviceManager.setCapabilityState(Constants.INVALID_DEVICE_ID,
                        DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                        ACTIVE));
    }

    public void testSetCapabilityStateWithIncorrectCapability() {
        final String incorrectCapability = "incorrect_capability";
        DeviceInformation usbDevice = createFakeUsbDevice();

        assertFalse("Attempt to set capability state with invalid id",
                mDeviceManager.setCapabilityState(usbDevice.getId(),
                        incorrectCapability,
                        ACTIVE));
    }

    public void testSetCapabilityStateWithIncorrectState() {
        final int incorrectState = 1<<7;
        DeviceInformation usbDevice = createFakeUsbDevice();

        assertFalse("Attempt to set capability state with invalid id",
                mDeviceManager.setCapabilityState(usbDevice.getId(),
                        DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                        incorrectState));
    }

    public void testGetLastUsedDeviceId() {
        int usbDeviceId = createFakeUsbDevice().getId();

        mDeviceManager.setCapabilityState(
                usbDeviceId,
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);

        int deviceId = mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);

        assertEquals("Expected then deviceId and device.getId() are equals", usbDeviceId, deviceId);

    }

    public void testGetLastUsedDeviceIdReturnFirstFoundDevice(){
        DeviceInformation device1 = createFakeUsbDevice();
        DeviceInformation device2 = createFakeUsbDevice();

        mDeviceManager.setCapabilityState(
                device1.getId(),
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);

        mDeviceManager.setCapabilityState(
                device2.getId(),
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);

        int deviceId = mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);

        assertEquals("Expected then getLastUsedDeviceId return only first found id",
                device2.getId(), deviceId);
    }

    public void testGetLastUsedDeviceIdWithNotSetCapability() {
        createFakeUsbDevice();

        int deviceId = mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);

        assertEquals("Expected INVALID_ID because capability not set",
                Constants.INVALID_DEVICE_ID, deviceId);
    }

    public void testGetLastUsedDeviceIdWithActiveState() {
       DeviceInformation usbDevice = createFakeUsbDevice();

       mDeviceManager.setCapabilityState(usbDevice.getId(),
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);

       int deviceId = mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);

        assertEquals("Expected usbDevice id because capability state is ACTIVE",
                usbDevice.getId(), deviceId);
    }

    public void testGetLastUsedDeviceIdWithStandByState() {
        DeviceInformation usbDevice = createFakeUsbDevice();

        mDeviceManager.setCapabilityState(usbDevice.getId(),
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                DeviceInformation.DeviceCapabilityState.STANDBY);

        int deviceId = mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);

        assertEquals("Expected INVALID_ID because capability state is STAND BY",
                Constants.INVALID_DEVICE_ID, deviceId);
    }

    public void testGetLastUsedDeviceIdWithCustomInvalidCapablity() {
        final String customInvalidCapability = "someCapability";
        int deviceId = createFakeUsbDevice().getId();

        mDeviceManager.setCapabilityState(deviceId, customInvalidCapability, ACTIVE);

        assertEquals("Expected INVALID_ID because capability is invalid",
                Constants.INVALID_DEVICE_ID,
                mDeviceManager.getLastUsedDeviceId(customInvalidCapability));
    }

    public void testGetLastUsedDeviceIdIfDeviceCollectionIsEmpty() {

        assertEquals("Expected INVALID_DEVICE_ID because device collection is empty",
                Constants.INVALID_DEVICE_ID,
                mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));
    }


    public void testGetLastUsedDeviceIdIfLastUsedDeviceWasRemoved() {
        int deviceId = createFakeUsbDevice().getId();

        mDeviceManager.setCapabilityState(deviceId,
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);

        assertEquals("Expected return id equals device id",
                deviceId,
                mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));

         mDeviceManager.removeDevice(deviceId);

         assertEquals("Expected return id must be is INVALID_DEVICE_ID ",
                 Constants.INVALID_DEVICE_ID,
                 mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));
    }


    public void testGetLastUsedDeviceIfLastUsedDeviceWasMerged() {
        DeviceInformation usbDevice = createFakeUsbDevice();
        DeviceInformation btDevice = createFakeBtDevice();

        mDeviceManager.setExtraData(usbDevice.getId(),USB_ID, USB_SERIAL);
        mDeviceManager.setExtraData(btDevice.getId(), BT_ADDRESS, BT_MAC);

        mDeviceManager.setCapabilityState(usbDevice.getId(),
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);


        mDeviceManager.mergeDevices(BT_MAC, usbDevice.getId(), mStatePriorityTable);

        assertEquals("Expected both elements in collection after merge",
                2,
                mDeviceManager.getDevices().size());


        assertEquals("Expected usb device id ", usbDevice.getId(),
                mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));
    }

    public void testGetLastUsedDeviceOneLastActiveCapabilityForAllDevices() {
        DeviceInformation device1 = createFakeUsbDevice();
        DeviceInformation device2 = createFakeUsbDevice();

        mDeviceManager.setCapabilityState(device1.getId(),
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);
        mDeviceManager.setCapabilityState(device2.getId(),
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);

        assertEquals("Expected return id == second device id",
                device2.getId(),
                mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));

        mDeviceManager.setCapabilityState(device1.getId(),
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                DISACTIVE);

        assertEquals("Expected return id == second device id",
                device2.getId(),
                mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));

        mDeviceManager.setCapabilityState(device1.getId(),
                DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO,
                ACTIVE);

        assertEquals("Expected return id == first device id",
                device2.getId(),
                mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));
    }

    public void testGetLastActiveCapability() {
        int deviceId = createFakeUsbDevice().getId();

        mDeviceManager.setCapabilityState(deviceId,
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);

        assertEquals("Expected capability CAP_ANDROIDAUTO ",
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                mDeviceManager.getLastActivedCapability(deviceId));
    }

    public void testGetLastActiveCapabilityWithInvalidDeviceId() {
        int deviceId = createFakeUsbDevice().getId();

        mDeviceManager.setCapabilityState(deviceId,
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);

        assertEquals("Expected capability CAP_INVALID ",
                DeviceInformation.DeviceCapability.CAP_INVALID,
                mDeviceManager.getLastActivedCapability(Constants.INVALID_DEVICE_ID));
    }

    public void testGetLastActiveCapabilityWithNonActiveState() {
        int deviceId = createFakeUsbDevice().getId();

        mDeviceManager.setCapabilityState(deviceId,
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                DeviceInformation.DeviceCapabilityState.STANDBY);

        assertEquals("Expected capability CAP_INVALID ",
                DeviceInformation.DeviceCapability.CAP_INVALID,
                mDeviceManager.getLastActivedCapability(deviceId));
    }

    public void testGetLastActiveCapabilityIfDeviceWasMerged() {
        DeviceInformation usbDevice = createFakeUsbDevice();
        DeviceInformation btDevice = createFakeBtDevice();

        mDeviceManager.setExtraData(usbDevice.getId(),USB_ID, USB_SERIAL);
        mDeviceManager.setExtraData(btDevice.getId(), BT_ADDRESS, BT_MAC);

        mDeviceManager.setCapabilityState(usbDevice.getId(),
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);

        mDeviceManager.mergeDevices(BT_MAC, usbDevice.getId(), mStatePriorityTable);

        assertEquals("Expected both elements in collection after merge",
                2,
                mDeviceManager.getDevices().size());


        assertEquals("Expected usb device lastActiveCapability ",
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                mDeviceManager.getLastActivedCapability(usbDevice.getId()));
    }

    public void testClearLastActiveCapability() {
        int deviceId = createFakeUsbDevice().getId();

        mDeviceManager.setCapabilityState(deviceId,
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);

        assertEquals("Expected usb device lastActiveCapability ",
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                mDeviceManager.getLastActivedCapability(deviceId));

        mDeviceManager.clearLastActivedCapability(deviceId);

        assertEquals("Expected capability CAP_INVALID ",
                DeviceInformation.DeviceCapability.CAP_INVALID,
                mDeviceManager.getLastActivedCapability(deviceId));

    }

    public void testClearLastActiveCapabilityWithInvalidId() {
        int deviceId = createFakeUsbDevice().getId();

        mDeviceManager.setCapabilityState(deviceId,
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);

        assertEquals("Expected usb device lastActiveCapability ",
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                mDeviceManager.getLastActivedCapability(deviceId));

        mDeviceManager.clearLastActivedCapability(Constants.INVALID_DEVICE_ID);

        assertEquals("Expected capability CAP_ANDROIDAUTO ",
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                mDeviceManager.getLastActivedCapability(deviceId));

        assertEquals("Expected capability CAP_INVALID ",
                DeviceInformation.DeviceCapability.CAP_INVALID,
                mDeviceManager.getLastActivedCapability(Constants.INVALID_DEVICE_ID));
    }


    public void testClearLastUsedDeviceId() {
        int deviceId = createFakeUsbDevice().getId();

        mDeviceManager.setCapabilityState(deviceId,
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);

        assertEquals("Expected usb device id",
                deviceId,
                mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));

        mDeviceManager.clearLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);

        assertEquals("Expected INVALID_DEVICE_ID",
                Constants.INVALID_DEVICE_ID,
                mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));

        assertEquals("Expected CAP_INVALID instead CAP_ANDROIDAUTO ",
                DeviceInformation.DeviceCapability.CAP_INVALID,
                mDeviceManager.getLastActivedCapability(deviceId));
    }

    public void testClearLastUsedDeviceIdWithInvalidDeviceId(){
        int deviceId = createFakeUsbDevice().getId();

        mDeviceManager.setCapabilityState(deviceId,
                DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO,
                ACTIVE);

        assertEquals("Expected device id",
                deviceId,
                mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));

        mDeviceManager.clearLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_INVALID);

        assertEquals("Expected device id",
                deviceId,
                mDeviceManager.getLastUsedDeviceId(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));

        assertEquals("Expected CAP_INVALID instead CAP_ANDROIDAUTO ",
                DeviceInformation.DeviceCapability.CAP_INVALID,
                mDeviceManager.getLastActivedCapability(Constants.INVALID_DEVICE_ID));
    }

    public void testGetCurrentStandByWirelessCapability() {
        DeviceInformation device = mDeviceManager.createDevice();
        device.setCapabilityState(DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY,
                DeviceInformation.DeviceCapabilityState.STANDBY);

        assertEquals(DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY,
                mDeviceManager.getCurrentStandByWirelessCapability());
    }

    public void testSetDeviceExtraDataHash() {
        assertFalse(mDeviceManager.setExtraData(-1,null));

        String mac = "AB:AB:AB:01:01:11";
        Map<String, String> extraData = new HashMap<>();
        extraData.put(BT_ADDRESS, mac);
        DeviceInformation device = mDeviceManager.createDevice();
        mDeviceManager.setExtraData(device.getId(), extraData);
        assertEquals(mac, device.getExtraData(BT_ADDRESS));

        Map<String, String> extraDataNull = new HashMap<>();
        extraDataNull.put(BT_ADDRESS, null);
        mDeviceManager.setExtraData(device.getId(), extraDataNull);
        assertNull(device.getExtraData(BT_ADDRESS));
    }

    public void testSetDeviceExtraDataHashWithIncorrectId() {
        Map<String, String> map = new HashMap<>();
        assertFalse("Extra data wasn't set",
                mDeviceManager.setExtraData(Constants.INVALID_DEVICE_ID, map));
    }

    public void testMergeDeviceWithEmptyBtNameAndNotNullUsbName() {
        String name = "device1";
        DeviceInformation device1 = mDeviceManager.createDevice();
        DeviceInformation device2 = mDeviceManager.createDevice();
        device1.setName(name);
        device2.setExtraData(BT_ADDRESS, "AB:AB:AB:AB:AB:AB");
        device2.setName("");

        assertEquals(name, device1.getName());
    }

    public void testMergeDeviceWithEmptyName() {
        DeviceInformation device1 = mDeviceManager.createDevice();
        DeviceInformation device2 = mDeviceManager.createDevice();
        device2.setExtraData(BT_ADDRESS, "AB:AB:AB:AB:AB:AB");
        device2.setName("");

        assertTrue(mDeviceManager.mergeDevices("AB:AB:AB:AB:AB:AB", device1.getId(),
                mStatePriorityTable));
        assertEquals("", device1.getName());
    }

    public void testMergeDeviceWithTable() {
        DeviceInformation device1 = mDeviceManager.createDevice();
        DeviceInformation device2 = mDeviceManager.createDevice();
        device2.setExtraData(BT_ADDRESS, "AB:AB:AB:AB:AB:AB");

        assertTrue(mDeviceManager.mergeDevices("AB:AB:AB:AB:AB:AB", device1.getId(),
                mStatePriorityTable));
    }

    public void testGetCurrentStandByWirelessCapabilityWithInvalidCap() {
        DeviceInformation device = mDeviceManager.createDevice();
        device.setCapabilityState(DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY,
                ACTIVE);

        assertEquals(DeviceInformation.DeviceCapability.CAP_INVALID,
                mDeviceManager.getCurrentStandByWirelessCapability());
    }

    public void testClearingRuntimeData() {
        String mac = "AB:AB:AB:AB:AB:AB";
        String name = "name";
        String mtpCap = "test";
        DeviceInformation device = mDeviceManager.createDevice();
        device.setCapabilityState(CAP_MTP, ACTIVE);
        device.setExtraData(BT_ADDRESS, mac);
        device.setExtraData(USB_BUSNUM, "3");
        device.setExtraData(USB_DEVNUM, "2");
        device.setName(name);

        assertEquals(ACTIVE,
                mDeviceManager.getDeviceInformation(device.getId()).getCapabilityState(CAP_MTP));
        assertEquals("3", mDeviceManager.getExtraData(device.getId(), USB_BUSNUM));
        assertEquals("2", mDeviceManager.getExtraData(device.getId(), USB_DEVNUM));

        mDeviceManager.onAppStart();

        assertEquals(DISACTIVE,
                mDeviceManager.getDeviceInformation(device.getId()).getCapabilityState(CAP_MTP));
        assertNull(mDeviceManager.getExtraData(device.getId(), USB_DEVNUM));
        assertNull(mDeviceManager.getExtraData(device.getId(), USB_BUSNUM));
    }


    public void testDestroy() {
        createFakeBtDevice();
        createFakeUsbDevice();

        assertEquals("Expected size of collection is 2", 2, mDeviceManager.getDevices().size());
        mDeviceManager.destroy();

        assertEquals("Expected size of collection is 0", 0, mDeviceManager.getDevices().size());

    }

    private DeviceInformation createFakeBtDevice() {
        return createDeviceWithExtraData(BT_ADDRESS, BT_MAC);
    }

    private DeviceInformation createFakeUsbDevice() {
        return createDeviceWithExtraData(USB_ID, USB_SERIAL);
    }

    private DeviceInformation createDeviceWithExtraData(String key, String data) {
        DeviceInformation device = mDeviceManager.createDevice();
        device.setExtraData(key, data);
        assertNotNull(device);
        return device;
    }
}
