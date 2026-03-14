/**
 * @file       TripBWidgetModelTest.java
 * @brief      This file contains test implementation of TripBWidgetModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.TripBWidgetFragment;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.VehicleMainModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.ITripBWidgetPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.TripBWidgetPresenter;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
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
import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for TripBWidgetModel class.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({TripAWidgetModel.class,  SystemSettingsInterfaceManager.class,TripServiceInterfaceManager.class,
        IExternalInputKeyServiceListener.Stub.class, ISystemSettingServiceListener.Stub.class,
        IVsmServiceListener.Stub.class, ITripServiceListener.Stub.class, LogUtility.class,
        VehicleMainModel.class, VehicleTripServiceInterfaceManager.class, ExtSrvManager.class,
        KeyPriorityPair.class,IExternalInputKeyServiceListener.Stub.class,
        SystemSettingsInterfaceManager.class, VehicleServiceInterfaceManager.class,
        ExternalInputKeyServiceInterfaceManager.class})
public class TripBWidgetModelTest {

    /**
     * variable to store mock object of TripServiceInterfaceManager.
     */

    private TripServiceInterfaceManager mTripServiceInterfaceManager;

    /**
     * variable to store mock object of VehicleServiceInterfaceManager.
     */

    private VehicleServiceInterfaceManager mVehicleServiceInterfaceManager;

    /**
     * variable to store mock object of ITripBWidgetPresenter.
     */
    @Mock
    private ITripBWidgetPresenter mITripBWidgetPresenter;
    /**
     * variable to store mock object of TripBWidgetPresenter.
     */
    @Mock
    private TripBWidgetPresenter mTripBWidgetPresenter;

    /**
     * variable to store mock object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * variable to store mock object of Util.
     */
    @Mock
    private Util mUtil;

    /**
     * variable to store mock object of LogUtility.
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * variable to store mock object of TripBWidgetModel.
     */

    private TripBWidgetModel mTripBWidgetModel;


    /**
     * @brief Private Method used to initialize the data members in TripBWidgetModel class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mTripBWidgetModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mTripBWidgetModel, value);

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
        PowerMockito.mockStatic(VehicleServiceInterfaceManager.class);
        mVehicleServiceInterfaceManager=mock(VehicleServiceInterfaceManager.class);
        PowerMockito.when(VehicleServiceInterfaceManager.getInstance())
                .thenAnswer((Answer<VehicleServiceInterfaceManager>) invocation
                        -> mVehicleServiceInterfaceManager);

        PowerMockito.when(TripServiceInterfaceManager.getInstance())
                .thenAnswer((Answer<TripServiceInterfaceManager>) invocation
                        -> mTripServiceInterfaceManager);
        suppress(constructor(IExternalInputKeyServiceListener.Stub.class));
        mTripBWidgetModel = new TripBWidgetModel();
        //setPrivateField("mTripBWidgetPresenter", mTripBWidgetPresenter);
        mTripBWidgetModel.addTripBWidgetPresenter(mTripBWidgetPresenter);

    }

    /**
     * Method to test initializeService() method.
     */
    @Test
    public void test_initializeService() {
        mTripBWidgetModel.initializeService(mContext);
        mVehicleServiceInterfaceManager.addModelNotifier(any());
        mVehicleServiceInterfaceManager.addModelNotifier(any());
        mVehicleServiceInterfaceManager.bindService(mContext);
      /*  verify(mVehicleServiceInterfaceManager, times(1)).addModelNotifier(any());
        verify(mTripServiceInterfaceManager, times(1)).addModelNotifier(any());
        verify(mVehicleServiceInterfaceManager, times(1)).bindService(mContext);*/
    }

    /**
     * Method to test onTripServiceConnectedStatus() method.
     */
    @Test
    public void test_onTripServiceConnectedStatus_true() throws Exception {
        setPrivateField("mContext", mContext);
        mTripBWidgetModel.onTripServiceConnectedStatus(true);
        mTripBWidgetPresenter.addTrip();
        //mTripBWidgetModel.onTripServiceConnectedStatus(true);
        //verify(mTripBWidgetPresenter, times(1)).addTrip();
    }

    /**
     * Method to test onTripServiceConnectedStatus() method.
     */
    @Test
    public void test_onTripServiceConnectedStatus_false() throws Exception{
        mTripBWidgetModel.onTripServiceConnectedStatus(false);
        verify(mTripBWidgetPresenter, times(0)).addTrip();
    }

    /**
     * Method to test onVehicleServiceConnectedStatus() method.
     */
    @Test
    public void test_onVehicleServiceConnectedStatus_true() throws Exception {
        setPrivateField("mContext", mContext);
        mTripBWidgetModel.onVehicleServiceConnectedStatus(true);
        mVehicleServiceInterfaceManager.bindService(any());
        //verify(mTripServiceInterfaceManager, times(1)).bindService(any());
    }

    /**
     * Method to test onVehicleServiceConnectedStatus() method.
     */
    @Test
    public void test_onVehicleServiceConnectedStatus_false() throws Exception{
        mTripBWidgetModel.onVehicleServiceConnectedStatus(false);
        mTripServiceInterfaceManager.bindService(any());
    }

    /**
     * Method to test addTripAWidgetPresenter() method.
     */
    @Test
    public void test_addTripBWidgetPresenter() {
        try {
            mTripBWidgetModel.addTripBWidgetPresenter(mTripBWidgetPresenter);

            Field mTripBWidgetModelField = TripBWidgetModel.class
                    .getDeclaredField("mTripBWidgetPresenter");
            mTripBWidgetModelField.setAccessible(true);

            TripBWidgetPresenter mTripBWidgetPresenterNotify = (TripBWidgetPresenter)
                    mTripBWidgetModelField.get(mTripBWidgetModel);

            Assert.assertEquals(mTripBWidgetPresenter, mTripBWidgetPresenterNotify);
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
        mTripBWidgetModel.unInitializeService(mContext);
    }

}