/**
 * @file       TripAWidgetDetailsModelTest.java
 * @brief      This file contains test implementation of TripAWidgetDetailsModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.Context;
import android.content.Intent;
import android.os.Message;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.VehicleMainModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripAWidgetDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripWidgetPresenterNotify;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceListener;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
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

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.constructors;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for TripAWidgetDetailsModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TripAWidgetDetailsModel.class, ExtSrvManager.class, KeyPriorityPair.class,
        SystemSettingsInterfaceManager.class,TripServiceInterfaceManager.class,
        IExternalInputKeyServiceListener.Stub.class, ISystemSettingServiceListener.Stub.class,
        IVsmServiceListener.Stub.class, ITripServiceListener.Stub.class,LogUtility.class,
        VehicleMainModel.class, VehicleTripServiceInterfaceManager.class, ExtSrvManager.class,
        KeyPriorityPair.class,IExternalInputKeyServiceListener.Stub.class,
        SystemSettingsInterfaceManager.class, VsmServiceInterfaceManager.class,
        ExternalInputKeyServiceInterfaceManager.class})
public class TripAWidgetDetailsModelTest {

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
     * variable to store mock object of TripServiceInterfaceManager.
     */

    private TripServiceInterfaceManager mTripServiceInterfaceManager;



    /**
     * variable to store mock object of TripServiceInterfaceManager.
     */
    @Mock
    private ITripWidgetPresenterNotify mITripWidgetPresenterNotify;


    /**
     * variable to store mock object of ITripAWidgetDetailPresenter.
     */
    @Mock
    private ITripAWidgetDetailPresenter mITripAWidgetDetailPresenter;


    /**
     * variable to store mock object of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;


    /**
     * Variable to store the ExtSrvManager.
     */

    /**
     * variable to store mock string value.
     */
    private static final String MOCKED_STRING_VALUE = "100";

    /**
     * variable to store object of TripAWidgetDetailsModel.
     */
    @Mock
    private TripAWidgetDetailsModel mTripAWidgetDetailsModel;

    /**
     * @brief Private Method used to initialize the data members in TripAWidgetDetailsModel class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mTripAWidgetDetailsModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mTripAWidgetDetailsModel, value);

    }

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLogUtility);
        whenNew(Util.class).withNoArguments().thenReturn(mUtil);
        suppress(constructor(ITripServiceListener.Stub.class));
        PowerMockito.mockStatic(TripServiceInterfaceManager.class);
        mTripServiceInterfaceManager=mock(TripServiceInterfaceManager.class);
        Mockito.when(TripServiceInterfaceManager.getInstance())
                .thenAnswer((Answer<TripServiceInterfaceManager>) invocation
                -> mTripServiceInterfaceManager);
        suppress(constructor(IExternalInputKeyServiceListener.Stub.class));
        mTripAWidgetDetailsModel = new TripAWidgetDetailsModel(mITripAWidgetDetailPresenter);
    }

    /**
     * Method to test addPresenterListener() method.
     */
    @Test
    public void test_addPresenterListener() {
        mTripAWidgetDetailsModel.addPresenterListener(mITripWidgetPresenterNotify);
    }

    /**
     * Method to test setContext() method.
     */
    @Test
    public void test_setContext() {
        mTripAWidgetDetailsModel.setContext(mContext);
    }

    /**
     * Method to test getAvgConsumption() method.
     */
    @Test
    public void tes_getAvgConsumption() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn(MOCKED_STRING_VALUE);

        String result = mTripAWidgetDetailsModel.getAvgConsumption();
        Assert.assertEquals(MOCKED_STRING_VALUE, result);
    }

    /**
     * Method to test getAvgSpeed() method.
     */
    @Test
    public void test_getAvgSpeed() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn(MOCKED_STRING_VALUE);
        String result = mTripAWidgetDetailsModel.getAvgSpeed();
        Assert.assertEquals(MOCKED_STRING_VALUE, result);
    }

    /**
     * Method to test getTravelTime() method.
     */
    @Test
    public void test_getTravelTime_starda() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn(MOCKED_STRING_VALUE);
        when(mTripServiceInterfaceManager
                .getStatus(TripServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION)).thenReturn("102");

        String result = mTripAWidgetDetailsModel.getTravelTime();
        Assert.assertEquals(MOCKED_STRING_VALUE + ":" + MOCKED_STRING_VALUE, result);
    }

    /**
     * Method to test getTravelTime() method for reset value.
     */
    @Test
    public void test_getTravelTime_reset() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("0");
        String result = mTripAWidgetDetailsModel.getTravelTime();
        Assert.assertEquals("00:00:00", result);
    }

    /**
     * Method to test getTravelTime() method for empty value.
     */
    @Test
    public void test_getTravelTime_empty() throws Exception{


        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("--");
        String result = mTripAWidgetDetailsModel.getTravelTime();
        Assert.assertEquals("-- ", result);
    }

    /**
     * Method to test getAvgDistance() method.
     */
    @Test
    public void test_getAvgDistance() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn(MOCKED_STRING_VALUE);

        String result = mTripAWidgetDetailsModel.getAvgDistance();
        Assert.assertEquals(MOCKED_STRING_VALUE, result);
    }

    /**
     * Method to test getCurrentConsumption() method.
     */
    @Test
    public void test_getCurrentConsumption() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn(MOCKED_STRING_VALUE);

        String result = mTripAWidgetDetailsModel.getCurrentConsumption();
        Assert.assertEquals(MOCKED_STRING_VALUE, result);
    }

    /**
     * Method to test getRange() method.
     */
    @Test
    public void test_getRange() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn(MOCKED_STRING_VALUE);

        String result = mTripAWidgetDetailsModel.getRange();
        Assert.assertEquals(MOCKED_STRING_VALUE, result);
    }

    /**
     * Method to test getUnitName() method.
     */
    @Test
    public void test_getUnitName() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn(MOCKED_STRING_VALUE);
        when(mUtil.getTripUnitName(any(), anyInt())).thenReturn(MOCKED_STRING_VALUE);

        String result = mTripAWidgetDetailsModel.getUnitName(0);
        Assert.assertEquals(" ", result);
    }

    /**
     * Method to test resetTrip() method.
     */
    @Test
    public void test_resetTrip() {
        mTripAWidgetDetailsModel.resetTrip();
        //verify(mTripServiceInterfaceManager, times(1)).setStatus(anyInt(), any());
    }

    /**
     * Method to test isBaseDisplay() method.
     */
    @Test
    public void test_isBaseDisplay() {
        when(mTripServiceInterfaceManager.getStatus(anyInt()))
                .thenReturn(TripServiceInterfaceConstants.ClusterDisplayType.BASE_DISPLAY);
        when(mTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants.Kind
                .PROXI_FUEL_TYPE)).thenReturn(TripServiceInterfaceConstants
                .FuelType.DIESEL);

        boolean result = mTripAWidgetDetailsModel.isBaseDisplay();
        Assert.assertEquals(true, result);
    }

    /**
     * Method to test checkResetValue() method.
     */
    @Test
    public void test_checkResetValue_true() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("--");
        boolean result = mTripAWidgetDetailsModel.checkResetValue();
        Assert.assertEquals(false, result);
    }

    /**
     * Method to test addTripAWidgetPresenter() metod.
     */
    @Test
    public void test_addTripAWidgetPresenter() {
        mTripAWidgetDetailsModel.addTripAWidgetPresenter(mITripAWidgetDetailPresenter);
    }

    /**
     * Method to test notifyStatus() method.
     */
    @Test
    public void test_notifyStatus() {
        mTripAWidgetDetailsModel.notifyStatus(0, "value");
    }

    /**
     * Method to test removeTripListener() method.
     */
    @Test
    public void test_removeTripListener() {
        mTripAWidgetDetailsModel.removeTripListener();
        verify(mTripServiceInterfaceManager, times(1)).removeDetailsModelNotifier(mTripAWidgetDetailsModel);
    }
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mTripAWidgetDetailsModel.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

}