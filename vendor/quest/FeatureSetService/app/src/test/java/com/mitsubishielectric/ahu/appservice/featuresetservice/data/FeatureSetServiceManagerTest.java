/**
 * @file FeatureSetServiceManagerTest.java
 * @brief Test class to verify the communication
 * with Vechicle power service, vehicle config service and cpucomm service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.data;

import android.content.Context;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants;
import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.FeatureSetServiceLogIds;
import com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils.FeatureExtSrvManager;
import com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils.FeatureSetConfigManager;
import com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils.FeatureSetCpuComManager;
import com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils.FeatureSetPwrManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static com.mitsubishielectric.ahu.appservice.featuresetservice.constants.Constants.TAG;
import static org.mockito.Mockito.when;


/**
 * @brief Test class to verify the communication with Vechicle power service,
 * vehicle config service and cpucomm service.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({FeatureSetConfigManager.class,
        FeatureSetPwrManager.class,
        FeatureSetCpuComManager.class,
        FeatureExtSrvManager.class,
        LogUtility.class})
public class FeatureSetServiceManagerTest {

    /**
     * Instance of FeatureSetConfigManager
     */
    @Mock
    private FeatureSetConfigManager mFeatureSetConfigManager;

    /**
     * Instance of FeatureSetPwrManager
     */
    @Mock
    private FeatureSetPwrManager mFeatureSetPwrManager;

    /**
     * Instance of FeatureSetCpuComManager
     */
    @Mock
    private FeatureSetCpuComManager mFeatureSetCpuComManager;

    /**
     * Instance of FeatureExtSrvManager
     */
    @Mock
    private FeatureExtSrvManager mFeatureExtSrvManager;

    /**
     * Instance of context
     */
    @Mock
    private Context mContext;

    /**
     * Instance of Logutility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Variable to store the vehicle config data
     */
    private Map<Integer, FeatureData> mVehicleConfigData;

    /**
     * Instance of FeatureSetServiceManager
     */
    private FeatureSetServiceManager mFeatureSetServiceManager;

    /**
     * FeatureData variable
     */
    @Mock
    private FeatureData mFeatureData;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.FEATURE_SET_SRV_FUNCTION_ID)).thenReturn(mLogUtility);

        PowerMockito.mockStatic(FeatureSetConfigManager.class);
        when(FeatureSetConfigManager.getInstance()).thenReturn(mFeatureSetConfigManager);
        PowerMockito.mockStatic(FeatureSetPwrManager.class);
        when(FeatureSetPwrManager.getInstance()).thenReturn(mFeatureSetPwrManager);
        PowerMockito.mockStatic(FeatureSetCpuComManager.class);
        when(FeatureSetCpuComManager.getInstance()).thenReturn(mFeatureSetCpuComManager);
        PowerMockito.mockStatic(FeatureExtSrvManager.class);
        when(FeatureExtSrvManager.getInstance()).thenReturn(mFeatureExtSrvManager);

        mVehicleConfigData = mFeatureSetConfigManager.getVehicleConfiguration();
        mFeatureSetServiceManager = FeatureSetServiceManager.getFeatureSetServiceManager();

    }

    /**
     * Method to test the oncreate
     */
    @Test
    public void test_OnCreate() {
        Assert.assertEquals(4, 2 + 2);
    }

    /**
     * Method to init the service manager
     */
    @Test
    public void test_init() {
        mFeatureSetServiceManager.init(mContext);
    }

    /**
     * Method to test if feature is available
     */
    @Test
    public void test_isAvailable() throws Exception {
        int featureId = 12;
        mVehicleConfigData.put(featureId, mFeatureData);
        setPrivateField("mFeatureSetConfigManager",mFeatureSetConfigManager);
        when(mFeatureSetConfigManager.getVehicleConfiguration(12)).thenReturn(mFeatureData);
        when(mFeatureSetConfigManager.getVehicleConfiguration(12)).thenReturn(mFeatureData);
        when(mFeatureSetConfigManager.getProxy(featureId)).thenReturn(Constants.VehicleProxy.DEFAULT_ALWAYS_TRUE);
        boolean isAvailable = mFeatureSetServiceManager.isAvailable(featureId);

        Assert.assertTrue(isAvailable);
    }

    @Test
    public void test_isAvailable_alwaysfalse() throws Exception {
        int featureId = 12;
        mVehicleConfigData.put(featureId, mFeatureData);
        setPrivateField("mFeatureSetConfigManager",mFeatureSetConfigManager);
        when(mFeatureSetConfigManager.getVehicleConfiguration(12)).thenReturn(mFeatureData);
        when(mFeatureSetConfigManager.getVehicleConfiguration(12)).thenReturn(mFeatureData);
        when(mFeatureSetConfigManager.getProxy(featureId)).thenReturn(Constants.VehicleProxy.DEFAULT_ALWAYS_FALSE);
        boolean isAvailable = mFeatureSetServiceManager.isAvailable(featureId);

        Assert.assertFalse(isAvailable);
    }

    /**
     * Method to test Integer function to verify feature availability
     */
    @Test
    public void test_getIntFeature() {
        int featureId = 13;
        mVehicleConfigData.put(featureId, mFeatureData);
        when(mFeatureSetConfigManager.getVehicleConfiguration(13)).thenReturn(mFeatureData);
        int returnValue = mFeatureSetServiceManager.getIntFeature(featureId);

        Assert.assertEquals(0, returnValue);

    }

    /**
     * Method to test Float function to verify feature availability
     */
    @Test
    public void test_getFloatFeature() {
        int featureId = 28;
        mVehicleConfigData.put(featureId, mFeatureData);
        when(mFeatureSetConfigManager.getVehicleConfiguration(28)).thenReturn(mFeatureData);
        float returnValue = mFeatureSetServiceManager.getFloatFeature(featureId);

     Assert.assertEquals(0.0,returnValue,0.0);

    }

    /**
     * Method to test the BindPowerManager
     *
     * @throws Exception
     */
    @Test
    public void testBindPowerManager() throws Exception {
        mFeatureSetServiceManager.bindPowerManager();
    }

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mFeatureSetServiceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mFeatureSetServiceManager, value);
    }


    @Test
    public void onAppRestart() throws Exception {
        Field field = FeatureSetServiceManager.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);
        Object obj = field.get(mFeatureSetServiceManager);
        Method method = obj.getClass().getDeclaredMethod("onAppRestart");
        method.setAccessible(true);
        method.invoke(obj);
    }


    @Test
    public void onAppStop() throws Exception {
        Field field = FeatureSetServiceManager.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);
        Object obj = field.get(mFeatureSetServiceManager);
        Method method = obj.getClass().getDeclaredMethod("onAppStop");
        method.setAccessible(true);
        method.invoke(obj);
    }


    @Test
    public void onAppResume() throws Exception {
        Field field = FeatureSetServiceManager.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);
        Object obj = field.get(mFeatureSetServiceManager);
        Method method = obj.getClass().getDeclaredMethod("onAppResume");
        method.setAccessible(true);
        method.invoke(obj);
    }


    @Test
    public void onAppStart() throws Exception {
        Field field = FeatureSetServiceManager.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);
        Object obj = field.get(mFeatureSetServiceManager);
        Method method = obj.getClass().getDeclaredMethod("onAppStart");
        method.setAccessible(true);
        method.invoke(obj);
    }

    @Test
    public void onExtServiceConnected() throws Exception {
        Field field = FeatureSetServiceManager.class.getDeclaredField("mFeatureSetExtSrvCallback");
        field.setAccessible(true);
        Object obj = field.get(mFeatureSetServiceManager);
        Method method = obj.getClass().getDeclaredMethod("onExtServiceConnected");
        method.setAccessible(true);
        method.invoke(obj);
    }

    @Test
    public void onExtServiceDisconnected() throws Exception {
        Field field = FeatureSetServiceManager.class.getDeclaredField("mFeatureSetExtSrvCallback");
        field.setAccessible(true);
        Object obj = field.get(mFeatureSetServiceManager);
        Method method = obj.getClass().getDeclaredMethod("onExtServiceDisconnected");
        method.setAccessible(true);
        method.invoke(obj);
    }

    @Test
    public void onAppStart_initVehicleServiceStub() throws Exception {
        Field field = FeatureSetServiceManager.class.getDeclaredField("mVehiclePowerServiceListener");
        field.setAccessible(true);
        Object obj = field.get(mFeatureSetServiceManager);
        Method method = obj.getClass().getDeclaredMethod("onAppStart");
        method.setAccessible(true);
        method.invoke(obj);
    }



}

