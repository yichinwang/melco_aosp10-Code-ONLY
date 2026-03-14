/**
 * @file       TripBWidgetPresenterTest.java
 * @brief      This file contains test implementation of TripBWidgetPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.TripBWidgetModel;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.widget.ITripWidgetBaseView;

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
 * @brief Test for TripBWidgetPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(TripBWidgetPresenter.class)
public class TripBWidgetPresenterTest {

    /**
     * variable to store mock object of ITripWidgetBaseView.
     */
    @Mock
    private ITripWidgetBaseView mTripWidgetBaseView;

    /**
     * variable to store mock object of Context.
     */
    @Mock
    private Context mContext;

    /**
     * variable to store mock object of TripBWidgetModel.
     */
    @Mock
    private TripBWidgetModel mTripBWidgetModel;

    /**
     * variable to store mock object of TripBWidgetPresenter.
     */

    private TripBWidgetPresenter tripBWidgetPresenter;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);

        PowerMockito.whenNew(TripBWidgetModel.class).withNoArguments().thenReturn(mTripBWidgetModel);
        tripBWidgetPresenter=new TripBWidgetPresenter(mTripWidgetBaseView);
    }

    /**
     * Method to test addTrip() method.
     */
    @Test
    public void test_addTrip(){
        tripBWidgetPresenter.addTrip();
        verify(mTripWidgetBaseView, times(1)).addBaseFragment();
    }

    /**
     * Method to test initialize() method.
     */
    @Test
    public void test_initialize() {
        tripBWidgetPresenter.initialize(mContext);
        verify(mTripBWidgetModel, times(1)).initializeService(mContext);
    }

    /**
     * Method to test unInitializeService() method.
     */
    @Test
    public void test_unInitializeService() {
        tripBWidgetPresenter.unInitializeService(mContext);
        verify(mTripBWidgetModel, times(1)).unInitializeService(mContext);
    }

}