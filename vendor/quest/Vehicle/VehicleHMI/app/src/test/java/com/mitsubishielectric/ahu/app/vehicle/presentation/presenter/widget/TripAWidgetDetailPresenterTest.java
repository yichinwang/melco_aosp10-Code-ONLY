/**
 * @file       TripAWidgetDetailPresenterTest.java
 * @brief      This file contains test implementation of TripAWidgetDetailPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.TripAWidgetDetailsModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.widget.ITripAWidgetDetail;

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
 * @brief Test for TripAWidgetDetailPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(TripAWidgetDetailPresenter.class)
public class TripAWidgetDetailPresenterTest {

    /**
     * variable to store mock object of ITripAWidgetDetail.
     */
    @Mock
    private ITripAWidgetDetail mTripAWidgetView;

    /**
     * variable to store mock object of TripAWidgetDetailsModel.
     */
    @Mock
    private TripAWidgetDetailsModel mTripAWidgetModel;

    /**
     * variable to store mock object of ITripAWidgetDetail.
     */
    @Mock
    ITripAWidgetDetail tripAWidgetView;

    /**
     * variable to store mock object of TripAWidgetDetailPresenter.
     */

    private TripAWidgetDetailPresenter tripAWidgetDetailPresenter;

    /**
     * variable to store mocked string data.
     */
    private static final String MOCKED_STRING_VALUE = "100";

    /**
     * variable to store mocked object of Context.
     */
    private Context mContext;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.whenNew(TripAWidgetDetailsModel.class).withAnyArguments().thenReturn(mTripAWidgetModel);
        tripAWidgetDetailPresenter=new TripAWidgetDetailPresenter(tripAWidgetView);

    }

    /**
     * @brief Method to test loadTripDetails() method.
     */
    @Test
    public void test_loadTripDetails()  {
        when(mTripAWidgetModel.isBaseDisplay()).thenReturn(true);

        when(mTripAWidgetModel.getAvgConsumption()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgSpeed()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getTravelTime()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgDistance()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getCurrentConsumption()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getRange()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getUnitName(anyInt())).thenReturn(MOCKED_STRING_VALUE);


        tripAWidgetDetailPresenter.loadTripDetails(mContext);
    }

    /**
     * @brief Method to test resetTrip() method.
     */
    @Test
    public void test_resetTrip() {
        tripAWidgetDetailPresenter.resetTrip();
        verify(mTripAWidgetModel, times(1)).resetTrip();
    }

    /**
     * @brief Method to test onAverageFuelConsumptionChange() method.
     */
    @Test
    public void test_onAverageFuelConsumptionChange() {
        when(mTripAWidgetModel.getAvgConsumption()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgSpeed()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getTravelTime()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgDistance()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getUnitName(anyInt())).thenReturn(MOCKED_STRING_VALUE);
        tripAWidgetDetailPresenter.onAverageFuelConsumptionChange(MOCKED_STRING_VALUE);
    }

    /**
     * @brief Method to test onAverageSpeedChange() method.
     */
    @Test
    public void test_onAverageSpeedChange() {
        when(mTripAWidgetModel.getAvgConsumption()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgSpeed()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getTravelTime()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgDistance()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getUnitName(anyInt())).thenReturn(MOCKED_STRING_VALUE);
        tripAWidgetDetailPresenter.onAverageSpeedChange(MOCKED_STRING_VALUE);
    }

    /**
     * @brief Method to test onAverageTimeTravelChange() method.
     */
    @Test
    public void test_onAverageTimeTravelChange() {
        when(mTripAWidgetModel.getAvgConsumption()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgSpeed()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getTravelTime()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgDistance()).thenReturn(MOCKED_STRING_VALUE);
        tripAWidgetDetailPresenter.onAverageTimeTravelChange(MOCKED_STRING_VALUE);
    }

    /**
     * @brief Method to test onAverageDistanceChange() method.
     */
    @Test
    public void test_onAverageDistanceChange() {
        when(mTripAWidgetModel.getAvgConsumption()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgSpeed()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getTravelTime()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgDistance()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getUnitName(anyInt())).thenReturn(MOCKED_STRING_VALUE);
        tripAWidgetDetailPresenter.onAverageDistanceChange(MOCKED_STRING_VALUE);
    }

    /**
     *  @brief Method to test onCurrentConsumptionValueChange() method.
     */
    @Test
    public void test_onCurrentConsumptionValueChange() {
        when(mTripAWidgetModel.getCurrentConsumption()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getUnitName(anyInt())).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.isBaseDisplay()).thenReturn(true);
    }

    /**
     * @brief Method to test onRangeValueChange() method.
     */
    @Test
    public void test_onRangeValueChange() {
        when(mTripAWidgetModel.getRange()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getUnitName(anyInt())).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.isBaseDisplay()).thenReturn(true);
    }

    /**
     * @brief Method to test checkTripStatus() method.
     */
    @Test
    public void test_checkTripStatus() {
        when(mTripAWidgetModel.getAvgConsumption()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgSpeed()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getTravelTime()).thenReturn(MOCKED_STRING_VALUE);
        when(mTripAWidgetModel.getAvgDistance()).thenReturn(MOCKED_STRING_VALUE);

        boolean result = tripAWidgetDetailPresenter.checkTripStatus();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test removeTripListener() method.
     */
    @Test
    public void test_removeTripListener(){
        tripAWidgetDetailPresenter.removeTripListener();
        verify(mTripAWidgetModel, times(1)).removeTripListener();
    }
}