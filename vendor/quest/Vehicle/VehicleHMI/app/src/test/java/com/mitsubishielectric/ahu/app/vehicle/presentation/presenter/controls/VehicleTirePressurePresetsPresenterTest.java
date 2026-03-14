/**
 * @file       VehicleTirePressurePresetsPresenter.java
 * @brief      This file contains test implementation of VehicleTirePressurePresetsPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleTirePressureAlertModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleTirePressurePresetsModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.tirepressure.ITirePressurePresetsView;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceListener;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleTirePressurePresetsPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleTirePressureAlertModel.class,VehicleTirePressurePresetsModel.class,
        VehicleTirePressurePresetsModel.class, Util.class,VehicleTirePressurePresetsPresenter.class,
        VehicleControlsInterfaceManager.class,IVehicleControlsServiceListener.Stub.class,
        VehicleControlsPropertyPool.class, LogUtility.class})
public class VehicleTirePressurePresetsPresenterTest {

    /**
     * variable to store mock object of ITirePressurePresetsView.
     */
    @Mock
    private ITirePressurePresetsView mTirePressurePresetsView;

    /**
     * variable to store mock object of VehicleTirePressurePresetsModel.
     */
    private VehicleTirePressurePresetsModel mVehicleTirePressurePresetsModel;


    /**
     * variable to store mock object of VehicleControlsInterfaceManager.
     */
    VehicleControlsInterfaceManager mVehicleControlsInterfaceManager;

    /**
     * variable to store mock object of Util.
     */
    @Mock
    private Util mUtil;

    /**
     * variable to store mock object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * variable to store mock object of VehicleTirePressurePresetsPresenter.
     */
    private VehicleTirePressurePresetsPresenter mVehicleTirePressurePresetsPresenter;

    /**
     * @brief Private Method used to initialize the data members in VehicleTirePressurePresetsPresenter class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleTirePressurePresetsPresenter.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleTirePressurePresetsPresenter, value);

    }

    /**
     * @brief Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);

        suppress(constructor(IVehicleControlsServiceListener.Stub.class));
        suppress(constructor(VehicleControlsPropertyPool.class));
        whenNew(Util.class).withNoArguments().thenReturn(mUtil);
        mVehicleControlsInterfaceManager = VehicleControlsInterfaceManager.getInstance();
        mVehicleTirePressurePresetsPresenter=new VehicleTirePressurePresetsPresenter(mTirePressurePresetsView);
        mVehicleTirePressurePresetsModel=mock(VehicleTirePressurePresetsModel.class);
        whenNew(VehicleTirePressurePresetsModel.class).withNoArguments().thenReturn(mVehicleTirePressurePresetsModel);
        setPrivateField("mVehicleTirePressurePresetsModel",mVehicleTirePressurePresetsModel);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name           ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleTirePressurePresetsPresenter.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief method to test loadTirePressurePresetList.
     */
    @Test
    public void test_loadTirePressurePresetList() throws Exception {
        mVehicleTirePressurePresetsPresenter.loadTirePressurePresetList();
    }

    /**
     * @brief Method to test startObserver.
     */
    @Test
    public void test_startObserver() throws Exception {
        mVehicleTirePressurePresetsPresenter.startObserver();
    }

    /**
     * @brief Method to test stopObserver
     */
    @Test
    public void test_stopObserver() throws Exception {
        mVehicleTirePressurePresetsPresenter.stopObserver();
    }

    /**
     * @brief Method to test onApplySelected.
     */
    @Test
    public void test_onApplySelected() throws Exception {
        mVehicleTirePressurePresetsPresenter.onApplySelected(0);
    }

    /**
     * @brief Method to test onDeleteSelected.
     */
    @Test
    public void test_onDeleteSelected() throws Exception {
        mVehicleTirePressurePresetsPresenter.onDeleteSelected(0);
    }

    /**
     * @brief Method to test updateDeletedPresetView.
     */
    @Test
    public void test_updateDeletedPresetView() throws Exception {
        when(mVehicleTirePressurePresetsModel.isPresetListItemEmpty(anyInt())).thenReturn(true);
        mVehicleTirePressurePresetsPresenter.updateDeletedPresetView(0);
    }

    /**
     * @brief Method to test updateValuesWithUnit.
     */
    @Test
    public void test_updateValuesWithUnit() throws Exception {
        when(mVehicleTirePressurePresetsModel.getSavedPlacardTirePressure()).thenReturn(Arrays.<PlacardTirePressure>asList(new PlacardTirePressure(0, 0)));
        when(mVehicleTirePressurePresetsModel.isPresetListEmpty()).thenReturn(true);
        when(mVehicleTirePressurePresetsModel.getCurrentTirePressureUnit()).thenReturn(0);
        when(mUtil.getConvertedTirePressure(anyInt(), anyInt())).thenReturn(0f);
        mVehicleTirePressurePresetsPresenter.updateValuesWithUnit(0);
    }

    /**
     * @brief Method to test isWlScreen.
     */
    @Test
    public void test_isWlScreen_true() {
        when(mVehicleTirePressurePresetsModel.getScreenSize()).thenReturn(6);
        boolean result = mVehicleTirePressurePresetsPresenter.isWlScreen();
        Assert.assertEquals(true, result);
        verify(mVehicleTirePressurePresetsModel, times(1)).getScreenSize();
    }

    /**
     * @brief Method to test isWlScreen.
     */
    @Test
    public void test_isWlScreen_false() {
        when(mVehicleTirePressurePresetsModel.getScreenSize()).thenReturn(5);
        boolean result = mVehicleTirePressurePresetsPresenter.isWlScreen();
        Assert.assertEquals(false, result);
        verify(mVehicleTirePressurePresetsModel, times(1)).getScreenSize();
    }

    /**
     * @brief Method to test unBindService.
     */
    @Test
    public void test_unBindService() {
        mVehicleTirePressurePresetsPresenter.unBindService(mContext);
    }

    /**
     * @brief Method to test onExternalInputKeyObserved.
     */
    @Test
    public void test_onExternalInputKeyObserved() {
        mVehicleTirePressurePresetsPresenter.onExternalInputKeyObserved(23);
    }

    /**
     * @brief Method to test onBackKeyPress.
     */
    @Test
    public void test_onBackKeyPress() {
        mVehicleTirePressurePresetsPresenter.onBackKeyPress();
    }

    /**
     * @brief Method to test updateDualRearWheelStatus.
     */
    @Test
    public void test_updateDualRearWheelStatus() {
        mVehicleTirePressurePresetsPresenter.updateDualRearWheelStatus(23);
    }


    /**
     * @brief Method to test getConvertedPressureInUnits.
     */
    @Test
    public void test_getConvertedPressureInUnits() throws Exception {
       setPrivateMethod("getConvertedPressureInUnits", int.class)
               .invoke(mVehicleTirePressurePresetsPresenter, 12);
    }

    /**
     * @brief Method to test loadRearTireImage.
     */
    @Test
    public void test_loadRearTireImage() {
        mVehicleTirePressurePresetsPresenter.loadRearTireImage();
    }
}