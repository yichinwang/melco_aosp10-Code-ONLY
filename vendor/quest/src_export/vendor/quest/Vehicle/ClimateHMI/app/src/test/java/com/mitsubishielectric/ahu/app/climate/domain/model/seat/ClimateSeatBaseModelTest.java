/**
 * @file       ClimateFrontModelTest.java
 * @brief      This file contains test implementation of ClimateSeatBaseModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rosmy Mohan
 */
package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


/**
 * @brief Test for ClimateSeatBaseModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateSeatServiceListener.class, ClimateSeatBaseModel.class, ClimateSeatServiceInterfaceManager.class,
        Bundle.class, Message.class})
public class ClimateSeatBaseModelTest {

    /**
     * Variable to store mock object of ClimateSeatServiceInterfaceManager
     */
    ClimateSeatServiceInterfaceManager mClimateSeatServiceInterfaceManager;

    /**
     * Variable to store mock object of ComfortServiceInitialState
     */
    @Mock
    ComfortServiceInitialState mComfortServiceInitialState;

    /**
     * Variable to store mock object of Handler
     */
    @Mock
    Handler mHandler;

    /**
     * Variable to list of climate properties
     */
    @Mock
    ArrayList<ClimateProperty> mFeatureListData;

    /**
     * Instance of the Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of the IClimateSeatBaseModelNotify.
     */
    @Mock
    IClimateSeatBaseModelNotify mIClimateSeatBaseModelNotify;

    /**
     * Variable to store mock object of ClimateSeatBaseModel
     */
    ClimateSeatBaseModel mClimateSeatBaseModel;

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
     * Instance of the LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of Intent.
     */
    @Mock
    Intent mIntent;

    /**
     *  @brief Method to be called before a test cases.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(ClimateSeatServiceListener.class));
        suppress(constructor(ClimateSeatMessageHandler.class));
        suppress(constructor(ClimateSeatServiceInterfaceManager.class));
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntent);
        PowerMockito.when(mContext.getApplicationContext()).thenReturn(mContext);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(mMessage);


        mClimateSeatBaseModel = new ClimateSeatBaseModel();
        when(mFeatureListData.isEmpty()).thenReturn(false);
        mClimateSeatServiceInterfaceManager = ClimateSeatServiceInterfaceManager.getInstance();
        setPrivateField(mClimateSeatServiceInterfaceManager, "mLogUtility", mLogUtility);
        setPrivateField(mClimateSeatServiceInterfaceManager,"mComfortServiceInitialState", mComfortServiceInitialState);


    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     * @param classObject : name of the data member
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(Object classObject, String fieldName, Object value) throws Exception {
        Field privateField = classObject.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(classObject, value);
    }


    /**
     * @brief Method to test getDriverPosition() method.
     */
    @Test
    public void test_getDriverPosition()  {
        int result = mClimateSeatBaseModel.getDriverPosition();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_startObserving()  {
        mClimateSeatBaseModel.startObserving();

    }

    /**
     * @brief Method to test stopObserving() method.
     */
    @Test
    public void test_stopObserving() throws Exception {
        mClimateSeatBaseModel.stopObserving();
    }

    /**
     * @brief Method to test isPropertySupported() method.
     */
    @Test
    public void test_isPropertySupported() throws Exception {
        for (int i = 0;i<1000;i++) {
            mClimateSeatBaseModel.isPropertySupported(i);
        }
    }

    /**
     * @brief Method to test getSupportedProperties() method.
     */
    @Test
    public void test_getSupportedProperties() throws Exception {
        List<ClimateProperty> result = mClimateSeatBaseModel.getSupportedProperties();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test isSeatAvailable() method.
     */
    @Test
    public void test_isSeatAvailable() {
        mClimateSeatBaseModel.isSeatAvailable();
    }

    /**
     * @brief Method to test updateInitialState() method.
     */
    @Test
    public void test_updateInitialState() {
        mClimateSeatBaseModel.updateInitialState();
    }

    /**
     * @brief Method to test notifyPropertyChange() method.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception {
        setPrivateField(mClimateSeatBaseModel, "mHandler", mHandler );
        mClimateSeatBaseModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief Method to test notifyPropertyChange() method.
     */
    @Test
    public void test_notifyPropertyChange_handlerNll() throws Exception {
        mClimateSeatBaseModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief Method to test addPresenterListener() method.
     */
    @Test
    public void test_addPresenterListener() throws Exception {
        mClimateSeatBaseModel.addPresenterListener(mIClimateSeatBaseModelNotify);
    }

    /**
     * @brief Method to test unBindService() method.
     */
    @Test
    public void test_unBindService() throws Exception {
        mClimateSeatBaseModel.unBindService(mContext);
    }

    /**
     * @brief Method to test bindService() method.
     */
    @Test
    public void test_bindService() {
        mClimateSeatBaseModel.bindService(mContext);
    }
}

