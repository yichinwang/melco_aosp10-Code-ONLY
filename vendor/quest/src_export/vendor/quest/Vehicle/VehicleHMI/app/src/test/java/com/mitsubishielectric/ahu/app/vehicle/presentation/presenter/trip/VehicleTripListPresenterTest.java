/**
 * @file       VehicleTripListPresenterTest.java
 * @brief      This file contains test implementation of VehicleTripListPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip;

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripListModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip.VehicleTripListFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief Test for VehicleTripListPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleTripListPresenter.class,VehicleTripListModel.class, LogUtility.class})
public class VehicleTripListPresenterTest {
    /**
     * variable to store mock object of VehicleTripListPresenter.
     */

    private VehicleTripListPresenter mVehicleTripListPresenter;

    /**
     * variable to store mock object of VehicleTripListModel.
     */
    @Mock
    private VehicleTripListModel mVehicleTripListModel;

    /**
     * variable to store mock object of VehicleTripListFragment.
     */
    @Mock
    private VehicleTripListFragment mVehicleTripListView;

    /**
     * variable to store array list of trip list.
     */
    private ArrayList<Integer> tripList = new ArrayList<>();

    /**
     * Variable to hold invalid trip id
     */
    private static final int INVALID_TRIP_ID = 100;

    /**
     * Instance of LogDog
     */
    @Mock
    private LogUtility mLoggerInstance;

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        whenNew(VehicleTripListModel.class).withNoArguments().thenReturn(mVehicleTripListModel);
        mVehicleTripListPresenter = new VehicleTripListPresenter(mVehicleTripListView);
    }

    /**
     * @brief Private Method used to initialize the data members in Util class.
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleTripListPresenter.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
    }

        /**
         * Method to load trip list data
         */
    @Before
    public void loadTripListData() throws Exception {
        tripList.add(VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID);
        tripList.add(VsmServiceInterfaceConstants.TripId.TRIP_A_ID);
        tripList.add(VsmServiceInterfaceConstants.TripId.TRIP_B_ID);
    }

    /**
     * Method to test loadTripDetails.
     */
    @Test
    public void test_loadTripList() {
        when(mVehicleTripListModel.getTripList()).thenReturn(tripList);
        mVehicleTripListView.updateTripList(tripList);
        mVehicleTripListPresenter.loadTripList();

    }

    /**
     * Method to test loadTripDetails.
     */
    @Test
    public void test_loadTripList_invalid() {
        when(mVehicleTripListModel.getTripList()).thenReturn(null);
        mVehicleTripListPresenter.loadTripList();;

    }

    /**
     * Method to test loadTripSelected.
     */
    @Test
    public void test_loadTripSelected() {
        int index = VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID;
        mVehicleTripListPresenter.loadTripSelected(index);

    }

    /**
     * Method to test loadTripSelected.
     */
    @Test
    public void test_loadTripSelected_invalid() {
        int index = INVALID_TRIP_ID;
        mVehicleTripListPresenter.loadTripSelected(index);
        verify(mVehicleTripListModel, times(0)).updateTripDetails(index);
    }

    /**
     * Method to test startObserver.
     */
    @Test
    public void test_startObserver() {
        mVehicleTripListPresenter.startObserver();
    }

    /**
     * Method to test stopObserver.
     */
    @Test
    public void test_stopObserver() {
        mVehicleTripListPresenter.stopObserver();
    }

    /**
     * Method to test onExternalInputKeyObserved.
     */
    @Test
    public void test_onExternalInputKeyObserved() {
        int externalInputKeyValue = VehicleHmiConstants.TUNE_KNOB_BROWSE_ENTER;
        mVehicleTripListPresenter.onExternalInputKeyObserved(externalInputKeyValue);
    }

    @Test
    public void test_onExternalInputKeyObserved_right() {
        int externalInputKeyValue = VehicleHmiConstants.TUNE_KNOB_RIGHT_ROTATION;
        mVehicleTripListPresenter.onExternalInputKeyObserved(externalInputKeyValue);
    }

    @Test
    public void test_onExternalInputKeyObserved_left() {
        int externalInputKeyValue = VehicleHmiConstants.TUNE_KNOB_LEFT_ROTATION;
        mVehicleTripListPresenter.onExternalInputKeyObserved(externalInputKeyValue);
    }

    @Test
    public void test_onExternalInputKeyObserved_else() {
        int externalInputKeyValue = VehicleHmiConstants.ZERO_VALUE;
        mVehicleTripListPresenter.onExternalInputKeyObserved(externalInputKeyValue);
    }

 }
