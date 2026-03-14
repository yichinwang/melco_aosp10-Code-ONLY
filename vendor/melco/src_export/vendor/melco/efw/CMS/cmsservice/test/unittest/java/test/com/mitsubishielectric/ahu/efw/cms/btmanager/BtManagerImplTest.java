/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.btmanager;

import static android.bluetooth.BluetoothAdapter.STATE_OFF;
import static android.bluetooth.BluetoothAdapter.STATE_ON;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.BT_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_ENABLED;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Intent;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContext;
import com.mitsubishielectric.ahu.efw.cms.mocks.MockDeviceStorage;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;

import junit.framework.TestCase;

import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

public class BtManagerImplTest extends TestCase {

    private BtManagerImpl mBtManager;
    private CmsContext mContext;
    private BluetoothAdapter mBtAdapter;
    private static final int BT_ENABLE_MASK = 0x8000;
    private IDeviceInfoManager mDevInfoManager;

    public void testSwitchBtModeEnableWhenBtEnabled() {
        Intent intent = new Intent(BluetoothAdapter.ACTION_STATE_CHANGED);
        intent.putExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.STATE_ON);
        mContext.getEventReceiver().handle(intent);
        WirelessModeInfo info = new WirelessModeInfo();
        boolean result;

        info.setEnabled(BT_ENABLE_MASK);
        result = mBtManager.switchBtMode(info);

        assertTrue(result);
    }

    public void testSwitchBtModeDisableWhenBtDisabled() {
        WirelessModeInfo info = new WirelessModeInfo();
        boolean result;

        Mockito.doAnswer(i -> STATE_OFF).when(mBtAdapter).getState();

        result = mBtManager.switchBtMode(info);

        assertTrue(result);
    }

    public void testSwitchBtModeEnableWhenBtDisabledAndEnableError() {
        WirelessModeInfo info = new WirelessModeInfo();
        boolean result;

        info.setEnabled(BT_ENABLE_MASK);
        Mockito.doAnswer(i -> STATE_OFF).when(mBtAdapter).getState();
        Mockito.doAnswer(i -> false).when(mBtAdapter).enable();

        result = mBtManager.switchBtMode(info);

        assertFalse(result);
    }

    public void testSwitchBtModeDisableWhenBtEnabledTimeout() {
        mContext.getSharedPreferences().edit().putInt("bt_switch_timeout", 10).apply();
        Intent intent = new Intent(BluetoothAdapter.ACTION_STATE_CHANGED);
        intent.putExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.STATE_ON);
        mContext.getEventReceiver().handle(intent);
        WirelessModeInfo info = new WirelessModeInfo();
        boolean result;

        Mockito.doAnswer(i -> true).when(mBtAdapter).disable();

        result = mBtManager.switchBtMode(info);

        assertFalse(result);
    }

    public void testSwitchBtModeEnableWhenBtDisabledExceptionSwitchBtMode() throws Exception {
        AtomicBoolean result = new AtomicBoolean(true);
        Semaphore s = new Semaphore(1);
        s.acquire(1);

        new Thread(() -> {
            Thread.currentThread().interrupt();
            WirelessModeInfo info = new WirelessModeInfo();

            info.setEnabled(BT_ENABLE_MASK);
            Mockito.doAnswer(i -> STATE_OFF).when(mBtAdapter).getState();
            Mockito.doAnswer(i -> true).when(mBtAdapter).enable();

            result.set(mBtManager.switchBtMode(info));

            s.release();
        }).start();
        s.acquire();
        assertFalse(result.get());
    }

    public void testSwitchBtModeDisableWhenBtEnabledBtAdapterNull() {
        WirelessModeInfo info = new WirelessModeInfo();
        boolean result;
        Supplier<BluetoothAdapter> bluetoothAdapterProvider = mock(Supplier.class);
        BtAdapterWrapper btAdapterWrapper = new BtAdapterWrapper(bluetoothAdapterProvider);
        BtManagerImpl btManager = new BtManagerImpl(mContext, btAdapterWrapper);
        btManager.onRegisterEventListener(mContext.getEventReceiver());
        Intent intent = new Intent(BluetoothAdapter.ACTION_STATE_CHANGED);
        intent.putExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.STATE_ON);
        mContext.getEventReceiver().handle(intent);

        Mockito.doAnswer(i -> null).when(bluetoothAdapterProvider).get();

        result = btManager.switchBtMode(info);

        assertFalse(result);
    }

    public void testSwitchBtModeEnableWhenBtDisabledBtAdapterNull() {
        WirelessModeInfo info = new WirelessModeInfo();
        info.setEnabled(BT_ENABLE_MASK);
        boolean result;
        Supplier<BluetoothAdapter> bluetoothAdapterProvider = mock(Supplier.class);
        BtAdapterWrapper btAdapterWrapper = new BtAdapterWrapper(bluetoothAdapterProvider);

        BtManagerImpl btManager = new BtManagerImpl(mContext, btAdapterWrapper);

        Mockito.doAnswer(i -> null).when(bluetoothAdapterProvider).get();

        result = btManager.switchBtMode(info);

        assertFalse(result);
    }

    public void testGetAddress() {
        String testStr = "DE:ED:AD:01:99";
        Mockito.doAnswer(i -> testStr).when(mBtAdapter).getAddress();

        String resultStr = mBtManager.getAddress();
        assertEquals(resultStr, testStr);
    }

    public void testGetName() {
        String testStr = "Bt adapter";
        Mockito.doAnswer(i -> testStr).when(mBtAdapter).getName();

        String resultStr = mBtManager.getName();
        assertEquals(resultStr, testStr);
    }

    public void testGetWirelessMode() {
        final String PERSIST_VENDOR_BT_ALLOWED = "persist.vendor.bt_allowed";
        WirelessModeInfo modeInfo = mBtManager.getWirelessMode();

        assertEquals(modeInfo.getPermissions(), WirelessModeInfo.WirelessMode.MODE_NONE.getMask());
        assertEquals(modeInfo.getEnabled(), WirelessModeInfo.WirelessMode.MODE_NONE.getMask());

        BluetoothAdapter btAdapter = mock(BluetoothAdapter.class);
        doAnswer(i -> BluetoothAdapter.STATE_ON).when(btAdapter).getState();
        BtAdapterWrapper btAdapterWrapper = new BtAdapterWrapper(() -> btAdapter);
        BtManagerImpl btManager = new BtManagerImpl(mContext, btAdapterWrapper);
        mContext.setSystemProperty(PERSIST_VENDOR_BT_ALLOWED, "true");

        modeInfo = btManager.getWirelessMode();
        assertEquals(modeInfo.getPermissions(),
                WirelessModeInfo.WirelessMode.MODE_BT_ALL.getMask());
        assertEquals(modeInfo.getEnabled(), WirelessModeInfo.WirelessMode.MODE_BT_ALL.getMask());
    }

    public void testGetBondedDevices() {
        Set<BluetoothDevice> btTestSet = new HashSet();

        BluetoothDevice btTestDevice1 = mock(BluetoothDevice.class);
        BluetoothDevice btTestDevice2 = mock(BluetoothDevice.class);

        btTestSet.add(btTestDevice1);
        btTestSet.add(btTestDevice2);
        Mockito.doAnswer(i -> btTestSet).when(mBtAdapter).getBondedDevices();

        Set<BluetoothDevice> btResultSet = mBtManager.getBondedDevices();

        assertTrue(btResultSet.contains(btTestDevice1));
        assertTrue(btResultSet.contains(btTestDevice2));
        assertEquals(btResultSet.size(), btTestSet.size());
    }

    public void testTurnOnWireless() {
        LockableCallback cb = new LockableCallback();
        doAnswer(i -> STATE_OFF).when(mBtAdapter).getState();

        Mockito.doAnswer(i -> {
            Intent intent = new Intent(BluetoothAdapter.ACTION_STATE_CHANGED);
            intent.putExtra(BluetoothAdapter.EXTRA_STATE, STATE_ON);

            mContext.getEventReceiver().onReceive(mContext, intent);
            return true;
        }).when(mBtAdapter).enable();

        mBtManager.turnOnWireless(cb);

        assertEquals(BT_ADAPTER_ENABLED, cb.getResult(5));
        assertEquals("true", mContext.getSystemProperty("persist.vendor.bt_allowed"));
    }

    public void testTurnOnWirelessWithoutCb() {
        doAnswer(i -> STATE_OFF).when(mBtAdapter).getState();
        mBtManager.turnOnWireless(null);

        verify(mBtAdapter, times(1)).enable();
        assertEquals("true", mContext.getSystemProperty("persist.vendor.bt_allowed"));
    }

    public void testTurnOnWirelessError() throws RemoteException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        mContext.setWirelessConfig(BtManagerImpl.CMS_WIRELESS_TURN_ON_MODE_BT_KEY,
                DISABLED_VALUE);
        mBtManager.turnOnWireless(cb);

        verify(cb, times(1)).onFinish(BT_ACTION_ERROR);
    }

    public void testTurnOffWireless() throws RemoteException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        Mockito.doAnswer(i -> {
            Intent intent = new Intent(BluetoothAdapter.ACTION_STATE_CHANGED);
            intent.putExtra(BluetoothAdapter.EXTRA_STATE, STATE_OFF);

            mContext.getEventReceiver().onReceive(mContext, intent);
            return true;
        }).when(mBtAdapter).disable();
        mContext.setWirelessConfig(BtManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_BT_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);
        mBtManager.turnOffWireless(cb);

        verify(cb, times(1)).onFinish(BT_ADAPTER_DISABLED);
        assertEquals("false", mContext.getSystemProperty("persist.vendor.bt_allowed"));
    }

    public void testTurnOffWirelessError() throws RemoteException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        mContext.setWirelessConfig(BtManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_BT_KEY,
                ENABLED_VALUE);
        mBtManager.turnOffWireless(cb);

        verify(cb, times(1)).onFinish(BT_ACTION_ERROR);
    }

    public void testTurnOffWirelessWithoutCb() {
        mContext.setWirelessConfig(BtManagerImpl.CMS_WIRELESS_STOP_MODE_BT_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);
        Intent intent = new Intent(BluetoothAdapter.ACTION_STATE_CHANGED);
        intent.putExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.STATE_ON);
        mContext.getEventReceiver().handle(intent);

        mBtManager.onAppStop();

        verify(mBtAdapter, times(1)).disable();
        assertEquals("false", mContext.getSystemProperty("persist.vendor.bt_allowed"));
    }

    public void testGetRemoteDevice() {
        String testMac = "C4:98:80:8D:B5:9A";
        BluetoothDevice btTestDevice = new BluetoothDevice(testMac);

        Mockito.doAnswer(i -> btTestDevice).when(mBtAdapter).getRemoteDevice(testMac);
        BluetoothDevice btResultDevice = mBtManager.getRemoteDevice(testMac);

        assertEquals(btResultDevice, btTestDevice);
    }

    public void testIsEnabled() {
        Mockito.doAnswer(i -> true).when(mBtAdapter).isEnabled();
        boolean result = mBtManager.isEnabled();

        assertTrue(result);
    }

    public void testIsDiscovering() {
        Mockito.doAnswer(i -> true).when(mBtAdapter).isDiscovering();
        boolean result = mBtManager.isDiscovering();

        assertTrue(result);
    }

    public void testSetScanMode() {
        Mockito.doAnswer(i -> true).when(mBtAdapter).setScanMode(
                BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE);
        boolean result = mBtManager.setScanMode(
                BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE);

        assertTrue(result);
    }

    public void testStartDiscovery() {
        Mockito.doAnswer(i -> false).when(mBtAdapter).startDiscovery();
        boolean result = mBtManager.startDiscovery();

        assertFalse(result);
    }

    public void testCloseProfileProxy() {
        BluetoothProfile profile = mock(BluetoothProfile.class);

        Mockito.doAnswer(i -> true).when(mBtAdapter).closeProfileProxy(anyInt(), any());
        boolean result = mBtManager.closeProfileProxy(BluetoothProfile.A2DP, profile);

        assertTrue(result);
    }

    public void testGetProfileProxy() {
        BluetoothProfile.ServiceListener listener = mock(BluetoothProfile.ServiceListener.class);

        Mockito.doAnswer(i -> false).when(mBtAdapter).getProfileProxy(any(), any(), anyInt());
        boolean result = mBtManager.getProfileProxy(mContext, listener, BluetoothProfile.A2DP);

        assertFalse(result);
    }

    public void testSequenceOnSwitchWireless() {
        doAnswer(i -> STATE_ON).when(mBtAdapter).getState();
        doAnswer(i -> true).when(mBtAdapter).enable();

        mBtManager.onAppStart();
        LockableCallback enCb = new LockableCallback();

        new Thread(() -> {
            mBtManager.turnOnWireless(enCb);
        }).start();

        Intent intent = new Intent(BluetoothAdapter.ACTION_STATE_CHANGED);
        intent.putExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.STATE_ON);
        mContext.getEventReceiver().handle(intent);

       assertEquals(BT_ADAPTER_ENABLED, enCb.getResult(5));
    }

    public void testGetAdapterIsNotNull() {
        assertNotNull(mBtManager.getBtProfileAdapter());
    }

    public void testRemoveBond(){
        DeviceInformation devInfo = mDevInfoManager.createDevice();
        assertNotNull(devInfo);
        final String address = "00:11:22:AA:BB:CC";
        devInfo.setExtraData(BT_ADDRESS, address);

        BluetoothDevice btDevice = mock(BluetoothDevice.class);
        doReturn(btDevice)
                .when(mBtAdapter)
                .getRemoteDevice(address);

        doReturn(true)
                .when(btDevice)
                .removeBond();

        assertTrue(mBtManager.removeBond(devInfo.getId()));
    }

    public void testRemoveBondNoDeviceInfo(){
        assertFalse(mBtManager.removeBond(42));
    }

    public void testRemoveBondNoMacAddress(){
        DeviceInformation devInfo = mDevInfoManager.createDevice();
        assertNotNull(devInfo);
        assertFalse(mBtManager.removeBond(devInfo.getId()));
    }

    public void testRemoveBondInvalidMacAddress(){
        DeviceInformation devInfo = mDevInfoManager.createDevice();
        assertNotNull(devInfo);
        devInfo.setExtraData(BT_ADDRESS, "notValidMac");
        assertFalse(mBtManager.removeBond(devInfo.getId()));
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();

        mBtAdapter = mock(BluetoothAdapter.class);
        BtAdapterWrapper wrapper = spy(new BtAdapterWrapper(() -> mBtAdapter));
        mContext = spy(new CmsContext());
        mBtManager = new BtManagerImpl(mContext, wrapper);
        mBtManager.onRegisterEventListener(mContext.getEventReceiver());

        mDevInfoManager = new DeviceInformationManager(new MockDeviceStorage(), mContext);
        doReturn(mDevInfoManager)
                .when(mContext)
                .getLocalService(IDeviceInfoManager.class);
    }
}
