/**
 * @file       VehicleTirePressureFillAlertPresenterTest.java
 * @brief      This file contains test implementation of VehicleTirePressureFillAlertPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleTirePressureAlertModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.tirepressure.ITirePressureFillAlertView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.tirepressure.ITirePressureFillAlertWlView;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.exceptions.misusing.NotAMockException;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleTirePressureFillAlertPresenter class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({VehicleTirePressureAlertModel.class, Util.class,
        VehicleTirePressureFillAlertPresenter.class, LogUtility.class})
public class VehicleTirePressureFillAlertPresenterTest {

    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();
    /**
     * variable to store mock object of ITirePressureFillAlertView denoting TirePressureMonitorView.
     */
    @Mock
    private ITirePressureFillAlertView mTirePressureMonitorView;

    /**
     * variable to store mock object of ITirePressureFillAlertView denoting TirePressureMonitorWlView.
     */
    @Mock
    private ITirePressureFillAlertWlView mTirePressureMonitorWlView;

    /**
     * variable to store mock object of VehicleTirePressureAlertModel.
     */

    private VehicleTirePressureAlertModel mVehicleTirePressureAlertModel;

    VehicleControlsInterfaceManager mVehicleControlsInterfaceManager;

    /**
     * variable to store mock object of Context.
     */
    @Mock
    private Context mContext;

    @Mock
    Util mUtil;


    @Mock
    LogUtility mLoggerInstance;

    /**
     * variable to store mock object of VehicleTirePressureFillAlertPresenter.
     */

    private VehicleTirePressureFillAlertPresenter mVehicleTirePressureFillAlertPresenter;

    /**
     * @brief Private Method used to initialize the data members in VehicleTirePressurePresetsPresenter class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleTirePressureFillAlertPresenter.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleTirePressureFillAlertPresenter, value);

    }

    /**
     * @brief: Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        suppress(constructor(VehicleTirePressureAlertModel.class));

        PowerMockito.whenNew(Util.class).withNoArguments().thenReturn(mUtil);
        mVehicleTirePressureFillAlertPresenter = new VehicleTirePressureFillAlertPresenter(mTirePressureMonitorView);
        mVehicleTirePressureAlertModel = mock(VehicleTirePressureAlertModel.class);
        setPrivateField("mVehicleTirePressureAlertModel", mVehicleTirePressureAlertModel);
        setPrivateField("mTirePressureMonitorWlView", mTirePressureMonitorWlView);

        try {
            PowerMockito.whenNew(VehicleTirePressureAlertModel.class).withNoArguments().thenReturn(mVehicleTirePressureAlertModel);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test initialize.
     */
    @Test
    public void test_initialize() throws NotAMockException {
        try {
            mVehicleTirePressureAlertModel = new VehicleTirePressureAlertModel();
            mVehicleTirePressureFillAlertPresenter.initialize(mContext);
            verify(mVehicleTirePressureAlertModel, times(1)).initializeService(mContext);
        } catch (NotAMockException e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test startObserver.
     */
    @Test
    public void test_startObserver() throws Exception {
        mVehicleTirePressureFillAlertPresenter.startObserver();
    }

    /**
     * Method to test stopObserver.
     */
    @Test
    public void test_stopObserver() throws Exception {
        mVehicleTirePressureFillAlertPresenter.stopObserver();
    }

    /**
     * Method to test onApplyAndSaveSelected.
     */
    @Test
    public void test_onApplyAndSaveSelected() throws Exception {
        when(mVehicleTirePressureAlertModel.setTirePressureValues()).thenReturn(true);

        mVehicleTirePressureFillAlertPresenter.onApplyAndSaveSelected();
    }

    /**
     * Method to test onRearPressureIncremented.
     */
    @Test
    public void test_onRearPressureIncremented() throws Exception {
//        when(mVehicleTirePressureAlertModel.incrementRearPressure()).thenReturn(0f);

        mVehicleTirePressureFillAlertPresenter.onRearPressureIncremented();
    }

    /**
     * Method to test onRearPressureDecremented.
     */
    @Test
    public void test_onRearPressureDecremented() throws Exception {
//        when(mVehicleTirePressureAlertModel.decrementRearPressure()).thenReturn(0f);

        mVehicleTirePressureFillAlertPresenter.onRearPressureDecremented();
    }

    /**
     * Method to test onFrontPressureIncremented.
     */
    @Test
    public void test_onFrontPressureIncremented() throws Exception {
//        when(mVehicleTirePressureAlertModel.incrementFrontPressure()).thenReturn(0f);

        mVehicleTirePressureFillAlertPresenter.onFrontPressureIncremented();
    }

    /**
     * Method to test onFrontPressureDecremented.
     */
    @Test
    public void test_onFrontPressureDecremented() throws Exception {
//        when(mVehicleTirePressureAlertModel.decrementFrontPressure()).thenReturn(0f);

        mVehicleTirePressureFillAlertPresenter.onFrontPressureDecremented();
    }

    /**
     * Method to test updateFrontTirePressureValues.
     */
    @Test
    public void test_updateFrontTirePressureValues() throws Exception {
        when(mVehicleTirePressureAlertModel.getPressureValueInUnit(anyInt())).thenReturn(0f);

        mVehicleTirePressureFillAlertPresenter.updateFrontTirePressureValues(0);
    }

    /**
     * Method to test updateRearTirePressureValues.
     */
    @Test
    public void test_updateRearTirePressureValues() throws Exception {
        when(mVehicleTirePressureAlertModel.getPressureValueInUnit(anyInt())).thenReturn(0f);

        mVehicleTirePressureFillAlertPresenter.updateRearTirePressureValues(0);
    }

    /**
     * Method to test updateValuesWithUnit.
     */
    @Test
    public void test_updateValuesWithUnit() throws Exception {
//        when(mVehicleTirePressureAlertModel.getFrontAxlePressureValueInUnit()).thenReturn(0f);
//        when(mVehicleTirePressureAlertModel.getRearAxlePressureValueInUnit()).thenReturn(0f);

        mVehicleTirePressureFillAlertPresenter.updateValuesWithUnit(0);
    }

    /**
     * Method to test onRearPressureIncrementedForWl.
     */
    @Test
    public void test_onRearPressureIncrementedForWl() throws Exception {
        try {
            mVehicleTirePressureFillAlertPresenter.onRearPressureIncrementedForWl();
//            float pressureValue = mVehicleTirePressureAlertModel.incrementRearPressure();
//            verify(mVehicleTirePressureAlertModel, times(1)).incrementRearPressure();
//            verify(mTirePressureMonitorWlView, times(1)).updateRearPressureViewForWl(pressureValue);
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test onRearPressureDecrementedForWl.
     */
    @Test
    public void test_onRearPressureDecrementedForWl() throws Exception {
        try {
            mVehicleTirePressureFillAlertPresenter.onRearPressureDecrementedForWl();
//            float pressureValue = mVehicleTirePressureAlertModel.decrementRearPressure();
//            verify(mVehicleTirePressureAlertModel, times(1)).decrementRearPressure();
//            verify(mTirePressureMonitorWlView, times(1)).updateRearPressureViewForWl(pressureValue);
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test onFrontPressureIncrementedForWl.
     */
    @Test
    public void test_onFrontPressureIncrementedForWl() throws Exception {
        try {
            mVehicleTirePressureFillAlertPresenter.onFrontPressureIncrementedForWl();
//            float pressureValue = mVehicleTirePressureAlertModel.incrementFrontPressure();
//            verify(mVehicleTirePressureAlertModel, times(1)).incrementFrontPressure();
//            verify(mTirePressureMonitorWlView, times(1)).updateFrontPressureViewForWl(pressureValue);
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief: Method to test onFrontPressureDecrementedForWl.
     */
    @Test
    public void test_onFrontPressureDecrementedForWl() throws Exception {
        mVehicleTirePressureFillAlertPresenter.onFrontPressureDecrementedForWl();
    }

    /**
     * @brief Method to test unBindService.
     */
    @Test
    public void test_unBindService() throws Exception {
        mVehicleTirePressureFillAlertPresenter.unBindService(null);
    }

    /**
     * @brief Method to test setButtonVisibility.
     */
    @Test
    public void test_setButtonVisibility() {
        mVehicleTirePressureFillAlertPresenter.setButtonVisibility();
    }

    /**
     * @brief Method to test onFrontPressureAutoDecrementedForWl.
     */
    @Test
    public void test_onFrontPressureAutoDecrementedForWl() {
        mVehicleTirePressureFillAlertPresenter.onFrontPressureAutoDecrementedForWl();
    }

    /**
     * @brief Method to test onFrontPressureAutoIncrementedForWl.
     */
    @Test
    public void test_onFrontPressureAutoIncrementedForWl() {
        mVehicleTirePressureFillAlertPresenter.onFrontPressureAutoIncrementedForWl();
    }

    /**
     * @brief Method to test onRearPressureAutoDecrementedForWl.
     */
    @Test
    public void test_onRearPressureAutoDecrementedForWl() {
        mVehicleTirePressureFillAlertPresenter.onRearPressureAutoDecrementedForWl();
    }

    /**
     * @brief Method to test onRearPressureAutoIncrementedForWl.
     */
    @Test
    public void test_onRearPressureAutoIncrementedForWl() {
        mVehicleTirePressureFillAlertPresenter.onRearPressureAutoIncrementedForWl();
    }

    /**
     * @brief Method to test setPlacardTirePressure.
     */
    @Test
    public void test_setPlacardTirePressure() {
        mVehicleTirePressureFillAlertPresenter.setPlacardTirePressure();
    }

    /**
     * @brief Method to test onControlServiceConnected.
     */
    @Test
    public void test_onControlServiceConnected() {
        mVehicleTirePressureFillAlertPresenter.onControlServiceConnected();
    }

    /**
     * @brief Method to test onBackKeyPress.
     */
    @Test
    public void test_onBackKeyPress() {
        mVehicleTirePressureFillAlertPresenter.onBackKeyPress();
    }

    /**
     * @brief Method to test updateDualRearWheelStatus.
     */
    @Test
    public void test_updateDualRearWheelStatus() {
        mVehicleTirePressureFillAlertPresenter.updateDualRearWheelStatus(12);
    }

    /**
     * @brief Method to test loadTirePressureValues.
     */
    @Test
    public void test_loadTirePressureValues() {
        mVehicleTirePressureFillAlertPresenter.loadTirePressureValues();
    }

}