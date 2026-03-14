/**
 * @file       ClimateDriverSeatModelTest.java
 * @brief      This file contains test implementation of ClimateDriverSeatModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jyothi Anna Johny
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
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimateSeatServiceInterfaceManager.class,
        ClimateSeatServiceListener.class, ClimateDriverSeatHandler.class,
        ClimateDriverSeatModel.class, ComfortServiceInitialState.class,  Bundle.class, Message.class, })
public class ClimateDriverSeatModelTest {

    /**
     * Variable to store mock object of ClimateSeatServiceInterfaceManager
     */
     ClimateSeatServiceInterfaceManager mClimateSeatServiceInterfaceManager;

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
     * Instance of ClimateDriverSeatModel.
     */
    @Mock
     ClimateDriverSeatModel mClimateDriverSeatModel;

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
     * Variable to store mock object of Handler
     */
    @Mock
    Handler mHandler;

    /**
     * Variable to store mock object of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Variable to store mock object of LogUtility
     */
    @Mock
    IClimateDriverSeatModelNotify mIClimateDriverSeatModelNotify;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(ClimateSeatServiceInterfaceManager.class));
        suppress(constructor(ClimateSeatServiceListener.class));
        suppress(constructor(ClimateDriverSeatHandler.class));
        suppress(constructor(ComfortServiceInitialState.class));
        mClimateDriverSeatModel = new ClimateDriverSeatModel();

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
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_getDriverSeatZone() {
        mClimateDriverSeatModel = PowerMockito.mock(ClimateDriverSeatModel.class);
        int result = mClimateDriverSeatModel.getDriverSeatZone();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_updateCurrentStatus() throws Exception {
        mComfortServiceInitialState.updateCurrentState(mFeatureListData);
        mClimateDriverSeatModel.updateCurrentStatus();
    }

    /**
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_setNewHeatedSeatStatus() {
        mClimateDriverSeatModel.setNewHeatedSeatStatus(0, 0);
    }

    /**
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_setNewVentedSeatStatus() {
        mClimateDriverSeatModel.setNewVentedSeatStatus(0, 0);
    }

    /**
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_setNewHeatedStaringStatus() {
        mClimateDriverSeatModel.setNewHeatedStaringStatus(0, 0);
    }

    /**
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_requestCurrentHeatedStatus() {
        mClimateDriverSeatModel.requestCurrentHeatedStatus();
    }

    /**
     * @brief Method to test requestCurrentVentedStatus() method.
     */
    @Test
    public void testRequestCurrentVentedStatus() {
        mClimateDriverSeatModel.requestCurrentVentedStatus();
    }

    /**
     * @brief Method to test requestCurrentHeatedSteeringStatus() method.
     */
    @Test
    public void test_requestCurrentHeatedSteeringStatus() {
        mClimateDriverSeatModel.requestCurrentHeatedSteeringStatus();
    }

    /**
     * @brief Method to test addPresenterListener() method.
     */
    @Test
    public void test_addPresenterListener() {
        mClimateDriverSeatModel.addPresenterListener(mIClimateDriverSeatModelNotify);
    }

    /**
     * @brief Method to test isPropertySupported() method.
     */
    @Test
    public void test_isPropertySupported() throws Exception {
        for (int i = 0;i<1000;i++) {
            mClimateDriverSeatModel.isPropertySupported(i);
        }
    }

    /**
     * @brief Method to test getSupportedProperties() method.
     */
    @Test
    public void test_getSupportedProperties() throws Exception {
        List<ClimateProperty> result =  mClimateDriverSeatModel.getSupportedProperties();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_startObserving() throws Exception {
        when(mFeatureListData.isEmpty()).thenReturn(false);
        mClimateDriverSeatModel.startObserving();
    }

    /**
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_stopObserving() throws Exception {
        when(mFeatureListData.isEmpty()).thenReturn(false);
        mClimateDriverSeatModel.stopObserving();
    }

    /**
     * @brief Method to test notifyPropertyChange() method.
     */
    @Test
    public void test_notifyPropertyChange_handlerNull() {
        mClimateDriverSeatModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief Method to test notifyPropertyChange() method.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception {
        setPrivateField(mClimateDriverSeatModel, "mHandler", mHandler);
        mClimateDriverSeatModel.notifyPropertyChange(0, 0);
    }
}
