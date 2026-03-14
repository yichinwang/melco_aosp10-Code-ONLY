package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip; /**
 * @file       VehicleTripDetailPresenterTest.java
 * @brief      This file contains test implementation of VehicleTripDetailPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.TripItem;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripDetailModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip.VehicleTripDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip.IVehicleTripDetailView;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip.VehicleTripDetailFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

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

import java.lang.reflect.Field;
import java.util.ArrayList;

import static junit.framework.Assert.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for VehicleTripDetailPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleTripDetailPresenter.class, LogUtility.class,
        VsmServiceInterfaceManager.class})
public class VehicleTripDetailPresenterTest {
    /**
     * variable to store mock object of VehicleTripDetailPresenter.
     */

    VehicleTripDetailPresenter mVehicleTripDetailPresenter;

    /**
     * variable to store mock object of VehicleTripDetailModel.
     */
    @Mock
    VehicleTripDetailModel mVehicleTripDetailModel;

    /**
     * variable to store mock object of VehicleTripDetailFragment.
     */
    @Mock
    VehicleTripDetailFragment mVehicleTripDetailView;

    /**
     * variable to store mock object of IVehicleTripDetailView.
     */
    @Mock
    IVehicleTripDetailView mIVehicleTripDetailView;

    /**
     * Variable to hold trip details list for zero property value
     */
       ArrayList<TripItem> mTripListZeroValue;

    /**
     * Variable to hold trip details list for non zero property value
     */
      ArrayList<TripItem> mTripListNonZeroValue;


    /**
     * Variable to hold invalid trip id.
     */
    private static final int INVALID_TRIP_ID = 6;

    /**
     * Variable to hold invalid trip view id.
     */
    private static  final int INVALID_TRIP_VIEW_ID = -11;

    /**
     * variable to store mock object of LogUtility.
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * variable to store mock object of VehicleTripDetailFragment.
     */
    @Mock
    VsmServiceInterfaceManager mVsmServiceInterfaceManager;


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
        PowerMockito.whenNew(VehicleTripDetailModel.class).withNoArguments().thenReturn(mVehicleTripDetailModel);
        mVsmServiceInterfaceManager = VsmServiceInterfaceManager.getInstance();

        Field privateField = mVsmServiceInterfaceManager.getClass()
                .getDeclaredField("mLoggerInstance");
        privateField.setAccessible(true);
        privateField.set(mVsmServiceInterfaceManager, mLoggerInstance);
        mVehicleTripDetailPresenter = new VehicleTripDetailPresenter(mIVehicleTripDetailView);
    }

    /**
     * Method to initialize mTripListZeroValue.
     */
    @Before
    public void initializeTripList() {

        mTripListZeroValue = new ArrayList<>();
        TripItem tripTabItemZeroValue;
        tripTabItemZeroValue = new TripItem(2, "0",
                VsmServiceInterfaceConstants.Units.DISTANCE_KM);
        mTripListZeroValue.add(tripTabItemZeroValue);
        tripTabItemZeroValue = new TripItem(0, "0",
                VsmServiceInterfaceConstants.Units.DISTANCE_MI);
        mTripListZeroValue.add(tripTabItemZeroValue);
        mTripListNonZeroValue = new ArrayList<>();
        TripItem tripTabItemNonZeroValue;
        tripTabItemNonZeroValue = new TripItem(0, "32",
                VsmServiceInterfaceConstants.Units.FUEL_MPG_UK);
        mTripListNonZeroValue.add(tripTabItemNonZeroValue);
        tripTabItemNonZeroValue = new TripItem(1, "74",
                VsmServiceInterfaceConstants.Units.MPH);
        mTripListNonZeroValue.add(tripTabItemNonZeroValue);
        tripTabItemNonZeroValue = new TripItem(2, "120",
                VsmServiceInterfaceConstants.Units.DISTANCE_KM);
        mTripListNonZeroValue.add(tripTabItemNonZeroValue);
        tripTabItemNonZeroValue = new TripItem(3, "1:23:30"
                , 0);
        mTripListNonZeroValue.add(tripTabItemNonZeroValue); /**/
    }

    /**
     * Method to test loadTripListView.
     */
    @Test
    public void test_loadTripListView_tripView() {
        mVehicleTripDetailPresenter.loadTripListView();
        verify(mVehicleTripDetailModel, times(1)).updateTripView(
                VehicleHmiConstants.TripViewId.TRIP_LIST_VIEW);
    }

    /**
     * Method to test loadTripDetails for current trip.
     */
    @Test
    public void test_loadTripDetails_currentTrip() {
        when(mVehicleTripDetailModel.getActiveTripId()).thenReturn(VsmServiceInterfaceConstants
                .TripId.CURRENT_TRIP_ID);
        when(mVehicleTripDetailModel.getTripDetails()).thenReturn(mTripListNonZeroValue);
        mVehicleTripDetailPresenter.loadTripDetails();
    }

    /**
     * Method to test loadTripDetails for Trip A.
     */
    @Test
    public void test_loadTripDetails_tripA() {
        when(mVehicleTripDetailModel.getActiveTripId()).thenReturn(VsmServiceInterfaceConstants
                .TripId.TRIP_A_ID);
        when(mVehicleTripDetailModel.getTripDetails()).thenReturn(mTripListNonZeroValue);
        mVehicleTripDetailPresenter.loadTripDetails();
    }

    /**
     * Method to test loadTripDetails for invalid trip
     */
    @Test
    public void test_loadTripDetails_invalidTrip() {
        when(mVehicleTripDetailModel.getActiveTripId()).thenReturn(INVALID_TRIP_ID);
        when(mVehicleTripDetailModel.getTripDetails()).thenReturn(mTripListNonZeroValue);
        mVehicleTripDetailPresenter.loadTripDetails();
    }

    /**
     * Method to test resetTrip.
     */
    @Test
    public void test_resetTrip() {
        mVehicleTripDetailPresenter.resetTrip();
        verify(mVehicleTripDetailModel, times(1)).resetTripDetails();
    }

    /**
     * Method to test startObserver.
     */
    @Test
    public void test_startObserver() {
        mVehicleTripDetailPresenter.startObserver();
        verify(mVehicleTripDetailModel, times(1)).startObserving();
    }

    /**
     * Method to test stopObserver.
     */
    @Test
    public void test_stopObserver() {
        mVehicleTripDetailPresenter.stopObserver();
        verify(mVehicleTripDetailModel, times(1)).stopObserving();
    }

    /**
     * Method to test onTripPropertyChanged.
     */
    @Test
    public void test_onTripPropertyChanged() {
        mVehicleTripDetailPresenter.onTripPropertyChanged(mTripListNonZeroValue);
    }

    /**
     * Method to test onTripPropertyChanged_invalid.
     */
    @Test
    public void test_onTripPropertyChanged_invalid() {
        mVehicleTripDetailPresenter.onTripPropertyChanged(null);
    }

    /**
     * Method to test onExternalInputKeyObserved.
     */
    @Test
    public void test_onExternalInputKeyObserved() {
        int externalInputKeyValue = VehicleHmiConstants.TUNE_KNOB_BROWSE_ENTER;
        mVehicleTripDetailPresenter.onExternalInputKeyObserved(externalInputKeyValue);
    }

    @Test
    public void test_onExternalInputKeyObserved_right() {
        int externalInputKeyValue = VehicleHmiConstants.TUNE_KNOB_RIGHT_ROTATION;
        mVehicleTripDetailPresenter.onExternalInputKeyObserved(externalInputKeyValue);
    }

    @Test
    public void test_onExternalInputKeyObserved_left() {
        int externalInputKeyValue = VehicleHmiConstants.TUNE_KNOB_LEFT_ROTATION;
        mVehicleTripDetailPresenter.onExternalInputKeyObserved(externalInputKeyValue);
    }

    @Test
    public void test_onExternalInputKeyObserved_else() {
        int externalInputKeyValue = VehicleHmiConstants.ZERO_VALUE;
        mVehicleTripDetailPresenter.onExternalInputKeyObserved(externalInputKeyValue);
    }

    /**
     * Method to test checkPropertyValue
     */
    @Test
    public void test_checkPropertyValue_TripList() {
        mVehicleTripDetailPresenter.checkPropertyValue(mTripListNonZeroValue);
    }

    /**
     * Method to test checkPropertyValue
     */
    @Test
    public void test_checkPropertyValue_invalid() {
        mVehicleTripDetailPresenter.checkPropertyValue(null);
    }

    /**
     * Method to test showScrollButton showScrollButton
     */
    @Test
    public void test_showScrollButton_showScrollButton_false() {
        when(mVehicleTripDetailModel.getActiveTripId()).thenReturn(VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID);
        mVehicleTripDetailView. showScrollButton(false);
        mVehicleTripDetailPresenter.showScrollButton(mTripListNonZeroValue);

    }

    /**
     * Method to test showScrollButton showScrollButton
     */
    @Test
    public void test_showScrollButton_showScrollButton_true() {
        when(mVehicleTripDetailModel.getActiveTripId()).thenReturn(VsmServiceInterfaceConstants.TripId.CURRENT_TRIP_ID);
        mVehicleTripDetailView. showScrollButton(true);
        mVehicleTripDetailPresenter.showScrollButton(mTripListNonZeroValue);

    }

    /**
     * Method to test showScrollButton showScrollButton
     */
    @Test
    public void test_showScrollButton_null() {
        mVehicleTripDetailPresenter.showScrollButton(null);
    }

    /**
     * @brief Method to test resetTripShortClick method.
     */
    @Test
    public void test_resetTripShortClick() {
        mVehicleTripDetailPresenter.resetTripShortClick();
    }

}
