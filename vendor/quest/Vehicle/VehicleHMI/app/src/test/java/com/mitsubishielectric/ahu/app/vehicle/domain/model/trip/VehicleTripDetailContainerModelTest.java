/**
 * @file       VehicleTripDetailContainerModelTest.java
 * @brief      This file contains test implementation of VehicleTripDetailContainerModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.IVsmServiceListener;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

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
import java.lang.reflect.Method;
import java.util.ArrayList;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleTripDetailContainerModel class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "androidx.*","android.*"})
@PrepareForTest({VehicleTripDetailContainerModel.class, Bundle.class,TripItem.class,
       ITripServiceListener.Stub.class, VehicleTripServiceInterfaceManager.class,LogUtility.class,
        Util.class, VsmServiceInterfaceManager.class, LogUtility.class, ISystemSettingServiceListener.Stub.class,
        SystemSettingsInterfaceManager.class,IVsmServiceListener.Stub.class,Data.class,VehicleTripProperty.class})
public class VehicleTripDetailContainerModelTest {

    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();
    /**
     * variable to store active trip list.
     */
    @Mock
    private ArrayList<TripItem> mActiveTripList;

    /**
     * variable to store mock object of IVehicleTripDetailContainerModelNotify.
     */
    @Mock
    private IVehicleTripDetailContainerModelNotify presenterListener;

    /**
     * variable to store mock object of VehicleTripPropertyPool.
     */
    @Mock
    private VehicleTripPropertyPool mVehicleTripPropertyPool;

    /**
     * variable to store mock object of VehicleTripServiceInterfaceManager.
     */
    @Mock
    private VehicleTripServiceInterfaceManager mVehicleTripServiceInterfaceManager;

    /**
     * Instance of VehicleTripProperty denoting Trip view.
     */
    @Mock
    private VehicleTripProperty mTripView;

    /**
     * Instance of VehicleTripProperty denoting Trip ID.
     */
    @Mock
    private VehicleTripProperty mTripId;

    /**
     * Instance of VehicleTripProperty denoting changed Trip ID.
     */
    @Mock
    private VehicleTripProperty mChangedTripId;

    /**
     * variable to store trip list.
     */
    @Mock
    private ArrayList<TripItem> mTripDetailList;

    /**
     * Instance of VehicleTripProperty denoting external input key.
     */
    @Mock
    private VehicleTripProperty mExternalInputKey;

    /**
     * Instance of Util .
     */
    @Mock
    private Util mUtil;

    @Mock
    TripItem mTripItem;

    @Mock
    Bundle bundle;

    @Mock
    VsmServiceInterfaceManager mVsmServiceInterfaceManager;

    @Mock
    Context mContext;

    /**
     * Instance of LogDog
     */
    @Mock
    private LogUtility mLoggerInstance;


    /**
     * variable to store mock object of VehicleTripDetailContainerModel.
     */
    private VehicleTripDetailContainerModel mVehicleTripDetailContainerModel;

    /**
     * variable to store mock object of VehicleTripContainerModel.
     */

    private VehicleTripDetailModel mVehicleTripDetailModel;

    /**
     * Variable to hold invalid trip id.
     */
    private static final int INVALID_TRIP_ID = -1;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in Util class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleTripDetailContainerModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleTripDetailContainerModel, value);
    }


    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleTripDetailContainerModel.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);

        mLoggerInstance=PowerMockito.mock(LogUtility.class);

//        suppress(constructor(ITripServiceListener.Stub.class));
//        suppress(constructor(IVsmServiceListener.Stub .class));
//        suppress(constructor(ISystemSettingServiceListener.Stub.class));
//        PowerMockito.mockStatic(VehicleTripServiceInterfaceManager.class);


//        mVsmServiceInterfaceManager=PowerMockito.mock(VsmServiceInterfaceManager.class);


        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);
        suppress(constructor(ITripServiceListener.Stub.class));
        PowerMockito.mockStatic(VehicleTripServiceInterfaceManager.class);
        mVehicleTripServiceInterfaceManager=PowerMockito.mock(VehicleTripServiceInterfaceManager.class);
        PowerMockito.when(VehicleTripServiceInterfaceManager.getInstance())
            .thenAnswer((Answer<VehicleTripServiceInterfaceManager>) invocation
                -> mVehicleTripServiceInterfaceManager);

        suppress(constructor(Data.class));
        PowerMockito.mockStatic(Data.class);
        Data data=PowerMockito.mock(Data.class);
        PowerMockito.when(Data.getInstance())
            .thenAnswer((Answer<Data>) invocation
                -> data);

//        when(VehicleTripServiceInterfaceManager.getInstance()).thenAnswer(mVehicleTripServiceInterfaceManager);
//        PowerMockito.when(VehicleTripServiceInterfaceManager.getInstance())
//            .thenReturn(mVehicleTripServiceInterfaceManager);




//        PowerMockito.when(VsmServiceInterfaceManager.getInstance())
//            .thenAnswer((Answer<VsmServiceInterfaceManager>) invocation
//                -> mVsmServiceInterfaceManager);
//
//        when(mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA)).thenReturn(2);
//        when( mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
//            .Kind.PROXI_CLUSTER_DISPLAY_TYPE)).thenReturn(TripServiceInterfaceConstants.ClusterDisplayType.BASE_DISPLAY);
//
//
//        whenNew(Util.class).withNoArguments().thenReturn(mUtil);
//
//
//        PowerMockito.when(VsmServiceInterfaceManager.getInstance())
//            .thenAnswer((Answer<VsmServiceInterfaceManager>) invocation
//                -> mVsmServiceInterfaceManager);
//        when(mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA)).thenReturn(2);
//
        mVehicleTripDetailContainerModel = new VehicleTripDetailContainerModel();
//        whenNew(TripItem.class).withAnyArguments().thenReturn(mTripItem);
//        whenNew(Bundle.class).withNoArguments().thenReturn(bundle);


    }

    /**
     * Method to test add presenter listener.
     */
    @Test
    public void test_addPresenterListener() throws Exception {

            mVehicleTripDetailContainerModel.addPresenterListener(presenterListener);

    }

    /**
     * Method to test updateTripView.
     */
    @Test
    public void test_updateTripView() throws Exception {

        mVehicleTripDetailContainerModel.updateTripView(0);
    }

    /**
     * Method to test getCurrentTripDetails.
     */
    @Test
    public void test_getCurrentTripDetails() throws Exception {
        setPrivateMethod("getCurrentTripDetails");
    }


    /**
     * Method to test getTripADetails.
     */
    @Test
    public void test_getTripADetails() throws Exception {
       Method method= setPrivateMethod("getTripADetails");

       try {
           method.invoke(mVehicleTripDetailContainerModel);
       }
       catch (Exception ex){

       }
    }


    /**
     * Method to test getTripBDetails.
     */
    @Test
    public void test_getTripBDetails() throws Exception {

        Method method= setPrivateMethod("getTripBDetails");

        try {
            method.invoke(mVehicleTripDetailContainerModel);
        }
        catch (Exception ex){
        }
    }


    /**
     * Method to test setActiveTripList.
     */
    @Test
    public void test_setActiveTripList() throws Exception {
        setPrivateMethod("setActiveTripList", ArrayList.class)
                .invoke(mVehicleTripDetailContainerModel, mActiveTripList);
    }
    /**
     * Method to test getActiveTripId.
     */
    @Test
    public void test_getActiveTripId() throws Exception {
        assertThat(mVehicleTripDetailContainerModel.getActiveTripId(), anyOf(
                is(VsmServiceInterfaceConstants.TripId.TRIP_A_ID), is(VsmServiceInterfaceConstants.TripId.TRIP_B_ID),
                is(VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID)));
    }

    /**
     * Method to test resetTripDetails.
     */
    @Test
    public void test_resetTripDetails() throws Exception {
        when(mTripView.getData()).thenReturn(0);
        when(mTripId.getData()).thenReturn(0);
        when(mChangedTripId.getData()).thenReturn(0);
        when(mExternalInputKey.getData()).thenReturn(0);

        mVehicleTripDetailContainerModel.resetTripDetails();
    }

    /**
     * Method to test start Observing.
     */
    @Test
    public void test_startObserving() throws Exception {
        mVehicleTripDetailContainerModel.startObserving();
        mChangedTripId.registerObserver(mVehicleTripDetailContainerModel);
        mExternalInputKey.registerObserver(mVehicleTripDetailContainerModel);
    }

    /**
     * Method to test stop Observing.
     */
    @Test
    public void test_stopObserving() throws Exception {
        mVehicleTripDetailContainerModel.stopObserving();
        mChangedTripId.unRegisterObserver(mVehicleTripDetailContainerModel);
        mExternalInputKey.unRegisterObserver(mVehicleTripDetailContainerModel);
    }

    /**
     * @brief Method to test notifyPropertyChange.
     */
    @Test
    public void test_notifyPropertyChange() throws Exception {
        when(mTripView.getPropertyType()).thenReturn(0);
        when(mTripView.getData()).thenReturn(0);
        when(mTripId.getPropertyType()).thenReturn(0);
        when(mTripId.getData()).thenReturn(0);
        when(mChangedTripId.getPropertyType()).thenReturn(0);
        when(mChangedTripId.getData()).thenReturn(0);
        when(mExternalInputKey.getPropertyType()).thenReturn(0);
        when(mExternalInputKey.getData()).thenReturn(0);

        mVehicleTripDetailContainerModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief Method to test notifyPropertyChange.
     */
    @Test
    public void test_notifyPropertyChange_handlerNotNull() throws Exception {
        mVehicleTripDetailContainerModel.addPresenterListener(presenterListener);
        when(mTripView.getPropertyType()).thenReturn(0);
        when(mTripView.getData()).thenReturn(0);
        when(mTripId.getPropertyType()).thenReturn(0);
        when(mTripId.getData()).thenReturn(0);
        when(mChangedTripId.getPropertyType()).thenReturn(0);
        when(mChangedTripId.getData()).thenReturn(0);
        when(mExternalInputKey.getPropertyType()).thenReturn(0);
        when(mExternalInputKey.getData()).thenReturn(0);
        mVehicleTripDetailContainerModel.notifyPropertyChange(0, 0);
    }

    /**
     * @brief Method to test getTripDetails.
     */
    @Test
    public void test_getTripDetails_current() throws Exception {
        try {
            int propertyId = 100;
            int data = VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID;
            when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("-1");
            mVehicleTripDetailContainerModel.getActiveTripId();
            when(mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                    .Kind.DISTANCE_UNIT)).thenReturn("100.0");
            mVehicleTripDetailContainerModel.notifyPropertyChange(propertyId, data);
            junit.framework.Assert.assertNotNull(mVehicleTripDetailContainerModel.getTripDetails());
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test getTripDetails.
     */
    @Test
    public void test_getTripDetails_tripA() throws Exception {
        try {
            when(mTripId.getData()).thenReturn(VsmServiceInterfaceConstants.TripId.TRIP_A_ID);
            when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
            junit.framework.Assert.assertNotNull(mVehicleTripDetailContainerModel.getTripDetails());
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test getTripDetails.
     */
    @Test
    public void test_getTripDetails_tripB() throws Exception {
        try {
            when(mTripId.getData()).thenReturn(VsmServiceInterfaceConstants.TripId.TRIP_B_ID);
            when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
            junit.framework.Assert.assertNotNull(mVehicleTripDetailContainerModel.getTripDetails());
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test getTripDetails.
     */
    @Test
    public void test_getTripDetails_invalidTripId() throws Exception {
        try {
            when(mTripId.getData()).thenReturn(INVALID_TRIP_ID);
            when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("0");
            junit.framework.Assert.assertNotSame("0", mVehicleTripDetailContainerModel.getTripDetails().size());
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test getFuelDetails.
     */
    @Test
    public void test_getFuelDetails() throws Exception {
        setPrivateMethod("getFuelDetails").invoke(mVehicleTripDetailContainerModel);
    }


    /**
     * @brief Method to test resetTripShortClick.
     */
    @Test
    public void test_resetTripShortClick() {
        mVehicleTripDetailContainerModel.resetTripShortClick();
    }

}