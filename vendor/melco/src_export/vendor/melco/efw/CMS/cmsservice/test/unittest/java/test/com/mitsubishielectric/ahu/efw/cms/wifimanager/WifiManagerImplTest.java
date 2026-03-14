package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static android.net.wifi.WifiManager.WIFI_AP_STATE_DISABLED;
import static android.net.wifi.WifiManager.WIFI_AP_STATE_DISABLING;
import static android.net.wifi.WifiManager.WIFI_AP_STATE_ENABLED;
import static android.net.wifi.WifiManager.WIFI_AP_STATE_ENABLING;
import static android.net.wifi.WifiManager.WIFI_STATE_DISABLED;
import static android.net.wifi.WifiManager.WIFI_STATE_ENABLED;
import static android.provider.Settings.Global.WIFI_COUNTRY_CODE;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.IGNORE_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.PERSIST_VENDOR_AP_ALLOWED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.PERSIST_VENDOR_STA_ALLOWED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.RETRIEVE_WLAN_TIME_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.WLAN_DRIVER_PATH_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.WLAN_DRIVER_TIMEOUT_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.SUCCESS_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_ANDROID_AUTO_2_4_GHZ;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ADAPTER_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ADAPTER_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_NONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_ALL;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_STA;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyByte;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.util.Base64;

import com.mitsubishielectric.ahu.efw.cms.CountryCodeRecord;
import com.mitsubishielectric.ahu.efw.cms.CountryCodeTableProvider;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.btmanager.IBtManager;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.CmsdClientImpl;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContext;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.service.IVehicleInfoProvider;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleLine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TableValidationException;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IActionListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import junit.framework.TestCase;

import org.mockito.Mockito;
import org.mockito.verification.VerificationMode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class WifiManagerImplTest extends TestCase {

    private static final String DISABLED_VALUE = "disabled";

    private static final VerificationMode ONCE = Mockito.times(1);
    private static final VerificationMode TWICE = Mockito.times(2);

    private CmsContext mContext;
    private IWifiManager mWifiManagerComp;
    private IConnectionManagementService mCms;

    public void testSwitchWifiEnabled() {
        mockWifiAndWifiApState(WIFI_STATE_ENABLED, WIFI_AP_STATE_ENABLED);

        WirelessModeInfo info = new WirelessModeInfo();
        info.setEnabled(MODE_WIFI_ALL.getMask());
        info.setPermissions(info.getEnabled());

        assertTrue(mWifiManagerComp.switchWifiMode(info));

        assertEquals("true", mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertEquals("true", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testSwitchWifiDisabled() {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        doAnswer(i -> WifiManager.WIFI_AP_STATE_DISABLED).when(manager).getWifiApState();
        doAnswer(i -> WIFI_STATE_DISABLED).when(manager).getWifiState();

        WirelessModeInfo info = new WirelessModeInfo();
        info.setEnabled(MODE_NONE.getMask());
        info.setPermissions(info.getEnabled());

        assertTrue(mWifiManagerComp.switchWifiMode(info));

        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testApAdaptersPermissionState() {
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        WifiModeInfo enablePermission = new WifiModeInfo(WifiModeInfo.FLAG_WIFI_AP,
                WifiModeInfo.FLAG_WIFI_AP,
                WifiModeInfo.FLAG_WIFI_AP,
                WifiModeInfo.FLAG_WIFI_AP);
        WifiModeInfo disablePermission = new WifiModeInfo(WifiModeInfo.FLAG_WIFI_AP,
                0,
                WifiModeInfo.FLAG_WIFI_AP,
                WifiModeInfo.FLAG_WIFI_AP);
        WifiModeInfo ignoreDisablePermission = new WifiModeInfo(0,
                0,
                WifiModeInfo.FLAG_WIFI_AP,
                WifiModeInfo.FLAG_WIFI_AP);
        WifiModeInfo ignoreEnablePermission = new WifiModeInfo(0,
                WifiModeInfo.FLAG_WIFI_AP,
                0,
                0);
        WifiModeInfo enablePermissionDisableAdapter = new WifiModeInfo(WifiModeInfo.FLAG_WIFI_AP,
                WifiModeInfo.FLAG_WIFI_AP,
                WifiModeInfo.FLAG_WIFI_AP,
                0);

        mWifiManagerComp.requestSwitchWifiAdapters(enablePermission, cb);
        assertEquals(Boolean.TRUE.toString(),
                mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));

        mWifiManagerComp.requestSwitchWifiAdapters(disablePermission, cb);
        assertEquals(Boolean.FALSE.toString(),
                mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));

        mWifiManagerComp.requestSwitchWifiAdapters(ignoreDisablePermission, cb);
        assertEquals(Boolean.FALSE.toString(),
                mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));

        mWifiManagerComp.requestSwitchWifiAdapters(ignoreEnablePermission, cb);
        assertEquals(Boolean.FALSE.toString(),
                mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));

        mWifiManagerComp.requestSwitchWifiAdapters(enablePermissionDisableAdapter, cb);
        assertEquals(Boolean.TRUE.toString(),
                mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
    }

    public void testRequestSwitchWifiApAdapterOn() throws RemoteException, InterruptedException {
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        mockWifiAndWifiApState(WIFI_STATE_DISABLED, WIFI_AP_STATE_DISABLED);
        mockSetupWifiApWithMode();

        WifiModeInfo enablePermission = new WifiModeInfo(WifiModeInfo.FLAG_WIFI_AP,
                WifiModeInfo.FLAG_WIFI_AP,
                WifiModeInfo.FLAG_WIFI_AP,
                WifiModeInfo.FLAG_WIFI_AP);

        Semaphore s = new Semaphore(1);
        s.acquire(1);

        doAnswer(i -> {
            s.release(1);
            return null;
        }).when(cb).onApStateChanged(anyInt());

        mWifiManagerComp.requestSwitchWifiAdapters(enablePermission, cb);

        if (!s.tryAcquire(1, 1000, TimeUnit.MILLISECONDS)) {
            fail("Calls not received");
        }

        verify(cb, ONCE).onApStateChanged(WIFI_AP_ENABLED);
        assertEquals(Boolean.TRUE.toString(),
                mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
    }

    public void testPermissionState() {
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        WifiModeInfo enablePermission = new WifiModeInfo(WifiModeInfo.FLAG_WIFI_STA,
                WifiModeInfo.FLAG_WIFI_STA,
                WifiModeInfo.FLAG_WIFI_STA,
                WifiModeInfo.FLAG_WIFI_STA);
        WifiModeInfo disablePermission = new WifiModeInfo(WifiModeInfo.FLAG_WIFI_STA,
                0,
                WifiModeInfo.FLAG_WIFI_STA,
                WifiModeInfo.FLAG_WIFI_STA);
        WifiModeInfo ignoreDisablePermission = new WifiModeInfo(0,
                0,
                WifiModeInfo.FLAG_WIFI_STA,
                WifiModeInfo.FLAG_WIFI_STA);
        WifiModeInfo ignoreEnablePermission = new WifiModeInfo(0,
                WifiModeInfo.FLAG_WIFI_STA,
                0,
                0);
        WifiModeInfo enablePermissionDisableAdapter = new WifiModeInfo(WifiModeInfo.FLAG_WIFI_STA,
                WifiModeInfo.FLAG_WIFI_STA,
                WifiModeInfo.FLAG_WIFI_STA,
                0);

        mWifiManagerComp.requestSwitchWifiAdapters(enablePermission, cb);
        assertEquals(Boolean.TRUE.toString(),
                mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));

        mWifiManagerComp.requestSwitchWifiAdapters(disablePermission, cb);
        assertEquals(Boolean.FALSE.toString(),
                mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));

        mWifiManagerComp.requestSwitchWifiAdapters(ignoreDisablePermission, cb);
        assertEquals(Boolean.FALSE.toString(),
                mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));

        mWifiManagerComp.requestSwitchWifiAdapters(ignoreEnablePermission, cb);
        assertEquals(Boolean.FALSE.toString(),
                mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));

        mWifiManagerComp.requestSwitchWifiAdapters(enablePermissionDisableAdapter, cb);
        assertEquals(Boolean.TRUE.toString(),
                mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testSwitchWifiWithApFail() {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        doAnswer(i -> WifiManager.WIFI_AP_STATE_DISABLED).when(manager).getWifiApState();
        doAnswer(i -> WIFI_STATE_ENABLED).when(manager).getWifiState();

        try {
            doAnswer(i -> {
                Intent intent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
                intent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_FAILED);

                mContext.getEventReceiver().onReceive(mContext, intent);
                return SUCCESS_STATUS;
            }).when(mCms).setupWifiApWithMode(anyInt(), anyString());
        } catch (RemoteException e) {
            fail("Error is not expected");
        }

        WirelessModeInfo info = new WirelessModeInfo();
        info.setEnabled(MODE_WIFI_ALL.getMask());
        info.setPermissions(info.getEnabled());

        assertFalse(mWifiManagerComp.switchWifiMode(info));

        assertEquals("true", mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertEquals("true", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testSwitchWifiWithStaFail() {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        doAnswer(i -> WifiManager.WIFI_AP_STATE_ENABLED).when(manager).getWifiApState();
        doAnswer(i -> WIFI_STATE_DISABLED).when(manager).getWifiState();

        doAnswer(i -> {
            Intent intent = new Intent(WifiManager.WIFI_STATE_CHANGED_ACTION);
            intent.putExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_UNKNOWN);

            mContext.getEventReceiver().onReceive(mContext, intent);
            return true;
        }).when(manager).setWifiEnabled(anyBoolean());

        WirelessModeInfo info = new WirelessModeInfo();
        info.setEnabled(MODE_WIFI_ALL.getMask());
        info.setPermissions(info.getEnabled());

        assertFalse(mWifiManagerComp.switchWifiMode(info));

        assertEquals("true", mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertEquals("true", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOffWirelessWithOffWifi() throws RemoteException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE,
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY, IGNORE_VALUE + "," + IGNORE_VALUE);
        mockWifiAndWifiApState(WIFI_STATE_DISABLED, WIFI_AP_STATE_DISABLED);
        mWifiManagerComp.turnOffWireless(cb);

        verify(cb, ONCE).onFinish(WIFI_ADAPTER_DISABLED);
        verify(cb, ONCE).onFinish(WIFI_AP_DISABLED);
        assertNull(mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOffWirelessWithOffWifiAndWifiAp() throws RemoteException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE,
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY, DENIED_VALUE + "," + DISABLED_VALUE);
        mockWifiAndWifiApState(WIFI_STATE_DISABLED, WIFI_AP_STATE_DISABLED);

        mWifiManagerComp.turnOffWireless(cb);

        verify(cb, ONCE).onFinish(WIFI_ADAPTER_DISABLED);
        verify(cb, ONCE).onFinish(WIFI_AP_DISABLED);
        verify(cb, times(2)).onFinish(anyInt());
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOffWirelessWithOffWifiAp() throws RemoteException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY, IGNORE_VALUE + "," + IGNORE_VALUE,
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY, DENIED_VALUE + "," + DISABLED_VALUE);
        mockWifiAndWifiApState(WIFI_STATE_DISABLED, WIFI_STATE_DISABLED);
        mWifiManagerComp.turnOffWireless(cb);

        verify(cb, ONCE).onFinish(WIFI_ADAPTER_DISABLED);
        verify(cb, ONCE).onFinish(WIFI_AP_DISABLED);
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertNull(mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOffWirelessWithOffWifiAndOnWifiAp() throws Exception {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);

        Semaphore s = new Semaphore(2);
        s.acquire(2);

        doAnswer(i -> {
            s.release(1);
            return null;
        }).when(cb).onFinish(anyInt());

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE,
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY, DENIED_VALUE + "," + DISABLED_VALUE);
        mockWifiAndWifiApState(WIFI_STATE_DISABLED, WIFI_AP_STATE_ENABLED);
        mockStopSoftAp(manager);

        mWifiManagerComp.turnOffWireless(cb);

        if (!s.tryAcquire(2, 1000, TimeUnit.MILLISECONDS)) {
            fail("Calls not received");
        }

        verify(cb, ONCE).onFinish(WIFI_AP_DISABLED);
        verify(cb, ONCE).onFinish(WIFI_ADAPTER_DISABLED);
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOffWirelessWithOnWifiAndOffWifiAp() throws Exception {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);

        Semaphore s = new Semaphore(2);
        s.acquire(2);

        doAnswer(i -> {
            s.release(1);
            return null;
        }).when(cb).onFinish(anyInt());

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE,
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY, IGNORE_VALUE + "," + IGNORE_VALUE);
        mockWifiAndWifiApState(WIFI_STATE_ENABLED, WIFI_AP_STATE_DISABLED);
        mockSetWifiEnabled(manager, false, WIFI_STATE_DISABLED);

        mWifiManagerComp.turnOffWireless(cb);

        if (!s.tryAcquire(2, 1000, TimeUnit.MILLISECONDS)) {
            fail("Calls not received");
        }

        verify(cb, ONCE).onFinish(WIFI_ADAPTER_DISABLED);
        verify(cb, ONCE).onFinish(WIFI_AP_DISABLED);
        assertNull(mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testSuspendWireless() throws IOException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        WifiManager manager = mock(WifiManager.class);
        WifiConfiguration conf = new WifiConfiguration();
        conf.apBand = 1;
        conf.apChannel = 2;
        conf.SSID = "ssid";
        doAnswer(i -> manager).when(mContext).getAndroidService(WifiManager.class);
        doAnswer(i -> WifiManager.WIFI_AP_STATE_ENABLED).when(manager).getWifiApState();
        doAnswer(i -> WIFI_STATE_ENABLED).when(manager).getWifiState();
        doAnswer(i -> conf).when(manager).getWifiApConfiguration();

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE,
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY, DENIED_VALUE + "," + DISABLED_VALUE);

        mWifiManagerComp.suspendWireless(1, cb);

        boolean staStateKey = mContext
                .getSharedPreferences()
                .getBoolean("suspend.sta.state.1", false);
        assertTrue(staStateKey);

        boolean apStateKey = mContext
                .getSharedPreferences()
                .getBoolean("suspend.ap.state.1", false);
        assertTrue(apStateKey);

        String apConfig = mContext
                .getSharedPreferences()
                .getString("suspend.ap.config.1", "failed");

        String expectedResult = Base64.encodeToString(conf.getBytesForBackup(), Base64.DEFAULT);
        assertEquals(expectedResult, apConfig);

        String staAllowed = mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED);
        String apAllowed = mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);

        assertEquals(Boolean.FALSE.toString(), staAllowed);
        assertEquals(Boolean.FALSE.toString(), apAllowed);
    }

    public void testSuspendWirelessWithoutWifiManager() {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        WifiConfiguration conf = new WifiConfiguration();
        conf.apBand = 1;
        conf.apChannel = 2;
        conf.SSID = "ssid";
        doAnswer(i -> null).when(mContext).getAndroidService(WifiManager.class);

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE,
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY, DENIED_VALUE + "," + DISABLED_VALUE);

        mWifiManagerComp.suspendWireless(1, cb);

        boolean staStateKey = mContext
                .getSharedPreferences()
                .getBoolean("suspend.sta.state.1", false);
        assertFalse(staStateKey);

        boolean apStateKey = mContext
                .getSharedPreferences()
                .getBoolean("suspend.ap.state.1", false);
        assertFalse(apStateKey);

        String apConfig = mContext
                .getSharedPreferences()
                .getString("suspend.ap.config.1", "failed");

        assertEquals("failed", apConfig);

        String staAllowed = mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED);
        String apAllowed = mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);

        assertEquals(Boolean.FALSE.toString(), staAllowed);
        assertEquals(Boolean.FALSE.toString(), apAllowed);
    }

    public void testSuspendWirelessWithDisabledAp() {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        WifiManager manager = mock(WifiManager.class);
        WifiConfiguration conf = new WifiConfiguration();
        conf.apBand = 1;
        conf.apChannel = 2;
        conf.SSID = "ssid";
        doAnswer(i -> manager).when(mContext).getAndroidService(WifiManager.class);
        doAnswer(i -> WIFI_AP_STATE_DISABLED).when(manager).getWifiApState();
        doAnswer(i -> WIFI_STATE_ENABLED).when(manager).getWifiState();
        doAnswer(i -> conf).when(manager).getWifiApConfiguration();

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE,
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY, DENIED_VALUE + "," + DISABLED_VALUE);

        mWifiManagerComp.suspendWireless(1, cb);

        boolean staStateKey = mContext
                .getSharedPreferences()
                .getBoolean("suspend.sta.state.1", false);
        assertTrue(staStateKey);

        boolean apStateKey = mContext
                .getSharedPreferences()
                .getBoolean("suspend.ap.state.1", false);
        assertFalse(apStateKey);

        String apConfig = mContext
                .getSharedPreferences()
                .getString("suspend.ap.config.1", "failed");

        assertEquals("failed", apConfig);

        String staAllowed = mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED);
        String apAllowed = mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);

        assertEquals(Boolean.FALSE.toString(), staAllowed);
        assertEquals(Boolean.FALSE.toString(), apAllowed);
    }

    public void testSuspendWirelessWithIOExceptionFromWifiConfig() throws IOException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        WifiManager manager = mock(WifiManager.class);
        WifiConfiguration conf = spy(new WifiConfiguration());
        conf.apBand = 1;
        conf.apChannel = 2;
        conf.SSID = "ssid";
        doAnswer(i -> manager).when(mContext).getAndroidService(WifiManager.class);
        doAnswer(i -> WifiManager.WIFI_AP_STATE_ENABLED).when(manager).getWifiApState();
        doAnswer(i -> WIFI_STATE_ENABLED).when(manager).getWifiState();
        doThrow(new IOException()).when(conf).getBytesForBackup();
        doAnswer(i -> conf).when(manager).getWifiApConfiguration();

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE,
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY, DENIED_VALUE + "," + DISABLED_VALUE);

        mWifiManagerComp.suspendWireless(1, cb);

        boolean staStateKey = mContext
                .getSharedPreferences()
                .getBoolean("suspend.sta.state.1", false);
        assertTrue(staStateKey);

        boolean apStateKey = mContext
                .getSharedPreferences()
                .getBoolean("suspend.ap.state.1", false);
        assertTrue(apStateKey);

        String apConfig = mContext
                .getSharedPreferences()
                .getString("suspend.ap.config.1", "failed");

        assertEquals("failed", apConfig);

        String staAllowed = mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED);
        String apAllowed = mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);

        assertEquals(Boolean.FALSE.toString(), staAllowed);
        assertEquals(Boolean.FALSE.toString(), apAllowed);
    }

    public void testRestoreWireless() throws IOException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        WifiManager manager = mock(WifiManager.class);
        WifiConfiguration conf = spy(new WifiConfiguration());
        conf.apBand = 0;
        conf.apChannel = 68;
        conf.SSID = "ssid";
        doAnswer(i -> manager).when(mContext).getAndroidService(WifiManager.class);
        doAnswer(i -> WIFI_AP_STATE_DISABLED).when(manager).getWifiApState();
        doAnswer(i -> WIFI_STATE_DISABLED).when(manager).getWifiState();
        String encodedConf = Base64.encodeToString(conf.getBytesForBackup(), Base64.DEFAULT);
        mContext.getSharedPreferences().edit()
                .putBoolean("suspend.sta.state.1", true)
                .putBoolean("suspend.ap.state.1", true)
                .putString("suspend.ap.config.1", encodedConf)
                .apply();

        mWifiManagerComp.restoreWireless(1, cb);

        String staAllowed = mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED);
        String apAllowed = mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);

        assertEquals(Boolean.TRUE.toString(), staAllowed);
        assertEquals(Boolean.TRUE.toString(), apAllowed);
    }

    public void testRestoreWirelessWithoutWifiManager() throws IOException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        WifiConfiguration conf = spy(new WifiConfiguration());
        conf.apBand = 0;
        conf.apChannel = 68;
        conf.SSID = "ssid";
        String encodedConf = Base64.encodeToString(conf.getBytesForBackup(), Base64.DEFAULT);
        doAnswer(i -> null).when(mContext).getAndroidService(WifiManager.class);
        mContext.getSharedPreferences().edit()
                .putBoolean("suspend.sta.state.1", true)
                .putBoolean("suspend.ap.state.1", true)
                .putString("suspend.ap.config.1", encodedConf)
                .apply();

        mWifiManagerComp.restoreWireless(1, cb);

        String staAllowed = mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED);
        String apAllowed = mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);

        assertNull(staAllowed);
        assertNull(apAllowed);
    }

    public void testRestoreWirelessWithApEnabled() throws IOException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        WifiManager manager = mock(WifiManager.class);
        WifiConfiguration conf = spy(new WifiConfiguration());
        conf.apBand = 0;
        conf.apChannel = 68;
        conf.SSID = "ssid";
        doAnswer(i -> manager).when(mContext).getAndroidService(WifiManager.class);
        doAnswer(i -> WIFI_AP_STATE_ENABLED).when(manager).getWifiApState();
        doAnswer(i -> WIFI_STATE_DISABLED).when(manager).getWifiState();
        String encodedConf = Base64.encodeToString(conf.getBytesForBackup(), Base64.DEFAULT);
        mContext.getSharedPreferences().edit()
                .putBoolean("suspend.sta.state.1", true)
                .putBoolean("suspend.ap.state.1", true)
                .putString("suspend.ap.config.1", encodedConf)
                .apply();

        mWifiManagerComp.restoreWireless(1, cb);

        String staAllowed = mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED);
        String apAllowed = mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);

        assertEquals(Boolean.TRUE.toString(), staAllowed);
        assertEquals(Boolean.FALSE.toString(), apAllowed);
    }

    public void testRestoreWirelessWithStaEnabled() throws IOException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        WifiManager manager = mock(WifiManager.class);
        WifiConfiguration conf = spy(new WifiConfiguration());
        conf.apBand = 0;
        conf.apChannel = 68;
        conf.SSID = "ssid";
        doAnswer(i -> manager).when(mContext).getAndroidService(WifiManager.class);
        doAnswer(i -> WIFI_AP_STATE_DISABLED).when(manager).getWifiApState();
        doAnswer(i -> WIFI_STATE_ENABLED).when(manager).getWifiState();
        String encodedConf = Base64.encodeToString(conf.getBytesForBackup(), Base64.DEFAULT);
        mContext.getSharedPreferences().edit()
                .putBoolean("suspend.sta.state.1", true)
                .putBoolean("suspend.ap.state.1", true)
                .putString("suspend.ap.config.1", encodedConf)
                .apply();

        mWifiManagerComp.restoreWireless(1, cb);

        String staAllowed = mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED);
        String apAllowed = mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);

        assertEquals(Boolean.FALSE.toString(), staAllowed);
        assertEquals(Boolean.TRUE.toString(), apAllowed);
    }

    public void testTurnOffWirelessWithOnWifiAndOnWifiAp() throws Exception {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);

        Semaphore s = new Semaphore(2);
        s.acquire(2);

        doAnswer(i -> {
            s.release(1);
            return null;
        }).when(cb).onFinish(anyInt());

        mockWifiAndWifiApState(WIFI_STATE_ENABLED, WIFI_AP_STATE_ENABLED);
        mockSetWifiEnabled(manager, false, WIFI_STATE_DISABLED);

        mockStopSoftAp(manager);

        when(mContext.getWirelessConfig(CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY))
                .thenReturn(Arrays.asList(DENIED_VALUE, DISABLED_VALUE));
        when(mContext.getWirelessConfig(CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY))
                .thenReturn(Arrays.asList(IGNORE_VALUE, DISABLED_VALUE));

        mWifiManagerComp.turnOffWireless(cb);

        if (!s.tryAcquire(2, 1000, TimeUnit.MILLISECONDS)) {
            fail("Calls not received");
        }

        verify(cb, ONCE).onFinish(WIFI_ADAPTER_DISABLED);
        verify(cb, ONCE).onFinish(WIFI_AP_DISABLED);
        assertNull(mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOffWirelessWithoutCallback() throws RemoteException {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY, DENIED_VALUE + "," + IGNORE_VALUE,
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + IGNORE_VALUE);
        mockWifiAndWifiApState(WIFI_STATE_ENABLED, WIFI_AP_STATE_ENABLED);
        mockSetWifiEnabled(manager, false, WIFI_STATE_DISABLED);

        mockStopSoftAp(manager);

        mWifiManagerComp.turnOffWireless(null);

        verify(cb, never()).onFinish(WIFI_AP_DISABLED);
        verify(cb, never()).onFinish(WIFI_ADAPTER_DISABLED);
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOnWirelessWithOffWifiAndWifiAp()
            throws RemoteException {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        TestCmsCallback cb = new TestCmsCallback(2);

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE,
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + IGNORE_VALUE);
        mockWifiAndWifiApState(WIFI_STATE_DISABLED, WIFI_AP_STATE_DISABLED);
        mockSetWifiEnabled(manager, true, WIFI_STATE_ENABLED);
        mockSetupWifiApWithMode();

        mWifiManagerComp.turnOnWireless(cb);

        List<Integer> results = cb.getResults(500);
        assertTrue(results.contains(WIFI_ADAPTER_DISABLED));
        assertTrue(results.contains(WIFI_AP_ENABLED));
        assertEquals("true", mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOnWirelessWithOffWifiAndOnWifiAp() throws Exception {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);

        Semaphore s = new Semaphore(2);
        s.acquire(2);

        doAnswer(i -> {
            s.release(1);
            return null;
        }).when(cb).onFinish(anyInt());

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + IGNORE_VALUE,
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE);
        mockWifiAndWifiApState(WIFI_STATE_DISABLED, WIFI_AP_STATE_ENABLED);
        mockSetWifiEnabled(manager, true, WIFI_STATE_ENABLED);

        mWifiManagerComp.turnOnWireless(cb);

        if (!s.tryAcquire(2, 1000, TimeUnit.MILLISECONDS)) {
            fail("Calls not received");
        }

        verify(cb, ONCE).onFinish(WIFI_AP_ENABLED);
        verify(cb, ONCE).onFinish(WIFI_ADAPTER_DISABLED);
        assertEquals("true", mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOnWirelessWithOnWifiAndOffWifiAp() throws Exception {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);

        Semaphore s = new Semaphore(2);
        s.acquire(2);

        doAnswer(i -> {
            s.release(1);
            return null;
        }).when(cb).onFinish(anyInt());

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + IGNORE_VALUE,
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE);
        mockWifiAndWifiApState(WIFI_STATE_ENABLED, WIFI_AP_STATE_DISABLED);
        mockSetupWifiApWithMode();

        mWifiManagerComp.turnOnWireless(cb);

        if (!s.tryAcquire(2, 1000, TimeUnit.MILLISECONDS)) {
            fail("Calls not received");
        }

        verify(cb, ONCE).onFinish(WIFI_ADAPTER_ENABLED);
        verify(cb, ONCE).onFinish(WIFI_AP_ENABLED);
        assertEquals("true", mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOnWirelessWithOnWifiAndOnWifiAp() throws Exception {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);

        when(mContext.getWirelessConfig(CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY))
                .thenReturn(Arrays.asList(DENIED_VALUE, IGNORE_VALUE));

        Semaphore s = new Semaphore(2);
        s.acquire(2);

        doAnswer(i -> {
            s.release(1);
            return null;
        }).when(cb).onFinish(anyInt());

        mockWifiAndWifiApState(WIFI_STATE_ENABLED, WIFI_AP_STATE_ENABLED);

        mWifiManagerComp.turnOnWireless(cb);

        if (!s.tryAcquire(2, 1000, TimeUnit.MILLISECONDS)) {
            fail("Calls not received");
        }

        verify(cb, ONCE).onFinish(WIFI_AP_ENABLED);
        verify(cb, TWICE).onFinish(anyInt());
        assertEquals("true", mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOnWirelessWithoutCallback() throws RemoteException {
        WifiManager manager = mock(WifiManager.class);
        IConnectionManagementService cms = mock(IConnectionManagementService.class);
        doAnswer(i -> manager).when(mContext).getAndroidService(WifiManager.class);
        doAnswer(i -> cms).when(mContext).getLocalService(IConnectionManagementService.class);
        mockWifiAndWifiApState(WIFI_STATE_DISABLED, WIFI_AP_STATE_DISABLED);

        when(mContext.getWirelessConfig(CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY))
                .thenReturn(Arrays.asList(DENIED_VALUE, DISABLED_VALUE));

        mWifiManagerComp.turnOnWireless(null);

        verify(manager, never()).setWifiEnabled(eq(true));
        verify(cms, times(1)).setupWifiApWithMode(anyInt(), anyString());
        assertEquals("true", mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertEquals("false", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOnWirelessWithForbiddenConfig() {
        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + ENABLED_VALUE,
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE);

        TestCmsCallback cb = new TestCmsCallback(2);
        mWifiManagerComp.turnOnWireless(cb);

        List<Integer> results = cb.getResults(500);
        assertTrue(results.contains(WIFI_ACTION_ERROR));
        assertNull(mContext.getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        assertNull(mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOnWirelessWithInvalidStaConfig() {
        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, DENIED_VALUE,
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, IGNORE_VALUE + "," + IGNORE_VALUE);

        TestCmsCallback cb = new TestCmsCallback(1);
        mWifiManagerComp.turnOnWireless(cb);

        List<Integer> results = cb.getResults(500);
        assertTrue(results.contains(WIFI_ACTION_ERROR));
        assertNull(mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOnWirelessEnableStaConfig() {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        mockWifiAndWifiApState(WIFI_STATE_DISABLED, WIFI_AP_STATE_ENABLED);
        mockSetWifiEnabled(manager, true, WIFI_STATE_ENABLED);

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE,
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, IGNORE_VALUE + "," + IGNORE_VALUE);

        TestCmsCallback cb = new TestCmsCallback(2);
        mWifiManagerComp.turnOnWireless(cb);

        List<Integer> results = cb.getResults(500);
        assertTrue(results.contains(WIFI_STATE_ENABLED));
        assertEquals("true", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOnWirelessEnableStaConfigError() {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        mockWifiAndWifiApState(WIFI_STATE_DISABLED, WIFI_AP_STATE_ENABLED);
        when(manager.setWifiEnabled(true)).thenReturn(false);

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE,
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, IGNORE_VALUE + "," + IGNORE_VALUE);

        TestCmsCallback cb = new TestCmsCallback(1);
        mWifiManagerComp.turnOnWireless(cb);

        List<Integer> results = cb.getResults(500);
        assertTrue(results.contains(WIFI_ACTION_ERROR));
        assertEquals("true", mContext.getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOnWirelessWithRemoteExceptionAtCallback() throws RemoteException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        doThrow(new RemoteException()).when(cb).onFinish(anyInt());

        mockWifiAndWifiApConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, IGNORE_VALUE + "," + IGNORE_VALUE,
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE);
        mockWifiAndWifiApState(WIFI_STATE_DISABLED, WIFI_AP_STATE_ENABLED);

        mWifiManagerComp.turnOnWireless(cb);

        verify(cb, ONCE).onFinish(eq(WIFI_AP_ENABLED));
        verify(cb, TWICE).onFinish(anyInt());
        verify(cb, never()).onFinish(eq(WIFI_STATE_ENABLED));
    }

    public void testSwitchWifiModeWithoutSystemResponse() {
        new DeviceInformation().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        mContext.getSharedPreferences().edit().putInt("wifi_switch_timeout", 10).apply();
        mockWifiAndWifiApState(WIFI_STATE_DISABLED, WIFI_STATE_ENABLED);
        doAnswer(i -> true).when(mWifiManagerComp).stopWirelessLocalHotspot();

        WirelessModeInfo info = new WirelessModeInfo();
        info.setPermissions(MODE_WIFI_AP.getMask());
        info.setEnabled(MODE_WIFI_AP.getMask());

        assertFalse(mWifiManagerComp.switchWifiMode(info));
    }

    public void testWirelessMode() {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);

        mContext.setSystemProperty(PERSIST_VENDOR_AP_ALLOWED, "true");
        mContext.setSystemProperty(PERSIST_VENDOR_STA_ALLOWED, "true");
        doAnswer(i -> WifiManager.WIFI_AP_STATE_ENABLED).when(manager).getWifiApState();
        doAnswer(i -> WIFI_STATE_ENABLED).when(manager).getWifiState();
        WirelessModeInfo wifiMode = mWifiManagerComp.getWirelessMode();
        assertEquals(MODE_WIFI_STA.getMask() | MODE_WIFI_AP.getMask(), wifiMode.getEnabled());
        assertEquals(MODE_WIFI_STA.getMask() | MODE_WIFI_AP.getMask(), wifiMode.getPermissions());

        mContext.setSystemProperty(PERSIST_VENDOR_AP_ALLOWED, "true");
        mContext.setSystemProperty(PERSIST_VENDOR_STA_ALLOWED, "false");
        doAnswer(i -> WifiManager.WIFI_AP_STATE_ENABLED).when(manager).getWifiApState();
        doAnswer(i -> WIFI_STATE_DISABLED).when(manager).getWifiState();
        wifiMode = mWifiManagerComp.getWirelessMode();
        assertEquals(MODE_WIFI_AP.getMask(), wifiMode.getEnabled());
        assertEquals(MODE_WIFI_AP.getMask(), wifiMode.getPermissions());

        mContext.setSystemProperty(PERSIST_VENDOR_AP_ALLOWED, "false");
        mContext.setSystemProperty(PERSIST_VENDOR_STA_ALLOWED, "true");
        doAnswer(i -> WifiManager.WIFI_AP_STATE_DISABLED).when(manager).getWifiApState();
        doAnswer(i -> WIFI_STATE_ENABLED).when(manager).getWifiState();
        wifiMode = mWifiManagerComp.getWirelessMode();
        assertEquals(MODE_WIFI_STA.getMask(), wifiMode.getEnabled());
        assertEquals(MODE_WIFI_STA.getMask(), wifiMode.getPermissions());

        mContext.setSystemProperty(PERSIST_VENDOR_AP_ALLOWED, "false");
        mContext.setSystemProperty(PERSIST_VENDOR_STA_ALLOWED, "false");
        doAnswer(i -> WifiManager.WIFI_AP_STATE_DISABLED).when(manager).getWifiApState();
        doAnswer(i -> WIFI_STATE_DISABLED).when(manager).getWifiState();
        wifiMode = mWifiManagerComp.getWirelessMode();
        assertEquals(MODE_NONE.getMask(), wifiMode.getEnabled());
        assertEquals(MODE_NONE.getMask(), wifiMode.getPermissions());
    }

    public void testWirelessModeWithNullWifiManager() {
        doAnswer(i -> null).when(mContext).getAndroidService(eq(WifiManager.class));

        WirelessModeInfo wifiMode = mWifiManagerComp.getWirelessMode();
        assertEquals(MODE_NONE.getMask(), wifiMode.getEnabled());
    }

    public void testSetVendorElements() {
        BtManagerImpl btManager = mock(BtManagerImpl.class);
        doAnswer(i -> "00:00:00:11:11:11").when(btManager).getAddress();
        doAnswer(i -> "Hello phone").when(btManager).getName();

        IVehicleInfoProvider vehicleInfoProvider
                = mContext.getMelcoService(IVehicleInfoProvider.class);
        doAnswer(i -> VehicleLine.DEFAULT).when(vehicleInfoProvider).getVehicleLine();

        doAnswer(i -> MockCcProvider.create(Arrays.asList(
                new CountryCodeRecord(2, "en", -1, -1, -1, -1),
                new CountryCodeRecord(0, "", -1, -1, -1, -1)))
        ).when(mContext).getLocalService(CountryCodeTableProvider.class);

        doAnswer(i -> btManager).when(mContext).getLocalService(eq(IBtManager.class));

        mContext.getLocalService(IWifiManager.class).setVendorElements();
        assertEquals("1", mContext.getSystemProperty("vendor.cms.vendor_elements.size"));
        assertNotNull(mContext.getSystemProperty("vendor.cms.vendor_elements.0"));

        mContext.getLocalService(IWifiManager.class).clearVendorElements();
        assertNull(mContext.getSystemProperty("vendor.cms.vendor_elements.size"));
        assertNull(mContext.getSystemProperty("vendor.cms.vendor_elements.0"));
    }

    public void testSetVendorElementsWithNullCountryCode() throws IOException {
        BtManagerImpl btManager = mock(BtManagerImpl.class);
        IVehicleInfoProvider vcManager = mContext.getMelcoService(IVehicleInfoProvider.class);
        doAnswer(i -> (byte) 1).when(vcManager).getCountryCode();
        doAnswer(i -> "00:00:00:11:11:11").when(btManager).getAddress();
        doAnswer(i -> "Hello phone").when(btManager).getName();
        doAnswer(i -> btManager).when(mContext).getLocalService(eq(IBtManager.class));

        CountryCodeTableProvider mock = mock(CountryCodeTableProvider.class);
        when(mContext.getOriginalCountryCodeTable()).thenReturn(mock);
        when(mock.readRecord(anyByte())).thenReturn(null);

        mContext.getLocalService(IWifiManager.class).setVendorElements();
        assertNull(mContext.getSystemProperty("vendor.cms.vendor_elements.size"));
    }

    public void testInterruptedExceptionDuringSwitchWifiMode() throws Exception {
        AtomicBoolean result = new AtomicBoolean(true);
        Semaphore s = new Semaphore(1);
        s.acquire(1);
        new Thread(() -> {
            Thread.currentThread().interrupt();

            WirelessModeInfo info = new WirelessModeInfo();
            info.setPermissions(MODE_WIFI_AP.getMask());
            info.setEnabled(MODE_WIFI_AP.getMask());
            result.set(mWifiManagerComp.switchWifiMode(info));
            s.release(1);
        }).start();
        s.acquire(1);
        assertFalse(result.get());
    }

    public void testGetCountryCodeWithErrorTable() {
        doThrow(TableValidationException.class)
                .when(mContext)
                .getLocalService(eq(CountryCodeTableProvider.class));

        mContext.getLocalService(IWifiManager.class).setCountryCode();
    }

    public void testSetCountryCodeRecord() {
        doAnswer(i -> MockCcProvider.create(Arrays.asList(
                new CountryCodeRecord(0, "ua", 2, 3, 4, 5)))
        ).when(mContext).getOriginalCountryCodeTable();

        mContext.getLocalService(IWifiManager.class).setCountryCode();
        mContext.getLocalService(IWifiManager.class).setCountryCode();
        assertEquals("ua", mContext.getSystemProperty("vendor.cms.countrycode"));
    }

    public void testSetCountryCodeRecordWithEmpty() {
        doAnswer(i -> MockCcProvider.create(Arrays.asList(
                new CountryCodeRecord(2, "en", -1, -1, -1, -1),
                new CountryCodeRecord(0, "", -1, -1, -1, -1)))
        ).when(mContext).getLocalService(eq(CountryCodeTableProvider.class));

        mContext.getLocalService(IWifiManager.class).setCountryCode();
        assertNull(mContext.getSystemProperty(WIFI_COUNTRY_CODE));
    }

    public void testGetWifiApConfigIfCurrentChannelZero() {
        ICmsdClient cmsdClient = mock(ICmsdClient.class);
        String interfaceName = mContext.getLocalService(IWifiManager.class).getApInterfaceName();

        doAnswer(i -> cmsdClient).when(mContext).getLocalService(eq(ICmsdClient.class));
        doAnswer(i -> 0).when(cmsdClient).getApCurrentChannel(interfaceName);

        WifiManager wifiManagerAosp = mContext.getAndroidService(WifiManager.class);
        WifiConfiguration mockConfig = new WifiConfiguration();
        mockConfig.apChannel = 300;
        doAnswer(i -> mockConfig).when(wifiManagerAosp).getWifiApConfiguration();

        WifiConfiguration config = mWifiManagerComp.getWifiApConfig();
        assertEquals(300, config.apChannel);
    }

    public void testGetSupportedWiFiChannels() throws IOException {
        String interfaceName = mContext.getLocalService(IWifiManager.class).getApInterfaceName();

        IVehicleInfoProvider vcmMock = mContext.getMelcoService(IVehicleInfoProvider.class);
        doAnswer(i -> (byte) 53).when(vcmMock).getCountryCode();

        CountryCodeTableProvider mock = mock(CountryCodeTableProvider.class);
        when(mContext.getOriginalCountryCodeTable()).thenReturn(mock);
        when(mock.readRecord(anyByte())).thenReturn(new CountryCodeRecord(3, "en", 1, 2, 3, 4));

        int res = mContext.getLocalService(IWifiManager.class).getSupportedWiFiChannels(
                WIFI_ANDROID_AUTO_2_4_GHZ, true)[0];
        assertEquals(3, res);

        res = mContext.getLocalService(IWifiManager.class).getSupportedWiFiChannels(
                WIFI_ANDROID_AUTO_2_4_GHZ, true)[0];
        assertEquals(3, res);

        CmsdClientImpl client = mock(CmsdClientImpl.class);
        doAnswer(i -> client).when(mContext).getLocalService(eq(ICmsdClient.class));
        when(client.getApChannelList(interfaceName)).then(i -> {
            return new int[]{1, 2};
        });

        int[] resList = mContext.getLocalService(IWifiManager.class).getSupportedWiFiChannels(
                WIFI_ANDROID_AUTO_2_4_GHZ, false);

        assertEquals(2, resList.length);

    }

    public void testGetSupportedWifiChannelsCountryCodeTableProviderIsNull() throws IOException {

        IVehicleInfoProvider vcmMock = mContext.getMelcoService(IVehicleInfoProvider.class);
        doAnswer(i -> (byte) -1).when(vcmMock).getCountryCode();

        CountryCodeTableProvider mock = mock(CountryCodeTableProvider.class);
        when(mContext.getOriginalCountryCodeTable()).thenReturn(mock);
        when(mock.readRecord(anyByte())).thenThrow(new IOException());

        int[] res = mContext.getLocalService(IWifiManager.class).getSupportedWiFiChannels(
                WIFI_ANDROID_AUTO_2_4_GHZ, true);
        assertEquals(0, res.length);
    }

    public void testOriginalTableDuringDealerMode() {
        mContext.getSharedPreferences().edit().putBoolean("allow_dealer_mode", true).apply();

        BtManagerImpl btManager = mock(BtManagerImpl.class);
        doAnswer(i -> "00:00:00:11:11:11").when(btManager).getAddress();
        doAnswer(i -> "Hello phone").when(btManager).getName();
        doAnswer(i -> btManager).when(mContext).getLocalService(eq(IBtManager.class));

        IVehicleInfoProvider vehicleInfoProvider
                = mContext.getMelcoService(IVehicleInfoProvider.class);
        doAnswer(i -> VehicleLine.DEFAULT).when(vehicleInfoProvider).getVehicleLine();

        mContext.getLocalService(IWifiManager.class).setVendorElements();
        assertNotNull(mContext.getSystemProperty("vendor.cms.vendor_elements.size"));
    }

    public void testGetApInterfaceNamen() {
        String interfaceName = mContext.getLocalService(IWifiManager.class).getApInterfaceName();
        assertEquals("wlan1", interfaceName);
    }

    public void testStartScanTrue() {
        mockSetStartScanResult(true);
        assertTrue(mWifiManagerComp.startScan());
    }

    public void testStartScanFalse() {
        mockSetStartScanResult(false);
        assertFalse(mWifiManagerComp.startScan());
    }

    public void testGetConfiguredNetworks() {
        List<WifiConfiguration> wifiConfigurationList = new ArrayList<>();
        wifiConfigurationList.add(new WifiConfiguration());
        wifiConfigurationList.add(new WifiConfiguration());
        wifiConfigurationList.add(new WifiConfiguration());

        mockSetGetConfiguredNetworksResult(wifiConfigurationList);
        assertSame(wifiConfigurationList, mWifiManagerComp.getConfiguredNetworks());
    }

    public void testGetPrivilegedConfiguredNetworks() {
        List<WifiConfiguration> wifiConfigurationList = new ArrayList<>();
        wifiConfigurationList.add(new WifiConfiguration());
        wifiConfigurationList.add(new WifiConfiguration());
        wifiConfigurationList.add(new WifiConfiguration());

        mockSetGetPrivilegedConfiguredNetworksResult(wifiConfigurationList);
        assertSame(wifiConfigurationList, mWifiManagerComp.getPrivilegedConfiguredNetworks());
    }

    public void testGetConnectionInfo() {
        WifiInfo wifiInfo = new WifiInfo();
        mockSetGetConnectionInfoResult(wifiInfo);
        assertSame(wifiInfo, mWifiManagerComp.getConnectionInfo());
    }

    public void testGetScanResults() {
        List<ScanResult> scanResultsList = new ArrayList<>();
        scanResultsList.add(new ScanResult());
        scanResultsList.add(new ScanResult());
        scanResultsList.add(new ScanResult());

        mockSetGetScanResultsResult(scanResultsList);
        assertSame(scanResultsList, mWifiManagerComp.getScanResults());
    }

    public void testForgetSuccess() throws RemoteException {
        mockSetupWifiManagerForgetSuccess();
        IActionListener actionListener = mock(IActionListener.class);
        mWifiManagerComp.forget(1, actionListener);
        verify(actionListener, times(1)).onSuccess();
    }

    public void testForgetSuccessException() {
        mockSetupWifiManagerForgetSuccess();
        IActionListener actionListener = mock(IActionListener.class);
        try {
            doThrow(new RemoteException()).when(actionListener).onSuccess();
            mWifiManagerComp.forget(1, actionListener);
        } catch (RemoteException e) {
            assertNotNull(e);
        }
    }

    public void testForgetFailure() throws RemoteException {
        mockSetupWifiManagerForgetFailure(1);
        IActionListener actionListener = mock(IActionListener.class);
        mWifiManagerComp.forget(1, actionListener);
        verify(actionListener, times(1)).onFailure(1);
    }

    public void testForgetFailureException() {
        mockSetupWifiManagerForgetFailure(1);
        IActionListener actionListener = mock(IActionListener.class);
        try {
            doThrow(new RemoteException()).when(actionListener).onFailure(anyInt());
            mWifiManagerComp.forget(1, actionListener);
        } catch (RemoteException e) {
            assertNotNull(e);
        }
    }

    public void testForgetNull() {
        mWifiManagerComp.forget(1, null);
        verify(mWifiManagerComp, times(1)).forget(1, null);
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        WifiManager wifiManager = mock(WifiManager.class);
        mContext = spy(new CmsContext() {
            @Override
            public Object getSystemService(String name) {
                if (Context.WIFI_SERVICE.equals(name)) {
                    return wifiManager;
                }
                return super.getSystemService(name);
            }
        });

        IDeviceInfoManager devInfoManager = mock(IDeviceInfoManager.class);
        DeviceInformation device = new DeviceInformation();
        device.setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        device.setCapabilityState(DeviceCapability.CAP_WIFI_CARPLAY, DeviceCapabilityState.ACTIVE);
        List<DeviceInformation> devList = Collections.singletonList(device);
        when(devInfoManager.getDevices()).thenReturn(devList);

        when(mContext.getLocalService(IBtManager.class)).thenReturn(mock(IBtManager.class));
        when(mContext.getLocalService(IDeviceInfoManager.class)).thenReturn(devInfoManager);
        when(mContext.getAndroidService(WifiManager.class)).thenReturn(mock(WifiManager.class));
        IVehicleInfoProvider vehicleInfoProvider = mock(IVehicleInfoProvider.class);
        doAnswer(i -> vehicleInfoProvider)
                .when(mContext)
                .getMelcoService(IVehicleInfoProvider.class);

        mCms = mock(IConnectionManagementService.class);
        doAnswer(i -> mCms).when(mContext).getLocalService(eq(IConnectionManagementService.class));
        VehicleConfigManager vcManager = mock(VehicleConfigManager.class);
        doAnswer(i -> vcManager).when(mContext).getMelcoService(VehicleConfigManager.class);

        SharedPreferences.Editor editor = mContext.getSharedPreferences().edit();
        editor.putInt(WLAN_DRIVER_TIMEOUT_KEY, 500);
        editor.putInt(RETRIEVE_WLAN_TIME_KEY, 100);
        editor.putString(WLAN_DRIVER_PATH_KEY, "test");
        editor.apply();

        mWifiManagerComp = spy(new WifiManagerImpl(mContext));
        doAnswer(i -> mWifiManagerComp).when(mContext).getLocalService(IWifiManager.class);
        mWifiManagerComp.onRegisterEventListener(mContext.getEventReceiver());
    }

    private void mockSetWifiEnabled(WifiManager manager, boolean expectedParam, int intentValue) {
        doAnswer(i -> {
            Intent intent = new Intent(WifiManager.WIFI_STATE_CHANGED_ACTION);
            intent.putExtra(WifiManager.EXTRA_WIFI_STATE, intentValue);

            mContext.getEventReceiver().onReceive(mContext, intent);
            return true;
        }).when(manager).setWifiEnabled(expectedParam);
    }

    private void mockStopSoftAp(WifiManager manager) {
        doAnswer(i -> {
            Intent intent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
            intent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WifiManager.WIFI_AP_STATE_DISABLED);

            mContext.getEventReceiver().onReceive(mContext, intent);
            return true;
        }).when(manager).stopSoftAp();
    }

    private void mockSetupWifiApWithMode() throws RemoteException {
        IConnectionManagementService mockCms = Mockito.mock(IConnectionManagementService.class);
        doAnswer(i -> mockCms).when(mContext).getLocalService(IConnectionManagementService.class);

        doAnswer(i -> {
            Intent intent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
            intent.putExtra(WifiManager.EXTRA_WIFI_AP_STATE, WIFI_AP_STATE_ENABLED);

            mContext.getEventReceiver().onReceive(mContext, intent);
            return SUCCESS_STATUS;
        }).when(mockCms).setupWifiApWithMode(anyInt(), anyString());
    }

    private void mockWifiAndWifiApConfig(String apConfig, String apState,
            String staConfig, String staState) {
        mContext.setWirelessConfig(apConfig, apState);
        mContext.setWirelessConfig(staConfig, staState);
    }

    private void mockWifiAndWifiApState(int wifiState, int wifiApState) {
        WifiManager wifiManagerAosp = mContext.getAndroidService(WifiManager.class);
        LocalHotspotSwitcherState state;
        switch (wifiApState) {
            case WIFI_AP_STATE_ENABLED:
                state = LocalHotspotSwitcherState.ENABLED;
                break;
            case WIFI_AP_STATE_ENABLING:
                state = LocalHotspotSwitcherState.ENABLING;
                break;
            case WIFI_AP_STATE_DISABLING:
                state = LocalHotspotSwitcherState.DISABLING;
                break;
            case WIFI_AP_STATE_DISABLED:
            default:
                state = LocalHotspotSwitcherState.DISABLED;
        }

        Intent intent = new Intent(WifiManager.WIFI_AP_STATE_CHANGED_ACTION);
        intent.putExtra(WifiManager.EXTRA_WIFI_STATE, wifiApState);
        mContext.getEventReceiver().onReceive(mContext, intent);

        boolean done = false;
        try {
            done = waitReqState(state, 100);
        } catch (InterruptedException e) {
            fail();
        }
        assertTrue(done);

        doAnswer(i -> state).when(mWifiManagerComp).getState();
        doAnswer(i -> wifiState).when(wifiManagerAosp).getWifiState();
    }

    private void mockSetupWifiManagerForgetFailure(int reason) {
        WifiManager wifiManagerAosp = mContext.getAndroidService(WifiManager.class);
        doAnswer(i -> {
            WifiManager.ActionListener listener = i.getArgument(1);
            listener.onFailure(reason);
            return null;
        })
                .when(wifiManagerAosp)
                .forget(anyInt(), any());
    }

    private void mockSetupWifiManagerForgetSuccess() {
        WifiManager wifiManagerAosp = mContext.getAndroidService(WifiManager.class);
        doAnswer(i -> {
            WifiManager.ActionListener listener = i.getArgument(1);
            listener.onSuccess();
            return null;
        })
                .when(wifiManagerAosp)
                .forget(anyInt(), any());
    }

    private void mockSetStartScanResult(boolean result) {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        doReturn(result).when(manager).startScan();
    }

    private void mockSetGetConfiguredNetworksResult(List<WifiConfiguration> wifiConfigurationList) {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        doReturn(wifiConfigurationList).when(manager).getConfiguredNetworks();
    }

    private void mockSetGetPrivilegedConfiguredNetworksResult(
            List<WifiConfiguration> wifiConfigurationList) {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        doReturn(wifiConfigurationList).when(manager).getPrivilegedConfiguredNetworks();
    }

    private void mockSetGetConnectionInfoResult(WifiInfo wifiInfo) {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        doReturn(wifiInfo).when(manager).getConnectionInfo();
    }

    private void mockSetGetScanResultsResult(List<ScanResult> scanResultList) {
        WifiManager manager = mContext.getAndroidService(WifiManager.class);
        doReturn(scanResultList).when(manager).getScanResults();
    }

    private boolean waitReqState(LocalHotspotSwitcherState state, int timeout)
            throws InterruptedException {
        final int DEFAULT_PERIOD = 5;
        final Semaphore sem = new Semaphore(1);
        sem.acquire();
        new Thread(() -> {
            while (mWifiManagerComp.getState() != state) {
                try {
                    Thread.sleep(DEFAULT_PERIOD);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            sem.release();
        }).start();
        return sem.tryAcquire(timeout, TimeUnit.MILLISECONDS);
    }

    private static class MockCcProvider extends CountryCodeTableProvider {

        private List<CountryCodeRecord> mRecords = new ArrayList<>();

        public static MockCcProvider create(List<CountryCodeRecord> records) {
            MockCcProvider result = null;
            try {
                result = new MockCcProvider();
                result.mRecords.addAll(records);
            } catch (IOException e) {
                //
            }
            return result;
        }

        public List<CountryCodeRecord> getRecords() {
            return mRecords;
        }

        @NonNull
        @Override
        public List<CountryCodeRecord> readTable() {
            return getRecords();
        }

        @Override
        public CountryCodeRecord readRecord(byte id) {
            return getRecords().stream().filter(ccr -> ccr.getId() == Byte.toUnsignedInt(id))
                    .findFirst()
                    .orElse(null);
        }

        public MockCcProvider() throws IOException {
            super(null);
        }
    }
}
