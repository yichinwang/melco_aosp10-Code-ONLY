/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.STATUS_ONHOLD_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_BT;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_ENABLED;

import static org.mockito.Mockito.mock;

import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothState;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtAdapterWrapper;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestOffModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;

import java.util.List;

public class REF_9930_TurnOnBluetoothTest extends BaseOnAppStartIntegrationTest {
    private CmsListenerAdapter mListener;

    @Override
    protected void configApp() {
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_START_MODE_BT_KEY,
                DISABLED_VALUE);
    }

    @Override
    protected void setUp() {
        super.setUp();

        mListener = mock(CmsListenerAdapter.class);
        getCmsBinder().registerListener(mListener);
    }

    public void testTurnOnWirelessBtAdapterSuccess() {
        TestCmsCallback cb = new TestCmsCallback(3);
        getCmsBinder().turnOnWireless(cb);

        List<Integer> results = cb.getResults(500);

        assertTrue(results.contains(BT_ADAPTER_ENABLED));
        assertEquals("true", getCmsContext().getSystemProperty("persist.vendor.bt_allowed"));

        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.ENABLED, state);
    }

    public void testTurnOnWirelessBtAdapterNotifyError() {
        TestCmsCallback cb = new TestCmsCallback(3);
        getBluetoothAdapterRepr().setFailureToNotify(true);
        getCmsBinder().turnOnWireless(cb);

        List<Integer> results = cb.getResults(500);
        System.out.println("Result " + results);

        assertTrue(results.contains(BT_ACTION_ERROR));
        assertEquals("true", getCmsContext().getSystemProperty("persist.vendor.bt_allowed"));
        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.ERROR, state);
    }

    public void testTurnOnWirelessBtAdapterReturnError() {
        TestCmsCallback cb = new TestCmsCallback(3);
        getBluetoothAdapterRepr().setFailureToEnable(true);
        getCmsBinder().turnOnWireless(cb);

        List<Integer> results = cb.getResults(500);
        assertTrue(results.contains(BT_ACTION_ERROR));
        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.DISABLED, state);
    }

    public void testOnAppStartBtAdapterEnabled() {
        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.DISABLED, state);

        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_START_MODE_BT_KEY,
                ALLOWED_VALUE + "," + ENABLED_VALUE);

        super.callOnAppStart();

        state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.ENABLED, state);
    }

    public void testOnAppStartBtAdapterDisabled() {
        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.DISABLED, state);

        super.callOnAppStart();

        state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.DISABLED, state);
    }


    public void testOnAppStartAndTurnOnWirelessBtAdapter() {
        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.DISABLED, state);
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_START_MODE_BT_KEY,
                ENABLED_VALUE);

        super.callOnAppStart();

        TestCmsCallback cb = new TestCmsCallback(3);
        getCmsBinder().turnOnWireless(cb);

        List<Integer> results = cb.getResults(500);
        assertTrue(results.contains(BT_ADAPTER_ENABLED));
        state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.ENABLED, state);
    }

    public void testTurnOnWirelessBtAdapterInOffMode() {
        getCmsBinder().forceWirelessDisable(new TestOffModeCallback());

        TestCmsCallback cb = new TestCmsCallback(1);
        getCmsBinder().turnOnWireless(cb);

        List<Integer> results = cb.getResults(10);
        assertTrue(results.contains(STATUS_ONHOLD_DUE_TO_OFF_MODE));
        assertEquals("false", getCmsContext().getSystemProperty("persist.vendor.bt_allowed"));
        assertEquals("enabled",
                getCmsContext().getSharedPreferences().getString(".cms.off_mode.bt.state", ""));

        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.DISABLED, state);
    }

    public void testRestoreWirelessBtAdapterWhenOffModeDisabled() {
        TestCmsCallback cb = new TestCmsCallback(3);

        TestOffModeCallback offModeCallback = new TestOffModeCallback();
        getCmsBinder().forceWirelessDisable(offModeCallback);
        getCmsBinder().turnOnWireless(cb);
        getCmsBinder().forceWirelessEnable(offModeCallback);

        OffModeResult offModeResult = offModeCallback.getResult();
        assertNotNull(offModeResult);
        assertEquals(ADAPTER_STATE_ENABLED, offModeResult.getAdapterState(ADAPTER_ID_BT));
        assertEquals("true", getCmsContext().getSystemProperty("persist.vendor.bt_allowed"));

        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.ENABLED, state);
    }

    public void testTurnOnWirelessBtAdapterWhenOffModeDisabled() {
        TestCmsCallback cb = new TestCmsCallback(3);

        TestOffModeCallback offModeCallback = new TestOffModeCallback();
        getCmsBinder().forceWirelessDisable(offModeCallback);
        getCmsBinder().forceWirelessEnable(offModeCallback);
        getCmsBinder().turnOnWireless(cb);

        List<Integer> results = cb.getResults(500);

        assertTrue(results.contains(BT_ADAPTER_ENABLED));
        assertEquals("true", getCmsContext().getSystemProperty("persist.vendor.bt_allowed"));

        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.ENABLED, state);
    }

    @Override
    protected void tearDown() throws Exception {
        getCmsBinder().unregisterListener(mListener);
        mListener = null;
        super.tearDown();
    }

}
