/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_PREF;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.PERSIST_VENDOR_AP_ALLOWED;
import static com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo.FLAG_WIFI_AP;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.SystemPropertyListener;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;

import java.util.Random;

public class REF_16111_SwitchWifiAdaptersPermissionTest extends BaseOnAppStartIntegrationTest {

    private final SystemPropertyListener mListener = mock(SystemPropertyListener.class);

    @Override
    protected void setUp() {
        super.setUp();
        getCmsContext().subscribeSystemProperties(mListener);
    }

    @Override
    protected void tearDown() throws Exception {
        getCmsContext().unsubscribeSystemProperties(mListener);
        super.tearDown();
    }

    public void testSwitchApAdapterOffModeDisabled() throws RemoteException {
        setOffModeState(OFF_MODE_STATE_VALUE_DISABLED);
        performSwitchWifiAdapters();

        verify(mListener, timeout(50).times(1))
                .onChanged(PERSIST_VENDOR_AP_ALLOWED, "true", null);
        assertEquals("true", getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
    }

    public void testSwitchApAdapterOffModeDisabledWithSetProperty() throws RemoteException {
        String randomProperty = Boolean.toString(new Random().nextBoolean());
        getCmsContext().setSystemProperty(PERSIST_VENDOR_AP_ALLOWED, randomProperty);
        String defaultApProperty = getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);
        assertEquals(randomProperty, defaultApProperty);

        setOffModeState(OFF_MODE_STATE_VALUE_DISABLED);
        performSwitchWifiAdapters();

        verify(mListener, timeout(100).atLeast(1))
                .onChanged(anyString(), anyString(), any());
        assertEquals("true", getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
    }

    public void testSwitchApAdapterOffModeEnabled() throws RemoteException {
        String defaultApProperty = getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);

        setOffModeState(OFF_MODE_STATE_VALUE_ENABLED);
        performSwitchWifiAdapters();

        verify(mListener, timeout(50).times(0))
                .onChanged(PERSIST_VENDOR_AP_ALLOWED, defaultApProperty, null);
        assertEquals(defaultApProperty,
                getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
    }

    public void testSwitchApAdapterOffModeEnabledWithSetProperty() throws RemoteException {
        String randomProperty = Boolean.toString(new Random().nextBoolean());
        getCmsContext().setSystemProperty(PERSIST_VENDOR_AP_ALLOWED, randomProperty);
        String defaultApProperty = getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);
        assertEquals(randomProperty, defaultApProperty);

        setOffModeState(OFF_MODE_STATE_VALUE_ENABLED);
        performSwitchWifiAdapters();

        verify(mListener, timeout(50).times(0))
                .onChanged(PERSIST_VENDOR_AP_ALLOWED, defaultApProperty, defaultApProperty);
        assertEquals(defaultApProperty,
                getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
    }

    private void setOffModeState(String offModeStatus) {
        getCmsContext().getSharedPreferences().edit().putString(OFF_MODE_STATE_PREF,
                offModeStatus).apply();
    }

    private void performSwitchWifiAdapters() throws RemoteException {
        getCmsBinder().createDevice()
                .setCapability(DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY);
        WifiModeInfo info =
                new WifiModeInfo(FLAG_WIFI_AP, FLAG_WIFI_AP, FLAG_WIFI_AP, FLAG_WIFI_AP);
        IWifiModeCallback cb = mock(IWifiModeCallback.class);

        getCmsBinder().requestSwitchWifiAdapters(info, cb);

        verify(cb, timeout(100)).onApStateChanged(anyInt());
    }
}
