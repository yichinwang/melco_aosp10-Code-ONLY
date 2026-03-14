/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.Mockito.mock;

import android.bluetooth.BluetoothAdapter;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.models.BluetoothDevice;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultBluetoothDevices;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.List;

public class REF_6993_BtAdapterVisiblePairConnectTest extends BaseOnAppStartIntegrationTest {

    private final String BT_ADDR_KEY = "BT_ADDR";
    private IConnectionManagementService mCms;
    private IConnectionManagementServiceListener mListener;

    protected void setUp() {
        super.setUp();

        mCms = getCmsContext().getLocalService(IConnectionManagementService.class);
        mListener = mock(IConnectionManagementServiceListener.class);
        getCmsContext().setSystemProperty("persist.vendor.bt_allowed", "true");
    }

    public void testSetBtVisiblePairAndConnectBtOn() throws RemoteException {
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        mCms.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        mCms.registerListener(mListener);

        getBluetoothAdapterRepr().enable();
        assertTrue(getCmsContext().getBtAdapter().isEnabled());
        getBluetoothAdapterRepr().setDiscovering(false);

        DeviceInformation btDevice = mCms.getDevicesByQuery(new DeviceQuery()
                .eqBTMac(bluetoothDevice.getAddress())).get(0);
        mCms.setBtVisibleForPairAndConnect(btDevice.getExtraData().get(BT_ADDR_KEY), true);

        Mockito.verify(mListener, Mockito.timeout(100).times(2))
                .notifyBtVisibleStatus(captor.capture());

        List<Integer> capturedResults = captor.getAllValues();
        assertEquals(2, capturedResults.size());
        assertEquals(BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE,
                capturedResults.get(0).intValue());
        assertEquals(BluetoothAdapter.SCAN_MODE_NONE, capturedResults.get(1).intValue());
    }

    public void testSetBtVisiblePairAndConnectBtOff() throws RemoteException {
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        mCms.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        mCms.registerListener(mListener);

        getBluetoothAdapterRepr().disable();
        assertFalse(getCmsContext().getBtAdapter().isEnabled());

        DeviceInformation btDevice = mCms.getDevicesByQuery(new DeviceQuery()
                .eqBTMac(bluetoothDevice.getAddress())).get(0);
        mCms.setBtVisibleForPairAndConnect(btDevice.getExtraData().get(BT_ADDR_KEY), true);

        assertTrue(getCmsContext().getBtAdapter().isEnabled());
        getBluetoothAdapterRepr().setDiscovering(false);

        Mockito.verify(mListener, Mockito.timeout(100).times(2))
                .notifyBtVisibleStatus(captor.capture());

        List<Integer> capturedResults = captor.getAllValues();
        assertEquals(2, capturedResults.size());
        assertEquals(BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE,
                capturedResults.get(0).intValue());
        assertEquals(BluetoothAdapter.SCAN_MODE_NONE, capturedResults.get(1).intValue());
    }

    public void testSetBtVisiblePairAndConnectFalse() throws RemoteException {
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        mCms.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        mCms.registerListener(mListener);

        getBluetoothAdapterRepr().enable();
        assertTrue(getCmsContext().getBtAdapter().isEnabled());
        getBluetoothAdapterRepr().setDiscovering(false);

        DeviceInformation btDevice = mCms.getDevicesByQuery(new DeviceQuery()
                .eqBTMac(bluetoothDevice.getAddress())).get(0);
        mCms.setBtVisibleForPairAndConnect(btDevice.getExtraData().get(BT_ADDR_KEY), false);

        Mockito.verify(mListener, Mockito.timeout(100).times(1))
                .notifyBtVisibleStatus(captor.capture());

        List<Integer> capturedResults = captor.getAllValues();
        assertEquals(1, capturedResults.size());
        assertEquals(BluetoothAdapter.SCAN_MODE_NONE, capturedResults.get(0).intValue());
    }

    public void testSetBtVisiblePairAndConnectFalseDisabledBt() throws RemoteException {
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        mCms.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        mCms.registerListener(mListener);

        getBluetoothAdapterRepr().disable();
        assertFalse(getCmsContext().getBtAdapter().isEnabled());

        DeviceInformation btDevice = mCms.getDevicesByQuery(new DeviceQuery()
                .eqBTMac(bluetoothDevice.getAddress())).get(0);
        mCms.setBtVisibleForPairAndConnect(btDevice.getExtraData().get(BT_ADDR_KEY), false);

        assertFalse(getCmsContext().getBtAdapter().isEnabled());
        Mockito.verify(mListener, Mockito.timeout(100).times(1))
                .notifyBtVisibleStatus(captor.capture());

        List<Integer> capturedResults = captor.getAllValues();
        assertEquals(1, capturedResults.size());
        assertEquals(BluetoothAdapter.SCAN_MODE_NONE, capturedResults.get(0).intValue());
    }

    public void testSetBtVisiblePairAndConnectWrongMac() throws RemoteException {
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);
        mCms.registerListener(mListener);

        getBluetoothAdapterRepr().enable();
        assertTrue(getCmsContext().getBtAdapter().isEnabled());
        getBluetoothAdapterRepr().setDiscovering(false);

        mCms.setBtVisibleForPairAndConnect("00:11:22:AA:BB:01", true);

        Mockito.verify(mListener, Mockito.timeout(100).times(2))
                .notifyBtVisibleStatus(captor.capture());

        List<Integer> capturedResults = captor.getAllValues();
        assertEquals(2, capturedResults.size());
        assertEquals(BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE,
                capturedResults.get(0).intValue());
        assertEquals(BluetoothAdapter.SCAN_MODE_NONE, capturedResults.get(1).intValue());
    }
}
