package com.mitsubishielectric.ahu.app.climate.domain.model;

import android.os.Bundle;
import android.os.Message;

import com.mitsubishielectric.ahu.app.climate.common.components.ClimateProperty;
import com.mitsubishielectric.ahu.app.climate.common.components.IUtil;
import com.mitsubishielectric.ahu.app.climate.common.components.Util;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.IHvacServiceListener;
import com.mitsubishielectric.ahu.lib.hvacserviceinterface.TemperatureValue;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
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
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test class for ClimateFrontModel.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({HvacServiceListener.class, IHvacServiceListener.Stub.class, ClimateFrontModel.class, HvacServiceInterfaceManager.class,
        Bundle.class, Message.class, Util.class})
public class ClimateFrontModelTest {

    /**
     * Instance of HvacServiceInitialState.
     */
    @Mock
    HvacServiceInitialState mHvacServiceInitialState;

    /**
     * Instance of ClimateFrontModelHandler.
     */
    @Mock
    ClimateFrontModelHandler mClimateFrontModelHandler;

    /**
     * Instance of ClimateProperty.
     */
    @Mock
    ClimateProperty mClimateProperty;

    /**
     * Instance of ClimateProperty.
     */
    @Mock
    ClimateProperty mAirflowModeAvailability;

    /**
     * Instance of ClimateProperty.
     */
    @Mock
    ClimateProperty mTriModeAvailability;

    /**
     * Instance of ClimateProperty.
     */
    @Mock
    ClimateProperty mAlternateTriModeAvailability;

    /**
     * Instance of IUtil.
     */
    @Mock
    IUtil mUtil;

    /**
     * Instance of IClimateFrontModelNotify.
     */
    @Mock
    IClimateFrontModelNotify mClimateFrontModelNotify;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Instance of HvacPageTouchHandler.
     */
    @Mock
    HvacPageTouchHandler mHvacPageTouchHandler;

    /**
     * Variable to store feature list.
     */
    @Mock
    ArrayList<ClimateProperty> mFeatureListData =new ArrayList<>();

    /**
     * Instance of ClimateFrontModel.
     */
    @Mock
    ClimateFrontModel mClimateFrontModel;

    /**
     * Instance of IClimateFrontModelNotify.
     */
    @Mock
    IClimateFrontModelNotify presenterListener;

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
     * Instance of Message.
     */
    @Mock
    ClimateFrontModelHandler mHandler;

    /**
     * Instance of TemperatureValue.
     */
    TemperatureValue mTemperatureValue;

    /**
     * Instance of HvacServiceListener.
     */
    HvacServiceListener mHvacServiceListener;

    /**
     * Instance of HvacServiceInterfaceManager.
     */
    HvacServiceInterfaceManager mHvacServiceInterfaceManager;
    
    /**
     * @brief setUp method to initialize all objects.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mFeatureListData.add(mClimateProperty);
        suppress(constructor(IHvacServiceListener.Stub.class));
        suppress(constructor(HvacServiceInterfaceManager.class));
        mHvacServiceListener = new HvacServiceListener();
        when(mHvacServiceListener.isIgnitionOn()).thenReturn(true);
        PowerMockito.whenNew(ClimateFrontModelHandler.class).withNoArguments().
                thenReturn(mClimateFrontModelHandler);
        PowerMockito.whenNew(HvacPageTouchHandler.class).withArguments(ITouchUpdater.class)
                .thenReturn(mHvacPageTouchHandler);
        TemperatureValue temperatureValue = Mockito.mock(TemperatureValue.class);
        PowerMockito.whenNew(TemperatureValue.class).withNoArguments().thenReturn(temperatureValue);
        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(mUtil);
        PowerMockito.whenNew(ClimateFrontModelHandler.class).withNoArguments().thenReturn(mHandler);

        mClimateFrontModel = new ClimateFrontModel();
        mHvacServiceInterfaceManager = HvacServiceInterfaceManager.getInstance();

        setPrivateField(mClimateFrontModel, "mHvacServiceInterfaceManager", mHvacServiceInterfaceManager);
        setPrivateField(mClimateFrontModel, "mLogUtility", mLogUtility);
        setPrivateField(mClimateFrontModel, "mAirflowModeAvailability", mAirflowModeAvailability);
        setPrivateField(mClimateFrontModel, "mAlternateTriModeAvailability", mAlternateTriModeAvailability);
        setPrivateField(mClimateFrontModel, "mTriModeAvailability", mTriModeAvailability);

        setPrivateField(mHvacServiceInterfaceManager, "mHvacServiceListener", mHvacServiceListener);
        setPrivateField(mHvacServiceInterfaceManager, "mHvacServiceInitialState", mHvacServiceInitialState);
        setPrivateField(mHvacServiceInterfaceManager, "mLogUtility", mLogUtility);

        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(mBundle);
        PowerMockito.whenNew(Message.class).withNoArguments().thenReturn(msg);
        
    }

    /**
     * @brief remove objects.
     */
    @After
    public void tearDown() throws Exception {
        setPrivateField(mClimateFrontModel,"mHandler", null);
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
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
     * @brief test case to run startObserving method.
     */
    @Test
    public void test_startObserving() throws Exception {
        mClimateFrontModel.startObserving();

    }

    /**
     * @brief test case to run stopObserving method.
     */
    @Test
    public void test_stopObserving() throws Exception {
        mClimateFrontModel.stopObserving();

    }

    /**
     * @brief test case to run addPresenterListener method.
     */
    @Test
    public void test_addPresenterListener() {
        mClimateFrontModel.addPresenterListener(mClimateFrontModelNotify);
    }

    /**
     * @brief test case to run isPropertySupported method.
     */
    @Test
    public void test_isPropertySupported() {
        for (int i = 0;i<1000;i++) {
            mClimateFrontModel.isPropertySupported(i);
        }
    }

    /**
     * @brief test case to run getSupportedProperties method.
     */
    @Test
    public void test_getSupportedProperties() {
        List<ClimateProperty> result = mClimateFrontModel.getSupportedProperties();
        Assert.assertNotNull(result);
    }

    /**
     * @brief test case to run toggleSync method.
     */
    @Test
    public void test_toggleSync() {
        mClimateFrontModel.toggleSync(0);
    }

    /**
     * @brief test case to run toggleAc method.
     */
    @Test
    public void test_toggleAc() {
        mClimateFrontModel.toggleAc(0);
    }

    /**
     * @brief test case to run toggleRecirculation method.
     */
    @Test
    public void test_toggleRecirculation() {
        mClimateFrontModel.toggleRecirculation(0);
    }

    /**
     * @brief test case to run toggleMaxAc method.
     */
    @Test
    public void test_toggleMaxAc() {
        mClimateFrontModel.toggleMaxAc(0);
    }

    /**
     * @brief test case to run toggleMaxDefrost method.
     */
    @Test
    public void test_toggleMaxDefrost() {
        mClimateFrontModel.toggleMaxDefrost(0);
    }

    /**
     * @brief test case to run loadInitialDetails method.
     */
    @Test
    public void test_toggleFrontDefrost() {
        mClimateFrontModel.toggleFrontDefrost(0);
    }

    /**
     * @brief test case to run toggleRearDefrost method.
     */
    @Test
    public void test_toggleRearDefrost() {
        mClimateFrontModel.toggleRearDefrost(0);
    }

    /**
     * @brief test case to run toggleFrontAuto method.
     */
    @Test
    public void test_toggleFrontAuto() {
        mClimateFrontModel.toggleFrontAuto(0);
    }

    /**
     * @brief test case to run toggleClimateStatus method.
     */
    @Test
    public void test_toggleClimateStatus() {
        mClimateFrontModel.toggleClimateStatus(0);
    }

    /**
     * @brief test case to run setBlowerSpeed method.
     */
    @Test
    public void test_setBlowerSpeed() {
        mClimateFrontModel.setBlowerSpeed(0, 0, 0);
    }

    /**
     * @brief test case to run toggleAirFlowPanelFloor method.
     */
    @Test
    public void test_toggleAirFlowPanelFloor() {
        mClimateFrontModel.toggleAirFlowPanelFloor(0);
    }

    /**
     * @brief test case to run toggleAirFlowPanelFloor method.
     */
    @Test
    public void test_toggleAirFlowPanelFloor_mAirflowModeAvailability() {
        when(mAirflowModeAvailability.getAvailability()).thenReturn(true);
        mClimateFrontModel.toggleAirFlowPanelFloor(0);
    }

    /**
     * @brief test case to run toggleAirFlowWindshieldFloor method.
     */
    @Test
    public void test_toggleAirFlowWindshieldFloor() {
        mClimateFrontModel.toggleAirFlowWindshieldFloor(0);
    }

    /**
     * @brief test case to run toggleAirFlowWindshieldFloor method.
     */
    @Test
    public void test_toggleAirFlowWindshieldFloor_mAirflowModeAvailability() {
        when(mAirflowModeAvailability.getAvailability()).thenReturn(true);
        mClimateFrontModel.toggleAirFlowWindshieldFloor(0);
    }

    /**
     * @brief test case to run updateInitialState method.
     */
    @Test
    public void test_updateInitialState_handlerNull()  {
        mClimateFrontModel.updateInitialState();
    }

    /**
     * @brief test case to run getFrontBlowerSpeed method.
     */
    @Test
    public void test_getFrontBlowerSpeed() {
        int result = mClimateFrontModel.getFrontBlowerSpeed();
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief test case to run getFrontHvacPowerStatus method.
     */
    @Test
    public void test_getFrontHvacPowerStatus() {
        int result = mClimateFrontModel.getFrontHvacPowerStatus();
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief test case to run getAvailabilityForAnim method.
     */
    @Test
    public void test_getAvailabilityForAnim() throws Exception {
        setPrivateField(mClimateFrontModel, "mClimateFrontModelNotify", mClimateFrontModelNotify);
        mClimateFrontModel.getAvailabilityForAnim();
    }

    /**
     * @brief test case to run getAvailabilityForAnim method.
     */
    @Test
    public void test_getAvailabilityForAnim_right() throws Exception {
        setPrivateField(mClimateFrontModel, "mUtil", mUtil);
        when(mUtil.getDriverSide()).thenReturn(1);
        mClimateFrontModel.getAvailabilityForAnim();
    }


    /**
     * @brief test case to run updateAirFlowAutoMode method.
     */
    @Test
    public void tes_updateAirFlowAutoMode_handlerNull() {
        mClimateFrontModel.updateAirFlowAutoMode();
    }

    /**
     * @brief test case to run disableAirFlowAutoMode method.
     */
    @Test
    public void test_disableAirFlowAutoMode_handlerNull() {
        mClimateFrontModel.disableAirFlowAutoMode();
    }

    /**
     * @brief test case to run notifyPropertyChange method.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception {
        setPrivateField(mClimateFrontModel,"mHandler", mHandler);
        mClimateFrontModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief test case to run notifyPropertyChange method.
     */
    @Test
    public void test_notifyPropertyChange_handlerNull() throws Exception {
        setPrivateField(mClimateFrontModel,"mHandler", null);
        mClimateFrontModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief test case to run onRightTempStatusChange method.
     */
    @Test
    public void test_onRightTempStatusChange() {
        mClimateFrontModel.onRightTempStatusChange(1);
    }

    /**
     * @brief test case to run onRightTempStatusChange method with driver side not left.
     */
    @Test
    public void test_onRightTempStatusChange_driverSideNotLeft() throws Exception {
        when(mUtil.getTempDriverSide()).thenReturn(1);
        when(mUtil.getSelectTemp(1)).thenReturn(mTemperatureValue);
        mClimateFrontModel.onRightTempStatusChange(1);
    }

    /**
     * @brief test case to run onLeftTempStatusChange method.
     */
    @Test
    public void test_onLeftTempStatusChange(){
        mClimateFrontModel.onLeftTempStatusChange(1);
    }

    /**
     * @brief test case to run onLeftTempStatusChange method.
     */
    @Test
    public void test_onLeftTempStatusChange_right(){
        when(mUtil.getTempDriverSide()).thenReturn(1);
        mClimateFrontModel.onLeftTempStatusChange(1);
    }

    /**
     * @brief test case to run onLeftTempStatusChange method with driver side not left.
     */
    @Test
    public void test_onLeftTempStatusChange_driverSideNotLeft() throws Exception {
        when(mUtil.getTempDriverSide()).thenReturn(0);
        when(mUtil.getSelectTemp(1)).thenReturn(mTemperatureValue);
        mClimateFrontModel.onLeftTempStatusChange(1);
    }

    /**
     * @brief test case to run onLeftTempStatusChange method with driver side not left.
     */
    @Test
    public void test_onLeftTempStatusChange_driverSideNotLeft_zero() throws Exception {
        when(mUtil.getTempDriverSide()).thenReturn(0);
        when(mUtil.getSelectTemp(1)).thenReturn(mTemperatureValue);
        mClimateFrontModel.onLeftTempStatusChange(0);
    }


    /**
     * @brief test case to run decrementLeftTemperature method with driver side not left.
     */
    @Test
    public void test_decrementLeftTemperature_driverSideNotLeft() throws Exception {
        when(mUtil.getTempDriverSide()).thenReturn(1);
        when(mUtil.getSelectTemp(1)).thenReturn(mTemperatureValue);
        mClimateFrontModel.decrementLeftTemperature(1);
    }

    /**
     * @brief test case to run decrementLeftTemperature method with driver side not left.
     */
    @Test
    public void test_decrementLeftTemperature_driverSideNotLeft_zero() throws Exception {
        when(mUtil.getTempDriverSide()).thenReturn(1);
        when(mUtil.getSelectTemp(1)).thenReturn(mTemperatureValue);
        mClimateFrontModel.decrementLeftTemperature(0);
    }

    /**
     * @brief test case to run decrementRightTemperature method with driver side not left.
     */
    @Test
    public void test_decrementRightTemperature_driverSideNotLeft() throws Exception {
        when(mUtil.getTempDriverSide()).thenReturn(1);
        when(mUtil.getSelectTemp(1)).thenReturn(mTemperatureValue);
        mClimateFrontModel.decrementRightTemperature(1);
    }

    /**
     * @brief test case to run decrementRightTemperature method with driver side not left.
     */
    @Test
    public void test_decrementRightTemperature_driverSideNotLeft_zero() throws Exception {
        when(mUtil.getTempDriverSide()).thenReturn(1);
        when(mUtil.getSelectTemp(1)).thenReturn(mTemperatureValue);
        mClimateFrontModel.decrementRightTemperature(0);
    }

    /**
     * @brief test case to run getLastSavedPowerStatus method.
     */
    @Test
    public void test_getLastSavedPowerStatus() {
        int result = mClimateFrontModel.getLastSavedPowerStatus();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief test case to run toggleAirFlowFloor method.
     */
    @Test
    public void test_toggleAirFlowFloor() {
        mClimateFrontModel.toggleAirFlowFloor(1);
    }

    /**
     * @brief test case to run toggleAirFlowFloor method.
     */
    @Test
    public void test_toggleAirFlowFloor_mAirflowModeAvailability() {
        when(mAirflowModeAvailability.getAvailability()).thenReturn(true);
        mClimateFrontModel.toggleAirFlowFloor(1);
    }

    /**
     * @brief test case to run toggleAirFlowFloor method.
     */
    @Test
    public void test_toggleAirFlowFloor_mAlternateTriModeAvailability() {
        when(mAlternateTriModeAvailability.getAvailability()).thenReturn(true);
        mClimateFrontModel.toggleAirFlowFloor(1);
    }

    /**
     * @brief test case to run toggleAirFlowFloor method.
     */
    @Test
    public void test_toggleAirFlowFloor_mTriModeAvailability() {
        when(mTriModeAvailability.getAvailability()).thenReturn(true);
        mClimateFrontModel.toggleAirFlowFloor(1);
    }

    /**
     * @brief test case to run toggleAirFlowPanel method.
     */
    @Test
    public void test_toggleAirFlowPanel_mAirflowModeAvailability() {
        when(mAirflowModeAvailability.getAvailability()).thenReturn(true);
        mClimateFrontModel.toggleAirFlowPanel(1);
    }

    /**
     * @brief test case to run toggleAirFlowPanel method.
     */
    @Test
    public void test_toggleAirFlowPanel_mAlternateTriModeAvailability() {
        when(mAlternateTriModeAvailability.getAvailability()).thenReturn(true);
        mClimateFrontModel.toggleAirFlowPanel(1);
    }

    /**
     * @brief test case to run toggleAirFlowPanel method.
     */
    @Test
    public void test_toggleAirFlowPanel_mTriModeAvailability() {
        when(mTriModeAvailability.getAvailability()).thenReturn(true);
        mClimateFrontModel.toggleAirFlowPanel(1);
    }

    /**
     * @brief test case to run toggleAirFlowWindshield method.
     */
    @Test
    public void test_toggleAirFlowWindshield() {
        mClimateFrontModel.toggleAirFlowWindshield(1);
    }

    /**
     * @brief test case to run toggleAirFlowWindshield method.
     */
    @Test
    public void test_toggleAirFlowWindshield_mAlternateTriModeAvailability() {
        when(mAlternateTriModeAvailability.getAvailability()).thenReturn(true);
        mClimateFrontModel.toggleAirFlowWindshield(1);
    }
    
    /**
     * @brief test case to run toggleAirFlowWindshield method.
     */
    @Test
    public void test_toggleAirFlowWindshield_mTriModeAvailability() {
        when(mTriModeAvailability.getAvailability()).thenReturn(true);
        mClimateFrontModel.toggleAirFlowWindshield(1);
    }

    /**
     * @brief test case to run toggleAirFlowWindshield method.
     */
    @Test
    public void test_toggleAirFlowWindshield_mAirflowModeAvailability() {
        when(mAirflowModeAvailability.getAvailability()).thenReturn(true);
        mClimateFrontModel.toggleAirFlowWindshield(1);
    }

    /**
     * @brief test case to run selectRightTemperature method.
     */
    @Test
    public void test_selectRightTemperature() {
        mClimateFrontModel.selectRightTemperature(1);
    }

    /**
     * @brief test case to run selectRightTemperature method.
     */
    @Test
    public void test_selectRightTemperature_right() {
        when(mUtil.getTempDriverSide()).thenReturn(1);
        mClimateFrontModel.selectRightTemperature(1);
    }

    /**
     * @brief test case to run selectLeftTemperature method.
     */
    @Test
    public void test_selectLeftTemperature() {
        mClimateFrontModel.selectLeftTemperature(1);
    }

    /**
     * @brief test case to run selectLeftTemperature method.
     */
    @Test
    public void test_selectLeftTemperature_right() {
        when(mUtil.getTempDriverSide()).thenReturn(1);
        mClimateFrontModel.selectLeftTemperature(1);
    }

    /**
     * @brief test case to run decrementRightTemperature method.
     */
    @Test
    public void test_decrementRightTemperature() {
        mClimateFrontModel.decrementRightTemperature(1);
    }

    /**
     * @brief test case to run incrementRightTemperature method.
     */
    @Test
    public void test_incrementRightTemperature() {
        mClimateFrontModel.incrementRightTemperature(1);
    }

    /**
     * @brief test case to run incrementRightTemperature method.
     */
    @Test
    public void test_incrementRightTemperature_right() {
        when(mUtil.getTempDriverSide()).thenReturn(1);
        mClimateFrontModel.incrementRightTemperature(1);
    }

    /**
     * @brief test case to run decrementLeftTemperature method.
     */
    @Test
    public void test_decrementLeftTemperature(){
        mClimateFrontModel.decrementLeftTemperature(1);
    }

    /**
     * @brief test case to run incrementLeftTemperature method.
     */
    @Test
    public void test_incrementLeftTemperature() {
        mClimateFrontModel.incrementLeftTemperature(1);
    }

    /**
     * @brief test case to run incrementLeftTemperature method.
     */
    @Test
    public void test_incrementLeftTemperature_right() {
        when(mUtil.getTempDriverSide()).thenReturn(1);
        mClimateFrontModel.incrementLeftTemperature(1);
    }

    /**
     * @brief test case to run disableListener method.
     */
    @Test
    public void test_disableListener() {
        mClimateFrontModel.disableListener();
    }
}

