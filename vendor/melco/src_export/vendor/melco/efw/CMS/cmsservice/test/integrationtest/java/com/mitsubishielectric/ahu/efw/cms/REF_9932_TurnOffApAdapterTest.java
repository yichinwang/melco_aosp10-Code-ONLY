/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static android.net.wifi.WifiManager.WIFI_AP_STATE_DISABLED;
import static android.net.wifi.WifiManager.WIFI_AP_STATE_ENABLED;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.IGNORE_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_START_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_STOP_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_STOP_MODE_WIFI_STA_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.STATUS_ONHOLD_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_DISABLED;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContextIntegration;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestOffModeCallback;
import com.mitsubishielectric.ahu.efw.cms.representation.melco.VpsManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;

public class REF_9932_TurnOffApAdapterTest extends BaseIntegrationTest {

    private IConnectionManagementService mCms;

    @Override
    protected void setUp() {
        super.setUp();
        CmsContextIntegration cmsContext = getCmsContext();

        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        doAnswer(i -> mock(IBinder.class)).when(bundle).getBinder(Const.ESM_SERVICE);
        doAnswer(i -> bundle).when(intent).getExtras();

        cmsContext.onStartCommand(intent, 0, 0);
        mCms = cmsContext.getLocalService(IConnectionManagementService.class);
    }

    public void testApConfigEnabledAndNoStop() throws RemoteException {
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);

        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);

        IConnectionManagementServiceCallback callback =
                mock(IConnectionManagementServiceCallback.class);

        mCms.turnOffWireless(callback);

        verify(callback, timeout(1000)).onFinish(WIFI_AP_DISABLED);
    }

    public void testApConfigDisabledAndStopFailed() throws RemoteException {
        getCmsContext().getLocalService(IDeviceInfoManager.class).
                createDevice().setCapability(DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY);
        getCmsContext().setWirelessConfig(
                WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY,
                DISABLED_VALUE);

        IConnectionManagementServiceCallback callback =
                mock(IConnectionManagementServiceCallback.class);

        mCms.turnOnWireless(callback);

        verify(callback, never()).onFinish(WIFI_AP_DISABLED);
    }

    public void testApConfigEnabledOnAppStop() {
        VpsManagerRepr vps = getVpsManager();

        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_STOP_MODE_WIFI_AP_KEY,
                ENABLED_VALUE);

        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_STOP_MODE_WIFI_STA_KEY,
                DISABLED_VALUE);

        getWifiManagerRepr().setWifiApState(WIFI_AP_STATE_ENABLED);

        IVehiclePowerServiceListener listener = vps.getRegisteredService(Const.CMS_SERVICE);
        try {
            listener.onAppStop();
        } catch (RemoteException e) {
            fail("Unexpected RemoteException");
        }

        assertEquals(WIFI_AP_STATE_ENABLED, getWifiManagerRepr().getWifiApState());
    }

    public void testApConfigDisabledOnAppStop() {
        VpsManagerRepr vps = getVpsManager();

        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_START_MODE_WIFI_AP_KEY,
                DISABLED_VALUE);

        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_START_MODE_WIFI_AP_KEY,
                DISABLED_VALUE);

        IVehiclePowerServiceListener listener = vps.getRegisteredService(Const.CMS_SERVICE);
        try {
            listener.onAppStart();
        } catch (RemoteException e) {
            fail("Unexpected RemoteException");
        }

        assertEquals(WIFI_AP_STATE_DISABLED, getWifiManagerRepr().getWifiApState());
    }

    public void testApTurnOffWhenOffModeEnabled() throws RemoteException {
        IConnectionManagementServiceCallback callback =
                mock(IConnectionManagementServiceCallback.class);

        mCms.forceWirelessDisable(new TestOffModeCallback());
        mCms.turnOffWireless(callback);

        verify(callback, timeout(10)).onFinish(STATUS_ONHOLD_DUE_TO_OFF_MODE);
    }
}
