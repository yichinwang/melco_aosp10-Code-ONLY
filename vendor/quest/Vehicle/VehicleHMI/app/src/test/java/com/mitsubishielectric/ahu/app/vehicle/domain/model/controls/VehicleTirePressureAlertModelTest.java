/**
 * @file       VehicleTirePressureAlertModelTest.java
 * @brief      This file contains test implementation of VehicleTirePressureAlertModelTest class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.controls;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleControlsProperty;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VehicleSettingsDetailModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls.IVehicleTirePressureAlertPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls.VehicleTirePressureFillAlertPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.controls.tirepressure.TirePressureFillAlertFragment;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceListener;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.PlacardTirePressure;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.STFA_TIRE_PRESSURE_INCREMENT;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleTripDetailContainerMPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleTirePressureAlertModel.class, VehicleControlsInterfaceManager.class,
        VehicleControlsPropertyPool.class, VehicleSettingsDetailModel.class,
        SystemSettingsInterfaceManager.class, VsmServiceInterfaceManager.class,
        ExternalInputKeyServiceInterfaceManager.class, IVehicleControlsServiceListener.Stub.class,
        LogUtility.class})

public class VehicleTirePressureAlertModelTest {

    /**
     * variable to store mock object of Util.
     */
    @Mock
    private Util sUtil;

    /**
     * variable to store mock object of VehicleControlsInterfaceManager.
     */
    private VehicleControlsInterfaceManager mVehicleControlsInterfaceManager;

    /**
     * variable to store mock object of VehicleControlsPropertyPool.
     */
    @Mock
    private VehicleControlsPropertyPool mVehicleControlsPropertyPool;

    /**
     * variable to store mock object of VehicleControlsProperty denoting FrontAxleTirePressure.
     */
    @Mock
    private VehicleControlsProperty mFrontAxleTirePressure;

    /**
     * variable to store mock object of VehicleControlsProperty denoting RearAxleTirePressure.
     */
    @Mock
    private VehicleControlsProperty mRearAxleTirePressure;

    /**
     * variable to store mock object of VehicleControlsProperty denoting FrontAxleTirePressurePreset.
     */
    @Mock
    private VehicleControlsProperty mFrontAxleTirePressurePreset1;

    /**
     * variable to store mock object of VehicleControlsProperty denoting RearAxleTirePressurePreset.
     */
    @Mock
    private VehicleControlsProperty mRearAxleTirePressurePreset1;

    /**
     * variable to store mock object of VehicleControlsProperty denoting FrontAxleTirePressurePreset.
     */
    @Mock
    private VehicleControlsProperty mFrontAxleTirePressurePreset2;

    /**
     * variable to store mock object of VehicleControlsProperty denoting RearAxleTirePressurePreset.
     */
    @Mock
    private VehicleControlsProperty mRearAxleTirePressurePreset2;

    /**
     * variable to store mock object of VehicleControlsProperty denoting UnitsPressure.
     */
    @Mock
    private VehicleControlsProperty mUnitsPressure;

    /**
     * variable to store mock object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * variable to store mock object of PlacardTirePressure.
     */
    @Mock
    private PlacardTirePressure mPlacardTirePressure;

    /**
     * variable to store list of saved Placard Tire Pressures.
     */
    private List<PlacardTirePressure> mSavedPlacardTirePressures = new ArrayList<>();

    /**
     * variable to store mock object of IVehicleTirePressureAlertPresenter.
     */
    @Mock
    private IVehicleTirePressureAlertPresenter mPresetsPressurePresenter;

    /**
     * variable to store mock object of VehicleTirePressureAlertModel.
     */
    private VehicleTirePressureAlertModel mVehicleTirePressureAlertModel;

    /**
     * variable to store  object of VehicleControlsInterfaceManager.
     */
    VehicleControlsInterfaceManager sVehicleControlsInterfaceManager;

    /**
     * Instance to store mock object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in VehicleTirePressureAlertModel class
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleTirePressureAlertModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleTirePressureAlertModel, value);
    }

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        suppress(constructor(IVehicleControlsServiceListener.Stub.class));
        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        PowerMockito.mockStatic(VehicleControlsPropertyPool.class);

        sVehicleControlsInterfaceManager = PowerMockito.mock(VehicleControlsInterfaceManager.class);

        whenNew(Util.class).withNoArguments().thenReturn(sUtil);
        mVehicleTirePressureAlertModel = new VehicleTirePressureAlertModel();

        VehicleControlsProperty vehicleControlsProperty=mock(VehicleControlsProperty.class);

        setPrivateField("mFrontAxleTirePressure",vehicleControlsProperty);

        setPrivateField("mRearAxleTirePressure",vehicleControlsProperty);

        setPrivateField("mFrontAxleTirePressurePreset1",vehicleControlsProperty);

        setPrivateField("mRearAxleTirePressurePreset1",vehicleControlsProperty);

        setPrivateField("mFrontAxleTirePressurePreset2",vehicleControlsProperty);

        setPrivateField("mRearAxleTirePressurePreset2",vehicleControlsProperty);

        setPrivateField("mUnitsPressure",mUnitsPressure);
        setPrivateField("mVehicleControlsInterfaceManager",sVehicleControlsInterfaceManager);
        mSavedPlacardTirePressures.add(new PlacardTirePressure(9,
                2));
        mSavedPlacardTirePressures.add(new PlacardTirePressure(8,2));
        setPrivateField("mSavedPlacardTirePressures", mSavedPlacardTirePressures);
    }

    /**
     * Method to test initializeService.
     */
    @Test
    public void test_initializeService() throws Exception {
        sVehicleControlsInterfaceManager.bindService(mContext, 1);
        mVehicleTirePressureAlertModel.initializeService(mContext);
    }

    /**
     * Method to test addTireAlertPresenter.
     */
    @Test
    public void test_addTireAlertPresenter() throws Exception {
        mVehicleTirePressureAlertModel.addTireAlertPresenter(new VehicleTirePressureFillAlertPresenter(new TirePressureFillAlertFragment()), new VehicleTirePressureFillAlertPresenter(new TirePressureFillAlertFragment()));
    }

    /**
     * Method to test startObserving.
     */
    @Test
    public void test_startObserving() throws Exception {
        setPrivateField("mControlsView", mUnitsPressure);
        mVehicleTirePressureAlertModel.startObserving();
    }


    /**
     * Method to test updatePropertyValues.
     */
    @Test
    public void test_updatePropertyValues() throws Exception {
        Method method = mVehicleTirePressureAlertModel.getClass().getDeclaredMethod(
                "updatePropertyValues", int.class, int.class);
        method.setAccessible(true);
        int propertyType[] = {1408, 1409, 1385, 1386, 1387, 1388, 3643, 245};
        for (int i = 0; i < propertyType.length; i++) {
            method.invoke(mVehicleTirePressureAlertModel, propertyType[i], 0);
        }
    }

    /**
     * Method to test stopObserving.
     */
    @Test
    public void test_stopObserving() throws Exception {
        setPrivateField("mControlsView", mUnitsPressure);
        mVehicleTirePressureAlertModel.stopObserving();
    }

    /**
     * Method to test setTirePressureValues.
     */
    @Test
    public void test_setTirePressureValues() throws Exception {
        boolean result = mVehicleTirePressureAlertModel.setTirePressureValues();
        Assert.assertEquals(true, result);
    }

    /**
     * Method to test getSavedPlacardTirePressure.
     */
    @Test
    public void test_getSavedPlacardTirePressure() throws Exception {
        List<PlacardTirePressure> placardTirePressures = Arrays.asList(new PlacardTirePressure(0, 0));


        List<PlacardTirePressure> result = mVehicleTirePressureAlertModel.getSavedPlacardTirePressure();

    }

    /**
     * Method to test updateTirePressureValues.
     */
    @Test
    public void test_updateTirePressureValues() throws Exception {

        mVehicleTirePressureAlertModel.updateTirePressureValues();
    }

    /**
     * Method to test loadTirePressureValues.
     */
    @Test
    public void test_loadTirePressureValues() throws Exception {


        mVehicleTirePressureAlertModel.loadTirePressureValues();
    }

    /**
     * Method to test incrementRearPressure.
     */
    @Test
    public void test_incrementRearPressure_true() throws Exception {
        try {
            int mRearAxlePressureValue = 5;
            Field fieldRearAxlePressure = VehicleTirePressureAlertModel.class.getDeclaredField("mRearAxlePressureValue");
            fieldRearAxlePressure.setAccessible(true);
            fieldRearAxlePressure.set(mVehicleTirePressureAlertModel, 5);
            String s=mVehicleTirePressureAlertModel.incrementRearPressure();
            mVehicleTirePressureAlertModel.setPlacardTirePressure();

            String string = mVehicleTirePressureAlertModel.incrementRearPressure();
            int result = Integer.parseInt(string==null?"0":string);
            mRearAxlePressureValue = Math.round(mRearAxlePressureValue + STFA_TIRE_PRESSURE_INCREMENT);
            Assert.assertEquals(mVehicleTirePressureAlertModel.getPressureValueInUnit(mRearAxlePressureValue), result, 0);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test incrementRearPressure.
     */
    @Test
    public void test_incrementRearPressure_false() throws Exception {
        try {
            int mRearAxlePressureValue = 15;

            Field fieldRearAxlePressure = VehicleTirePressureAlertModel.class.getDeclaredField("mRearAxlePressureValue");
            fieldRearAxlePressure.setAccessible(true);
            fieldRearAxlePressure.set(mVehicleTirePressureAlertModel, 15);

//            float result = mVehicleTirePressureAlertModel.incrementRearPressure();

//            Assert.assertEquals(mVehicleTirePressureAlertModel.getPressureValueInUnit(mRearAxlePressureValue), result, 0);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test decrementRearPressure.
     */
    @Test
    public void test_decrementRearPressure_true() {
        mVehicleTirePressureAlertModel.decrementRearPressure();
    }

    /**
     * Method to test decrementRearPressure.
     */
    @Test
    public void test_decrementRearPressure_false()  {
        try {
            int mRearAxlePressureValue = 2;

            Field fieldRearAxlePressureMin = VehicleTirePressureAlertModel.class.getDeclaredField("mRearAxlePressureMinValue");
            fieldRearAxlePressureMin.setAccessible(true);
            fieldRearAxlePressureMin.set(mVehicleTirePressureAlertModel, 3);

            Field fieldRearAxlePressure = VehicleTirePressureAlertModel.class.getDeclaredField("mRearAxlePressureValue");
            fieldRearAxlePressure.setAccessible(true);
            fieldRearAxlePressure.set(mVehicleTirePressureAlertModel, 2);

            String result = mVehicleTirePressureAlertModel.decrementRearPressure();

            Assert.assertEquals(mVehicleTirePressureAlertModel.getPressureValueInUnit(mRearAxlePressureValue),
                    Integer.parseInt(result), 0);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test incrementFrontPressure.
     */
    @Test
    public void test_incrementFrontPressure_true() throws Exception {
        try {
            String mFrontAxlePressureValue = "5";

            Field fieldFrontAxlePressure = VehicleTirePressureAlertModel.class.getDeclaredField("mFrontAxlePressureValue");
            fieldFrontAxlePressure.setAccessible(true);
            fieldFrontAxlePressure.set(mVehicleTirePressureAlertModel, 5);

            String result = mVehicleTirePressureAlertModel.incrementFrontPressure();

            mFrontAxlePressureValue = mFrontAxlePressureValue + STFA_TIRE_PRESSURE_INCREMENT;

            Assert.assertEquals(mVehicleTirePressureAlertModel.getPressureValueInUnit(Integer
                    .parseInt(mFrontAxlePressureValue)), Integer.parseInt(result), 0);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test incrementFrontPressure.
     */
    @Test
    public void test_incrementFrontPressure_false() throws Exception {
        try {
            Field fieldFrontAxlePressureValue = VehicleTirePressureAlertModel.class.getDeclaredField("mFrontAxlePressureValue");
            fieldFrontAxlePressureValue.setAccessible(true);
            fieldFrontAxlePressureValue.set(mVehicleTirePressureAlertModel, 15);
            mVehicleTirePressureAlertModel.incrementFrontPressure();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test decrementFrontPressure.
     */
    @Test
    public void test_decrementFrontPressure_true() {
        mVehicleTirePressureAlertModel.decrementFrontPressure();
    }

    /**
     * Method to test decrementFrontPressure.
     */
    @Test
    public void test_decrementFrontPressure_false()  {
        try {
            int mFrontAxlePressureValue = 2;

            Field fieldFrontAxlePressureMin = VehicleTirePressureAlertModel.class.getDeclaredField("mFrontAxlePressureMinValue");
            fieldFrontAxlePressureMin.setAccessible(true);
            fieldFrontAxlePressureMin.set(mVehicleTirePressureAlertModel, 3);

            Field fieldFrontAxlePressureValue = VehicleTirePressureAlertModel.class.getDeclaredField("mFrontAxlePressureValue");
            fieldFrontAxlePressureValue.setAccessible(true);
            fieldFrontAxlePressureValue.set(mVehicleTirePressureAlertModel, 2);

//            float result = mVehicleTirePressureAlertModel.decrementFrontPressure();

//            Assert.assertEquals(mVehicleTirePressureAlertModel.getPressureValueInUnit(mFrontAxlePressureValue), result, 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test getFrontAxlePressureValue.
     */
    @Test
    public void test_getFrontAxlePressureValue() throws Exception {


        int result = mVehicleTirePressureAlertModel.getFrontAxlePressureValue();
//        Assert.assertEquals(0, result);
    }

    /**
     * Method to test getRearAxlePressureValue.
     */
    @Test
    public void test_getRearAxlePressureValue() throws Exception {


        int result = mVehicleTirePressureAlertModel.getRearAxlePressureValue();
//        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getFrontAxlePressureValueInUnit.
     */
    @Test
    public void test_getFrontAxlePressureValueInUnit() throws Exception {
        mVehicleTirePressureAlertModel.getFrontAxlePressureValueInUnit();

    }

    /**
     * @brief Method to test getRearAxlePressureValueInUnit.
     */
    @Test
    public void test_getRearAxlePressureValueInUnit() throws Exception {
        mVehicleTirePressureAlertModel.getRearAxlePressureValueInUnit();
    }

    /**
     * Method to test getPressureValueInUnit.
     */
    @Test
    public void test_getPressureValueInUnit() throws Exception {
        mVehicleTirePressureAlertModel.getPressureValueInUnit(15);
    }

    /**
     * Method to test getScreenSize.
     */
    @Test
    public void test_getScreenSize() throws Exception {
        int result = mVehicleTirePressureAlertModel.getScreenSize();
        Assert.assertEquals(0, result);
    }

    /**
     * Method to test notifyControlsPropertyChange.
     */
    @Test
    public void test_notifyControlsPropertyChange() throws Exception {
        mVehicleTirePressureAlertModel.addTireAlertPresenter(new VehicleTirePressureFillAlertPresenter(new TirePressureFillAlertFragment()),
                new VehicleTirePressureFillAlertPresenter(new TirePressureFillAlertFragment()));
        mVehicleTirePressureAlertModel.notifyControlsPropertyChange(0, 0);
    }

    /**
     * @brief Method to test unBindService.
     */
    @Test
    public void test_unBindService() throws Exception {
        mVehicleTirePressureAlertModel.unBindService(null);
    }

    /**
     * @brief Method to test setButtonVisibility.
     */
    @Test
    public void test_setButtonVisibility() {
        mVehicleTirePressureAlertModel.setButtonVisibility();
    }

    /**
     * @brief Method to test setRearAxlePressureFloat.
     */
    @Test
    public void test_setRearAxlePressureFloat() {
        mVehicleTirePressureAlertModel.setRearAxlePressureFloat(1.02f);
    }

    /**
     * @brief Method to test setFrontAxlePressureFloat.
     */
    @Test
    public void test_setFrontAxlePressureFloat() {
        mVehicleTirePressureAlertModel.setFrontAxlePressureFloat(1.02f);
    }

    /**
     * @brief Method to test getRearAxleMinusVisibility.
     */
    @Test
    public void test_getRearAxleMinusVisibility()  {
        mVehicleTirePressureAlertModel.getRearAxleMinusVisibility();
    }

    /**
     * @brief Method to test getFrontAxleMinusVisibility.
     */
    @Test
    public void test_getFrontAxleMinusVisibility() {
        mVehicleTirePressureAlertModel.getFrontAxleMinusVisibility();
    }

    /**
     * @brief Method to test getRearAxlePlusVisibility.
     */
    @Test
    public void test_getRearAxlePlusVisibility() {
        mVehicleTirePressureAlertModel.getRearAxlePlusVisibility();
    }

    /**
     * @brief Method to test getFrontAxlePlusVisibility.
     */
    @Test
    public void test_getFrontAxlePlusVisibility() {
        mVehicleTirePressureAlertModel.getFrontAxlePlusVisibility();
    }


    /**
     * @brief Method to test autoDecrementFrontPressure.
     */
    @Test
    public void test_autoDecrementFrontPressure() {
        mVehicleTirePressureAlertModel.autoDecrementFrontPressure();
    }

    /**
     * @brief Method to test autoIncrementFrontPressure.
     */
    @Test
    public void test_autoIncrementFrontPressure() {
        mVehicleTirePressureAlertModel.autoIncrementFrontPressure();
    }

    /**
     * @brief Method to test autoIncrementFrontPressure with mPlacardTirePressure not null.
     */
    @Test
    public void test_autoIncrementFrontPressure_mPlacardTirePressureNotNull() throws Exception {
        setPrivateField("mPlacardTirePressure", mPlacardTirePressure);
        mVehicleTirePressureAlertModel.autoIncrementFrontPressure();
    }


    /**
     * @brief Method to test autoDecrementRearPressure.
     */
    @Test
    public void test_autoDecrementRearPressure() {
        mVehicleTirePressureAlertModel.autoDecrementRearPressure();
    }

    /**
     * @brief Method to test autoIncrementRearPressure.
     */
    @Test
    public void test_autoIncrementRearPressure() {
        mVehicleTirePressureAlertModel.autoIncrementRearPressure();
    }


    /**
     * @brief Method to test autoIncrementRearPressure with mPlacardTirePressure null.
     */
    @Test
    public void test_autoIncrementRearPressure_mPlacardTirePressureNotNull() throws Exception {
        setPrivateField("mPlacardTirePressure", mPlacardTirePressure);
        mVehicleTirePressureAlertModel.autoIncrementRearPressure();
    }

    /**
     * @brief Method to test setPressureUnit.
     */
    @Test
    public void test_setPressureUnit() {
        mVehicleTirePressureAlertModel.setPressureUnit(11);
    }

    /**
     * @brief Method to test setPlacardTirePressure.
     */
    @Test
    public void test_setPlacardTirePressure() {
        mVehicleTirePressureAlertModel.setPlacardTirePressure();
    }

    /**
     * @brief Method to test getPressureValueInUnit.
     */
    @Test
    public void test_getPressureValueInUnit_withPressureUnit() {
        mVehicleTirePressureAlertModel.getPressureValueInUnit(15, 1);
    }

    /**
     * @brief Method to test getDrwStatus.
     */
    @Test
    public void test_getDrwStatus() {
        mVehicleTirePressureAlertModel.getDrwStatus();
    }

    /**
     * @brief Method to test onControlServiceConnected.
     */
    @Test
    public void test_onControlServiceConnected() {
        mVehicleTirePressureAlertModel.onControlServiceConnected();
    }

    /**
     * @brief Method to test onControlServiceConnected mVehicleTirePressureAlertPresenter not null.
     */
    @Test
    public void test_onControlServiceConnected_mVehicleTirePressureAlertPresenterNotNull()
            throws Exception {
        setPrivateField("mVehicleTirePressureAlertPresenter", mPresetsPressurePresenter);
        mVehicleTirePressureAlertModel.onControlServiceConnected();
    }

    /**
     * @brief Method to test loadRearTireImageForWl.
     */
    @Test
    public void test_loadRearTireImageForWl() {
        mVehicleTirePressureAlertModel.loadRearTireImageForWl();
    }

    @Test
    public void test_getPressureInKpa() {
        mVehicleTirePressureAlertModel.getPressureInKpa(1.2, 2);
    }



}