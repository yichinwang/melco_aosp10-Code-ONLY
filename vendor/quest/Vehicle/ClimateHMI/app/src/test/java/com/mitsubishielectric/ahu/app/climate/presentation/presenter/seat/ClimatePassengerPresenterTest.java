/**
 * @file       ClimatePassengerPresenterTest.java
 * @brief      This file contains test implementation of ClimatePassengerPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rosmy Mohan
 */
package com.mitsubishielectric.ahu.app.climate.presentation.presenter.seat;

import android.content.Context;
import android.content.res.Resources;

import com.mitsubishielectric.ahu.app.climate.common.constant.Constants;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimatePassengerSeatHandler;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimatePassengerSeatModel;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ClimateSeatServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.seat.ComfortServiceInitialState;
import com.mitsubishielectric.ahu.app.climate.presentation.view.seat.IClimatePassengerView;
import com.mitsubishielectric.ahu.lib.comfortseatserviceinterface.ComfortSeatInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * @brief Test for ClimatePassengerPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ClimatePassengerPresenter.class, ClimatePassengerSeatHandler.class,
        ComfortServiceInitialState.class, ClimateSeatServiceInterfaceManager.class})
public class ClimatePassengerPresenterTest {

    /**
     * Instance for the ClimateSeatServiceInterfaceManager.
     */
    ClimateSeatServiceInterfaceManager mClimateSeatServiceInterfaceManager;

    /**
     * Variable to store mock object of IClimatePassengerView
     */
    @Mock
    IClimatePassengerView mClimatePassengerView;

    /**
     * Variable to store mock object of IClimatePassengerSeatModelInterface
     */
    @Mock
    ClimatePassengerSeatModel mClimatePassengerSeatModel;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * Variable to store mock object of Context
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Variable to store mock object of ClimatePassengerPresenter
     */
    @Mock
    ClimatePassengerPresenter mClimatePassengerPresenter;

    /**
     * Instance for the ComfortServiceInitialState.
     */
    @Mock
    ComfortServiceInitialState mComfortServiceInitialState;

    /**
     * Instance of Resources.
     */
    @Mock
    Resources mResources;

    /**
     * Instance of the IClimatePassengerModelNotify.
     */
    Object mIClimatePassengerModelNotifyObject;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        suppress(constructor(ClimatePassengerSeatHandler.class));
        suppress(constructor(ClimateSeatServiceInterfaceManager.class));
        mClimateSeatServiceInterfaceManager = ClimateSeatServiceInterfaceManager.getInstance();
        mResources = Mockito.mock(Resources.class);
        when(mContext.getResources()).thenReturn(mResources);
        mClimatePassengerView = mock(IClimatePassengerView.class);
        mClimatePassengerPresenter = new ClimatePassengerPresenter(mContext, mClimatePassengerView);

        mIClimatePassengerModelNotifyObject = setField();

        setPrivateField("mComfortServiceInitialState", mComfortServiceInitialState);
        setPrivateField("mLogUtility", mLogUtility);
    }

    /**
     * @brief Private Method used to initialize the data members in AutoModelHandler class.
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mClimateSeatServiceInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mClimateSeatServiceInterfaceManager, value);
    }


    /**
     * @brief Private Method used to initialize the data members in Util class
     */
    private Object setField() throws Exception {
        Field privateField = mClimatePassengerPresenter.getClass().getDeclaredField("mClimatePassengerModelNotify");
        privateField.setAccessible(true);
        return privateField.get(mClimatePassengerPresenter);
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
     * Method to be called after a test case
     * to release the resources
     */
    @After
    public void tearDown() {
        mClimatePassengerView = null;
        mClimatePassengerSeatModel = null;
        mContext = null;
        mClimatePassengerPresenter = null;
    }

    /**
     * @brief Method to test startObserving() method.
     */
    @Test
    public void test_startObserving() throws Exception {
        mClimatePassengerPresenter.startObserving();
    }

    /**
     * @brief Method to test stopObserving() method.
     */
    @Test
    public void test_stopObserving() throws Exception {
        mClimatePassengerPresenter.stopObserving();
    }

    /**
     * @brief Method to test updatePassengerZone() method.
     */
    @Test
    public void test_updatePassengerZoneWithSeatZoneLeft() {
        mClimatePassengerPresenter.updatePassengerZone();
    }

    /**
     * @brief Method to test updatePassengerZone() method.
     */
    @Test
    public void test_updatePassengerZoneWithSeatZoneRight() {
        when(mClimatePassengerSeatModel.getPassengerSeatZone()).thenReturn(ComfortSeatInterfaceConstants.SeatZone.RIGHT);
        mClimatePassengerPresenter.updatePassengerZone();
    }

    /**
     * @brief Method to test getAllInitialProperty() method.
     */
    @Test
    public void test_getAllInitialProperty() {
        mClimatePassengerPresenter.getAllInitialProperty();
        mClimatePassengerSeatModel.updateInitialState();
    }

    /**
     * @brief Method to test setHeatedSeat() method.
     */
    @Test
    public void test_setHeatedSeat() {
        mClimatePassengerPresenter.setHeatedSeat(0, 0);
        mClimatePassengerSeatModel.setNewHeatedSeatStatus(0,0);
    }

    /**
     * @brief Method to test setVentedSeat() method.
     */
    @Test
    public void test_setVentedSeat() {
        mClimatePassengerPresenter.setVentedSeat(0, 0);
        mClimatePassengerSeatModel.setNewVentedSeatStatus(0,0);
    }

    /**
     * @brief Method to test updateHeatedSeat() method.
     */
    @Test
    public void test_updateHeatedSeatWithFeatureAvailable() throws Exception {
        Method method = setPrivateMethod(mIClimatePassengerModelNotifyObject,"updateHeatedSeat", int.class);
        method.invoke(mIClimatePassengerModelNotifyObject,  1);
    }

    /**
     * @brief Method to test updateHeatedSeat() method.
     */
    @Test
    public void test_updateHeatedSeatWithFeatureNotAvailable() throws Exception {
        Method method = setPrivateMethod(mIClimatePassengerModelNotifyObject,"updateHeatedSeat", int.class);
        method.invoke(mIClimatePassengerModelNotifyObject,  Constants.FEATURE_NOT_AVAILABLE);
    }

    /**
     * @brief Method to test updateVentedSeat() method.
     */
    @Test
    public void test_updateVentedSeatWithFeatureAvailable() throws Exception {
        Method method = setPrivateMethod(mIClimatePassengerModelNotifyObject,"updateVentedSeat", int.class);
        method.invoke(mIClimatePassengerModelNotifyObject,  0);
    }

    /**
     * @brief Method to test updateVentedSeat() method.
     */
    @Test
    public void test_updateVentedSeatWithFeatureNotAvailable() throws Exception {
        Method method = setPrivateMethod(mIClimatePassengerModelNotifyObject,"updateVentedSeat", int.class);
        method.invoke(mIClimatePassengerModelNotifyObject,  Constants.FEATURE_NOT_AVAILABLE);
    }

    /**
     * @brief Method to test heatedSeatWorkingStatus() method.
     */
    @Test
    public void test_heatedSeatWorkingStatus() throws Exception {
        Method method = setPrivateMethod(mIClimatePassengerModelNotifyObject,"heatedSeatWorkingStatus", int.class);
        method.invoke(mIClimatePassengerModelNotifyObject,  Constants.CLIMATE_SEAT_FEATURE_WORKING);
    }

    /**
     * @brief Method to test heatedSeatWorkingStatus() method.
     */
    @Test
    public void test_heatedSeatNotWorkingStatus() throws Exception {
        Method method = setPrivateMethod(mIClimatePassengerModelNotifyObject,"heatedSeatWorkingStatus", int.class);
        method.invoke(mIClimatePassengerModelNotifyObject,0);
    }

    /**
     * @brief Method to test ventedSeatWorkingStatus() method.
     */
    @Test
    public void test_ventedSeatWorkingStatus() throws Exception {
        Method method = setPrivateMethod(mIClimatePassengerModelNotifyObject,"ventedSeatWorkingStatus", int.class);
        method.invoke(mIClimatePassengerModelNotifyObject,  Constants.CLIMATE_SEAT_FEATURE_WORKING);
    }

    /**
     * @brief Method to test ventedSeatWorkingStatus() method.
     */
    @Test
    public void test_ventedSeatNotWorkingStatus() throws Exception {
        Method method = setPrivateMethod(mIClimatePassengerModelNotifyObject,"ventedSeatWorkingStatus", int.class);
        method.invoke(mIClimatePassengerModelNotifyObject,0);
    }

    /**
     * @brief Method to test heatedSeatFailStatus() method.
     */
    @Test
    public void test_heatedSeatFailStatusPresent() throws Exception {
        Method method = setPrivateMethod(mIClimatePassengerModelNotifyObject,"heatedSeatFailStatus", int.class);
        method.invoke(mIClimatePassengerModelNotifyObject, Constants.ComfortSeatFailStatus.PRESENT);
    }

    /**
     * @brief Method to test heatedSeatFailStatus() method.
     */
    @Test
    public void test_heatedSeatFailStatusNotPresent() throws Exception {
        Method method = setPrivateMethod(mIClimatePassengerModelNotifyObject,"heatedSeatFailStatus", int.class);
        method.invoke(mIClimatePassengerModelNotifyObject,0);
    }

    /**
     * @brief Method to test heatedSeatFailStatus() method.
     */
    @Test
    public void test_heatedSeatFailStatusInvalid() throws Exception {
        Method method = setPrivateMethod(mIClimatePassengerModelNotifyObject,"heatedSeatFailStatus", int.class);
        method.invoke(mIClimatePassengerModelNotifyObject, 12);
    }

    /**
     * @brief Method to test ventedSeatFailStatus() method.
     */
    @Test
    public void test_ventedSeatFailStatusPresent() throws Exception {
        Method method = setPrivateMethod(mIClimatePassengerModelNotifyObject,"ventedSeatFailStatus", int.class);
        method.invoke(mIClimatePassengerModelNotifyObject, Constants.ComfortSeatFailStatus.PRESENT);
    }

    /**
     * @brief Method to test ventedSeatFailStatus() method.
     */
    @Test
    public void test_ventedSeatFailStatusNotPresent() throws Exception {
        Method method = setPrivateMethod(mIClimatePassengerModelNotifyObject,"ventedSeatFailStatus", int.class);
        method.invoke(mIClimatePassengerModelNotifyObject,0);
    }

    /**
     * @brief Method to test ventedSeatFailStatus() method.
     */
    @Test
    public void test_ventedSeatFailStatusInvalid() throws Exception {
        Method method = setPrivateMethod(mIClimatePassengerModelNotifyObject,"ventedSeatFailStatus", int.class);
        method.invoke(mIClimatePassengerModelNotifyObject,12);
    }
}
