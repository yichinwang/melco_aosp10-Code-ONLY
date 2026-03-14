/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.service;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;

public class LocalOffModeCallbackTest extends BaseLogCompareTest {

    @Override
    protected void setUp() throws Exception {
        super.setUp();
    }

    public void testNoOnFinishCalled() {
        LocalOffModeCallback callback = new LocalOffModeCallback();

        OffModeResult result = callback.getOffModeResult();
        assertEquals(OffModeResult.OFF_MODE_REJECTED, result.getOffModeState());
        checkState(callback, OffModeResult.ADAPTER_STATE_ERROR, Constants.FAILURE_STATUS);
    }

    public void testAdapterStateOnFinishDisabled() {
        LocalOffModeCallback callback = new LocalOffModeCallback();

        callback.setOffModeState(OffModeResult.OFF_MODE_DISABLED);
        callback.onFinish(Constants.WirelessSwitcherEvent.WIFI_ADAPTER_DISABLED);
        callback.onFinish(Constants.WirelessSwitcherEvent.WIFI_AP_DISABLED);
        callback.onFinish(Constants.WirelessSwitcherEvent.BT_ADAPTER_DISABLED);

        checkState(callback, OffModeResult.ADAPTER_STATE_DISABLED, Constants.SUCCESS_STATUS);
    }

    public void testAdapterStateOnFinishEnabled() {
        LocalOffModeCallback callback = new LocalOffModeCallback();

        callback.onFinish(Constants.WirelessSwitcherEvent.WIFI_ADAPTER_ENABLED);
        callback.onFinish(Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED);
        callback.onFinish(Constants.WirelessSwitcherEvent.BT_ADAPTER_ENABLED);

        checkState(callback, OffModeResult.ADAPTER_STATE_ENABLED, Constants.SUCCESS_STATUS);
    }

    public void testAdapterStateOnFinishError() {
        LocalOffModeCallback callback = new LocalOffModeCallback();

        callback.onFinish(Constants.WirelessSwitcherEvent.WIFI_ACTION_ERROR);
        callback.onFinish(Constants.WirelessSwitcherEvent.WIFI_AP_ACTION_ERROR);
        callback.onFinish(Constants.WirelessSwitcherEvent.BT_ACTION_ERROR);

        checkState(callback, OffModeResult.ADAPTER_STATE_ERROR, Constants.SUCCESS_STATUS);
    }

    private void checkState(LocalOffModeCallback callback, int adapterState, int status) {
        OffModeResult result = callback.getOffModeResult();
        assertEquals(status, callback.waitResult(1));
        assertEquals(adapterState, result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA));
        assertEquals(adapterState, result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP));
        assertEquals(adapterState, result.getAdapterState(OffModeResult.ADAPTER_ID_BT));
    }
}
