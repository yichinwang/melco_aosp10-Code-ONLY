/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue.SWITCH_STATE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue.SWITCH_STATE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_2HGZ_BAND;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_5HGZ_BAND;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_BT;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_WIFI_STA;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo.FLAG_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo.FLAG_WIFI_STA;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_STA;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;

public class REF_19733_ConnectionManagerOffModeTest extends BaseOnAppStartIntegrationTest {

    private IConnectionManagementServiceCallback mCb;
    private IWifiModeCallback mWifiModeCallback;
    private ConnectionManagementServiceImpl mCms;

    @Override
    protected void setUp() {
        super.setUp();
        mCb = mock(IConnectionManagementServiceCallback.class);
        mWifiModeCallback = mock(IWifiModeCallback.class);
        mCms = getCmsBinder();
    }

    public void testTurnOffBt() throws RemoteException {
        mCms.turnOnWireless(mCb);
        verify(mCb, timeout(50)).onFinish(BT_ADAPTER_ENABLED);

        assertTrue(isEnabledBtOffModeState());
        boolean lastApState = isEnabledApOffModeState();
        boolean lastStaState = isEnabledStaOffModeState();
        mCms.turnOffBluetooth(mCb);

        verify(mCb, timeout(50)).onFinish(BT_ADAPTER_DISABLED);
        assertEquals(ADAPTER_STATE_DISABLED, mCms.getOffMode().getAdapterState(ADAPTER_ID_BT));
        assertFalse(isEnabledBtOffModeState());
        assertEquals(lastApState, isEnabledApOffModeState());
        assertEquals(lastStaState, isEnabledStaOffModeState());
    }

    public void testTurnOffWireless() throws RemoteException {
        mCms.turnOnWireless(mCb);
        verify(mCb, timeout(50)).onFinish(BT_ADAPTER_ENABLED);

        mCms.requestSwitchWifiAdapters(new WifiModeInfo(WifiModeInfo.FLAG_WIFI_STA,
                WifiModeInfo.FLAG_WIFI_STA, WifiModeInfo.FLAG_WIFI_STA,
                WifiModeInfo.FLAG_WIFI_STA), mWifiModeCallback);

        verify(mWifiModeCallback, timeout(50)).onStaStateChanged(SWITCH_STATE_ENABLED);
        assertTrue(isEnabledBtOffModeState());
        assertTrue(isEnabledStaOffModeState());
        boolean lastApState = isEnabledApOffModeState();

        mCms.turnOffWireless(mCb);
        clearInvocations(mCb);
        verify(mCb, timeout(50).atLeastOnce()).onFinish(anyInt());

        assertEquals(ADAPTER_STATE_DISABLED,
                mCms.getOffMode().getAdapterState(ADAPTER_ID_BT));
        assertEquals(ADAPTER_STATE_DISABLED,
                mCms.getOffMode().getAdapterState(ADAPTER_ID_WIFI_STA));
        assertFalse(isEnabledBtOffModeState());
        assertFalse(isEnabledStaOffModeState());
        assertEquals(lastApState, isEnabledApOffModeState());
    }

    public void testTurnOnWireless() throws RemoteException {
        assertFalse(isEnabledBtOffModeState());
        assertFalse(isEnabledApOffModeState());
        boolean lastStaState = isEnabledStaOffModeState();

        mCms.turnOnWireless(mCb);
        verify(mCb, timeout(50)).onFinish(BT_ADAPTER_ENABLED);

        assertTrue(isEnabledBtOffModeState());
        assertTrue(isEnabledApOffModeState());
        assertEquals(lastStaState, isEnabledStaOffModeState());
    }

    public void testStopWifiAp() throws RemoteException {
        mCms.turnOnWireless(mCb);
        verify(mCb, timeout(50)).onFinish(BT_ADAPTER_ENABLED);

        assertTrue(isEnabledApOffModeState());
        boolean lastBtState = isEnabledBtOffModeState();
        boolean lastStaState = isEnabledStaOffModeState();

        mCms.stopWifiAp();

        assertFalse(isEnabledApOffModeState());
        assertEquals(lastBtState, isEnabledBtOffModeState());
        assertEquals(lastStaState, isEnabledStaOffModeState());
    }

    public void testRequestSwitchWifiAdaptersApAllMasks() throws RemoteException {
        mCms.turnOnWireless(mCb);
        verify(mCb, timeout(50)).onFinish(BT_ADAPTER_ENABLED);

        assertTrue(isEnabledApOffModeState());
        boolean lastBtState = isEnabledBtOffModeState();
        boolean lastStaState = isEnabledStaOffModeState();

        mCms.createDevice().setCapability(DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY);
        mCms.requestSwitchWifiAdapters(new WifiModeInfo(FLAG_WIFI_AP, FLAG_WIFI_AP,
                FLAG_WIFI_AP, FLAG_WIFI_AP), mWifiModeCallback);

        verify(mWifiModeCallback, timeout(50)).onApStateChanged(WIFI_AP_ENABLED);

        assertTrue(isEnabledApOffModeState());
        assertEquals(lastBtState, isEnabledBtOffModeState());
        assertEquals(lastStaState, isEnabledStaOffModeState());
    }

    public void testRequestSwitchWifiAdaptersApNullAdapterState() throws RemoteException {
        mCms.turnOnWireless(mCb);
        verify(mCb, timeout(50)).onFinish(BT_ADAPTER_ENABLED);

        assertTrue(isEnabledApOffModeState());
        boolean lastBtState = isEnabledBtOffModeState();
        boolean lastStaState = isEnabledStaOffModeState();

        clearInvocations(mWifiModeCallback);
        mCms.createDevice().setCapability(DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY);
        mCms.requestSwitchWifiAdapters(new WifiModeInfo(FLAG_WIFI_AP, FLAG_WIFI_AP,
                FLAG_WIFI_AP, 0), mWifiModeCallback);

        verify(mWifiModeCallback, timeout(50)).onApStateChanged(WIFI_AP_DISABLED);

        assertFalse(isEnabledApOffModeState());
        assertEquals(lastBtState, isEnabledBtOffModeState());
        assertEquals(lastStaState, isEnabledStaOffModeState());
    }

    public void testRequestSwitchWifiAdaptersApNoAdapterMask() throws RemoteException {
        mCms.turnOnWireless(mCb);
        verify(mCb, timeout(50)).onFinish(BT_ADAPTER_ENABLED);

        boolean lastApState = isEnabledApOffModeState();
        boolean lastBtState = isEnabledBtOffModeState();
        boolean lastStaState = isEnabledStaOffModeState();

        clearInvocations(mWifiModeCallback);
        mCms.createDevice().setCapability(DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY);
        mCms.requestSwitchWifiAdapters(
                new WifiModeInfo(FLAG_WIFI_AP, FLAG_WIFI_AP, 0, FLAG_WIFI_AP),
                mWifiModeCallback);

        verify(mWifiModeCallback, timeout(50).times(0)).onApStateChanged(anyInt());

        assertEquals(lastApState, isEnabledApOffModeState());
        assertEquals(lastBtState, isEnabledBtOffModeState());
        assertEquals(lastStaState, isEnabledStaOffModeState());
    }

    public void testRequestSwitchWifiAdaptersStaAllMasks() throws RemoteException {
        mCms.turnOnWireless(mCb);
        verify(mCb, timeout(50)).onFinish(BT_ADAPTER_ENABLED);

        assertFalse(isEnabledStaOffModeState());
        boolean lastBtState = isEnabledBtOffModeState();
        boolean lastApState = isEnabledApOffModeState();

        mCms.requestSwitchWifiAdapters(new WifiModeInfo(FLAG_WIFI_STA, FLAG_WIFI_STA,
                FLAG_WIFI_STA, FLAG_WIFI_STA), mWifiModeCallback);
        verify(mWifiModeCallback, timeout(50)).onStaStateChanged(SWITCH_STATE_ENABLED);

        assertTrue(isEnabledStaOffModeState());
        assertEquals(lastBtState, isEnabledBtOffModeState());
        assertEquals(lastApState, isEnabledApOffModeState());
    }

    public void testRequestSwitchWifiAdaptersStaNullAdapterState() throws RemoteException {
        mCms.turnOnWireless(mCb);
        verify(mCb, timeout(100)).onFinish(BT_ADAPTER_ENABLED);

        mCms.requestSwitchWifiAdapters(new WifiModeInfo(FLAG_WIFI_STA, FLAG_WIFI_STA,
                FLAG_WIFI_STA, FLAG_WIFI_STA), mWifiModeCallback);

        verify(mWifiModeCallback, timeout(100)).onStaStateChanged(SWITCH_STATE_ENABLED);

        assertTrue(isEnabledStaOffModeState());
        boolean lastBtState = isEnabledBtOffModeState();
        boolean lastApState = isEnabledApOffModeState();

        clearInvocations(mWifiModeCallback);
        mCms.requestSwitchWifiAdapters(new WifiModeInfo(FLAG_WIFI_STA, FLAG_WIFI_STA,
                FLAG_WIFI_STA, 0), mWifiModeCallback);

        verify(mWifiModeCallback, timeout(50)).onStaStateChanged(SWITCH_STATE_DISABLED);

        assertFalse(isEnabledStaOffModeState());
        assertEquals(lastBtState, isEnabledBtOffModeState());
        assertEquals(lastApState, isEnabledApOffModeState());
    }

    public void testRequestSwitchWifiAdaptersStaNoAdapterMask() throws RemoteException {
        mCms.turnOnWireless(mCb);
        verify(mCb, timeout(50)).onFinish(BT_ADAPTER_ENABLED);

        mCms.requestSwitchWifiAdapters(new WifiModeInfo(FLAG_WIFI_STA, FLAG_WIFI_STA,
                FLAG_WIFI_STA, FLAG_WIFI_STA), mWifiModeCallback);

        verify(mWifiModeCallback, timeout(50)).onStaStateChanged(SWITCH_STATE_ENABLED);

        boolean lastStaState = isEnabledStaOffModeState();
        boolean lastBtState = isEnabledBtOffModeState();
        boolean lastApState = isEnabledApOffModeState();

        clearInvocations(mWifiModeCallback);
        mCms.requestSwitchWifiAdapters(new WifiModeInfo(FLAG_WIFI_STA,
                FLAG_WIFI_STA, 0, FLAG_WIFI_STA), mWifiModeCallback);
        verify(mWifiModeCallback, timeout(50).times(0))
                .onStaStateChanged(SWITCH_STATE_ENABLED);

        assertEquals(lastStaState, isEnabledStaOffModeState());
        assertEquals(lastBtState, isEnabledBtOffModeState());
        assertEquals(lastApState, isEnabledApOffModeState());
    }

    public void testSwitchWifiModeApTrue() {
        assertFalse(isEnabledApOffModeState());
        mCms.createDevice().setCapability(DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY);
        boolean result = mCms.switchWifiMode(MODE_WIFI_AP.getMask(), true);
        assertTrue(result);
        assertTrue(isEnabledApOffModeState());
    }

    public void testSwitchWifiModeApFalse() throws RemoteException {
        mCms.turnOnWireless(mCb);
        verify(mCb, timeout(50)).onFinish(BT_ADAPTER_ENABLED);
        assertTrue(isEnabledApOffModeState());

        mCms.createDevice().setCapability(DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY);
        boolean result = mCms.switchWifiMode(MODE_WIFI_AP.getMask(), false);

        assertTrue(result);
        assertFalse(isEnabledApOffModeState());
    }

    public void testSwitchWifiModeStaTrue() {
        assertFalse(isEnabledStaOffModeState());
        boolean result = mCms.switchWifiMode(MODE_WIFI_STA.getMask(), true);
        assertTrue(result);
        assertTrue(isEnabledStaOffModeState());
    }

    public void testSwitchWifiModeStaFalse() {
        assertFalse(isEnabledStaOffModeState());
        boolean result = mCms.switchWifiMode(MODE_WIFI_STA.getMask(), true);
        assertTrue(result);
        assertTrue(isEnabledStaOffModeState());

        result = mCms.switchWifiMode(MODE_WIFI_STA.getMask(), false);
        assertTrue(result);
        assertFalse(isEnabledApOffModeState());
    }

    public void testSetupWifiAp2HGZ() {
        assertFalse(isEnabledApOffModeState());
        boolean lastBtState = isEnabledBtOffModeState();
        boolean lastStaState = isEnabledStaOffModeState();
        mCms.setupWifiAp(WIFI_2HGZ_BAND);

        assertTrue(isEnabledApOffModeState());
        assertEquals(lastBtState, isEnabledBtOffModeState());
        assertEquals(lastStaState, isEnabledStaOffModeState());
    }

    public void testSetupWifiAp5HGZ() {
        assertFalse(isEnabledApOffModeState());
        boolean lastBtState = isEnabledBtOffModeState();
        boolean lastStaState = isEnabledStaOffModeState();
        mCms.setupWifiAp(WIFI_5HGZ_BAND);

        assertTrue(isEnabledApOffModeState());
        assertEquals(lastBtState, isEnabledBtOffModeState());
        assertEquals(lastStaState, isEnabledStaOffModeState());
    }

    public void testSetupWifiApWithMode2HGZ() {
        assertFalse(isEnabledApOffModeState());
        boolean lastBtState = isEnabledBtOffModeState();
        boolean lastStaState = isEnabledStaOffModeState();
        mCms.setupWifiApWithMode(WIFI_2HGZ_BAND, CAP_WIFI_CARPLAY);

        assertTrue(isEnabledApOffModeState());
        assertEquals(lastBtState, isEnabledBtOffModeState());
        assertEquals(lastStaState, isEnabledStaOffModeState());
    }

    public void testSetupWifiApWithMode5HGZ() {
        assertFalse(isEnabledApOffModeState());
        boolean lastBtState = isEnabledBtOffModeState();
        boolean lastStaState = isEnabledStaOffModeState();
        mCms.setupWifiApWithMode(WIFI_5HGZ_BAND, CAP_WIFI_CARPLAY);

        assertTrue(isEnabledApOffModeState());
        assertEquals(lastBtState, isEnabledBtOffModeState());
        assertEquals(lastStaState, isEnabledStaOffModeState());
    }

    private boolean isEnabledBtOffModeState() {
        return getCmsContext().getSharedPreferences()
                .getString(".cms.off_mode.bt.state", "").equals(OFF_MODE_STATE_VALUE_ENABLED);
    }

    private boolean isEnabledApOffModeState() {
        return getCmsContext().getSharedPreferences()
                .getString(".cms.off_mode.ap.state", "").equals(OFF_MODE_STATE_VALUE_ENABLED);
    }

    private boolean isEnabledStaOffModeState() {
        return getCmsContext().getSharedPreferences()
                .getString(".cms.off_mode.sta.state", "").equals(OFF_MODE_STATE_VALUE_ENABLED);
    }
}
