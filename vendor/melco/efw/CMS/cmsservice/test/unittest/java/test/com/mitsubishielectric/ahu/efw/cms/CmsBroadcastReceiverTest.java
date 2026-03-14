/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static android.hardware.usb.UsbManager.ACTION_USB_DEVICE_ATTACHED;
import static android.hardware.usb.UsbManager.ACTION_USB_DEVICE_DETACHED;

import static com.mitsubishielectric.ahu.efw.cms.ConnectionManagementService.RETURN_SM_BACK_TO_NORMAL;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.NOTIFY_CONNECTION_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_A2DP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_HFP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.BT_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDPRODUCT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDVENDOR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.INVALID_DEVICE_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_AP_STATE_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_AP_STATE_DISABLING;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_AP_STATE_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_AP_STATE_ENABLING;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_AP_STATE_FAILED;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.bluetooth.BluetoothA2dpSink;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHeadsetClient;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.net.ConnectivityManager;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiDevice;
import android.net.wifi.WifiManager;
import android.os.Handler;

import com.mitsubishielectric.ahu.efw.cms.broadcastreceiver.CmsBroadcastReceiver;
import com.mitsubishielectric.ahu.efw.cms.broadcastreceiver.ICmsBrReceiver;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContext;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsImpl;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbDescriptor;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class CmsBroadcastReceiverTest extends BaseLogCompareTest {

    private static final int WIFI_NOTIFICATION_DELAY_MS = 2000;
    private final Handler mHandler = new Handler();
    private ICmsBrReceiver mReceiver;

    public void testUsbAttachAndDetach() {
        Intent intent = new Intent(ACTION_USB_DEVICE_ATTACHED);
        intent.putExtra(UsbManager.EXTRA_DEVICE, getDefaultUsbDevice());
        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one device ", 1, getService().getDevices().size());
        assertFalse("USB_ROLE_SWITCH must be false on usb connect",
                getService().isRoleSwitch(0));
        assertTrue("Expected connection by USB",
                getService().getDeviceInformation(0)
                        .getConnected()
                        .contains(CONN_USB));

        // Detach for previously attached
        intent = new Intent(ACTION_USB_DEVICE_DETACHED);
        intent.putExtra(UsbManager.EXTRA_DEVICE, getDefaultUsbDevice());
        mReceiver.handle(getContext(), intent);

        assertFalse("Expected no usb connection",
                getService().getDeviceInformation(0)
                        .getConnected()
                        .contains(CONN_USB));
        assertFalse("USB_ROLE_SWITCH must be false on usb connect",
                getService().isRoleSwitch(0));
        assertEquals("Expected one device in collection", 1, getService().getDevices().size());

    }

    public void testDetachWithDeviceStateConfigured() {
        Intent intent = new Intent(ACTION_USB_DEVICE_ATTACHED);
        intent.putExtra(UsbManager.EXTRA_DEVICE, getDefaultUsbDevice());
        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one device ", 1, getService().getDevices().size());
        DeviceInformation info = getService().getDevices().get(0);
        getContext().getLocalService(IUsbManager.class).setConfigured(info.getId());

        intent = new Intent(ACTION_USB_DEVICE_DETACHED);
        intent.putExtra(UsbManager.EXTRA_DEVICE, getDefaultUsbDevice());
        mReceiver.handle(getContext(), intent);

        Mockito.verify(getCallbackManager(), never()).onUsbDeviceDetach(anyInt(),
                any(),
                anyBoolean(),
                anyInt());
    }

    public void testAttachAndDetachWithChangedSerial() {
        // device 3-1.2 in test data
        String sysFs = BaseLogCompareTest.class.getResource("/FakeSysBusUsbDevices").getPath();
        getContext().getProperties().setProperty(UsbManagerImpl.LINUX_USB_DEVICE_PATH, sysFs);

        UsbDevice usbDevice = mock(UsbDevice.class);
        doAnswer(i -> "123765396174172").when(usbDevice).getSerialNumber();
        doAnswer(i -> "/dev/bus/usb/003/003").when(usbDevice).getDeviceName();
        doAnswer(i -> 10646).when(usbDevice).getVendorId();
        doAnswer(i -> 279).when(usbDevice).getProductId();

        doAttach(usbDevice);
        DeviceInformation di = getService().getDeviceInformation(0);
        assertTrue(di.getConnected().contains(CONN_USB));

        doAnswer(i -> "xxx").when(usbDevice).getSerialNumber();

        doDetach(usbDevice);
        assertFalse(di.getConnected().contains(CONN_USB));

        doAttach(usbDevice);
        assertFalse(di.getConnected().contains(CONN_USB));

        doAnswer(i -> "123765396174172").when(usbDevice).getSerialNumber();
        doAttach(usbDevice);
        assertTrue(di.getConnected().contains(CONN_USB));
    }

    private void doDetach(UsbDevice usbDevice) {
        Intent detachIntent = new Intent(ACTION_USB_DEVICE_DETACHED);
        detachIntent.putExtra(UsbManager.EXTRA_DEVICE, usbDevice);
        mReceiver.handle(getContext(), detachIntent);
    }

    private void doAttach(UsbDevice usbDevice) {
        Intent detachIntent = new Intent(ACTION_USB_DEVICE_ATTACHED);
        detachIntent.putExtra(UsbManager.EXTRA_DEVICE, usbDevice);
        mReceiver.handle(getContext(), detachIntent);
    }

    public void testOnUsbDetachWhenDeviceWasRemoved() {
        ConnectionManagementServiceImpl service = getService();
        DeviceInformation device = service.createDevice();
        device.setExtraData(USB_ID,
                getDefaultUsbDevice().getSerialNumber());

        device.setConnected(CONN_USB);
        Intent intent = new Intent(ACTION_USB_DEVICE_DETACHED);

        intent.putExtra(UsbManager.EXTRA_DEVICE, getDefaultUsbDevice());

        service.removeDevice(device.getId());

        assertEquals(1, getDeviceInformationManager().getRemovedDevices().size());

        mReceiver.handle(getContext(), intent);

        Mockito.verify(getCallbackManager()).onUsbDeviceDetach(eq(device.getId()),
                any(UsbDevice.class),
                eq(false),
                anyInt());

        DeviceInformation nextDevice = service.createDevice();
        nextDevice.setExtraData(USB_ID,
                getDefaultUsbDevice().getSerialNumber());
        nextDevice.setState(TransitionState.DISCONNECTED_ALL.toString());

        intent = new Intent(ACTION_USB_DEVICE_DETACHED);
        intent.putExtra(UsbManager.EXTRA_DEVICE, getDefaultUsbDevice());

        service.removeDevice(nextDevice.getId());

        assertEquals(0, getDeviceInformationManager().getRemovedDevices().size());
    }

    public void testUsbAttachWithUsbRoleSwitch() {
        Intent intent = new Intent(ACTION_USB_DEVICE_ATTACHED);
        UsbDevice usbDevice = getDefaultUsbDevice();
        intent.putExtra(UsbManager.EXTRA_DEVICE, usbDevice);

        DeviceInformation di = getService().createDevice();
        setUsbDataFor(di, usbDevice);

        getService().setSwitchModeFlag(di.getId());

        mReceiver.handle(getContext(), intent);

        // CACDF-20582
        assertTrue("Expected connection by usb", di.getConnected().contains(CONN_USB));
        assertEquals("Expected one device",1, getService().getDevices().size() );
    }

    public void testUsbDetachIfDeviceInformationExists() {
        DeviceInformation info = getService().createDevice();
        getService().setDeviceExtraData(info.getId(), USB_ID,
                getDefaultUsbDevice().getSerialNumber());
        info.setConnected(CONN_USB);

        assertTrue("Expected usb connection",
                getService().getDeviceInformation(0)
                        .getConnected()
                        .contains(CONN_USB));

        Intent intent = new Intent(ACTION_USB_DEVICE_DETACHED);

        intent.putExtra(UsbManager.EXTRA_DEVICE, getDefaultUsbDevice());

        mReceiver.handle(getContext(), intent);

        assertFalse("Expected no usb connection",
                getService().getDeviceInformation(0)
                        .getConnected()
                        .contains(CONN_USB));

        assertFalse("Unexpected USB_ROLE_SWITCH",
                getService().isRoleSwitch(0));

        assertEquals("Expected one device in collection", 1, getService().getDevices().size());
    }

    public void testHubPortClearing() {
        DeviceInformation info = getService().createDevice();
        getService().setDeviceExtraData(info.getId(), USB_ID,
                getDefaultUsbDevice().getSerialNumber());
        info.setConnected(CONN_USB);
        info.setExtraData(Constants.DeviceInfoKey.USB_HUBPORTNUM, "2");
        info.setExtraData(DeviceInfoKey.USB_PORTNUM, "2");
        info.setExtraData(DeviceInfoKey.USB_BUSNUM, "3");

        assertTrue("Expected usb connection",
                getService().getDeviceInformation(0)
                        .getConnected()
                        .contains(CONN_USB));

        Intent intent = new Intent(ACTION_USB_DEVICE_DETACHED);

        intent.putExtra(UsbManager.EXTRA_DEVICE, getDefaultUsbDevice());

        mReceiver.handle(getContext(), intent);

        assertFalse("Expected no usb connection",
                getService().getDeviceInformation(0)
                        .getConnected()
                        .contains(CONN_USB));

        assertFalse("Unexpected USB_ROLE_SWITCH",
                getService().isRoleSwitch(0));

        assertEquals("Expected one device in collection", 1,
                getService().getDevices().size());
        assertNull(info.getExtraData(DeviceInfoKey.USB_HUBPORTNUM));
        assertNull(info.getExtraData(DeviceInfoKey.USB_BUSNUM));
        assertNull(info.getExtraData(DeviceInfoKey.USB_PORTNUM));
    }

    public void testHubPortClearingWithRoleSwitch() {
        DeviceInformation info = getService().createDevice();
        getService().setDeviceExtraData(info.getId(), USB_ID,
                getDefaultUsbDevice().getSerialNumber());
        info.setConnected(CONN_USB);
        info.setExtraData(Constants.DeviceInfoKey.USB_HUBPORTNUM, "2");
        info.setExtraData(DeviceInfoKey.USB_PORTNUM, "2");
        info.setExtraData(DeviceInfoKey.USB_BUSNUM, "3");
        getService().setSwitchModeFlag(info.getId());

        assertTrue("Expected usb connection",
                getService().getDeviceInformation(0)
                        .getConnected()
                        .contains(CONN_USB));

        Intent intent = new Intent(ACTION_USB_DEVICE_DETACHED);

        intent.putExtra(UsbManager.EXTRA_DEVICE, getDefaultUsbDevice());

        mReceiver.handle(getContext(), intent);

        assertTrue("Unexpected USB_ROLE_SWITCH",
                getService().isRoleSwitch(info.getId()));

        assertEquals("Expected one device in collection", 1,
                getService().getDevices().size());
        assertNull(info.getExtraData(DeviceInfoKey.USB_HUBPORTNUM));
        assertNull(info.getExtraData(DeviceInfoKey.USB_BUSNUM));
        assertNull(info.getExtraData(DeviceInfoKey.USB_PORTNUM));
    }

    public void testHandleUsbDeviceAttachIfSerialNumberIsNull() {
        UsbDevice usb = Mockito.mock(UsbDevice.class);

        Mockito.when(usb.getSerialNumber()).thenReturn(null);

        Intent intent = new Intent(ACTION_USB_DEVICE_ATTACHED);
        intent.putExtra(UsbManager.EXTRA_DEVICE, usb);

        int sizeBefore = getService().getDeviceInformationManager().getDevices().size();
        mReceiver.handle(getContext(), intent);
        int sizeAfter = getService().getDeviceInformationManager().getDevices().size();

        assertEquals(sizeBefore, sizeAfter);
    }

    public void testHandleUsbDeviceDetachIfSerialNumberIsNull() {
        UsbDevice usb = Mockito.mock(UsbDevice.class);

        Mockito.when(usb.getSerialNumber()).thenReturn(null);

        Intent intent = new Intent(ACTION_USB_DEVICE_DETACHED);
        intent.putExtra(UsbManager.EXTRA_DEVICE, usb);

        int sizeBefore = getService().getDeviceInformationManager().getDevices().size();
        mReceiver.handle(getContext(), intent);
        int sizeAfter = getService().getDeviceInformationManager().getDevices().size();

        assertEquals(sizeBefore, sizeAfter);
        Mockito.verify(getCallbackManager(), Mockito.never()).onUsbDeviceDetach(anyInt(),
                any(UsbDevice.class),
                anyBoolean(),
                anyInt());
    }

    public void testUsbDetachWithUsbRoleSwitch() throws Exception {
        DeviceInformation di = getService().createDevice();
        di.setConnected(CONN_USB);
        getService().setSwitchModeFlag(di.getId());
        getService().setDeviceExtraData(di.getId(), USB_ID, getDefaultUsbDevice().getSerialNumber());

        UsbDevice usb = getDefaultUsbDevice();
        Intent intent = new Intent(ACTION_USB_DEVICE_DETACHED);
        intent.putExtra(UsbManager.EXTRA_DEVICE, usb);

        assertTrue("Expected connected by usb", di.getConnected().contains(CONN_USB));

        mReceiver.handle(getContext(), intent);

        assertTrue("Expected no usb connection", di.getConnected().contains(CONN_USB));
        assertEquals("Expected one device in collection", 1, getService().getDevices().size());
    }

    public void testUsbDeviceAttachIfDeviceInformationExists() throws Exception {
        DeviceInformation di = getService().createDevice();
        UsbDevice usbDevice = getDefaultUsbDevice();
        setUsbDataFor(di, usbDevice);

        assertEquals("Expected no connections", 0, di.getConnected().size());

        Intent intent = new Intent(ACTION_USB_DEVICE_ATTACHED);
        intent.putExtra(UsbManager.EXTRA_DEVICE, usbDevice);

        assertEquals("Expected one device in collection", 1, getService().getDevices().size());

        mReceiver.handle(getContext(), intent);

        assertTrue("Expected connected by usb", di.getConnected().contains(CONN_USB));
    }

    public void testUsbAttachTwiceIfDeviceInformationDoesNotExists() throws Exception {
        UsbDevice usb = getDefaultUsbDevice();
        Intent intent = new Intent(ACTION_USB_DEVICE_ATTACHED);
        intent.putExtra(UsbManager.EXTRA_DEVICE, usb);

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one device in collection", 1, getService().getDevices().size());

        assertTrue("Expected connected by usb",
                getService().getDeviceInformation(0).
                        getConnected().
                        contains(CONN_USB));

        intent.setAction(ACTION_USB_DEVICE_DETACHED);

        mReceiver.handle(getContext(), intent);

        assertFalse("Expected no connection",
                getService().getDeviceInformation(0).
                        getConnected().
                        contains(CONN_USB));

        assertEquals("Expected one device in collection", 1, getService().getDevices().size());

        intent.setAction(ACTION_USB_DEVICE_ATTACHED);

        mReceiver.handle(getContext(), intent);

        assertTrue("Expected connected by usb",
                getService().getDeviceInformation(0).
                        getConnected().
                        contains(CONN_USB));

        assertEquals("Expected one device in collection", 1, getService().getDevices().size());
        assertEquals(TransitionState.CONNECTED_USB.toString(),
                getService().getDeviceInformation(0).getState());
    }

    public void testUsbDetachTwiceIfDeviceInformationDoesNotExists() throws Exception {
        Intent intent = new Intent(ACTION_USB_DEVICE_DETACHED);
        UsbDevice device = spy(getDefaultUsbDevice());
        Mockito.when(device.getProductName()).thenReturn("");
        intent.putExtra(UsbManager.EXTRA_DEVICE, device);

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected zero devices for unknown detach", 0, getService().getDevices().size());

        intent.setAction(ACTION_USB_DEVICE_ATTACHED);

        mReceiver.handle(getContext(), intent);

        assertTrue("Expected connected by usb",
                getService().getDeviceInformation(0).
                        getConnected().
                        contains(CONN_USB));

        assertEquals("Expected one device in collection", 1, getService().getDevices().size());

        intent.setAction(ACTION_USB_DEVICE_DETACHED);

        mReceiver.handle(getContext(), intent);

        assertFalse("Expected no connection by usb",
                getService().getDeviceInformation(0).
                        getConnected().
                        contains(CONN_USB));

        assertEquals("Expected one device in collection", 1, getService().getDevices().size());
    }

    public void testUsbAttachSuccessively() {
        Intent intent = new Intent(ACTION_USB_DEVICE_ATTACHED);
        UsbDevice device = spy(getDefaultUsbDevice());
        Mockito.when(device.getProductName()).thenReturn(null);
        intent.putExtra(UsbManager.EXTRA_DEVICE, device);

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one device in collection", 1, getService().getDevices().size());

        assertTrue("Expected connected by usb",
                getService().getDeviceInformation(0).
                        getConnected().
                        contains(CONN_USB));

        intent.setAction(ACTION_USB_DEVICE_ATTACHED);
        UsbDevice device1 = spy(getUsbDeviceWithCustomSerialNumber("345678123970"));
        Mockito.when(device1.getProductName()).thenReturn(null);
        intent.putExtra(UsbManager.EXTRA_DEVICE, device1);
        mReceiver.handle(getContext(), intent);

        assertEquals("Expected two device in collection", 2, getService().getDevices().size());

        assertTrue("Expected connected by usb",
                getService().getDeviceInformation(1).
                        getConnected().
                        contains(CONN_USB));
    }

    public void testActionDiscoveryFinished() {
        Intent intent = new Intent(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);

        mReceiver.handle(getContext(), intent);
        Mockito.verify(getCallbackManager(), times(1)).notifyDiscoveryFinished();
    }

    public void testClearConnectedDevicesOnWifiApDisabled() {
        Intent intent = new Intent(ConnectivityManager.TETHER_CONNECT_STATE_CHANGED);

        WifiManager wifiManager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApConfiguration())
                .then(invocation -> new WifiConfiguration());
    }

    public void testWiFiApStateChangedEnabled() throws Exception {
        ConnectionManagementService context = getContext();

        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApConfiguration())
                .then(invocation -> new WifiConfiguration());

        Intent intent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        intent.putExtra(WifiManager.EXTRA_WIFI_STATE, WIFI_AP_STATE_ENABLED);

        mReceiver.handle(context, intent);

        mHandler.postDelayed(() -> verify(getCallbackManager(), times(1))
                .notifyWifiApInfo(any(), anyInt()),  WIFI_NOTIFICATION_DELAY_MS);
    }

    public void testWiFiApStateChangedEnabling() throws Exception {
        ConnectionManagementService context = getContext();

        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApConfiguration())
                .then(invocation -> new WifiConfiguration());

        Intent intent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        intent.putExtra(WifiManager.EXTRA_WIFI_STATE, WIFI_AP_STATE_ENABLING);

        mReceiver.handle(context, intent);
        verify(getCallbackManager(), times(0)).notifyWifiApInfo(any(), anyInt());
    }

    public void testWiFiApStateChangedDisabled() throws Exception {
        ConnectionManagementService context = getContext();

        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApConfiguration())
                .then(invocation -> new WifiConfiguration());

        Intent intent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        intent.putExtra(WifiManager.EXTRA_WIFI_STATE, WIFI_AP_STATE_DISABLED);

        mReceiver.handle(context, intent);
        verify(getCallbackManager(), timeout(100).times(1)).notifyWifiApInfo(any(), anyInt());
    }

    public void testWiFiApStateChangedDisabling() throws Exception {
        ConnectionManagementService context = getContext();

        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApConfiguration())
                .then(invocation -> new WifiConfiguration());

        Intent intent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        intent.putExtra(WifiManager.EXTRA_WIFI_STATE, WIFI_AP_STATE_DISABLING);

        mReceiver.handle(context, intent);
        verify(getCallbackManager(), times(0)).notifyWifiApInfo(any(), anyInt());
    }

    public void testWiFiApStateChangedFailed() throws Exception {
        ConnectionManagementService context = getContext();

        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getWifiApConfiguration())
                .then(invocation -> new WifiConfiguration());

        Intent intent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        intent.putExtra(WifiManager.EXTRA_WIFI_STATE, WIFI_AP_STATE_FAILED);

        mReceiver.handle(context, intent);
        verify(getCallbackManager(), times(1)).notifyWifiApInfo(any(), anyInt());
    }

    public void testWiFiApStateChangedGotChFromSystem() throws Exception {
        ConnectionManagementService context = getContext();

        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        String interfaceName = context.getLocalService(IWifiManager.class).getApInterfaceName();

        Mockito.when(wifiManager.getWifiApConfiguration()).then(
                invocation -> new WifiConfiguration());

        Runtime mockRuntime = mock(Runtime.class);
        Process mockProcess = mock(Process.class);
        String cmd = interfaceName + "getchannel:6";
        InputStream mockStream = spy(new ByteArrayInputStream(cmd.getBytes()));

        when(mockRuntime.exec(anyString())).thenReturn(mockProcess);
        when(mockProcess.getInputStream()).thenReturn(mockStream);
        when(context.getSystemRuntime()).thenReturn(mockRuntime);

        Intent intent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);

        mReceiver.handle(context, intent);
        verify(getCallbackManager(), times(1))
                .notifyWifiApInfo(argThat((conf) -> conf.apChannel == 1), anyInt());
    }

    public void testConnectA2DPIfDeviceInformationExists() throws Exception {
        DeviceInformation di = getService().createDevice();
        getService().setDeviceExtraData(di.getId(), BT_ADDRESS, "00:00:00:00:01");

        assertEquals("Expected two device in collection", 1, getService().getDevices().size());

        Intent intent = new Intent(BluetoothA2dpSink.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_CONNECTED);

        mReceiver.handle(getContext(), intent);
        assertEquals(TransitionState.STARTED_BT_AUDIO.toString(), di.getState());
    }

    public void testDisconnectA2DPIfDeviceInformationExists() throws Exception {
        DeviceInformation di = getService().createDevice();
        getService().setDeviceExtraData(di.getId(), BT_ADDRESS, "00:00:00:00:01");
        di.setState(TransitionState.STARTED_BT_AUDIO.toString());

        assertEquals("Expected two device in collection", 1, getService().getDevices().size());

        Intent intent = new Intent(BluetoothA2dpSink.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_DISCONNECTED);

        mReceiver.handle(getContext(), intent);
    }

    public void testConnectHeadsetIfDeviceInformationExists() throws Exception {
        DeviceInformation di = getService().createDevice();
        getService().setDeviceExtraData(di.getId(), BT_ADDRESS, "00:00:00:00:01");

        assertEquals("Expected two device in collection", 1, getService().getDevices().size());

        Intent intent = new Intent(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_CONNECTED);

        mReceiver.handle(getContext(), intent);
        assertEquals(TransitionState.STARTED_BT_PHONE.toString(), di.getState());
    }

    public void testDisconnectHeadsetIfDeviceInformationExists() throws Exception {
        DeviceInformation di = getService().createDevice();
        getService().setDeviceExtraData(di.getId(), BT_ADDRESS, "00:00:00:00:01");
        di.setState(TransitionState.STARTED_BT_PHONE.toString());

        assertEquals("Expected two device in collection", 1, getService().getDevices().size());

        Intent intent = new Intent(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_DISCONNECTED);

        mReceiver.handle(getContext(), intent);
        assertEquals(TransitionState.DISCONNECTED_ALL.toString(), di.getState());
    }

    public void testConnectA2DPIfDeviceInformationDoesNotExists() throws Exception {
        DeviceInformation di = getService().createDevice();
        getService().setDeviceExtraData(di.getId(), BT_ADDRESS,
                "00:00:00:00:02");
        di.setState(TransitionState.DISCONNECTED_ALL.toString());

        Intent intent = new Intent(BluetoothA2dpSink.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_CONNECTED);

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());
        assertEquals(TransitionState.DISCONNECTED_ALL.toString(), di.getState());
    }

    public void testDisconnectA2DPIfDeviceInformationDoesNotExists() throws Exception {
        Intent intent = new Intent(BluetoothA2dpSink.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_DISCONNECTED);

        assertEquals("Expected no devices in collection", 0, getService().getDevices().size());

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected no devices in collection", 0, getService().getDevices().size());
    }

    public void testConnectHeadsetIfDeviceInformationDoesNotExists() throws Exception {
        Intent intent = new Intent(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_CONNECTED);

        assertEquals("Expected no devices in collection", 0, getService().getDevices().size());

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected no devices in collection", 0, getService().getDevices().size());
    }

    public void testDisconnectHeadsetIfDeviceInformationDoesNotExists() throws Exception {
        Intent intent = new Intent(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_DISCONNECTED);

        assertEquals("Expected no devices in collection", 0, getService().getDevices().size());

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected no devices in collection", 0, getService().getDevices().size());
    }

    public void testConnectA2DPIfDeviceInformationContainsBtAndUsbExtraData() throws Exception {
        Intent intent = new Intent(BluetoothA2dpSink.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_CONNECTED);

        DeviceInformation di = getService().createDevice();
        getService().setDeviceExtraData(di.getId(), BT_ADDRESS, "00:00:00:00:01");
        getService().setDeviceExtraData(di.getId(), USB_ID, getDefaultUsbDevice().getSerialNumber());

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());
        assertEquals(TransitionState.STARTED_BT_AUDIO.toString(), di.getState());
    }

    public void testDisconnectA2DPIfDeviceInformationContainsBtAndUsbExtraData() throws Exception {
        Intent intent = new Intent(BluetoothA2dpSink.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_DISCONNECTED);

        DeviceInformation di = getService().createDevice();

        di.setState(TransitionState.STARTED_BT_AUDIO_WITH_USB.toString());
        di.setConnected(CONN_USB);
        di.setConnected(CONN_A2DP);

        getService().setDeviceExtraData(di.getId(), BT_ADDRESS, "00:00:00:00:01");
        getService().setDeviceExtraData(di.getId(), USB_ID, getDefaultUsbDevice().getSerialNumber());

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());
        assertEquals(TransitionState.CONNECTED_USB.toString(), di.getState());
    }

    public void testConnectHeadsetIfDeviceInformationContainsBtAndUsbExtraData() throws Exception {
        Intent intent = new Intent(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_CONNECTED);

        DeviceInformation di = getService().createDevice();
        getService().setDeviceExtraData(di.getId(), BT_ADDRESS, "00:00:00:00:01");
        getService().setDeviceExtraData(di.getId(), USB_ID, getDefaultUsbDevice().getSerialNumber());

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());
        assertEquals(TransitionState.STARTED_BT_PHONE.toString(), di.getState());
    }

    public void testDisconnectHeadsetIfDeviceInformationContainsBtAndUsbExtraData() throws Exception {
        Intent intent = new Intent(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_DISCONNECTED);

        DeviceInformation di = getService().createDevice();

        di.setConnected(CONN_USB);
        di.setConnected(CONN_HFP);
        di.setState(TransitionState.STARTED_BT_PHONE_WITH_USB.toString());

        getService().setDeviceExtraData(di.getId(), BT_ADDRESS, "00:00:00:00:01");
        getService().setDeviceExtraData(di.getId(), USB_ID, getDefaultUsbDevice().getSerialNumber());

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());
        assertEquals(TransitionState.CONNECTED_USB.toString(), di.getState());
    }

    public void testAttachUsbIfDeviceInformationContainsBtAndUsbExtraData() throws Exception {
        Intent intent = new Intent(ACTION_USB_DEVICE_ATTACHED);
        UsbDevice usbDevice = getDefaultUsbDevice();
        intent.putExtra(UsbManager.EXTRA_DEVICE, usbDevice);

        DeviceInformation di = getService().createDevice();
        getService().setDeviceExtraData(di.getId(), BT_ADDRESS, "00:00:00:00:00:01");
        setUsbDataFor(di, usbDevice);
        di.setState(TransitionState.STARTED_BT_PHONE.toString());

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());

        assertTrue("Expected connection by usb",
                getService().getDeviceInformation(0)
                        .getConnected()
                        .contains(CONN_USB));
        assertEquals(TransitionState.STARTED_BT_PHONE_WITH_USB.toString(), di.getState());
    }

    private void setUsbDataFor(DeviceInformation di, UsbDevice usbDevice) {
        MockCmsImpl service = getService();
        int id = di.getId();

        service.setDeviceExtraData(id, USB_ID, usbDevice.getSerialNumber());
        service.setDeviceExtraData(id, USB_IDVENDOR, "" + usbDevice.getVendorId());
        service.setDeviceExtraData(id, USB_IDPRODUCT, "" + usbDevice.getProductId());
    }

    public void testUsbDeviceAttachWithRoleSwitchWithNewPort() throws Exception {
        Intent intent = new Intent(ACTION_USB_DEVICE_ATTACHED);
        intent.putExtra(UsbManager.EXTRA_DEVICE, getDefaultUsbDevice());

        int firstAttachPort = 0;
        AtomicInteger counter = new AtomicInteger(0);
        IUsbManager usbManager = mock(IUsbManager.class);
        doAnswer(i -> {
            int port = counter.getAndIncrement();
            int deviceId = i.getArgument(0);
            getService().getDeviceInformationManager().setExtraData(deviceId, USB_HUBPORTNUM,
                    "" + port);
            UsbDescriptor usbDescriptor = new UsbDescriptor(deviceId);
            usbDescriptor.setHubPort(port);
            return usbDescriptor;
        }).when(usbManager).handleUsbAttach(anyInt(), any(UsbDevice.class));

        CmsContext cmsContext = spy(new CmsContext());
        cmsContext.setRejectStateMachineRequestState(RETURN_SM_BACK_TO_NORMAL);
        doAnswer(i -> usbManager).when(cmsContext).getLocalService(eq(IUsbManager.class));

        CallbackManager cbManager = mock(CallbackManager.class);

        CmsBroadcastReceiver receiver = new CmsBroadcastReceiver(cmsContext,
                getService(),
                cbManager,
                getService().getDeviceInformationManager());

        receiver.handleUsbAttach(intent);
        assertEquals(1, getService().getDevices().size());
        DeviceInformation info = getService().getDevices().get(0);

        getService().setSwitchModeFlag(info.getId());
        receiver.handleUsbAttach(intent);

        getService().unsetSwitchModeFlag(info.getId());
        receiver.handleUsbAttach(intent);

        verify(cbManager, times(1)).onUsbDeviceAttach(anyInt(), any(), anyBoolean(), eq(firstAttachPort));
        verify(cbManager, times(1)).onUsbDeviceAttach(anyInt(), any(), anyBoolean(), eq(firstAttachPort + 1));
        verify(cbManager, times(1)).onUsbDeviceAttach(anyInt(), any(), anyBoolean(), eq(firstAttachPort + 2));
    }

    public void testDetachUsbIfDeviceInformationContainsBtAndUsbExtraData() throws Exception {
        Intent intent = new Intent(ACTION_USB_DEVICE_DETACHED);
        intent.putExtra(UsbManager.EXTRA_DEVICE, getDefaultUsbDevice());

        DeviceInformation di = getService().createDevice();
        di.setConnected(CONN_USB);
        di.setState(TransitionState.STARTED_BT_PHONE_WITH_USB.toString());

        getService().setDeviceExtraData(di.getId(), BT_ADDRESS, "00:00:00:00:01");
        getService().setDeviceExtraData(di.getId(), USB_ID, getDefaultUsbDevice().getSerialNumber());

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());

        assertFalse("Expected no connection by usb",
                getService().getDeviceInformation(0)
                        .getConnected()
                        .contains(CONN_USB));
        assertEquals(TransitionState.STARTED_BT_PHONE.toString(), di.getState());
    }

    public void testAttachUsbAndConnectA2DPIfDeviceInformationContainsBtAndUsbExtraData() throws Exception {
        UsbDevice usbDevice = getDefaultUsbDevice();
        Intent intent = new Intent(ACTION_USB_DEVICE_ATTACHED);
        intent.putExtra(UsbManager.EXTRA_DEVICE, usbDevice);

        DeviceInformation di = getService().createDevice();
        getService().setDeviceExtraData(di.getId(), BT_ADDRESS, "00:00:00:00:01");
        setUsbDataFor(di, usbDevice);
        getService().setDeviceExtraData(di.getId(), USB_ID, usbDevice.getSerialNumber());

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());

        intent.setAction(BluetoothA2dpSink.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_CONNECTED);

        mReceiver.handle(getContext(), intent);

        assertTrue("Expected connection by usb",
                getService().getDeviceInformation(0)
                        .getConnected()
                        .contains(CONN_USB));

        assertEquals(TransitionState.STARTED_BT_AUDIO_WITH_USB.toString(), di.getState());
    }

    public void testAttachUsbAndConnectHeadsetIfDeviceInformationContainsBtAndUsbExtraData() throws Exception {
        UsbDevice usbDevice = getDefaultUsbDevice();
        Intent intent = new Intent(ACTION_USB_DEVICE_ATTACHED);
        intent.putExtra(UsbManager.EXTRA_DEVICE, usbDevice);

        DeviceInformation di = getService().createDevice();
        getService().setDeviceExtraData(di.getId(), BT_ADDRESS, "00:00:00:00:01");
        setUsbDataFor(di, usbDevice);

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());

        intent.setAction(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_CONNECTED);

        mReceiver.handle(getContext(), intent);

        assertTrue("Expected connection by usb",
                getService().getDeviceInformation(0)
                        .getConnected()
                        .contains(CONN_USB));
        assertEquals(TransitionState.STARTED_BT_PHONE_WITH_USB.toString(), di.getState());
    }


    public void testHeadSetActionConnectionStateChanged() throws Exception {
        Intent intent = new Intent(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_CONNECTED);
        DeviceInformation di = getService().createDevice();
        di.setExtraData(BT_ADDRESS, "00:00:00:00:01");

        mReceiver.handle(getContext(), intent);
        assertEquals(TransitionState.STARTED_BT_PHONE.toString(), di.getState());
    }

    public void testHandleBtProfileEventWithInvalidId() throws Exception{
        Intent intent = new Intent(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED);
        BluetoothDevice device = new BluetoothDevice("00:00:00:00:01");
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, device);
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_CONNECTED);
        DeviceInformation info = getService().createDevice();
        info.setId(INVALID_DEVICE_ID);
        info.setExtraData(BT_ADDRESS, device.getAddress());
        info.setState(TransitionState.DISCONNECTED_ALL.toString());

        mReceiver.handle(getContext(), intent);
        assertEquals(TransitionState.DISCONNECTED_ALL.toString(), info.getState());
    }

    public void testOnReceiveAnotherAction() {
        Intent intent = new Intent("Action");
        mReceiver.handle(getContext(), intent);

        assertEquals("Expected empty collection", 0, getService().getDevices().size());
    }

    public void testHandleBtProfileEventWithAnotherState() throws Exception {
        Intent intent = new Intent(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_DISCONNECTING);
        DeviceInformation di = getService().createDevice();
        di.setExtraData(BT_ADDRESS, "00:00:00:00:01");
        di.setState(TransitionState.DISCONNECTED_ALL.toString());

        mReceiver.handle(getContext(), intent);
        assertEquals(TransitionState.DISCONNECTED_ALL.toString(), di.getState());
    }

    public void testConnectWifiWithThreeClientsAndConnectHfpAndDisconnectHfp() throws Exception {
        DeviceInformation di = getService().createDevice();
        di.setExtraData(BT_ADDRESS, "00:00:00:00:01");

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());

        List<WifiDevice> devices = new LinkedList<>();

        WifiManager wifiManager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);
        Mockito.when(wifiManager.getConnectedStations())
                .thenReturn(devices);

        devices.add(new WifiDevice("00:00:00:00:01:01", true));

        Intent intent = new Intent(ConnectivityManager.TETHER_CONNECT_STATE_CHANGED);

        mReceiver.handle(getContext(), intent);

        devices.add(new WifiDevice("00:00:00:00:01:02", true));

        mReceiver.handle(getContext(), intent);

        devices.add(new WifiDevice("00:00:00:00:02:03", true));

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());

        intent.setAction(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_CONNECTED);

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());
        assertEquals(TransitionState.STARTED_BT_PHONE.toString(), di.getState());

        intent.setAction(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED);
        intent.putExtra(BluetoothDevice.EXTRA_DEVICE, new BluetoothDevice("00:00:00:00:01"));
        intent.putExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_DISCONNECTED);

        mReceiver.handle(getContext(), intent);

        assertEquals("Expected one devices in collection", 1, getService().getDevices().size());
        assertEquals(TransitionState.DISCONNECTED_ALL.toString(), di.getState());
    }

    public void testIntentFilter() {
        List<String> expectedActions = Arrays.asList(ACTION_USB_DEVICE_ATTACHED,
                ACTION_USB_DEVICE_DETACHED,
                BluetoothAdapter.ACTION_STATE_CHANGED,
                BluetoothDevice.ACTION_BOND_STATE_CHANGED,
                BluetoothA2dpSink.ACTION_CONNECTION_STATE_CHANGED,
                BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED,
                WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        IntentFilter filter = CmsBroadcastReceiver.getFilter();

        for (String expectedAction : expectedActions) {
            assertTrue("Unexpected action ", filter.hasAction(expectedAction));
        }
    }

    public void testFiltering() {
        DeviceInformation di = getService().createDevice();
        di.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);
        di.setConnected(CONN_USB);
        di.setState(TransitionState.CONNECTED_USB.toString());

        UsbDevice usbDevice = getUsbDeviceWithCustomSerialNumber(FAKE_USB_DEVICE_SERIAL_01);
        Intent usbIntent = getUsbIntent(usbDevice);
        usbIntent.setAction(ACTION_USB_DEVICE_DETACHED);
        getContext().getLocalService(IUsbManager.class).setConfigured(di.getId());

        mReceiver.handle(getContext(), usbIntent);
        assertTrue(di.getConnected().contains(CONN_USB));
        assertEquals(TransitionState.CONNECTED_USB.toString(), di.getState());

        getContext().getLocalService(IUsbManager.class).setConfigured(INVALID_DEVICE_ID);
        mReceiver.handle(getContext(), usbIntent);
        assertFalse(di.getConnected().contains(CONN_USB));
        assertEquals(TransitionState.DISCONNECTED_ALL.toString(), di.getState());
    }

    public void testCallOrderingWhileAttach() {
        UsbDevice usbDevice = getUsbDeviceWithCustomSerialNumber(FAKE_USB_DEVICE_SERIAL_01);
        Intent usbIntent = getUsbIntent(usbDevice);
        usbIntent.setAction(ACTION_USB_DEVICE_ATTACHED);

        InOrder orderingChecker = Mockito.inOrder(getCallbackManager());

        mReceiver.handle(getContext(), usbIntent);

        orderingChecker.verify(getCallbackManager()).changedDeviceStatus(anyInt(),
                eq(NOTIFY_CONNECTION_STATUS_CHANGED),
                any());
        orderingChecker.verify(getCallbackManager()).onUsbDeviceAttach(anyInt(),
                eq(usbDevice),
                eq(false),
                anyInt());
    }

    public void testCallOrderingWhileDetach() {
        DeviceInformation di = getService().createDevice();
        di.setExtraData(USB_ID, FAKE_USB_DEVICE_SERIAL_01);
        di.setConnected(CONN_USB);
        di.setState(TransitionState.CONNECTED_USB.toString());

        UsbDevice usbDevice = getUsbDeviceWithCustomSerialNumber(FAKE_USB_DEVICE_SERIAL_01);
        Intent usbIntent = getUsbIntent(usbDevice);
        usbIntent.setAction(ACTION_USB_DEVICE_DETACHED);

        InOrder orderingChecker = Mockito.inOrder(getCallbackManager());

        mReceiver.handle(getContext(), usbIntent);

        orderingChecker.verify(getCallbackManager()).changedDeviceStatus(eq(di.getId()),
                eq(NOTIFY_CONNECTION_STATUS_CHANGED),
                any());
        orderingChecker.verify(getCallbackManager()).onUsbDeviceDetach(eq(di.getId()),
                eq(usbDevice),
                eq(false),
                anyInt());

    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();

//        Mockito.doAnswer(i -> null)
//                .when(getContext().getLocalService(IUsbManager.class))
//                .updateMediaHubs();
        getContext().getProperties().setProperty(UsbManagerImpl.LINUX_USB_DEVICE_PATH, "/");

        mReceiver = new CmsBroadcastReceiver(getContext(),
                getService(),
                getCallbackManager(),
                getDeviceInformationManager());
    }
}
