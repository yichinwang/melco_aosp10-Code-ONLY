/**
 * @file       TripBWidgetDetailPresenterTest.java
 * @brief      This file contains test implementation of TripBWidgetDetailPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.TripBWidgetDetailModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.widget.ITripBWidgetDetail;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

/**
 * @brief Test for TripBWidgetDetailPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(TripBWidgetDetailPresenter.class)
public class TripBWidgetDetailPresenterTest {

    /**
     * variable to store mock object of ITripBWidgetDetail.
     */
    @Mock
    private ITripBWidgetDetail mTripAWidgetView;

    /**
     * variable to store mock object of TripBWidgetDetailModel.
     */
    @Mock
    private TripBWidgetDetailModel mTripAWidgetModel;

    /**
     * variable to store mock object of TripAWidgetDetailPresenter.
     */

    private TripBWidgetDetailPresenter tripBWidgetDetailPresenter;


    /**
     * variable to store mocked string data.
     */
    private static final String MOCKED_STRING_VALUE = "100";

    /**
     * variable to store mocked object of Context.
     */
    private Context mContext;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);

        PowerMockito.whenNew(TripBWidgetDetailModel.class).withAnyArguments().thenReturn(mTripAWidgetModel);
        tripBWidgetDetailPresenter=new TripBWidgetDetailPresenter(mTripAWidgetView);
    }

    /**
     * Method to test loadTripDetails() method.
     */
    @Test
    public void test_loadTripDetails() {
        when(mTripAWidgetModel.getAvgConsumption()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgSpeed()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getTravelTime()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgDistance()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getUnitName(anyInt())).thenReturn(MOCKED_STRING_VALUE);

        tripBWidgetDetailPresenter.loadTripDetails(mContext);
        verify(mTripAWidgetView, times(1)).updateDistance(anyString());
    }

    /**
     * Method to test resetTrip() method.
     */
    @Test
    public void test_resetTrip() {
        tripBWidgetDetailPresenter.resetTrip();
        verify(mTripAWidgetModel, times(1)).resetTrip();
    }

    /**
     * Method to test onAverageFuelConsumptionChange() method.
     */
    @Test
    public void test_onAverageFuelConsumptionChange() {
        when(mTripAWidgetModel.getAvgConsumption()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgSpeed()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getTravelTime()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgDistance()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getUnitName(anyInt())).thenReturn(MOCKED_STRING_VALUE);

        tripBWidgetDetailPresenter.onAverageFuelConsumptionChange(MOCKED_STRING_VALUE);
        verify(mTripAWidgetView, times(1)).updateAverageConsumption(any());
    }

    /**
     * Method to test onAverageSpeedChange() method.
     */
    @Test
    public void test_onAverageSpeedChange() {
        when(mTripAWidgetModel.getAvgConsumption()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgSpeed()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getTravelTime()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgDistance()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getUnitName(anyInt())).thenReturn(MOCKED_STRING_VALUE);

        tripBWidgetDetailPresenter.onAverageSpeedChange(MOCKED_STRING_VALUE);
        verify(mTripAWidgetView, times(1)).updateAverageSpeed(any());
    }

    /**
     * Method to test onAverageTimeTravelChange() method.
     */
    @Test
    public void test_onAverageTimeTravelChange() {
        when(mTripAWidgetModel.getAvgConsumption()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgSpeed()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getTravelTime()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgDistance()).thenReturn(MOCKED_STRING_VALUE);

        tripBWidgetDetailPresenter.onAverageTimeTravelChange(MOCKED_STRING_VALUE);
        verify(mTripAWidgetView, times(1)).updateTravelTime(any());
    }

    /**
     * Method to test onAverageDistanceChange() method.
     */
    @Test
    public void test_onAverageDistanceChange() {
        when(mTripAWidgetModel.getAvgConsumption()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgSpeed()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getTravelTime()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgDistance()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getUnitName(anyInt())).thenReturn(MOCKED_STRING_VALUE);

        tripBWidgetDetailPresenter.onAverageDistanceChange(MOCKED_STRING_VALUE);
        verify(mTripAWidgetView, times(1)).updateDistance(any());
    }

    /**
     * Method to test checkTripStatus() method.
     */
    @Test
    public void test_checkTripStatus() {
        when(mTripAWidgetModel.getAvgConsumption()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgSpeed()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getTravelTime()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgDistance()).thenReturn(MOCKED_STRING_VALUE);

        boolean result = tripBWidgetDetailPresenter.checkTripStatus();
        Assert.assertEquals(true, result);
    }

    /**
     * Method to test removeTripListener() method.
     */
    @Test
    public void test_removeTripListener() {
        tripBWidgetDetailPresenter.removeTripListener();
        verify(mTripAWidgetModel, times(1)).removeTripListener();
    }
}