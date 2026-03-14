/**
 * @file       ClimateWidgetDetailsModelTest.java
 * @brief      This file contains test implementation of ClimateWidgetDetailsModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.app.climate.domain.model.widget;

import android.os.Bundle;
import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInitialState;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.climate.domain.model.HvacServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Class to do the unit testing of the class ClimateWidgetDetailsModel.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*" })
@PrepareForTest({ClimateWidgetDetailsModel.class, HvacServiceInterfaceManager.class,
        HvacServiceListener.class, Util.class, Bundle.class, Message.class, Handler.class})
public class ClimateWidgetDetailsModelTest {

    /**
     * Instance of the ClimateWidgetDetailsModel.
     */
    ClimateWidgetDetailsModel mClimateWidgetDetailsModel;

    /**
     * Instance of the IClimateWidgetDetailsModelNotifier.
     */
    @Mock
    IClimateWidgetDetailsModelNotifier mIClimateWidgetDetailsModelNotifier;

    /**
     * Instance of HvacServiceInitialState.
     */
    @Mock
    HvacServiceInitialState mHvacServiceInitialState;

    /**
     * Instance of HvacServiceListener.
     */
    @Mock
    HvacServiceListener mHvacServiceListener ;

    /**
     * Instance of the Util.
     */
    @Mock
    Util mUtil;

    /**
     * Instance of the mHandler.
     */
    @Mock
    ClimateWidgetMessageHandler mHandler;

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
     * Instance of ClimateProperty.
     */
    @Mock
    ClimateProperty climateProperty = new ClimateProperty(1);

    /**
     * Instance of HvacServiceInterfaceManager.
     */
    HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Instance of the LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * TriMode Availability.
     */
    @Mock
    ClimateProperty mTriModeAvailability;

    /**
     * Airflow Availability.
     */
    @Mock
    ClimateProperty mAirflowModeAvailability;

    /**
     * TriMode Availability.
     */
    @Mock
    ClimateProperty mDriverTemperature;

    /**
     * Airflow Availability.
     */
    @Mock
    ClimateProperty mPassengerTemperature;

    /**
     * Airflow Availability.
     */
    @Mock
    ClimateProperty mAlternateTriModeAvailability;

    /**
     * Airflow Availability.
     */
    @Mock
    ClimateProperty mHvacPowerProperty;
    
    /**
     * Instance of the feature list.
     */
    List<ClimateProperty> mFeatureListData;

    /**
     * @brief Method to do initial set up.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(HvacServiceListener.class));
        mFeatureListData = new ArrayList<>();
        mFeatureListData.add(mHvacPowerProperty);


        TemperatureValue temperatureValue = Mockito.mock(TemperatureValue.class);
        PowerMockito.whenNew(TemperatureValue.class).withNoArguments().thenReturn(temperatureValue);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(mMessage);
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);

        mClimateWidgetDetailsModel = new ClimateWidgetDetailsModel();
        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();

        setPrivateField(mClimateWidgetDetailsModel, "mLogUtility", mLogUtility);
        setPrivateField(mClimateWidgetDetailsModel, "mUtil", mUtil);
        setPrivateField(mClimateWidgetDetailsModel, "mHvacPowerProperty", mHvacPowerProperty);
        setPrivateField(mClimateWidgetDetailsModel, "mDriverTemperature", mDriverTemperature);
        setPrivateField(mClimateWidgetDetailsModel, "mPassengerTemperature", mPassengerTemperature);
        setPrivateField(mClimateWidgetDetailsModel, "mTriModeAvailability", mTriModeAvailability);
        setPrivateField(mClimateWidgetDetailsModel, "mAirflowModeAvailability", mAirflowModeAvailability);
        setPrivateField(mClimateWidgetDetailsModel, "mAlternateTriModeAvailability", mAlternateTriModeAvailability);
        setPrivateField(mClimateWidgetDetailsModel, "mHvacServiceInterfaceManager", mHvacServiceInterfaceManager);
        setPrivateField(mClimateWidgetDetailsModel, "mFeatureListData", mFeatureListData);

        setPrivateField(mHvacServiceInterfaceManager,"mLogUtility", mLogUtility);
        setPrivateField(mHvacServiceInterfaceManager,"mHvacServiceListener", mHvacServiceListener);
        setPrivateField(mHvacServiceInterfaceManager,"mHvacServiceInitialState", mHvacServiceInitialState);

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
     * @brief Method to check the registerObserver method.
     */
    @Test
    public void test_registerObserver() {
        mClimateWidgetDetailsModel.registerObserver();
    }

    /**
     * @brief Method to check the UnRegisterObserver method.
     */
    @Test
    public void test_unRegisterObserver() {
        mClimateWidgetDetailsModel.unRegisterObserver();
    }

    /**
     * @brief Method to check the addNotifierListener method.
     */
    @Test
    public void test_addNotifierListener() {
       mClimateWidgetDetailsModel.addNotifierListener(mIClimateWidgetDetailsModelNotifier);
    }

    /**
     * @brief Method to check the test_notifyPropertyChange method.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception {
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(mMessage);
        setPrivateField(mClimateWidgetDetailsModel, "mMessageHandler", mHandler);
        mClimateWidgetDetailsModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief Method to check the test_notifyPropertyChange method.
     */
    @Test
    public void test_notifyPropertyChange_handleNull() throws Exception {
        mClimateWidgetDetailsModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief Method to check the toggleAirFlowWindshield method.
     */
    @Test
    public void test_toggleAirFlowWindshield() {
        mClimateWidgetDetailsModel.toggleAirFlowWindshield();
    }

    /**
     * @brief Method to check the reUpdateDetails method.
     */
    @Test
    public void test_reUpdateDetails() {
        mClimateWidgetDetailsModel.reUpdateDetails();
    }

    /**
     * @brief Method to check the getFrontHvacPowerStatus method.
     */
    @Test
    public void test_getFrontHvacPowerStatus() {
        mClimateWidgetDetailsModel.getFrontHvacPowerStatus();
    }

    /**
     * @brief Method to check the updateAirFlowManualMode method.
     */
    @Test
    public void test_updateAirFlowManualMode() {
        mClimateWidgetDetailsModel.updateAirFlowManualMode();
    }

    /**
     * @brief Method to check the updateAirFlowAutoMode method.
     */
    @Test
    public void test_updateAirFlowAutoMode() {
        mClimateWidgetDetailsModel.updateAirFlowAutoMode();
    }

    /**
     * @brief Method to check the selectRightStatusTemperature method.
     */
    @Test
    public void test_selectRightStatusTemperature() {
        when(mUtil.getTempDriverSide()).thenReturn(1);
        mClimateWidgetDetailsModel.selectRightStatusTemperature(1);
    }

    /**
     * @brief Method to check the selectLeftStatusTemperature method.
     */
    @Test
    public void test_selectLeftStatusTemperature() {
        mClimateWidgetDetailsModel.selectLeftStatusTemperature(1);
    }

    /**
     * @brief Method to check the getRightTemperatureZone method.
     */
    @Test
    public void test_getRightTemperatureZone() {
        int result = mClimateWidgetDetailsModel.getRightTemperatureZone();
        Assert.assertEquals(36, result);
    }

    /**
     * @brief Method to check the getRightTemperatureZone method.
     */
    @Test
    public void test_getRightTemperatureZone_right(){
        when(mUtil.getTempDriverSide()).thenReturn(1);
        int result = mClimateWidgetDetailsModel.getRightTemperatureZone();
        Assert.assertEquals(36, result);
    }

    /**
     * @brief Method to check the getRightTemperatureZone method.
     */
    @Test
    public void test_getRightTemperatureZone_left(){
        int result = mClimateWidgetDetailsModel.getRightTemperatureZone();
        Assert.assertEquals(36, result);
    }

    /**
     * @brief Method to check the getLeftTemperatureZone method.
     */
    @Test
    public void test_getLeftTemperatureZone_right() {
        when(mUtil.getTempDriverSide()).thenReturn(1);
        int result = mClimateWidgetDetailsModel.getLeftTemperatureZone();
        Assert.assertEquals(35, result);
    }

    /**
     * @brief Method to check the getLeftTemperatureZone method.
     */
    @Test
    public void test_getLeftTemperatureZone_left() {
        int result = mClimateWidgetDetailsModel.getLeftTemperatureZone();
        Assert.assertEquals(35, result);
    }

    /**
     * @brief Method to check the selectRightTemperature method.
     */
    @Test
    public void test_selectRightTemperature() {
        mClimateWidgetDetailsModel.selectRightTemperature(1);
    }

    /**
     * @brief Method to check the selectRightTemperature method.
     */
    @Test
    public void test_selectRightTemperature_rightSide() {
        when(mUtil.getTempDriverSide()).thenReturn(1);
        mClimateWidgetDetailsModel.selectRightTemperature(1);
    }

    /**
     * @brief Method to check the selectLeftTemperature method.
     */
    @Test
    public void test_selectLeftTemperature() {
        mClimateWidgetDetailsModel.selectLeftTemperature(1);
    }

    /**
     * @brief Method to check the selectLeftTemperature method.
     */
    @Test
    public void test_selectLeftTemperature_rightSide() {
        when(mUtil.getTempDriverSide()).thenReturn(1);
        mClimateWidgetDetailsModel.selectLeftTemperature(1);
    }

    /**
     * @brief Method to check the decrementRightTemperature method.
     */
    @Test
    public void test_decrementRightTemperature() {
        when(mUtil.getTempDriverSide()).thenReturn(1);
        mClimateWidgetDetailsModel.decrementRightTemperature(1);
    }

    /**
     * @brief Method to check the incrementRightTemperature method.
     */
    @Test
    public void test_incrementRightTemperature() {
        when(mUtil.getTempDriverSide()).thenReturn(1);
        mClimateWidgetDetailsModel.incrementRightTemperature(1);
    }

    /**
     * @brief Method to check the decrementLeftTemperature method.
     */
    @Test
    public void test_decrementLeftTemperature() {
        mClimateWidgetDetailsModel.decrementLeftTemperature(1);
    }

    /**
     * @brief Method to check the incrementLeftTemperature method.
     */
    @Test
    public void test_incrementLeftTemperature() {
        mClimateWidgetDetailsModel.incrementLeftTemperature(1);
    }

    /**
     * @brief Method to check the toggleAirFlowWindshieldFloor method.
     */
    @Test
    public void test_toggleAirFlowWindshieldFloor() {
        when(mAirflowModeAvailability.getAvailability()).thenReturn(true);
        mClimateWidgetDetailsModel.toggleAirFlowWindshieldFloor();
    }

    /**
     * @brief Method to check the toggleAirFlowWindshieldFloor method.
     */
    @Test
    public void test_toggleAirFlowWindshieldFloor_notAvailable() {
        mClimateWidgetDetailsModel.toggleAirFlowWindshieldFloor();
    }

    /**
     * @brief Method to check the toggleAirFlowPanelFloor method.
     */
    @Test
    public void test_toggleAirFlowPanelFloor() {
        when(mAirflowModeAvailability.getAvailability()).thenReturn(true);
        mClimateWidgetDetailsModel.toggleAirFlowPanelFloor();
    }

    /**
     * @brief Method to check the toggleAirFlowPanelFloor method.
     */
    @Test
    public void test_toggleAirFlowPanelFloor_notAvailable() {
        mClimateWidgetDetailsModel.toggleAirFlowPanelFloor();
    }

    /**
     * @brief Method to check the toggleAirFlowFloor method.
     */
    @Test
    public void test_toggleAirFlowFloor() {
        when(mAirflowModeAvailability.getAvailability()).thenReturn(true);
        mClimateWidgetDetailsModel.toggleAirFlowFloor();
    }

    /**
     * @brief Method to check the toggleAirFlowPanel method.
     */
    @Test
    public void test_toggleAirFlowPanel() {
        when(climateProperty.getAvailability()).thenReturn(true);
        mClimateWidgetDetailsModel.toggleAirFlowPanel();
    }

    /**
     * @brief Method to check the toggleAutoButton method.
     */
    @Test
    public void test_toggleAutoButton() {
        mClimateWidgetDetailsModel.toggleAutoButton();
    }

    /**
     * @brief Method to check the toggleMaxAc method.
     */
    @Test
    public void test_toggleMaxAc() {
        mClimateWidgetDetailsModel.toggleMaxAc();
    }

    /**
     * @brief Method to check the toggleSync method.
     */
    @Test
    public void test_toggleSync() {
        mClimateWidgetDetailsModel.toggleSync();
    }

    /**
     * @brief Method to check the isPowerModeAutoActive method.
     */
    @Test
    public void test_isPowerModeAutoActive() {
        mClimateWidgetDetailsModel.isPowerModeAutoActive();
    }

    /**
     * @brief Method to check the checkAvailability method.
     */
    @Test
    public void test_checkAvailability() {
        mClimateWidgetDetailsModel.checkAvailability();
    }

    /**
     * @brief Method to check the updateWidgetVisibilityChanged method.
     */
    @Test
    public void test_updateWidgetVisibilityChanged() {
        mClimateWidgetDetailsModel.updateWidgetVisibilityChanged(true);
    }

    /**
     * @brief Method to check the createFeatureList method.
     */
    @Test
    public void test_createFeatureList() throws Exception {
        Method privateMethod = mClimateWidgetDetailsModel.getClass()
                .getDeclaredMethod("createFeatureList");
        privateMethod.setAccessible(true);
        for (int i=0; i <=14; i+=2) {
            privateMethod.invoke(mClimateWidgetDetailsModel);
        }
    }

    }