/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_START_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_START_MODE_WIFI_STA_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_STOP_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import android.content.Context;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Binder;

import com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.LocalHotspotSwitcherState;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerService;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

import java.util.Arrays;

public class VehiclePowerListenerImplTest extends BaseLogCompareTest {

    private VehiclePowerListenerImpl mPowerListener;

    public void testOnAppStart() {
        IWifiManager cmsWifiManager = getContext().getLocalService(IWifiManager.class);
        doAnswer(i -> LocalHotspotSwitcherState.ENABLED).when(cmsWifiManager).getState();
        mPowerListener.onAppStart();
        checkDoNothingWithBt();
        checkWirelessOffWithInvalidConfig();
    }

   public void testAppRestart() {
       IWifiManager cmsWifiManager = getContext().getLocalService(IWifiManager.class);
       doAnswer(i -> LocalHotspotSwitcherState.ENABLED).when(cmsWifiManager).getState();
       mPowerListener.onAppRestart();
       checkDoNothingWithBt();
       checkWirelessOffWithInvalidConfig();
    }

    public void testAppResume() {
        IWifiManager cmsWifiManager = getContext().getLocalService(IWifiManager.class);
        doAnswer(i -> LocalHotspotSwitcherState.ENABLED).when(cmsWifiManager).getState();
        mPowerListener.onAppResume();
        checkDoNothingWithBt();
        checkWirelessOffWithInvalidConfig();
    }

    public void testOnAppStop() {
        IWifiManager cmsWifiManager = getContext().getLocalService(IWifiManager.class);
        doAnswer(i -> LocalHotspotSwitcherState.ENABLED).when(cmsWifiManager).getState();
        doReturn(Arrays.asList(DENIED_VALUE, DISABLED_VALUE)).when(getContext())
                .getWirelessConfig(eq(CMS_WIRELESS_STOP_MODE_WIFI_AP_KEY));

        mPowerListener.onAppStop();

        checkDoNothingWithBt();

//        verify(wifiManager, never()).startLocalOnlyHotspotWithParam(any(), any(), any());
        verify(cmsWifiManager, ONCE).stopWirelessLocalHotspot();
        verify(cmsWifiManager, never()).startWirelessLocalHotspot(new WifiConfiguration());
        verify(cmsWifiManager).onAppStop();
    }

    public void testDropDevicesReadyToRemove() {
        ConnectionManagementServiceImpl service = getService();
        service.createDevice();
        DeviceInformation di = service.createDevice();
        di.setConnected(CONN_USB);
        service.createDevice();

        assertTrue(service.getDevices().contains(di));
        assertTrue(getDeviceInformationManager().getDevices().contains(di));

        service.setSwitchModeFlag(di.getId());
        service.removeDevice(di.getId());

        assertFalse(service.getDevices().contains(di));
        assertTrue(getDeviceInformationManager().getDevices().contains(di));

        mPowerListener.onAppResume();
        assertFalse(service.getDevices().contains(di));
        assertFalse(getDeviceInformationManager().getDevices().contains(di));
    }

    private void checkWirelessOffWithInvalidConfig() {
        IWifiManager cmsWifiManager = getContext().getLocalService(IWifiManager.class);
        WifiManager wifiManager = (WifiManager) getContext().getSystemService(Context.WIFI_SERVICE);

        verify(cmsWifiManager).stopWirelessLocalHotspot();
        verify(cmsWifiManager, never()).startWirelessLocalHotspot(new WifiConfiguration());
        verify(wifiManager, never()).setWifiEnabled(eq(true));
    }

    private void checkDoNothingWithBt() {
        BtManagerImpl btAdapter = getContext().getBtAdapter();
        verify(btAdapter, never()).enable();
        verify(btAdapter, never()).disable();
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();

       IVehiclePowerService mock = mock(IVehiclePowerService.Stub.class);
//       doNothing().when(mock).notifyStartComplete(anyString());
       VehiclePowerServiceManager.setBinder((Binder)mock);
       VehiclePowerServiceManager vpsManager = spy(VehiclePowerServiceManager.getInstance());

       mPowerListener = spy(new VehiclePowerListenerImpl(getContext(), getService(), vpsManager));
//       doAnswer(i -> null).when(vpsManager).stopProcessingComplete();
//       doAnswer(i -> null).when(vpsManager)
//               .notifyStartComplete(ConnectionManagementService.class.getCanonicalName());

        doReturn(Arrays.asList(ALLOWED_VALUE, ENABLED_VALUE)).when(getContext())
                .getWirelessConfig(eq(CMS_WIRELESS_START_MODE_WIFI_STA_KEY));
        doReturn(Arrays.asList(ALLOWED_VALUE, ENABLED_VALUE)).when(getContext())
                .getWirelessConfig(eq(CMS_WIRELESS_START_MODE_WIFI_AP_KEY));
    }
}
