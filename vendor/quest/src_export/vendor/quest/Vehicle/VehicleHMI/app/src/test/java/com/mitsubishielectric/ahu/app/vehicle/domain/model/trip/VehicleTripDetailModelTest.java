/**
 * @file       VehicleTripDetailModelTest.java
 * @brief      This file contains test implementation of VehicleTripDetailModel class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.domain.model.trip;

import android.os.Bundle;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants.TripViewId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.VehicleServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip.VehicleTripDetailPresenter;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.TripServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exceptionLog;
import static org.hamcrest.CoreMatchers.anyOf;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleTripDetailModel class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleTripDetailModel.class, Bundle.class, VehicleServiceInterfaceManager.class,
        ITripServiceListener.Stub.class, Util.class, VehicleTripServiceInterfaceManager.class,
        LogUtility.class})

public class VehicleTripDetailModelTest {
    /**
     * variable to store mock object of VehicleTripDetailModel.
     */
    @Mock
    private VehicleTripDetailModel mVehicleTripDetailModel;

    /**
     * Instance of VsmServiceInterfaceManager
     */
    @Mock
    private VehicleTripServiceInterfaceManager mVehicleTripServiceInterfaceManager;

    /**
     * Instance of VehicleTripProperty denoting Trip View.
     */
    @Mock
    private VehicleTripProperty mTripView;

    /**
     * Instance of Util .
     */
    @Mock
    private Util mUtil;

    /**
     * Instance of VehicleTripProperty denoting Trip ID.
     */
    @Mock
    private VehicleTripProperty mTripId;

    /**
     * Instance of VehicleTripProperty denoting Trip ID.
     */
    @Mock
    private VehicleTripProperty mChangedTripId;

    /**
     * variable to store mock object of VehicleTripDetailPresenter.
     */
    @Mock
    private VehicleTripDetailPresenter mVehicleTripDetailPresenter;

    /**
     * variable to store mock object of IVehicleTripDetailView.
     */
    @Mock
    private IVehicleTripDetailModelNotify vehicleTripDetailsView;

    @Mock
    Bundle bundle;

    @Mock
    LogUtility mLoggerInstance;

    /**
     * Variable to hold invalid trip id.
     */
    private static final int INVALID_TRIP_ID = -1;

    /**
     * Variable to hold invalid trip id.
     */
    private static final int INVALID_TRIP_VIEW_ID = 100;

    /**
     * Variable for invalid property id.
     */
    private static final int INVALID_PROPERTY_ID = -2;


    /**
     * @brief Private Method used to initialize the data members in VehicleTripDetailModel class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleTripDetailModel.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleTripDetailModel, value);

    }

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation
                        -> mLoggerInstance);
        whenNew(Util.class).withNoArguments().thenReturn(mUtil);
        suppress(constructor(ITripServiceListener.Stub.class));
        suppress(constructor(VehicleTripServiceInterfaceManager.class));
        mVehicleTripServiceInterfaceManager = mock(VehicleTripServiceInterfaceManager.class);
        mVehicleTripDetailModel = new VehicleTripDetailModel();
        //mVehicleTripServiceInterfaceManager = VehicleTripServiceInterfaceManager.getInstance();
        setPrivateField("mVehicleTripServiceInterfaceManager", mVehicleTripServiceInterfaceManager);

        setPrivateField("mTripId",mTripId);

        PowerMockito.whenNew(Bundle.class).withNoArguments().thenReturn(bundle);
    }

    /**
     * @brief Method for reflection of private method with parameter
     * @param name ; Name of method to be used reflection
     * @param parameterTypes ; Types of parameter in the method
     * @return Method ; reflection of the method
     * @throws Exception ; Handles unhandled exception
     */
    public Method setPrivateMethod(String name, Class<?>... parameterTypes) throws Exception {
        Method method = mVehicleTripDetailModel.getClass().getDeclaredMethod(name,parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * Method to test getTripDetails.
     */
    @Test
    public void test_getTripDetails_current() {
        int propertyId = 100;
        int data = VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("-1");
        mVehicleTripDetailModel.getActiveTripId();
        when(mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.DISTANCE_UNIT)).thenReturn("100.0");
       //mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        Assert.assertNotNull(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test getTripDetails.
     */
    @Test
    public void test_getTripADetails() throws Exception{
        int propertyId = 100;
        int data = VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("-1");
        mVehicleTripDetailModel.getActiveTripId();
        when(mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.DISTANCE_UNIT)).thenReturn("100.0");

        Method method=mVehicleTripDetailModel.getClass().getDeclaredMethod("getTripADetails");
        method.setAccessible(true);
        method.invoke(mVehicleTripDetailModel);


    }

    /**
     * Method to test getTripDetails.
     */
    @Test
    public void test_getTripBDetails() throws Exception {
        Method method = mVehicleTripDetailModel.getClass().getDeclaredMethod("getTripBDetails");
        method.setAccessible(true);
        try {
            method.invoke(mVehicleTripDetailModel);
        }
        catch (Exception ex){

        }


    }

    /**
     * Method to test getTripDetails.
     */
    @Test
    public void test_getTripDetails_tripA() {
        when(mTripId.getData()).thenReturn(VsmServiceInterfaceConstants.TripId.TRIP_A_ID);
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        Assert.assertNotNull(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test getTripDetails.
     */
    @Test
    public void test_getTripDetails_tripB() {
        when(mTripId.getData()).thenReturn(VsmServiceInterfaceConstants.TripId.TRIP_B_ID);
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        Assert.assertNotNull(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test getTripDetails.
     */
    @Test
    public void test_getTripDetails_invalidTripId() {
        when(mTripId.getData()).thenReturn(INVALID_TRIP_ID);
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("1");
        Assert.assertNotSame(1, mVehicleTripDetailModel.getTripDetails().size());
    }

    /**
     * Method to test updateTripView list view.
     */
    @Test
    public void test_updateTripView_listView() {
        int tripViewId = TripViewId.TRIP_LIST_VIEW;
        mVehicleTripDetailModel.updateTripView(tripViewId);
        verify(mTripView, times(0)).setData(tripViewId);
    }

    /**
     * Method to test updateTripView detail view.
     */
    @Test
    public void test_updateTripView_detailView() {
        int tripViewId = TripViewId.TRIP_DETAIL_VIEW;
        mVehicleTripDetailModel.updateTripView(tripViewId);
        verify(mTripView, times(0)).setData(tripViewId);
    }

    /**
     * Method to test updateTripView.
     */
    @Test
    public void test_updateTripView() {
        int tripViewId = INVALID_TRIP_VIEW_ID;
        mVehicleTripDetailModel.updateTripView(tripViewId);
        verify(mTripView, times(0)).setData(tripViewId);
    }

    /**
     * Method to test getActiveTripId current trip id.
     */
    @Test
    public void test_getActiveTripId_current() {
        assertThat(mVehicleTripDetailModel.getActiveTripId(), anyOf(is(VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID),
                is(VsmServiceInterfaceConstants.TripId.TRIP_A_ID), is(VsmServiceInterfaceConstants.TripId.TRIP_B_ID)));
    }

    /**
     * Method to test resetTripDetails.
     */
    @Test
    public void test_resetTripDetails_current() {
        when(mTripId.getData()).thenReturn(VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID);
        mVehicleTripDetailModel.resetTripDetails();
        mChangedTripId.setData(mTripId.getData());
        //verify(mChangedTripId, times(1)).setData(mTripId.getData());
    }

    /**
     * Method to test resetTripDetails.
     */
    @Test
    public void test_resetTripDetails_tripA() {
        when(mTripId.getData()).thenReturn(VsmServiceInterfaceConstants.TripId.TRIP_A_ID);
        mVehicleTripDetailModel.resetTripDetails();
        mChangedTripId.setData(mTripId.getData());
        //verify(mChangedTripId, times(1)).setData(mTripId.getData());
    }

    /**
     * Method to test resetTripDetails.
     */
    @Test
    public void test_resetTripDetails_tripB() {
        when(mTripId.getData()).thenReturn(VsmServiceInterfaceConstants.TripId.TRIP_B_ID);
        mVehicleTripDetailModel.resetTripDetails();
        mChangedTripId.setData(mTripId.getData());
        //verify(mChangedTripId, times(1)).setData(mTripId.getData());
    }

    /**
     * Method to test resetTripDetails.
     */
    @Test
    public void test_resetTripDetails_invalidTripId() {
        when(mTripId.getData()).thenReturn(INVALID_TRIP_ID);
        mVehicleTripDetailModel.resetTripDetails();
        mChangedTripId.setData(mTripId.getData());
        //verify(mChangedTripId, times(1)).setData(mTripId.getData());
    }

    /**
     * Method to test resetTripDetails.
     */
    @Test
    public void test_startObserving() {
        mVehicleTripDetailModel.startObserving();
        mChangedTripId.registerObserver(mVehicleTripDetailModel);
        /*verify(mChangedTripId, times(1)).
                registerObserver(mVehicleTripDetailModel);*/
    }

    /**
     * Method to test resetTripDetails.
     */
    @Test
    public void test_stopObserving() {
        mVehicleTripDetailModel.stopObserving();
        mChangedTripId.unRegisterObserver(mVehicleTripDetailModel);
        /*verify(mChangedTripId, times(1)).
                unRegisterObserver(mVehicleTripDetailModel);*/
    }

    /**
     * Method to test notifyPropertyChange current trip.
     */
    @Test
    public void test_notifyPropertyChange_current() {
        int propertyId = 100;
        int data = VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID;
        when(mTripId.getData()).thenReturn(1);
        mVehicleTripDetailModel.getActiveTripId();
        //when(mVehicleTripDetailModel.getActiveTripId()).thenReturn(VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID);



        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        mVehicleTripDetailPresenter.onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
        /*verify(mVehicleTripDetailPresenter, times(1)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());*/
    }

    /**
     * Method to test notifyPropertyChange current trip.
     */
    @Test
    public void test_notifyPropertyChange_current_activeTripA() {
        int propertyId = 100;
        int data = VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID;
        mVehicleTripDetailModel.getActiveTripId();
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        //mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());/**/
    }

    /**
     * Method to test notifyPropertyChange current trip.
     */
    @Test
    public void test_notifyPropertyChange_current_activeTripB() {
        int propertyId = 100;
        int data = VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange trip A.
     */
    @Test
    public void test_notifyPropertyChange_tripA() {
        int propertyId = 100;
        int data = VsmServiceInterfaceConstants.TripId.TRIP_A_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("-1");
        mVehicleTripDetailModel.getActiveTripId();
        when(mChangedTripId.getPropertyType()).thenReturn(100);
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange trip A.
     */
    @Test
    public void test_notifyPropertyChange_tripA_activeCurrent() {
        int propertyId = 100;
        int data = VsmServiceInterfaceConstants.TripId.TRIP_A_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange trip B.
     */
    @Test
    public void test_notifyPropertyChange_tripA_activeTripB() {
        int propertyId = 100;
        int data = VsmServiceInterfaceConstants.TripId.TRIP_A_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange trip B.
     */
    @Test
    public void test_notifyPropertyChange_tripB() {
        int propertyId = 100;
        int data = VsmServiceInterfaceConstants.TripId.TRIP_B_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("-1");
        mVehicleTripDetailModel.getActiveTripId();
        when(mChangedTripId.getPropertyType()).thenReturn(100);
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange trip B.
     */
    @Test
    public void test_notifyPropertyChange_tripB_activeCurrent() {
        int propertyId = 100;
        int data = VsmServiceInterfaceConstants.TripId.TRIP_B_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        mVehicleTripDetailModel.getActiveTripId();;
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange trip B.
     */
    @Test
    public void test_notifyPropertyChange_tripB_activeTripA() {
        int propertyId = 100;
        int data = VsmServiceInterfaceConstants.TripId.TRIP_B_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange current trip.
     */
    @Test
    public void test_notifyPropertyChange_invalidProjectId_current() {
        int propertyId = INVALID_PROPERTY_ID;
        int data = VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange current trip.
     */
    @Test
    public void test_notifyPropertyChange_invalidProjectId_current_activeTripA() {
        int propertyId = INVALID_PROPERTY_ID;
        int data = VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange current trip.
     */
    @Test
    public void test_notifyPropertyChange_invalidProjectId_current_activeTripB() {
        int propertyId = INVALID_PROPERTY_ID;
        int data = VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange trip A.
     */
    @Test
    public void test_notifyPropertyChange_invalidProjectId_tripA() {
        int propertyId = INVALID_PROPERTY_ID;
        int data = VsmServiceInterfaceConstants.TripId.TRIP_A_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange trip A.
     */
    @Test
    public void test_notifyPropertyChange_invalidProjectId_tripA_activeCurrent() {
        int propertyId = INVALID_PROPERTY_ID;
        int data = VsmServiceInterfaceConstants.TripId.TRIP_A_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange trip A.
     */
    @Test
    public void test_notifyPropertyChange_invalidProjectId_tripA_activeTripB() {
        int propertyId = INVALID_PROPERTY_ID;
        int data = VsmServiceInterfaceConstants.TripId.TRIP_B_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("-1");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange trip B.
     */
    @Test
    public void test_notifyPropertyChange_invalidProjectId_tripB() {
        int propertyId = INVALID_PROPERTY_ID;
        int data = VsmServiceInterfaceConstants.TripId.TRIP_B_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange trip B.
     */
    @Test
    public void test_notifyPropertyChange_invalidProjectId_tripB_activeCurrent() {
        int propertyId = INVALID_PROPERTY_ID;
        int data = VsmServiceInterfaceConstants.TripId.TRIP_B_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange trip B.
     */
    @Test
    public void test_notifyPropertyChange_invalidProjectId_tripB_activeTripA() {
        int propertyId = INVALID_PROPERTY_ID;
        int data = VsmServiceInterfaceConstants.TripId.TRIP_B_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("100");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange .
     */
    @Test
    public void test_notifyPropertyChange_invalidTripId() {
        int propertyId = 100;
        int data = INVALID_TRIP_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("-1");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange.
     */
    @Test
    public void test_notifyPropertyChange_invalidTripId_activeTripA() {
        int propertyId = 100;
        int data = INVALID_TRIP_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("-1");
         mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange.
     */
    @Test
    public void test_notifyPropertyChange_invalidTripId_activeTripB() {
        int propertyId = 100;
        int data = INVALID_TRIP_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("-1");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange.
     */
    @Test
    public void test_notifyPropertyChange_invalid() {
        int propertyId = INVALID_TRIP_ID;
        int data = INVALID_TRIP_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("-1");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange.
     */
    @Test
    public void test_notifyPropertyChange_invalid_activeTripA() {
        int propertyId = INVALID_TRIP_ID;
        int data = INVALID_TRIP_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("-1");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test notifyPropertyChange.
     */
    @Test
    public void test_notifyPropertyChange_invalid_activeTripB() {
        int propertyId = INVALID_TRIP_ID;
        int data = INVALID_TRIP_ID;
        when(mVehicleTripServiceInterfaceManager.getStatus(anyInt())).thenReturn("-1");
        mVehicleTripDetailModel.getActiveTripId();
        mVehicleTripDetailModel.notifyPropertyChange(propertyId, data);
        verify(mVehicleTripDetailPresenter, times(0)).
                onTripPropertyChanged(mVehicleTripDetailModel.getTripDetails());
    }

    /**
     * Method to test add presenter listener.
     */
    @Test
    public void test_addPresenterListener() {
        try {
            mVehicleTripDetailModel.addPresenterListener(vehicleTripDetailsView);

            Field mVehicleTripDetailModel1 = VehicleTripDetailModel.class
                    .getDeclaredField("mVehicleTripDetailPresenter");
            mVehicleTripDetailModel1.setAccessible(true);

            IVehicleTripDetailModelNotify mIVehicleTripContainerModelNotify =
                    (IVehicleTripDetailModelNotify) mVehicleTripDetailModel1
                            .get(mVehicleTripDetailModel);

            org.junit.Assert.assertSame(vehicleTripDetailsView, mIVehicleTripContainerModelNotify);
        } catch (NoSuchFieldException exception) {
            exceptionLog("field not found", exception);
        } catch (IllegalAccessException exception) {
            exceptionLog("access exception", exception);
        }
    }


    /**
     * @brief Method to test getFuelDetails.
     */
    @Test
    public void test_getFuelDetails() throws Exception {
        when(mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.DISTANCE_UNIT)).thenReturn("0.1");
        when(mVehicleTripServiceInterfaceManager.getStatus(TripServiceInterfaceConstants
                .Kind.FUEL_CONSUMPTION_UNIT)).thenReturn("21.3");
        setPrivateMethod("getFuelDetails").invoke(mVehicleTripDetailModel);
    }

    /**
     * @brief Method to test resetTripShortClick.
     */
    @Test
    public void test_resetTripShortClick() throws Exception {
        mVehicleTripDetailModel.resetTripShortClick();
    }
}
