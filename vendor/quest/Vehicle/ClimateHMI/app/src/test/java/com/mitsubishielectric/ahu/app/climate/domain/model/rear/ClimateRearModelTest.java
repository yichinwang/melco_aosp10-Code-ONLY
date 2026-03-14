
/**
 * @file       ClimateRearModelTest.java
 * @brief      This file contains test implementation of ClimateRearModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jyothi Anna Johny.
 */


package com.mitsubishielectric.ahu.app.climate.domain.model.rear;

import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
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
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({HvacServiceListener.class, ClimateRearModel.class, HvacServiceInterfaceManager.class,
        ClimateRearMessageHandler.class, Util.class, Bundle.class, Message.class})
public class ClimateRearModelTest {

    /**
     * Instance of the HvacServiceInterfaceManager.
     */
    HvacServiceInterfaceManager mHvacServiceInterfaceManager;

    /**
     * Instance of ClimateRearMessageHandler.
     */
    @Mock
    ClimateRearMessageHandler mClimateRearMessageHandler;

    /**
     * Instance of the IUtil.
     */
    @Mock
    IUtil mUtil;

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
     * Instance of the ClimateProperty.
     */
    @Mock
    ArrayList<ClimateProperty> mFeatureListData;

    /**
     * Instance of the ClimateProperty.
     */
    @Mock
    ClimateProperty mRearLeftTempControl;

    /**
     * Instance of the ClimateProperty.
     */
    @Mock
    ClimateProperty mRearRightTempControl;

    /**
     * Instance of the ClimateRearModel.
     */
    @Mock
    ClimateRearModel mClimateRearModel;

    /**
     * Instance of the IClimateRearModelNotifier.
     */
    @Mock
    IClimateRearModelNotifier mClimateRearModelNotifier;

    /**
     * Instance of ClimateProperty.
     */
    @Mock
    ClimateProperty mClimateProperty;

    /**
     * Instance of the HvacServiceListener.
     */
    @Mock
    HvacServiceListener mHvacServiceListener;

    /**
     * Instance of the HvacServiceInitialState.
     */
    @Mock
    HvacServiceInitialState mHvacServiceInitialState;

    /**
     * Instance of the ClimateRearMessageHandler.
     */
    @Mock
    ClimateRearMessageHandler mHandler;

    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws  Exception{
        MockitoAnnotations.initMocks(this);
        mFeatureListData.add(mClimateProperty);
        suppress(constructor(HvacServiceInterfaceManager.class));
        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(mUtil);
        PowerMockito.whenNew(ClimateRearMessageHandler.class).withArguments(mClimateRearModelNotifier).
                thenReturn(mClimateRearMessageHandler);
        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(mMessage);
        when(mMessage.getData()).thenReturn(mBundle);
        mClimateRearModel = new ClimateRearModel();
        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();

        setPrivateField(mClimateRearModel,"mLogUtility", mLogUtility);

        setPrivateField(mHvacServiceInterfaceManager,"mHvacServiceInitialState", mHvacServiceInitialState);
        setPrivateField(mHvacServiceInterfaceManager,"mHvacServiceListener", mHvacServiceListener);
        setPrivateField(mHvacServiceInterfaceManager,"mLogUtility", mLogUtility);
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(Object className, String fieldName, Object value) {
        Whitebox.setInternalState(className, fieldName, value);
    }

    /**
     * @brief test case to run addModelNotifier method.
     */
    @Test
    public void test_addModelNotifier()  {
        mClimateRearModel.addModelNotifier(mClimateRearModelNotifier);
    }

    /**
     * @brief test case to run startObserver method.
     */
    @Test
    public void test_startObserver() {
        mClimateRearModel.startObserver();
    }

    /**
     * @brief test case to run getAllInitialProperty method.
     */
    @Test
    public void test_getAllInitialProperty() {
        mClimateRearModel.getAllInitialProperty();
    }

    /**
     * @brief test case to run setNewSyncState method.
     */
    @Test
    public void test_setNewSyncState() {
        mClimateRearModel.setNewSyncState(0);
    }

    /**
     * @brief test case to run setNewAutoState method.
     */
    @Test
    public void test_setNewAutoState() {
        mClimateRearModel.setNewAutoState(0);
    }

    /**
     * @brief test case to run setRearOffState method.
     */
    @Test
    public void test_setRearOffState() {
        mClimateRearModel.setRearOffState(0,0);
    }

    /**
     * @brief test case to run setNewLockStatus method.
     */
    @Test
    public void test_setNewLockStatus() {
        mClimateRearModel.setNewLockStatus(0);
    }

    /**
     * @brief test case to run onDecreaseLeftTemperature method.
     */
    @Test
    public void test_onDecreaseLeftTemperature() throws Exception {
        when(mUtil.getPrevTempValue(any())).thenReturn(new TemperatureValue(0f, 0));
        mClimateRearModel.onDecreaseLeftTemperature(0);
        when(mUtil.isPnetArchitecture()).thenReturn(true);
        mClimateRearModel.onDecreaseLeftTemperature(0);
    }

    /**
     * @brief test case to run onIncreaseLeftTemperature method.
     */
    @Test
    public void test_onIncreaseLeftTemperature() throws Exception {
        when(mUtil.getIncreaseTemp(any())).thenReturn(new TemperatureValue(0f, 0));
        mClimateRearModel.onIncreaseLeftTemperature(0);
        when(mUtil.isPnetArchitecture()).thenReturn(true);
        mClimateRearModel.onIncreaseLeftTemperature(0);
    }

    /**
     * @brief test case to run onDecreaseRightTemperature method.
     */
    @Test
    public void test_onDecreaseRightTemperature() throws Exception {
        when(mUtil.getPrevTempValue(any())).thenReturn(new TemperatureValue(0f, 0));
        mClimateRearModel.onDecreaseRightTemperature(0);
    }

    /**
     * @brief test case to run onIncreaseRightTemperature method.
     */
    @Test
    public void test_onIncreaseRightTemperature() throws Exception {
        when(mUtil.getIncreaseTemp(any())).thenReturn(new TemperatureValue(0f, 0));
        mClimateRearModel.onIncreaseRightTemperature(0);
    }

    /**
     * @brief test case to run setBlowerSpeed method.
     */
    @Test
    public void test_setBlowerSpeed() {
        mClimateRearModel.setBlowerSpeed(0, 0, 0);
    }

    /**
     * @brief test case to run selectLeftTemperature method.
     */
    @Test
    public void test_selectLeftTemperature() throws Exception {
        when(mUtil.getSelectTemp(anyInt())).thenReturn(new TemperatureValue(0f, 0));
        mClimateRearModel.selectLeftTemperature(0);
        when(mUtil.isPnetArchitecture()).thenReturn(true);
        mClimateRearModel.selectLeftTemperature(0);
    }

    /**
     * @brief test case to run selectRightTemperature method.
     */
    @Test
    public void test_selectRightTemperature() throws Exception {
        when(mUtil.getSelectTemp(anyInt())).thenReturn(new TemperatureValue(0f, 0));
        mClimateRearModel.selectRightTemperature(0);
    }

    /**
     * @brief test case to run setPanelState method.
     */
    @Test
    public void test_setPanelState() {
        mClimateRearModel.setPanelState(0);
    }

    /**
     * @brief test case to run setFloorState method.
     */
    @Test
    public void test_setFloorState() {
        mClimateRearModel.setFloorState(0);
    }

    /**
     * @brief test case to run getAvailabilityForAnim method.
     */
    @Test
    public void test_getAvailabilityForAnim() {
        setPrivateField(mClimateRearModel, "mClimateRearModelNotifier", mClimateRearModelNotifier);
        when(mRearLeftTempControl.getAvailability()).thenReturn(true);
        when(mRearRightTempControl.getAvailability()).thenReturn(true);
        mClimateRearModel.getAvailabilityForAnim();
    }

    /**
     * @brief test case to run getRearHvacPowerStatus method.
     */
    @Test
    public void test_getRearHvacPowerStatus() {
        int result = mClimateRearModel.getRearHvacPowerStatus();
        Assert.assertEquals(true, result <= 0);
    }

    /**
     * @brief test case to run getRearBlowerSpeed method.
     */
    @Test
    public void test_getRearBlowerSpeed(){
        int result = mClimateRearModel.getRearBlowerSpeed();
        Assert.assertEquals(true, result <= 0);
    }

    /**
     * @brief test case to run updateRearAirFlowAutoMode method.
     */
    @Test
    public void test_updateRearAirFlowAutoMode() {
        mClimateRearModel.updateRearAirFlowAutoMode();
    }

    /**
     * @brief test case to run disableRearAirFlowAutoMode method.
     */
    @Test
    public void test_disableRearAirFlowAutoMode() {
        mClimateRearModel.disableRearAirFlowAutoMode();
    }

    /**
     * @brief test case to run notifyPropertyChange method.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception {
        setPrivateField(mClimateRearModel,"mHandler", mHandler);
        mClimateRearModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief test case to run notifyPropertyChange method.
     */
    @Test
    public void test_notifyPropertyChange_handlerNull() {
        mClimateRearModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief test case to run stopObserver method.
     */
    @Test
    public void test_stopObserver() {
        mClimateRearModel.stopObserver();
    }

    /**
     * @brief test case to run onRightTempStatusChange method.
     */
    @Test
    public void test_onRightTempStatusChange() {
        mClimateRearModel.onRightTempStatusChange(0);
    }

    /**
     * @brief test case to run onLeftTempStatusChange method.
     */
    @Test
    public void test_onLeftTempStatusChange()  {
        mClimateRearModel.onLeftTempStatusChange(0);
        when(mUtil.isPnetArchitecture()).thenReturn(true);
        mClimateRearModel.onLeftTempStatusChange(0);
    }

    /**
     * @brief test case to run setPanelFloorState method.
     */
    @Test
    public void test_setPanelFloorState() {
        mClimateRearModel.setPanelFloorState(0);
    }

}

