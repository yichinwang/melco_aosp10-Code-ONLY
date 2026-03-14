/**
 * @file       TripWidgetModelTest.java
 * @brief      This file contains test implementation of TripWidgetModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget.TripWidgetPresenter;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for TripWidgetModel class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({ITripServiceListener.Stub.class,Util.class,TripServiceInterfaceManager.class,
        VehicleServiceInterfaceManager.class, VehicleTripServiceInterfaceManager.class,
        ExtSrvManager.class, KeyPriorityPair.class,IExternalInputKeyServiceListener.Stub.class,
        VsmServiceInterfaceManager.class, ExternalInputKeyServiceInterfaceManager.class,
        LogUtility.class})
public class TripWidgetModelTest {

    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();

    /**
     * variable to store mock object of TripServiceInterfaceManager.
     */
    private TripServiceInterfaceManager mTripServiceInterfaceManager;

    /**
     * variable to store mock object of VehicleServiceInterfaceManager.
     */
    private VehicleServiceInterfaceManager mVehicleServiceInterfaceManager;

    /**
     * variable to store mock object of ITripWidgetPresenter.
     */

    private TripWidgetPresenter mTripWidgetPresenter;

    /**
     * variable to store mock object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * variable to store mock object of ExtSrvManager.
     */
    @Mock
    ExtSrvManager mExtSrvManager;

    /**
     * variable to store mock object of KeyPriorityPair.
     */
    @Mock
    KeyPriorityPair mKeyPriorityPair;

    /**
     * variable to store mock object of Util.
     */
    @Mock
    Util sUtil;

    /**
     * variable to store the instance of LogUtility.
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * variable to store  object of TripWidgetModel.
     */
    private TripWidgetModel mTripWidgetModel;

    /**
     * @brief Private Method used to initialize the data members in TripBWidgetModel class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mTripWidgetModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mTripWidgetModel, value);

    }

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp()throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);
        PowerMockito.mockStatic(ExtSrvManager.class);
        whenNew(Util.class).withNoArguments().thenReturn(sUtil);
        suppress(constructor(ITripServiceListener.Stub.class));
        PowerMockito.mockStatic(TripServiceInterfaceManager.class);
        PowerMockito.mockStatic(VehicleServiceInterfaceManager.class);
        mTripServiceInterfaceManager=mock(TripServiceInterfaceManager.class);
        mVehicleServiceInterfaceManager=mock(VehicleServiceInterfaceManager.class);
        PowerMockito.when(ExtSrvManager.getInstance())
                .thenAnswer((Answer<ExtSrvManager>) invocation
                        -> mExtSrvManager);
        PowerMockito.when(TripServiceInterfaceManager.getInstance())
                .thenAnswer((Answer<TripServiceInterfaceManager>) invocation
                        -> mTripServiceInterfaceManager);
        PowerMockito.when(VehicleServiceInterfaceManager.getInstance())
                .thenAnswer((Answer<VehicleServiceInterfaceManager>) invocation
                        -> mVehicleServiceInterfaceManager);
        suppress(constructor(IExternalInputKeyServiceListener.Stub.class));
        PowerMockito.whenNew(KeyPriorityPair.class).withAnyArguments().thenReturn(mKeyPriorityPair);
        mTripWidgetModel = new TripWidgetModel();
        setPrivateField("mTripWidgetPresenter", mTripWidgetPresenter);
    }

    /**
     * @brief Method to test initializeService() method.
     */
    @Test
    public void test_initializeService() {
        mTripWidgetModel.initializeService(mContext);
        mVehicleServiceInterfaceManager.addModelNotifier(any());
        mTripServiceInterfaceManager.addModelNotifier(any());
        mVehicleServiceInterfaceManager.bindService(mContext);

    }
    /**
     * @brief Method to test onTripServiceConnectedStatus() method.
     */
    @Test(expected = Exception.class)
    public void test_onTripServiceConnectedStatus_true() throws Exception {
        setPrivateField("mContext", mContext);
        mTripWidgetModel.onTripServiceConnectedStatus(true);
    }

    /**
     * @brief Method to test onTripServiceConnectedStatus() method.
     */
    @Test
    public void test_onTripServiceConnectedStatus_false() {
        mTripWidgetModel.onTripServiceConnectedStatus(false);

    }

    /**
     * @brief Method to test onVehicleServiceConnectedStatus() method.
     */
    @Test
    public void test_onVehicleServiceConnectedStatus_true() throws Exception{
        setPrivateField("mContext", mContext);
        mTripWidgetModel.onVehicleServiceConnectedStatus(true);
        mTripServiceInterfaceManager.bindService(any());
        //verify(mTripServiceInterfaceManager, times(1)).bindService(any());
    }

    /**
     * @brief Method to test onVehicleServiceConnectedStatus() method.
     */
    @Test
    public void test_onVehicleServiceConnectedStatus_false() {
        mTripWidgetModel.onVehicleServiceConnectedStatus(false);
        verify(mTripServiceInterfaceManager, times(0)).bindService(any());
    }

    /**
     * @brief Method to test addTripAWidgetPresenter() method.
     */
    @Test
    public void test_addTripWidgetPresenter() {
        try {
            mTripWidgetModel.addTripWidgetPresenter(mTripWidgetPresenter);

            Field mTripWidgetModelField = TripWidgetModel.class
                    .getDeclaredField("mTripBWidgetPresenter");
            mTripWidgetModelField.setAccessible(true);

            TripWidgetPresenter mTripBWidgetPresenterNotify = (TripWidgetPresenter)
                    mTripWidgetModelField.get(mTripWidgetModel);

            Assert.assertEquals(mTripWidgetPresenter, mTripBWidgetPresenterNotify);
        } catch (NoSuchFieldException exception) {
            exceptionLog("field not found", exception);
        } catch (IllegalAccessException exception){
            exceptionLog("access exception", exception);
        }
    }
}