/**
 * @file       HvacAutoBasePresenterTest.java
 * @brief      This file contains test implementation of HVACAutoBasePresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Binet B
 */

package com.mitsubishielectric.ahu.app.climate.presentation.presenter.androidauto;

import com.mitsubishielectric.ahu.app.climate.domain.model.androidauto.HvacAutoBaseModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.androidauto.IhvacAutoModelNotifier;
import com.mitsubishielectric.ahu.app.climate.presentation.view.androidauto.IhvacAutoFragment;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * @brief Test for HVACAutoBasePresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({HvacAutoBasePresenter.class})
public class HvacAutoBasePresenterTest {

    /**
     * Variable to store instance of HVACAutoBaseModel.
     */
    @Mock
    HvacAutoBaseModel mHVACAutoBaseModel;

    /**
     * Variable to store instance of IHVACAutoFragment.
     */
    @Mock
    IhvacAutoFragment mIHVACAutoFragment;

    /**
     * Variable to store instance of HVACAutoBasePresenter.
     */
    HvacAutoBasePresenter mHvacAutoBasePresenter;

    /**
     * Instance of IhvacAutoModelNotifier.
     */
    Object mIhvacAutoModelNotifierObject;

    /**
     * Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(HvacAutoBaseModel.class).withNoArguments()
                .thenReturn(mHVACAutoBaseModel);
        mHvacAutoBasePresenter = new HvacAutoBasePresenter(mIHVACAutoFragment);
        mIhvacAutoModelNotifierObject = setField();
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     */
    private Object setField() throws Exception {
        Field privateField = mHvacAutoBasePresenter.getClass().getDeclaredField("mHvacAutoModelNotifier");
        privateField.setAccessible(true);
        return privateField.get(mHvacAutoBasePresenter);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param className : name of the data member
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(Object className, String name, Class<?>... parameterTypes) throws Exception {
        Method method = className.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method to test onRegisterObserver() method.
     */
    @Test
    public void test_onRegisterObserver() {
        mHvacAutoBasePresenter.onRegisterObserver();
    }

    /**
     * @brief Method to test unRegisterObserver() method.
     */
    @Test
    public void test_unRegisterObserver() {
        mHvacAutoBasePresenter.unRegisterObserver();
    }

    /**
     * @brief Method to test bindService() method.
     */
    @Test
    public void test_bindService() {
        mHvacAutoBasePresenter.bindService(null);
    }

    /**
     * @brief Method to test unBindService() method.
     */
    @Test
    public void test_unBindService() throws Exception {
        mHvacAutoBasePresenter.unBindService(null);
    }

    /**
     * @brief Method to test onAvailibilityUpdate() method.
     */
    @Test
    public void test_onAvailibilityUpdate() throws Exception {
        Method method = setPrivateMethod(mIhvacAutoModelNotifierObject,"onAvailibilityUpdate", int.class);
        method.invoke(mIhvacAutoModelNotifierObject,  0);
    }

    /**
     * @brief Method to test onAvailibilityUpdate() method with status hvac availability complete.
     */
    @Test
    public void test_onAvailibilityUpdate_statusHvacAvailabilityComplete() throws Exception {
        Method method = setPrivateMethod(mIhvacAutoModelNotifierObject,"onAvailibilityUpdate", int.class);
        method.invoke(mIhvacAutoModelNotifierObject,  1);
    }

    /**
     * @brief Method to test onAvailibilityCompleted() method.
     */
    @Test
    public void test_onAvailibilityCompleted() throws Exception {
        when(mHVACAutoBaseModel.getHvacPowerStatus()).thenReturn(0);
        Method method = setPrivateMethod(mIhvacAutoModelNotifierObject,"onAvailibilityCompleted");
        method.invoke(mIhvacAutoModelNotifierObject);
    }

    /**
     * @brief Method to test onHvacPowerStatusUpdate() method.
     */
    @Test
    public void test_onHvacPowerStatusUpdate()  throws Exception {
        Method method = setPrivateMethod(mIhvacAutoModelNotifierObject,"onHvacPowerStatusUpdate", int.class);
        method.invoke(mIhvacAutoModelNotifierObject,  0);
    }

    /**
     * @brief Method to test onServiceDisConnected() method.
     */
    @Test
    public void test_onServiceDisConnected() throws Exception {
        Method method = setPrivateMethod(mIhvacAutoModelNotifierObject,"onServiceDisConnected");
        method.invoke(mIhvacAutoModelNotifierObject);
    }

    /**
     * @brief Method to test onClimateStatusChanged() method.
     */
    @Test
    public void test_onClimateStatusChanged() throws Exception {
        Method method =  setPrivateMethod(mHvacAutoBasePresenter,"onClimateStatusChanged", int.class);
        int [] featureId = {-1,0,1,2,3,4,5,6,7};
        for (int i= 0; i < featureId.length; i++){
            method.invoke(mHvacAutoBasePresenter, featureId[i]);
        }
    }
}

