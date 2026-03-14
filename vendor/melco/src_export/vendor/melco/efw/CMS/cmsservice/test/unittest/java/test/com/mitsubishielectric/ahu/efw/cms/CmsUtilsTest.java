/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.CmsUtils.dropDuplicatedEntries;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorMode;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorStatus;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorType;

import android.content.SharedPreferences;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.util.Base64;

import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;

import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class CmsUtilsTest extends BaseLogCompareTest {

    public void testGetActiveCapabilityFromMirrorDevice() {
        DeviceMirrorDevice device = Mockito.mock(DeviceMirrorDevice.class);
        Mockito.when(device.getCurrentMode())
                .thenReturn(DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_CARPLAY.toNumber());
        Mockito.when(device.getLinkType())
                .thenReturn(DeviceMirrorType
                        .DEVICE_MIRROR_TYPE_WIRELESS.ordinal());

        assertEquals(
                DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY,
                CmsUtils.getActiveCapabilityFromMirrorDevice(device));
    }

    public void testGetActiveCapabilityFromMirrorDeviceIfModeInvalid() {
        DeviceMirrorDevice device = Mockito.mock(DeviceMirrorDevice.class);
        Mockito.when(device.getCurrentMode())
                .thenReturn(DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_NULL.toNumber());
        Mockito.when(device.getLinkType())
                .thenReturn(DeviceMirrorType
                        .DEVICE_MIRROR_TYPE_WIRELESS.ordinal());

        assertNull(CmsUtils.getActiveCapabilityFromMirrorDevice(device));
    }

    public void testGetActiveCapabilityFromMirrorDeviceIfLinkTypeIsInvalid() {
        DeviceMirrorDevice device = Mockito.mock(DeviceMirrorDevice.class);
        Mockito.when(device.getCurrentMode())
                .thenReturn(DeviceMirrorMode
                        .DEVICE_MIRROR_MODE_NULL.toNumber());
        Mockito.when(device.getLinkType())
                .thenReturn(DeviceMirrorType
                        .DEVICE_MIRROR_TYPE_NULL.ordinal());

        assertNull(CmsUtils.getActiveCapabilityFromMirrorDevice(device));
    }

    public void testGetIntegerFromString() {
        assertEquals(3, CmsUtils.getIntegerFromString("3", -1));
        assertEquals(-3, CmsUtils.getIntegerFromString("-3", -1));
        assertNotSame(-3, CmsUtils.getIntegerFromString("3",-1));
    }

    public void testGetIntegerFromStringException() {
        assertEquals(-1, CmsUtils.getIntegerFromString("abc", -1));
    }

    public void testHexIntFromString() {
        assertEquals(3, CmsUtils.getHexIntFromString("3", -1));
        assertEquals(-3, CmsUtils.getHexIntFromString("-3", -1));
        assertNotSame(-3, CmsUtils.getHexIntFromString("3",-1));
    }

    public void testHexIntFromStringException() {
        assertEquals(-1, CmsUtils.getIntegerFromString("abc", -1));
    }

    public void testGetIntegerFromStringIfValueIsNull() {
        assertEquals(-1, CmsUtils.getIntegerFromString(null, -1));
    }

    public void testIsWifiApEnabledIfSupports5HGzMode() {
        WifiManager manager = configureMockWifiManager(
                WifiManager.WIFI_AP_STATE_ENABLED,
                WifiManager.WIFI_FREQUENCY_BAND_5GHZ);

        assertTrue(CmsUtils.isWifiApEnabled(manager, WifiManager.WIFI_FREQUENCY_BAND_5GHZ));
    }

    public void testIsWifiApEnabledIfUnsupported5HGzMode() {
        WifiManager manager = configureMockWifiManager(
                WifiManager.WIFI_AP_STATE_ENABLED,
                WifiManager.WIFI_FREQUENCY_BAND_2GHZ);

        assertFalse(CmsUtils.isWifiApEnabled(manager, WifiManager.WIFI_FREQUENCY_BAND_5GHZ));
    }

    public void testIsWifiApEnabledIfWifiStateDisabled() {
        WifiManager manager = configureMockWifiManager(
                WifiManager.WIFI_AP_STATE_DISABLED,
                WifiManager.WIFI_FREQUENCY_BAND_2GHZ);

        assertFalse(CmsUtils.isWifiApEnabled(manager, WifiManager.WIFI_FREQUENCY_BAND_5GHZ));
    }

    public void testIsWifiApEnabledIfWifiStateEnabling() {
        WifiManager manager = configureMockWifiManager(
                WifiManager.WIFI_AP_STATE_ENABLING,
                WifiManager.WIFI_FREQUENCY_BAND_2GHZ);

        assertTrue(CmsUtils.isWifiApEnabled(manager, WifiManager.WIFI_FREQUENCY_BAND_2GHZ));
    }

    public void testIsWifiApEnabledIfSupports2HGzMode() {
        WifiManager manager = configureMockWifiManager(
                WifiManager.WIFI_AP_STATE_ENABLED,
                WifiManager.WIFI_FREQUENCY_BAND_2GHZ);

        assertTrue(CmsUtils.isWifiApEnabled(manager, WifiManager.WIFI_FREQUENCY_BAND_2GHZ));
    }

    public void testIsWifiApEnabledIfManagerIsNull() {
        assertFalse(CmsUtils.isWifiApEnabled(null));
        assertFalse(CmsUtils.isWifiApEnabled(null, WifiManager.WIFI_FREQUENCY_BAND_2GHZ));
    }

    public void testGetStateForDmmDeviceCarPlay() {
        DeviceMirrorDevice device = Mockito.mock(DeviceMirrorDevice.class);

        assertEquals(TransitionState.STARTED_CARPLAY,
                CmsUtils.getStateForDmmDevice(device,
                        DeviceInformation.DeviceCapability.CAP_CARPLAY));
    }

    public void testGetStateForDmmDeviceCarLife() {
        DeviceMirrorDevice device = Mockito.mock(DeviceMirrorDevice.class);

        assertEquals(TransitionState.STARTED_CARLIFE,
                CmsUtils.getStateForDmmDevice(device,
                        DeviceInformation.DeviceCapability.CAP_CARLIFE));
    }

    public void testGetStateForDmmDeviceAndroidAuto() {
        DeviceMirrorDevice device = Mockito.mock(DeviceMirrorDevice.class);

        assertEquals(TransitionState.STARTED_ANDROID_AUTO,
                CmsUtils.getStateForDmmDevice(device,
                        DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO));
    }

    public void testGetStateForDmmDeviceWirelessCarPlayIfUsbDeviceIsNull() {
        DeviceMirrorDevice device = Mockito.mock(DeviceMirrorDevice.class);

        assertEquals(TransitionState.STARTED_WIFI5_CARPLAY,
                CmsUtils.getStateForDmmDevice(device,
                        DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY));
    }

    public void testGetStateForDmmDeviceWirelessCarPlay() {
        DeviceMirrorDevice device = Mockito.mock(DeviceMirrorDevice.class);
        Mockito.when(device.getUsbDevice()).thenReturn(getDefaultUsbDevice());
        assertEquals(TransitionState.STARTED_WIFI5_CARPLAY_WITH_USB,
                CmsUtils.getStateForDmmDevice(device,
                        DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY));
    }

    public void testGetStateForDmmDeviceWirelessAndroidAutoIfUsbDeviceIsNull() {
        DeviceMirrorDevice device = Mockito.mock(DeviceMirrorDevice.class);

        assertEquals(TransitionState.STARTED_WIFI5_ANDROID_AUTO,
                CmsUtils.getStateForDmmDevice(device,
                        DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO));
    }

    public void testGetStateForDmmDeviceWirelessAndroidAuto() {
        DeviceMirrorDevice device = Mockito.mock(DeviceMirrorDevice.class);
        Mockito.when(device.getUsbDevice()).thenReturn(getDefaultUsbDevice());
        assertEquals(TransitionState.STARTED_WIFI5_ANDROID_AUTO_WITH_USB,
                CmsUtils.getStateForDmmDevice(device,
                        DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO));
    }

    public void testGetStateForDmmDeviceIfCapabilityIsInvalid() {
        DeviceMirrorDevice device = Mockito.mock(DeviceMirrorDevice.class);
        assertNull(
                CmsUtils.getStateForDmmDevice(device,
                        DeviceInformation.DeviceCapability.CAP_INVALID));
    }

    public void testGetLinkCapabilityStateIsActive() {
        assertEquals(DeviceInformation.DeviceCapabilityState.ACTIVE,
                CmsUtils.getLinkCapabilityState(
                        DeviceMirrorStatus.LINK_STATUS_ACTIVATED.ordinal()));
        assertEquals(DeviceInformation.DeviceCapabilityState.ACTIVE,
                CmsUtils.getLinkCapabilityState(
                        DeviceMirrorStatus.LINK_STATUS_SHOW_VIDEO.ordinal()));
        assertEquals(DeviceInformation.DeviceCapabilityState.ACTIVE,
                CmsUtils.getLinkCapabilityState(
                        DeviceMirrorStatus.LINK_STATUS_AAP_FRX.ordinal()));
        assertEquals(DeviceInformation.DeviceCapabilityState.ACTIVE,
                CmsUtils.getLinkCapabilityState(
                        DeviceMirrorStatus.LINK_STATUS_AAP_USERSWITCH.ordinal()));
    }

    public void testGetLinkCapabilityStateIsDisactive() {
        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                CmsUtils.getLinkCapabilityState(
                        DeviceMirrorStatus.LINK_STATUS_DEACTIVATED.ordinal()));
        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                CmsUtils.getLinkCapabilityState(
                        DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR.ordinal()));
        assertEquals(DeviceInformation.DeviceCapabilityState.DISACTIVE,
                CmsUtils.getLinkCapabilityState(
                        DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED.ordinal()));
    }

    public void testGetLinkCapabilityStateIsDisposing() {
        assertEquals(DeviceInformation.DeviceCapabilityState.DISPOSING,
                CmsUtils.getLinkCapabilityState(
                        DeviceMirrorStatus.LINK_STATUS_DEACTIVATING.ordinal()));
    }

    public void testGetLinkCapabilityStateIsStandby() {
        assertEquals(DeviceInformation.DeviceCapabilityState.STANDBY,
                CmsUtils.getLinkCapabilityState(
                        DeviceMirrorStatus.LINK_STATUS_ACTIVATING.ordinal()));
    }

    public void testGenerateWifiApPassword() {
        int trials = 1000;
        for (int i = 0; i < trials; i++) {
            String password = CmsUtils.generateWifiApPassword();
            assertNotNull(password);
            assertEquals(32, password.length());
            assertTrue(password.matches(".*\\d.*"));
            assertTrue(password.matches(".*[a-z].*"));
            assertTrue(password.matches(".*[A-Z].*"));
            assertTrue(password.matches(".*[@!?+-_;:#&$%,.()<>].*"));
        }
    }

    public void testWrongWifiApConfig() {
        WifiConfiguration c1 = Mockito.mock(WifiConfiguration.class);
        WifiConfiguration c2 = Mockito.mock(WifiConfiguration.class);

        c1.apBand = 1;
        c2.apBand = 1;
        c1.apChannel = 1;
        c2.apChannel = 1;
        c1.SSID = "test";
        c2.SSID = null;
        BitSet key = new BitSet();
        BitSet algor = new BitSet();
        c1.allowedAuthAlgorithms = algor;
        c2.allowedAuthAlgorithms = algor;
        c1.allowedKeyManagement = key;
        c2.allowedKeyManagement = key;

        assertFalse(CmsUtils.wrongWifiApConfig(c1, c2));

        c1.SSID = "test";
        c2.SSID = "another test";

        assertTrue(CmsUtils.wrongWifiApConfig(c1, c2));

        c1.SSID = "test";
        c2.SSID = null;
        c1.allowedAuthAlgorithms = new BitSet();
        c2.allowedAuthAlgorithms = new BitSet();
        c1.allowedAuthAlgorithms.set(1);
        c2.allowedAuthAlgorithms.set(2);

        assertTrue(CmsUtils.wrongWifiApConfig(c1, c2));

        c1.allowedAuthAlgorithms = algor;
        c2.allowedAuthAlgorithms = algor;
        c1.allowedKeyManagement = new BitSet();
        c2.allowedKeyManagement = new BitSet();
        c1.allowedKeyManagement.set(1);
        c2.allowedKeyManagement.set(2);

        assertTrue(CmsUtils.wrongWifiApConfig(c1, c2));
    }

    public void testCheckWifiSsid() {
        assertTrue(CmsUtils.checkWifiSsid("another", "test"));
        assertFalse(CmsUtils.checkWifiSsid("test", null));
        assertFalse(CmsUtils.checkWifiSsid("test", "test"));
    }

    public void testIsActionForbiddenInSuspend() {
        assertTrue(CmsUtils.isActionForbiddenInSuspend(TransitionEvent.EV_START_WIFI_CARPLAY_AUTO));
        assertTrue(CmsUtils.isActionForbiddenInSuspend(TransitionEvent.EV_START_WIFI_ANDROID_AUTO_AUTO));
        assertTrue(CmsUtils.isActionForbiddenInSuspend(TransitionEvent.EV_START_ANDROID_AUTO_AUTO));
        assertTrue(CmsUtils.isActionForbiddenInSuspend(TransitionEvent.EV_START_WIFI_CARPLAY_FORCE));
        assertTrue(CmsUtils.isActionForbiddenInSuspend(TransitionEvent.EV_START_WIFI_ANDROID_AUTO_FORCE));
        assertTrue(CmsUtils.isActionForbiddenInSuspend(TransitionEvent.EV_START_ANDROID_AUTO_FORCE));
        assertFalse(CmsUtils.isActionForbiddenInSuspend(TransitionEvent.EV_START_CARPLAY_AUTO));
    }

    public void testParseConfig() throws IOException {
        WifiConfiguration config = new WifiConfiguration();
        config.SSID = "test";
        WifiConfiguration result = CmsUtils.parseConfig(Base64
                .encodeToString(config.getBytesForBackup(), Base64.DEFAULT));

        assertEquals(result.SSID, config.SSID);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(baos);
        out.writeUTF("AAAA");
        result = CmsUtils.parseConfig(Base64
                .encodeToString(baos.toByteArray(), Base64.DEFAULT));

        assertNull(result);
    }

    public void testIntToBoolean() {
        int value = 1;
        assertTrue(CmsUtils.intToBoolean(value));

        while (value == 1) {
            value = new Random().nextInt();
        }
        assertFalse(CmsUtils.intToBoolean(value));
    }

    public void testDropDuplicatedEntries() {
        Queue<String> queue = new LinkedList<>();
        queue.add("a");
        queue.add("b");
        queue.add("c");
        queue.add("a");
        queue.add("a");
        queue.add("c");
        queue.add("e");
        queue.add("b");
        Map<String, AtomicInteger> expectedResult = new HashMap<>();
        expectedResult.put("a", new AtomicInteger(2));
        expectedResult.put("b", new AtomicInteger(1));
        expectedResult.put("c", new AtomicInteger(1));
        expectedResult.put("e", new AtomicInteger(0));

        Map<String, AtomicInteger> result = dropDuplicatedEntries(queue);
        assertEquals(expectedResult.keySet(), result.keySet());
        if (result.size() != expectedResult.size()) {
            fail();
        }

        List<AtomicInteger> resVal = new ArrayList<>(result.values());
        List<AtomicInteger> expVal = new ArrayList<>(expectedResult.values());

        for (int i = 0; i < result.size(); i++) {
            assertEquals(resVal.get(i).get(), expVal.get(i).get());
        }
    }

    private WifiManager configureMockWifiManager(int state, int band) {
        WifiManager manager = Mockito.mock(WifiManager.class);
        Mockito.when(manager.getWifiApState()).thenReturn(state);
        WifiConfiguration wifiConfiguration = Mockito.mock(WifiConfiguration.class);
        wifiConfiguration.apBand = band;
        Mockito.when(manager.getWifiApConfiguration()).thenReturn(wifiConfiguration);
        return manager;
    }
}
