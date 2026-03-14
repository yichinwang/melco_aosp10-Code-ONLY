/**
 * @file       VehicleSettingsPropertyPoolTest.java
 * @brief      This file contains test implementation of VehicleSettingsPropertyPool class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.settings;

import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleSettingsProperty;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * @brief Test for VehicleSettingsPropertyPool class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class VehicleSettingsPropertyPoolTest {

    /**
     * Variable to store ArrayList of SettingsListItem
     */
    @Mock
    private ArrayList<SettingsListItem> mSettingsListItems;

    /**
     * Variable to store object of VehicleSettingsPropertyPool
     */
    private VehicleSettingsPropertyPool mVehicleSettingsPropertyPool;

    /**
     * Instance of LogUtility.
     */
    @Mock
    private LogUtility mLoggerInstance;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);
        mVehicleSettingsPropertyPool =  VehicleSettingsPropertyPool.getInstance();
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleSettingsPropertyPool.getClass()
                .getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }


    /**
     * @brief Method to test getInstance() method.
     */
    @Test
    public void test_getInstance() {
        VehicleSettingsPropertyPool result = VehicleSettingsPropertyPool.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test getObservable() method.
     */
    @Test
    public void test_getObservable() {
        try {
            Field fieldSettingValue = VehicleSettingsPropertyPool.class
                    .getDeclaredField("mSettingsView");
            fieldSettingValue.setAccessible(true);
            VehicleSettingsProperty vehicleSettingsModel =
                (VehicleSettingsProperty) fieldSettingValue.get(mVehicleSettingsPropertyPool);

            VehicleSettingsProperty result = mVehicleSettingsPropertyPool.getObservable(0);
            Assert.assertEquals(vehicleSettingsModel, result);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test setVehicleSettingDetailList() method.
     */
    @Test
    public void test_setVehicleSettingDetailList() {
        mVehicleSettingsPropertyPool.setVehicleSettingDetailList(mSettingsListItems);
    }

    /**
     * @brief Method to test setAudioSettingsValue() method.
     */
    @Test
    public void test_setAudioSettingsValue() {
        try {
            mVehicleSettingsPropertyPool.setAudioSettingsValue(100, 100);
            Field fieldSettingValue = VehicleSettingsPropertyPool.class
                    .getDeclaredField("mAudioSettingsId");
            fieldSettingValue.setAccessible(true);
            int vehicleSettingsModel =
                    (int) fieldSettingValue.get(mVehicleSettingsPropertyPool);

            Assert.assertEquals(vehicleSettingsModel, 100);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test getVehicleSettingDetailList() method.
     */
    @Test
    public void test_getVehicleSettingDetailList() {
        mVehicleSettingsPropertyPool.getVehicleSettingDetailList();
    }

    /**
     * @brief Method to test getAudioSettings() to get value.
     */
    @Test
    public void test_getAudioSettings() {
        mVehicleSettingsPropertyPool.setAudioSettingsValue(100, 200);
        int result = mVehicleSettingsPropertyPool.getAudioSettings();
        Assert.assertEquals(result, 200);
    }

    /**
     * @brief Method to test getAudioSettingsId() to get Id.
     */
    @Test
    public void test_getAudioSettingsId() {
        mVehicleSettingsPropertyPool.setAudioSettingsValue(100, 200);
        int result = mVehicleSettingsPropertyPool.getAudioSettingsId();
        Assert.assertEquals(result, 100);
    }

    /**
     * @brief Method to test getViewChangeIdList() method.
     */
    @Test
    public void test_getViewChangeIdList() {
        try {
            ArrayList<Integer> result = mVehicleSettingsPropertyPool.getViewChangeIdList();
            Field fieldSettingValue = VehicleSettingsPropertyPool.class
                    .getDeclaredField("mViewChangeIdList");
            fieldSettingValue.setAccessible(true);
            ArrayList<Integer> vehicleSettingsModel =
                    (ArrayList<Integer>) fieldSettingValue.get(mVehicleSettingsPropertyPool);
            Assert.assertEquals(vehicleSettingsModel, result);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test addSettingIdToViewChangeList() method.
     */
    @Test
    public void test_addSettingIdToViewChangeList() {
        try {
            mVehicleSettingsPropertyPool.addSettingIdToViewChangeList(100);
            Field fieldSettingValue = VehicleSettingsPropertyPool.class
                    .getDeclaredField("mViewChangeIdList");
            fieldSettingValue.setAccessible(true);
            ArrayList<Integer> vehicleSettingsModel =
                    (ArrayList<Integer>) fieldSettingValue.get(mVehicleSettingsPropertyPool);
            Assert.assertEquals((int)vehicleSettingsModel.get(0), 100);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test setJudgmentState method.
     */
    @Test
    public void test_setJudgmentState() {
        mVehicleSettingsPropertyPool.setJudgmentState(100);
    }

    /**
     * @brief Method to test getJudgmentState method.
     */
    @Test
    public void test_getJudgmentState() {
        mVehicleSettingsPropertyPool.getJudgmentState();
    }

    /**
     * @brief Method to test setJudgmentType method.
     */
    @Test
    public void test_setJudgmentType() {
        mVehicleSettingsPropertyPool.setJudgmentType(23);
    }

    /**
     * @brief Method to test getJudgmentType method.
     */
    @Test
    public void test_getJudgmentType() {
        mVehicleSettingsPropertyPool.getJudgmentType();
    }

    /**
     * @brief Method to test clearViewChangeIdList method.
     */
    @Test
    public void test_clearViewChangeIdList() {
        mVehicleSettingsPropertyPool.clearViewChangeIdList();
    }

    /**
     * @brief Method to test getVehicleBrandConfig method.
     */
    @Test
    public void test_getVehicleBrandConfig() {
        mVehicleSettingsPropertyPool.getVehicleBrandConfig();
    }

    /**
     * @brief Method to test setmPreviousScreenId method.
     */
    @Test
    public void test_setmPreviousScreenId() {
        mVehicleSettingsPropertyPool.setmPreviousScreenId(23);
    }

    /**
     * @brief Method to test getVehicleProperty method.
     */
    @Test
    public void test_getVehicleProperty() throws Exception {
        setPrivateMethod("getVehicleProperty", int.class)
                .invoke(mVehicleSettingsPropertyPool, 145);
    }
}