/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static android.bluetooth.BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.DEVICE_MERGED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.DEVICE_REMOVED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.NOTIFY_CHANGED_CAPABILITY;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.RemoteException;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.cms.android.CmsRemoteCallbackList;
import com.mitsubishielectric.ahu.efw.cms.android.CmsUsbPortChangeCallbackList;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.CapabilityChangedEvent;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.CapabilityStateChangedEvent;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.IInternalEventListener;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;

import org.mockito.Mockito;
import org.mockito.verification.VerificationMode;

public class CallbackManagerTest extends BaseLogCompareTest {

    private static final VerificationMode ONCE = Mockito.times(1);
    private CallbackManager mCallbackManager;
    private TestCallbacks mListener;
    private CmsRemoteCallbackList mRemoteCallbackList;
    private CmsUsbPortChangeCallbackList mUsbPortChangeCallbackList;
    private IUsbPortChangeCallback mUsbPortListener;

    private final String CLIENT_MAC = "aa:00:aa:00:aa:00";
    private final String SERVER_MAC = "bb:00:bb:00:bb:00";

    public void testRegisterListener() {
        TestCallbacks listener = mock(TestCallbacks.class);
        when(listener.asBinder()).thenReturn(listener);
        mCallbackManager.registerListener(listener);
        verify(mCallbackManager, ONCE).registerListener(eq(listener));
    }

    public void testUnregisterListener() {
        TestCallbacks listener = mock(TestCallbacks.class);
        when(listener.asBinder()).thenReturn(listener);
        mCallbackManager.registerListener(listener);
        mCallbackManager.unregisterListener(listener);
        verify(mCallbackManager, ONCE).registerListener(eq(listener));
        verify(mCallbackManager, ONCE).unregisterListener(eq(listener));
    }

    public void testRegisterUsbPortChangeCallback() {
        TestUsbPortChangeCallbacks callback = mock(TestUsbPortChangeCallbacks.class);
        when(callback.asBinder()).thenReturn(callback);
        assertTrue(mCallbackManager.registerUsbPortChangeCallback(callback));
        verify(mCallbackManager, ONCE).registerUsbPortChangeCallback(callback);
    }

    public void testRegisterNullUsbPortChangeCallback() {
        assertFalse(mCallbackManager.registerUsbPortChangeCallback(null));
    }

    public void testUnregisterUsbPortChangeCallback() {
        TestUsbPortChangeCallbacks callback = mock(TestUsbPortChangeCallbacks.class);
        when(callback.asBinder()).thenReturn(callback);
        assertTrue(mCallbackManager.registerUsbPortChangeCallback(callback));
        assertTrue(mCallbackManager.unregisterUsbPortChangeCallback(callback));
        verify(mCallbackManager, ONCE).registerUsbPortChangeCallback(callback);
        verify(mCallbackManager, ONCE).unregisterUsbPortChangeCallback(callback);
    }

    public void testUnregisterNullUsbPortChangeCallback() {
        TestUsbPortChangeCallbacks callback = mock(TestUsbPortChangeCallbacks.class);
        when(callback.asBinder()).thenReturn(callback);
        assertTrue(mCallbackManager.registerUsbPortChangeCallback(callback));
        assertFalse(mCallbackManager.unregisterUsbPortChangeCallback(null));
        verify(mCallbackManager, ONCE).registerUsbPortChangeCallback(callback);
    }

    public void testUnregisterUnregisteredUsbPortChangeCallback() {
        TestUsbPortChangeCallbacks callback = mock(TestUsbPortChangeCallbacks.class);
        when(callback.asBinder()).thenReturn(callback);
        assertFalse(mCallbackManager.unregisterUsbPortChangeCallback(callback));
        verify(mCallbackManager, ONCE).unregisterUsbPortChangeCallback(callback);
    }

    public void testOnUsbDeviceAttach() throws Exception {
        UsbDevice usbDevice = getDefaultUsbDevice();
        mCallbackManager.onUsbDeviceAttach(0, usbDevice, false, 1);
        verify(mListener, ONCE).onUsbDeviceAttach(eq(0), eq(usbDevice), eq(false), eq(1));
    }

    public void testOnUsbDeviceAttachIfDeviceIsNull() throws Exception {
        mCallbackManager.onUsbDeviceAttach(0, null, false, 1);
        verify(mListener, ONCE).onUsbDeviceAttach(eq(0), eq(null), eq(false), eq(1));
    }

    public void testOnUsbDeviceDetach() throws Exception {
        UsbDevice usbDevice = getDefaultUsbDevice();
        mCallbackManager.onUsbDeviceDetach(0, usbDevice, false, 1);
        verify(mListener, ONCE).onUsbDeviceDetach(eq(0), eq(usbDevice), eq(false), eq(1));
    }

    public void testOnUsbDetachIfDeviceIsNull() throws Exception {
        mCallbackManager.onUsbDeviceDetach(0, null, false, 1);
        verify(mListener, ONCE).onUsbDeviceDetach(eq(0), eq(null), eq(false), eq(1));
    }

    public void testOnBluetoothDeviceAttach() throws Exception {
        BluetoothDevice btDevice = getMockedBluetoothDevice();
        mCallbackManager.onBluetoothDeviceAttach(0, btDevice);
        verify(mListener, ONCE).onBluetoothDeviceAttach(eq(0), eq(btDevice));
    }

    public void testOnBluetoothDeviceAttachIfDeviceIsNull() throws Exception {
        mCallbackManager.onBluetoothDeviceAttach(0, null);
        verify(mListener, ONCE).onBluetoothDeviceAttach(eq(0), eq(null));
    }

    public void testOnBluetoothDeviceDetach() throws Exception {
        BluetoothDevice btDevice = getMockedBluetoothDevice();
        mCallbackManager.onBluetoothDeviceDetach(0, btDevice);
        verify(mListener, ONCE).onBluetoothDeviceDetach(eq(0), eq(btDevice));
    }

    public void testOnBluetoothDeviceDetachIfDeviceIsNull() throws Exception {
        mCallbackManager.onBluetoothDeviceDetach(0, null);
        verify(mListener, ONCE).onBluetoothDeviceDetach(eq(0), eq(null));
    }

    public void testNotifyWifiApInfo() throws Exception {
        WifiManager wifiManager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);
        WifiConfiguration mockConf = mock(WifiConfiguration.class);
        Mockito.when(wifiManager.getWifiApConfiguration()).thenReturn(mockConf);
        Mockito.when(mockConf.toString()).thenReturn("MockedWifiConfig");

        mCallbackManager.notifyWifiApInfo(wifiManager.getWifiApConfiguration(),
                WifiManager.WIFI_AP_STATE_ENABLED);
        verify(mListener, ONCE).notifyWifiApInfo(eq(mockConf),
                eq(WifiManager.WIFI_AP_STATE_ENABLED));

    }

    public void testNotifyWifiApInfoIfWifiConfigIsNull() throws Exception {
        mCallbackManager.notifyWifiApInfo(null, -1);
        verify(mListener, ONCE).notifyWifiApInfo(eq(null), eq(-1));
    }

    public void testNotifyWifiApClientConnected() throws Exception {
        mCallbackManager.notifyWifiApClientConnected(CLIENT_MAC, SERVER_MAC);
        verify(mListener, ONCE).notifyWifiApClientConnected(eq(CLIENT_MAC), eq(SERVER_MAC));
    }

    public void testNotifyWifiApClientDisconnected() throws Exception {
        mCallbackManager.notifyWifiApClientDisconnected(
                CLIENT_MAC,
                SERVER_MAC,
                Constants.DISCONNECT_REASON_OOR);
        verify(mListener, ONCE).notifyWifiApClientDisconnected(
                eq(CLIENT_MAC),
                eq(SERVER_MAC),
                eq(Constants.DISCONNECT_REASON_OOR));
    }

    public void testNotifyOtherBtDevicesStatus() throws Exception {
        String devices = "00:00:00:01 00:00:00:02 00:00:00:03";
        mCallbackManager.notifyOtherBtDevicesStatus(devices);
        verify(mListener, ONCE).notifyOtherBtDevicesStatus(eq(devices));
    }

    public void testNotifyOtherBtDevicesStatusIfDevicesIsNull() throws Exception {
        mCallbackManager.notifyOtherBtDevicesStatus(null);
        verify(mListener, ONCE).notifyOtherBtDevicesStatus(eq(null));
    }

    public void testNotifyBtDeviceDeleted() throws Exception {
        BluetoothDevice btDevice = getMockedBluetoothDevice();
        mCallbackManager.notifyBtDeviceDeleted(btDevice);
        verify(mListener, ONCE).notifyBtDeviceDeleted(eq(btDevice));
    }

    public void testNotifyBtDeviceDeletedIfNull() throws Exception {
        mCallbackManager.notifyBtDeviceDeleted(null);
        verify(mListener, ONCE).notifyBtDeviceDeleted(eq(null));
    }

    public void testNotifyBtVisibleStatus() throws Exception {
        mCallbackManager.notifyBtVisibleStatus(SCAN_MODE_CONNECTABLE_DISCOVERABLE);
        verify(mListener, ONCE).notifyBtVisibleStatus(eq(SCAN_MODE_CONNECTABLE_DISCOVERABLE));
    }

    public void testNotifyBluetoothPairingRequest() throws Exception {
        String mac = "00:00:00:01:11:22";
        mCallbackManager.notifyBluetoothPairingRequest(mac, "12345");
        verify(mListener, ONCE).notifyBluetoothPairingRequest(eq(mac), eq("12345"));
    }

    public void testNotifyBluetoothPairingRequestIfMacAndPassKeyAreNull() throws Exception {
        mCallbackManager.notifyBluetoothPairingRequest(null, null);
        verify(mListener, ONCE).notifyBluetoothPairingRequest(eq(null), eq(null));
    }

    public void testNotifyBluetoothHfpConnected() throws Exception {
        mCallbackManager.notifyBluetoothPairingRequest(eq(null), eq(null));
        verify(mListener, ONCE).notifyBluetoothPairingRequest(eq(null), eq(null));
    }

    public void testNotifyBluetoothHfpConnectedIfBtDeviceIsNull() throws Exception {
        mCallbackManager.notifyBluetoothHfpConnected(null);
        verify(mListener, ONCE).notifyBluetoothHfpConnected(eq(null));
    }

    public void testNotifyDiscoveryFinished() throws Exception {
        mCallbackManager.notifyDiscoveryFinished();
        verify(mListener, ONCE).notifyDiscoveryFinished();
    }

    public void testNotifyBtDisconnected() throws Exception {
        BluetoothDevice btDevice = getMockedBluetoothDevice();
        mCallbackManager.notifyBtDisconnected(btDevice, Constants.SUCCESS_STATUS);
        verify(mListener, ONCE).notifyBtDisconnected(eq(btDevice), eq(Constants.SUCCESS_STATUS));
    }

    public void testNotifyBtDisconnectedIfBluetoothDeviceIsNull() throws Exception {
        mCallbackManager.notifyBtDisconnected(null, Constants.FAILURE_STATUS);
        verify(mListener, ONCE).notifyBtDisconnected(eq(null), eq(Constants.FAILURE_STATUS));
    }

    public void testNotifyOobPairComplete() throws Exception {
        BluetoothDevice btDevice = getMockedBluetoothDevice();
        mCallbackManager.notifyOobPairComplete(btDevice, Constants.SUCCESS_STATUS);
        verify(mListener, ONCE).notifyOobPairComplete(eq(btDevice), eq(Constants.SUCCESS_STATUS));
    }

    public void testNotifyOobPairCompleteIfBluetoothDeviceIsNull() throws Exception {
        mCallbackManager.notifyOobPairComplete(null, Constants.FAILURE_STATUS);
        verify(mListener, ONCE).notifyOobPairComplete(eq(null), eq(Constants.FAILURE_STATUS));
    }

    public void testNotifyOtherBtDevicesDisconnected() throws Exception {
        mCallbackManager.notifyOtherBtDevicesDisconnected();
        verify(mListener, ONCE).notifyOtherBtDevicesDisconnected();
    }

    public void testNotifyProjectionDone() throws Exception {
        mCallbackManager.notifyProjectionDone();
        verify(mListener, ONCE).notifyProjectionDone();
    }

    public void testChangedDeviceList() throws Exception {
        DeviceInformation di = getService().createDevice();
        DeviceEvent event = new DeviceEvent(di.getId(),
                DEVICE_MERGED | DEVICE_REMOVED,
                di);
        mCallbackManager.changedDeviceList(event);
        verify(mListener, ONCE).changedDeviceList(eq(event));
    }

    public void testChangedDeviceStatus() throws Exception {
        mCallbackManager.changedDeviceStatus(0, NOTIFY_CHANGED_CAPABILITY, null);
        verify(mListener, ONCE).changedDeviceStatus(eq(0), eq(NOTIFY_CHANGED_CAPABILITY), eq(null));
    }

    public void testNotifyActFailed() throws Exception {
        mCallbackManager.notifyActFail(0);
        verify(mListener, ONCE).notifyActFail(eq(0));
    }

    public void testNotifyBtPairingSucceed() throws Exception {
        mCallbackManager.notifyBtPairingSucceed("00:00:00:01");
        verify(mListener, ONCE).notifyAboutSuccessfulBluetoothPairingRequest(eq("00:00:00:01"));
    }

    public void testNotifyBtPairingSucceedIfMacIsNull() throws Exception {
        mCallbackManager.notifyBtPairingSucceed(null);
        verify(mListener, ONCE).notifyAboutSuccessfulBluetoothPairingRequest(eq(null));
    }

    public void testRequestCapabilitiesUpdateIfNoRegisterCallbacks() throws Exception {
        mCallbackManager.requestCapabilitiesUpdate(0);
        doAnswer(i -> {
            ((IConnectionManagementServiceCallback) i.getArgument(1))
                    .onFinish(Constants.SUCCESS_STATUS);
            return null;
        }).when(mListener).requestCapabilitiesUpdate(anyInt(), any());
        verify(mListener, ONCE).requestCapabilitiesUpdate(eq(0), any());
    }

    public void testOnUSBPortUsageChange() throws RemoteException {
        mCallbackManager.onUsbPortUsageChange("01", 1);
        verify(mUsbPortListener, ONCE).onUSBPortUsageChange("01", 1);
    }

    public void testDestroy() {
        mCallbackManager.destroy();
        verify(mRemoteCallbackList, ONCE).kill();
    }

    public void testOnCapabilityChanged() {
        InternalListener listener = new InternalListener();
        mCallbackManager.registerInternalListener(listener);
        mCallbackManager.onCapabilityChanged(new CapabilityChangedEvent(0, "cap", true));
        assertEquals(1, listener.getCountCapChanged());
        mCallbackManager.unregisterInternalListener(listener);
        mCallbackManager.onCapabilityChanged(new CapabilityChangedEvent(0, "cap", true));
        assertEquals(1, listener.getCountCapChanged());
    }

    public void testOnCapabilityStateChanged() {
        InternalListener listener = new InternalListener();
        mCallbackManager.registerInternalListener(listener);
        mCallbackManager.onCapabilityStateChanged(new CapabilityStateChangedEvent(0, "cap", 0, 1));
        assertEquals(1, listener.getCountCapStateChanged());
    }

    public void testOnCDevListChanged() {
        InternalListener listener = new InternalListener();
        mCallbackManager.registerInternalListener(listener);
        mCallbackManager.changedDeviceList(new DeviceEvent(0, 1));
        assertEquals(1, listener.getCountDevListChanged());
    }


    private BluetoothDevice getMockedBluetoothDevice() {
        BluetoothDevice device = mock(BluetoothDevice.class);
        Mockito.when(device.toString()).thenReturn("MockedBtDevice");
        return device;
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        Handler handler = getContext().createHandler();
        mListener = spy(mock(TestCallbacks.class));
        when(mListener.asBinder()).thenReturn(mListener);
        mRemoteCallbackList = spy(new CmsRemoteCallbackList(handler));
        mUsbPortChangeCallbackList = spy(new CmsUsbPortChangeCallbackList(handler));
        mCallbackManager = spy(new CallbackManager(getContext(),
                mRemoteCallbackList, mUsbPortChangeCallbackList, handler));
        mCallbackManager.registerListener(mListener);
        mUsbPortListener = spy(mock(TestUsbPortChangeCallbacks.class));
        mCallbackManager.registerUsbPortChangeCallback(mUsbPortListener);
        getContext().setRejectStateMachineRequestState(false);
    }

    private static abstract class TestCallbacks extends IConnectionManagementServiceListener.Stub {
    }

    private static abstract class TestUsbPortChangeCallbacks extends IUsbPortChangeCallback.Stub {
    }

    static class InternalListener implements IInternalEventListener {

        private int mCountCapChanged = 0;
        private int mCountCapStateChanged = 0;
        private int mCountDevListChanged = 0;

        public void onCapabilityChanged(@NonNull CapabilityChangedEvent event) {
            mCountCapChanged++;
        }

        public void onCapabilityStateChanged(@NonNull CapabilityStateChangedEvent event) {
            mCountCapStateChanged++;
        }

        public void onDeviceListChanged(@NonNull DeviceEvent event) {
            mCountDevListChanged++;
        }

        public int getCountCapChanged() {
            return mCountCapChanged;
        }

        public int getCountCapStateChanged() {
            return mCountCapStateChanged;
        }

        public int getCountDevListChanged() {
            return mCountDevListChanged;
        }
    }
}
