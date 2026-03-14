/**
 * @file       VehicleTirePressurePresetsModelTest.java
 * @brief      This file contains test implementation of VehicleTirePressurePresetsModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.controls;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.components.IVehicleControlsPropertyObserver;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceListener;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceListener;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleTirePressurePresetsModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleTirePressurePresetsModel.class,Util.class,VehicleControlsInterfaceManager.class,
        VehicleControlsPropertyPool.class, IVsmServiceListener.Stub.class, IVehicleTirePressurePresetsModel.class,
        IVehicleControlsPropertyObserver.class, SystemSettingsInterfaceManager.class, VsmServiceInterfaceManager.class,
        ExternalInputKeyServiceInterfaceManager.class, LogUtility.class
        , IVehicleControlsServiceListener.Stub.class})

public class VehicleTirePressurePresetsModelTest {


    /**
     * variable to store mock object of VehicleControlsInterfaceManager.
     */

    private VehicleControlsInterfaceManager sVehicleControlsInterfaceManager;

    /**
     * variable to store mock object of VehicleControlsPropertyPool.
     */
    @Mock
    private VehicleControlsPropertyPool mVehicleControlsPropertyPool;

    /**
     * Variable to store mock object of LogUtility.
     */
    @Mock
    private LogUtility mLoggerInstance;

    /**
     * variable to store list of Saved Placard Tire Pressures.
     */
    @Mock
    private List<PlacardTirePressure> mSavedPlacardTirePressures;

    /**
     * variable to store list of Selected Placard Tire Pressures.
     */
    @Mock
    private PlacardTirePressure mSelectedPlacardTirePressure;

    /**
     * variable to store mock object of VehicleTirePressurePresetsModel.
     */
    private VehicleTirePressurePresetsModel mVehicleTirePressurePresetsModel;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleTirePressurePresetsModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleTirePressurePresetsModel, value);
    }


    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleTirePressurePresetsModel.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(VehicleControlsInterfaceManager.class));
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        suppress(constructor(IVehicleControlsServiceListener.Stub.class));
        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        mVehicleTirePressurePresetsModel = new VehicleTirePressurePresetsModel();
    }

    /**
     * Method to test initList.
     */
    @Test
    public void test_initList() throws Exception {
        setPrivateMethod("initList");
    }


    /**
     * Method to test add presenter listener.
     */
    @Test
    public void test_addPresetsPresenter() throws Exception {
        mVehicleTirePressurePresetsModel.addPresetsPresenter(mock(IVehicleTirePressurePresetModelNotify.class),null);
    }

    /**
     * Method to test startObserving.
     */
    @Test
    public void test_startObserving() throws Exception {
        mVehicleTirePressurePresetsModel.startObserving();
    }

    /**
     * Method to test startObserving.
     */
    @Test
    public void test_stopObserving() throws Exception {
        mVehicleTirePressurePresetsModel.stopObserving();
    }

    /**
     * Method to test getSavedPlacardTirePressure.
     */
    @Test
    public void test_getSavedPlacardTirePressure() throws IllegalAccessException, NoSuchFieldException {
        List<PlacardTirePressure> placardTirePressures = Arrays.asList(new PlacardTirePressure(0, 0));
        Field fieldVehicleControlsInterfaceManager = VehicleTirePressurePresetsModel.class.getDeclaredField("sVehicleControlsInterfaceManager");
        fieldVehicleControlsInterfaceManager.setAccessible(true);
        fieldVehicleControlsInterfaceManager.set(mVehicleTirePressurePresetsModel, sVehicleControlsInterfaceManager);


        List<PlacardTirePressure> result = mVehicleTirePressurePresetsModel.getSavedPlacardTirePressure();
        Assert.assertEquals(placardTirePressures, result);
    }

    /**
     * @brief Method to test applyTirePressureValues.
     */
    @Test
    public void test_applyTirePressureValues() throws NullPointerException {
        mVehicleTirePressurePresetsModel.applyTirePressureValues(5);
    }


    /**
     * @brief Method to test applyTirePressureValues with preset zero.
     */
    @Test
    public void test_applyTirePressureValues_presetOne() {
        mVehicleTirePressurePresetsModel.applyTirePressureValues(0);
    }

    /**
     * @brief Method to test applyTirePressureValues with preset one.
     */
    @Test
    public void test_applyTirePressureValues_presetTwo() throws NullPointerException {
        mVehicleTirePressurePresetsModel.applyTirePressureValues(1);
    }

    /**
     * Method to test deleteTirePressureValues.
     */
    @Test
    public void test_deleteTirePressureValues() throws Exception {
        mVehicleTirePressurePresetsModel.deleteTirePressureValues(0);
    }

    /**
     * Method to test updateTirePressureValues.
     */
    @Test
    public void test_updateTirePressureValues() throws Exception {
        try {
            Field fieldSavedPlacardTirePressures = VehicleTirePressurePresetsModel.class.getDeclaredField("mSavedPlacardTirePressures");
            fieldSavedPlacardTirePressures.setAccessible(true);

            List<PlacardTirePressure> mSavedPlacardTirePressure = sVehicleControlsInterfaceManager.getSavedPlacardTirePressureList();
                    mVehicleTirePressurePresetsModel.updateTirePressureValues();

            Assert.assertEquals(mSavedPlacardTirePressure, mSavedPlacardTirePressures);
            verify(sVehicleControlsInterfaceManager, times(1)).getSavedPlacardTirePressureList();
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test notifyControlsPropertyChange.
     */
    @Test
    public void testLoadTirePressureValues() throws Exception {
        List<PlacardTirePressure> savedPlacardTirePressures = new ArrayList<>();
        savedPlacardTirePressures.add(mSelectedPlacardTirePressure);
        setPrivateField("mRearAxlePressureValue", 1);
        setPrivateField("mSavedPlacardTirePressures", savedPlacardTirePressures);
        mVehicleTirePressurePresetsModel.loadTirePressureValues();
    }

    /**
     * Method to test notifyControlsPropertyChange.
     */
    @Test
    public void test_notifyControlsPropertyChange() throws Exception {
        mVehicleTirePressurePresetsModel.notifyControlsPropertyChange(0, 0);
    }

    /**
     * Method to test isPresetListEmpty.
     */
    @Test
    public void test_isPresetListEmpty() throws Exception {
        when(mSelectedPlacardTirePressure.getFrontAxle()).thenReturn(0);
        when(mSelectedPlacardTirePressure.getRearAxle()).thenReturn(0);

        boolean result = mVehicleTirePressurePresetsModel.isPresetListEmpty();
        Assert.assertEquals(true, result);
    }



    /**
     * Method to test getScreenSize.
     */
    @Test
    public void test_getScreenSize() throws Exception {
        int result = mVehicleTirePressurePresetsModel.getScreenSize();
        Assert.assertEquals(0, result);
    }

    /**
     * Method to test getCurrentTirePressureUnit.
     */
    @Test
    public void test_getCurrentTirePressureUnit() throws Exception {
        int result = mVehicleTirePressurePresetsModel.getCurrentTirePressureUnit();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Method to test unBindService.
     */
    @Test
    public void test_unBindService() {
       mVehicleTirePressurePresetsModel.unBindService(mContext);
    }

    /**
     * @brief Method to test unBindService with VehicleControlsInterfaceManager null.
     */
    @Test
    public void test_unBindService_vehicleControlsInterfaceManagerNull() throws Exception {
        setPrivateField("sVehicleControlsInterfaceManager", null);
        mVehicleTirePressurePresetsModel.unBindService(mContext);
    }

    /**
     * @brief Method to test convertTirePressurePsiToUnit.
     */
    @Test
    public void test_convertTirePressurePsiToUnit() {
        mVehicleTirePressurePresetsModel.convertTirePressurePsiToUnit(12, 34);
    }

    /**
     * @brief Method to test isPresetListItemEmpty.
     */
    @Test
    public void test_isPresetListItemEmpty() {
        int index[] = {-1, 0, 1};
        for (int i = 0; i < index.length; i++) {
            mVehicleTirePressurePresetsModel.isPresetListItemEmpty(index[i]);
        }
    }

    /**
     * @brief Method to test updateSelectedPreset.
     */
    @Test
    public void test_updateSelectedPreset() throws Exception {
        mVehicleTirePressurePresetsModel.updateSelectedPreset(1);
    }

    /**
     * @brief Method to test getRearAxlePressureValueInUnit.
     */
    @Test
    public void test_getRearAxlePressureValueInUnit() {
        mVehicleTirePressurePresetsModel.getRearAxlePressureValueInUnit();
    }

    /**
     * @brief Method to test getFrontAxlePressureValueInUnit.
     */
    @Test
    public void test_getFrontAxlePressureValueInUnit() {
        mVehicleTirePressurePresetsModel.getFrontAxlePressureValueInUnit();
    }

    /**
     * @brief Method to test getFrontAxlePressureValue.
     */
    @Test
    public void test_getFrontAxlePressureValue() {
        mVehicleTirePressurePresetsModel.getFrontAxlePressureValue();
    }

    /**
     * @brief Method to test getDrwStatus.
     */
    @Test
    public void test_getDrwStatus() {
        mVehicleTirePressurePresetsModel.getDrwStatus();
    }

    /**
     * @brief Method to test loadRearTireImage.
     */
    @Test
    public void test_loadRearTireImage() {
        mVehicleTirePressurePresetsModel.loadRearTireImage();
    }

    /**
     * @brief Method to test updatePressureList.
     */
    @Test
    public void test_updatePressureList() throws Exception {
        int type[] = {1408, 1409, 1386, 1388, 1387, 3643, 400, 1385};
        for (int i = 0; i < type.length; i++) {
            setPrivateMethod("updatePressureList", int.class, int.class)
                    .invoke(mVehicleTirePressurePresetsModel,type[i], -1);
        }
    }
}