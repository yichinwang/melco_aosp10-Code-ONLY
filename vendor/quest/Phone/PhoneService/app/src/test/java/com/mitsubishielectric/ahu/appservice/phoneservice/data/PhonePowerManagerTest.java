/**
 * @file PhonePowerManagerTest.java
 * @brief Test class for PhonePowerManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Chinchu Jose A
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.ComponentName;
import android.os.IBinder;
import android.os.Message;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Test class for PhonePowerManager.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({ExtSrvManager.class,VehiclePowerServiceManager.class})
public class PhonePowerManagerTest {

    /**
     * Instance of PowerMockRule.
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of PhonePowerManager.
     */
    PhonePowerManager mPhonePowerManager;

    /**
     * Instance of ExtSrvManager.
     */
    @Mock
    ExtSrvManager mExtSrvManager;

    /**
     * Instance of VehiclePowerServiceManager.
     */
    VehiclePowerServiceManager mVehiclePowerServiceManager;

    /**
     * @brief Private Method used to initialize the data members in PhoneServiceManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName,Object value) throws Exception{
        Field privateField = mPhonePowerManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mPhonePowerManager, value);

    }

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ExtSrvManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        mPhonePowerManager = PhonePowerManager.getInstance();
        mVehiclePowerServiceManager = PowerMockito.mock(VehiclePowerServiceManager.class);
        setPrivateField("mVehiclePowerServiceManager", mVehiclePowerServiceManager);

    }

    /**
     * @brief Testcase for GetInstance Method
     */
    @Test
    public void test_getInstance() throws Exception {
        PhonePowerManager result = PhonePowerManager.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief @brief Testcase for GetInstance Method
     */
    @Test
    public void test_init() throws Exception {
        mPhonePowerManager.init();
    }

    /**
     * @brief @brief Testcase for GetInstance Method with vehiclePowerServiceBinder
     */
    @Test
    public void test_init_withVehiclePowerServiceBinder() throws Exception {
        IBinder vehiclePowerServiceBinder = mock(IBinder.class);
        when(ExtSrvManager.getInstance().getService(Const.VEHICLE_POWER_SERVICE)).thenReturn(vehiclePowerServiceBinder);
        mPhonePowerManager.init();
    }

    /**
     * @brief @brief Testcase for Subscribe Method with Parameter null
     */
    @Test
    public void test_subscribe_ParameterNull() throws Exception {
        mPhonePowerManager.subscribe(null);
    }

    /**
     * @brief @brief Testcase for Subscribe Method
     */
    @Test
    public void test_subscribe() throws Exception {
        IVehiclePowerServiceListener vehiclePowerServiceListener = mock(IVehiclePowerServiceListener.class);
        mPhonePowerManager.subscribe(vehiclePowerServiceListener);
    }

    /**
     * @brief Testcase for handleNotifyStopComplete Method
     */
    @Test
    public void test_handleNotifyStopComplete() throws Exception {
       mPhonePowerManager.handleNotifyStopComplete();
    }

    /**
     * @brief Testcase for handleNotifyStopComplete Method with mVehiclePowerServiceManager null.
     */
    @Test
    public void test_handleNotifyStopComplete_withVehiclePowerServiceManagernull() throws Exception {
        setPrivateField("mVehiclePowerServiceManager", null);
        mPhonePowerManager.handleNotifyStopComplete();
    }

    /**
     * @brief Testcase for resumeCompleteApp Method
     */
    @Test
    public void test_resumeCompleteApp() throws Exception {
        mPhonePowerManager.resumeCompleteApp("AAAA");
    }

    /**
     * @brief Testcase for resumeCompleteApp Method with mVehiclePowerServiceManager null.
     */
    @Test
    public void test_resumeCompleteApp_withVehiclePowerServiceManagernull() throws Exception {
        setPrivateField("mVehiclePowerServiceManager", null);
        mPhonePowerManager.resumeCompleteApp("AAAA");
    }

    /**
     * @brief Testcase for restartCompleteApp Method
     */
    @Test
    public void test_restartCompleteApp() throws Exception {
        mPhonePowerManager.restartCompleteApp("AAAA");
    }

    /**
     * @brief Testcase for restartCompleteApp Method with mVehiclePowerServiceManager null.
     */
    @Test
    public void test_restartCompleteApp_withVehiclePowerServiceManagernull() throws Exception {
        setPrivateField("mVehiclePowerServiceManager", null);
        mPhonePowerManager.restartCompleteApp("AAAA");
    }

    /**
     * @brief Testcase for handleNotifyStartComplete Method
     */
    @Test
    public void test_handleNotifyStartComplete() throws Exception {
        mPhonePowerManager.handleNotifyStartComplete();
    }

    /**
     * @brief Private method to create Object for  InnerClass of PhonePowerManager
     */
    private Object createInnerClassobject(String innerClassName) throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.PhonePowerManager$"+innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhonePowerManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mPhonePowerManager);
    }


}



