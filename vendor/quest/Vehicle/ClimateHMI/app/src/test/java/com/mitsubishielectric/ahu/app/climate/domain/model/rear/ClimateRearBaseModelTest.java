/**
 * @file       ClimateRearBaseModelTest.java
 * @brief      This file contains test implementation of ClimateRearBaseModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jyothi Anna Johny.
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInitialState;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test class for ClimateRearBaseModelTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateRearBaseModel.class,
        HvacServiceInterfaceManager.class, HvacServiceInitialState.class,
        HvacServiceListener.class, Message.class, Bundle.class, LogUtility.class})
public class ClimateRearBaseModelTest {

    /**
     * Instance of the HvacServiceInterfaceManager.
     */
    HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Instance of the Handler.
     */
    @Mock
    Handler mHandler;

    /**
     * Instance of the ClimateRearBaseModel.
     */
    @Mock
    ClimateRearBaseModel mClimateRearBaseModel;

    /**
     * Instance of the IClimateRearBaseModelNotifier.
     */
    @Mock
    IClimateRearBaseModelNotifier mIClimateRearBaseModelNotifier;

    /**
     * Instance of HvacServiceInitialState.
     */
    @Mock
    HvacServiceInitialState mHvacServiceInitialState;

    /**
     * Instance of HvacServiceListener.
     */
    @Mock
    HvacServiceListener mHvacServiceListener;

    /**
     * Instance of Bundle.
     */
    @Mock
    Bundle mBundle;

    /**
     * Instance of Message.
     */
    @Mock
    Message mMessage;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws  Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(LogUtility.class));
        suppress(constructor(HvacServiceListener.class));
        suppress(constructor(HvacServiceInitialState.class));
        suppress(constructor(ClimateRearBaseHandler.class));
        suppress(constructor(HvacServiceInterfaceManager.class));
        mClimateRearBaseModel = new ClimateRearBaseModel();

        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();
        setPrivateField(mHvacServiceInterfaceManager, "mHvacServiceListener", mHvacServiceListener);
        setPrivateField(mHvacServiceInterfaceManager, "mHvacServiceInitialState", mHvacServiceInitialState);
        setPrivateField(mHvacServiceInterfaceManager, "mLogUtility", mLogUtility);

        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(mMessage);
        when(mMessage.getData()).thenReturn(mBundle);
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     * @param className : name of the data member
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(Object className, String fieldName, Object value) {
        Whitebox.setInternalState(className, fieldName, value);
    }

    /**
     * @brief test case to run loadInitialDetails method.
     */
    @Test
    public void test_loadInitialDetails() {
        mClimateRearBaseModel.loadInitialDetails();
    }

    /**
     * @brief test case to run startObserving method.
     */
    @Test
    public void test_startObserving() {
        mClimateRearBaseModel.startObserving();
    }

    /**
     * @brief test case to run stopObserving method.
     */
    @Test
    public void test_stopObserving() {
        mClimateRearBaseModel.stopObserving();
    }

    /**
     * @brief test case to run isPropertySupported method.
     */
    @Test
    public void test_isPropertySupported() {
        for (int i = 0;i<1000;i++) {
            mClimateRearBaseModel.isPropertySupported(i);
        }
    }

    /**
     * @brief test case to run getSupportedProperties method.
     */
    @Test
    public void test_getSupportedProperties() throws Exception {
        mClimateRearBaseModel.getSupportedProperties();
    }

    /**
     * @brief test case to run addPresenterListener method.
     */
    @Test
    public void test_addPresenterListener() {
        mClimateRearBaseModel.addPresenterListener(mIClimateRearBaseModelNotifier);
    }

    /**
     * @brief test case to run notifyPropertyChange method.
     */
    @Test
    public void test_notifyPropertyChange_handlerNull() {
        mClimateRearBaseModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief test case to run notifyPropertyChange method.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception {
        setPrivateField(mClimateRearBaseModel, "mHandler", mHandler);
        mClimateRearBaseModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief test case to run isRearTabAvailable method.
     */
    @Test
    public void test_isRearTabAvailable() {
        mClimateRearBaseModel.isRearTabAvailable();
    }

    /**
     * @brief test case to run setClimateVisibility method.
     */
    @Test
    public void test_setClimateVisibility() {
        mClimateRearBaseModel.setClimateVisibility(true);
    }

    /**
     * @brief test case to run setRearScreenVisibility method.
     */
    @Test
    public void test_setRearScreenVisibility() {
        mClimateRearBaseModel.setRearScreenVisibility(true);
    }

    /**
     * @brief test case to run getRearHvacPowerStatus method.
     */
    @Test
    public void test_getRearHvacPowerStatus() {
        mClimateRearBaseModel.getRearHvacPowerStatus();
    }
}

