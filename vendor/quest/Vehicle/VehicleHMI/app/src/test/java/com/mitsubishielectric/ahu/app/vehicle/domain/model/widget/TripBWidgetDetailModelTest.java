/**
 * @file       TripBWidgetDetailModelTest.java
 * @brief      This file contains test implementation of TripBWidgetDetailModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.VehicleMainModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripBWidgetDetailsPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripBWidgetPresenterNotify;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceInterface;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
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
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for TripBWidgetDetailModelTest class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TripBWidgetDetailModel.class, ExtSrvManager.class, SystemSettingsInterfaceManager.class,
        TripServiceInterfaceManager.class, IExternalInputKeyServiceListener.Stub.class,
        ISystemSettingServiceListener.Stub.class, IVsmServiceListener.Stub.class,
        ITripServiceListener.Stub.class, LogUtility.class, VehicleMainModel.class,
        VehicleTripServiceInterfaceManager.class, ExtSrvManager.class, KeyPriorityPair.class,
        IExternalInputKeyServiceListener.Stub.class, SystemSettingsInterfaceManager.class,
        VsmServiceInterfaceManager.class, ExternalInputKeyServiceInterfaceManager.class})

public class TripBWidgetDetailModelTest {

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

    @Mock
    LogUtility mLogUtility;

    /**
     * variable to store mock object of ITripBWidgetDetailsPresenter.
     */
    @Mock
    private ITripBWidgetDetailsPresenter mITripBWidgetDetailsPresenter;

    /**
     * variable to store mock object of TripServiceInterfaceManager.
     */

    private TripServiceInterfaceManager mTripServiceInterfaceManager;

    /**
     * variable to store mock object of TripBWidgetDetailModel.
     */

    private TripBWidgetDetailModel mTripBWidgetDetailModel;

    /**
     * variable to store mock object of ITripServiceInterface.
     */
    @Mock
    private ITripServiceInterface mITripServiceInterface;


    /**
     * variable to store mock string value.
     */
    private static final String MOCKED_STRING_VALUE = "100";

    /**
     * @brief Private Method used to initialize the data members in TripAWidgetDetailsModel class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mTripBWidgetDetailModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mTripBWidgetDetailModel, value);

    }

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLogUtility);
        whenNew(Util.class).withNoArguments().thenReturn(mUtil);
        suppress(constructor(ITripServiceListener.Stub.class));
        PowerMockito.mockStatic(TripServiceInterfaceManager.class);
        mTripServiceInterfaceManager=mock(TripServiceInterfaceManager.class);
        PowerMockito.when(TripServiceInterfaceManager.getInstance())
                .thenAnswer((Answer<TripServiceInterfaceManager>) invocation
                        -> mTripServiceInterfaceManager);
        mTripBWidgetDetailModel = new TripBWidgetDetailModel(mITripBWidgetDetailsPresenter);
        setPrivateField("mTripServiceInterfaceManager",mTripServiceInterfaceManager);

    }

    /**
     * Method to test setContext() method.
     */
    @Test
    public void test_setContext() {
        mTripBWidgetDetailModel.setContext(mContext);
    }

    /**
     * Method to test getAvgConsumption() method.
     */
    @Test
    public void test_getAvgConsumption() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn(MOCKED_STRING_VALUE);
        String result = mTripBWidgetDetailModel.getAvgConsumption();
        Assert.assertEquals(MOCKED_STRING_VALUE, result);
    }

    /**
     * Method to test getAvgSpeed() method.
     */
    @Test
    public void test_getAvgSpeed() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn(MOCKED_STRING_VALUE);

        String result = mTripBWidgetDetailModel.getAvgSpeed();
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

        String result = mTripBWidgetDetailModel.getTravelTime();
        Assert.assertEquals(MOCKED_STRING_VALUE + ":" + MOCKED_STRING_VALUE, result);
    }

    /**
     * Method to test getTravelTime() method for reset value.
     */
    @Test
    public void test_getTravelTime_reset() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("0");

        String result = mTripBWidgetDetailModel.getTravelTime();
        Assert.assertEquals("00:00:00", result);
    }

    /**
     * Method to test getTravelTime() method for empty value.
     */
    @Test
    public void test_getTravelTime_empty() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("--");

        String result = mTripBWidgetDetailModel.getTravelTime();
        Assert.assertEquals("-- ", result);
    }

    /**
     * Method to test getAvgDistance() method.
     */
    @Test
    public void test_getAvgDistance() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn(MOCKED_STRING_VALUE);

        String result = mTripBWidgetDetailModel.getAvgDistance();
        Assert.assertEquals(MOCKED_STRING_VALUE, result);
    }

    /**
     * Method to test getUnitName() method.
     */
    @Test
    public void test_getUnitName() {
        when(mUtil.getTripUnitName(any(), anyInt())).thenReturn(MOCKED_STRING_VALUE);
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn(MOCKED_STRING_VALUE);

        String result = mTripBWidgetDetailModel.getUnitName(0);
        Assert.assertEquals(" ", result);
    }

    /**
     * Method to test resetTrip() method.
     */
    @Test
    public void test_resetTrip() {
        mTripBWidgetDetailModel.resetTrip();
        //verify(mTripServiceInterfaceManager, times(1)).setStatus(anyInt(), any());
    }

    /**
     * Method to test checkResetValue() method.
     */
    @Test
    public void test_checkResetValue_false() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("--");

        boolean result = mTripBWidgetDetailModel.checkResetValue();
        Assert.assertEquals(false, result);
    }

    /**
     * Method to test checkResetValue() method.
     */
    @Test
    public void test_checkResetValue_true() {
        when(mTripServiceInterfaceManager.getStatus(anyInt())).thenReturn(MOCKED_STRING_VALUE);
        boolean result = mTripBWidgetDetailModel.checkResetValue();
        Assert.assertEquals(false, result);
    }

    /**
     * Method to test addTripBWidgetPresenter() method.
     */
    @Test
    public void test_addTripBWidgetPresenter() {
        try {
            mTripBWidgetDetailModel.addTripBWidgetPresenter(mITripBWidgetDetailsPresenter);

            Field mTripBWidgetDetailModelField = TripBWidgetDetailModel.class
                    .getDeclaredField("mITripBWidgetDetailsPresenter");
            mTripBWidgetDetailModelField.setAccessible(true);

            ITripBWidgetDetailsPresenter mIVehicleSettingsModelNotify = (ITripBWidgetDetailsPresenter)
                    mTripBWidgetDetailModelField.get(mTripBWidgetDetailModel);

            Assert.assertEquals(mITripBWidgetDetailsPresenter, mIVehicleSettingsModelNotify);
        } catch (NoSuchFieldException exception) {
            exceptionLog("field not found", exception);
        } catch (IllegalAccessException exception){
            exceptionLog("access exception", exception);
        }
    }

    /**
     * Method to test notifyStatus() method.
     */
    @Test
    public void test_notifyStatus() {
        mTripBWidgetDetailModel.notifyStatus(0, "value");
    }

    /**
     * Method to test removeTripListener() method.
     */
    @Test
    public void test_removeTripListener() {
        mTripBWidgetDetailModel.removeTripListener();
        mTripServiceInterfaceManager.removeDetailsModelNotifier(mTripBWidgetDetailModel);
    }

    /**
     * Method to test addPresenterListener() method.
     */
    @Test
    public void test_addPresenterListener() {
        ITripBWidgetPresenterNotify iTripBWidgetPresenterNotify
                = Mockito.mock(ITripBWidgetPresenterNotify.class);
        mTripBWidgetDetailModel.addPresenterListener(iTripBWidgetPresenterNotify);
    }

}