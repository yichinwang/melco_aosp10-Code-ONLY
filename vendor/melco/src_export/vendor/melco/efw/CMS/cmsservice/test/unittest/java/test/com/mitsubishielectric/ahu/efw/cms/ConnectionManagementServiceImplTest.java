/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static android.bluetooth.BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE;

import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorMode;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorStatus;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorType;
import static com.mitsubishielectric.ahu.efw.cms.CmsActionBroadcastReceiver.BLUETOOTH_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager.TO_REMOVE;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_PREF;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.RETRIEVE_WLAN_TIME_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.WLAN_DRIVER_PATH_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.WLAN_DRIVER_TIMEOUT_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult.BT_DEVICE_RESULT_DEVICE_CREATED;
import static com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult.BT_DEVICE_RESULT_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ACCESS_MELCO_CMS_WIFI;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_A2DP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_BT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_HFP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.BT_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.PROJECTION_START;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.PROJECTION_STOP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDPRODUCT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDVENDOR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_NCM_IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.FAILURE_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.INVALID_DEVICE_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.InteractionServiceIdentificator.DEVICE_MIRROR_MANAGER;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ON_APP_STOP_HAS_BEEN_CALLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.SUCCESS_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_MODE_NONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.STATUS_ONHOLD_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ADAPTER_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_BT_AUDIO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_BT_PHONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_INVALID;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_MTP;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_USB_IPOD;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISPOSING;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.STANDBY;
import static com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo.FLAG_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_ALL;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.GroupMode;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.Location;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.IBluetooth;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Binder;
import android.os.DeadObjectException;
import android.os.IBinder;
import android.os.Message;
import android.os.RemoteException;
import android.os.UserHandle;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorManager;
import com.mitsubishielectric.ahu.efw.cms.android.CmsUEventObserver;
import com.mitsubishielectric.ahu.efw.cms.broadcastreceiver.CmsBroadcastReceiver;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothProfileListenerAdapter;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.btmanager.IBtManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.CallBackStorage;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsCallback;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContext;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsImpl;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsListener;
import com.mitsubishielectric.ahu.efw.cms.service.IVehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleLine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.InternalMHDescriptor;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.SuspendRetriever;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbDescriptor;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.AddBtDeviceResult;
import com.mitsubishielectric.ahu.efw.lib.cms.BluetoothOobInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.LogCMS;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor.Usb;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;

import org.junit.Assert;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class ConnectionManagementServiceImplTest extends BaseLogCompareTest {

    public void testRequestProjection() throws Exception {
        setMulithreadTest(true);
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        device.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);
        device.setState(TransitionState.CONNECTED_USB.toString());
        device.setCapability(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);
        device.setCapability(DeviceInformation.DeviceCapability.CAP_MTP);

        DeviceMirrorManager dmm = getDeviceMirrorManager();
        mockDmmConnect(service, dmm);
        mockDmmDisconnect(service, dmm);

        final Semaphore requestProjectionLock = new Semaphore(1);
        requestProjectionLock.acquire(1);

        MockCmsCallback callback = new MockCmsCallback(null) {
            @Override
            public void finish(int i) {
                requestProjectionLock.release(1);
            }
        };

        new Thread(() -> service.requestProjection(device.getId(),
                Constants.Events.EV_START_ANDROID_AUTO_FORCE,
                callback)).start();
        requestProjectionLock.acquire(1);
        assertEquals(ACTIVE, device.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(TransitionState.STARTED_ANDROID_AUTO.toString(), device.getState());

        getService().unsetSwitchModeFlag(device.getId());
        new Thread(() -> service.requestProjection(device.getId(),
                Constants.Events.EV_STOP_ANDROID_AUTO_FORCE,
                callback)).start();
        requestProjectionLock.acquire(1);
        assertEquals(DISACTIVE, device.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(TransitionState.CONNECTED_USB.toString(), device.getState());

        // Required for extra debug
        //
        // checkResult("ConnectionManagementServiceImpl/testRequestProjection.log");
    }




    public void testRequestProjectionStartWithRequiredDeviceButWithWrongCapability()
            throws InterruptedException {
        setMulithreadTest(true);
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        device.setState(TransitionState.CONNECTED_USB.toString());
        device.setCapability(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);

        final Semaphore requestProjectionLock = new Semaphore(1);
        DeviceMirrorManager dmm = getDeviceMirrorManager();
        Mockito.when(dmm.connect(Mockito.any(DeviceMirrorDevice.class), Mockito.any(int.class)))
                .thenAnswer(i -> {
                    Object[] args = i.getArguments();

                    DeviceMirrorDevice linkDevice = (DeviceMirrorDevice) args[0];
                    linkDevice.setLinkType(DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber());

                    service.getDeviceMirrorListenerImpl().onStatusChanged(
                            linkDevice,
                            DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal(),
                            0);
                    requestProjectionLock.release(1);
                    return true;
                });


        requestProjectionLock.acquire(1);

        new Thread(() -> service.requestProjection(device.getId(),
                Constants.Events.EV_START_ANDROID_AUTO_FORCE,
                null)).start();
        requestProjectionLock.acquire(1);

        assertEquals(STANDBY, device.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(CAP_ANDROIDAUTO, device.getExtraData(PROJECTION_START));
    }

    public void testRequestProjectionStartWithUnexpectedStandByCall()
            throws InterruptedException {
        setMulithreadTest(true);
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        device.setState(TransitionState.CONNECTED_USB.toString());
        device.setCapability(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);

        final Semaphore requestProjectionLock = new Semaphore(1);
        DeviceMirrorManager dmm = getDeviceMirrorManager();
        Mockito.when(dmm.connect(Mockito.any(DeviceMirrorDevice.class), anyInt()))
                .thenAnswer(i -> {
                    Object[] args = i.getArguments();

                    DeviceMirrorDevice linkDevice = (DeviceMirrorDevice) args[0];
                    service.getDeviceMirrorListenerImpl().onStatusChanged(
                            linkDevice,
                            DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal(),
                            1);
                    requestProjectionLock.release(1);
                    return true;
                });


        requestProjectionLock.acquire(1);

        new Thread(() -> service.requestProjection(device.getId(),
                Constants.Events.EV_START_ANDROID_AUTO_FORCE,
                null)).start();
        requestProjectionLock.acquire(1);

        assertEquals(STANDBY, device.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(CAP_ANDROIDAUTO, device.getExtraData(PROJECTION_START));
        assertNull(device.getExtraData(PROJECTION_STOP));

        service.setCapabilityState(device.getId(), CAP_ANDROIDAUTO, STANDBY);

        assertEquals(STANDBY, device.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(CAP_ANDROIDAUTO, device.getExtraData(PROJECTION_START));
        assertNull(device.getExtraData(PROJECTION_STOP));
    }

    public void testRequestProjectionStartWithProjectionStopForAnotherDevice()
            throws InterruptedException {
        setMulithreadTest(true);
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        DeviceInformation device2 = service.createDevice();
        device.setState(TransitionState.CONNECTED_USB.toString());
        device.setCapability(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);

        final Semaphore requestProjectionLock = new Semaphore(1);
        DeviceMirrorManager dmm = getDeviceMirrorManager();
        Mockito.when(dmm.connect(Mockito.any(DeviceMirrorDevice.class), anyInt()))
                .thenAnswer(i -> {
                    Object[] args = i.getArguments();

                    DeviceMirrorDevice linkDevice = (DeviceMirrorDevice) args[0];
                    service.getDeviceMirrorListenerImpl().onStatusChanged(
                            linkDevice,
                            DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal(),
                            1);
                    requestProjectionLock.release(1);
                    return true;
                });


        requestProjectionLock.acquire(1);

        new Thread(() -> service.requestProjection(device.getId(),
                Constants.Events.EV_START_ANDROID_AUTO_FORCE,
                null)).start();
        requestProjectionLock.acquire(1);

        assertEquals(STANDBY, device.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(CAP_ANDROIDAUTO, device.getExtraData(PROJECTION_START));
        assertNull(device.getExtraData(PROJECTION_STOP));

        service.setCapabilityState(device2.getId(), CAP_ANDROIDAUTO, ACTIVE);

        assertEquals(STANDBY, device.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(CAP_ANDROIDAUTO, device.getExtraData(PROJECTION_START));
        assertNull(device.getExtraData(PROJECTION_STOP));
    }

    public void testRequestProjectionStartWithWrongDeviceDuringOnStatusChanged()
            throws InterruptedException {
        setMulithreadTest(true);
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        device.setState(TransitionState.CONNECTED_USB.toString());
        device.setCapability(DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO);

        final Semaphore requestProjectionLock = new Semaphore(1);
        DeviceMirrorManager dmm = getDeviceMirrorManager();
        Mockito.when(dmm.connect(Mockito.any(DeviceMirrorDevice.class), anyInt()))
                .thenAnswer(i -> {
                    Object[] args = i.getArguments();

                    DeviceMirrorDevice linkDevice = (DeviceMirrorDevice) args[0];
                    linkDevice.setDeviceId(linkDevice.getDeviceId() + 1);
                    service.getDeviceMirrorListenerImpl().onStatusChanged(
                            linkDevice,
                            DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal(),
                            1);
                    requestProjectionLock.release(1);
                    return true;
                });


        requestProjectionLock.acquire(1);

        new Thread(() -> service.requestProjection(device.getId(),
                Constants.Events.EV_START_ANDROID_AUTO_FORCE,
                null)).start();
        requestProjectionLock.acquire(1);

        assertEquals(STANDBY, device.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(CAP_ANDROIDAUTO, device.getExtraData(PROJECTION_START));
        assertNull(device.getExtraData(PROJECTION_STOP));
    }

    public void testRequestProjectionStartWithUnexpectedDisposingCall()
            throws InterruptedException {
        setMulithreadTest(true);
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        device.setCapability(CAP_ANDROIDAUTO);
        device.setState(TransitionState.STARTED_ANDROID_AUTO.toString());
        device.setCapabilityState(CAP_ANDROIDAUTO, ACTIVE);

        final Semaphore requestProjectionLock = new Semaphore(1);
        DeviceMirrorManager dmm = getDeviceMirrorManager();
        Mockito.when(dmm.disconnect(Mockito.any(DeviceMirrorDevice.class)))
                .thenAnswer(i -> {
                    Object[] args = i.getArguments();

                    DeviceMirrorDevice linkDevice = (DeviceMirrorDevice) args[0];
                    service.getDeviceMirrorListenerImpl().onStatusChanged(
                            linkDevice,
                            DeviceMirrorStatus.LINK_STATUS_DEACTIVATING.ordinal(),
                            1);
                    requestProjectionLock.release(1);
                    return true;
                });


        requestProjectionLock.acquire(1);

        new Thread(() -> service.requestProjection(device.getId(),
                Constants.Events.EV_STOP_ANDROID_AUTO_FORCE,
                null)).start();
        requestProjectionLock.acquire(1);

        assertEquals(DISPOSING, device.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(CAP_ANDROIDAUTO, device.getExtraData(PROJECTION_STOP));
        assertNull(device.getExtraData(PROJECTION_START));

        service.setCapabilityState(device.getId(), CAP_ANDROIDAUTO, DISPOSING);

        assertEquals(DISPOSING, device.getCapabilityState(CAP_ANDROIDAUTO));
        assertEquals(CAP_ANDROIDAUTO, device.getExtraData(PROJECTION_STOP));
        assertNull(device.getExtraData(PROJECTION_START));
    }

    public void testSetCapStateIfProjectionIsNotInStandByState() {
        DeviceInformation device = getService().createDevice();
        getService().setCapabilityState(device.getId(), CAP_ANDROIDAUTO, ACTIVE);
    }

    public void testRequestProjectionReceiveWrongDeviceIdStatus() throws Exception {
        setMulithreadTest(true);
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        device.setState(TransitionState.CONNECTED_USB.toString());
        device.setCapability(DeviceInformation.DeviceCapability.CAP_CARPLAY);

        DeviceMirrorManager dmm = getDeviceMirrorManager();

        mockDmmConnect(service, dmm);

        final Semaphore requestProjectionLock = new Semaphore(1);
        requestProjectionLock.acquire(1);

        MockCmsCallback callback = new MockCmsCallback(null) {
            @Override
            public void finish(int i) {
                requestProjectionLock.release(1);
            }
        };

        new Thread(() -> service.requestProjection(device.getId(),
                Constants.Events.EV_START_CARPLAY_FORCE,
                callback)).start();
        requestProjectionLock.acquire(1);
        assertEquals(ACTIVE, device.getCapabilityState(CAP_CARPLAY));
        assertEquals(TransitionState.STARTED_CARPLAY.toString(), device.getState());
    }

    public void testSetCapabilityStateStoppingWoStatusChange() {
        setMulithreadTest(true);
        when(((WifiManager) getContext().getSystemService(Context.WIFI_SERVICE)).setWifiEnabled(
                anyBoolean())).thenReturn(true);
        LockableCmsCallback cb = spy(new LockableCmsCallback());

        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();

        device.setCapability(CAP_WIFI_CARPLAY);
        device.setExtraData(BT_ADDRESS, "00:00:00:00:00:00");
        device.setCapabilityState(CAP_WIFI_CARPLAY, ACTIVE);
        device.setState(TransitionState.STARTED_WIFI5_CARPLAY.toString());

        DeviceMirrorManager dmm = getDeviceMirrorManager();
        Mockito.when(dmm.disconnect(Mockito.any(DeviceMirrorDevice.class))).thenAnswer(i -> {
            getService().forceResetProjectionCallback();
            return true;
        });

        new Thread(() -> service.requestProjection(device.getId(),
                Constants.Events.EV_STOP_WIFI_CARPLAY_FORCE,
                cb)).start();

        assertEquals(SUCCESS_STATUS, cb.getResult(10));

        assertEquals(DISACTIVE, device.getCapabilityState(CAP_WIFI_CARPLAY));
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

        assertEquals(2, getService().getAvailableBluetoothDevices().size());
        assertEquals(1, getService().getPairedAndConnectedBtDevices().size());
    }

    public void testGetPairedAndConnectedBtDevicesWithAllBondedDevicesConnected() {
        Mockito.when(getContext().getBtAdapter().getBondedDevices()).then(i -> {
            BluetoothDevice b1 = Mockito.mock(BluetoothDevice.class);
            Mockito.when(b1.isConnected()).thenReturn(true);
            Mockito.when(b1.getAddress()).thenReturn("00:00:00:00:00:11");

            BluetoothDevice b2 = Mockito.mock(BluetoothDevice.class);
            Mockito.when(b2.isConnected()).thenReturn(true);
            Mockito.when(b2.getAddress()).thenReturn("00:00:00:00:00:22");

            TreeSet<BluetoothDevice> devices = new TreeSet<>(
                    Comparator.comparing(BluetoothDevice::getAddress));

            devices.add(b1);
            devices.add(b2);

            return devices;
        });

        assertEquals(2, getService().getAvailableBluetoothDevices().size());
        assertEquals(2, getService().getPairedAndConnectedBtDevices().size());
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

        assertEquals(2, getService().getAvailableBluetoothDevices().size());
        assertEquals(0, getService().getPairedAndConnectedBtDevices().size());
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

        assertEquals(2, getService().getAvailableBluetoothDevices().size());
        assertEquals(1, getService().getPairedAndConnectedBtDevices().size());
    }

    public void testSetDeviceCapabilityStateActive() throws Exception {
        ConnectionManagementServiceImpl service = getService();
        service.createDevice();
        service.setCapabilityState(0, CAP_CARPLAY, ACTIVE);

        DeviceInformation di = service.getDeviceInformation(0);
        assertNotNull(di);
        assertEquals(ACTIVE, di.getCapabilityState(CAP_CARPLAY));
    }

    public void testSetCapabilityStateStoppingWithDisposing() throws Exception {
        setMulithreadTest(true);
        when(((WifiManager) getContext().getSystemService(Context.WIFI_SERVICE)).setWifiEnabled(
                anyBoolean())).thenReturn(true);

        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();

        device.setCapability(CAP_WIFI_CARPLAY);
        device.setExtraData(BT_ADDRESS, "00:00:00:00:00:00");
        device.setCapabilityState(CAP_WIFI_CARPLAY, ACTIVE);
        device.setState(TransitionState.STARTED_WIFI5_CARPLAY.toString());

        DeviceMirrorManager dmm = getDeviceMirrorManager();
        Semaphore s = new Semaphore(1);
        Mockito.when(dmm.disconnect(Mockito.any(DeviceMirrorDevice.class)))
                .thenAnswer(i -> {
                    Object[] args = i.getArguments();
                    service.getDeviceMirrorListenerImpl().onStatusChanged(
                            (DeviceMirrorDevice) args[0],
                            DeviceMirrorStatus.LINK_STATUS_DEACTIVATING.ordinal(),
                            0);
                    s.release();
                    return true;
                });
        s.acquire(1);

        new Thread(() -> service.requestProjection(device.getId(),
                Constants.Events.EV_STOP_WIFI_CARPLAY_FORCE,
                null)).start();

        s.tryAcquire(1, 2000, TimeUnit.MILLISECONDS);

        assertEquals(DISPOSING, device.getCapabilityState(CAP_WIFI_CARPLAY));

        service.setCapabilityState(device.getId(), CAP_WIFI_CARPLAY, DISACTIVE);
        assertEquals(DISACTIVE, device.getCapabilityState(CAP_WIFI_CARPLAY));
    }

    public void testGetUsbConnectedDevicesWithNullUsbManager() {
        ConnectionManagementServiceImpl service = getService();
        doAnswer(i -> null).when(getContext()).getAndroidService(eq(UsbManager.class));

        assertEquals(0, service.getUsbConnectedDevices().size());
    }

    public void testGetUsbDeviceByIdWithNullUsbId() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device1 = service.createDevice();
        DeviceInformation device2 = service.createDevice();
        assertNull(service.getUsbDeviceById(device2.getId()));
    }

    public void testRemoveDevice1() {
        DeviceInformation info = getService().createDevice();
        assertEquals(Constants.RemoveDeviceStatus.REMOVED, getService().removeDevice(info.getId()));
        DeviceInformationManager m = getService().getDeviceInformationManager();
        Mockito.when(m.getDeviceInformation(eq(0))).thenReturn(info);
        assertEquals(Constants.RemoveDeviceStatus.ERROR, getService().removeDevice(info.getId()));
    }

    public void testUpdateApChannelWithNullCountryCode() throws IOException {
        ConnectionManagementServiceImpl service = getService();
        ConnectionManagementService context = getContext();
        CountryCodeTableProvider provider = Mockito.mock(CountryCodeTableProvider.class);
        Ref<Integer> apChannel = new Ref<>(0);
        WifiManager manager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);

        mockWaitDrvState();
        Mockito.when(manager.setWifiApConfiguration(any(WifiConfiguration.class))).then(t -> {
            apChannel.set(((WifiConfiguration)t.getArgument(0)).apChannel);
            return true;
        });
        Mockito.when(context.getCountryCodeTableProvider()).thenReturn(provider);
        Mockito.when(provider.readTable()).thenReturn(null);

        int apChennelBefore = apChannel.get();
        service.resetWifiPasswordForProjection(null);
        int apChennelAfter = apChannel.get();

        assertEquals(apChennelBefore, apChennelAfter);
    }

    public void testSetDeviceCapabilityStateError() {
        ConnectionManagementServiceImpl service = getService();
        service.createDevice();
        Mockito.when(getDeviceInformationManager().setCapabilityState(anyInt(),
                anyString(), anyInt())).thenReturn(false);

        DeviceInformation di = service.getDeviceInformation(0);
        service.setCapabilityState(0, CAP_CARPLAY, ACTIVE);
        assertNotNull(di);
        assertEquals(DISACTIVE, di.getCapabilityState(CAP_CARPLAY));
    }

    public void testSetDeviceCapabilityStateStandBy() throws Exception {
        ConnectionManagementServiceImpl service = getService();
        service.createDevice();
        service.setCapabilityState(0, CAP_WIFI_ANDROIDAUTO, STANDBY);

        DeviceInformation di = service.getDeviceInformation(0);
        assertNotNull(di);
        assertEquals(STANDBY, di.getCapabilityState(CAP_WIFI_ANDROIDAUTO));
    }

    public void testSetDeviceCapabilityStateDisactive() throws Exception {
        ConnectionManagementServiceImpl service = getService();
        service.createDevice();

        service.setCapabilityState(0, CAP_ANDROIDAUTO, ACTIVE);
        service.setCapabilityState(0, CAP_ANDROIDAUTO, DISACTIVE);

        DeviceInformation di = service.getDeviceInformation(0);
        assertNotNull(di);
        assertEquals(DISACTIVE, di.getCapabilityState(CAP_ANDROIDAUTO));
    }

    public void testSetCapabilityError() {
        ConnectionManagementServiceImpl service = getService();
        service.createDevice();

        Mockito.when(getDeviceInformationManager()
                .setCapability(anyInt(), anyString(), anyBoolean()))
                .thenReturn(false);
        service.setCapability(0, CAP_USB_IPOD);
        assertFalse(service.getDeviceInformation(0).getCapabilities().contains(CAP_USB_IPOD));
    }

    public void testUnsetCapability() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation di = service.createDevice();

        service.setCapability(0, CAP_BT_PHONE);
        assertTrue(di.getCapabilities().contains(CAP_BT_PHONE));

        service.unsetCapability(0, CAP_USB_IPOD);
        assertTrue(di.getCapabilities().contains(CAP_BT_PHONE));

        service.unsetCapability(0, CAP_BT_PHONE);
        assertFalse(di.getCapabilities().contains(CAP_BT_PHONE));
    }

    public void testUnsetCapabilityError() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation di = service.createDevice();

        service.setCapability(0, CAP_BT_AUDIO);
        assertTrue(di.getCapabilities().contains(CAP_BT_AUDIO));

        Mockito.when(getDeviceInformationManager()
                .setCapability(anyInt(), anyString(), anyBoolean()))
                .thenReturn(false);

        service.setCapability(0, CAP_BT_AUDIO);
        assertTrue(di.getCapabilities().contains(CAP_BT_AUDIO));
    }

    public void testUpdateDeviceInformationListOnStart() {
        String sysFs = BaseLogCompareTest.class.getResource("/FakeSysBusUsbDevices").getPath();
        getContext().getProperties().setProperty(UsbManagerImpl.LINUX_USB_DEVICE_PATH, sysFs);

        IVehicleInfoProvider viProvider = getContext().getMelcoService(IVehicleInfoProvider.class);
        doAnswer(i -> VehicleLine.FIAT_500BEV).when(viProvider).getVehicleLine();

        IUsbManager usbManager = getContext().getLocalService(IUsbManager.class);
        usbManager.onAppStart();
        List<DeviceInformation> di = getContext()
                .getLocalService(IDeviceInfoManager.class)
                .getDevices();

        Assert.assertEquals(9, di.size());
        assertEquals("34:usb15", usbManager.getNcmInterface());
    }

    public void testGetBltOobInfo() throws Exception {
        ConnectionManagementServiceImpl service = getService();

        IBluetooth iBluetooth = Mockito.mock(IBluetooth.class);
        mockBluetoothManagerService(iBluetooth);

        BluetoothManager bluetoothManager = (BluetoothManager) getContext().
                getService(BluetoothAdapter.BLUETOOTH_MANAGER_SERVICE);

        doAnswer(i -> iBluetooth).when(bluetoothManager).registerAdapter(any());

        BluetoothClass bluetoothClass = new BluetoothClass(20);
        Mockito.when(iBluetooth.getBluetoothClass()).thenReturn(bluetoothClass);

        BluetoothOobInfo oob = service.getBluetoothOobInfo();

        Assert.assertEquals(20, oob.getDeviceClass());
        Assert.assertEquals("MockAdapter", oob.getName());
        Assert.assertEquals("C4:98:80:8D:B5:9A", oob.getMacAddress());
    }


    public void testGetBltOobInfoIfIBluetoothNull() {
        ConnectionManagementServiceImpl service = getService();
        mockBluetoothManagerService(null);

        BluetoothOobInfo oob = service.getBluetoothOobInfo();

        Assert.assertEquals(0, oob.getDeviceClass());
        Assert.assertEquals("MockAdapter", oob.getName());
        Assert.assertEquals("C4:98:80:8D:B5:9A", oob.getMacAddress());
    }

    public void testGetBtOobInfoIfIBluetoothRemoteException() throws Exception {
        ConnectionManagementServiceImpl service = getService();
        IBluetooth iBluetooth = Mockito.mock(IBluetooth.class);

        mockBluetoothManagerService(iBluetooth);

        BluetoothManager bluetoothManager = (BluetoothManager) getContext().
                getService(BluetoothAdapter.BLUETOOTH_MANAGER_SERVICE);

        doThrow(new RemoteException("BtEx")).when(bluetoothManager).registerAdapter(any());

        BluetoothOobInfo oob = service.getBluetoothOobInfo();

        RemoteException re = assertThrows(RemoteException.class, () -> {
            bluetoothManager.registerAdapter(null);
        });

        assertEquals("BtEx", re.getMessage());

        Assert.assertEquals(0, oob.getDeviceClass());
        Assert.assertEquals("MockAdapter", oob.getName());
        Assert.assertEquals("C4:98:80:8D:B5:9A", oob.getMacAddress());
    }

    public void testSetBluetoothOobInfo() {
        ConnectionManagementServiceImpl service = getService();
        try {
            service.setBluetoothOobInfo("name", "lilnk", "C4:98:80:8D:B5:9A", 1);
        } catch (RemoteException e) {
            Assert.assertEquals("IBluetooth#setDeviceClass remote exception", e.getMessage());
        }

        IBluetooth iBluetooth = Mockito.mock(IBluetooth.class);
        mockBluetoothManagerService(iBluetooth);
        BluetoothOobInfo oob = service.getBluetoothOobInfo();

        Assert.assertEquals("MockAdapter", oob.getName());
        Assert.assertEquals("C4:98:80:8D:B5:9A", oob.getMacAddress());
    }

    public void testAddBtDeviceNullNameAndNullMac() throws Exception {
        AddBtDeviceResult deviceResult = getService().addBtDevice(null, null);

        assertEquals(INVALID_DEVICE_ID, deviceResult.getDeviceId());
        assertEquals(BT_DEVICE_RESULT_ERROR, deviceResult.getResult());
    }

    public void testAddBtDeviceWithActiveConnection() throws Exception {
        BluetoothDevice btDevice = createBtDevice("AA:AA:AA:AA:AA:AA",
                new int[]{BluetoothProfile.A2DP_SINK});
        AddBtDeviceResult deviceResult = getService().addBtDevice("IPhone", btDevice.getAddress());

        assertEquals(0, deviceResult.getDeviceId());
        assertEquals(BT_DEVICE_RESULT_DEVICE_CREATED, deviceResult.getResult());
        DeviceInformation di = getService().getDeviceInformation(0);
        assertEquals(TransitionState.STARTED_BT_AUDIO.toString(), di.getState());
        assertTrue(di.getConnected().contains(CONN_A2DP));
    }

    public void testAddBtDeviceNullNameAndValidMac() throws Exception {
        AddBtDeviceResult deviceResult = getService().addBtDevice(null, "11:11:11:11:11:11");
        DeviceInformation deviceInfo = getDeviceInformationManager().getDevices().stream()
                .filter(device -> device.getExtraData(BT_ADDRESS).equals("11:11:11:11:11:11"))
                .findFirst()
                .orElse(null);

        assertEquals(deviceInfo.getId(), deviceResult.getDeviceId());
        assertEquals(BT_DEVICE_RESULT_DEVICE_CREATED, deviceResult.getResult());
    }

    public void testAddBtDeviceEmptyNameAndValidMac() throws Exception {
        AddBtDeviceResult deviceResult = getService().addBtDevice("", "22:22:22:22:22:22");
        DeviceInformation deviceInfo = getDeviceInformationManager().getDevices().stream()
                .filter(device -> device.getExtraData(BT_ADDRESS).equals("22:22:22:22:22:22"))
                .findFirst()
                .orElse(null);

        assertEquals(deviceInfo.getId(), deviceResult.getDeviceId());
        assertEquals(BT_DEVICE_RESULT_DEVICE_CREATED, deviceResult.getResult());
    }

    public void testAddBtDeviceWithSetExtraDataError() throws Exception {
        DeviceInformationManager dim = getDeviceInformationManager();
        Mockito.when(dim.setExtraData(anyInt(), anyString(), anyString())).thenReturn(false);


        AddBtDeviceResult result = getService().addBtDevice("", "22:22:22:22:22:22");
        assertEquals(INVALID_DEVICE_ID, result.getDeviceId());
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_ERROR, result.getResult());
        assertTrue(getService().getDevices().isEmpty());
    }

    public void testAddBtDeviceWithSetDeviceNameError() throws Exception {
        DeviceInformationManager dim = getDeviceInformationManager();
        Mockito.when(dim.setDeviceName(anyInt(), anyString())).thenReturn(false);


        AddBtDeviceResult result = getService().addBtDevice("", "21:21:21:21:21:21");
        assertEquals(INVALID_DEVICE_ID, result.getDeviceId());
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_ERROR, result.getResult());
        assertTrue(getService().getDevices().isEmpty());
    }

    public void testAddBtDeviceInDeviceExistsWithSetDeviceNameError() throws Exception {
        DeviceInformationManager dim = getDeviceInformationManager();

        getService().addBtDevice("Device name", "21:21:21:21:21:21");
        Mockito.when(dim.setDeviceName(anyInt(), anyString())).thenReturn(false);

        AddBtDeviceResult result = getService().addBtDevice("New device name", "21:21:21:21:21:21");
        assertEquals(INVALID_DEVICE_ID, result.getDeviceId());
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_ERROR, result.getResult());
        assertEquals(1, getService().getDevices().size());
    }

    public void testAddBtDeviceValidNameAndValidMac() throws Exception {
        ConnectionManagementServiceImpl service = getService();
        assertTrue("Device list is not empty before test", service.getDevices().isEmpty());
        AddBtDeviceResult result = service.addBtDevice("Device name", "00:A2:00:A2:00:A2");
        assertEquals(0, result.getDeviceId());
        assertEquals(BT_DEVICE_RESULT_DEVICE_CREATED, result.getResult());
    }

    public void testAddBtDeviceNullNameAndValidMacIfDeviceExists() throws Exception {
        ConnectionManagementServiceImpl service = getService();
        assertTrue("Device list is not empty before test", service.getDevices().isEmpty());

        service.addBtDevice("Device name", "00:A2:00:A2:00:A2");
        AddBtDeviceResult result = service.addBtDevice(null, "00:A2:00:A2:00:A2");
        assertEquals(0, result.getDeviceId());
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_NAME_EXISTS, result.getResult());
    }

    public void testAddBtDeviceValidNameAndValidMacIfDeviceExists() throws Exception {
        ConnectionManagementServiceImpl service = getService();
        assertTrue("Device list is not empty before test", service.getDevices().isEmpty());

        service.addBtDevice("Device name", "00:AA:00:AA:00:AA");
        AddBtDeviceResult result = service.addBtDevice("Name device name", "00:AA:00:AA:00:AA");

        assertEquals(0, result.getDeviceId());
        assertEquals(AddBtDeviceResult.BT_DEVICE_RESULT_NAME_UPDATED, result.getResult());
    }

    public void testGetCallbackManager() {
        assertEquals(getCallbackManager(), getService().getCallbackManager());
    }

    public void testSetupWifiAp5HgzIfWifiDisabled() {
        DeviceInformation info = getService().createDevice();
        info.setCapability(CAP_WIFI_CARPLAY);
        info.setCapabilityState(DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO, STANDBY);

        mockWaitDrvState();
        getService().setupWifiAp(Constants.WIFI_5HGZ_BAND);
        CmsBroadcastReceiver cmsBroadcastReceiver = getCmsBroadcastReceiver();

        Intent intent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        intent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_ENABLED);
        cmsBroadcastReceiver.handle(getContext(), intent);

        assertEquals("1", getContext().getSystemProperty("vendor.cms.vendor_elements.size"));
    }

    public void testSetupWifiAp5HgzIfWifiEnabled() {
        ConnectionManagementServiceImpl service = spy(getService());
        DeviceInformation info = service.createDevice();
        CmsActionBroadcastReceiver actionReceiver = getActionReceiver();
        info.setCapabilityState(DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO, STANDBY);
        service.createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);

        WifiManager wifiManager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_ENABLED);
        Mockito.when(wifiManager.isWifiApEnabled()).thenReturn(true);
        Mockito.when(wifiManager.stopSoftAp()).thenReturn(true);

        CmsBroadcastReceiver cmsBroadcastReceiver = new CmsBroadcastReceiver(getContext(),
                service,
                getCallbackManager(),
                getDeviceInformationManager());

        mockWaitDrvState();
        service.setupWifiAp(Constants.WIFI_5HGZ_BAND);
        assertEquals("1", getContext().getSystemProperty("vendor.cms.vendor_elements.size"));
        Mockito.verify(service, Mockito.atLeastOnce()).setupWifiAp(anyInt());

        Mockito.when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_DISABLED);
        Mockito.when(wifiManager.isWifiApEnabled()).thenReturn(false);

        final Intent intentDisabled = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        intentDisabled.putExtra(WifiManager.EXTRA_WIFI_AP_STATE,
                WifiManager.WIFI_AP_STATE_DISABLED);
        actionReceiver.onReceive(getContext(), intentDisabled);

        final Intent intentEnabled = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        intentEnabled.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_ENABLED);
        cmsBroadcastReceiver.handle(getContext(), intentEnabled);

        Mockito.when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_ENABLING);
        Mockito.when(wifiManager.isWifiApEnabled()).thenReturn(true);

        service.setupWifiAp(Constants.WIFI_2HGZ_BAND);
        assertEquals("1", getContext().getSystemProperty("vendor.cms.vendor_elements.size"));

        final Intent intentFailed = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        intentDisabled.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_FAILED);
        actionReceiver.onReceive(getContext(), intentFailed);

        service.setupWifiAp(Constants.WIFI_5HGZ_BAND);
        assertEquals("1", getContext().getSystemProperty("vendor.cms.vendor_elements.size"));

        Mockito.when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_DISABLED);
        Mockito.when(wifiManager.isWifiApEnabled()).thenReturn(false);
        WifiConfiguration newConfig = new WifiConfiguration();
        newConfig.apBand = WifiManager.WIFI_FREQUENCY_BAND_5GHZ;
        newConfig.apChannel = 36;
        newConfig.SSID = "";
        Mockito.when(wifiManager.getWifiApConfiguration()).thenReturn(newConfig);

        service.setupWifiAp(Constants.WIFI_5HGZ_BAND);
        assertEquals("1", getContext().getSystemProperty("vendor.cms.vendor_elements.size"));

        newConfig.SSID = "MockAdapter-01020304";
        service.setupWifiAp(Constants.WIFI_5HGZ_BAND);
        assertEquals("1", getContext().getSystemProperty("vendor.cms.vendor_elements.size"));

        newConfig.allowedAuthAlgorithms.set(WifiConfiguration.AuthAlgorithm.OPEN);
        service.setupWifiAp(Constants.WIFI_5HGZ_BAND);
        assertEquals("1", getContext().getSystemProperty("vendor.cms.vendor_elements.size"));

        newConfig.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.SAE);
        service.setupWifiAp(Constants.WIFI_5HGZ_BAND);
        assertEquals("1", getContext().getSystemProperty("vendor.cms.vendor_elements.size"));

        newConfig.apChannel = 2;
        service.setupWifiAp(Constants.WIFI_5HGZ_BAND);
        assertEquals("1", getContext().getSystemProperty("vendor.cms.vendor_elements.size"));

        Mockito.when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_ENABLED);
        service.setupWifiAp(Constants.WIFI_5HGZ_BAND);
        assertEquals("1", getContext().getSystemProperty("vendor.cms.vendor_elements.size"));

        service.setupWifiAp(-1);
        assertEquals("1", getContext().getSystemProperty("vendor.cms.vendor_elements.size"));
    }

    public void testSetupWifiAp5HgzIfWifiCannotBeDisabled() {
        ConnectionManagementServiceImpl service = getService();
        CallbackManager callbackManager = getCallbackManager();
        WifiManager wifiManager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_ENABLED);
        Mockito.when(wifiManager.isWifiApEnabled()).thenReturn(true);
        Mockito.when(wifiManager.stopSoftAp()).thenReturn(false);

        DeviceInformation info = service.createDevice();
        info.setCapabilityState(DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO, STANDBY);

        mockWaitDrvState();
        service.setupWifiAp(Constants.WIFI_5HGZ_BAND);

        Mockito.verify(callbackManager, Mockito.never()).notifyWifiApInfo(
                any(WifiConfiguration.class),
                anyInt());
    }

    public void testSetVendorElementsWithNullBtAdapter() {
        DeviceInformation info = getService().createDevice();
        info.setCapabilityState(DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO, STANDBY);


        when(getContext().getBtAdapter().getAddress()).then(i -> null);

        mockWaitDrvState();
        getService().setupWifiAp(Constants.WIFI_5HGZ_BAND);
        CmsBroadcastReceiver cmsBroadcastReceiver = getCmsBroadcastReceiver();

        Intent intent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        intent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_ENABLED);
        cmsBroadcastReceiver.handle(getContext(), intent);

        assertNull(getContext().getSystemProperty("vendor.cms.vendor_elements.size"));
    }

    public void testSetupWifiAp5HgzIfWifiCannotBeEnable() throws Exception {
        Mockito.when(getContext().getSystemProperty("debug.cms.softap")).thenReturn("always");

        WifiManager wifiManager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_DISABLED);
        Mockito.when(wifiManager.isWifiApEnabled()).thenReturn(false);

        mockWaitDrvState();
        getService().setupWifiAp(Constants.WIFI_5HGZ_BAND);
    }

    public void testSetupWifiAp5HgzInActiveOffMode() {
        getContext().getSharedPreferences().edit().putString(OFF_MODE_STATE_PREF,
                OFF_MODE_STATE_VALUE_ENABLED).apply();

        int result = getService().setupWifiAp(Constants.WIFI_5HGZ_BAND);
        assertEquals(STATUS_ONHOLD_DUE_TO_OFF_MODE, result);
        getContext().getSharedPreferences().edit().putString(OFF_MODE_STATE_PREF,
                OFF_MODE_STATE_VALUE_DISABLED).apply();
    }

    public void testSetupWifiApWithModeInActiveOffMode() {
        getContext().getSharedPreferences().edit().putString(OFF_MODE_STATE_PREF,
                OFF_MODE_STATE_VALUE_ENABLED).apply();

        int result = getService().setupWifiApWithMode(Constants.WIFI_5HGZ_BAND,
                CAP_WIFI_ANDROIDAUTO);
        assertEquals(STATUS_ONHOLD_DUE_TO_OFF_MODE, result);
        getContext().getSharedPreferences().edit().putString(OFF_MODE_STATE_PREF,
                OFF_MODE_STATE_VALUE_DISABLED).apply();
    }

    public void testSetupWifiAp5HgzWithCorrectCap() {
        getService().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        Mockito.when(getContext().getSystemProperty("debug.cms.softap")).thenReturn("always");

        WifiManager wifiManager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_DISABLED);
        Mockito.when(wifiManager.isWifiApEnabled()).thenReturn(false);

        mockWaitDrvState();
        int result = getService().setupWifiApWithMode(Constants.WIFI_5HGZ_BAND,
                CAP_WIFI_ANDROIDAUTO);

        assertEquals(Constants.SUCCESS_STATUS, result);
        when(wifiManager.setWifiApConfiguration(any(WifiConfiguration.class))).then(
                invocationOnMock -> {
                    assertEquals(2,
                            ((WifiConfiguration) invocationOnMock.getArgument(0)).apChannel);
                    return true;
                });
    }

    public void testWrongConfig() {
        getService().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        Mockito.when(getContext().getSystemProperty("debug.cms.softap")).thenReturn("test");

        WifiManager wifiManager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_DISABLED);
        Mockito.when(wifiManager.isWifiApEnabled()).thenReturn(false);

        WifiManagerImpl wifiManager1 = spy(new WifiManagerImpl(getContext()));
        WifiConfiguration conf = new WifiConfiguration();
        BitSet allowKeyManagement = new BitSet();
        allowKeyManagement.set(4);
        BitSet allowAuthAlgorithms = new BitSet();
        allowAuthAlgorithms.set(0);

        conf.apBand = 1;
        conf.apChannel = 2;
        conf.allowedAuthAlgorithms = allowAuthAlgorithms;
        conf.allowedKeyManagement = allowKeyManagement;
        conf.SSID = null;

        doAnswer(i -> wifiManager1).when(getContext()).getLocalService(IWifiManager.class);
        doAnswer(i -> conf).when(wifiManager1).getWifiApConfig();

        mockWaitDrvState();
        int result = getService().setupWifiApWithMode(Constants.WIFI_5HGZ_BAND,
                CAP_WIFI_ANDROIDAUTO);

        assertEquals(Constants.SUCCESS_STATUS, result);
        when(wifiManager.setWifiApConfiguration(any(WifiConfiguration.class))).then(
                invocationOnMock -> {
                    assertEquals(2,
                            ((WifiConfiguration) invocationOnMock.getArgument(0)).apChannel);
                    return true;
                });
    }

    public void testSetupWifiAp5HgzWithInvalidCap() throws Exception {
        Mockito.when(getContext().getSystemProperty("debug.cms.softap")).thenReturn("always");

        WifiManager wifiManager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_DISABLED);
        Mockito.when(wifiManager.isWifiApEnabled()).thenReturn(false);

        mockWaitDrvState();
        int result = getService().setupWifiApWithMode(Constants.WIFI_5HGZ_BAND, "123");

        assertEquals(Constants.BAND_IS_NOT_ALLOWED, result);
    }

    public void testSetupWifiAp5HgzWithNullCap() {
        getService().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        Mockito.when(getContext().getSystemProperty("debug.cms.softap")).thenReturn("always");

        WifiManager wifiManager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_DISABLED);
        Mockito.when(wifiManager.isWifiApEnabled()).thenReturn(false);

        mockWaitDrvState();
        int result = getService().setupWifiApWithMode(Constants.WIFI_5HGZ_BAND, null);

        // last used capability was used
        assertEquals(SUCCESS_STATUS, result);
    }

    public void testSetupWifiIfCountryCodeIsNull() throws Exception {
        CountryCodeTableProvider mock = mock(CountryCodeTableProvider.class);
        Mockito.when(getContext().getOriginalCountryCodeTable()).thenReturn(mock);
        Mockito.when(mock.readTable()).thenReturn(null);
        mockWaitDrvState();
        assertEquals(Constants.BAND_IS_NOT_ALLOWED,
                getService().setupWifiApWithMode(Constants.WIFI_5HGZ_BAND, CAP_WIFI_ANDROIDAUTO));
    }

    public void testResetWifiPasswordIfItStoredInPrefs() throws Exception {
        WifiManager wifiManager = setupWifiApMock(WifiManager.WIFI_AP_STATE_DISABLED, false);
        CallbackResult cb = new CallbackResult(null);

        Ref<WifiConfiguration> config = new Ref<>();
        when(wifiManager.setWifiApConfiguration(any(WifiConfiguration.class))).then(i -> {
            config.set(i.getArgument(0));
            return true;
        });

        mockWaitDrvState();
        getService().setupWifiApWithMode(Constants.WIFI_5HGZ_BAND, CAP_WIFI_ANDROIDAUTO);

        assertTrue(checkWifiPasswordState(cb));
        assertEquals(Constants.SUCCESS_STATUS, cb.getResult());
    }

    public void testStopWifiApAlreadyStopped() throws Exception {

        WifiManager wifiManager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_DISABLED);
        Mockito.when(wifiManager.isWifiApEnabled()).thenReturn(false);

        getService().stopWifiAp();

        verify(wifiManager, never()).stopSoftAp();
    }

    public void testStopWifiApStarted() {
        mockWaitDrvState();
        WifiManager wifiManager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);
        IWifiManager cmsWifiManager = getContext().getLocalService(IWifiManager.class);
        cmsWifiManager.startWirelessLocalHotspot(new WifiConfiguration());
        when(wifiManager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_ENABLED);
        when(wifiManager.isWifiApEnabled()).thenReturn(true);

        getService().stopWifiAp();

        verify(cmsWifiManager, ONCE).stopWirelessLocalHotspot();
    }

    public void testStopWifiApCheckProperty() {
        SharedPreferences prefs = getContext().getSharedPreferences();
        final String OFF_MODE_ADAPTER_WIFI_AP = ".cms.off_mode.ap.state";
        prefs.edit().putString(OFF_MODE_ADAPTER_WIFI_AP, "enabled").apply();
        getService().stopWifiAp();
        assertEquals("disabled", prefs.getString(OFF_MODE_ADAPTER_WIFI_AP, "enabled"));
    }

    public void testMergeDeviceWithBtDeviceOnly() {
        ConnectionManagementServiceImpl service = getService();
        AddBtDeviceResult device1 = service.addBtDevice("device1", "AB:AB:AB:AB:AB:AB");

        assertFalse(service.mergeDevices("AB:AB:AB:AB:AB:AB", 1));
    }

    public void testMergeDeviceWithUsbDeviceOnly() {
        ConnectionManagementServiceImpl service = getService();
        AddBtDeviceResult device1 = service.addBtDevice("device1", "AB:AB:AB:AB:AB:AB");

        assertFalse(service.mergeDevices(null, 0));
    }

    public void testMergeDeviceWithDifferentNamesOfUsbDevice() {
        ConnectionManagementServiceImpl service = getService();
        AddBtDeviceResult device1 = service.addBtDevice("device1", "AB:AB:AB:AB:AB:AB");
        DeviceInformation device2 = service.createDevice();
        device2.setName("device1");

        assertTrue(service.mergeDevices("AB:AB:AB:AB:AB:AB", device2.getId()));
    }

    public void testGetLastUsedDeviceId() {
        ConnectionManagementServiceImpl service = getService();

        DeviceInformation device1 = service.createDevice();
        DeviceInformation device2 = service.createDevice();

        service.setCapabilityState(device1.getId(), CAP_ANDROIDAUTO, ACTIVE);
        service.setCapabilityState(device2.getId(), CAP_ANDROIDAUTO, ACTIVE);

        assertEquals(device2.getId(), service.getLastUsedDeviceId(CAP_ANDROIDAUTO));
    }

    public void testGetLastActivedCapability() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device1 = service.createDevice();
        device1.setLastActiveCapability(CAP_ANDROIDAUTO);

        assertEquals(CAP_ANDROIDAUTO, service.getLastActivedCapability(device1.getId()));
    }

    public void testGetLastActivedCapabilityWithTwoActiveCapability() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device1 = service.createDevice();
        device1.setLastActiveCapability(CAP_CARPLAY);
        device1.setLastActiveCapability(CAP_ANDROIDAUTO);

        assertEquals(CAP_ANDROIDAUTO, service.getLastActivedCapability(device1.getId()));
    }

    public void testClearLastUsedDeviceIdWithOneDevice() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device1 = service.createDevice();
        device1.setCapability(CAP_ANDROIDAUTO);

        service.clearLastUsedDeviceId(CAP_ANDROIDAUTO);

        assertEquals(CAP_INVALID, device1.getLastActiveCapability());
    }

    public void testClearLastUsedDeviceIdWithThreeDevice() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device1 = service.createDevice();
        DeviceInformation device2 = service.createDevice();
        DeviceInformation device3 = service.createDevice();

        device1.setLastActiveCapability(CAP_ANDROIDAUTO);
        device2.setLastActiveCapability(CAP_CARPLAY);
        device3.setLastActiveCapability(CAP_ANDROIDAUTO);

        service.clearLastUsedDeviceId(CAP_ANDROIDAUTO);

        assertEquals(CAP_INVALID, device1.getLastActiveCapability());
        assertEquals(CAP_CARPLAY, device2.getLastActiveCapability());
        assertEquals(CAP_INVALID, device3.getLastActiveCapability());
    }

    public void testClearLastActiveCapability() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device1 = service.createDevice();
        device1.setLastActiveCapability(CAP_ANDROIDAUTO);
        device1.setLastActiveCapability(CAP_CARPLAY);

        service.clearLastActivedCapability(device1.getId());

        assertEquals(CAP_INVALID, device1.getLastActiveCapability());
    }

    public void testUpdateConnectionState() {
        String sysFs = BaseLogCompareTest.class.getResource("/FakeSysBusUsbDevices").getPath();
        getContext().getProperties().setProperty(UsbManagerImpl.LINUX_USB_DEVICE_PATH, sysFs);
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device1 = service.createDevice();
        DeviceInformation device2 = service.createDevice();
        DeviceInformation device3 = service.createDevice();

        service.setDeviceExtraData(device1.getId(),
                DeviceInfoKey.USB_ID, "0123456782");
        service.setDeviceExtraData(device1.getId(),
                DeviceInfoKey.USB_IDVENDOR, "2997");
        service.setDeviceExtraData(device1.getId(),
                DeviceInfoKey.USB_IDPRODUCT, "117");

        service.setDeviceExtraData(device2.getId(),
                DeviceInfoKey.USB_ID, "123765396974172");
        service.setDeviceExtraData(device2.getId(),
                DeviceInfoKey.USB_IDVENDOR, "10646");
        service.setDeviceExtraData(device2.getId(),
                DeviceInfoKey.USB_IDPRODUCT, "279");

        service.setDeviceExtraData(device3.getId(),
                DeviceInfoKey.USB_ID, "0123456786");
        service.setDeviceExtraData(device3.getId(),
                DeviceInfoKey.USB_IDVENDOR, "2997");
        service.setDeviceExtraData(device3.getId(),
                DeviceInfoKey.USB_IDPRODUCT, "014e");

        getContext().getLocalService(IUsbManager.class).onAppStart();
        assertEquals(TransitionState.CONNECTED_USB.toString(), device2.getState());
    }

    public void testAddNewUsbDeviceIfDeviceInfoNull() {
        ConnectionManagementServiceImpl service = spy(getService());
        DeviceInformationManager deviceInformationManager = service.getDeviceInformationManager();

        DeviceInformation device1 = deviceInformationManager.createDevice();
        DeviceInformation device2 = deviceInformationManager.createDevice();
        DeviceInformation device3 = deviceInformationManager.createDevice();
        DeviceInformation device4 = deviceInformationManager.createDevice();

        service.setDeviceExtraData(device1.getId(),
                Constants.DeviceInfoKey.USB_ID, "0123456782");
        service.setDeviceExtraData(device2.getId(),
                Constants.DeviceInfoKey.USB_ID, "012345678900");
        service.setDeviceExtraData(device4.getId(),
                Constants.DeviceInfoKey.USB_ID, "0123456786");

        Mockito.doAnswer(i -> null).when(service).createDevice();

        getContext().getLocalService(IUsbManager.class).onAppStart();

        assertNotSame(TransitionState.CONNECTED_USB.toString(), device2.getState());
    }

    public void testGetUsbDeviceById() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device1 = service.createDevice();
        DeviceInformation device2 = service.createDevice();
        DeviceInformation device3 = service.createDevice();

        device1.setName("device1");
        device2.setName("device2");
        device3.setName("device3");
        device2.setExtraData(Constants.DeviceInfoKey.USB_ID, "FADE444FACE");
        device3.setExtraData(Constants.DeviceInfoKey.USB_ID, "11111111111");

        UsbDevice usbDevice = service.getUsbDeviceById(device2.getId());

        assertEquals("/dev/bus/usb/003/014", usbDevice.getDeviceName());
        assertEquals("FADE444FACE", usbDevice.getSerialNumber());
    }

    public void testGetUsbDeviceByIdWithoutCorrectExtraData() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device1 = service.createDevice();
        DeviceInformation device2 = service.createDevice();
        DeviceInformation device3 = service.createDevice();

        device1.setName("device1");
        device2.setName("device2");
        device3.setName("device3");
        device2.setExtraData(Constants.DeviceInfoKey.USB_ID, "22222222222");
        device3.setExtraData(Constants.DeviceInfoKey.USB_ID, "11111111111");

        assertEquals(null, service.getUsbDeviceById(device2.getId()));
    }

    public void testGetUsbDeviceByWrongId() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device1 = service.createDevice();
        DeviceInformation device2 = service.createDevice();
        DeviceInformation device3 = service.createDevice();

        device1.setName("device1");
        device2.setName("device2");
        device3.setName("device3");

        assertNull( service.getUsbDeviceById(10));
    }

    public void testFilterEventHfpDetection() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        device.setExtraData(Constants.DeviceInfoKey.DISABLE_HFP_DETECTION, "true");
        CallbackResult cb = new CallbackResult(null);

        service.requestAction(device.getId(), TransitionEvent.EV_CONNECTED_HFP_BY_PHONE, cb);
        assertEquals(Constants.EVENT_IS_FILTERED, cb.getResult());
    }

    public void testStartMtpForTbm() {
        MockCmsImpl service = getService();
        DeviceInformation di = service.createDevice();
        assertNotNull(di);

        checkMtpForTbm(di.getId(), "11241");
    }

    private void checkMtpForTbm(int id, String vid) {
        MockCmsImpl service = getService();

        service.setDeviceExtraData(id, USB_IDVENDOR, null);
        assertNull(service.getDeviceInformation(id).getExtraData(USB_IDVENDOR));

        service.setDeviceExtraData(id, USB_IDVENDOR, vid);

        CmsCallback cb = new CmsCallback();
        service.requestProjection(id, Constants.Events.EV_START_MTP_FORCE, cb);
        assertEquals(Constants.CANNOT_START_MTP_FOR_TBM, cb.getResult());
    }

    public void testFilterEventHfpDetectionFalse() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        device.setExtraData(Constants.DeviceInfoKey.DISABLE_HFP_DETECTION, "true");
        CallbackResult cb = new CallbackResult(null);

        service.requestAction(device.getId(), TransitionEvent.EV_CONNECTED_A2DP_BY_PLAYER, cb);
        String state = device.getState();
        assertEquals(TransitionState.STARTED_BT_AUDIO.name(), state);
    }

    public void testFilterEventA2dpDetection() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        device.setExtraData(Constants.DeviceInfoKey.DISABLE_A2DP_DETECTION, "true");
        Ref<Integer> wrapperRef = new Ref<>();
        MockCmsCallback cb = new MockCmsCallback(null) {
            @Override
            public void finish(int i) {
                super.finish(i);
                wrapperRef.set(i);
            }
        };

        service.requestAction(device.getId(), TransitionEvent.EV_CONNECTED_A2DP_BY_PLAYER, cb);
        assertEquals(Constants.EVENT_IS_FILTERED, (int) wrapperRef.get());
    }

    public void testRegisterServiceWithWrongId() {
        ConnectionManagementServiceImpl service = spy(getService());
        assertEquals(Constants.REGISTER_SERVICE_FAILED,
                service.registerService(-1, null));

        Mockito.verify(service, Mockito.times(1)).registerService(-1, null);
    }

    public void testStartBluetoothServiceDiscoveryWithEnabledAdapter()
            throws IOException, InterruptedException {
        ConnectionManagementServiceImpl service = getService();
        BtManagerImpl btAdapter = getContext().getBtAdapter();
        Mockito.when(btAdapter.isEnabled()).thenReturn(true);
        service.startBluetoothServiceDiscovery();

        Mockito.verify(getContext(), Mockito.times(6)).getBtAdapter();
        Mockito.verify(getContext().getBtAdapter(), Mockito.times(1)).startDiscovery();
    }

    public void testStartBluetoothServiceDiscoveryWithDisabledAdapter() throws IOException {
        ConnectionManagementServiceImpl service = getService();
        BtManagerImpl btAdapter = getContext().getBtAdapter();
        btAdapter.disable();
        service.startBluetoothServiceDiscovery();

        Mockito.verify(getContext(), Mockito.times(6)).getBtAdapter();
        Mockito.verify(getContext().getBtAdapter(), Mockito.times(1)).enable();
        Mockito.verify(getActionReceiver(), Mockito.times(1)).addAction(eq(BLUETOOTH_ENABLED),
                any());
    }

    public void testRequestProjectionInternalWithNullDeviceAndAction() {
        ConnectionManagementServiceImpl service = getService();
        LockableCmsCallback cb = new LockableCmsCallback() {
            @Override
            public void onFinish(int status) {
                super.onFinish(status);
            }
        };
        service.requestProjectionInternal(-1, -1, cb);
        assertEquals(Constants.FAILURE_STATUS, (int) cb.getResult(3000));
    }

    public void testRequestProjectionInternalWithUsbDeviceWithWrongMacAddress() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device1 = service.createDevice();
        device1.setExtraData(Constants.DeviceInfoKey.BT_ADDRESS, "00:00:00:00");
        device1.setExtraData(Constants.DeviceInfoKey.USB_ID, "id:" + device1.getId());
        LockableCmsCallback cb = new LockableCmsCallback() {
            @Override
            public void onFinish(int status) {
                super.onFinish(status);
            }
        };
        service.requestProjectionInternal(device1.getId(),
                TransitionEvent.EV_CONNECT_USB.ordinal(), cb);
        assertEquals(Constants.FAILURE_STATUS, (int) cb.getResult(3000));
    }

    public void testTurnOnWirelessWithCb() throws RemoteException {
        int wifiSuccess = 2;
        int btSuccess = 3;
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        IWifiManager wifiManager = mock(IWifiManager.class);
        IBtManager btManager = mock(IBtManager.class);

        doAnswer(i -> {
            IConnectionManagementServiceCallback arg = i.getArgument(0);
            arg.onFinish(wifiSuccess);
            return true;
        }).when(wifiManager).turnOnWireless(cb);
        doAnswer(i -> new WirelessModeInfo()).when(wifiManager).getWirelessMode();

        doAnswer(i -> {
            IConnectionManagementServiceCallback arg = i.getArgument(0);
            arg.onFinish(btSuccess);
            return true;
        }).when(btManager).turnOnWireless(cb);
        doAnswer(i -> new WirelessModeInfo()).when(btManager).getWirelessMode();

        CmsContext ctx = mock(CmsContext.class);
        doAnswer(i -> new CmsContext.SharedPrefs()).when(ctx).getSharedPreferences();
        doAnswer(i -> btManager).when(ctx).getLocalService(IBtManager.class);
        doAnswer(i -> wifiManager).when(ctx).getLocalService(IWifiManager.class);
        ConnectionManagementServiceImpl c = new MockCmsImpl(ctx, null, null, null, null);

        c.turnOnWireless(cb);

        verify(wifiManager, times(1)).turnOnWireless(cb);
        verify(btManager, times(1)).turnOnWireless(cb);
        verify(cb, times(1)).onFinish(wifiSuccess);
        verify(cb, times(1)).onFinish(btSuccess);
    }

    public void testTurnOnWirelessWhenLoadShedActivated() throws RemoteException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        CmsContext.SharedPrefs sharedPrefs = new CmsContext.SharedPrefs();
        sharedPrefs.edit().putString(OFF_MODE_STATE_PREF, "enabled").apply();
        sharedPrefs.edit().putString(".cms.off_mode.sta.state", "disabled").apply();
        sharedPrefs.edit().putString(".cms.off_mode.ap.state", "disabled").apply();
        sharedPrefs.edit().putString(".cms.off_mode.bt.state", "disabled").apply();
        CmsContext ctx = mock(CmsContext.class);
        doAnswer(i -> sharedPrefs).when(ctx).getSharedPreferences();
        ConnectionManagementServiceImpl c = new MockCmsImpl(ctx, null, null, null, null);

        c.turnOnWireless(cb);
        verify(cb, times(1)).onFinish(STATUS_ONHOLD_DUE_TO_OFF_MODE);
    }

    public void testRequestProjectionInternalWithCorrectDevice() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device1 = service.createDevice();
        device1.setExtraData(Constants.DeviceInfoKey.BT_ADDRESS, "AB:AB:AB:AB:AB:AB");
        LockableCmsCallback cb = new LockableCmsCallback() {
            @Override
            public void onFinish(int status) {
                super.onFinish(status);
            }
        };
        service.requestProjectionInternal(device1.getId(),
                TransitionEvent.EV_CONNECT_USB.ordinal(), cb);
        assertEquals(Constants.FAILURE_STATUS, (int) cb.getResult(3000));
    }

    public void testRequestProjectionInternalWithNullEventAndCorrectDevice() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        LockableCmsCallback cb = new LockableCmsCallback() {
            @Override
            public void onFinish(int status) {
                super.onFinish(status);
            }
        };
        service.requestProjectionInternal(device.getId(), -1, cb);
        assertEquals(Constants.FAILURE_STATUS, (int) cb.getResult(3000));
    }

    public void testResetWifiPasswordForProjection() {
        CallbackResult cb = new CallbackResult(null);
        WifiManager systemService = (WifiManager) getContext().getSystemService(
                Context.WIFI_SERVICE);

        mockWaitDrvState();
        assertTrue(checkWifiPasswordState(cb));
        assertEquals(Constants.SUCCESS_STATUS, cb.getResult());
    }

    public void testResetWifiPasswordForProjectionWith5Gz() {
        CallbackResult cb = new CallbackResult(null);
        WifiManager manager = (WifiManager) getContext().getSystemService(
                Context.WIFI_SERVICE);

        mockWaitDrvState();
        ConnectionManagementServiceImpl service = getService();
        Ref<WifiConfiguration> configRef = new Ref<>();
        Mockito.when(manager.setWifiApConfiguration(any(WifiConfiguration.class)))
                .then(i -> {
                    configRef.set((WifiConfiguration) i.getArguments()[0]);
                    return true;
                });
        Mockito.when(manager.getWifiApConfiguration())
                .then(i -> {
                    WifiConfiguration result = configRef.get();
                    if (result == null) {
                        result = new WifiConfiguration();
                    }
                    return result;
                });
        Mockito.when(manager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_ENABLED);

        final Intent intent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        intent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE,
                WifiManager.WIFI_AP_STATE_DISABLING);

        WifiConfiguration beforeResetResult = new WifiConfiguration();
        beforeResetResult.preSharedKey = "11112222";
        manager.setWifiApConfiguration(beforeResetResult);

        service.resetWifiPasswordForProjection(cb);
        getActionReceiver().onReceive(getContext(), intent);
        WifiConfiguration afterResetResult = configRef.get();

        assertEquals(beforeResetResult.preSharedKey, afterResetResult.preSharedKey);
        assertEquals(Constants.SUCCESS_STATUS, cb.getResult());

        final Intent errorIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        errorIntent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE,
                WifiManager.WIFI_AP_STATE_FAILED);

        service.resetWifiPasswordForProjection(cb);
        getActionReceiver().onReceive(getContext(), errorIntent);

        assertEquals(beforeResetResult.preSharedKey, afterResetResult.preSharedKey);
        assertEquals(Constants.SUCCESS_STATUS, cb.getResult());
    }

    public void testResetWifiPasswordForProjectionWithApEnabled() {
        CallbackResult cb = new CallbackResult(null);
        WifiManager systemService = (WifiManager) getContext().getSystemService(
                Context.WIFI_SERVICE);

        mockWaitDrvState();
        Mockito.when(systemService.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_ENABLED);
        Mockito.when(systemService.stopSoftAp()).thenReturn(true);

        assertTrue(checkWifiPasswordState(cb));
        assertEquals(Constants.SUCCESS_STATUS, cb.getResult());
    }

    public void testResetWifiPasswordForProjectionWithApEnabledAndStopSoftApTrue()
            throws IOException {
        CallbackResult cb = new CallbackResult(null);
        WifiManager systemService = (WifiManager) getContext().getSystemService(
                Context.WIFI_SERVICE);

        mockWaitDrvState();
        Mockito.when(systemService.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_ENABLED);
        Mockito.when(systemService.stopSoftAp()).thenReturn(true);

        assertTrue(checkWifiPasswordState(cb));
        assertEquals(Constants.SUCCESS_STATUS, cb.getResult());
    }

    public void testResetWifiPasswordForProjectionWithApEnabledAndStopSoftApFalse()
            throws IOException {
        CallbackResult cb = new CallbackResult(null);
        WifiManager systemService = (WifiManager) getContext().getSystemService(
                Context.WIFI_SERVICE);

        mockWaitDrvState();
        Mockito.when(systemService.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_ENABLED);
        Mockito.when(systemService.stopSoftAp()).thenReturn(false);

        assertTrue(checkWifiPasswordState(cb));
        assertEquals(SUCCESS_STATUS, cb.getResult());
    }

    public void testUpdateCapabilityStates() {
        String sysFs = BaseLogCompareTest.class.getResource("/FakeSysBusUsbDevices").getPath();
        getContext().getProperties().setProperty(UsbManagerImpl.LINUX_USB_DEVICE_PATH, sysFs);

        MockCmsImpl service = getService();
        service.registerService(DEVICE_MIRROR_MANAGER, new Binder());

        DeviceInformation device1 = service.createDevice();

        DeviceInformation device2 = service
                .getDevicesByQuery(new DeviceQuery().matchExtra(USB_ID, "0123456789"))
                .get(0);
        device2.unsetConnected(CONN_USB);

        DeviceInformation device3 = service.createDevice();
        device3.setState(TransitionState.STARTED_BT_AUDIO.toString());

        DeviceMirrorManager deviceMirrorManager = getDeviceMirrorManager();
        DeviceMirrorDevice deviceMirrorDevice = Mockito.mock(DeviceMirrorDevice.class);

        Mockito.when(deviceMirrorDevice.getDeviceId()).thenReturn(device1.getId());
        Mockito.when(deviceMirrorDevice.getCurrentMode()).thenReturn(
                DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber());
        Mockito.when(deviceMirrorDevice.getLinkType()).thenReturn(
                DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS.ordinal());
        Mockito.when(deviceMirrorDevice.getStatus()).then(
                i -> DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal());
        Mockito.when(deviceMirrorManager.getConnectedDevice()).thenReturn(deviceMirrorDevice);

        service.updateCapabilityStates(deviceMirrorManager);

        assertEquals(ACTIVE, device1.getCapabilityState(CAP_WIFI_ANDROIDAUTO));
        assertEquals(TransitionState.STARTED_WIFI5_ANDROID_AUTO.toString(), device1.getState());

        assertEquals(TransitionState.CONNECTED_USB.toString(), device2.getState());
        assertEquals(TransitionState.DISCONNECTED_ALL.toString(), device3.getState());
    }

    public void testUpdateCapabilityStatesWithNullCmsDevice() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device1 = service.createDevice();
        DeviceMirrorManager deviceMirrorManager = getDeviceMirrorManager();
        DeviceMirrorDevice deviceMirrorDevice = Mockito.mock(DeviceMirrorDevice.class);
        Mockito.when(deviceMirrorDevice.getDeviceId()).thenReturn(-1);
        Mockito.when(deviceMirrorManager.getConnectedDevice()).thenReturn(deviceMirrorDevice);

        service.updateCapabilityStates(getDeviceMirrorManager());
        assertEquals(DeviceMirrorStatus.LINK_STATUS_INIT.ordinal(),
                device1.getCapabilityState(CAP_WIFI_ANDROIDAUTO));
    }

    public void testUpdateCapabilityStatesWithIncorrectCapState() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device1 = service.createDevice();
        DeviceMirrorManager deviceMirrorManager = getDeviceMirrorManager();
        DeviceMirrorDevice deviceMirrorDevice = Mockito.mock(DeviceMirrorDevice.class);

        Mockito.when(deviceMirrorDevice.getDeviceId()).thenReturn(device1.getId());
        Mockito.when(deviceMirrorDevice.getCurrentMode()).thenReturn(
                DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber());
        Mockito.when(deviceMirrorManager.getConnectedDevice()).thenReturn(deviceMirrorDevice);

        service.updateCapabilityStates(deviceMirrorManager);

        assertEquals(DISACTIVE, device1.getCapabilityState(CAP_WIFI_ANDROIDAUTO));
    }

    public void testGetSupportedWifiChannels() {
        WifiManagerImpl mock = mock(WifiManagerImpl.class);
        when(getContext().getLocalService(IWifiManager.class)).thenReturn(mock);
        when(mock.getSupportedWiFiChannels(anyInt(), anyBoolean())).thenReturn(new int[]{5});

        ConnectionManagementServiceImpl service = getService();
        assertEquals(5, service.getSupportedWiFiChannels(-1, true)[0]);
    }

    public void testMergeDifferentDevices() {
        ConnectionManagementServiceImpl service = getService();
        service.addBtDevice("Bt device name", "AB:AB:AB:AB:AB:AB");

        CmsBroadcastReceiver cmsBroadcastReceiver = new CmsBroadcastReceiver(getContext(),
                getService(),
                getCallbackManager(),
                getDeviceInformationManager());
        UsbDevice device = getUsbDeviceWithCustomSerialNumber("X10D555");
        cmsBroadcastReceiver.onReceive(getContext(), getUsbIntent(device));
        assertEquals(TransitionState.CONNECTED_USB.toString(),
                service.getDeviceInformation(1).getState());

        assertEquals(2, service.getDevices().size());
        DeviceInformation btDevice = service.getDeviceInformation(0);
        assertNotNull(btDevice);
        btDevice.setState(TransitionState.STARTED_BT_AUDIO.toString());

        assertTrue(service.mergeDevices("AB:AB:AB:AB:AB:AB", 1));
        assertEquals(1, service.getDevices().size());
        DeviceInformation mergedDevice = service.getDeviceInformation(1);
        assertNotNull(mergedDevice);
        assertEquals("X10D555", mergedDevice.getExtraData(DeviceInfoKey.USB_ID));
        assertEquals("AB:AB:AB:AB:AB:AB", mergedDevice.getExtraData(DeviceInfoKey.BT_ADDRESS));
        assertEquals(TransitionState.STARTED_BT_AUDIO_WITH_USB.toString(), mergedDevice.getState());
    }

    public void testMergeSameDevices() {
        ConnectionManagementServiceImpl service = getService();
        service.addBtDevice("Bt device name", "AB:AB:AB:AB:AB:AB");

        CmsBroadcastReceiver cmsBroadcastReceiver = new CmsBroadcastReceiver(getContext(),
                getService(),
                getCallbackManager(),
                getDeviceInformationManager());
        UsbDevice device = getUsbDeviceWithCustomSerialNumber("X10D555");
        cmsBroadcastReceiver.onReceive(getContext(), getUsbIntent(device));

        assertTrue(service.mergeDevices("AB:AB:AB:AB:AB:AB", 1));
        assertFalse(service.mergeDevices("AB:AB:AB:AB:AB:AB", 1));
        assertEquals(1, service.getDevices().size());
    }

    public void testMergeDevicesWithUpdateCapabilities() throws IOException {
        ConnectionManagementServiceImpl service = getService();
        service.addBtDevice("Bt device name", "AB:AB:AB:AB:AB:AB");

        CmsBroadcastReceiver cmsBroadcastReceiver = new CmsBroadcastReceiver(getContext(),
                getService(),
                getCallbackManager(),
                getDeviceInformationManager());
        UsbDevice device = getUsbDeviceWithCustomSerialNumber("X10D555");
        cmsBroadcastReceiver.onReceive(getContext(), getUsbIntent(device));

        service.setCapability(0, CAP_BT_PHONE);
        service.setCapability(1, CAP_ANDROIDAUTO);

        assertTrue(service.mergeDevices("AB:AB:AB:AB:AB:AB", 1));
        assertEquals(1, service.getDevices().size());
        assertTrue(service.getDeviceInformation(1).getCapabilities().containsAll(
                Arrays.asList(CAP_ANDROIDAUTO, CAP_BT_PHONE)));
        assertFalse(service.getDeviceInformation(1).getCapabilities().contains(CAP_CARPLAY));
    }

    public void testMergeDevicesWithNullUsbDevice() {
        ConnectionManagementServiceImpl service = getService();
        service.addBtDevice("Bt device name", "AB:AB:AB:AB:AB:AB");

        service.setCapability(0, CAP_BT_PHONE);

        assertFalse(service.mergeDevices("AB:AB:AB:AB:AB:AB", 1));
        assertEquals(1, service.getDevices().size());
    }

    public void testRegisterListener() {
        MockCmsListener listener = new MockCmsListener(new CallBackStorage());
        getService().registerListener(listener);
        getService().unregisterListener(listener);
    }

    public void testDisconnectBtDevicesByQuerry() {
        ConnectionManagementServiceImpl service = getService();

        service.addBtDevice("Bt device 1","00:00:00:00:00:01");
        service.addBtDevice("Bt device 2", "00:00:00:00:00:02");
        service.addBtDevice("Bt device 3", "00:00:00:00:00:03");
        service.addBtDevice("Bt device 4", "00:00:00:00:00:04");
        service.addBtDevice("Bt device 5", "00:00:00:00:00:05");
        service.addBtDevice("Bt device 5", "dd");
        service.createDevice();

        int profiles[] = {BluetoothProfile.A2DP_SINK, BluetoothProfile.HEADSET_CLIENT};
        BluetoothDevice btDevice1 = createBtDevice("00:00:00:00:00:01", profiles);
        BluetoothDevice btDevice2 = createBtDevice("00:00:00:00:00:02",
                new int[]{BluetoothProfile.PBAP_CLIENT});
        BluetoothDevice btDevice3 = createBtDevice("00:00:00:00:00:03", profiles);
        BluetoothDevice btDevice4 = createBtDevice("00:00:00:00:00:04",
                new int[]{BluetoothProfile.MAP_CLIENT, BluetoothProfile.PBAP_CLIENT});
        BluetoothDevice btDevice5 = createBtDevice("00:00:00:00:00:05", profiles);

        checkProfiles(3, 3, 1, 2);

        DeviceQuery failQuerry = new DeviceQuery()
                .exclude(new DeviceQuery().eqBTMac(null));
        service.disconnectBtDevicesByQuery(failQuerry, 0x10);
        checkProfiles(3, 3, 1, 2);

        DeviceQuery a2dpQuery = new DeviceQuery()
                .exclude(new DeviceQuery().eqBTMac(btDevice3.getAddress()));
        service.disconnectBtDevicesByQuery(a2dpQuery, Constants.BT_PROFILE_A2DP);
        checkProfiles(1, 3, 1, 2);

        DeviceQuery hfpQuery = new DeviceQuery().exclude(new DeviceQuery().eqBTMac(null));
        service.disconnectBtDevicesByQuery(hfpQuery, Constants.BT_PROFILE_HFP);
        checkProfiles(1, 0, 1, 2);

        DeviceQuery allFor4thDevice = new DeviceQuery().eqBTMac(btDevice4.getAddress());
        service.disconnectBtDevicesByQuery(allFor4thDevice, Constants.BT_PROFILE_ALL);
        checkProfiles(1, 0, 0, 1);

        DeviceQuery allForAllDevices = new DeviceQuery().exclude(new DeviceQuery().eqBTMac(null));
        service.disconnectBtDevicesByQuery(allForAllDevices, Constants.BT_PROFILE_ALL);
        checkProfiles(0, 0, 0, 0);
    }

    public void testDisconnectOtherBtDevices() {
        ConnectionManagementServiceImpl service = getService();

        service.addBtDevice("Bt device 1", "00:00:00:00:00:01");
        service.addBtDevice("Bt device 2", "00:00:00:00:00:02");
        service.addBtDevice("Bt device 3", "00:00:00:00:00:03");
        service.addBtDevice("Bt device 4", "00:00:00:00:00:04");
        service.addBtDevice("Bt device 5", "00:00:00:00:00:05");
        service.addBtDevice("Bt device 5", "dd");
        service.createDevice();

        int profiles[] = {BluetoothProfile.A2DP_SINK, BluetoothProfile.HEADSET_CLIENT};
        createBtDevice("00:00:00:00:00:01", profiles);
        createBtDevice("00:00:00:00:00:02",
                new int[]{BluetoothProfile.PBAP_CLIENT});
        createBtDevice("00:00:00:00:00:03", profiles);
        createBtDevice("00:00:00:00:00:04",
                new int[]{BluetoothProfile.MAP_CLIENT, BluetoothProfile.PBAP_CLIENT});
        createBtDevice("00:00:00:00:00:05", profiles);

        checkProfiles(3, 3, 1, 2);

        service.disconnectOtherBtDevices("00:00:00:00:00:03 00:00:00:00:00:01");
        checkProfiles(2, 2, 1, 2);

        service.disconnectOtherBtDevices("00:00:00:00:00:04");
        checkProfiles(0, 0, 1, 2);
    }

    public void testListenRfComm() {
        getService().listenRfcomm();
    }

    public void testRemoveDevice() {
        ConnectionManagementServiceImpl service = getService();
        service.createDevice();
        service.createDevice();
        service.createDevice();

        assertEquals(3, service.getDevices().size());

        service.removeDevice(3);
        assertEquals(3, service.getDevices().size());

        service.removeDevice(-1);
        assertEquals(3, service.getDevices().size());

        service.removeDevice(0);
        assertEquals(2, service.getDevices().size());

        service.removeDevice(2);
        assertEquals(1, service.getDevices().size());

        assertNotNull(service.getDeviceInformation(1));

        assertNull(service.getDeviceInformation(0));
        assertNull(service.getDeviceInformation(2));

        service.removeDevice(1);
        assertEquals(0, service.getDevices().size());
        assertNull(service.getDeviceInformation(1));
    }

    public void testSetSwitchModeFlagFor500BEV() {
        IVehicleInfoProvider provider = getContext().getMelcoService(IVehicleInfoProvider.class);
        doAnswer(i -> VehicleLine.FIAT_500BEV).when(provider).getVehicleLine();

        IUsbManager usbManager = getContext().getLocalService(IUsbManager.class);
        doAnswer(i -> "55:usb0").when(usbManager).getNcmInterface();

        DeviceInformation device = getDeviceInformationManager().createDevice();
        device.setConnected(CONN_USB);

        MockCmsImpl service = getService();
        service.setSwitchModeFlag(device.getId());

        assertEquals("55:usb0", device.getExtraData(USB_NCM_IFNAME));
    }

    public void testRemoveDeviceDuringReset() {
        ConnectionManagementServiceImpl service = getService();
        service.createDevice();
        service.createDevice();
        DeviceInformation di = service.createDevice();
        UsbDevice usbDevice = getDefaultUsbDevice();
        di.setExtraData(USB_ID, usbDevice.getSerialNumber());
        di.setExtraData(USB_IDPRODUCT, "" + usbDevice.getProductId());
        di.setExtraData(USB_IDVENDOR, "" + usbDevice.getVendorId());
        di.setConnected(CONN_USB);

        service.setSwitchModeFlag(di.getId());
        service.removeDevice(di.getId());

        assertEquals(3, getDeviceInformationManager().getDevices().size());
        assertEquals(2, service.getDevices().size());

        Intent usbAttachIntent = getUsbIntent(usbDevice);
        usbAttachIntent.setAction(UsbManager.ACTION_USB_DEVICE_ATTACHED);

        getCmsBroadcastReceiver().onReceive(getContext(), usbAttachIntent);
        assertEquals(2, getDeviceInformationManager().getDevices().size());
        assertEquals(2, service.getDevices().size());
    }

    public void testUnsetSwitchModeFlagIfDeviceDoesNotExists() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation di = service.createDevice();
        di.setConnected(CONN_USB);

        service.setSwitchModeFlag(0);
        service.setSwitchModeFlag(1);  // does not exists

        assertTrue(service.isRoleSwitch(0));
        assertFalse(service.isRoleSwitch(1));

        service.unsetSwitchModeFlag(0);
        service.unsetSwitchModeFlag(1);

        assertFalse(service.isRoleSwitch(0));
        assertFalse(service.isRoleSwitch(1));
    }

    public void testUnavailableDeviceMarkedToRemove() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformationManager diManager = getDeviceInformationManager();

        service.createDevice();
        DeviceInformation di = service.createDevice();
        di.setConnected(CONN_USB);
        service.createDevice();

        service.setSwitchModeFlag(di.getId());
        service.removeDevice(di.getId());

        di.setExtraData(TO_REMOVE, Boolean.toString(true));
        assertFalse(service.getDevices().contains(di));
        assertFalse(service.getDevicesByQuery(new DeviceQuery()).contains(di));
        assertNull(service.getDeviceInformation(di.getId()));

        assertTrue(diManager.getDevices().contains(di));
        assertNotNull(diManager.getDeviceInformation(di.getId()));

        service.unsetSwitchModeFlag(di.getId());
        assertFalse(diManager.getDevices().contains(di));
        assertNull(diManager.getDeviceInformation(di.getId()));
    }

    public void testRemoveDeviceWithCapabilities() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        service.setCapabilityState(0, CAP_CARPLAY, ACTIVE);
        assertEquals(device.getCapabilityState(CAP_CARPLAY), ACTIVE);

        service.removeDevice(0);
        assertEquals(device.getCapabilityState(CAP_CARPLAY), DISACTIVE);
    }

    public void testSetCapabilityState() {
        ConnectionManagementServiceImpl service = getService();
        LockableCmsCallback cb = new LockableCmsCallback();

        DeviceInformation device1 = service.createDevice();

        device1.setExtraData(PROJECTION_START, null);
        device1.setExtraData(PROJECTION_STOP, "PROJECTION_STOP");
        device1.setCapabilityState(DeviceInformation.DeviceCapability.CAP_CARPLAY, ACTIVE);

        service.requestProjectionInternal(device1.getId(),
                TransitionEvent.EV_STOP_CARPLAY_FORCE.getEvent(), cb);

        assertEquals(null, device1.getExtraData(PROJECTION_START));
        assertEquals(null, device1.getExtraData(PROJECTION_STOP));
    }

    public void testForceCallbackReset() throws Exception {
        ConnectionManagementServiceImpl service = getService();
        LockableCmsCallback cb = spy(new LockableCmsCallback() {
            @Override
            public void onFinish(int i) {
                assertEquals(FAILURE_STATUS, i);
            }
        });

        Mockito.doReturn(true).when(getDeviceMirrorManager())
                .connect(any(DeviceMirrorDevice.class), any(int.class));
        DeviceInformation device1 = service.createDevice();

        device1.setCapabilityState(DeviceInformation.DeviceCapability.CAP_CARPLAY, ACTIVE);
        device1.setExtraData(PROJECTION_START, "PROJECTION_START");
        device1.setExtraData(PROJECTION_STOP, null);
        service.requestProjectionInternal(device1.getId(),
                        TransitionEvent.EV_START_CARPLAY_FORCE.getEvent(), cb);

        service.forceResetProjectionCallback();

        assertNull(device1.getExtraData(PROJECTION_START));
        assertNull(device1.getExtraData(PROJECTION_STOP));
    }

    public void testSetupWifiApInternalWithWrongConfig() {
        ConnectionManagementServiceImpl service = getService();
        WifiManager manager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);

        Mockito.when(getContext().getSystemProperty(anyString())).thenReturn(null);
        WifiConfiguration wifiConfiguration = new WifiConfiguration();
        wifiConfiguration.allowedKeyManagement.set(4);
        wifiConfiguration.allowedAuthAlgorithms.set(0);

        Mockito.when(manager.getWifiApConfiguration()).thenReturn(wifiConfiguration);
        Mockito.when(manager.getWifiApState()).thenReturn(WifiManager.WIFI_AP_STATE_ENABLED);

        mockWaitDrvState();
        manager.setWifiEnabled(true);
        service.setupWifiApWithMode(Constants.WIFI_2HGZ_BAND,
                DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY);

        Mockito.verify(getCallbackManager(), Mockito.never()).notifyWifiApInfo(
                any(WifiConfiguration.class),
                anyInt());
    }

    public void testSetCountryCode() {
        getContext().getLocalService(IWifiManager.class).setCountryCode();
        verify(getContext(), ONCE).setSystemProperty(eq("vendor.cms.countrycode"), eq("00"));
    }

    public void testRequestActionInternalWithNullDevice() {
        ConnectionManagementServiceImpl service = getService();
        CmsCallback cb = new CmsCallback();

        Message message = new Message();
        message.arg1 = 1;
        message.obj = cb;
        service.requestActionInternal(message);

        assertEquals(Constants.REQUESTED_DEVICE_IS_NULL, cb.getResult());
    }

    public void testRequestActionInternalWithNullState() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        device.setState(null);
        CmsCallback cb = new CmsCallback();

        Message message = new Message();
        message.arg1 = device.getId();
        message.obj = cb;
        service.requestActionInternal(message);

        assertEquals(Constants.FAILURE_STATUS, cb.getResult());
    }

    public void testIgnoreRequestActionInternal() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();

        LockableCmsCallback cb = spy(new LockableCmsCallback());

        device.setCapability(CAP_WIFI_CARPLAY);
        device.setExtraData(BT_ADDRESS, "00:00:00:00:00:00");
        device.setCapabilityState(CAP_WIFI_CARPLAY, ACTIVE);
        device.setState(TransitionState.STARTED_WIFI5_CARPLAY.toString());

        DeviceMirrorManager dmm = getDeviceMirrorManager();
        Mockito.when(dmm.disconnect(Mockito.any(DeviceMirrorDevice.class)))
                .thenAnswer(i -> {
                    Object[] args = i.getArguments();
                    service.getDeviceMirrorListenerImpl().onStatusChanged(
                            (DeviceMirrorDevice) args[0],
                            DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal(),
                            0);
                    return true;
                });

        getContext().setRejectStateMachineRequestState(true);

        service.requestProjection(device.getId(),
                Constants.Events.EV_STOP_WIFI_CARPLAY_FORCE,
                cb);

        assertEquals(ACTIVE, device.getCapabilityState(CAP_WIFI_CARPLAY));
        verify(cb).onFinish(eq(ON_APP_STOP_HAS_BEEN_CALLED));

        getContext().setRejectStateMachineRequestState(false);

        service.requestProjection(device.getId(),
                Constants.Events.EV_STOP_WIFI_CARPLAY_FORCE,
                cb);

        assertEquals(DISACTIVE, device.getCapabilityState(CAP_WIFI_CARPLAY));
        verify(cb).onFinish(eq(SUCCESS_STATUS));
    }

    public void testRequestRestrictedInPreferences() {
        getContext().getSharedPreferences()
                .edit()
                .putInt(CmsUtils.PROJECTION_RESTRICTED_PREF, 1)
                .apply();
        LockableCmsCallback cb = spy(new LockableCmsCallback());

        getService().requestProjection(0, Constants.Events.EV_START_CARPLAY_FORCE, cb);
        verify(cb, ONCE).onFinish(eq(Constants.CMS_IS_NOT_READY_FOR_USING));
    }

    public void testRequestActionInternalWithException() throws RemoteException {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        final Ref<Boolean> ref = new Ref<>();
        ref.set(false);
        device.setState(null);

        IConnectionManagementServiceCallback cb = spy(
                new IConnectionManagementServiceCallback() {
                    @Override
                    public void onFinish(int i) throws RemoteException {
                        ref.set(true);
                        throw new RemoteException("remote exception");
                    }

                    @Override
                    public IBinder asBinder() {
                        return null;
                    }
                });

        Message message = new Message();
        message.arg1 = device.getId();
        message.obj = cb;

        service.requestActionInternal(message);

        Mockito.verify(cb, times(1)).onFinish(anyInt());
        assertTrue(ref.get());
    }

    public void testSafeOnFinishWithException() throws RemoteException {
        ConnectionManagementServiceImpl service = getService();
        Ref<Integer> ref = new Ref<>();
        IConnectionManagementServiceCallback cb = new IConnectionManagementServiceCallback() {
            @Override
            public void onFinish(int i) throws RemoteException {
                ref.set(i);
                throw new RemoteException();
            }

            @Override
            public IBinder asBinder() {
                return null;
            }
        };

        service.requestProjection(-1, -1, cb);

        assertEquals(Constants.UNKNOWN_EVENT_STATUS, (int) ref.get());
    }

    public void testSafeOnFinishWithNullCallBack() {
        ConnectionManagementServiceImpl service = getService();
        Ref<Integer> ref = new Ref<>(-1);
        IConnectionManagementServiceCallback cb = null;

        service.requestProjection(-1, -1, cb);

        assertEquals(-1, (int) ref.get());
    }

    public void testRequestProjectionDuringSuspend() throws Exception {
        ConnectionManagementServiceImpl service = getService();
        CmsCallback cb = new CmsCallback();

        service.suspendWireless(null);
        service.requestProjection(1, Constants.Events.EV_START_ANDROID_AUTO_FORCE, cb);
        assertEquals(Constants.FAILURE_STATUS, cb.getResult());

        service.restoreWireless(null);
        service.requestProjection(1, Constants.Events.EV_START_ANDROID_AUTO_FORCE, cb);
        assertEquals(Constants.CMS_IS_NOT_READY_FOR_USING, cb.getResult());
    }

    public void testTurnOffWirelessWithCb() throws RemoteException {
        int wifiSuccess = WIFI_ADAPTER_DISABLED;
        int btSuccess = BT_ADAPTER_DISABLED;
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        IWifiManager wifiManager = mock(IWifiManager.class);
        IBtManager btManager = mock(IBtManager.class);

        doAnswer(i -> {
            IConnectionManagementServiceCallback arg = i.getArgument(0);
            arg.onFinish(wifiSuccess);
            return true;
        }).when(wifiManager).turnOffWireless(cb);
        doAnswer(i -> new WirelessModeInfo()).when(wifiManager).getWirelessMode();

        doAnswer(i -> {
            IConnectionManagementServiceCallback arg = i.getArgument(0);
            arg.onFinish(btSuccess);
            return true;
        }).when(btManager).turnOffWireless(cb);
        doAnswer(i -> new WirelessModeInfo()).when(btManager).getWirelessMode();

        CmsContext ctx = mock(CmsContext.class);
        doAnswer(i -> new CmsContext.SharedPrefs()).when(ctx).getSharedPreferences();
        doAnswer(i -> btManager).when(ctx).getLocalService(IBtManager.class);
        doAnswer(i -> wifiManager).when(ctx).getLocalService(IWifiManager.class);
        ConnectionManagementServiceImpl c = new MockCmsImpl(ctx, null, null, null, null);

        c.turnOffWireless(cb);

        verify(wifiManager, times(1)).turnOffWireless(cb);
        verify(btManager, times(1)).turnOffWireless(cb);
        verify(cb, times(1)).onFinish(wifiSuccess);
        verify(cb, times(1)).onFinish(btSuccess);
    }

    public void testTurnOffWirelessWhenLoadShedActivated() throws RemoteException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        CmsContext.SharedPrefs sharedPrefs = new CmsContext.SharedPrefs();
        sharedPrefs.edit().putString(OFF_MODE_STATE_PREF, "enabled").apply();
        sharedPrefs.edit().putString(".cms.off_mode.sta.state", "disabled").apply();
        sharedPrefs.edit().putString(".cms.off_mode.ap.state", "disabled").apply();
        sharedPrefs.edit().putString(".cms.off_mode.bt.state", "disabled").apply();
        CmsContext ctx = mock(CmsContext.class);
        doAnswer(i -> sharedPrefs).when(ctx).getSharedPreferences();
        ConnectionManagementServiceImpl c = new MockCmsImpl(ctx, null, null, null, null);

        c.turnOffWireless(cb);
        verify(cb, times(1)).onFinish(STATUS_ONHOLD_DUE_TO_OFF_MODE);
    }

    public void testTurnOffBluetooth() {
        // binder shall redirect call to correct component
        // and shall not do any other actions

        getService().turnOffBluetooth(null);
        verify(getContext().getLocalService(IBtManager.class)).turnOffWireless(any());
    }

    public void testTurnOffBluetoothWhenLoadShedActivated() throws RemoteException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        CmsContext.SharedPrefs sharedPrefs = new CmsContext.SharedPrefs();
        sharedPrefs.edit().putString(OFF_MODE_STATE_PREF, "enabled").apply();
        sharedPrefs.edit().putString(".cms.off_mode.sta.state", "disabled").apply();
        sharedPrefs.edit().putString(".cms.off_mode.ap.state", "disabled").apply();
        sharedPrefs.edit().putString(".cms.off_mode.bt.state", "disabled").apply();
        CmsContext ctx = mock(CmsContext.class);
        doAnswer(i -> sharedPrefs).when(ctx).getSharedPreferences();
        ConnectionManagementServiceImpl c = new MockCmsImpl(ctx, null, null, null, null);

        c.turnOffBluetooth(cb);
        verify(cb, times(1)).onFinish(STATUS_ONHOLD_DUE_TO_OFF_MODE);
    }

    public void testRequestProjectionIfApIsNotPermitted() {
        ConnectionManagementServiceImpl service = getService();
        CmsCallback cb = new CmsCallback();
        getContext().setSystemProperty("persist.vendor.ap_allowed", "false");

        service.requestProjection(1, Constants.Events.EV_START_ANDROID_AUTO_FORCE, cb);
        // Device does not exists - ok
        assertEquals(Constants.CMS_IS_NOT_READY_FOR_USING, cb.getResult());

        service.requestProjection(1, Constants.Events.EV_START_WIFI_ANDROID_AUTO_AUTO, cb);
        assertEquals(Constants.WIFI_AP_IS_NOT_PERMITTED, cb.getResult());
    }

    public void testRequestProjectionWithWireDmmLinkType() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        LockableCmsCallback cb = new LockableCmsCallback();

        service.requestProjectionInternal(device.getId(), Constants.Events.EV_START_CARPLAY_FORCE,
                cb);

        Mockito.verify(getDeviceMirrorManager(), Mockito.times(1)).connect(
                any(DeviceMirrorDevice.class), anyInt());
    }

    public void testGetCurrentCountryCodeWithException() throws IOException {
        ConnectionManagementService context = getContext();
        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        CountryCodeTableProvider provider = Mockito.mock(CountryCodeTableProvider.class);
        Ref<String> countryCode = new Ref<>();

        doAnswer(i -> provider).when(context).getOriginalCountryCodeTable();
        Mockito.when(provider.readTable()).thenThrow(new IOException());
        Mockito.doAnswer(i -> {
            countryCode.set(i.getArgument(0));
            return true;
        }).when(wifiManager).setCountryCode(anyString());
        getContext().getLocalService(IWifiManager.class).setCountryCode();

        assertNull(countryCode.get());
        Mockito.verify(context, Mockito.times(1)).getMelcoService(eq(IVehicleInfoProvider.class));
    }

    public void testRequestProjectionInternalWithNotNullBtDevice() {
        ConnectionManagementServiceImpl service = spy(getService());
        LockableCmsCallback cb = new LockableCmsCallback();
        DeviceInformation device = service.createDevice();
        device.setExtraData(Constants.DeviceInfoKey.USB_ID, FAKE_USB_DEVICE_SERIAL_01);

        service.requestProjectionInternal(device.getId(),
                Constants.Events.EV_START_WIFI_CARPLAY_FORCE,
                cb);

        assertEquals(Constants.FAILURE_STATUS, cb.getResult(1000));
    }

    public void testRequestProjectionInternalWithNotNullUsbDevice() {
        ConnectionManagementServiceImpl service = spy(getService());
        LockableCmsCallback cb = new LockableCmsCallback();
        DeviceInformation device = service.createDevice();
        device.setExtraData(Constants.DeviceInfoKey.USB_ID, "id:" + device.getId());

        service.requestProjectionInternal(device.getId(),
                Constants.Events.EV_START_WIFI_CARPLAY_FORCE,
                cb);

        assertEquals(Constants.FAILURE_STATUS, cb.getResult(1000));
    }

    public void testRequestProjectionInternalWithLinkTypeNull() {
        ConnectionManagementServiceImpl service = spy(getService());
        LockableCmsCallback cb = new LockableCmsCallback();
        DeviceInformation device = service.createDevice();
        device.setExtraData(Constants.DeviceInfoKey.USB_ID, "id:" + device.getId());

        Mockito.when(getDeviceInformationManager()
                .setCapabilityState(anyInt(), anyString(), anyInt())).thenReturn(false);

        service.requestAction(device.getId(),
                TransitionEvent.EV_CONNECTED_HFP_BY_PHONE,
                cb);

        assertEquals(Constants.FAILURE_STATUS, cb.getResult(1000));
        assertEquals(DISACTIVE, device.getCapabilityState(CAP_BT_PHONE));
    }

    public void testRequestProjectionInternalWithWireDmmLinkType() {
        ConnectionManagementServiceImpl service = spy(getService());
        LockableCmsCallback cb = new LockableCmsCallback();
        DeviceInformation device = service.createDevice();

        service.requestProjectionInternal(device.getId(), Constants.Events.EV_START_CARPLAY_FORCE,
                cb);

        assertEquals(Constants.FAILURE_STATUS, cb.getResult(1000));
    }

    public void testRequestProjectionMtpStart() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();

        LockableCmsCallback cb = spy(new LockableCmsCallback());

        device.setCapability(CAP_MTP);
        device.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);
        device.setState(TransitionState.CONNECTED_USB.toString());

        service.requestProjection(device.getId(),
                Constants.Events.EV_START_MTP_FORCE,
                cb);

        assertEquals(ACTIVE, device.getCapabilityState(CAP_MTP));
        verify(cb).onFinish(eq(SUCCESS_STATUS));
    }

    public void testRequestProjectionMtpStartWithAbsentDev() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();

        LockableCmsCallback cb = spy(new LockableCmsCallback());

        device.setCapability(CAP_MTP);
        device.setState(TransitionState.CONNECTED_USB.toString());

        service.requestProjection(device.getId(),
                Constants.Events.EV_START_MTP_FORCE,
                cb);

        assertNotSame(ACTIVE, device.getCapabilityState(CAP_MTP));
        verify(cb).onFinish(eq(FAILURE_STATUS));
    }

    public void testRequestProjectionMtpStop() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();

        LockableCmsCallback cb = spy(new LockableCmsCallback());

        device.setCapability(CAP_MTP);
        device.setCapabilityState(CAP_MTP, ACTIVE);
        device.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);
        device.setState(TransitionState.STARTED_MTP.toString());

        doAnswer(i -> null).when(getContext()).sendBroadcastAsUser(any(Intent.class), any(UserHandle.class), anyString());

        getContext().sendBroadcastAsUser(null, null, (String) null);
        service.requestProjection(device.getId(),
                Constants.Events.EV_STOP_MTP_FORCE,
                cb);

        assertEquals(DISACTIVE, device.getCapabilityState(CAP_MTP));
        verify(cb).onFinish(eq(SUCCESS_STATUS));
    }

    public void testSetScanMode() {
        ConnectionManagementServiceImpl service = getService();
        Mockito.when(getContext().getBtAdapter().isEnabled()).thenReturn(true);
        Mockito.when(getContext().getBtAdapter().setScanMode(anyInt())).thenReturn(false);
        service.setBtVisibleForPairAndConnect("AB:AB:AB:AB:AB:AB", true);

        Mockito.verify(getCallbackManager(), Mockito.never()).notifyBtVisibleStatus(anyInt());
    }

    public void testSetBtVisibleForPairAndConnectInternalWithDisableDiscovering() {
        ConnectionManagementServiceImpl service = getService();
        BtManagerImpl btAdapter = getContext().getBtAdapter();
        final Ref<String> ref = new Ref<>("false");

        Mockito.when(btAdapter.isEnabled()).thenReturn(true);
        Mockito.when(btAdapter.isDiscovering()).thenReturn(true);
        Mockito.when(btAdapter.setScanMode(anyInt())).then(t -> {
            ref.set("true");
            return false;
        });

        service.setBtVisibleForPairAndConnect("AB:AB:AB:AB:AB:AB", true);

        assertEquals("false", ref.get());
    }

    public void testSetBtVisibleForPairAndConnectTwoTimes() {
        ConnectionManagementServiceImpl service = getService();
        BtManagerImpl btAdapter = getContext().getBtAdapter();
        final Ref<String> ref = new Ref<>("false");

        Mockito.when(btAdapter.isEnabled()).thenReturn(true);
        Mockito.when(btAdapter.isDiscovering()).thenReturn(false);
        Mockito.when(btAdapter.setScanMode(anyInt())).then(t -> {
            ref.set("true");
            return false;
        });

        service.setBtVisibleForPairAndConnect("AB:AB:AB:AB:AB:AB", true);
        service.setBtVisibleForPairAndConnect("AB:AB:AB:AB:AB:AB", true);

        verify(btAdapter, times(2)).setScanMode(SCAN_MODE_CONNECTABLE_DISCOVERABLE);
        assertEquals("true", ref.get());
    }

    public void testRemoveDeviceWithNullDevice() {
        ConnectionManagementServiceImpl service = getService();
        assertEquals(Constants.RemoveDeviceStatus.ERROR, service.removeDevice(1));
    }

    public void testNotifyBluetoothPairingRequest() throws IOException {
        getService().notifyBluetoothPairingRequest("00:00:00:00:00:00", "223344");
        Mockito.verify(getCallbackManager(), times(1)).notifyBluetoothPairingRequest(anyString(),
                anyString());

        getService().notifyBluetoothPairingRequest("00:00:00:00:00:00", "");
        Mockito.verify(getCallbackManager(), times(1)).notifyBluetoothPairingRequest(anyString(),
                anyString());

        getService().notifyBluetoothPairingRequest("", "110033");
        Mockito.verify(getCallbackManager(), times(1)).notifyBluetoothPairingRequest(anyString(),
                anyString());
    }

    public void testSetVisibleForPairingAndConnectIfAdapterOff() {
        BtManagerImpl btAdapter = getContext().getBtAdapter();
        final Ref<Boolean> scanModeStateCalled = new Ref<>(false);
        final Ref<Boolean> btEnableCalled = new Ref<>(false);

        Mockito.doAnswer(i -> {
            btEnableCalled.set(true);
            return true;
        }).when(btAdapter).enable();
        Mockito.when(btAdapter.setScanMode(SCAN_MODE_CONNECTABLE_DISCOVERABLE))
                .then(i -> {
                    scanModeStateCalled.set(true);
                    return true;
                });

        getService().setBtVisibleForPairAndConnect("00:AA:00:00:DD:00", true);
        assertTrue("If bt should be enable if adapter is off", btEnableCalled.get());
        assertFalse("Scan mode cannot be set if adapter is off", scanModeStateCalled.get());

        Mockito.when(btAdapter.isEnabled()).then(i -> true);
        btEnableCalled.set(false);

        Intent changedBtStatusToOn = new Intent(BluetoothAdapter.ACTION_STATE_CHANGED);
        changedBtStatusToOn.putExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.STATE_ON);
        getActionReceiver().onReceive(getContext(), changedBtStatusToOn);

        assertFalse("If bt enabled then it should not be enabled anymore",
                btEnableCalled.get());
        assertTrue("Scan mode should be connectible", scanModeStateCalled.get());
    }

    public void testSetVisibleForPairingAndConnectIfAdapterOn() {
        BtManagerImpl btAdapter = getContext().getBtAdapter();
        final Ref<Boolean> scanModeStateCalled = new Ref<>(false);
        final Ref<Boolean> btEnableCalled = new Ref<>(false);

        Mockito.when(btAdapter.isEnabled()).thenReturn(true);
        Mockito.doAnswer(i -> {
            btEnableCalled.set(true);
            return true;
        }).when(btAdapter).enable();
        Mockito.when(btAdapter.setScanMode(SCAN_MODE_CONNECTABLE_DISCOVERABLE))
                .then(i -> {
                    scanModeStateCalled.set(true);
                    return true;
                });

        getService().setBtVisibleForPairAndConnect("00:AA:00:00:DD:00", true);

        assertFalse("If bt enabled then it should not be enabled anymore",
                btEnableCalled.get());
        assertTrue("Scan mode should be connectible", scanModeStateCalled.get());
    }

    public void testSetVisibleForPairingAndConnectDisable() {
        BtManagerImpl btAdapter = getContext().getBtAdapter();
        final Ref<Boolean> scanModeStateCalled = new Ref<>(false);
        final Ref<Boolean> btEnableCalled = new Ref<>(false);

        Mockito.when(btAdapter.isEnabled()).thenReturn(true);
        Mockito.doAnswer(i -> {
            btEnableCalled.set(true);
            return true;
        }).when(btAdapter).enable();
        Mockito.when(btAdapter.setScanMode(BluetoothAdapter.SCAN_MODE_NONE))
                .then(i -> {
                    scanModeStateCalled.set(true);
                    return true;
                });

        getService().setBtVisibleForPairAndConnect("00:AA:00:00:DD:00", false);
        assertFalse("If bt enabled then it should not be enabled anymore",
                btEnableCalled.get());
        assertTrue("Scan mode should be set to NONE", scanModeStateCalled.get());
    }

    public void testConnectHfp() {
        BluetoothProfileListenerAdapter btProfileAdapter = getContext()
                .getLocalService(IBtManager.class)
                .getBtProfileAdapter();
        btProfileAdapter.listenProfiles(getContext());

        getService().connectHfpDevice("11:22:33:44:55:66");
        List<BluetoothDevice> connectedDevices = getHfpProfile().getConnectedDevices();
        assertEquals(1, connectedDevices.size());
        assertEquals("11:22:33:44:55:66", connectedDevices.get(0).getAddress());
    }

    public void testAcceptBluetoothPairingRequest() throws RemoteException {
        IDeviceManagerService deviceManagerService = getDeviceManagerService();
        Ref<BluetoothDevice> acceptedBtDevice = new Ref<>();
        Mockito.doAnswer(i -> {
            acceptedBtDevice.set((BluetoothDevice) i.getArguments()[0]);
            return true;
        }).when(deviceManagerService).acceptPairingRequest(any(BluetoothDevice.class));
        getService().acceptBluetoothPairingRequest("AA:DD:CC:BB:FF:EE");

        assertEquals("AA:DD:CC:BB:FF:EE", acceptedBtDevice.get().getAddress());
    }

    public void testAcceptBluetoothPairingRequestWithException() throws RemoteException {
        IDeviceManagerService deviceManagerService = getDeviceManagerService();
        Mockito.doThrow(new DeadObjectException())
                .when(deviceManagerService).acceptPairingRequest(any(BluetoothDevice.class));
        try {
            getService().acceptBluetoothPairingRequest("AA:AD:CF:BC:FD:BE");
        } catch (Exception e) {
            fail("Exceptions are not expected: " + e.getMessage());
        }
    }

    public void testRequestProjectionWithUnknownAction() {
        getService().createDevice();
        Ref<Integer> result = new Ref<>(-1);
        getService().requestProjection(0, -1, new MockCmsCallback(null) {
            @Override
            public void finish(int i) {
                result.set(i);
            }
        });

        assertEquals(Constants.UNKNOWN_EVENT_STATUS, result.get().intValue());
    }

    public void testGetSupportedWirelessModesListIfCountryCodeIsNull() throws Exception {
        CountryCodeTableProvider mock = mock(CountryCodeTableProvider.class);
        Mockito.when(getContext().getOriginalCountryCodeTable()).thenReturn(mock);
        Mockito.when(mock.readTable()).thenReturn(null);
        assertEquals(WIFI_MODE_NONE,
                getService().getSupportedWirelessModesList());
    }

    public void testVendorElementsSetup() {
        final String VENDOR_ELEMENTS_PROPERTY_SIZE = "vendor.cms.vendor_elements.size";
        final String VENDOR_ELEMENTS_PROPERTY_HEAD = "vendor.cms.vendor_elements.";

        WifiManagerImpl wifiManager = new WifiManagerImpl(getContext());

        String testStr1 = "1234567890";
        wifiManager.addVenSysProp(testStr1);
        assertEquals(1,
                Integer.parseInt(getContext().getSystemProperty(VENDOR_ELEMENTS_PROPERTY_SIZE)));
        assertEquals(testStr1,
                getContext().getSystemProperty(VENDOR_ELEMENTS_PROPERTY_HEAD+0));

        String testStr2 = "akldfg'alkwkrtj'wlketjg'etlgw'rkltjgw'egw'lktm'wrtmb'wrk"
                + "ltmn'wklrtn'wklrnt'wlkrntrtmg'w;klr";
        wifiManager.addVenSysProp(testStr2);
        assertEquals(1,
                Integer.parseInt(getContext().getSystemProperty(VENDOR_ELEMENTS_PROPERTY_SIZE)));
        assertEquals(testStr2,
                getContext().getSystemProperty(VENDOR_ELEMENTS_PROPERTY_HEAD+0));

        String testStr3 = "akldfg'alkwkrtj'wlketjg'etlgw'rkltjgw'egw'lktm'wrtmb'wrkltmn'wklr"
                + "tn'wklrnt'wlkrntrtmg'w;klrrkjgnb'klrtw';lrktnh'wrkltnh'rknth";
        wifiManager.addVenSysProp(testStr3);
        assertEquals(2,
                Integer.parseInt(getContext().getSystemProperty(VENDOR_ELEMENTS_PROPERTY_SIZE)));
        assertEquals(testStr3.substring(0, 91),
                getContext().getSystemProperty(VENDOR_ELEMENTS_PROPERTY_HEAD+0));
        assertEquals(testStr3.substring(91),
                getContext().getSystemProperty(VENDOR_ELEMENTS_PROPERTY_HEAD+1));

    }

    public void testUpdateBtDeviceInfoList() {
        getService().addBtDevice("Device 1", "00:11:22:33:44:55");
        DeviceInformation device1 = getService()
                .getDevicesByQuery(new DeviceQuery().eqBTMac("00:11:22:33:44:55")).stream()
                .findFirst()
                .orElse(null);

        DeviceInformation device2 = getService().createDevice();

        getService().addBtDevice("Device 1", "55:44:33:22:11:00");
        DeviceInformation device3 = getService()
                .getDevicesByQuery(new DeviceQuery().eqBTMac("55:44:33:22:11:00")).stream()
                .findFirst()
                .orElse(null);

        getContext().getLocalService(IDeviceInfoManager.class).onAppStart();

        getService().updateBtDevicesInfoList();

        // check device connection state
        assertFalse(device1.getConnected().contains(CONN_A2DP));
        assertFalse(device1.getConnected().contains(CONN_HFP));
        assertFalse(device1.getConnected().contains(CONN_BT));
        assertEquals(TransitionState.DISCONNECTED_ALL.toString(), device1.getState());

        assertFalse(device2.getConnected().contains(CONN_A2DP));
        assertFalse(device2.getConnected().contains(CONN_HFP));
        assertFalse(device2.getConnected().contains(CONN_BT));
        assertEquals(TransitionState.DISCONNECTED_ALL.toString(), device2.getState());

        assertFalse(device3.getConnected().contains(CONN_A2DP));
        assertFalse(device3.getConnected().contains(CONN_HFP));
        assertFalse(device3.getConnected().contains(CONN_BT));
        assertEquals(TransitionState.DISCONNECTED_ALL.toString(), device3.getState());

        // create and connect bt devices
        createBtDevice("00:11:22:33:44:55", new int[]{BluetoothProfile.A2DP_SINK});
        createBtDevice("55:44:33:22:11:00", new int[]{BluetoothProfile.HEADSET_CLIENT});

        // update devices
        getService().updateBtDevicesInfoList();

        // check devices
        assertTrue(device1.getConnected().contains(CONN_A2DP));
        assertFalse(device1.getConnected().contains(CONN_HFP));
        assertTrue(device1.getConnected().contains(CONN_BT));
        assertEquals(TransitionState.STARTED_BT_AUDIO.toString(), device1.getState());

        assertFalse(device2.getConnected().contains(CONN_A2DP));
        assertFalse(device2.getConnected().contains(CONN_HFP));
        assertFalse(device2.getConnected().contains(CONN_BT));
        assertEquals(TransitionState.DISCONNECTED_ALL.toString(), device2.getState());

        assertFalse(device3.getConnected().contains(CONN_A2DP));
        assertTrue(device3.getConnected().contains(CONN_HFP));
        assertTrue(device3.getConnected().contains(CONN_BT));
        assertEquals(TransitionState.STARTED_BT_PHONE.toString(), device3.getState());
    }

    public void testVendorElementsClear() {
        final String VENDOR_ELEMENTS_PROPERTY_SIZE = "vendor.cms.vendor_elements.size";
        final String VENDOR_ELEMENTS_PROPERTY_HEAD = "vendor.cms.vendor_elements.";

        WifiManagerImpl wifiManager = new WifiManagerImpl(getContext());

        String testStr1 = "1234567890";
        wifiManager.addVenSysProp(testStr1);
        wifiManager.delVenSysProp(1);
        assertNull(getContext().getSystemProperty(VENDOR_ELEMENTS_PROPERTY_SIZE));
        assertNull(getContext().getSystemProperty(VENDOR_ELEMENTS_PROPERTY_HEAD+0));

        String testStr2 = "akldfg'alkwkrtj'wlketjg'etlgw'rkltjgw'egw'lktm'wrtmb'wrkltmn'wklrtn"
                + "'wklrnt'wlkrntrtmg'w;klr";
        wifiManager.addVenSysProp(testStr2);
        wifiManager.delVenSysProp(1);
        assertNull(getContext().getSystemProperty(VENDOR_ELEMENTS_PROPERTY_SIZE));
        assertNull(getContext().getSystemProperty(VENDOR_ELEMENTS_PROPERTY_HEAD+0));

        String testStr3 = "akldfg'alkwkrtj'wlketjg'etlgw'rkltjgw'egw'lktm'wrtmb'wrkltmn'wklr"
                + "tn'wklrnt'wlkrntrtmg'w;klrrkjgnb'klrtw';lrktnh'wrkltnh'rknth";
        wifiManager.addVenSysProp(testStr3);
        wifiManager.delVenSysProp(2);
        assertNull(getContext().getSystemProperty(VENDOR_ELEMENTS_PROPERTY_SIZE));
        assertNull(getContext().getSystemProperty(VENDOR_ELEMENTS_PROPERTY_HEAD+0));
        assertNull(getContext().getSystemProperty(VENDOR_ELEMENTS_PROPERTY_HEAD+1));

    }

    public void testGetMediaHubDescriptors() {
        IUsbManager usbManager = mock(IUsbManager.class);
        MediaHubDescriptor mhDescriptor = new MediaHubDescriptor("",
                Usb.USB1,
                Location.FRONT,
                GroupMode.NORMAL,
                1111,
                2222,
                30);
        doAnswer(i -> Collections.singletonList(mhDescriptor))
                .when(usbManager)
                .getMediaHubDescriptors();

        CmsContext ctx = mock(CmsContext.class);
        doAnswer(i -> usbManager).when(ctx).getLocalService(eq(IUsbManager.class));

        ConnectionManagementServiceImpl c = new MockCmsImpl(ctx, null, null, null, null);
        List<MediaHubDescriptor> descriptors = c.getMediaHubDescriptors();
        assertEquals(1, descriptors.size());
        MediaHubDescriptor result = descriptors.get(0);
        assertEquals(30, result.getPort());
        assertEquals(Usb.USB1, result.getUsb());
        assertEquals(Location.FRONT, result.getLocation());
    }

    public void testSetMediaHubGroupMode() {
        IUsbManager usbManager = mock(IUsbManager.class);
        MediaHubDescriptor mhDescriptor = new MediaHubDescriptor("",
                Usb.USB1,
                Location.FRONT,
                GroupMode.NORMAL,
                1111,
                2222,
                30);
        InternalMHDescriptor internalMhDescriptor = new InternalMHDescriptor(VehicleLine.FIAT_TORO,
                "123",
                mhDescriptor);
        CmsContext ctx = mock(CmsContext.class);
        doAnswer(i -> Collections.singletonList(internalMhDescriptor)).when(
                usbManager).getMediaHubDescriptors();
        doAnswer(i -> {
            internalMhDescriptor.getDescriptor().setGroupMode(1);
            return true;
        }).when(usbManager).setMediaHubGroupMode(anyInt(), anyInt());

        Mockito.when(ctx.getLocalService(IUsbManager.class)).thenReturn(usbManager);
        ConnectionManagementServiceImpl c = new MockCmsImpl(ctx, null, null, null, null);
        c.setUsbGroupMode(1, 1);
        assertEquals(1, internalMhDescriptor.getDescriptor().getGroupMode());
    }

    public void testGetMediaHubGroupMode() {
        MediaHubDescriptor mhDescriptor = new MediaHubDescriptor("",
                Usb.USB1,
                Location.FRONT,
                GroupMode.NORMAL,
                1111,
                2222,
                30);
        InternalMHDescriptor internalMhDescriptor = new InternalMHDescriptor(VehicleLine.FIAT_TORO,
                "123",
                mhDescriptor);
        IUsbManager usbManager = mock(IUsbManager.class);
        CmsContext ctx = mock(CmsContext.class);
        doAnswer(i -> Collections.singletonList(internalMhDescriptor)).when(
                usbManager).getMediaHubDescriptors();
        Mockito.when(ctx.getLocalService(IUsbManager.class)).thenReturn(usbManager);
        ConnectionManagementServiceImpl c = new MockCmsImpl(ctx, null, null, null, null);
        assertEquals(0, c.getUsbGroupMode(1));
    }

    public void testGetApInterfaceNamen() {
        String interfaceName = getService().getApInterfaceName();
        assertEquals("wlan1", interfaceName);
    }

    public void testForceSuspendedCheck() {
        UsbObserver usbObserver = new UsbObserver(getContext(),
                getService(),
                getDeviceInformationManager(),
                getCallbackManager());

        IUsbManager usbManager = getContext().getLocalService(IUsbManager.class);

        getContext().getLocalService(CmsUEventObserver.class).setUsbObserver(usbObserver);
        DeviceInformation di = getDeviceInformationManager().createDevice();
        di.setExtraData(UsbObserver.SYS_CONFIGURED, "true");
        di.setConnected(CONN_USB);

        UsbDescriptor usbDescriptor = new UsbDescriptor(di.getId());
        doAnswer(i -> usbDescriptor)
                .when(usbManager)
                .getLastFrontPortDevice();

        String devPath1 = getClass().getResource(SuspendRetriever.ROLE_SWITCH_STATE).getPath();
        String devPath2 = getClass().getResource("").getPath();
        getContext()
                .getSharedPreferences()
                .edit()
                .putString(SuspendRetriever.ROLE_SWITCH_STATE, devPath1)
                .apply();

        boolean suspended = getService().forceCheckSuspendedUsbState();
        assertFalse(suspended);
        assertEquals("true", di.getExtraData(UsbObserver.SYS_CONFIGURED));
        assertTrue(di.getConnected().contains(CONN_USB));

        getContext()
                .getSharedPreferences()
                .edit()
                .putString(SuspendRetriever.ROLE_SWITCH_STATE, devPath2)
                .apply();

        suspended = getService().forceCheckSuspendedUsbState();
        assertTrue(suspended);
    }

    public void testPollingSuspendedCheck() throws Exception {
        UsbObserver usbObserver = new UsbObserver(getContext(),
                getService(),
                getDeviceInformationManager(),
                getCallbackManager());

        IUsbManager usbManager = getContext().getLocalService(IUsbManager.class);

        getContext().getLocalService(CmsUEventObserver.class).setUsbObserver(usbObserver);
        DeviceInformation di = getDeviceInformationManager().createDevice();
        di.setExtraData(UsbObserver.SYS_CONFIGURED, "true");
        di.setConnected(CONN_USB);

        UsbDescriptor usbDescriptor = new UsbDescriptor(di.getId());
        doAnswer(i -> usbDescriptor)
                .when(usbManager)
                .getLastFrontPortDevice();

        String devPath1 = getClass().getResource(SuspendRetriever.ROLE_SWITCH_STATE).getPath();
        String devPath2 = getClass().getResource("").getPath();
        getContext()
                .getSharedPreferences()
                .edit()
                .putString(SuspendRetriever.ROLE_SWITCH_STATE, devPath1)
                .apply();

        getService().setSwitchModeFlag(di.getId());
        assertEquals("true", di.getExtraData(UsbObserver.SYS_CONFIGURED));
        assertTrue(di.getConnected().contains(CONN_USB));

        Thread.sleep(300);
        getContext()
                .getSharedPreferences()
                .edit()
                .putString(SuspendRetriever.ROLE_SWITCH_STATE, devPath2)
                .apply();

        Thread.sleep(300);
        assertFalse(usbManager.stopDisconnectPolling());
    }

    public void testRequestSwitchWifiAdaptersWhenPermissionIsDenied() {
        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_AP, FLAG_WIFI_AP, FLAG_WIFI_AP, 0);
        getContext().setAccessPermission(ACCESS_MELCO_CMS_WIFI, false);

        assertThrows(SecurityException.class, () -> getService().requestSwitchWifiAdapters(info,
                mock(IWifiModeCallback.class)));
        getContext().setAccessPermission(ACCESS_MELCO_CMS_WIFI, true);
    }

    public void testSwitchWiFiModeWhenPermissionIsDenied() {
        getContext().setAccessPermission(ACCESS_MELCO_CMS_WIFI, false);

        assertThrows(SecurityException.class,
                () -> getService().switchWifiMode(MODE_WIFI_ALL.getMask(), true));
        getContext().setAccessPermission(ACCESS_MELCO_CMS_WIFI, true);
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        getContext().getProperties().setProperty(UsbManagerImpl.LINUX_USB_DEVICE_PATH, "/");
    }

    private void mockWaitDrvState() {
        SharedPreferences.Editor editor = getContext().getSharedPreferences().edit();
        editor.putInt(WLAN_DRIVER_TIMEOUT_KEY, 500);
        editor.putInt(RETRIEVE_WLAN_TIME_KEY, 100);
        editor.putString(WLAN_DRIVER_PATH_KEY, "test");
        editor.apply();
    }

    private WifiManager setupWifiApMock(int wifiState, boolean isWifiApEnabled) {
        WifiManager wifiManager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApState()).thenReturn(wifiState);
        Mockito.when(wifiManager.isWifiApEnabled()).thenReturn(isWifiApEnabled);
        return wifiManager;
    }

    private boolean checkWifiPasswordState(CallbackResult cb) {
        ConnectionManagementServiceImpl service = getService();
        SharedPreferences wifiPref = getContext().getSharedPreferences();

        String beforePass = wifiPref.getString("wifi_preshared_key", "");
        service.resetWifiPasswordForProjection(cb);
        final Intent intent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        intent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE,
                WifiManager.WIFI_AP_STATE_DISABLED);
        getActionReceiver().onReceive(getContext(), intent);
        String afterPass = wifiPref.getString("wifi_preshared_key", "");

        return !beforePass.equals(afterPass);
    }

    private void mockDmmConnect(ConnectionManagementServiceImpl service, DeviceMirrorManager dmm) {
        Mockito.when(dmm.connect(Mockito.any(DeviceMirrorDevice.class), Mockito.any(int.class)))
                .thenAnswer(i -> {
                    Object[] args = i.getArguments();
                    service.getDeviceMirrorListenerImpl().onStatusChanged(
                            (DeviceMirrorDevice) args[0],
                            DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal(),
                            0);
                    return true;
                });
    }

    private void mockDmmDisconnect(ConnectionManagementServiceImpl service,
            DeviceMirrorManager dmm) {
        Mockito.when(dmm.disconnect(Mockito.any(DeviceMirrorDevice.class)))
                .thenAnswer(i -> {
                    Object[] args = i.getArguments();
                    DeviceMirrorDevice arg = (DeviceMirrorDevice) args[0];
                    service.unsetCapability(arg.getDeviceId(), CAP_ANDROIDAUTO + " " + CAP_MTP);
                    service.getDeviceMirrorListenerImpl().onStatusChanged(
                            arg,
                            DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal(),
                            0);
                    return true;
                });
    }

    public static class Ref<T> {
        private T mValue;

        public Ref() {
            this(null);
        }

        public Ref(T defaultValue) {
            mValue = defaultValue;
        }

        public T get() {
            return mValue;
        }

        public void set(T value) {
            mValue = value;
        }
    }

    public static final class CallbackResult extends MockCmsCallback {

        private int mResult;

        public CallbackResult(LogCMS log) {
            super(log);
        }

        public int getResult() {
            return mResult;
        }

        @Override
        public void finish(int i) {
            mResult = i;
        }
    }
}
