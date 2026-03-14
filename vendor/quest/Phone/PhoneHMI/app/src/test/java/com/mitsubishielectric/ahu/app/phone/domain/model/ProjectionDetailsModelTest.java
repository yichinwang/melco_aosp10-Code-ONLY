/**
 * @file      ProjectionDetailsModelTest.java
 * @brief     Test class for ProjectionDetails functionality.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.Context;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceEventHandler;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceEventListener;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceEventHandler;
import com.mitsubishielectric.ahu.app.phone.domain.hmidata.PhoneServiceInterface;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief This is the test class used to handle the Projection interface details.
 */
@Config(manifest = Config.NONE)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({BidiFormatter.class, DeviceServiceInterface.class, PhoneServiceEventHandler.class, DeviceServiceEventListener.class})
@RunWith(PowerMockRunner.class)
public class ProjectionDetailsModelTest {

//    /**
//     * Instance of PowerMockRule
//     */
//    @Rule
//    public PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of Context class.
     */
    private DeviceData mDeviceData;

    /**
     *Represents Screen active status.
     */
    private boolean  mActive=false;

    /**
     * Represents the PhoneService.
     */
    private String mService = "mPhoneServiceInterface";

    /**
     * Represents the  Device manager service.
     */
    private String mDeviceService = "mDeviceServiceInterface";

    /**
     * Represents the Projection Status Change Listener.
     */
    private String mProjectionStatusChangeListener = "mIProjectionStatusChangeListener";

    /**
     * Instance of Device manager service.
     */
    @Mock
    private DeviceServiceInterface mDeviceServiceInterface;

    /**
     * Instance of PhoneServiceInterface
     */
    @Mock
    private PhoneServiceInterface mPhoneServiceInterface;

    /**
     * Instance of DeviceSettingsModel
     */
//    @InjectMocks
    private ProjectionDetailsModel mProjectionDetailsModel;

    /**
     * Instance of IStatusChange class.
     */
    @Mock
    IProjectionDetailsModel.IProjectionStatusChange mStatusChange;

    /**
     * Model instance of IProjectionStatusChange
     */
    @Mock
    private IProjectionDetailsModel.IProjectionStatusChange mIProjectionStatusChangeListener;



    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setup()throws  Exception{
        PowerMockito.suppress(MemberMatcher.constructor(DeviceServiceEventHandler.class));
        PowerMockito.suppress(MemberMatcher.constructor(DeviceServiceEventListener.class));
        PowerMockito.suppress(MemberMatcher.constructor(PhoneServiceEventHandler.class));
        mProjectionDetailsModel = (ProjectionDetailsModel) ProjectionDetailsModel.getInstance();

        Field deviceService = mProjectionDetailsModel.getClass().getDeclaredField(mDeviceService);
        deviceService.setAccessible(true);
        deviceService.set(mProjectionDetailsModel, mDeviceServiceInterface);

        Field profileDetailsModel = mProjectionDetailsModel.getClass().getDeclaredField(mProjectionStatusChangeListener);
        profileDetailsModel.setAccessible(true);
        profileDetailsModel.set(mProjectionDetailsModel, mIProjectionStatusChangeListener);
        mDeviceData =new DeviceData();
        mDeviceData.setDeviceId("45788");
        BidiFormatter bidiFormatter=mock(BidiFormatter.class);
        DeviceServiceInterface deviceServiceInterface=mock(DeviceServiceInterface.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        PowerMockito.mockStatic(DeviceServiceInterface.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(DeviceServiceInterface.getInstance()).thenReturn(deviceServiceInterface);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("a");
        MockitoAnnotations.initMocks(this);
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap=new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,0);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_A2DP_PROFILE,7);
        profileMap.put(PhoneHmiConstants.KEY_AVRCP_PROFILE,8);
        profileMap.put(PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE,4);
        profileMap.put(PhoneHmiConstants.KEY_CAR_PLAY_PROFILE,5);
        profileMap.put(PhoneHmiConstants.KEY_CAR_LIFE_PROFILE,6);
        mDeviceData.setProfileMap(profileMap);
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = ProjectionDetailsModel.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(mProjectionDetailsModel);
    }

    /**
     * @brief Method used to set projection status change listener object.
     */
    @Test
    public void test_setStatusChangeListener() {
        mProjectionDetailsModel.setStatusChangeListener(mIProjectionStatusChangeListener);
    }

    /**
     * @brief Test function used to remove listener from connected device.
     */
    @Test
    public void test_removeListener() {
        mProjectionDetailsModel.removeListener();
    }



    /**
     * @brief Test used to start the projection request to service.
     */
    @Test
    public void test_startProjection() {
        DeviceData deviceData = mDeviceData;
        int projectionProfileType = PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE;
        mProjectionDetailsModel.startProjection(deviceData, projectionProfileType); }

    /**
     * @brief Test used to stop the projection request to service.
     */
    @Test
    public void test_stopProjection() {
        DeviceData deviceData = mDeviceData;
        int projectionProfileType = PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE;
        mProjectionDetailsModel.stopProjection(deviceData, projectionProfileType);
    }

    /**
     * @brief Test method used to notify the USB device inserted information.
     */
    @Test
    public void test_onUsbDeviceAttached() {
        DeviceData deviceData = mDeviceData;
        mProjectionDetailsModel.onUsbDeviceAttached(deviceData);
    }

    /**
     * @brief Test method used to notify the USB device removed information.
     */
    @Test
    public void test_onUsbDeviceDetached() {
        DeviceData deviceData = mDeviceData;
        mProjectionDetailsModel.onUsbDeviceDetached(deviceData);
    }
    @Test
    public void test_onUsbDeviceDetached_null() throws Exception {
        DeviceData deviceData = mDeviceData;
        Field filed = ProjectionDetailsModel.class.getDeclaredField("mIProjectionStatusChangeListener");
        filed.setAccessible(true);
        filed.set(mProjectionDetailsModel, null);
        mProjectionDetailsModel.onUsbDeviceDetached(deviceData);
    }

    @Test
    public void test_setLastActiveProjectionScreen() {
        mProjectionDetailsModel.setLastActiveProjectionScreen(true);
    }

    @Test
    public void test_getLastActiveProjectionScreen() {
        mProjectionDetailsModel.getLastActiveProjectionScreen();
    }

    @Test
    public void test_isAaAutoConnection() {
        mProjectionDetailsModel.isAaAutoConnection(mDeviceData);
    }

    /**
     * @brief Test method used  test SetStatusChangeListener
     */
    @Test
    public void test_setStatusChangeListenerNull() throws Exception {
        mProjectionDetailsModel.setStatusChangeListener(null);
    }

    /**
     * @brief Test method used  test stopActiveProjection
     */
    @Test
    public void test_stopActiveProjection() throws Exception {
        mProjectionDetailsModel.stopActiveProjection();
    }

    /**
     * @brief Test method used  test getActiveProjectionProfile
     */
    @Test
    public void test_getActiveProjectionProfile() throws Exception {
        int result = mProjectionDetailsModel.getActiveProjectionProfile();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test method used  test getActiveProjectionDeviceId
     */
    @Test
    public void test_getActiveProjectionDeviceId() throws Exception {
        String result = mProjectionDetailsModel.getActiveProjectionDeviceId();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test method used test AddListener
     */
    @Test
    public void test_addListener() throws Exception {
        mProjectionDetailsModel.addListener();
    }

    /**
     * @brief Test method used test StartProjection
     */
    @Test
    public void test_startProjectionNull() throws Exception {
        mProjectionDetailsModel.startProjection(new DeviceData(null, null, Arrays.<String>asList
                ("String")), 0);
    }

    /**
     * @brief Test method used test StopProjection
     */
    @Test
    public void test_stopProjectionNull() throws Exception {
        mProjectionDetailsModel.stopProjection(new DeviceData(null, null, Arrays.<String>asList
                ("String")), 0);
    }

    /**
     * @brief Test method used test OnUsbDeviceAttached
     */
    @Test
    public void test_onUsbDeviceAttachedNull() throws Exception {
        mProjectionDetailsModel.onUsbDeviceAttached(new DeviceData(null, null, Arrays
                .<String>asList("String")));
    }

    /**
     * @brief Test method used test OnUsbDeviceDetached
     */
    @Test
    public void test_onUsbDeviceDetachedNull() throws Exception {
        mProjectionDetailsModel.onUsbDeviceDetached(new DeviceData(null, null, Arrays
                .<String>asList("String")));
    }

    /**
     * @brief Test method used test GetSupportingProjection
     */
    @Test
    public void test_getSupportingProjection() throws Exception {
        List<Integer> result = mProjectionDetailsModel.getSupportingProjection(new DeviceData
                (null,
                        null,
                        Arrays.<String>asList("String")));
        Assert.assertNotEquals(Arrays.<Integer>asList(Integer.valueOf(0)), result);
    }

    /**
     * @brief Test method used  test StartProjectionWithId
     */
    @Test
    public void test_startProjectionWithId() throws Exception {
        mProjectionDetailsModel.startProjectionWithId(0, 0);
    }

    /**
     * @brief Test method used  test OnCallTransferPopupWaitPressed
     */
    @Test
    public void test_onCallTransferPopupWaitPressed() throws Exception {
        mProjectionDetailsModel.onCallTransferPopupWaitPressed(0, 0);
    }

    /**
     * @brief Test method used  test onSwitchProjectionPopupClick
     */
    @Test
    public void test_onSwitchProjectionPopupClick() throws Exception {
        mProjectionDetailsModel.onSwitchProjectionPopupClick(0, 0, 0);
    }

    /**
     * @brief Test method used  test showProjection
     */
    @Test
    public void test_showProjection() throws Exception {
        mProjectionDetailsModel.showProjection(0);
    }

    /**
     * @brief Test method used  test isWirelessCpWifeModeSupportedDeviceActive
     */
    @Test
    public void test_isWirelessCpWifeModeSupportedDeviceActive() throws Exception {
        mProjectionDetailsModel.isWirelessCpWifeModeSupportedDeviceActive();
    }
}