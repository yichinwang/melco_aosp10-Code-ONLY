/**
 * @file       TripAWidgetModelTest.java
 * @brief      This file contains test implementation of TripAWidgetModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.VehicleMainModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.TripAWidgetPresenter;;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceInterface;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;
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
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for TripAWidgetModel class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({TripAWidgetModel.class,  SystemSettingsInterfaceManager.class,
        TripServiceInterfaceManager.class, IExternalInputKeyServiceListener.Stub.class, 
        ISystemSettingServiceListener.Stub.class, IVsmServiceListener.Stub.class, 
        ITripServiceListener.Stub.class, LogUtility.class, VehicleMainModel.class, 
        VehicleTripServiceInterfaceManager.class, ExtSrvManager.class, 
        KeyPriorityPair.class,IExternalInputKeyServiceListener.Stub.class, 
        SystemSettingsInterfaceManager.class, VehicleServiceInterfaceManager.class, 
        ExternalInputKeyServiceInterfaceManager.class})
public class TripAWidgetModelTest {


    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();
    /**
     * variable to store mock object of TripServiceInterfaceManager.
     */

    private TripServiceInterfaceManager mTripServiceInterfaceManager;

    /**
     * variable to store mock object of Util.
     */
    @Mock
    private Util mUtil;

    @Mock
    LogUtility mLogUtility;
    /**
     * variable to store mock object of VehicleServiceInterfaceManager.
     */

    private VehicleServiceInterfaceManager mVehicleServiceInterfaceManager;

    /**
     * variable to store mock object of ITripAWidgetPresenter.
     */
    @Mock
    private TripAWidgetPresenter mTripAWidgetPresenter;

    /**
     * variable to store mock object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * variable to store mock object of TripAWidgetModel.
     */
    private TripAWidgetModel mTripAWidgetModel;

    /**
     * variable to store mock object of ITripServiceInterface.
     */

    private  ITripServiceInterface mTripServiceInterface;

    /**
     * @brief Private Method used to initialize the data members in TripBWidgetModel class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mTripAWidgetModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mTripAWidgetModel, value);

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
        mTripServiceInterfaceManager = mock(TripServiceInterfaceManager.class);
        PowerMockito.mockStatic(VehicleServiceInterfaceManager.class);
        mVehicleServiceInterfaceManager = mock(VehicleServiceInterfaceManager.class);
        PowerMockito.when(VehicleServiceInterfaceManager.getInstance())
                .thenAnswer((Answer<VehicleServiceInterfaceManager>) invocation
                        -> mVehicleServiceInterfaceManager);
        PowerMockito.when(TripServiceInterfaceManager.getInstance())
                .thenAnswer((Answer<TripServiceInterfaceManager>) invocation
                        -> mTripServiceInterfaceManager);
        suppress(constructor(IExternalInputKeyServiceListener.Stub.class));
        mTripAWidgetModel = new TripAWidgetModel();
        mTripAWidgetModel.addTripAWidgetPresenter(mTripAWidgetPresenter);
    }

    /**
     * @brief Method to test initializeService() method.
     */
    @Test
    public void test_initializeService() {
        mTripAWidgetModel.initializeService(mContext);
        mVehicleServiceInterfaceManager.bindService(mContext);
        mVehicleServiceInterfaceManager.addModelNotifier(any());
        mTripServiceInterfaceManager.addModelNotifier(any());
    }

    /**
     * @brief Method to test onTripServiceConnectedStatus() method.
     */
    @Test
    public void test_onTripServiceConnectedStatus_true() throws Exception {
        setPrivateField("mContext", mContext);
        mTripAWidgetModel.onTripServiceConnectedStatus(true);
        mTripAWidgetPresenter.addTrip();
    }

    /**
     * @brief Method to test onTripServiceConnectedStatus() method.
     */
    @Test
    public void test_onTripServiceConnectedStatus_false() throws Exception{
        mTripAWidgetModel.onTripServiceConnectedStatus(false);
        verify(mTripAWidgetPresenter, times(0)).addTrip();
    }

    /**
     * @brief Method to test onVehicleServiceConnectedStatus() method.
     */
    @Test
    public void test_onVehicleServiceConnectedStatus_true() throws Exception {
        setPrivateField("mContext", mContext);
        mTripAWidgetModel.onVehicleServiceConnectedStatus(true);
        mTripServiceInterfaceManager.bindService(any());
    }

    /**
     * @brief Method to test onVehicleServiceConnectedStatus() method.
     */
    @Test
    public void test_onVehicleServiceConnectedStatus_false() throws Exception{
        mTripAWidgetModel.onVehicleServiceConnectedStatus(false);
        verify(mTripServiceInterfaceManager, times(0)).bindService(any());
    }

    /**
     * @brief Method to test addTripAWidgetPresenter() method.
     */
    @Test
    public void test_addTripAWidgetPresenter() {
        try {
            mTripAWidgetModel.addTripAWidgetPresenter(mTripAWidgetPresenter);
            Field mTripAWidgetModelField = TripAWidgetModel.class
                    .getDeclaredField("mTripAWidgetPresenter");
            mTripAWidgetModelField.setAccessible(true);
            TripAWidgetPresenter mTripAWidgetPresenterNotify = (TripAWidgetPresenter)
                    mTripAWidgetModelField.get(mTripAWidgetModel);
            Assert.assertEquals(mTripAWidgetPresenter, mTripAWidgetPresenterNotify);
        } catch (NoSuchFieldException exception) {
            exceptionLog("field not found", exception);
        } catch (IllegalAccessException exception) {
            exceptionLog("access exception", exception);
        }
    }

    /**
     * @brief Method to test unInitializeService() method.
     */
    @Test
    public void test_unInitializeService() throws Exception{
        mTripAWidgetModel.unInitializeService(mContext);
    }

}