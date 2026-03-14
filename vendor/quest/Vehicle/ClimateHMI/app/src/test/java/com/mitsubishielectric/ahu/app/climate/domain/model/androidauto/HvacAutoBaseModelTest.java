/**
 * @file       HvacAutoBaseModelTest.java
 * @brief      This file contains test implementation of HVACAutoBaseModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Binet B
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.androidauto;

import static junit.framework.Assert.assertNotNull;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.domain.model.ClimatePropertyPool;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInitialState;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test class for HVACAutoBaseModel.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({HvacServiceInterfaceManager.class, HvacAutoBaseModel.class, Bundle.class, LogUtility.class, Message.class})
public class HvacAutoBaseModelTest {

    /**
     * Instance of HvacServiceInterfaceManager.
     */
    HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Instance of HvacServiceInterfaceManager.
     */
    HvacServiceInterfaceManager  mHvacServiceManager;

    /**
     * Instance of AutoModelHandler.
     */
    @Mock
    AutoModelHandler mAutoModelHandler;

    /**
     * Instance of HVACAutoBaseModel.
     */
    HvacAutoBaseModel hVACAutoBaseModel;

    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * Instance of the LogUtility.
     */
    @Mock
    LogUtility mLoggerInstance, mLogUtility;

    /**
     * Instance of HvacServiceInitialState.
     */
    @Mock
    HvacServiceInitialState mHvacServiceInitialState;

    /**
     * Instance of IhvacAutoModelNotifier.
     */
    @Mock
    IhvacAutoModelNotifier mIhvacAutoModelNotifier;
    /**
     * Instance of Message.
     */
    @Mock
    Message msg;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(HvacServiceInterfaceManager.class));
        PowerMockito.whenNew(AutoModelHandler.class).withNoArguments().thenReturn(mAutoModelHandler);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(msg);
        when(LogUtility.getLogInstance()).
                thenReturn(mLoggerInstance);
        hVACAutoBaseModel = new HvacAutoBaseModel();
        mHvacServiceManager = HvacServiceInterfaceManager.getInstance();
        setPrivateField(hVACAutoBaseModel,"mHvacServiceManager", mHvacServiceManager);
        setPrivateField(hVACAutoBaseModel,"mHandler", mAutoModelHandler);

    }

    /**
     * @brief Private Method used to initialize the data members in HVACAutoBaseModel class.
     * @param className : name of the data member
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(Object className, String fieldName, Object value) {
        Whitebox.setInternalState(className, fieldName, value);
    }

    /**
     * @brief test case to run addListener method.
     */
    @Test
    public void test_addListener() { hVACAutoBaseModel.addListener(mIhvacAutoModelNotifier);
    }

    /**
     * @brief test case to run loadFeatureAvailabilityStatus method.
     */
    @Test
    public void test_loadFeatureAvailabilityStatus() throws Exception {
        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();
        ClimatePropertyPool climatePropertyPool = ClimatePropertyPool.getInstance();
        setPrivateField(mHvacServiceInterfaceManager, "mHvacServiceInitialState", mHvacServiceInitialState);
        setPrivateField(mHvacServiceInterfaceManager, "mLogUtility", mLogUtility);
        setPrivateField(climatePropertyPool, "mLoggerInstance", mLoggerInstance);
        hVACAutoBaseModel.loadFeatureAvailabilityStatus();
    }

    /**
     * @brief test case to run disabledListener method.
     */
    @Test
    public void test_disabledListener() {
        hVACAutoBaseModel.disabledListener();
    }

    /**
     * @brief test case to run onRegisterObserver method.
     */
    @Test
    public void test_onRegisterObserver() {
        hVACAutoBaseModel.onRegisterObserver();
    }

    /**
     * @brief test case to run unRegisterObserver method.
     */
    @Test
    public void test_unRegisterObserver() {
        hVACAutoBaseModel.unRegisterObserver();
    }

    /**
     * @brief test case to run bindService method.
     */
    @Test
    public void test_bindService() throws Exception {
        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        mLogUtility = LogUtility.getLogInstance();
        Field fieldLog = HvacServiceInterfaceManager.class.getDeclaredField(
                "mLogUtility");
        fieldLog.setAccessible(true);
        fieldLog.set(mHvacServiceInterfaceManager, mLogUtility);
        when(LogUtility.getLogUtilityInstance(0)).thenReturn(mLogUtility);
        hVACAutoBaseModel.bindService(mContext);
    }

    /**
     * @brief test case to run unBindService method.
     */
    @Test
    public void test_unBindService() throws Exception {
        mLoggerInstance = LogUtility.getLogInstance();
        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();
        Field fieldLog = HvacServiceInterfaceManager.class.getDeclaredField(
                "mLogUtility");
        fieldLog.setAccessible(true);
        fieldLog.set(mHvacServiceInterfaceManager, mLoggerInstance);
        when(LogUtility.getLogUtilityInstance(0)).thenReturn(mLoggerInstance);
        hVACAutoBaseModel.unBindService(null);
    }

    /**
     * @brief test case to run getHvacPowerStatus method.
     */
    @Test
    public void test_getHvacPowerStatus()  {
        int result = hVACAutoBaseModel.getHvacPowerStatus();
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief test case to run notifyPropertyChange method.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception {
        setPrivateField(hVACAutoBaseModel,"mHandler", mAutoModelHandler);
        hVACAutoBaseModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief test case to run notifyPropertyChange method.
     */
    @Test
    public void test_notifyPropertyChange_handlerNull() throws Exception {
        setPrivateField(hVACAutoBaseModel,"mHandler", null);
        hVACAutoBaseModel.notifyPropertyChange(0, 0);
    }
}

