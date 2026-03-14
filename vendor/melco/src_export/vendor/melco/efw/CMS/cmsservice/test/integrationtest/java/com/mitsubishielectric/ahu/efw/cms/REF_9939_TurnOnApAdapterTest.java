/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static android.net.wifi.WifiManager.WIFI_AP_STATE_DISABLED;
import static android.net.wifi.WifiManager.WIFI_AP_STATE_ENABLED;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_START_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_START_MODE_WIFI_STA_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.REJECT_AP_ON_DUE_TO_NO_WIRELESS_CAPABILITY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.REJECT_AP_ON_DURING_WIRED_PROJECTION;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.STATUS_ONHOLD_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_ENABLED;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContextIntegration;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestOffModeCallback;
import com.mitsubishielectric.ahu.efw.cms.representation.melco.VpsManagerRepr;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;

public class REF_9939_TurnOnApAdapterTest extends BaseOnAppStartIntegrationTest {

    private IConnectionManagementServiceCallback mCallback;
    private IConnectionManagementService mCms;
    private DeviceInformation mDevice;

    @Override
    protected void setUp() {
        super.setUp();
        CmsContextIntegration cmsContext = getCmsContext();

        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        doAnswer(i -> mock(IBinder.class)).when(bundle).getBinder(Const.ESM_SERVICE);
        doAnswer(i -> bundle).when(intent).getExtras();

        cmsContext.onStartCommand(intent, 0, 0);

        mCms = getCmsContext().getLocalService(IConnectionManagementService.class);
        mCallback = mock(IConnectionManagementServiceCallback.class);

        mDevice = getCmsBinder().createDevice();
        mDevice.setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
    }

    public void testApConfigEnabledAndStartSuccess() throws RemoteException {
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE);

        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE);

        mCms.turnOnWireless(mCallback);
        verify(mCallback, timeout(1000)).onFinish(WIFI_AP_ENABLED);
    }

    public void testApConfigEnabledWiredCpDeviceExists() throws RemoteException {
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE);

        getCmsBinder().createDevice().setCapabilityState(CAP_CARPLAY, ACTIVE);
        mCms.turnOnWireless(mCallback);
        verify(mCallback, timeout(1000)).onFinish(REJECT_AP_ON_DURING_WIRED_PROJECTION);
    }

    public void testApConfigEnabledNoWirelessDevice() throws RemoteException {
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE);

        mCms.removeDevice(mDevice.getId());
        mCms.turnOnWireless(mCallback);
        verify(mCallback, timeout(1000)).onFinish(REJECT_AP_ON_DUE_TO_NO_WIRELESS_CAPABILITY);
    }

    public void testApConfigDisabled() throws RemoteException {
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + DISABLED_VALUE);

        mCms.removeDevice(mDevice.getId());
        mCms.turnOnWireless(mCallback);
        verify(mCallback, timeout(1000)).onFinish(WIFI_AP_DISABLED);
    }

    public void testApConfigEnabledAndStartFailed() throws RemoteException {
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE);

        getWifiManagerRepr().setApSequenceFail(true);

        mCms.turnOnWireless(mCallback);
        verify(mCallback, never()).onFinish(WIFI_AP_ENABLED);
        verify(mCallback, timeout(1000)).onFinish(WIFI_AP_ACTION_ERROR);
    }

    public void testApConfigEnabledOnAppStart() {
        VpsManagerRepr vps = getVpsManager();

        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_START_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE);

        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_START_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE);

        IVehiclePowerServiceListener listener = vps.getRegisteredService(Const.CMS_SERVICE);
        try {
            listener.onAppStart();
        } catch (RemoteException e) {
            fail("Unexpected RemoteException");
        }

        assertEquals(WIFI_AP_STATE_ENABLED, getWifiManagerRepr().getWifiApState());
    }

    public void testApConfigDisabledOnAppStart() {
        VpsManagerRepr vps = getVpsManager();

        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_START_MODE_WIFI_AP_KEY, DENIED_VALUE + "," + DISABLED_VALUE);

        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_START_MODE_WIFI_AP_KEY, DENIED_VALUE + "," + DISABLED_VALUE);

        IVehiclePowerServiceListener listener = vps.getRegisteredService(Const.CMS_SERVICE);
        try {
            listener.onAppStart();
        } catch (RemoteException e) {
            fail("Unexpected RemoteException");
        }

        assertEquals(WIFI_AP_STATE_DISABLED, getWifiManagerRepr().getWifiApState());
    }

    public void testApConfigEnabledAndStartInOffMode() throws RemoteException {
        mCms.forceWirelessDisable(new TestOffModeCallback());

        mCms.turnOnWireless(mCallback);
        verify(mCallback, timeout(10)).onFinish(STATUS_ONHOLD_DUE_TO_OFF_MODE);
        assertEquals("false",
                getCmsContext().getSystemProperty("persist.vendor.ap_allowed"));
    }

    public void testApRestoreWhenOffModeDisabled() throws RemoteException {
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE);

        TestOffModeCallback offModeCallback = new TestOffModeCallback();
        mCms.forceWirelessDisable(offModeCallback);
        mCms.turnOnWireless(mCallback);
        mCms.forceWirelessEnable(offModeCallback);

        OffModeResult offModeResult = offModeCallback.getResult();
        assertNotNull(offModeResult);
        assertEquals(ADAPTER_STATE_ENABLED, offModeResult.getAdapterState(ADAPTER_ID_WIFI_AP));
    }

    public void testApEnabledWhenOffModeDisabled() throws RemoteException {
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE);

        TestOffModeCallback offModeCallback = new TestOffModeCallback();
        mCms.forceWirelessDisable(offModeCallback);
        mCms.forceWirelessEnable(offModeCallback);
        mCms.turnOnWireless(mCallback);

        verify(mCallback, timeout(1000)).onFinish(WIFI_AP_ENABLED);
    }

}
