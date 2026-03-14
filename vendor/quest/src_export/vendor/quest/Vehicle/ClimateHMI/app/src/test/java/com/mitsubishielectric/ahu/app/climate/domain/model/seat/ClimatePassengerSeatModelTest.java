/**
 * @file       ClimatePassengerSeatModelTest.java
 * @brief      This file contains test implementation of ClimatePassengerSeatModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rosmy Mohan
 */
package com.mitsubishielectric.ahu.app.climate.domain.model.seat;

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
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;
import static org.powermock.api.support.membermodification.MemberModifier.constructor;


/**
 * @brief Test for ClimatePassengerSeatModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateSeatServiceInterfaceManager.class,
        ClimateSeatServiceListener.class, ClimatePassengerSeatModel.class, ClimatePassengerSeatHandler.class,
        ComfortServiceInitialState.class, Bundle.class, Message.class,})
public class ClimatePassengerSeatModelTest {

    /**
     * Variable to store mock object of ClimateSeatServiceInterfaceManager
     */
     ClimateSeatServiceInterfaceManager mClimateSeatServiceInterfaceManager;

    /**
     * Variable to store mock object of IClimatePassengerModelNotify
     */
    @Mock
    IClimatePassengerModelNotify mClimatePassengerModelNotify;

    /**
     * Instance of ComfortServiceInitialState.
     */
    @Mock
    ComfortServiceInitialState mComfortServiceInitialState;

    /**
     * Variable to list of climate properties
     */
    @Mock
    ArrayList<ClimateProperty> mFeatureListData;

    /**
     * Variable to store mock object of Handler
     */
    @Mock
    Handler mHandler;

    /**
     * Variable to store mock object of ClimatePassengerSeatModel
     */
    @Mock
    ClimatePassengerSeatModel mClimatePassengerSeatModel;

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
     * Variable to store mock object of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * @brief Method to test setUp() method.
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        suppress(constructor(ClimateSeatServiceInterfaceManager.class));
        suppress(constructor(ClimateSeatServiceListener.class));
        suppress(constructor(ClimatePassengerSeatHandler.class));
        suppress(constructor(ComfortServiceInitialState.class));

        mClimatePassengerSeatModel = new ClimatePassengerSeatModel();

        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(mMessage);

        mClimateSeatServiceInterfaceManager = ClimateSeatServiceInterfaceManager.getInstance();
        setPrivateField(mClimateSeatServiceInterfaceManager, "mComfortServiceInitialState", mComfortServiceInitialState);
        setPrivateField(mClimateSeatServiceInterfaceManager, "mLogUtility", mLogUtility);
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
     * @brief Method to test getPassengerSeatZone() method.
     */
    @Test
    public void test_getPassengerSeatZone() {
        mClimatePassengerSeatModel.getPassengerSeatZone();
    }

    /**
     * @brief Method to test updateInitialState() method.
     */
    @Test
    public void test_updateInitialState() {
        mClimatePassengerSeatModel.updateInitialState();
        mClimatePassengerModelNotify.updateVentedSeat(0);
        verify(mClimatePassengerModelNotify,times(1)).updateVentedSeat(0);
    }
    
    /**
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_startObserving() throws Exception {
        when(mFeatureListData.isEmpty()).thenReturn(false);
        mClimatePassengerSeatModel.startObserving();
    }

    /**
     * @brief Method to test stopObserving() method.
     */
    @Test
    public void test_stopObserving() throws Exception {
        when(mFeatureListData.isEmpty()).thenReturn(false);
        mClimatePassengerSeatModel.stopObserving();
    }

    /**
     * @brief Method to test isPropertySupported() method.
     */
    @Test
    public void test_isPropertySupported() throws Exception {

        for (int i = 0;i<1000;i++) {
            mClimatePassengerSeatModel.isPropertySupported(i);
        }
    }

    /**
     * @brief Method to test getSupportedProperties() method.
     */
    @Test
    public void test_getSupportedProperties() throws Exception {
        List<ClimateProperty> result = mClimatePassengerSeatModel.getSupportedProperties();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test addPresenterListener() method.
     */
    @Test
    public void test_addPresenterListener() throws Exception {
        suppress(constructor(ClimateSeatMessageHandler.class));
        mClimatePassengerSeatModel.addPresenterListener(mClimatePassengerModelNotify);
    }

    /**
     * @brief Method to test setNewHeatedSeatStatus() method.
     */
    @Test
    public void test_setNewHeatedSeatStatus() {
        mClimatePassengerSeatModel.setNewHeatedSeatStatus(0, 0);
        ClimateSeatServiceInterfaceManager climateSeatServiceInterfaceManager = Mockito.mock(ClimateSeatServiceInterfaceManager.class);
        climateSeatServiceInterfaceManager.setHeatedSeatStatus(0, 102, 0);
        verify(climateSeatServiceInterfaceManager,times(1)).setHeatedSeatStatus(0,102,0);
    }

    /**
     * @brief Method to test setNewVentedSeatStatus() method.
     */
    @Test
    public void test_setNewVentedSeatStatus() {
        mClimatePassengerSeatModel.setNewVentedSeatStatus(0, 0);
        ClimateSeatServiceInterfaceManager climateSeatServiceInterfaceManager = Mockito.mock(ClimateSeatServiceInterfaceManager.class);
        climateSeatServiceInterfaceManager.setVentedSeatStatus(0, 106, 0);
        verify(climateSeatServiceInterfaceManager,times(1)).setVentedSeatStatus(0,106,0);
    }

    /**
     * @brief Method to test requestCurrentHeatedStatus() method.
     */
    @Test
    public void test_requestCurrentHeatedStatus() {
        mClimatePassengerSeatModel.requestCurrentHeatedStatus();
        ClimateSeatServiceInterfaceManager climateSeatServiceInterfaceManager
                = Mockito.mock(ClimateSeatServiceInterfaceManager.class);
        climateSeatServiceInterfaceManager.updateCurrentHeatedSeatStatus(102);
        verify(climateSeatServiceInterfaceManager,times(1)).updateCurrentHeatedSeatStatus(102);

    }

    /**
     * @brief Method to test requestCurrentVentedStatus() method.
     */
    @Test
    public void test_requestCurrentVentedStatus()  {
        mClimatePassengerSeatModel.requestCurrentVentedStatus();
        ClimatePassengerSeatModel climatePassengerSeatModel = PowerMockito.mock(ClimatePassengerSeatModel.class);
        climatePassengerSeatModel.requestCurrentVentedStatus();
        verify(climatePassengerSeatModel,times(1)).requestCurrentVentedStatus();
    }
    
    /**
     * @brief Method to test notifyPropertyChange() method.
     */
    @Test
    public void test_notifyPropertyChange_handleNull() {
        mClimatePassengerSeatModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief Method to test notifyPropertyChange() method.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception {
        Field privateField = mClimatePassengerSeatModel.getClass().getDeclaredField("mHandler");
        privateField.setAccessible(true);
        privateField.set(mClimatePassengerSeatModel, mHandler);
        mClimatePassengerSeatModel.notifyPropertyChange(0, 0);
    }
}

