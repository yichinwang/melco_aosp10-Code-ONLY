/**
 * @file       TripWidgetPresenterTest.java
 * @brief      This file contains test implementation of TripWidgetPresenter class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author     Shilpy Samaddar
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.widget;

import android.content.Context;

import com.mitsubishielectric.ahu.app.vehicle.domain.model.widget.TripWidgetModel;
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
 * @brief Test for TripWidgetPresenter class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(TripWidgetPresenter.class)
public class TripWidgetPresenterTest {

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
     * Mocked instance of TripWidgetModel class.
     */
    @Mock
    private TripWidgetModel mTripWidgetModel;

    /**
     * variable to store mock object of TripWidgetPresenter.
     */
    private TripWidgetPresenter tripWidgetPresenter;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);

        PowerMockito.whenNew(TripWidgetModel.class).withNoArguments().thenReturn(mTripWidgetModel);
        tripWidgetPresenter=new TripWidgetPresenter(mTripWidgetBaseView);
    }

    /**
     * @brief Method to test addTrip() method.
     */
    @Test
    public void test_addTrip(){
        tripWidgetPresenter.addTrip();
        verify(mTripWidgetBaseView, times(1)).addBaseFragment();
    }

    /**
     * @brief Method to test initialize() method.
     */
    @Test
    public void test_initialize() {
        tripWidgetPresenter.initialize(mContext);
        verify(mTripWidgetModel, times(1)).initializeService(mContext);
    }
}