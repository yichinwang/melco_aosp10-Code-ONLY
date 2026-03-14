/**
 * @file       VehicleTripDetailContainerPresenterTest.java
 * @brief      This file contains test implementation of VehicleTripDetailContainerPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Swarna E M
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.trip;

import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VehicleTripProperty;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleControlsInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleTirePressureAlertModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.controls.VehicleTirePressurePresetsModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.settings.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.TripItem;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripDetailContainerModel;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.controls.VehicleTirePressurePresetsPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.trip.IVehicleTripDetailContainerView;
import com.mitsubishielectric.ahu.lib.tripserviceinterface.ITripServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vehiclecontrolserviceinterface.IVehicleControlsServiceListener;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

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
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test for VehicleTripDetailContainerMPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({VehicleTripDetailContainerModel.class, VehicleTripDetailContainerPresenter.class,
        Util.class, VehicleTripServiceInterfaceManager.class, VehicleControlsInterfaceManager.class,
        IVehicleControlsServiceListener.Stub.class, LogUtility.class,
        VsmServiceInterfaceManager.class})
public class VehicleTripDetailContainerPresenterTest {

    /**
     * variable to store mock object of IVehicleTripDetailContainerView.
     */
    @Mock
    private IVehicleTripDetailContainerView mVehicleTripDetailListView;


    @Mock
    Util mUtil;

    /**
     * variable to store mock object of VehicleTripDetailContainerModel.
     */
    @Mock
    private VehicleTripDetailContainerModel mVehicleTripDetailContainerModel;

    VehicleTripServiceInterfaceManager mVehicleTripServiceInterfaceManager;

    /**
     * variable to store mock object of VehicleTripDetailContainerPresenter.
     */

    private VehicleTripDetailContainerPresenter mVehicleTripDetailContainerPresenter;

    /**
     * variable to hold invalid trip id.
     */
    private static final int INVALID_TRIP_ID = 3;

    /**
     * variable to store mock object of LogUtility.
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * variable to store object of VsmServiceInterfaceManager.
     */
    VsmServiceInterfaceManager mVsmServiceInterfaceManager;

    /**
     *  variable to store mock object of VehicleTripProperty.
     */
    @Mock
    private VehicleTripProperty mTripId;



    /**
     * @brief Private Method used to initialize the data members in VehicleTirePressurePresetsPresenter class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mVehicleTripDetailContainerPresenter.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mVehicleTripDetailContainerPresenter, value);

    }

    /**
     * Method to be called before a test case
     * @exception Exception: Handle unhandled exception
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID))
                .thenAnswer((Answer<LogUtility>) invocation -> mLoggerInstance);
        suppress(constructor(ITripServiceListener.Stub.class));
        PowerMockito.mockStatic(VsmServiceInterfaceManager.class);
        suppress(constructor(VehicleTripDetailContainerModel.class));
        PowerMockito.whenNew(Util.class).withNoArguments().thenReturn(mUtil);
        PowerMockito.mockStatic(VehicleTripServiceInterfaceManager.class);
        mVehicleTripServiceInterfaceManager= PowerMockito.mock(VehicleTripServiceInterfaceManager.class);
        mVehicleTripDetailContainerPresenter = new VehicleTripDetailContainerPresenter(mVehicleTripDetailListView);
        setPrivateField("mVehicleTripDetailsModel", mVehicleTripDetailContainerModel);
    }

    /**
     * Method to test loadTripListView.
     */
    @Test
    public void test_loadTripListView() throws Exception {
        mVehicleTripDetailContainerPresenter.loadTripListView();
    }

    /**
     * Method to test loadTripDetails for current trip.
     */
    @Test
    public void test_loadTripDetails_currentTrip() {
        try {
            mVehicleTripDetailContainerModel.getActiveTripId();

            mVehicleTripDetailContainerPresenter.loadTripDetails();

            verify(mVehicleTripDetailContainerModel, times(1)).getTripDetails();
            verify(mVehicleTripDetailListView, times(1)).
                    updateTripDetailsHeader(mVehicleTripDetailContainerModel.getActiveTripId());
            verify(mVehicleTripDetailListView, times(1)).
                    updateTripDetails(mVehicleTripDetailContainerModel.getTripDetails());
            verify(mVehicleTripDetailListView, times(1)).
                    showResetButton(mVehicleTripDetailContainerModel.getActiveTripId());
            verify(mVehicleTripDetailListView, times(1)).
                    enableResetButton(mVehicleTripDetailContainerPresenter.checkPropertyValue(
                            mVehicleTripDetailContainerModel.getTripDetails()));
            verify(mVehicleTripDetailListView, times(1)).
                    updateResetButtonText(mVehicleTripDetailContainerModel.getActiveTripId());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test loadTripDetails for Trip A.
     */
    @Test
    public void test_loadTripDetails_tripA() {
        try {
            when(mVehicleTripDetailContainerModel.getActiveTripId()).thenReturn(VsmServiceInterfaceConstants
                   .TripId.TRIP_A_ID);

            mVehicleTripDetailContainerPresenter.loadTripDetails();

            verify(mVehicleTripDetailContainerModel, times(1)).getTripDetails();
            verify(mVehicleTripDetailListView, times(1)).
                    updateTripDetailsHeader(mVehicleTripDetailContainerModel.getActiveTripId());
            verify(mVehicleTripDetailListView, times(1)).
                    updateTripDetails(mVehicleTripDetailContainerModel.getTripDetails());
            verify(mVehicleTripDetailListView, times(1)).
                    showResetButton(mVehicleTripDetailContainerModel.getActiveTripId());
            verify(mVehicleTripDetailListView, times(1)).
                    enableResetButton(mVehicleTripDetailContainerPresenter.checkPropertyValue(
                            mVehicleTripDetailContainerModel.getTripDetails()));
            verify(mVehicleTripDetailListView, times(1)).
                    updateResetButtonText(mVehicleTripDetailContainerModel.getActiveTripId());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test loadTripDetails for Trip B.
     */
    @Test
    public void test_loadTripDetails_tripB() throws Exception {
        try {
            when(mVehicleTripDetailContainerModel.getActiveTripId()).thenReturn(VsmServiceInterfaceConstants
                    .TripId.TRIP_B_ID);
            mVehicleTripDetailContainerPresenter.loadTripDetails();
            verify(mVehicleTripDetailContainerModel, times(1)).getTripDetails();
            verify(mVehicleTripDetailListView, times(1)).
                    updateTripDetailsHeader(mVehicleTripDetailContainerModel.getActiveTripId());
            verify(mVehicleTripDetailListView, times(1)).
                    updateTripDetails(mVehicleTripDetailContainerModel.getTripDetails());
            verify(mVehicleTripDetailListView, times(1)).
                    showResetButton(mVehicleTripDetailContainerModel.getActiveTripId());
            verify(mVehicleTripDetailListView, times(1)).
                    enableResetButton(mVehicleTripDetailContainerPresenter.checkPropertyValue(
                            mVehicleTripDetailContainerModel.getTripDetails()));
            verify(mVehicleTripDetailListView, times(1)).
                    updateResetButtonText(mVehicleTripDetailContainerModel.getActiveTripId());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test loadTripDetails for invalid trip
     */
    @Test
    public void test_loadTripDetails_invalidTrip() throws Exception {
        try {
            when(mVehicleTripDetailContainerModel.getActiveTripId()).thenReturn(INVALID_TRIP_ID);
            mVehicleTripDetailContainerPresenter.loadTripDetails();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to test resetTrip.
     */
    @Test
    public void test_resetTrip() throws Exception {
        mVehicleTripDetailContainerPresenter.resetTrip();
    }

    /**
     * Method to test startObserver.
     */
    @Test
    public void test_startObserver() throws Exception {
        mVehicleTripDetailContainerPresenter.startObserver();
    }

    /**
     * Method to test stopObserver.
     */
    @Test
    public void test_stopObserver() throws Exception {
        mVehicleTripDetailContainerPresenter.stopObserver();
    }

    /**
     * Method to test onTripPropertyChanged.
     */
    @Test
    public void test_onTripPropertyChanged() throws Exception {
        when(mVehicleTripDetailContainerModel.getActiveTripId()).thenReturn(0);
        mVehicleTripDetailContainerPresenter.onTripPropertyChanged(new ArrayList<TripItem>(Arrays.asList(new TripItem(0, "propertyValue", 0))));
    }

    /**
     * Method to test onExternalInputKeyObserved.
     */
    @Test
    public void test_onExternalInputKeyObserved() throws Exception {
        for (int externalInputKey =0; externalInputKey < 5; externalInputKey++) {
            mVehicleTripDetailContainerPresenter.onExternalInputKeyObserved(externalInputKey);
        }
    }

    /**
     * Method to test checkPropertyValue.
     */
    @Test
    public void test_checkPropertyValue() throws Exception {
        boolean result = mVehicleTripDetailContainerPresenter.checkPropertyValue
                (new ArrayList<TripItem>(Arrays.asList(new TripItem(0,
                        "propertyValue", 0))));
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test checkPropertyValue with tripDetails null.
     */
    @Test
    public void test_checkPropertyValue_tripDetailsNull() throws Exception {
        boolean result = mVehicleTripDetailContainerPresenter
                .checkPropertyValue(null);
        Assert.assertEquals(false, result);
    }

    /**
     * Method to test showScrollButton.
     */
    @Test
    public void test_showScrollButton() throws Exception {
        mVehicleTripDetailContainerPresenter
                .showScrollButton(new ArrayList<TripItem>(Arrays.asList(
                        new TripItem(0, "propertyValue", 0))));
    }

    /**
     * @brief Method to test resetTripShortClick.
     */
    @Test
    public void test_resetTripShortClick() throws Exception {
        mVehicleTripDetailContainerPresenter.resetTripShortClick();
    }

    /**
     * @brief Method to test loadTripDetails.
     */
    @Test
    public void test_tripDetails() throws Exception {
        when(mVehicleTripDetailContainerModel.getActiveTripId()).thenReturn(23);
        mVehicleTripDetailContainerPresenter.loadTripDetails();
    }

    /**
     * @brief Method to test onTripPropertyChanged with tripDetails null.
     */
    @Test
    public void test_onTripPropertyChanged_tripDetailsNull() throws Exception {
        mVehicleTripDetailContainerPresenter.onTripPropertyChanged(null);
    }

    /**
     * @brief Method to test showScrollButton with tripDetails null.
     */
    @Test
    public void test_showScrollButton_tripDetailsNull() throws Exception {
        mVehicleTripDetailContainerPresenter.showScrollButton(null);
    }
}