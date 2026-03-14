/**
 * @file       ClimateFrontOffModelTest.java
 * @brief      This file contains test implementation of ClimateFrontOffModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jyothi Anna Johny
 */

package com.mitsubishielectric.ahu.app.climate.domain.model;

import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateFrontOffModel.class, HvacServiceInterfaceManager.class, HvacServiceListener.class,
        Bundle.class, Message.class, Util.class})
public class ClimateFrontOffModelTest {

    /**
     * Instance of HvacServiceInterfaceManager.
     */
     HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Variable to store feature list.
     */
    @Mock
    ArrayList<ClimateProperty> mFeatureListData =new ArrayList<>();

    /**
     * Instance of IClimateFrontOffModelNotify.
     */
    @Mock
    IClimateFrontOffModelNotify mPresenterListener;


    /**
     * Instance of ClimateFrontModel.
     */
    @Mock
    ClimateFrontOffModel mClimateFrontOffModel;

    /**
     * Instance of ClimateProperty.
     */
    @Mock
    ClimateProperty mClimateProperty;

    /**
     * Instance of HvacServiceListener.
     */
    @Mock
    HvacServiceListener mHvacServiceListener ;

    /**
     * Instance of HvacServiceInitialState.
     */
    @Mock
    HvacServiceInitialState mHvacServiceInitialState;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * Instance of Message.
     */
    @Mock
    Message msg;

    /**
     * Instance of Handler.
     */
    @Mock
    Util mIUtil;

    /**
     * Instance of Handler.
     */
    @Mock
    Handler mHandler;

    Object innerClassObject;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mFeatureListData.add(mClimateProperty);
        suppress(constructor(IHvacServiceListener.Stub.class));
        suppress(constructor(HvacServiceInterfaceManager.class));
        TemperatureValue temperatureValue = Mockito.mock(TemperatureValue.class);
        PowerMockito.whenNew(TemperatureValue.class).withNoArguments().thenReturn(temperatureValue);
        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(mIUtil);
        mClimateFrontOffModel = new ClimateFrontOffModel();
        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();
        setPrivateField(mHvacServiceInterfaceManager, "mHvacServiceListener", mHvacServiceListener);
        setPrivateField(mHvacServiceInterfaceManager, "mHvacServiceInitialState", mHvacServiceInitialState);
        setPrivateField(mHvacServiceInterfaceManager, "mLogUtility", mLogUtility);

    }

    /**
     * @brief Private Method used to initialize the data members.
     * @param className : name of the data member
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(Object className, String fieldName, Object value) throws Exception {
        Field privateField = className.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(className, value);
    }

    /**
     * @brief Private Method used to initialize the Class members.
     */
    public void test_handleMessage() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.app.climate.domain.model.ClimateFrontOffModel$ClimateFrontOffModelHandler");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(ClimateFrontOffModel.class);
        constructor.setAccessible(true);
        Object object = constructor.newInstance(mClimateFrontOffModel);
        Method method = innerClass.getDeclaredMethod("handleMessage", Message.class);
        method.setAccessible(true);
        method.invoke(object,msg);
    }

    /**
     * @brief test case to run startObserving method.
     */
    @Test
    public void test_startObserving() throws Exception {
        mClimateFrontOffModel.startObserving();
    }

    /**
     * @brief test case to run stopObserving method.
     */
    @Test
    public void test_stopObserving() throws Exception {
        mClimateFrontOffModel.stopObserving();
    }

    /**
     * @brief test case to run addPresenterListener method.
     */
    @Test
    public void test_addPresenterListener() throws Exception {
        mClimateFrontOffModel.addPresenterListener(mPresenterListener);
    }

    /**
     * @brief test case to run isPropertySupported method.
     */
    @Test
    public void test_isPropertySupported() {
        for (int i = 0;i<1000;i++) {
        mClimateFrontOffModel.isPropertySupported(i);
        }
    }

    /**
     * @brief test case to run getSupportedProperties method.
     */
    @Test
    public void test_getSupportedProperties()  {
        mClimateFrontOffModel.getSupportedProperties();
    }

    /**
     * @brief test case to run toggleMaxDefrost method.
     */
    @Test
    public void test_toggleMaxDefrost() {
        mClimateFrontOffModel.toggleMaxDefrost(0);
    }

    /**
     * @brief test case to run toggleFrontDefrost method.
     */
    @Test
    public void test_toggleFrontDefrost() {
        mClimateFrontOffModel.toggleFrontDefrost(0);
    }

    /**
     * @brief test case to run toggleRearDefrost method.
     */
    @Test
    public void test_toggleRearDefrost() {
        mClimateFrontOffModel.toggleRearDefrost(0);
    }

    /**
     * @brief test case to run toggleClimatePowerStatus method.
     */
    @Test
    public void test_toggleClimatePowerStatus(){
        mClimateFrontOffModel.toggleClimatePowerStatus(0);
    }

    /**
     * @brief test case to run updateInitialState method.
     */
    @Test
    public void test_updateInitialState() {
        mClimateFrontOffModel.updateInitialState();
    }

    /**
     * @brief test case to run getWlPropertyDetails method.
     */
    @Test
    public void test_getWlPropertyDetails() {
        mClimateFrontOffModel.getWlPropertyDetails();
    }

    /**
     * @brief test case to run getLeftTempAvailability method.
     */
    @Test
    public void test_getLeftTempAvailability() {
        mClimateFrontOffModel.getLeftTempAvailability();
        when(mIUtil.getDriverSide()).thenReturn(1);
        mClimateFrontOffModel.getLeftTempAvailability();

    }
    
    /**
     * @brief test case to run getRightTempAvailability method.
     */
    @Test
    public void test_getRightTempAvailability() {
        mClimateFrontOffModel.getRightTempAvailability();
        when(mIUtil.getDriverSide()).thenReturn(1);
        mClimateFrontOffModel.getRightTempAvailability();
    }

    /**
     * @brief test case to run notifyPropertyChange method.
     */
    @Test
    public void test_notifyPropertyChange_null() throws Exception {
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(msg);
        setPrivateField(mClimateFrontOffModel, "mHandler", null);
        mClimateFrontOffModel.notifyPropertyChange(0,0);
    }
}
