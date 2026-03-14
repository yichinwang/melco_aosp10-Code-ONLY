/**
 * @file       VehicleTripContainerPresenterTest.java
 * @brief      This file contains test implementation of VehicleTripContainerPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Jayadev
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip;


import com.mitsubishielectric.ahu.app.vehicle.common.components.Data;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripContainerModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip.VehicleTripContainerFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Test for VehicleTripContainerPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest ({LogUtility.class})
public class VehicleTripContainerPresenterTest {

    /**
     * variable to store mock object of VehicleTripContainerPresenter.
     */
    @Mock
    private VehicleTripContainerPresenter mVehicleTripContainerPresenter;

    /**
     * variable to store mock object of VehicleTripContainerModel.
     */
    @Mock
    private VehicleTripContainerModel mVehicleTripContainerModel;

    /**
     * variable to store mock object of VehicleTripContainerFragment.
     */
    @Mock
    private VehicleTripContainerFragment mVehicleTripContainerView;

    /**
     * Variable to hold invalid trip view id
     */
    private static final int INVALID_TRIP_VIEW_ID = -1;

    /**
     * variable to store mock object of LogUtility.
     */
    @Mock
    private LogUtility mLoggerInstance;

    /**
     * variable to store object of Data.
     */
    private Data mData;

    /**
     * variable to store mock object of VehicleTripProperty.
     */
    @Mock
    private VehicleTripProperty mVehicleTripProperty;


    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        mVehicleTripContainerPresenter = new VehicleTripContainerPresenter(mVehicleTripContainerView);
    }

    /**
     * @brief Method to test loadTripDetails null.
     */
    @Test
    public void test_loadTripView() {
        mData = Mockito.mock(Data.class);
        mData.setmLoadTripSettingExtraValu(3);
        mVehicleTripContainerPresenter.loadTripView();
    }

    /**
     * @brief Method to test onViewChanged
     */
    @Test
    public void test_onViewChanged_tripView() {
        mVehicleTripContainerPresenter.onViewChanged(VehicleHmiConstants.TripViewId
                .TRIP_LIST_VIEW);
    }

    /**
     * @brief Method to test onViewChanged
     */
    @Test
    public void test_onViewChanged_detailView() {
        mVehicleTripContainerPresenter.onViewChanged(VehicleHmiConstants.TripViewId
                .TRIP_DETAIL_VIEW);
    }

    /**
     * @brief Method to test onViewChanged
     */
    @Test
    public void test_onViewChanged_invalidTripView() {
        mVehicleTripContainerPresenter.onViewChanged(INVALID_TRIP_VIEW_ID);
    }

    /**
     * @brief Method to test startObserver
     */
    @Test
    public void test_updateView() {
        mVehicleTripContainerPresenter.updateView(INVALID_TRIP_VIEW_ID);
    }

    /**
     * @brief Method to test startObserver
     */
    @Test
    public void test_startObserver() {
        mVehicleTripContainerPresenter.startObserver();
    }

    /**
     * @brief Method to test startObserver
     */
    @Test
    public void test_stopObserver() {
        mVehicleTripContainerPresenter.stopObserver();
    }

    /**
     * @brief Method to test resetToMain
     */
    @Test
    public void test_resetToMain() {
        mVehicleTripContainerPresenter.resetToMain();
    }

    /**
     * @brief Method to test updateTripShortcutDetails
     */
    @Test
    public void test_updateTripShortcutDetails() {
        mVehicleTripContainerPresenter.updateTripShortcutDetails(0);
    }

    /**
     * @brief Method to test getActiveScreen
     */
    @Test
    public void test_getActiveScreen() {
        mVehicleTripContainerPresenter.getActiveScreen();
    }

}
