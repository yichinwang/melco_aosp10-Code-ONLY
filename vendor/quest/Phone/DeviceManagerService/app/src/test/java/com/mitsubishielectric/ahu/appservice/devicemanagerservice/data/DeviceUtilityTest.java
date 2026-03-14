/**
 * @file DeviceUtilityTest.java
 * @brief This file is for JUNIT testcases of DeviceUtility
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Jaison Peter
 */
package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothProfile;
import android.util.ArraySet;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;

import java.util.Arrays;
import java.util.Set;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


/**
 * @brief This class is for JUNIT testcases of DeviceUtility
 */
@RunWith(RobolectricTestRunner.class)
public class DeviceUtilityTest {

    @Mock
    LogUtility sLogUtility;
    @InjectMocks
    DeviceUtility deviceUtility;
    @Mock
    Object profileProxy;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void test_getConnectionStatus() throws Exception {
        int result = DeviceUtility.getConnectionStatus(new DeviceData(), 0);
        Assert.assertEquals(0, result);
    }

    @Test
    public void test_getProfileTypeId() throws Exception {
        String result = DeviceUtility.getProfileTypeId(0);
        Assert.assertEquals("HFP", result);
    }

    @Test
    public void test_getBothSupportingProfiles() throws Exception {
        DeviceUtility.getBothSupportingProfiles(new DeviceData(null, null,
                Arrays.<String>asList("String")), new DeviceData(null, null,
                Arrays.<String>asList("String")));
    }

    @Test
    public void test_getProjectionProfile() throws Exception {
        DeviceUtility.getProjectionProfile(new DeviceData(null, null,
                null));
    }

    /**
     * @brief Asserts that isWiredAaCpAvailable returns true if wired cap is present in input param and false is wired
     * cap is absent
     */
    @Test
    public void test_isWiredAaCpAvailable() {
        String wiredWifiProjectionCap = DeviceServiceConstants.Capability.ANDROID_AUTO + "; "
                + DeviceServiceConstants.Capability.WIFI_ANDROIDAUTO;
        String wifiOnlyProjectionCap = DeviceServiceConstants.Capability.WIFI_CARPLAY;

        Assert.assertTrue(DeviceUtility.isWiredAaCpAvailable(wiredWifiProjectionCap));
        Assert.assertFalse(DeviceUtility.isWiredAaCpAvailable(wifiOnlyProjectionCap));
    }

    /**
     * Assert true status when profile is enabled
     */
    @Test
    public void test_isProfileEnabled_true(){
        DeviceData deviceData =new DeviceData();
        int profile = DeviceConstants.PROFILE_CAR_PLAY;
        deviceData.setProfileEnableStatus(profile, true);

        Assert.assertTrue(DeviceUtility.isProfileEnabled(deviceData, profile));
    }

    /**
     * Assert false status when profile is disabled
     */
    @Test
    public void test_isProfileEnabled_false(){
        DeviceData deviceData =new DeviceData();
        int profile = DeviceConstants.PROFILE_CAR_PLAY;
        deviceData.setProfileEnableStatus(profile, false);

        Assert.assertFalse(DeviceUtility.isProfileEnabled(null, profile));
    }

    /**
     * Assert false status when profile is disabled
     */
    @Test
    public void test_hasCapability_true(){
        DeviceInformation deviceInfo = mock(DeviceInformation.class);
        String cap = DeviceConstants.Capability.WIFI_CARPLAY;
        Set<String> setCap = new ArraySet<>();
        setCap.add(cap);
        when(deviceInfo.getCapabilities()).thenReturn(setCap);

        Assert.assertTrue(DeviceUtility.hasCapability(deviceInfo, cap));
    }

    /**
     * Assert false status when profile is disabled
     */
    @Test
    public void test_hasCapability_false(){
        DeviceInformation deviceInfo = mock(DeviceInformation.class);
        String cap1 = DeviceConstants.Capability.WIFI_ANDROIDAUTO;
        String cap2 = DeviceConstants.Capability.WIFI_CARPLAY;
        Set<String> setCap = new ArraySet<>();
        setCap.add(cap1);
        when(deviceInfo.getCapabilities()).thenReturn(setCap);

        Assert.assertFalse(DeviceUtility.hasCapability(null, cap2));
    }

    /**
     * @brief Test true case for isTempDevice
     */
    @Test
    public void test_isTempDevice_True() {
        DeviceData deviceData = new DeviceData();
        deviceData.setBluetoothAddress(null);
        deviceData.setProjectionCapabilities("android_auto");

        Assert.assertTrue(DeviceUtility.isTempDevice(deviceData));
    }

    /**
     * @brief Test true case for isTempDevice
     */
    @Test
    public void test_isTempDevice_False() {
        DeviceData deviceData = new DeviceData();
        deviceData.setBluetoothAddress("000");
        deviceData.setProjectionCapabilities("android_auto");

        Assert.assertFalse(DeviceUtility.isTempDevice(deviceData));
    }

    /**
     * @brief Test case to invoke the closeProfileProxy method.
     */
    @Test
    public void test_closeProfileProxy() {
        //when(BluetoothAdapter.getDefaultAdapter()).thenReturn(null);
        DeviceUtility.closeProfileProxy(mock(BluetoothProfile.class),DeviceServiceConstants.PROFILE_AVRCP_CLIENT);
//        DeviceUtility.closeProfileProxy(profileProxy, 56);
    }

    /**
     * @brief Test case to invoke the getUnicodeWrapString method.
     */
    @Test
    public void test_getUnicodeWrapString() {
        DeviceUtility.getUnicodeWrapString("originalString");
    }

    @Test
    public void test_isType2TempDevice() {
        DeviceUtility.isType2TempDevice(new DeviceData());
    }

    @Test
    public void test_getProjectionProfileType_AA() {
        DeviceUtility.getProjectionProfileType(DeviceConstants.Capability.ANDROID_AUTO);
    }

    @Test
    public void test_getProjectionProfileType_CP() {
        DeviceUtility.getProjectionProfileType(DeviceConstants.Capability.CARPLAY);
    }

    @Test
    public void test_getProjectionProfileType_CL() {
        DeviceUtility.getProjectionProfileType(DeviceConstants.Capability.CARLIFE);
    }

    @Test
    public void test_getProjectionProfileType_null() {
        DeviceUtility.getProjectionProfileType(null);
    }

    @Test
    public void test_getProjectionProfileType_default() {
        DeviceUtility.getProjectionProfileType("lastActiveCap");
    }

    @Test
    public void test_getMaxPairedDeviceCount() {
        DeviceUtility.getMaxPairedDeviceCount(null);
    }
}
