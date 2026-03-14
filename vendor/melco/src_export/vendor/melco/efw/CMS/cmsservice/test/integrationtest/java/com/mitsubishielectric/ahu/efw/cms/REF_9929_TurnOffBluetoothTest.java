/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.IGNORE_VALUE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.STATUS_ONHOLD_DUE_TO_OFF_MODE;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.bluetooth.BluetoothAdapter;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothState;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtAdapterWrapper;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestOffModeCallback;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;

import java.util.List;

public class REF_9929_TurnOffBluetoothTest extends BaseOnAppStartIntegrationTest {
    private CmsListenerAdapter mListener;

    @Override
    protected void configApp() {
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_START_MODE_BT_KEY,
                ALLOWED_VALUE + "," + ENABLED_VALUE);
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_TURN_ON_MODE_BT_KEY,
                ALLOWED_VALUE + "," + ENABLED_VALUE);
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_BT_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_STOP_MODE_BT_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);
    }

    @Override
    protected void setUp() {
        super.setUp();

        mListener = mock(CmsListenerAdapter.class);
        getCmsBinder().registerListener(mListener);
    }

    public void testTurnOffWirelessBtAdapterSuccess() {
        TestCmsCallback cb = new TestCmsCallback(3);
        getCmsBinder().turnOffWireless(cb);

        List<Integer> results = cb.getResults(500);

        assertTrue(results.contains(BT_ADAPTER_DISABLED));
        assertEquals("false", getCmsContext().getSystemProperty("persist.vendor.bt_allowed"));

        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.DISABLED, state);
    }

    public void testTurnOffBluetooth() {
        TestCmsCallback cb = new TestCmsCallback(1);
        getCmsBinder().turnOffBluetooth(cb);

        List<Integer> results = cb.getResults(500);

        assertTrue(results.contains(BT_ADAPTER_DISABLED));
        assertEquals("false", getCmsContext().getSystemProperty("persist.vendor.bt_allowed"));

        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.DISABLED, state);
    }

    public void testTurnOffWirelessBtAdapterNotifyError() {
        TestCmsCallback cbEn = new TestCmsCallback(3);
        getCmsBinder().turnOnWireless(cbEn);

        List<Integer> resultsCbEn = cbEn.getResults(500);
        assertTrue(resultsCbEn.contains(BT_ADAPTER_ENABLED));
        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.ENABLED, state);

        TestCmsCallback cbDis = new TestCmsCallback(3);
        getBluetoothAdapterRepr().setFailureToNotify(true);
        getCmsBinder().turnOffWireless(cbDis);

        List<Integer> resultsCbDis = cbDis.getResults(1000);
        System.out.println(resultsCbDis);

        assertTrue(resultsCbDis.contains(BT_ADAPTER_DISABLED));
        assertEquals("false", getCmsContext().getSystemProperty("persist.vendor.bt_allowed"));
        state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.ERROR, state);
    }

    public void testTurnOffWirelessBtAdapterReturnError() {
        TestCmsCallback cbEn = new TestCmsCallback(3);
        getCmsBinder().turnOnWireless(cbEn);

        List<Integer> resultsCbEn = cbEn.getResults(500);
        assertTrue(resultsCbEn.contains(BT_ADAPTER_ENABLED));
        TestCmsCallback cbDis = new TestCmsCallback(1);
        getBluetoothAdapterRepr().setFailureToDisable(true);
        getCmsBinder().turnOffWireless(cbDis);

        List<Integer> resultsCbDis = cbDis.getResults(500);
        assertTrue(resultsCbDis.contains(BT_ACTION_ERROR));
        }


    public void testOnAppStopBtAdapterEnabled() {
        TestCmsCallback cbEn = new TestCmsCallback(3);
        getCmsBinder().turnOnWireless(cbEn);

        List<Integer> resultsCbEn = cbEn.getResults(500);
        assertTrue(resultsCbEn.contains(BT_ADAPTER_ENABLED));
        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();

        assertEquals(BluetoothState.ENABLED, state);

        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_STOP_MODE_BT_KEY,
                ENABLED_VALUE);

        onAppStop();

        state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.ENABLED, state);
    }

    public void testOnAppStopBtAdapterDisabled() {
        int state = getBluetoothAdapterRepr().getState();
        assertEquals(BluetoothAdapter.STATE_ON, state);

        TestCmsCallback stopCallback = new TestCmsCallback(2);
        getBluetoothAdapterRepr().setStateCallback(stopCallback);

        onAppStop();

        List<Integer> stopResults = stopCallback.getResults(500);
        assertTrue(stopResults.contains(BluetoothAdapter.STATE_OFF));
    }

    public void testTurnOffWirelessWhenOffModeEnabled() throws RemoteException {
        IConnectionManagementServiceCallback callback =
                mock(IConnectionManagementServiceCallback.class);

        getCmsBinder().forceWirelessDisable(new TestOffModeCallback());
        getCmsBinder().turnOffWireless(callback);

        verify(callback, timeout(10)).onFinish(STATUS_ONHOLD_DUE_TO_OFF_MODE);
        assertEquals("disabled",
                getCmsContext().getSharedPreferences().getString(".cms.off_mode.bt.state", ""));
    }

    public void testTurnOffBluetoothWhenOffModeEnabled() throws RemoteException {
        IConnectionManagementServiceCallback callback =
                mock(IConnectionManagementServiceCallback.class);

        getCmsBinder().forceWirelessDisable(new TestOffModeCallback());
        getCmsBinder().turnOffBluetooth(callback);

        verify(callback, timeout(10)).onFinish(STATUS_ONHOLD_DUE_TO_OFF_MODE);
        assertEquals("disabled",
                getCmsContext().getSharedPreferences().getString(".cms.off_mode.bt.state", ""));
    }

    private void onAppStop() {
        try {
            IVehiclePowerServiceListener listener = getVpsManager().getRegisteredService(
                    Const.CMS_SERVICE);
            listener.onAppStop();
        } catch (RemoteException e) {
            fail("Unexpected RemoteException");
        }
    }


    @Override
    protected void tearDown() throws Exception {
        getCmsBinder().unregisterListener(mListener);
        mListener = null;
        super.tearDown();
    }
}
