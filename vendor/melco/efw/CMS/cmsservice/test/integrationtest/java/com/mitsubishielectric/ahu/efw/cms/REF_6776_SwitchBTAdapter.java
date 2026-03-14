/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl.CMS_WIRELESS_START_MODE_BT_KEY;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_ENABLED;

import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothState;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtAdapterWrapper;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestCmsCallback;

public class REF_6776_SwitchBTAdapter extends BaseOnAppStartIntegrationTest {
    private static final int EXPECTED_CALLS = 3;

    @Override
    protected void setUp() {
        super.setUp();
        getBluetoothAdapterRepr().setEnablingTime(10);
        getBluetoothAdapterRepr().setDisablingTime(10);
    }

    @Override
    protected void configApp() {
        getCmsContext().setWirelessConfig(CMS_WIRELESS_START_MODE_BT_KEY, DISABLED_VALUE);
    }

    public void testOneRequestOn() {
        TestCmsCallback cb1 = new TestCmsCallback(EXPECTED_CALLS);

        getCmsBinder().turnOnWireless(cb1);

        assertTrue(cb1.getResults(100).contains(BT_ADAPTER_ENABLED));

        assertEquals("true", getCmsContext().getSystemProperty("persist.vendor.bt_allowed"));
        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.ENABLED, state);
    }

    public void testOneRequestOff() {
        TestCmsCallback cb1 = new TestCmsCallback(EXPECTED_CALLS);

        getCmsBinder().turnOffWireless(cb1);

        assertTrue(cb1.getResults(100).contains(BT_ADAPTER_DISABLED));

        assertEquals("false", getCmsContext().getSystemProperty("persist.vendor.bt_allowed"));
        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.DISABLED, state);
    }

    public void testManyRequestsFromOnToOn() {
        getBluetoothAdapterRepr().setEnablingTime(50);
        getBluetoothAdapterRepr().setDisablingTime(50);

        TestCmsCallback cb1 = new TestCmsCallback(EXPECTED_CALLS);
        TestCmsCallback cb2 = new TestCmsCallback(EXPECTED_CALLS);
        TestCmsCallback cb3 = new TestCmsCallback(EXPECTED_CALLS);
        TestCmsCallback cb4 = new TestCmsCallback(EXPECTED_CALLS);
        TestCmsCallback cb5 = new TestCmsCallback(EXPECTED_CALLS);

        getCmsBinder().turnOnWireless(cb1);
        getCmsBinder().turnOffWireless(cb2);
        getCmsBinder().turnOnWireless(cb3);
        getCmsBinder().turnOffWireless(cb4);
        getCmsBinder().turnOnWireless(cb5);

        assertTrue(cb1.getResults(500).contains(BT_ADAPTER_ENABLED));
        assertTrue(cb5.getResults(500).contains(BT_ADAPTER_ENABLED));

        assertEquals("true", getCmsContext().getSystemProperty("persist.vendor.bt_allowed"));

        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.ENABLED, state);
    }

    public void testManyRequestsFromOnToOff() {
        getBluetoothAdapterRepr().setEnablingTime(50);
        getBluetoothAdapterRepr().setDisablingTime(50);

        TestCmsCallback cb1 = new TestCmsCallback(EXPECTED_CALLS);
        TestCmsCallback cb2 = new TestCmsCallback(EXPECTED_CALLS);
        TestCmsCallback cb3 = new TestCmsCallback(EXPECTED_CALLS);
        TestCmsCallback cb4 = new TestCmsCallback(EXPECTED_CALLS);

        getCmsBinder().turnOnWireless(cb1);
        getCmsBinder().turnOffWireless(cb2);
        getCmsBinder().turnOnWireless(cb3);
        getCmsBinder().turnOffWireless(cb4);

        assertTrue(cb1.getResults(500).contains(BT_ADAPTER_ENABLED));
        assertTrue(cb4.getResults(500).contains(BT_ADAPTER_DISABLED));

        assertEquals("false", getCmsContext().getSystemProperty("persist.vendor.bt_allowed"));
        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.DISABLED, state);
    }

    public void testRequestsFromOnToOff() {
        TestCmsCallback cb1 = new TestCmsCallback(EXPECTED_CALLS);
        TestCmsCallback cb2 = new TestCmsCallback(EXPECTED_CALLS);

        getCmsBinder().turnOnWireless(cb1);
        getCmsBinder().turnOffWireless(cb2);

        assertTrue(cb1.getResults(100).contains(BT_ADAPTER_ENABLED));
        assertTrue(cb2.getResults(100).contains(BT_ADAPTER_DISABLED));

        assertEquals("false", getCmsContext().getSystemProperty("persist.vendor.bt_allowed"));
        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();
        assertEquals(BluetoothState.DISABLED, state);
    }
}
