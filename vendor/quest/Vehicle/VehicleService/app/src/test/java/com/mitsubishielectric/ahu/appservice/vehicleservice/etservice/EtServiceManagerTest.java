/**
 * @file       EtServiceManager.java
 * @brief      This file contains the Junit test cases for EtServiceManagerTest class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Merlin Thomas
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice;

import android.content.Context;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.constant.EtServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant.HvacUtil;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.etserviceinterface.EtServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.etserviceinterface.IEtServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceListener;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * Test for EtServiceManager class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({IEtServiceListener.class,HvacUtil.class, VehicleCpuComManager.class,
        VehiclePwrManager.class,Context.class,ISystemStateListener.class, StatusBarSupport.class,
        AbstractCommand.class,EtFormatter.class,EtServiceManager.class,Utils.class})
public class EtServiceManagerTest {
    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();
    /**
     * Variable to store object of Context
     */
    @Mock
    Context mContext;


    @Mock
    Utils mUtils;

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
     * Variable to store object of StatusBarSupport
     */
    @Mock
    StatusBarSupport mStatusBarSupport;

    /**
     * Variable to store object of RemoteCallbackList
     */
    @Mock
    RemoteCallbackList<IHvacServiceListener> remoteCallbackList;

    /**
     * Variable to store object of EtServiceManager
     */
    EtServiceManager etServiceManager;

    /**
     * @brief Set Private variable.
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = etServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(etServiceManager, value);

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
        when(remoteCallbackList.beginBroadcast()).thenReturn(2);
        PowerMockito.mockStatic(StatusBarSupport.class);
        when(StatusBarSupport.getInstance(mContext)).thenReturn(mStatusBarSupport);

        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));

        etServiceManager = EtServiceManager.getInstance();
        Field contextField = etServiceManager.getClass().getDeclaredField("mContext");
        FieldSetter.setField(etServiceManager, contextField, mContext);

        PowerMockito.mockStatic(Utils.class);
        when(Utils.getStringResource(mContext, EtServiceConstants.ResourceConstant.EXT)).thenReturn("data");
    }

    /**
     * @brief Method to test getInstance
     */
    @Test
    public void testGetInstance() throws Exception {
        EtServiceManager result = EtServiceManager.getInstance();
        Assert.assertEquals(etServiceManager, result);
    }

    /**
     * @brief Method to test setContext
     */
    @Test(expected = Exception.class)
    public void testSetContext() throws Exception {
        etServiceManager.setContext(mContext);
    }

    /**
     * @brief Method to test setContext
     */
    @Test
    public void testSetContextNull() throws Exception {
        etServiceManager.setContext(null);
    }

    /**
     * @brief Method to test getStatus
     */
    @Test
    public void testGetStatus() throws Exception {
        int value = 0;
        Field stepExprField = etServiceManager.getClass().getDeclaredField("mExtTempUnit");
        FieldSetter.setField(etServiceManager, stepExprField, value);

        int result = etServiceManager.getStatus(EtServiceInterfaceConstants.Kind.ET_UNIT);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test subscribeEtServiceListener
     */
    @Test
    public void testSubscribeEtServiceListener() throws Exception {
        IEtServiceListener iEtServiceListener = mock(IEtServiceListener.class);
        etServiceManager.subscribeEtServiceListener(iEtServiceListener);
    }

    /**
     * @brief Method to test unsubscribeEtServiceListener
     */
    @Test
    public void testUnsubscribeEtServiceListener() throws Exception {
        IEtServiceListener iEtServiceListener = mock(IEtServiceListener.class);
        etServiceManager.unsubscribeEtServiceListener(iEtServiceListener);
    }

    /**
     * @brief Method to test updateStatusBar
     */
    @Test
    public void testUpdateStatusBarSensorPresent() throws Exception {

        EtFormatter mEtFormatter=mock(EtFormatter.class);

        setPrivateField("mEtFormatter",mEtFormatter);

        when(mEtFormatter.getVehicleModel()).thenReturn(VsmServiceInterfaceConstants.VehicleModelString
                .G_CHEROKEE);


        int value = EtServiceConstants.ProxyStatus.PRESENT;
        Field stepExprField = etServiceManager.getClass().getDeclaredField("mExtTempSensorPresentStatus");
        FieldSetter.setField(etServiceManager, stepExprField, value);

        value =  EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
        stepExprField = etServiceManager.getClass().getDeclaredField("mExtTempValue");
        FieldSetter.setField(etServiceManager, stepExprField, value);

        Method privateMethod = etServiceManager.getClass().
                getDeclaredMethod("updateStatusBar");
        privateMethod.setAccessible(true);
        privateMethod.invoke(etServiceManager);
    }

    /**
     * @brief Method to test updateStatusBar
     */
    @Test
    public void testUpdateStatusBarSensorAbsent() throws Exception {
        int value = EtServiceConstants.ProxyStatus.ABSENT;
        Field stepExprField = etServiceManager.getClass().getDeclaredField("mExtTempSensorPresentStatus");
        FieldSetter.setField(etServiceManager, stepExprField, value);

        value =  EtServiceInterfaceConstants.INVALID_EXT_TEMP_VALUE;
        stepExprField = etServiceManager.getClass().getDeclaredField("mExtTempValue");
        FieldSetter.setField(etServiceManager, stepExprField, value);

        Method privateMethod = etServiceManager.getClass().
                getDeclaredMethod("updateStatusBar");
        privateMethod.setAccessible(true);
        privateMethod.invoke(etServiceManager);
    }

    /**
     * @brief Method to test notifyStatus
     */
    @Test(expected = Exception.class)
    public void testNotifyStatus() throws Exception {
        etServiceManager.notifyStatus(EtServiceInterfaceConstants.Kind.ET_UNIT, 0);
    }

    /**
     * @brief Method to test notifyConfigValue
     */
    @Test(expected = Exception.class)
    public void testNotifyConfigValue() throws Exception {
        etServiceManager.notifyConfigValue(VehicleServiceConstants.VehicleProxy.EXTERNAL_TEMPERATURE_SENSOR, 0);
    }

    /**
     * @brief Method to test setStatusBarTempText
     */
    @Test
    public void testSetStatusBarTempText() throws Exception {
        etServiceManager.setStatusBarTempText("EXT");
    }

    /**
     * @brief Method to test getColorBasedBitmap
     */
    @Test
    public void testGetColorBasedBitmap() throws Exception {
        Method method=null;

        method= etServiceManager.getClass().getDeclaredMethod("getColorBasedBitmap",String.class,int.class,int.class);
        method.setAccessible(true);
        method.invoke(etServiceManager,"sss",1,1);
    }

    /**
     * @brief Method to test getTemperatureUnit
     */
    @Test
    public void testGetTemperatureUnit() throws Exception {
        Method method=null;

        method= etServiceManager.getClass().getDeclaredMethod("getTemperatureUnit");
        method.setAccessible(true);
        method.invoke(etServiceManager);
    }
}