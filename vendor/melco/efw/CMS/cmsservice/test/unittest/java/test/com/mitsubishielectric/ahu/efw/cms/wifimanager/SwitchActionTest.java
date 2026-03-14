package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.FAILURE_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.SUCCESS_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_2HGZ_BAND;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_STA;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.usb.UsbManager;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.RemoteException;
import android.util.Base64;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode;

import junit.framework.TestCase;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;

public class SwitchActionTest extends TestCase {

    private WifiManager mWifiManager;
    private ICmsContext mContext;
    private ICmsContext.ICmsProperties mProps;
    private HashMap<String, String> mPrefsStorage;
    private IConnectionManagementService mCms;
    private IWifiManager mLocalWifiManager;

    // ==== ENABLE STA ==== //

    public void testEnableStaActionIfStaEnabled() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_STA, true);

        doAnswer(i -> WifiManager.WIFI_STATE_ENABLED).when(mWifiManager).getWifiState();
        assertTrue(action.doSwitch(mWifiManager));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_ADAPTER_ENABLED, cb.getResult());
    }

    public void testEnableStaActionIfSetEnabledReturnsFalse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_STA, true);

        doAnswer(i -> false).when(mWifiManager).setWifiEnabled(anyBoolean());
        doAnswer(i -> WifiManager.WIFI_STATE_DISABLED).when(mWifiManager).getWifiState();

        assertTrue(action.doSwitch(mWifiManager));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_ACTION_ERROR, cb.getResult());
    }

    public void testEnableStaActionIfSetEnabledWithEnabledResponse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_STA, true);

        doAnswer(i -> true).when(mWifiManager).setWifiEnabled(anyBoolean());
        doAnswer(i -> WifiManager.WIFI_STATE_DISABLED).when(mWifiManager).getWifiState();
        assertFalse(action.doSwitch(mWifiManager));

        Intent wifiIntent = new Intent(WifiManager.WIFI_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_ENABLED);
        assertTrue(action.onSwitchResponse(wifiIntent));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_ADAPTER_ENABLED, cb.getResult());
    }

    public void testEnableStaActionIfSetEnabledWithUnknownResponse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_STA, true);

        doAnswer(i -> true).when(mWifiManager).setWifiEnabled(anyBoolean());
        doAnswer(i -> WifiManager.WIFI_STATE_DISABLING).when(mWifiManager).getWifiState();
        assertFalse(action.doSwitch(mWifiManager));

        Intent wifiIntent = new Intent(WifiManager.WIFI_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_UNKNOWN);
        assertTrue(action.onSwitchResponse(wifiIntent));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_ACTION_ERROR, cb.getResult());
    }

    public void testEnableStaActionIfSetEnabledWithDisablingResponse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_STA, true);

        doAnswer(i -> true).when(mWifiManager).setWifiEnabled(anyBoolean());
        doAnswer(i -> WifiManager.WIFI_STATE_DISABLED).when(mWifiManager).getWifiState();
        assertFalse(action.doSwitch(mWifiManager));

        Intent wifiIntent = new Intent(WifiManager.WIFI_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_DISABLING);
        assertFalse(action.onSwitchResponse(wifiIntent));
        assertEquals(0, cb.getResult());
    }

    public void testEnabledStaActionWithUnexpectedResponse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_STA, true);

        Intent wifiIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        assertFalse(action.onSwitchResponse(wifiIntent));
        assertEquals(0, cb.getResult());
    }


    // ==== ENABLE STA ==== //
    public void testDisabledStaActionIfStaDisabled() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_STA, false);

        doAnswer(i -> WifiManager.WIFI_STATE_DISABLED).when(mWifiManager).getWifiState();
        assertTrue(action.doSwitch(mWifiManager));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_ADAPTER_DISABLED, cb.getResult());
    }

    public void testDisabledStaActionIfSetEnabledReturnsFalse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_STA, false);

        doAnswer(i -> false).when(mWifiManager).setWifiEnabled(anyBoolean());
        doAnswer(i -> WifiManager.WIFI_STATE_ENABLED).when(mWifiManager).getWifiState();

        assertTrue(action.doSwitch(mWifiManager));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_ACTION_ERROR, cb.getResult());
    }

    public void testDisabledStaAction_SetEnabled_DisabledIntent() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_STA, false);

        doAnswer(i -> true).when(mWifiManager).setWifiEnabled(anyBoolean());
        doAnswer(i -> WifiManager.WIFI_STATE_ENABLED).when(mWifiManager).getWifiState();
        assertFalse(action.doSwitch(mWifiManager));

        Intent wifiIntent = new Intent(WifiManager.WIFI_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_DISABLED);
        assertTrue(action.onSwitchResponse(wifiIntent));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_ADAPTER_DISABLED, cb.getResult());
    }

    public void testDisableStaAction_SetEnabled_UnknownIntent() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_STA, false);

        doAnswer(i -> true).when(mWifiManager).setWifiEnabled(anyBoolean());
        doAnswer(i -> WifiManager.WIFI_STATE_ENABLED).when(mWifiManager).getWifiState();
        assertFalse(action.doSwitch(mWifiManager));

        Intent wifiIntent = new Intent(WifiManager.WIFI_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_UNKNOWN);
        assertTrue(action.onSwitchResponse(wifiIntent));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_ACTION_ERROR, cb.getResult());
    }

    public void testDisableStaAction_SetEnabled_DisablingIntent() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_STA, false);

        doAnswer(i -> true).when(mWifiManager).setWifiEnabled(anyBoolean());
        doAnswer(i -> WifiManager.WIFI_STATE_ENABLED).when(mWifiManager).getWifiState();
        assertFalse(action.doSwitch(mWifiManager));

        Intent wifiIntent = new Intent(WifiManager.WIFI_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_DISABLING);
        assertFalse(action.onSwitchResponse(wifiIntent));
        assertEquals(0, cb.getResult());

        wifiIntent = new Intent(WifiManager.WIFI_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_DISABLED);
        assertTrue(action.onSwitchResponse(wifiIntent));
        assertEquals(0, cb.getResult());
    }

    public void testDisableStaAction_UnexpectedIntent() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_STA, false);

        Intent wifiIntent = new Intent(UsbManager.ACTION_USB_ACCESSORY_ATTACHED);
        assertFalse(action.onSwitchResponse(wifiIntent));
        assertEquals(0, cb.getResult());
    }

    public void testEnableApAction() throws IOException {
        WifiManager manager = mock(WifiManager.class);
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, false);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(baos);
        out.writeUTF("AAAA");
        String encoded = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);

        doAnswer(i -> encoded).when(mProps).getProperty(WifiManagerImpl.USE_CUSTOM_AP_CONFIG_KEY);

        action.enable(manager);

        verify(manager, never()).startSoftAp(any(WifiConfiguration.class));
    }

    // ==== ENABLE AP ==== //
    public void testEnableApActionIfApEnabled() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, true);

        doAnswer(i -> LocalHotspotSwitcherState.ENABLED).when(mLocalWifiManager).getState();

        assertTrue(action.doSwitch(mWifiManager));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED, cb.getResult());
    }

    public void testEnableApActionIfStartSoftApReturnsFalse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, true);

        mPrefsStorage.put(WifiManagerImpl.LAST_AP_CAP, "Some cap");
        try {
            doAnswer(i -> FAILURE_STATUS).when(mCms).setupWifiApWithMode(anyInt(), anyString());
        } catch (RemoteException e) {
            fail("Exception is not expected");
        }
        doAnswer(i -> WifiManager.WIFI_AP_STATE_DISABLED).when(mWifiManager).getWifiApState();

        assertTrue(action.doSwitch(mWifiManager));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_AP_ACTION_ERROR, cb.getResult());
    }

    public void testEnableApActionIfStartSoftThrowsException() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, true);

        mPrefsStorage.put(WifiManagerImpl.LAST_AP_CAP, "Some cap");
        try {
            doThrow(new RemoteException()).when(mCms).setupWifiApWithMode(anyInt(), anyString());
        } catch (RemoteException e) {
            fail("Exception is not expected");
        }
        doAnswer(i -> WifiManager.WIFI_AP_STATE_DISABLED).when(mWifiManager).getWifiApState();

        assertTrue(action.doSwitch(mWifiManager));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_AP_ACTION_ERROR, cb.getResult());
    }

    public void testEnableApActionIfStartSoftApWithEnabledResponse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, true);

        try {
            doAnswer(i -> {
                int result = FAILURE_STATUS;
                if ( (int)i.getArgument(0) == WIFI_2HGZ_BAND) {
                    result = SUCCESS_STATUS;
                }
                return result;
            }).when(mCms).setupWifiApWithMode(anyInt(), anyString());
        } catch (RemoteException e) {
            fail("Exception is not expected");
        }
        doAnswer(i -> WifiManager.WIFI_AP_STATE_DISABLED).when(mWifiManager).getWifiApState();
        assertFalse(action.doSwitch(mWifiManager));

        Intent wifiIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_ENABLED);
        assertTrue(action.onSwitchResponse(wifiIntent));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED, cb.getResult());
    }

    public void testEnableApActionIfStartSoftApWithUnknownResponse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, true);

        doAnswer(i -> true).when(mWifiManager).startSoftAp(any());
        doAnswer(i -> WifiManager.WIFI_AP_STATE_DISABLING).when(mWifiManager).getWifiApState();
        assertFalse(action.doSwitch(mWifiManager));

        Intent wifiIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_FAILED);
        assertTrue(action.onSwitchResponse(wifiIntent));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_AP_ACTION_ERROR, cb.getResult());
    }

    public void testEnableApActionIfStartSoftApWithEnablingResponse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, true);

//        doAnswer(i -> true).when(mWifiManager).startSoftAp(any());
        try {
            doAnswer(i -> SUCCESS_STATUS).when(mCms).setupWifiApWithMode(anyInt(), anyString());
        } catch (RemoteException e) {
            fail("Exception is not expected");
        }
        doAnswer(i -> WifiManager.WIFI_AP_STATE_ENABLING).when(mWifiManager).getWifiApState();
        assertFalse(action.doSwitch(mWifiManager));

        Intent wifiIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_DISABLING);
        assertFalse(action.onSwitchResponse(wifiIntent));
        assertEquals(0, cb.getResult());
    }

    public void testEnabledApActionWithUnexpectedResponse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, true);

        Intent wifiIntent = new Intent(WifiManager.WIFI_STATE_CHANGED_ACTION);
        assertFalse(action.onSwitchResponse(wifiIntent));
        assertEquals(0, cb.getResult());
    }

    public void testDisableApActionIfStopSoftApWithFailedResponse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, true);

        doAnswer(i -> true).when(mWifiManager).startSoftAp(any());
        doAnswer(i -> WifiManager.WIFI_AP_STATE_DISABLED).when(mWifiManager).getWifiApState();
        assertFalse(action.doSwitch(mWifiManager));

        Intent wifiIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_FAILED);
        assertTrue(action.onSwitchResponse(wifiIntent));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_AP_ACTION_ERROR, cb.getResult());
    }

    public void testDisableApActionIfStopSoftApWithDisablingResponse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, true);

        doAnswer(i -> true).when(mWifiManager).startSoftAp(any());
        doAnswer(i -> WifiManager.WIFI_STATE_ENABLING).when(mWifiManager).getWifiApState();
        assertFalse(action.doSwitch(mWifiManager));

        Intent wifiIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_ENABLING);
        assertFalse(action.onSwitchResponse(wifiIntent));
        assertEquals(0, cb.getResult());
    }


    // ==== ENABLE AP ==== //
    public void testDisableApActionIfApDisable() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, false);

        doAnswer(i -> LocalHotspotSwitcherState.DISABLED).when(mLocalWifiManager).getState();
        assertTrue(action.doSwitch(mWifiManager));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_AP_DISABLED, cb.getResult());
    }

    public void testDisableApActionIfStartSoftApReturnsFalse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, false);

        doAnswer(i -> false).when(mWifiManager).stopSoftAp();
        doAnswer(i -> WifiManager.WIFI_AP_STATE_ENABLED).when(mWifiManager).getWifiApState();

        assertTrue(action.doSwitch(mWifiManager));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_AP_ACTION_ERROR, cb.getResult());
    }

    public void testDisableApActionIfStopSoftApWithDisableResponse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, false);

        doAnswer(i -> LocalHotspotSwitcherState.ENABLED).when(mLocalWifiManager).getState();
        doAnswer(i -> true).when(mLocalWifiManager).stopWirelessLocalHotspot();
        assertFalse(action.doSwitch(mWifiManager));

        Intent disablingIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        disablingIntent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE,
                WifiManager.WIFI_AP_STATE_DISABLING);
        assertFalse(action.onSwitchResponse(disablingIntent));
        assertEquals(0, cb.getResult());

        Intent disabledIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        disabledIntent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE,
                WifiManager.WIFI_AP_STATE_DISABLED);
        assertTrue(action.onSwitchResponse(disabledIntent));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_AP_DISABLED, cb.getResult());
    }

    public void testDisableApActionIfStopSoftApWithFailResponse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, false);

        doAnswer(i -> LocalHotspotSwitcherState.DISABLING).when(mLocalWifiManager).getState();
        doAnswer(i -> true).when(mLocalWifiManager).stopWirelessLocalHotspot();
        assertFalse(action.doSwitch(mWifiManager));

        Intent wifiIntent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        wifiIntent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_FAILED);
        assertTrue(action.onSwitchResponse(wifiIntent));
        assertEquals(Constants.WirelessSwitcherEvent.WIFI_AP_ACTION_ERROR, cb.getResult());
    }

    public void testDisableApActionWithUnexpectedResponse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, false);

        Intent wifiIntent = new Intent(BluetoothAdapter.ACTION_STATE_CHANGED);
        assertFalse(action.onSwitchResponse(wifiIntent));
        assertEquals(0, cb.getResult());
    }

    public void testDisablingActionWithUnexpectedResponse() {
        CmsCallback cb = new CmsCallback();
        SwitchAction action = getAction(cb, MODE_WIFI_AP, true);

        Intent wifiIntent = new Intent(WifiManager.WIFI_STATE_CHANGED_ACTION);
        assertFalse(action.onSwitchResponse(wifiIntent));
        assertEquals(0, cb.getResult());
    }

    public void testSwitchActionWithDeadCallback() {
        CmsCallback cb = new CmsCallback() {
            @Override
            public void onFinish(int i) throws RemoteException {
                throw new RemoteException("Unexpected");

            }
        };

        SwitchAction action = getAction(cb, MODE_WIFI_AP, true);
        doAnswer(i -> WifiManager.WIFI_AP_STATE_ENABLED).when(mWifiManager).getWifiApState();

        try {
            action.doSwitch(mWifiManager);
        } catch (Throwable t) {
            fail("Any exception is not expected");
        }
    }

    public void testSwitchActionWithNullCallback() {
        SwitchAction action = getAction(null, MODE_WIFI_STA, true);
        doAnswer(i -> WifiManager.WIFI_STATE_ENABLED).when(mWifiManager).getWifiApState();
        try {
            action.doSwitch(mWifiManager);
        } catch (Throwable t) {
            fail("Any exception is not expected");
        }
    }

    public void testCreateUnknownAction() {
        assertNull(getAction(null, null, true));
    }

    private SwitchAction getAction(CmsCallback cb, WirelessMode modeWifiSta, boolean enable) {
        return SwitchAction.create(mContext, modeWifiSta, enable, cb);
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mPrefsStorage = new HashMap<>();
        SharedPreferences prefs = mock(SharedPreferences.class);
        doAnswer(i -> {
            String result = mPrefsStorage.get(i.getArgument(0));
            if (result == null) {
                result = i.getArgument(1);
            }
            return result;
        }).when(prefs).getString(anyString(), anyString());

        mContext = mock(ICmsContext.class);
        mWifiManager = mock(WifiManager.class);
        mLocalWifiManager = mock(IWifiManager.class);
        doAnswer(i -> mLocalWifiManager).when(mContext).getLocalService(IWifiManager.class);
        doAnswer(i -> prefs).when(mContext).getSharedPreferences();

        mCms = mock(IConnectionManagementService.class);
        doAnswer(i -> mCms).when(mContext).getLocalService(eq(IConnectionManagementService.class));

        mProps = mock(ICmsContext.ICmsProperties.class);
        doAnswer(i -> mProps).when(mContext).getProperties();
    }
}
