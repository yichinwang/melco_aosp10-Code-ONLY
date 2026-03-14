/**
 * @file       VsmServiceManager.java
 * @brief      This file contains the Junit test cases for VsmServiceManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suvindas E
 */
package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.applicationsupport.ApplicationSupportManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ddcontrols.DdControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.infotainment.InfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountSettingsManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * Test for VsmServiceManager class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*","androidx.*" })
@PrepareForTest({VsmFormatter.class, VehicleCpuComManager.class, IsmManager.class,SettingDataSource.class,IPersonalAccountListener.Stub.class,VsmFormatter.class,
        VehiclePwrManager.class, Context.class, InfotainmentStateManager.class,
        ISystemStateListener.class, AbstractCommand.class, DdControlManager.class,
        PersonalAccountSettingsManager.class})
public class VsmServiceManagerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * Variable to store object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store object of VsmFormatter
     */
    @Mock
    VsmFormatter mVsmFormatter;

    /**
     * Variable to store object of VehicleCpuComManager
     */
    @Mock
    VehicleCpuComManager mVehicleCpuComManager;

    /**
     * Variable to store object of VehiclePwrManager
     */
    @Mock
    VehiclePwrManager mVehiclePwrManager;

    /**
     * Variable to store object of IsmManager
     */
    @Mock
    IsmManager mIsmManager;

    /**
     * Variable to store object of DdControlManager
     */
    @Mock
    DdControlManager mDdControlManager;

    /**
     * Variable to store object of CpuComServiceListener
     */
    @Mock
    ICpuComServiceListener.Stub iCpuComServiceListener;

    /**
     * Variable to store object of FeatureSetServiceManager
     */
    @Mock
    FeatureSetServiceManager mFeatureSetServiceManager;

    /**
     * Variable to store object of VsmServiceManager
     */
    VsmServiceManager mVsmServiceManager;

    /**
     * @brief Set Private variable.
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVsmServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVsmServiceManager, value);

    }
    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(VehicleCpuComManager.class);
        when(VehicleCpuComManager.getInstance()).thenReturn(mVehicleCpuComManager);
        PowerMockito.mockStatic(VehiclePwrManager.class);
        when(VehiclePwrManager.getInstance()).thenReturn(mVehiclePwrManager);
        PowerMockito.mockStatic(DdControlManager.class);
        when(DdControlManager.getInstance()).thenReturn(mDdControlManager);
        PowerMockito.mockStatic(IsmManager.class);
        when(IsmManager.getInstance()).thenReturn(mIsmManager);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        suppress(constructor(IPersonalAccountListener.Stub.class));
        PowerMockito.mockStatic(PersonalAccountSettingsManager.class);

        PersonalAccountSettingsManager personalAccountSettingsManager=mock(PersonalAccountSettingsManager.class);
        when(PersonalAccountSettingsManager.getInstance()).thenReturn(personalAccountSettingsManager);
        mVsmServiceManager = VsmServiceManager.getInstance();
        setPrivateField("mVsmFormatter",mVsmFormatter);
    }

    /**
     * @brief Method to test setContext
     */
    @Test
    public void testSetContext() throws Exception {
        mVsmServiceManager.setContext(mContext);
    }

    /**
     * @brief Method to test setStatus
     */
    @Test
    public void testSetStatus() throws Exception {
        mVsmServiceManager = VsmServiceManager.getInstance();
        mVsmServiceManager.setStatus(0, 0);
    }

    /**
     * @brief Method to test getStatus
     */
    @Test
    public void testGetStatus() throws Exception {
        int result = mVsmServiceManager.getStatus(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test subscribeServiceListner
     */
    @Test
    public void testSubscribeServiceListner() throws Exception {
        mVsmServiceManager.subscribeServiceListner(null);
    }

    /**
     * @brief Method to test unsubscribeServiceListner
     */
    @Test
    public void testUnsubscribeServiceListner() throws Exception {
        mVsmServiceManager.unsubscribeServiceListner(null);
    }

    /**
     * @brief Method to test subscribeVsmServiceListener
     */
    @Test
    public void testSubscribeVsmServiceListener() throws Exception {
        mVsmServiceManager.subscribeVsmServiceListener(0, null);
    }

    /**
     * @brief Method to test unsubscribeVsmServiceListener
     */
    @Test
    public void testUnsubscribeVsmServiceListener() throws Exception {
        mVsmServiceManager.unsubscribeVsmServiceListener(0, null);
    }

    /**
     * @brief Method to test notifyStatus
     */
    @Test
    public void testNotifyStatus() throws Exception {
        mVsmServiceManager.notifyStatus(0, 0);
    }

    /**
     * @brief Method to test getTelematicSettingReq
     */
    @Test
    public void testGetTelemtaicSettingReq() throws Exception {
        when(mVsmFormatter.getTelematicSettingReq()).thenReturn(new TelematicSettingReq());
        TelematicSettingReq result = mVsmServiceManager.getTelemtaicSettingReq();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test getSettingList
     */
    @Test
    public void testGetSettingList() throws Exception {
        PowerMockito.mockStatic(SettingDataSource.class);
        when(SettingDataSource.getInstance()).thenReturn(mock(SettingDataSource.class));
        List<SettingsListItem> result = mVsmServiceManager.getSettingList(0);

    }

    /**
     * @brief Method to test getEpbAvailability
     */
    @Test
    public void testGetEpbAvailability() throws Exception {
        when(mFeatureSetServiceManager.isHvacFeatureAvailable(anyInt())).thenReturn(true);

        boolean result = mVsmServiceManager.getEpbAvailability();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to test setMaintenanceMode
     */
    @Test
    public void testSetMaintenanceMode() throws Exception {
        mVsmServiceManager.setMaintenanceMode(0);
    }

    /**
     * @brief Method to test batteryResetResponse
     */
    @Test
    public void test_batteryResetResponse() throws Exception {
        byte[] data = {0, 1};
        mVsmServiceManager.batteryResetResponse(data);
    }

    /**
     * @brief Method to test rtcGetResponse
     */
    @Test
    public void test_rtcGetResponse() throws Exception {
        byte[] data = {0, 1, 2, 3, 4, 5, 6, 7};
        mVsmServiceManager.rtcGetResponse(data);
    }

    /**
     * @brief Method to test getTimerRunningStatus
     */
    @Test
    public void test_getTimerRunningStatus() {
        mVsmServiceManager.getTimerRunningStatus();
    }

}

