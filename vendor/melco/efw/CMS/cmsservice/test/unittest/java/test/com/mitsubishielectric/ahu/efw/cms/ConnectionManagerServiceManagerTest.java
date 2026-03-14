/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static android.net.wifi.WifiManager.WIFI_AP_STATE_DISABLED;

import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorStatus;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.PROJECTION_START;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.PROJECTION_STOP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.FAILURE_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.RemoveDeviceStatus.ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.RemoveDeviceStatus.REMOVED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.RemoveDeviceStatus.REMOVE_LATER;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_ANDROID_AUTO_2_4_GHZ;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_ANDROID_AUTO_5GHZ;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_CARPLAY_2_4GHZ;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_CARPLAY_5GHZ;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_MODE_NONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_BT_PHONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_INVALID;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_MTP;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_USB_IPOD;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.STANDBY;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.IBluetooth;
import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.net.wifi.WifiManager;
import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothProfileListenerAdapter;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.btmanager.IBtManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.CallBackStorage;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsCallback;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsListener;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult;
import com.mitsubishielectric.ahu.efw.lib.cms.BluetoothOobInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.GroupMode;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.Location;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.Usb;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;

import org.junit.Assert;
import org.mockito.Mockito;
import org.mockito.verification.VerificationMode;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Semaphore;

public class ConnectionManagerServiceManagerTest extends BaseLogCompareTest {

    public static final VerificationMode ONCE = times(1);
    private ConnectionManagementServiceManager mServiceManager;
    private ConnectionManagementServiceImpl mBinder;

    public void testGetDevices() {
        assertEquals(0, mServiceManager.getDevices().size());
        getService().createDevice();
        getService().createDevice();
        assertEquals(2, mServiceManager.getDevices().size());

    }

    public void testAddBtDeviceNullNameAndNullMac() {
        assertEquals(0, mServiceManager.getDevices().size());
        AddBtDeviceResult result = mServiceManager.addBtDevice(null, null);
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_ERROR, result.getResult());
        assertEquals(0, mServiceManager.getDevices().size());
    }

    public void testAddBtDeviceNullNameAndValidMac() {
        assertEquals(0, mServiceManager.getDevices().size());
        AddBtDeviceResult result = mServiceManager.addBtDevice(null, "11:11:11:11:11:11");
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_DEVICE_CREATED, result.getResult());
        assertEquals(1, mServiceManager.getDevices().size());
    }

    public void testAddBtDeviceEmptyNameAndValidMac() {
        AddBtDeviceResult result = mServiceManager.addBtDevice("", "22:22:22:22:22:22");
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_DEVICE_CREATED, result.getResult());
    }

    public void testAddBtDeviceIfMacIsNull() {
        AddBtDeviceResult result = mServiceManager.addBtDevice("testDevice", null);
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_ERROR, result.getResult());
    }

    public void testAddBtDeviceIfNameIsNull() {
        AddBtDeviceResult result = mServiceManager.addBtDevice(null, "22:22:22:22:22:22");
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_DEVICE_CREATED, result.getResult());
    }

    public void testAddBtDeviceWithSetExtraDataError() {
        DeviceInformationManager dim = getDeviceInformationManager();
        Mockito.when(dim.setExtraData(anyInt(), anyString(), anyString())).thenReturn(false);

        AddBtDeviceResult result = mServiceManager.addBtDevice("", "22:22:22:22:22:22");
        assertEquals(Constants.INVALID_DEVICE_ID, result.getDeviceId());
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_ERROR, result.getResult());

        assertTrue(getService().getDevices().isEmpty());
    }

    public void testAddBtDeviceWithSetDeviceNameError() {
        DeviceInformationManager dim = getDeviceInformationManager();
        Mockito.when(dim.setDeviceName(anyInt(), anyString())).thenReturn(false);

        AddBtDeviceResult result = mServiceManager.addBtDevice("", "21:21:21:21:21:21");
        assertEquals(Constants.INVALID_DEVICE_ID, result.getDeviceId());
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_ERROR, result.getResult());

        assertTrue(getService().getDevices().isEmpty());
    }

    public void testAddBtDeviceInDeviceExistsWithSetDeviceNameError() {
        DeviceInformationManager dim = getDeviceInformationManager();

        getService().addBtDevice("Device name", "21:21:21:21:21:21");
        Mockito.when(dim.setDeviceName(anyInt(), anyString())).thenReturn(false);

        AddBtDeviceResult result = mServiceManager.addBtDevice("New device name",
                "21:21:21:21:21:21");
        assertEquals(Constants.INVALID_DEVICE_ID, result.getDeviceId());
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_ERROR, result.getResult());

        assertEquals(1, getService().getDevices().size());
    }

    public void testAddBtDeviceValidNameAndValidMac() {
        assertTrue("Device list is not empty before test", mServiceManager.getDevices().isEmpty());
        AddBtDeviceResult result = mServiceManager.addBtDevice("Device name", "00:A2:00:A2:00:A2");
        assertEquals(0, result.getDeviceId());
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_DEVICE_CREATED, result.getResult());
    }

    public void testAddBtDeviceNullNameAndValidMacIfDeviceExists() {
        ConnectionManagementServiceImpl service = getService();
        assertTrue("Device list is not empty before test", service.getDevices().isEmpty());

        service.addBtDevice("Device name", "00:A2:00:A2:00:A2");
        AddBtDeviceResult result = mServiceManager.addBtDevice(null, "00:A2:00:A2:00:A2");
        assertEquals(0, result.getDeviceId());
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_NAME_EXISTS, result.getResult());
    }

    public void testAddBtDeviceValidNameAndValidMacIfDeviceExists() {
        assertTrue("Device list is not empty before test", mServiceManager.getDevices().isEmpty());

        mServiceManager.addBtDevice("Device name", "00:AA:00:AA:00:AA");
        AddBtDeviceResult result = mServiceManager.addBtDevice("Name device name",
                "00:AA:00:AA:00:AA");

        assertEquals(0, result.getDeviceId());
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_NAME_UPDATED, result.getResult());
    }

    public void testRemoveDevice() {
        ConnectionManagementServiceImpl service = getService();
        service.createDevice();
        service.createDevice();
        service.createDevice();

        assertEquals(3, service.getDevices().size());

        mServiceManager.removeDevice(3);
        assertEquals(3, service.getDevices().size());

        mServiceManager.removeDevice(-1);
        assertEquals(3, service.getDevices().size());

        mServiceManager.removeDevice(0);
        assertEquals(2, service.getDevices().size());

        mServiceManager.removeDevice(2);
        assertEquals(1, service.getDevices().size());

        assertNotNull(mServiceManager.getDeviceInformation(1));

        assertNull(mServiceManager.getDeviceInformation(0));
        assertNull(mServiceManager.getDeviceInformation(2));

        mServiceManager.removeDevice(1);
        assertEquals(0, mServiceManager.getDevices().size());
        assertNull(mServiceManager.getDeviceInformation(1));
    }

    public void testRemoveDeviceWithExtendedApi() {
        ConnectionManagementServiceImpl service = getService();
        service.createDevice();
        service.createDevice();
        DeviceInformation di = service.createDevice();
        di.setConnected(CONN_USB);
        mServiceManager.setSwitchModeFlag(di.getId());

        assertEquals(REMOVE_LATER, mServiceManager.remove(2));

        assertEquals(REMOVED, mServiceManager.remove(1));
        assertEquals(REMOVED, mServiceManager.remove(0));

        assertEquals(ERROR, mServiceManager.remove(200));

        service.unsetSwitchModeFlag(di.getId());
        assertEquals(ERROR, mServiceManager.remove(di.getId()));
    }

    public void testGetBltOobInfo() {
        BluetoothOobInfo oob = mServiceManager.getBluetoothOobInfo();

        assertEquals(0, oob.getDeviceClass());
        assertEquals("MockAdapter", oob.getName());
        assertEquals("C4:98:80:8D:B5:9A", oob.getMacAddress());
    }

    public void testGetBltOobInfoIfIBluetoothNull() {
        mockBluetoothManagerService(null);

        BluetoothOobInfo oob = mServiceManager.getBluetoothOobInfo();

        Assert.assertEquals(0, oob.getDeviceClass());
        Assert.assertEquals("MockAdapter", oob.getName());
        Assert.assertEquals("C4:98:80:8D:B5:9A", oob.getMacAddress());
    }

    public void testGetBtOobInfoIfIBluetoothRemoteException() throws Exception {
        IBluetooth iBluetooth = Mockito.mock(IBluetooth.class);
        mockBluetoothManagerService(iBluetooth);

        BluetoothManager bluetoothManager = (BluetoothManager) getContext().
                getService(BluetoothAdapter.BLUETOOTH_MANAGER_SERVICE);

        doThrow(new RemoteException("BtEx")).when(bluetoothManager).registerAdapter(any());

        BluetoothOobInfo oob = mServiceManager.getBluetoothOobInfo();

        RemoteException re = assertThrows(RemoteException.class, () -> {
            bluetoothManager.registerAdapter(null);
        });

        assertEquals("BtEx", re.getMessage());

        Assert.assertEquals(0, oob.getDeviceClass());
        Assert.assertEquals("MockAdapter", oob.getName());
        Assert.assertEquals("C4:98:80:8D:B5:9A", oob.getMacAddress());
    }

    public void testSetBluetoothOobInfoIfResultOfDmCallIsTure() {
        IDeviceManagerService dm = getDeviceManagerService();
        Mockito.when(dm.setBluetoothOobInfo(anyString(), anyString(), anyString(), anyInt()))
                .thenReturn(true);
        Assert.assertTrue(mServiceManager.setBluetoothOobInfo("name",
                "lilnk",
                "C4:98:80:8D:B5:9A",
                1));
    }

    public void testSetBluetoothOobInfo() {
        boolean result = mServiceManager.setBluetoothOobInfo("name",
                "lilnk",
                "C4:98:80:8D:B5:9A",
                1);
        Assert.assertFalse(result);

        BluetoothOobInfo oob = mServiceManager.getBluetoothOobInfo();
        Assert.assertEquals("MockAdapter", oob.getName());
        Assert.assertEquals("C4:98:80:8D:B5:9A", oob.getMacAddress());
    }

    public void testSetBluetoothOobInfoIfMacIsNull() {
        boolean result = mServiceManager.setBluetoothOobInfo("name",
                "link",
                null,
                1);
        Assert.assertFalse(result);

        mockBluetoothManagerService(null);
        BluetoothOobInfo info = mServiceManager.getBluetoothOobInfo();
        Assert.assertEquals(0, info.getDeviceClass());
        Assert.assertEquals("MockAdapter", info.getName());
        Assert.assertEquals("C4:98:80:8D:B5:9A", info.getMacAddress());
    }

    public void testGetPairedAndConnectedBtDevicesWithOneConnection() {
        BluetoothProfileListenerAdapter btProfileAdapter = getContext()
                .getLocalService(IBtManager.class)
                .getBtProfileAdapter();

        BluetoothDevice b2 = Mockito.mock(BluetoothDevice.class);
        Mockito.when(b2.isConnected()).thenReturn(true);
        Mockito.when(b2.getAddress()).thenReturn("00:00:00:11:00:22");

        Mockito.when(getContext().getBtAdapter().getBondedDevices()).then(i -> {
            BluetoothDevice b1 = Mockito.mock(BluetoothDevice.class);
            Mockito.when(b1.isConnected()).thenReturn(false);
            Mockito.when(b1.getAddress()).thenReturn("00:00:00:11:00:00");

            TreeSet<BluetoothDevice> devices = new TreeSet<>(
                    Comparator.comparing(BluetoothDevice::getAddress));

            devices.add(b1);
            devices.add(b2);

            return devices;
        });

        btProfileAdapter.getProfileListener(BluetoothProfile.A2DP_SINK).connect(b2);

        assertEquals(2, mServiceManager.getAvailableBluetoothDevices().size());
        assertEquals(1, mServiceManager.getPairedAndConnectedBtDevices().size());
    }

    public void testGetPairedAndConnectedBtDevicesWithAllBondedDevicesConnected() {
        Mockito.when(getContext().getBtAdapter().getBondedDevices()).then(i -> {
            BluetoothDevice b1 = Mockito.mock(BluetoothDevice.class);
            Mockito.when(b1.isConnected()).thenReturn(true);
            Mockito.when(b1.getAddress()).thenReturn("00:00:00:00:00:11");

            BluetoothDevice b2 = Mockito.mock(BluetoothDevice.class);
            Mockito.when(b2.isConnected()).thenReturn(true);
            Mockito.when(b2.getAddress()).thenReturn("00:00:00:00:00:22");

            Set<BluetoothDevice> devices = new TreeSet<>(
                    Comparator.comparing(BluetoothDevice::getAddress));

            devices.add(b1);
            devices.add(b2);

            return devices;
        });

        assertEquals(2, mServiceManager.getAvailableBluetoothDevices().size());
        assertEquals(2, mServiceManager.getPairedAndConnectedBtDevices().size());
    }

    public void testGetPairedAndConnectedBtDevicesWithoutConnectedDevices() {
        Mockito.when(getContext().getBtAdapter().getBondedDevices()).then(i -> {
            BluetoothDevice b1 = Mockito.mock(BluetoothDevice.class);
            Mockito.when(b1.isConnected()).thenReturn(false);
            Mockito.when(b1.getAddress()).thenReturn("00:00:00:00:00:11");

            BluetoothDevice b2 = Mockito.mock(BluetoothDevice.class);
            Mockito.when(b2.isConnected()).thenReturn(false);
            Mockito.when(b2.getAddress()).thenReturn("00:00:00:00:00:22");

            TreeSet<BluetoothDevice> devices = new TreeSet<>(
                    Comparator.comparing(BluetoothDevice::getAddress));

            devices.add(b1);
            devices.add(b2);

            return devices;
        });

        assertEquals(2, mServiceManager.getAvailableBluetoothDevices().size());
        assertEquals(0, mServiceManager.getPairedAndConnectedBtDevices().size());
    }

    public void testGetPairedAndConnectedBtDevicesWithOneConnectedDeviceByTwoProfiles() {
        BluetoothProfileListenerAdapter btProfileAdapter = getContext()
                .getLocalService(IBtManager.class)
                .getBtProfileAdapter();

        BluetoothDevice b2 = Mockito.mock(BluetoothDevice.class);
        Mockito.when(b2.isConnected()).thenReturn(true);
        Mockito.when(b2.getAddress()).thenReturn("00:00:00:00:00:22");

        Mockito.when(getContext().getBtAdapter().getBondedDevices()).then(i -> {
            BluetoothDevice b1 = Mockito.mock(BluetoothDevice.class);
            Mockito.when(b1.isConnected()).thenReturn(false);
            Mockito.when(b1.getAddress()).thenReturn("00:00:00:00:00:11");

            TreeSet<BluetoothDevice> devices = new TreeSet<>(
                    Comparator.comparing(BluetoothDevice::getAddress));

            devices.add(b1);
            devices.add(b2);

            return devices;
        });

        btProfileAdapter.getHeadsetListener().connect(b2);
        btProfileAdapter.getProfileListener(BluetoothProfile.A2DP_SINK).connect(b2);

        assertEquals(2, mServiceManager.getAvailableBluetoothDevices().size());
        assertEquals(1, mServiceManager.getPairedAndConnectedBtDevices().size());
    }

    public void testGetUsbConnectedDevices() {
        HashMap<String, UsbDevice> devices = new HashMap<>();
        devices.put("1", getDefaultUsbDevice());
        devices.put("2", getUsbDeviceWithCustomSerialNumber("0987654321"));
        UsbManager usb = Mockito.mock(UsbManager.class);
        Mockito.when(usb.getDeviceList()).thenReturn(devices);
        Mockito.doAnswer(i -> usb).when(getContext()).getAndroidService(UsbManager.class);

        List<UsbDevice> savedDevices = mServiceManager.getUsbConnectedDevices();

        assertEquals(2, savedDevices.size());
        assertEquals("1234567890", savedDevices.get(0).getSerialNumber());
        assertEquals("0987654321", savedDevices.get(1).getSerialNumber());
    }


    public void testSetDeviceCapabilityStateStandBy() {
        ConnectionManagementServiceImpl service = getService();
        service.createDevice();
        service.setCapabilityState(0, CAP_WIFI_ANDROIDAUTO, STANDBY);

        DeviceInformation di = service.getDeviceInformation(0);
        assertNotNull(di);
        assertEquals(STANDBY, di.getCapabilityState(CAP_WIFI_ANDROIDAUTO));
    }

    public void testSetCapability() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation info = service.createDevice();
        mServiceManager.setCapability(info.getId(), CAP_USB_IPOD);
        assertTrue(mServiceManager.getDeviceInformation(0).getCapabilities().contains(
                CAP_USB_IPOD));
    }

    public void testSetCapabilityError() {
        ConnectionManagementServiceImpl service = getService();
        service.createDevice();

        Mockito.when(getDeviceInformationManager()
                .setCapability(anyInt(), anyString(), anyBoolean()))
                .thenReturn(false);
        mServiceManager.setCapability(0, CAP_USB_IPOD);
        assertFalse(mServiceManager.getDeviceInformation(0).getCapabilities().contains(
                CAP_USB_IPOD));
    }

    public void testUnsetCapability() {
        ConnectionManagementServiceImpl service = getService();
        service.createDevice();
        mServiceManager.setCapability(0, CAP_USB_IPOD);
        assertTrue(mServiceManager.getDeviceInformation(0).getCapabilities().contains(
                CAP_USB_IPOD));
        mServiceManager.unsetCapability(0, CAP_USB_IPOD);
        assertFalse(mServiceManager.getDeviceInformation(0).getCapabilities().contains(
                CAP_USB_IPOD));
    }

    public void testRegisterListener() {
        MockCmsListener listener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(listener);
        mServiceManager.unregisterListener(listener);
    }

    public void testDisconnectBtDevicesByQuery() {
        mServiceManager.addBtDevice("Bt device 1", "00:00:00:00:00:01");
        mServiceManager.addBtDevice("Bt device 2", "00:00:00:00:00:02");
        mServiceManager.addBtDevice("Bt device 3", "00:00:00:00:00:03");
        mServiceManager.addBtDevice("Bt device 4", "00:00:00:00:00:04");
        mServiceManager.addBtDevice("Bt device 5", "00:00:00:00:00:05");
        mServiceManager.addBtDevice("Bt device 5", "dd");
        getService().createDevice();

        int profiles[] = {BluetoothProfile.A2DP_SINK, BluetoothProfile.HEADSET_CLIENT};
        createBtDevice("00:00:00:00:00:01", profiles);
        createBtDevice("00:00:00:00:00:02",
                new int[]{BluetoothProfile.PBAP_CLIENT});
        BluetoothDevice btDevice3 = createBtDevice("00:00:00:00:00:03", profiles);
        BluetoothDevice btDevice4 = createBtDevice("00:00:00:00:00:04",
                new int[]{BluetoothProfile.MAP_CLIENT, BluetoothProfile.PBAP_CLIENT});
        createBtDevice("00:00:00:00:00:05", profiles);

        checkProfiles(3, 3, 1, 2);

        DeviceQuery failQuerry = new DeviceQuery()
                .exclude(new DeviceQuery().eqBTMac(null));
        mServiceManager.disconnectBtDevicesByQuery(failQuerry, 0x10);
        checkProfiles(3, 3, 1, 2);

        DeviceQuery a2dpQuery = new DeviceQuery()
                .exclude(new DeviceQuery().eqBTMac(btDevice3.getAddress()));
        mServiceManager.disconnectBtDevicesByQuery(a2dpQuery, Constants.BT_PROFILE_A2DP);
        checkProfiles(1, 3, 1, 2);

        DeviceQuery hfpQuery = new DeviceQuery().exclude(new DeviceQuery().eqBTMac(null));
        mServiceManager.disconnectBtDevicesByQuery(hfpQuery, Constants.BT_PROFILE_HFP);
        checkProfiles(1, 0, 1, 2);

        DeviceQuery allFor4thDevice = new DeviceQuery().eqBTMac(btDevice4.getAddress());
        mServiceManager.disconnectBtDevicesByQuery(allFor4thDevice, Constants.BT_PROFILE_ALL);
        checkProfiles(1, 0, 0, 1);

        DeviceQuery allForAllDevices = new DeviceQuery().exclude(new DeviceQuery().eqBTMac(null));
        mServiceManager.disconnectBtDevicesByQuery(allForAllDevices, Constants.BT_PROFILE_ALL);
        checkProfiles(0, 0, 0, 0);
    }

    public void testDisconnectOtherBtDevices() {
        mBinder.addBtDevice("Bt device 1", "00:00:00:00:00:01");
        mBinder.addBtDevice("Bt device 2", "00:00:00:00:00:02");
        mBinder.addBtDevice("Bt device 3", "00:00:00:00:00:03");
        mBinder.addBtDevice("Bt device 4", "00:00:00:00:00:04");
        mBinder.addBtDevice("Bt device 5", "00:00:00:00:00:05");
        mBinder.addBtDevice("Bt device 5", "dd");
        mBinder.createDevice();

        int profiles[] = {BluetoothProfile.A2DP_SINK, BluetoothProfile.HEADSET_CLIENT};
        createBtDevice("00:00:00:00:00:01", profiles);
        createBtDevice("00:00:00:00:00:02",
                new int[]{BluetoothProfile.PBAP_CLIENT});
        createBtDevice("00:00:00:00:00:03", profiles);
        createBtDevice("00:00:00:00:00:04",
                new int[]{BluetoothProfile.MAP_CLIENT, BluetoothProfile.PBAP_CLIENT});
        createBtDevice("00:00:00:00:00:05", profiles);

        checkProfiles(3, 3, 1, 2);

        mServiceManager.disconnectOtherBtDevices("00:00:00:00:00:03 00:00:00:00:00:01");
        checkProfiles(2, 2, 1, 2);

        mServiceManager.disconnectOtherBtDevices("00:00:00:00:00:04");
        checkProfiles(0, 0, 1, 2);
    }

    public void testListenRfComm() {
        mServiceManager.listenRfcomm();
        Mockito.verify(mBinder, ONCE).listenRfcomm();
    }

    public void testSetupWifiAp5HgzIfWifiCannotBeEnable() {
        Mockito.when(getContext().getSystemProperty("debug.cms.softap")).thenReturn("always");

        WifiManager wifiManager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApState()).thenReturn(WIFI_AP_STATE_DISABLED);
        Mockito.when(wifiManager.isWifiApEnabled()).thenReturn(false);

        mServiceManager.setupWifiAp(Constants.WIFI_5HGZ_BAND);
    }

    public void testSwtichModeFlag() {
        mServiceManager.addBtDevice("name", "00:20:00:00:00:02");
        DeviceInformation di = mBinder.getDeviceInformation(0);
        di.setConnected(CONN_USB);
        di.setExtraData(USB_ID, "USB_ID");

        mServiceManager.setSwitchModeFlag(di.getId());
        assertTrue(mBinder.isRoleSwitch(di.getId()));

        mServiceManager.unsetSwitchModeFlag(di.getId());
        assertFalse(mBinder.isRoleSwitch(di.getId()));
    }

    public void testDisconnectOtherBtDevicesIfDevicesIsNull() {
        int profiles[] = {BluetoothProfile.A2DP_SINK, BluetoothProfile.HEADSET_CLIENT};
        BluetoothDevice btDevice1 = createBtDevice("00:00:00:00:01", profiles);
        BluetoothDevice btDevice2 = createBtDevice("00:00:00:00:02",
                new int[]{BluetoothProfile.PBAP_CLIENT});
        BluetoothDevice btDevice3 = createBtDevice("00:00:00:00:03", profiles);
        BluetoothDevice btDevice4 = createBtDevice("00:00:00:00:04",
                new int[]{BluetoothProfile.MAP_CLIENT, BluetoothProfile.PBAP_CLIENT});
        BluetoothDevice btDevice5 = createBtDevice("00:00:00:00:05", profiles);

        mBinder.addBtDevice("Bt device 1", btDevice1.getAddress());
        mBinder.addBtDevice("Bt device 2", btDevice2.getAddress());
        mBinder.addBtDevice("Bt device 3", btDevice3.getAddress());
        mBinder.addBtDevice("Bt device 4", btDevice4.getAddress());
        mBinder.addBtDevice("Bt device 5", btDevice5.getAddress());
        mBinder.addBtDevice("Bt device 5", "dd");
        mBinder.createDevice();

        checkProfiles(3, 3, 1, 2);
        mServiceManager.disconnectOtherBtDevices(null);
        checkProfiles(0, 0, 1, 2);
    }

    public void testMergeDevicesWithNullUsbDevice() {
        ConnectionManagementServiceImpl service = getService();
        service.addBtDevice("Bt device name", "AB:AB:AB:AB:AB:AB");

        service.setCapability(0, CAP_BT_PHONE);

        assertFalse(service.mergeDevices("AB:AB:AB:AB:AB:AB", 1));
        assertEquals(1, service.getDevices().size());
    }

    public void testMergeDevicesIfMacIsNull() {
        ConnectionManagementServiceImpl service = getService();
        service.addBtDevice("Bt device name", "AB:AB:AB:AB:AB:AB");

        service.setCapability(0, CAP_BT_PHONE);

        assertFalse(mServiceManager.mergeDevices(null, 1));
        assertEquals(1, service.getDevices().size());
    }

    public void testMergeDevicesIfMacIsInvalid() {
        ConnectionManagementServiceImpl service = getService();
        service.addBtDevice("Bt device name", "AB:AB:AB:AB:AB:AB");

        service.setCapability(0, CAP_BT_PHONE);

        assertFalse(mServiceManager.mergeDevices("AB:AB:AB:AB:AB:AB", 1));
        assertEquals(1, service.getDevices().size());
    }

    public void testRemoveDeviceException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder).removeDevice(anyInt());

        boolean result = mServiceManager.removeDevice(0);

        Mockito.verify(mBinder, ONCE).removeDevice(anyInt());
        assertFalse(result);
    }

    public void testAddBtDeviceException() {

        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .addBtDevice(anyString(), anyString());

        AddBtDeviceResult result = mServiceManager.addBtDevice("SomeName", "C4:98:80:8D:B5:9A");
        assertEquals(result.getResult(), AddBtDeviceResult.BT_DEVICE_RESULT_ERROR);

        Mockito.verify(mBinder, ONCE)
               .addBtDevice(anyString(), anyString());
    }

    public void testMergeDevicesException() {

        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .mergeDevices(anyString(), anyInt());
        boolean result = mServiceManager.mergeDevices("AB:AB:AB:AB:AB:AB", 0);
        assertFalse(result);
        Mockito.verify(mBinder, ONCE)
               .mergeDevices(anyString(),anyInt());
    }

    public void testSetCapabilityException() {
        getService().createDevice();
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder).setCapability(anyInt(), anyString());

        mServiceManager.setCapability(0, CAP_USB_IPOD);
        Mockito.verify(mBinder, ONCE).setCapability(anyInt(), anyString());
        assertFalse(mServiceManager.getDeviceInformation(0).getCapabilities().contains(
                CAP_USB_IPOD));
    }

    public void testListenRfcommException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder).listenRfcomm();

        mServiceManager.listenRfcomm();
        Mockito.verify(mBinder, ONCE).listenRfcomm();
    }

    public void testGetBluetoothOobInfoException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .getBluetoothOobInfo();

        BluetoothOobInfo oob = mServiceManager.getBluetoothOobInfo();
        assertNull(oob);
        Mockito.verify(mBinder, ONCE).getBluetoothOobInfo();
    }

    public void testGetBluetoothOobInfoIfInfoIsNull() {
        Mockito.doAnswer(i->null).when(mBinder).getBluetoothOobInfo();
        BluetoothOobInfo oob = mServiceManager.getBluetoothOobInfo();
        assertNull(oob);
    }

    public void testSetBluetoothOobInfoException() throws RemoteException {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .setBluetoothOobInfo(anyString(), anyString(), anyString(), anyInt());

        mServiceManager
                .setBluetoothOobInfo("name", "linkKey", "C4:98:80:8D:B5:9A", 3);

        BluetoothOobInfo oob = mServiceManager.getBluetoothOobInfo();
        assertEquals("MockAdapter", oob.getName());
        assertEquals("C4:98:80:8D:B5:9A", oob.getMacAddress());
        assertEquals(0, oob.getDeviceClass());
        Mockito.verify(mBinder, ONCE)
               .setBluetoothOobInfo(anyString(), anyString(), anyString(), anyInt());
    }

    public void testGetDevicesIfDevicesIsNull() {
        ConnectionManagementServiceImpl service = Mockito.spy(getService());
        Mockito.doAnswer(i-> null)
                .when(service)
                .getDevices();
        ConnectionManagementServiceManager.setBinder(service.asBinder());

        assertNotNull(mServiceManager.getDevices());
    }

    public void testGetDevicesException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder).getDevices();

        assertTrue(mServiceManager.getDevices().isEmpty());
        Mockito.verify( mBinder, ONCE).getDevices();
    }

    public void testGetAvailableBluetoothDevicesException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .getAvailableBluetoothDevices();

        assertEquals(0, mServiceManager.getAvailableBluetoothDevices().size());
        Mockito.verify(mBinder, ONCE).getAvailableBluetoothDevices();
    }

    public void testRegisterListenerException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .registerListener(any());

        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .unregisterListener(any());
        MockCmsListener listener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(listener);
        mServiceManager.unregisterListener(listener);

        Mockito.verify(mBinder, ONCE).registerListener(any());
        Mockito.verify(mBinder, ONCE).unregisterListener(any());

        assertTrue(listener.getStorage().isEmpty());
    }

    public void testGetPairedAndConnectedBtDevicesException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .getPairedAndConnectedBtDevices();

        assertEquals(0, mServiceManager.getPairedAndConnectedBtDevices().size());
        Mockito.verify(mBinder, ONCE).getPairedAndConnectedBtDevices();
    }

    public void testGetDeviceInformationException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .getDeviceInformation(anyInt());

        assertNull(mServiceManager.getDeviceInformation(0));
        Mockito.verify(mBinder, ONCE)
               .getDeviceInformation(anyInt());
    }

    public void testGetUsbConnectedDevicesException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .getUsbConnectedDevices();

        assertEquals(0, mServiceManager.getUsbConnectedDevices().size());

        Mockito.verify(mBinder, ONCE).getUsbConnectedDevices();
    }

    public void testUnsetCapabilityException() {
        mBinder.createDevice();
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .unsetCapability(anyInt(), anyString());

        mServiceManager.setCapability(0, CAP_USB_IPOD);
        mServiceManager.unsetCapability(0, CAP_USB_IPOD);
        assertTrue(mServiceManager
                .getDeviceInformation(0)
                .getCapabilities().contains(CAP_USB_IPOD));
        Mockito.verify(mBinder, ONCE).unsetCapability(anyInt(), anyString());
    }

    public void testSetupWifiApException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .setupWifiAp(anyInt());

        assertEquals(
                Constants.COMMUNICATION_WITH_BINDER_ERROR,
                mServiceManager.setupWifiAp(Constants.WIFI_5HGZ_BAND));

        Mockito.verify(mBinder, ONCE).setupWifiAp(anyInt());

    }

    public void testSetupWifiApWithModeException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
                .setupWifiApWithMode(anyInt(), anyString());

        assertEquals(
                Constants.COMMUNICATION_WITH_BINDER_ERROR,
                mServiceManager.setupWifiApWithMode(Constants.WIFI_5HGZ_BAND,
                        CAP_WIFI_ANDROIDAUTO));

        Mockito.verify(mBinder, ONCE)
                .setupWifiApWithMode(anyInt(), anyString());

    }

    public void testStartBluetoothServiceDiscovery() {
        Mockito.when(getContext().getBtAdapter().isEnabled()).thenReturn(true);

        mServiceManager.startBluetoothServiceDiscovery();
        Mockito.verify(mBinder, ONCE)
                .startBluetoothServiceDiscovery();
    }

    public void testStartBluetoothServiceDiscoveryException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder).startBluetoothServiceDiscovery();

        mServiceManager.startBluetoothServiceDiscovery();

        Mockito.verify(mBinder, ONCE)
               .startBluetoothServiceDiscovery();
    }

    public void testGetSupportedWirelessModesList() {
        int mode = mServiceManager.getSupportedWirelessModesList();
        assertEquals(WIFI_MODE_NONE |
                WIFI_CARPLAY_5GHZ |
                WIFI_CARPLAY_2_4GHZ |
                WIFI_ANDROID_AUTO_5GHZ | WIFI_ANDROID_AUTO_2_4_GHZ, mode);
    }

    public void testGetSupportedWirelessModesListException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder).getSupportedWirelessModesList();

        int mode = mServiceManager.getSupportedWirelessModesList();
        assertEquals(WIFI_MODE_NONE, mode);
        Mockito.verify(mBinder, ONCE).getSupportedWirelessModesList();
    }

    public void testSetExtraData() {
        DeviceInformation info = getService().createDevice();
        assertEquals(0, info.getExtraData().size());
        mServiceManager.setDeviceExtraData(0, Constants.DeviceInfoKey.BT_ADDRESS,
                "00:00:00:00:00:01");
        assertEquals(1, info.getExtraData().size());
        assertEquals("00:00:00:00:00:01",
                mServiceManager.getDeviceInformation(0)
                        .getExtraData(Constants.DeviceInfoKey.BT_ADDRESS));
    }

    public void testSetExtraDataIfMacIsNull() {
        DeviceInformation info = getService().createDevice();
        assertEquals(0, info.getExtraData().size());
        mServiceManager.setDeviceExtraData(info.getId(), Constants.DeviceInfoKey.BT_ADDRESS, null);
        assertEquals(0, info.getExtraData().size());
        assertNull(mServiceManager.getDeviceInformation(0)
                .getExtraData(Constants.DeviceInfoKey.BT_ADDRESS));
    }

    public void testSetExtraDataException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .setDeviceExtraData(anyInt(), anyString(), anyString());

        DeviceInformation info = getService().createDevice();
        assertEquals(0, info.getExtraData().size());
        mServiceManager.setDeviceExtraData(0, Constants.DeviceInfoKey.BT_ADDRESS,
                "00:00:00:00:00:01");
        Mockito.verify(mBinder, ONCE).setDeviceExtraData(anyInt(), anyString(), anyString());

        assertEquals(0, info.getExtraData().size());
        String mac = mServiceManager.getDeviceInformation(0)
                .getExtraData(Constants.DeviceInfoKey.BT_ADDRESS);
        assertNotSame("00:00:00:00:00:01", mac);
        assertNull(mac);
    }

    public void testClearLastActiveCapability() {
        DeviceInformation info = getService().createDevice();
        info.setLastActiveCapability(CAP_ANDROIDAUTO);

        assertEquals(CAP_ANDROIDAUTO,
                mServiceManager.getDeviceInformation(0).getLastActiveCapability());

        mServiceManager.clearLastActivedCapability(0);

        assertEquals(CAP_INVALID,
                mServiceManager.getDeviceInformation(0).getLastActiveCapability());
    }

    public void testClearLastActiveCapabilityException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .clearLastActivedCapability(anyInt());

        DeviceInformation info = getService().createDevice();
        info.setLastActiveCapability(CAP_ANDROIDAUTO);

        assertEquals(CAP_ANDROIDAUTO,
                mServiceManager.getDeviceInformation(0).getLastActiveCapability());
        mServiceManager.clearLastActivedCapability(0);
        assertEquals(CAP_ANDROIDAUTO,
                mServiceManager.getDeviceInformation(0).getLastActiveCapability());
        Mockito.verify(mBinder, ONCE)
               .clearLastActivedCapability(anyInt());
    }

    public void testGetUsbDeviceById() {
        HashMap<String, UsbDevice> devices = new HashMap<>();
        UsbDevice dev1 = Mockito.mock(UsbDevice.class);
        Mockito.when(dev1.getDeviceName()).thenReturn("test1");
        Mockito.when(dev1.getSerialNumber()).thenReturn("0123456789");
        Mockito.when(dev1.toString()).thenReturn("test usb device");
        UsbDevice dev2 = Mockito.mock(UsbDevice.class);
        Mockito.when(dev2.getDeviceName()).thenReturn("test2");
        Mockito.when(dev2.getSerialNumber()).thenReturn("0987654321");
        Mockito.when(dev2.toString()).thenReturn("test usb device 2");
        devices.put("1", dev1);
        devices.put("2", dev2);
        UsbManager usb = Mockito.mock(UsbManager.class);
        Mockito.when(usb.getDeviceList()).thenReturn(devices);
        Mockito.doAnswer(i -> usb).when(getContext()).getAndroidService(UsbManager.class);

        DeviceInformation info = getService().createDevice();
        mServiceManager.setDeviceExtraData(info.getId(), USB_ID,
                "0987654321");

        UsbDevice foundDevice = mServiceManager.getUsbDeviceById(info.getId());

        assertEquals("0987654321", foundDevice.getSerialNumber());
    }

    public void testGetUsbDeviceByIdException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when((mBinder))
          .getUsbDeviceById(anyInt());
        HashMap<String, UsbDevice> devices = new HashMap<>();
        devices.put("1", getDefaultUsbDevice());
        devices.put("2", getUsbDeviceWithCustomSerialNumber("0987654321"));
        UsbManager usb = Mockito.mock(UsbManager.class);
        Mockito.when(usb.getDeviceList()).thenReturn(devices);
        Mockito.doAnswer(i -> usb).when(getContext()).getSystemService(Context.USB_SERVICE);

        DeviceInformation info = getService().createDevice();
        mServiceManager.setDeviceExtraData(0, USB_ID, "0987654321");

        UsbDevice foundDevice = mServiceManager.getUsbDeviceById(info.getId());
        assertNull(foundDevice);
        Mockito.verify(mBinder, ONCE)
               .getUsbDeviceById(anyInt());
    }

    public void testForceCapabilityUpdate() {
        DeviceInformation info = getService().createDevice();
        MockCmsListener listener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(listener);
        getService().createDevice();
        assertFalse(listener.getStorage().contains("requestCapabilitiesUpdate"));
        mServiceManager.forceCapabilitiesUpdate(info.getId());
        assertTrue(listener.getStorage().contains("requestCapabilitiesUpdate"));
        assertEquals(info.getId(),
                listener.getStorage()
                        .getCallBackParameters("requestCapabilitiesUpdate")
                        .get(0));
        assertTrue(listener.getStorage().contains("notifyRequestCapabilitiesUpdateDone"));
        assertEquals(info.getId(), listener.getStorage()
                .getCallBackParameters("notifyRequestCapabilitiesUpdateDone")
                .get(0));
    }

    public void testForceCapabilityUpdateException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .forceCapabilitiesUpdate(anyInt());

        mBinder.createDevice();
        mServiceManager.forceCapabilitiesUpdate(0);
        Mockito.verify(mBinder, ONCE)
               .forceCapabilitiesUpdate(anyInt());
    }

    public void testGetLastActivedCapability() {
        DeviceInformation info = getService().createDevice();
        assertEquals(CAP_INVALID, mServiceManager.getLastActivedCapability(0));
        info.setLastActiveCapability(CAP_CARPLAY);
        assertEquals(CAP_CARPLAY, mServiceManager.getLastActivedCapability(0));
    }

    public void testGetLastActivedCapabilityException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .getLastActivedCapability(anyInt());

        DeviceInformation info = getService().createDevice();
        info.setLastActiveCapability(CAP_CARPLAY);

        assertEquals(CAP_INVALID, mServiceManager.getLastActivedCapability(0));
        Mockito.verify(mBinder, ONCE).getLastActivedCapability(anyInt());
    }

    public void testClearLastUsedDeviceId() {
        DeviceInformation info = getService().createDevice();
        info.setLastActiveCapability(CAP_CARPLAY);

        assertEquals(CAP_CARPLAY, mServiceManager.getLastActivedCapability(0));

        mServiceManager.clearLastUsedDeviceId(CAP_CARPLAY);

        assertEquals(CAP_INVALID, mServiceManager.getLastActivedCapability(0));
    }

    public void testClearLastUsedDeviceIdException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .clearLastUsedDeviceId(anyString());

        DeviceInformation info = getService().createDevice();
        info.setLastActiveCapability(CAP_CARPLAY);

        assertEquals(CAP_CARPLAY, mServiceManager.getLastActivedCapability(0));

        mServiceManager.clearLastUsedDeviceId(CAP_CARPLAY);
        Mockito.verify(mBinder, ONCE)
               .clearLastUsedDeviceId(Mockito.anyString());

        assertEquals(CAP_CARPLAY, mServiceManager.getLastActivedCapability(0));
    }

    public void testGetLastUsedDeviceId() {
        getService().createDevice();
        DeviceInformation info = getService().createDevice();
        getService().createDevice().setLastActiveCapability(CAP_CARPLAY);

        info.setLastActiveCapability(CAP_ANDROIDAUTO);
        assertEquals(1, mServiceManager.getLastUsedDeviceId(CAP_ANDROIDAUTO));
    }

    public void testGetLastUsedDeviceIdException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .getLastUsedDeviceId(anyString());

        getService().createDevice();
        DeviceInformation info = getService().createDevice();
        getService().createDevice().setLastActiveCapability(CAP_CARPLAY);

        info.setLastActiveCapability(CAP_ANDROIDAUTO);
        assertEquals(Constants.INVALID_DEVICE_ID,
                mServiceManager.getLastUsedDeviceId(CAP_ANDROIDAUTO));
        Mockito.verify(mBinder, ONCE)
               .getLastUsedDeviceId(anyString());
    }

    public void testGetDevicesByQuery() {
        ConnectionManagementServiceImpl service = getService();
        service.addBtDevice("Bt device 1", "00:00:00:00:00:01");
        service.addBtDevice("Bt device 2", "00:00:00:00:00:02");
        service.addBtDevice("Bt device 3", "00:00:00:00:00:03");
        service.addBtDevice("Bt device 4", "00:00:00:00:00:04");
        service.addBtDevice("Bt device 5", "00:00:00:00:00:05");


        int profiles[] = {BluetoothProfile.A2DP_SINK, BluetoothProfile.HEADSET_CLIENT};
        createBtDevice("00:00:00:00:00:01", profiles);
        createBtDevice("00:00:00:00:00:02",
                new int[]{BluetoothProfile.PBAP_CLIENT});
         createBtDevice("00:00:00:00:00:04",
                new int[]{BluetoothProfile.MAP_CLIENT, BluetoothProfile.PBAP_CLIENT});
        createBtDevice("00:00:00:00:00:05", profiles);
        BluetoothDevice btDevice3 = createBtDevice("00:00:00:00:00:03", profiles);

        DeviceQuery query = new DeviceQuery()
                .exclude(new DeviceQuery().eqBTMac(btDevice3.getAddress()));
        List<DeviceInformation> devices = mServiceManager.getDevicesByQuery(query);
        assertEquals(4, devices.size());
        assertEquals(0, devices.get(0).getId());
        assertEquals(1, devices.get(1).getId());
        assertEquals(3, devices.get(2).getId());
        assertEquals(4, devices.get(3).getId());
    }

    public void testGetDevicesByQueryException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .getDevicesByQuery(any());

        DeviceQuery query = new DeviceQuery();
        List<DeviceInformation> devices = mServiceManager.getDevicesByQuery(query);
        assertEquals(0, devices.size());
        Mockito.verify(mBinder, ONCE)
               .getDevicesByQuery(any());
        Mockito.verify(mBinder, never())
               .connectHfpDevice(any());
    }

    public void testConnectHfpDevice() {
        assertEquals(0, getContext()
                .getLocalService(IBtManager.class)
                .getBtProfileAdapter()
                .getHeadsetListener()
                .getConnectedDevices().size());
        mServiceManager.connectHfpDevice("C4:98:80:8D:B5:9A");

        assertEquals(1, getContext()
                .getLocalService(IBtManager.class)
                .getBtProfileAdapter()
                .getHeadsetListener()
                .getConnectedDevices().size());
    }

    public void testConnectHfpDeviceIfMacIsNull() {
        assertEquals(0, getContext()
                .getLocalService(IBtManager.class)
                .getBtProfileAdapter()
                .getHeadsetListener()
                .getConnectedDevices().size());
        mServiceManager.connectHfpDevice(null);

        assertEquals(0, getContext()
                .getLocalService(IBtManager.class)
                .getBtProfileAdapter()
                .getHeadsetListener()
                .getConnectedDevices().size());
    }

    public void testConnectHfpDeviceException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .connectHfpDevice(anyString());
        assertEquals(0, getContext()
                .getLocalService(IBtManager.class)
                .getBtProfileAdapter()
                .getHeadsetListener()
                .getConnectedDevices().size());
        mServiceManager.connectHfpDevice("C4:98:80:8D:B5:9A");
        Mockito.verify(mBinder, ONCE)
               .connectHfpDevice(anyString());

        assertEquals(0, getContext()
                .getLocalService(IBtManager.class)
                .getBtProfileAdapter()
                .getHeadsetListener()
                .getConnectedDevices().size());

    }

    public void testNotifyBluetoothPairingRequest() {
        MockCmsListener cmsListener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(cmsListener);
        assertFalse(cmsListener.getStorage().contains("notifyBluetoothPairingRequest"));
        mServiceManager.notifyBluetoothPairingRequest("C4:98:80:8D:B5:9A", "0985456");
        assertTrue(cmsListener.getStorage().contains("notifyBluetoothPairingRequest"));
        assertEquals("C4:98:80:8D:B5:9A",
                (String) cmsListener
                        .getStorage().
                                getCallBackParameters("notifyBluetoothPairingRequest")
                        .get(0));

        assertEquals("0985456",
                (String) cmsListener
                        .getStorage().
                                getCallBackParameters("notifyBluetoothPairingRequest")
                        .get(1));
    }

    public void testNotifyBluetoothPairingRequestIfMacIsNull() {
        MockCmsListener cmsListener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(cmsListener);
        assertFalse(cmsListener.getStorage().contains("notifyBluetoothPairingRequest"));
        mServiceManager.notifyBluetoothPairingRequest(null, "0985456");
        assertFalse(cmsListener.getStorage().contains("notifyBluetoothPairingRequest"));
    }

    public void testNotifyBluetoothPairingRequestIfMacIsInvalid() {
        MockCmsListener cmsListener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(cmsListener);
        assertFalse(cmsListener.getStorage().contains("notifyBluetoothPairingRequest"));
        mServiceManager.notifyBluetoothPairingRequest("C4:98:80:8D:B5:", "0985456");
        assertFalse(cmsListener.getStorage().contains("notifyBluetoothPairingRequest"));
    }

    public void testNotifyBluetoothPairingRequestException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .notifyBluetoothPairingRequest(anyString(), anyString());

        MockCmsListener cmsListener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(cmsListener);
        mServiceManager.notifyBluetoothPairingRequest("C4:98:80:8D:B5:9A", "0985456");
        assertFalse(cmsListener.getStorage().contains("notifyBluetoothPairingRequest"));
        Mockito.verify(mBinder, ONCE)
               .notifyBluetoothPairingRequest(anyString(), anyString());
    }

    public void testAcceptBluetoothPairingRequest() {
        MockCmsListener cmsListener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(cmsListener);
        assertFalse(cmsListener.getStorage().contains("notifyBluetoothPairingRequest"));
        mServiceManager.acceptBluetoothPairingRequest("C4:98:80:8D:B5:9A");
        assertTrue(
                cmsListener.getStorage().contains("notifyAboutSuccessfulBluetoothPairingRequest"));
        assertEquals("C4:98:80:8D:B5:9A", cmsListener
                .getStorage()
                .getCallBackParameters("notifyAboutSuccessfulBluetoothPairingRequest")
                .get(0));
    }

    public void testAcceptBluetoothPairingRequestIfMacIsNull() {
        MockCmsListener cmsListener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(cmsListener);
        assertFalse(cmsListener.getStorage().contains("notifyBluetoothPairingRequest"));
        mServiceManager.acceptBluetoothPairingRequest(null);
        assertFalse(
                cmsListener.getStorage().contains("notifyAboutSuccessfulBluetoothPairingRequest"));
    }

    public void testAcceptBluetoothPairingRequestIfMacInvalid() {
        MockCmsListener cmsListener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(cmsListener);
        assertFalse(cmsListener.getStorage().contains("notifyBluetoothPairingRequest"));
        mServiceManager.acceptBluetoothPairingRequest("C4:98:80:8D:B5:");
        assertFalse(
                cmsListener.getStorage().contains("notifyAboutSuccessfulBluetoothPairingRequest"));
    }

    public void testAcceptBluetoothPairingRequestException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .acceptBluetoothPairingRequest(anyString());

        MockCmsListener cmsListener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(cmsListener);
        mServiceManager.acceptBluetoothPairingRequest("C4:98:80:8D:B5:9A");
        Mockito.verify(mBinder, ONCE)
               .acceptBluetoothPairingRequest(anyString());
        assertFalse(cmsListener.getStorage().contains("notifyBluetoothPairingRequest"));
    }

    public void testTurnOnWirelessWithCb() throws RemoteException {
        int success = 2;
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);

        doAnswer(i -> {
            IConnectionManagementServiceCallback argument = i.getArgument(0);
            argument.onFinish(success);
            return null;
        }).when(binder).turnOnWireless(cb);

        ConnectionManagementServiceManager.setBinder(binder);
        ConnectionManagementServiceManager.getInstance().turnOnWireless(cb);

        verify(cb, times(1)).onFinish(success);
    }

    public void testTurnOnWirelessWithoutCb() throws RemoteException {
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);

        ConnectionManagementServiceManager.setBinder(binder);
        ConnectionManagementServiceManager.getInstance().turnOnWireless(null);

        verify(binder, times(1)).turnOnWireless(null);
    }

    public void testTurnOnWirelessWithNullBinderResult() throws RemoteException {
        int success = 2;
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);
        doAnswer(i -> null).when(binder).turnOnWireless(cb);

        doAnswer(i -> {
            IConnectionManagementServiceCallback argument = i.getArgument(0);
            argument.onFinish(success);
            return null;
        }).when(binder).turnOnWireless(null);

        ConnectionManagementServiceManager.setBinder(binder);
        ConnectionManagementServiceManager.getInstance().turnOnWireless(cb);

        verify(cb, never()).onFinish(success);
    }

    public void testTurnOnWirelessWithException() throws RemoteException {
        int success = 2;
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);
        doThrow(new RemoteException()).when(binder).turnOnWireless(cb);

        doAnswer(i -> {
            IConnectionManagementServiceCallback argument = i.getArgument(0);
            argument.onFinish(success);
            return null;
        }).when(binder).turnOnWireless(null);

        ConnectionManagementServiceManager.setBinder(binder);
        ConnectionManagementServiceManager.getInstance().turnOnWireless(cb);

        verify(cb, never()).onFinish(success);
    }

    public void testTurnOnException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .turnOnWireless(any());

        CmsCallback callback = new CmsCallback();
        mServiceManager.turnOnWireless(callback);
        Mockito.verify(mBinder, ONCE).turnOnWireless(any());
    }

    public void testTurnOffWirelessWithCb() throws RemoteException {
        int success = 2;
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);

        doAnswer(i -> {
            IConnectionManagementServiceCallback argument = i.getArgument(0);
            argument.onFinish(success);
            return null;
        }).when(binder).turnOffWireless(cb);

        ConnectionManagementServiceManager.setBinder(binder);
        ConnectionManagementServiceManager.getInstance().turnOffWireless(cb);

        verify(cb, ONCE).onFinish(success);
    }

    public void testTurnOffWirelessWithoutCb() throws RemoteException {
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);

        ConnectionManagementServiceManager.setBinder(binder);
        ConnectionManagementServiceManager.getInstance().turnOffWireless(null);

        verify(binder, ONCE).turnOffWireless(null);
    }

    public void testTurnOffBluetooth() throws RemoteException {
        int success = 2;
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);

        doAnswer(i -> {
            IConnectionManagementServiceCallback argument = i.getArgument(0);
            argument.onFinish(success);
            return null;
        }).when(binder).turnOffBluetooth(cb);

        ConnectionManagementServiceManager.setBinder(binder);
        ConnectionManagementServiceManager.getInstance().turnOffBluetooth(cb);

        verify(cb, ONCE).onFinish(success);
    }

    public void testTurnOffWirelessWithNullBinderResult() throws RemoteException {
        int success = 2;
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);
        doAnswer(i -> null).when(binder).turnOffWireless(cb);

        doAnswer(i -> {
            IConnectionManagementServiceCallback argument = i.getArgument(0);
            argument.onFinish(success);
            return null;
        }).when(binder).turnOffWireless(null);

        ConnectionManagementServiceManager.setBinder(binder);
        ConnectionManagementServiceManager.getInstance().turnOffWireless(cb);

        verify(cb, never()).onFinish(success);
    }

    public void testTurnOffWirelessWithException() throws RemoteException {
        int success = 2;
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);
        doThrow(new RemoteException()).when(binder).turnOffWireless(cb);

        doAnswer(i -> {
            IConnectionManagementServiceCallback argument = i.getArgument(0);
            argument.onFinish(success);
            return null;
        }).when(binder).turnOffWireless(null);

        ConnectionManagementServiceManager.setBinder(binder);
        ConnectionManagementServiceManager.getInstance().turnOffWireless(cb);

        verify(cb, never()).onFinish(success);
    }

    public void testSetBtVisibleForPairedAndConnected() {
        BtManagerImpl btAdapter = getContext().getBtAdapter();
        doAnswer(i -> true).when(btAdapter).isEnabled();
        doAnswer(i -> true).when(btAdapter).setScanMode(anyInt());
        MockCmsListener cmsListener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(cmsListener);
        assertFalse(cmsListener.getStorage().contains("notifyBtVisibleStatus"));
        mServiceManager.setBtVisibleForPairAndConnect("C4:98:80:8D:B5:9A", true);
        assertTrue(cmsListener.getStorage().contains("notifyBtVisibleStatus"));
        assertEquals(
                BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE,
                (int) cmsListener.getStorage().getCallBackParameters("notifyBtVisibleStatus").get(
                        0));
    }

    public void testSetBtVisibleForPairedAndConnectedIfIsVisibleFalse() {
        Mockito.when(getContext().getBtAdapter().setScanMode(anyInt())).thenReturn(true);
        MockCmsListener cmsListener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(cmsListener);
        assertFalse(cmsListener.getStorage().contains("notifyBtVisibleStatus"));
        mServiceManager.setBtVisibleForPairAndConnect("C4:98:80:8D:B5:9A", false);
        assertTrue(cmsListener.getStorage().contains("notifyBtVisibleStatus"));
        assertEquals(
                BluetoothAdapter.SCAN_MODE_NONE,
                (int) cmsListener.getStorage().getCallBackParameters("notifyBtVisibleStatus").get(
                        0));
    }

    public void testSetBtVisibleForPairedAndConnectedIfMacIsNull() {
        Mockito.when(getContext().getBtAdapter().setScanMode(anyInt())).thenReturn(true);
        MockCmsListener cmsListener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(cmsListener);
        assertFalse(cmsListener.getStorage().contains("notifyBtVisibleStatus"));
        mServiceManager.setBtVisibleForPairAndConnect(null, false);
        assertFalse(cmsListener.getStorage().contains("notifyBtVisibleStatus"));
    }

    public void testSetBtVisibleForPairedAndConnectedIfMacIsInvalid() {
        Mockito.when(getContext().getBtAdapter().setScanMode(anyInt())).thenReturn(true);
        MockCmsListener cmsListener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(cmsListener);
        assertFalse(cmsListener.getStorage().contains("notifyBtVisibleStatus"));
        mServiceManager.setBtVisibleForPairAndConnect("C4:98:80:8D:B5:", false);
        assertFalse(cmsListener.getStorage().contains("notifyBtVisibleStatus"));
    }

    public void testSetBtVisibleForPairedAndConnectedException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .setBtVisibleForPairAndConnect(anyString(), anyBoolean());

        MockCmsListener cmsListener = new MockCmsListener(new CallBackStorage());
        mServiceManager.registerListener(cmsListener);
        assertFalse(cmsListener.getStorage().contains("notifyBtVisibleStatus"));
        mServiceManager.setBtVisibleForPairAndConnect("C4:98:80:8D:B5:9A", true);
        assertFalse(cmsListener.getStorage().contains("notifyBtVisibleStatus"));

        Mockito.verify(mBinder, ONCE)
               .setBtVisibleForPairAndConnect(anyString(), anyBoolean() );
    }

    public void testResetWifiPasswordForProjection() {
        CmsCallback cb = new CmsCallback();
        mServiceManager.resetWifiPasswordForProjection(cb);
        assertEquals(0, cb.getResult());
    }

    public void testResetWifiPasswordForProjectionException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .resetWifiPasswordForProjection(any());


        CmsCallback cb = new CmsCallback();
        mServiceManager.resetWifiPasswordForProjection(cb);
        Mockito.verify(mBinder, ONCE)
               .resetWifiPasswordForProjection(any());
    }

    public void testResetWifiPasswordForProjectionDeprecated() {
        mServiceManager.resetWifiPasswordForProjection();

        Mockito.verify(mBinder, ONCE)
               .resetWifiPasswordForProjection(any());
        Mockito.verify(mBinder, ONCE)
                .resetWifiPasswordForProjection(any());
    }

    public void testGetSupportedWiFiChannels() {

        WifiManagerImpl mock = mock(WifiManagerImpl.class);
        when(getContext().getLocalService(IWifiManager.class)).thenReturn(mock);
        when(mock.getSupportedWiFiChannels(anyInt(), anyBoolean())).thenReturn(new int []{5});

        assertEquals(5,
                mServiceManager.getSupportedWiFiChannels(WIFI_CARPLAY_2_4GHZ, true)[0]);

    }

    public void testGetSupportedWiFiChannelsIfFilteredIsFalse() {
        int[] arr = mServiceManager.getSupportedWiFiChannels(WIFI_CARPLAY_2_4GHZ, false);
        assertEquals(3, arr.length);
    }

    public void testGetSupportedWiFiChannelsException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
                .getSupportedWiFiChannels(anyInt(), anyBoolean());

        assertEquals(0, mServiceManager.getSupportedWiFiChannels(WIFI_CARPLAY_2_4GHZ, true).length);
        Mockito.verify(mBinder, ONCE).getSupportedWiFiChannels(anyInt(), anyBoolean());

    }

    public void testRequestProjection() throws Exception {
        setMulithreadTest(true);
        ConnectionManagementServiceImpl service = getService();
        ConnectionManagementServiceManager.setBinder(service.asBinder());
        DeviceInformation device = service.createDevice();
        device.setState(TransitionState.CONNECTED_USB.toString());
        device.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);
        device.setCapability(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        device.setCapability(DeviceInformation.DeviceCapability.CAP_MTP);

        DeviceMirrorManager dmm = getDeviceMirrorManager();
        Mockito.when(dmm.connect(Mockito.any(DeviceMirrorDevice.class), Mockito.any(int.class)))
                .thenAnswer(i -> {
                    Object[] args = i.getArguments();
                    service.getDeviceMirrorListenerImpl().onStatusChanged(
                            (DeviceMirrorDevice) args[0],
                            DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal(),
                            0);
                    return true;
                });
        Mockito.when(dmm.disconnect(Mockito.any(DeviceMirrorDevice.class)))
                .thenAnswer(i -> {
                    Object[] args = i.getArguments();
                    service.getDeviceMirrorListenerImpl().onStatusChanged(
                            (DeviceMirrorDevice) args[0],
                            DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal(),
                            0);
                    return true;
                });


        final Semaphore requestProjectionLock = new Semaphore(1);
        requestProjectionLock.acquire(1);

        MockCmsCallback callback = new MockCmsCallback(null) {
            @Override
            public void finish(int i) {
                requestProjectionLock.release(1);
            }
        };

        new Thread(() -> mServiceManager.requestProjection(device.getId(),
                Constants.Events.EV_START_ANDROID_AUTO_FORCE,
                callback)).start();
        requestProjectionLock.acquire(1);
        assertEquals(ACTIVE, device.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(TransitionState.STARTED_ANDROID_AUTO.toString(), device.getState());

        mBinder.unsetSwitchModeFlag(device.getId());
        new Thread(() -> mServiceManager.requestProjection(device.getId(),
                Constants.Events.EV_STOP_ANDROID_AUTO_FORCE,
                callback)).start();
        requestProjectionLock.acquire(1);
        assertEquals(DISACTIVE, device.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(TransitionState.CONNECTED_USB.toString(), device.getState());
        assertEquals(DISACTIVE, device.getCapabilityState(CAP_MTP));
    }

    public void testRequestProjectionException() throws RemoteException {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .requestProjection(anyInt(), anyInt(), any());

        DeviceInformation device = mBinder.createDevice();
        device.setState(TransitionState.CONNECTED_USB.toString());
        device.setCapability(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);

        MockCmsCallback callback = new MockCmsCallback(null) {
            @Override
            public void finish(int i) {
            }
        };
        assertTrue(device.getCapabilities().contains(CAP_ANDROIDAUTO));
        assertEquals(TransitionState.CONNECTED_USB.toString(), device.getState());

        mServiceManager.requestProjection(device.getId(),
                Constants.Events.EV_STOP_ANDROID_AUTO_FORCE,
                callback);

        Mockito.verify(mBinder, ONCE)
                .requestProjection(anyInt(), anyInt(), any());

        assertTrue(device.getCapabilities().contains(CAP_ANDROIDAUTO));
        assertEquals(TransitionState.CONNECTED_USB.toString(), device.getState());
    }

    public void testRegisterService() {
        assertEquals(Constants.REGISTER_SERVICE_SUCCESSFULLY,
                mServiceManager.registerService(Constants.InteractionServiceIdentificator
                .DEVICE_MIRROR_MANAGER, new Binder()));

        Mockito.verify(mBinder, ONCE)
                .registerService(anyInt(), any());
    }

    public void testRegisterServiceException() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder)
          .registerService(anyInt(), any());

        assertEquals(Constants.REGISTER_SERVICE_FAILED,
                mServiceManager.registerService(Constants.InteractionServiceIdentificator
                .DEVICE_MANAGER, null));
        assertEquals(Constants.REGISTER_SERVICE_FAILED,
                mServiceManager.registerService(-1, null));

        Mockito.verify(mBinder, times(2))
                .registerService(anyInt(), any());
    }

    public void testChangedCapabilityNotification() {
        DeviceInformation info = mBinder.createDevice();
        info.setCapability(CAP_ANDROIDAUTO);

        IConnectionManagementServiceListener l = mock(IConnectionManagementServiceListener.class);
        when(l.asBinder()).thenReturn(mock(Binder.class));
        mBinder.registerListener(l);

        int result = mServiceManager.changeCapability(0, CAP_ANDROIDAUTO, "");
        assertEquals(Constants.SUCCESS_STATUS, result);

        result = mServiceManager.changeCapability(0, CAP_MTP, "");
        assertEquals(Constants.SUCCESS_STATUS, result);

        result = mServiceManager.changeCapability(0, "", CAP_MTP);
        assertEquals(Constants.SUCCESS_STATUS, result);

        result = mServiceManager.changeCapability(0, CAP_MTP, CAP_MTP);
        assertEquals(Constants.SUCCESS_STATUS, result);
    }

    public void testChangeCapabilityForSet() {
        DeviceInformation info = mBinder.createDevice();
        info.setCapability(CAP_ANDROIDAUTO);
        int result = mServiceManager.changeCapability(info.getId(), CAP_ANDROIDAUTO + " " + CAP_MTP, "");

        assertEquals(Constants.SUCCESS_STATUS, result);
        assertTrue(info.getCapabilities().contains(CAP_ANDROIDAUTO));
        assertTrue(info.getCapabilities().contains(CAP_MTP));
    }

    public void testChangeCapabilityForUnset() {
        DeviceInformation info = mBinder.createDevice();
        info.setCapability(CAP_ANDROIDAUTO);
        int result = mServiceManager.changeCapability(info.getId(), "", CAP_ANDROIDAUTO + " " + CAP_MTP);

        assertEquals(Constants.SUCCESS_STATUS, result);
        assertTrue(info.getCapabilities().isEmpty());
    }

    public void testChangeCapabilityForSameCapsForSetAndUnset() {
        DeviceInformation info = mBinder.createDevice();
        String capabilities = CAP_ANDROIDAUTO + " " + CAP_MTP;
        int result = mServiceManager.changeCapability(info.getId(), capabilities, capabilities);

        assertEquals(Constants.SUCCESS_STATUS, result);

        assertTrue(info.getCapabilities().contains(CAP_ANDROIDAUTO));
        assertTrue(info.getCapabilities().contains(CAP_MTP));
    }

    public void testChangeCapabilityDuringCommunicationError() {
        Mockito.doAnswer(i -> {
            throw new RemoteException("Test");
        }).when(mBinder).changeCapability(anyInt(), anyString(), anyString());

        int result = mServiceManager.changeCapability(0, CAP_ANDROIDAUTO, CAP_MTP);
        assertEquals(Constants.COMMUNICATION_WITH_BINDER_ERROR, result);
    }

    public void testGetMediaHubDescriptors() throws Exception {
        MediaHubDescriptor m = new MediaHubDescriptor("",
                Usb.USB1,
                Location.REAR,
                GroupMode.NORMAL,
                1111,
                2222,
                20);
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);
        doAnswer(i -> Collections.singletonList(m)).when(binder).getMediaHubDescriptors();

        ConnectionManagementServiceManager.setBinder(binder);
        List<MediaHubDescriptor> descriptors = ConnectionManagementServiceManager
                .getInstance()
                .getMediaHubDescriptors();

        assertEquals(1, descriptors.size());
        MediaHubDescriptor result = descriptors.get(0);
        assertEquals(20, result.getPort());
        assertEquals(Usb.USB1, result.getUsb());
        assertEquals(Location.REAR, result.getLocation());
        assertEquals("", result.getPathEntryMatcher());
    }

    public void testGetMediaHubDescriptorsWithNullBinderResult() throws Exception {
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);
        doAnswer(i -> null).when(binder).getMediaHubDescriptors();

        ConnectionManagementServiceManager.setBinder(binder);
        List<MediaHubDescriptor> descriptors = ConnectionManagementServiceManager
                .getInstance()
                .getMediaHubDescriptors();

        assertTrue(descriptors.isEmpty());
    }

    public void testGetMediaHubDescriptorsWithException() throws Exception {
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);
        doThrow(RemoteException.class).when(binder).getMediaHubDescriptors();

        ConnectionManagementServiceManager.setBinder(binder);
        List<MediaHubDescriptor> descriptors = ConnectionManagementServiceManager
                .getInstance()
                .getMediaHubDescriptors();

        assertTrue(descriptors.isEmpty());
    }

    public void testSetMediaHubGroupMode() throws RemoteException {
        MediaHubDescriptor m = new MediaHubDescriptor("",
                Usb.USB1,
                Location.REAR,
                GroupMode.NORMAL,
                1111,
                2222,
                20);
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);
        doAnswer(i -> {
            m.setGroupMode(1);
            return true;
        }).when(binder).setUsbGroupMode(1, 1);

        ConnectionManagementServiceManager.setBinder(binder);
        ConnectionManagementServiceManager
                .getInstance()
                .setUsbGroupMode(1, 1);
        assertEquals(1, m.getGroupMode());
    }

    public void testSetMediaHubGroupModeWithException() throws RemoteException {
        MediaHubDescriptor m = new MediaHubDescriptor("",
                Usb.USB1,
                Location.REAR,
                GroupMode.UNKNOWN,
                1111,
                2222,
                20);
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);
        doThrow(RemoteException.class).when(binder).setUsbGroupMode(1, 1);
        ConnectionManagementServiceManager.setBinder(binder);
        ConnectionManagementServiceManager
                .getInstance()
                .setUsbGroupMode(1, 1);
        assertEquals(-1, m.getGroupMode());
    }

    public void testGetMediaHubGroupMode() throws RemoteException {
        MediaHubDescriptor m = new MediaHubDescriptor("",
                Usb.USB1,
                Location.REAR,
                GroupMode.NORMAL,
                1111,
                2222,
                20);
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);
        doAnswer(i -> m.getGroupMode()).when(binder).getUsbGroupMode(1);
        ConnectionManagementServiceManager.setBinder(binder);
        int groupMode = ConnectionManagementServiceManager
                .getInstance()
                .getUsbGroupMode(1);
        assertEquals(groupMode, m.getGroupMode());
    }

    public void testGetMediaHubGroupModeWithException() throws RemoteException {
        MediaHubDescriptor m = new MediaHubDescriptor("",
                Usb.USB1,
                Location.REAR,
                GroupMode.UNKNOWN,
                1111,
                2222,
                20);
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);
        doThrow(RemoteException.class).when(binder).getUsbGroupMode(anyInt());
        ConnectionManagementServiceManager.setBinder(binder);
        int groupMode = ConnectionManagementServiceManager
                .getInstance()
                .getUsbGroupMode(1);
        assertEquals(-1, m.getGroupMode());
    }

    public void testGetApInterfaceNamen() {
        String interfaceName = mServiceManager.getApInterfaceName();
        assertEquals("wlan1", interfaceName);
    }

    public void testTurnOffBluetoothWithNullCallback() throws RemoteException {
        IConnectionManagementService.Stub binder = mock(IConnectionManagementService.Stub.class);
        ConnectionManagementServiceManager.setBinder(binder);
        mServiceManager = ConnectionManagementServiceManager.getInstance();

        boolean result = mServiceManager.turnOffBluetooth(null);
        assertTrue(result);

        doThrow(RemoteException.class).when(binder).turnOffBluetooth(any());
        result = mServiceManager.turnOffBluetooth(null);
        assertFalse(result);
    }

    public void testCancelActivatingProjectionWithDisconnect() {

        ConnectionManagementServiceImpl service = getService();
        LockableCmsCallback cb = spy(new LockableCmsCallback() {
            @Override
            public void onFinish(int i) {
                assertEquals(FAILURE_STATUS, i);
            }
        });

        Mockito.doReturn(true).when(getDeviceMirrorManager())
                .connect(any(DeviceMirrorDevice.class), any(int.class));
        DeviceInformation device = service.createDevice();

        device.setCapabilityState(DeviceInformation.DeviceCapability.CAP_CARPLAY, ACTIVE);
        device.setExtraData(PROJECTION_START, "PROJECTION_START");
        device.setExtraData(PROJECTION_STOP, null);
        service.requestProjectionInternal(device.getId(),
                TransitionEvent.EV_START_CARPLAY_FORCE.getEvent(), cb);

        service.cancelActivatingProjection();

        DeviceMirrorDevice mirrorDevice = new DeviceMirrorDevice();
        mirrorDevice.setDeviceId(device.getId());
        service.getDeviceMirrorListenerImpl().onStatusChanged(mirrorDevice,
                LINK_STATUS_ACTIVATED.ordinal(), 0);
        verify(getDeviceMirrorManager()).disconnect(any(DeviceMirrorDevice.class));
    }

    public void testCancelActivatingProjectionNoDisconnect() {
        ConnectionManagementServiceImpl service = getService();
        LockableCmsCallback cb = spy(new LockableCmsCallback() {
            @Override
            public void onFinish(int i) {
                assertEquals(FAILURE_STATUS, i);
            }
        });

        Mockito.doReturn(true).when(getDeviceMirrorManager())
                .connect(any(DeviceMirrorDevice.class), any(int.class));
        DeviceInformation device = service.createDevice();

        device.setCapabilityState(DeviceInformation.DeviceCapability.CAP_CARPLAY, ACTIVE);
        device.setExtraData(PROJECTION_START, "PROJECTION_START");
        device.setExtraData(PROJECTION_STOP, null);
        service.requestProjectionInternal(device.getId(),
                TransitionEvent.EV_START_CARPLAY_FORCE.getEvent(), cb);

        service.cancelActivatingProjection();

        DeviceMirrorDevice mirrorDevice = new DeviceMirrorDevice();
        mirrorDevice.setDeviceId(device.getId());
        service.getDeviceMirrorListenerImpl().onStatusChanged(mirrorDevice,
                LINK_STATUS_DEACTIVATED.ordinal(), 0);
        verify(getDeviceMirrorManager(), times(0)).disconnect(any(DeviceMirrorDevice.class));
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();

        mockBluetoothManagerService(null);

        mBinder = spy(getService());
        ConnectionManagementServiceManager.setBinder(mBinder);
        mServiceManager = ConnectionManagementServiceManager.getInstance();
    }

}
